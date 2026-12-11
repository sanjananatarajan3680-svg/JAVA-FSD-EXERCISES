package com.ridehailing.model.vehicle;
public abstract class Cab extends Vehicle {
 protected Cab(String r,String m){super(r,m);} public double peakSpeedKmph(){return 32;} public boolean hasAirConditioning(){return true;} public abstract int luggageCapacity();
}
