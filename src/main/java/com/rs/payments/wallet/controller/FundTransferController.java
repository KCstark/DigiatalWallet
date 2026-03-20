package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
@Tag(name = "Funds Transfer", description = "APIs for managing funds transfer")
public class FundTransferController {
    @Autowired
    private TransactionService transactionService;

    @Operation(
            summary = "Transfer funds between wallets",
            description = "Transfer funds between wallets specified by walletFrom and walletTo only when amount > 0 and walletFrom have sufficient balance.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Transfer done successfully",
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
    @PostMapping
    public ResponseEntity<FundsTransferResponse> transferFunds(@Valid @RequestBody FundTransferRequest request) {
        return new ResponseEntity<>(transactionService.transferFunds(request), HttpStatus.OK);
    }
}
