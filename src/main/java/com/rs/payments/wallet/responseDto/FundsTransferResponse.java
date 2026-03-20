package com.rs.payments.wallet.responseDto;

import com.rs.payments.wallet.model.Transaction;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "Response returned after a successful fund transfer")
public class FundsTransferResponse {

    @Schema(description = "Amount of the transaction", example = "50.00")
    private BigDecimal amount;

    @Schema(description = "ID of the wallet sending funds", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID fromWalletId;

    @Schema(description = "Updated balance of the sender wallet", example = "50.00")
    private BigDecimal fromWalletBalance;

    @Schema(description = "ID of the wallet receiving funds", example = "660e8400-e29b-41d4-a716-446655440001")
    private UUID toWalletId;

    @Schema(description = "Updated balance of the receiver wallet", example = "150.00")
    private BigDecimal toWalletBalance;

    @Schema(description = "Timestamp of the transaction", example = "2023-01-01T00:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Transaction record for the outgoing transfer")
    private Transaction transferOut;

    @Schema(description = "Transaction record for the incoming transfer")
    private Transaction transferIn;

    @Schema(description = "Description of the transaction", example = "Payment for services")
    private String description;
}
