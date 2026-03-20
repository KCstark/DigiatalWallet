package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.service.TransactionService;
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
    // - POST /transfers with {fromWalletId, toWalletId, amount > 0} is atomic.
    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<FundsTransferResponse> transferFunds(@Valid @RequestBody FundTransferRequest request) {
        return new ResponseEntity<>(transactionService.transferFunds(request), HttpStatus.OK);
    }
}
