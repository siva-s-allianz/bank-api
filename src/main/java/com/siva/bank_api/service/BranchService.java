
package com.siva.bank_api.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siva.bank_api.dto.BranchCreateRequest;
import com.siva.bank_api.dto.BranchResponse;
import com.siva.bank_api.model.BranchEntity;
import com.siva.bank_api.repository.BranchRepository;

@Service
public class BranchService {

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public List<BranchResponse> getAllBranches() {

        return branchRepository.findAll()
                .stream()
                .map(BranchResponse::from)
                .toList();
    }

    @Transactional
    public BranchResponse createBranch(BranchCreateRequest request) {

        String branchCode = request.branchCode().trim();

        String branchName = request.branchName().trim();

        String ifscCode = request.ifscCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (branchRepository.existsByBranchCode(branchCode)) {
            throw new IllegalStateException(
                    "Branch code already exists."
            );
        }

        if (branchRepository.existsByIfscCode(ifscCode)) {
            throw new IllegalStateException(
                    "IFSC code already exists."
            );
        }

        BranchEntity branch = new BranchEntity(
                branchCode,
                branchName,
                ifscCode,
                request.address(),
                request.city(),
                request.state()
        );

        BranchEntity savedBranch = branchRepository.save(branch);

        return BranchResponse.from(savedBranch);
    }
}
