package com.ridehailing.model.user;
import com.ridehailing.model.common.Location;
public abstract class User {
 private final String id,name,phone; private Location location; private int ratingCount; private int ratingTotal;
 protected User(String id,String name,String phone,Location loc){if(name==null||name.isBlank()||phone==null||!phone.matches("\\+91 \\d{5} \\d{5}"))throw new IllegalArgumentException("Valid name and phone (+91 98401 23456) required");this.id=id;this.name=name;this.phone=phone;this.location=loc;}
 public abstract String getRole(); public String getId(){return id;} public String getName(){return name;} public Location getLocation(){return location;} protected final void moveTo(Location l){location=l;}
 public void receiveRating(int s){if(s<1||s>5)throw new IllegalArgumentException("Rating must be 1..5");ratingCount++;ratingTotal+=s;} public double getAverageRating(){return ratingCount==0?0:(double)ratingTotal/ratingCount;} public int getRatingCount(){return ratingCount;}
 public final boolean equals(Object o){return o instanceof User u&&id.equals(u.id);} public final int hashCode(){return id.hashCode();}
}
