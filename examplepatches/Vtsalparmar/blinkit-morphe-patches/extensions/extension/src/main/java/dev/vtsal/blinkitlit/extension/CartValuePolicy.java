package dev.vtsal.blinkitlit.extension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strictly scope the addition to the native cart item-count label. */
public final class CartValuePolicy {
    private static final Pattern COUNT = Pattern.compile("(?i)^\\s*([0-9]+)\\s+items?\\s*(?:·\\s*₹[0-9]+(?:\\.[0-9]{1,2})?)?\\s*$");
    private CartValuePolicy() {}
    public static int count(String value) {
        if(value == null) return -1;
        Matcher m=COUNT.matcher(value);
        if(!m.matches()) return -1;
        try { return Integer.parseInt(m.group(1)); } catch(NumberFormatException e) { return -1; }
    }
    public static boolean matches(int count,long quantity,long distinct) {
        return count>0&&(count==quantity||count==distinct);
    }
    // 1=active, 2=local, 0=no verified source. When the pill has a
    // native count, only a matching snapshot can supply a subtotal.
    public static int source(int count,boolean active,long aq,long ad,boolean local,long lq,long ld) {
        if(count>=0){active=active&&matches(count,aq,ad);local=local&&matches(count,lq,ld);}
        if(active&&(!local||(aq==lq&&ad==ld)))return 1;
        return local?2:0;
    }
    public static String stock(String value) {
        if(count(value)<0) return value;
        int i=value.indexOf('·');
        return i<0?value:value.substring(0,i).trim();
    }
    public static BigDecimal line(BigDecimal total, double amount) {
        if(total==null || Double.isNaN(amount) || Double.isInfinite(amount) || amount<0) return null;
        return total.add(BigDecimal.valueOf(amount));
    }
    public static String label(String original, BigDecimal amount) {
        if(count(original)<0) return original;
        String base=stock(original);
        if(amount==null || amount.signum()<0 || count(original)==0) return base;
        return base+" · ₹"+amount.setScale(2,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
