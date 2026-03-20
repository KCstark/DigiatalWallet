package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.exception.BadRequestException;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.responseDto.WalletTransactionResponse;
import com.rs.payments.wallet.service.TransactionService;
import com.rs.payments.wallet.service.WalletService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Service
public class TransactionServiceImpl implements TransactionService {
    private final WalletService walletService;

    //    - Insufficient funds rolls back entirely, returns 400.
    //    - Two transaction records created (TRANSFER_OUT, TRANSFER_IN).
    //    - Success returns transfer details.
    @Override
    @Transactional
    public FundsTransferResponse transferFunds(FundTransferRequest request) {
        if(request.getFromWalletId() == null || request.getToWalletId() == null || request.getAmount() == null) {
            throw new BadRequestException("Invalid request, missing required fields");
        }
        if(request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid request, amount must be greater than 0");
        }
        //have w1 w2, w1 has 100, w2 has 100
        //withdraw 50 from w1, deposit 50 to w2
        //w1 -> w2, 50
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setAmount(request.getAmount());
        transactionRequest.setDescription(request.getDescription());
        WalletTransactionResponse wallet1 = walletService.withdrawWithTransaction(transactionRequest,request.getFromWalletId(),true);
        WalletTransactionResponse wallet2 = walletService.depositWithTransaction(transactionRequest,request.getToWalletId(),true);
        return FundsTransferResponse.builder()
                .fromWalletId(request.getFromWalletId())
                .toWalletId(request.getToWalletId())
                .amount(request.getAmount())
                .description(request.getDescription())
                .createdAt(request.getCreatedAt())
                .transferIn(wallet2.getTransaction())
                .transferOut(wallet1.getTransaction())
                .fromWalletBalance(wallet1.getWallet().getBalance())
                .toWalletBalance(wallet2.getWallet().getBalance())
                .build();
    }
}
