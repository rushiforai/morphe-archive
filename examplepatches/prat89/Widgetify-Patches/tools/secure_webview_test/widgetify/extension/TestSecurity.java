package widgetify.extension;
import android.webkit.*; import android.net.http.SslError; import android.os.Build; import android.widget.Toast;
public class TestSecurity {
 static int count;
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);count++;}
 public static void main(String[] args){
  WebView v=new WebView();v.url="https://main.example/private?token=secret";v.original="https://original.example/path";
  for(int code=0;code<=5;code++){
   SslErrorHandler h=new SslErrorHandler(); int before=Toast.shown;
   SecureWebView.rejectSsl(v,h,new SslError(code,"https://tracker.example/private?token=secret"));
   check(h.cancelled==1&&h.proceeded==0,"SSL always cancelled");
   check(Toast.shown==before,"third party no toast");
   check(Diagnostics.last.equals("ssl_cancelled code="+code+" scope=other_or_unknown"),"redacted event");
  }
  for(String url:new String[]{v.url,v.original}){
   SslErrorHandler h=new SslErrorHandler();int before=Toast.shown;SecureWebView.rejectSsl(v,h,new SslError(4,url));
   check(h.cancelled==1&&h.proceeded==0,"current/original cancelled");check(Toast.shown==before+1,"visible URL match toast");check(Diagnostics.last.endsWith("page_url_match")&&!Diagnostics.last.contains("secret"),"no URL logging");
  }
  v.focus=false;int before=Toast.shown;SslErrorHandler h=new SslErrorHandler();SecureWebView.rejectSsl(v,h,new SslError(4,v.url));check(h.cancelled==1&&Toast.shown==before,"background no toast");
  v.focus=true;v.shown=false;SecureWebView.rejectSsl(v,new SslErrorHandler(),new SslError(4,v.url));check(Toast.shown==before,"hidden no toast");
  h=new SslErrorHandler();SecureWebView.rejectSsl(null,h,null);check(h.cancelled==1&&Diagnostics.last.contains("code=-1"),"null metadata still cancels");
  SecureWebView.rejectSsl(v,null,null);check(Diagnostics.last.equals("ssl_handler_missing"),"missing handler");
  SecureWebView.clearSsl(v);check(v.cleared==1&&Diagnostics.last.equals("ssl_preferences_cleared"),"clear cached decisions");
  v.fail=true;SecureWebView.clearSsl(v);check(Diagnostics.last.equals("ssl_preferences_clear_failed"),"clear failure recorded");
  SecureWebView.clearSsl(null);check(v.cleared==1,"null view no action");
  for(int sdk:new int[]{23,25,26,37})for(boolean stock:new boolean[]{false,true}){
   Build.VERSION.SDK_INT=sdk;WebSettings s=new WebSettings();SecureWebView.denyFileAccess(s,stock);SecureWebView.denyContentAccess(s,stock);SecureWebView.blockMixedContent(s,stock?0:2);
   check(!s.file&&!s.fileUrls&&!s.universal,"local file restrictions");check(!s.content&&!s.geo,"content/location restrictions");check(s.mixed==1,"mixed blocked");check(s.safe==(sdk>=26),"API guarded Safe Browsing");
  }
  PermissionRequest p=new PermissionRequest();SecureWebView.denyPermission(p,new String[]{"camera","microphone"});check(p.denied==1&&p.granted==0,"deny permission");
  SecureWebView.denyPermission(null,null);check(Diagnostics.last.equals("permission_denied"),"null permission");
  for(boolean allow:new boolean[]{false,true})for(boolean retain:new boolean[]{false,true}){
   int[] n={0};SecureWebView.denyLocation((o,a,r)->{check(o.equals("https://main.example")&&!a&&!r,"location always denied");n[0]++;},"https://main.example",allow,retain);check(n[0]==1,"single decision");
  }
  SecureWebView.denyLocation(null,null,true,true);check(Diagnostics.last.equals("geolocation_denied"),"null location");
  SecureWebView.safeBrowsingBlocked(5);check(Diagnostics.last.equals("safe_browsing_blocked threat=5"),"threat metadata only");
  Diagnostics.fail=true;h=new SslErrorHandler();SecureWebView.rejectSsl(v,h,new SslError(4,v.url));check(h.cancelled==1&&h.proceeded==0,"diagnostic failure cannot bypass TLS");
  System.out.println("PASS "+count+" Secure WebView JVM checks");
 }
}
