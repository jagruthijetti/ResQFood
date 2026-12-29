
package com.aoop.project.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.core.annotation.Order;
import static org.springframework.data.domain.Sort.Direction.ASC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
@EnableScheduling
public class MongoIndexConfig {

    @Bean
    MongoTransactionManager transactionManager(MongoDatabaseFactory factory) {
        return new MongoTransactionManager(factory);
    }

    @Bean
    @Order(0)
    public ApplicationRunner createMongoIndexes(
            MongoTemplate mongoTemplate) {

        return args -> {

            // USERS: Unique email
            mongoTemplate.indexOps("users").createIndex(
                    new Index()
                            .on("email", Sort.Direction.ASC)
                            .unique()
                            .named("unique_user_email")
            );

            // NGOS: Unique user ID
            mongoTemplate.indexOps("ngos").createIndex(
                    new Index()
                            .on("userId", Sort.Direction.ASC)
                            .unique()
                            .named("unique_ngo_user_id")
            );

            // NGOS: Unique email
            mongoTemplate.indexOps("ngos").createIndex(
                    new Index()
                            .on("email", Sort.Direction.ASC)
                            .unique()
                            .named("unique_ngo_email")
            );

            // NGOS: Unique registration number
            mongoTemplate.indexOps("ngos").createIndex(
                    new Index()
                            .on("registrationNumber", Sort.Direction.ASC)
                            .unique()
                            .named("unique_ngo_registration")
            );

            // VOLUNTEERS: Unique user ID
            mongoTemplate.indexOps("volunteers").createIndex(
                    new Index()
                            .on("userId", Sort.Direction.ASC)
                            .unique()
                            .named("unique_volunteer_user_id")
            );

            // DELIVERIES: Unique request ID
            mongoTemplate.indexOps("deliveries").createIndex(
                    new Index()
                            .on("requestId", Sort.Direction.ASC)
                            .unique()
                            .named("unique_delivery_request")
            );

            mongoTemplate.indexOps("donation_requests").createIndex(new Index()
                    .on("donationId", ASC).on("ngoId", ASC).unique()
                    .partial(PartialIndexFilter.of(Criteria.where("status").is("PENDING")))
                    .named("unique_pending_request"));
            mongoTemplate.indexOps("food_donations").createIndex(new Index()
                    .on("status", ASC).on("expiryDate", ASC));
            indexFields(mongoTemplate, "users", "role");
            indexFields(mongoTemplate, "ngos", "verificationStatus", "city");
            indexFields(mongoTemplate, "volunteers", "verificationStatus", "city");
            indexFields(mongoTemplate, "food_donations", "donorId");
            indexFields(mongoTemplate, "donation_requests", "donationId", "donorId", "ngoId", "status");
            indexFields(mongoTemplate, "deliveries", "donationId", "donorId", "ngoId", "volunteerId", "status");
        };
    }

    private void indexFields(MongoTemplate mongo, String collection, String... fields) {
        for (String field : fields) {
            mongo.indexOps(collection).createIndex(new Index().on(field, ASC));
        }
    }
}
