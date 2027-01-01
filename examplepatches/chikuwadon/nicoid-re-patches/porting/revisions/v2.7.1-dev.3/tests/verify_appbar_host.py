"""Run the actual emitted app-bar admission/dispatch helper in a tiny JVM boundary.
The Android drawable/view and role dispatch doubles test arguments, noninterference
and lifecycle ownership. Existing actual motion-core tests separately check drawing.
No original stock resource, Robolectric or extra dependency is required.
"""
from pathlib import Path
import json,sys,tempfile,subprocess
from zipfile import ZipFile
ROOT=Path(__file__).resolve().parents[4]
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

# same private-host input validation and projector as the existing runtime tests
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
sys.path.insert(0,str(projector))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options

T={
'android.content.Context':'''
public class Context {
 private final android.content.res.Resources r=new android.content.res.Resources();
 public android.content.res.Resources getResources(){return r;}
}''',
'android.content.ContextWrapper':'''
public class ContextWrapper extends Context {
 protected Context base; public ContextWrapper(Context c){base=c;}
 public Context getBaseContext(){return base;}
}''',
'android.content.res.Resources':'''public class Resources {}''',
'com.sauzask.nicoid.NicoidTopActivity':'''
public class NicoidTopActivity extends android.content.Context {}''',
'android.graphics.Rect':'''
public class Rect {public final int left,top,right,bottom;
 public Rect(int l,int t,int r,int b){left=l;top=t;right=r;bottom=b;}}''',
'android.graphics.ColorFilter':'''public class ColorFilter {}''',
'android.graphics.drawable.Animatable':'''public interface Animatable {}''',
'android.graphics.drawable.RippleDrawable':'''public class RippleDrawable extends Drawable {}''',
'android.graphics.drawable.Drawable':'''
public class Drawable {
 public interface Callback {} public static class ConstantState {
   public Drawable newDrawable(android.content.res.Resources r){return new Drawable();}
 }
 public Callback cb;
 private android.graphics.Rect bounds=new android.graphics.Rect(0,0,0,0);
 private int level=0,alpha=255,layout=0;private int[] state=new int[0];
 private android.graphics.ColorFilter filter;
 public boolean cloneable=true;
 public Callback getCallback(){return cb;}public void setCallback(Callback c){cb=c;}
 public ConstantState getConstantState(){return cloneable?new ConstantState():null;}
 public Drawable mutate(){return this;}
 public android.graphics.Rect getBounds(){return bounds;}public void setBounds(android.graphics.Rect b){bounds=b;}
 public int getLevel(){return level;}public boolean setLevel(int v){level=v;return true;}
 public int[] getState(){return state;}public boolean setState(int[] s){state=s;return true;}
 public int getAlpha(){return alpha;}public void setAlpha(int v){alpha=v;}
 public android.graphics.ColorFilter getColorFilter(){return filter;}public void setColorFilter(android.graphics.ColorFilter f){filter=f;}
 public int getLayoutDirection(){return layout;}public boolean setLayoutDirection(int l){layout=l;return true;}
}''',
'android.view.View':'''
public class View implements android.graphics.drawable.Drawable.Callback {
 private final android.content.Context c;public boolean enabled=true;
 public View(android.content.Context c){this.c=c;}
 public android.content.Context getContext(){return c;}
 public android.content.res.Resources getResources(){return c.getResources();}
 public boolean isEnabled(){return enabled;}
}''',
'android.widget.TextView':'''
public class TextView extends android.view.View{
 public TextView(android.content.Context c){super(c);}
 public android.graphics.drawable.Drawable[] compound=new android.graphics.drawable.Drawable[4];
 public android.graphics.drawable.Drawable[] getCompoundDrawables(){return compound.clone();}
 public void install(android.graphics.drawable.Drawable d){if(compound[0]!=null)compound[0].setCallback(null);compound[0]=d;if(d!=null)d.setCallback(this);}
}''',
'android.widget.ImageView':'''
public class ImageView extends android.view.View{
 public ImageView(android.content.Context c){super(c);}
 public android.graphics.drawable.Drawable art;
 public android.graphics.drawable.Drawable getDrawable(){return art;}
 public void install(android.graphics.drawable.Drawable d){if(art!=null)art.setCallback(null);art=d;if(d!=null)d.setCallback(this);}
}''',
'e.e.a.IconMotion265':'''
import android.graphics.drawable.Drawable;import android.view.View;
public class IconMotion265 extends Drawable implements Drawable.Callback{
 public static final int SEARCH=34,OVERFLOW=35,PRESS=0;
 public static int pulses=0,stops=0,adopts=0,lastRole=0,lastEvent=-1;
 public static View lastOwner;
 public final View bound;public final Drawable base;public final boolean generic=true;
 public static final java.util.Map<View,Integer> roles=new java.util.IdentityHashMap<>();
 IconMotion265(View owner,Drawable art,int r){bound=owner;base=art;roles.put(owner,r);art.setCallback(this);}
 public boolean genericBoundTo(View v){return generic&&v==bound;}
 public static int boundRole(View v){return roles.containsKey(v)?roles.get(v):0;}
 public static void stop(View v){stops++;}
 public static IconMotion265 adopt(View owner,Drawable art,int role){
   adopts++;lastRole=role;lastOwner=owner;
   if(art instanceof IconMotion265)return ((IconMotion265)art).genericBoundTo(owner)?(IconMotion265)art:null;
   return new IconMotion265(owner,art,role);
 }
 public static void pulse(View v,int r,int e){lastOwner=v;lastRole=r;lastEvent=e;pulses++;}
}''',
'e.e.a.ControlChrome270':'''
import android.widget.ImageView;
public class ControlChrome270 {
 public static int binds=0;
 public static boolean bindImage(ImageView owner,int role){
   binds++; android.graphics.drawable.Drawable art=owner.getDrawable();
   if(art==null || art instanceof android.graphics.drawable.Animatable || art instanceof android.graphics.drawable.RippleDrawable)return false;
   IconMotion265 d=IconMotion265.adopt(owner,art,role);if(d==null)return false;
   if(d!=art){owner.install(d);art.setCallback(d);}return true;
 }
}''',
'e.e.a.AppBarContract':'''
import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.widget.*;
public class AppBarContract{
 static int checks=0;
 static void ck(boolean x){checks++;if(!x)throw new AssertionError("contract #"+checks);}
 static class Animated extends Drawable implements Animatable{}
 static class Loop extends ContextWrapper{Loop(){super(null);}public Context getBaseContext(){return this;}}
 public static void main(String[] args){
  Context normal=new Context(),top=new com.sauzask.nicoid.NicoidTopActivity();
  TextView v=new TextView(normal);Drawable d=new Drawable();
  ck(AppBarMotion273.searchIcon(v,d,1)==d);
  ck(AppBarMotion273.searchIcon(v,d,0x5f52)==d);
  ck(AppBarMotion273.searchIcon(v,d,2)==d);ck(IconMotion265.adopts==0);
  for(int id:new int[]{0x7f0f0118,0x7f0f0119}){
   TextView item=new TextView(normal);Drawable raw=new Drawable();Drawable w=AppBarMotion273.searchIcon(item,raw,id);
   ck(w instanceof IconMotion265 && IconMotion265.lastRole==34 && IconMotion265.lastOwner==item);
   ck(raw.getCallback()==w);item.install(w);int prior=IconMotion265.pulses;AppBarMotion273.searchClick(item);
   ck(IconMotion265.pulses==prior+1&&IconMotion265.lastEvent==0&&IconMotion265.lastOwner==item);
   item.enabled=false;AppBarMotion273.searchClick(item);ck(IconMotion265.pulses==prior+1);
   item.enabled=true;int stop=IconMotion265.stops;Drawable other=new Drawable();ck(AppBarMotion273.searchIcon(item,other,2)==other);ck(IconMotion265.stops==stop+1);
   item.install(other);AppBarMotion273.searchClick(item);ck(IconMotion265.pulses==prior+1);
  }
  for(Context c:new Context[]{top,new ContextWrapper(top),new ContextWrapper(new ContextWrapper(top))}){
   ck(AppBarMotion273.searchIcon(new TextView(c),new Drawable(),1) instanceof IconMotion265);
  }
  Context deep=top;for(int i=0;i<16;i++)deep=new ContextWrapper(deep);
  ck(AppBarMotion273.searchIcon(new TextView(deep),d,1)==d);
  ck(AppBarMotion273.searchIcon(new TextView(new Loop()),d,1)==d);
  int adopted=IconMotion265.adopts;
  ck(AppBarMotion273.searchIcon(v,null,0x7f0f0118)==null);
  Drawable animated=new Animated(),ripple=new RippleDrawable();
  ck(AppBarMotion273.searchIcon(v,animated,0x7f0f0118)==animated);
  ck(AppBarMotion273.searchIcon(v,ripple,0x7f0f0119)==ripple);ck(IconMotion265.adopts==adopted);
  TextView a=new TextView(normal),b=new TextView(normal);Drawable raw=new Drawable();
  raw.setBounds(new Rect(3,4,21,22));raw.setLevel(17);raw.setState(new int[]{8});raw.setAlpha(173);raw.setColorFilter(new ColorFilter());raw.setLayoutDirection(1);
  a.install(raw);IconMotion265 first=(IconMotion265)AppBarMotion273.searchIcon(a,raw,0x7f0f0118);
  ck(first.base!=raw);a.install(first);ck(first.base.getCallback()==first && first.getCallback()==a);
  ck(first.base.getBounds().left==3&&first.base.getBounds().bottom==22&&first.base.getLevel()==17&&first.base.getState()[0]==8&&first.base.getAlpha()==173&&first.base.getColorFilter()==raw.getColorFilter()&&first.base.getLayoutDirection()==1);
  // Another owner actively rendering this delegate keeps its callback.
  IconMotion265 second=(IconMotion265)AppBarMotion273.searchIcon(b,first.base,0x7f0f0118);
  ck(second.base!=first.base&&first.base.getCallback()==first&&second.base.getCallback()==second);
  first.base.cloneable=false;ck(AppBarMotion273.searchIcon(b,first.base,0x7f0f0118)==first.base&&first.base.getCallback()==first);
  ImageView over=new ImageView(normal);over.install(new Drawable());
  AppBarMotion273.overflowBind(over);Drawable live=over.getDrawable();ck(live instanceof IconMotion265&&IconMotion265.boundRole(over)==35);
  int before=IconMotion265.pulses;AppBarMotion273.overflowClick(over);ck(over.getDrawable()==live&&IconMotion265.pulses==before+1&&IconMotion265.lastRole==35);
  over.enabled=false;int binds=ControlChrome270.binds;AppBarMotion273.overflowClick(over);ck(IconMotion265.pulses==before+1&&ControlChrome270.binds==binds);
  over.enabled=true;over.install(animated);AppBarMotion273.overflowClick(over);ck(over.getDrawable()==animated&&IconMotion265.pulses==before+1);
  System.out.println("PASS "+checks+" emitted helper admission/clone/dispatch checks (JVM API boundary doubles)");
 }
}'''
}
with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
    work=Path(t);compiled=work/'actual';test=work/'test';src=work/'src'
    with ZipFile(candidate) as z:data=z.read('nicoid/helpers.mpe')
    seen=[]
    for c in DexFile(data).classes:
        n=c.name.decode('ascii')
        if n!='e/e/a/AppBarMotion273':continue
        c.parseData();p=compiled/(n+'.class');p.parent.mkdir(parents=True,exist_ok=True)
        p.write_bytes(writeclass.toClassFile(c,options.NONE));seen.append(n)
    assert seen==['e/e/a/AppBarMotion273'],seen
    files=[]
    for n,body in T.items():
        p=src/(n.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+n.rsplit('.',1)[0]+';\n'+body);files.append(str(p))
    subprocess.run(['java','-jar',str(cache/'deps/ecj.jar'),'-8','-proc:none','-nowarn','-cp',str(compiled),'-d',str(test),*files],check=True)
    subprocess.run(['java','-Xmx128m','-cp',str(test)+':'+str(compiled),'e.e.a.AppBarContract'],check=True)
