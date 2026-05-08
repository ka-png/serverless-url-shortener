package com.urlshortener.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.service.UrlShortenerService;

import java.util.HashMap;
import java.util.Map;

public class CreateUrl implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final UrlShortenerService service = new UrlShortenerService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            String rawBody = event.getBody();
            JsonNode body = mapper.readTree(
                (rawBody == null || rawBody.isBlank()) ? "{}" : rawBody
            );

            JsonNode urlNode = body.get("url");
            String longUrl = (urlNode != null) ? urlNode.asText("").strip() : "";

            if (longUrl.isEmpty()) {
                return buildResponse(400, Map.of("error", "Missing required field: url"));
            }

            Map<String, String> result = service.createShortUrl(longUrl);
            return buildResponse(200, result);

        } catch (Exception e) {
            context.getLogger().log("ERROR: " + e.getMessage());
            return buildResponse(500, Map.of("error", e.getMessage()));
        }
    }

    private APIGatewayProxyResponseEvent buildResponse(int statusCode, Object body) {
        try {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Access-Control-Allow-Origin", "*");
            return new APIGatewayProxyResponseEvent()
                .withStatusCode(statusCode)
                .withHeaders(headers)
                .withBody(mapper.writeValueAsString(body));
        } catch (Exception e) {
            return new APIGatewayProxyResponseEvent().withStatusCode(500)
                .withBody("{\"error\":\"Internal server error\"}");
        }
    }
}