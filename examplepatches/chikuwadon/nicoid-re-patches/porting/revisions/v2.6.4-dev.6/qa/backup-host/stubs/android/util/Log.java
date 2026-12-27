package android.util;
import java.util.*;
public class Log {public static final List<String> messages=new ArrayList<>();public static int e(String t,String m){messages.add(m);return 0;}public static int w(String t,String m){messages.add(m);return 0;}public static int w(String t,String m,Throwable e){messages.add(m);return 0;}public static int e(String t,String m,Throwable e){return w(t,m,e);}public static int d(String t,String m){messages.add(m);return 0;}}
