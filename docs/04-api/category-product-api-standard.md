# Category & Product API Standard

**Version:** 1.0  
**Purpose:** Establish a consistent category and product API design, data model, validation rules, permissions, and response contracts across backend frameworks.

---

## 1. Purpose and Design Philosophy

The Category and Product modules provide the foundation of the GameStore catalog.

Regardless of whether the backend uses Spring Boot, NestJS, Express, Laravel, or another framework, the frontend should interact with these modules through the same predictable API contract.

### Core principles

1. **Consistency** — Keep endpoint names, HTTP methods, field names, and response structures consistent.
2. **Separation of concerns** — Categories organize products; products represent the items sold by the store.
3. **Shared catalog** — All authorized staff accounts access the same store catalog.
4. **Data integrity** — Prevent duplicate category names, duplicate SKUs, and invalid category relationships.
5. **Security** — Only ADMIN users can access category and product management endpoints.
6. **Predictability** — Use consistent validation, HTTP status codes, and error responses.

### Core relationship

```text
GameStore
   |
   +-- Categories
   |      |
   |      +-- Products
   |      +-- Products
   |      +-- Products
   |
   +-- Staff Accounts
          |
          +-- ADMIN
          +-- CASHIER
```

Categories and products belong to the store catalog, not individual staff accounts.

Do not add `user_id` ownership fields to categories or products unless the business model changes to support multiple independent stores.

---

## 2. Standard API Base URL

All endpoints should use the same versioned API prefix.

```text
/api/v1
```

The module endpoints are:

| Module | Base endpoint |
|---|---|
| Categories | `/api/v1/categories` |
| Products | `/api/v1/products` |

All protected requests must include:

```http
Authorization: Bearer <accessToken>
```

---

## 3. Authorization and Permissions

Both Category and Product management are ADMIN-only.

| Operation | ADMIN | CASHIER |
|---|---|---|
| View categories | Allowed | Denied |
| Create category | Allowed | Denied |
| Update category | Allowed | Denied |
| Change category status | Allowed | Denied |
| Delete category | Allowed | Denied |
| View products | Allowed | Denied |
| Create product | Allowed | Denied |
| Update product | Allowed | Denied |
| Change product status | Allowed | Denied |
| Delete product | Allowed | Denied |

### Expected behavior

- No valid access token → `401 Unauthorized`
- Valid token without ADMIN permission → `403 Forbidden`
- Valid ADMIN token → Continue request

The backend must enforce permissions. Hiding frontend buttons is not a security mechanism.

---

# 4. Category Module

## 4.1 Category Data Model

A category groups related products into a manageable collection.

### Standard fields

| Field | Type | Required | Description |
|---|---|---|---|
| `id` | UUID | System | Unique category identifier |
| `name` | string | Yes | Category name |
| `description` | string / null | No | Optional category description |
| `productsCount` | number | System | Number of associated products |
| `status` | enum | System | ACTIVE or INACTIVE |
| `createdAt` | datetime | System | Creation timestamp |
| `updatedAt` | datetime | System | Last update timestamp |

### Category status

```text
ACTIVE
INACTIVE
```

- ACTIVE: Category is available for product assignment.
- INACTIVE: Category is disabled and cannot be assigned to new or updated products.

Changing a category's status must not automatically change the status of its existing products.

### Database constraints

- Primary key: UUID.
- Category name is required.
- Category name must be unique, case-insensitively.
- Description is optional.
- Default status is `ACTIVE`.
- Store creation and update timestamps.
- Do not physically delete a category while products reference it.

---

## 4.2 Standard Category Endpoints

| Method | Endpoint | Responsibility |
|---|---|---|
| GET | `/api/v1/categories` | Retrieve all categories |
| GET | `/api/v1/categories/{id}` | Retrieve one category |
| POST | `/api/v1/categories` | Create a category |
| PUT | `/api/v1/categories/{id}` | Update category information |
| PATCH | `/api/v1/categories/{id}/status` | Update category status |
| DELETE | `/api/v1/categories/{id}` | Delete a category |

### 4.3 Get All Categories

**Endpoint**

```http
GET /api/v1/categories
```

**Successful response — 200 OK**

```json
[
  {
    "id": "a8e7b2e1-7f1c-4a2a-9f10-123456789001",
    "name": "PlayStation",
    "description": "PlayStation consoles and accessories",
    "productsCount": 12,
    "status": "ACTIVE",
    "createdAt": "2026-11-07T09:00:00",
    "updatedAt": "2026-11-07T09:00:00"
  }
]
```

