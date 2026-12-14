
package com.siva.bank_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "branch_account_sequences")
public class BranchAccountSequenceEntity {

    @Id
    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "last_number", nullable = false)
    private long lastNumber;

    protected BranchAccountSequenceEntity() {
    }

    public BranchAccountSequenceEntity(Long branchId) {
        this.branchId = branchId;
        this.lastNumber = 0;
    }

    public Long getBranchId() {
        return branchId;
    }

    public long getLastNumber() {
        return lastNumber;
    }

    public void setLastNumber(long lastNumber) {
        this.lastNumber = lastNumber;
    }
}
