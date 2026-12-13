package com.ridehailing.app;

import com.ridehailing.model.common.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.service.*;
import com.ridehailing.time.*;
import java.time.*;
import java.util.*;

public final class ChennaiRideApp {
    public static final int GST_PERCENT=5, COMMISSION_PERCENT=20;
    private ChennaiRideApp(){}

    public static void main(String[] args) {
        System.out.println("================================================");
        System.out.println("          CHENNAI RIDE APP - SIMULATED DAY");
        System.out.println("================================================");
        SimulatedClock clock=new SimulatedClock(LocalDateTime.of(2026,12,11,8,30));
        List<Customer> customers=List.of(
            customer("Arun","arun@bank",ChennaiPlaces.EGMORE),
            customer("Meena","meena@bank",ChennaiPlaces.T_NAGAR),
            customer("Kavin","kavin@bank",ChennaiPlaces.KOYAMBEDU),
            customer("Divya","divya@bank",ChennaiPlaces.CHROMEPET)
        );
        List<Captain> captains=createCaptains();
        EarningsLedger ledger=new EarningsLedger();
        RatingService ratings=new RatingService();
        PaymentService payments=new PaymentService();
        RideService rides=new RideService(captains,clock);
        List<Ride> completed=new ArrayList<>();

        System.out.println("Clock starts: "+clock.now());
        System.out.println("Customers: "+customers.size()+" | Captains: "+captains.size());

        // 1. Fare estimates for all vehicle categories.
        System.out.println("\n[1] FARE ESTIMATES: Egmore -> Tambaram at 09:10");
        clock.advanceMinutes(40);
        double longKm=ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM);
        FareService fare=new FareService();
        Vehicle[] sampleVehicles={
            new Bike("TN-01-AA-1001","Bike"),
            new Auto("TN-02-BB-1002","Auto"),
            new CabEconomy("TN-03-CC-1003","Economy"),
            new CabPremium("TN-04-DD-1004","Premium")
        };
        for(Vehicle v:sampleVehicles) {
            long eta=v.travelMinutes(longKm,true,true);
            double surge=fare.surge(true,true,7,3);
            Money estimate=fare.estimate(v,longKm,eta).times(surge);
            System.out.println(v.getType().label()+": "+estimate+" | surge x"+surge+" | ETA "+eta+" min");
        }

        // 2. Assignment worked fare examples.
        System.out.println("\n[2] ASSIGNMENT WORKED FARE EXAMPLES");

        System.out.println("\nWorked Example 1: Day Ride - Cab Economy");
        FareReceipt example1 = fare.receipt(
            new CabEconomy("TN-30-WE-1001","Dzire"),
            10,25,1.0,0,false,null,Money.ZERO
        );
        System.out.println("Distance: 10 km | Duration: 25 minutes | Surge: x1.0");
        System.out.println("Base fare: Rs.50 + Rs.140 distance + Rs.37.50 time = Rs.227.50");
        System.out.println(example1);
        System.out.println("Expected total: Rs.238.88");

        System.out.println("\nWorked Example 2: Night Ride - Auto");
        FareReceipt example2 = fare.receipt(
            new Auto("TN-31-WE-1002","Auto"),
            8,20,1.2,6,true,"FIRSTRIDE",Money.of(25)
        );
        System.out.println("Distance: 8 km | Duration: 20 minutes | Surge: x1.2");
        System.out.println("Waiting: 3 minutes charged | Coupon: FIRSTRIDE | Previous fee: Rs.25");
        System.out.println("Base fare: Rs.25 + Rs.88 distance + Rs.20 time = Rs.133.00");
        System.out.println(example2);
        System.out.println("Expected total: Rs.178.00");

