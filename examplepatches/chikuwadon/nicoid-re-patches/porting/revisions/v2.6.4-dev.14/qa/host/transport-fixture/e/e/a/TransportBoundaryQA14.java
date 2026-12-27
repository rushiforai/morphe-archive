package e.e.a;
import android.content.*;import java.io.*;import nicoid.network238.ReadOnlyConnection239;
public class TransportBoundaryQA14 {
 static final String URL="https://www.nicovideo.jp/api/watch/v3/sm1", A=SessionRuntimeQA14.A,B=SessionRuntimeQA14.B;
 static int n;
 static void ok(boolean b,String s){++n;if(!b)throw new AssertionError(s);}
 static Context setup(){SessionRuntimeQA14.setup(A,false,null);Context c=SessionRuntimeQA14.ctx;VideoDetails.initializeCookies(c);ReadOnlyConnection239.reset();return c;}
 static org.json.JSONObject call(boolean auth,String method,String body, NetworkTask task)throws Throwable{return VideoDetails.request(URL,method,auth,task,body);}
 interface Fn{void f()throws Throwable;}
 static void fail(Fn f,String reason)throws Throwable {try{f.f();throw new AssertionError("request did not fail: "+reason);}catch(Throwable e){if(!(e instanceof IOException)||!e.getMessage().contains(reason))throw e;}}
 static void closed(NetworkTask t){ok(t.current==null&&t.binds==1&&t.releases==1&&ReadOnlyConnection239.last.disconnected,"release/disconnect exactly one bound request");}
 public static void main(String[] args)throws Throwable{
  Context c=setup();NetworkTask t=new NetworkTask();ok(call(false,"GET",null,t)!=null,"guest public GET");
  ok(!ReadOnlyConnection239.last.headers.containsKey("Cookie")&&!ReadOnlyConnection239.last.getInstanceFollowRedirects(),"guest no cookie no redirects");closed(t);
  c=setup();t=new NetworkTask();ok(call(true,"GET",null,t)!=null,"auth read");
  ok(A.equals(ReadOnlyConnection239.last.headers.get("Cookie"))&&!ReadOnlyConnection239.last.getInstanceFollowRedirects(),"canonical header no redirects");closed(t);
  c=setup();t=new NetworkTask();ok(call(true,"POST","mode=fixture",t)!=null,"synthetic authorized write");
  ok(A.equals(ReadOnlyConnection239.last.headers.get("Cookie"))&&"mode=fixture".equals(ReadOnlyConnection239.last.output.toString("UTF-8"))&&ReadOnlyConnection239.created==1&&ReadOnlyConnection239.codes==1,"one write no automatic retry");closed(t);
  c=setup();ReadOnlyConnection239.status=401;NetworkTask t401=new NetworkTask();fail(()->call(true,"GET",null,t401),"HTTP 401");closed(t401);
  ok(SessionCookies194.cookie(c,null).isEmpty()&&ReadOnlyConnection239.created==1,"authenticated 401 invalidates without extra request");
  c=setup();ReadOnlyConnection239.status=401;NetworkTask guest401=new NetworkTask();fail(()->call(false,"GET",null,guest401),"HTTP 401");closed(guest401);
  ok(A.equals(SessionCookies194.cookie(c,null)),"guest 401 does not invalidate current session");
  c=setup();ReadOnlyConnection239.status=403;NetworkTask t403=new NetworkTask();fail(()->call(true,"GET",null,t403),"HTTP 403");closed(t403);
  ok(A.equals(SessionCookies194.cookie(c,null)),"403 preserves current session");
  c=setup();ReadOnlyConnection239.payload="{\"meta\":{\"status\":401}}";NetworkTask meta401=new NetworkTask();fail(()->call(true,"GET",null,meta401),"Request rejected");closed(meta401);
  ok(SessionCookies194.cookie(c,null).isEmpty(),"authenticated meta401 invalidates");
  // Switch before binding/header: no stale authenticated transport.
  c=setup();final Context before=c;ReadOnlyConnection239.afterOpen=()->SessionCookies194.saveExplicit314(before,B);
  NetworkTask headerChange=new NetworkTask();fail(()->call(true,"GET",null,headerChange),"Session changed");closed(headerChange);
  ok(!ReadOnlyConnection239.last.headers.containsKey("Cookie")&&ReadOnlyConnection239.codes==0&&B.equals(SessionCookies194.cookie(c,null)),"no stale/new accidental header after queued change");
  // Request already sent with A, then B account becomes current. A's response must not surface.
  c=setup();final Context after=c;ReadOnlyConnection239.beforeResponse=()->SessionCookies194.saveExplicit314(after,B);
  NetworkTask stale=new NetworkTask();fail(()->call(true,"GET",null,stale),"Session changed");closed(stale);
  ok(A.equals(ReadOnlyConnection239.last.headers.get("Cookie"))&&B.equals(SessionCookies194.cookie(c,null))&&ReadOnlyConnection239.codes==1,"in-flight reply rejected, not retried as new user");
  c=setup();final Context after401=c;ReadOnlyConnection239.beforeResponse=()->SessionCookies194.saveExplicit314(after401,B);ReadOnlyConnection239.status=401;
  NetworkTask stale401=new NetworkTask();fail(()->call(true,"GET",null,stale401),"HTTP 401");closed(stale401);
  ok(B.equals(SessionCookies194.cookie(c,null)),"stale 401 cannot invalidate B");
  System.out.println("TransportBoundaryQA14 "+n+" real request DEX checks, no network");
 }
}
