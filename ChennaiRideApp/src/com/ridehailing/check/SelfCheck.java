package com.ridehailing.check;
import com.ridehailing.model.common.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.model.user.*;import com.ridehailing.model.ride.*;import com.ridehailing.model.payment.*;import com.ridehailing.service.*;import com.ridehailing.notification.*;import java.util.*;
public final class SelfCheck {
 private static int passed,failed;private static void check(String n,boolean ok){if(ok){passed++;System.out.println("PASS: "+n);}else{failed++;System.out.println("FAIL: "+n);}}
 public static void main(String[] args){
  check("Money rounds HALF_UP",Money.of("10.005").equals(Money.of("10.01")));
  boolean neg=false;try{Money.of(10).minus(Money.of(20));}catch(IllegalArgumentException e){neg=true;}check("Negative money rejected",neg);
  check("Money equality",Money.of(20).equals(Money.of("20.00")));
  check("Money plus",Money.of(10).plus(Money.of(5)).equals(Money.of(15)));
  check("Money percent",Money.of(200).percent(5).equals(Money.of(10)));
  check("Money zero",Money.ZERO.isZero());
  check("Location same coordinates equality",new Location("A",13,80).equals(new Location("B",13,80)));
  check("Location distance symmetric",Math.abs(ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM)-ChennaiPlaces.TAMBARAM.distanceTo(ChennaiPlaces.EGMORE))<.0001);
  check("Chennai service area",new ServiceArea().contains(ChennaiPlaces.EGMORE));
  boolean badPlate=false;try{new Bike("KA-01-AB-1234","Splendor");}catch(IllegalArgumentException e){badPlate=true;}check("Non-TN plate rejected",badPlate);
  Vehicle bike=new Bike("TN-09-AB-1234","Splendor");check("Bike minimum fare",bike.calculateBaseFare(1,3).equals(Money.of(25)));
  check("Bike seat capacity",bike.seatCapacity()==1);
  check("Auto passenger capacity",VehicleType.AUTO.canCarry(3));
  check("Auto rejects 4 passengers",!VehicleType.AUTO.canCarry(4));
  check("Cab economy fare example",new CabEconomy("TN-10-AB-1234","Dzire").calculateBaseFare(10,25).equals(Money.of("227.50")));
  check("Cab premium seats",new CabPremium("TN-11-AB-1234","Innova").seatCapacity()==6);
  check("Surge peak hotspot supply",new FareService().surge(true,true,5,2)==1.8);
  check("Surge no supply",new FareService().surge(false,false,1,0)==1.5);
  check("Sms ignores normal events",!new SmsNotifier().handles("RIDE_STARTED"));
  check("Sms handles completion",new SmsNotifier().handles("RIDE_COMPLETED"));
  Customer c=new Customer("Arun","+91 98401 23456","arun@bank",ChennaiPlaces.EGMORE);c.topUpWallet(Money.of(50));
  check("Wallet top up",c.getWalletBalance().equals(Money.of(50)));
  boolean low=false;try{c.debitWallet(Money.of(60));}catch(IllegalStateException e){low=true;}check("Wallet prevents overdraft",low);
  check("Wallet unchanged after failed debit",c.getWalletBalance().equals(Money.of(50)));
  boolean immutable=false;try{c.getRideHistory().add("x");}catch(UnsupportedOperationException e){immutable=true;}check("Ride history unmodifiable",immutable);
  Captain cap=new Captain("Kumar","+91 98401 23456",new Auto("TN-12-AB-1234","Auto"),ChennaiPlaces.T_NAGAR);check("Captain begins KYC pending",cap.getStatus()==CaptainStatus.KYC_PENDING);cap.verifyKyc();cap.goOnline(ChennaiPlaces.T_NAGAR);check("Captain becomes available",cap.getStatus()==CaptainStatus.AVAILABLE);
  cap.addDues(Money.of(540));check("Cash dues block",cap.blockedForCash());cap.settleDues();check("Dues settlement",!cap.blockedForCash());
  check("Captain acceptance rate initial",cap.acceptanceRate()==0);
  check("Vehicle equality by registration",new Bike("TN-13-AA-1111","A").equals(new Bike("TN-13-AA-1111","B")));
  check("Vehicle travel minutes minimum one",bike.travelMinutes(0,false,false)==1);
  check("RideStatus active",RideStatus.IN_PROGRESS.active());
  check("Completed not active",!RideStatus.COMPLETED.active());
  check("Ride cancellation only pre-trip",RideStatus.CAPTAIN_ARRIVED.canBeCancelled()&&!RideStatus.IN_PROGRESS.canBeCancelled());
  check("Fare receipt total includes GST",new FareReceipt(Money.of(100),Money.ZERO,Money.ZERO,Money.ZERO,Money.ZERO,Money.ZERO).getTotal().equals(Money.of(105)));
  System.out.println("\nSelfCheck result: "+passed+" PASS, "+failed+" FAIL");
  if(failed>0)System.exit(1);
 }
}
