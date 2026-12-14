
package com.siva.bank_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.siva.bank_api.model.BranchAccountSequenceEntity;

public interface BranchAccountSequenceRepository
        extends JpaRepository<BranchAccountSequenceEntity, Long> {
}
