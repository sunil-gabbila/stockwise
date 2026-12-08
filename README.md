# StockWise Inventory Manager

StockWise is a small-shop inventory and sales app. The backend is Java with Spring Boot, Maven, and MySQL. The frontend is React with JavaScript and Vite. Node.js and npm run the frontend development and build tools; the API remains on Java.

## Current project status

- The backend supports listing and creating catalog items, input validation, duplicate-name errors, reorder levels, stock quantity updates, and stock-movement history.
- The frontend has a responsive StockWise workspace, a live product catalog, a dashboard with low-stock alerts and recent activity, and an inventory page for recorded stock adjustments.
- The frontend supports sign-in, catalog management, stock adjustments, sales that automatically reduce inventory, and sales reports.

## Technology stack

- Java 17, Spring Boot, Spring MVC, Maven
- Spring Data JPA / Hibernate and MySQL
- Jakarta Bean Validation
- React with JavaScript, Vite, Node.js, and npm
- JUnit / Spring Boot Test, Vitest, and React Testing Library

## Requirements

- JDK 17 or later
- Maven 3.6.3 or later
- MySQL Server
- Node.js and npm

## Configure MySQL

Create the development database once:

```sql
CREATE DATABASE kodnest;
```

The default connection uses `localhost:3306`, database `kodnest`, and username `root`. In PowerShell, set environment variables if your MySQL URL or credentials differ:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/kodnest'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = 'your-local-password'
```

## Run locally

Start the backend from the `backend` folder in one terminal:

```powershell
cd backend
mvn spring-boot:run
```

Start the frontend from a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the Vite URL shown in the terminal, usually `http://localhost:5173`. The frontend proxies `/api` requests to the Spring Boot API at `http://localhost:9090`.

Set a long random JWT signing secret before starting the backend:

```powershell
$env:JWT_SECRET = 'replace-with-a-long-random-local-development-secret'
```

## Sign in and API testing

Open `http://localhost:5173/register` to create an account, then use `http://localhost:5173/login` to sign in. Authenticated workspace URLs are `/overview`, `/products`, `/inventory`, `/sales`, and `/reports`.

For Postman, create `baseUrl` (`http://localhost:9090`) and `token` variables. Register or sign in first:

```http
POST {{baseUrl}}/api/auth/register
Content-Type: application/json

{"email":"owner@example.com","password":"StrongPass123!"}
```

Copy the response `accessToken` into `token`, then add `Authorization: Bearer {{token}}` to inventory requests. The protected endpoints are `GET/POST /api/items`, `PUT /api/items/{id}/quantity`, `GET /api/items/{id}/movements`, `GET/POST /api/sales`, `GET /api/reports/sales`, and `GET /api/dashboard`. Each account sees only its own inventory, sales, and reports.

## Run checks

From the `backend` folder, run the backend tests:

```powershell
cd backend
mvn test
```

From the `frontend` folder, run the frontend tests and production build:

```powershell
npm run test:run
npm run build
```

## Existing item endpoint

List catalog items with `GET http://localhost:9090/api/items`. The API returns saved items in name order.

Send a `POST` request to `http://localhost:9090/api/items` with JSON:

```json
{
  "name": "Sample item",
  "description": "An item created through the API",
  "quantity": 12,
  "reorderLevel": 3
}
```

A successful request returns `201 Created`. A blank name is rejected by request validation. A duplicate name, ignoring case and surrounding spaces, returns `409 Conflict` with an `ITEM_ALREADY_EXISTS` error code.

Update an item's stock with `PUT http://localhost:9090/api/items/{id}/quantity` and a non-negative whole number. The API records the difference as a stock movement when the quantity changes:

```json
{
  "quantity": 14,
  "reason": "New delivery"
}
```

Get live dashboard data from `GET /api/dashboard`, including catalog and low-stock counts, today's movement count, low-stock products, and recent movements. Get an individual product's full history from `GET /api/items/{id}/movements`.
