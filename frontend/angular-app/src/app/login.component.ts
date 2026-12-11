import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, RegisterPayload } from './auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
  <div class="authPage">
    <div class="authCard">
      <div class="authLeft">
        <div class="brand">◈ FinServe</div>
        <span class="eyebrow">SPRING SECURITY · JWT · RBAC</span>
        <h1>Digital Loan &amp; EMI Platform</h1>
        <p>Sign in with role-based access control. Admins review &amp; approve loan applications and generate EMI plans; Customers apply for loans and pay installments.</p>

        <div class="demoBox">
          <small>QUICK DEMO CREDENTIALS</small>
          <div class="demoRow">
            <button type="button" class="demoBtn" (click)="fillDemo('admin@finserve.com', 'Admin@123')">
              <strong>Admin</strong>
              <span>admin&#64;finserve.com · Approves loans</span>
            </button>
            <button type="button" class="demoBtn" (click)="fillDemo('asha@example.com', 'User@123')">
              <strong>Customer</strong>
              <span>asha&#64;example.com · Applies &amp; pays EMI</span>
            </button>
          </div>
        </div>
      </div>

      <div class="authRight">
        <div class="authTabs">
          <button type="button" [class.active]="mode==='login'" (click)="mode='login'; error=''">Sign in</button>
          <button type="button" [class.active]="mode==='register'" (click)="mode='register'; error=''">Register customer</button>
        </div>

        <div class="error" *ngIf="error">{{error}}</div>

        <form *ngIf="mode==='login'" (ngSubmit)="submitLogin()">
          <div class="formgrid single">
            <label>Email address
              <input name="email" type="email" [(ngModel)]="email" required placeholder="admin@finserve.com">
            </label>
            <label>Password
              <input name="password" type="password" [(ngModel)]="password" required placeholder="Enter password">
            </label>
          </div>
          <button class="primary wideBtn" type="submit" [disabled]="loading">
            {{loading ? 'Signing in...' : 'Sign in to FinServe'}}
          </button>
        </form>

        <form *ngIf="mode==='register'" (ngSubmit)="submitRegister()">
          <div class="formgrid">
            <label>Full name
              <input name="fullName" [(ngModel)]="reg.fullName" required minlength="2">
            </label>
            <label>Email address
              <input name="regEmail" type="email" [(ngModel)]="reg.email" required>
            </label>
            <label>Mobile number (10 digits)
              <input name="phone" [(ngModel)]="reg.phone" required pattern="[0-9]{10}" maxlength="10">
            </label>
            <label>City
              <input name="city" [(ngModel)]="reg.city" required>
            </label>
            <label class="wide">Password (min 6 chars)
              <input name="regPassword" type="password" [(ngModel)]="reg.password" required minlength="6">
            </label>
          </div>
          <button class="primary wideBtn" type="submit" [disabled]="loading">
            {{loading ? 'Creating account...' : 'Create Customer Account'}}
          </button>
        </form>
      </div>
    </div>
  </div>`
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  mode: 'login' | 'register' = 'login';
  email = '';
  password = '';
  loading = false;
  error = '';

  reg: RegisterPayload = { fullName: '', email: '', phone: '', city: '', password: '' };

  fillDemo(email: string, password: string) {
    this.mode = 'login';
    this.email = email;
    this.password = password;
    this.error = '';
  }

  submitLogin() {
    this.loading = true;
    this.error = '';
    this.auth.login(this.email, this.password).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/dashboard']);
      },
      error: e => {
        this.loading = false;
        this.error = e?.error?.message || 'Login failed. Check credentials and ensure auth-service is running.';
      }
    });
  }

  submitRegister() {
    this.loading = true;
    this.error = '';
    this.auth.register(this.reg).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/dashboard']);
      },
      error: e => {
        this.loading = false;
        this.error = e?.error?.message || 'Registration failed.';
      }
    });
  }
}
