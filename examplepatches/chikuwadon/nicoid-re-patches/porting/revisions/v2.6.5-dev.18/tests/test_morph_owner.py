#!/usr/bin/env python3
"""Actual production owner helper, nested callback topology and curve fixture.
Usage: python test_morph_owner.py <ecj.jar> <PlaybackMorphOwner265.java>
The supplied Android stand-ins model callback/root chain semantics; no device ART claim.
"""
from pathlib import Path
import sys,tempfile,subprocess
ecj,src=[Path(x).resolve() for x in sys.argv[1:]]
files={
"android/R.java":'''package android; public final class R{public static final class id{public static final int mask=16908334;}}''',
"android/animation/TimeInterpolator.java":'''package android.animation;public interface TimeInterpolator{float getInterpolation(float f);}''',
"android/graphics/drawable/Drawable.java":'''package android.graphics.drawable;public class Drawable{public interface Callback{void invalidateDrawable(Drawable d);}private Callback cb; public boolean visible=true;public int invalidations;public void setCallback(Callback c){cb=c;}public Callback getCallback(){return cb;}public boolean isVisible(){return visible;}public void invalidateSelf(){invalidations++;if(cb!=null)cb.invalidateDrawable(this);}}''',
"android/graphics/drawable/LayerDrawable.java":'''package android.graphics.drawable;public class LayerDrawable extends Drawable implements Drawable.Callback{final Drawable[] children;final int[] ids;public LayerDrawable(Drawable... c){children=c;ids=new int[c.length];for(Drawable x:c)if(x!=null)x.setCallback(this);}public int getNumberOfLayers(){return children.length;}public Drawable getDrawable(int i){return children[i];}public int getId(int i){return ids[i];}public void setId(int i,int id){ids[i]=id;}public void replaceStale(int i,Drawable d){children[i]=d;d.setCallback(this);}public void invalidateDrawable(Drawable d){invalidateSelf();}}''',
"android/view/View.java":'''package android.view;import android.graphics.drawable.Drawable;public class View implements Drawable.Callback{private Drawable bg;public boolean enabled=true,shown=true,attached=true;public int redraws;public Drawable last;public boolean isEnabled(){return enabled;}public Drawable getBackground(){return bg;}public void setBackground(Drawable d){if(bg!=null)bg.setCallback(null);bg=d;if(d!=null)d.setCallback(this);}public void invalidateDrawable(Drawable d){redraws++;last=d;}}''',
"android/widget/ImageView.java":'''package android.widget;import android.graphics.drawable.Drawable;import android.view.View;public class ImageView extends View{private Drawable image;public Drawable getDrawable(){return image;}public void setImageDrawable(Drawable d){if(image!=null)image.setCallback(null);image=d;if(d!=null)d.setCallback(this);}}''',
"e/e/a/Stub.java":'''package e.e.a;import android.view.View;import android.graphics.drawable.Drawable;import java.lang.ref.WeakReference;
class PlayerIcons{static class Icon extends Drawable{final String name;WeakReference<View> owner;Icon(String name,View v){this.name=name;owner=v==null?null:new WeakReference<>(v);}}}
class ExpressiveMotion264{static boolean allow=true;static int checks;static boolean enabled(View v){checks++;return allow&&v.shown&&v.attached;}}
class OpaqueGlyph extends Drawable implements Drawable.Callback{final Drawable original;OpaqueGlyph(Drawable d){original=d;d.setCallback(this);}public void invalidateDrawable(Drawable who){invalidateSelf();}}''',
"e/e/a/Test.java":'''package e.e.a;
import android.graphics.drawable.*;import android.view.*;import android.widget.*;import android.animation.TimeInterpolator;
public class Test{
 static int n;
 static void ck(boolean x,String why){n++;if(!x)throw new AssertionError(why);}
 static PlayerIcons.Icon icon(String name,View v){return new PlayerIcons.Icon(name,v);}
 static LayerDrawable ripple(Drawable i,Drawable mask){LayerDrawable layer=new LayerDrawable(i,mask);layer.setId(1,android.R.id.mask);return layer;}
 static void pathAndRebind(){
  View v=new View();PlayerIcons.Icon play=icon("play",v);LayerDrawable r0=ripple(play,icon("pause",v));v.setBackground(r0);
  ck(PlaybackMorphOwner265.previous(v,null,play)==null,"initial baseline");
  ck(PlaybackMorphOwner265.owned(v)&&PlaybackMorphOwner265.samePlayback(v,"play"),"native owned play");
  ck(!PlaybackMorphOwner265.samePlayback(v,"pause"),"new state not same");
  // Exact AmbientCard217.Panel.attach: construct Card then set View background
  // then manually restore prior child's callback cleared by setBackground.
  LayerDrawable card=new LayerDrawable(r0);v.setBackground(card);r0.setCallback(card);
  ck(PlaybackMorphOwner265.chain(play,card),"Card -> ControlRipple -> Icon");
  ck(PlaybackMorphOwner265.owned(v)&&PlaybackMorphOwner265.activeOwner(play)==v,"nested card active");
  PlaybackMorphOwner265.redraw(v,play);
  ck(v.redraws==1&&v.last==card&&play.invalidations==1,"one leaf callback to exact root; no double invalidate");
  PlayerIcons.Icon pause=icon("pause",v);LayerDrawable r1=ripple(pause,new Drawable());v.setBackground(r1);
  ck(PlaybackMorphOwner265.previous(v,card,pause)==play,"transfer from exact previous nested leaf");
  ck(PlaybackMorphOwner265.activeOwner(play)==null&&PlaybackMorphOwner265.activeOwner(pause)==v,"old leaf stale/new leaf active");
  ck(PlaybackMorphOwner265.samePlayback(v,"pause"),"same-goal poll skip");
  LayerDrawable card1=new LayerDrawable(r1);v.setBackground(card1);r1.setCallback(card1);
  ck(PlaybackMorphOwner265.activeOwner(pause)==v,"ambient inserted while active");
  ck(PlaybackMorphOwner265.samePlayback(v,"pause"),"same-goal poll survives ambient wrapper");
  // Intentional callback gap despite exact structural membership: invalidate root
  // directly; prior leaf still in the actual layer, no arbitrary View fallback.
  r1.setCallback(null);int before=v.redraws;PlaybackMorphOwner265.redraw(v,pause);
  ck(v.redraws==before+1&&v.last==card1,"missing link direct root fallback");
  ck(PlaybackMorphOwner265.activeOwner(pause)==v,"structural current leaf");
  PlayerIcons.Icon p2=icon("play",v);LayerDrawable r2=ripple(p2,new Drawable());v.setBackground(r2);
  ck(PlaybackMorphOwner265.previous(v,card1,p2)==pause,"nested old root fallback without callback");
  ck(PlaybackMorphOwner265.activeOwner(p2)==v,"rapid reverse current");
  v.enabled=false;ck(PlaybackMorphOwner265.activeOwner(p2)==null,"disabled owner");
  v.enabled=true;v.attached=false;ck(PlaybackMorphOwner265.activeOwner(p2)==null,"detach stops");
  v.attached=true;v.shown=false;ck(PlaybackMorphOwner265.activeOwner(p2)==null,"hidden stops");
  v.shown=true;p2.visible=false;ck(PlaybackMorphOwner265.activeOwner(p2)==null,"drawable hidden stops");
  p2.visible=true;ExpressiveMotion264.allow=false;ck(PlaybackMorphOwner265.activeOwner(p2)==null,"reduced motion/accessibility stops");
  ExpressiveMotion264.allow=true;
  // Opaque fullscreen wrappers keep final original and delegate callbacks.
  OpaqueGlyph full=new OpaqueGlyph(r2);v.setBackground(full);r2.setCallback(full);
  ck(PlaybackMorphOwner265.activeOwner(p2)==v&&PlaybackMorphOwner265.owned(v),"opaque fullscreen callback chain");
  PlayerIcons.Icon next=icon("pause",v);LayerDrawable r3=ripple(next,new Drawable());v.setBackground(r3);
  ck(PlaybackMorphOwner265.previous(v,full,next)==p2,"fullscreen old leaf transfer despite private original");
  ck(PlaybackMorphOwner265.activeOwner(p2)==null&&PlaybackMorphOwner265.samePlayback(v,"pause"),"no old fullscreen revival");
  // Known layer child replacement with an intentionally stale old callback.
  PlayerIcons.Icon newChild=icon("play",v);r3.replaceStale(0,newChild);
  ck(!PlaybackMorphOwner265.chain(next,r3),"stale callback cannot imply LayerDrawable member");
  ck(PlaybackMorphOwner265.activeOwner(next)==null&&PlaybackMorphOwner265.activeOwner(newChild)==v,"current child identity wins");
  PlayerIcons.Icon top=icon("volume",v);v.setBackground(ripple(top,new Drawable()));
  ck(!PlaybackMorphOwner265.owned(v)&&PlaybackMorphOwner265.previous(v,r3,top)==null,"no attach skip/map for unrelated top role");
 }
 static void otherOwners(){
  View first=new View(),second=new View();PlayerIcons.Icon a=icon("play",first);Drawable r=ripple(a,new Drawable());first.setBackground(r);PlaybackMorphOwner265.previous(first,null,a);
  second.setBackground(r);
  ck(!PlaybackMorphOwner265.owned(second)&&PlaybackMorphOwner265.activeOwner(a)==null,"wrong owner despite drawable reused");
  // In reality View ownership move first removes background. Model it explicitly.
  first.setBackground(null);ck(PlaybackMorphOwner265.activeOwner(a)==null,"retired owner");
  ImageView iv=new ImageView();PlayerIcons.Icon image=icon("play",iv),bg=icon("pause",iv);iv.setBackground(bg);iv.setImageDrawable(image);
  ck(PlaybackMorphOwner265.previous(iv,null,image)==null&&PlaybackMorphOwner265.samePlayback(iv,"play"),"image route selects image not background");
  ck(PlaybackMorphOwner265.activeOwner(bg)==null,"stale background under ImageView");
  PlayerIcons.Icon image2=icon("pause",iv);iv.setImageDrawable(image2);ck(PlaybackMorphOwner265.previous(iv,image,image2)==image,"ImageView transfer");
  View owner=new View();PlayerIcons.Icon mask=icon("play",owner);LayerDrawable onlyMask=ripple(new Drawable(),mask);owner.setBackground(onlyMask);
  ck(!PlaybackMorphOwner265.owned(owner)&&PlaybackMorphOwner265.activeOwner(mask)==null,"mask never considered playback glyph");
  PlayerIcons.Icon orphan=icon("play",owner);LayerDrawable weird=new LayerDrawable(orphan);owner.setBackground(weird);
  // More than MAX_DEPTH actual layers means fail closed.
  for(int i=0;i<10;i++){LayerDrawable wrapper=new LayerDrawable(weird);owner.setBackground(wrapper);weird.setCallback(wrapper);weird=wrapper;}
  ck(PlaybackMorphOwner265.activeOwner(orphan)==null,"bounded depth");
 }
 static void curve(){
  TimeInterpolator i=PlaybackMorphOwner265.curve();float last=-1;int lo=-1,hi=-1;
  for(int ms=0;ms<=340;ms++){
   float f=i.getInterpolation(ms/340f);ck(f>=last&&f>=0&&f<=1,"monotonic bounded morph");last=f;
   if(lo<0&&f>=.10f)lo=ms;if(hi<0&&f>=.90f)hi=ms;
  }
  ck(i.getInterpolation(0)==0&&i.getInterpolation(1)==1&&i.getInterpolation(.5f)==.5f,"exact endpoints and visible midpoint");
  ck(hi-lo>=200&&hi-lo<=215,"10-90% extends beyond one frame: "+(hi-lo)+"ms");
  ck(i.getInterpolation(33.3f/340)<.04f,"not already finished in first 33ms");
  System.out.println("340ms smoothstep 10-90%: "+(hi-lo)+"ms (host math)");
 }
 public static void main(String[] s){pathAndRebind();otherOwners();curve();System.out.println("PlaybackMorphOwner265: "+n+" actual helper topology/clock checks PASS (host only)");}
}'''
}
# A stale View may still reference a drawable now attached to a different View.
# Root callback to an explicit different owner must block old animation and dedup.
files["e/e/a/Test.java"]=files["e/e/a/Test.java"].replace('second.setBackground(r);\n  ck(!PlaybackMorphOwner265.owned(second)&&PlaybackMorphOwner265.activeOwner(a)==null,"wrong owner despite drawable reused");','second.setBackground(r);\n  ck(!PlaybackMorphOwner265.owned(second)&&PlaybackMorphOwner265.activeOwner(a)==null,"wrong owner despite drawable reused");\n  ck(!PlaybackMorphOwner265.owned(first)&&!PlaybackMorphOwner265.samePlayback(first,"play"),"old owner cannot dedup relocated root");\n  View conflict=new View();PlayerIcons.Icon old=icon("play",conflict);LayerDrawable moved=ripple(old,new Drawable());conflict.setBackground(moved);PlaybackMorphOwner265.previous(conflict,null,old);\n  View receiver=new View();receiver.setBackground(moved);PlayerIcons.Icon accepted=icon("pause",conflict);conflict.setBackground(ripple(accepted,new Drawable()));moved.setCallback(receiver);\n  ck(PlaybackMorphOwner265.previous(conflict,moved,accepted)==null,"do not transfer animator across explicit foreign owner");')
with tempfile.TemporaryDirectory(prefix="morph18-") as d:
 p=Path(d)
 for name,body in files.items():
  f=p/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(body)
 subprocess.run(["java","-jar",str(ecj),"-8","-proc:none","-nowarn","-d",str(p/"cls"),*map(str,p.rglob("*.java")),str(src)],check=True)
 subprocess.run(["java","-cp",str(p/"cls"),"e.e.a.Test"],check=True)
