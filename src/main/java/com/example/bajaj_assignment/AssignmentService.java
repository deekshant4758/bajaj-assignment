package com.example.bajaj_assignment;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AssignmentService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GENERATE_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public void startProcess() {

        try {
            // 1. Prepare request body with YOUR details
            Map<String, String> body = Map.of(
                    "name", "Deekshant Gupta",
                    "regNo", "22BAI1306",
                    "email", "deekshant2003@gmail.com"
            );

            // 2. Send POST request to generate webhook
            ResponseEntity<WebhookResponse> response =
                    restTemplate.postForEntity(GENERATE_URL, body, WebhookResponse.class);

            WebhookResponse resp = response.getBody();
            if (resp == null) {
                throw new IllegalStateException("generateWebhook returned null response");
            }

            String webhookUrl = resp.getWebhook();
            String jwtToken   = resp.getAccessToken();

            System.out.println("✅ generateWebhook response:");
            System.out.println("   webhook:     " + webhookUrl);
            System.out.println("   accessToken: " + jwtToken);
            System.out.println("   regNo:       " + resp.getRegNo()); // may be null, that's fine

            // You’re even → Question 2
            String finalQuery = solveQuestion2();

            // 3. Submit final SQL query to webhook
            submitFinalQuery(webhookUrl, jwtToken, finalQuery);

        } catch (Exception e) {
            System.out.println("❌ Error in flow: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Your final SQL for Question 2
    private String solveQuestion2() {
        return "WITH HighEarners AS ( " +
                "SELECT DISTINCT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, e.DEPARTMENT " +
                "FROM EMPLOYEE e " +
                "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                "WHERE p.AMOUNT > 70000 " +
               ") " +
               "SELECT d.DEPARTMENT_NAME, " +
               "ROUND(AVG(TIMESTAMPDIFF(YEAR, h.DOB, '2025-12-01')), 2) AS AVERAGE_AGE, " +
               "GROUP_CONCAT(CONCAT(h.FIRST_NAME, ' ', h.LAST_NAME) ORDER BY h.EMP_ID SEPARATOR ', ') AS EMPLOYEE_LIST " +
               "FROM HighEarners h " +
               "JOIN DEPARTMENT d ON h.DEPARTMENT = d.DEPARTMENT_ID " +
               "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
               "ORDER BY d.DEPARTMENT_ID DESC;";
    }

    private void submitFinalQuery(String url, String token, String query) {
        System.out.println("\n🚀 Submitting finalQuery:");
        System.out.println(query);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // ✅ As per problem: Authorization: <accessToken> (no Bearer)
        headers.set("Authorization", token);

        Map<String, String> json = Map.of("finalQuery", query);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(json, headers);

        ResponseEntity<String> result =
                restTemplate.postForEntity(url, entity, String.class);

        System.out.println("\n✅ Submission done. Status: " + result.getStatusCode());
        System.out.println("Response body: " + result.getBody());
    }
}
