package com.ridehailing.app;
import com.ridehailing.model.common.*;import com.ridehailing.model.user.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.model.ride.*;import com.ridehailing.model.payment.*;import com.ridehailing.service.*;import com.ridehailing.time.*;import java.time.*;import java.util.*;
public final class ChennaiRideApp {
 public static final int GST_PERCENT=5,COMMISSION_PERCENT=20;private ChennaiRideApp(){}
 public static void main(String[] args){
  System.out.println("======================================");System.out.println("       CHENNAI RIDE APP");System.out.println("======================================");
  SimulatedClock clock=new SimulatedClock(LocalDateTime.of(2026,12,11,8,30));
  Customer customer=new Customer("Arun","+91 98401 23456","arun@okhdfcbank",ChennaiPlaces.EGMORE);customer.topUpWallet(Money.of(1000));
  Captain captain=new Captain("Kumar","+91 98401 23456",new CabEconomy("TN-09-AB-1234","Swift Dzire"),ChennaiPlaces.EGMORE);captain.verifyKyc();captain.goOnline(ChennaiPlaces.EGMORE);
  RideService service=new RideService(List.of(captain));
  System.out.println("Simulated time: "+clock.now());System.out.println("Customer: "+customer.getId()+" | Wallet: "+customer.getWalletBalance());
  FareService fare=new FareService();
  System.out.println("\nFARE ESTIMATES: Egmore -> Tambaram");
  Vehicle[] vehicles={new Bike("TN-01-AA-1111","Bike"),new Auto("TN-02-BB-2222","Auto"),new CabEconomy("TN-03-CC-3333","Economy"),new CabPremium("TN-04-DD-4444","Premium")};
  for(Vehicle v:vehicles){long m=v.travelMinutes(ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM),true,false);System.out.println(v.getType().label()+": "+fare.estimate(v,ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM),m)+" | ETA "+m+" min");}
  try{
   Ride ride=service.bookRide(customer,ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,VehicleType.CAB_ECONOMY,1,"1234");
   System.out.println("\nBOOKED "+ride.getId()+" | "+ride.getStatus()+" | "+ride.getEstimate());ride.markArrived();System.out.println("OTP shown to customer: "+ride.revealOtpTo(customer));ride.start("1234");System.out.println("Ride status: "+ride.getStatus());
   captain.finishRide(ChennaiPlaces.TAMBARAM);ride.complete();System.out.println("Ride status: "+ride.getStatus());
   FareReceipt receipt=fare.receipt(captain.getVehicle(),ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM),35,1.0,0,false,null,Money.ZERO);System.out.println("\nRECEIPT\n"+receipt);
   PaymentService ps=new PaymentService();Payable payment=new WalletPayment(customer);boolean ok=ps.collect(payment,receipt.getTotal());System.out.println("Payment: "+payment.resultMessage()+" | success="+ok);
   System.out.println("\nRIDE TIMELINE\n"+ride.timelineAsText());
  }catch(Exception e){System.out.println("Ride could not be completed: "+e.getMessage());}
  System.out.println("\nEnd of simulated day.");
 }
}
