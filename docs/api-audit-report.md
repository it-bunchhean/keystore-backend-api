# API Audit Report

Audit date: 2026-12-30

## 1. Executive Summary

- **REST endpoints discovered:** 49. All route mappings are below the servlet context path `/api/v1`.
- **Endpoints with valid HTTP test results:** 0. No live network request was made.
- **Endpoint results:** 0 PASS, 0 FAIL, 49 BLOCKED pending a dedicated test database and full application-context integration tests.
- **Security findings:** one high impact authorization gap was found and fixed for role management; one rate limiter registration gap and one caller-controlled rate-limit key bypass were fixed. The fixes have unit/build coverage as described below, but the full security filter chain has not been verified against a running application.
- **Payment API:** no REST mappings are implemented in the payment controller classes, so there are no payment endpoints to test.

The environment has Java 21, Gradle 8.14.5, Docker, a configured `.env`, and a running persistent `keystore-db` container. That database was not used because it is not an isolated test database. The current test profile does not override the database connection and would inherit the `.env` configuration. The existing Spring context test was therefore not run.

## 2. Endpoint Testing Results

`BLOCKED` means the endpoint was inventoried but not exercised. Expected success status codes below are inferred from controller code, not observed responses. No endpoint is marked PASS.

| Method | Endpoint | Authentication | Test Result | HTTP Status | Notes |
|---|---|---|---|---:|---|
| GET | `/api/v1/` | Public | BLOCKED | 200 | Root status message; application not started with isolated DB. |
| GET | `/api/v1/health` | Public | BLOCKED | 200 | Health string response. |
| POST | `/api/v1/auth/register` | Public | BLOCKED | 201 | `RegisterRequest` → `UserResponse`; role seed and DB required. |
| POST | `/api/v1/auth/login` | Public | BLOCKED | 200 | `LoginRequest` → `AuthResponse`; sets refresh cookie. |
| POST | `/api/v1/auth/refresh` | Public | BLOCKED | 200 | Refresh cookie or optional `RefreshTokenRequest`. |
| POST | `/api/v1/auth/logout` | Public | BLOCKED | 204 | Revokes refresh token when supplied and clears cookie. |
| POST | `/api/v1/roles` | Admin (fixed in code) | BLOCKED | 201 | `RoleRequest` → `RoleResponse`. |
| GET | `/api/v1/roles/{id}` | Admin (fixed in code) | BLOCKED | 200 | `RoleResponse`; missing role behavior not exercised. |
| GET | `/api/v1/roles/search?name=...` | Admin (fixed in code) | BLOCKED | 200 | Returns domain `Role`. |
| GET | `/api/v1/roles` | Admin (fixed in code) | BLOCKED | 200 | `List<RoleResponse>`. |
| DELETE | `/api/v1/roles/{id}` | Admin (fixed in code) | BLOCKED | 204 | Delete behavior not exercised. |
| POST | `/api/v1/roles/users/{userId}/assign?roleName=...` | Admin (fixed in code) | BLOCKED | 200 | Controller declares `RoleResponse` but returns an empty body. |
| POST | `/api/v1/roles/users/{userId}/remove?roleName=...` | Admin (fixed in code) | BLOCKED | 200 | Controller declares `RoleResponse` but returns an empty body. |
| GET | `/api/v1/roles/users/{userId}` | Admin (fixed in code) | BLOCKED | 200 | `Set<RoleResponse>`. |
| GET | `/api/v1/products` | Public | BLOCKED | 200 | Paged active products. |
| GET | `/api/v1/products/admin` | Admin | BLOCKED | 200 | Paged all products. |
| GET | `/api/v1/products/id/{productId}` | Admin | BLOCKED | 200 | Product by ID. |
| GET | `/api/v1/products/{slug}` | Public | BLOCKED | 200 | Product by slug. |
| PUT | `/api/v1/products/{productId}` | Admin | BLOCKED | 200 | `UpdateProductRequest` → `ProductResponse`. |
| GET | `/api/v1/products/{productId}/variants` | Admin | BLOCKED | 200 | Paged variants. |
| GET | `/api/v1/products/{productId}/variants/{variantId}` | Admin | BLOCKED | 200 | Variant lookup. |
| POST | `/api/v1/products` | Admin | BLOCKED | 201 | `CreateProductRequest` → `ProductResponse`. |
| DELETE | `/api/v1/products/{productId}` | Admin | BLOCKED | 204 | Delete behavior not exercised. |
| POST | `/api/v1/products/{productId}/variants` | Admin | BLOCKED | 201 | `VariantRequest` → `VariantResponse`. |
| PATCH | `/api/v1/products/{productId}/variants/{variantId}` | Admin | BLOCKED | 200 | `VariantRequest` → `VariantResponse`. |
| DELETE | `/api/v1/products/{productId}/variants/{variantId}` | Admin | BLOCKED | 204 | Deactivation behavior not exercised. |
| GET | `/api/v1/categories` | Public | BLOCKED | 200 | Active category list. |
| GET | `/api/v1/categories/{id}` | Public | BLOCKED | 200 | Active category lookup. |
| POST | `/api/v1/categories` | Admin | BLOCKED | 201 | `CategoryRequest` → `CategoryResponse`. |
| GET | `/api/v1/cart` | Authenticated | BLOCKED | 200 | Current user's cart. |
| DELETE | `/api/v1/cart` | Authenticated | BLOCKED | 204 | Clears current user's cart. |
| GET | `/api/v1/cart/items` | Authenticated | BLOCKED | 200 | Current user's cart items. |
| POST | `/api/v1/cart/items` | Authenticated | BLOCKED | 201 | `CartItemRequest` → `CartItemResponse`. |
| PUT | `/api/v1/cart/items/{itemId}` | Authenticated | BLOCKED | 200 | `UpdateCartItemRequest` → `CartItemResponse`. |
| DELETE | `/api/v1/cart/items/{itemId}` | Authenticated | BLOCKED | 204 | Ownership enforced in service query. |
| GET | `/api/v1/addresses` | Authenticated | BLOCKED | 200 | Current user's addresses. |
| GET | `/api/v1/addresses/{addressId}` | Authenticated | BLOCKED | 200 | Ownership scoped by user ID in service. |
| POST | `/api/v1/addresses` | Authenticated | BLOCKED | 201 | `AddressRequest` → `AddressResponse`. |
| PUT | `/api/v1/addresses/{addressId}` | Authenticated | BLOCKED | 200 | Owner-scoped update. |
| PATCH | `/api/v1/addresses/{addressId}/default` | Authenticated | BLOCKED | 200 | Sets owner address as default. |
| DELETE | `/api/v1/addresses/{addressId}` | Authenticated | BLOCKED | 204 | Owner-scoped delete. |
| GET | `/api/v1/orders` | Authenticated | BLOCKED | 200 | Current user's orders. |
| GET | `/api/v1/orders/{orderId}` | Authenticated | BLOCKED | 200 | Owner-scoped order lookup. |
| POST | `/api/v1/orders` | Authenticated | BLOCKED | 201 | `PlaceOrderRequest` → `OrderResponse`. |
| PATCH | `/api/v1/orders/{orderId}/status` | Admin | BLOCKED | 200 | `OrderStatusRequest` → `OrderResponse`. |
| GET | `/api/v1/products/{productId}/reviews` | Public | BLOCKED | 200 | Product reviews. |
| POST | `/api/v1/reviews` | Authenticated | BLOCKED | 201 | `ReviewRequest` → `ReviewResponse`. |
| PATCH | `/api/v1/reviews/{reviewId}` | Authenticated | BLOCKED | 200 | `ReviewUpdateRequest` → `ReviewResponse`; owner check in service. |
| DELETE | `/api/v1/reviews/{reviewId}` | Authenticated | BLOCKED | 204 | Owner check in service. |

