const API = "/api/wallets";
let wallet = null;
let mode = null;

const $ = (id) => document.getElementById(id);

function toast(message, type = "success") {
  const el = $("toast");
  el.textContent = message;
  el.className = "toast show " + type;
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => (el.className = "toast"), 3000);
}

async function request(url, options = {}) {
  let res;
  try {
    res = await fetch(url, {
      headers: { "Content-Type": "application/json" },
      ...options,
    });
  } catch (e) {
    throw new Error("Cannot reach the server");
  }
  let data = null;
  try { data = await res.json(); } catch (e) {}
  if (!res.ok) throw new Error((data && data.message) || "Something went wrong");
  return data;
}

const money = (n) =>
  Number(n).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text ?? "";
  return div.innerHTML;
}

function parseDate(value) {
  if (Array.isArray(value)) {
    const [y, mo, d, h = 0, mi = 0, s = 0] = value;
    return new Date(y, mo - 1, d, h, mi, s);
  }
  return new Date(value);
}

let shownBalance = 0;
function animateBalance(target) {
  const start = shownBalance;
  const begin = performance.now();
  const duration = 700;
  function frame(now) {
    const t = Math.min((now - begin) / duration, 1);
    const eased = 1 - Math.pow(1 - t, 3);
    $("balance").textContent = money(start + (target - start) * eased);
    if (t < 1) requestAnimationFrame(frame);
    else shownBalance = target;
  }
  requestAnimationFrame(frame);
}

function showDashboard() {
  $("auth").classList.add("hidden");
  $("dashboard").classList.remove("hidden");
  $("ownerName").textContent = wallet.ownerName;
  $("ownerPhone").textContent = "+91 " + wallet.phone;
  animateBalance(Number(wallet.balance));
  loadTransactions();
}

async function loadTransactions() {
  const list = $("txList");
  try {
    const items = await request(`${API}/${wallet.id}/transactions?page=0&size=10`);
    if (items.length === 0) {
      list.innerHTML = '<li class="empty">No transactions yet</li>';
      return;
    }
    list.innerHTML = items.map((t) => {
      const credit = t.type !== "SENT";
      const label =
        t.type === "ADD_MONEY" ? "Added to wallet" :
        t.type === "SENT" ? "Sent to " + escapeHtml(t.counterparty) :
        "Received from " + escapeHtml(t.counterparty);
      const when = parseDate(t.createdAt).toLocaleString("en-IN", {
        day: "numeric", month: "short", hour: "2-digit", minute: "2-digit",
      });
      return `<li class="tx">
        <div>${label}<small>${when}</small></div>
        <span class="amt ${credit ? "credit" : "debit"}">${credit ? "+" : "-"}₹${money(t.amount)}</span>
      </li>`;
    }).join("");
  } catch (e) {
    list.innerHTML = '<li class="empty">Could not load activity</li>';
  }
}

async function openWallet(phone) {
  wallet = await request(`${API}/lookup?phone=${encodeURIComponent(phone)}`);
  localStorage.setItem("walletId", wallet.id);
  showDashboard();
}

/* ---------- Auth ---------- */
$("tabOpen").onclick = () => {
  $("tabOpen").classList.add("active");
  $("tabCreate").classList.remove("active");
  $("openForm").classList.remove("hidden");
  $("createForm").classList.add("hidden");
};
$("tabCreate").onclick = () => {
  $("tabCreate").classList.add("active");
  $("tabOpen").classList.remove("active");
  $("createForm").classList.remove("hidden");
  $("openForm").classList.add("hidden");
};

$("openForm").onsubmit = async (e) => {
  e.preventDefault();
  try {
    await openWallet($("openPhone").value.trim());
  } catch (err) {
    toast(err.message, "error");
  }
};

$("createForm").onsubmit = async (e) => {
  e.preventDefault();
  try {
    wallet = await request(API, {
      method: "POST",
      body: JSON.stringify({
        ownerName: $("createName").value.trim(),
        phone: $("createPhone").value.trim(),
      }),
    });
    localStorage.setItem("walletId", wallet.id);
    toast("Wallet created");
    showDashboard();
  } catch (err) {
    toast(err.message, "error");
  }
};

$("logout").onclick = () => {
  localStorage.removeItem("walletId");
  wallet = null;
  shownBalance = 0;
  $("dashboard").classList.add("hidden");
  $("auth").classList.remove("hidden");
};

/* ---------- Modal ---------- */
function openModal(kind) {
  mode = kind;
  $("modalTitle").textContent = kind === "add" ? "Add money" : "Send money";
  $("toPhone").classList.toggle("hidden", kind === "add");
  $("toPhone").value = "";
  $("amount").value = "";
  $("modal").classList.remove("hidden");
  (kind === "add" ? $("amount") : $("toPhone")).focus();
}
function closeModal() {
  $("modal").classList.add("hidden");
}

$("addBtn").onclick = () => openModal("add");
$("sendBtn").onclick = () => openModal("send");
$("cancel").onclick = closeModal;
$("modal").onclick = (e) => { if (e.target.id === "modal") closeModal(); };
document.addEventListener("keydown", (e) => { if (e.key === "Escape") closeModal(); });

document.querySelectorAll(".quick button").forEach((btn) => {
  btn.onclick = () => ($("amount").value = btn.dataset.amount);
});

$("modalForm").onsubmit = async (e) => {
  e.preventDefault();
  const amount = Number($("amount").value);
  const confirmBtn = $("confirm");
  confirmBtn.disabled = true;
  try {
    if (mode === "add") {
      wallet = await request(`${API}/${wallet.id}/add-money`, {
        method: "POST",
        body: JSON.stringify({ amount }),
      });
      toast(`₹${money(amount)} added`);
    } else {
      const toPhone = $("toPhone").value.trim();
      wallet = await request(`${API}/${wallet.id}/transfer`, {
        method: "POST",
        body: JSON.stringify({ toPhone, amount }),
      });
      toast(`₹${money(amount)} sent`);
    }
    closeModal();
    animateBalance(Number(wallet.balance));
    loadTransactions();
  } catch (err) {
    toast(err.message, "error");
  } finally {
    confirmBtn.disabled = false;
  }
};

/* ---------- Resume session ---------- */
(async function init() {
  const id = localStorage.getItem("walletId");
  if (!id) return;
  try {
    wallet = await request(`${API}/${id}`);
    showDashboard();
  } catch (e) {
    localStorage.removeItem("walletId");
  }
})();