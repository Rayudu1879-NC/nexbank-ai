
package com.nexbank.service;

import com.nexbank.dto.AccountResponse;
import com.nexbank.dto.LoginRequest;
import com.nexbank.dto.RegisterRequest;
import com.nexbank.entity.Account;
import com.nexbank.entity.Customer;
import com.nexbank.repository.AccountRepository;
import com.nexbank.repository.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.nexbank.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.access.AccessDeniedException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AccountService {

    private static final Logger log =
            LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;


    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    @Value("${app.security.jwt.expiration-ms}")
    private long jwtExpirationMs;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
    }

    // Register customer and create bank account
    @Transactional
    public AccountResponse register(RegisterRequest request) {

        log.info("Customer registration started");
        if (customerRepository.existsByUsername(request.username())) {
            throw new RuntimeException("Username already exists");
        }

        Customer customer = new Customer();

        customer.setFullName(request.fullName());
        customer.setUsername(request.username());

        customer.setPassword(
                passwordEncoder.encode(request.password())
        );

        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        Customer savedCustomer = customerRepository.save(customer);

        Account account = new Account();

        account.setCustomer(savedCustomer);
        account.setBalance(BigDecimal.ZERO);

        Account savedAccount = accountRepository.save(account);

        log.info("Customer registration completed successfully");

        return new AccountResponse(
                savedAccount.getId(),
                savedCustomer.getUsername(),
                savedAccount.getBalance()
        );
    }

    // Login customer
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        log.info("Customer login attempt received");
        Customer customer = customerRepository
                .findByUsername(request.username())
                .orElseThrow(() ->{
                            log.warn("Customer login failed: invalid credentials");
                        return new RuntimeException("Invalid credentials");});

        if (!passwordEncoder.matches(
                request.password(),
                customer.getPassword())) {
            log.warn("Customer login failed: invalid credentials");
            throw new RuntimeException("Invalid credentials");
        }

        Account account = accountRepository
                .findFirstByCustomer_IdOrderByIdAsc(customer.getId())
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        String accessToken = jwtService.generateToken(
                customer.getId(),
                customer.getUsername()
        );

        log.info("Customer login successful");
        return new LoginResponse(
                account.getId(),
                customer.getUsername(),
                account.getBalance(),
                accessToken,
                "Bearer",
                jwtExpirationMs / 1000
        );
    }

    // Get account details
    // Get account details with ownership validation
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId, Long customerId) {

        log.debug("Account details retrieval started");
        Account account = accountRepository
                .findByIdWithCustomer(accountId)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        // Verify that the logged-in customer owns this account
        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You are not authorized to access this account");
        }

        log.info("Account details retrieved successfully");
        return new AccountResponse(
                account.getId(),
                account.getCustomer().getUsername(),
                account.getBalance()
        );
    }

    // Get account balance
    // Get account balance with ownership validation
    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long accountId, Long customerId) {

        Account account = accountRepository
                .findById(accountId)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        // Verify account ownership
        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException(
                    "You are not authorized to access this account");
        }

        return account.getBalance();
    }
}
