package com.rs.payments.wallet.controller;

import java.math.BigDecimal;
import java.util.UUID;
import com.rs.payments.wallet.BaseIntegrationTest;
import com.rs.payments.wallet.dto.CreateWalletRequest;
import com.rs.payments.wallet.exception.BadRequestException;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class WalletIntegrationTest extends BaseIntegrationTest {

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WalletRepository walletRepository;

    @Test
    void shouldCreateWalletForExistingUser() {
        User user = new User();
        user.setUsername("walletuser");
        user.setEmail("wallet@example.com");
        user = userRepository.save(user);

        CreateWalletRequest request = new CreateWalletRequest();
        request.setUserId(user.getId());

        String url = "http://localhost:" + port + "/wallets";
        ResponseEntity<Wallet> response = restTemplate.postForEntity(url, request, Wallet.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        //balance at start should be 0
        assertThat(response.getBody().getBalance().equals(new BigDecimal(0)));
        assertThat(response.getBody().getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    void shouldReturnNotFoundForNonExistentUser() {
        CreateWalletRequest request = new CreateWalletRequest();
        request.setUserId(UUID.randomUUID());

        String url = "http://localhost:" + port + "/wallets";
        assertThatThrownBy(() ->
                restTemplate.postForEntity(url, request, String.class)
        ).isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.NOT_FOUND);
//        try {
//            restTemplate.postForEntity(url, request, String.class);
//        } catch (org.springframework.web.client.HttpClientErrorException e) {
//            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
//        }
    }

    @Test
    void shouldReturnBadRequestForUserWithWallet() {
        User user = new User();
        user.setUsername("walletuserTest");
        user.setEmail("walletTest@example.com");
        user = userRepository.save(user);
        Wallet wallet = new Wallet();
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setUser(user);
        walletRepository.save(wallet);
        user.setWallet(wallet);
        userRepository.save(user);

        CreateWalletRequest request = new CreateWalletRequest();
        request.setUserId(user.getId());

        String url = "http://localhost:" + port + "/wallets";
        assertThatThrownBy(() ->
                restTemplate.postForEntity(url, request, String.class)
        ).isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);
//        try {
//            restTemplate.postForEntity(url, request, String.class);
//        } catch (HttpClientErrorException e) {
//            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
//        }
    }
}
