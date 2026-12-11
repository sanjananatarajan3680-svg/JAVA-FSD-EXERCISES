package com.ridehailing.service;
import com.ridehailing.exception.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.common.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.time.SimulatedClock;
import java.time.*;
import java.util.*;
public class RideService {
    private final ServiceArea area=new ServiceArea();
    private final FareService fares=new FareService();
    private final MatchingService matching=new MatchingService();
    private final List<Captain> captains;
    private final SimulatedClock clock;
    public RideService(List<Captain> c){this(c,new SimulatedClock(LocalDateTime.now()));}
    public RideService(List<Captain> c,SimulatedClock clock){if(c==null||clock==null)throw new IllegalArgumentException("Captains and clock required");captains=c;this.clock=clock;}
    public Ride bookRide(Customer customer,Location pickup,Location drop,VehicleType type,int passengers,String otp)throws RideHailingException {
        return bookRide(customer,pickup,drop,type,passengers,otp,false);
    }
    public Ride bookRide(Customer customer,Location pickup,Location drop,VehicleType type,int passengers,String otp,boolean cash)throws RideHailingException {
        if(customer==null||type==null)throw new IllegalArgumentException("Customer and vehicle type required");
        if(customer.hasPendingPayment())throw new IllegalStateException("Complete pending payment before booking another ride");
        area.validate(pickup,drop);double km=pickup.distanceTo(drop);
        if(km<.5||km>60||!type.canCarry(passengers))throw new IllegalArgumentException("Invalid distance or passenger count");
        if(customer.getLocation().distanceTo(pickup)>1)throw new IllegalArgumentException("Pickup is more than 1 km from customer");
        Captain c=matching.nearest(captains,type,pickup,km,cash).orElseThrow(()->new NoCaptainAvailableException("No captain available"));
        Vehicle v=c.getVehicle();long mins=v.travelMinutes(km,false,false);
        Money estimate=fares.estimate(v,km,mins);Ride ride=new Ride(customer,c,pickup,drop,estimate,otp);
        c.acceptRide();ride.assignCaptain(c,clock.now());return ride;
    }
    public void startRide(Ride ride,String enteredOtp) {
        if(ride==null)throw new IllegalArgumentException("Ride required");
        try { ride.start(enteredOtp); }
        catch(IllegalArgumentException e) {
            if(ride.getStatus()==RideStatus.CANCELLED && ride.getCaptain().getStatus()==CaptainStatus.ON_RIDE)
                ride.getCaptain().releaseRide();
            throw e;
        }
    }
    public void cancelByCustomer(Ride ride,Customer customer) {
        validateOwner(ride,customer);
        RideStatus status=ride.getStatus();Money fee=Money.ZERO;
        if(status==RideStatus.REQUESTED) { }
        else if(status==RideStatus.CAPTAIN_ASSIGNED) {
            if(clock.now().isAfter(ride.getAssignedAt().plusMinutes(2)))
                fee=Money.of(ride.getCaptain().getVehicle().getType().lateCancelFee());
        } else if(status==RideStatus.CAPTAIN_ARRIVED) {
            fee=Money.of(ride.getCaptain().getVehicle().getType().lateCancelFee());
        } else throw new IllegalStateException("Ride cannot be cancelled now");
        if(!fee.isZero())customer.addOutstandingFee(new OutstandingFee(fee,ride.getCaptain()));
        ride.cancel();if(ride.getCaptain().getStatus()==CaptainStatus.ON_RIDE)ride.getCaptain().releaseRide();
    }
    public void markNoShow(Ride ride,Customer customer) {
        validateOwner(ride,customer);
        if(ride.getStatus()!=RideStatus.CAPTAIN_ARRIVED)throw new IllegalStateException("Captain must have arrived first");
        if(clock.now().isBefore(ride.getArrivedAt().plusMinutes(5)))throw new IllegalStateException("Five-minute waiting period has not elapsed");
        Money fee=Money.of(ride.getCaptain().getVehicle().getType().noShowFee());
        customer.addOutstandingFee(new OutstandingFee(fee,ride.getCaptain()));
        ride.systemCancel("CUSTOMER_NO_SHOW");ride.getCaptain().releaseRide();
    }
    public void cancelByCaptain(Ride ride,Captain captain)throws RideHailingException {
        if(ride==null||captain==null||ride.getCaptain()!=captain||ride.getStatus()!=RideStatus.CAPTAIN_ASSIGNED)
            throw new IllegalStateException("Captain cannot cancel this ride now");
        captain.recordRejectedOffer();captain.releaseRide();ride.resetForReassignment();
        double km=ride.getPickup().distanceTo(ride.getDrop());
        Captain next=captains.stream().filter(c->c!=captain)
          .filter(c->matching.ineligibilityReason(c,c.getVehicle().getType(),ride.getPickup(),km,false)==null)
          .filter(c->c.getVehicle().getType()==captain.getVehicle().getType())
          .min(Comparator.comparingDouble(c->c.getLocation().distanceTo(ride.getPickup())))
          .orElseThrow(()->new NoCaptainAvailableException("No replacement captain available"));
        next.acceptRide();ride.reassignCaptain(next,clock.now());
    }
    private void validateOwner(Ride ride,Customer customer) {
        if(ride==null||customer==null)throw new IllegalArgumentException("Ride and customer are required");
        if(ride.getCustomer()!=customer)throw new IllegalArgumentException("This ride does not belong to this customer");
    }
    public LocalDateTime currentTime(){return clock.now();}
    public void advanceMinutes(long minutes){clock.advanceMinutes(minutes);}
}
