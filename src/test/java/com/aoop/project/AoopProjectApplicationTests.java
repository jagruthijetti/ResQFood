package com.aoop.project;

import com.aoop.project.config.AdminSetup;
import com.aoop.project.model.*;
import com.aoop.project.repository.*;
import com.aoop.project.service.FoodDonationService;
import java.net.URI;
import java.net.http.*;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"server.address=127.0.0.1", "app.cors.origins=http://localhost:5173", "logging.level.org.mongodb.driver=ERROR"})
class AoopProjectApplicationTests {
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String ADMIN = "admin@example.test";
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String URI_TEST = TestReplicaSet.start();

    @DynamicPropertySource
    static void isolatedSettings(DynamicPropertyRegistry properties) {
        String key = Base64.getEncoder().encodeToString(new SecureRandom().generateSeed(32));
        properties.add("spring.mongodb.uri", () -> URI_TEST);
        properties.add("spring.mongodb.database", () -> "resqfood_test");
        properties.add("app.jwt.secret", () -> key);
        properties.add("app.admin.name", () -> "Admin");
        properties.add("app.admin.email", () -> ADMIN);
        properties.add("app.admin.password", () -> PASSWORD);
        properties.add("app.admin.phone", () -> "0000000000");
    }

    @Value("${local.server.port}") int port;
    @Autowired ObjectMapper json;
    @Autowired JwtDecoder decoder;
    @Autowired JwtEncoder encoder;
    @Autowired UserRepository users;
    @Autowired FoodDonationRepository donations;
    @Autowired DonationRequestRepository requests;
    @Autowired DeliveryRepository deliveries;
    @Autowired FoodDonationService donationService;
    @Autowired AdminSetup adminSetup;

