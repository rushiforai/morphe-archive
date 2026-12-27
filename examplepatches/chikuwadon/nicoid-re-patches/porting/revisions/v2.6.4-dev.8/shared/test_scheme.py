"""Host curve parity and motion policy test against actual baseline and changed DEX definitions."""
from pathlib import Path
import os,subprocess,sys,tempfile
from zipfile import ZipFile
old,new,enjarify,ecj=map(Path,sys.argv[1:])
sys.path.insert(0,str(enjarify))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def bytes_for(path):
    if path.suffix==".dex":return path.read_bytes()
    with ZipFile(path) as z:return z.read("nicoid/helpers.mpe")
STUBS={
'android/view/animation/Interpolator': "public interface Interpolator {float getInterpolation(float x);}",
'android/os/IBinder': 'public interface IBinder {}',
'android/os/Build': "public class Build {public static class VERSION {public static int SDK_INT=26;}}",
'android/os/PowerManager': "public class PowerManager {public boolean save; public int reads; public boolean isPowerSaveMode(){reads++; return save;}}",
'android/animation/ValueAnimator': "public class ValueAnimator {public static boolean enabled=true; public static boolean areAnimatorsEnabled(){if(android.os.Build.VERSION.SDK_INT<26)throw new LinkageError();return enabled;}}",
'android/view/accessibility/AccessibilityManager': "public class AccessibilityManager {public boolean touch;public boolean isTouchExplorationEnabled(){return touch;}}",
 'android/content/ContentResolver': "public class ContentResolver {}",
'android/provider/Settings': "public class Settings {public static class Global {public static final String ANIMATOR_DURATION_SCALE=\"animator_duration_scale\"; public static float scale=1; public static boolean fail; public static float getFloat(android.content.ContentResolver r,String key,float def){if(fail)throw new SecurityException();return scale;}}}",
'android/content/Context': '''public class Context {
 public android.content.ContentResolver getContentResolver(){return new android.content.ContentResolver();}
 public static final String ACCESSIBILITY_SERVICE="accessibility",POWER_SERVICE="power";
 public final android.os.PowerManager pm=new android.os.PowerManager(); public final android.view.accessibility.AccessibilityManager am=new android.view.accessibility.AccessibilityManager();
 public boolean bad; public Object getSystemService(String name){if(bad)throw new IllegalStateException("fixture");return name.equals(POWER_SERVICE)?pm:am;}}''',
'android/view/View': '''public class View implements android.os.IBinder {public static final int VISIBLE=0;
public final android.content.Context c=new android.content.Context();public boolean shown=true,attached=true,window=true;
public android.os.IBinder getWindowToken(){return attached?this:null;}public int getWindowVisibility(){return window?0:8;}
public boolean isShown(){return shown;}public android.content.Context getContext(){return c;}}''',
'e/e/a/SchemeProbe': '''public class SchemeProbe {
public static void main(String[]a){
 android.view.animation.Interpolator[] base={BaselineMotion264.spatial(),BaselineMotion264.effects(),BaselineMotion264.indicator()};
 android.view.animation.Interpolator[] after={ExpressiveMotion264.spatial(),ExpressiveMotion264.effects(),ExpressiveMotion264.indicator()};
 int n=0;
 for(int j=0;j<3;j++)for(int i=-10;i<=1010;i++){
  float x=i*.001f; if(Float.floatToIntBits(base[j].getInterpolation(x))!=Float.floatToIntBits(after[j].getInterpolation(x)))throw new AssertionError("default divergence "+j+" "+x);
  n++;
 }
 android.view.animation.Interpolator[] curves={ExpressiveMotion264.fastSpatial(),ExpressiveMotion264.fastEffects(),ExpressiveMotion264.slowSpatial(),ExpressiveMotion264.slowEffects()};
 for(int j=0;j<4;j++){
  float last=0; if(curves[j].getInterpolation(Float.NaN)!=0||curves[j].getInterpolation(0)!=0||curves[j].getInterpolation(1)!=1)throw new AssertionError("endpoint");
  for(int i=0;i<=1000;i++){
   float v=curves[j].getInterpolation(i*.001f);
   if(!(v>=0&&v<=1.1f)||((j&1)==1&&(v<last||v>1)))throw new AssertionError("curve "+j+" "+v);
   last=v;n++;
  }
 }
 android.view.View v=new android.view.View();
 if(!ExpressiveMotion264.startEnabled(v)||v.c.pm.reads!=1)throw new AssertionError();
 for(int i=0;i<120;i++)if(!ExpressiveMotion264.enabled(v))throw new AssertionError();
 if(v.c.pm.reads!=1)throw new AssertionError("power queried per frame");
 v.c.pm.save=true;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 v.c.pm.save=false;v.c.am.touch=true;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 v.c.am.touch=false;android.animation.ValueAnimator.enabled=false;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 android.animation.ValueAnimator.enabled=true;android.os.Build.VERSION.SDK_INT=25;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 android.os.Build.VERSION.SDK_INT=26;v.window=false;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 v.window=true;v.attached=false;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 v.attached=true;v.c.bad=true;if(ExpressiveMotion264.startEnabled(v))throw new AssertionError();
 v.c.bad=false;
 for(float scale:new float[]{0,.5f,1f,2f,10f,Float.NaN,-1f,Float.POSITIVE_INFINITY}){
   android.provider.Settings.Global.scale=scale;
   long wanted=scale>0&&scale<=10?Math.round(180f*scale):0;
   if(ExpressiveMotion264.duration(v,180)!=wanted)throw new AssertionError("legacy scale "+scale);
 }
 android.provider.Settings.Global.fail=true;if(ExpressiveMotion264.duration(v,180)!=0)throw new AssertionError("invalid scale");
 System.out.println("PASS "+n+" actual projected default/new curve samples; 120 frame checks no power IPC; motion policy cases");
}
}'''
}
with tempfile.TemporaryDirectory() as d:
    cp=Path(d); pkg=cp/"e/e/a";pkg.mkdir(parents=True)
    for name,inp in (("BaselineMotion264",old),("ExpressiveMotion264",new)):
        c,=[c for c in DexFile(bytes_for(inp)).classes if c.name==b"e/e/a/ExpressiveMotion264"];c.parseData()
        b=writeclass.toClassFile(c,options.NONE)
        # Baseline and candidate use different UTF8 lengths; rewrite complete constant-pool literal entry.
        if name!="ExpressiveMotion264":
            # Rewrite UTF8 entries including class and signature self-references.
            import struct
            count=int.from_bytes(b[8:10],'big'); out=bytearray(b[:10]);off=10;i=1
            widths={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}
            while i<count:
                tag=b[off];off+=1;out.append(tag)
                if tag==1:
                    n=int.from_bytes(b[off:off+2],'big');off+=2;x=b[off:off+n].replace(b"e/e/a/ExpressiveMotion264",("e/e/a/"+name).encode());off+=n
                    out+=len(x).to_bytes(2,'big')+x
                else:
                    w=widths[tag];out+=b[off:off+w];off+=w
                    if tag in (5,6):i+=1
                i+=1
            b=bytes(out)+b[off:]
        (pkg/(name+".class")).write_bytes(b)
    sources=[]
    for name,src in STUBS.items():
        p=cp/(name+".java");p.parent.mkdir(parents=True,exist_ok=True);p.write_text("package "+name.rsplit("/",1)[0].replace("/",".")+";\n"+src);sources.append(p)
    java=["java","-XX:-UsePerfData","-XX:ActiveProcessorCount=2","-Xmx200m"]
    subprocess.run([*java,"-jar",str(ecj),"-17","-nowarn","-proc:none","-cp",str(cp),"-d",str(cp),*map(str,sources)],check=True)
    subprocess.run([*java,"-Xverify:all","-cp",str(cp),"e.e.a.SchemeProbe"],check=True)
