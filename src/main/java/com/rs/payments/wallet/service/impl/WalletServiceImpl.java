package com.rs.payments.wallet.service.impl;

import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.exception.BadRequestException;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.TransactionType;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import com.rs.payments.wallet.responseDto.WalletResponse;
import com.rs.payments.wallet.responseDto.WalletTransactionResponse;
import com.rs.payments.wallet.service.WalletService;

import java.util.UUID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public Wallet createWalletForUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getWallet() != null) {
            throw new BadRequestException("User already has a wallet");
        }

        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setUser(user);
        user.setWallet(wallet);

        user = userRepository.save(user); // Cascade saves wallet
        return user.getWallet();
    }

    @Override
    @Transactional
    public Wallet depositAmountInWallet(TransactionRequest request, UUID walletId, boolean transfer) {
       return depositWithTransaction(request,walletId,transfer).getWallet();
    }

    @Override
    @Transactional
    public Wallet withdrawAmountFromWallet(TransactionRequest request, UUID walletId, boolean transfer) {
        return withdrawWithTransaction(request,walletId,transfer).getWallet();
    }

    @Override
    public WalletTransactionResponse depositWithTransaction(TransactionRequest request, UUID walletId, boolean transfer){
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be positive");
        }

        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        wallet = walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setAmount(request.getAmount());
        tx.setType(transfer ? TransactionType.TRANSFER_IN : TransactionType.DEPOSIT);
        tx.setDescription(request.getDescription());
        return WalletTransactionResponse.builder()
                .transaction(transactionRepository.save(tx))
                .wallet(wallet)
                .build();
    }
    @Override
    public WalletTransactionResponse withdrawWithTransaction(TransactionRequest request, UUID walletId, boolean transfer){
        Wallet wallet=walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be positive");
        }
        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }
        wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        wallet = walletRepository.save(wallet);
        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setAmount(request.getAmount());
        tx.setDescription(request.getDescription());
        tx.setType(transfer? TransactionType.TRANSFER_OUT : TransactionType.WITHDRAWAL);
        return WalletTransactionResponse.builder()
                .transaction(transactionRepository.save(tx))
                .wallet(wallet)
                .build();
    }

    @Override
    public WalletResponse getWalletBalance(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        return WalletResponse.builder()
                .balance(wallet.getBalance())
                .walletId(wallet.getId())
                .userId(wallet.getUser().getId())
                .build();
    }
}