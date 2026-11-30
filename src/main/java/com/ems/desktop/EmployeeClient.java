
package com.ems.desktop;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class EmployeeClient {

    private static final String BASE_URL =
            "http://localhost:8080/api/employees";

    private final HttpClient client = HttpClient.newHttpClient();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<EmployeeData> getAllEmployees() {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .GET()
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                return objectMapper.readValue(
                        response.body(),
                        new TypeReference<List<EmployeeData>>() {}
                );
            }

            throw new RuntimeException(
                    "API Error: HTTP " + response.statusCode()
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to fetch employees: " + e.getMessage(), e
            );
        }
    }
}
