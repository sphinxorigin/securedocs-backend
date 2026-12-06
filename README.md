# SecureDocs Backend

I'm building SecureDocs for my Web Technologies course at HTW Berlin. The idea is a document portal where users can upload PDFs and share them with other users.

This repo contains the backend, built with Java 25, Spring Boot and Maven. The Vue frontend has its own repository.

## Links

- [Frontend repository](https://github.com/sphinxorigin/securedocs-frontend)
- [Live app](https://securedocs-dh61.onrender.com)
- [Backend API](https://securedocs-api-dh61.onrender.com/documents) — this is the submission link for Milestone 3.

## Current status — Milestone 4

Documents are stored in a PostgreSQL database on Render.

- `GET /documents` returns all saved documents, sorted by ID.
- `POST /documents` saves a new document and returns it with status `201 Created`. A missing or blank filename returns `400 Bad Request`.
- The code is split into entity (`Document`), request object (`DocumentRequest`), repository, service and controller.
- CORS allows `GET` and `POST` from the frontend URL.
- Tests run against an in-memory H2 database, so they need no credentials.

PDF uploads, downloads, login, sharing and revoking access are planned for later milestones.

## Project structure

| Path | Contents |
|---|---|
| `src/main/java/` | Spring Boot app, document entity, repository, service, REST controller and CORS configuration |
| `src/main/resources/application.properties` | Port and environment configuration |
| `src/test/` | Application and API tests, H2 test configuration |
| `pom.xml` | Maven configuration |
| `Dockerfile` | Multi-stage build using Java 25 |

The frontend code is in `securedocs-frontend`, not in this repo.

## Run locally

You need JDK 25 and the database environment variables (see Configuration). I use the **External Database URL** of the Render database for local development. From the repo root, run:

```sh
./mvnw spring-boot:run
```

The API is available at [http://localhost:8081/documents](http://localhost:8081/documents).

Start the frontend separately from its own repo. The backend allows requests from `http://localhost:5173` by default.

## Configuration

| Variable | Purpose | Local default |
|---|---|---|
| `PORT` | Backend port | `8081` |
| `FRONTEND_URL` | Allowed frontend origin; multiple origins can be separated by commas | `http://localhost:5173` |
| `DB_URL` | JDBC URL of the database, e.g. `jdbc:postgresql://<host>:5432/<database>` | none, required |
| `DB_USERNAME` | Database user | none, required |
| `DB_PASSWORD` | Database password | none, required |

The credentials are never committed. Render shows the database URL as `postgresql://user:password@host/database`. For Spring, it has to be split up: `DB_URL` gets `jdbc:postgresql://host:5432/database`, and user and password go into their own variables.

On Render, `FRONTEND_URL` is set to `https://securedocs-dh61.onrender.com`. Use the full origin without a trailing slash.

## Render deployment

The backend runs as the free web service `securedocs-api-dh61`. It uses this repo and the `main` branch.

| Setting | Value |
|---|---|
| Runtime | Docker |
| Root directory | Leave empty — repo root |
| Dockerfile path | `./Dockerfile` |
| Health check path | `/documents` |
| Plan | Free |
| `FRONTEND_URL` | `https://securedocs-dh61.onrender.com` |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | From the Render PostgreSQL database (Internal Database URL, same region as the backend) |

Render sets `PORT`. The Docker build runs the tests and creates the executable JAR.

The service is connected through the public Git URL, so I use **Manual Deploy** in Render after pushing changes. The free instance can go to sleep when inactive, which makes the first request take longer.

## Tests and build

```sh
./mvnw test
./mvnw package
```

The API tests start the backend on a random port with an H2 in-memory database. They check saving with `POST`, reading with `GET`, validation, and the CORS headers for allowed and other origins.

## Repository history

This repo was originally called `securedocs` and contained both parts of the app. I renamed it to `securedocs-backend` and moved the frontend into its own repo. The old commits are still here, and the frontend repo also keeps its earlier commit history.
