# ResQFood

Java 21, Maven, Spring Boot 4.2.0, Spring MVC, Jakarta Validation, Spring Security OAuth2 Resource Server and Spring Data MongoDB. The application entry point is `com.aoop.project.AoopProjectApplication`. The [React frontend](frontend/README.md) connects to this API. See the [integration guide](frontend/API_INTEGRATION.md) for the complete role workflows.

## Run locally

Run commands from `aoop-project`. The application uses Atlas database `resqfood` through `spring.mongodb.uri`. Atlas must allow the client's current IP, support transactions and grant the application permission to read, write and create indexes. Keep TLS verification enabled.

| Variable | Purpose |
| --- | --- |
| MONGODB_URI | Required Atlas connection URI. Percent-encode reserved characters in credentials. |
| JWT_SECRET | Required existing Base64-encoded HS256 key, at least 32 bytes after decoding. Use the same value across restarts. |
| ADMIN_NAME, ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_PHONE | Optional bootstrap settings. Only when all four are present, create a missing admin or check that the existing account is an admin. No password updates. New admin passwords require at least 12 characters and at most 72 UTF-8 bytes. |
| CORS_ORIGINS | Comma-separated explicit browser origins. Defaults to `http://localhost:5173`. |
| MONGOD_BINARY | Optional executable path for isolated integration tests. |

Use environment variables or a trusted, local, owner-readable `.env` containing shell exports as shown in [.env.example](.env.example). The launcher sources this file if present, so its assignments take precedence. Do not overwrite a populated local file. Keep credentials, tokens, logs and generated files out of Git. Prior commits that contained credentials must be treated as sensitive. Rotate exposed credentials through their owners before sharing the repository.

```bash
./run-local.sh
```

In a second terminal at the repository root, run `./frontend/run.sh` and open [ResQFood](http://localhost:5173). On a fresh checkout use Node 22 with npm.

With an already configured shell, `mvn spring-boot:run` also works. The default API base is `http://localhost:8080/api`. In production use HTTPS. All instances should use the same JVM time zone for local date-time conversion. Startup builds named indexes without dropping existing collections. If duplicate legacy data prevents unique index creation, inspect affected records before any manual reconciliation.

## Automated verification

The suite needs an executable MongoDB Community Server with replica-set support. It checks `MONGOD_BINARY`, then `.local-mongo/mongod`, then the system PATH. This workspace has a local MongoDB 8.0.12 binary. On a fresh checkout install a compatible server executable. No running database, Atlas secrets or administrator password are needed. Loopback sockets and a writable temporary directory are required.

```bash
mvn clean compile
mvn test
mvn clean verify
```

Tests start a single-node replica set on a random loopback port and a Spring Boot HTTP server on another. They override database configuration, create disposable credentials and use Java's HTTP client to register users, extract tokens and IDs, and check the workflow. They stop their own server and clean only their temporary directory. Results live under `target/surefire-reports`. The executable JAR is under `target/` after verification.

## Backend structure

Controllers bind validated inputs. Services enforce ownership and state changes. Spring Data repositories provide typed queries. MongoTemplate performs conditional writes, and MongoTransactionManager coordinates multi-document updates. The six existing collections and string quantity fields are retained.

See [API documentation](API_DOCUMENTATION.md), [test report](BACKEND_TEST_REPORT.md) and [REST Client examples](resqfood-api-tests.http). The examples use environment variables visible to VS Code, including `RESQ_RUN` (unique short alphanumeric suffix), `RESQ_TEST_PASSWORD`, `ADMIN_EMAIL` and `ADMIN_PASSWORD`. Run examples only against disposable data. The JUnit suite is the automated workflow.
