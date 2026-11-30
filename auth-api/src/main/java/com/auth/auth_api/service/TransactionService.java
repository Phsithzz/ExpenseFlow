package com.auth.auth_api.service;

import com.auth.auth_api.dto.ExpenseSummaryResponse;
import com.auth.auth_api.dto.TransactionRequest;
import com.auth.auth_api.entity.Transaction;
import com.auth.auth_api.repository.TransactionRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepo transactionRepo;

    public TransactionService(TransactionRepo transactionRepo) {
        this.transactionRepo = transactionRepo;
    }

    public Transaction createTransaction(TransactionRequest req) {
        if (req.getAmount() == null || req.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        if (req.getTitle() == null || req.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }

        Transaction transaction = new Transaction(
                req.getTitle().trim(),
                req.getAmount(),
                req.getType() != null ? req.getType().toUpperCase() : "EXPENSE",
                req.getCategory() != null ? req.getCategory() : "Other",
                req.getTransactionDate(),
                req.getNote(),
                req.getUserEmail()
        );

        return transactionRepo.save(transaction);
    }

    public List<Transaction> getTransactionsByUser(String userEmail) {
        return transactionRepo.findByUserEmailOrderByTransactionDateDescCreatedAtDesc(userEmail);
    }

    public boolean deleteTransaction(Long id, String userEmail) {
        return transactionRepo.findByIdAndUserEmail(id, userEmail)
                .map(t -> {
                    transactionRepo.delete(t);
                    return true;
                })
                .orElse(false);
    }

    public ExpenseSummaryResponse getSummary(String userEmail) {
        List<Transaction> transactions = transactionRepo.findByUserEmailOrderByTransactionDateDescCreatedAtDesc(userEmail);

        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction t : transactions) {
            if ("INCOME".equalsIgnoreCase(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
            }
        }

        double balance = totalIncome - totalExpense;
        return new ExpenseSummaryResponse(totalIncome, totalExpense, balance, transactions.size());
    }
}
