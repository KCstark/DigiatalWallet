package com.rs.payments.wallet.responseDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data@AllArgsConstructor
@Builder
@NoArgsConstructor
@Schema(description = "Response returned after a successful wallet creation")
public class WalletResponse {
    @Schema(description = "ID of the wallet", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID walletId;

    @Schema(description = "Balance of the wallet", example = "100.00")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Schema(description = "User ID associated with the wallet", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID userId;

}
