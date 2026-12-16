
package com.aarya.paywallet.service;

import com.aarya.paywallet.dto.CreateWalletRequest;
import com.aarya.paywallet.dto.AmountRequest;
import com.aarya.paywallet.dto.TransferRequest;
import com.aarya.paywallet.model.Wallet;
import com.aarya.paywallet.model.WalletTransaction;
import com.aarya.paywallet.model.TransactionType;
import com.aarya.paywallet.repository.WalletRepository;
import com.aarya.paywallet.repository.WalletTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    // Create a new wallet
    public Wallet createWallet(CreateWalletRequest request) {

        if (request.getOwnerName() == null || request.getOwnerName().isBlank()) {
            throw new RuntimeException("Owner name is required");
        }

        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new RuntimeException("Phone number is required");
        }

        if (walletRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        Wallet wallet = new Wallet();
        wallet.setOwnerName(request.getOwnerName());
        wallet.setPhone(request.getPhone());
        wallet.setBalance(BigDecimal.ZERO);

        return walletRepository.save(wallet);
    }

    // Find wallet using ID
    public Wallet getWallet(Long id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    // Find wallet using phone number
    public Wallet getWalletByPhone(String phone) {
        return walletRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    // Add money to wallet
    @Transactional
    public Wallet addMoney(Long id, AmountRequest request) {

        Wallet wallet = getWallet(id);
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction(
                wallet.getId(),
                TransactionType.ADD_MONEY,
                amount,
                "Added to wallet"
        );

        transactionRepository.save(transaction);

        return wallet;
    }

    // Transfer money to another wallet
    @Transactional
    public Wallet transferMoney(Long senderId, TransferRequest request) {

        Wallet sender = getWallet(senderId);

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        Wallet receiver = getWalletByPhone(request.getToPhone());

        if (sender.getId().equals(receiver.getId())) {
            throw new RuntimeException("Cannot transfer money to your own wallet");
        }

        BigDecimal amount = request.getAmount();

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient wallet balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        walletRepository.save(sender);
        walletRepository.save(receiver);

        transactionRepository.save(new WalletTransaction(
                sender.getId(),
                TransactionType.SENT,
                amount,
                receiver.getOwnerName()
        ));

        transactionRepository.save(new WalletTransaction(
                receiver.getId(),
                TransactionType.RECEIVED,
                amount,
                sender.getOwnerName()
        ));

        return sender;
    }

    // Get wallet transaction history
    public List<WalletTransaction> getTransactions(Long walletId) {

        getWallet(walletId);

        return transactionRepository
                .findByWalletIdOrderByCreatedAtDesc(
                        walletId,
                        org.springframework.data.domain.Pageable.unpaged()
                )
                .getContent();
    }
}
