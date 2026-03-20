package com.rs.payments.wallet.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new transaction")
public class TransactionRequest {

    @NotNull
    @Positive
    @Schema(description = "Amount of the transaction", example = "50.00")
    private BigDecimal amount;

    @Schema(description = "Description of the transaction", example = "Payment for services")
    private String description;

}
