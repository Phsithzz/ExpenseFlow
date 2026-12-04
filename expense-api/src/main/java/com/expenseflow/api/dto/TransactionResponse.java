package com.expenseflow.api.dto;

import com.expenseflow.api.entity.Transaction;
import com.expenseflow.api.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, String title, BigDecimal amount, TransactionType type, String category,
                                  LocalDate transactionDate, String note, LocalDateTime createdAt) {

    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getTitle(), t.getAmount(), t.getType(), t.getCategory(),
                t.getTransactionDate(), t.getNote(), t.getCreatedAt());
    }
}
