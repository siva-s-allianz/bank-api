
package com.siva.bank_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.siva.bank_api.model.CustomerEntity;

public interface CustomerRepository
        extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByPhoneNumber(String phoneNumber);

    Optional<CustomerEntity> findByEmail(String email);

    Optional<CustomerEntity> findByEmailAndPhoneNumber(
            String email,
            String phoneNumber
    );

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);
}
