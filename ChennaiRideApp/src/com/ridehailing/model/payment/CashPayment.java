package com.ridehailing.model.payment;
import com.ridehailing.model.common.Money;
public final class CashPayment implements Payable {private boolean used;public boolean pay(Money m){if(used)throw new IllegalStateException("Payment already used");used=true;return true;}public PaymentMethod method(){return PaymentMethod.CASH;}public String resultMessage(){return "Cash collected by captain";}}