No live request was sent to the running application during this audit. Three temporary MockMvc requests to `/roles` used a web slice that did not apply the project's security filters, so those responses are invalid as endpoint results and are excluded. The successful Gradle test run covers a rate limiter unit test and product service unit tests, not valid HTTP API behavior.

## 3. Failed Tests

There are no application endpoint test failures because endpoint tests were not completed.

A temporary MockMvc role authorization test was attempted and returned 200 for requests that should have passed through the project's security chain. The web slice did not apply the security configuration as expected; this was a test harness issue, not evidence that the production route is accessible. The temporary test was removed instead of treating that result as an application finding. Full-chain authorization remains BLOCKED and needs a correctly configured integration test.

## 4. Missing Configuration

- `application-test.yml` sets a port and log level only. It does not configure an isolated datasource or disable inheritance from `.env`.
- `.env` contains populated DB and JWT settings. Values are intentionally omitted. The target DB identity was not treated as safe for tests.
- `V1__init.sql` is empty (0 bytes). The application currently relies on Hibernate `ddl-auto: update` for schema creation/update. There is no executable initial migration to validate.
- Docker Compose defines a PostgreSQL service with a persistent named volume. A healthy `keystore-db` container is running, but it was left untouched and was not used as a test database.
- `APP_CORS_ALLOWED_ORIGINS` is listed in `.env.example` but is not declared in the existing `.env`; `SecurityConfig` reads `app.cors.allowed-origins`, which is not mapped from that environment variable in the shared application configuration. The localhost fallback therefore applies unless the property is supplied another way. This was documented but not changed because it affects shared production configuration.
- Springdoc is configured at `/api/v1/api-docs` and `/api/v1/swagger-ui.html`; availability was not checked because the app was not started.

## 5. Security Findings

### HIGH — Role administration was available to any authenticated user

`/roles` had no method-level or URL-level admin restriction, while general security only required authentication. Role creation, assignment, removal, and deletion could therefore be invoked by a regular signed-in user. Added an admin restriction on the controller and `/roles` routes in `SecurityConfig`. Full-chain runtime verification is still pending.

### MEDIUM — Rate limiter was not registered for controller paths