        // 3. Happy path: Cab Economy, wallet payment, receipt and timeline.
        System.out.println("\n[2] HAPPY PATH - CAB ECONOMY / WALLET");
        Ride happy=safeBook(rides,customers.get(0),ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.CAB_ECONOMY,"1111",false);
        if(happy!=null) {
            Captain cap=happy.getCaptain(); happy.markArrived(clock.now()); rides.startRide(happy,"1111");
            cap.finishRide(happy.getDrop()); happy.complete(); completed.add(happy);
            FareReceipt receipt=receiptFor(happy,fare,clock,false,null);
            boolean paid=payments.collectRidePayment(new WalletPayment(customers.get(0)),customers.get(0),
                receipt.getTotal(),ledger,cap,receipt.getTripAmount());
            System.out.println("Offer log: assigned "+cap.getId()+"; status="+happy.getStatus());
            System.out.println("Receipt:\n"+receipt);
            System.out.println("Wallet payment: "+paid);
            System.out.println("Timeline:\n"+happy.timelineAsText());
        }

        // 3. Preferred-trip rejection: nearest bike is short-trip-only; next eligible accepts.
        System.out.println("\n[3] MATCHING REJECTION - SHORT-TRIP CAPTAIN SKIPPED");
        Captain shortOnly=captains.get(0);
        double rejectionKm=ChennaiPlaces.EGMORE.distanceTo(ChennaiPlaces.TAMBARAM);
        shortOnly.recordRejectedOffer();
        System.out.println(shortOnly.getId()+" rejected the long trip: preferred limit is "+shortOnly.getMaxPreferredTripKm()+" km");
        Ride reassigned=safeBook(rides,customers.get(0),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,VehicleType.BIKE,"2222",false);
        if(reassigned!=null) {
            System.out.println("Next eligible captain accepted: "+reassigned.getCaptain().getId());
            reassigned.getCaptain().releaseRide(); reassigned.systemCancel("DEMO_COMPLETE");
        }
        Ride captainCancel=safeBook(rides,customers.get(0),ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.BIKE,"2233",false);
        if(captainCancel!=null) {
            Captain original=captainCancel.getCaptain();
            try {
                rides.cancelByCaptain(captainCancel,original);
                System.out.println("Captain cancellation was free; excluded "+original.getId()+
                    "; replacement="+captainCancel.getCaptain().getId());
                captainCancel.getCaptain().releaseRide();captainCancel.systemCancel("DEMO_COMPLETE");
            } catch(Exception e) { System.out.println("Captain cancellation handled: "+e.getMessage()); }
        }

        // 4. Late customer cancellation after four minutes.
        System.out.println("\n[4] LATE CANCELLATION - FEE CARRIED FORWARD");
        Ride late=safeBook(rides,customers.get(2),ChennaiPlaces.KOYAMBEDU,ChennaiPlaces.T_NAGAR,VehicleType.AUTO,"3333",false);
        if(late!=null) {
            clock.advanceMinutes(4); rides.cancelByCustomer(late,customers.get(2));
            System.out.println("Late-cancel fee stored: "+customers.get(2).getTotalOutstandingFees());
        }

        // 5. No-show after five-minute wait.
        System.out.println("\n[5] CUSTOMER NO-SHOW AFTER FIVE MINUTES");
        Ride noShow=safeBook(rides,customers.get(3),ChennaiPlaces.CHROMEPET,ChennaiPlaces.PERUNGUDI,VehicleType.CAB_PREMIUM,"4444",false);
        if(noShow!=null) {
            noShow.markArrived(clock.now()); clock.advanceMinutes(5);
            rides.markNoShow(noShow,customers.get(3));
            System.out.println("No-show fee stored: "+customers.get(3).getTotalOutstandingFees());
        }

