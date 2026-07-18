import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="nav">
      <div class="container nav-inner">
        <a class="brand" routerLink="/matches" aria-label="CredX home">
          <span class="brand-mark">C</span>
          <span class="brand-word">Cred<span class="brand-x">X</span></span>
        </a>

        @if (auth.isAuthenticated()) {
          <nav class="nav-links">
            <a routerLink="/matches" routerLinkActive="active" class="nav-link">Matches</a>
            <a routerLink="/profile" routerLinkActive="active" class="nav-link">Profile</a>
          </nav>
          <div class="spacer"></div>
          <span class="who mono">{{ auth.email() }}</span>
          <button class="btn btn-secondary btn-sm" (click)="logout()">Sign out</button>
        } @else {
          <div class="spacer"></div>
          <span class="eyebrow">Smart Job Matching</span>
        }
      </div>
    </header>

    <main>
      <router-outlet />
    </main>
  `,
  styles: [
    `
      :host { display: block; min-height: 100%; }
      .nav {
        position: sticky;
        top: 0;
        z-index: 20;
        background: rgba(250, 250, 250, 0.8);
        backdrop-filter: saturate(180%) blur(8px);
        border-bottom: 1px solid var(--hairline);
      }
      .nav-inner { display: flex; align-items: center; gap: 20px; height: 56px; }
      .brand { display: inline-flex; align-items: center; gap: 8px; text-decoration: none; }
      .brand:hover { text-decoration: none; }
      .brand-mark {
        width: 26px; height: 26px; border-radius: 7px;
        display: grid; place-items: center;
        background: var(--ink); color: #fff;
        font-weight: 700; font-size: 14px;
      }
      .brand-word { font-weight: 700; font-size: 16px; color: var(--ink); letter-spacing: -0.02em; }
      .brand-x {
        background: linear-gradient(90deg, var(--g-develop-start), var(--g-preview-start) 55%, var(--g-preview-end));
        -webkit-background-clip: text; background-clip: text; color: transparent;
      }
      .nav-links { display: flex; align-items: center; gap: 4px; margin-left: 8px; }
      .nav-link {
        padding: 6px 12px; border-radius: var(--r-full);
        color: var(--body); font-size: 14px; text-decoration: none;
      }
      .nav-link:hover { background: var(--hairline-soft); text-decoration: none; }
      .nav-link.active { color: var(--ink); font-weight: 500; }
      .who { color: var(--mute); font-size: 12px; }
      @media (max-width: 560px) {
        .who { display: none; }
        .nav-links { margin-left: 0; }
      }
    `,
  ],
})
export class AppComponent {
  constructor(public auth: AuthService) {}

  logout(): void {
    this.auth.logout();
    window.location.assign('/login');
  }
}
