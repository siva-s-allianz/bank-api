package com.siva.bank_api.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import org.springframework.transaction.annotation.Propagation;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BankTransactionEntity;
import com.siva.bank_api.repository.BankAccountRepository;
import com.siva.bank_api.repository.BankTransactionRepository;
import com.siva.bank_api.service.AccountNumberGeneratorService;
import com.siva.bank_api.model.BranchEntity;
import com.siva.bank_api.repository.BranchRepository;

@SpringBootTest
@Transactional
class BankServiceIntegrationTest {

    @Autowired
    private BankService bankService;

    @Autowired
    private AccountNumberGeneratorService accountNumberGeneratorService;

    @Autowired
    private BankAccountRepository accountRepository;

    @MockitoSpyBean
    private BankTransactionRepository transactionRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Test
    void depositShouldPersistBalanceAndTransaction() {

        String accountNumber = "987654";

        BranchEntity branch = branchRepository.findById(1L)
        .orElseThrow(() -> new RuntimeException("Test branch not found"));

        BankAccountEntity account = new BankAccountEntity(
                "Integration Test User",
                accountNumber,
                1000.0,
                "Savings Account", branch
        );

        account.setCreatedByUsername("integration-test");

        accountRepository.saveAndFlush(account);

        bankService.deposit(accountNumber, 500.0);

        BankAccountEntity updated =
                accountRepository.findByAccountNumber(accountNumber)
                        .orElseThrow();

        assertEquals(1500.0, updated.getBalance());

        List<BankTransactionEntity> transactions =
                bankService.getTransactionHistory(accountNumber);

        assertEquals(1, transactions.size());
        assertEquals("DEPOSIT", transactions.get(0).getType());
        assertEquals(500.0, transactions.get(0).getAmount());
    }

    @Test 
    @Transactional (propagation = Propagation.NOT_SUPPORTED)
    void depositShouldRollbackWhenTransactionsavingFails() {
        String accountNumber = "987659";
        BranchEntity branch = branchRepository.findById(1L)
        .orElseThrow(() -> new RuntimeException("Test branch not found"));

        BankAccountEntity account = new BankAccountEntity(
        "Rollback Test User", accountNumber, 1000.0, "Savings Account", branch);

        account.setCreatedByUsername("integration-test");

        accountRepository.saveAndFlush(account);

        try {
                doThrow(new RuntimeException("Database error"))
                        .when(transactionRepository)
                        .save(any(BankTransactionEntity.class));

                assertThrows(RuntimeException.class, () ->
                        bankService.deposit(accountNumber, 500.0)
                );

                BankAccountEntity updated =
                        accountRepository.findByAccountNumber(accountNumber).orElseThrow();

                assertEquals(1000.0, updated.getBalance());

        } finally {
                reset(transactionRepository);
                accountRepository.deleteByAccountNumber(accountNumber);
        }
        }

        @Test
        void withdrawShouldNotCreateTransactionWhenBalanceIsInsufficient() {

        String accountNumber = "987657";
        BranchEntity branch = branchRepository.findById(1L)
        .orElseThrow(() -> new RuntimeException("Test branch not found"));

        BankAccountEntity account = new BankAccountEntity(
                "Insufficient Balance User",
                accountNumber,
                1000.0,
                "Savings Account", branch
        );

        account.setCreatedByUsername("integration-test");

        accountRepository.saveAndFlush(account);

        String result = bankService.withdraw(accountNumber, 1500.0);

        assertTrue(result.contains("Insufficient balance"));

        BankAccountEntity updated =
                accountRepository.findByAccountNumber(accountNumber)
                        .orElseThrow();

        assertEquals(1000.0, updated.getBalance());

        List<BankTransactionEntity> transactions =
                bankService.getTransactionHistory(accountNumber);

        assertTrue(transactions.isEmpty());
        }

        @Test
        void accountNumberShouldBeGeneratedUsingBranchSequence() {

        String firstSavings =
                accountNumberGeneratorService.generateAccountNumber(1L, "Savings");

        String secondSavings =
                accountNumberGeneratorService.generateAccountNumber(1L, "Savings");

        String firstCurrent =
                accountNumberGeneratorService.generateAccountNumber(1L, "Current");

        assertTrue(firstSavings.startsWith("148101"));
        assertTrue(secondSavings.startsWith("148101"));
        assertTrue(firstCurrent.startsWith("148102"));

        long firstSequence =
                Long.parseLong(firstSavings.substring(6));

        long secondSequence =
                Long.parseLong(secondSavings.substring(6));

        long currentSequence =
                Long.parseLong(firstCurrent.substring(6));

        assertEquals(firstSequence + 1, secondSequence);
        assertEquals(secondSequence + 1, currentSequence);
        }

        @Test
        void eachBranchShouldHaveItsOwnAccountNumberSequence() {

        String firstBranchFirst =
                accountNumberGeneratorService.generateAccountNumber(1L, "Savings");

        String secondBranchFirst =
                accountNumberGeneratorService.generateAccountNumber(2L, "Savings");

        String firstBranchSecond =
                accountNumberGeneratorService.generateAccountNumber(1L, "Savings");

        String secondBranchSecond =
                accountNumberGeneratorService.generateAccountNumber(2L, "Savings");

        assertTrue(firstBranchFirst.startsWith("148101"));
        assertTrue(firstBranchSecond.startsWith("148101"));

        assertTrue(secondBranchFirst.startsWith("148201"));
        assertTrue(secondBranchSecond.startsWith("148201"));

        long branch1First =
                Long.parseLong(firstBranchFirst.substring(6));

        long branch1Second =
                Long.parseLong(firstBranchSecond.substring(6));

        long branch2First =
                Long.parseLong(secondBranchFirst.substring(6));

        long branch2Second =
                Long.parseLong(secondBranchSecond.substring(6));

        assertEquals(branch1First + 1, branch1Second);
        assertEquals(branch2First + 1, branch2Second);
        }
        @Test
        void shouldRejectInvalidBranchId() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountNumberGeneratorService
                        .generateAccountNumber(999999L, "Savings")
        );

        assertEquals("Branch not found.", exception.getMessage());
        }

        @Test
        void shouldRejectInactiveBranch() {

        BranchEntity branch = branchRepository.findById(2L)
                .orElseThrow();

        try {
                branch.setActive(false);
                branchRepository.saveAndFlush(branch);

                IllegalArgumentException exception = assertThrows(
                        IllegalArgumentException.class,
                        () -> accountNumberGeneratorService
                                .generateAccountNumber(2L, "Savings")
                );

                assertEquals(
                        "Cannot open an account at an inactive branch.",
                        exception.getMessage()
                );

        } finally {
                branch.setActive(true);
                branchRepository.saveAndFlush(branch);
        }
        }


        



}