import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

interface TransactionDto { id:number; tipo:string; monto:number; comision:number; fechaHora:string; cuentaOrigenId:number; cuentaDestinoId:number; usuarioId:string; }
interface AccountDetailDto { id:number; saldo:number; titular:string; tipoCuenta:string; historial:TransactionDto[] }

@Component({
  selector: 'app-account-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatListModule, MatSnackBarModule, MatProgressSpinnerModule],
  template: `
    <div style="display:flex;justify-content:center;margin-top:1rem;">
      <mat-card style="max-width:800px;width:100%;">
        <mat-card-header>
          <mat-card-title style="display:flex;align-items:center;gap:8px;">
            Cuenta {{detalle?.id}} - {{detalle?.titular}}
            <mat-progress-spinner *ngIf="loadingDetail" diameter="20" mode="indeterminate"></mat-progress-spinner>
          </mat-card-title>
          <mat-card-subtitle>Saldo: {{detalle?.saldo | number:'1.2-2'}} ({{detalle?.tipoCuenta}})</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <div style="display:flex;gap:16px;flex-wrap:wrap;">
            <form [formGroup]="depositForm" (ngSubmit)="depositar()">
              <mat-form-field appearance="outline">
                <mat-label>Monto a depositar</mat-label>
                <input matInput type="number" step="0.01" formControlName="monto" [disabled]="loadingDeposit" />
                <mat-error *ngIf="depositForm.controls.monto.touched && depositForm.controls.monto.hasError('required')">Requerido</mat-error>
                <mat-error *ngIf="depositForm.controls.monto.touched && depositForm.controls.monto.hasError('min')">Debe ser mayor a 0</mat-error>
                <mat-hint align="start">Usa punto decimal, ej: 10.50</mat-hint>
              </mat-form-field>
              <div style="display:flex;align-items:center;gap:8px;">
                <button mat-raised-button color="primary" type="submit" [disabled]="depositForm.invalid || loadingDeposit">Depositar</button>
                <mat-progress-spinner *ngIf="loadingDeposit" diameter="20" mode="indeterminate"></mat-progress-spinner>
              </div>
            </form>
            <form [formGroup]="retirarForm" (ngSubmit)="retirar()">
              <mat-form-field appearance="outline">
                <mat-label>Monto a retirar</mat-label>
                <input matInput type="number" step="0.01" formControlName="monto" [disabled]="loadingWithdraw" />
                <mat-error *ngIf="retirarForm.controls.monto.touched && retirarForm.controls.monto.hasError('required')">Requerido</mat-error>
                <mat-error *ngIf="retirarForm.controls.monto.touched && retirarForm.controls.monto.hasError('min')">Debe ser mayor a 0</mat-error>
                <mat-hint align="start">Usa punto decimal, ej: 10.50</mat-hint>
              </mat-form-field>
              <div style="display:flex;align-items:center;gap:8px;">
                <button mat-raised-button color="warn" type="submit" [disabled]="retirarForm.invalid || loadingWithdraw">Retirar</button>
                <mat-progress-spinner *ngIf="loadingWithdraw" diameter="20" mode="indeterminate"></mat-progress-spinner>
              </div>
            </form>
          </div>
          <h3 style="margin-top:16px;">Historial</h3>
          <mat-list>
            <mat-list-item *ngFor="let t of detalle?.historial">
              <div matListItemTitle>{{t.tipo}} • {{t.monto | number:'1.2-2'}}</div>
              <div matListItemLine>{{t.fechaHora}} • usuario: {{t.usuarioId}}</div>
            </mat-list-item>
          </mat-list>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class AccountDetailComponent {
  id = Number(this.route.snapshot.paramMap.get('id'));
  detalle?: AccountDetailDto;
  depositForm = this.fb.group({ monto: [0, [Validators.required, Validators.min(0.01)]] });
  retirarForm = this.fb.group({ monto: [0, [Validators.required, Validators.min(0.01)]] });
  loadingDetail = true;
  loadingDeposit = false;
  loadingWithdraw = false;
  constructor(private route: ActivatedRoute, private http: HttpClient, private fb: FormBuilder, private snack: MatSnackBar) {
    this.load();
  }
  load() {
    this.loadingDetail = true;
    this.http.get<AccountDetailDto>(`${environment.gatewayBaseUrl}/tx/api/v1/cuentas/${this.id}`).subscribe({ next: r => { this.detalle = r; this.loadingDetail = false; }, error: () => { this.loadingDetail = false; } });
  }
  depositar() {
    const body = { monto: Number(this.depositForm.value.monto) };
    this.loadingDeposit = true;
    this.http.post(`${environment.gatewayBaseUrl}/tx/api/v1/cuentas/${this.id}/depositar`, body).subscribe({ next: () => { this.snack.open('Depósito realizado', 'Cerrar', { duration: 3000 }); this.loadingDeposit = false; this.load(); }, error: () => { this.snack.open('Error en depósito', 'Cerrar', { duration: 3000 }); this.loadingDeposit = false; } });
  }
  retirar() {
    const body = { monto: Number(this.retirarForm.value.monto) };
    this.loadingWithdraw = true;
    this.http.post(`${environment.gatewayBaseUrl}/tx/api/v1/cuentas/${this.id}/retirar`, body).subscribe({ next: () => { this.snack.open('Retiro realizado', 'Cerrar', { duration: 3000 }); this.loadingWithdraw = false; this.load(); }, error: () => { this.snack.open('Error en retiro', 'Cerrar', { duration: 3000 }); this.loadingWithdraw = false; } });
  }
}