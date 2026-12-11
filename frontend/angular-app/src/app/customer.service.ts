import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Customer {
  id?: number;
  fullName: string;
  email: string;
  phone: string;
  city: string;
  createdAt?: string;
}

export interface Loan {
  id?: number;
  customerId: number;
  principalAmount: number;
  annualInterestRate: number;
  tenureMonths: number;
  purpose: string;
  status?: 'PENDING' | 'APPROVED' | 'REJECTED';
  reviewedBy?: string;
  reviewedAt?: string;
  createdAt?: string;
}

export interface Installment {
  id?: number;
  installmentNumber: number;
  amount: number;
  dueDate: string;
  status: 'DUE' | 'PAID';
  paidAt?: string;
}

export interface EmiPlan {
  id?: number;
  loanId: number;
  customerId?: number;
  principalAmount: number;
  annualInterestRate: number;
  tenureMonths: number;
  monthlyEmi?: number;
  installments?: Installment[];
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080/api';

  customers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.base}/customers`);
  }

  customerById(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.base}/customers/${id}`);
  }

  createCustomer(c: Customer): Observable<Customer> {
    return this.http.post<Customer>(`${this.base}/customers`, c);
  }

  updateCustomer(id: number, c: Customer): Observable<Customer> {
    return this.http.put<Customer>(`${this.base}/customers/${id}`, c);
  }

  deleteCustomer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customers/${id}`);
  }

  loans(): Observable<Loan[]> {
    return this.http.get<Loan[]>(`${this.base}/loans`);
  }

  createLoan(l: Loan): Observable<Loan> {
    return this.http.post<Loan>(`${this.base}/loans`, l);
  }

  decideLoan(id: number, status: 'APPROVED' | 'REJECTED'): Observable<Loan> {
    return this.http.patch<Loan>(`${this.base}/loans/${id}/decision?status=${status}`, {});
  }

  deleteLoan(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/loans/${id}`);
  }

  emis(): Observable<EmiPlan[]> {
    return this.http.get<EmiPlan[]>(`${this.base}/emis`);
  }

  createEmiPlan(p: EmiPlan): Observable<EmiPlan> {
    return this.http.post<EmiPlan>(`${this.base}/emis`, p);
  }

  emiByLoan(loanId: number): Observable<EmiPlan> {
    return this.http.get<EmiPlan>(`${this.base}/emis/loan/${loanId}`);
  }

  payInstallment(id: number): Observable<EmiPlan> {
    return this.http.patch<EmiPlan>(`${this.base}/emis/${id}/pay`, {});
  }
}
