package com.ridehailing.check;
import com.ridehailing.model.common.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.model.user.*;import com.ridehailing.model.ride.*;import com.ridehailing.model.payment.*;import com.ridehailing.service.*;import com.ridehailing.notification.*;import java.util.*;import java.time.*;import com.ridehailing.time.*;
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

  FareService workedFareService = new FareService();
  FareReceipt workedExample1 = workedFareService.receipt(
   new CabEconomy("TN-30-WE-1001","Dzire"),
   10,25,1.0,0,false,null,Money.ZERO
  );
  check("Worked Example 1 - Day Cab Economy total Rs.238.88",
   workedExample1.getTotal().equals(Money.of("238.88")));

  FareReceipt workedExample2 = workedFareService.receipt(
   new Auto("TN-31-WE-1002","Auto"),
   8,20,1.2,6,true,"FIRSTRIDE",Money.of(25)
  );
  check("Worked Example 2 - Night Auto total Rs.178.00",
   workedExample2.getTotal().equals(Money.of("178.00")));

  Customer feeCustomer=new Customer("Fee User","+91 98401 22222","fee@bank",ChennaiPlaces.EGMORE);
  Captain feeCaptain=new Captain("Fee Captain","+91 98401 22223",new Bike("TN-21-AA-2221","Bike"),ChennaiPlaces.EGMORE);
  feeCaptain.verifyKyc();feeCaptain.goOnline(ChennaiPlaces.EGMORE);
  feeCustomer.addOutstandingFee(new OutstandingFee(Money.of(25),feeCaptain));
  check("Outstanding fee stored",feeCustomer.getOutstandingFees().size()==1);
  check("Outstanding fee total",feeCustomer.getTotalOutstandingFees().equals(Money.of(25)));
  feeCustomer.clearOutstandingFees();
  check("Outstanding fees clear after payment",feeCustomer.getTotalOutstandingFees().isZero());
  feeCaptain.acceptRide();feeCaptain.releaseRide();
  check("Captain released after cancelled ride",feeCaptain.getStatus()==CaptainStatus.AVAILABLE);
  feeCaptain.receiveRating(5);
  check("Captain rating average",feeCaptain.getAverageRating()==5.0);
  feeCaptain.creditEarnings(Money.of(100));
  check("Captain earnings credited",feeCaptain.getEarnings().equals(Money.of(100)));

  SimulatedClock testClock=new SimulatedClock(LocalDateTime.of(2026,12,11,10,0));
  RideService testService=new RideService(List.of(feeCaptain),testClock);
  Ride noShowTest=null;
  try {
   noShowTest=testService.bookRide(feeCustomer,ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.BIKE,1,"1234");
   noShowTest.markArrived(testClock.now());testClock.advanceMinutes(5);
   testService.markNoShow(noShowTest,feeCustomer);
  } catch(Exception e) { }
  check("No-show fee after five minutes",noShowTest!=null&&noShowTest.getStatus()==RideStatus.CANCELLED&&feeCustomer.getTotalOutstandingFees().equals(Money.of(25)));
  check("No-show releases captain",feeCaptain.getStatus()==CaptainStatus.AVAILABLE);
  feeCustomer.clearOutstandingFees();
  Ride lateCancelTest=null;
  try {
   lateCancelTest=testService.bookRide(feeCustomer,ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.BIKE,1,"4321");
   testClock.advanceMinutes(3);
   testService.cancelByCustomer(lateCancelTest,feeCustomer);
  } catch(Exception e) { }
  check("Late cancellation creates vehicle fee",lateCancelTest!=null&&lateCancelTest.getStatus()==RideStatus.CANCELLED&&feeCustomer.getTotalOutstandingFees().equals(Money.of(20)));
  check("Late cancellation releases captain",feeCaptain.getStatus()==CaptainStatus.AVAILABLE);

  feeCustomer.setPaymentPending(true);
  boolean pendingBlocked=false;
  try { testService.bookRide(feeCustomer,ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.BIKE,1,"1234"); }
  catch(IllegalStateException e) { pendingBlocked=true; }
  catch(Exception e) { }
  check("Pending payment blocks new booking",pendingBlocked);
  feeCustomer.setPaymentPending(false);

  System.out.println("\nSelfCheck result: "+passed+" PASS, "+failed+" FAIL");
  if(failed>0)System.exit(1);
 }
}

