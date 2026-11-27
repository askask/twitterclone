import {AuthConfig, OAuthModuleConfig} from 'angular-oauth2-oidc';
import {environment} from '../../environments/environment';

export const authCodeFlowConfig: AuthConfig = {
  issuer: environment.oidcIssuerUri,
  clientId: environment.oidcClientId,
  redirectUri: window.location.origin,
  postLogoutRedirectUri: window.location.origin,
  responseType: 'code',
  scope: 'openid profile email',
  showDebugInformation: true,
};

export const authModuleConfig: OAuthModuleConfig = {
  resourceServer: {
    allowedUrls: [environment.basePath],
    sendAccessToken: true,
  }
};