**Design rules**

- Return a JSON array.
- Sort categories by name ascending.
- Return `productsCount` as a calculated value.
- Include both ACTIVE and INACTIVE categories.
- Never expose internal database entities directly.

### 4.4 Get Category by ID

**Endpoint**

```http
GET /api/v1/categories/{id}
```

**Successful response — 200 OK**

Return one category using the same structure as the category list item.

**Error cases**

- Category does not exist → `404 NOT_FOUND`
- Invalid UUID → `400 VALIDATION_ERROR`

### 4.5 Create Category

**Endpoint**

```http
POST /api/v1/categories
```

**Request body**

```json
{
  "name": "Nintendo",
  "description": "Nintendo consoles and accessories"
}
```

**Successful response — 201 Created**

Return the created category with all standard response fields.

**Validation rules**

| Field | Rule |
|---|---|
| `name` | Required, 1–100 characters |
| `description` | Optional, maximum 2000 characters |

**Business rules**

- Trim leading and trailing whitespace.
- Reject an empty category name.
- Category names must be unique regardless of letter casing.
- New categories start with `ACTIVE`.
- `productsCount` starts at zero.
- Generate the UUID and timestamps on the backend.

**Error cases**

- Invalid request → `400 VALIDATION_ERROR`
- Duplicate category name → `409 CONFLICT`

Example:

```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "A category with this name already exists."
}
```

### 4.6 Update Category

**Endpoint**

```http
PUT /api/v1/categories/{id}
```

**Request body**

```json
{
  "name": "Nintendo Consoles",
  "description": "Nintendo consoles and related accessories"
}
```

**Successful response — 200 OK**

Return the updated category.

**Design rules**

- PUT updates all editable category fields.
- Require the complete editable request body.
- The existing category name is allowed if it belongs to the same category ID.
- Changing the category name must not change product relationships.
- Do not allow clients to update `id`, `productsCount`, `status`, `createdAt`, or `updatedAt` through this endpoint.

**Error cases**

- Category does not exist → `404 NOT_FOUND`
- Duplicate name owned by another category → `409 CONFLICT`
- Invalid request → `400 VALIDATION_ERROR`

### 4.7 Update Category Status

**Endpoint**

```http
PATCH /api/v1/categories/{id}/status
```

**Request body**

```json
{
  "status": "INACTIVE"
}
```

**Successful response — 200 OK**

Return the updated category.

**Validation rules**

Allowed values:

```text
ACTIVE
INACTIVE
```

**Business rules**

- Only update the category status.
- Do not modify category name or description.
- Existing products remain associated with the category.
- An INACTIVE category cannot be assigned to new or updated products.
- Repeating the current status returns `409 CONFLICT`.

### 4.8 Delete Category

**Endpoint**

```http
DELETE /api/v1/categories/{id}
```

**Successful response**

```http
204 No Content
```

**Business rules**

- A category can only be deleted if it has no associated products.
- Never cascade-delete products when deleting a category.
- Use a database foreign key to protect referential integrity.

**Error cases**

| Scenario | HTTP status |
|---|---:|
| Category does not exist | 404 |
| Category still has products | 409 |
| Invalid UUID | 400 |

Example:

```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "This category cannot be deleted because it contains products."
}
```

---

# 5. Product Module

## 5.1 Product Data Model

A product represents an item available in the GameStore catalog.

### Standard fields

| Field | Type | Required | Description |
|---|---|---|---|
| `id` | UUID | System | Unique product identifier |
| `categoryId` | UUID | Yes | Associated category identifier |
| `categoryName` | string | System | Associated category name |
| `name` | string | Yes | Product name |
| `sku` | string | Yes | Unique stock keeping unit |
| `description` | string / null | No | Product description |
| `sellingPrice` | decimal | Yes | Product selling price |
| `imageUrl` | string / null | No | Product image reference |
| `status` | enum | System | ACTIVE or INACTIVE |
| `createdAt` | datetime | System | Creation timestamp |
| `updatedAt` | datetime | System | Last update timestamp |

### Product status

```text
ACTIVE
INACTIVE
```

- ACTIVE: Product is available for normal POS operations.
- INACTIVE: Product is disabled and unavailable for new sales.

Changing product status does not delete its historical records.

### Database constraints

