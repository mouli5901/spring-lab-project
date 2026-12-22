# Independent Makers Marketplace

A Spring Boot REST API for managing independent maker seller profiles and their product listings, backed by PostgreSQL and Spring Data JPA.

## Overview

Independent Makers Marketplace allows sellers (`SellerProfile`) to register their shop profiles and publish product listings (`Product`). Both sellers and products support searchable tags, full replacements (`PUT`), partial updates (`PATCH`), and tag-based filtering.

## Technologies Used

- **Java** (Java 21 target)
- **Spring Boot** (`4.2.1`)
- **Spring Web** (`spring-boot-starter-webmvc`)
- **Spring Data JPA** (`spring-boot-starter-data-jpa`)
- **Jakarta Bean Validation** (`spring-boot-starter-validation`)
- **PostgreSQL** (`org.postgresql:postgresql`)
- **Maven** (with included Maven Wrapper `mvnw` / `mvnw.cmd`)

## Package Structure

```text
edu.sst.independentmakersmarketplace
├── IndependentMakersMarketplaceApplication.java
├── controller
│   ├── ProductController.java
│   └── SellerProfileController.java
├── dto
│   ├── ProductCreateRequest.java
│   ├── ProductPatchRequest.java
│   ├── ProductReplaceRequest.java
│   ├── ProductResponse.java
│   ├── SellerProfileCreateRequest.java
│   ├── SellerProfilePatchRequest.java
│   ├── SellerProfileReplaceRequest.java
│   └── SellerProfileResponse.java
├── entity
│   ├── Product.java
│   └── SellerProfile.java
├── repository
│   ├── ProductRepository.java
│   └── SellerProfileRepository.java
└── service
    ├── ProductService.java
    └── SellerProfileService.java
```

## Database Setup

1. Ensure PostgreSQL is installed and running on `localhost:5432`.
2. Create the database:

```sql
CREATE DATABASE independent_makers_marketplace;
```

3. Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update` in `src/main/resources/application.properties`, so tables are created and updated automatically on startup.

## Environment Variable Configuration

`src/main/resources/application.properties` reads database credentials from environment variables so passwords are never hardcoded:

| Variable | Default Value | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/independent_makers_marketplace` | JDBC connection URL |
| `DB_USERNAME` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | *(none — required)* | PostgreSQL password |

Set them before running the application:

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="your_postgres_password"
# Optional overrides:
# $env:DB_URL="jdbc:postgresql://localhost:5432/independent_makers_marketplace"
# $env:DB_USERNAME="postgres"
```

**macOS / Linux (bash/zsh):**
```bash
export DB_PASSWORD="your_postgres_password"
```

## Application Startup

Run the application using the Maven Wrapper from the project root:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

## Architecture & Layers

### Entities & Relationship

- **`SellerProfile`**: Represents a maker's shop with `id`, `shopName`, `email` (unique and non-null at the database level), `description`, `tags` (`@ElementCollection`), and `products`.
- **`Product`**: Represents an item listed by a maker with `id`, `name`, `description`, `tags` (`@ElementCollection`), and `owner`.
- **One-to-Many / Many-to-One Relationship**:
  - One `SellerProfile` can own multiple `Product` records (`@OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)`).
  - Each `Product` must belong to exactly one `SellerProfile` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)` with `@JoinColumn(name = "owner_id", nullable = false)`).
  - `equals`, `hashCode`, and `toString` exclude the bidirectional association fields to prevent infinite recursion.

### DTOs

- **Create Requests (`SellerProfileCreateRequest`, `ProductCreateRequest`)**: Used for `POST`. All fields are mandatory (`@NotBlank`, `@NotEmpty`, `@NotNull`, `@Email`).
- **Replace Requests (`SellerProfileReplaceRequest`, `ProductReplaceRequest`)**: Used for `PUT`. All editable fields are mandatory because `PUT` replaces the entire resource state.
- **Patch Requests (`SellerProfilePatchRequest`, `ProductPatchRequest`)**: Used for `PATCH`. All fields are optional; `null` or omitted fields remain unchanged, while supplied text fields reject empty/blank strings via `@Pattern(regexp = ".*\\S.*")`.
- **Responses (`SellerProfileResponse`, `ProductResponse`)**: Returned by the API. They expose only safe fields (including `id`, and `ownerId` on `ProductResponse`) without leaking JPA entities or lazy collections.

### Repositories

- **`SellerProfileRepository`**:
  - `findByEmailIgnoreCase(String email)`: Case-insensitive lookup used to enforce unique seller emails.
  - `findDistinctByTag(String tag)`: Custom JPQL `@Query` joining `s.tags` with `LOWER(t) = LOWER(:tag)` and `DISTINCT` for exact, case-insensitive tag matching without duplicates.
- **`ProductRepository`**:
  - `findDistinctByTag(String tag)`: Custom JPQL `@Query` joining `p.tags` with `LOWER(t) = LOWER(:tag)` and `DISTINCT`.
  - `findByOwner_Id(Long ownerId)`: Derived query retrieving all products belonging to a given `SellerProfile` ID.

### Service Layer

- **`SellerProfileService`**: Validates requests, enforces case-insensitive email uniqueness (`409 Conflict` on duplicates), handles missing profiles (`404 Not Found`), applies `PUT` / `PATCH` semantics, and maps entities to `SellerProfileResponse`.
- **`ProductService`**: Verifies that the referenced `SellerProfile` (`ownerId`) exists before creating, replacing, patching, or listing products by owner (`404 Not Found` if missing), handles missing products, and maps entities to `ProductResponse`.

