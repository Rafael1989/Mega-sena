import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';

// --- localStorage keys ---
const PKCE_VERIFIER_KEY  = 'auth_pkce_verifier';
const ID_TOKEN_KEY       = 'auth_id_token';
const ACCESS_TOKEN_KEY   = 'auth_access_token';
const TOKEN_EXPIRY_KEY   = 'auth_token_expiry';
const USER_INFO_KEY      = 'auth_user_info';

interface GoogleTokenResponse {
  access_token: string;
  id_token:     string;
  expires_in:   number;
  token_type:   string;
}

interface UserInfo {
  name?:    string;
  email?:   string;
  picture?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {

  async loadDiscoveryAndTryLogin(): Promise<void> {
    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');
    if (code) {
      await this.handleCallback(code);
    }
  }

  async login(): Promise<void> {
    const verifier  = this.generateSecureRandom(96);
    const challenge = await this.sha256Base64Url(verifier);
    const state     = this.generateSecureRandom(32);
    localStorage.setItem(PKCE_VERIFIER_KEY, verifier);

    const authParams = new URLSearchParams({
      response_type:         'code',
      client_id:             environment.oauthClientId,
      redirect_uri:          window.location.origin,
      scope:                 'openid profile email',
      state,
      code_challenge:        challenge,
      code_challenge_method: 'S256',
    });
    window.location.href =
      `https://accounts.google.com/o/oauth2/v2/auth?${authParams}`;
  }

  private async handleCallback(code: string): Promise<void> {
    const verifier = localStorage.getItem(PKCE_VERIFIER_KEY);
    console.log('[Auth] Callback. Verifier presente:', !!verifier);

    const body = {
      code,
      redirectUri:  window.location.origin,
      codeVerifier: verifier ?? '',
    };

    try {
      const resp = await fetch(`${environment.apiUrl}/auth/exchange`, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify(body),
      });

      if (!resp.ok) {
        const err = await resp.json().catch(() => ({}));
        console.error('[Auth] Token exchange falhou:', err);
        return;
      }

      const tokens: GoogleTokenResponse = await resp.json();
      localStorage.setItem(ID_TOKEN_KEY,     tokens.id_token);
      localStorage.setItem(ACCESS_TOKEN_KEY, tokens.access_token);
      localStorage.setItem(TOKEN_EXPIRY_KEY, String(Date.now() + tokens.expires_in * 1000));

      const [, b64] = tokens.id_token.split('.');
      const info: UserInfo = JSON.parse(atob(b64.replace(/-/g, '+').replace(/_/g, '/')));
      localStorage.setItem(USER_INFO_KEY, JSON.stringify({
        name: info.name, email: info.email, picture: info.picture,
      }));
      console.log('[Auth] Login bem-sucedido:', info.email);
    } catch (error) {
      console.error('[Auth] Erro no token exchange:', error);
    } finally {
      localStorage.removeItem(PKCE_VERIFIER_KEY);
      window.history.replaceState({}, '', '/');
    }
  }

  logout(): void {
    [ID_TOKEN_KEY, ACCESS_TOKEN_KEY, TOKEN_EXPIRY_KEY, USER_INFO_KEY]
      .forEach(k => localStorage.removeItem(k));
  }

  get isLoggedIn(): boolean {
    const expiry = localStorage.getItem(TOKEN_EXPIRY_KEY);
    return !!localStorage.getItem(ID_TOKEN_KEY) && !!expiry && Date.now() < Number(expiry);
  }

  get accessToken(): string {
    return localStorage.getItem(ID_TOKEN_KEY) ?? '';
  }

  get userName(): string {
    try {
      const info: UserInfo = JSON.parse(localStorage.getItem(USER_INFO_KEY) ?? '{}');
      return info.name ?? info.email ?? 'Usuario';
    } catch { return 'Usuario'; }
  }

  get userAvatar(): string {
    try {
      const info: UserInfo = JSON.parse(localStorage.getItem(USER_INFO_KEY) ?? '{}');
      return info.picture ?? '';
    } catch { return ''; }
  }

  private generateSecureRandom(length: number): string {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~';
    const buf   = new Uint8Array(length);
    crypto.getRandomValues(buf);
    return Array.from(buf, b => chars[b % chars.length]).join('');
  }

  private async sha256Base64Url(input: string): Promise<string> {
    const encoded = new TextEncoder().encode(input);
    const hashBuf = await crypto.subtle.digest('SHA-256', encoded);
    return btoa(String.fromCharCode(...new Uint8Array(hashBuf)))
      .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }
}
