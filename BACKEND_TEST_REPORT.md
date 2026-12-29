# Phase 2 backend verification

Run date 28 December 2026. Status **verified in the isolated test environment and against live Atlas for administrator access and database indexes**. The original persistent signing key was unavailable, so the live check used a process-only signing key.

## Build and execution

| Check | Observed result |
| --- | --- |
| Java / Maven / Spring Boot | 21.0.13.1 / 3.9.12 / 4.2.0 |
| mvn clean compile | PASS |
| mvn test | PASS, 13 cases before adding four final checks |
| mvn clean verify | PASS, 17 executed, 17 passed, 0 failures, 0 errors, 0 skipped |
| Executable JAR on 127.0.0.1 port 8080 | PASS, real HTTP login and nine admin reads, then clean shutdown |
| Database | PASS on disposable MongoDB Community 8.0.12 replica sets |
| Atlas DNS and TCP | Three SRV records and three reachable TCP endpoints |
| Atlas TLS | PASS, all three hosts accepted certificate-verified TLS 1.3 on the follow-up run |
| Live administrator account | PASS, MongoDB role ADMIN, BCrypt login 200, subject matched the returned user ID and authority ROLE_ADMIN |
| Live administrator reads | PASS, all nine returned 200, including the four previously blocked routes and transactional statistics |
| Live authentication failures | PASS, missing token, malformed bearer and administrator at public login each returned 401 |
| Atlas indexes | PASS, the driver confirmed all 23 required indexes across the six collections, including the seven unique indexes and the PENDING filter |

The automated suite uses JUnit, Spring Boot's real HTTP server, Java HttpClient, BCrypt, Spring Security's bearer filter and the MongoDB driver. It does not use mock authentication. Each JVM creates its own local database directory, member, random credentials and signing key. The single-node replica set tests transactions and persistence. It does not simulate multi-node failover. Maven's detailed report is in `target/surefire-reports`.

## Administrator incident

No old application held port 8080 on initial inspection. Two Java processes were unrelated to ResQFood. The original source, compiled bytecode and expired REST Client token all indicated bare authorities. A separate build of the original application against disposable MongoDB returned 200 on login with stored role ADMIN and a fresh token containing the bare ADMIN authority. All four protected paths returned 403. Security tracing showed the authorization manager required ROLE_ADMIN. The converter preserved the supplied authority verbatim. The original encoder and decoder shared a key and HS256, and one filter chain handled the requests. Token staleness alone could not explain a fresh-token failure.

The corrected issuer writes ROLE_ADMIN while retaining the ADMIN role. The resource server checks signature, issuer, dates, subject, role and authority against the current account. The test inspected the converted authority and the HTTP outcome. Separate administrator login and all four original routes also passed in the packaged JAR. The baseline and automated tests used disposable administrators. The subsequent live check used the existing Atlas account. A separate read-only query confirmed the stored ADMIN role. Earlier TLS internal_error alerts and server selection timeouts did not recur on the successful run. The cause of the earlier TLS alerts was not independently established.

| Request | Expected and observed after correction |
| --- | --- |
| Admin GET /api/admin/ngos, /ngos/pending, /volunteers, /volunteers/pending under the same admin prefix | 200 for all four |
| Donor, NGO and volunteer on each of those paths | 403 |
| Missing bearer, malformed token, changed signature, expired token, wrong issuer, old bare authority or inconsistent account | 401 |
| Admin using ordinary login or ordinary account using admin login | 401 |
| Admin monitoring users, donations, requests, deliveries and statistics | 200 |

## Coverage and results

| Group | Cases | Checks that passed |
| --- | ---: | --- |
| Authentication and administration | 6 | Three registration roles, BCrypt persistence, normalization, duplicates, admin setup idempotence, login separation, safe DTOs, JWT validation, bad values, malformed JSON and HTTP method errors |
| NGO and volunteer profiles | 3 | Creation, uniqueness, pending state, approval, rejection, privacy, forgery attempts, restricted listing, availability and ownership routes |
| Donations | 1 | Creation, updates, deletion, validation, spoofing, unauthenticated and cross-owner operations |
| Request and expiry | 1 | Quantities, duplicate pending request, rejection, missing and expired offers, expiry processing, history and edit restrictions |
| Complete workflow | 1 | Four roles, allocation, delivery, timestamps, final states, three histories, statistics and unrelated users |
| Concurrency and rollback | 2 | Simultaneous approvals, simultaneous acceptance, conflicting state and rollback at two points |
| Configuration, CORS and indexes | 3 | Secret placeholders in packaged resources, preflight allowlist, isolated database and seven named unique indexes |
| Total | 17 | No failures, errors or skipped tests |

## End-to-end evidence

The workflow registered and authenticated three unique accounts, authenticated an administrator, checked both PENDING profiles and approved them. It posted a donation, looked it up as an NGO, submitted a request and retrieved it as the donor. Approval produced one delivery with the expected source and destination. The volunteer accepted and advanced it through ASSIGNED, PICKED_UP, IN_TRANSIT and DELIVERED. The suite reloaded documents, checked timestamp order, confirmed COMPLETED on the donation and verified all three histories.

The administrator's total and completed donation counts and completed delivery count each increased by one. Active deliveries, pending requests, pending verifications and claimed counts returned to their starting values. Competing approvals and acceptances each produced one 200 and one 409. Forced inconsistency in the disposable database verified that failed approval left the request pending with food available, and failed completion left delivery in transit.

## Boundaries and follow-up

- Application data in Atlas was never used for automated mutations. No existing accounts were reset. No collections or indexes were dropped. TLS verification remained enabled.
- The packaged JAR ran on loopback port 8080 with the Atlas database, automatic admin creation disabled and scheduled expiry delayed beyond the check. Normal startup created or confirmed indexes. The process was stopped after verification. The live checks used login, monitoring reads and index inspection. All donation, delivery, concurrent write and rollback scenarios used the isolated replica set.
- The shell did not supply the original JWT_SECRET. Test and diagnostic processes used temporary signing keys. The configured production key was not replaced. Normal startup needs the existing key available to the launcher.
- The working tree uses environment placeholders. The local connection and administrator settings are in an ignored, owner-only file. Historical Git content still contains sensitive values. Rotate previously exposed credentials before sharing. No history was rewritten.
- Quantities remain decimal strings and a successful approval closes the offer. Expiry applies to unallocated food. No manual delivery creation or cancellation is exposed. Profile verification is a one-time decision.
- The REST Client collection is an example. The automated checks ran through Java HTTP requests, without interactive VS Code actions. No frontend was created.
