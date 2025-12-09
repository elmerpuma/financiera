import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { finalize } from 'rxjs/operators';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSnackBarModule, MatProgressSpinnerModule],
  template: `
    <div style="display:flex;justify-content:center;margin-top:2rem;">
      <mat-card style="max-width:400px;width:100%;">
        <mat-card-header>
          <mat-card-title>Login</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="login()">
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Usuario</mat-label>
              <input matInput formControlName="username" [disabled]="loading" />
              <mat-error *ngIf="form.controls.username.touched && form.controls.username.hasError('required')">Requerido</mat-error>
              <mat-hint align="start">Ingresa tu usuario</mat-hint>
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Contraseña</mat-label>
              <input matInput type="password" formControlName="password" [disabled]="loading" />
              <mat-error *ngIf="form.controls.password.touched && form.controls.password.hasError('required')">Requerida</mat-error>
              <mat-hint align="start">No compartas tu contraseña</mat-hint>
            </mat-form-field>
            <div style="display:flex;align-items:center;gap:8px;">
              <button mat-raised-button color="primary" type="submit" [disabled]="form.invalid || loading">Entrar</button>
              <mat-progress-spinner *ngIf="loading" diameter="22" mode="indeterminate"></mat-progress-spinner>
            </div>
            <div *ngIf="error" style="color:#d32f2f;margin-top:8px;">{{error}}</div>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class LoginComponent {
  form = this.fb.group({ username: ['', Validators.required], password: ['', Validators.required] });
  loading = false;
  error = '';
  constructor(private fb: FormBuilder, private http: HttpClient, private router: Router, private snack: MatSnackBar) {}
  login() {
    if (this.form.invalid) return;
    this.loading = true; this.error = '';
    this.http.post<{token:string}>(`${environment.gatewayBaseUrl}/auth/login`, this.form.value)
      .pipe(finalize(() => { this.loading = false; }))
      .subscribe({
        next: (resp) => { sessionStorage.setItem('token', resp.token); this.snack.open('Inicio de sesión exitoso', 'Cerrar', { duration: 3000 }); this.router.navigateByUrl('/accounts'); },
        error: (e) => { this.error = 'Credenciales inválidas'; this.snack.open('Error de autenticación', 'Cerrar', { duration: 3000 }); }
      });
  }
}