package com.rs.payments.wallet.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Schema(description = "Transaction entity")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    @Schema(description = "Unique identifier of the transaction", example = "b1f8e321-7c9b-46e2-8d1a-4f5a6b7c8d9e")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "wallet_id", nullable = false)
    @Schema(description = "Wallet associated with the transaction")
    @JsonIgnore
    private Wallet wallet;

    @Schema(description = "Amount of the transaction", example = "50.00")
    @Column(nullable = false, precision = 19, scale = 2)
    @Positive
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Type of the transaction (DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT)")
    private TransactionType type;//DEPOSIT,WITHDRAWAL,TRANSFER_IN,TRANSFER_OUT

    @Schema(description = "Timestamp of when the transaction occurred")
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime timestamp=LocalDateTime.now();

    @Schema(description = "Description of the transaction", example = "Payment for services")
    private String description;
}