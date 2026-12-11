package com.ridehailing.model.common;
public final class ServiceArea {
 public boolean contains(Location p){return p.getLatitude()>=12.80&&p.getLatitude()<=13.20&&p.getLongitude()>=80.00&&p.getLongitude()<=80.32;}
 public void validate(Location a,Location b){if(!contains(a)||!contains(b))throw new IllegalArgumentException("Pickup and drop must be inside Chennai Metro service area");}
}
