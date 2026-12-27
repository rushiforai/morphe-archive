package e.e.a;
import android.content.*;import java.io.*;import nicoid.network238.ReadOnlyConnection239;
import org.apache.http.client.CookieStore;
public class PlaybackBoundaryQA14{
 public static class Worker{public CookieStore I;public Worker(CookieStore i){I=i;}}
 static final String WATCH="https://www.nicovideo.jp/api/watch/v3/sm1",MEDIA="https://nvapi.nicovideo.jp/v1/threads",A=SessionRuntimeQA14.A,B=SessionRuntimeQA14.B;
 static int n;
 static void ok(boolean x,String m){++n;if(!x)throw new AssertionError(m);}
 static Context setup(){Context c=TransportBoundaryQA14.setup();ModernPlayback.captures=0;return c;}
 static Worker current(Context c){return new Worker(SessionCookies194.local314(c));}
 static String run(Worker w,String u)throws Throwable{return PlaybackRequest217.request(w,u,null,null);}
 interface Fn{void f()throws Throwable;}
 static void error(Fn f,String detail)throws Throwable{
  try{f.f();throw new AssertionError("expected " + detail);}
  catch(Throwable t){if(!(t instanceof IOException)||!t.getMessage().contains(detail))throw t;}
 }
 public static void main(String[] args)throws Throwable{
  Context c=setup();Worker w=current(c);
  ok(run(w,WATCH)!=null,"watch success");ok(A.equals(ReadOnlyConnection239.last.headers.get("Cookie"))&&ModernPlayback.captures==1&&ReadOnlyConnection239.last.disconnected&&!ReadOnlyConnection239.last.getInstanceFollowRedirects(),"watch successful header and cleanup");
  c=setup();Worker genuine401=current(c);ReadOnlyConnection239.status=401;
  error(()->run(genuine401,WATCH),"Authentication expired");
  ok(SessionCookies194.cookie(c,null).isEmpty()&&ModernPlayback.captures==0&&ReadOnlyConnection239.codes==1&&ReadOnlyConnection239.last.disconnected,"actual watch401 aborts before cookie capture");
  c=setup();Worker genuine403=current(c);ReadOnlyConnection239.status=403;
  ok(run(genuine403,WATCH)!=null&&A.equals(SessionCookies194.cookie(c,null)),"403 preserved for historical caller error decode not relogin");
  c=setup();Worker before=current(c);final Context first=c;ReadOnlyConnection239.afterOpen=()->SessionCookies194.saveExplicit314(first,B);
  error(()->run(before,WATCH),"Session changed");
  ok(!ReadOnlyConnection239.last.headers.containsKey("Cookie")&&ReadOnlyConnection239.codes==0&&B.equals(SessionCookies194.cookie(c,null)),"pre-send stale authenticated watch rejected");
  c=setup();Worker late=current(c);final Context second=c;ReadOnlyConnection239.beforeResponse=()->SessionCookies194.saveExplicit314(second,B);
  error(()->run(late,WATCH),"Session changed");
  ok(ModernPlayback.captures==0&&ReadOnlyConnection239.codes==1&&ReadOnlyConnection239.last.disconnected&&B.equals(SessionCookies194.cookie(c,null)),"late response cannot capture old cookie");
  c=setup();Worker lateMedia=current(c);final Context third=c;ReadOnlyConnection239.beforeResponse=()->SessionCookies194.saveExplicit314(third,B);
  ok(run(lateMedia,MEDIA)!=null,"existing non-Watch transport completion retained");
  ok(ModernPlayback.captures==0&&B.equals(SessionCookies194.cookie(c,null)),"late non-Watch cookie write suppressed");
  c=setup();Worker bad=current(c);
  for(String u:new String[]{"http://www.nicovideo.jp/api/watch/v3/sm1","https://www.nicovideo.jp.evil.invalid/api/watch/v3/sm1","https://someone@www.nicovideo.jp/api/watch/v3/sm1"}){
    error(()->run(bad,u),"Unsupported playback API URL");ok(ReadOnlyConnection239.created==0,"invalid origin no connection object");
  }
  System.out.println("PlaybackBoundaryQA14 "+n+" real request DEX checks, no network");
 }
}
