package com.expenseflow.api.dto;

import java.math.BigDecimal;

/** Money is BigDecimal end to end: 0.10 + 0.20 must be 0.30, not 0.30000000000000004. */
public record ExpenseSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance,
                                     int transactionCount) {
}
