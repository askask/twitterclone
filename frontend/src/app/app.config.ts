import {ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners} from '@angular/core';
import {provideRouter} from '@angular/router';
import {routes} from './app.routes';
import {provideDefaultClient} from '../api';
import {environment} from '../environments/environment';
import {provideOAuthClient} from 'angular-oauth2-oidc';
import {AuthService} from './auth/auth.service';
import {authModuleConfig} from './auth/auth.config';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideDefaultClient({ basePath: environment.basePath }),
    provideAppInitializer(() => inject(AuthService).init()),
    provideOAuthClient(authModuleConfig),
  ]
};
