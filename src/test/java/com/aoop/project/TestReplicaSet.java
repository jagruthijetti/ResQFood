package com.aoop.project;

import com.mongodb.client.MongoClients;
import org.bson.Document;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Starts a fresh, loopback-only MongoDB. Never accepts an external connection string. */
final class TestReplicaSet {
    static String start() {
        try {
            String binary = System.getenv().getOrDefault("MONGOD_BINARY",
                    Files.isExecutable(Path.of(".local-mongo/mongod")) ? ".local-mongo/mongod" : "mongod");
            int port;
            try (ServerSocket socket = new ServerSocket(0)) {
                port = socket.getLocalPort();
            }
            Path directory = Files.createTempDirectory("resqfood-test-");
            Process server = new ProcessBuilder(binary, "--bind_ip", "127.0.0.1", "--port", "" + port,
                    "--dbpath", directory.toString(), "--replSet", "rsTest", "--wiredTigerCacheSizeGB", "0.25")
                    .redirectErrorStream(true).redirectOutput(directory.resolve("mongo.log").toFile()).start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> stop(server, directory)));
            String host = "127.0.0.1:" + port;
            String uri = "mongodb://" + host + "/resqfood_test";
            try (var client = MongoClients.create(uri + "?directConnection=true&serverSelectionTimeoutMS=30000")) {
                var admin = client.getDatabase("admin");
                var member = new Document("_id", 0).append("host", host);
                admin.runCommand(new Document("replSetInitiate",
                        new Document("_id", "rsTest").append("members", List.of(member))));
                for (int attempt = 0; attempt < 300; attempt++) {
                    if (admin.runCommand(new Document("hello", 1)).getBoolean("isWritablePrimary", false)) {
                        return uri + "?replicaSet=rsTest";
                    }
                    Thread.sleep(100);
                }
                throw new IllegalStateException("Test MongoDB did not elect a primary");
            }
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("Cannot start isolated MongoDB. See MONGOD_BINARY in README.", e);
        }
    }

    private static void stop(Process server, Path directory) {
        server.destroy();
        try {
            if (!server.waitFor(20, TimeUnit.SECONDS)) {
                server.destroyForcibly().waitFor();
            }
            try (var files = Files.walk(directory)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(file);
                }
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Temporary MongoDB directory could not be cleaned up");
        }
    }
}
