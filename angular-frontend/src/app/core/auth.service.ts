import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthRequest } from '../models/auth-request';
import { AuthResponse } from '../models/auth-response';

const TOKEN_KEY = 'microservices_auth_token';
const USER_INFO_KEY = 'microservices_user_info';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  constructor(private api: ApiService) {}

  login(request: AuthRequest): Observable<AuthResponse> {
    return this.api.login(request).pipe(
      tap(response => {
        localStorage.setItem(TOKEN_KEY, `${response.tokenType} ${response.accessToken}`);
        localStorage.setItem(USER_INFO_KEY, JSON.stringify(response.userInfo));
      })
    );
  }

  register(formData: FormData) {
    return this.api.register(formData);
  }

  logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_INFO_KEY);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getUserInfo(): any {
    const raw = localStorage.getItem(USER_INFO_KEY);
    return raw ? JSON.parse(raw) : null;
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
