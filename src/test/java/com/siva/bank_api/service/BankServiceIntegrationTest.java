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

@SpringBootTest
@Transactional
class BankServiceIntegrationTest {

    @Autowired
    private BankService bankService;

    @Autowired
    private BankAccountRepository accountRepository;

    @MockitoSpyBean
    private BankTransactionRepository transactionRepository;

    @Test
    void depositShouldPersistBalanceAndTransaction() {

        String accountNumber = "987654";

        BankAccountEntity account = new BankAccountEntity(
                "Integration Test User",
                accountNumber,
                1000.0,
                "Savings Account"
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

        BankAccountEntity account = new BankAccountEntity(
        "Rollback Test User", accountNumber, 1000.0, "Savings Account");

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

        BankAccountEntity account = new BankAccountEntity(
                "Insufficient Balance User",
                accountNumber,
                1000.0,
                "Savings Account"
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


}