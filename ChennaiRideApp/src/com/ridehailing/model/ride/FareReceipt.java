package com.ridehailing.model.ride;
import com.ridehailing.model.common.Money;
public final class FareReceipt {
 private final Money base,waiting,surge,night,coupon,previousFees,gst,total;
 public FareReceipt(Money base,Money waiting,Money surge,Money night,Money coupon,Money previousFees){
  this.base=base;this.waiting=waiting;this.surge=surge;this.night=night;this.coupon=coupon;this.previousFees=previousFees;
  Money trip=base.plus(waiting).plus(surge).plus(night); Money discount=Money.min(coupon,trip); Money taxable=trip.minus(discount).plus(previousFees);
  gst=taxable.percent(5);total=taxable.plus(gst);
 }
 public Money getTotal(){return total;} public Money getGst(){return gst;}
 public Money getTripAmount(){Money trip=base.plus(waiting).plus(surge).plus(night);return trip.minus(Money.min(coupon,trip));}
 public String toString(){return "Base/trip fare: "+base+"\nWaiting: "+waiting+"\nSurge: "+surge+"\nNight: "+night+"\nCoupon: -"+coupon+"\nPrevious fees: "+previousFees+"\nGST (5%): "+gst+"\nTOTAL: "+total;}
}
