# API test plan — verified against Swagger (2026-11-27)

Base URI: http://localhost:8080/api/api — all responses: `content-type: application/json`,
wrapped in ApiResponse { success, code, message, data, timestamp }.

## Test data
| userId | username   | password    | purchaseLimit |
|--------|------------|-------------|---------------|
| user1  | john_doe   | password123 | 5000          |
| user2  | jane_smith | password123 (to confirm) | 3000 |
| user3  | admin_user | password123 | 10000         |

Product: `laptop1` = "Gaming Laptop", unitPrice 1299.99

## Verified behaviour
| Request | Status | code | Notes |
|---|---|---|---|
| POST /auth/login (valid) | 200 | LOGIN_SUCCESS | data: token (mock), username, userId, email |
| POST /auth/login (wrong password) | 401 | LOGIN_FAILED | data: null |
| GET /auth/user/user1 | 200 | SUCCESS | data: userId, username, email, purchaseLimit, currentSpent, remainingLimit |
| GET /auth/user/user4 | 404 | USER_NOT_FOUND | data: { userId } |
| POST /cart/{u}/items (valid) | 200 (not 201) | SUCCESS | data: itemId (UUID), productName, unitPrice, quantity |
| POST /cart/{u}/items (unknown product) | 404 | PRODUCT_NOT_FOUND | data: { productId } |
| GET /cart/{u} | 200 | SUCCESS | items[] (+ productId, totalPrice), subtotal/total = 0 until /calculate |
| PUT /cart/{u}/items/{itemId} | 200 | SUCCESS | data: itemId, totalPrice, **newQuantity** |
| PUT/DELETE unknown itemId | 404 | CART_ITEM_NOT_FOUND | data: { itemId } |
| DELETE /cart/{u}/items/{itemId} | 200 | SUCCESS | cart empty afterwards |

## Findings that affect the tests
- Prices are doubles (e.g. 3899.9700000000003): compare with a tolerance (0.01).
- Cart state lives in memory and is shared: one user per test class for parallel runs; restart the JAR to reset.
- Token is a mock; no security scheme in the OpenAPI.

## Still to check (before P8)
- quantity 0 / missing productId on add item
- /cart/{u}/calculate, /orders, /payments/process, /promotions/validate field names and statuses
- does creating an order empty the cart / change stock / currentSpent?

## Order & payment flow (verified with user3, laptop1 x1)
| Request | Status | code | Notes |
|---|---|---|---|
| POST /cart/{u}/calculate | 200 | SUCCESS | subtotal 1299.99, tax 103.9992 (8%), total 1403.9892 = subtotal + tax |
| POST /orders {userId} | 200 | SUCCESS | data: orderId (UUID), status CREATED, total (= cart total), createdAt |
| GET /orders/{orderId} | 200 | SUCCESS | data: orderId, userId, items[], total, status, paymentId (null before payment), createdAt |
| POST /payments/process (wrong amount) | 400 | PAYMENT_AMOUNT_MISMATCH | data: providedAmount, expectedAmount, orderId |
| POST /payments/process (exact total) | 200 | SUCCESS | data: orderId, status SUCCESS, paymentId (UUID), amount |
| GET /orders/{orderId} after payment | 200 | SUCCESS | status PAID, paymentId filled |
| GET /payments/{paymentId}/status | 200 | SUCCESS | data: paymentId, orderId, amount, status SUCCESS, processedAt |

## Side effects after payment
- Cart is emptied (items: []), checked after payment.
- User's currentSpent += total, remainingLimit -= total (user3: 0 → 1403.9892).
- This state persists until the JAR restarts: E2E assertions must be relative (before/after),
  and user3 hits PURCHASE_LIMIT_EXCEEDED after ~7 local runs → restart the JAR.
- Paying an order decrements stockQuantity/availableQuantity by the ordered quantity (laptop1 7 → 6); an unpaid order doesn't.
- Local runs: restart the JAR before ~5 runs (user3 purchase limit) or ~6 runs (laptop1 stock).