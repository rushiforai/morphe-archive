package dev.vtsal.blinkitlit.extension;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;

/** Pure calendar model over the same projected dates as the dashboard.
 * No order ID, price, or date is invented. A blank day is not a zero
 * unless within the observed history window of a completed scan. */
public final class SpendingCalendar {
    private final Map<LocalDate,List<SpendingLedger.Row>> byDay=new HashMap<>();
    public final LocalDate oldest,asOf;
    private final boolean complete;
    public SpendingCalendar(Collection<SpendingLedger.Row> rows,LocalDate asOf,boolean complete){
        this.asOf=asOf;this.complete=complete&&SpendingLedger.missingYears(rows)==0;
        LocalDate first=null;
        for(SpendingLedger.Row r:rows)if(r.date!=null&&r.amount!=null){
            byDay.computeIfAbsent(r.date,k->new ArrayList<>()).add(r);
            if(first==null||r.date.isBefore(first))first=r.date;
        }
        oldest=first;
    }
    public YearMonth firstMonth(YearMonth current){return oldest==null?current:YearMonth.from(oldest);}
    public static int offset(YearMonth month){return month.atDay(1).getDayOfWeek().getValue()-1;}
    public static int weeks(YearMonth month){return (offset(month)+month.lengthOfMonth()+6)/7;}
    public List<SpendingLedger.Row> orders(LocalDate day){
        List<SpendingLedger.Row> rows=byDay.get(day);
        return rows==null?Collections.emptyList():Collections.unmodifiableList(rows);
    }
    public BigDecimal amount(LocalDate day){
        List<SpendingLedger.Row> rows=orders(day);
        if(rows.isEmpty())return knownEmpty(day)?BigDecimal.ZERO:null;
        BigDecimal total=BigDecimal.ZERO;
        for(SpendingLedger.Row r:rows)total=total.add(r.amount);
        return total;
    }
    /** Only dates with actual delivered orders get an amount in the grid. */
    public String cellLabel(LocalDate day){return orders(day).isEmpty()?"":SpendingLedger.money(amount(day));}
    public boolean knownEmpty(LocalDate day){return complete&&oldest!=null&&!day.isBefore(oldest)&&!day.isAfter(asOf)&&orders(day).isEmpty();}
}
