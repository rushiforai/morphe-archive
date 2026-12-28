"""Execute the actual new Java helper with a controllable View/Looper/overlay host.
No Android rendering/fps/ART or network claims. No Android SDK needed. Pass --cache <locked ECJ dir>, or omit for a JDK javac."""
from pathlib import Path
import tempfile,subprocess,sys,argparse
S={
'android/os/Looper':'public class Looper {static final Looper MAIN=new Looper();public static boolean worker;public static Looper getMainLooper(){return MAIN;}public static Looper myLooper(){return worker?null:MAIN;}}',
'android/os/Handler':'public class Handler { public Handler(Looper l){} public static java.util.ArrayList<Runnable> q=new java.util.ArrayList<>();public boolean post(Runnable r){q.add(r);return true;}public static void drain(){while(!q.isEmpty())q.remove(0).run();}}',
'android/os/SystemClock':'public class SystemClock {public static long now=100;public static long uptimeMillis(){return now;}}',
'android/content/res/Resources':'public class Resources {final android.util.DisplayMetrics dm=new android.util.DisplayMetrics();public android.util.DisplayMetrics getDisplayMetrics(){return dm;}}',
'android/util/DisplayMetrics':'public class DisplayMetrics {public float density=1;}',
'android/content/Context':'public class Context {}',
'android/text/TextUtils':'public class TextUtils {public static boolean equals(CharSequence a,CharSequence b){return a==null?b==null:b!=null&&a.toString().contentEquals(b);}}',
'android/text/Layout':'public class Layout {public int getLineCount(){return 1;} public int getParagraphDirection(int n){return 1;}public float getLineLeft(int n){return 0;}public float getLineRight(int n){return 26;}}',
'android/graphics/Rect':'public class Rect {public int w,h;public int width(){return w;}public int height(){return h;}}',
'android/graphics/Canvas':'public class Canvas {public int rects,rounds;public void drawRect(float l,float t,float r,float b,Paint p){rects++;}public void drawRoundRect(float l,float t,float r,float b,float rx,float ry,Paint p){rounds++;}}',
'android/graphics/Paint':'public class Paint {public static final int ANTI_ALIAS_FLAG=1;public Paint(int f){}public void setColor(int c){}}',
'android/graphics/Color':'public class Color {public static final int BLACK=0xff000000,WHITE=0xffffffff;public static float luminance(int c){return 1.f;}}',
'android/graphics/ColorFilter':'public class ColorFilter {}',
'android/graphics/PixelFormat':'public class PixelFormat {public static final int TRANSLUCENT=-3;}',
'android/graphics/drawable/Drawable':'''public abstract class Drawable { public long scheduled=-1;final android.graphics.Rect b=new android.graphics.Rect();public void setBounds(int l,int t,int r,int bt){b.w=r-l;b.h=bt-t;}public android.graphics.Rect getBounds(){return b;}public void invalidateSelf(){}public void scheduleSelf(Runnable r,long t){scheduled=t;}public void unscheduleSelf(Runnable r){scheduled=-1;}public abstract void draw(android.graphics.Canvas c);public abstract void setAlpha(int a);public abstract void setColorFilter(android.graphics.ColorFilter f);public abstract int getOpacity();}''',
'android/view/ViewTreeObserver':'''public class ViewTreeObserver {public interface OnGlobalLayoutListener {void onGlobalLayout();}public boolean isAlive(){return true;}public java.util.ArrayList<OnGlobalLayoutListener> subs=new java.util.ArrayList<>();public void addOnGlobalLayoutListener(OnGlobalLayoutListener l){subs.add(l);}public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l){subs.remove(l);}public void layout(){for(OnGlobalLayoutListener l:new java.util.ArrayList<OnGlobalLayoutListener>(subs))l.onGlobalLayout();}}''',
'android/view/ViewOverlay':'''public class ViewOverlay { public java.util.LinkedHashSet<android.graphics.drawable.Drawable> items=new java.util.LinkedHashSet<>();public void add(android.graphics.drawable.Drawable d){items.add(d);}public void remove(android.graphics.drawable.Drawable d){items.remove(d);}}''',
'android/view/View':'''public class View {public static final int VISIBLE=0;final ViewTreeObserver tree=new ViewTreeObserver();public ViewTreeObserver getViewTreeObserver(){return tree;}public boolean visible=true,attached;public int semanticWrites;public float alpha=1;final ViewOverlay overlay=new ViewOverlay();public CharSequence desc;public View child;public int w=124,h=68;public java.util.ArrayList<OnAttachStateChangeListener> al=new java.util.ArrayList<>();public java.util.ArrayList<OnLayoutChangeListener> ll=new java.util.ArrayList<>();public interface OnAttachStateChangeListener {void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);} public interface OnLayoutChangeListener {void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or_,int ob);}
public void attach(){attached=true;for(OnAttachStateChangeListener l:al)l.onViewAttachedToWindow(this);}public void detach(){attached=false;for(OnAttachStateChangeListener l:al)l.onViewDetachedFromWindow(this);}public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){al.add(l);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){al.remove(l);}public void addOnLayoutChangeListener(OnLayoutChangeListener l){ll.add(l);}public void removeOnLayoutChangeListener(OnLayoutChangeListener l){ll.remove(l);}public int getWindowVisibility(){return visible?0:4;}public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return visible;} public float getAlpha(){return alpha;}public int getWidth(){return w;}public int getHeight(){return h;}public android.content.Context getContext(){return null;}public android.content.res.Resources getResources(){return new android.content.res.Resources();}public ViewOverlay getOverlay(){return overlay;}public CharSequence getContentDescription(){return desc;}public void setContentDescription(CharSequence c){semanticWrites++;desc=c;}public View findViewById(int id){return child;} }''',
'android/widget/TextView':'''public class TextView extends android.view.View {public String txt="original";public CharSequence getText(){return txt;}public android.text.Layout getLayout(){return new android.text.Layout();}public int getBaseline(){return 16;}public int getCurrentTextColor(){return 0xff000000;}public int getCompoundPaddingLeft(){return 0;}public int getScrollX(){return 0;}}''',
'e/e/a/UiDialogs':'class UiDialogs {public static int accent(android.content.Context c){return 0xff3377aa;}}',
'e/e/a/PanelUi':'class PanelUi {static String tr(android.content.Context c,String ja,String en,String zh){return en;}}',
'e/e/a/ExpressiveMotion264':'class ExpressiveMotion264 {static boolean ok=true;public static boolean startEnabled(android.view.View v){return ok;}}',
'e/e/a/IndicatorSpec':'''import android.view.*;import android.widget.TextView;import android.os.*;import android.graphics.*;import android.graphics.drawable.Drawable;
public class IndicatorSpec {
static int count;
static void ck(boolean r,String what){count++;if(!r)throw new AssertionError(what);}
static class Row {View root=new View(),art=new View();TextView title=new TextView();Row(String id){root.child=title;root.attach();PlayingRows265.nativeRow(root,art,id);}boolean lit(){return !art.getOverlay().items.isEmpty();}
Drawable mark(){return art.getOverlay().items.iterator().next();}}
public static void main(String[] args){
for(String id:new String[]{"sm9","nm234","so888","ss2","1234"})ck(id.equals(PlayingRows265.id(id)),"id");
for(String bad:new String[]{"","sm","layout42","https://abc/sm2","sm-1","sm1;","sm1x","-1","av80","３５"})ck(PlayingRows265.id(bad)==null,"bad id");
Row a=new Row("sm1"),a2=new Row("sm1"),b=new Row("sm2"),c=new Row("sm3");
PlayingRows265.update("sm1",true);ck(a.lit()&&a2.lit()&&!b.lit()&&!c.lit(),"duplicate only");ck(a.title.desc.toString().equals("original · Playing"),"semantics");
Drawable d=a.mark();Canvas cn=new Canvas();d.draw(cn);ck(cn.rounds==4&&d.scheduled>0,"3 bars plus backdrop");int repeated=a.title.semanticWrites;
PlayingRows265.update("sm1",true);ck(repeated==a.title.semanticWrites,"idempotent state");
PlayingRows265.update("sm1",false);ck(d==a.mark()&&d.scheduled<0&&a.title.desc.toString().endsWith("Paused"),"pause without replacement");cn=new Canvas();d.draw(cn);ck(cn.rounds==3&&d.scheduled<0,"two pause bars");
a.root.visible=false;a.root.getViewTreeObserver().layout();ck(!a.lit()&&a.title.desc==null&&a.art.ll.isEmpty(),"cached hidden root releases visuals");a.root.visible=true;a.root.getViewTreeObserver().layout();ck(a.lit()&&a.title.desc.toString().endsWith("Paused"),"reveal without rebind");
a.root.detach();ck(a.root.getViewTreeObserver().subs.isEmpty()&&!a.lit()&&a.title.desc==null&&a.art.ll.isEmpty(),"detached unregistered");a.root.attach();ck(a.lit()&&a.title.desc.toString().endsWith("Paused"),"reattach");
PlayingRows265.update("sm2",true);ck(!a.lit()&&!a2.lit()&&b.lit()&&c.title.semanticWrites==0,"old+new only");
a.title.desc="renamed";PlayingRows265.bind(a.root,a.art,a.title,"sm2");ck(a.lit()&&a.title.desc.toString().startsWith("renamed"),"recycled row rebind");
PlayingRows265.bind(a.root,a.art,a.title,null);ck(!a.lit()&&a.root.al.isEmpty()&&"renamed".equals(a.title.desc),"unbind restores non-owned description");
b.title.desc="later app description";PlayingRows265.update(null,false);ck(!b.lit()&&"later app description".equals(b.title.desc),"do not clobber owner semantics");
ExpressiveMotion264.ok=false;PlayingRows265.update("sm3",true);cn=new Canvas();c.mark().draw(cn);ck(cn.rounds==4&&c.mark().scheduled<0,"static reduced-motion");
c.art.visible=false;cn=new Canvas();c.mark().draw(cn);ck(cn.rounds==0&&c.mark().scheduled<0,"hidden no draw");
Looper.worker=true;PlayingRows265.update("sm1",true);Looper.worker=false;PlayingRows265.update("sm2",true);Handler.drain();ck(!a2.lit()&&b.lit()&&!c.lit(),"out-of-order worker notification");
Row q=new Row(null);PlayingRows265.bind(q.root,null,q.title,"sm2");ck(q.title.getOverlay().items.size()==1,"text-only queue");
Drawable qd=q.title.getOverlay().items.iterator().next();cn=new Canvas();qd.draw(cn);ck(cn.rects==1&&cn.rounds==0,"no text layout mutations");PlayingRows265.update("sm2",false);cn=new Canvas();qd.draw(cn);ck(cn.rects==2,"distinct pause for text-only");
for(int i=0;i<500;i++){String id=i%2==0?"sm1":"sm2";PlayingRows265.bind(a.root,a.art,a.title,id);PlayingRows265.update(id,true);ck(a.lit()&&a.art.ll.size()==1&&a.root.al.size()==1,"recycle "+i);}
PlayingRows265.update(null,false);ck(!a.lit()&&!a2.lit()&&!b.lit()&&!c.lit()&&q.title.getOverlay().items.isEmpty(),"stop");
System.out.println("OK host state/shape/owner checks="+count+"; no Android rendering/ART measured");
}}'''
}
def main():
    ap=argparse.ArgumentParser()
    ap.add_argument('--cache',type=Path,help='Use locked ECJ compiler in this dir; otherwise use javac on PATH')
    ap.add_argument('--source',type=Path,help='Override path to the actual production Java source')
    args=ap.parse_args()
    lane=Path(__file__).resolve().parents[1]
    prod=args.source or next((p for p in (lane/'src/e/e/a/PlayingRows265.java',lane/'java/e/e/a/PlayingRows265.java') if p.exists()),None)
    if prod is None: raise FileNotFoundError('Run within the revision with production PlayingRows265.java')
    with tempfile.TemporaryDirectory() as tmp:
        t=Path(tmp);paths=[]
        for n,s in S.items():
            file=t/(n+'.java');file.parent.mkdir(parents=True,exist_ok=True)
            file.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';\n'+s);paths.append(str(file))
        cls=t/'cls';cls.mkdir()
        compiler=['java','-jar',str(args.cache.resolve()/'ecj.jar'),'-8','-nowarn'] if args.cache else ['javac','--release','8']
        subprocess.run([*compiler,'-proc:none','-encoding','UTF-8','-d',str(cls),str(prod.resolve()),*paths],check=True)
        subprocess.run(['java','-cp',str(cls),'e.e.a.IndicatorSpec'],check=True)
if __name__=='__main__':main()
