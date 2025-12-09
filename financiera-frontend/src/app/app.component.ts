import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, Router } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, MatSidenavModule, MatListModule, MatIconModule],
  template: `
    <mat-sidenav-container style="height:100vh;">
      <mat-sidenav mode="side" opened>
        <mat-nav-list>
          <a mat-list-item routerLink="/accounts">
            <mat-icon matListItemIcon fontSet="material-icons-outlined">account_balance</mat-icon>
            <div matListItemTitle>Cuentas</div>
          </a>
          <a mat-list-item routerLink="/transfer">
            <mat-icon matListItemIcon fontSet="material-icons-outlined">sync_alt</mat-icon>
            <div matListItemTitle>Transferir</div>
          </a>
          <a mat-list-item routerLink="/auth">
            <mat-icon matListItemIcon fontSet="material-icons-outlined">login</mat-icon>
            <div matListItemTitle>Login</div>
          </a>
          <a mat-list-item (click)="logout()">
            <mat-icon matListItemIcon fontSet="material-icons-outlined">logout</mat-icon>
            <div matListItemTitle>Salir</div>
          </a>
        </mat-nav-list>
      </mat-sidenav>
      <mat-sidenav-content>
        <mat-toolbar color="primary">
          <span>Financiera</span>
        </mat-toolbar>
        <div style="padding:16px;">
          <router-outlet></router-outlet>
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `
})
export class AppComponent {
  title = 'financiera-frontend';
  constructor(private router: Router) {}
  logout() { sessionStorage.removeItem('token'); this.router.navigateByUrl('/auth'); }
}