- Primary key: UUID.
- `category_id` is a required foreign key.
- Product name is required.
- SKU is required and unique, case-insensitively.
- Selling price must be greater than or equal to zero.
- Description and image URL are optional.
- Default status is `ACTIVE`.
- Store creation and update timestamps.
- Category deletion must be restricted while products reference it.

---

## 5.2 Standard Product Endpoints

| Method | Endpoint | Responsibility |
|---|---|---|
| GET | `/api/v1/products` | Retrieve all products |
| GET | `/api/v1/products/{id}` | Retrieve one product |
| POST | `/api/v1/products` | Create a product |
| PUT | `/api/v1/products/{id}` | Update product information |
| PATCH | `/api/v1/products/{id}/status` | Update product status |
| DELETE | `/api/v1/products/{id}` | Delete a product |

### 5.3 Get All Products

**Endpoint**

```http
GET /api/v1/products
```

**Successful response — 200 OK**

```json
[
  {
    "id": "b8e7b2e1-7f1c-4a2a-9f10-123456789001",
    "categoryId": "a8e7b2e1-7f1c-4a2a-9f10-123456789001",
    "categoryName": "PlayStation",
    "name": "DualSense Wireless Controller",
    "sku": "PS5-CTRL-001",
    "description": "Wireless PlayStation 5 controller",
    "sellingPrice": 59.99,
    "imageUrl": null,
    "status": "ACTIVE",
    "createdAt": "2026-11-07T09:00:00",
    "updatedAt": "2026-11-07T09:00:00"
  }
]
```

**Design rules**

- Return a JSON array.
- Sort products by name ascending.
- Include ACTIVE and INACTIVE products.
- Include category ID and category name.
- Return `sellingPrice` as a numeric decimal.
- Never expose internal database entities directly.

### 5.4 Get Product by ID

**Endpoint**

```http
GET /api/v1/products/{id}
```

**Successful response — 200 OK**

Return one product using the same structure as the product list item.

**Error cases**

- Product does not exist → `404 NOT_FOUND`
- Invalid UUID → `400 VALIDATION_ERROR`

### 5.5 Create Product

**Endpoint**

```http
POST /api/v1/products
```

**Request body**

```json
{
  "categoryId": "a8e7b2e1-7f1c-4a2a-9f10-123456789001",
  "name": "DualSense Wireless Controller",
  "sku": "PS5-CTRL-001",
  "description": "Wireless PlayStation 5 controller",
  "sellingPrice": 59.99,
  "imageUrl": null
}
```

**Successful response — 201 Created**

Return the created product with all standard response fields.

**Validation rules**

| Field | Rule |
|---|---|
| `categoryId` | Required, valid UUID |
| `name` | Required, 1–200 characters |
| `sku` | Required, 1–50 characters |
| `description` | Optional, maximum 2000 characters |
| `sellingPrice` | Required, decimal, minimum 0.00 |
| `imageUrl` | Optional, maximum 2048 characters |

**Business rules**

1. Trim leading and trailing whitespace.
2. Normalize SKU to uppercase before saving.
3. SKU must be unique regardless of letter casing.
4. The selected category must exist.
5. The selected category must be ACTIVE.
6. New products start with `ACTIVE`.
7. Generate UUID and timestamps on the backend.
8. Do not accept `categoryName`, `status`, or system timestamps from the request.

**Error cases**

| Scenario | HTTP status |
|---|---:|
| Invalid request | 400 |
| Duplicate SKU | 409 |
| Category does not exist | 404 |
| Category is inactive | 409 |

Example duplicate SKU response:

```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "A product with SKU 'PS5-CTRL-001' already exists. Please use a different SKU."
}
```

Example missing category response:

```json
{
  "status": 404,
  "error": "NOT_FOUND",
  "message": "The selected category could not be found. Please select an existing category."
}
```

Example inactive category response:

```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "The selected category is inactive. Activate it before assigning products to it."
}
```

### 5.6 Update Product

**Endpoint**

```http
PUT /api/v1/products/{id}
```

**Request body**

```json
{
  "categoryId": "a8e7b2e1-7f1c-4a2a-9f10-123456789001",
  "name": "DualSense Wireless Controller - White",
  "sku": "PS5-CTRL-001",
  "description": "Updated product description",
  "sellingPrice": 64.99,
  "imageUrl": null
}
```

**Successful response — 200 OK**

Return the updated product.

**Design rules**

