package com.ridehailing.service;
import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Captain;
import java.util.*;
public final class EarningsLedger {
    private final Map<String,Money> captainGross=new LinkedHashMap<>();
    private Money platformCommission=Money.ZERO;
    private Money totalCollected=Money.ZERO;
    private Money captainCancellationFees=Money.ZERO;
    public void recordTrip(Captain captain,Money fare) {
        Money commission=fare.percent(20);
        Money captainShare=fare.minus(commission);
        captainGross.merge(captain.getId(),captainShare,Money::plus);
        captain.creditEarnings(captainShare);
        platformCommission=platformCommission.plus(commission);
        totalCollected=totalCollected.plus(fare);
    }
    public void recordFee(Captain beneficiary,Money fee) {
        beneficiary.creditEarnings(fee);captainCancellationFees=captainCancellationFees.plus(fee);
        totalCollected=totalCollected.plus(fee);
    }
    public Map<String,Money> getCaptainEarnings(){return Collections.unmodifiableMap(captainGross);}
    public Money getPlatformCommission(){return platformCommission;}
    public Money getTotalCollected(){return totalCollected;}
    public Money getCaptainCancellationFees(){return captainCancellationFees;}
    public boolean booksBalanced(){Money sum=platformCommission;for(Money m:captainGross.values())sum=sum.plus(m);return sum.equals(totalCollected.minus(captainCancellationFees)) || sum.equals(totalCollected);}
}
