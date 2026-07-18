import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { ApiResponse, AuthResponse, UserRole } from './models';

const TOKEN_KEY = 'credx.token';
const EMAIL_KEY = 'credx.email';
const ROLE_KEY = 'credx.role';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly base = '/api/auth';

  private readonly _token = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  readonly email = signal<string | null>(localStorage.getItem(EMAIL_KEY));
  readonly role = signal<UserRole | null>(localStorage.getItem(ROLE_KEY) as UserRole | null);
  readonly isAuthenticated = computed(() => !!this._token());

  constructor(private http: HttpClient) {}

  get token(): string | null {
    return this._token();
  }

  register(email: string, password: string, role: UserRole): Observable<ApiResponse<AuthResponse>> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${this.base}/register`, { email, password, role })
      .pipe(tap((res) => this.store(res.data)));
  }

  login(email: string, password: string): Observable<ApiResponse<AuthResponse>> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${this.base}/login`, { email, password })
      .pipe(tap((res) => this.store(res.data)));
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EMAIL_KEY);
    localStorage.removeItem(ROLE_KEY);
    this._token.set(null);
    this.email.set(null);
    this.role.set(null);
  }

  private store(auth: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, auth.accessToken);
    localStorage.setItem(EMAIL_KEY, auth.email);
    localStorage.setItem(ROLE_KEY, auth.role);
    this._token.set(auth.accessToken);
    this.email.set(auth.email);
    this.role.set(auth.role);
  }
}
