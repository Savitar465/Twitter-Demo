# Twitter Demo

A small Twitter-style demo application with a Spring Boot REST API and a Vue 3 frontend. Users can post tweets, follow each other, and view a timeline of posts from the people they follow.

## Project structure

| Directory | Description |
|---|---|
| `twiter-demo/` | Backend — Spring Boot (Java), JPA + PostgreSQL |
| `twiter-demo-front/` | Frontend — Vue 3 + Vite |

## Backend (`twiter-demo`)

Spring Boot application exposing a REST API on port **9091**.

**Tech stack:** Spring Boot 4, Spring Web MVC, Spring Data JPA, PostgreSQL, Lombok, Java 26.

### Requirements

- JDK 26
- A running PostgreSQL instance with a `twitter_demo` database

### Configuration

Database connection and server port are configured in `twiter-demo/src/main/resources/application.yaml`. Adjust the `spring.datasource` URL, username, and password to match your environment.

Note: `spring.jpa.hibernate.ddl-auto` is set to `validate`, so the database schema (tables for users, posts, and follows) must already exist — Hibernate will not create it for you.

### Run

```bash
cd twiter-demo
./mvnw spring-boot:run     # on Windows: mvnw.cmd spring-boot:run
```

### API endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get a user |
| `POST` | `/api/users` | Create a user |
| `POST` | `/api/users/{userId}/tweets` | Post a tweet |
| `GET` | `/api/users/{userId}/timeline` | Timeline of tweets from followed users (newest first) |
| `POST` | `/api/users/{userId}/follow/{followeeId}` | Follow another user |
| `GET` | `/api/users/{userId}/following` | List users being followed |

The backend also includes an in-memory timeline cache (`TimelineCacheService`) to speed up repeated timeline reads.

## Frontend (`twiter-demo-front`)

Vue 3 single-page app built with Vite. It shows a user list, a post composer, and the selected user's timeline.

### Requirements

- Node.js `^22.18.0 || >=24.12.0`

### Run

```bash
cd twiter-demo-front
npm install
npm run dev
```

The dev server proxies all `/api` requests to the backend at `http://localhost:9091` (see `vite.config.js`), so no CORS setup is needed — just make sure the backend is running first.

### Build for production

```bash
npm run build      # output in dist/
npm run preview    # preview the production build locally
```

## Development workflow

1. Start PostgreSQL and make sure the `twitter_demo` database and schema exist.
2. Start the backend: `cd twiter-demo && ./mvnw spring-boot:run`
3. Start the frontend: `cd twiter-demo-front && npm run dev`
4. Open the URL Vite prints (typically `http://localhost:5173`).
