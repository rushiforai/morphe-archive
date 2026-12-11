import dev.vtsal.blinkit.extension.SpendingLedger;
import dev.vtsal.blinkit.extension.SpendingPresentation;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
public final class SpendingPresentationTest{
    static void ok(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        LocalDate july=LocalDate.of(2025,7,1),nov=LocalDate.of(2025,11,1),dec=LocalDate.of(2025,12,1),asOf=dec.plusDays(9);
        var rows=Arrays.asList(SpendingLedger.parse("1","2025-07-15","₹700","Delivered"),SpendingLedger.parse("2","2025-11-10","₹329","Delivered"));
        var current=SpendingLedger.totals(rows,dec,dec.plusMonths(1));var previous=SpendingLedger.totals(rows,nov,dec);
        ok(SpendingPresentation.zeroSupported(rows,dec,dec.plusMonths(1),asOf,true,true));
        ok(!SpendingPresentation.zeroSupported(rows,dec,dec.plusMonths(1),asOf,false,true));
        ok(!SpendingPresentation.zeroSupported(rows,dec,dec.plusMonths(1),asOf,true,false));
        ok(!SpendingPresentation.zeroSupported(rows,july.minusMonths(1),july,asOf,true,true));
        ok(!SpendingPresentation.zeroSupported(rows,dec.plusMonths(1),dec.plusMonths(2),asOf,true,true));
        ok(!SpendingPresentation.zeroSupported(Collections.emptyList(),dec,dec.plusMonths(1),asOf,true,true));
        ok(SpendingPresentation.money(SpendingPresentation.visible(current,true)).equals("₹0"));
        ok(SpendingPresentation.money(SpendingPresentation.visible(current,false)).equals("N/A"));
        ok(SpendingPresentation.count(current,true).equals("0"));
        ok(SpendingPresentation.average(current,true).equals("₹0"));
        ok(SpendingPresentation.money(SpendingPresentation.visible(previous,false)).equals("₹329"));
        ok(SpendingPresentation.difference(BigDecimal.ZERO,previous.amount).equals("₹329 less"));
        ok(SpendingPresentation.percentage(BigDecimal.ZERO,previous.amount).equals("100%"));
        ok(SpendingPresentation.difference(BigDecimal.valueOf(700),BigDecimal.valueOf(329)).equals("₹371 more"));
        ok(SpendingPresentation.percentage(BigDecimal.ONE,BigDecimal.ZERO).isEmpty());
        ok(SpendingPresentation.difference(null,BigDecimal.ONE).equals("Comparison unavailable"));
        System.out.println("16 dashboard labels, comparison, observed zero and unavailable tests passed");
    }
}
