package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import java.util.*;
public final class Customer extends User {
    private static int next = 1001;
    private final String upiId;
    private Money wallet = Money.ZERO;
    private boolean paymentPending;
    private final List<String> history = new ArrayList<>();
    private final List<OutstandingFee> outstandingFees = new ArrayList<>();
    public Customer(String n, String p, String upi, Location l) {
        super("CUS-" + (next++), n, p, l);
        if (upi == null || !upi.contains("@")) throw new IllegalArgumentException("Invalid UPI ID");
        upiId = upi;
    }
    public String getRole() { return "CUSTOMER"; }
    public String getUpiId() { return upiId; }
    public Money getWalletBalance() { return wallet; }
    public boolean hasPendingPayment() { return paymentPending; }
    public void setPaymentPending(boolean pending) { paymentPending = pending; }
    public void topUpWallet(Money m) {
        if (m == null || m.isZero() || m.isGreaterThan(Money.of(10000)))
            throw new IllegalArgumentException("Top-up must be positive and <= Rs.10,000");
        wallet = wallet.plus(m);
    }
    public void debitWallet(Money m) {
        if (m == null || wallet.isLessThan(m)) throw new IllegalStateException("Insufficient wallet balance");
        wallet = wallet.minus(m);
    }
    public List<String> getRideHistory() { return Collections.unmodifiableList(history); }
    public void addRide(String id) { history.add(id); }
    public void addOutstandingFee(OutstandingFee fee) {
        if (fee == null) throw new IllegalArgumentException("Fee cannot be null");
        outstandingFees.add(fee);
    }
    public List<OutstandingFee> getOutstandingFees() { return Collections.unmodifiableList(outstandingFees); }
    public Money getTotalOutstandingFees() {
        Money total = Money.ZERO;
        for (OutstandingFee fee : outstandingFees) total = total.plus(fee.getAmount());
        return total;
    }
    public void clearOutstandingFees() { outstandingFees.clear(); }
}
