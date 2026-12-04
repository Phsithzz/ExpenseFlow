package com.expenseflow.api.dto;

import com.expenseflow.api.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** No owner field: the owner is always the signed-in user from the token. */
public record TransactionRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal amount,
        @NotNull TransactionType type,
        @Size(max = 50) String category,
        @PastOrPresent LocalDate transactionDate,
        @Size(max = 255) String note) {
}
