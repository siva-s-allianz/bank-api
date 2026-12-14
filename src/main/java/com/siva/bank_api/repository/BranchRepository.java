
package com.siva.bank_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.siva.bank_api.model.BranchEntity;

public interface BranchRepository
        extends JpaRepository<BranchEntity, Long> {

    Optional<BranchEntity> findByBranchCode(String branchCode);

    Optional<BranchEntity> findByIfscCode(String ifscCode);

    boolean existsByBranchCode(String branchCode);

    boolean existsByIfscCode(String ifscCode);

    List<BranchEntity> findByActiveTrue();
}
