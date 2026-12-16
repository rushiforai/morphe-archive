import dev.vtsal.blinkit.extension.SpendingLedger;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
public final class SpendingLedgerTest{
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args){
        SpendingLedger l=new SpendingLedger();
        var a=SpendingLedger.parse("123","2025-11-12","₹1,234.50","Delivered");
        var b=SpendingLedger.parse("456","13 Nov 2025","INR 50","Order delivered");
        check(a!=null&&b!=null);
        l.merge(Arrays.asList(a,b,a));
        var t=SpendingLedger.totals(l.delivered(),LocalDate.of(2025,11,1),LocalDate.of(2025,12,1));
        check(t.count==2&&t.amount.compareTo(new BigDecimal("1284.50"))==0);
        l.merge(Arrays.asList(SpendingLedger.parse("123",null,null,"Cancelled")));
        check(l.delivered().size()==1);
        check(SpendingLedger.parse("8","13 Nov 2025","₹50","Placed")==null);
        check(SpendingLedger.parse("8","13 Nov","₹50","Delivered")==null);
        check(SpendingLedger.parse("8","2025-02-30","₹50","Delivered")==null);
        check(SpendingLedger.parse("8","2025-02-28","5000","Delivered")==null);
        check(SpendingLedger.amount("₹50 saved")==null);
        check(SpendingLedger.amount("₹1,23,456.78").compareTo(new BigDecimal("123456.78"))==0);
        check(SpendingLedger.amount("₹0")!=null);
        check(SpendingLedger.amount("₹-1")==null);
        check(SpendingLedger.amount("₹1,2,3")==null);
        check(SpendingLedger.date("2025-11-12T20:00:00Z").equals(LocalDate.of(2025,11,13)));
        check(SpendingLedger.totals(l.delivered(),LocalDate.of(2025,12,1),null).value().equals("—"));
        check(SpendingLedger.identity("0")==null);
        l.clear();check(l.delivered().isEmpty());
        var u=SpendingLedger.yearless("7",java.time.MonthDay.of(11,10),"₹341");
        var v=SpendingLedger.yearless("8",java.time.MonthDay.of(12,31),"₹100");
        l.merge(Arrays.asList(u,v,u));
        check(l.delivered().size()==2&&SpendingLedger.missingYears(l.delivered())==2);
        check(SpendingLedger.totals(l.delivered(),null,null).amount.compareTo(new BigDecimal("441"))==0);
        check(SpendingLedger.totals(l.delivered(),LocalDate.of(2026,11,1),LocalDate.of(2026,12,1)).count==0);
        var estimates=SpendingLedger.estimateDates(l.delivered(),LocalDate.of(2026,12,10));
        check(estimates.get(0).date.equals(LocalDate.of(2026,11,10)));
        check(estimates.get(1).date.equals(LocalDate.of(2025,12,31)));
        check(SpendingLedger.totals(estimates,LocalDate.of(2026,11,1),LocalDate.of(2026,12,1)).amount.compareTo(new BigDecimal("341"))==0);
        check(u.date==null&&u.dateKey().equals("--11-10"));
        check(SpendingLedger.fromCache("7",u.dateKey(),"₹341").date==null);
        check(SpendingLedger.fromCache("7","--02-30","₹341")==null);
        check(SpendingLedger.estimateDates(Arrays.asList(SpendingLedger.yearless("9",java.time.MonthDay.of(2,29),"₹50")),LocalDate.of(2026,12,10)).get(0).date.equals(LocalDate.of(2024,2,29)));
        l.merge(Arrays.asList(SpendingLedger.parse("7",null,null,"Cancelled")));
        check(SpendingLedger.totals(l.delivered(),null,null).amount.compareTo(new BigDecimal("100"))==0);
        // Native sequence across multiple pages and multiple New Years.
        var sequence=new SpendingLedger();
        sequence.merge(Arrays.asList(
            SpendingLedger.yearless("a",java.time.MonthDay.of(12,8),"₹100"),
            SpendingLedger.yearless("b",java.time.MonthDay.of(11,14),"₹167"),
            SpendingLedger.yearless("c",java.time.MonthDay.of(1,6),"₹200")));
        sequence.merge(Arrays.asList(
            SpendingLedger.yearless("c",java.time.MonthDay.of(1,6),"₹200"),
            SpendingLedger.yearless("d",java.time.MonthDay.of(12,30),"₹300"),
            SpendingLedger.yearless("e",java.time.MonthDay.of(12,30),"₹50"),
            SpendingLedger.yearless("f",java.time.MonthDay.of(1,1),"₹70")));
        sequence.merge(Arrays.asList(SpendingLedger.yearless("g",java.time.MonthDay.of(12,25),"₹400")));
        var history=SpendingLedger.estimateDates(sequence.delivered(),LocalDate.of(2026,12,10));
        check(history.size()==7);
        check(history.get(0).date.equals(LocalDate.of(2026,12,8)));
        check(history.get(2).date.equals(LocalDate.of(2026,1,6)));
        check(history.get(3).date.equals(LocalDate.of(2025,12,30)));
        check(history.get(4).date.equals(history.get(3).date));
        check(history.get(5).date.equals(LocalDate.of(2025,1,1)));
        check(history.get(6).date.equals(LocalDate.of(2024,12,25)));
        check(SpendingLedger.totals(history,LocalDate.of(2025,1,1),LocalDate.of(2026,1,1)).amount.compareTo(new BigDecimal("420"))==0);
        check(SpendingLedger.totals(history,null,null).amount.compareTo(SpendingLedger.totals(sequence.delivered(),null,null).amount)==0);
        check(SpendingLedger.missingYears(sequence.delivered())==7);
        // Cache round-trip retains insertion order and original partial dates.
        var restored=new SpendingLedger();
        for(var row:sequence.delivered())restored.merge(Arrays.asList(SpendingLedger.fromCache(row.id,row.dateKey(),"INR "+row.amount.toPlainString())));
        var projected=SpendingLedger.estimateDates(restored.delivered(),LocalDate.of(2026,12,10));
        for(int i=0;i<history.size();i++)check(history.get(i).date.equals(projected.get(i).date));
        // Explicit anchors constrain following rows; contradictory ones do not get rewritten.
        var exact=SpendingLedger.parse("x","2025-01-10","₹20","Delivered");
        var after=SpendingLedger.yearless("y",java.time.MonthDay.of(12,31),"₹30");
        var anchored=SpendingLedger.estimateDates(Arrays.asList(exact,after),LocalDate.of(2026,12,10));
        check(anchored.get(0).date.equals(exact.date)&&anchored.get(1).date.equals(LocalDate.of(2024,12,31)));
        var conflict=SpendingLedger.estimateDates(Arrays.asList(exact,after,SpendingLedger.parse("z","2025-02-01","₹40","Delivered")),LocalDate.of(2026,12,10));
        check(conflict.get(1).date==null&&conflict.get(2).date.equals(LocalDate.of(2025,2,1)));
        var cache=sequence.delivered();
        var prefix=new SpendingLedger();
        prefix.merge(Arrays.asList(exact,cache.get(0),cache.get(1)));
        check(prefix.refreshedPrefix(cache,100)==null);
        prefix.merge(Arrays.asList(cache.get(2)));
        var joined=prefix.refreshedPrefix(cache,100);
        check(joined.size()==cache.size()+1&&joined.get(0)==exact&&joined.subList(1,joined.size()).equals(cache));
        check(prefix.refreshedPrefix(cache,cache.size())==null);
        prefix.merge(Arrays.asList(cache.get(4)));
        check(prefix.refreshedPrefix(cache,100)==null);
        prefix.clear();prefix.merge(cache.subList(0,3));
        prefix.merge(Arrays.asList(SpendingLedger.parse(cache.get(0).id,null,null,"Refunded")));
        check(prefix.refreshedPrefix(cache,100)==null);
        System.out.println("Spending ledger, multi-year rollover, same-day orders, cache and anchor tests passed");
    }
}
