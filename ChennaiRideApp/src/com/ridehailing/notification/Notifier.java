package com.ridehailing.notification;
public interface Notifier {void notify(String recipient,String message);default boolean handles(String event){return true;}}
