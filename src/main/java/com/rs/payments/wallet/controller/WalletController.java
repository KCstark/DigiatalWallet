package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.requestDto.CreateWalletRequest;
import com.rs.payments.wallet.requestDto.TransactionRequest;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.responseDto.WalletResponse;
import com.rs.payments.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/wallets")
@Tag(name = "Wallet Management", description = "APIs for managing user wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @Operation(
            summary = "Create a new wallet for a user",
            description = "Creates a new wallet for the specified user ID with a zero balance.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Wallet created successfully",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "User not found"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "User already have a wallet"
                    )
            }
    )
    @PostMapping
    public ResponseEntity<Wallet> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        Wallet wallet = walletService.createWalletForUser(request.getUserId());
        return new ResponseEntity<>(wallet, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Creates a transaction for depositing amount in wallet",
            description = "Creates a new transaction for depositing amount in wallet specified by walletId only when amount > 0.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Transaction created successfully",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid transaction amount"
                    )
            }
    )
    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<Wallet> depositAmountInWallet(@Valid @RequestBody TransactionRequest request,
                                                        @PathVariable("walletId") UUID walletId) {
        Wallet wallet = walletService.depositAmountInWallet(request,walletId,false);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }
    @Operation(
            summary = "Creates a transaction for withdrawing amount from wallet",
            description = "Creates a new transaction for withdrawing amount for wallet specified by walletId only when amount > 0 and wallet have sufficient balance.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Transaction created successfully",
                            content = @Content(schema = @Schema(implementation = Wallet.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid transaction amount or insufficient funds"
                    )
            }
    )
    @PostMapping("/{walletId}/withdraw")
    public ResponseEntity<Wallet> withdrawAmountInWallet(@Valid @RequestBody TransactionRequest request,
                                                        @PathVariable("walletId") UUID walletId) {
        Wallet wallet = walletService.withdrawAmountFromWallet(request,walletId,false);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    // - GET /wallets/{id}/balance returns current balance.
    @GetMapping("/{walletId}/balance")
    @Operation(
            summary = "Returns the current balance of the wallet",
            description = "Returns the current balance of the wallet using the walletId",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved the balance",
                            content = @Content(schema = @Schema(implementation = WalletResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Wallet not found"
                    )
            }
    )
    public ResponseEntity<WalletResponse> getBalanceInWallet(@PathVariable("walletId") UUID walletId) {
        WalletResponse wallet = walletService.getWalletBalance(walletId);
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }
}