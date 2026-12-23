package com.siva.bank_api.dto;

import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.model.BranchEntity;

public record BankAccountResponse(
        Long id,
        String customerName,
        String accountNumber,
        double balance,
        String accountType,
        String ownerUsername,
        String createdByUsername,
        BranchSummary branch
) {

    public record BranchSummary(
            Long id,
            String branchCode,
            String branchName,
            String ifscCode
    ) {}

    public static BankAccountResponse from(BankAccountEntity account) {

        BranchEntity branch = account.getBranch();

        BranchSummary branchSummary = new BranchSummary(
                branch.getId(),
                branch.getBranchCode(),
                branch.getBranchName(),
                branch.getIfscCode()
        );

        return new BankAccountResponse(
                account.getId(),
                account.getCustomerName(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountType(),
                account.getOwnerUsername(),
                account.getCreatedByUsername(),
                branchSummary
        );
    }
}