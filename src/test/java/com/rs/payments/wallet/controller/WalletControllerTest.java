package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.requestDto.CreateWalletRequest;
import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.responseDto.WalletResponse;
import com.rs.payments.wallet.service.WalletService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private WalletController walletController;

    @Test
    @DisplayName("Should create wallet")
    void shouldCreateWallet() {
        UUID userId = UUID.randomUUID();
        UUID walletId = UUID.randomUUID();
        CreateWalletRequest request = new CreateWalletRequest();
        request.setUserId(userId);

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.ZERO);

        when(walletService.createWalletForUser(userId)).thenReturn(wallet);

        ResponseEntity<Wallet> response = walletController.createWallet(request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(wallet, response.getBody());
        verify(walletService).createWalletForUser(userId);
    }

    @Test
    @DisplayName("Should deposit amount into wallet")
    void shouldDepositAmount() {
        UUID walletId = UUID.randomUUID();

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("50.00"));

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("50.00"));

        when(walletService.depositAmountInWallet(request, walletId, false))
                .thenReturn(wallet);

        ResponseEntity<Wallet> response =
                walletController.depositAmountInWallet(request, walletId);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(wallet, response.getBody());
        verify(walletService).depositAmountInWallet(request, walletId, false);
    }

    @Test
    @DisplayName("Should withdraw amount from wallet")
    void shouldWithdrawAmount() {
        UUID walletId = UUID.randomUUID();

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("30.00"));

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("70.00"));

        when(walletService.withdrawAmountFromWallet(request, walletId, false))
                .thenReturn(wallet);

        ResponseEntity<Wallet> response =
                walletController.withdrawAmountInWallet(request, walletId);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(wallet, response.getBody());
        verify(walletService).withdrawAmountFromWallet(request, walletId, false);
    }

    @Test
    @DisplayName("Should return wallet balance")
    void shouldGetWalletBalance() {
        UUID walletId = UUID.randomUUID();

        WalletResponse walletResponse = WalletResponse.builder()
                .walletId(walletId)
                .balance(new BigDecimal("100.00"))
                .userId(UUID.randomUUID())
                .build();

        when(walletService.getWalletBalance(walletId))
                .thenReturn(walletResponse);

        ResponseEntity<WalletResponse> response =
                walletController.getBalanceInWallet(walletId);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(walletResponse, response.getBody());
        verify(walletService).getWalletBalance(walletId);
    }
}