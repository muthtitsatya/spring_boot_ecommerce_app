# E-Commerce REST API Specification

## Status

This app currently has **no backend** — all data lives in `lib/core/app_data.dart` as static
in-memory Dart objects, and all "business logic" (filtering, favorites, cart totals) runs
client-side in `lib/src/controller/product_controller.dart`.

This document specifies the REST API a backend would need to implement to replace that static
data source, while preserving every operation the Flutter app currently performs. It is a
**proposed spec**, not a description of existing endpoints.

## Conventions

- Base URL: `https://api.example.com/v1`
- Format: JSON request/response bodies, `Content-Type: application/json`
- Auth: `Authorization: Bearer <token>` header on all endpoints under `/cart`, `/favorites`,
  `/orders`, and `/me` (the current app has no login screen, but favorites/cart are inherently
  per-user and require *some* identity — see [Authentication](#authentication))
- Money: integer amounts in the smallest currency unit (matches `Product.price`/`Product.off`,
  which are `int` in the current model), field suffixed `_price`
- Errors: standard envelope

```json
{
  "error": {
    "code": "PRODUCT_NOT_FOUND",
    "message": "No product exists with id 42"
  }
}
```

| HTTP status | Meaning |
|---|---|
| 400 | Validation error (bad body/query params) |
| 401 | Missing/invalid auth token |
| 404 | Resource not found |
| 409 | Conflict (e.g. quantity would go negative) |
| 500 | Server error |

---

## Data models

### Product

Maps to `lib/src/model/product.dart`.

```json
{
  "id": "prod_a53",
  "name": "Samsung Galaxy A53 5G",
  "type": "mobile",
  "price": 460,
  "off_price": 300,
  "is_available": true,
  "rating": 1.0,
  "about": "Lorem Ipsum is simply dummy text...",
  "images": [
    "https://cdn.example.com/products/a53_1.png",
    "https://cdn.example.com/products/a53_2.png"
  ],
  "sizes": {
    "numerical": ["41", "45"],
    "categorical": ["small", "medium", "large"]
  },
  "is_favorite": true
}
```

Field notes:
- `type` is one of the `ProductType` enum values: `all` (server never returns `all` on a
  product; it's a client-only "no filter" category), `watch`, `mobile`, `headphone`, `tablet`, `tv`
- `off_price`: nullable; present only when the product has a discount (`Product.off`).
  When present, it is the discounted price the client should charge, mirroring
  `ProductController.isPriceOff`/`calculateTotalPrice`.
- `sizes`: nullable; a product has **either** `numerical` (e.g. TV inch, watch mm) **or**
  `categorical` (S/M/L) sizes, never both populated with real data at once in current mock data,
  though the schema allows both for the multi-size watch case.
- `is_favorite` and per-user `quantity` are **not** global product properties in a real
  multi-user backend — they are moved to per-user sub-resources (`/favorites`, `/cart`) below.
  This is a deliberate deviation from the current client model, where they live directly on
  `Product` as shared mutable state.

### Category

Maps to `lib/src/model/product_category.dart`. The `icon` field is client-side presentation only
and is not served by the API — the client maps `type` to an icon locally (see `app_data.dart:168-193`).

```json
{ "type": "tablet", "product_count": 2 }
```

### Cart line item

Maps to the per-product `quantity` field plus `ProductController.cartProducts`.

```json
{
  "product_id": "prod_a53",
  "quantity": 2,
  "selected_size": "45",
  "unit_price": 300,
  "line_total": 600
}
```

`unit_price` is `off_price` if discounted, else `price` — same rule as
`ProductController.calculateTotalPrice`.

---

## Authentication

Not present in the current app (no login/signup screens exist). Included here because
`/cart` and `/favorites` are meaningless without a user scope on a real backend.

### `POST /auth/register`
```json
// request
{ "email": "user@example.com", "password": "secret" }
// response 201
{ "user_id": "usr_1", "token": "eyJhbGciOi..." }
```

### `POST /auth/login`
```json
// request
{ "email": "user@example.com", "password": "secret" }
// response 200
{ "user_id": "usr_1", "token": "eyJhbGciOi..." }
```

### `GET /me`
Returns the authenticated user's profile (backs `ProfileScreen`).
```json
// response 200
{ "user_id": "usr_1", "email": "user@example.com", "name": "..." }
```

---

## Products

### `GET /products`
Replaces `ProductController.allProducts` / `getAllItems()`.

Query params:
| Param | Type | Description |
|---|---|---|
| `type` | string | Filter by `ProductType` (mirrors `filterItemsByCategory`). Omit or `all` for no filter. |
| `favorite` | bool | If `true`, only the caller's favorited products (mirrors `getFavoriteItems`). Requires auth. |
| `page`, `page_size` | int | Pagination (not present client-side today, but needed once data isn't a fixed mock list). |

```
GET /products?type=tablet
```
```json
// response 200
{
  "items": [ { "id": "prod_tab_s7", "name": "Samsung Galaxy Tab S7 FE", "type": "tablet", ... } ],
  "page": 1,
  "page_size": 20,
  "total": 2
}
```

### `GET /products/{id}`
Backs `ProductDetailScreen`.
```json
// response 200
{ "id": "prod_a53", "name": "Samsung Galaxy A53 5G", ... }
// response 404 if not found
```

### `GET /categories`
Replaces `AppData.categories`.
```json
// response 200
{
  "items": [
    { "type": "all", "product_count": 8 },
    { "type": "mobile", "product_count": 1 },
    { "type": "watch", "product_count": 2 },
    { "type": "tablet", "product_count": 2 },
    { "type": "headphone", "product_count": 1 },
    { "type": "tv", "product_count": 2 }
  ]
}
```

---

## Favorites

Replaces the client-mutated `Product.isFavorite` boolean and
`ProductController.isFavorite(index)` / `getFavoriteItems()`. Requires auth.

### `GET /favorites`
Returns the caller's favorited products in full (equivalent to `GET /products?favorite=true`).

### `PUT /favorites/{productId}`
Marks a product as favorited (idempotent). Response `204`.

### `DELETE /favorites/{productId}`
Unmarks a product as favorited. Response `204`.

> The current client toggles favorite status with a single method
> (`ProductController.isFavorite`); the API splits this into `PUT`/`DELETE` for idempotency,
> since "toggle" isn't safely retryable over a network.

---

## Cart

Replaces `ProductController.cartProducts`, `addToCart`, `increaseItemQuantity`,
`decreaseItemQuantity`, `calculateTotalPrice`, `isEmptyCart`, `getCartItems`. Requires auth.
Cart is scoped to the authenticated user (a real backend cannot use global mutable `Product`
state the way the client currently does).

### `GET /cart`
```json
// response 200
{
  "items": [
    {
      "product_id": "prod_a53",
      "quantity": 2,
      "selected_size": null,
      "unit_price": 300,
      "line_total": 600
    }
  ],
  "total_price": 600
}
```
`total_price` mirrors `ProductController.totalPrice` / `calculateTotalPrice()`.

### `POST /cart/items`
Adds a product to the cart, or increments quantity if already present (mirrors `addToCart`,
which does `product.quantity++` then appends).
```json
// request
{ "product_id": "prod_a53", "quantity": 1, "selected_size": "45" }
// response 201 -> current cart item
```
- 400 if `product.is_available` is `false`.
- `selected_size` required if the product has a `sizes` object; otherwise omitted.

### `PATCH /cart/items/{productId}`
Sets an absolute quantity (mirrors `increaseItemQuantity`/`decreaseItemQuantity`, which
mutate `Product.quantity` by ±1 via the guarded setter that never allows negative values —
`lib/src/model/product.dart:21-23`).
```json
// request
{ "quantity": 3 }
```
- 409 if `quantity < 0`.
- Setting `quantity` to `0` removes the item (equivalent to decrementing to empty).

### `DELETE /cart/items/{productId}`
Removes the line item entirely. Response `204`.

### `DELETE /cart`
Empties the cart (useful after checkout or a "clear cart" action; no current UI for this, but
implied by `EmptyCart` widget state).

---

## Orders (checkout)

Not implemented client-side at all today — `CartScreen`'s "Buy Now" button is a no-op
(`onPressed: () {}`). Included because a cart with a total price implies checkout is the
intended next step; a real backend needs this to make the cart meaningful.

### `POST /orders`
Creates an order from the current cart contents and clears the cart on success.
```json
// request
{ "shipping_address": { "line1": "...", "city": "...", "country": "..." } }
// response 201
{
  "order_id": "ord_1",
  "items": [ { "product_id": "prod_a53", "quantity": 2, "unit_price": 300, "line_total": 600 } ],
  "total_price": 600,
  "status": "pending",
  "created_at": "2026-07-22T00:00:00Z"
}
```

### `GET /orders`
List the caller's past orders (would back a future order-history screen; no equivalent exists
in the current UI).

### `GET /orders/{id}`
Fetch a single order's detail/status.

---

## Mapping summary (client method → endpoint)

| `ProductController` method | Endpoint |
|---|---|
| `getAllItems()` | `GET /products` |
| `filterItemsByCategory(index)` | `GET /products?type=...` |
| `getFavoriteItems()` | `GET /products?favorite=true` or `GET /favorites` |
| `isFavorite(index)` (toggle) | `PUT`/`DELETE /favorites/{productId}` |
| `addToCart(product)` | `POST /cart/items` |
| `increaseItemQuantity`/`decreaseItemQuantity` | `PATCH /cart/items/{productId}` |
| `getCartItems()` | `GET /cart` |
| `calculateTotalPrice()` | `total_price` field on `GET /cart` |
| `isPriceOff(product)` | derived from presence of `off_price` |
| `switchBetweenProductSizes` | `selected_size` on `POST /cart/items` |
| *(no equivalent — no-op "Buy Now")* | `POST /orders` |
