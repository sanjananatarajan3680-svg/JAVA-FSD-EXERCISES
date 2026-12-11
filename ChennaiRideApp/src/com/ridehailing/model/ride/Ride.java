package com.ridehailing.model.ride;
import com.ridehailing.model.user.*;
import com.ridehailing.model.common.*;
import java.time.*;
import java.util.*;
public final class Ride {
    private static int next=5001;
    private final String id="RIDE-"+(next++);
    private final Customer customer;
    private Captain captain;
    private final Location pickup;
    private Location drop;
    private final Money estimate;
    private final String otp;
    private RideStatus status=RideStatus.REQUESTED;
    private final List<String> timeline=new ArrayList<>();
    private int wrongOtp;
    private LocalDateTime assignedAt, arrivedAt;
    public Ride(Customer c,Captain cap,Location p,Location d,Money e,String otp) {
        if(c==null||cap==null||p==null||d==null||e==null||otp==null) throw new IllegalArgumentException("Ride fields required");
        customer=c;captain=cap;pickup=p;drop=d;estimate=e;this.otp=otp;timeline.add("REQUESTED");
    }
    public String getId(){return id;} public RideStatus getStatus(){return status;}
    public Customer getCustomer(){return customer;} public Captain getCaptain(){return captain;}
    public Location getPickup(){return pickup;} public Location getDrop(){return drop;}
    public Money getEstimate(){return estimate;} public LocalDateTime getAssignedAt(){return assignedAt;}
    public LocalDateTime getArrivedAt(){return arrivedAt;} public int getWrongOtpAttempts(){return wrongOtp;}
    private void move(RideStatus s,String note){status=s;timeline.add(s+" - "+note);}
    public void assignCaptain(Captain c){assignCaptain(c,LocalDateTime.now());}
    public void assignCaptain(Captain c,LocalDateTime time) {
        if(status!=RideStatus.REQUESTED || c==null) throw new IllegalStateException("Cannot assign captain");
        captain=c;assignedAt=time;move(RideStatus.CAPTAIN_ASSIGNED,c.getId());
    }
    public void resetForReassignment() {
        if(status!=RideStatus.CAPTAIN_ASSIGNED) throw new IllegalStateException("Only assigned rides can be reset");
        status=RideStatus.REQUESTED; timeline.add("REQUESTED - captain cancelled; rematching");
    }
    public void reassignCaptain(Captain c,LocalDateTime time) {
        if(status!=RideStatus.REQUESTED || c==null) throw new IllegalStateException("Ride is not awaiting reassignment");
        assignCaptain(c,time);
    }
    public void markArrived(){markArrived(LocalDateTime.now());}
    public void markArrived(LocalDateTime time) {
        if(status!=RideStatus.CAPTAIN_ASSIGNED)throw new IllegalStateException("Captain not assigned");
        arrivedAt=time;move(RideStatus.CAPTAIN_ARRIVED,"at pickup");
    }
    public String revealOtpTo(Customer c){if(c!=customer)throw new IllegalArgumentException("Only this ride's customer can view OTP");return otp;}
    public void start(String enteredOtp) {
        if(status!=RideStatus.CAPTAIN_ARRIVED)throw new IllegalStateException("Captain has not arrived");
        if(!otp.equals(enteredOtp)){wrongOtp++;if(wrongOtp>=3)move(RideStatus.CANCELLED,"OTP_FAILED");throw new IllegalArgumentException("Wrong OTP; attempts left: "+Math.max(0,3-wrongOtp));}
        move(RideStatus.IN_PROGRESS,"OTP verified");
    }
    public void changeDestination(Location destination) {
        if(status!=RideStatus.IN_PROGRESS)throw new IllegalStateException("Destination can change only during trip");
        if(destination==null)throw new IllegalArgumentException("Destination required");
        new ServiceArea().validate(pickup,destination);
        drop=destination;timeline.add("DESTINATION_CHANGED - "+destination.getName());
    }
    public void completeEarly(Location actualDrop) {
        if(status!=RideStatus.IN_PROGRESS)throw new IllegalStateException("Early completion requires an active trip");
        if(actualDrop==null)throw new IllegalArgumentException("Actual drop is required");
        new ServiceArea().validate(pickup,actualDrop);
        drop=actualDrop;timeline.add("EARLY_COMPLETION - "+actualDrop.getName());
        complete();
    }
    public void complete(){if(status!=RideStatus.IN_PROGRESS&&status!=RideStatus.PAYMENT_PENDING)throw new IllegalStateException("Ride cannot complete");move(RideStatus.COMPLETED,"trip completed");customer.addRide(id);}
    public void paymentPending(){if(status!=RideStatus.IN_PROGRESS&&status!=RideStatus.PAYMENT_PENDING)throw new IllegalStateException("Invalid ride status");move(RideStatus.PAYMENT_PENDING,"payment pending");}
    public void cancel(){if(!status.canBeCancelled())throw new IllegalStateException("Ride cannot be cancelled");move(RideStatus.CANCELLED,"cancelled");}
    public void systemCancel(String reason){if(status!=RideStatus.CANCELLED)move(RideStatus.CANCELLED,reason);}
    public List<String> getTimeline(){return Collections.unmodifiableList(timeline);}
    public String timelineAsText(){return String.join(System.lineSeparator(),timeline);}
    public boolean equals(Object o){return o instanceof Ride r&&id.equals(r.id);}
    public int hashCode(){return id.hashCode();}
}
