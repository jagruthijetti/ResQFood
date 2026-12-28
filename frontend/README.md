# ResQFood web client

The React and TypeScript app uses the existing Spring Boot API. See [API integration](API_INTEGRATION.md) for the endpoint matrix and role workflows. The landing page, signup, member login and admin login are at `/`, `/signup`, `/login` and `/admin/login`. The admin link is in the footer. Donor, NGO and volunteer accounts share signup. After registration, log in to continue. NGOs and volunteers create a profile after sign-in and need administrator approval. Use the refresh control to pick up other users' actions.

## Start locally

Use Node 22 and npm 10. The launcher also recognizes the ignored local Node installation in this workspace and installs locked dependencies on first use. From the repository root (`aoop-project`), use two terminals.

```bash
./run-local.sh
```

```bash
./frontend/run.sh
```

Backend configuration is described in the [project README](../README.md). The backend needs a trusted local MongoDB Atlas URI and the **existing** Base64 signing key in `JWT_SECRET`. Keep both with the backend. Never put secrets or administrator credentials in Vite settings. Open http://localhost:5173 with the API on http://127.0.0.1:8080. Vite forwards /api requests on the same origin. For production serve the built files with SPA history fallback and proxy /api to Spring over a secure connection. If hosting separately, set VITE_API_BASE to the trusted absolute HTTPS API URL including /api before building, then allow only the exact UI origin in CORS_ORIGINS.

Set `VITE_SERVER_ZONE` to the backend JVM's IANA time zone if it differs from `Asia/Kolkata`. The server accepts local date-times without an offset. The application labels those times in the server zone, preserves them on edit and checks future expiry against the clock in that zone.

## Sessions and appearance

The browser stores an access token per tab in sessionStorage for reloads, falling back to memory if storage is blocked. The server has no refresh or logout endpoint. Signing out clears client state. A bearer copied before logout remains valid until expiry. Scripts on this origin can read sessionStorage, so enforce a strict content security policy and keep untrusted scripts off the origin. React escapes server data. Only the nonsensitive theme preference is stored in localStorage. Dark mode is the initial setting. The inline initialization in index.html must be permitted by a hash or nonce if a content security policy is added.

Particle Drift is adapted from the supplied Originkit WebGL source. It uses a responsive canvas, capped density and pixel ratio, pointer input from the hero, visibility handling, and a static fallback for reduced motion or unavailable WebGL.

## Verification

```bash
./frontend/run.sh lint
./frontend/run.sh build
./frontend/run.sh test
```

The build runs strict TypeScript checks and writes dist/. The Playwright suite requires Java 21, Python 3, Chrome (or CHROME_BIN), MongoDB Server (or MONGOD_BINARY), and free loopback ports 8080 and 5173. Run `mvn clean verify` in the repository first on a new checkout or after changing Java. The suite reads the Surefire classpath, compiles its launcher under target and starts the real application using the Java test fixture's disposable single-node replica set. It uses randomized admin bootstrap credentials and a temporary test-only signing key. It does not require access to Atlas. Browser screenshots go under target. The test processes shut down after the run.

## Verification record

On 28 December 2026 the frontend was exercised in Chrome 159 with Node 22.16.0, npm 10.9.2 and Playwright 1.66.1. The production build (strict TypeScript plus Vite), ESLint and browser suite passed. Vite reported that it ignored React Router's client-only directives in this client-side bundle.

| Check | Result |
| --- | --- |
| Landing, login and mobile navigation | PASS at 375, 768 and 1440 px, including link navigation, light OS preference and dark first visit |
| Theme and animation | PASS for light/dark toggling, reload and logout persistence, retained form input, WebGL canvas, simulated WebGL unavailability and reduced motion |
| Donor | PASS for 201 signup, login, offer creation, editing, inspecting details, deletion of a second offer, request approval and persisted COMPLETED status |
| NGO | PASS for signup, login, pending profile, approval, request and receipt history |
| Volunteer | PASS for signup, login, pending profile, approval, availability, acceptance, pickup, transit, completion and DELIVERED on reload |
| Administrator | PASS for separate login through the normal bootstrap account, statistics display, profile approvals, monitoring and search |
| Failure paths | PASS for invalid login, missing authentication, cross-role navigation, forbidden admin reads by all three member roles, malformed and expired session cleanup, invalid form input, loading and empty lists |
| Live Atlas | PASS for a separate authenticated driver ping and read-only check of the existing administrator role. No production test accounts or donations were created. |
| Browser workflow against Atlas with the original signing key | BLOCKED because JWT_SECRET was unavailable to the shell. The browser suite used real Spring endpoints and real MongoDB with isolated data. |

The final run had no unexpected browser console or network errors. Nine representative foreground/background pairs exceeded 4.5:1 contrast, including the orange CTA and both themes' secondary text. This was a spot check, not a full accessibility audit. The browser tests prioritize the approval path. They do not individually exercise all alternate rejection decisions or simulate every network failure.
