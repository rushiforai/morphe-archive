"""Exercise actual NeutralHighlight265 using isolated platform boundary stubs.
No rendering/device or Android framework implementation claims are made.
"""
import subprocess, tempfile, sys, pathlib
assert len(sys.argv)==3, 'usage: test_neutral16_independent.py NeutralHighlight265.java ecj.jar'
actual=pathlib.Path(sys.argv[1]).resolve()
ecj=pathlib.Path(sys.argv[2]).resolve()
S={
 'android/R':'''public final class R { public static class attr{public static final int state_enabled=0x101009e,state_selected=0x10100a1;} }''',
 'android/content/Context':'''public class Context{public boolean dark,glass;public int panel,accent;public Context(boolean d,boolean g,int p,int a){dark=d;glass=g;panel=p;accent=a;}}''',
 'android/content/res/ColorStateList':'''public final class ColorStateList{public final int color;private ColorStateList(int x){color=x;}public static ColorStateList valueOf(int c){return new ColorStateList(c);}}''',
 'android/graphics/Color':'''public final class Color{ public static final int TRANSPARENT=0,WHITE=-1;}''',
 'android/graphics/drawable/Drawable':'''public class Drawable{public int rgb,radius;public Drawable(int c,int r){rgb=c;radius=r;}public Drawable(){}}''',
 'android/graphics/drawable/ColorDrawable':'''public final class ColorDrawable extends Drawable{public ColorDrawable(int c){super(c,0);}}''',
 'android/graphics/drawable/StateListDrawable':'''public final class StateListDrawable extends Drawable{
   private final java.util.List<int[]> states=new java.util.ArrayList<>();private final java.util.List<Drawable> contents=new java.util.ArrayList<>();
   public void addState(int[] s,Drawable d){states.add(s.clone());contents.add(d);}
   public Drawable resolve(boolean enabled,boolean selected){for(int i=0;i<states.size();i++){
     boolean m=true;for(int v:states.get(i))if((v==android.R.attr.state_enabled&&!enabled)||(v==-android.R.attr.state_enabled&&enabled)||(v==android.R.attr.state_selected&&!selected)||(v==-android.R.attr.state_selected&&selected))m=false;
     if(m)return contents.get(i);
   }throw new AssertionError("missing state");}
 }''',
 'android/graphics/drawable/RippleDrawable':'''public final class RippleDrawable extends Drawable{
   public int color;public final Drawable content,mask;public RippleDrawable(android.content.res.ColorStateList c,Drawable p,Drawable m){color=c.color;content=p;mask=m;}public void setColor(android.content.res.ColorStateList c){color=c.color;}
 }''',
 'android/os/Build':'''public final class Build {public static final class VERSION{public static int SDK_INT;}}''',
 'android/view/View':'''public class View{private final android.content.Context c;public android.graphics.drawable.Drawable background,foreground;public int changes,padChanges;public boolean relative,rtl,reset;int a,t,b,z;
 public View(android.content.Context a){c=a;}public android.content.Context getContext(){return c;}public android.graphics.drawable.Drawable getBackground(){return background;}public void setBackground(android.graphics.drawable.Drawable d){background=d;changes++;if(reset){relative=!relative;a=t=b=z=0;}}
 public boolean isPaddingRelative(){return relative;}public int getPaddingLeft(){return relative&&rtl?b:a;}public int getPaddingRight(){return relative&&rtl?a:b;}
 public int getPaddingStart(){return relative?a:(rtl?b:a);}public int getPaddingEnd(){return relative?b:(rtl?a:b);}public int getPaddingTop(){return t;}public int getPaddingBottom(){return z;}
 public void setPadding(int l,int top,int r,int bot){relative=false;a=l;t=top;b=r;z=bot;padChanges++;}
 public void setPaddingRelative(int start,int top,int end,int bot){relative=true;a=start;t=top;b=end;z=bot;padChanges++;}

 public void setForeground(android.graphics.drawable.Drawable d){if(android.os.Build.VERSION.SDK_INT<23)throw new AssertionError("unguarded API");foreground=d;changes++;}
 }''',
 'e/e/a/IconMotion265':'''final class IconMotion265{static final int AMBIENT=17,COMMENTS=18,LOOP=19;static int role;static int boundRole(android.view.View v){return role;}}''',
 'e/e/a/PressFeedback':'''final class PressFeedback{static int neutral(android.content.Context c){return c.dark?0xffffff:0x2a2a2a;}}''',
 'e/e/a/UiDialogs':'''final class UiDialogs{static int glassTabSelection36(android.content.Context c,int v){return c.glass?(v&0xffffff)|0x48000000:v;}}''',
 'e/e/a/PlaylistVisualD2':'''final class PlaylistVisualD2{
 static int surface(android.content.Context c){return c.panel;}
 static int mix(int a,int b,int w){int out=0xff000000;for(int i=0;i<24;i+=8){int x=(a>>>i)&255,y=(b>>>i)&255;out|=((x*(100-w)+y*w+50)/100)<<i;}return out;}
 static android.graphics.drawable.Drawable shape(android.content.Context c,int v,int r){return new android.graphics.drawable.Drawable(v,r);}
 }''',
 'e/e/a/MorphCommand264':'''final class MorphCommand264 extends android.graphics.drawable.Drawable{final boolean neutral;
 MorphCommand264(android.content.Context c,int f,int r,boolean n){super(f,r);neutral=n;}
 }''',
 'e/e/a/IndependentNeutral':'''import android.graphics.drawable.*;import android.view.View;import android.content.Context;import android.os.Build;
 public final class IndependentNeutral{
 static int n;static void check(boolean v){n++;if(!v)throw new AssertionError("case "+n);}
 static int expected(int bg,int fg){int out=0xff000000;for(int shift:new int[]{0,8,16})out|=Math.round(0.88f*((bg>>>shift)&255)+0.12f*((fg>>>shift)&255))<<shift;return out;}
 public static void main(String[] args){
   for(boolean dark:new boolean[]{false,true})for(boolean glass:new boolean[]{false,true})for(int surface:new int[]{0xff000000,0xff19191b,0xfff1f1f1,0xff32374d,0xffd0babe})for(int accent:new int[]{0xff24cc99,0xff3399ff,0xffff3050,0xffabcdef})for(int api:new int[]{21,22,23,26,28,37})for(boolean rtl:new boolean[]{false,true})for(boolean rel:new boolean[]{false,true})for(boolean reset:new boolean[]{false,true}){
     Context c=new Context(dark,glass,surface,accent);Build.VERSION.SDK_INT=api;
     int tone=dark?0xffffff:0x2a2a2a;
     int actual=NeutralHighlight265.selected(c,glass);
     check(actual==(glass?0x48000000|tone:expected(surface,tone)));
     for(int a:new int[]{0,1,0x30,0x33,0x48,255})check(NeutralHighlight265.color(c,a)==(a<<24|tone));
     View v=new View(c);Drawable old=new Drawable(0xff123456,0),content=new Drawable(0x00123456,22),mask=new Drawable(-1,22);
     v.background=new RippleDrawable(android.content.res.ColorStateList.valueOf(0x3324cc99),content,mask);
     RippleDrawable r=(RippleDrawable)v.background;v.foreground=old;
     NeutralHighlight265.secondary(v);
     check(v.background==r&&v.foreground==old&&r.content==content&&r.mask==mask&&r.color==(0x33000000|tone)&&v.changes==0);
     v.background=old;NeutralHighlight265.secondary(v);check(v.background==old&&v.changes==0);
     v.rtl=rtl;v.reset=reset;if(rel)v.setPaddingRelative(1,2,7,4);else v.setPadding(1,2,7,4);v.padChanges=0;
     NeutralHighlight265.player(v,8);check(v.background instanceof RippleDrawable);
     check(v.isPaddingRelative()==rel&&v.getPaddingTop()==2&&v.getPaddingBottom()==4&&(rel?v.getPaddingStart()==1&&v.getPaddingEnd()==7:v.getPaddingLeft()==1&&v.getPaddingRight()==7));check(v.padChanges==(reset?1:0));
     r=(RippleDrawable)v.background;check(r.mask.radius==8&&r.mask.rgb==-1&&r.color==(0x30000000|tone));
     StateListDrawable states=(StateListDrawable)r.content;
     check(states.resolve(true,false).rgb==0);
     check(states.resolve(true,true).rgb==(0x30000000|tone));
     check(states.resolve(false,false).rgb==0);check(states.resolve(false,true).rgb==0);
     check(states.resolve(true,true).radius==8&&states.resolve(true,false).radius==8);
     check(api>=23?v.foreground==null:v.foreground==old);
     // Real PlayerPanel310.style passes role, but PlayerPanel311.menuGlass later
     // calls feedback -> two-arg player. Both must match, without persistent ON layer
     // only for 17/18/19. A new owner with a different role may be rebound.
     for(int role:new int[]{1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,22}){
       IconMotion265.role=role;
       for(int pass=0;pass<2;pass++){
         if(pass==0)NeutralHighlight265.player(v,8,role);else NeutralHighlight265.player(v,8);
         r=(RippleDrawable)v.background;states=(StateListDrawable)r.content;
         check(states.resolve(true,true).rgb==(role==17||role==18||role==19?0:(0x30000000|tone)));
         check(states.resolve(true,false).rgb==0&&states.resolve(false,true).rgb==0);
         check(r.color==(0x30000000|tone)&&r.mask.rgb==-1&&r.mask.radius==8);
         check(v.isPaddingRelative()==rel&&v.getPaddingTop()==2&&v.getPaddingBottom()==4&&(rel?v.getPaddingStart()==1&&v.getPaddingEnd()==7:v.getPaddingLeft()==1&&v.getPaddingRight()==7));
       }
     }
     IconMotion265.role=0;
     check(NeutralHighlight265.action(c,actual,8) instanceof MorphCommand264);
     MorphCommand264 m=(MorphCommand264)NeutralHighlight265.action(c,actual,8);check(m.neutral&&m.radius==8&&m.rgb==actual);
   }
   Build.VERSION.SDK_INT=20;Context c=new Context(true,true,0xff19191b,0xff24cc99);check(NeutralHighlight265.action(c,0x48ffffff,8) instanceof ColorDrawable);
   System.out.println("PASS independent actual NeutralHighlight265 theme/state/mask/layer contract assertions="+n+" (host platform boundary fixture, no device rendering)");
 }}''',
}
with tempfile.TemporaryDirectory() as td:
 p=pathlib.Path(td); files=[]
 for k,v in S.items():
  f=p/(k+'.java');f.parent.mkdir(parents=True,exist_ok=True)
  pkg=k.rsplit('/',1)[0].replace('/','.');f.write_text('package '+pkg+';\n'+v);files.append(str(f))
 subprocess.run(['java','-XX:-UsePerfData','-jar',str(ecj),'-1.8','-proc:none','-d',str(p/'out'),*files,str(actual)],check=True)
 subprocess.run(['java','-XX:-UsePerfData','-cp',str(p/'out'),'e.e.a.IndependentNeutral'],check=True)
