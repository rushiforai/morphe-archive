package e.e.a;
import android.content.*;import org.apache.http.client.CookieStore;import org.apache.http.cookie.Cookie;
import nicoid.network238.SessionStore258;import java.util.*;import java.util.concurrent.*;import java.util.regex.*;
public class v0{
 public static volatile CookieStore b;public static volatile long e;
 public static int restores,serialized,legacyCalls;public static volatile boolean failLegacy;
 public static volatile CountDownLatch started,finish;
 public static synchronized String a(CookieStore store){
  serialized++;if(store==null)return "";StringBuilder sb=new StringBuilder();
  for(Cookie c:store.getCookies())sb.append(c.getName()).append('=').append(c.getValue()).append("; ");return sb.toString();
 }
 public static synchronized CookieStore b(String value){
  restores++;if(value==null)return null;SessionStore258 s=new SessionStore258();Matcher m=Pattern.compile("([^=]+)=([^;]*); ",Pattern.MULTILINE).matcher(value);
  while(m.find())s.addCookie(new SessionStore258.C(m.group(1).trim(),m.group(2),false));return s;
 }
 public static CookieStore legacyLogin314(Context c,long generation){
  legacyCalls++;var prefs=c.prefs;
  String user=prefs.getString("login_mail","");
  if(started!=null)started.countDown();
  try{if(finish!=null&&!finish.await(3,TimeUnit.SECONDS))throw new AssertionError("test worker timeout");}catch(InterruptedException ex){throw new RuntimeException(ex);}
  if(failLegacy)return null;
  CookieStore candidate=b("user_session=fixture-"+user+"; ");
  return SessionCookies194.commitLegacy314(prefs,generation,candidate);
 }
}
