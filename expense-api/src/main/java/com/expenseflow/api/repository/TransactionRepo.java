package com.expenseflow.api.repository;

import com.expenseflow.api.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepo extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserEmailOrderByTransactionDateDescCreatedAtDesc(String userEmail);

    List<Transaction> findByUserEmailAndTypeOrderByTransactionDateDesc(String userEmail, String type);

    Optional<Transaction> findByIdAndUserEmail(Long id, String userEmail);
}
