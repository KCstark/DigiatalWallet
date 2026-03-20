package com.rs.payments.wallet.requestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for fund transfer between wallets")
public class FundTransferRequest {
    @NotNull
    @Schema(description = "ID of the wallet from which the funds will be transferred", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID fromWalletId;
    @NotNull
    @Schema(description = "ID of the wallet to which the funds will be transferred", example = "456e4567-e89b-12d3-a456-426614174000")
    private UUID toWalletId;
    @NotNull
    @Positive
    @Schema(description = "Amount of the transaction", example = "50.00")
    private BigDecimal amount;
    @Schema(description = "Description of the transaction", example = "Transferring funds for services")
    private String description;
    @Schema(description = "Timestamp of the transaction", example = "2023-01-01T00:00:00")
    @Builder.Default
    private LocalDateTime createdAt=LocalDateTime.now();
}
