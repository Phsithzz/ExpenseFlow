package com.auth.auth_api.controller;

import com.auth.auth_api.dto.ApiResponse;
import com.auth.auth_api.dto.ExpenseSummaryResponse;
import com.auth.auth_api.dto.TransactionRequest;
import com.auth.auth_api.entity.Transaction;
import com.auth.auth_api.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactions(@RequestParam String userEmail) {
        List<Transaction> list = transactionService.getTransactionsByUser(userEmail);
        return ResponseEntity.ok(new ApiResponse<>(true, "Transactions retrieved", list));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ExpenseSummaryResponse>> getSummary(@RequestParam String userEmail) {
        ExpenseSummaryResponse summary = transactionService.getSummary(userEmail);
        return ResponseEntity.ok(new ApiResponse<>(true, "Summary retrieved", summary));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Transaction>> createTransaction(@RequestBody TransactionRequest request) {
        try {
            Transaction created = transactionService.createTransaction(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Transaction recorded", created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id, @RequestParam String userEmail) {
        boolean deleted = transactionService.deleteTransaction(id, userEmail);
        if (deleted) {
            return ResponseEntity.ok(new ApiResponse<>(true, "Transaction deleted", null));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, "Transaction not found or unauthorized", null));
        }
    }
}
