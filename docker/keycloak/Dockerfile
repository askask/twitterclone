FROM blockstack/envsubst AS realm

ARG OIDC_CLIENT_SECRET
ADD realm.json /realm-export.json
RUN envsubst < /realm-export.json > /realm.json

FROM quay.io/keycloak/keycloak:26.8

COPY --from=realm /realm.json /opt/keycloak_import/realm.json
RUN /opt/keycloak/bin/kc.sh import --file /opt/keycloak_import/realm.json

CMD ["start-dev"]
