package com.ridehailing.service;
import com.ridehailing.model.common.*; import com.ridehailing.model.vehicle.*; import com.ridehailing.model.ride.*; import java.math.*;
public class FareService {
 public double surge(boolean peak,boolean hotspot,int demand,int supply){double s=1;if(peak)s+=.1;if(peak&&hotspot)s+=.3;if(supply==0)s+=.5;else if(demand>supply)s+=.25*(demand-supply)/supply;return Math.min(2.0,Math.round(s*10.0)/10.0);}
 public Money estimate(Vehicle v,double km,long minutes){return v.calculateBaseFare(km,minutes);}
 public FareReceipt receipt(Vehicle v,double km,long min,double multiplier,long wait,boolean night,String coupon,Money oldFees){
  Money base=v.calculateBaseFare(km,min);Money waiting=Money.of(Math.max(0,wait-3));Money surge=base.times(multiplier-1);Money nightFee=night?base.plus(surge).percent(20):Money.ZERO;Money discount="FIRSTRIDE".equals(coupon)&&base.plus(waiting).plus(surge).plus(nightFee).isGreaterThan(Money.of(100))?Money.of(50):Money.ZERO;
  return new FareReceipt(base,waiting,surge,nightFee,discount,oldFees);
 }
}
