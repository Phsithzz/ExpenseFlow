import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/auth.models';
import { ExpenseSummary, Transaction, TransactionRequest } from '../models/transaction.models';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8082/api/transactions';

  getTransactions(userEmail: string): Observable<ApiResponse<Transaction[]>> {
    const params = new HttpParams().set('userEmail', userEmail);
    return this.http.get<ApiResponse<Transaction[]>>(this.baseUrl, { params });
  }

  getSummary(userEmail: string): Observable<ApiResponse<ExpenseSummary>> {
    const params = new HttpParams().set('userEmail', userEmail);
    return this.http.get<ApiResponse<ExpenseSummary>>(`${this.baseUrl}/summary`, { params });
  }

  createTransaction(request: TransactionRequest): Observable<ApiResponse<Transaction>> {
    return this.http.post<ApiResponse<Transaction>>(this.baseUrl, request);
  }

  deleteTransaction(id: number, userEmail: string): Observable<ApiResponse<void>> {
    const params = new HttpParams().set('userEmail', userEmail);
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`, { params });
  }
}
