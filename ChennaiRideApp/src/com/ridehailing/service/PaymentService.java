package com.ridehailing.service;
import com.ridehailing.model.payment.*;import com.ridehailing.model.common.Money;
public class PaymentService {public boolean collect(Payable p,Money amount){return p.pay(amount);}}
