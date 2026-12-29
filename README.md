# ResQFood

Java 21, Maven, Spring Boot 4.2.0, Spring MVC, Jakarta Validation, Spring Security OAuth2 Resource Server and Spring Data MongoDB. The application entry point is `com.aoop.project.AoopProjectApplication`. The [React frontend](frontend/README.md) connects to this API. See the [integration guide](frontend/API_INTEGRATION.md) for the complete role workflows.

## Publish with Docker and Render

The [Dockerfile](Dockerfile) builds React and packages it with Spring Boot. The site and `/api` share one HTTPS URL. MongoDB stays in Atlas. Render can [build the image directly from GitHub](https://render.com/docs/docker) without Docker installed on your computer.

1. Before going online, [rotate the Atlas database user's password](https://www.mongodb.com/docs/atlas/security-add-mongodb-users/) exposed in Git history. Update the URI in your private `.env` and change any exposed test passwords still in use. Use a separate cluster with sample data for a public demo if your existing database contains private records.
2. Confirm that `Dockerfile` and [render.yaml](render.yaml) are on GitHub's `main` branch. Open [Deploy ResQFood on Render](https://render.com/deploy?repo=https://github.com/jagruthijetti/ResQFood), sign in and review the free web service.
3. Enter the updated `MONGODB_URI` and your existing `JWT_SECRET` in the [secret prompts](https://render.com/docs/blueprint-spec#prompting-for-secret-values). Copy only the values, without shell quotes or `export`. Start the deployment. Existing accounts work with the same database. For a fresh database, configure all four `ADMIN_*` settings below before the first successful startup.
4. Open the **resqfood** service and select **Connect → Outbound**. Add its [outbound CIDR ranges](https://render.com/docs/outbound-ip-addresses) to the [Atlas IP access list](https://www.mongodb.com/docs/atlas/security/ip-access-list/). These ranges are shared within the region. Avoid granting access from everywhere. If startup failed while Atlas was blocking access, redeploy the latest commit.
5. Once Render shows **Live**, open the assigned HTTPS URL, sign in and refresh your dashboard. The administrator page is at `/admin/login`. For a custom domain set `CORS_ORIGINS` to your exact HTTPS origin. The default uses Render's assigned URL.

The [free service](https://render.com/docs/free) sleeps after 15 idle minutes. Scheduled donation expiry pauses while it sleeps. Use always-on hosting for continuous processing. The Blueprint uses manual deploys, so choose **Manual Deploy → Deploy latest commit** after future pushes.

### Optional local Docker check and Docker Hub upload

From the repository root with Docker installed and your trusted `.env` configured, run the following in Bash. The container connects to the database specified in that file.

```bash
docker build -t resqfood:local .
(
  source ./.env
  docker run --rm -p 127.0.0.1:8080:8080 -e MONGODB_URI -e JWT_SECRET resqfood:local
)
```

Open [the local site](http://127.0.0.1:8080). To [publish the image on Docker Hub](https://docs.docker.com/learn/content/share-your-image-on-docker-hub/), create a repository named `resqfood` with your desired visibility. Replace `YOUR_USERNAME` below with your Docker Hub username. This shares the image. A web service runs it and provides a public URL.

```bash
docker login
docker tag resqfood:local YOUR_USERNAME/resqfood:1.0
docker push YOUR_USERNAME/resqfood:1.0
```

## Run locally

Run commands from `aoop-project`. The application uses Atlas database `resqfood` through `spring.mongodb.uri`. Atlas must allow the client's current IP, support transactions and grant the application permission to read, write and create indexes. Keep TLS verification enabled.

| Variable | Purpose |
| --- | --- |
| MONGODB_URI | Required Atlas connection URI. Percent-encode reserved characters in credentials. |
| JWT_SECRET | Required existing Base64-encoded HS256 key, at least 32 bytes after decoding. Use the same value across restarts. |
| ADMIN_NAME, ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_PHONE | Optional bootstrap settings. Only when all four are present, create a missing admin or check that the existing account is an admin. No password updates. New admin passwords require at least 12 characters and at most 72 UTF-8 bytes. |
| CORS_ORIGINS | Comma-separated explicit browser origins. Defaults to Render's external URL or `http://localhost:5173` locally. |
| PORT | Hosting provider's HTTP port. Defaults to 8080. |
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
