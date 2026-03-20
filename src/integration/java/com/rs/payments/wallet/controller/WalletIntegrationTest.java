package com.rs.payments.wallet.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.rs.payments.wallet.BaseIntegrationTest;
import com.rs.payments.wallet.dto.TransactionRequest;
import com.rs.payments.wallet.dto.CreateUserRequest;
import com.rs.payments.wallet.dto.CreateWalletRequest;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.TransactionType;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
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
    @Autowired
    private TransactionRepository transactionRepository;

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

    @Test
    void shouldDepositAmount() {
        Wallet wallet=initWallet("depositHappyTest");
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("50.00"))
                .description("Payment for services")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wallet.getId() + "/deposit";
        ResponseEntity<Wallet> transactionResponse = restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class);

        //200 check, wallet balance check, transaction created check
        assertThat(transactionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(transactionResponse.getBody()).isNotNull();
        assertThat(transactionResponse.getBody().getBalance()).isEqualTo(transactionRequest.getAmount());
        List<Transaction> txs = transactionRepository.findByWalletId(wallet.getId());
        assertThat(txs).hasSize(1);//txn crreated successfully
        Transaction tx = txs.getFirst();
        assertThat(tx.getWallet().getId()).isEqualTo(wallet.getId());
        assertThat(tx.getAmount()).isEqualTo(transactionRequest.getAmount());
        assertThat(tx.getType()).isEqualTo(TransactionType.DEPOSIT);
    }

    //amount should be positive {next test
    @Test
    void wrongDepositAmount() {
        Wallet wallet=initWallet("wrongDepositAmountPath");
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("-50.00"))
                .description("Payment for services")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wallet.getId() + "/deposit";

        //400 check
        assertThatThrownBy(()->restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);

    }
    //valid wallet id
    @Test
    void wrongWalletIdDepositAmount() {
        UUID wrongWalletId=UUID.randomUUID();
        Wallet wallet= new Wallet();
        wallet.setId(UUID.randomUUID());
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("50.00"))
                .description("Payment for services")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wrongWalletId+ "/deposit";
        //404 check
        assertThatThrownBy(()->restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    //- POST /wallets/{id}/withdraw with {amount > 0} succeeds only if sufficient balance.
    //    - Insufficient funds returns 400, no change to balance. and Balance never goes negative.
    //    - Transaction record created (type=WITHDRAWAL).
    @Test
    void withdrawAmount() {
        //create wallet
        Wallet wallet= initWallet("withdrawAmountHappyPath");
        wallet.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet);
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("50.00"))
                .description("Withdrawal for me")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wallet.getId() + "/withdraw";
        ResponseEntity<Wallet> transactionResponse = restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class);

        //200 check, wallet balance check, transaction created check
        assertThat(transactionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(transactionResponse.getBody()).isNotNull();
        assertThat(transactionResponse.getBody().getBalance()).isEqualTo(new BigDecimal("50.00"));
        List<Transaction> txs = transactionRepository.findByWalletId(wallet.getId());
        assertThat(txs).hasSize(1);//txn created successfully
        Transaction tx = txs.getFirst();
        assertThat(tx.getWallet().getId()).isEqualTo(wallet.getId());
        assertThat(tx.getAmount()).isEqualTo(transactionRequest.getAmount());
        assertThat(tx.getType()).isEqualTo(TransactionType.WITHDRAWAL);
    }
    @Test
    void wrongWalletIdWithdrawAmount() {
        UUID wrongWalletId=UUID.randomUUID();
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("150.00"))
                .description("Withdrawal for me")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wrongWalletId + "/withdraw";
        //404 check
        assertThatThrownBy(()->restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
    @Test
    void wrongAmountWithdrawAmount() {
        //create wallet
        Wallet wallet= initWallet("withdrawAmountWrongAmount");
        wallet.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet);
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("-150.00"))
                .description("Withdrawal for me")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wallet.getId() + "/withdraw";
        //400 check
        assertThatThrownBy(()->restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);

    }
    @Test
    void insufficientFundsWithdrawAmount() {
        //create wallet
        Wallet wallet= initWallet("withdrawAmountInsufficientFunds");
        wallet.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet);
        TransactionRequest transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("150.00"))
                .description("Withdrawal for me")
                .build();
        String transactionUrl = "http://localhost:" + port + "/wallets/" + wallet.getId() + "/withdraw";
        //400 check
        assertThatThrownBy(()->restTemplate.postForEntity(transactionUrl, transactionRequest, Wallet.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);
        //balance check
        wallet = walletRepository.findById(wallet.getId()).orElseThrow(()->new ResourceNotFoundException("Wallet not found"));
        assertThat(wallet.getBalance()).isEqualTo(new BigDecimal("100.00"));
        //transaction check
        List<Transaction> txs = transactionRepository.findByWalletId(wallet.getId());
        assertThat(txs).hasSize(0);
    }

    private Wallet initWallet(String prefix) {
        CreateUserRequest request= CreateUserRequest.builder()
                .username(prefix+"walletuserTXNTest")
                .email(prefix+"walletTXNTest@example.com")
                .build();
        String url = "http://localhost:" + port + "/users";
        ResponseEntity<User> userCreated = restTemplate.postForEntity(url, request, User.class);

        CreateWalletRequest walletRequest = CreateWalletRequest.builder()
                .userId(userCreated.getBody() != null ? userCreated.getBody().getId() : null)
                .build();
        String walletUrl = "http://localhost:" + port + "/wallets";
        ResponseEntity<Wallet> walletCreated = restTemplate.postForEntity(walletUrl, walletRequest, Wallet.class);
        return walletCreated.getBody();
    }

}
