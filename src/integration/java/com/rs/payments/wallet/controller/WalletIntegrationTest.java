package com.rs.payments.wallet.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.rs.payments.wallet.BaseIntegrationTest;
import com.rs.payments.wallet.requestDto.*;
import com.rs.payments.wallet.exception.ResourceNotFoundException;
import com.rs.payments.wallet.model.Transaction;
import com.rs.payments.wallet.model.TransactionType;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.model.Wallet;
import com.rs.payments.wallet.repository.TransactionRepository;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.repository.WalletRepository;
import com.rs.payments.wallet.responseDto.FundsTransferResponse;
import com.rs.payments.wallet.responseDto.WalletResponse;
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

    @Test
    void transferFunds(){
        //create 2 wallets then transfer funds between them
        //200 check
        //both balance check
        //both transaction records check
        Wallet wallet1=initWallet("transferFundTest1");
        wallet1.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet1);
        Wallet wallet2=initWallet("transferFundTest2");
        wallet2.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet2);
        FundTransferRequest fundTransferRequest=FundTransferRequest.builder()
                .fromWalletId(wallet1.getId())
                .toWalletId(wallet2.getId())
                .amount(new BigDecimal("50.00"))
                .description("Transferring funds between wallets")
                .build();

        String url = "http://localhost:" + port + "/transfers";
        ResponseEntity<FundsTransferResponse> response = restTemplate.postForEntity(url, fundTransferRequest, FundsTransferResponse.class);
        //200 check
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        //blance check
        wallet1=walletRepository.findById(wallet1.getId()).orElseThrow(()->new ResourceNotFoundException("Wallet1 not found from fund transfer"));
        wallet2=walletRepository.findById(wallet2.getId()).orElseThrow(()->new ResourceNotFoundException("Wallet2 not found from fund transfer"));
        //asseting wallet balance
        assertThat(response.getBody().getFromWalletBalance()).isEqualTo(new BigDecimal("50.00"));
        assertThat(response.getBody().getToWalletBalance()).isEqualTo(new BigDecimal("150.00"));
        assertThat(wallet1.getBalance()).isEqualTo(response.getBody().getFromWalletBalance());
        assertThat(wallet2.getBalance()).isEqualTo(response.getBody().getToWalletBalance());
        //transaction1 check
        Transaction tx1 = response.getBody().getTransferOut();
        assertThat(tx1).isNotNull();
        assertThat(tx1.getType()).isEqualTo(TransactionType.TRANSFER_OUT);
        assertThat(tx1.getAmount()).isEqualTo(fundTransferRequest.getAmount());
        assertThat(tx1.getDescription()).isEqualTo(fundTransferRequest.getDescription());
        List<Transaction> txs = transactionRepository.findByWalletId(wallet1.getId());
        assertThat(txs).hasSize(1);
        assertThat(txs.getFirst().getType()).isEqualTo(tx1.getType());
        assertThat(txs.getFirst().getAmount()).isEqualTo(tx1.getAmount());
        assertThat(txs.getFirst().getDescription()).isEqualTo(tx1.getDescription());
        //transaction2 check
        Transaction tx2 = response.getBody().getTransferIn();
        assertThat(tx2).isNotNull();
        assertThat(tx2.getType()).isEqualTo(TransactionType.TRANSFER_IN);
        assertThat(tx2.getDescription()).isEqualTo(fundTransferRequest.getDescription());
        assertThat(tx2.getAmount()).isEqualTo(fundTransferRequest.getAmount());
        txs = transactionRepository.findByWalletId(wallet2.getId());
        assertThat(txs).hasSize(1);
        assertThat(txs.getFirst().getType()).isEqualTo(tx2.getType());
        assertThat(txs.getFirst().getDescription()).isEqualTo(tx2.getDescription());
        assertThat(txs.getFirst().getAmount()).isEqualTo(tx2.getAmount());
    }

    @Test
    void testInsufficientFundsTransfer(){
        Wallet wallet1=initWallet("testInsufficientFundsTransfer1");
        wallet1.setBalance(new BigDecimal("10.00"));
        walletRepository.save(wallet1);
        Wallet wallet2=initWallet("testInsufficientFundsTransfer2");
        wallet2.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet2);
        FundTransferRequest fundTransferRequest=FundTransferRequest.builder()
                .fromWalletId(wallet1.getId())
                .toWalletId(wallet2.getId())
                .amount(new BigDecimal("50.00"))
                .description("Transferring funds between wallets")
                .build();

        String url = "http://localhost:" + port + "/transfers";
        assertThatThrownBy(()->restTemplate.postForEntity(url, fundTransferRequest, FundsTransferResponse.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);
        //balance check
        wallet1=walletRepository.findById(wallet1.getId()).orElseThrow(()->new ResourceNotFoundException("Wallet1 not found from fund transfer"));
        wallet2=walletRepository.findById(wallet2.getId()).orElseThrow(()->new ResourceNotFoundException("Wallet2 not found from fund transfer"));
        assertThat(wallet1.getBalance()).isEqualTo(new BigDecimal("10.00"));
        assertThat(wallet2.getBalance()).isEqualTo(new BigDecimal("100.00"));
        List<Transaction> txs = transactionRepository.findByWalletId(wallet1.getId());
        assertThat(txs).hasSize(0);
        txs=transactionRepository.findByWalletId(wallet2.getId());
        assertThat(txs).hasSize(0);

    }

    @Test
    void testWrongAmountTransfer(){
        Wallet wallet1=initWallet("testWrongAmountTransfer1");
        wallet1.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet1);
        Wallet wallet2=initWallet("testWrongAmountTransfer2");
        wallet2.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet2);
        FundTransferRequest fundTransferRequest=FundTransferRequest.builder()
                .fromWalletId(wallet1.getId())
                .toWalletId(wallet2.getId())
                .amount(new BigDecimal("-150.00"))
                .description("Transferring funds between wallets")
                .build();

        String url = "http://localhost:" + port + "/transfers";
        assertThatThrownBy(()->restTemplate.postForEntity(url, fundTransferRequest, FundsTransferResponse.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // - GET /wallets/{id}/balance returns current balance.
    @Test
    void testGetWalletBalanceCorrect(){
        Wallet wallet=initWallet("testGetWalletBalance");
        String url = "http://localhost:" + port + "/wallets/"+wallet.getId()+"/balance";
        ResponseEntity<WalletResponse> response = restTemplate.getForEntity(url, WalletResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getWalletId()).isEqualTo(wallet.getId());
        assertThat(response.getBody().getBalance()).isEqualByComparingTo(wallet.getBalance());
    }

    //    - Wallet not found returns 404.
    @Test
    void testGetWalletBalanceIncorrect(){
        //wallet not found check
        String url = "http://localhost:" + port + "/wallets/"+UUID.randomUUID()+"/balance";
        assertThatThrownBy(()->restTemplate.getForEntity(url, WalletResponse.class))
                .isInstanceOf(HttpClientErrorException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.NOT_FOUND);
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
