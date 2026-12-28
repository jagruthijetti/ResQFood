# ResQFood REST API

Base URL is `http://localhost:8080/api`. Paths below are relative to that base. Send JSON with `Content-Type: application/json`. Except for registration and the two login endpoints, send `Authorization: Bearer <token>`. No cookies or sessions are required. IDs are opaque strings. Dates use ISO local date-time in the server's time zone. Lists return JSON arrays. Actions without a specified input require no request body.

The default success code is 200. Creations return 201 and the new record. Successful deletion returns 204 with an empty body. Omit server-managed IDs, timestamps, status and verification fields from input. Unknown JSON properties are rejected. Ownership comes from the authenticated subject. A donor ID is a user ID. An NGO or volunteer ID in a request or delivery refers to the respective profile.

## Accounts

| Method and path | Access | Input and result |
| --- | --- | --- |
| POST /users/register | Public | Registration object → 201 user |
| POST /auth/login | Public | Ordinary credentials → login result |
| POST /auth/admin/login | Public | Administrator credentials → login result |
| GET /users/me | Any authenticated role | Current user |

Registration requires these fields.

```json
{"name":"Example","email":"donor@example.test","phone":"1234567890","password":"<local password>","role":"DONOR"}
```

Use DONOR, NGO or VOLUNTEER. Names are limited to 120 characters, phone numbers to ten digits and passwords to at least eight characters and at most 72 UTF-8 bytes. Email is trimmed and lowercased. Credentials contain only `email` and `password`. Wrong credentials or use of the other login route returns 401. The legacy `/users/login` endpoint has been removed.

The public user shape contains `id, name, email, phone, role`. Login returns `message, token, id, name, email, role`. JWTs use HS256, issuer `resqfood`, user ID as `sub`, and a 24-hour default lifetime. The role is bare and authorities contain one prefixed name such as `ROLE_NGO`. A token must match the current database account. Sign in again after migrating from bare authority tokens.

## Verification profiles

Replace `{module}` with `ngos` for NGO users or `volunteers` for volunteers. Each account may create one profile. The response includes the submitted fields plus `id, userId, verificationStatus`. The status starts as PENDING. Only ADMIN may decide it once.

| Method and path | Access | Result |
| --- | --- | --- |
| POST /{module} | Matching role | 201 pending profile |
| GET /{module}/me | Matching role | Own profile |
| GET /{module}/{id} | Matching owner | Own profile by profile ID |
| GET /{module}/user/{userId} | Matching owner | Own profile by account ID |
| PUT /volunteers/me/availability | Volunteer | Updated volunteer |
| GET /{module} | Admin | All profiles |
| GET /{module}/city/{city} | Admin | Matching profiles |
| GET /{module}/status/{status} | Admin | PENDING, APPROVED or REJECTED profiles |

NGO input requires all seven fields. Registration numbers are uppercased and emails lowercased. Each must be unique among NGOs.

```json
{"organizationName":"Community Kitchen","registrationNumber":"REG-001","contactPerson":"Asha","address":"Kitchen Road","city":"Pune","phone":"1234567890","email":"contact@example.test"}
```

Volunteer input requires all six fields.

```json
{"fullName":"Ravi","phone":"1234567890","city":"Pune","address":"Market Road","availability":"AVAILABLE","vehicleType":"BICYCLE"}
```

Vehicle types are BICYCLE, MOTORCYCLE, CAR, VAN and NONE. The availability update takes `{"availability":"AVAILABLE"}` or `{"availability":"UNAVAILABLE"}`. Becoming unavailable prevents new assignments and still allows finishing assigned work. Phone numbers use ten digits. Profile addresses allow 500 characters and cities 100.

## Donations

| Method and path | Access | Result |
| --- | --- | --- |
| POST /donations | Donor | 201 AVAILABLE donation |
| GET /donations | Donor | Own history |
| GET /donations/donor/{donorId} | Matching donor | Own history |
| GET /donations/available | NGO | Available, unexpired donations |
| GET /donations/received | NGO | Own completed donations |
| GET /donations/{id} | Owner or NGO | Donor's record, available food or NGO's approved allocation |
| PUT /donations/{id} | Owner | Replace editable fields |
| DELETE /donations/{id} | Owner | 204 for deletion |

