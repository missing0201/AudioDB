# AudioDB

**Demo Video**

https://github.com/user-attachments/assets/dfc1946a-dffb-4a5b-83ad-cb4d382aacf6

AudioDB is a microservice backend for audiophile gear. It stores a catalogue of earphones (IEMs), headphones and DAC/amp players, with sound signatures for the earphones. On top of the catalogue sits a community layer: user profiles, a used-gear marketplace with trades and ratings, buyer–seller messaging, and secure image uploads.

It is built with Java 21 and Spring Boot 4, uses one PostgreSQL database per service, and is secured with Auth0. Every service ships as a Docker image.

**Frontend:** the React web app lives in its own repository, [AudioDB-Frontend](https://github.com/missing0201/AudioDB-Frontend). It is built with React 19, TanStack Query, Tailwind CSS and Auth0, and covers the catalogue, product comparison, the marketplace, trades, messaging and an admin area.

## Architecture

```
                 client
                   │  Bearer JWT (Auth0)
                   ▼
          ┌──────────────────┐
          │   Api-gateway    │ :8080   validates JWT, routes /api/** , strips "/api"
          └────────┬─────────┘
   ┌───────────┬───┴───────┬────────────┬─────────────┬─────────────┐
   ▼           ▼           ▼            ▼             ▼             ▼
Personal-   Player-     User-      Used-market-   Messaging-     Media-
audio :4000 :4002       :4003      :4004          :4005          :4006
   │ gRPC (JWT forwarded)            │  REST calls to User, Media,  │
   ▼                                 │  catalogue services          │
Sound-signature :4001 / gRPC :9001   └──────────────┬───────────────┘
                                         Messaging → Market (REST)
```

Each service owns its own PostgreSQL schema, versioned with Flyway. All of them share the `AudioDB-security` module, so JWT validation and permission mapping live in one place.

| Service | Port | What it does |
|---|---|---|
| **Api-gateway** | 8080 | Spring Cloud Gateway (WebMVC). Single entry point; checks the JWT and routes `/api/**` to the right service. |
| **Personal-audio-service** | 4000 | IEMs, headphones, driver types and user-submitted catalogue requests (22 endpoints). Calls Sound-signature-service over gRPC. |
| **Sound-signature-service** | 4001 / gRPC 9001 | Stores frequency-response "signatures". gRPC only, contract in `sound_signature_service.proto`. |
| **Player-service** | 4002 | DACs, amps and DAC/amp combos, modelled as a polymorphic type hierarchy. |
| **User-service** | 4003 | User profiles, keyed on the Auth0 subject id. |
| **Used-market-service** | 4004 | Listings with filtered, paged search, a trade workflow, and seller ratings. |
| **Messaging-service** | 4005 | One-to-one conversations, messages (with market-listing attachments) and read receipts. |
| **Media-service** | 4006 | Image upload, validation, resizing and access control. |
| **AudioDB-security** | – | Shared library: JWT issuer/audience checks, Auth0 permissions → Spring authorities, `CurrentUser` helper. |

## Highlights

- **56 REST endpoints** across 6 services, all reached through one gateway. A seventh service, for sound signatures, is gRPC only.
- **gRPC with Protocol Buffers** between the catalogue and the sound-signature service. A `BearerTokenForwardingInterceptor` passes the caller's JWT along, so the downstream service enforces the same permissions.
- **Auth0 + Spring Security.** Every service validates the token itself (defence in depth), with role and permission rules enforced by `@PreAuthorize`. Public read paths (catalogue, signatures, listing search, ratings, public profiles and public images) are configured per service and on the gateway. Writes need one admin permission per service: `admin:personal-audio`, `admin:player`, `admin:market` or `admin:media`.
- **Trade state machine.** `REQUESTED → ACCEPTED → SHIPPED → COMPLETED`, with `DECLINED` and `CANCELLED` exits. Illegal transitions are rejected with a clear error and unit-tested in `TradeStatusTest`. Ratings are only allowed on completed trades.
- **No double selling.** Listings and trades use optimistic locking (`@Version`), and a partial unique index in PostgreSQL allows only one accepted or shipped trade per listing. Accepting one request declines the others.
- **Catalogue requests.** Users can ask for a missing model or a correction. Admins approve or reject each request with an optional note, then make the edit themselves. Each user can have at most 20 requests waiting.
- **Marketplace search** uses JPA Specifications to filter by product, condition, country, currency, price range and status, with paged responses. Calls to other services go through `RestClient` with connect and read timeouts, and failures map to a clear `ExternalServiceException`.
- **Media pipeline.** Checks each file's real format (JPEG/PNG, not just the extension), enforces size limits, strips EXIF/GPS metadata, and creates thumbnail, medium and original sizes. Assets are public, private (owner only), or shared through per-user grants. Uploads start as `PENDING` until confirmed, and abandoned ones are cleaned up on a schedule. Storage sits behind a `StorageService` interface, so S3 can replace local disk.
- **Data integrity.** Flyway migrations with seed data, `ddl-auto=validate`, DTO validation, and global exception handlers that return clear error responses.
- **Docker.** A multi-stage Dockerfile per service: the Maven build happens in one stage and a slim JRE image runs the app.

## Testing

AudioDB is tested at two levels.

**Unit tests (JUnit)** cover the core business rules: trade transitions, rating rules, money handling, conversation keys, message handling and image processing.

```powershell
mvn test
```

**End-to-end API suite** ([`api-tests/`](api-tests/TESTING.md)): seven `.http` files drive the whole system through the gateway, using three real Auth0 users (admin, seller, buyer). They cover authentication, the catalogue and gRPC signatures, profiles, media upload and grants, a full trade from request to rating, and messaging, then clean up after themselves. Each request checks its status code and response body, including the negative cases: missing token (401), missing permission (403), bad input (400), unknown id (404), another user's resource, and illegal trade transitions.

The last full run: **231 checks, 0 failures** (1 December 2026). Catalogue requests, product image URLs and listing photo editing were added after that run.

You can run the suite headless in Docker, with no IDE needed. It writes a JUnit-style report to `api-tests/reports/`:

```powershell
powershell -ExecutionPolicy Bypass -File api-tests\run-api-tests.ps1
```

See [api-tests/TESTING.md](api-tests/TESTING.md) for the one-time Auth0 setup and the list of known issues.

## Tech stack

| Area | Tools |
|---|---|
| Language / framework | Java 21, Spring Boot 4, Spring Cloud Gateway, Lombok |
| Inter-service | REST (Spring `RestClient`), gRPC + Protocol Buffers |
| Security | Spring Security OAuth2 Resource Server, Auth0, JWT |
| Data | PostgreSQL, Spring Data JPA / Hibernate, Flyway |
| Docs | OpenAPI / Swagger UI (springdoc) |
| Testing | JUnit 5, Spring Boot Test, JetBrains HTTP Client (CLI in Docker) |
| Build / run | Maven (multi-module), Docker |

## Running locally

1. Create the PostgreSQL databases each service expects (see each service's `application.properties`; override with `DB_URL`, `DB_USER` and `DB_PASSWORD`).
2. Set up an Auth0 tenant and API with audience `https://audiodb-api`. The steps are in [TESTING.md](api-tests/TESTING.md#one-time-auth0-setup).
3. Build everything from the root:
   ```powershell
   mvn clean package -DskipTests
   ```
4. Start the services (from your IDE, with `mvn spring-boot:run`, or from their Docker images). Flyway creates the schemas and seed data on first start.
5. Call the API through the gateway at `http://localhost:8080/api/...`.

## Roadmap

- `docker-compose` file to start the whole stack with one command
- Fix the known issues listed in TESTING.md (409 for duplicate players, `PUT /player` for every player type)
- S3 storage for media and deployment to AWS
- API tests for catalogue requests
- Apply approved catalogue requests automatically
- More unit and integration test coverage (Testcontainers)
