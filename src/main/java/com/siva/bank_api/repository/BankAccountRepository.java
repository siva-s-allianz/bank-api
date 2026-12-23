package com.siva.bank_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.BankAccountEntity;

public interface BankAccountRepository
        extends JpaRepository<BankAccountEntity, Long> {

    @EntityGraph(attributePaths = "branch")        
    List<BankAccountEntity> findByCustomer_Id(Long customerId);

    @EntityGraph(attributePaths = "branch")
    Optional<BankAccountEntity> findByAccountNumber(String accountNumber);

    @EntityGraph(attributePaths = "branch")
    List<BankAccountEntity> findByOwnerUsername(String ownerUsername);

    @Override
    @EntityGraph(attributePaths = "branch")
    List<BankAccountEntity> findAll();

    @Transactional
    void deleteByAccountNumber(String accountNumber);

    boolean existsByAccountNumberAndCustomer_Id(
        String accountNumber,
        Long customerId
    );

    boolean existsByAccountNumberAndOwnerUsername(
            String accountNumber,
            String username
    );
}