Creation and replacement accept the same input. Only description is optional. Supply a future expiry.

```json
{"foodName":"Rice","description":"Sealed portions","quantity":"10.5","foodType":"Cooked","pickupAddress":"Market Road","expiryDate":"2030-12-31T18:30:00"}
```

Responses also contain `id, donorId, status`. Quantities are positive decimal strings with up to 12 integer and six fractional digits. Food name, description, type and address have limits of 150, 2000, 80 and 500 characters respectively.

Only unexpired AVAILABLE donations may be changed. Editing requires resolving pending requests. Any request history prevents deletion. Available listings, reads, statistics, submission and approval check the expiry clock. A scheduled transaction marks up to 500 expired offers EXPIRED per minute and rejects their pending requests. Expiry is an allocation deadline. Once CLAIMED, an allocation follows the delivery lifecycle.

## Requests

| Method and path | Access | Result |
| --- | --- | --- |
| POST /requests | Approved NGO | 201 PENDING request |
| GET /requests | Donor or NGO | Own request history |
| GET /requests/ngo/{ngoId} | Matching NGO | Own requests |
| GET /requests/donor/{donorId} | Matching donor | Incoming requests |
| GET /requests/donation/{donationId} | Owning donor | Requests for one donation |
| PUT /requests/{id}/approve | Owning donor | APPROVED request and automatic delivery |
| PUT /requests/{id}/reject | Owning donor | REJECTED request without a delivery |

```json
{"donationId":"<donation ID>","requestedQuantity":"10.5","message":"Community meal"}
```

Message is optional and limited to 1000 characters. Responses additionally include `id, ngoId, donorId, requestDate, status`. The requested amount uses the donation's unit and must be positive and no larger than the offer. One NGO may have one pending request per donation. Approval allocates the whole listing to that NGO, even for a smaller request. No remainder is relisted. Approval claims the food, creates one delivery and rejects competing pending requests in one transaction. Only pending requests may be decided.

## Deliveries

| Method and path | Access | Result |
| --- | --- | --- |
| GET /deliveries | Donor, NGO or volunteer | Own deliveries including history |
| GET /deliveries/donor/{donorId} | Matching donor | Own deliveries |
| GET /deliveries/ngo/{ngoId} | Matching NGO | Own deliveries |
| GET /deliveries/volunteer/{volunteerId} | Matching volunteer | Own assignments |
| GET /deliveries/{id} | Related donor, NGO or assigned volunteer | Delivery details |
| GET /deliveries/available | Approved, available volunteer | Open assignments |
| PUT /deliveries/{id}/accept | Approved, available volunteer | AVAILABLE → ASSIGNED |
| PUT /deliveries/{id}/pickup | Assigned volunteer | ASSIGNED → PICKED_UP |
| PUT /deliveries/{id}/transit | Assigned volunteer | PICKED_UP → IN_TRANSIT |
| PUT /deliveries/{id}/complete | Assigned volunteer | IN_TRANSIT → DELIVERED and donation COMPLETED |

Each action also accepts the legacy suffix `/{volunteerId}` only for the signed-in volunteer. No standalone creation or cancellation endpoint exists. CANCELLED remains reserved for legacy records. Delivery fields are `id, requestId, donationId, donorId, ngoId, volunteerId, pickupAddress, deliveryAddress, assignedDate, pickupDate, deliveredDate, status`. Unset fields may be null. Acceptance uses one conditional MongoDB update. Completion changes both documents in a transaction.

## Administrator monitoring

All routes below require ADMIN. Profile decisions return the updated profile and accept no body.

