
package com.siva.bank_api.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.model.BranchEntity;
import com.siva.bank_api.repository.BranchRepository;

@Service
public class AccountNumberGeneratorService {

    private final JdbcTemplate jdbcTemplate;
    private final BranchRepository branchRepository;

    public AccountNumberGeneratorService(
            JdbcTemplate jdbcTemplate,
            BranchRepository branchRepository) {

        this.jdbcTemplate = jdbcTemplate;
        this.branchRepository = branchRepository;
    }

    @Transactional
    public String generateAccountNumber(
            Long branchId,
            String accountType) {

        BranchEntity branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Branch not found."));

        if (!branch.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot open an account at an inactive branch.");
        }

        String categoryCode;

        if ("Savings".equalsIgnoreCase(accountType)) {
            categoryCode = "01";
        } else if ("Current".equalsIgnoreCase(accountType)) {
            categoryCode = "02";
        } else {
            throw new IllegalArgumentException(
                    "Account type must be Savings or Current.");
        }

        jdbcTemplate.update("""
                INSERT INTO branch_account_sequences
                    (branch_id, last_number)
                VALUES (?, 0)
                ON CONFLICT (branch_id) DO NOTHING
                """, branchId);

        List<Long> generatedNumbers = jdbcTemplate.query("""
                UPDATE branch_account_sequences
                SET last_number = last_number + 1
                WHERE branch_id = ?
                  AND last_number < 999999999
                RETURNING last_number
                """,
                (rs, rowNum) -> rs.getLong("last_number"),
                branchId);

        if (generatedNumbers.isEmpty()) {
            throw new IllegalStateException(
                    "Account number sequence limit reached for this branch.");
        }

        long sequence = generatedNumbers.get(0);

        return branch.getBranchCode()
                + categoryCode
                + String.format("%09d", sequence);
    }
}