        // 6. OTP retry and automatic cancellation after three failures.
        System.out.println("\n[6] OTP VALIDATION");
        Ride otpRide=safeBook(rides,customers.get(0),ChennaiPlaces.EGMORE,ChennaiPlaces.T_NAGAR,VehicleType.AUTO,"5555",false);
        if(otpRide!=null) {
            otpRide.markArrived(clock.now());
            for(int i=0;i<2;i++) try{rides.startRide(otpRide,"0000");}catch(IllegalArgumentException e){System.out.println("Wrong OTP handled: "+e.getMessage());}
            rides.startRide(otpRide,"5555"); System.out.println("Correct OTP accepted: "+otpRide.getStatus());
            otpRide.getCaptain().finishRide(otpRide.getDrop()); otpRide.complete(); completed.add(otpRide);
            FareReceipt r=receiptFor(otpRide,fare,clock,false,null);
            payments.collectRidePayment(new WalletPayment(customers.get(0)),customers.get(0),r.getTotal(),ledger,otpRide.getCaptain(),r.getTripAmount());
        }
        Ride otpFail=safeBook(rides,customers.get(1),ChennaiPlaces.T_NAGAR,ChennaiPlaces.EGMORE,VehicleType.AUTO,"6666",false);
        if(otpFail!=null) {
            otpFail.markArrived(clock.now());
            for(int i=0;i<3;i++)try{rides.startRide(otpFail,"9999");}catch(IllegalArgumentException e){System.out.println("OTP attempt "+(i+1)+": "+e.getMessage());}
            if(otpFail.getCaptain().getStatus()==CaptainStatus.ON_RIDE)otpFail.getCaptain().releaseRide();
            System.out.println("Three wrong OTPs -> "+otpFail.getStatus());
        }

        // 7. Destination update and early completion.
        System.out.println("\n[7] DESTINATION CHANGE / EARLY COMPLETION");
        Ride changed=safeBook(rides,customers.get(1),ChennaiPlaces.T_NAGAR,ChennaiPlaces.PERUNGUDI,VehicleType.CAB_ECONOMY,"7777",false);
        if(changed!=null) {
            changed.markArrived(clock.now());rides.startRide(changed,"7777");
            changed.changeDestination(ChennaiPlaces.EGMORE);
            changed.getCaptain().finishRide(changed.getDrop()); changed.complete(); completed.add(changed);
            FareReceipt r=receiptFor(changed,fare,clock,false,null);
            payments.collectRidePayment(new WalletPayment(customers.get(1)),customers.get(1),r.getTotal(),ledger,changed.getCaptain(),r.getTripAmount());
            System.out.println("Updated drop: "+changed.getDrop().getName()+" | "+changed.getStatus());
        }
        Ride early=safeBook(rides,customers.get(0),ChennaiPlaces.EGMORE,ChennaiPlaces.TAMBARAM,VehicleType.CAB_ECONOMY,"7788",false);
        if(early!=null) {
            early.markArrived(clock.now());rides.startRide(early,"7788");
            early.getCaptain().finishRide(ChennaiPlaces.CHENNAI_CENTRAL);
            early.completeEarly(ChennaiPlaces.CHENNAI_CENTRAL);completed.add(early);
            FareReceipt r=receiptFor(early,fare,clock,false,null);
            payments.collectRidePayment(new WalletPayment(customers.get(0)),customers.get(0),r.getTotal(),ledger,early.getCaptain(),r.getTripAmount());
            System.out.println("Separate ride ended early at: "+early.getDrop().getName()+" | "+early.getStatus());
        }

        // 8. UPI outage -> PAYMENT_PENDING -> cash retry; includes carried cancellation fee.
        System.out.println("\n[8] UPI FAILURE, PAYMENT_PENDING AND CASH RETRY");
        Ride retry=safeBook(rides,customers.get(2),ChennaiPlaces.KOYAMBEDU,ChennaiPlaces.T_NAGAR,VehicleType.AUTO,"8888",false);
        if(retry!=null) {
            retry.markArrived(clock.now());rides.startRide(retry,"8888");retry.getCaptain().finishRide(retry.getDrop());
            FareReceipt r=receiptFor(retry,fare,clock,false,null);
            boolean upiOk=payments.collectRidePayment(new UpiPayment(false),customers.get(2),r.getTotal(),ledger,retry.getCaptain(),r.getTripAmount());
            if(!upiOk){
                retry.paymentPending();System.out.println("UPI: bank outage | ride="+retry.getStatus());
                customers.get(2).setPaymentPending(true);
                safeBook(rides,customers.get(2),ChennaiPlaces.KOYAMBEDU,ChennaiPlaces.T_NAGAR,VehicleType.AUTO,"8889",false);
            }
            boolean cashOk=payments.collectRidePayment(new CashPayment(),customers.get(2),r.getTotal(),ledger,retry.getCaptain(),r.getTripAmount());
            if(cashOk){retry.complete();completed.add(retry);}
            System.out.println("Cash retry successful: "+cashOk+" | outstanding fees: "+customers.get(2).getTotalOutstandingFees());
        }

