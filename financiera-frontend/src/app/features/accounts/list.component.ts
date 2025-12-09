import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
 

interface AccountDto { id: number; titular: string; saldo: number; tipoCuenta: string; }

@Component({
  selector: 'app-account-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatListModule, MatIconModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSelectModule, MatSnackBarModule],
  template: `
    <div style="display:flex;justify-content:center;margin-top:1rem;">
      <mat-card style="max-width:800px;width:100%;">
        <mat-card-header>
          <mat-card-title>Cuentas</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="createForm" (ngSubmit)="crear()" style="display:flex;gap:12px;flex-wrap:wrap;margin-bottom:12px;align-items:flex-end;">
            <mat-form-field appearance="outline" style="flex:1 1 200px;">
              <mat-label>Titular</mat-label>
              <input matInput formControlName="titular" [disabled]="creating" />
            </mat-form-field>
            <mat-form-field appearance="outline" style="flex:1 1 160px;">
              <mat-label>Saldo inicial</mat-label>
              <input matInput type="number" step="0.01" formControlName="saldo" [disabled]="creating" />
            </mat-form-field>
            <mat-form-field appearance="outline" style="flex:1 1 160px;">
              <mat-label>Tipo de cuenta</mat-label>
              <mat-select formControlName="tipoCuenta" [disabled]="creating">
                <mat-option value="ESTANDAR">Estandar</mat-option>
                <mat-option value="PREMIUM">Premium</mat-option>
              </mat-select>
            </mat-form-field>
            <button mat-raised-button color="primary" type="submit" [disabled]="createForm.invalid || creating">Crear</button>
            <mat-progress-spinner *ngIf="creating" diameter="20" mode="indeterminate"></mat-progress-spinner>
          </form>
          <div *ngIf="loading" style="display:flex;justify-content:center;">
            <mat-progress-spinner diameter="28" mode="indeterminate"></mat-progress-spinner>
          </div>
          <mat-nav-list *ngIf="!loading">
            <a mat-list-item *ngFor="let c of cuentas" (click)="open(c.id)" style="cursor:pointer;">
              <mat-icon matListItemIcon fontSet="material-icons-outlined">account_balance</mat-icon>
              <div matListItemTitle>{{c.titular}} ({{c.tipoCuenta}})</div>
              <div matListItemLine>Id: {{c.id}} • Saldo: {{c.saldo | number:'1.2-2'}}</div>
            </a>
          </mat-nav-list>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class AccountListComponent {
  cuentas: AccountDto[] = [];
  loading = true;
  createForm = this.fb.group({ titular: ['', Validators.required], saldo: [0, [Validators.required, Validators.min(0.01)]], tipoCuenta: ['ESTANDAR', Validators.required] });
  creating = false;
  constructor(private http: HttpClient, private router: Router, private fb: FormBuilder, private snack: MatSnackBar) {
    this.load();
  }
  load() {
    this.http.get<AccountDto[]>(`${environment.gatewayBaseUrl}/acc/api/v1/cuentas`).subscribe({ next: r => { this.cuentas = r; this.loading = false; }, error: () => { this.loading = false; } });
  }
  open(id: number) { this.router.navigate(['/accounts', id]); }
  crear() {
    if (this.createForm.invalid) return;
    this.creating = true;
    const body = { titular: this.createForm.value.titular, saldo: Number(this.createForm.value.saldo), tipoCuenta: this.createForm.value.tipoCuenta } as any;
    this.http.post<AccountDto>(`${environment.gatewayBaseUrl}/acc/api/v1/cuentas`, body).subscribe({
      next: () => { this.snack.open('Cuenta creada', 'Cerrar', { duration: 3000 }); this.creating = false; this.loading = true; this.load(); },
      error: () => { this.snack.open('Error al crear cuenta', 'Cerrar', { duration: 3000 }); this.creating = false; }
    });
  }
}