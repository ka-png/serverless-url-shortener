package com.urlshortener.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.urlshortener.service.UrlShortenerService;

import java.util.HashMap;
import java.util.Map;

public class RedirectUrl implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final UrlShortenerService service = new UrlShortenerService();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            Map<String, String> pathParams = event.getPathParameters();
            String shortCode = (pathParams != null) ? pathParams.get("shortCode") : null;

            if (shortCode == null || shortCode.isBlank()) {
                return buildResponse(400, "Missing shortCode");
            }

            String longUrl = service.getLongUrl(shortCode);

            if (longUrl == null) {
                return buildResponse(404, "Short URL not found");
            }

            Map<String, String> headers = new HashMap<>();
            headers.put("Location", longUrl);
            headers.put("Access-Control-Allow-Origin", "*");

            return new APIGatewayProxyResponseEvent()
                .withStatusCode(301)
                .withHeaders(headers)
                .withBody("");

        } catch (Exception e) {
            context.getLogger().log("ERROR: " + e.getMessage());
            return buildResponse(500, "Error: " + e.getMessage());
        }
    }

    private APIGatewayProxyResponseEvent buildResponse(int statusCode, String message) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        return new APIGatewayProxyResponseEvent()
            .withStatusCode(statusCode)
            .withHeaders(headers)
            .withBody("{\"error\":\"" + message + "\"}");
    }
}
