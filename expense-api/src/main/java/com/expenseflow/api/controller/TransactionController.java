package com.expenseflow.api.controller;

import com.expenseflow.api.dto.ApiResponse;
import com.expenseflow.api.dto.ExpenseSummaryResponse;
import com.expenseflow.api.dto.TransactionRequest;
import com.expenseflow.api.dto.TransactionResponse;
import com.expenseflow.api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** The owner is always auth.getName(), the email inside the verified token. */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ApiResponse<List<TransactionResponse>> list(Authentication auth) {
        return ApiResponse.ok("Transactions", transactionService.list(auth.getName()));
    }

    @GetMapping("/summary")
    public ApiResponse<ExpenseSummaryResponse> summary(Authentication auth) {
        return ApiResponse.ok("Summary", transactionService.summary(auth.getName()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> create(@Valid @RequestBody TransactionRequest request,
                                                                   Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Transaction recorded", transactionService.create(auth.getName(), request)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Authentication auth) {
        transactionService.delete(auth.getName(), id);
        return ApiResponse.ok("Transaction deleted", null);
    }
}
