
package com.siva.bank_api.dto;

import com.siva.bank_api.model.BranchEntity;

public record BranchResponse(
        Long id,
        String branchCode,
        String branchName,
        String ifscCode,
        String address,
        String city,
        String state,
        boolean active
) {

    public static BranchResponse from(BranchEntity branch) {

        return new BranchResponse(
                branch.getId(),
                branch.getBranchCode(),
                branch.getBranchName(),
                branch.getIfscCode(),
                branch.getAddress(),
                branch.getCity(),
                branch.getState(),
                branch.isActive()
        );
    }
}
