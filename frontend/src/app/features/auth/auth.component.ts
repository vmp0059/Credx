import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="auth">
      <!-- left: brand / mesh gradient -->
      <aside class="pane">
        <div class="pane-inner">
          <div class="brand">
            <span class="brand-mark">C</span>
            <span class="brand-word">Cred<span class="brand-x">X</span></span>
          </div>
          <p class="eyebrow">Smart Job Matching Dashboard</p>
          <h1>Find the roles you actually fit.</h1>
          <p class="pitch">
            Build a profile, and our engine scores every open listing against your skills, role,
            location and experience — each with a transparent Match Score.
          </p>
          <ul class="points">
            <li><span class="tick">1</span> Create a profile — skills, experience, preferences</li>
            <li><span class="tick">2</span> We match you to relevant listings</li>
            <li><span class="tick">3</span> Filter by role, location, remote & score</li>
            <li><span class="tick">4</span> Every listing shows a Match Score</li>
          </ul>
        </div>
      </aside>

      <!-- right: form -->
      <div class="form-pane">
        <div class="form-card">
          <h2>{{ mode() === 'login' ? 'Sign in' : 'Create your account' }}</h2>
          <p class="sub muted">
            {{ mode() === 'login' ? 'Welcome back — pick up your matches.' : 'Students — start matching in a minute.' }}
          </p>

          <form (ngSubmit)="submit()" #f="ngForm" class="form">
            <div class="field">
              <label for="email">Email</label>
              <input id="email" class="input" type="email" name="email" [(ngModel)]="email" required email
                placeholder="you@university.edu" autocomplete="email" />
            </div>
            <div class="field">
              <label for="password">Password</label>
              <input id="password" class="input" type="password" name="password" [(ngModel)]="password" required minlength="8"
                placeholder="At least 8 characters" [attr.autocomplete]="mode() === 'login' ? 'current-password' : 'new-password'" />
            </div>

            @if (error()) { <div class="alert">{{ error() }}</div> }

            <button class="btn btn-primary btn-block" type="submit" [disabled]="f.invalid || busy()">
              {{ busy() ? 'Please wait…' : mode() === 'login' ? 'Sign in' : 'Create account' }}
            </button>
          </form>

          <p class="switch muted">
            {{ mode() === 'login' ? 'New to CredX?' : 'Already have an account?' }}
            <button class="link-btn" type="button" (click)="toggle()">
              {{ mode() === 'login' ? 'Create an account' : 'Sign in' }}
            </button>
          </p>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      .auth { display: grid; grid-template-columns: 1.05fr 1fr; min-height: calc(100vh - 56px); }
      .pane {
        position: relative; overflow: hidden;
        background: #0f0f10; color: #fff;
        display: flex; align-items: center;
      }
      .pane::before {
        content: ''; position: absolute; inset: 0;
        background:
          radial-gradient(closest-side, rgba(0, 124, 240, 0.55), transparent 70%),
          radial-gradient(closest-side, rgba(121, 40, 202, 0.55), transparent 70%),
          radial-gradient(closest-side, rgba(255, 77, 77, 0.42), transparent 70%);
        background-position: 12% 18%, 78% 30%, 55% 92%;
        background-repeat: no-repeat;
        filter: blur(6px);
      }
      .pane-inner { position: relative; padding: 56px; max-width: 480px; }
      .brand { display: inline-flex; align-items: center; gap: 8px; margin-bottom: 40px; }
      .brand-mark { width: 28px; height: 28px; border-radius: 7px; display: grid; place-items: center; background: #fff; color: #0f0f10; font-weight: 700; }
      .brand-word { font-weight: 700; font-size: 17px; color: #fff; }
      .brand-x { background: linear-gradient(90deg, #00dfd8, #ff0080); -webkit-background-clip: text; background-clip: text; color: transparent; }
      .pane .eyebrow { color: rgba(255, 255, 255, 0.65); }
      .pane h1 { color: #fff; font-size: 34px; line-height: 40px; margin-top: 14px; letter-spacing: -0.04em; }
      .pitch { margin-top: 16px; color: rgba(255, 255, 255, 0.72); font-size: 15px; line-height: 23px; }
      .points { list-style: none; padding: 0; margin: 32px 0 0; display: flex; flex-direction: column; gap: 12px; }
      .points li { display: flex; align-items: center; gap: 12px; font-size: 14px; color: rgba(255, 255, 255, 0.85); }
      .tick { width: 22px; height: 22px; border-radius: 6px; background: rgba(255, 255, 255, 0.12); display: grid; place-items: center; font-family: var(--font-mono); font-size: 12px; color: #fff; }

      .form-pane { display: flex; align-items: center; justify-content: center; padding: 40px 24px; }
      .form-card { width: 100%; max-width: 380px; }
      .sub { margin-top: 6px; }
      .form { display: flex; flex-direction: column; gap: 16px; margin-top: 24px; }
      .btn-block { margin-top: 4px; }
      .alert {
        background: var(--error-soft); color: var(--error-deep);
        border: 1px solid #f5c2c2; border-radius: var(--r-sm);
        padding: 10px 12px; font-size: 13px;
      }
      .switch { margin-top: 20px; font-size: 13px; }
      .link-btn { background: none; border: none; color: var(--link); font: inherit; cursor: pointer; padding: 0; }
      .link-btn:hover { text-decoration: underline; }

      @media (max-width: 860px) {
        .auth { grid-template-columns: 1fr; }
        .pane { display: none; }
      }
    `,
  ],
})
export class AuthComponent {
  readonly mode = signal<'login' | 'register'>('login');
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  email = '';
  password = '';

  constructor(private auth: AuthService, private router: Router) {}

  toggle(): void {
    this.error.set(null);
    this.mode.set(this.mode() === 'login' ? 'register' : 'login');
  }

  submit(): void {
    this.busy.set(true);
    this.error.set(null);
    const done = {
      next: () => {
        this.busy.set(false);
        // New registrations have no profile yet → send to profile setup.
        this.router.navigate([this.mode() === 'register' ? '/profile' : '/matches']);
      },
      error: (err: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(this.readError(err));
      },
    };

    if (this.mode() === 'login') {
      this.auth.login(this.email.trim(), this.password).subscribe(done);
    } else {
      this.auth.register(this.email.trim(), this.password, 'ROLE_STUDENT').subscribe(done);
    }
  }

  private readError(err: HttpErrorResponse): string {
    const e = err?.error;
    if (e?.validationErrors) {
      const first = Object.values(e.validationErrors)[0];
      if (first) return String(first);
    }
    if (e?.message) return e.message;
    if (err.status === 0) return 'Cannot reach the server. Is the backend running on port 8080?';
    return 'Something went wrong. Please try again.';
  }
}
