package com.ridehailing.service;
import com.ridehailing.model.user.*;import com.ridehailing.model.common.Location;import com.ridehailing.model.vehicle.VehicleType;import java.util.*;
public class MatchingService {
 public Optional<Captain> nearest(List<Captain> captains,VehicleType type,Location pickup,double km,boolean cash){return captains.stream().filter(c->c.getStatus().canReceiveOffers()).filter(c->c.getVehicle().getType()==type).filter(c->c.getLocation().distanceTo(pickup)<=7.5).filter(c->km<=c.getMaxPreferredTripKm()).filter(c->!cash||!c.blockedForCash()).min(Comparator.<Captain>comparingDouble(c->c.getLocation().distanceTo(pickup)).thenComparing(Captain::getId));}
 public String ineligibilityReason(Captain c,VehicleType t,Location p,double km,boolean cash){if(!c.getStatus().canReceiveOffers())return "offline or busy";if(c.getVehicle().getType()!=t)return "wrong vehicle";if(c.getLocation().distanceTo(p)>7.5)return "too far";if(km>c.getMaxPreferredTripKm())return "trip exceeds captain preference";if(cash&&c.blockedForCash())return "blocked for cash rides";return null;}
}