| Method and path | Result |
| --- | --- |
| GET /admin/ngos, GET /admin/volunteers | All profiles of the selected type |
| GET /admin/ngos/pending, GET /admin/volunteers/pending | Pending profiles |
| PUT /admin/ngos/{id}/approve, PUT /admin/ngos/{id}/reject | Decide NGO verification |
| PUT /admin/volunteers/{id}/approve, PUT /admin/volunteers/{id}/reject | Decide volunteer verification |
| GET /admin/users | Safe user objects |
| GET /admin/donations | All donations with effective status |
| GET /admin/requests | All requests |
| GET /admin/deliveries | All deliveries |
| GET /admin/statistics, GET /admin/stats | Database counts |

Statistics return integer fields `totalDonors, totalNgos, totalVolunteers` (registered accounts), `pendingNgoVerifications, pendingVolunteerVerifications, totalDonations, availableDonations, claimedDonations, completedDonations, expiredDonations, pendingRequests, activeDeliveries, completedDeliveries`. Active includes AVAILABLE through IN_TRANSIT.

## Errors

API errors have `timestamp, status, error, message, path`. Security failures never echo credentials. CORS policy denial may be handled directly by the browser or framework.

| Code | Meaning |
| --- | --- |
| 400 | Validation, invalid JSON, unsupported field or invalid value |
| 401 | Missing, invalid, expired or inconsistent JWT, or wrong login |
| 403 | Wrong role, identity, verification or availability |
| 404 | Missing record, required profile or route |
| 405 | Unsupported method on an accessible route |
| 409 | Duplicate, concurrent write, expired offer or invalid state transition. Refresh the resource before retrying. |
| 415 | Unsupported media type |
| 500 | Unexpected server failure |

## Workflow

1. Register the three ordinary accounts. Log them in and sign the administrator in separately.
2. Create both profiles. Use their pending profile IDs for the two administrator approvals.
3. Create a donation as donor. Browse as NGO and submit the request with the donation ID.
4. Read requests as donor and approve the chosen request. Match the new delivery by `requestId`.
5. As an approved available volunteer, accept, pick up, mark in transit and complete in order.
6. Check donor history, NGO received donations, volunteer history and administrator statistics.

The [REST Client file](../resqfood-api-tests.http) demonstrates named response references. The automated test `completeDonationToDeliveryWorkflow` performs and checks this sequence over HTTP.

## Browser integration

The route prefix below is the lowercase role returned by the authenticated account endpoint. All dashboards have `/overview` and `/account` under that prefix. The navigation and controls follow the role and profile state received from the server. Authorization remains in Spring Security and the services. Refresh a dashboard after someone else takes an action. A successful local mutation refetches the role's data.

| Screen | API operations used |
| --- | --- |
| /signup, /login, /admin/login | Register then sign in, or sign in as administrator. Validate the bearer using GET /users/me before displaying any dashboard. |
| /donor/donations | List, create, replace and delete donations. Hide edits with pending requests and deletion with any history. |
| /donor/requests | Read incoming requests. Confirm approval or rejection. |
| /ngo/overview, /volunteer/overview | Read own profile. A 404 here starts onboarding. Create the profile, then wait for an administrator. Volunteers may change availability. |
| /ngo/available, /ngo/requests, /ngo/received | Browse, submit a request as a verified NGO, inspect progress and see completed donations. |
| /volunteer/assignments | Eligible volunteers browse and accept available deliveries. |
| /donor/deliveries, /ngo/deliveries, /volunteer/deliveries | Own delivery history. Only the assigned volunteer sees the next pickup, transit or completion action. |
| /admin/overview | Server statistics. |
| /admin/users, /admin/ngos, /admin/volunteers | Search accounts and profiles, inspect details and decide pending verification. |
| /admin/donations, /admin/requests, /admin/deliveries | Search and inspect records. |

The client uses complete authorized lists and performs local search. It uses the canonical endpoints rather than the alternative legacy ID routes. General account editing, password resets, approval reversal, reassignment, GPS tracking, delivery cancellation and separate NGO receipt confirmation have no API here. Donors decide food requests, administrators decide profile verification, and volunteer completion records receipt. The available quantity is a decimal string without a separate unit. Include units in the food description when necessary.
