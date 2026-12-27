package e.e.a;
import android.content.*;
import org.apache.http.client.CookieStore;
import java.util.*;
import java.util.concurrent.*;

public class SessionBoundary14QA {
 static final String A="user_session=fixture-alpha; ";
 static final String B="user_session=fixture-beta; ";
 static class Prefs implements SharedPreferences {
   volatile boolean loggedOut;
   volatile String saved="";
   public String getString(String k,String d){return k.equals("save_cookie")?saved:d;}
   public boolean getBoolean(String k,boolean d){return k.equals("nologin")?loggedOut:d;}
 }
 static final Prefs prefs=new Prefs();
 static final Context ctx=new Context(prefs);
 static int n,failures;
 static boolean baseline;
 static void check(boolean b,String msg) {
   ++n; if(!b)throw new AssertionError(msg);
 }
 static void knownOldDefect(boolean fixed,String msg) {
   ++n;
   if(baseline){if(fixed)throw new AssertionError("old defect not reproduced "+msg);failures++;}
   else if(!fixed)throw new AssertionError(msg);
 }
 static void setup(String live, String saved, boolean loggedOut){
   v0.b=live==null?null:new v0.S(live);prefs.saved=saved;prefs.loggedOut=loggedOut;v0.restore=v0.serialized=0;
 }
 static String get(CookieStore preferred)throws Exception{return SessionCookies194.cookie(ctx,preferred);}
 public static void main(String[] args)throws Exception{
   baseline=args.length==1 && args[0].equals("old");
   String[] invalid={""," ","USER_SESSION=fixture-alpha; ", "other_user_session=fixture-alpha; ", "dummy=user_session=fixture-alpha; ", "user_session=; ", "user_session=  ; "};
   for(String bad:invalid){
     setup(bad,bad,false);
     check(get(null).isEmpty(),"invalid session rejected");
     check(!SessionCookies194.hasSession257(ctx),"invalid presence");
   }
   for(String live:new String[]{null,"",A,B}) for(String saved:new String[]{"",A,B}){
     setup(live,saved,true);
     check(get(new v0.S(A)).isEmpty(),"logout overrides preferred");
     check(!SessionCookies194.hasSession257(ctx),"logout overrides presence");
     check(v0.restore==0,"logout skips restore");
   }
   setup(A,"",false);
   check(get(null).equals(A),"live reuse");
   check(v0.restore==0,"live reuse skips restore");
   setup(null,B,false);
   check(get(null).equals(B),"cold restore");
   check(get(null).equals(B),"warm restored reuse");
   check(v0.restore==1,"one restore");
   setup("",A,false);
   check(get(null).equals(A),"empty live restore");
   check(get(null).equals(A),"empty restored reuse");
   check(v0.restore==1,"one restore empty");
   setup(B,B,false);
   knownOldDefect(get(new v0.S(A)).equals(B),"stale preferred A after account B");
   setup("",B,false);
   // Does active explicitly authenticated preferred survive being used before lazy/global restore?
   // This fixture tests old precedence only, not a product policy. Candidate authority reviewed separately.
   setup(null,A,false);
   ExecutorService pool=Executors.newFixedThreadPool(8);
   List<Future<String>> pending=new ArrayList<>();
   CountDownLatch go=new CountDownLatch(1);
   for(int i=0;i<32;i++)pending.add(pool.submit(()->{go.await();return get(null);}));
   go.countDown();
   for(var future:pending)check(future.get(3,TimeUnit.SECONDS).equals(A),"parallel restore consistency");
   check(v0.restore==1,"parallel restore exactly once");
   pool.shutdownNow();
   System.out.println("QA session boundary "+n+" checks; reproduced stale-preferred old defects "+failures+"; synthetic headers only");
 }
}