        // 9. Cash collections increase captain dues; once dues exceed Rs.500, skip that captain.
        System.out.println("\n[9] CASH DUES THRESHOLD AND MATCHING RESTRICTION");
        Captain autoOne=captains.get(2);
        autoOne.addDues(Money.of("465.25"));
        System.out.println(autoOne.getId()+" starting dues="+autoOne.getDues());
        Ride firstCash=safeBook(rides,customers.get(1),ChennaiPlaces.T_NAGAR,ChennaiPlaces.TAMBARAM,VehicleType.AUTO,"9911",true);
        if(firstCash!=null) {
            firstCash.markArrived(clock.now());rides.startRide(firstCash,"9911");
            firstCash.getCaptain().finishRide(firstCash.getDrop());firstCash.complete();completed.add(firstCash);
            FareReceipt r=receiptFor(firstCash,fare,clock,false,null);
            payments.collectRidePayment(new CashPayment(),customers.get(1),r.getTotal(),ledger,firstCash.getCaptain(),r.getTripAmount());
            System.out.println("Cash trip captain: "+firstCash.getCaptain().getId()+" | dues after commission: "+firstCash.getCaptain().getDues());
            System.out.println("Blocked after crossing Rs.500: "+firstCash.getCaptain().blockedForCash());
        }
        Ride secondCash=safeBook(rides,customers.get(1),ChennaiPlaces.T_NAGAR,ChennaiPlaces.EGMORE,VehicleType.AUTO,"9912",true);
        if(secondCash!=null) {
            System.out.println("Next cash ride skipped previous captain and assigned: "+secondCash.getCaptain().getId());
            secondCash.markArrived(clock.now());rides.startRide(secondCash,"9912");
            secondCash.getCaptain().finishRide(secondCash.getDrop());secondCash.complete();completed.add(secondCash);
            FareReceipt r=receiptFor(secondCash,fare,clock,false,null);
            payments.collectRidePayment(new CashPayment(),customers.get(1),r.getTotal(),ledger,secondCash.getCaptain(),r.getTripAmount());
        }
        System.out.println("High-dues captain skipped: "+captains.get(5).getId()+" dues="+captains.get(5).getDues());

        // 10. Night fare with FIRSTRIDE coupon and carry-forward no-show fee.
        System.out.println("\n[10] NIGHT RIDE WITH FIRSTRIDE COUPON");
        clock.advanceMinutes(14*60+11);
        System.out.println("Simulated time: "+clock.now());
        Ride night=safeBook(rides,customers.get(3),ChennaiPlaces.CHROMEPET,ChennaiPlaces.PERUNGUDI,VehicleType.CAB_PREMIUM,"1010",false);
        if(night!=null) {
            night.markArrived(clock.now());rides.startRide(night,"1010");night.getCaptain().finishRide(night.getDrop());night.complete();completed.add(night);
            FareReceipt r=receiptFor(night,fare,clock,true,"FIRSTRIDE");
            boolean paid=payments.collectRidePayment(new WalletPayment(customers.get(3)),customers.get(3),r.getTotal(),ledger,night.getCaptain(),r.getTripAmount());
            System.out.println(r);System.out.println("Night payment successful: "+paid);
        }

