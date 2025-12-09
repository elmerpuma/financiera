import { CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import { Router } from '@angular/router';

export const authGuard: CanActivateFn = () => {
  const token = sessionStorage.getItem('token');
  if (token) return true;
  const router = inject(Router);
  router.navigateByUrl('/auth');
  return false;
};