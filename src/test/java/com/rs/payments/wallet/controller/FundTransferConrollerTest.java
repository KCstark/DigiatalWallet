package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.requestDto.FundTransferRequest;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.service.TransactionService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundTransferControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private FundTransferController controller;

    @Test
    @DisplayName("Should transfer funds successfully")
    void shouldTransferFunds() {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();

        FundTransferRequest request = FundTransferRequest.builder()
                .fromWalletId(fromId)
                .toWalletId(toId)
                .amount(new BigDecimal("50.00"))
                .description("test transfer")
                .build();

        FundsTransferResponse responseObj = FundsTransferResponse.builder()
                .fromWalletId(fromId)
                .toWalletId(toId)
                .amount(new BigDecimal("50.00"))
                .fromWalletBalance(new BigDecimal("50.00"))
                .toWalletBalance(new BigDecimal("150.00"))
                .build();

        when(transactionService.transferFunds(request)).thenReturn(responseObj);

        ResponseEntity<FundsTransferResponse> response =
                controller.transferFunds(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(responseObj, response.getBody());

        verify(transactionService).transferFunds(request);
    }

    @Test
    @DisplayName("Should throw exception when transfer fails")
    void shouldThrowExceptionOnFailure() {
        FundTransferRequest request = FundTransferRequest.builder()
                .fromWalletId(UUID.randomUUID())
                .toWalletId(UUID.randomUUID())
                .amount(new BigDecimal("1000.00"))
                .build();

        when(transactionService.transferFunds(request))
                .thenThrow(new RuntimeException("Insufficient balance"));

        assertThrows(RuntimeException.class, () ->
                controller.transferFunds(request)
        );

        verify(transactionService).transferFunds(request);
    }
}