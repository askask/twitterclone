# Twitter clone

A simple Twitter clone that allows posting tweets and viewing the timeline of all posts.
It consists of a backend written in Java/Spring Boot and a frontend written in TypeScript/Angular.
It uses PostgreSQL as a database and Keycloak as an authentication server.

## Demo

You can run the application by copying the `.env.sample` file to `.env` and executing `docker compose up`.

The user interface can be accessed at http://localhost:4200. The backend can be accessed at http://localhost:8080/swagger-ui/index.html.
The UI doesn't support posting yet, but there is a file containing sample data in `scripts/db-sample-data.sql`.

## Docker images

To create docker images for  `backend` and `frontend` (adjust build args for your deployment):

`docker build . -f docker/frontend/Dockerfile --build-arg BASE_PATH=http://localhost:8080 --build-arg OIDC_ISSUER_URI=http://localhost:8005/realms/twitterclone --build-arg OIDC_CLIENT_ID=tc-frontend` -t tc-frontend

`docker build backend -f docker/backend/Dockerfile` -t tc-backend

## Development

This project requires Java 25 and Node.js to run.

To run the backend, execute the following commands:
```
cd backend
SPRING_PROFILES_ACTIVE=devel ./gradlew bootRun
```
To run the frontend:
```
cd backend
./gradlew generateOpenApiDocs
cd ../frontend
npm install
npx ng-openapi -i ../backend/build/openapi.json -o ./src/api
npx ng serve
```

PostgreSQL and Keycloak can be run using docker compose: `docker compose up tc-db tc-keycloak`.

