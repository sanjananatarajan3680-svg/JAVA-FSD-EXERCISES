package com.ridehailing.model.vehicle;
import com.ridehailing.model.common.Money;
public abstract class Vehicle {
 private final String registrationNumber,model,colour;
 protected Vehicle(String r,String m){this(r,m,"White");}
 protected Vehicle(String r,String m,String c){if(r==null||!r.matches("TN-\\d{2}-[A-Z]{1,2}-\\d{4}"))throw new IllegalArgumentException("Invalid Tamil Nadu registration number: "+r);if(m==null||m.isBlank())throw new IllegalArgumentException("Model required");registrationNumber=r;model=m;colour=c;}
 public abstract VehicleType getType(); public abstract Money baseFare(); public abstract Money perKmRate(); public abstract Money perMinuteRate(); public abstract Money minimumFare(); public abstract int seatCapacity(); public abstract double averageSpeedKmph(); public abstract double peakSpeedKmph();
 public final Money calculateBaseFare(double km,long min){if(km<0||min<0)throw new IllegalArgumentException("Distance/time cannot be negative");Money f=baseFare().plus(perKmRate().times(km)).plus(perMinuteRate().times(min));return Money.max(f,minimumFare());}
 public long travelMinutes(double km,boolean peak,boolean congested){double speed=peak?peakSpeedKmph()*(congested?.6:1):averageSpeedKmph();return Math.max(1,(long)Math.ceil(km/speed*60));}
 public String getRegistrationNumber(){return registrationNumber;} public String toString(){return getType().label()+" ["+registrationNumber+", "+model+", "+colour+"]";}
 public boolean equals(Object o){return o instanceof Vehicle v&&registrationNumber.equals(v.registrationNumber);} public int hashCode(){return registrationNumber.hashCode();}
}
