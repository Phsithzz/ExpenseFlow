import { PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Pages behind sign-in. A signed-out or expired visitor is sent to /login. */
export const authGuard: CanActivateFn = () => {
  // On the server there is no stored session; the browser runs the check after hydration.
  if (!isPlatformBrowser(inject(PLATFORM_ID))) return true;
  return inject(AuthService).isLoggedIn() ? true : inject(Router).createUrlTree(['/login']);
};
