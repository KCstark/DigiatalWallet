package com.rs.payments.wallet.service;

import java.util.UUID;

import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.responseDto.WalletResponse;
import com.rs.payments.wallet.responseDto.WalletTransactionResponse;

public interface WalletService {
    Wallet createWalletForUser(UUID userId);

    Wallet depositAmountInWallet(TransactionRequest request, UUID walletId, boolean transfer);
    Wallet withdrawAmountFromWallet( TransactionRequest request, UUID walletId, boolean transfer);

    WalletTransactionResponse depositWithTransaction(TransactionRequest request, UUID walletId, boolean isTransfer);
    WalletTransactionResponse withdrawWithTransaction(TransactionRequest request, UUID walletId, boolean isTransfer);

    WalletResponse getWalletBalance(UUID walletId);
}