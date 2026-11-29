# LoginRegisterFlow (Fullstack Authentication Flow)

A full-stack Authentication & Registration project with **Spring Boot** (Backend) and **Angular** (Frontend).

## Project Structure

```text
LoginRegisterFlow/
├── auth-api/          # Spring Boot Backend (Java 17, Spring Data JPA, MySQL)
├── auth-web/          # Angular Frontend (Angular 19+, Signals, Standalone Components)
├── ANGULAR_GUIDE.md   # Beginner guide for Angular and migration from older tutorials
└── README.md
```

## Getting Started

### 1. Backend (Spring Boot)
- **Directory:** `auth-api`
- **Default Port:** `8082`
- **Database:** MySQL (`prac`)
- **Run command:**
  ```bash
  cd auth-api
  ./mvnw spring-boot:run
  ```

### 2. Frontend (Angular)
- **Directory:** `auth-web`
- **Default Port:** `4200`
- **Run command:**
  ```bash
  cd auth-web
  npm start
  ```
- **Guide:** Read [ANGULAR_GUIDE.md](ANGULAR_GUIDE.md) for full project walkthrough and commands.
