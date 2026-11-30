# Testing the AudioDB API by hand

These `.http` files run in IntelliJ's built-in **HTTP Client**. Open a file and click the green ▶ next to a request, or use "Run all requests in file". Responses show up in the Services tool window. The `> {% ... %}` blocks run after each response. They save ids (`client.global.set`) so later requests can use them, and they check results (`client.test`).

**No IntelliJ Ultimate?** Run everything with Docker instead. It needs no Java and no paid IDE:

```powershell
powershell -ExecutionPolicy Bypass -File H:\Java\AudioDB\api-tests\run-api-tests.ps1
```

## How a request travels

```
you ──► Api-gateway :8080  /api/iem/5
          │ checks the JWT, strips "/api"
          ▼
        personal-audio-service :4000  /iem/5   ← checks the JWT again + @PreAuthorize
```

| Gateway path (`/api/...`) | Service | Direct port |
|---|---|---|
| `/iem`, `/hp`, `/drivertype` | Personal-audio-service | 4000 |
| (gRPC only) | Sound-signature-service | 4001 / gRPC 9001 |
| `/player` | Player-service | 4002 |
| `/users` | User-service | 4003 |
| `/listings`, `/trades`, `/ratings` | Used-market-service | 4004 |
| `/messages` | Messaging-service | 4005 |
| `/media` | Media-service | 4006 |

Pick the **gateway** environment in the HTTP Client's env dropdown. To skip the gateway while you debug one service, change `base` to e.g. `http://localhost:4004` (no `/api`).

## One-time Auth0 setup

Every service checks an Auth0 JWT: the issuer must be your tenant and the audience must be `https://audiodb-api`. Catalog endpoints also need **permissions** inside the token. The `permissions` claim becomes Spring authorities.

1. **Auth0 → Applications → APIs → audiodb-api → Settings:** turn on *Enable RBAC* and *Add Permissions in the Access Token*.
2. **Same API → Permissions:** add the permissions below.
   `read:earphones create:earphones update:earphones delete:earphones read:signatures update:signatures read:headphones create:headphones update:headphones delete:headphones read:driver-types create:driver-types update:driver-types delete:driver-types read:players create:players update:players delete:players admin:market admin:media`
3. **User Management → Roles:** create an `admin` role that has all of them.
4. **Create 3 test users:** an admin (give them the role), user A (seller) and user B (buyer). A and B get no role.
5. **Your application → Advanced Settings → Grant Types:** tick *Password*. In **Tenant Settings → Default Directory**, enter `Username-Password-Authentication`. This lets `00-auth.http` log in with email and password. Only do this on a dev tenant.
6. Copy `http-client.private.env.json.example` to `http-client.private.env.json` and fill it in. That file is git-ignored.

Quick alternative for a single token: the API's **Test** tab in Auth0 gives you a machine-to-machine token. Paste it into a request as `Authorization: Bearer ...`. It has no real user `sub`, so the market and messaging flows need the 3 users.

## Run order

1. `00-auth.http` gets the 3 tokens and both user ids.
2. `01-catalog.http` covers driver types, IEMs + signature (via gRPC), headphones and players.
3. `02-users.http` covers profiles.
4. `03-media.http` covers upload, confirm, private assets and grants. Put a small `sample.jpg` in this folder first.
5. `04-market.http` creates a listing, walks a full trade from request to rating, and also tries decline, cancel and an illegal transition.
6. `05-messaging.http` covers conversations, messages and read receipts.
7. `99-cleanup.http` deletes what the earlier files created.

## What to check on every endpoint

- **Happy path:** you get the right status (200/201/204) and the right body.
- **No token** → `401`. **Token without the permission** → `403`.
- **Validation:** break one field (blank, too long, wrong enum) and expect `400` with a useful message.
- **Ownership:** user B must not be able to edit or delete user A's things.
- **Not found:** use an id like `999999` and expect `404`, not `500`.
- When you get a `500`, read the service's console log. The stack trace there tells you the cause.

## Issues found while writing these (worth fixing)

Fixed already: `DELETE /player/{id}` now uses `@PathVariable`. The signature endpoints forward the caller's JWT to Sound-signature-service over gRPC (`BearerTokenForwardingInterceptor`). The gateway and Media-service now have `public-get-paths`, so listing search, ratings and public images work without a token. When you add a public GET to a service, also add it, with the `/api` prefix, to the gateway's `audiodb.security.public-get-paths`.

Still open:

1. **A duplicate player returns 401** ("Player Already Exist!"). It should be 409 Conflict. 401 tells clients to log in again.
2. **Updating an IEM or headphone requires a non-empty `drivers` list** ("Driver field null!"), but creating one doesn't.
3. **`PUT /player/{id}` only accepts a DAC body** (`DacRequestDTO`), and the body still needs `"type": "DAC"` because the DTO inherits `@JsonTypeInfo`. You can't update an AMP or DAC_AMP this way.

Also good to know:

4. **Every request checks its status code.** A request without a specific check must return 2xx. Test names are unique per run (`{{$timestamp}}`), so an interrupted run doesn't break the next one. Its rows stay behind, though: delete leftover "Test ..." items by hand.
5. **Auth0 user ids contain `|`** (`auth0|abc...`), so URL-encode them in paths (`auth0%7Cabc...`). The auth file stores encoded copies as `userAIdEnc` / `userBIdEnc`.
6. **The `/drivertype` POST returns 200, not 201,** unlike the other create endpoints.

## Next step: automated tests

Once the manual pass works, turn the important cases into `@SpringBootTest` + `MockMvc` tests in each service. Use `spring-security-test`'s `jwt()` post-processor to fake tokens and permissions, so you don't need Auth0, e.g. `.with(jwt().authorities(new SimpleGrantedAuthority("create:earphones")))`. They then run with `mvn test`.
