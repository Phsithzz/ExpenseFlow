import { Injectable, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { ApiResponse, AuthSession, LoginRequest, RegisterRequest, User } from '../models/auth.models';
import { environment } from '../../environments/environment';

interface StoredSession {
  token: string;
  expiresAt: number;
  user: User;
}

const STORAGE_KEY = 'expenseflow.session';

/** Holds the signed-in user's token. The token, not a stored email, is what the API trusts. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));
  private readonly baseUrl = `${environment.apiUrl}/auth`;
  private readonly session = signal<StoredSession | null>(this.restore());

  readonly currentUser = computed(() => this.session()?.user ?? null);

  login(credentials: LoginRequest): Observable<ApiResponse<AuthSession>> {
    return this.http.post<ApiResponse<AuthSession>>(`${this.baseUrl}/login`, credentials).pipe(
      tap((res) => {
        if (res.success && res.data) {
          this.startSession(res.data);
        }
      }),
    );
  }

  register(data: RegisterRequest): Observable<ApiResponse<User>> {
    return this.http.post<ApiResponse<User>>(`${this.baseUrl}/register`, data);
  }

  startSession(auth: AuthSession): void {
    const stored: StoredSession = {
      token: auth.token,
      expiresAt: Date.now() + auth.expiresIn * 1000,
      user: { email: auth.email, name: auth.name },
    };
    this.session.set(stored);
    if (this.isBrowser) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(stored));
    }
  }

  logout(): void {
    this.session.set(null);
    if (this.isBrowser) {
      localStorage.removeItem(STORAGE_KEY);
    }
  }

  /** The token while it is still valid; null once it has expired. */
  token(): string | null {
    const s = this.session();
    if (!s) return null;
    if (s.expiresAt <= Date.now()) {
      this.logout();
      return null;
    }
    return s.token;
  }

  isLoggedIn(): boolean {
    return this.token() !== null;
  }

  private restore(): StoredSession | null {
    if (!this.isBrowser) return null;
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? (JSON.parse(raw) as StoredSession) : null;
    } catch {
      localStorage.removeItem(STORAGE_KEY);
      return null;
    }
  }
}
