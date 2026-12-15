package app.nity.companion;
import java.text.SimpleDateFormat;
import java.util.*;
/** Daily reward attempts use Malaysia time even when the phone travels. */
public final class DailyPolicy {
    static final TimeZone ZONE=TimeZone.getTimeZone("Asia/Kuala_Lumpur");
    public static String day(long now){SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);f.setTimeZone(ZONE);return f.format(new Date(now));}
    public static boolean due(long now,String lastAttempt){Calendar c=Calendar.getInstance(ZONE);c.setTimeInMillis(now);return c.get(Calendar.HOUR_OF_DAY)>=9&&!day(now).equals(lastAttempt);}
    public static long next(long now){Calendar c=Calendar.getInstance(ZONE);c.setTimeInMillis(now);c.set(Calendar.HOUR_OF_DAY,9);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(c.getTimeInMillis()<=now)c.add(Calendar.DAY_OF_YEAR,1);return c.getTimeInMillis();}
}