        // 11. Rate completed rides; show leaderboard and flagged captains.
        System.out.println("\n[11] RATINGS, LEADERBOARD AND FLAGGED CAPTAINS");
        for(Ride r:completed) ratings.rate(r.getCaptain(),5);
        Captain flagged=captains.get(1);
        ratings.rate(flagged,1);ratings.rate(flagged,1);ratings.rate(flagged,1);
        System.out.println("Completed rides rated: "+completed.size());
        System.out.println("Leaderboard:");
        for(Captain c:ratings.leaderboard(captains))
            System.out.printf(Locale.ROOT,"  %s | %.2f/5 | %d ratings%n",c.getName(),c.getAverageRating(),c.getRatingCount());
        System.out.println("Flagged captains:");
        for(Captain c:ratings.flagged(captains))System.out.println("  "+c.getId()+" "+c.getName());

        // 12. End-of-day report and accounting reconciliation.
        System.out.println("\n[12] END-OF-DAY REPORT");
        for(Captain c:captains)
            System.out.println(c.getId()+" "+c.getName()+" | earnings="+c.getEarnings()+" | dues="+c.getDues()+" | rides="+c.getCompletedRides());
        System.out.println("Platform commission: "+ledger.getPlatformCommission());
        System.out.println("Cancellation/no-show fees credited: "+ledger.getCaptainCancellationFees());
        System.out.println("Total recorded collections (ex-GST ledger): "+ledger.getTotalCollected());
        System.out.println("Books balanced: "+(ledger.booksBalanced()?"YES":"NO"));
        System.out.println("\nEnd of simulated day.");
    }

    private static Customer customer(String name,String upi,Location loc) {
        Customer c=new Customer(name,"+91 98401 23456",upi,loc);c.topUpWallet(Money.of(5000));return c;
    }
    private static List<Captain> createCaptains() {
        List<Captain> list=new ArrayList<>();
        list.add(new Captain("Bike Short","+91 98401 11111",new Bike("TN-11-AA-1111","Bike"),ChennaiPlaces.EGMORE,5));
        list.add(new Captain("Bike Long","+91 98401 11112",new Bike("TN-12-AA-1112","Bike"),ChennaiPlaces.EGMORE,60));
        list.add(new Captain("Auto One","+91 98401 11113",new Auto("TN-13-BB-1113","Auto"),ChennaiPlaces.KOYAMBEDU,60));
        Captain autoSecond=new Captain("Auto Two","+91 98401 11114",new Auto("TN-14-BB-1114","Auto"),ChennaiPlaces.T_NAGAR,60);
        list.add(autoSecond);
        list.add(new Captain("Economy One","+91 98401 11115",new CabEconomy("TN-15-CC-1115","Dzire"),ChennaiPlaces.EGMORE,60));
        Captain highDues=new Captain("Economy High Dues","+91 98401 11116",new CabEconomy("TN-16-CC-1116","Etios"),ChennaiPlaces.T_NAGAR,60);
        highDues.addDues(Money.of(600));list.add(highDues);
        list.add(new Captain("Premium One","+91 98401 11117",new CabPremium("TN-17-DD-1117","Innova"),ChennaiPlaces.CHROMEPET,60));
        list.add(new Captain("Premium KYC Pending","+91 98401 11118",new CabPremium("TN-18-DD-1118","Crysta"),ChennaiPlaces.PERUNGUDI,60));
        for(int i=0;i<list.size()-1;i++){list.get(i).verifyKyc();list.get(i).goOnline(list.get(i).getLocation());}
        return list;
    }
    private static Ride safeBook(RideService service,Customer c,Location p,Location d,VehicleType t,String otp,boolean cash) {
        try{return service.bookRide(c,p,d,t,1,otp,cash);}
        catch(Exception e){System.out.println("Booking handled: "+e.getMessage());return null;}
    }
    private static FareReceipt receiptFor(Ride ride,FareService fare,SimulatedClock clock,boolean night,String coupon) {
        double km=ride.getPickup().distanceTo(ride.getDrop());
        long mins=ride.getCaptain().getVehicle().travelMinutes(km,false,false);
        return fare.receipt(ride.getCaptain().getVehicle(),km,mins,1.0,0,night,coupon,ride.getCustomer().getTotalOutstandingFees());
    }
}

