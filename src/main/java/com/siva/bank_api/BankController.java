package com.siva.bank_api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;


import com.siva.bank_api.model.BankAccount;
import com.siva.bank_api.service.BankService;
import com.siva.bank_api.model.BankTransaction;
import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BankTransactionEntity;
import com.siva.bank_api.repository.UserRepository;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api")
public class BankController {

    private final BankService bankService;
    private final UserRepository userRepository;

    public BankController(BankService bankService, UserRepository userRepository) {
        this.bankService = bankService;
        this.userRepository = userRepository;
    }

    @GetMapping("/accounts")
    public List<BankAccountEntity> getAllAccounts(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return bankService.getAllAccounts();
        }

        return bankService.getAccountsByUsername(
                authentication.getName()
        );
    }

    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<?> getAccountByNumber(
            @PathVariable String accountNumber,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        return ResponseEntity.ok(
                bankService.getAccountByNumber(accountNumber)
        );
    }

    
    
    @PostMapping("/accounts")
    public ResponseEntity<String> createAccount(
            @RequestBody BankAccountRequest request,
            Authentication authentication) {

        if (request.customerName() == null ||
                request.customerName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Customer name must not be empty.");
        }

        if (request.accountNumber() == null ||
                !request.accountNumber().matches("\\d{15}")) {
            return ResponseEntity.badRequest()
                    .body("Account number must contain exactly 15 digits.");
        }

        if (request.accountType() == null ||
                (!request.accountType().equalsIgnoreCase("Savings") &&
                !request.accountType().equalsIgnoreCase("Current"))) {
            return ResponseEntity.badRequest()
                    .body("Account type must be Savings or Current.");
        }

        if (!Double.isFinite(request.balance()) || request.balance() <= 0) {
            return ResponseEntity.badRequest()
                    .body("Initial balance must be greater than zero.");
        }

       String ownerUsername;

        if (isAdmin(authentication)) {

            if (request.ownerUsername() == null ||
                    request.ownerUsername().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Owner username must not be empty.");
            }

            ownerUsername = request.ownerUsername().trim();

        } else {
            ownerUsername = authentication.getName();
        }

        if (!userRepository.existsByUsername(ownerUsername)) {
            return ResponseEntity.badRequest()
                    .body("Owner username does not exist.");
        }

        String result = bankService.createAccount(
                request.customerName().trim(),
                request.accountNumber(),
                request.balance(),
                request.accountType(),
                ownerUsername,
                authentication.getName()
        );
        if (result.equals("Account created successfully.")) {
            return ResponseEntity.status(201).body(result);
        }

        return ResponseEntity.badRequest().body(result);
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    public ResponseEntity<String> deposit(
            @PathVariable String accountNumber,
            @RequestBody DepositRequest request,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        String result = bankService.deposit(accountNumber, request.amount());

        if (result != null && result.startsWith("Deposit successful")) {
            return ResponseEntity.ok(result);
        }

        return ResponseEntity.badRequest().body(result);
    }
    public record DepositRequest(double amount) {
    }


    @PostMapping("/accounts/{accountNumber}/withdraw")
    public ResponseEntity<String> withdraw(
            @PathVariable String accountNumber,
            @RequestBody WithdrawalRequest request,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        String result = bankService.withdraw(accountNumber, request.amount());

        if (result != null && result.startsWith("Withdrawal successful")) {
            return ResponseEntity.ok(result);
        }

        return ResponseEntity.badRequest().body(result);
    }

    public record WithdrawalRequest(double amount) {}

    @GetMapping("/accounts/{accountNumber}/transactions")
    public ResponseEntity<?> getTransactionHistory(
            @PathVariable String accountNumber,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        return ResponseEntity.ok(
                bankService.getTransactionHistory(accountNumber)
        );
    }

    @GetMapping("/accounts/{accountNumber}/balance")
    public ResponseEntity<?> getBalance(
            @PathVariable String accountNumber,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        double balance = bankService.getBalance(accountNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", accountNumber);
        response.put("balance", balance);

        return ResponseEntity.ok(response);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean canAccessAccount(
            String accountNumber,
            Authentication authentication) {

        return isAdmin(authentication) ||
                bankService.isAccountOwnedByUsername(
                        accountNumber,
                        authentication.getName()
                );
    }


   public record BankAccountRequest(
        String customerName,
        String accountNumber,
        double balance,
        String accountType,
        String ownerUsername
) {}
}