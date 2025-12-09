import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'accounts', pathMatch: 'full' },
  { path: 'auth', loadComponent: () => import('./features/auth/login.component').then(m => m.LoginComponent) },
  { path: 'accounts', canActivate: [authGuard], loadComponent: () => import('./features/accounts/list.component').then(m => m.AccountListComponent) },
  { path: 'accounts/:id', canActivate: [authGuard], loadComponent: () => import('./features/accounts/detail.component').then(m => m.AccountDetailComponent) },
  { path: 'transfer', canActivate: [authGuard], loadComponent: () => import('./features/transactions/transfer.component').then(m => m.TransferComponent) }
];
