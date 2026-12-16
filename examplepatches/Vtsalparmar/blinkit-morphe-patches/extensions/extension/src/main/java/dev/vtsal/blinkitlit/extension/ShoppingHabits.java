package dev.vtsal.blinkitlit.extension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Statistics of distinct delivered orders in a half-open date interval.
 * Frequency measures the mean gap between distinct shopping dates, not
 * order count divided by calendar length. */
public final class ShoppingHabits {
    public final BigDecimal highest,lowest,meanGap;
    public final long longestGap;
    public final int shoppingDays;
    private ShoppingHabits(BigDecimal highest,BigDecimal lowest,int shoppingDays,BigDecimal meanGap,long longestGap){
        this.highest=highest;this.lowest=lowest;this.shoppingDays=shoppingDays;this.meanGap=meanGap;this.longestGap=longestGap;
    }
    public static ShoppingHabits of(Collection<SpendingLedger.Row> rows,LocalDate from,LocalDate until){
        BigDecimal highest=null,lowest=null;
        TreeSet<LocalDate> days=new TreeSet<>();
        for(SpendingLedger.Row r:rows){
            if(r==null||r.date==null||r.amount==null||r.date.isBefore(from)||!r.date.isBefore(until))continue;
            highest=highest==null?r.amount:highest.max(r.amount);
            lowest=lowest==null?r.amount:lowest.min(r.amount);
            days.add(r.date);
        }
        BigDecimal gap=days.size()<2?null:BigDecimal.valueOf(ChronoUnit.DAYS.between(days.first(),days.last()))
            .divide(BigDecimal.valueOf(days.size()-1),1,RoundingMode.HALF_UP).stripTrailingZeros();
        long longest=-1;LocalDate previous=null;
        for(LocalDate day:days){if(previous!=null)longest=Math.max(longest,ChronoUnit.DAYS.between(previous,day));previous=day;}
        return new ShoppingHabits(highest,lowest,days.size(),gap,longest);
    }
    public String highestLabel(boolean knownEmpty){return highest==null?(knownEmpty?"No orders":"N/A"):SpendingLedger.money(highest);}
    public String lowestLabel(boolean knownEmpty){return lowest==null?(knownEmpty?"No orders":"N/A"):SpendingLedger.money(lowest);}
    public String daysLabel(boolean knownEmpty){return shoppingDays==0&&!knownEmpty?"N/A":shoppingDays+(shoppingDays==1?" day":" days");}
    public String longestLabel(boolean knownEmpty){
        if(longestGap>=0)return longestGap+(longestGap==1?" day":" days");
        return shoppingDays==1?"One shopping day":knownEmpty?"No orders":"N/A";
    }
    public String frequencyLabel(boolean knownEmpty){
        if(meanGap!=null)return "Every "+meanGap.toPlainString()+(meanGap.compareTo(BigDecimal.ONE)==0?" day":" days");
        if(shoppingDays==1)return "One shopping day";
        return knownEmpty?"No orders":"N/A";
    }
}
