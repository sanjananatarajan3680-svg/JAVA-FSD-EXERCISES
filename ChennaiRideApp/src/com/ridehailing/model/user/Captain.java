package com.ridehailing.model.user;
import com.ridehailing.model.common.*;
import com.ridehailing.model.vehicle.Vehicle;
public final class Captain extends User {
    private static int next = 2001;
    private final Vehicle vehicle;
    private CaptainStatus status = CaptainStatus.KYC_PENDING;
    private final double maxPreferredTripKm;
    private Money dues = Money.ZERO;
    private Money earnings = Money.ZERO;
    private int offersReceived, offersAccepted, completedRides, rejectedOffers;
    public Captain(String n,String p,Vehicle v,Location l) { this(n,p,v,l,60); }
    public Captain(String n,String p,Vehicle v,Location l,double max) {
        super("CAP-" + (next++),n,p,l);
        if (v == null || max <= 0) throw new IllegalArgumentException("Vehicle and valid trip limit required");
        vehicle=v; maxPreferredTripKm=max;
    }
    public String getRole(){return "CAPTAIN";}
    public Vehicle getVehicle(){return vehicle;}
    public CaptainStatus getStatus(){return status;}
    public double getMaxPreferredTripKm(){return maxPreferredTripKm;}
    public Money getDues(){return dues;}
    public Money getEarnings(){return earnings;}
    public int getCompletedRides(){return completedRides;}
    public int getRejectedOffers(){return rejectedOffers;}
    public void verifyKyc(){if(status!=CaptainStatus.KYC_PENDING)throw new IllegalStateException("KYC already processed");status=CaptainStatus.OFFLINE;}
    public void goOnline(Location l){if(status!=CaptainStatus.OFFLINE)throw new IllegalStateException("Captain is not KYC verified/offline");moveTo(l);status=CaptainStatus.AVAILABLE;}
    public void goOffline(){if(status==CaptainStatus.ON_RIDE)throw new IllegalStateException("Captain is busy");status=CaptainStatus.OFFLINE;}
    public void acceptRide(){if(status!=CaptainStatus.AVAILABLE)throw new IllegalStateException("Captain unavailable");offersReceived++;offersAccepted++;status=CaptainStatus.ON_RIDE;}
    public void recordRejectedOffer(){offersReceived++;rejectedOffers++;}
    public void releaseRide(){if(status!=CaptainStatus.ON_RIDE)throw new IllegalStateException("Captain is not on a ride");status=CaptainStatus.AVAILABLE;}
    public void finishRide(Location l){if(status!=CaptainStatus.ON_RIDE)throw new IllegalStateException("Captain not on ride");moveTo(l);status=CaptainStatus.AVAILABLE;completedRides++;}
    public void creditEarnings(Money m){earnings=earnings.plus(m);}
    public void addDues(Money m){dues=dues.plus(m);}
    public void settleDues(){dues=Money.ZERO;}
    public boolean blockedForCash(){return dues.isGreaterThan(Money.of(500));}
    public double acceptanceRate(){return offersReceived==0?0:offersAccepted*100.0/offersReceived;}
}