- PUT updates all editable product fields.
- Require the complete editable request body.
- The existing SKU is allowed if it belongs to the same product ID.
- A SKU already assigned to another product must be rejected.
- The category must exist and be ACTIVE.
- Do not allow clients to update `id`, `categoryName`, `status`, `createdAt`, or `updatedAt` through this endpoint.
- Changing the category must preserve the product identity.

**Important SKU rule**

When updating a product, check whether the SKU belongs to a different product.

```text
Current product:
ID  = product-001
SKU = PS5-CTRL-001

Update:
ID  = product-001
SKU = PS5-CTRL-001

Result: Allowed
```

```text
Existing product:
ID  = product-001
SKU = PS5-CTRL-001

Another product:
ID  = product-002
SKU = PS5-CTRL-002

Update product-002 with:
SKU = PS5-CTRL-001

Result: Rejected with 409 Conflict
```

**Error cases**

- Product does not exist → `404 NOT_FOUND`
- Duplicate SKU owned by another product → `409 CONFLICT`
- Category does not exist → `404 NOT_FOUND`
- Category is inactive → `409 CONFLICT`
- Invalid request → `400 VALIDATION_ERROR`

### 5.7 Update Product Status

**Endpoint**

```http
PATCH /api/v1/products/{id}/status
```

**Request body**

```json
{
  "status": "INACTIVE"
}
```

**Successful response — 200 OK**

Return the updated product.

**Business rules**

- Only update the product status.
- Do not modify its name, SKU, price, or category.
- INACTIVE products cannot be used for new POS sales.
- Existing sales history must remain unchanged.
- Repeating the current status returns `409 CONFLICT`.

### 5.8 Delete Product

**Endpoint**

```http
DELETE /api/v1/products/{id}
```

**Successful response**

```http
204 No Content
```

**Business rules**

- Delete the selected product only.
- Do not delete its category.
- Preserve referential integrity.
- Once sales and inventory modules are implemented, products referenced by historical records must not be physically deleted. Use a documented archival or inactive-status policy instead.

**Error cases**

| Scenario | HTTP status |
|---|---:|
| Product does not exist | 404 |
| Product cannot be deleted due to related records | 409 |
| Invalid UUID | 400 |

---

# 6. Standard Error Response

All frameworks should use the same general JSON error structure.

**Recommended format**

```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Request validation failed.",
  "timestamp": "2026-11-07T09:30:00Z"
}
```

### Standard error types

| HTTP status | Error | Meaning |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Invalid request data |
| 401 | `UNAUTHORIZED` | Missing or invalid authentication |
| 403 | `FORBIDDEN` | Insufficient permissions |
| 404 | `NOT_FOUND` | Requested resource does not exist |
| 409 | `CONFLICT` | Business rule or uniqueness conflict |
| 500 | `INTERNAL_SERVER_ERROR` | Unexpected server error |

**Design rules**

- Use consistent error field names.
- Return meaningful messages that can be displayed by the frontend.
- Never expose SQL statements, stack traces, database credentials, or internal implementation details.
- Use the same error structure across all modules.
- Validation errors may include an additional `details` field if the project needs field-level messages. Keep its format consistent across frameworks.

---

# 7. Backend Architecture Across Frameworks

Framework implementations may use different classes and patterns, but the API contract must remain unchanged.

| Responsibility | Spring Boot | NestJS | Express | Laravel |
|---|---|---|---|---|
| Controller | `CategoryController` | `CategoryController` | Category routes | Category Controller |
| Business logic | `CategoryService` | `CategoryService` | Category service | Category service |
| Database access | `CategoryRepository` | Repository / Prisma service | Repository / ORM | Eloquent Model |
| Request validation | Jakarta Validation | DTO + ValidationPipe | Validation middleware | Form Request |
| Authorization | Spring Security | Guards | Authorization middleware | Policies / Middleware |
| Error handling | `RestControllerAdvice` | Exception filters | Error middleware | Exception handler |

Apply the same structure to the Product module.

### Suggested logical folder structure

```text
src/
├── categories/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
│
├── products/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   └── service/
│
├── auth/
├── users/
├── config/
└── common/
    └── exception/
```

This is a logical reference, not a requirement to copy the exact folder structure into every framework.

---

# 8. Frontend Integration Standard

The frontend should not need framework-specific logic.

### Standard TypeScript models

**Category**

