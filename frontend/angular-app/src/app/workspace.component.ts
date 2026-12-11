import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { ApiService, Customer, Loan, EmiPlan } from './customer.service';
import { AuthService } from './auth.service';

type Section = 'dashboard' | 'customers' | 'loans' | 'emis';
type LoanFilter = 'ALL' | 'PENDING' | 'APPROVED' | 'REJECTED';

@Component({
  selector: 'app-workspace',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, RouterLinkActive],
  template: `
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">◈ FinServe</div>
      <p class="muted">FINANCIAL WORKSPACE</p>
      <a class="nav" routerLink="/dashboard" routerLinkActive="active">▦ Overview</a>
      <a *ngIf="auth.isAdmin()" class="nav" routerLink="/customers" routerLinkActive="active">♙ Customers</a>
      <a class="nav" routerLink="/loans" routerLinkActive="active">▤ {{auth.isAdmin() ? 'Loan applications' : 'My loans'}}</a>
      <a class="nav" routerLink="/emis" routerLinkActive="active">◷ {{auth.isAdmin() ? 'EMI schedules' : 'My EMIs'}}</a>

      <div class="userBox" *ngIf="auth.user() as u">
        <div class="userMeta">
          <strong>{{u.fullName}}</strong>
          <span>{{u.email}}</span>
          <span class="roleBadge" [class.admin]="auth.isAdmin()">
            {{auth.isAdmin() ? 'ADMIN' : 'CUSTOMER'}}
          </span>
        </div>
        <button class="logoutBtn" type="button" (click)="auth.logout()">Sign out</button>
      </div>
      <div class="sidebottom">Spring Security · JWT · Microservices</div>
    </aside>

    <main>
      <header>
        <div>
          <small>WORKSPACE / {{section.toUpperCase()}} · {{auth.isAdmin() ? 'ADMIN ACCESS' : 'CUSTOMER ACCESS'}}</small>
          <h1>{{sectionTitle}}</h1>
        </div>
        <div class="headerRight">
          <span class="headerRole" [class.admin]="auth.isAdmin()">{{auth.isAdmin() ? 'ADMIN' : 'CUSTOMER'}}</span>
          <button class="outline headerLogout" type="button" (click)="auth.logout()">Sign out</button>
          <span class="avatar">{{initials}}</span>
        </div>
      </header>

      <div class="notice" *ngIf="message">{{message}}</div>
      <div class="error" *ngIf="error">{{error}}</div>

      <section *ngIf="section==='dashboard'">
        <div class="welcome">
          <div>
            <span class="eyebrow">ROLE-BASED FINANCIAL WORKSPACE</span>
            <h2>Welcome, {{auth.user()?.fullName}}.</h2>
            <p *ngIf="auth.isAdmin()">Manage customer profiles, review &amp; approve loan applications, and generate EMI repayment schedules.</p>
            <p *ngIf="!auth.isAdmin()">Estimate your EMI, submit loan applications, track approval status, and pay due installments.</p>
          </div>
          <div class="welcomeIcon">◈</div>
        </div>

        <div class="stats">
          <article *ngIf="auth.isAdmin()">
            <small>TOTAL CUSTOMERS</small>
            <strong>{{customers.length}}</strong>
            <span>Registered profiles</span>
          </article>
          <article *ngIf="!auth.isAdmin()">
            <small>MY CUSTOMER ID</small>
            <strong>#{{auth.user()?.customerId || '-'}}</strong>
            <span>Verified customer profile</span>
          </article>
          <article>
            <small>{{auth.isAdmin() ? 'LOAN APPLICATIONS' : 'MY LOANS'}}</small>
            <strong>{{loans.length}}</strong>
            <span>{{approvedCount}} approved · {{rejectedCount}} rejected</span>
          </article>
          <article>
            <small>PENDING REVIEW</small>
            <strong>{{pendingCount}}</strong>
            <span>Awaiting admin decision</span>
          </article>
          <article>
            <small>{{auth.isAdmin() ? 'EMI PLANS' : 'MY EMI PLANS'}}</small>
            <strong>{{emiPlans.length}}</strong>
            <span>{{overallEmiPercent}}% installments paid</span>
          </article>
        </div>

        <div class="insightGrid">
          <div class="panel">
            <div class="panelhead">
              <div>
                <h3>Loan Portfolio Breakdown</h3>
                <p>Distribution across Pending, Approved, and Rejected applications</p>
              </div>
            </div>
            <div class="empty" *ngIf="!loans.length">Submit a loan application to view portfolio metrics.</div>
            <div *ngIf="loans.length">
              <div class="stackedBar">
                <div class="seg approved" [style.width.%]="statusPct('APPROVED')" title="Approved"></div>
                <div class="seg pending" [style.width.%]="statusPct('PENDING')" title="Pending"></div>
                <div class="seg rejected" [style.width.%]="statusPct('REJECTED')" title="Rejected"></div>
              </div>
              <div class="legendRow">
                <span><i class="dot approved"></i> Approved: <strong>{{approvedCount}}</strong> ({{statusPct('APPROVED')}}%)</span>
                <span><i class="dot pending"></i> Pending: <strong>{{pendingCount}}</strong> ({{statusPct('PENDING')}}%)</span>
                <span><i class="dot rejected"></i> Rejected: <strong>{{rejectedCount}}</strong> ({{statusPct('REJECTED')}}%)</span>
              </div>
            </div>
          </div>

          <div class="panel">
            <div class="panelhead">
              <div>
                <h3>EMI Repayment Progress</h3>
                <p>Installments settled across all active plans</p>
              </div>
              <button class="outline" (click)="go('/emis')">Open EMIs →</button>
            </div>
            <div class="empty" *ngIf="!emiPlans.length">No EMI plans created yet.</div>
            <div *ngIf="emiPlans.length">
              <div class="progressMeta">
                <strong>{{totalPaidInstallments}} / {{totalInstallments}} installments paid</strong>
                <span>{{overallEmiPercent}}% complete</span>
              </div>
              <div class="progressTrack">
                <div class="progressFill" [style.width.%]="overallEmiPercent"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="panelhead">
            <div>
              <h3>Recent loan applications</h3>
              <p>Latest records from Loan Service (secured by JWT)</p>
            </div>
            <button class="outline" (click)="go('/loans')">View all →</button>
          </div>
          <div class="empty" *ngIf="!loans.length">No loan applications yet. Submit one from {{auth.isAdmin() ? 'Loan applications' : 'My loans'}}.</div>
          <table *ngIf="loans.length">
            <thead>
              <tr>
                <th>APPLICATION</th>
                <th>CUSTOMER</th>
                <th>PRINCIPAL</th>
                <th>TENURE</th>
                <th>STATUS</th>
                <th>REVIEWED BY</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let l of loans">
                <td>#LN-{{l.id}}</td>
                <td>{{customerLabel(l.customerId)}}</td>
                <td>{{l.principalAmount | currency:'INR':'symbol':'1.0-0'}}</td>
                <td>{{l.tenureMonths}} months</td>
                <td>
                  <span class="pill" [class.pending]="l.status==='PENDING'" [class.rejected]="l.status==='REJECTED'">
                    {{l.status}}
                  </span>
                </td>
                <td>{{l.reviewedBy || '—'}}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section *ngIf="section==='customers' && auth.isAdmin()">
        <div class="panel">
          <div class="panelhead">
            <div>
              <h3>{{editingCustomerId ? 'Edit customer #' + editingCustomerId : 'Register a customer'}}</h3>
              <p>Admin-only operation stored in finserve_customer via Customer Service.</p>
            </div>
          </div>
          <form (ngSubmit)="saveCustomer()">
            <div class="formgrid">
              <label>Full name<input name="fullName" [(ngModel)]="customer.fullName" required minlength="2"></label>
              <label>Email address<input name="email" type="email" [(ngModel)]="customer.email" required></label>
              <label>Mobile number<input name="phone" [(ngModel)]="customer.phone" required pattern="[0-9]{10}" maxlength="10"></label>
              <label>City<input name="city" [(ngModel)]="customer.city" required></label>
            </div>
            <div class="actionsRow">
              <button class="primary" type="submit" [disabled]="submitting">{{editingCustomerId ? 'Update customer' : '+ Create customer'}}</button>
              <button *ngIf="editingCustomerId" class="outline" type="button" (click)="cancelEditCustomer()">Cancel</button>
            </div>
          </form>
        </div>

        <div class="panel">
          <div class="panelhead">
            <div>
              <h3>Customer directory</h3>
              <p>{{filteredCustomers.length}} of {{customers.length}} customer records</p>
            </div>
            <div class="toolbar">
              <input class="searchInput" type="search" [(ngModel)]="customerQuery" placeholder="Search name, email, city...">
              <button class="outline" (click)="loadCustomers()">↻ Refresh</button>
            </div>
          </div>
          <div class="empty" *ngIf="!filteredCustomers.length">No matching customers found.</div>
          <table *ngIf="filteredCustomers.length">
            <thead>
              <tr>
                <th>ID</th>
                <th>NAME</th>
                <th>EMAIL</th>
                <th>PHONE</th>
                <th>CITY</th>
                <th>ACTION</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let c of filteredCustomers">
                <td>{{c.id}}</td>
                <td>{{c.fullName}}</td>
                <td>{{c.email}}</td>
                <td>{{c.phone}}</td>
                <td>{{c.city}}</td>
                <td>
                  <button class="mini info" (click)="editCustomer(c)">Edit</button>
                  <button *ngIf="confirmDeleteCustomerId !== c.id" class="mini danger" (click)="confirmDeleteCustomerId = c.id!">Delete</button>
                  <ng-container *ngIf="confirmDeleteCustomerId === c.id">
                    <button class="mini dangerSolid" [disabled]="submitting" (click)="removeCustomer(c)">Confirm</button>
                    <button class="mini info" (click)="confirmDeleteCustomerId = null">Cancel</button>
                  </ng-container>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section *ngIf="section==='loans'">
        <div class="loanCreateGrid">
          <div class="panel">
            <div class="panelhead">
              <div>
                <h3>New loan application</h3>
                <p>Loan Service verifies customer profile via OpenFeign before saving as PENDING.</p>
              </div>
            </div>
            <form (ngSubmit)="addLoan()">
              <div class="formgrid">
                <label *ngIf="auth.isAdmin() && customers.length">Customer
                  <select name="customerId" [(ngModel)]="loan.customerId" required>
                    <option *ngFor="let c of customers" [ngValue]="c.id">{{c.fullName}} (ID {{c.id}})</option>
                  </select>
                </label>
                <label *ngIf="auth.isAdmin() && !customers.length">Customer ID
                  <input name="customerId" type="number" [(ngModel)]="loan.customerId" required min="1">
                </label>
                <label *ngIf="!auth.isAdmin()">Your Customer ID
                  <input name="customerIdReadonly" type="number" [ngModel]="auth.user()?.customerId" readonly>
                </label>
                <label>Principal amount (₹)<input name="principal" type="number" [(ngModel)]="loan.principalAmount" required min="1"></label>
                <label>Annual interest rate (%)<input name="rate" type="number" [(ngModel)]="loan.annualInterestRate" required min="0" step=".1"></label>
                <label>Tenure (months)<input name="tenure" type="number" [(ngModel)]="loan.tenureMonths" required min="1" max="360"></label>
                <label class="wide">Purpose<input name="purpose" [(ngModel)]="loan.purpose" required></label>
              </div>
              <button class="primary" type="submit" [disabled]="submitting">Submit application</button>
            </form>
          </div>

          <div class="panel emiPreviewCard">
            <div class="panelhead">
              <div>
                <h3>Live EMI Estimator</h3>
                <p>Instant amortization preview before applying</p>
              </div>
            </div>
            <div class="emiHero">
              <small>ESTIMATED MONTHLY EMI</small>
              <strong>{{previewMonthlyEmi | currency:'INR':'symbol':'1.2-2'}}</strong>
              <span>for {{loan.tenureMonths || 0}} months &#64; {{loan.annualInterestRate || 0}}% p.a.</span>
            </div>
            <div class="emiBreakdown">
              <div><span>Principal</span><strong>{{(loan.principalAmount || 0) | currency:'INR':'symbol':'1.0-0'}}</strong></div>
              <div><span>Total Interest</span><strong>{{previewTotalInterest | currency:'INR':'symbol':'1.0-0'}}</strong></div>
              <div><span>Total Payable</span><strong>{{previewTotalPayable | currency:'INR':'symbol':'1.0-0'}}</strong></div>
            </div>
            <div class="stackedBar">
              <div class="seg approved" [style.width.%]="previewPrincipalPct"></div>
              <div class="seg pending" [style.width.%]="100 - previewPrincipalPct"></div>
            </div>
            <div class="legendRow">
              <span><i class="dot approved"></i> Principal ({{previewPrincipalPct}}%)</span>
              <span><i class="dot pending"></i> Interest ({{100 - previewPrincipalPct}}%)</span>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="panelhead">
            <div>
              <h3>{{auth.isAdmin() ? 'Applications' : 'My loan applications'}}</h3>
              <p>{{filteredLoans.length}} of {{loans.length}} applications</p>
            </div>
            <div class="toolbar">
              <div class="filterPills">
                <button type="button" [class.active]="loanFilter==='ALL'" (click)="loanFilter='ALL'">All</button>
                <button type="button" [class.active]="loanFilter==='PENDING'" (click)="loanFilter='PENDING'">Pending</button>
                <button type="button" [class.active]="loanFilter==='APPROVED'" (click)="loanFilter='APPROVED'">Approved</button>
                <button type="button" [class.active]="loanFilter==='REJECTED'" (click)="loanFilter='REJECTED'">Rejected</button>
              </div>
              <input class="searchInput" type="search" [(ngModel)]="loanQuery" placeholder="Search purpose or customer...">
              <button class="outline" (click)="loadLoans()">↻ Refresh</button>
            </div>
          </div>
          <div class="empty" *ngIf="!filteredLoans.length">No matching loan applications found.</div>
          <table *ngIf="filteredLoans.length">
            <thead>
              <tr>
                <th>ID</th>
                <th>CUSTOMER</th>
                <th>AMOUNT</th>
                <th>RATE</th>
                <th>TENURE</th>
                <th>PURPOSE</th>
                <th>STATUS</th>
                <th>ACTION</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let l of filteredLoans">
                <td>#{{l.id}}</td>
                <td>{{customerLabel(l.customerId)}}</td>
                <td>{{l.principalAmount | currency:'INR':'symbol':'1.0-0'}}</td>
                <td>{{l.annualInterestRate}}%</td>
                <td>{{l.tenureMonths}}m</td>
                <td>{{l.purpose}}</td>
                <td>
                  <span class="pill" [class.pending]="l.status==='PENDING'" [class.rejected]="l.status==='REJECTED'">
                    {{l.status}}
                  </span>
                </td>
                <td>
                  <button *ngIf="auth.isAdmin() && l.status==='PENDING'" class="mini" [disabled]="submitting" (click)="decide(l,'APPROVED')">Approve</button>
                  <button *ngIf="auth.isAdmin() && l.status==='PENDING'" class="mini danger" [disabled]="submitting" (click)="decide(l,'REJECTED')">Reject</button>
                  <button *ngIf="auth.isAdmin() && l.status==='APPROVED' && !hasEmiPlan(l.id!)" class="mini info" [disabled]="submitting" (click)="createEmiForLoan(l)">Generate EMI</button>
                  <button *ngIf="hasEmiPlan(l.id!)" class="mini info" (click)="openEmiForLoan(l.id!)">View EMI</button>
                  <ng-container *ngIf="auth.isAdmin()">
                    <button *ngIf="confirmDeleteLoanId !== l.id" class="mini danger" (click)="confirmDeleteLoanId = l.id!">Delete</button>
                    <ng-container *ngIf="confirmDeleteLoanId === l.id">
                      <button class="mini dangerSolid" [disabled]="submitting" (click)="removeLoan(l)">Confirm</button>
                      <button class="mini info" (click)="confirmDeleteLoanId = null">Cancel</button>
                    </ng-container>
                  </ng-container>
                  <span *ngIf="!auth.isAdmin() && !hasEmiPlan(l.id!)" style="color:#8b97a8;">
                    {{l.status === 'PENDING' ? 'Awaiting admin' : l.status === 'APPROVED' ? 'Approved' : 'Closed'}}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section *ngIf="section==='emis'">
        <div class="panel" *ngIf="auth.isAdmin()">
          <div class="panelhead">
            <div>
              <h3>Create EMI plan (Admin)</h3>
              <p>EMI Service verifies via OpenFeign that the loan is APPROVED before creating the schedule.</p>
            </div>
          </div>
          <form (ngSubmit)="addEmiPlan()">
            <div class="formgrid">
              <label *ngIf="approvedLoansWithoutEmi.length">Approved loan
                <select name="emiLoanSelect" [ngModel]="emiPlan.loanId" (ngModelChange)="selectLoanForEmi($event)">
                  <option *ngFor="let l of approvedLoansWithoutEmi" [ngValue]="l.id">
                    Loan #{{l.id}} · {{l.principalAmount | currency:'INR':'symbol':'1.0-0'}} · {{l.tenureMonths}}m
                  </option>
                </select>
              </label>
              <label *ngIf="!approvedLoansWithoutEmi.length">Loan ID
                <input name="loanId" type="number" [(ngModel)]="emiPlan.loanId" required min="1">
              </label>
              <label>Principal amount (₹)<input name="emiPrincipal" type="number" [(ngModel)]="emiPlan.principalAmount" required min="1"></label>
              <label>Annual interest rate (%)<input name="emiRate" type="number" [(ngModel)]="emiPlan.annualInterestRate" required min="0" step=".1"></label>
              <label>Tenure (months)<input name="emiTenure" type="number" [(ngModel)]="emiPlan.tenureMonths" required min="1" max="360"></label>
            </div>
            <button class="primary" type="submit" [disabled]="submitting">Generate EMI schedule</button>
          </form>
        </div>

        <div class="panel">
          <div class="panelhead">
            <div>
              <h3>{{auth.isAdmin() ? 'EMI plans' : 'My EMI repayment plans'}}</h3>
              <p>{{emiPlans.length}} EMI repayment plans</p>
            </div>
            <button class="outline" (click)="loadEmis()">↻ Refresh</button>
          </div>
          <div class="empty" *ngIf="!emiPlans.length">No EMI plans available yet.</div>
          <table *ngIf="emiPlans.length">
            <thead>
              <tr>
                <th>PLAN ID</th>
                <th>LOAN ID</th>
                <th>PRINCIPAL</th>
                <th>RATE</th>
                <th>MONTHLY EMI</th>
                <th>REPAYMENT PROGRESS</th>
                <th>ACTION</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let p of emiPlans">
                <td>#EMI-{{p.id}}</td>
                <td>#{{p.loanId}}</td>
                <td>{{p.principalAmount | currency:'INR':'symbol':'1.0-0'}}</td>
                <td>{{p.annualInterestRate}}%</td>
                <td>{{p.monthlyEmi | currency:'INR':'symbol':'1.2-2'}}</td>
                <td style="min-width:170px;">
                  <div class="miniProgressLabel">{{paidCount(p)}} / {{p.installments?.length || p.tenureMonths}} paid ({{planProgressPct(p)}}%)</div>
                  <div class="progressTrack sm">
                    <div class="progressFill" [style.width.%]="planProgressPct(p)"></div>
                  </div>
                </td>
                <td>
                  <button class="mini info" (click)="selectedPlan = p">Schedule</button>
                  <button *ngIf="hasDueInstallment(p)" class="mini" [disabled]="submitting" (click)="payNext(p)">Pay next</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="panel" *ngIf="selectedPlan">
          <div class="panelhead">
            <div>
              <h3>Installment schedule — Plan #EMI-{{selectedPlan.id}} (Loan #{{selectedPlan.loanId}})</h3>
              <p>Monthly EMI: {{selectedPlan.monthlyEmi | currency:'INR':'symbol':'1.2-2'}} · {{paidCount(selectedPlan)}} of {{selectedPlan.installments?.length || 0}} installments paid ({{planProgressPct(selectedPlan)}}%)</p>
            </div>
            <div style="display:flex;gap:8px;">
              <button *ngIf="hasDueInstallment(selectedPlan)" class="outline" [disabled]="submitting" (click)="payNext(selectedPlan)">✓ Pay next due installment</button>
              <button class="outline" (click)="selectedPlan = null">Close</button>
            </div>
          </div>
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>DUE DATE</th>
                <th>AMOUNT</th>
                <th>STATUS</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let inst of selectedPlan.installments">
                <td>Installment {{inst.installmentNumber}}</td>
                <td>{{inst.dueDate}}</td>
                <td>{{inst.amount | currency:'INR':'symbol':'1.2-2'}}</td>
                <td>
                  <span class="pill" [class.pending]="inst.status==='DUE'">{{inst.status}}</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <footer>FinServe · Spring Boot Microservices · Spring Security JWT · Angular 19</footer>
    </main>
  </div>`
})
export class WorkspaceComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  readonly auth = inject(AuthService);

  section: Section = 'dashboard';
  customers: Customer[] = [];
  loans: Loan[] = [];
  emiPlans: EmiPlan[] = [];
  selectedPlan: EmiPlan | null = null;
  editingCustomerId: number | null = null;

  confirmDeleteCustomerId: number | null = null;
  confirmDeleteLoanId: number | null = null;
  customerQuery = '';
  loanQuery = '';
  loanFilter: LoanFilter = 'ALL';
  submitting = false;
  private toastTimer: any;

  message = '';
  error = '';

  customer: Customer = { fullName: '', email: '', phone: '', city: '' };
  loan: Loan = { customerId: 1, principalAmount: 100000, annualInterestRate: 12, tenureMonths: 24, purpose: 'Personal' };
  emiPlan: EmiPlan = { loanId: 1, principalAmount: 100000, annualInterestRate: 12, tenureMonths: 24 };

  get sectionTitle(): string {
    switch (this.section) {
      case 'dashboard': return 'Dashboard';
      case 'customers': return 'Customer management';
      case 'loans': return this.auth.isAdmin() ? 'Loan applications' : 'My loans';
      case 'emis': return this.auth.isAdmin() ? 'EMI schedules' : 'My EMIs';
    }
  }

  get initials(): string {
    const name = this.auth.user()?.fullName || 'FS';
    return name.split(' ').map(w => w[0]).slice(0, 2).join('').toUpperCase();
  }

  get pendingCount(): number { return this.loans.filter(x => x.status === 'PENDING').length; }
  get approvedCount(): number { return this.loans.filter(x => x.status === 'APPROVED').length; }
  get rejectedCount(): number { return this.loans.filter(x => x.status === 'REJECTED').length; }

  statusPct(status: 'PENDING' | 'APPROVED' | 'REJECTED'): number {
    if (!this.loans.length) return 0;
    const count = this.loans.filter(l => l.status === status).length;
    return Math.round((count / this.loans.length) * 100);
  }

  get totalInstallments(): number {
    return this.emiPlans.reduce((acc, p) => acc + (p.installments?.length || p.tenureMonths || 0), 0);
  }

  get totalPaidInstallments(): number {
    return this.emiPlans.reduce((acc, p) => acc + this.paidCount(p), 0);
  }

  get overallEmiPercent(): number {
    if (!this.totalInstallments) return 0;
    return Math.round((this.totalPaidInstallments / this.totalInstallments) * 100);
  }

  get filteredCustomers(): Customer[] {
    const q = this.customerQuery.trim().toLowerCase();
    if (!q) return this.customers;
    return this.customers.filter(c =>
      c.fullName.toLowerCase().includes(q) ||
      c.email.toLowerCase().includes(q) ||
      c.city.toLowerCase().includes(q) ||
      c.phone.includes(q)
    );
  }

  get filteredLoans(): Loan[] {
    const q = this.loanQuery.trim().toLowerCase();
    return this.loans.filter(l => {
      if (this.loanFilter !== 'ALL' && l.status !== this.loanFilter) return false;
      if (!q) return true;
      return l.purpose.toLowerCase().includes(q) ||
        this.customerLabel(l.customerId).toLowerCase().includes(q) ||
        String(l.id).includes(q);
    });
  }

  get previewMonthlyEmi(): number {
    const p = Number(this.loan.principalAmount) || 0;
    const rate = Number(this.loan.annualInterestRate) || 0;
    const n = Number(this.loan.tenureMonths) || 0;
    if (p <= 0 || n <= 0) return 0;
    const r = rate / 1200;
    if (r === 0) return Math.round((p / n) * 100) / 100;
    const factor = Math.pow(1 + r, n);
    return Math.round(((p * r * factor) / (factor - 1)) * 100) / 100;
  }

  get previewTotalPayable(): number {
    const n = Number(this.loan.tenureMonths) || 0;
    return Math.round(this.previewMonthlyEmi * n * 100) / 100;
  }

  get previewTotalInterest(): number {
    const p = Number(this.loan.principalAmount) || 0;
    return Math.max(0, Math.round((this.previewTotalPayable - p) * 100) / 100);
  }

  get previewPrincipalPct(): number {
    const total = this.previewTotalPayable;
    const p = Number(this.loan.principalAmount) || 0;
    if (total <= 0) return 100;
    return Math.min(100, Math.round((p / total) * 100));
  }

  get approvedLoansWithoutEmi(): Loan[] {
    return this.loans.filter(l => l.status === 'APPROVED' && l.id && !this.hasEmiPlan(l.id));
  }

  ngOnInit() {
    this.route.data.subscribe(d => {
      this.section = (d['section'] as Section) || 'dashboard';
      this.message = '';
      this.error = '';
      this.confirmDeleteCustomerId = null;
      this.confirmDeleteLoanId = null;
      if (this.section === 'emis' && this.approvedLoansWithoutEmi.length) {
        this.selectLoanForEmi(this.approvedLoansWithoutEmi[0].id!);
      }
    });

    const user = this.auth.user();
    if (user?.customerId) {
      this.loan.customerId = user.customerId;
    }

    this.loadAll();
  }

  go(path: string) {
    this.router.navigate([path]);
  }

  loadAll() {
    if (this.auth.isAdmin()) {
      this.loadCustomers();
    }
    this.loadLoans();
    this.loadEmis();
  }

  loadCustomers() {
    this.api.customers().subscribe({
      next: x => {
        this.customers = x;
        if (x.length && !x.some(c => c.id === this.loan.customerId)) {
          this.loan.customerId = x[0].id!;
        }
        this.error = '';
      },
      error: e => this.showError(e)
    });
  }

  loadLoans() {
    this.api.loans().subscribe({
      next: x => {
        this.loans = x;
        if (this.section === 'emis' && this.approvedLoansWithoutEmi.length) {
          this.selectLoanForEmi(this.approvedLoansWithoutEmi[0].id!);
        }
        this.error = '';
      },
      error: e => this.showError(e)
    });
  }

  loadEmis() {
    this.api.emis().subscribe({
      next: x => {
        this.emiPlans = x;
        if (this.selectedPlan) {
          this.selectedPlan = x.find(p => p.id === this.selectedPlan!.id) || null;
        }
        this.error = '';
      },
      error: e => this.showError(e)
    });
  }

  customerLabel(customerId: number): string {
    const c = this.customers.find(x => x.id === customerId);
    if (c) return `${c.fullName} (#${c.id})`;
    const u = this.auth.user();
    if (u?.customerId === customerId) return `${u.fullName} (#${customerId})`;
    return `#${customerId}`;
  }

  saveCustomer() {
    this.submitting = true;
    if (this.editingCustomerId) {
      this.api.updateCustomer(this.editingCustomerId, this.customer).subscribe({
        next: x => {
          this.submitting = false;
          this.showMessage(`Customer ${x.fullName} updated.`);
          this.cancelEditCustomer();
          this.loadCustomers();
        },
        error: e => { this.submitting = false; this.showError(e); }
      });
    } else {
      this.api.createCustomer(this.customer).subscribe({
        next: x => {
          this.submitting = false;
          this.showMessage(`Customer ${x.fullName} created successfully (ID ${x.id}).`);
          this.customer = { fullName: '', email: '', phone: '', city: '' };
          this.loadCustomers();
        },
        error: e => { this.submitting = false; this.showError(e); }
      });
    }
  }

  editCustomer(c: Customer) {
    this.editingCustomerId = c.id!;
    this.customer = { fullName: c.fullName, email: c.email, phone: c.phone, city: c.city };
    this.message = '';
    this.error = '';
  }

  cancelEditCustomer() {
    this.editingCustomerId = null;
    this.customer = { fullName: '', email: '', phone: '', city: '' };
  }

  removeCustomer(c: Customer) {
    this.submitting = true;
    this.api.deleteCustomer(c.id!).subscribe({
      next: () => {
        this.submitting = false;
        this.confirmDeleteCustomerId = null;
        this.showMessage(`Customer ${c.fullName} deleted.`);
        this.loadCustomers();
      },
      error: e => { this.submitting = false; this.confirmDeleteCustomerId = null; this.showError(e); }
    });
  }

  addLoan() {
    this.submitting = true;
    this.api.createLoan(this.loan).subscribe({
      next: x => {
        this.submitting = false;
        this.showMessage(`Loan application #${x.id} submitted (Status: ${x.status}).`);
        this.loadLoans();
      },
      error: e => { this.submitting = false; this.showError(e); }
    });
  }

  decide(l: Loan, status: 'APPROVED' | 'REJECTED') {
    this.submitting = true;
    this.api.decideLoan(l.id!, status).subscribe({
      next: () => {
        this.submitting = false;
        this.showMessage(`Application #${l.id} ${status.toLowerCase()}.`);
        this.loadLoans();
      },
      error: e => { this.submitting = false; this.showError(e); }
    });
  }

  removeLoan(l: Loan) {
    this.submitting = true;
    this.api.deleteLoan(l.id!).subscribe({
      next: () => {
        this.submitting = false;
        this.confirmDeleteLoanId = null;
        this.showMessage(`Loan #${l.id} deleted.`);
        this.loadLoans();
      },
      error: e => { this.submitting = false; this.confirmDeleteLoanId = null; this.showError(e); }
    });
  }

  hasEmiPlan(loanId: number): boolean {
    return this.emiPlans.some(p => p.loanId === loanId);
  }

  selectLoanForEmi(loanId: number) {
    const l = this.loans.find(x => x.id === loanId);
    if (l) {
      this.emiPlan = {
        loanId: l.id!,
        principalAmount: l.principalAmount,
        annualInterestRate: l.annualInterestRate,
        tenureMonths: l.tenureMonths
      };
    }
  }

  createEmiForLoan(l: Loan) {
    this.submitting = true;
    this.api.createEmiPlan({
      loanId: l.id!,
      principalAmount: l.principalAmount,
      annualInterestRate: l.annualInterestRate,
      tenureMonths: l.tenureMonths
    }).subscribe({
      next: p => {
        this.submitting = false;
        this.showMessage(`EMI plan #EMI-${p.id} created for Loan #${l.id} (Monthly EMI: ₹${p.monthlyEmi}).`);
        this.selectedPlan = p;
        this.router.navigate(['/emis']);
        this.loadEmis();
      },
      error: e => { this.submitting = false; this.showError(e); }
    });
  }

  openEmiForLoan(loanId: number) {
    const plan = this.emiPlans.find(p => p.loanId === loanId) || null;
    this.selectedPlan = plan;
    this.router.navigate(['/emis']);
  }

  addEmiPlan() {
    this.submitting = true;
    this.api.createEmiPlan(this.emiPlan).subscribe({
      next: p => {
        this.submitting = false;
        this.showMessage(`EMI plan #EMI-${p.id} created (Monthly EMI: ₹${p.monthlyEmi}).`);
        this.selectedPlan = p;
        this.loadEmis();
      },
      error: e => { this.submitting = false; this.showError(e); }
    });
  }

  paidCount(p: EmiPlan): number {
    return (p.installments || []).filter(i => i.status === 'PAID').length;
  }

  planProgressPct(p: EmiPlan): number {
    const total = p.installments?.length || p.tenureMonths || 0;
    if (!total) return 0;
    return Math.round((this.paidCount(p) / total) * 100);
  }

  hasDueInstallment(p: EmiPlan): boolean {
    return (p.installments || []).some(i => i.status === 'DUE');
  }

  payNext(p: EmiPlan) {
    this.submitting = true;
    this.api.payInstallment(p.id!).subscribe({
      next: updated => {
        this.submitting = false;
        this.showMessage(`Installment paid for Plan #EMI-${p.id}.`);
        this.selectedPlan = updated;
        this.loadEmis();
      },
      error: e => { this.submitting = false; this.showError(e); }
    });
  }

  showMessage(msg: string) {
    this.message = msg;
    this.error = '';
    clearTimeout(this.toastTimer);
    this.toastTimer = setTimeout(() => { this.message = ''; }, 4500);
  }

  showError(e: any) {
    this.error = e?.error?.message || e?.message || 'Request failed. Check that backend services and MySQL are running.';
    this.message = '';
  }
}
