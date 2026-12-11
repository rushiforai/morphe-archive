import dev.vtsal.blinkit.extension.ShoppingHabits;
import dev.vtsal.blinkit.extension.SpendingLedger;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
public final class ShoppingHabitsTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    static SpendingLedger.Row row(String id,String day,String amount){return SpendingLedger.parse(id,day,amount,"Delivered");}
    public static void main(String[] args){
        LocalDate from=LocalDate.of(2025,10,1),until=from.plusMonths(1);
        var rows=Arrays.asList(row("1","2025-10-03","₹100"),row("2","2025-10-03","₹66"),
            row("3","2025-10-05","₹368"),row("4","2025-10-07","₹175"),row("5","2025-10-18","₹174"),
            row("6","2025-10-26","₹294"),row("7","2025-10-31","₹166"),
            row("8","2025-11-01","₹999"),row("9","2025-09-30","₹1"),
            SpendingLedger.parse("10",null,null,"Cancelled"),
            SpendingLedger.yearless("11",java.time.MonthDay.of(10,2),"₹5000"));
        var h=ShoppingHabits.of(rows,from,until);
        ok(h.highest.compareTo(new BigDecimal("368"))==0);
        ok(h.lowest.compareTo(new BigDecimal("66"))==0);
        ok(h.shoppingDays==6);
        ok(h.longestGap==11&&h.longestLabel(false).equals("11 days"));
        ok(h.meanGap.compareTo(new BigDecimal("5.6"))==0);
        ok(h.frequencyLabel(false).equals("Every 5.6 days"));
        ok(h.daysLabel(false).equals("6 days"));
        var one=ShoppingHabits.of(rows,from.plusDays(2),from.plusDays(3));
        ok(one.shoppingDays==1&&one.meanGap==null&&one.frequencyLabel(true).equals("One shopping day"));
        ok(one.longestGap==-1&&one.longestLabel(true).equals("One shopping day"));
        var empty=ShoppingHabits.of(rows,from.plusDays(8),from.plusDays(9));
        ok(empty.highestLabel(true).equals("No orders")&&empty.lowestLabel(false).equals("N/A"));
        ok(empty.daysLabel(true).equals("0 days")&&empty.daysLabel(false).equals("N/A"));
        ok(empty.frequencyLabel(true).equals("No orders")&&empty.frequencyLabel(false).equals("N/A"));
        ok(empty.longestLabel(true).equals("No orders")&&empty.longestLabel(false).equals("N/A"));
        var next=ShoppingHabits.of(Arrays.asList(row("a","2025-10-01","₹0"),row("b","2025-10-02","₹1")),from,until);
        ok(next.frequencyLabel(true).equals("Every 1 day")&&next.lowest.signum()==0);
        ok(next.longestLabel(true).equals("1 day"));
        var year=ShoppingHabits.of(rows,from.withDayOfYear(1),from.withDayOfYear(1).plusYears(1));
        ok(year.shoppingDays==8&&year.highest.compareTo(new BigDecimal("999"))==0);
        System.out.println("Shopping habits tests passed: individual order extremes, distinct days, average gaps, date bounds, empty and unavailable");
    }
}
