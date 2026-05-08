package com.urlshortener.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/**
 * DynamoDbConfig — Spring Boot Configuration class.
 *
 * WHY @Configuration?
 * This tells Spring Boot: "this class creates beans (shared objects)".
 * A bean is an object managed by Spring — created once, reused everywhere.
 *
 * WHY do this instead of creating DynamoDbClient manually?
 * Python version:
 *   dynamodb = boto3.resource("dynamodb")  ← created globally in each file
 *
 * Spring Boot version:
 *   @Bean DynamoDbClient → created ONCE here, injected into any class that needs it.
 *   This is cleaner, testable, and avoids creating multiple connections.
 *
 * WHY @Value?
 * @Value("${AWS_REGION:us-east-1}") reads from:
 *   1. Environment variable AWS_REGION (set by Lambda/Terraform)
 *   2. Falls back to "us-east-1" if not set
 *
 * Python equivalent:
 *   os.environ.get("AWS_REGION", "us-east-1")
 */
@Configuration
public class DynamoDbConfig {

    @Value("${AWS_REGION:us-east-1}")
    private String awsRegion;

    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .region(Region.of(awsRegion))
                .build();
    }
}