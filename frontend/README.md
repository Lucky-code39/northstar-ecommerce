# Northstar — React storefront

## Requirements
- Node.js 20 or later
- Spring Boot backend

## Local development

```bash
npm ci
npm run dev
```

The local development server uses `http://localhost:8080` when `VITE_API_BASE_URL` is not supplied. Copy `.env.example` to `.env` if you want to configure it explicitly. Password recovery is enabled by default during local Vite development and uses the backend's Gmail SMTP configuration.

## Production build

Set these Vite build-time variables in the hosting provider:

- `VITE_API_BASE_URL` — full HTTPS URL of the deployed backend, without a trailing `/api`
- `VITE_ENABLE_PASSWORD_RESET=false` — hides the Forgot Password link and does not register the reset routes in the deployed frontend

Then run:

```bash
npm ci
npm run build
```

Vite embeds `VITE_*` values into the built frontend. Never put passwords, JWT secrets, database credentials or other private values in frontend environment variables.

## Tests

```bash
npm test
npm run build
```

Product images are served from `public/product-images/` and are included in the static build.
