package com.siva.bank_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.siva.bank_api.repository.BankAccountRepository;
import com.siva.bank_api.repository.BankTransactionRepository;

import java.util.List;
import java.util.Optional;
import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BankTransactionEntity;

class BankServiceTest {

    private BankService bankService;
    private BankAccountRepository accountRepository;
    private BankTransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        accountRepository = mock(BankAccountRepository.class);
        transactionRepository = mock(BankTransactionRepository.class);

        bankService = new BankService(
                accountRepository,
                transactionRepository
        );
    }

    @Test
    void depositShouldRejectNegativeAmount() {

        String result = bankService.deposit("1001", -500);

        assertEquals(
                "Deposit amount must be greater than 0.",
                result
        );
    }

    @Test
    void withdrawShouldRejectNegativeAmount() {

        String result = bankService.withdraw("1001", -200);

        assertEquals(
                "Withdrawal amount must be greater than 0.",
                result
        );
    }

    @Test
    void depositShouldUpdateBalanceAndSaveTransaction() {

        BankAccountEntity account = new BankAccountEntity(
                "Siva", "1001", 1000.0, "Savings Account"
        );

        when(accountRepository.findByAccountNumber("1001"))
                .thenReturn(Optional.of(account));

        String result = bankService.deposit("1001", 500.0);

        assertEquals(1500.0, account.getBalance());

        assertEquals(
                "Deposit successful. Current balance: 1500.0",
                result
        );

        verify(accountRepository).save(account);

        verify(transactionRepository)
                .save(any(BankTransactionEntity.class));
    }

        @Test
        void withdrawShouldRejectInsufficientBalance() {

        BankAccountEntity account = new BankAccountEntity(
                "Siva", "1001", 1000.0, "Savings Account"
        );

        when(accountRepository.findByAccountNumber("1001"))
                .thenReturn(Optional.of(account));

        String result = bankService.withdraw("1001", 2000.0);

        assertEquals(
                "Insufficient balance for withdrawal. Current balance: 1000.0",
                result
        );

        assertEquals(1000.0, account.getBalance());

        verify(accountRepository, never())
                .save(any(BankAccountEntity.class));

        verify(transactionRepository, never())
                .save(any(BankTransactionEntity.class));
        }



        @Test
        void withdrawShouldUpdateBalanceAndSaveTransaction() {

        BankAccountEntity account = new BankAccountEntity(
                "Siva", "1001", 1000.0, "Savings Account"
        );

        when(accountRepository.findByAccountNumber("1001"))
                .thenReturn(Optional.of(account));

        String result = bankService.withdraw("1001", 200.0);

        assertEquals(800.0, account.getBalance());

        assertEquals(
                "Withdrawal successful. Current balance: 800.0",
                result
        );

        verify(accountRepository).save(account);

        verify(transactionRepository)
                .save(any(BankTransactionEntity.class));
        }



        @Test
        void depositShouldThrowExceptionWhenAccountDoesNotExist() {

        when(accountRepository.findByAccountNumber("9999"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bankService.deposit("9999", 500.0)
        );

        assertEquals("Account not found: 9999", exception.getMessage());

        verify(accountRepository).findByAccountNumber("9999");
        verify(accountRepository, never()).save(any(BankAccountEntity.class));
        verify(transactionRepository, never()).save(any(BankTransactionEntity.class));
        }


        @Test
        void withdrawShouldThrowExceptionWhenAccountDoesNotExist() {

        when(accountRepository.findByAccountNumber("9999"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bankService.withdraw("9999", 500.0)
        );

        assertEquals("Account not found: 9999", exception.getMessage());

        verify(accountRepository).findByAccountNumber("9999");
        verify(accountRepository, never()).save(any(BankAccountEntity.class));
        verify(transactionRepository, never()).save(any(BankTransactionEntity.class));
        }                                                                  


        @Test
        void getBalanceShouldReturnCorrectBalance() {

        BankAccountEntity account = new BankAccountEntity(
                "Test User", "1001", 5000.0, "Savings Account"
        );

        when(accountRepository.findByAccountNumber("1001"))
                .thenReturn(Optional.of(account));

        double balance = bankService.getBalance("1001");

        assertEquals(5000.0, balance);

        verify(accountRepository).findByAccountNumber("1001");
        }

        @Test 
        void getBalanceShouldThrowExceptionWhenAccountDoesNotExist(){
                when(accountRepository.findByAccountNumber("9999"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bankService.getBalance("9999")
        );

        assertEquals("Account not found: 9999", exception.getMessage());

        verify(accountRepository).findByAccountNumber("9999");
        }

        @Test 
        void getTransactionHistoryShouldReturnTransaction(){
                BankAccountEntity account = new BankAccountEntity("Test User", "1001", 5000.0,"Saving Account");

                List<BankTransactionEntity> transactions = List.of(
                        new BankTransactionEntity("1001","Deposit", 500.0), 
                        new BankTransactionEntity("1001","WITHDRAWAL",200.0)
                );

                when(accountRepository.findByAccountNumber("1001"))
                        .thenReturn(Optional.of(account));

                when(transactionRepository.findByAccountNumberOrderByIdDesc("1001"))
                        .thenReturn(transactions);

                List<BankTransactionEntity> result =
                        bankService.getTransactionHistory("1001");

                assertEquals(2, result.size());
                assertEquals(transactions, result);

                verify(accountRepository).findByAccountNumber("1001");
                verify(transactionRepository)
                        .findByAccountNumberOrderByIdDesc("1001");
        }

        @Test
        void getTransactionHistoryShouldReturnTransactions() {

        BankAccountEntity account = new BankAccountEntity(
                "Test User", "1001", 5000.0, "Savings Account"
        );

        List<BankTransactionEntity> transactions = List.of(
                new BankTransactionEntity("1001", "DEPOSIT", 500.0),
                new BankTransactionEntity("1001", "WITHDRAWAL", 200.0)
        );

        when(accountRepository.findByAccountNumber("1001"))
                .thenReturn(Optional.of(account));

        when(transactionRepository.findByAccountNumberOrderByIdDesc("1001"))
                .thenReturn(transactions);

        List<BankTransactionEntity> result =
                bankService.getTransactionHistory("1001");

        assertEquals(2, result.size());
        assertEquals(transactions, result);

        verify(accountRepository).findByAccountNumber("1001");
        verify(transactionRepository)
                .findByAccountNumberOrderByIdDesc("1001");
        }


        @Test
void getTransactionHistoryShouldThrowExceptionWhenAccountDoesNotExist() {

    when(accountRepository.findByAccountNumber("9999"))
            .thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> bankService.getTransactionHistory("9999")
    );

    assertEquals("Account not found: 9999", exception.getMessage());

    verify(accountRepository).findByAccountNumber("9999");

    verify(transactionRepository, never())
            .findByAccountNumberOrderByIdDesc("9999");
}
}