```typescript
export type CategoryStatus = 'ACTIVE' | 'INACTIVE';

export interface Category {
  id: string;
  name: string;
  description: string | null;
  productsCount: number;
  status: CategoryStatus;
  createdAt: string;
  updatedAt: string;
}
```

**Category request**

```typescript
export interface CategoryRequest {
  name: string;
  description: string | null;
}

export interface UpdateCategoryStatusRequest {
  status: CategoryStatus;
}
```

**Product**

```typescript
export type ProductStatus = 'ACTIVE' | 'INACTIVE';

export interface Product {
  id: string;
  categoryId: string;
  categoryName: string;
  name: string;
  sku: string;
  description: string | null;
  sellingPrice: number;
  imageUrl: string | null;
  status: ProductStatus;
  createdAt: string;
  updatedAt: string;
}
```

**Product request**

```typescript
export interface ProductRequest {
  categoryId: string;
  name: string;
  sku: string;
  description: string | null;
  sellingPrice: number;
  imageUrl: string | null;
}

export interface UpdateProductStatusRequest {
  status: ProductStatus;
}
```

### Frontend integration rules

1. Use the same property names as the backend response.
2. Use uppercase enum values (`ACTIVE`, `INACTIVE`).
3. Use `sellingPrice`, not `price`.
4. Use `categoryId` for product-category relationships.
5. Treat optional descriptions and image URLs as nullable.
6. Do not calculate or invent backend-owned values.
7. Use API services instead of static mock data.
8. Use the shared authentication interceptor for Bearer tokens.
9. Display backend error messages consistently.
10. Keep UI presentation separate from API data models.

---

# 9. API Testing Checklist

Every implementation should pass the same test scenarios.

### Categories

- [ ] ADMIN can retrieve all categories.
- [ ] ADMIN can retrieve a category by ID.
- [ ] ADMIN can create a category.
- [ ] Duplicate category name is rejected.
- [ ] ADMIN can update a category.
- [ ] Existing category name can remain unchanged.
- [ ] ADMIN can change category status.
- [ ] Invalid status is rejected.
- [ ] Repeating the current status returns 409.
- [ ] Category with products cannot be deleted.
- [ ] Category without products can be deleted.
- [ ] Missing category returns 404.
- [ ] CASHIER receives 403.

### Products

- [ ] ADMIN can retrieve all products.
- [ ] ADMIN can retrieve a product by ID.
- [ ] ADMIN can create a product.
- [ ] Duplicate SKU is rejected case-insensitively.
- [ ] Missing category is rejected.
- [ ] Inactive category is rejected.
- [ ] ADMIN can update a product.
- [ ] Existing SKU can remain unchanged for the same product.
- [ ] SKU belonging to another product is rejected.
- [ ] ADMIN can change product status.
- [ ] Invalid status is rejected.
- [ ] Repeating the current status returns 409.
- [ ] Product deletion respects related records.
- [ ] Missing product returns 404.
- [ ] CASHIER receives 403.

### General API behavior

- [ ] Missing token returns 401.
- [ ] Invalid token returns 401.
- [ ] ADMIN token grants access.
- [ ] CASHIER token does not grant access.
- [ ] Validation errors use the standard response format.
- [ ] Database constraints protect uniqueness and relationships.

---

# 10. Implementation Standards Across Projects

Use this checklist whenever implementing Categories and Products in a new backend framework.

- [ ] Follow `/api/v1/categories`.
- [ ] Follow `/api/v1/products`.
- [ ] Use the same HTTP methods and endpoint paths.
- [ ] Use UUID identifiers.
- [ ] Use the same request and response property names.
- [ ] Use the same status enum values.
- [ ] Enforce case-insensitive category-name uniqueness.
- [ ] Enforce case-insensitive SKU uniqueness.
- [ ] Validate category existence and status before product assignment.
- [ ] Enforce ADMIN-only access.
- [ ] Use consistent HTTP status codes.
- [ ] Use the standard JSON error structure.
- [ ] Preserve database relationships.
- [ ] Test the same scenarios with Postman.
- [ ] Keep frontend models independent of backend framework implementation.

---

# 11. Future Extension Boundaries

The initial Category and Product API should remain focused.

Do not add these responsibilities to the current modules unless the relevant business requirements are implemented:

| Future capability | Recommended module |
|---|---|
| Product stock quantity | Inventory |
| Stock receiving | Inventory / Stock Receiving |
| Stock adjustments | Inventory |
| Stock movement history | Inventory |
| Product sales history | Sales