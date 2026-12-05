# E-commerce Platform

Spring Boot REST API with JWT authentication and a React storefront. The application supports customer shopping and order history, plus administrator product and order management.

## Requirements

- Java 17
- MySQL 8 or compatible
- Node.js 18 or newer and npm

## Backend setup

The tracked `src/main/resources/application.properties` contains shared defaults and optionally imports `src/main/resources/application-local.properties` when run from the project root. That local file is ignored by Git and excluded from the packaged JAR. Set your MySQL password and a long random JWT signing secret in the local file. The seeded admin password is read directly from the `ADMIN_PASSWORD` environment variable, not either properties file. In PowerShell, set it before starting the API:

```powershell
$env:ADMIN_PASSWORD = "<a-strong-admin-password>"
```

Do not commit the local file or share its contents.

The default JDBC URL is `jdbc:mysql://localhost:3306/ecommerce?createDatabaseIfNotExist=true&serverTimezone=UTC`. MySQL creates the database if needed and the ORM manages tables. Optional settings include `DB_URL`, `FRONTEND_ORIGIN`, and `jwt.expiration`; environment variables can also override configuration values.

Run the API from the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. OpenAPI documentation is available at `http://localhost:8080/swagger-ui/index.html`.

## Frontend setup

In another terminal:

```powershell
Set-Location .\frontend
Copy-Item .env.example .env.local
npm install
npm run dev
```

The React app runs at `http://localhost:5173`. Set `VITE_API_URL` in `frontend/.env.local` if the API is hosted elsewhere. The backend's `FRONTEND_ORIGIN` must match the frontend origin.

## Roles

- **Customer:** browse and search products, manage a cart, place orders, and view order history.
- **Admin:** create, update, and delete products, and view all orders.

Registering creates a customer account. The administrator account is seeded at startup using the configured `ADMIN_PASSWORD`.

## Tests

Run backend tests with:

```powershell
.\mvnw.cmd test
```

Service tests use Mockito mocks for repositories, and controller tests use MockMvc with mocked services. They do not connect to a database. The application uses MySQL when run.

## Git workflow

Use `main` for stable releases, `develop` for integration, and `feature/<short-description>` branches for changes. Test and commit work on a feature branch, push that branch to GitHub, and merge only after review.
