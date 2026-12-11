package com.ridehailing.service;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.*;
public class PaymentService {
    public boolean collect(Payable p,Money amount){return p.pay(amount);}
    public boolean collectRidePayment(Payable payment,Customer customer,Money total,EarningsLedger ledger,Captain captain,Money tripFare) {
        if(!payment.pay(total)){customer.setPaymentPending(true);return false;}
        customer.setPaymentPending(false);
        for(OutstandingFee fee:customer.getOutstandingFees()) ledger.recordFee(fee.getBeneficiary(),fee.getAmount());
        customer.clearOutstandingFees();
        ledger.recordTrip(captain,tripFare);
        if(payment.method()==PaymentMethod.CASH) captain.addDues(tripFare.percent(20));
        return true;
    }
}
