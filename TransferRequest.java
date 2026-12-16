
package com.aarya.paywallet.dto;

import java.math.BigDecimal;

public class TransferRequest {

    private String toPhone;
    private BigDecimal amount;

    public String getToPhone() {
        return toPhone;
    }

    public void setToPhone(String toPhone) {
        this.toPhone = toPhone;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
