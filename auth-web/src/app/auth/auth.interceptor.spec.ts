import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';
import { environment } from '../../environments/environment';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => backend.verify());

  it('attaches the bearer token to API calls', () => {
    auth.startSession({ token: 'abc', expiresIn: 3600, email: 'ann@example.com', name: 'Ann' });
    http.get(`${environment.apiUrl}/transactions`).subscribe();
    const req = backend.expectOne(`${environment.apiUrl}/transactions`);
    expect(req.request.headers.get('Authorization')).toBe('Bearer abc');
    req.flush({});
  });

  it('never sends the token to other hosts', () => {
    auth.startSession({ token: 'abc', expiresIn: 3600, email: 'ann@example.com', name: 'Ann' });
    http.get('https://example.org/data').subscribe();
    const req = backend.expectOne('https://example.org/data');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('signs out and goes to the login page on 401', () => {
    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    auth.startSession({ token: 'stale', expiresIn: 3600, email: 'ann@example.com', name: 'Ann' });
    http.get(`${environment.apiUrl}/transactions`).subscribe({ error: () => undefined });
    backend.expectOne(`${environment.apiUrl}/transactions`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(auth.isLoggedIn()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
