# ExpenseFlow

A personal income and expense tracker. Sign up, sign in, record transactions, and see your
totals. **Angular 22** front end and a **Spring Boot 4** REST API secured with **JWT**.

**Live demo:** https://expenseflow-web.vercel.app (sign up with any email to try it). The API runs on a free Render instance that sleeps when idle, so the first request after a pause can take two to three minutes.

![Dashboard with balance, income, expenses and recent transactions](docs/screenshots/dashboard.png)

## Features

- Sign up and sign in; passwords are stored as BCrypt hashes
- Record income and expenses with a category, date and note; delete your own entries
- Summary of total income, total expenses and balance, computed with exact decimals
- Every user only ever sees and changes their own transactions

## Tech stack

| Layer | Technology |
|---|---|
| Web | Angular 22 (standalone components, signals, SSR with hydration), Tailwind CSS 4, Vitest |
| API | Java 17, Spring Boot 4.2, Spring Security, Spring Data JPA, Bean Validation, JJWT |
| Database | MySQL (tests run on in-memory H2) |

## How the security works

| Concern | How it is handled |
|---|---|
| Passwords | BCrypt hash on sign-up, `PasswordEncoder.matches()` on sign-in; never returned by the API |
| Who is calling | Sign-in returns a signed JWT (HS256, 2 h). A filter reads `Authorization: Bearer ...`; the transaction endpoints take the owner from the token, never from the request |
| Other people's data | Queries are always filtered by the token's email; someone else's id answers 404 |
| Account takeover | Registering an existing email returns 409 and never overwrites the account |
| Money | `BigDecimal` / `DECIMAL(15,2)`, so 0.10 + 0.20 is exactly 0.30 |
| Input | Bean Validation on every request; a `@RestControllerAdvice` returns field errors and hides internals |
| Browser access | CORS allows only the web app's origin |
| Secrets | DB password and JWT secret come from environment variables; nothing secret is committed |
| Web app | A route guard protects the dashboard; an HTTP interceptor adds the token to API calls only and signs out on 401 |

## API

| Method | Path | Auth | Body / result |
|---|---|---|---|
| POST | `/api/auth/register` | public | `{ email, name, password }` → 201, or 409 if the email is taken |
| POST | `/api/auth/login` | public | `{ email, password }` → `{ token, expiresIn, email, name }` |
| GET | `/api/transactions` | bearer | the caller's transactions, newest first |
| GET | `/api/transactions/summary` | bearer | `{ totalIncome, totalExpense, balance, transactionCount }` |
| POST | `/api/transactions` | bearer | `{ title, amount, type: INCOME or EXPENSE, category, transactionDate, note }` → 201 |
| DELETE | `/api/transactions/{id}` | bearer | 200, or 404 if it is not yours |

Every response has the shape `{ success, message, data }`, plus `errors` (field → reason) on a 400.

## Run it locally

**1. API** (`expense-api`, port 8082). Create a MySQL database, then either set environment variables

```bash
DB_URL=jdbc:mysql://localhost:3306/expenseflow
DB_USERNAME=root
DB_PASSWORD=your-password
JWT_SECRET=any-random-string-of-at-least-32-characters
```

or put the same values as Spring properties in `expense-api/src/main/resources/application-local.properties`
(`spring.datasource.password=...`, `app.jwt.secret=...`). Git ignores that file. Then:

```bash
cd expense-api
./mvnw spring-boot:run
```

The API refuses to start without a JWT secret of at least 32 characters.

**2. Web** (`expense-web`, port 4200). The API address is in `src/environments/environment.ts`.

```bash
cd expense-web
npm install
npm start
```

## Tests

```bash
cd expense-api && ./mvnw test                  # 15 tests: sign-up → sign-in → record flow on H2, access control, validation, CORS, JWT
cd expense-web && npx ng test --watch=false    # 10 tests: route guard, interceptor, components
```

## Project structure

```
expense-api/   Spring Boot API: controller, service, repository, entity, dto, security, exception
expense-web/   Angular app: components (login, register, dashboard), services, auth guard and interceptor
docs/       Angular study notes written while building the front end
```
