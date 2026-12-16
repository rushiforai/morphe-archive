package dev.vtsal.blinkitlit.extension;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collection;

/** Display policy for observed order values, not certified net spending. */
public final class SpendingPresentation {
    private SpendingPresentation(){}
    public static boolean zeroSupported(Collection<SpendingLedger.Row> dated,LocalDate from,LocalDate until,LocalDate asOf,boolean scanned,boolean allDated){
        if(!scanned||!allDated||from==null||until==null||!from.isBefore(until)||from.isAfter(asOf))return false;
        LocalDate oldest=null;
        for(SpendingLedger.Row r:dated)if(r.date!=null&&r.amount!=null&&(oldest==null||r.date.isBefore(oldest)))oldest=r.date;
        // A zero means no delivered orders in the scanned history within its
        // observed date window. Never infer account lifetime coverage.
        return oldest!=null&&!from.isBefore(oldest.withDayOfMonth(1));
    }
    public static BigDecimal visible(SpendingLedger.Totals t,boolean zero){return t.count>0||zero?t.amount:null;}
    public static String money(BigDecimal amount){return amount==null?"N/A":SpendingLedger.money(amount);}
    public static String count(SpendingLedger.Totals t,boolean zero){return t.count>0||zero?String.valueOf(t.count):"N/A";}
    public static String average(SpendingLedger.Totals t,boolean zero){return t.count>0?t.average():zero?"₹0":"N/A";}
    public static String difference(BigDecimal now,BigDecimal previous){
        if(now==null||previous==null)return "Comparison unavailable";
        int cmp=now.compareTo(previous);
        if(cmp==0)return "Same spending";
        return SpendingLedger.money(now.subtract(previous).abs())+(cmp>0?" more":" less");
    }
    public static String percentage(BigDecimal now,BigDecimal previous){
        if(now==null||previous==null||previous.signum()==0)return "";
        return now.subtract(previous).abs().multiply(BigDecimal.valueOf(100)).divide(previous,1,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+"%";
    }
}
