package com.rs.payments.wallet.service;

import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;

public interface TransactionService {
    public FundsTransferResponse transferFunds(FundTransferRequest request);
}
