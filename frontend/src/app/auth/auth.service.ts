import {inject, Service} from '@angular/core';
import {authCodeFlowConfig} from './auth.config';
import {OAuthService} from 'angular-oauth2-oidc';

@Service()
export class AuthService {
  private oauthService = inject(OAuthService);

  async init(): Promise<void> {
    this.oauthService.configure(authCodeFlowConfig);
    this.oauthService.setupAutomaticSilentRefresh();
    try {
      await this.oauthService.loadDiscoveryDocumentAndTryLogin();
    } catch (error) {
     console.error(error instanceof Error ? error.message : 'Keycloak not available');
    }
  }

  login(): void {
    this.oauthService.initCodeFlow();
  }
}
