import { TestBed } from '@angular/core/testing';
import { Router, UrlTree, provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('authGuard', () => {
  function run() {
    return TestBed.runInInjectionContext(() => authGuard({} as never, {} as never));
  }

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient()] });
  });

  it('sends a signed-out visitor to the login page', () => {
    const result = run();
    expect(result instanceof UrlTree).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/login');
  });

  it('lets a signed-in user through', () => {
    TestBed.inject(AuthService).startSession({ token: 't', expiresIn: 3600, email: 'ann@example.com', name: 'Ann' });
    expect(run()).toBe(true);
  });

  it('treats an expired session as signed out', () => {
    TestBed.inject(AuthService).startSession({ token: 't', expiresIn: -1, email: 'ann@example.com', name: 'Ann' });
    expect(run() instanceof UrlTree).toBe(true);
  });
});
