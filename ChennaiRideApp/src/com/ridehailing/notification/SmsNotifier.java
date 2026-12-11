package com.ridehailing.notification;
import java.util.Set;
public final class SmsNotifier implements Notifier {private static final Set<String> IMPORTANT=Set.of("CAPTAIN_ASSIGNED","RIDE_COMPLETED","PAYMENT_SUCCESS","PAYMENT_FAILED","RIDE_CANCELLED");public boolean handles(String e){return IMPORTANT.contains(e);}public void notify(String r,String m){System.out.println("[SMS to "+r+"] "+m);}}
