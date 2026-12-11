import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

export type UserRole = 'ROLE_ADMIN' | 'ROLE_CUSTOMER';

export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  fullName: string;
  email: string;
  role: UserRole;
  customerId?: number;
  expiresInMs: number;
}

export interface RegisterPayload {
  fullName: string;
  email: string;
  phone: string;
  city: string;
  password: string;
}

const STORAGE_KEY = 'finserve_auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private base = 'http://localhost:8080/api/auth';

  private userSignal = signal<AuthResponse | null>(this.loadStored());

  readonly user = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.userSignal()?.token);
  readonly isAdmin = computed(() => this.userSignal()?.role === 'ROLE_ADMIN');
  readonly isCustomer = computed(() => this.userSignal()?.role === 'ROLE_CUSTOMER');

  get token(): string | null {
    return this.userSignal()?.token ?? null;
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/login`, { email, password }).pipe(
      tap(res => this.saveSession(res))
    );
  }

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/register`, payload).pipe(
      tap(res => this.saveSession(res))
    );
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.userSignal.set(null);
    this.router.navigate(['/login']);
  }

  private saveSession(res: AuthResponse): void {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(res));
    this.userSignal.set(res);
  }

  private loadStored(): AuthResponse | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? (JSON.parse(raw) as AuthResponse) : null;
    } catch {
      return null;
    }
  }
}
