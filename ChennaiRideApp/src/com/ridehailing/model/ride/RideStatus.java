package com.ridehailing.model.ride;
public enum RideStatus { REQUESTED,CAPTAIN_ASSIGNED,CAPTAIN_ARRIVED,IN_PROGRESS,PAYMENT_PENDING,COMPLETED,CANCELLED;
 public boolean active(){return this==REQUESTED||this==CAPTAIN_ASSIGNED||this==CAPTAIN_ARRIVED||this==IN_PROGRESS;}
 public boolean canBeCancelled(){return this==REQUESTED||this==CAPTAIN_ASSIGNED||this==CAPTAIN_ARRIVED;}
}