The application uses `/api/v1` as a servlet context path, while MVC interceptor patterns match controller paths without the context path. The original `/api/**` registration did not match mapped paths such as `/products`. Changed the interceptor mapping to `/**`. Unit behavior is covered; runtime registration across all mapped routes is not yet integration-tested.

### MEDIUM — A caller could evade per-client rate limits by changing `X-API-KEY`

The header was not authenticated or validated anywhere in the inspected code, but it selected a separate in-memory bucket. The limiter now keys on the remote IP and ignores this caller-controlled header. Reverse proxy configuration must still ensure the application receives a trustworthy client address; forwarded headers are not currently configured here.

### MEDIUM — In-memory limiter is per process and has unbounded bucket retention

Counters reset on restart, are not shared across application instances, and the map never evicts client keys. For multi-instance deployment or high client churn, use a shared limiter store with bounded lifecycle/cleanup. Do not evict active buckets casually, as that can reset quotas.

### LOW — Security error responses are not JSON-consistent

The security entry point and access-denied handler use `sendError`, and the expired JWT filter writes plain text. These paths differ from the JSON `ErrorResponse` used by the application exception handler.

### LOW — CORS environment variable is not wired to the consumed property

`.env.example` documents `APP_CORS_ALLOWED_ORIGINS`, but `SecurityConfig` reads `app.cors.allowed-origins`. The shared application configuration has no mapping between them, so the documented environment variable does not control the allowlist. This was left unchanged to avoid editing shared production configuration during the audit.

### INFORMATIONAL — Access JWTs are not revoked on logout

Logout revokes the refresh token; already issued stateless access JWTs remain usable until their configured expiry. Current default access token duration is configured through environment rather than verified here.

### Positive code-review observations

- Passwords are encoded with BCrypt.
- Refresh tokens are hashed before persistence, rotated on refresh, and reuse of a revoked token triggers revocation of the user's remaining tokens.
- Cart item, address, order, and review service operations use user-scoped lookups, which helps prevent IDOR. Endpoint tests are still required to verify those flows.
- Request DTOs use Jakarta Bean Validation for many required fields and ranges.
- CSRF is disabled for stateless bearer-token authentication. Refresh tokens are also accepted in an HttpOnly `SameSite=Lax` cookie, so browser deployment and proxy/TLS behavior should be verified.

## 6. Code Quality Recommendations

### Must Fix

- Add an isolated test datasource and full-context integration tests before claiming endpoint readiness.
- Replace the empty Flyway migration and Hibernate `ddl-auto: update` deployment behavior with versioned migrations before production schema evolution.
- Verify the `/roles` admin restrictions using the actual configured Spring Security filter chain.
- Confirm the application is behind a trusted proxy before using `getRemoteAddr()` for rate limiting; never trust arbitrary `X-Forwarded-For` values from clients.

### Should Improve

- Add repeatable API tests for authentication, role boundaries, validation/error shapes, cart and address ownership, order idempotency/stock, and refresh token rotation/reuse.
- Consider a shared rate-limit backend for multiple instances and add expiration/cleanup for client buckets.
- Make security filter failures use a consistent JSON error contract without logging request secrets.
- Map the deployment CORS environment variable to `app.cors.allowed-origins` in the appropriate deployment configuration and verify it with a CORS preflight test.
- Review `RoleController` assign/remove methods: their declared `RoleResponse` body type conflicts with the empty `ResponseEntity.ok().build()` response.
- Add indexes and query-plan checks for high-volume ownership/list lookups after traffic patterns are known.

### Optional Improvements

- Expand OpenAPI security and response documentation, including 401/403/404/409/429 responses.
- Add pagination/maximum page-size bounds to all pageable endpoints.
- Consider separate integration suites for repository behavior and API-level behavior to keep fast unit tests independent.

## 7. Automated Test Coverage

- Existing: `ProductServiceTest` has two unit tests for product update behavior and duplicate slug conflict.
- Added: `RateLimitInterceptorTest` checks quota exhaustion, response status/body, quota headers, and that an arbitrary `X-API-KEY` does not change the client bucket.
- Executed successfully: `./gradlew test --tests com.it_chhean.ecommerce.rate_limit.RateLimitInterceptorTest --tests com.it_chhean.ecommerce.product.ProductServiceTest` (3 test methods total).
- Existing `KeyStoreApplicationTests` is a full `@SpringBootTest` context load test. It was not run because the test profile does not isolate its datasource from `.env`.
- No controller integration, repository, auth lifecycle, role boundary, or PostgreSQL tests have been executed. Testcontainers is not configured in the project.

## 8. Final Assessment

The backend has broad controller coverage and useful DTO validation, but API readiness is **not established**. No REST endpoint was actually exercised, the only database-backed context test is unsafe to run with the current test configuration, and the Flyway migration is empty. The two code-level security/rate-limit defects identified here were corrected, but production-readiness claims should wait for isolated PostgreSQL-backed integration tests and runtime verification of the Spring Security chain.
