package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class SqlChallengeApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(SqlChallengeApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Request webhook and token
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");  // Change this if needed
        requestBody.put("email", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

        String webhook = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        System.out.println("Webhook URL: " + webhook);
        System.out.println("Access Token: " + accessToken);

        // Step 2: Decide which SQL query to solve
        String regNo = "REG12347";
        String digits = regNo.replaceAll("[^0-9]", ""); // keep only digits
        int lastTwoDigits = Integer.parseInt(digits.substring(digits.length() - 2));

        String finalQuery;
        if (lastTwoDigits % 2 == 1) {
            // Odd → Question 1
            finalQuery = loadSqlFromFile("src/main/resources/question1.sql");
        } else {
            // Even → Question 2
            finalQuery = loadSqlFromFile("src/main/resources/question2.sql");
        }

        System.out.println("Final SQL Query: " + finalQuery);

        // Step 3: Send solution to webhook
        HttpHeaders solutionHeaders = new HttpHeaders();
        solutionHeaders.setContentType(MediaType.APPLICATION_JSON);
        solutionHeaders.setBearerAuth(accessToken);

        Map<String, Object> solutionBody = new HashMap<>();
        solutionBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, Object>> solutionEntity = new HttpEntity<>(solutionBody, solutionHeaders);

        ResponseEntity<String> solutionResponse =
                restTemplate.exchange(webhook, HttpMethod.POST, solutionEntity, String.class);

        System.out.println("Response from webhook: " + solutionResponse.getBody());
    }

    private String loadSqlFromFile(String filePath) {
        try {
            return new String(Files.readAllBytes(Paths.get(filePath))).trim();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read SQL file: " + filePath, e);
        }
    }
}
