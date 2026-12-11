package com.ridehailing.service;
import com.ridehailing.model.user.*;import com.ridehailing.model.vehicle.*;import com.ridehailing.model.common.*;import com.ridehailing.model.ride.*;import java.util.*;
public class RideService {
 private final ServiceArea area=new ServiceArea();private final FareService fares=new FareService();private final MatchingService matching=new MatchingService();private final List<Captain> captains;
 public RideService(List<Captain> c){captains=c;}
 public Ride bookRide(Customer customer,Location pickup,Location drop,VehicleType type,int passengers,String otp)throws Exception{
  area.validate(pickup,drop);double km=pickup.distanceTo(drop);if(km<.5||km>60||!type.canCarry(passengers))throw new IllegalArgumentException("Invalid distance or passenger count");
  if(customer.getLocation().distanceTo(pickup)>1)throw new IllegalArgumentException("Pickup is more than 1 km from customer");
  Captain c=matching.nearest(captains,type,pickup,km,false).orElseThrow(()->new Exception("No captain available"));
  Vehicle v=c.getVehicle();long mins=v.travelMinutes(km,false,false);Money estimate=fares.estimate(v,km,mins);Ride ride=new Ride(customer,c,pickup,drop,estimate,otp);c.acceptRide();ride.assignCaptain(c);return ride;
 }
}
