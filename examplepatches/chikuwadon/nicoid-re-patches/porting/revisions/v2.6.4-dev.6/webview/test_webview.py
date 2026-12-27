#!/usr/bin/env python3
"""Host tests of actual DEX-selected WebView policy/Install/Guard methods.
Only Android platform and the owner Activity's lifecycle boundary are doubles.
No site networking, account, actual cookies or lottery calls.
"""
import argparse,os,subprocess,tempfile,struct,zipfile,re
from pathlib import Path
HERE=Path(__file__).resolve().parent
CLASSES=("MyPageWebPolicy299","MyPageBrowse266","MyPageWebTrace300","MyPageWebProbe302","MyPageWebSession299","MyPageSite299$Install","MyPageSite299$Guard")
def run(*a,**kw):subprocess.run([str(x) for x in a],check=True,**kw)
def java(*a):run("java","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-Xmx300m",*a)
SRC={
"android/os/Build.java":"""package android.os;public class Build{public static class VERSION{public static int SDK_INT=29;}}""",
"android/content/pm/PackageInfo.java":"""package android.content.pm;public class PackageInfo{public String versionName;}""",
"android/graphics/Bitmap.java":"""package android.graphics;public class Bitmap{}""",
"android/net/Uri.java":"""package android.net;public class Uri{public final String s;public Uri(String s){this.s=s;}public String toString(){return s;}}""",
"android/net/http/SslError.java":"""package android.net.http;public class SslError{private final String url;private final int primary;public SslError(String u,int p){url=u;primary=p;}public String getUrl(){return url;}public int getPrimaryError(){return primary;}}""",
"android/webkit/ValueCallback.java":"""package android.webkit;public interface ValueCallback<T>{void onReceiveValue(T t);}""",
"android/webkit/WebView.java":"""package android.webkit;import java.util.*;import android.content.pm.PackageInfo;
public class WebView{public List<String> events=new ArrayList<>();private Map<Integer,Object>tags=new HashMap<>();public String url;public static String version="80.0.3987.162";public static boolean noProvider,providerThrows;public static int providerCalls;
public static PackageInfo getCurrentWebViewPackage(){providerCalls++;if(providerThrows)throw new RuntimeException();if(noProvider)return null;PackageInfo p=new PackageInfo();p.versionName=version;return p;}public Object getTag(int k){return tags.get(k);}public void setTag(int k,Object t){tags.put(k,t);events.add("track");}
public String getUrl(){return url;}public void loadUrl(String s){url=s;events.add("load");}}""",
"android/webkit/CookieManager.java":"""package android.webkit;public class CookieManager{public static final CookieManager shared=new CookieManager();public String cookie;public int writes;public boolean third;public static CookieManager getInstance(){return shared;}
public String getCookie(String url){return cookie;} public void setCookie(String u,String c,ValueCallback<Boolean> cb){writes++;throw new AssertionError("unexpected write");}
public void setAcceptThirdPartyCookies(WebView w,boolean b){third=b;w.events.add("third:"+b);}}""",
"android/webkit/WebViewClient.java":"""package android.webkit;public class WebViewClient{}""",
"android/webkit/SslErrorHandler.java":"""package android.webkit;public class SslErrorHandler{public int cancelled;public void cancel(){cancelled++;}public void proceed(){throw new AssertionError("SSL proceed");}}""",
"android/webkit/WebResourceRequest.java":"""package android.webkit;import android.net.Uri;import java.util.Map;public interface WebResourceRequest{Uri getUrl();String getMethod();boolean isForMainFrame();boolean hasGesture();boolean isRedirect();Map<String,String>getRequestHeaders();}""",
"android/webkit/WebResourceError.java":"""package android.webkit;public class WebResourceError{public int code;public WebResourceError(int x){code=x;}public int getErrorCode(){return code;}}""",
"android/webkit/WebResourceResponse.java":"""package android.webkit;public class WebResourceResponse{}""",
"android/webkit/SafeBrowsingResponse.java":"""package android.webkit;public class SafeBrowsingResponse{}""",
"android/webkit/RenderProcessGoneDetail.java":"""package android.webkit;public class RenderProcessGoneDetail{}""",
"e/e/a/MyPageSite299.java":"""package e.e.a;import java.net.URI;import android.webkit.*;
public class MyPageSite299 {
 // Only the real Install binary class is loaded; this declaration makes the
 // synthetic owner method descriptors match. This nested stub is not on the classpath.
 static class Install {}
 Object installed; WebView web; final URI initial;final String original;String route;boolean resumed=true,permit,failed;int loggedOut,errors,lastStatus;boolean lastMain;final MyPageWebTrace300 trace=new MyPageWebTrace300();
 MyPageSite299(String initial,String actual,WebView view){this.initial=URI.create(initial);original=initial;route=actual;web=view;}
 public static Install access$0(MyPageSite299 o){return (Install)o.installed;}
 public static boolean access$1(MyPageSite299 o){return o.resumed;}
 public static boolean access$2(MyPageSite299 o,WebView w){return o.web==w&&!o.failed;}
 public static String access$3(MyPageSite299 o){return o.original;}
 public static void access$4(MyPageSite299 o,boolean b){o.loggedOut++;}
 public static URI access$5(MyPageSite299 o){return o.initial;}
 public static void access$6(MyPageSite299 o,Install i){o.installed=i;}
 public static MyPageWebTrace300 access$7(MyPageSite299 o){return o.trace;}
 public static void access$8(MyPageSite299 o,boolean p){o.permit=p;}
 public static boolean access$9(MyPageSite299 o,WebView w){return o.web==w;}
 public static void access$10(MyPageSite299 o){throw new AssertionError("unexpected handoff failure");}
 public static boolean access$15(MyPageSite299 o){return o.failed;}
 public static String access$16(MyPageSite299 o,String ja,String en,String zh){return en;}
 public static void access$17(MyPageSite299 o,String msg,boolean b){o.failed=true;o.errors++;}
 public String take40(){return route;}
 public void arm(WebView v,int p){v.events.add("arm");}
 public void recordProbe(WebView w,URI target,boolean main,String method,int kind,int status){lastMain=main;lastStatus=status;}
}""",
"e/e/a/Probe264.java":"""package e.e.a;
import java.net.URI;import java.util.*;import java.lang.reflect.*;import android.webkit.*;import android.net.http.SslError;import android.os.Build;
public class Probe264{
 static int n;static final String CAM="https://koken.nicovideo.jp/campaign",BLOG="https://blog.nicovideo.jp/niconews/",INF="https://inform.nicovideo.jp/oshirase/list";
 static void ck(boolean b,String msg){n++;if(!b)throw new AssertionError(msg);}
 static URI u(String s){return URI.create(s);}
 static boolean doc(String a,String b){return MyPageWebPolicy299.sameDocument263(a,b);}
 static void install(String origin,String route,String nativeCookie,String actualCookie,boolean third,boolean allowed)throws Exception{
  WebView w=new WebView();CookieManager cm=new CookieManager();cm.cookie=actualCookie;MyPageSite299 o=new MyPageSite299(origin,route,w);
  Class<?> cl=Class.forName("e.e.a.MyPageSite299$Install");Constructor<?> c=cl.getDeclaredConstructor(MyPageSite299.class,WebView.class,CookieManager.class,MyPageWebSession299.class);c.setAccessible(true);
  Object install=c.newInstance(o,w,cm,MyPageWebSession299.parse(nativeCookie,false));o.installed=install;Method step=cl.getDeclaredMethod("step");step.setAccessible(true);step.invoke(install);
  ck(cm.writes==0,"no new cookie");
  if(allowed){ck(o.permit,"verified handoff");ck(w.events.indexOf("third:"+third)>=0&&w.events.indexOf("third:"+third)<w.events.indexOf("track")&&w.events.indexOf("track")<w.events.indexOf("load"),"third-party flag is set before first tracked load");ck(cm.third==third,"unchanged scope");ck(w.url.equals(route),"exact requested URL");}
  else{ck(!o.permit&&o.loggedOut==1,"session mismatch denied");ck(w.events.isEmpty(),"no network/setting on mismatch");}
 }
 static void ssl(String failed,boolean expectMain)throws Exception{
  WebView w=new WebView();w.url=CAM;MyPageWebPolicy299.trackDocument263(w,CAM);MyPageSite299 o=new MyPageSite299(CAM,CAM,w);
  Class<?> cl=Class.forName("e.e.a.MyPageSite299$Guard");Constructor<?> c=cl.getDeclaredConstructor(MyPageSite299.class,URI.class,MyPageWebTrace300.class);c.setAccessible(true);Object guard=c.newInstance(o,u(CAM),o.trace);
  Method m=cl.getDeclaredMethod("onReceivedSslError",WebView.class,SslErrorHandler.class,SslError.class);m.setAccessible(true);SslErrorHandler h=new SslErrorHandler();m.invoke(guard,w,h,failed==null?null:new SslError(failed,3));
  ck(h.cancelled==1,"all cert errors cancelled");ck(o.lastMain==expectMain,"main-document classification retained");ck(o.errors==(expectMain?1:0),"subresource cannot replace whole page");
  ck(o.trace.tlsReason264()==(expectMain?4:0),"main TLS reason only");ck(o.lastStatus==(failed==null?0:4),"bounded observed TLS primary error");
 }
 public static void main(String[]args)throws Exception{
  ck(doc(BLOG+"#1","https://BLOG.nicovideo.jp:443/niconews/#2"),"same doc canonical fragment and default port");
  ck(doc("https://blog.nicovideo.jp","https://blog.nicovideo.jp/"),"empty root canonical");
  ck(!doc(BLOG+"?a=1",BLOG+"?a=2"),"NO query relaxation");
  ck(!doc(BLOG,"https://blog.nicovideo.jp/niconews/extra.js"),"NO path relaxation");
  ck(!doc(BLOG,"https://blog.nicovideo.jp.evil.com/niconews/"),"NO host relaxation");
  ck(!doc(BLOG,"http://blog.nicovideo.jp/niconews/"),"NO cleartext");
  ck(!doc(BLOG,"https://x@blog.nicovideo.jp/niconews/"),"NO userinfo");
  ck(!doc(BLOG,"https://blog.nicovideo.jp:444/niconews/"),"NO alternate port");
  ck(!doc(BLOG,null),"NO missing URL");
  Build.VERSION.SDK_INT=29;ck(MyPageWebPolicy299.providerStatus264().equals("Android API 29 / WebView 80.0.3987.162"),"Android 10 provider distinct");
  WebView.version="user_cookie_value";ck(MyPageWebPolicy299.providerStatus264().endsWith("unknown"),"no malformed provider data");
  WebView.providerThrows=true;ck(MyPageWebPolicy299.providerStatus264().endsWith("unknown"),"provider failure safe");WebView.providerThrows=false;
  WebView.noProvider=true;ck(MyPageWebPolicy299.providerStatus264().endsWith("unknown"),"no provider safe");WebView.noProvider=false;
  int calls=WebView.providerCalls;Build.VERSION.SDK_INT=25;ck(MyPageWebPolicy299.providerStatus264().endsWith("unknown")&&calls==WebView.providerCalls,"no pre26 API call");
  Build.VERSION.SDK_INT=29;
  String n="user_session=fixture-a";
  install(CAM,CAM,n,n,true,true);install(CAM,"https://koken.nicovideo.jp/ticket",n,n,false,true);install(BLOG,BLOG,n,null,false,true);install(INF,INF,n,n,false,true);install(CAM,CAM,n,"user_session=fixture-other",false,false);
  ssl(CAM,true);ssl(CAM+"/script.js",false);ssl(null,false);
  for(int i=1;i<=6;i++)ck(MyPageWebPolicy299.tlsStatus264(i).contains("("+ (i-1)+")"),"TLS enum maps exactly");
  ck(MyPageWebPolicy299.tlsStatus264(-11).contains("HANDSHAKE"),"noncert handshake distinct");
  ck(MyPageWebPolicy299.tlsStatus264(100).contains("unknown"),"unknown code");
  MyPageWebProbe302 pr=new MyPageWebProbe302(100,1000);
  pr.event(1001,u(CAM),u(CAM+"?secret_marker=never_print"),true,null,4,4);
  String report=pr.report(1002,false,false);
  ck(report.contains("SSL_UNTRUSTED (3)")&&!report.contains("secret_marker"),"bounded TLS code diagnostic redaction");
  ck(!MyPageBrowse266.subrequest(u(CAM),u("https://api.koken.nicovideo.jp/v1/lottery/free_fixture"),"POST",Map.of()),"headerless write denied");
  ck(!MyPageBrowse266.subrequest(u(CAM),u("https://api.koken.nicovideo.jp/v1/lottery/free_fixture"),"POST",Map.of("Origin","https://example.net")),"foreign write denied");
  ck(!MyPageBrowse266.subrequest(u(CAM),u("https://api.koken.nicovideo.jp/v1/lottery/paid_fixture"),"POST",Map.of("Origin","https://koken.nicovideo.jp")),"paid write denied");
  ck(!MyPageBrowse266.network(u(CAM),u("https://account.nicovideo.jp/login"),true,"GET"),"account route not opened");
  ck(!MyPageWebPolicy299.requiresSession(u(CAM))&&!MyPageWebPolicy299.requiresSession(u(BLOG))&&MyPageWebPolicy299.requiresSession(u("https://koken.nicovideo.jp/ticket")),"public route and ticket session requirement preserved");
  System.out.println("PASS "+Probe264.n+" actual DEX-derived policy/Install/Guard/diagnostic assertions (host Android doubles)");
 }
}"""
}
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument("material",type=Path);p.add_argument("cache",type=Path);p.add_argument("enjarify",type=Path);a=p.parse_args()
    material,cache,enj=[x.resolve() for x in (a.material,a.cache,a.enjarify)]
    cp=os.pathsep.join(str(x) for x in sorted((cache/"new").glob("*.jar")))
    with tempfile.TemporaryDirectory() as td:
        w=Path(td);sm=w/"smali"
        targets={"Le/e/a/"+n+";" for n in CLASSES}
        def descriptors(d):
            u=lambda p:struct.unpack_from("<I",d,p)[0]
            strings,types,classes=u(60),u(68),u(100)
            names=set()
            for i in range(u(96)):
                pos=u(strings+4*u(types+4*u(classes+32*i)))
                while d[pos]&128:pos+=1
                pos+=1;names.add(d[pos:d.index(0,pos)].decode("ascii"))
            return names
        if zipfile.is_zipfile(material):
            with zipfile.ZipFile(material) as z:
                inputs=["nicoid/material-slider.mpe"] if "nicoid/material-slider.mpe" in z.namelist() else [n for n in z.namelist() if re.fullmatch(r"classes[0-9]*[.]dex",n)]
                rows=[]
                for i,n in enumerate(inputs):
                    b=z.read(n);p=w/(str(i)+".dex");p.write_bytes(b);rows.append((p,targets&descriptors(b)))
        else:
            rows=[(material,targets&descriptors(material.read_bytes()))]
        actual=set()
        for path,selected in rows:
            if not selected:continue
            assert not actual&selected
            actual|=selected;out=w/(path.name+".smali")
            java("-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(selected)),path,"-o",out)
            for f in out.rglob("*.smali"):
                dst=sm/f.relative_to(out);dst.parent.mkdir(parents=True,exist_ok=True);assert not dst.exists();dst.write_bytes(f.read_bytes())
        need={p.name[:-6] for p in sm.rglob("*.smali")};assert need==set(CLASSES) and actual==targets
        java("-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",sm,"-o",w/"slice.dex")
        e=os.environ.copy();e["PYTHONPATH"]=str(enj)
        run("python3","-B","-m","enjarify.main",w/"slice.dex","-o",w/"slice.jar",env=e)
        sources=[]
        for n,s in SRC.items():
            f=w/"src"/n;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s);sources.append(f)
        dest=w/"classes";dest.mkdir()
        java("-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",w/"slice.jar","-d",dest,*sources)
        # Binary actual nested class must be used, not compile-only shell.
        (dest/"e/e/a/MyPageSite299$Install.class").unlink()
        java("-cp",str(dest)+os.pathsep+str(w/"slice.jar"),"e.e.a.Probe264")
if __name__=="__main__":main()
