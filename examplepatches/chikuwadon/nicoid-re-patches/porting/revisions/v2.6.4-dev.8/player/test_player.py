"""Run the two compiled drawables' logic from the assembled DEX/Morphe bundle/applied APK.
Android callbacks, frame delivery and canvas are intentionally test doubles, not ART/device tests."""
import argparse,zipfile,tempfile,subprocess,sys,re
from pathlib import Path

STUBS={
'android.animation.TimeInterpolator':'public interface TimeInterpolator {}',
'android.view.animation.Interpolator':'public interface Interpolator extends android.animation.TimeInterpolator {}',
'android.view.animation.Animation':'public class Animation { public boolean ended;public long duration;public boolean hasEnded(){return ended;}public void setDuration(long d){duration=d;}public void setInterpolator(Interpolator i){} }',
'android.view.animation.AlphaAnimation':'public class AlphaAnimation extends Animation {public float from,to;public AlphaAnimation(float a,float b){from=a;to=b;}}',
'android.graphics.ColorFilter':'public class ColorFilter {}',
'android.graphics.Rect':'public class Rect {public int x=0,y=0,w=16,h=16;public float exactCenterX(){return x+w/2f;}public float exactCenterY(){return y+h/2f;}public int width(){return w;}public int height(){return h;}}',
'android.graphics.Paint':'public class Paint {public enum Style {FILL,STROKE} public int color,alpha=255;public Style style;public Paint(int flags){}public void setColor(int c){color=c;alpha=c>>>24;}public void setAlpha(int a){alpha=a;}public void setStyle(Style s){style=s;}public void setStrokeWidth(float w){}public ColorFilter setColorFilter(ColorFilter f){return f;}}',
'android.graphics.Path':'public class Path {public int n;public float lo,hi;public void rewind(){n=0;lo=100;hi=-100;}public void close(){}public void moveTo(float x,float y){lineTo(x,y);}public void lineTo(float x,float y){n++;lo=Math.min(lo,Math.min(x,y));hi=Math.max(hi,Math.max(x,y));}}',
'android.graphics.Canvas':'public class Canvas {public float x,y,r;public int count,alpha;public void drawCircle(float x,float y,float r,Paint p){this.x=x;this.y=y;this.r=r;this.alpha=p.alpha;count++;}public void drawPath(Path path,Paint p){if(path.n<3||path.lo<3||path.hi>21)throw new AssertionError("bad path");count++;}}',
'android.graphics.drawable.Drawable':'public class Drawable {public interface Callback {} public Callback cb;public boolean shown=true;public android.graphics.Rect rect=new android.graphics.Rect();public Callback getCallback(){return cb;}public boolean isVisible(){return shown;}public boolean setVisible(boolean b,boolean r){shown=b;return true;}public void invalidateSelf(){}public android.graphics.Rect getBounds(){return rect;}}',
'android.graphics.drawable.LayerDrawable':'public class LayerDrawable extends Drawable implements Drawable.Callback {public Drawable child;public LayerDrawable(Drawable d){child=d;d.cb=this;}public int getNumberOfLayers(){return 1;}public Drawable getDrawable(int i){if(i!=0)throw new AssertionError();return child;}}',
'android.view.View':'public class View implements android.graphics.drawable.Drawable.Callback {public boolean enable=true,low=false;public interface OnTouchListener {} public long duration=160;public Object tag;public android.view.animation.Animation animation;public android.view.animation.Animation getAnimation(){return animation;}public void startAnimation(android.view.animation.Animation a){animation=a;}public void clearAnimation(){animation=null;}public void setTag(int k,Object o){tag=o;}public Object getTag(int k){return tag;}}',
'android.animation.ValueAnimator':'''public class ValueAnimator {public static ValueAnimator latest;public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}public AnimatorUpdateListener l;private boolean active;private float f;public void setFloatValues(float...v){}public void setInterpolator(TimeInterpolator t){}public ValueAnimator setDuration(long d){return this;}public void addUpdateListener(AnimatorUpdateListener l){this.l=l;}public boolean isStarted(){return active;}public void cancel(){active=false;}public void start(){active=true;latest=this;tick(0);}public float getAnimatedFraction(){return f;}public void tick(float f){if(active){this.f=f;l.onAnimationUpdate(this);if(f>=1)active=false;}}}''',
'e.e.a.PlayerIcons':'class PlayerIcons {static class Icon extends android.graphics.drawable.Drawable {String name;PlayerMotion308 motion308;Icon(String n){name=n;}}}',
'e.e.a.ExpressiveMotion264':'class ExpressiveMotion264 {static long duration(android.view.View v,long ms){return v.low||!v.enable?0:v.duration;}static android.view.animation.Interpolator fastEffects(){return null;}static boolean startEnabled(android.view.View v){return v!=null&&v.enable&&!v.low;}static boolean enabled(android.view.View v){return v!=null&&v.enable;}}'
}
def main():
    cli=argparse.ArgumentParser();cli.add_argument('image',type=Path);cli.add_argument('enjarify',type=Path);cli.add_argument('ecj',type=Path);a=cli.parse_args()
    sys.path.insert(0,str(a.enjarify.resolve()))
    from enjarify.parsedex import DexFile
    from enjarify.mutf8 import decode
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    if zipfile.is_zipfile(a.image):
        with zipfile.ZipFile(a.image) as z:
            keys=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
            data=[z.read(k) for k in keys]
    else:data=[a.image.read_bytes()]
    with tempfile.TemporaryDirectory() as td:
        root=Path(td);src=root/'src';dest=root/'out';(dest/'e/e/a').mkdir(parents=True);seen=set()
        for d in data:
            for cl in DexFile(d).classes:
                name=decode(cl.name)
                if name not in ('e/e/a/RoundSeek308','e/e/a/PlayerMotion308','e/e/a/VideoMiniPlayer$Gestures'):continue
                assert name not in seen;seen.add(name);cl.parseData()
                if name.endswith('$Gestures'):
                    # Only the helper methods under test, not unrelated Android gesture dependencies.
                    cl.data.methods=[m for m in cl.data.methods if decode(m.id.name) in ('revealChrome308','clearReveal308')]
                    assert len(cl.data.methods)==2
                    cl.data.fields=[]
                (dest/(name+'.class')).write_bytes(writeclass.toClassFile(cl,options.NONE))
        assert len(seen)==3
        for n,b in STUBS.items():
            f=src/(n.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('.',1)[0]+';\n'+b)
        subprocess.run(['java','-jar',str(a.ecj),'-8','-nowarn','-proc:none','-cp',str(dest),'-d',str(dest),*[str(f) for f in src.rglob('*.java')],str(Path(__file__).with_name('PlayerProbe.java'))],check=True)
        subprocess.run(['java','-Xverify:all','-cp',str(dest),'e.e.a.PlayerProbe'],check=True)
if __name__=='__main__':main()
