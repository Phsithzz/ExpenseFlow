import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { TransactionService } from '../../services/transaction.service';
import { ExpenseSummary, Transaction, TransactionRequest } from '../../models/transaction.models';

@Component({
  imports: [CommonModule, ReactiveFormsModule],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly txService = inject(TransactionService);
  private readonly router = inject(Router);

  currentUser = this.authService.currentUser;

  transactions = signal<Transaction[]>([]);
  summary = signal<ExpenseSummary>({
    totalIncome: 0,
    totalExpense: 0,
    balance: 0,
    transactionCount: 0
  });

  filterType = signal<'ALL' | 'INCOME' | 'EXPENSE'>('ALL');
  showAddModal = signal(false);
  submitting = signal(false);
  loading = signal(true);
  errorMessage = signal('');

  categories = [
    'Food & Dining',
    'Transportation',
    'Shopping',
    'Entertainment',
    'Bills & Utilities',
    'Salary & Income',
    'Investment',
    'Health',
    'Other'
  ];

  txForm = new FormGroup({
    title: new FormControl('', [Validators.required]),
    amount: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
    type: new FormControl<'EXPENSE' | 'INCOME'>('EXPENSE', [Validators.required]),
    category: new FormControl('Food & Dining', [Validators.required]),
    transactionDate: new FormControl(new Date().toISOString().substring(0, 10), [Validators.required]),
    note: new FormControl('')
  });

  filteredTransactions = computed(() => {
    const filter = this.filterType();
    const list = this.transactions();
    if (filter === 'ALL') return list;
    return list.filter(t => t.type === filter);
  });

  ngOnInit(): void {
    const user = this.currentUser();
    if (!user) {
      this.router.navigate(['/login']);
      return;
    }
    this.loadData();
  }

  loadData(): void {
    const user = this.currentUser();
    if (!user) return;

    this.loading.set(true);
    this.txService.getTransactions(user.email).subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.transactions.set(res.data);
        }
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });

    this.txService.getSummary(user.email).subscribe({
      next: (res) => {
        if (res.success && res.data) {
          this.summary.set(res.data);
        }
      }
    });
  }

  openAddModal(): void {
    this.txForm.reset({
      title: '',
      amount: null,
      type: 'EXPENSE',
      category: 'Food & Dining',
      transactionDate: new Date().toISOString().substring(0, 10),
      note: ''
    });
    this.errorMessage.set('');
    this.showAddModal.set(true);
  }

  closeAddModal(): void {
    this.showAddModal.set(false);
  }

  onSubmitTx(): void {
    if (this.txForm.invalid) {
      this.txForm.markAllAsTouched();
      return;
    }

    const user = this.currentUser();
    if (!user) return;

    this.submitting.set(true);
    this.errorMessage.set('');

    const formVal = this.txForm.value;
    const req: TransactionRequest = {
      title: formVal.title!,
      amount: Number(formVal.amount!),
      type: formVal.type!,
      category: formVal.category!,
      transactionDate: formVal.transactionDate!,
      note: formVal.note || undefined,
      userEmail: user.email
    };

    this.txService.createTransaction(req).subscribe({
      next: (res) => {
        this.submitting.set(false);
        if (res.success) {
          this.closeAddModal();
          this.loadData();
        } else {
          this.errorMessage.set(res.message || 'Failed to save transaction');
        }
      },
      error: (err) => {
        this.submitting.set(false);
        this.errorMessage.set(err.error?.message || 'Server error occurred');
      }
    });
  }

  onDelete(id: number | undefined): void {
    if (!id) return;
    const user = this.currentUser();
    if (!user) return;

    if (!confirm('Are you sure you want to delete this transaction?')) return;

    this.txService.deleteTransaction(id, user.email).subscribe({
      next: () => {
        this.loadData();
      }
    });
  }

  onLogout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
