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

import org.springframework.security.core.Authentication;

import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BankTransactionEntity;
import com.siva.bank_api.service.BankService;

import com.siva.bank_api.dto.BankAccountResponse;

@RestController
@RequestMapping("/api")
public class BankController {

    private final BankService bankService;

    public BankController(
            BankService bankService) {

        this.bankService = bankService;
    }

    @GetMapping("/accounts")
        public List<BankAccountResponse> getAllAccounts(
                Authentication authentication) {

        List<BankAccountEntity> accounts;

        if (isAdmin(authentication)) {
                accounts = bankService.getAllAccounts();
        } else {
                accounts = bankService.getAccountsByUsername(
                        authentication.getName()
                );
        }

        return accounts.stream()
                .map(BankAccountResponse::from)
                .toList();
        }

    @GetMapping("/accounts/{accountNumber}")
        public ResponseEntity<?> getAccountByNumber(
                @PathVariable String accountNumber,
                Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
                return ResponseEntity.status(403)
                        .body("You are not authorized to access this account.");
        }

        BankAccountEntity account =
                bankService.getAccountByNumber(accountNumber);

        return ResponseEntity.ok(
                BankAccountResponse.from(account)
        );
        }

    // Only administrators can create bank accounts.
        @PostMapping("/accounts")
        public ResponseEntity<String> createAccount(
                @RequestBody BankAccountRequest request,
                Authentication authentication) {

        if (!isAdmin(authentication)) {
                return ResponseEntity.status(403)
                        .body("Only bank administrators can create accounts.");
        }

        if (request.customerName() == null ||
                request.customerName().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Customer name must not be empty.");
        }

        if (request.phoneNumber() == null ||
                request.phoneNumber().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Phone number must not be empty.");
        }

        if (request.email() == null ||
                request.email().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Email must not be empty.");
        }

        if (request.branchId() == null || request.branchId() <= 0) {
                return ResponseEntity.badRequest()
                        .body("A valid branch ID is required.");
        }

        if (request.accountType() == null ||
                (!request.accountType().equalsIgnoreCase("Savings")
                && !request.accountType().equalsIgnoreCase("Current"))) {
                return ResponseEntity.badRequest()
                        .body("Account type must be Savings or Current.");
        }

        if (!Double.isFinite(request.balance()) ||
                request.balance() <= 0) {
                return ResponseEntity.badRequest()
                        .body("Initial balance must be greater than zero.");
        }

        try {
                String result = bankService.createCustomerAccount(
                        request.customerName().trim(),
                        request.phoneNumber().trim(),
                        request.email().trim(),
                        request.branchId(),
                        request.balance(),
                        request.accountType(),
                        authentication.getName()
                );

                if (result.startsWith("Account created successfully.")) {
                return ResponseEntity.status(201).body(result);
                }

                return ResponseEntity.badRequest().body(result);

        } catch (IllegalArgumentException | IllegalStateException exception) {
                return ResponseEntity.badRequest()
                        .body(exception.getMessage());
        }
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

        String result = bankService.deposit(
                accountNumber,
                request.amount()
        );

        if (result != null && result.startsWith("Deposit successful")) {
            return ResponseEntity.ok(result);
        }

        return ResponseEntity.badRequest().body(result);
    }

    public record DepositRequest(double amount) {}

    @PostMapping("/accounts/{accountNumber}/withdraw")
    public ResponseEntity<String> withdraw(
            @PathVariable String accountNumber,
            @RequestBody WithdrawalRequest request,
            Authentication authentication) {

        if (!canAccessAccount(accountNumber, authentication)) {
            return ResponseEntity.status(403)
                    .body("You are not authorized to access this account.");
        }

        String result = bankService.withdraw(
                accountNumber,
                request.amount()
        );

        if (result != null &&
                result.startsWith("Withdrawal successful")) {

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

        List<BankTransactionEntity> transactions =
                bankService.getTransactionHistory(accountNumber);

        return ResponseEntity.ok(transactions);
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
        String phoneNumber,
        String email,
        Long branchId,
        double balance,
        String accountType
) {}
}