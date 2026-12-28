"""Exercise actual dev15 neutral state owner and registration UI against synthetic View boundary.
No real account writes. Checks semantic distinction (black/white contrast, pressed/selected/disabled,
and unchanged action/glyph accent), rounded mask and padding preservation through bindPlayer.
"""
from reg_layout import types
from reg_epoch import run
types.update({
'android.os.Build':'public class Build{public static class VERSION{public static int SDK_INT=28;}}',
'android.graphics.drawable.ColorDrawable':'public class ColorDrawable extends Drawable{public final int color;public ColorDrawable(int n){color=n;}}',
'android.graphics.drawable.StateListDrawable':'''public class StateListDrawable extends Drawable{
 public final java.util.ArrayList<Drawable> states=new java.util.ArrayList<>(); public final java.util.ArrayList<int[]> specs=new java.util.ArrayList<>();
 public void addState(int[] s,Drawable d){specs.add(s);states.add(d);}
 public Drawable pick(int... actual){
  for(int i=0;i<states.size();i++){boolean ok=true;for(int v:specs.get(i)){boolean has=false;for(int x:actual)if(x==Math.abs(v)){has=true;break;}if(has!=(v>0)){ok=false;break;}}if(ok)return states.get(i);}
  throw new AssertionError("missing default");
 }}''',
'e.e.a.MorphCommand264':'''class MorphCommand264 extends android.graphics.drawable.Drawable {
 final int base,radius; final boolean neutral;
 MorphCommand264(android.content.Context c,int base,int radius){this(c,base,radius,false);}
 MorphCommand264(android.content.Context c,int base,int radius,boolean neutral){this.base=base;this.radius=radius;this.neutral=neutral;}
 }''',
'e.e.a.PressFeedback':'''class PressFeedback{static boolean night;static int neutral(android.content.Context c){return night?0xffffff:0x2a2a2a;}
 static void force(android.view.View v){throw new AssertionError("rectangular overlay");}
 static void apply(android.view.View v){if(v.getForeground()==null&&!(v.getBackground() instanceof android.graphics.drawable.RippleDrawable))v.setForeground(new android.graphics.drawable.Drawable());}}''',
'e.e.a.UiDialogs':'''class UiDialogs{
 static boolean glass;static int color;
 static int accent(android.content.Context c){return color;}
 static int actionTextAccent(android.content.Context c){return color;}
 static boolean glassPref27(android.content.Context c,String s){return glass;}
 static int glassTabSelection36(android.content.Context c,int v){return glass?0x48000000|(v&0xffffff):v;}
 static void actionButton(android.widget.Button b,boolean primary){
  if(primary)throw new AssertionError("Wrong treatment of primary button");b.setTag("nicoid-dialog-action");b.setTextColor(color);b.setMinimumHeight(48);
  b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33000000|(color&0xffffff)),null,PlaylistVisualD2.shape(null,-1,22)));
 }}''',
'e.e.a.PlaylistVisualD2':'''class PlaylistVisualD2{
 static final int FOLDER=10,LIST=9,SEARCH=0;
 static class Glyph extends android.graphics.drawable.Drawable{int kind,color;Glyph(android.content.Context c,int k,int p,int s){kind=k;color=p;}}
 static int surface(android.content.Context c){return PressFeedback.night?0xff202020:0xfff0f0f0;}
 static int ink(int p){return PressFeedback.night?0xffeeeeee:0xff202020;}
 static int mix(int a,int b,int n){
  int out=0xff000000;for(int j=0;j<=16;j+=8)out|=((((a>>>j)&255)*(100-n)+((b>>>j)&255)*n+50)/100)<<j;return out;
 }
 static android.graphics.drawable.GradientDrawable shape(android.content.Context c,int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(color);d.radius=radius;return d;}
 }''',
'e.e.a.RegEpochTest':'''import android.app.Activity;import android.view.View;import android.widget.*;import android.graphics.drawable.*;
public class RegEpochTest {
 static int n;
 static void ck(boolean b){if(!b)throw new AssertionError("check "+(n+1));n++;}
 static int clr(Drawable d){return ((GradientDrawable)d).color;}
 static void gray(int c){ck(((c>>>16)&255)==((c>>>8)&255)&&((c>>>8)&255)==(c&255));}
 public static void main(String[]args){
 for(boolean night:new boolean[]{false,true})for(boolean glass:new boolean[]{false,true})for(int accent:new int[]{0xff51cba3,0xff654abf,0xffd05040}){
  PressFeedback.night=night;UiDialogs.glass=glass;UiDialogs.color=accent;
  Activity host=new Activity();int tone=night?0xffffff:0x2a2a2a;
  Registration265 p=new Registration265(host,true);
  int selected=NeutralHighlight265.selected(host,glass);
  ck((selected>>>24)==(glass?0x48:0xff));gray(selected);
  ck(NeutralHighlight265.color(host,0x33)==(0x33000000|tone));
  // Existing input field focus no longer borrows the action accent.
  EditText e=p.input("Search",false);StateListDrawable field=(StateListDrawable)e.background;
  gray(clr(field.pick(android.R.attr.state_enabled,android.R.attr.state_focused)));
  // Actual row constructor: persistent fill, idle/transient ripple, rounded clip.
  Registration265.Tile tile=p.new Tile();StateListDrawable row=(StateListDrawable)tile.background;
  RippleDrawable active=(RippleDrawable)row.pick(android.R.attr.state_enabled,android.R.attr.state_activated);
  RippleDrawable idle=(RippleDrawable)row.pick(android.R.attr.state_enabled);
  ck(clr(active.content)==selected);ck(idle.content==null);ck(active.color.color==(0x33000000|tone));ck(idle.color.color==active.color.color);ck(((GradientDrawable)idle.mask).radius==12);
  ck(((PlaylistVisualD2.Glyph)tile.folderGlyph).color==accent&&((PlaylistVisualD2.Glyph)tile.playlistGlyph).color==accent);
  // Actual creation button gets secondary white state but same action label/22dp mask.
  Button button=new Button();Registration265.styleCreateButton(button);RippleDrawable btn=(RippleDrawable)button.background;
  ck(button.textColor==accent);ck(btn.color.color==(0x33000000|tone));ck(((GradientDrawable)btn.mask).radius==22&&button.foreground==null);
  // Selected queue layer only opts in new scoped Morph constructor (old caller remains old path).
  MorphCommand264 queue=(MorphCommand264)NeutralHighlight265.action(host,selected,8);ck(queue.neutral&&queue.base==selected&&queue.radius==8);
  ck(!new MorphCommand264(host,selected,8).neutral);
  // Player's persistent ON belongs behind icon/text, with independent transient feedback.
  button.setTextColor(accent);button.setPaddingRelative(3,4,5,6);button.setForeground(new Drawable());
  NeutralHighlight265.player(button,8);RippleDrawable bg=(RippleDrawable)button.background;
  ck(button.foreground==null&&button.textColor==accent);ck(button.left==3&&button.top==4&&button.right==5&&button.bottom==6&&button.relative);
  StateListDrawable faces=(StateListDrawable)bg.content;
  ck(clr(faces.pick(android.R.attr.state_enabled))==0);ck(clr(faces.pick(android.R.attr.state_enabled,android.R.attr.state_selected))==(0x30000000|tone));
  ck(clr(faces.pick(android.R.attr.state_selected))==0);ck(clr(faces.pick(android.R.attr.state_enabled,android.R.attr.state_focused))==0);
  ck(bg.color.color==(0x30000000|tone));ck(((GradientDrawable)bg.mask).radius==8);
  PressFeedback.apply(button);ck(button.foreground==null);
 }
 android.os.Build.VERSION.SDK_INT=22;
 Button legacy=new Button();NeutralHighlight265.player(legacy,8);ck(legacy.background instanceof RippleDrawable);
 android.os.Build.VERSION.SDK_INT=19;ck(NeutralHighlight265.action(new Activity(),0,8) instanceof ColorDrawable);
 System.out.println("NeutralHighlight265 actual theme/action/layout: "+n+" checks passed");
 }}
'''
})
# Extend the shared fake View to make setBackground realistically overwrite padding, so the
# actual production restoration is executed, instead of assuming no platform side effect.
types['android.view.View']=types['android.view.View'].replace('public android.content.Context context;', 'public boolean relative;public android.content.Context context;').replace(
'public void setPaddingRelative(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}',
'''public void setPaddingRelative(int l,int t,int r,int b){relative=true;left=l;top=t;right=r;bottom=b;}
 public void setPadding(int l,int t,int r,int b){relative=false;left=l;top=t;right=r;bottom=b;}
 public boolean isPaddingRelative(){return relative;}
 public int getPaddingStart(){return left;}public int getPaddingEnd(){return right;}public int getPaddingTop(){return top;}public int getPaddingBottom(){return bottom;}public int getPaddingLeft(){return left;}public int getPaddingRight(){return right;}''').replace(
'public void setBackground(android.graphics.drawable.Drawable d){background=d;}',
'public void setBackground(android.graphics.drawable.Drawable d){background=d;setPadding(0,0,0,0);}')
types['android.widget.TextView']=types['android.widget.TextView'].replace('public boolean single,fontPadding=true;', 'public int textColor;public boolean single,fontPadding=true;').replace('public void setTextColor(int n){}','public void setTextColor(int n){textColor=n;}')
if __name__=='__main__':
 import sys
 from pathlib import Path
 run(*(Path(s).resolve() for s in sys.argv[1:]))