    private HttpResponse<String> send(String method, String path, String token, Object body) {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/" + path))
                .timeout(Duration.ofSeconds(30)).header("Content-Type", "application/json");
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        String payload = body instanceof String raw ? raw : json.writeValueAsString(body);
        var request = builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(payload)).build();
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new AssertionError(path, e);
        }
    }

    private JsonNode call(String method, String path, String token, Object body, int expected) {
        var response = send(method, path, token, body);
        assertEquals(expected, response.statusCode(), method + " " + path);
        assertFalse(response.body().contains(PASSWORD));
        assertFalse(response.body().contains("\"password\":"));
        if (expected == 204) {
            assertTrue(response.body().isEmpty());
            return null;
        }
        var result = json.readTree(response.body());
        if (expected >= 400) {
            assertEquals(expected, result.path("status").asInt());
            assertFalse(result.has("trace"));
            assertTrue(result.has("message"));
        }
        return result;
    }

    private JsonNode get(String path, String token) {
        return call("GET", path, token, null, 200);
    }

    private JsonNode put(String path, String token, int expected) {
        return call("PUT", path, token, null, expected);
    }

    private String unique() {
        return UUID.randomUUID().toString();
    }

    private Map<String, String> account(String role, String email) {
        return new HashMap<>(Map.of("name", "Tester", "role", role, "email", email,
                "password", PASSWORD, "phone", "1234567890"));
    }

    private String login(String email, boolean admin, int status) {
        return call("POST", admin ? "auth/admin/login" : "auth/login", null,
                Map.of("email", email, "password", PASSWORD), status).path("token").asString();
    }

    private String admin() {
        return login(ADMIN, true, 200);
    }

    private String register(String role) {
        String email = unique() + "@example.test";
        JsonNode user = call("POST", "users/register", null, account(role, email.toUpperCase(Locale.ROOT)), 201);
        assertEquals(email, user.get("email").asString());
        assertTrue(users.findByEmail(email).orElseThrow().getPassword().startsWith("$2"));
        String token = login(email, false, 200);
        Jwt jwt = decoder.decode(token);
        assertEquals(user.get("id").asString(), jwt.getSubject());
        assertEquals(role, jwt.getClaimAsString("role"));
        assertEquals(List.of("ROLE_" + role), jwt.getClaimAsStringList("authorities"));
        return token;
    }

    private Map<String, String> profile(String module) {
        var body = new HashMap<>(Map.of("city", "Pune", "address", "Destination", "phone", "1234567890"));
        if ("ngos".equals(module)) {
            body.putAll(Map.of("organizationName", "Kitchen", "registrationNumber", unique(),
                    "contactPerson", "Tester", "email", unique() + "@example.test"));
        } else {
            body.putAll(Map.of("fullName", "Courier", "availability", "AVAILABLE", "vehicleType", "CAR"));
        }
        return body;
    }

    private String createProfile(String module, String token) {
        var result = call("POST", module, token, profile(module), 201);
        assertEquals("PENDING", result.get("verificationStatus").asString());
        assertEquals(decoder.decode(token).getSubject(), result.get("userId").asString());
        return result.get("id").asString();
    }

    private String approved(String module, String admin) {
        String token = register(module.equals("ngos") ? "NGO" : "VOLUNTEER");
        String id = createProfile(module, token);
        assertEquals("APPROVED", put("admin/" + module + "/" + id + "/approve", admin, 200)
                .get("verificationStatus").asString());
        return token;
    }

    private Map<String, String> food() {
        return new HashMap<>(Map.of("foodName", "Rice", "foodType", "Cooked", "quantity", "10.5",
                "pickupAddress", "Origin", "expiryDate", LocalDateTime.now().plusDays(1).toString()));
    }

    private String donate(String donor) {
        var result = call("POST", "donations", donor, food(), 201);
        assertEquals("AVAILABLE", result.get("status").asString());
        assertEquals(decoder.decode(donor).getSubject(), result.get("donorId").asString());
        return result.get("id").asString();
    }

    private String submit(String ngo, String id, String amount, int status) {
        return call("POST", "requests", ngo, Map.of("donationId", id, "requestedQuantity", amount), status)
                .path("id").asString();
    }

    @Test
    void administratorAuthoritiesAndMonitoring() {
        long total = users.count();
        adminSetup.run(null);
        assertEquals(total, users.count());
        String token = admin();
        Jwt jwt = decoder.decode(token);
        var converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName("authorities");
        converter.setAuthorityPrefix("");
        assertEquals("ROLE_ADMIN", converter.convert(jwt).iterator().next().getAuthority());
        for (String path : List.of("ngos", "ngos/pending", "volunteers", "volunteers/pending", "users",
                "requests", "donations", "deliveries", "statistics")) {
            get("admin/" + path, token);
        }
        login(ADMIN, false, 401);
    }

    @ParameterizedTest
    @ValueSource(strings = {"DONOR", "NGO", "VOLUNTEER"})
    void registrationAndSeparation(String role) {
        String token = register(role);
        var user = get("users/me", token);
        String email = user.get("email").asString();
        login(email, true, 401);
        call("POST", "users/register", null, account(role, email), 409);
        for (String path : List.of("ngos", "ngos/pending", "volunteers", "volunteers/pending", "statistics")) {
            call("GET", "admin/" + path, token, null, 403);
        }
        put("admin/ngos/abc/approve", token, 403);
        put("admin/volunteers/abc/approve", token, 403);
        if (!role.equals("DONOR")) {
            call("POST", "donations", token, food(), 403);
        }
    }

    @Test
    void rejectsInvalidAccountsAndMalformedRequests() {
        for (String role : List.of("ADMIN", "admin", "MANAGER")) {
            call("POST", "users/register", null, account(role, unique() + "@example.test"), 400);
        }
        var body = account("DONOR", "invalid");
        call("POST", "users/register", null, body, 400);
        body.put("email", unique() + "@example.test");
        for (String invalid : List.of("short", "ä".repeat(37))) {
            body.put("password", invalid);
            call("POST", "users/register", null, body, 400);
        }
        call("POST", "auth/login", null, Map.of("email", ADMIN, "password", unique()), 401);
        call("POST", "auth/admin/login", null, Map.of("email", ADMIN, "password", unique()), 401);
        call("POST", "auth/login", null, "{", 400);
        call("POST", "users/register", null, Map.of(), 400);
        call("GET", "auth/login", null, null, 405);
        call("GET", "users/register", null, null, 405);
        call("POST", "users/login", null, body, 401);
        call("GET", "unknown", admin(), null, 404);
    }

    @Test
    void missingExpiredTamperedAndStaleTokens() {
        String token = admin();
        String path = "admin/ngos";
        call("GET", path, null, null, 401);
        call("GET", path, "invalid", null, 401);
        int i = token.lastIndexOf('.') + 1;
        String invalid = token.substring(0, i) + (token.charAt(i) == 'A' ? "B" : "A") + token.substring(i + 1);
        call("GET", path, invalid, null, 401);
        Jwt jwt = decoder.decode(token);
        call("GET", path, signed(jwt, "resqfood", "ROLE_ADMIN", -1), null, 401);
        call("GET", path, signed(jwt, "other", "ROLE_ADMIN", 300), null, 401);
        call("GET", path, signed(jwt, "resqfood", "ADMIN", 300), null, 401);
        call("GET", path, signed(decoder.decode(register("DONOR")), "resqfood", "ROLE_ADMIN", 300), null, 401);
    }

    private String signed(Jwt jwt, String issuer, String authority, int expiry) {
        var claims = JwtClaimsSet.builder().issuer(issuer).subject(jwt.getSubject())
                .issuedAt(Instant.now().minusSeconds(200)).expiresAt(Instant.now().plusSeconds(expiry))
                .claim("role", "ADMIN").claim("authorities", List.of(authority)).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ngos", "volunteers"})
    void profilesAndVerification(String module) {
        String role = module.equals("ngos") ? "NGO" : "VOLUNTEER";
        String token = register(role);
        String other = register(role);
        String admin = admin();
        var input = profile(module);
        var invalid = new HashMap<>(input);
        invalid.put("phone", "123");
        call("POST", module, token, invalid, 400);
        if (module.equals("volunteers")) {
            invalid = new HashMap<>(input);
            invalid.put("vehicleType", "PLANE");
            call("POST", module, token, invalid, 400);
        }
        invalid = new HashMap<>(input);
        invalid.put("verificationStatus", "APPROVED");
        call("POST", module, token, invalid, 400);
        invalid.remove("verificationStatus");
        invalid.put("userId", decoder.decode(other).getSubject());
        call("POST", module, token, invalid, 400);
        call("POST", module, register("DONOR"), input, 403);
        String id = call("POST", module, token, input, 201).get("id").asString();
        call("POST", module, token, profile(module), 409);
        if (module.equals("ngos")) {
            var duplicate = profile(module);
            duplicate.put("email", input.get("email").toUpperCase(Locale.ROOT));
            call("POST", module, other, duplicate, 409);
            duplicate = profile(module);
            duplicate.put("registrationNumber", input.get("registrationNumber"));
            call("POST", module, other, duplicate, 409);
            submit(token, "missing", "1", 403);
        } else {
            call("GET", "deliveries/available", token, null, 403);
            put("deliveries/missing/accept", token, 403);
        }
        createProfile(module, other);
        call("GET", module + "/" + id, other, null, 403);
        call("GET", module + "/user/" + decoder.decode(token).getSubject(), other, null, 403);
        assertTrue(get("admin/" + module + "/pending", admin).toString().contains(id));
        put("admin/" + module + "/" + id + "/reject", admin, 200);
        assertEquals("REJECTED", get(module + "/me", token).get("verificationStatus").asString());
        put("admin/" + module + "/" + id + "/approve", admin, 409);
        put("admin/" + module + "/missing/approve", admin, 404);
        call("GET", module + "/status/invalid", admin, null, 400);
    }

    @Test
    void donationManagementAndSpoofing() {
        String donor = register("DONOR");
        String other = register("DONOR");
        call("POST", "donations", null, food(), 401);
        for (String quantity : List.of("0", "-1", "NaN", "1e100000", "3 kg", "0.0000001")) {
            var bad = food();
            bad.put("quantity", quantity);
            call("POST", "donations", donor, bad, 400);
        }
        for (String date : List.of("invalid", "2000-01-01T00:00:00")) {
            var bad = food();
            bad.put("expiryDate", date);
            call("POST", "donations", donor, bad, 400);
        }
        for (String field : List.of("donorId", "id", "status")) {
            var bad = food();
            bad.put(field, "COMPLETED");
            call("POST", "donations", donor, bad, 400);
        }
        String path = "donations/" + donate(donor);
        call("GET", path, other, null, 403);
        call("GET", "donations/donor/" + decoder.decode(donor).getSubject(), other, null, 403);
        call("PUT", path, other, food(), 403);
        call("DELETE", path, other, null, 403);
        var update = food();
        update.put("foodName", "Bread");
        call("PUT", path, donor, update, 200);
        assertEquals("Bread", get(path, donor).get("foodName").asString());
        call("DELETE", path, donor, null, 204);
        call("GET", path, donor, null, 404);
    }

    @Test
    void completeDonationToDeliveryWorkflow() {
        String donor = register("DONOR");
        String ngo = register("NGO");
        String volunteer = register("VOLUNTEER");
        String admin = admin();
        var before = get("admin/statistics", admin);
        String ngoId = createProfile("ngos", ngo);
        String volunteerId = createProfile("volunteers", volunteer);
        put("admin/ngos/" + ngoId + "/approve", admin, 200);
        put("admin/volunteers/" + volunteerId + "/approve", admin, 200);
        String id = donate(donor);
        assertTrue(get("donations/available", ngo).toString().contains(id));
        String request = submit(ngo, id, "10.5", 201);
        assertTrue(get("requests", donor).toString().contains(request));
        assertEquals("APPROVED", put("requests/" + request + "/approve", donor, 200).get("status").asString());
        assertEquals("CLAIMED", get("donations/" + id, donor).get("status").asString());
        assertFalse(get("donations/available", ngo).toString().contains(id));
        var delivery = deliveries.findByRequestId(request).orElseThrow();
        assertEquals("Origin", delivery.getPickupAddress());
        assertEquals("Destination", delivery.getDeliveryAddress());
        assertEquals("AVAILABLE", delivery.getStatus());
        String path = "deliveries/" + delivery.getId();
        assertTrue(get("deliveries/available", volunteer).toString().contains(delivery.getId()));
        assertEquals("ASSIGNED", put(path + "/accept", volunteer, 200).get("status").asString());
        put(path + "/accept", volunteer, 409);
        put(path + "/transit", volunteer, 409);
        put(path + "/complete", volunteer, 409);
        assertEquals("PICKED_UP", put(path + "/pickup", volunteer, 200).get("status").asString());
        assertEquals("IN_TRANSIT", put(path + "/transit", volunteer, 200).get("status").asString());
        assertEquals("DELIVERED", put(path + "/complete", volunteer, 200).get("status").asString());
        put(path + "/complete", volunteer, 409);
        for (String token : List.of(donor, ngo, volunteer)) {
            assertEquals("DELIVERED", get(path, token).get("status").asString());
            assertTrue(get("deliveries", token).toString().contains(delivery.getId()));
        }
        var stored = deliveries.findById(delivery.getId()).orElseThrow();
        assertEquals(volunteerId, stored.getVolunteerId());
        assertFalse(stored.getAssignedDate().isAfter(stored.getPickupDate()));
        assertFalse(stored.getPickupDate().isAfter(stored.getDeliveredDate()));
        assertEquals("COMPLETED", donations.findById(id).orElseThrow().getStatus());
        assertEquals("COMPLETED", get("donations/" + id, donor).get("status").asString());
        assertTrue(get("donations", donor).toString().contains(id));
        assertTrue(get("donations/received", ngo).toString().contains(id));
        call("DELETE", "donations/" + id, donor, null, 409);
        var after = get("admin/statistics", admin);
        for (String key : List.of("totalDonations", "completedDonations", "completedDeliveries")) {
            assertEquals(before.get(key).asLong() + 1, after.get(key).asLong());
        }
        for (String key : List.of("pendingRequests", "activeDeliveries", "claimedDonations",
                "pendingNgoVerifications", "pendingVolunteerVerifications")) {
            assertEquals(before.get(key).asLong(), after.get(key).asLong());
        }
        call("GET", path, register("DONOR"), null, 403);
        call("GET", path, approved("ngos", admin), null, 403);
        put(path + "/pickup", donor, 403);
    }

    @Test
    void requestConflictsRejectionExpiryAndHistory() {
        String donor = register("DONOR");
        String other = register("DONOR");
        String ngo = approved("ngos", admin());
        String id = donate(donor);
        String path = "donations/" + id;
        submit(ngo, "missing", "1", 404);
        for (String amount : List.of("-1", "0", "11", "abc")) {
            submit(ngo, id, amount, 400);
        }
        call("POST", "requests", ngo, Map.of("ngoId", "fake", "donationId", id, "requestedQuantity", "1"), 400);
        String first = submit(ngo, id, "2", 201);
        submit(ngo, id, "2", 409);
        put("requests/" + first + "/approve", other, 403);
        put("requests/" + first + "/reject", other, 403);
        call("GET", "requests/donation/" + id, other, null, 403);
        call("PUT", path, donor, food(), 409);
        call("DELETE", path, donor, null, 409);
        put("requests/" + first + "/reject", donor, 200);
        put("requests/" + first + "/approve", donor, 409);
        assertFalse(deliveries.existsByRequestId(first));
        String second = submit(ngo, id, "2", 201);
        var expired = donations.findById(id).orElseThrow();
        expired.setExpiryDate(LocalDateTime.now().minusMinutes(5));
        donations.save(expired);
        assertFalse(get("donations/available", ngo).toString().contains(id));
        assertEquals("EXPIRED", get(path, donor).get("status").asString());
        submit(ngo, id, "1", 409);
        put("requests/" + second + "/approve", donor, 409);
        donationService.expireDonations();
        assertEquals("EXPIRED", donations.findById(id).orElseThrow().getStatus());
        assertEquals("REJECTED", requests.findById(second).orElseThrow().getStatus());
        assertTrue(get("requests", ngo).toString().contains(second));
    }

    private void race(String pathA, String tokenA, String pathB, String tokenB) throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(2);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var a = pool.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return send("PUT", pathA, tokenA, null).statusCode();
            });
            var b = pool.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                return send("PUT", pathB, tokenB, null).statusCode();
            });
            assertEquals(List.of(200, 409), java.util.stream.Stream.of(a.get(), b.get()).sorted().toList());
        }
    }

    @Test
    void concurrentApprovalsAndAcceptanceHaveSingleWinner() throws Exception {
        String admin = admin();
        String donor = register("DONOR");
        String a = approved("ngos", admin);
        String b = approved("ngos", admin);
        String id = donate(donor);
        String first = submit(a, id, "5", 201);
        String second = submit(b, id, "7", 201);
        race("requests/" + first + "/approve", donor, "requests/" + second + "/approve", donor);
        assertEquals(1, requests.findByDonationIdAndStatus(id, "REJECTED").size());
        assertEquals(1, requests.findByDonationIdAndStatus(id, "APPROVED").size());
        assertEquals(1, deliveries.findByDonorId(decoder.decode(donor).getSubject()).size());
        submit(a, id, "1", 409);
        put("requests/" + first + "/approve", donor, 409);
        put("requests/" + second + "/approve", donor, 409);
        call("PUT", "donations/" + id, donor, food(), 409);
        String v1 = approved("volunteers", admin);
        String v2 = approved("volunteers", admin);
        String delivery = get("deliveries", donor).get(0).get("id").asString();
        String path = "deliveries/" + delivery;
        call("PUT", "volunteers/me/availability", v1, Map.of("availability", "UNAVAILABLE"), 200);
        put(path + "/accept", v1, 403);
        call("PUT", "volunteers/me/availability", v1, Map.of("availability", "AVAILABLE"), 200);
        put(path + "/accept/" + get("volunteers/me", v2).get("id").asString(), v1, 403);
        race(path + "/accept", v1, path + "/accept", v2);
        String winner = get(path, donor).get("volunteerId").asString();
        boolean firstWon = winner.equals(get("volunteers/me", v1).get("id").asString());
        String loser = firstWon ? v2 : v1;
        call("GET", path, loser, null, 403);
        put(path + "/pickup", loser, 403);
        put(path + "/pickup/" + winner, loser, 403);
        put(path + "/pickup", firstWon ? v1 : v2, 200);
    }

    @Test
    void transactionsRollBackIfRelatedRecordsAreInconsistent() {
        String admin = admin();
        String donor = register("DONOR");
        String ngo = approved("ngos", admin);
        String volunteer = approved("volunteers", admin);
        String id = donate(donor);
        String requestId = submit(ngo, id, "5", 201);
        var request = requests.findById(requestId).orElseThrow();
        String original = request.getNgoId();
        request.setNgoId("missing");
        requests.save(request);
        put("requests/" + requestId + "/approve", donor, 409);
        assertEquals("AVAILABLE", donations.findById(id).orElseThrow().getStatus());
        assertEquals("PENDING", requests.findById(requestId).orElseThrow().getStatus());
        assertFalse(deliveries.existsByRequestId(requestId));
        request.setNgoId(original);
        requests.save(request);
        put("requests/" + requestId + "/approve", donor, 200);
        String path = "deliveries/" + deliveries.findByRequestId(requestId).orElseThrow().getId();
        put(path + "/accept", volunteer, 200);
        put(path + "/pickup", volunteer, 200);
        put(path + "/transit", volunteer, 200);
        var donation = donations.findById(id).orElseThrow();
        donation.setStatus("EXPIRED");
        donations.save(donation);
        put(path + "/complete", volunteer, 409);
        assertEquals("IN_TRANSIT", get(path, volunteer).get("status").asString());
        donation.setStatus("CLAIMED");
        donations.save(donation);
        put(path + "/complete", volunteer, 200);
    }

    @Autowired org.springframework.data.mongodb.core.MongoTemplate mongo;

    @Test
    void isolatedDatabaseAndUniqueIndexes() {
        assertEquals("resqfood_test", mongo.getDb().getName());
        var expected = Map.of("users", List.of("unique_user_email"),
                "ngos", List.of("unique_ngo_user_id", "unique_ngo_email", "unique_ngo_registration"),
                "volunteers", List.of("unique_volunteer_user_id"),
                "deliveries", List.of("unique_delivery_request"),
                "donation_requests", List.of("unique_pending_request"));
        expected.forEach((collection, names) -> {
            var indexes = mongo.getCollection(collection).listIndexes().into(new ArrayList<>());
            for (String name : names) {
                assertTrue(indexes.stream().anyMatch(index -> name.equals(index.getString("name"))
                        && index.getBoolean("unique", false)), name);
            }
        });
    }

    @Test
    void applicationResourcesDoNotEmbedSecrets() throws Exception {
        var settings = new Properties();
        try (var resource = getClass().getResourceAsStream("/application.properties")) {
            settings.load(resource);
        }
        assertTrue("${MONGODB_URI}".equals(settings.getProperty("spring.mongodb.uri")));
        assertTrue("${JWT_SECRET}".equals(settings.getProperty("app.jwt.secret")));
        assertTrue("${ADMIN_PASSWORD:}".equals(settings.getProperty("app.admin.password")));
    }

    @Test
    void preflightOnlyPermitsConfiguredOrigins() throws Exception {
        for (String origin : List.of("http://localhost:5173", "https://untrusted.example")) {
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/admin/ngos"))
                    .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                    .header("Origin", origin)
                    .header("Access-Control-Request-Method", "GET")
                    .header("Access-Control-Request-Headers", "Authorization").build();
            var response = CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
            boolean allowed = origin.equals("http://localhost:5173");
            assertEquals(allowed ? 200 : 403, response.statusCode());
            assertEquals(allowed ? origin : "", response.headers()
                    .firstValue("Access-Control-Allow-Origin").orElse(""));
        }
    }

    @Test
    void pendingVerificationAndOwnershipQueries() {
        String admin = admin();
        String donor = register("DONOR");
        String ngo = register("NGO");
        String volunteer = register("VOLUNTEER");
        String ngoId = createProfile("ngos", ngo);
        String volunteerId = createProfile("volunteers", volunteer);
        String donorId = decoder.decode(donor).getSubject();
        String donation = donate(donor);
        assertTrue(get("donations/donor/" + donorId, donor).toString().contains(donation));
        assertTrue(get("ngos/" + ngoId, ngo).toString().contains(ngoId));
        assertTrue(get("volunteers/" + volunteerId, volunteer).toString().contains(volunteerId));
        assertTrue(get("ngos/status/PENDING", admin).toString().contains(ngoId));
        assertTrue(get("volunteers/city/Pune", admin).toString().contains(volunteerId));
        call("GET", "ngos", ngo, null, 403);
        call("GET", "volunteers", volunteer, null, 403);
        call("GET", "requests/ngo/" + volunteerId, ngo, null, 403);
        call("GET", "deliveries/volunteer/" + ngoId, volunteer, null, 403);
        call("GET", "deliveries/ngo/" + volunteerId, ngo, null, 403);
        call("GET", "deliveries/donor/" + volunteerId, donor, null, 403);
        call("POST", "requests", donor, Map.of(), 403);
        call("POST", "deliveries/request/invalid", volunteer, null, 404);
        submit(ngo, donation, "1", 403);
        put("admin/ngos/" + ngoId + "/approve", admin, 200);
        String request = submit(ngo, donation, "1", 201);
        assertTrue(get("requests/ngo/" + ngoId, ngo).toString().contains(request));
        assertTrue(get("requests/donor/" + donorId, donor).toString().contains(request));
        put("requests/" + request + "/approve", donor, 200);
        String deliveryId = deliveries.findByRequestId(request).orElseThrow().getId();
        put("deliveries/" + deliveryId + "/accept", volunteer, 403);
        put("admin/volunteers/" + volunteerId + "/approve", admin, 200);
        put("deliveries/" + deliveryId + "/accept/" + volunteerId, volunteer, 200);
        assertTrue(get("deliveries/volunteer/" + volunteerId, volunteer).toString().contains(deliveryId));
    }
}
