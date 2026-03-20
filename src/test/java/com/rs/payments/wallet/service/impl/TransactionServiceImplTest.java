package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.exception.BadRequestException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.responseDto.WalletTransactionResponse;
import com.rs.payments.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void shouldTransferFundsSuccessfully() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();

        FundTransferRequest request = FundTransferRequest.builder()
                .fromWalletId(fromId)
                .toWalletId(toId)
                .amount(new BigDecimal("50.00"))
                .description("test")
                .build();

        Wallet fromWallet = new Wallet();
        fromWallet.setBalance(new BigDecimal("50.00"));

        Wallet toWallet = new Wallet();
        toWallet.setBalance(new BigDecimal("150.00"));

        Transaction txOut = new Transaction();
        Transaction txIn = new Transaction();
        WalletTransactionResponse withdrawRes = WalletTransactionResponse.builder()
                .wallet(fromWallet)
                .transaction(txOut)
                .build();
        WalletTransactionResponse depositRes = WalletTransactionResponse.builder()
                .wallet(toWallet)
                .transaction(txIn)
                .build();

        when(walletService.withdrawWithTransaction(any(TransactionRequest.class), eq(fromId), eq(true)))
                .thenReturn(withdrawRes);
        when(walletService.depositWithTransaction(any(TransactionRequest.class), eq(toId), eq(true)))
                .thenReturn(depositRes);

        FundsTransferResponse response = transactionService.transferFunds(request);

        assertNotNull(response);
        assertEquals(fromId, response.getFromWalletId());
        assertEquals(toId, response.getToWalletId());
        assertEquals(0, response.getAmount().compareTo(new BigDecimal("50.00")));

        verify(walletService).withdrawWithTransaction(any(), eq(fromId), eq(true));
        verify(walletService).depositWithTransaction(any(), eq(toId), eq(true));
    }

    @Test
    void shouldThrowWhenRequestInvalid() {
        FundTransferRequest request = new FundTransferRequest(); // empty

        assertThrows(BadRequestException.class,
                () -> transactionService.transferFunds(request));

        verify(walletService, never()).withdrawWithTransaction(any(), any(), anyBoolean());
    }


    @Test
    void shouldThrowWhenAmountInvalid() {
        FundTransferRequest request = FundTransferRequest.builder()
                .fromWalletId(UUID.randomUUID())
                .toWalletId(UUID.randomUUID())
                .amount(BigDecimal.ZERO)
                .build();

        assertThrows(BadRequestException.class,
                () -> transactionService.transferFunds(request));
    }
}