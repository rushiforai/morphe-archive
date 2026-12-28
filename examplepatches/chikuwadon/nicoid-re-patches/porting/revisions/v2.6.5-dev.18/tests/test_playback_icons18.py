#!/usr/bin/env python3
"""Production dev17 helper render-command/lifecycle fixture (not Android pixel/perf tests).
Usage: test_playback_icons.py <ecj.jar> <PlaybackIconShadow265.java> <PlayerOverlayMotion265.java>
"""
import pathlib,sys,tempfile,subprocess
ecj,shadow,overlay=map(lambda s:pathlib.Path(s).resolve(),sys.argv[1:])
files={
'android/R.java':'''package android;public final class R{public static class attr{public static final int state_pressed=1;}}''',
'android/os/Build.java':'''package android.os;public class Build{public static class VERSION{public static int SDK_INT=28;}}''',
'android/content/Context.java':'''package android.content;public class Context{}''',
'android/content/res/Resources.java':'''package android.content.res;public class Resources{public final Metrics m=new Metrics();public Metrics getDisplayMetrics(){return m;}public static class Metrics{public float density=1;}}''',
'android/graphics/Color.java':'''package android.graphics;public class Color{public static final int WHITE=-1,BLACK=0xff000000;}''',
'android/graphics/Rect.java':'''package android.graphics;public class Rect{public int w,h;public Rect(int a,int b){w=a;h=b;}public int width(){return w;}public int height(){return h;}}''',
'android/graphics/Path.java':'''package android.graphics;import java.util.*;public class Path{public enum Direction{CW}public final List<String> ops=new ArrayList<>();public void rewind(){ops.clear();}public void moveTo(float a,float b){ops.add("M"+a+","+b);}public void lineTo(float a,float b){ops.add("L"+a+","+b);}public void close(){ops.add("Z");}public void addRoundRect(float a,float b,float c,float d,float e,float f,Direction g){ops.add("R"+a+","+b+","+c+","+d+","+e+","+f);}}''',
'android/graphics/Paint.java':'''package android.graphics;public class Paint{public enum Style{FILL,STROKE,FILL_AND_STROKE}public enum Join{ROUND,MITER}public Style style=Style.STROKE;public Join join=Join.MITER;public int alpha=255,color,shade;public float radius,dx,dy,width=1.8f;public void clearShadowLayer(){radius=dx=dy=0;shade=0;}public void setShadowLayer(float r,float x,float y,int c){radius=r;dx=x;dy=y;shade=c;}public void setStyle(Style v){style=v;}public void setColor(int v){color=v;}public void setAlpha(int v){alpha=v;}public void setStrokeJoin(Join v){join=v;}public Join getStrokeJoin(){return join;}public void setStrokeWidth(float v){width=v;}public float getStrokeWidth(){return width;}}''',
'android/graphics/Canvas.java':'''package android.graphics;import java.util.*;public class Canvas{public boolean hw=true,fail;public int density=160,depth=1;public final List<Call> calls=new ArrayList<>();public float sx=1,sy=1,tx=0,ty=0;final ArrayList<float[]> stack=new ArrayList<>();public boolean isHardwareAccelerated(){return hw;}public int getDensity(){return density;}public int save(){stack.add(new float[]{sx,sy,tx,ty});return depth++;}public void restoreToCount(int v){while(depth>v){float[] a=stack.remove(stack.size()-1);sx=a[0];sy=a[1];tx=a[2];ty=a[3];depth--;}}public void translate(float x,float y){tx+=sx*x;ty+=sy*y;}public void scale(float a,float b,float c,float d){tx+=sx*c*(1-a);ty+=sy*d*(1-b);sx*=a;sy*=b;}public void drawPath(Path path,Paint p){record("path",p,new float[0],path.ops.toString());}public void drawLine(float a,float b,float c,float d,Paint p){record("line",p,new float[]{a,b,c,d},"");}public void drawArc(float a,float b,float c,float d,float e,float f,boolean g,Paint p){record("arc",p,new float[]{a,b,c,d,e,f},"");}public void drawRoundRect(float a,float b,float c,float d,float e,float f,Paint p){record("rect",p,new float[]{a,b,c,d,e,f},"");}public void drawCircle(float a,float b,float r,Paint p){record("circle",p,new float[]{a,b,r},"");}void record(String name,Paint p,float[] v,String path){if(fail)throw new IllegalStateException("draw");calls.add(new Call(name,p,v,path,sx,sy,tx,ty));}public static class Call{public final String name,path;public final Paint.Style style;public final float radius,dy,width;public final int alpha,shade,color;public final float[] v;public final float sx,sy,tx,ty;Call(String n,Paint p,float[] v,String path,float sx,float sy,float tx,float ty){this.sx=sx;this.sy=sy;this.tx=tx;this.ty=ty;name=n;this.path=path;style=p.style;radius=p.radius;dy=p.dy;width=p.width;alpha=p.alpha;shade=p.shade;color=p.color;this.v=v;}}}''',
'android/graphics/drawable/Drawable.java':'''package android.graphics.drawable;import android.graphics.*;public class Drawable{public Rect bounds=new Rect(48,48);public Rect getBounds(){return bounds;}}''',
'android/view/View.java':'''package android.view;import java.util.*;import android.graphics.*;import android.content.*;import android.content.res.*;public class View{public static final int LAYER_TYPE_NONE=0,LAYER_TYPE_SOFTWARE=1,LAYER_TYPE_HARDWARE=2;public int layer;public boolean attached=true,enabled=true,pressed,selected;public View child;public Object lastTag;public Object getTag(int k){return lastTag;}public void setTag(int k,Object t){if(k==0x7e023335)lastTag=t;}public final List<OnAttachStateChangeListener> ls=new ArrayList<>();public final Resources res=new Resources();public Context getContext(){return new Context();}public Resources getResources(){return res;}public int getLayerType(){return layer;}public void setLayerType(int l,Paint p){layer=l;}public boolean isAttachedToWindow(){return attached;}public boolean isEnabled(){return enabled;}public boolean isPressed(){return pressed;}public boolean isSelected(){return selected;}public View findViewWithTag(Object s){return child;}public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){ls.add(l);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){ls.remove(l);}public void detach(){attached=false;for(OnAttachStateChangeListener l:new ArrayList<>(ls))l.onViewDetachedFromWindow(this);}public void attach(){attached=true;for(OnAttachStateChangeListener l:new ArrayList<>(ls))l.onViewAttachedToWindow(this);}public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}}''',
'e/e/a/Deps.java':'''package e.e.a;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.content.*;import java.lang.ref.*;
class PlayerIcons{static class Icon extends Drawable{String name;Paint paint=new Paint();int ink=Color.WHITE,alpha=255;float scale=.82f;WeakReference<View> owner;Icon(String s,View v){name=s;if(v!=null)owner=new WeakReference<>(v);}View iconOwner(){return owner==null?null:owner.get();}float glyphScale(){return scale;}}}
class AmbientGlyph221{static int draws;static void draw(Canvas c,Paint p,int w,int h,int color){draws++;p.setColor(color);}}
class UiDialogs{static int accent(Context c){return 0xff336699;}}
class FlatUi191{static int fades;static void iconState235(View v,String n){fades++;}}
class MiniGlyph extends Drawable{final String name;MiniGlyph(String n){name=n;}boolean matches(String n,int ink){return n.equals(name);}}
class IconMotion265{static int lastRole,lastValue,starts,stops,wraps,stateCalls,begin,end,lastDown,direction=1;static float frame=1,fraction=1,ex=1,ey=1;static View lastOwner;static void state(View v,int r,int x){lastOwner=v;lastRole=r;lastValue=x;stateCalls++;}static void pressed(View v,int r,boolean b){lastOwner=v;lastRole=r;lastDown=b?1:0;}static int begin(Canvas c,View v,int r,float x,float y,float size){lastRole=r;begin++;return c.save();}static int beginInset(Canvas c,View v,int r,float x,float y,float size,float ax,float ay){ex=ax;ey=ay;return begin(c,v,r,x,y,size);}static void end(Canvas c,int s){end++;if(s>=0)c.restoreToCount(s);}static void stop(View v){stops++;}static Drawable wrap(View v,Drawable d,int r){lastRole=r;wraps++;return new Drawable();}static float motionFrame(View v,int r){return frame;}static int direction(View v,int r){return direction;}static float ease(float f){f=Math.max(0,Math.min(1,f));return f*f*(3-2*f);}static float wave(float f,float delay,float crest){if(f<=delay||f>=1)return 0;float x=(f-delay)/(1-delay);return x<=crest?ease(x/crest):1-ease((x-crest)/(1-crest));}static float castWave(View v,int r,int channel){return channel==0?wave(frame,0,.38f):channel==1?wave(frame,.16f,.48f):wave(frame,0,.18f);}static float strength(View v,int r){float f=frame;if(f<=0||f>=1)return 0;float dip=r==4?.65f:.60f;if(f<=.18f)return -dip*ease(f/.18f);if(f<=.44f)return -dip+(1+dip)*ease((f-.18f)/.26f);if(f<=.73f)return 1-1.18f*ease((f-.44f)/.29f);return -.18f*(1-ease((f-.73f)/.27f));}static float displacement(View v,int r){return strength(v,r)*direction;}static float fraction(View v,int r,int actual){return fraction;}}
''',
'e/e/a/Test.java':'''package e.e.a;import android.graphics.*;import android.graphics.Canvas.Call;import android.graphics.drawable.*;import android.view.*;import android.os.*;
public class Test{
 static int n;
 static void ok(boolean b,String s){n++;if(!b)throw new AssertionError(s);}
 static boolean near(float a,float b){return Math.abs(a-b)<.0001f;}
 static void shadow(){
  Path reusable=new Path();
  for(int sdk:new int[]{26,27,28,34})for(float density:new float[]{1,1.5f,2,3,4})for(float scale:new float[]{.62f,.82f})for(int dp:new int[]{48,64,80})for(int opacity:new int[]{0,64,128,255})for(String z:new String[]{"play","pause"}){
   Build.VERSION.SDK_INT=sdk;View owner=new View();owner.res.m.density=density;PlayerIcons.Icon icon=new PlayerIcons.Icon(z,owner);
   icon.alpha=opacity;icon.scale=scale;icon.bounds=new Rect(Math.round(dp*density),Math.round(dp*density));
   PlaybackIconShadow265.bind(owner,z);Canvas c=new Canvas();c.hw=(owner.layer!=1);
   PlaybackIconShadow265.endpoint(icon,c,reusable);
   ok(c.calls.size()==(opacity==0?0:1),"one glyph");
   ok(icon.paint.radius==0,"paint shadow cleaned");
   if(opacity>0){Call a=c.calls.get(0);float px=Math.min(icon.bounds.w,icon.bounds.h)*scale/24f;
    ok(a.style==Paint.Style.FILL&&a.color==Color.WHITE&&a.alpha==opacity,"white fill");
    ok(near(a.radius*px/density,3)&&near(a.dy*px/density,.5f),"physical radius+offset");
    ok((a.shade>>>24)==(opacity*179+127)/255,"alpha");
    ok(a.path.equals(z.equals("play")?"[M6.0,3.0, L20.0,12.0, L6.0,21.0, Z]":"[R6.0,3.0,10.0,21.0,1.0,1.0, R14.0,3.0,18.0,21.0,1.0,1.0]"),"exact geometry");
    // Existing interpolator supplies the intermediate path; shared shadow renderer
    // must draw exactly that same Path rather than reconstructing either endpoint.
    Path mid=new Path();mid.moveTo(6,3);mid.lineTo(14,5);mid.lineTo(12,18);mid.close();
    c.calls.clear();PlaybackIconShadow265.motion(c,icon.paint,opacity,mid,icon,icon.ink);
    ok(c.calls.size()==1&&c.calls.get(0).path.equals(mid.ops.toString())&&c.calls.get(0).radius==a.radius,"same morph shadow");
   }
   if(sdk<28){ok(owner.layer==1&&owner.ls.size()==1,"legacy dedicated layer");PlaybackIconShadow265.bind(owner,z);ok(owner.ls.size()==1,"single owner listener");owner.detach();ok(owner.layer==0,"detach releases layer");owner.attach();ok(owner.layer==1,"restore attached layer");PlaybackIconShadow265.bind(owner,"info");ok(owner.layer==0&&owner.ls.isEmpty(),"reuse restores original layer");}
   else ok(owner.layer==0&&owner.ls.isEmpty(),"modern unchanged");
  }
  // API26 hardware-only owner: approximation consists of monotonic translucent
  // feathers + one white fill. It neither changes owner's chosen hardware layer
  // nor retains mutated paint width/join and is used only on this rare path.
  Build.VERSION.SDK_INT=26;View v=new View();v.layer=2;PlayerIcons.Icon i=new PlayerIcons.Icon("play",v);PlaybackIconShadow265.bind(v,"play");
  Canvas hw=new Canvas();PlaybackIconShadow265.endpoint(i,hw,reusable);ok(hw.calls.size()==8&&hw.depth==1,"7 feathers+fill");
  int a0=0;float w0=100;for(int k=0;k<7;k++){Call a=hw.calls.get(k);ok(a.color==Color.BLACK&&a.alpha>a0&&a.width<w0,"feather monotonic");a0=a.alpha;w0=a.width;}
  ok(i.paint.join==Paint.Join.MITER&&near(i.paint.width,1.8f)&&i.paint.style==Paint.Style.FILL&&hw.calls.get(7).color==Color.WHITE,"restore paint");
  v.detach();ok(v.layer==2,"explicit layer preserved");PlaybackIconShadow265.bind(v,"other");ok(v.layer==2&&v.ls.isEmpty(),"no override");
  Build.VERSION.SDK_INT=28;i=new PlayerIcons.Icon("play",null);i.ink=0xffccaa88;Canvas c=new Canvas();PlaybackIconShadow265.endpoint(i,c,reusable);ok(c.calls.size()==1&&c.calls.get(0).radius==0&&c.calls.get(0).color==i.ink,"accent outside video unchanged");
  v=new View();i=new PlayerIcons.Icon("pause",v);c=new Canvas();c.fail=true;try{PlaybackIconShadow265.endpoint(i,c,reusable);throw new AssertionError("exception not forwarded");}catch(IllegalStateException e){ok(i.paint.radius==0,"cleanup on drawing failure");}
 }
 static void roles(){
  String[] names={"repeaton","repeatoff","commenton","commentoff","fullscreen","fullscreenoff","fullscreenon","exitfullscreen","popup","headphones","background","volume","muted","mute","cast","prev","next","info","close","commentpost","play","pause","brightness"};
  int[] roles={19,19,18,18,20,20,20,20,4,3,3,23,23,23,16,27,28,29,30,12,0,0,0};
  int[] states={1,0,1,0,0,0,1,1,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0};
  View v=new View();Build.VERSION.SDK_INT=28;
  for(int k=0;k<names.length;k++){
   String name=names[k];PlayerIcons.Icon i=new PlayerIcons.Icon(name,v);int r=roles[k];
   ok(PlayerOverlayMotion265.role(name)==r&&PlayerOverlayMotion265.value(name)==states[k],"semantic mapping "+name);
   int old=IconMotion265.stateCalls;PlayerOverlayMotion265.sync(v,name);
   if(r!=0&&r!=16)ok(IconMotion265.stateCalls==old+1&&IconMotion265.lastRole==r&&IconMotion265.lastValue==states[k],"native state");
   else ok(IconMotion265.stateCalls==old,"no invented state");
   ok(PlayerOverlayMotion265.hasRole(i)==(r!=0),"native stateful");
   if(r!=0){PlayerOverlayMotion265.drawableState(i,new int[]{1});ok(IconMotion265.lastRole==r&&IconMotion265.lastDown==1,"direct press");PlayerOverlayMotion265.drawableState(i,new int[]{});ok(IconMotion265.lastDown==0,"release");}
   Canvas c=new Canvas();old=IconMotion265.begin;PlayerOverlayMotion265.beginIcon(c,i);ok(IconMotion265.begin==old+(r!=0?1:0),"direct drawing seam");
  }
  PlayerOverlayMotion265.legacyFeedback(v,"play");ok("play".equals(v.getTag(0x7e023335)),"preserved native white ripple tag");PlayerOverlayMotion265.legacyFeedback(v,"commenton");ok("commenton".equals(v.getTag(0x7e023335)),"updated actual role tag");ok(FlatUi191.fades==0,"no stacked flashes");PlayerOverlayMotion265.legacyFeedback(v,"other");ok(FlatUi191.fades==1,"preserve unowned");
  for(String name:new String[]{"cast","popup","muted","volume"}){
   PlayerIcons.Icon i=new PlayerIcons.Icon(name,v);Canvas c=new Canvas();
   IconMotion265.frame=1;ok(!PlayerOverlayMotion265.drawSpecial(c,i)&&c.calls.isEmpty(),"unchanged native idle");
   for(float f:new float[]{0,.1f,.25f,.5f,.75f,.99f}){
    IconMotion265.frame=f;IconMotion265.fraction=f;for(int d:new int[]{-1,1}){IconMotion265.direction=d;
     c.calls.clear();ok(PlayerOverlayMotion265.drawSpecial(c,i)&&c.depth==1&&!c.calls.isEmpty(),"bounded role frame "+name);
     if(name.equals("cast"))ok(c.calls.stream().filter(q->q.name.equals("arc")).count()==2&&c.calls.size()==7,"actual cast waves");
     if(name.equals("popup"))ok(c.calls.size()==2&&c.calls.get(1).style==Paint.Style.FILL,"actual popup inner shape");
    }
   }
  }
  Canvas c=new Canvas();Paint p=new Paint();v.selected=true;
  IconMotion265.frame=1;PlayerOverlayMotion265.ambientDraw(c,p,100,100,0xff336699,v,0xff336699);ok(AmbientGlyph221.draws==1&&c.calls.isEmpty(),"ambient idle original");
  IconMotion265.frame=.5f;IconMotion265.fraction=.5f;PlayerOverlayMotion265.ambientDraw(c,p,100,100,0xff336699,v,0xff336699);
  ok(c.calls.size()==5&&c.calls.get(0).color==0xff99b3cc,"actual rays and accent blend");
  for(Call a:c.calls)if(a.name.equals("line"))for(float coord:a.v)ok(coord>=0&&coord<=100,"ambient within owner");
  View root=new View();root.child=v;PlayerOverlayMotion265.castState(root,true);ok(IconMotion265.lastOwner==v&&IconMotion265.lastValue==1,"confirmed connected owner");PlayerOverlayMotion265.castState(root,false);ok(IconMotion265.lastValue==0,"confirmed disconnected owner");
  for(String name:new String[]{"popup","background","close","play","pause"}){Drawable glyph=new MiniGlyph(name);Drawable out=PlayerOverlayMotion265.miniGlyph(v,glyph);ok((out==glyph)==(name.equals("play")||name.equals("pause")),"existing mini play type preserved");}
  Drawable original=new Drawable();ok(PlayerOverlayMotion265.popupReturn(v,original)!=original&&IconMotion265.lastRole==4&&IconMotion265.lastValue==1,"return state");
 }
 static void bounded(Call a,float w,float h){
  float stroke=a.style==Paint.Style.FILL?0:a.width*.5f*Math.max(a.sx,a.sy);
  float x0,y0,x1,y1;float[] v=a.v;
  if(a.name.equals("line")||a.name.equals("rect")){x0=Math.min(v[0],v[2]);x1=Math.max(v[0],v[2]);y0=Math.min(v[1],v[3]);y1=Math.max(v[1],v[3]);}
  else if(a.name.equals("circle")){x0=v[0]-v[2];x1=v[0]+v[2];y0=v[1]-v[2];y1=v[1]+v[2];}
  else if(a.name.equals("arc")){x0=y0=9999;x1=y1=-9999;for(int k=0;k<=64;k++){double q=Math.toRadians(v[4]+v[5]*k/64);float x=(v[0]+v[2])*.5f+(v[2]-v[0])*.5f*(float)Math.cos(q),y=(v[1]+v[3])*.5f+(v[3]-v[1])*.5f*(float)Math.sin(q);x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);}}
  else if(a.name.equals("path")){x0=3;y0=5;x1=12;y1=19;}else throw new AssertionError("unknown call");
  ok(x0*a.sx+a.tx-stroke>=-.015f&&x1*a.sx+a.tx+stroke<=w+.015f&&y0*a.sy+a.ty-stroke>=-.015f&&y1*a.sy+a.ty+stroke<=h+.015f,"safe actual glyph envelope "+a.name);
 }
 static void stronger(){
  View v=new View();Canvas c=new Canvas();
  PlayerIcons.Icon popup=new PlayerIcons.Icon("popup",v);
  IconMotion265.direction=1;IconMotion265.frame=.18f;PlayerOverlayMotion265.drawSpecial(c,popup);
  ok(near(c.calls.get(0).sx,1-.34f*.65f),"reference popup compressed ~78%");
  c.calls.clear();IconMotion265.frame=.44f;PlayerOverlayMotion265.drawSpecial(c,popup);
  ok(near(c.calls.get(0).sx,1.20f),"reference popup overshoot120%");
  ok(c.calls.get(1).sx<c.calls.get(0).sx,"inner window independent scale");
  float openX=c.calls.get(1).tx;c.calls.clear();IconMotion265.direction=-1;PlayerOverlayMotion265.drawSpecial(c,popup);
  ok(c.calls.get(1).tx<openX,"reverse inner movement");
  for(String name:new String[]{"cast","popup","volume","mute","muted"}){
   PlayerIcons.Icon icon=new PlayerIcons.Icon(name,v);boolean wavesDistinct=false,maxWave=false;
   for(int n0=0;n0<101;n0++)for(int d:new int[]{-1,1}){
    IconMotion265.frame=n0/100f;IconMotion265.direction=d;IconMotion265.fraction=n0/100f;
    c.calls.clear();icon.paint.setStyle(Paint.Style.STROKE);boolean active=PlayerOverlayMotion265.drawSpecial(c,icon);
    if(n0==100){ok(!active&&c.calls.isEmpty(),"terminal draws exact native original");continue;}
    ok(active&&c.depth==1&&near(c.sx,1)&&near(c.sy,1),"bounded Canvas restored");
    for(Call a:c.calls)bounded(a,24,24);
    if(name.equals("cast")){Call outer=c.calls.get(4),inner=c.calls.get(5);wavesDistinct|=Math.abs(outer.sx-inner.sx)>.12f;maxWave|=outer.sx>1.23f||inner.sx>1.23f;}
   }
   if(name.equals("cast"))ok(wavesDistinct&&maxWave,"staggered strong cast waves");
  }
  for(int w:new int[]{20,48,100,140})for(int h:new int[]{20,48,100})for(int k=0;k<100;k++)for(int d:new int[]{-1,1}){
   c.calls.clear();Paint p=new Paint();IconMotion265.frame=k/100f;IconMotion265.direction=d;IconMotion265.fraction=k/100f;
   PlayerOverlayMotion265.ambientDraw(c,p,w,h,-1,v,0xff336699);ok(c.calls.size()==5,"all native ambient components");
   for(Call a:c.calls)bounded(a,w,h);
  }
  PlayerIcons.Icon loop=new PlayerIcons.Icon("repeaton",v);c=new Canvas();PlayerOverlayMotion265.beginIcon(c,loop);
  ok(near(IconMotion265.ex,.83f)&&near(IconMotion265.ey,.83f),"actual arrow envelope not full box");
  PlayerOverlayMotion265.beginIcon(c,new PlayerIcons.Icon("commenton",v));
  ok(near(IconMotion265.ex,.75f)&&near(IconMotion265.ey,.83f),"comment original inset");
  PlayerOverlayMotion265.beginIcon(c,new PlayerIcons.Icon("commentoff",v));
  ok(near(IconMotion265.ex,.91f)&&near(IconMotion265.ey,.91f),"comment slash stroke reserved");
 }
 public static void main(String[] x){shadow();roles();stronger();System.out.println("PlaybackIconShadow265 + PlayerOverlayMotion265: "+n+" render-command/lifecycle checks PASS (host only)");}
}'''
}
with tempfile.TemporaryDirectory(prefix='play-icons265-') as d:
 p=pathlib.Path(d)
 for name,body in files.items():
  f=p/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(body)
 subprocess.run(['java','-jar',str(ecj),'-8','-proc:none','-nowarn','-d',str(p/'cls'),*map(str,p.rglob('*.java')),str(shadow),str(overlay)],check=True)
 subprocess.run(['java','-cp',str(p/'cls'),'e.e.a.Test'],check=True)
