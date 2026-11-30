export interface Transaction {
  id?: number;
  title: string;
  amount: number;
  type: 'EXPENSE' | 'INCOME';
  category: string;
  transactionDate: string;
  note?: string;
  userEmail: string;
  createdAt?: string;
}

export interface TransactionRequest {
  title: string;
  amount: number;
  type: 'EXPENSE' | 'INCOME';
  category: string;
  transactionDate: string;
  note?: string;
  userEmail: string;
}

export interface ExpenseSummary {
  totalIncome: number;
  totalExpense: number;
  balance: number;
  transactionCount: number;
}
