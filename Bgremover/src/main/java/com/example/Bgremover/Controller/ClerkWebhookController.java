package com.example.Bgremover.Controller;

import com.example.Bgremover.Entities.RemoveBgResponse;
import com.example.Bgremover.Entities.UserDto;
import com.example.Bgremover.Service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class ClerkWebhookController {

    @Value("${clerk.webhooks}")
    private String webhooksSecret;

    private final UserService service;

    @PostMapping("/clerk")
    public ResponseEntity<?> handleClerkWebhook(
            @RequestHeader("svix-id") String svixId,
            @RequestHeader("svix-timestamp") String svixTimestamp,
            @RequestHeader("svix-signature") String svixSignature,
            @RequestBody String payload) {
        RemoveBgResponse response=null;

        try {

            boolean isValid = verifyWebhookSignature(svixId, svixSignature, svixTimestamp);
            if (!isValid) {
                response = RemoveBgResponse.builder()
                        .status(HttpStatus.UNAUTHORIZED)
                        .data("Invalid webhook signature")
                        .success(false)
                        .build();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(payload);

            String eventType = rootNode.path("type").asText();
            JsonNode data = rootNode.path("data");

            switch (eventType) {
                case "user.created" :
                    handleUserCreated(rootNode.path("data"));
                    break;
                case "user.updated" :
                    handleUserUpdated(rootNode.path("data"));
                    break;
                case "user.deleted" :
                    handleUserDeleted(rootNode.path("data"));
                    break;
            }

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            response = RemoveBgResponse.builder()
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .data("Something went wrong")
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private void handleUserDeleted(JsonNode data) {
        String clerkId = data.path("id").asText();
        service.deleteUserByClerkId(clerkId);
    }

    private void handleUserUpdated(JsonNode data) {
        String clerkId = data.path("id").asText();
        UserDto existUser = service.getClerkUserId(clerkId);

        existUser.setEmail(data.path("email_addresses").get(0).path("email_address").asText());
         existUser.setFirstname(data.path("first_name").asText());
                 existUser.setLastname(data.path("last_name").asText());
        existUser.setPhotoUrl(data.path("image_url").asText());

        service.saveUser(existUser);
    }

    private void handleUserCreated(JsonNode data) {
        UserDto newUser = UserDto.builder()
                .clerkId(data.path("id").asText())
                .email(data.path("email_addresses").get(0).path("email_address").asText())
                .firstname(data.path("first_name").asText())
                .lastname(data.path("last_name").asText())
                .photoUrl(data.path("image_url").asText())
                .build();

        service.saveUser(newUser);
    }

    private boolean verifyWebhookSignature(String svixId, String svixSignature, String svixTimestamp) {

        return true;
    }
}
