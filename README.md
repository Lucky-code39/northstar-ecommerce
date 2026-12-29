# Northstar — E-commerce & Order Management

Northstar is a portfolio e-commerce application built with React, Vite, Java 21, Spring Boot, Spring Security, JWT, JPA/Hibernate and MySQL-compatible persistence.

## Repository layout

```text
northstar/
├── backend/   # Spring Boot REST API
└── frontend/  # React + Vite storefront
```

## Local development

### Backend

Create a MySQL database named `ecommerce_db`. Configure `DB_USERNAME`, `DB_PASSWORD` and `ECOMMERCE_JWT_SECRET` in the backend run configuration. For local email-based password recovery, also configure `MAIL_USERNAME` and `MAIL_APP_PASSWORD`.

Run from `backend/` on Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

### Frontend

Run from `frontend/`:

```bash
npm ci
npm run dev
```

Open `http://localhost:5173`.

## Production notes

The backend includes an `application-prod.properties` profile and a Java 21 Dockerfile. The production profile expects an externally managed MySQL-compatible database and uses Hibernate schema validation rather than automatic schema updates. The frontend requires `VITE_API_BASE_URL` at production build time.

Email-based password recovery is retained for local development and disabled in the free public demo profile. The application does not integrate a payment gateway, shipping provider or real fulfilment service; checkout is simulated.

Before deployment, verify the selected database provider against the application's real schema, Hibernate-generated SQL, pessimistic locking and checkout transaction behaviour. Do not import the database backup into a cloud database until that compatibility check succeeds.

## Security

Never commit `.env` files, passwords, app passwords, JWT secrets, database dumps or production credentials. Use the hosting provider's secret environment-variable settings.
