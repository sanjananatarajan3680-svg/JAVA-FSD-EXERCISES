package com.ridehailing.model.common;
import java.math.*;
import java.text.NumberFormat;
import java.util.Locale;
public final class Money implements Comparable<Money> {
 private final BigDecimal amount;
 public static final Money ZERO=new Money(BigDecimal.ZERO);
 private Money(BigDecimal v){ if(v==null||v.signum()<0) throw new IllegalArgumentException("Money cannot be negative or null"); amount=v.setScale(2,RoundingMode.HALF_UP); }
 public static Money of(long v){return new Money(BigDecimal.valueOf(v));}
 public static Money of(String v){return new Money(new BigDecimal(v));}
 public static Money of(BigDecimal v){return new Money(v);}
 public Money plus(Money o){return new Money(amount.add(o.amount));}
 public Money minus(Money o){return new Money(amount.subtract(o.amount));}
 public Money times(double n){if(n<0)throw new IllegalArgumentException("Negative multiplier");return new Money(amount.multiply(BigDecimal.valueOf(n)));}
 public Money percent(int p){return new Money(amount.multiply(BigDecimal.valueOf(p)).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP));}
 public boolean isGreaterThan(Money o){return compareTo(o)>0;}
 public boolean isLessThan(Money o){return compareTo(o)<0;}
 public boolean isZero(){return amount.signum()==0;}
 public static Money max(Money a,Money b){return a.compareTo(b)>=0?a:b;}
 public static Money min(Money a,Money b){return a.compareTo(b)<=0?a:b;}
 public BigDecimal decimal(){return amount;}
 public int compareTo(Money o){return amount.compareTo(o.amount);}
 public boolean equals(Object o){return o instanceof Money m && amount.compareTo(m.amount)==0;}
 public int hashCode(){return amount.stripTrailingZeros().hashCode();}
 public String toString(){return "₹"+NumberFormat.getNumberInstance(new Locale("en","IN")).format(amount);}
}
