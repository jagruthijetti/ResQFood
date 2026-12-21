
package com.aoop.project.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexConfig {

    @Bean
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
        };
    }
}
