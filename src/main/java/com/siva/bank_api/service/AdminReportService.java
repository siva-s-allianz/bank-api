
package com.siva.bank_api.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.siva.bank_api.model.BankAccountEntity;
import com.siva.bank_api.repository.BankAccountRepository;

@Service
public class AdminReportService {

    private final BankAccountRepository bankAccountRepository;

    public AdminReportService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> getDashboardStatistics() {

        List<BankAccountEntity> accounts =
                bankAccountRepository.findAll();

        long totalAccounts = accounts.size();

        double totalBalance = accounts.stream()
                .mapToDouble(BankAccountEntity::getBalance)
                .sum();

        long savingsAccounts = accounts.stream()
                .filter(account -> isAccountType(account, "Savings"))
                .count();

        long currentAccounts = accounts.stream()
                .filter(account -> isAccountType(account, "Current"))
                .count();

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("totalAccounts", totalAccounts);
        statistics.put("totalBalance", totalBalance);
        statistics.put("savingsAccounts", savingsAccounts);
        statistics.put("currentAccounts", currentAccounts);

        return statistics;
    }

    private boolean isAccountType(
            BankAccountEntity account, String expectedType) {

        String accountType = account.getAccountType();

        if (accountType == null) {
            return false;
        }

        String normalizedType = accountType.trim()
                .toLowerCase(Locale.ROOT)
                .replaceFirst("\\s+account$", "");

        return normalizedType.equals(
                expectedType.toLowerCase(Locale.ROOT));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String getAdminReport() {
        return "Admin report generated successfully.";
    }
}
