package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.exception.BadRequestException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.responseDto.WalletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    @DisplayName("Should create wallet for existing user")
    void shouldCreateWalletForExistingUser() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        Wallet result = walletService.createWalletForUser(userId);

        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getBalance());

        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> walletService.createWalletForUser(userId));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should deposit amount successfully")
    void shouldDepositAmount() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("100.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("50.00"));
        request.setDescription("deposit");

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any())).thenReturn(wallet);
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Wallet result = walletService.depositAmountInWallet(request, walletId, false);

        assertEquals(0, result.getBalance().compareTo(new BigDecimal("150.00")));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Should throw exception for invalid deposit amount")
    void shouldThrowForInvalidDepositAmount() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.ZERO);

        TransactionRequest request = new TransactionRequest();
        request.setAmount(BigDecimal.ZERO);

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        assertThrows(BadRequestException.class,
                () -> walletService.depositAmountInWallet(request, walletId, false));
    }

    @Test
    @DisplayName("Should throw when wallet not found for deposit")
    void shouldThrowWhenWalletNotFoundDeposit() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("10"));

        assertThrows(ResourceNotFoundException.class,
                () -> walletService.depositAmountInWallet(request, walletId, false));
    }

    @Test
    @DisplayName("Should withdraw amount successfully")
    void shouldWithdrawAmount() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("100.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("40.00"));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any())).thenReturn(wallet);
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Wallet result = walletService.withdrawAmountFromWallet(request, walletId, false);

        assertEquals(0, result.getBalance().compareTo(new BigDecimal("60.00")));
    }

    @Test
    @DisplayName("Should throw when insufficient balance")
    void shouldThrowWhenInsufficientBalance() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("10.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("50.00"));

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        assertThrows(BadRequestException.class,
                () -> walletService.withdrawAmountFromWallet(request, walletId, false));
    }

    @Test
    @DisplayName("Should throw for invalid withdraw amount")
    void shouldThrowForInvalidWithdrawAmount() {
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("100.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(BigDecimal.ZERO);

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        assertThrows(BadRequestException.class,
                () -> walletService.withdrawAmountFromWallet(request, walletId, false));
    }
    @Test
    @DisplayName("Should return wallet balance")
    void shouldReturnWalletBalance() {
        UUID walletId = UUID.randomUUID();

        User user = new User();
        user.setId(UUID.randomUUID());

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("200.00"));
        wallet.setUser(user);

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        WalletResponse response = walletService.getWalletBalance(walletId);

        assertEquals(walletId, response.getWalletId());
        assertEquals(0, response.getBalance().compareTo(new BigDecimal("200.00")));
    }
    @Test
    @DisplayName("Should throw when wallet not found for balance")
    void shouldThrowWhenWalletNotFoundForBalance() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> walletService.getWalletBalance(walletId));
    }
}
