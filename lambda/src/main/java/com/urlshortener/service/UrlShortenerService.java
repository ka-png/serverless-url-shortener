package com.urlshortener.service;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class UrlShortenerService {

    private final DynamoDbClient dynamoDbClient;
    private final String tableName;
    private final String domain;

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public UrlShortenerService() {
        this.dynamoDbClient = DynamoDbClient.builder()
                .region(Region.of(System.getenv().getOrDefault("AWS_REGION", "ap-south-1")))
                .build();
        this.tableName = System.getenv().getOrDefault("TABLE_NAME", "URLShortener");
        this.domain    = System.getenv().getOrDefault("DOMAIN", "https://localhost");
    }

    public Map<String, String> createShortUrl(String longUrl) {
        if (!longUrl.startsWith("http://") && !longUrl.startsWith("https://")) {
            longUrl = "https://" + longUrl;
        }

        String shortCode = null;
        for (int i = 0; i < 5; i++) {
            String candidate = generateShortCode(6);
            GetItemResponse existing = dynamoDbClient.getItem(GetItemRequest.builder()
                    .tableName(tableName)
                    .key(Map.of("short_code", AttributeValue.builder().s(candidate).build()))
                    .build());
            if (!existing.hasItem() || existing.item().isEmpty()) {
                shortCode = candidate;
                break;
            }
        }

        if (shortCode == null) {
            throw new RuntimeException("Failed to generate unique short code");
        }

        Map<String, AttributeValue> item = new HashMap<>();
        item.put("short_code",  AttributeValue.builder().s(shortCode).build());
        item.put("long_url",    AttributeValue.builder().s(longUrl).build());
        item.put("created_at",  AttributeValue.builder().s(Instant.now().toString()).build());
        item.put("click_count", AttributeValue.builder().n("0").build());

        dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build());

        return Map.of(
                "short_url",  domain + "/" + shortCode,
                "short_code", shortCode,
                "long_url",   longUrl
        );
    }

    public String getLongUrl(String shortCode) {
        GetItemResponse result = dynamoDbClient.getItem(GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("short_code", AttributeValue.builder().s(shortCode).build()))
                .build());

        if (!result.hasItem() || result.item().isEmpty()) {
            return null;
        }

        String longUrl = result.item().get("long_url").s();

        dynamoDbClient.updateItem(UpdateItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("short_code", AttributeValue.builder().s(shortCode).build()))
                .updateExpression("ADD click_count :inc")
                .expressionAttributeValues(Map.of(
                        ":inc", AttributeValue.builder().n("1").build()
                ))
                .build());

        return longUrl;
    }

    private String generateShortCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}