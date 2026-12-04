"""Execute the production article mobile settings helper with Android API doubles."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
HELPER = ROOT / "extensions/adblock/src/main/java/dev/rikunode/adblock/ArticleMobileView.java"
STUBS = {
    "android/content/Context.java": """
package android.content;
import android.content.res.Resources;
public class Context {
 public static final int MODE_PRIVATE=0;
 public int width; public Boolean value; public boolean fail;
 public Resources getResources(){return new Resources(width);}
 public SharedPreferences getSharedPreferences(String name,int mode){
  if(!name.equals("hoshiori_settings"))throw new AssertionError(name);
  return (key,fallback)->{
   if(!key.equals("forceMobileArticleView"))throw new AssertionError(key);
   if(fail)throw new IllegalStateException();
   return value==null?fallback:value;
  };
 }
}
""",
    "android/content/SharedPreferences.java": """
package android.content;
public interface SharedPreferences { boolean getBoolean(String key,boolean fallback); }
""",
    "android/content/res/Configuration.java": """
package android.content.res;
public class Configuration { public int screenWidthDp; }
""",
    "android/content/res/Resources.java": """
package android.content.res;
public class Resources {
 private final Configuration c=new Configuration();
 public Resources(int w){c.screenWidthDp=w;}
 public Configuration getConfiguration(){return c;}
}
""",
    "android/webkit/WebSettings.java": """
package android.webkit;
public class WebSettings {
 public String ua="Mozilla/5.0 (Linux; Android 16; K; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/133.0.6943.137 Mobile Safari/537.36";
 public boolean wide=true, overview=true;
 public int fail=0, calls=0;
 public String getUserAgentString(){return ua;}
 public boolean getUseWideViewPort(){return wide;}
 public boolean getLoadWithOverviewMode(){return overview;}
 private void check(int n){calls++;if(fail==n){fail=0;throw new IllegalStateException();}}
 public void setUserAgentString(String s){ua=s;check(3);}
 public void setUseWideViewPort(boolean b){wide=b;check(1);}
 public void setLoadWithOverviewMode(boolean b){overview=b;check(2);}
}
""",
    "dev/rikunode/adblock/MobileProbe.java": """
package dev.rikunode.adblock;
import android.content.Context;
import android.webkit.WebSettings;
public class MobileProbe {
 static void check(int width, Boolean value, boolean readFail, int setterFail, boolean expected, boolean invalidUa){
  Context c=new Context();c.width=width;c.value=value;c.fail=readFail;
  WebSettings w=new WebSettings();if(invalidUa)w.ua="unknown";String original=w.ua;w.fail=setterFail;
  ArticleMobileView.apply(c,w);
  String mobile="Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Mobile Safari/537.36";
  if(!w.ua.equals(expected?mobile:original)||w.wide==expected||w.overview==expected)
   throw new AssertionError("width="+width+" ua="+w.ua+" wide="+w.wide+" overview="+w.overview);
  if(!expected&&setterFail==0&&w.calls!=0)throw new AssertionError("unexpected mutation");
  System.out.println(width+" "+(expected?"MOBILE":"STOCK")+" "+w.ua);
 }
 public static void main(String[] args){
  check(412,null,false,0,true,false);check(599,true,false,0,true,false);
  check(600,true,false,0,false,false);check(800,true,false,0,false,false);
  check(0,true,false,0,false,false);check(412,false,false,0,false,false);
  check(412,true,true,0,false,false);check(412,true,false,0,false,true);
  for(int i=1;i<=3;i++)check(412,true,false,i,false,false);
  ArticleMobileView.apply(null,null);
 }
}
""",
}

class MobileArticleTests(unittest.TestCase):
    def test_runtime(self):
        jdk = Path(os.environ["JAVA_HOME"]) / "bin" if os.environ.get("JAVA_HOME") else None
        javac = str(jdk / "javac") if jdk else shutil.which("javac")
        java = str(jdk / "java") if jdk else shutil.which("java")
        self.assertTrue(javac and java)
        with tempfile.TemporaryDirectory() as temp:
            d = Path(temp)
            for name, content in STUBS.items():
                p = d / name
                p.parent.mkdir(parents=True, exist_ok=True)
                p.write_text(content, encoding="utf-8")
            subprocess.run([javac, "-encoding", "UTF-8", "-d", temp, str(HELPER),
                            *map(str, d.rglob("*.java"))], check=True)
            lines = subprocess.check_output([java, "-cp", temp, "dev.rikunode.adblock.MobileProbe"], text=True).splitlines()
        self.assertEqual([x.split()[1] for x in lines], ["MOBILE"] * 2 + ["STOCK"] * 9)
        print("MOBILE_PROBE", lines[0])

    def test_hook_and_setting(self):
        patch = (ROOT / "patches/src/main/kotlin/dev/rikunode/hatenabookmark/BlockAdsInAppBrowserPatch.kt").read_text(encoding="utf-8")
        self.assertIn("setupImpl.registerCount != 7", patch)
        self.assertIn("}.addInstructions(37,", patch)
        self.assertLess(patch.index("ArticleMobileView;->apply"), patch.index("if (blockInAppBrowserAds == false) return@execute"))
        ui = (ROOT / "extensions/settings/src/main/java/dev/rikunode/settings/HoshioriSettingsActivity.java").read_text(encoding="utf-8")
        self.assertIn('toggle("記事をスマホ表示に固定", "forceMobileArticleView", true)', ui)
