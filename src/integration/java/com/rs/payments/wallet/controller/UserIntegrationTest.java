package com.rs.payments.wallet.controller;

import com.rs.payments.wallet.BaseIntegrationTest;
import com.rs.payments.wallet.requestDto.CreateUserRequest;
import com.rs.payments.wallet.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserIntegrationTest extends BaseIntegrationTest {

    private final RestTemplate restTemplate = new RestTemplate();

    @Test
    void shouldCreateUser() {
        CreateUserRequest request = new CreateUserRequest("testuser", "test@example.com");

        String url = "http://localhost:" + port + "/users";
        ResponseEntity<User> response = restTemplate.postForEntity(url, request, User.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getUsername()).isEqualTo("testuser");
        assertThat(response.getBody().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void shouldCreateUserAndIgnoreProvidedId() {
        UUID providedId = UUID.randomUUID();
        // Constructing a JSON string that includes an ID to verify it's ignored or not mapped
        String jsonRequest = String.format("{\"id\":\"%s\", \"username\":\"testuser2\", \"email\":\"test2@example.com\"}", providedId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(jsonRequest, headers);

        String url = "http://localhost:" + port + "/users";
        ResponseEntity<User> response = restTemplate.postForEntity(url, entity, User.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotEqualTo(providedId);
        assertThat(response.getBody().getUsername()).isEqualTo("testuser2");
        assertThat(response.getBody().getEmail()).isEqualTo("test2@example.com");
    }

    @Test
    void shouldReturnConflict_whenUsernameAlreadyExists() {
        CreateUserRequest req1 = new CreateUserRequest("john", "john1@mail.com");
        String url = "http://localhost:" + port + "/users";
        restTemplate.postForEntity(url, req1, User.class);

        CreateUserRequest req2 = new CreateUserRequest("john", "john2@mail.com");
        assertThatThrownBy(()->restTemplate.postForEntity(url, req2, User.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.CONFLICT);
//        try {
//            restTemplate.postForEntity(url, req2, User.class);
//        } catch (HttpClientErrorException e) {
//            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
//        }
    }
    @Test
    void shouldReturnConflict_whenEmailAlreadyExists() {
        CreateUserRequest req1 = new CreateUserRequest("john1", "john@mail.com");
        String url = "http://localhost:" + port + "/users";
        restTemplate.postForEntity(url, req1, User.class);

        CreateUserRequest req2 = new CreateUserRequest("john2", "john@mail.com");

        assertThatThrownBy(()->restTemplate.postForEntity(url, req2, User.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.CONFLICT);
//        try {
//            restTemplate.postForEntity(url, req2, User.class);
//        } catch (HttpClientErrorException e) {
//            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
//        }
    }



    @Test
    void shouldReturnBadRequestWhenUserInvalid() {
        CreateUserRequest request = new CreateUserRequest("", ""); // Blank fields

        String url = "http://localhost:" + port + "/users";
        assertThatThrownBy(()->restTemplate.postForEntity(url,request,User.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);
//        try {
//            restTemplate.postForEntity(url, request, User.class);
//        } catch (HttpClientErrorException e) {
//            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
//        }
    }
}
