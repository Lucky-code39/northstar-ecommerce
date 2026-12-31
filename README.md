# Northstar — E-commerce & Order Management Platform

Northstar is a full-stack e-commerce application built using Java, Spring Boot, React, and TiDB. It provides product discovery, customer authentication, shopping cart management, transactional checkout, order tracking, and administrative catalogue and order management.

**Live Application:** https://northstar-ecommerce-lime.vercel.app

**Backend:** https://northstar-backend-04u2.onrender.com

**Repository:** https://github.com/Lucky-code39/northstar-ecommerce

---

## Features

### Customer Features
- Customer registration and login.
- JWT-based authentication with refresh-token rotation.
- Product browsing and detailed product pages.
- Product search and category filtering.
- Price sorting and stock filtering.
- Server-side pagination.
- Shopping cart management.
- Checkout with stock validation.
- Order history and individual order details.
- Order status tracking.
- Password change functionality.

### Admin Features
- Role-based administrative access.
- Product creation and editing.
- Product activation and deactivation.
- Category management.
- Order management.
- Order status updates.
- Inventory updates through order processing and cancellation.

### Security
- Spring Security authentication and authorization.
- JWT access tokens.
- Refresh tokens stored using secure, HttpOnly cookies.
- Refresh-token rotation and revocation.
- CSRF protection.
- Role-based access control using `CUSTOMER` and `ADMIN` roles.
- Bean Validation for request validation.
- Environment-based configuration for credentials and secrets.
- CORS configuration for frontend-backend communication.

---

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Backend Framework | Spring Boot 4.1.3 |
| Security | Spring Security, JWT |
| ORM | Hibernate |
| Data Access | Spring Data JPA |
| Database | TiDB Cloud / MySQL-compatible |
| Frontend | React, JavaScript |
| Frontend Build Tool | Vite |
| Build Tool | Maven |
| Backend Hosting | Render |
| Frontend Hosting | Vercel |
| Version Control | Git and GitHub |

---

## Application Architecture

Northstar uses a layered backend architecture to separate responsibilities.

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic and transaction management |
| Repository | Performs database operations |
| Entity | Represents persistent database objects |
| DTO | Defines API request and response structures |
| Mapper | Converts entities into response DTOs |
| Security | Handles authentication, authorization and request protection |

The React frontend communicates with the Spring Boot backend through REST APIs.

---

## Database Design

The application uses relational database entities:

- Users
- Products
- Categories
- Carts
- Cart Items
- Orders
- Order Items
- Refresh Tokens
- Password Reset Tokens

JPA manages entity relationships and database persistence.

Production uses TiDB Cloud with Hibernate schema validation rather than automatic schema modification.

---

## Important Backend Workflows

### Authentication
1. A customer registers with account details.
2. The backend validates the request and stores the user securely.
3. On login, the backend issues a JWT access token.
4. A refresh token is stored in an HttpOnly cookie.
5. When the access token expires, the frontend can request a new access token using the refresh token.
6. Logout revokes the refresh-token session.

### Checkout and Inventory Management
1. The customer submits a checkout request.
2. The backend retrieves the customer's cart.
3. Products are retrieved using database row-level locking.
4. Stock availability is validated.
5. Product quantities are reduced.
6. An order and its order items are persisted within a transaction.
7. The cart is cleared after successful checkout.

If checkout fails, the transaction is rolled back.

### Order Cancellation
When an administrator cancels an eligible order, the backend restores the purchased quantities to product inventory.

The application uses transactional database operations and row-level locking to protect inventory updates from conflicting operations.

---

## API Overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register customer |
| POST | `/api/auth/login` | Authenticate user |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Logout |
| POST | `/api/auth/change-password` | Change password |
| GET | `/api/products` | Browse and search products |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/categories` | Browse categories |
| GET | `/api/cart` | Get shopping cart |
| POST | `/api/cart/items` | Add cart item |
| PUT | `/api/cart/items/{cartItemId}` | Update cart item |
| DELETE | `/api/cart/items/{cartItemId}` | Remove cart item |
| POST | `/api/orders/checkout` | Place an order |
| GET | `/api/orders` | Get customer order history |
| GET | `/api/orders/{orderId}` | Get order details |
| GET | `/api/admin/orders` | Admin order listing |
| PATCH | `/api/admin/orders/{orderId}/status` | Update order status |

The application also provides administrative product and category management endpoints.

---

## Local Installation and Setup

### Prerequisites
- Java 21
- Node.js and npm
- MySQL-compatible database
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Lucky-code39/northstar-ecommerce.git
cd northstar-ecommerce
```

### 2. Configure the backend

Navigate to the backend directory:

```bash
cd backend
```

Configure the required environment variables:

```text
DB_URL
TIDB_DB_USERNAME
TIDB_DB_PASSWORD
ECOMMERCE_JWT_SECRET
```

For a local MySQL database, configure the JDBC URL, username and password for your local environment.

Run the backend:

```bash
./mvnw spring-boot:run
```

### 3. Configure the frontend

Open another terminal:

```bash
cd frontend
npm install
```

Create a `.env` file:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the frontend:

```bash
npm run dev
```

The frontend will be available at:

`http://localhost:5173`

The backend will run on:

`http://localhost:8080`

---

## Deployment

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Production Database | TiDB Cloud |

Production configuration is supplied through environment variables.

The deployed backend uses HTTPS-compatible refresh-token cookies and production-specific security settings.

**Deployment consideration:** The free Render backend may sleep after a period of inactivity, so the first request after inactivity can take longer.

---

## Current Limitations

- No real payment gateway integration.
- No real delivery or shipment integration.
- Password recovery is disabled in the free production deployment because email delivery is not configured.
- The application uses simulated checkout rather than processing actual payments.

---

## Future Improvements

- Automated integration and concurrency testing.
- Payment gateway integration.
- Email notifications.
- Product reviews and ratings.
- Monitoring and observability improvements.

---

## Screenshots

### Storefront
![Northstar Storefront](screenshots/storefront.png)

### Product Collection
![Product Collection](screenshots/collection.png)

### Product Details
![Product Details](screenshots/product-details.png)

### Checkout
![Checkout](screenshots/checkout.png)

### Order History
![Order History](screenshots/order-history.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

---

## Author

**Lucky Raheja**

B.Tech — Computer Science and Engineering

- GitHub: https://github.com/Lucky-code39
- LinkedIn: https://www.linkedin.com/in/lucky-raheja-23a735297/
