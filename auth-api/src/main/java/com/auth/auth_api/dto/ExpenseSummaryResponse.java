package com.auth.auth_api.dto;

public class ExpenseSummaryResponse {

    private Double totalIncome;
    private Double totalExpense;
    private Double balance;
    private int transactionCount;

    public ExpenseSummaryResponse() {
        this.totalIncome = 0.0;
        this.totalExpense = 0.0;
        this.balance = 0.0;
        this.transactionCount = 0;
    }

    public ExpenseSummaryResponse(Double totalIncome, Double totalExpense, Double balance, int transactionCount) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.transactionCount = transactionCount;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(Double totalExpense) {
        this.totalExpense = totalExpense;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }
}
