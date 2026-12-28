package com.aoop.project;

import java.util.Base64;
import java.security.SecureRandom;
import org.springframework.boot.SpringApplication;

/** Runs the real application on the same disposable replica set used by the Java tests. */
public final class BrowserBackend {
    public static void main(String[] args) throws Exception {
        System.setProperty("spring.devtools.restart.enabled", "false");
        String uri = TestReplicaSet.start();
        if (!uri.startsWith("mongodb://127.0.0.1:")) throw new IllegalStateException();
        System.setProperty("app.jwt.secret", Base64.getEncoder().encodeToString(new SecureRandom().generateSeed(32)));
        try (var context = SpringApplication.run(AoopProjectApplication.class,
                "--spring.mongodb.uri=" + uri, "--spring.mongodb.database=resqfood_test",
                "--server.address=127.0.0.1", "--server.port=8080")) {
            System.out.println("RESQ_TEST_READY");
            System.in.read();
        }
    }
}
