# StockWise service boundaries

StockWise exposes independently testable service APIs, grouped by the product features they own. They share the current Spring Boot deployment so development remains simple; the request contracts and ownership boundaries are designed to allow extraction into separate deployables later.

## Identity service

Owns account creation, credential verification, and JWT issuance.

- `POST /api/auth/register`
- `POST /api/auth/login`

## Catalog service

Owns a signed-in account's product catalog. A product name is unique only within that account.

- `GET /api/items`
- `POST /api/items`

## Stock control service

Owns quantity changes and the immutable stock-movement audit trail. It only operates on the signed-in account's products.

- `PUT /api/items/{id}/quantity`
- `GET /api/items/{id}/movements`

## Dashboard service

Owns the account-scoped overview read model: catalog count, low-stock count, today's movements, low-stock products, and recent activity.

- `GET /api/dashboard`

## Extraction contract

All non-identity endpoints authenticate the bearer token and use its email subject as the account boundary. When a separate service deployment is needed, keep `JWT_SECRET` shared by the identity, catalog, stock-control, and dashboard services, or replace local token validation with a dedicated identity-provider introspection endpoint.
