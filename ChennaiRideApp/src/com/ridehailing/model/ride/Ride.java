package com.ridehailing.model.ride;
import com.ridehailing.model.user.*; import com.ridehailing.model.common.*; import java.time.*; import java.util.*;
public final class Ride {
 private static int next=5001; private final String id="RIDE-"+(next++); private final Customer customer; private final Captain captain; private final Location pickup,drop; private final Money estimate; private final String otp; private RideStatus status=RideStatus.REQUESTED; private final List<String> timeline=new ArrayList<>(); private int wrongOtp;
 public Ride(Customer c,Captain cap,Location p,Location d,Money e,String otp){customer=c;captain=cap;pickup=p;drop=d;estimate=e;this.otp=otp;timeline.add("REQUESTED");}
 public String getId(){return id;} public RideStatus getStatus(){return status;} public Customer getCustomer(){return customer;} public Captain getCaptain(){return captain;} public Location getPickup(){return pickup;} public Location getDrop(){return drop;} public Money getEstimate(){return estimate;}
 private void move(RideStatus s,String note){status=s;timeline.add(s+" - "+note);}
 public void assignCaptain(Captain c){if(status!=RideStatus.REQUESTED||c.getVehicle().getType()==null)throw new IllegalStateException("Cannot assign captain");move(RideStatus.CAPTAIN_ASSIGNED,c.getId());}
 public void markArrived(){if(status!=RideStatus.CAPTAIN_ASSIGNED)throw new IllegalStateException("Captain not assigned");move(RideStatus.CAPTAIN_ARRIVED,"at pickup");}
 public String revealOtpTo(Customer c){if(c!=customer)throw new IllegalArgumentException("Only this ride's customer can view OTP");return otp;}
 public void start(String enteredOtp){if(status!=RideStatus.CAPTAIN_ARRIVED)throw new IllegalStateException("Captain has not arrived");if(!otp.equals(enteredOtp)){wrongOtp++;if(wrongOtp>=3)move(RideStatus.CANCELLED,"OTP_FAILED");throw new IllegalArgumentException("Wrong OTP; attempts left: "+(3-wrongOtp));}move(RideStatus.IN_PROGRESS,"OTP verified");}
 public void complete(){if(status!=RideStatus.IN_PROGRESS&&status!=RideStatus.PAYMENT_PENDING)throw new IllegalStateException("Ride cannot complete");move(RideStatus.COMPLETED,"trip completed");customer.addRide(id);}
 public void paymentPending(){if(status!=RideStatus.IN_PROGRESS&&status!=RideStatus.PAYMENT_PENDING)throw new IllegalStateException("Invalid ride status");move(RideStatus.PAYMENT_PENDING,"payment pending");}
 public void cancel(){if(!status.canBeCancelled())throw new IllegalStateException("Ride cannot be cancelled");move(RideStatus.CANCELLED,"cancelled");}
 public List<String> getTimeline(){return Collections.unmodifiableList(timeline);}
 public String timelineAsText(){return String.join(System.lineSeparator(),timeline);}
 public boolean equals(Object o){return o instanceof Ride r&&id.equals(r.id);} public int hashCode(){return id.hashCode();}
}
