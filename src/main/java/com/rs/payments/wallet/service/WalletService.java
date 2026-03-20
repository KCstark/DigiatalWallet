package com.rs.payments.wallet.service;

import java.util.UUID;

import com.rs.payments.wallet.dto.TransactionRequest;
import com.rs.payments.wallet.model.Wallet;
import jakarta.validation.Valid;

public interface WalletService {
    Wallet createWalletForUser(UUID userId);

    Wallet depositAmountInWallet(TransactionRequest request, UUID walletId);

    Wallet withdrawAmountFromWallet( TransactionRequest request, UUID walletId);
}