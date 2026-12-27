package e.e.a;
import android.content.*;import android.os.SystemClock;
import nicoid.network238.SessionStore258;import org.apache.http.client.CookieStore;
import java.util.*;import java.util.concurrent.*;
public class SessionRuntimeQA14{
 static int n;
 static void ok(boolean b,String msg){++n;if(!b)throw new AssertionError(msg);}
 static final String A="user_session=fixture-alpha; ", B="user_session=fixture-beta; ";
 static class Prefs implements SharedPreferences{
  final Map<String,Object> m=new HashMap<>();volatile boolean failCommit;int commits;
  public synchronized String getString(String k,String d){return (String)m.getOrDefault(k,d);}
  public synchronized boolean getBoolean(String k,boolean d){return (Boolean)m.getOrDefault(k,d);}
  public synchronized void set(String k,Object v){if(v==null)m.remove(k);else m.put(k,v);}
  public Editor edit(){return new E();}
  class E implements Editor{
   Map<String,Object> change=new HashMap<>();
   public Editor putString(String k,String v){change.put(k,v);return this;}
   public Editor putBoolean(String k,boolean v){change.put(k,v);return this;}
   public Editor remove(String k){change.put(k,null);return this;}
   public boolean commit(){synchronized(Prefs.this){if(failCommit)return false;for(var a:change.entrySet())set(a.getKey(),a.getValue());commits++;return true;}}
  }
 }
 static Prefs prefs;static Context ctx;
 static long epoch(){return SessionCookies194.generation314(ctx);}
 static String read(){return SessionCookies194.cookie(ctx,null);}
 static CookieStore local(){return SessionCookies194.local314(ctx);}
 static CookieStore acquire(){return SessionCookies194.acquire314(ctx);}
 static void setup(String saved,Boolean disabled,String legacyUser){
  prefs=new Prefs();ctx=new Context(prefs);prefs.set("save_cookie",saved);prefs.set("nologin",disabled);
  if(legacyUser!=null){prefs.set("login_mail",legacyUser);prefs.set("login_pass","dummy-fixture-secret");}
  v0.b=null;v0.legacyCalls=0;v0.restores=0;v0.serialized=0;v0.failLegacy=false;v0.started=null;v0.finish=null;
 }
 static boolean guest(CookieStore c){return c!=null&&c.getCookies().isEmpty();}
 static void throwsSave(Runnable r){try{r.run();throw new AssertionError("expected save failure");}catch(IllegalStateException expected){}}
 public static void main(String[] args)throws Exception{
  // No real user data or network. Boundary methods execute real translated DEX; transport + prefs doubles.
  setup("",false,null);v0.b=v0.b(A);CookieStore verifiedInitial=v0.b;
  ok(read().equals(A)&&local()==verifiedInitial,"initial legitimate live session without saved cookie reused");
  prefs.set("nologin",true);ok(read().isEmpty()&&guest(local())&&verifiedInitial.getCookies().isEmpty(),"in-place nologin revokes live");
  setup(null,null,null);ok(read().isEmpty()&&guest(local()),"missing config anonymous");
  setup(A,true,null);ok(read().isEmpty()&&guest(local())&&!SessionCookies194.hasSession257(ctx),"nologin overrides saved");
  setup("",false,null);ok(read().isEmpty()&&guest(local())&&v0.legacyCalls==0,"no false auth and no legacy login");
  for(String bad:new String[]{" ","USER_SESSION=fixture-alpha; ","other_user_session=fixture-alpha; ","dummy=user_session=fixture-alpha; ","user_session=; ","user_session=  ; "}){
   setup(bad,false,null);ok(read().isEmpty()&&!SessionCookies194.hasSession257(ctx),"invalid saved rejected");ok(acquire()==null&&v0.legacyCalls==0,"invalid saved not login retry");
  }
  setup(A,false,null);long g=epoch();CookieStore ca=local();
  ok(ca!=null&&read().equals(A),"cold local restore");int restores=v0.restores;
  for(int i=0;i<32;i++)ok(local()==ca&&read().equals(A)&&epoch()==g,"local reuse in same epoch");
  ok(v0.restores==restores,"restoration once");
  CookieStore oldPreferred=ca;prefs.set("save_cookie",B);
  long g2=epoch();ok(g2!=g&&read().equals(B),"external account mutation observed");
  ok(SessionCookies194.cookie(ctx,oldPreferred).equals(B)&&oldPreferred.getCookies().isEmpty(),"no stale preferred and clear old store");
  SessionCookies194.status314(g,401);ok(read().equals(B)&&epoch()==g2,"stale 401 ignored");
  for(int status:new int[]{0,200,400,403,404,429,500,503}){SessionCookies194.status314(g2,status);ok(read().equals(B)&&epoch()==g2,"non-401 does not invalidate");}
  CookieStore cb=local();SessionCookies194.status314(g2,401);
  ok(cb.getCookies().isEmpty()&&read().isEmpty()&&local()==null&&acquire()==null&&v0.legacyCalls==0&&epoch()!=g2,"real current 401 rejects and never silently retries");
  SessionCookies194.saveExplicit314(ctx,A);ok(read().equals(A)&&local()!=cb,"explicit reauth replaces invalidated state");
  CookieStore old=local();long ge=epoch();((SessionStore258)old).expire();
  ok(local()==null&&read().isEmpty()&&epoch()!=ge&&old.getCookies().isEmpty(),"expiry invalidates, no saved resurrection");
  SessionCookies194.saveExplicit314(ctx,B);CookieStore good=local();
  prefs.failCommit=true;throwsSave(()->SessionCookies194.saveExplicit314(ctx,A));
  ok(read().equals(B)&&local()==good,"failed save preserves account");
  throwsSave(()->SessionCookies194.logoutExplicit314(ctx));ok(read().equals(B)&&local()==good,"failed logout preserves account");
  prefs.failCommit=false;
  SessionCookies194.logoutExplicit314(ctx);ok(read().isEmpty()&&guest(local())&&good.getCookies().isEmpty()&&prefs.getBoolean("nologin",false),"logout clears memory and persistent credentials");
  ok(!prefs.m.containsKey("save_cookie")&&!prefs.m.containsKey("login_mail")&&!prefs.m.containsKey("login_pass"),"logout removes fixture metadata");
  // Only exact authenticated Watch responses can signal session invalidation.
  setup(A,false,null);long watchEpoch=epoch();ok(read().equals(A),"watch session seeded");
  java.net.URL exact=new java.net.URL("https://www.nicovideo.jp/api/watch/v3/sm1");
  for(String other:new String[]{"https://www.nicovideo.jp.example.invalid/api/watch/v3/sm1","https://www.nicovideo.jp/api/watch/v3_guest/sm1","https://www.nicovideo.jp/api/dmc/session","https://cdn.nicovideo.jp/api/watch/v3/sm1"}){
    SessionCookies194.watchStatus314(watchEpoch,401,A,new java.net.URL(other));
    ok(read().equals(A)&&epoch()==watchEpoch,"unrelated 401 not account expiry");
  }
  for(String none:new String[]{"",B}){
    SessionCookies194.watchStatus314(watchEpoch,401,none,exact);ok(read().equals(A)&&epoch()==watchEpoch,"guest/other cookie cannot invalidate");
  }
  SessionCookies194.watchStatus314(watchEpoch,403,A,exact);ok(read().equals(A)&&epoch()==watchEpoch,"watch 403 no session invalidation");
  ModernPlayback.latestWatch=new org.json.JSONObject();ModernPlayback.domandCookie="fixture-media-cookie";
  SessionCookies194.saveIfCurrent314(ctx,B,watchEpoch);ok(ModernPlayback.latestWatch==null&&ModernPlayback.domandCookie==null,"explicit switch clears watch and media state");
  long next=epoch();ok(read().equals(B),"watch switch B");ok(SessionCookies194.sameNative314(next,true)&&!SessionCookies194.sameNative314(watchEpoch,true)&&SessionCookies194.sameNative314(watchEpoch,false),"native private stale rejected, public guest remains usable");
  throwsSave(()->SessionCookies194.saveIfCurrent314(ctx,A,watchEpoch));ok(read().equals(B),"stale web callback denied");
  try{SessionCookies194.watchStatus314(watchEpoch,401,A,exact);throw new AssertionError("stale watch expected reject");}catch(Throwable expected){if(!(expected instanceof java.io.IOException))throw expected;}
  ok(read().equals(B)&&epoch()==next,"stale watch cannot invalidate next account");
  if(args.length>0&&args[0].equals("strict-url"))for(String bad:new String[]{"http://www.nicovideo.jp/api/watch/v3/sm1","https://www.nicovideo.jp:8443/api/watch/v3/sm1","https://someone@www.nicovideo.jp/api/watch/v3/sm1"}){
    SessionCookies194.watchStatus314(next,401,B,new java.net.URL(bad));
    ok(read().equals(B)&&epoch()==next,"non-canonical scheme/port/userinfo cannot signal expiry");
  }
  if(!read().equals(B)){SessionCookies194.saveExplicit314(ctx,B);next=epoch();}
  try{SessionCookies194.watchStatus314(next,401,B,exact);}catch(Throwable expected){if(!(expected instanceof java.io.IOException))throw expected;}ok(read().isEmpty(),"exact genuine watch 401 invalidates");
  // Real legacy login only from worker, single flight.
  setup("",false,"alpha");long h=epoch();ok(local()==null&&v0.legacyCalls==0,"local only never network");
  ExecutorService pool=Executors.newFixedThreadPool(8);
  CountDownLatch go=new CountDownLatch(1);List<Future<CookieStore>> all=new ArrayList<>();
  for(int i=0;i<32;i++)all.add(pool.submit(()->{go.await();return acquire();}));
  go.countDown();CookieStore accepted=all.get(0).get(3,TimeUnit.SECONDS);
  for(var f:all)ok(f.get(3,TimeUnit.SECONDS)==accepted,"same account single flight");
  ok(accepted!=null&&read().equals(A)&&v0.legacyCalls==1&&epoch()!=h&&prefs.getString("save_cookie","").equals(A),"registered successful session");
  // Failed legacy requests are suppressed temporarily, but failure is not an unauthorized anonymous write.
  setup("",false,"alpha");v0.failLegacy=true;
  ok(acquire()==null&&v0.legacyCalls==1,"legacy failure returned");
  for(int i=0;i<16;i++)ok(acquire()==null,"failed retry within cooldown");
  ok(v0.legacyCalls==1,"failure single flight cooldown");SystemClock.now+=5001;v0.failLegacy=false;
  ok(acquire()!=null&&v0.legacyCalls==2,"later retry allowed");
  // In-flight logout and account switch must reject response; mock transport returns later deliberately.
  setup("",false,"alpha");epoch();v0.started=new CountDownLatch(1);v0.finish=new CountDownLatch(1);
  Future<CookieStore> req=pool.submit(()->acquire());
  ok(v0.started.await(3,TimeUnit.SECONDS),"legacy request entered mock worker");
  SessionCookies194.logoutExplicit314(ctx);v0.finish.countDown();
  ok(req.get(3,TimeUnit.SECONDS)==null&&read().isEmpty()&&guest(local()),"delayed auth after logout rejected");
  setup("",false,"alpha");epoch();v0.started=new CountDownLatch(1);v0.finish=new CountDownLatch(1);
  req=pool.submit(()->acquire());ok(v0.started.await(3,TimeUnit.SECONDS),"legacy request entered mock worker");
  SessionCookies194.saveExplicit314(ctx,B);v0.finish.countDown();
  ok(req.get(3,TimeUnit.SECONDS)==null&&read().equals(B),"delayed A cannot replace B");
  // In-place legacy credential update before request completion; no raw credential in generation hash output.
  setup("",false,"alpha");epoch();v0.started=new CountDownLatch(1);v0.finish=new CountDownLatch(1);
  req=pool.submit(()->acquire());ok(v0.started.await(3,TimeUnit.SECONDS),"legacy request entered mock worker");
  prefs.set("login_mail","beta");prefs.set("login_pass","dummy-second");v0.finish.countDown();
  ok(req.get(3,TimeUnit.SECONDS)==null&&read().isEmpty(),"old worker invalidated by changed credentials");
  pool.shutdownNow();
  System.out.println("SessionRuntimeQA14 "+n+" checks (synthetic account state; no connection)");
 }
}
