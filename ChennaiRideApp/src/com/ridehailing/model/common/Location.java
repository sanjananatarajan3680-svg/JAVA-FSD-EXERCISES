package com.ridehailing.model.common;
import java.util.Objects;
public final class Location {
 private final String name; private final double latitude,longitude;
 public Location(String name,double latitude,double longitude){if(name==null||name.isBlank()||latitude < -90||latitude>90||longitude < -180||longitude>180)throw new IllegalArgumentException("Invalid location");this.name=name;this.latitude=latitude;this.longitude=longitude;}
 public String getName(){return name;} public double getLatitude(){return latitude;} public double getLongitude(){return longitude;}
 public double distanceTo(Location o){double a=Math.toRadians(o.latitude-latitude),b=Math.toRadians(o.longitude-longitude);double x=Math.sin(a/2)*Math.sin(a/2)+Math.cos(Math.toRadians(latitude))*Math.cos(Math.toRadians(o.latitude))*Math.sin(b/2)*Math.sin(b/2);return 6371*2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x));}
 public boolean isWithinKm(Location o,double km){return distanceTo(o)<=km;} public boolean isWithinMeters(Location o,double m){return distanceTo(o)*1000<=m;}
 public Location pointTowards(Location d,double f,String n){if(f<0||f>1)throw new IllegalArgumentException("fraction must be 0..1");return new Location(n,latitude+(d.latitude-latitude)*f,longitude+(d.longitude-longitude)*f);}
 public boolean equals(Object o){return o instanceof Location l&&Double.compare(latitude,l.latitude)==0&&Double.compare(longitude,l.longitude)==0;}
 public int hashCode(){return Objects.hash(latitude,longitude);} public String toString(){return name+" ("+latitude+","+longitude+")";}
}
