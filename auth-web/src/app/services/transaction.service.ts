import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/auth.models';
import { ExpenseSummary, Transaction, TransactionRequest } from '../models/transaction.models';
import { environment } from '../../environments/environment';

/** The API works out whose data it is from the token; no email is ever sent. */
@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/transactions`;

  getTransactions(): Observable<ApiResponse<Transaction[]>> {
    return this.http.get<ApiResponse<Transaction[]>>(this.baseUrl);
  }

  getSummary(): Observable<ApiResponse<ExpenseSummary>> {
    return this.http.get<ApiResponse<ExpenseSummary>>(`${this.baseUrl}/summary`);
  }

  createTransaction(request: TransactionRequest): Observable<ApiResponse<Transaction>> {
    return this.http.post<ApiResponse<Transaction>>(this.baseUrl, request);
  }

  deleteTransaction(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`);
  }
}
