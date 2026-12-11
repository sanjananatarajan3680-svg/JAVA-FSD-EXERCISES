package com.ridehailing.model.user;
import com.ridehailing.model.common.Money;
public final class OutstandingFee {
    private final Money amount;
    private final Captain beneficiary;
    public OutstandingFee(Money amount, Captain beneficiary) {
        if (amount == null || amount.isZero() || beneficiary == null)
            throw new IllegalArgumentException("Valid fee and beneficiary required");
        this.amount = amount; this.beneficiary = beneficiary;
    }
    public Money getAmount() { return amount; }
    public Captain getBeneficiary() { return beneficiary; }
}
