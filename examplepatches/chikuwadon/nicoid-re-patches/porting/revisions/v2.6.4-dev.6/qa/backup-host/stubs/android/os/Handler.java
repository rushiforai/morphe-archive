package android.os;
import java.util.*;
public class Handler{public static final List<Runnable> posted=new ArrayList<>();public Handler(){}public Handler(Looper l){}public boolean post(Runnable r){posted.add(r);return true;}public boolean postDelayed(Runnable r,long ms){posted.add(r);return true;}public void removeCallbacks(Runnable r){posted.remove(r);}}
