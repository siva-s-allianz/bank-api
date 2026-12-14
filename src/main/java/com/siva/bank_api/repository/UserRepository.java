package com.siva.bank_api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.siva.bank_api.model.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
