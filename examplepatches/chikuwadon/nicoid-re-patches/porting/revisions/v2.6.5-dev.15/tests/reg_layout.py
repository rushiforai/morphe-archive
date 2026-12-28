"""Actual dev14 Registration265 layout/controller execution on a minimal Android boundary.
Records production constructor/measure/ripple calls. Synthetic child sizes, no Android renderer.
Arguments mirror reg_epoch.py. No network or account writes.
"""
from reg_retry import types
from reg_epoch import run
types.update({
'android.util.DisplayMetrics':'public class DisplayMetrics{public int heightPixels=1000;}',
'android.content.res.Resources':'public class Resources{public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}',
'android.view.View':'''public class View{
 public static class MeasureSpec{public static final int UNSPECIFIED=0,EXACTLY=0x40000000,AT_MOST=0x80000000;
 public static int getMode(int n){return n&0xc0000000;} public static int getSize(int n){return n&0x3fffffff;}
 public static int makeMeasureSpec(int n,int mode){return n|mode;}}
 public Object tag;public boolean enabled=true;public int visibility,minHeight,left,top,right,bottom;public android.graphics.drawable.Drawable background,foreground;public android.content.Context context;public View(android.content.Context c){context=c;} public android.content.Context getContext(){return context;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public void setTag(Object o){tag=o;}public Object getTag(){return tag;}
 public void setMinimumHeight(int h){minHeight=h;}
 public void setPaddingRelative(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}
 public void setBackgroundTintList(android.content.res.ColorStateList c){}
 public void setBackground(android.graphics.drawable.Drawable d){background=d;}
 public android.graphics.drawable.Drawable getBackground(){return background;}
 public void setForeground(android.graphics.drawable.Drawable d){foreground=d;}
 public android.graphics.drawable.Drawable getForeground(){return foreground;}
 public void setTextDirection(int d){}public void setEnabled(boolean b){enabled=b;}public void setVisibility(int v){visibility=v;}
 public void setImportantForAccessibility(int a){}public boolean isActivated(){return false;} public int getLayoutDirection(){return 0;}
 public void setClickable(boolean b){} public void setFocusable(boolean b){} public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info){}
}''',
'android.view.ViewGroup':'''public class ViewGroup extends View {
 public static class LayoutParams {public LayoutParams(int w,int h){}}
 public ViewGroup(android.content.Context c){super(c);} public void addView(View v){} public void addView(View v,LayoutParams p){}
}''',
'android.widget.TextView':'''public class TextView extends android.view.View{
 public boolean single,fontPadding=true;public int min,max,minTextHeight;public android.text.TextUtils.TruncateAt ellipsize;
 public TextView(android.content.Context c){super(c);} public void setSingleLine(boolean b){single=b;}
 public void setMinLines(int n){min=n;}public void setMaxLines(int n){max=n;}public void setMinHeight(int n){minTextHeight=n;}public void setIncludeFontPadding(boolean b){fontPadding=b;}
 public void setEllipsize(android.text.TextUtils.TruncateAt t){ellipsize=t;}
 public void setGravity(int n){}public void setHint(CharSequence s){}public void setImeOptions(int n){}public void setTextSize(float f){} public void setTextColor(int n){}public void setHintTextColor(int n){}
}''',
'android.widget.LinearLayout':'''public class LinearLayout extends android.view.ViewGroup{
 public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,float f){super(w,h);}}
 public LinearLayout(android.content.Context c){super(c);}public void setGravity(int n){}
}''',
'android.widget.FrameLayout':'''public class FrameLayout extends android.view.ViewGroup{
 public static class LayoutParams extends android.view.ViewGroup.LayoutParams{public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,int g){super(w,h);}}
 public FrameLayout(android.content.Context c){super(c);} public void removeView(android.view.View v){}
}''',
'android.widget.ImageView':'public class ImageView extends android.view.View{public ImageView(android.content.Context c){super(c);}public void setImageDrawable(android.graphics.drawable.Drawable d){}}',
'android.widget.CompoundButton':'public class CompoundButton extends Button{public CompoundButton(){super();}}',
'android.widget.RadioButton':'public class RadioButton extends CompoundButton{public RadioButton(android.content.Context c){}public void setChecked(boolean b){}}',
'android.widget.ListView':'''public class ListView extends android.view.View {
 public int color,desired,measured,lastSpec;
 public ListView(android.content.Context c){super(c);} public void setBackgroundColor(int c){color=c;}
 protected void onMeasure(int w,int h){lastSpec=h;int mode=MeasureSpec.getMode(h),size=MeasureSpec.getSize(h);
 measured=mode==MeasureSpec.EXACTLY?size:mode==MeasureSpec.AT_MOST?Math.min(size,desired):desired;}
}''',
'android.graphics.drawable.RippleDrawable':'public class RippleDrawable extends Drawable{public final Drawable content,mask;public android.content.res.ColorStateList color;public RippleDrawable(android.content.res.ColorStateList c,Drawable d,Drawable m){color=c;content=d;mask=m;} public void setColor(android.content.res.ColorStateList c){color=c;}}',
'android.graphics.drawable.GradientDrawable':'public class GradientDrawable extends Drawable {public int color,radius;public GradientDrawable(int n){color=n;}}',
'e.e.a.PlaylistVisualD2':'''class PlaylistVisualD2{
 static final int FOLDER=10,LIST=9,SEARCH=0;
 static class Glyph extends android.graphics.drawable.Drawable{int kind;Glyph(android.content.Context c,int k,int p,int s){kind=k;}}
 static int surface(android.content.Context c){return 0xff202020;}
 static int ink(int p){return 0xffeeeeee;}
 static int mix(int a,int b,int n){return n==8?0xff303030:n==16?0xff344840:0xff808080;}
 static android.graphics.drawable.GradientDrawable shape(android.content.Context c,int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(color);d.radius=radius;return d;}
 }''',
'e.e.a.PanelUi':'''class PanelUi{
 static int dp(android.content.Context c,int n){return n;}static String tr(android.content.Context c,String ja,String en,String zh){return en;}
 static android.widget.LinearLayout column(android.content.Context c){return new android.widget.LinearLayout(c);}
 static android.widget.TextView text(android.content.Context c,String label,int sp){android.widget.TextView t=new android.widget.TextView(c);t.setPaddingRelative(8,8,8,8);return t;}
 static void tint(android.widget.CompoundButton c){}
}''',
'e.e.a.UiDialogs':'''class UiDialogs{
 static boolean glass; static int actions;
 static int accent(android.content.Context c){return 0xff487661;}static int actionTextAccent(android.content.Context c){return accent(c);}
 static boolean glassPref27(android.content.Context c,String s){return glass;}
 static int glassTabSelection36(android.content.Context c,int v){return glass?0x48000000|(v&0xffffff):v;}
 static void actionButton(android.widget.Button b,boolean primary){
   if(primary)throw new AssertionError("Create should remain secondary");actions++;
   b.setTag("nicoid-dialog-action");b.setMinimumHeight(48);
   b.setBackground(new android.graphics.drawable.RippleDrawable(null,null,PlaylistVisualD2.shape(null,-1,22)));
 }}
''',
'e.e.a.PressFeedback':'''class PressFeedback{static int neutral(android.content.Context c){return 0xffffff;}
 static void force(android.view.View b){throw new AssertionError("Rectangular legacy foreground requested");}
 static void apply(android.view.View v){if(v.getForeground()==null&&!(v.getBackground() instanceof android.graphics.drawable.RippleDrawable))v.setForeground(new android.graphics.drawable.Drawable());}
}''',
'e.e.a.RegEpochTest':'''import android.app.Activity;import android.content.Context;import android.view.View.MeasureSpec;import android.widget.*;import android.graphics.drawable.*;
public class RegEpochTest{
 static int n;
 static void yes(boolean b){if(!b)throw new AssertionError("check "+(n+1));n++;}
 static ListView makeList(Registration265 p)throws Exception{
  for(int i=1;i<=5;i++){Class<?> c=Class.forName("e.e.a.Registration265$"+i);if(!ListView.class.isAssignableFrom(c))continue;
  java.lang.reflect.Constructor<?> ctor=c.getDeclaredConstructor(Registration265.class,Context.class);ctor.setAccessible(true);return (ListView)ctor.newInstance(p,p.c);}throw new AssertionError("missing actual bounded list");
 }
 static void measure(ListView v,int desired,int available,int mode,int expected,int expectedMode)throws Exception{
  v.desired=desired;java.lang.reflect.Method f=v.getClass().getDeclaredMethod("onMeasure",int.class,int.class);f.setAccessible(true);
  f.invoke(v,MeasureSpec.makeMeasureSpec(360,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(available,mode));
  yes(v.measured==expected);yes(MeasureSpec.getMode(v.lastSpec)==expectedMode);
 }
 public static void main(String[] args)throws Exception{
  for(boolean glass:new boolean[]{false,true})for(boolean account:new boolean[]{false,true}){
   UiDialogs.glass=glass;Registration265 p=new Registration265(new Activity(),account);
   Registration265.Tile tile=p.new Tile();
   yes(tile.minHeight==56);yes(tile.name.top==0&&tile.name.bottom==0&&tile.name.left==0&&tile.name.right==0);
   yes(tile.detail.top==2&&tile.detail.bottom==0);yes(tile.name.minTextHeight==0&&tile.detail.minTextHeight==0);
   yes(!tile.name.fontPadding&&!tile.detail.fontPadding&&tile.name.max==2&&tile.detail.max==2);
   yes(((PlaylistVisualD2.Glyph)tile.folderGlyph).kind==PlaylistVisualD2.FOLDER&&((PlaylistVisualD2.Glyph)tile.playlistGlyph).kind==PlaylistVisualD2.LIST);
   Button create=new Button();create.setForeground(new Drawable());Registration265.styleCreateButton(create);
   yes(create.foreground==null&&create.minHeight==48&&!create.single&&create.max==2);yes("nicoid-dialog-action".equals(create.tag));
   yes(((GradientDrawable)((RippleDrawable)create.background).mask).radius==22);
   PressFeedback.apply(create);yes(create.foreground==null);
   ListView list=makeList(p);int cap=account?320:400;
   measure(list,2*56,750,MeasureSpec.AT_MOST,112,MeasureSpec.AT_MOST);
   measure(list,100*56,750,MeasureSpec.AT_MOST,cap,MeasureSpec.AT_MOST);
   measure(list,100*56,92,MeasureSpec.AT_MOST,92,MeasureSpec.AT_MOST);
   measure(list,56,0,MeasureSpec.AT_MOST,0,MeasureSpec.AT_MOST);
   measure(list,56,0,MeasureSpec.UNSPECIFIED,56,MeasureSpec.AT_MOST);
   measure(list,56,75,MeasureSpec.EXACTLY,75,MeasureSpec.EXACTLY);
   list.setBackgroundColor(0xff202020);yes(list.color==(glass?0:0xff202020));
  }
  yes(UiDialogs.actions==4);
  System.out.println("Registration265 actual Tile/action/measure: "+n+" assertions passed (synthetic View boundary)");
 }}
'''
})
if __name__=='__main__':
 import sys
 from pathlib import Path
 run(*(Path(s).resolve() for s in sys.argv[1:]))
