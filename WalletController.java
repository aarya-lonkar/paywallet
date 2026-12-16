
package com.aarya.paywallet.controller;

import com.aarya.paywallet.dto.CreateWalletRequest;
import com.aarya.paywallet.dto.AmountRequest;
import com.aarya.paywallet.dto.TransferRequest;
import com.aarya.paywallet.model.Wallet;
import com.aarya.paywallet.model.WalletTransaction;
import com.aarya.paywallet.service.WalletService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@CrossOrigin
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Create wallet
    @PostMapping
    public Wallet createWallet(@RequestBody CreateWalletRequest request) {
        return walletService.createWallet(request);
    }

    // Get wallet by ID
    @GetMapping("/{id}")
    public Wallet getWallet(@PathVariable Long id) {
        return walletService.getWallet(id);
    }

    // Get wallet by phone
    @GetMapping("/lookup")
    public Wallet getWalletByPhone(@RequestParam String phone) {
        return walletService.getWalletByPhone(phone);
    }

    // Add money
    @PostMapping("/{id}/add-money")
    public Wallet addMoney(
            @PathVariable Long id,
            @RequestBody AmountRequest request) {
        return walletService.addMoney(id, request);
    }

    // Transfer money
    @PostMapping("/{id}/transfer")
    public Wallet transferMoney(
            @PathVariable Long id,
            @RequestBody TransferRequest request) {
        return walletService.transferMoney(id, request);
    }

    // Transaction history
    @GetMapping("/{id}/transactions")
    public List<WalletTransaction> getTransactions(@PathVariable Long id) {
        return walletService.getTransactions(id);
    }
}
