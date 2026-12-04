package com.expenseflow.api.service;

import com.expenseflow.api.dto.ExpenseSummaryResponse;
import com.expenseflow.api.dto.TransactionRequest;
import com.expenseflow.api.dto.TransactionResponse;
import com.expenseflow.api.entity.Transaction;
import com.expenseflow.api.entity.TransactionType;
import com.expenseflow.api.repository.TransactionRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/** Every method takes the owner's email from the token; nothing here trusts an email from the request. */
@Service
public class TransactionService {

    private final TransactionRepo transactionRepo;

    public TransactionService(TransactionRepo transactionRepo) {
        this.transactionRepo = transactionRepo;
    }

    @Transactional
    public TransactionResponse create(String ownerEmail, TransactionRequest req) {
        String category = req.category() == null || req.category().isBlank() ? "Other" : req.category().trim();
        Transaction saved = transactionRepo.save(new Transaction(req.title().trim(), req.amount(), req.type(), category,
                req.transactionDate(), req.note(), ownerEmail));
        return TransactionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list(String ownerEmail) {
        return transactionRepo.findByUserEmailOrderByTransactionDateDescCreatedAtDesc(ownerEmail).stream()
                .map(TransactionResponse::from).toList();
    }

    /** Someone else's id answers the same as a missing one, so ids of other users are not revealed. */
    @Transactional
    public void delete(String ownerEmail, Long id) {
        Transaction t = transactionRepo.findByIdAndUserEmail(id, ownerEmail)
                .orElseThrow(() -> new NoSuchElementException("Transaction not found"));
        transactionRepo.delete(t);
    }

    @Transactional(readOnly = true)
    public ExpenseSummaryResponse summary(String ownerEmail) {
        List<Transaction> all = transactionRepo.findByUserEmailOrderByTransactionDateDescCreatedAtDesc(ownerEmail);
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (Transaction t : all) {
            if (t.getType() == TransactionType.INCOME) {
                income = income.add(t.getAmount());
            } else {
                expense = expense.add(t.getAmount());
            }
        }
        return new ExpenseSummaryResponse(income, expense, income.subtract(expense), all.size());
    }
}
