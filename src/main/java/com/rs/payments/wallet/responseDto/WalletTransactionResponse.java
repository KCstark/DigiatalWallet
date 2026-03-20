package com.rs.payments.wallet.responseDto;

import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.Wallet;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Response returned after successful transactions in wallet")
public class WalletTransactionResponse {
    @Schema(description = "Wallet object")
    private Wallet wallet;
    @Schema(description = "Transaction object")
    private Transaction transaction;
}
