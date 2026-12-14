
package com.siva.bank_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.BankAccountEntity;

public interface BankAccountRepository
        extends JpaRepository<BankAccountEntity, Long> {

    Optional<BankAccountEntity> findByAccountNumber(String accountNumber);

    List<BankAccountEntity> findByOwnerUsername(String ownerUsername);

    @Transactional
    void deleteByAccountNumber(String accountNumber);
}
