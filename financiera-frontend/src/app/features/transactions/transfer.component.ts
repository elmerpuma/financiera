import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-transfer',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSnackBarModule, MatProgressSpinnerModule],
  template: `
    <div style="display:flex;justify-content:center;margin-top:1rem;">
      <mat-card style="max-width:800px;width:100%;">
        <mat-card-header>
          <mat-card-title>Transferencia</mat-card-title>
          <mat-card-subtitle>Realiza una transferencia entre cuentas</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="transferir()">
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Cuenta origen</mat-label>
              <input matInput type="number" formControlName="origenId" [disabled]="loading" />
              <mat-error *ngIf="form.controls.origenId.touched && form.controls.origenId.hasError('required')">Requerido</mat-error>
              <mat-error *ngIf="form.controls.origenId.touched && form.controls.origenId.hasError('min')">Debe ser válida</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Cuenta destino</mat-label>
              <input matInput type="number" formControlName="destinoId" [disabled]="loading" />
              <mat-error *ngIf="form.controls.destinoId.touched && form.controls.destinoId.hasError('required')">Requerido</mat-error>
              <mat-error *ngIf="form.controls.destinoId.touched && form.controls.destinoId.hasError('min')">Debe ser válida</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:100%;">
              <mat-label>Monto</mat-label>
              <input matInput type="number" step="0.01" formControlName="monto" [disabled]="loading" />
              <mat-error *ngIf="form.controls.monto.touched && form.controls.monto.hasError('required')">Requerido</mat-error>
              <mat-error *ngIf="form.controls.monto.touched && form.controls.monto.hasError('min')">Debe ser mayor a 0</mat-error>
              <mat-hint align="start">Usa punto decimal, ej: 10.50</mat-hint>
            </mat-form-field>
            <div style="display:flex;align-items:center;gap:8px;">
              <button mat-raised-button color="accent" type="submit" [disabled]="form.invalid || loading">Transferir</button>
              <mat-progress-spinner *ngIf="loading" diameter="20" mode="indeterminate"></mat-progress-spinner>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class TransferComponent {
  form = this.fb.group({ origenId: [null, [Validators.required, Validators.min(1)]], destinoId: [null, [Validators.required, Validators.min(1)]], monto: [0, [Validators.required, Validators.min(0.01)]] });
  loading = false;
  constructor(private fb: FormBuilder, private http: HttpClient, private snack: MatSnackBar) {}
  transferir() {
    if (this.form.invalid) return;
    this.loading = true;
    const origenId = Number(this.form.value.origenId);
    const body = { cuentaDestinoId: Number(this.form.value.destinoId), monto: Number(this.form.value.monto) };
    this.http.post(`${environment.gatewayBaseUrl}/tx/api/v1/cuentas/${origenId}/transferir`, body).subscribe({ next: () => { this.snack.open('Transferencia realizada', 'Cerrar', { duration: 3000 }); this.loading = false; }, error: () => { this.snack.open('Error en transferencia', 'Cerrar', { duration: 3000 }); this.loading = false; } });
  }
}