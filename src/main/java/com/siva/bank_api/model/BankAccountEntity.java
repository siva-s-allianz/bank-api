
package com.siva.bank_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class BankAccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    @Column(name = "account_number", unique = true, nullable = false, length = 15)
    private String accountNumber;

    private double balance;

    private String accountType;

    @Column(nullable = true)
    private String ownerUsername;

    @Column(nullable = false)
    private String createdByUsername;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private BranchEntity branch;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "customer_id", nullable = true)
    private CustomerEntity customer;

    protected BankAccountEntity() {
    }

    public BankAccountEntity(
            String customerName,
            String accountNumber,
            double balance,
            String accountType,
            BranchEntity branch) {

        this.customerName = customerName;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.accountType = accountType;
        this.branch = branch;
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public BranchEntity getBranch() {
        return branch;
    }

    public CustomerEntity getCustomer() {
        return customer;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    public void setBranch(BranchEntity branch) {
        this.branch = branch;
    }

    public void setCustomer(CustomerEntity customer) {
        this.customer = customer;
    }
}
