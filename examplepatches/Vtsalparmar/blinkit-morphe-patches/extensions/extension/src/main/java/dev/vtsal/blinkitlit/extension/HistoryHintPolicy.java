package dev.vtsal.blinkitlit.extension;
import java.util.List;
import java.util.Locale;

/** Match only the two known order-history placeholder alternatives. */
public final class HistoryHintPolicy {
    private HistoryHintPolicy(){}
    public static final String GROCERY="Search your grocery orders";
    private static final String GIFT="search your e-gift cards";
    private static String norm(String value){
        return value==null?"":value.trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
    }
    private static String full(String fixed,String hint){
        String h=norm(hint);
        if(h.startsWith("search your "))return h;
        return "search your".equals(norm(fixed))?("search your "+h):h;
    }
    public static boolean matches(String fixed,List<String> hints){
        if(hints==null||hints.size()!=2)return false;
        String a=full(fixed,hints.get(0)),b=full(fixed,hints.get(1));
        String g=norm(GROCERY);
        return (g.equals(a)&&GIFT.equals(b))||(GIFT.equals(a)&&g.equals(b));
    }
}
