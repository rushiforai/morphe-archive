package app.nity.companion;
import java.text.SimpleDateFormat;
import java.util.*;
/** Calendar-day attempts and configurable due times always use Malaysia time. */
public final class DailyPolicy {
    static final TimeZone ZONE=TimeZone.getTimeZone("Asia/Kuala_Lumpur");
    public static String day(long now){SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);f.setTimeZone(ZONE);return f.format(new Date(now));}
    public static boolean due(long now,String lastAttempt){return due(now,lastAttempt,9,0);}
    public static boolean due(long now,String lastAttempt,int hour,int minute){if(hour<0||hour>23||minute<0||minute>59)return false;Calendar c=Calendar.getInstance(ZONE);c.setTimeInMillis(now);return c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE)>=hour*60+minute&&!day(now).equals(lastAttempt);}
    public static long next(long now){return next(now,9,0);}
    public static long next(long now,int hour,int minute){if(hour<0||hour>23||minute<0||minute>59)throw new IllegalArgumentException("Invalid daily time");Calendar c=Calendar.getInstance(ZONE);c.setTimeInMillis(now);c.set(Calendar.HOUR_OF_DAY,hour);c.set(Calendar.MINUTE,minute);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(c.getTimeInMillis()<=now)c.add(Calendar.DAY_OF_YEAR,1);return c.getTimeInMillis();}
}
