# Northstar — Spring Boot backend

Spring Boot REST API for the Northstar storefront. Base package: `com.lucky.ecommerce_api`.

## Requirements
- Java 21
- MySQL 8+ for local development
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Local configuration
Set these environment variables in your IDE run configuration or shell:

- `DB_USERNAME`
- `DB_PASSWORD`
- `ECOMMERCE_JWT_SECRET` (use a long, random secret of at least 32 bytes)
- `MAIL_USERNAME` (Gmail address used for local password recovery)
- `MAIL_APP_PASSWORD` (Gmail App Password; never commit it)

The local profile is the default. It connects to `jdbc:mysql://localhost:3306/ecommerce_db`, uses Hibernate `ddl-auto=update`, and enables local password recovery.

Run on Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Swagger UI locally: `http://localhost:8080/swagger-ui/index.html`.

## Production configuration
Set `SPRING_PROFILES_ACTIVE=prod`. The production profile expects:

- `DB_URL` — complete JDBC URL supplied by the selected MySQL-compatible database provider
- `DB_USERNAME`
- `DB_PASSWORD`
- `ECOMMERCE_JWT_SECRET`
- `APP_CORS_ALLOWED_ORIGINS` — exact frontend origin, for example `https://northstar-example.onrender.com`
- `PORT` — supplied automatically by Render

Production uses `ddl-auto=validate`, disables SQL output and Swagger, requires secure cookies, and disables email-based password recovery. Import and verify the database schema before starting the application with this profile. Do not use `ddl-auto=update` against the production database.

The Dockerfile builds and runs the application on Java 21. The production database must be reachable over TLS where the provider requires it; use the provider's exact JDBC URL and SSL parameters.

## Security and functionality
- Access and refresh tokens are separate; refresh tokens are stored as hashes and rotated.
- Refresh tokens use HttpOnly cookies. The CSRF cookie is readable by the frontend and receives the same Secure/SameSite settings.
- CORS is restricted to exact configured origins and credentials are enabled for cookie-based authentication.
- Public registration creates CUSTOMER accounts; ADMIN assignment must remain a trusted administrative operation.
- Checkout is simulated; there is no payment gateway or real fulfilment integration.
- Password recovery remains available locally and is disabled in the free deployment profile.

## Important deployment warning
The production profile is a configuration baseline, not proof that a specific free database provider is compatible. Test the existing schema, generated SQL, locking behaviour and checkout transactions against the selected provider before importing production data.
