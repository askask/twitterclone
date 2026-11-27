FROM sapmachine:25-jdk-headless AS openApi

ENV HOME=/opt/backend
WORKDIR $HOME
RUN mkdir -p $HOME

ADD backend/gradlew $HOME
ADD backend/gradle/wrapper $HOME/gradle/wrapper
ADD backend/build.gradle $HOME
ADD backend/settings.gradle $HOME
RUN /opt/backend/gradlew dependencies --no-daemon

COPY backend/. $HOME
ENV SPRING_PROFILES_ACTIVE=openapi
RUN /opt/backend/gradlew clean generateOpenApiDocs --no-daemon -x test


FROM node:26-alpine AS build

ENV HOME=/usr/src/app
WORKDIR $HOME
RUN mkdir -p $HOME

ADD frontend/package.json $HOME
ADD frontend/package-lock.json $HOME
RUN npm install

RUN apk add --no-cache gettext

COPY frontend/. $HOME

COPY frontend/src/environments/environment.ts $HOME
ARG BASE_PATH
ARG OIDC_ISSUER_URI
ARG OIDC_CLIENT_ID
RUN envsubst < ./environment.ts > src/environments/environment.ts

COPY --from=openApi /opt/backend/build/openapi.json /
RUN npx ng-openapi -i /openapi.json -o /src/api

ARG ENVIRONMENT=production
RUN npm run build -- frontend --configuration=${ENVIRONMENT}


FROM nginx

COPY docker/frontend/nginx.conf /etc/nginx/nginx.conf
COPY --from=build /usr/src/app/dist/frontend/browser /usr/share/nginx/html
