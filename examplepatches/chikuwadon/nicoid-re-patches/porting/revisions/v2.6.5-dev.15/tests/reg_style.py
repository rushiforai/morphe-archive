"""Exercise dev13 Registration265 production JVM code using minimal non-rendering View model.
Common Glass policy and palette are injected boundary values; not a renderer or real IME/device test.
Usage mirrors reg_epoch.py.
"""
from reg_epoch import types,run
types.update({
'android.content.res.ColorStateList':'public class ColorStateList{public int color; public static ColorStateList valueOf(int n){ColorStateList c=new ColorStateList();c.color=n;return c;}}',
'android.graphics.drawable.Drawable':'public class Drawable {}',
'android.graphics.drawable.GradientDrawable':'public class GradientDrawable extends Drawable {public int color;public GradientDrawable(int n){color=n;}}',
'android.graphics.drawable.StateListDrawable':'public class StateListDrawable extends Drawable {public final java.util.ArrayList<Drawable> states=new java.util.ArrayList<>();public void addState(int[] s,Drawable d){states.add(d);}}',
'android.graphics.drawable.RippleDrawable':'public class RippleDrawable extends Drawable{public final Drawable content,mask;public RippleDrawable(android.content.res.ColorStateList c,Drawable d,Drawable m){content=d;mask=m;}}',
'android.view.View':'public class View{public Object tag;public android.graphics.drawable.Drawable background;public View(android.content.Context c){} public void setTag(Object o){tag=o;} public void setMinimumHeight(int h){} public void setPaddingRelative(int l,int t,int r,int b){} public void setBackgroundTintList(android.content.res.ColorStateList c){} public void setBackground(android.graphics.drawable.Drawable d){background=d;} public void setTextDirection(int d){} }',
'android.widget.TextView':'public class TextView extends android.view.View{ public boolean single;public int min,max; public TextView(android.content.Context c){super(c);} public void setSingleLine(boolean b){single=b;} public void setMinLines(int n){min=n;}public void setMaxLines(int n){max=n;} public void setGravity(int n){} public void setHint(CharSequence s){}public void setImeOptions(int n){}public void setTextSize(float f){} public void setTextColor(int n){} public void setHintTextColor(int n){} }',
'android.widget.EditText':'public class EditText extends TextView{ public int inputType;public EditText(android.content.Context c){super(c);} public void setInputType(int n){inputType=n;}public void setSelectAllOnFocus(boolean b){} }',
# Test actual anonymous ListView subclass to verify both style modes across an attempted recolor.
'android.widget.ListView':'public class ListView extends android.view.View {public int color;public ListView(android.content.Context c){super(c);}public void setBackgroundColor(int c){color=c;}protected void onMeasure(int w,int h){}}',
'e.e.a.PressFeedback':'class PressFeedback{static int neutral(android.content.Context c){return 0xffffff;}}',
'e.e.a.UiDialogs':'''class UiDialogs{static boolean glass;static int calls;
 static int accent(android.content.Context c){return 0xff487661;}
 static int actionTextAccent(android.content.Context c){return accent(c);}
 static boolean glassPref27(android.content.Context c,String s){if(!s.equals("nicoid_glass_choice_dialogs"))throw new AssertionError();return glass;}
 static int glassTabSelection36(android.content.Context c,int v){calls++;return glass?0x48000000|(v&0xffffff):v;}}''',
'e.e.a.PlaylistVisualD2':'''class PlaylistVisualD2{
 static int surface(android.content.Context c){return 0xff202020;}
 static int ink(int p){return 0xffeeeeee;}
 static int mix(int a,int b,int n){return n==8?0xff303030:n==16?0xff344840:0xff808080;}
 static android.graphics.drawable.GradientDrawable shape(android.content.Context c,int color,int radius){if(radius!=12)throw new AssertionError();return new android.graphics.drawable.GradientDrawable(color);}
 }''',
'e.e.a.PanelUi':'class PanelUi{static int dp(android.content.Context c,int n){return n;}static String tr(android.content.Context c,String ja,String en,String zh){return en;}}',
'e.e.a.RegEpochTest':'''import android.app.Activity;import android.content.Context;import android.widget.*;import android.graphics.drawable.*;
public class RegEpochTest{
static int n;
static void yes(boolean b){if(!b)throw new AssertionError("check "+(n+1));n++;}
public static void main(String[] args)throws Exception{
 int modeCount=0;
 for(boolean glass:new boolean[]{false,true}){
 UiDialogs.glass=glass;UiDialogs.calls=0;
 Registration265 p=new Registration265(new Activity(),true);
 EditText search=p.input("Search",false),memo=p.input("Memo",true);
 yes(search.single&&!memo.single);yes(memo.min==2&&memo.max==3);yes((memo.inputType&0x20000)!=0);
 for(EditText e:new EditText[]{search,memo}){
 yes("nicoid-managed-input".equals(e.tag));StateListDrawable state=(StateListDrawable)e.background;yes(state.states.size()==3);
 int idle=((GradientDrawable)state.states.get(2)).color,focused=((GradientDrawable)state.states.get(1)).color,disabled=((GradientDrawable)state.states.get(0)).color;
 yes((idle>>>24)==(glass?0x48:0xff));yes((focused>>>24)==(idle>>>24));yes((disabled>>>24)==(idle>>>24));yes(idle!=focused&&idle!=disabled);
 }
 yes(UiDialogs.calls==(glass?6:0));
 RippleDrawable r=(RippleDrawable)p.rowRipple(0);yes(r.content==null);yes(((GradientDrawable)r.mask).color==-1);
 // Find the real generated owner class, not a duplicate test implementation.
 for(int i=1;i<=5;i++){
 Class<?> c=Class.forName("e.e.a.Registration265$"+i);
 if(!ListView.class.isAssignableFrom(c))continue;
 java.lang.reflect.Constructor<?> ctor=c.getDeclaredConstructor(Registration265.class,Context.class);
 ctor.setAccessible(true);ListView v=(ListView)ctor.newInstance(p,p.c);
 // common UiDialogs.inputs calls this method from each repeated style pass.
 for(int paint:new int[]{0xff111111,0xffffffff,0xff202020}){
  v.setBackgroundColor(paint);yes(v.color==(glass?0:paint));
 }modeCount++;
 }
 }
 yes(modeCount==2);
 System.out.println("Registration265 actual field/ripple and list repaint: "+n+" assertions passed");
}}'''
})
if __name__=='__main__':
 import sys
 from pathlib import Path
 run(*(Path(s).resolve() for s in sys.argv[1:]))
