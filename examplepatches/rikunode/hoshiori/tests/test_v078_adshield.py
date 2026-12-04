"""Exercise production filtering and navigation with minimal Android API doubles."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
HELPER = ROOT / "extensions/adblock/src/main/java/dev/rikunode/adblock/AdBlockHelper.java"
STUBS = {
"android/content/Context.java": """
package android.content;
public class Context {
 public static final int MODE_PRIVATE=0;
 public boolean enabled=true, fail=false;
 public Context getApplicationContext(){return this;}
 public java.io.File getFilesDir(){return new java.io.File(".");}
 public SharedPreferences getSharedPreferences(String n,int m){
  if(fail)throw new IllegalStateException();
  return (k,d)->enabled;
 }
}
""",
"android/content/SharedPreferences.java": """
package android.content;
public interface SharedPreferences {
 boolean getBoolean(String k,boolean d);
 default long getLong(String k,long d){return d;}
 default String getString(String k,String d){return d;}
 default Editor edit(){return null;}
 interface Editor {Editor putLong(String k,long v);Editor putString(String k,String v);void apply();}
}
""",
"android/net/Uri.java": """
package android.net;
public class Uri {
 private final java.net.URI uri;
 public Uri(String s){uri=java.net.URI.create(s);}
 public String getHost(){return uri.getHost();}
 public String getScheme(){return uri.getScheme();}
}
""",
"android/util/AtomicFile.java": """
package android.util;
public class AtomicFile {
 public AtomicFile(java.io.File f){}
 public java.io.FileOutputStream startWrite(){throw new AssertionError();}
 public void finishWrite(java.io.FileOutputStream o){}
 public void failWrite(java.io.FileOutputStream o){}
}
""",
"android/webkit/WebView.java": """
package android.webkit;
public class WebView {
 public final android.content.Context context=new android.content.Context();
 public android.content.Context getContext(){return context;}
 public void evaluateJavascript(String s,Object callback){}
}
""",
"android/webkit/WebResourceRequest.java": """
package android.webkit;
public interface WebResourceRequest {boolean isForMainFrame();android.net.Uri getUrl();}
""",
"android/webkit/WebResourceResponse.java": """
package android.webkit;
public class WebResourceResponse {public WebResourceResponse(String m,String e,java.io.InputStream i){}}
""",
"org/json/JSONArray.java": """
package org.json;
public class JSONArray {public int length(){return 0;}public String getString(int i){return null;}}
""",
"org/json/JSONObject.java": """
package org.json;
public class JSONObject {
 public JSONObject(String s){} public static String quote(String s){return s;}
 public int getInt(String k){return 0;}public String getString(String k){return null;}
 public JSONArray getJSONArray(String k){return null;}
}
""",
"dev/rikunode/adblock/XAppPromptCss.java": """
package dev.rikunode.adblock;
class XAppPromptCss {static void inject(android.webkit.WebView w){}}
""",
"dev/rikunode/adblock/Probe.java": """
package dev.rikunode.adblock;
import android.webkit.*;
import android.net.Uri;
import java.util.*;
import java.lang.reflect.*;
import java.nio.file.*;
public class Probe {
 static String[] family={"html-load.com","html-load.cc","css-load.com","js-load.com","js-loader.com","content-load.com","content-loader.com","img-load.com","fs-loader.com"};
 static WebResourceRequest req(String url,boolean main){return new WebResourceRequest(){
  public boolean isForMainFrame(){return main;} public Uri getUrl(){return new Uri(url);}
 };}
 static void check(boolean v,String m){if(!v)throw new AssertionError(m);}
 static boolean blocked(WebView w,String h){return AdBlockHelper.intercept(w,req("https://"+h+"/loader.js",false),false)!=null;}
 static Field field(String n)throws Exception{Field f=AdBlockHelper.class.getDeclaredField(n);f.setAccessible(true);return f;}
 static void scenario(Set<String> hosts,Set<String> exceptions,String name)throws Exception{
  Class<?> rules=Class.forName("dev.rikunode.adblock.AdBlockHelper$Rules");
  Constructor<?> c=rules.getDeclaredConstructor(Set.class,Set.class,String.class);c.setAccessible(true);
  Method merge=AdBlockHelper.class.getDeclaredMethod("withSeed",rules);merge.setAccessible(true);
  field("active").set(null,merge.invoke(null,c.newInstance(hosts,exceptions,"")));
  WebView w=new WebView();
  int n=0;
  for(String h:family)for(String prefix:new String[]{"","fb.","12.s."}){
   check(!blocked(w,prefix+h),name+" "+prefix+h);n++;
  }
  check(blocked(w,"doubleclick.net"),name+" seed blocked");
  check(AdBlockHelper.intercept(w,req("https://doubleclick.net/",true),false)==null,"main request");
  for(String h:new String[]{"example-load.com","fake-html-load.com","html-load.com.example.org"})
   if(hosts.contains(h)&&!exceptions.contains(h))check(blocked(w,h),name+" "+h);
  System.out.println(name+" "+n+" allowed, normal seed blocked");
 }
 public static void main(String[] args)throws Exception{
  ((java.util.concurrent.atomic.AtomicBoolean)field("STARTED").get(null)).set(true);
  scenario(new HashSet<>(),new HashSet<>(),"SEED");
  Set<String> old=new HashSet<>(Arrays.asList("example-load.com","fake-html-load.com","html-load.com.example.org"));
  for(String h:family)for(String prefix:new String[]{"","fb.","12.s."})old.add(prefix+h);
  scenario(old,new HashSet<>(),"ALL_BLOCKED_CACHE");
  if(args.length==2)scenario(new HashSet<>(Files.readAllLines(Path.of(args[0]))),new HashSet<>(Files.readAllLines(Path.of(args[1]))),"REAL_SNAPSHOT");
  WebView w=new WebView();
  for(String u:new String[]{"https://report.error-report.com/modal?url=abc","http://REPORT.ERROR-REPORT.COM./modal"})
   check(AdBlockHelper.blockReportNavigation(w,req(u,true)),u);
  for(String u:new String[]{"https://natalie.mu/owarai/news/700921","https://newsdig.tbs.co.jp/articles/-/3127176","https://x.com/i/flow/login","https://report.error-report.com.example.org/","https://fake-report.error-report.com/","https://error-report.com/","https://report.error-report.com@ordinary.example/","file://report.error-report.com/foo"})
   check(!AdBlockHelper.blockReportNavigation(w,req(u,true)),u);
  check(!AdBlockHelper.blockReportNavigation(w,req("https://report.error-report.com/modal",false)),"iframe");
  w.context.enabled=false;
  check(!AdBlockHelper.blockReportNavigation(w,req("https://report.error-report.com/modal",true)),"OFF");
  w.context.fail=true;
  check(!AdBlockHelper.blockReportNavigation(w,req("https://report.error-report.com/modal",true)),"fail open");
  check(!AdBlockHelper.blockReportNavigation(null,null),"null");
  System.out.println("NAVIGATION_PASS");
 }
}
"""
}

class AdShieldRuntimeTests(unittest.TestCase):
    def test_runtime(self):
        jdk = Path(os.environ["JAVA_HOME"]) / "bin" if os.environ.get("JAVA_HOME") else None
        javac = str(jdk / "javac") if jdk else shutil.which("javac")
        java = str(jdk / "java") if jdk else shutil.which("java")
        with tempfile.TemporaryDirectory() as temp:
            d = Path(temp)
            for name, content in STUBS.items():
                p = d / name
                p.parent.mkdir(parents=True, exist_ok=True)
                p.write_text(content, encoding="utf-8")
            subprocess.run([javac, "-encoding", "UTF-8", "-d", temp, str(HELPER), *map(str,d.rglob("*.java"))],check=True)
            args = [java,"-cp",temp,"dev.rikunode.adblock.Probe"]
            if os.environ.get("HOSHIORI_SNAPSHOT_HOSTS"):
                args += [os.environ["HOSHIORI_SNAPSHOT_HOSTS"],os.environ["HOSHIORI_SNAPSHOT_EXCEPTIONS"]]
            result = subprocess.check_output(args,text=True)
        self.assertIn("SEED 27 allowed",result)
        self.assertIn("ALL_BLOCKED_CACHE 27 allowed",result)
        self.assertIn("NAVIGATION_PASS",result)
        print(result.strip())
