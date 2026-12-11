import dev.vtsal.blinkit.extension.SpendingCalendar;
import dev.vtsal.blinkit.extension.SpendingLedger;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
public final class SpendingCalendarTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        LocalDate nov6=LocalDate.of(2025,11,6),nov14=nov6.plusDays(8),asOf=LocalDate.of(2025,12,10);
        var rows=Arrays.asList(SpendingLedger.parse("1",nov6.toString(),"₹162","Delivered"),SpendingLedger.parse("2",nov14.toString(),"₹167","Delivered"),SpendingLedger.parse("3",nov14.toString(),"₹50","Delivered"));
        var model=new SpendingCalendar(rows,asOf,true);
        ok(model.firstMonth(YearMonth.from(asOf)).equals(YearMonth.of(2025,11)));
        ok(model.orders(nov14).size()==2&&model.amount(nov14).compareTo(new BigDecimal("217"))==0);
        ok(model.amount(nov6).compareTo(new BigDecimal("162"))==0);
        ok(model.knownEmpty(nov6.plusDays(1))&&model.amount(nov6.plusDays(1)).signum()==0);
        ok(model.cellLabel(nov6).equals("₹162"));
        ok(model.cellLabel(nov14).equals("₹217"));
        ok(model.cellLabel(nov6.plusDays(1)).isEmpty());
        ok(model.cellLabel(nov6.minusDays(1)).isEmpty());
        ok(model.cellLabel(asOf.plusDays(1)).isEmpty());
        var free=new SpendingCalendar(Arrays.asList(SpendingLedger.parse("free",nov6.toString(),"₹0","Delivered")),asOf,true);
        ok(free.cellLabel(nov6).equals("₹0"));
        ok(model.amount(nov6.minusDays(1))==null);
        ok(model.amount(asOf.plusDays(1))==null);
        ok(new SpendingCalendar(rows,asOf,false).amount(nov6.plusDays(1))==null);
        ok(new SpendingCalendar(Collections.emptyList(),asOf,true).amount(asOf)==null);
        ok(SpendingCalendar.offset(YearMonth.of(2026,11))==6&&SpendingCalendar.weeks(YearMonth.of(2026,11))==6);
        ok(SpendingCalendar.offset(YearMonth.of(2021,2))==0&&SpendingCalendar.weeks(YearMonth.of(2021,2))==4);
        ok(SpendingCalendar.weeks(YearMonth.of(2024,2))==5);
        var partial=SpendingLedger.yearless("4",MonthDay.of(11,6),"₹99");
        var estimated=SpendingLedger.estimateDates(Arrays.asList(partial),asOf);
        ok(new SpendingCalendar(estimated,asOf,true).amount(nov6).compareTo(new BigDecimal("99"))==0);
        ok(new SpendingCalendar(Arrays.asList(partial),asOf,true).amount(nov6)==null);
        System.out.println("13 calendar grid, leap month, per-day aggregation and history coverage tests passed");
    }
}
