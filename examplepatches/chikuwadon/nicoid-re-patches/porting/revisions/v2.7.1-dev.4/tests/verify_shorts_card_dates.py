"""Test exact emitted ShortsCard274 timestamp parser, not source text.
Uses existing pinned enjarify/ECJ/Android API jar; no image inputs or new deps.
The Android card rendering/gesture host suite is independent.
"""
from pathlib import Path
from zipfile import ZipFile,is_zipfile
import json,subprocess,sys,tempfile
ROOT=Path(__file__).resolve().parents[4]
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
sys.path.insert(0,str(projector))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
# No Android widget/action method is invoked in the timestamp fixture.
SOURCE=r'''
package e.e.a;
import org.json.JSONObject;
import java.util.TimeZone;
import java.time.Instant;
public final class ShortsDateContract {
 static int checks=0;
 static void ck(Object actual,Object expected){checks++;if(!java.util.Objects.equals(actual,expected))
     throw new AssertionError("timestamp #"+checks+" actual="+actual+" expected="+expected);}
 public static void main(String[] args)throws Exception{
  TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
  String date="2026/12/30 19:38:30";
  ck(ShortsCard274.parse("2026-12-30T10:38:30Z"),date);
  ck(ShortsCard274.parse("2026-12-30T10:38:30.987Z"),date);
  ck(ShortsCard274.parse("2026-12-30T19:38:30+09:00"),date);
  ck(ShortsCard274.parse("2026-12-30T05:38:30-05:00"),date);
  ck(ShortsCard274.parse("2026-12-30T19:38:30"),date);
  ck(ShortsCard274.parse("2026-12-30T19:38:30.125"),date);
  ck(ShortsCard274.parse("2026-12-30T10:38Z"),"2026/12/30 19:38:--");
  ck(ShortsCard274.parse("2026-12-30T19:38"),"2026/12/30 19:38:--");
  ck(ShortsCard274.parse(Long.toString(Instant.parse("2026-12-30T10:38:30Z").getEpochSecond())),date);
  ck(ShortsCard274.parse(Long.toString(Instant.parse("2026-12-30T10:38:30.999Z").toEpochMilli())),date);
  ck(ShortsCard274.parse("2024-02-29T09:01:02+09:00"),"2024/02/29 09:01:02");
  ck(ShortsCard274.parse("2023-02-29T09:01:02+09:00"),null);
  ck(ShortsCard274.parse("2026-12-30"),null);
  ck(ShortsCard274.parse("2026-12-30T25:30:99"),null);
  ck(ShortsCard274.parse("now"),null);
  ck(ShortsCard274.parse(""),null);
  ck(ShortsCard274.parse(null),null);
  JSONObject root=new JSONObject("{\"registeredAt\":\"2026-12-30T19:38:30+09:00\"}");
  JSONObject local=new JSONObject("{\"firstRegisteredAt\":\"2026-12-30T19:38:30+09:00\",\"registeredAt\":\"invalid\"}");
  ck(ShortsCard274.posted(root,local,null),date);
  ck(ShortsCard274.posted(root,new JSONObject(),null),date);
  ck(ShortsCard274.posted(root,new JSONObject("{\"registeredAt\":\"2026-12-30T19:39:22+09:00\"}"),null),"2026/12/30 19:39:22");
  ck(ShortsCard274.posted(null,null,date),date);
  ck(ShortsCard274.posted(new JSONObject(),new JSONObject(),null),null);
  ck(ShortsCard274.posted(new JSONObject(),new JSONObject().put("registeredAt",Instant.parse("2026-12-30T10:38:30Z").toEpochMilli()),null),date);
  System.out.println("PASS "+checks+" exact emitted shorts timestamp/precision/UTC-offset/epoch/provider-precedence cases");
 }
}
'''
# JVM verification requires these Android-bound supertypes even though the
# timestamp code does not call them. Deliberate throw-on-use doubles.
BOUNDARY=r'''
package e.e.a;
import android.view.View;import android.widget.TextView;import android.content.Context;import android.graphics.*;import android.graphics.drawable.Drawable;import android.text.style.ReplacementSpan;
class PanelUi {static int dp(Context c,int n){throw new AssertionError();}static String tr(Context c,String a,String b,String d){throw new AssertionError();}}
class UiStrings {static String translate(String s){throw new AssertionError();}}
class VideoCountRules {static String format(long n){throw new AssertionError();}}
class IconMotion265 {static final int OVERFLOW=35;static Drawable wrap(View v,Drawable d,int role){throw new AssertionError();}}
class ControlChrome270 {
 static class Glyph extends Drawable {final Paint p=null;Glyph(Context c,String s){throw new AssertionError();}
 public void draw(Canvas c){throw new AssertionError();}public void setAlpha(int x){} public void setColorFilter(ColorFilter f){}public int getOpacity(){return 0;}}
}
class VideoCounts {
 static class CountIcon extends ReplacementSpan {CountIcon(int x,int y){throw new AssertionError();}
 public int getSize(Paint p,CharSequence s,int a,int b,Paint.FontMetricsInt fm){throw new AssertionError();}
 public void draw(Canvas c,CharSequence s,int a,int b,float x,int top,int y,int bottom,Paint p){throw new AssertionError();}}
}
'''
with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
    t=Path(t);out=t/'actual';test=t/'test';src=t/'ShortsDateContract.java';src.write_text(SOURCE);boundary=t/'StubBoundary.java';boundary.write_text(BOUNDARY)
    if is_zipfile(candidate):
        with ZipFile(candidate) as z:data=z.read('nicoid/helpers.mpe')
    else:data=candidate.read_bytes()
    names=set()
    for c in DexFile(data).classes:
        n=c.name.decode('ascii')
        if n.split('$')[0]!='e/e/a/ShortsCard274':continue
        c.parseData();p=out/(n+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));names.add(n)
    expected={'e/e/a/ShortsCard274'+suffix for suffix in ('','$Grid','$BottomInk','$Thumbnail')}
    assert names==expected,(names,expected)
    api=cache/'deps/api28.jar'
    subprocess.run(['java','-jar',str(cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',str(out)+':'+str(api),'-d',str(test),str(src),str(boundary)],check=True)
    subprocess.run(['java','-Xmx128m','-cp',':'.join(map(str,[test,out,api])),'e.e.a.ShortsDateContract'],check=True)
