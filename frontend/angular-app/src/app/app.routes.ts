import { Routes } from '@angular/router';
import { LoginComponent } from './login.component';
import { WorkspaceComponent } from './workspace.component';
import { adminGuard, authGuard, guestGuard } from './auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },
  { path: 'dashboard', component: WorkspaceComponent, canActivate: [authGuard], data: { section: 'dashboard' } },
  { path: 'customers', component: WorkspaceComponent, canActivate: [authGuard, adminGuard], data: { section: 'customers' } },
  { path: 'loans', component: WorkspaceComponent, canActivate: [authGuard], data: { section: 'loans' } },
  { path: 'emis', component: WorkspaceComponent, canActivate: [authGuard], data: { section: 'emis' } },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: 'dashboard' }
];
