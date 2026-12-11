package com.ridehailing.model.user;
import com.ridehailing.model.common.*; import java.util.*;
public final class Customer extends User {
 private static int next=1001; private final String upiId; private Money wallet=Money.ZERO; private final List<String> history=new ArrayList<>();
 public Customer(String n,String p,String upi,Location l){super("CUS-"+(next++),n,p,l);if(upi==null||!upi.contains("@"))throw new IllegalArgumentException("Invalid UPI ID");upiId=upi;}
 public String getRole(){return "CUSTOMER";} public Money getWalletBalance(){return wallet;}
 public void topUpWallet(Money m){if(m.isZero()||m.isGreaterThan(Money.of(10000)))throw new IllegalArgumentException("Top-up must be positive and <= ₹10,000");wallet=wallet.plus(m);}
 public void debitWallet(Money m){if(wallet.isLessThan(m))throw new IllegalStateException("Insufficient wallet balance");wallet=wallet.minus(m);}
 public List<String> getRideHistory(){return Collections.unmodifiableList(history);} public void addRide(String id){history.add(id);}
}
