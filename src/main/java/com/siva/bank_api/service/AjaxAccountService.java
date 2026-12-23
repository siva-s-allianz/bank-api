
package com.siva.bank_api.service;

import org.springframework.stereotype.Service;

import com.siva.bank_api.dto.AjaxAccountForm;

@Service
public class AjaxAccountService {

    private final BankService bankService;

    public AjaxAccountService(BankService bankService) {
        this.bankService = bankService;
    }

    public String createAccount(
            AjaxAccountForm form,
            Long branchId,
            String createdByUsername) {

        return bankService.createCustomerAccount(
                form.getCustomerName(),
                form.getPhoneNumber(),
                form.getEmail(),
                branchId,
                form.getBalance(),
                "Savings",
                createdByUsername
        );
    }
}
