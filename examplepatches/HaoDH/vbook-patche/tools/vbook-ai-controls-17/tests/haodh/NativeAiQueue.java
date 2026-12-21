package haodh;
import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
public final class NativeAiQueue {
 public static boolean enabled=false,wifi=true,paused=false; public static int count=3,cancelled=0;
 public static SharedPreferences preferences(){return (SharedPreferences)Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),new Class[]{SharedPreferences.class},(p,m,a)->{
  if(m.getName().equals("getBoolean"))return a[0].equals("enabled")?enabled:wifi;
  if(m.getName().equals("getInt"))return count;throw new UnsupportedOperationException(m.getName());});}
 public static void configure(boolean e,int c,boolean w){enabled=e;count=c;wifi=w;}
 public static boolean isPaused(){return paused;} public static void pause(){paused=true;} public static void resume(){paused=false;}
 public static void cancel(){cancelled++;} public static String status(){return "Đang chuẩn bị";}
}