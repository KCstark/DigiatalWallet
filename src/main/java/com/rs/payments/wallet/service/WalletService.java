package com.rs.payments.wallet.service;

import java.util.UUID;

import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.model.Wallet;

public interface WalletService {
    Wallet createWalletForUser(UUID userId);

    Wallet depositAmountInWallet(TransactionRequest request, UUID walletId);

    Wallet withdrawAmountFromWallet( TransactionRequest request, UUID walletId);
}