## REST API Endpoints

### Seller Profile Endpoints (`/api/profiles`)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/profiles` | Create a new seller profile | `201 Created` |
| `GET` | `/api/profiles` | List all seller profiles | `200 OK` |
| `GET` | `/api/profiles/{id}` | Get a seller profile by ID | `200 OK` |
| `PUT` | `/api/profiles/{id}` | Replace all fields of a seller profile | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | Partially update a seller profile | `200 OK` |
| `GET` | `/api/profiles/search?tag={tag}` | Search seller profiles by exact tag (case-insensitive) | `200 OK` |

### Product Endpoints (`/api/listings`)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/listings` | Create a new product listing | `201 Created` |
| `GET` | `/api/listings` | List all product listings | `200 OK` |
| `GET` | `/api/listings/{id}` | Get a product listing by ID | `200 OK` |
| `PUT` | `/api/listings/{id}` | Replace all fields of a product listing | `200 OK` |
| `PATCH` | `/api/listings/{id}` | Partially update a product listing | `200 OK` |
| `GET` | `/api/listings/search?tag={tag}` | Search product listings by exact tag (case-insensitive) | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List all products owned by a seller | `200 OK` |

## Example JSON Bodies

### Create Seller Profile (`POST /api/profiles`)

**Request:**
```json
{
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

### Create Product (`POST /api/listings`)

**Request:**
```json
{
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

## PUT vs. PATCH Behaviour

- **`PUT`** (`SellerProfileReplaceRequest` / `ProductReplaceRequest`): Replaces **all** editable fields. Every field is required and validated; omitting a field or sending `null` returns `400 Bad Request`. The generated `id` is preserved.
- **`PATCH`** (`SellerProfilePatchRequest` / `ProductPatchRequest`): Updates **only** the fields that are non-null in the request body.
  - Explicit `null` values or omitted fields leave the existing database values unchanged.
  - Supplying an empty or whitespace-only string (`""` or `"   "`) for a text field, an invalid email, or an empty `tags` array (`[]`) returns `400 Bad Request`.

## Expected HTTP Status Codes

- `200 OK`: Successful `GET`, `PUT`, or `PATCH` request.
- `201 Created`: Successful `POST` creation request.
- `400 Bad Request`: Validation failure (missing required fields on `POST`/`PUT`, invalid email, blank text, or empty `tags` on `PATCH`).
- `404 Not Found`: Requested seller profile, product, or `ownerId` does not exist.
- `409 Conflict`: Attempting to create or update a seller profile with an email already used by another seller (case-insensitive).

## Testing with Postman

1. Open Postman and click **Import**.
2. Select `Independent_Makers_Marketplace.postman_collection.json` from the project root.
3. Verify the collection variables under the **Variables** tab:
   - `baseUrl`: `http://localhost:8080`
   - `sellerId`: `1`
   - `productId`: `1`
4. Run **Seller Profile > Create profile** first, then **Product > Create product**, and update `sellerId` / `productId` if your database assigns different IDs.

## Verification Checklist

| # | Test Case | Expected Result | Actual Result |
|---|---|---|---|
| 1 | Successful seller creation (`POST /api/profiles`) | `201 Created` with generated `id` and saved seller fields. | |
| 2 | Successful product creation (`POST /api/listings`) | `201 Created` with generated `id`, product fields, and `ownerId`. | |
| 3 | Retrieve both records (`GET /api/profiles/{id}`, `GET /api/listings/{id}`) | `200 OK` returning matching seller and product JSON. | |
| 4 | Replace seller profile (`PUT /api/profiles/{id}`) | `200 OK` with all editable fields updated and `id` preserved. | |
| 5 | Patch one seller field while preserving others (`PATCH /api/profiles/{id}`) | `200 OK`; only the supplied field changes, `null`/omitted fields stay unchanged. | |
| 6 | Replace product (`PUT /api/listings/{id}`) | `200 OK` with all editable fields updated and `id` preserved. | |
| 7 | Patch one product field while preserving others (`PATCH /api/listings/{id}`) | `200 OK`; only the supplied field changes, `null`/omitted fields stay unchanged. | |
| 8 | Search using mixed-case tags (`GET .../search?tag=CeRaMiCs`) | `200 OK` returning matching records without duplicates. | |
| 9 | Search using a nonexistent tag (`GET .../search?tag=nonexistent`) | `200 OK` returning an empty array `[]`. | |
| 10 | Retrieve products belonging to an existing owner (`GET /api/listings/by-owner/{ownerId}`) | `200 OK` returning the owner's products (or `[]` if none). | |
| 11 | Retrieve products belonging to a nonexistent owner (`GET /api/listings/by-owner/9999`) | `404 Not Found`. | |
| 12 | Request a nonexistent seller (`GET /api/profiles/9999`) | `404 Not Found`. | |
| 13 | Request a nonexistent product (`GET /api/listings/9999`) | `404 Not Found`. | |
| 14 | Attempt duplicate seller email creation (`POST /api/profiles` with existing email, any case) | `409 Conflict`. | |
| 15 | Verify invalid input handling (blank `shopName`/`name`, invalid `email`, empty `tags`, or `""` in `PATCH`) | `400 Bad Request`. | |
| 16 | Restart the application and verify database persistence (`GET /api/profiles`, `GET /api/listings`) | `200 OK` returning previously saved records from PostgreSQL. | |
