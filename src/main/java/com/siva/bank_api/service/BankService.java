
package com.siva.bank_api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BankTransactionEntity;
import com.siva.bank_api.model.BranchEntity;
import com.siva.bank_api.repository.BankAccountRepository;
import com.siva.bank_api.repository.BankTransactionRepository;
import com.siva.bank_api.repository.BranchRepository;
import com.siva.bank_api.model.CustomerEntity;
import com.siva.bank_api.repository.CustomerRepository;
import com.siva.bank_api.repository.UserRepository;

@Service
public class BankService {

    private final BankAccountRepository bankAccountRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final BranchRepository branchRepository;
    private final AccountNumberGeneratorService accountNumberGeneratorService;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public BankService(
            BankAccountRepository bankAccountRepository,
            BankTransactionRepository bankTransactionRepository,
            BranchRepository branchRepository,
            AccountNumberGeneratorService accountNumberGeneratorService,
            CustomerRepository customerRepository,
            UserRepository userRepository) {

        this.bankAccountRepository = bankAccountRepository;
        this.bankTransactionRepository = bankTransactionRepository;
        this.branchRepository = branchRepository;
        this.accountNumberGeneratorService = accountNumberGeneratorService;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @Transactional
        public String createCustomerAccount(
                String customerName,
                String phoneNumber,
                String email,
                Long branchId,
                double balance,
                String accountType,
                String createdByUsername) {

        if (customerName == null || customerName.isBlank()) {
                return "Customer name must not be empty.";
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
                return "Phone number must not be empty.";
        }

        if (email == null || email.isBlank()) {
                return "Email must not be empty.";
        }

        if (!Double.isFinite(balance) || balance <= 0) {
                return "Initial balance must be greater than zero.";
        }

        if (accountType == null ||
                (!accountType.equalsIgnoreCase("Savings")
                && !accountType.equalsIgnoreCase("Current"))) {
                return "Account type must be Savings or Current.";
        }

        if (createdByUsername == null || createdByUsername.isBlank()) {
                return "Creator username must not be empty.";
        }

        BranchEntity branch = branchRepository.findById(branchId)
                .orElse(null);

        if (branch == null) {
                return "Branch not found.";
        }

        if (!branch.isActive()) {
                return "Cannot open an account at an inactive branch.";
        }

        // Check whether this customer already exists.
        CustomerEntity customerByPhone = customerRepository
                .findByPhoneNumber(phoneNumber.trim())
                .orElse(null);

        CustomerEntity customerByEmail = customerRepository
                .findByEmail(email.trim())
                .orElse(null);

        if (customerByPhone != null && customerByEmail != null
                && !customerByPhone.getId().equals(customerByEmail.getId())) {
                return "Phone number and email belong to different customers.";
        }

        CustomerEntity customer = customerByPhone != null
                ? customerByPhone
                : customerByEmail;

        if (customer != null) {
                if (!customer.getPhoneNumber().equals(phoneNumber.trim())
                        || !customer.getEmail().equalsIgnoreCase(email.trim())) {
                return "Customer contact details do not match.";
                }
        } else {
                customer = new CustomerEntity(
                        customerName.trim(),
                        phoneNumber.trim(),
                        email.trim()
                );

                customer = customerRepository.save(customer);
        }

        String accountNumber =
                accountNumberGeneratorService.generateAccountNumber(
                        branchId,
                        accountType
                );

        String formattedAccountType =
                accountType.equalsIgnoreCase("Savings")
                        ? "Savings Account"
                        : "Current Account";

        BankAccountEntity account = new BankAccountEntity(
                customer.getFullName(),
                accountNumber,
                balance,
                formattedAccountType,
                branch
        );

        account.setCustomer(customer);
        account.setOwnerUsername(null);
        account.setCreatedByUsername(createdByUsername);

        bankAccountRepository.save(account);

        return "Account created successfully. Account number: "
                + accountNumber;
        }

    public List<BankAccountEntity> getAllAccounts() {
        return bankAccountRepository.findAll();
    }

    public List<BankAccountEntity> getAccountsByUsername(String username) {

        var user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        CustomerEntity customer = user.getCustomer();

        List<BankAccountEntity> accounts = customer != null
                ? bankAccountRepository.findByCustomer_Id(customer.getId())
                : List.of();

        // Include older accounts linked directly by username.
        List<BankAccountEntity> legacyAccounts =
                bankAccountRepository.findByOwnerUsername(username);

        java.util.Map<Long, BankAccountEntity> combined =
                new java.util.LinkedHashMap<>();

        accounts.forEach(account ->
                combined.put(account.getId(), account));

        legacyAccounts.forEach(account ->
                combined.put(account.getId(), account));

        return List.copyOf(combined.values());
        }

        public boolean isAccountOwnedByUsername(
                String accountNumber,
                String username) {

        var user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
                return false;
        }

        CustomerEntity customer = user.getCustomer();

        boolean belongsToCustomer = customer != null &&
                bankAccountRepository
                        .existsByAccountNumberAndCustomer_Id(
                                accountNumber,
                                customer.getId()
                        );

        boolean belongsToUsername =
                bankAccountRepository
                        .existsByAccountNumberAndOwnerUsername(
                                accountNumber,
                                username
                        );

        return belongsToCustomer || belongsToUsername;
        }

    public BankAccountEntity getAccountByNumber(String accountNumber) {
        return bankAccountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Account not found: " + accountNumber
                        ));
    }

    @Transactional
    public String deposit(String accountNumber, double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            return "Deposit amount must be greater than 0.";
        }

        BankAccountEntity account = getAccountByNumber(accountNumber);

        account.setBalance(account.getBalance() + amount);
        bankAccountRepository.save(account);

        BankTransactionEntity transaction =
                new BankTransactionEntity(
                        accountNumber,
                        "DEPOSIT",
                        amount
                );

        bankTransactionRepository.save(transaction);

        return "Deposit successful. Current balance: "
                + account.getBalance();
    }

    @Transactional
    public String withdraw(String accountNumber, double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            return "Withdrawal amount must be greater than 0.";
        }

        BankAccountEntity account = getAccountByNumber(accountNumber);

        if (amount > account.getBalance()) {
            return "Insufficient balance for withdrawal. Current balance: "
                    + account.getBalance();
        }

        account.setBalance(account.getBalance() - amount);
        bankAccountRepository.save(account);

        BankTransactionEntity transaction =
                new BankTransactionEntity(
                        accountNumber,
                        "WITHDRAWAL",
                        amount
                );

        bankTransactionRepository.save(transaction);

        return "Withdrawal successful. Current balance: "
                + account.getBalance();
    }

    public double getBalance(String accountNumber) {
        BankAccountEntity account = getAccountByNumber(accountNumber);
        return account.getBalance();
    }

    public List<BankTransactionEntity> getTransactionHistory(
            String accountNumber) {

        getAccountByNumber(accountNumber);

        return bankTransactionRepository
                .findByAccountNumberOrderByIdDesc(accountNumber);
    }
}
