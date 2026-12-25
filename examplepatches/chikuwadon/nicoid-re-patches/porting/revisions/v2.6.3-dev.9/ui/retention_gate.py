#!/usr/bin/env python3
"""Run actual selection methods from old/new DEX with minimal Android view fixtures.
The footer/parent mock follows real SelectionUi191.footer (stores callbacks in view).
No network, actual device simulation, or timing claim. Expected negative control = old.
"""
import argparse, os, pathlib, re, subprocess, shutil
P=pathlib.Path
ap=argparse.ArgumentParser()
ap.add_argument('old_smali',type=P)
ap.add_argument('new_smali',type=P)
ap.add_argument('tools',type=P)
ap.add_argument('enjarify',type=P)
ap.add_argument('out',type=P)
ap.add_argument('--ecj',type=P,help='ECJ compiler jar (default: sibling deps/ecj.jar next to smali tools)')
a=ap.parse_args()
a.ecj=a.ecj or (a.tools.parent/'deps/ecj.jar')
a.out.mkdir(parents=True,exist_ok=True)
sources={
 'android/content/Context.java':'package android.content; public class Context {}',
 'android/app/Activity.java':'package android.app; public class Activity extends android.content.Context {public int invalidated; public Object owned; public void invalidateOptionsMenu(){invalidated++;}}',
 'android/view/ViewParent.java':'package android.view; public interface ViewParent {}',
 'android/view/View.java':'''package android.view; import android.content.Context; public class View {
 public final Context c; public int id=-1,vis; public ViewGroup parent; public ViewGroup.LayoutParams lp=new ViewGroup.LayoutParams(-1,-2);
 public View(Context c){this.c=c;} public ViewParent getParent(){return parent;} public int getId(){return id;} public void setVisibility(int v){vis=v;} public int getVisibility(){return vis;} public View findViewById(int v){return v==id?this:null;} public ViewGroup.LayoutParams getLayoutParams(){return lp;} public void setLayoutParams(ViewGroup.LayoutParams p){lp=p;}
 }''',
 'android/view/ViewGroup.java':'''package android.view; import android.content.Context; import java.util.*;
 public class ViewGroup extends View implements ViewParent {
 public static class LayoutParams {public int width,height;public LayoutParams(int w,int h){width=w;height=h;}}
 public final ArrayList<View> children=new ArrayList<>(); public ViewGroup(Context c){super(c);}
 public int indexOfChild(View v){return children.indexOf(v);} public int getChildCount(){return children.size();}
 public View getChildAt(int i){return i>=0&&i<children.size()?children.get(i):null;}
 public void addView(View v,LayoutParams p){addView(v,children.size(),p);} public void addView(View v,int i,LayoutParams p){children.add(i,v);v.parent=this;v.lp=p;}
 public void removeView(View v){children.remove(v);v.parent=null;} public void removeAllViews(){for(View v:children)v.parent=null;children.clear();}
 @Override public View findViewById(int i){if(i==id)return this;for(View v:children){View r=v.findViewById(i);if(r!=null)return r;}return null;}
 }''',
 'android/widget/LinearLayout.java':'''package android.widget; import android.content.Context;import android.view.ViewGroup;
 public class LinearLayout extends ViewGroup {public LinearLayout(Context c){super(c);}
 public static class LayoutParams extends ViewGroup.LayoutParams {public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,float f){super(w,h);}}
 }''',
 'android/widget/ListView.java':'package android.widget; public class ListView extends android.view.View {public ListView(android.content.Context c){super(c);}}',
 'android/widget/TextView.java':'package android.widget; public class TextView extends android.view.View {public String text; public TextView(android.content.Context c){super(c);}public void setGravity(int g){} public void setTextSize(float f){}}',
 'android/widget/BaseAdapter.java':'package android.widget; public class BaseAdapter {public int notified; public void notifyDataSetChanged(){notified++;}}',
 'android/util/Log.java':'package android.util; public class Log {public static int w(String a,String b,Throwable t){throw new AssertionError(b,t);}}',
 'e/e/a/PanelUi.java':'package e.e.a; import android.content.Context;import android.widget.*;class PanelUi {static LinearLayout column(Context c){return new LinearLayout(c);}static TextView text(Context c,String s,int z){TextView v=new TextView(c);v.text=s;return v;}static String tr(Context c,String a,String b,String d){return b;}}',
 'e/e/a/SelectionUi191.java':'''package e.e.a; import android.content.Context;import android.widget.*;import android.view.*;
 class SelectionUi191 {static class Footer extends LinearLayout {final Runnable delete,done;int count=-1;Footer(Context c,Runnable a,Runnable b){super(c);delete=a;done=b;}}
 static Footer footerConcrete(Context c,Runnable a,Runnable b){return new Footer(c,a,b);} static LinearLayout footer(Context c,Runnable a,Runnable b){return footerConcrete(c,a,b);}
 static View headerView(TextView t){return t.getParent() instanceof SelectionD4.Header?(View)t.getParent():t;} static void enabled(LinearLayout l,int n){if(l!=null)((Footer)l).count=n;}}
 ''',
 'e/e/a/SelectionD4.java':'''package e.e.a; import android.widget.*;import android.view.*;class SelectionD4{
 static class Header extends LinearLayout {final Runnable all,clear; Header(TextView t,Runnable a,Runnable b){super(t.c);all=a;clear=b;addView(t,new LayoutParams(-1,-2));}}
 static Header nativeHeader(TextView t,Runnable a,Runnable b,Object owner){return new Header(t,a,b);}
 static void nativeUpdate(TextView t,int selected,int total,Object owner){t.text=selected+"/"+total;}
 static void nativeFooter(LinearLayout l,Object owner){} static void nativeEnabled(LinearLayout l,int n){}
 }''',
 'e/e/a/SelectionGlass291.java':'package e.e.a; class SelectionGlass291 {static void apply(android.view.ViewGroup v,boolean b){}}',
 'e/e/a/BulkMove211.java':'package e.e.a;class BulkMove211 {static void installNative(android.widget.LinearLayout v,Object o){} static void refresh(android.widget.LinearLayout v,int i){}}',
 'e/e/a/SelectionSurface263.java':'package e.e.a;class SelectionSurface263 {static void bind(android.view.View a,android.view.View b,android.view.View c){} static void clear(android.view.View v){}}',
 'e/e/a/SelectionContainer193.java':'package e.e.a;class SelectionContainer193 {static android.view.View outer(android.view.View v){return v;}}',
 'e/e/a/BulkVideoActions215.java':'package e.e.a; class BulkVideoActions215 {static void onSelectionChanged(Object o){}}',
 'e/e/a/AppBarPlacement202.java':'package e.e.a; class AppBarPlacement202 {static void selection263(android.app.Activity a){}}',
 'e/e/a/OwnerFixture.java':'''package e.e.a;import android.widget.*;import android.view.*;import android.app.Activity;import java.util.*;
 public class OwnerFixture {
 public static class Row {boolean selected;public Object a(String k){return selected;}public void a(String k,Object v){selected=(Boolean)v;}}
 public static LinearLayout root(Activity a,ListView list){LinearLayout root=new LinearLayout(a);for(int id:new int[]{0x7f08019a,0x7f0801bd,0x7f0801be}){LinearLayout c=new LinearLayout(a);c.id=id;root.addView(c,new LinearLayout.LayoutParams(-1,-2));if(id==0x7f0801be)c.addView(list,new LinearLayout.LayoutParams(-1,-2));}return root;}
 public static class Fragment {public Activity o0=new Activity(); public ListView list=new ListView(o0); public LinearLayout Z=root(o0,list);public boolean k0=true;public ArrayList<Row>a0=new ArrayList<>(); public BaseAdapter p0=new BaseAdapter(); public TextView selectionCount;
 public Fragment(){o0.owned=this;for(int i=0;i<3;i++)a0.add(new Row());}
 public void updateSelectionCount(){} public void Y(){k0=!k0;BulkSelection.modeChanged(this);}}
 }''',
 'com/sauzask/nicoid/NicoidCacheManagerActivity.java':'''package com.sauzask.nicoid;import e.e.a.*;import android.app.Activity;import android.widget.*;import java.util.*;
 public class NicoidCacheManagerActivity extends Activity {public ListView A=new ListView(this);public LinearLayout y=OwnerFixture.root(this,A);public BaseAdapter C=new BaseAdapter();public boolean G=true;public TextView S;public ArrayList<OwnerFixture.Row> z=new ArrayList<>();
 public NicoidCacheManagerActivity(){for(int i=0;i<3;i++)z.add(new OwnerFixture.Row());}
 public void updateSelectionCount(){} public void s(){G=!G;OwnerFixtureCallback.changed(this);}}
 ''',
 'e/e/a/OwnerFixtureCallback.java':'package e.e.a; public class OwnerFixtureCallback{public static void changed(Object o){BulkSelection.modeChanged(o);}}',
 'e/e/a/RetentionGate.java':'''package e.e.a;
 import java.util.*;import java.lang.ref.*;import java.lang.reflect.*;import android.app.Activity;import android.widget.*;import android.view.*;import com.sauzask.nicoid.NicoidCacheManagerActivity;
 public class RetentionGate {
 static int checks,fail;
 static void ok(boolean b,String m){checks++;if(!b){fail++;System.out.println("FAIL "+m);}}
 static Map active,footers;
 static Object get(Map m,Object o){Object v=m.get(o);return v instanceof Reference?((Reference)v).get():v;}
 static Map field(String n)throws Exception{Field f=BulkSelection.class.getDeclaredField(n);f.setAccessible(true);return (Map)f.get(null);}
 static SelectionUi191.Footer footer(Object owner){return (SelectionUi191.Footer)get(footers,owner);}
 static SelectionD4.Header header(LinearLayout root,View list){LinearLayout column=(LinearLayout)list.getParent();return (SelectionD4.Header)column.getChildAt(column.indexOfChild(list)-1);}
 static void gc(){for(int i=0;i<4;i++){System.gc();System.runFinalization();}}
 static WeakReference<?>[] selected(boolean cache,boolean exit,boolean liveCheck)throws Exception{
 Object owner; Activity a; LinearLayout root; View list;
 if(cache){NicoidCacheManagerActivity c=new NicoidCacheManagerActivity();owner=c;a=c;root=c.y;list=c.A;}
 else {OwnerFixture.Fragment f=new OwnerFixture.Fragment();owner=f;a=f.o0;root=f.Z;list=f.list;}
 BulkSelection.modeChanged(owner);
 SelectionUi191.Footer ft=footer(owner);ok(ft!=null,"footer reachable after real modeChanged");
 ok(ft!=null&&ft.getParent()==root.findViewById(0x7f0801bd),"attached parent strongly owns footer");
 ok(get(active,a)==owner,"active owner");
 ok(ft.count==0,"initial selected count");
 // Real synthetic listeners are stored in Header/Footer; they strongly hold owner.
 Field lf=ft.done.getClass().getField("f$0");ok(lf.get(ft.done)==owner,"real callback captures owner");
 if(liveCheck){gc();ok(footer(owner)==ft,"live parent survives GC");ok(get(active,a)==owner,"live owner survives GC");
 SelectionD4.Header hd=header(root,list);hd.all.run();ok(ft.count==3,"all selected");hd.clear.run();ok(ft.count==0,"all cleared");hd.all.run();ok(ft.count==3,"select again");
 if(exit){ft.done.run();ok(get(active,a)==null,"exit clears active");ok(get(footers,owner)==null,"exit clears footer");}
 }
 if(!exit){ok(active.get(a) instanceof WeakReference,"active value must not strongly own key");ok(footers.get(owner) instanceof WeakReference,"footer value must not strongly own selecting fragment/key");}
 // No mode-exit callback for destruction or rotation. Drop all real owner/view references.
 return new WeakReference[]{new WeakReference(a),new WeakReference(owner),new WeakReference(ft)};
 }
 public static void main(String[] arg)throws Exception{active=field("ACTIVE");footers=field("FOOTERS");
 for(boolean cache:new boolean[]{true,false}){WeakReference<?>[] exited=selected(cache,true,true);gc();for(WeakReference<?> r:exited)ok(r.get()==null,"normal exit collectable");}
 List<WeakReference<?>> refs=new ArrayList<>();for(int i=0;i<12;i++)Collections.addAll(refs,selected(i%2==0,false,true));
 gc();int held=0;for(WeakReference<?> r:refs)if(r.get()!=null)held++;ok(held==0,"destroy/rotate selected graph retains "+held+" of "+refs.size()+" weak probes");
 ok(active.isEmpty()&&footers.isEmpty(),"maps no stale entries after GC");
 System.out.println("ASSERTIONS "+checks+" FAILED "+fail+" HELD "+held);
 if(fail!=0)System.exit(1);
 }
 }'''
}
for rel,s in sources.items():
 p=a.out/'src'/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
targets={'<clinit>','<init>','activity','cache','checked','countLabel','countText','done','findList','get','install','lambda$0','lambda$1','lambda$2','lambda$3','log','modeChanged','refresh','rows','selectAll','selecting','set','toggleMode','updateCount','weakGet9','weakPut9'}
def run(cmd,**kw):
 return subprocess.run([str(v) for v in cmd],check=True,**kw)
for name,root in [('old',a.old_smali),('new',a.new_smali)]:
 dest=a.out/name; sm=dest/'smali'; sm.mkdir(parents=True,exist_ok=True)
 source=(root/'BulkSelection.smali').read_text()
 # retain static fields, exact selected methods, omit irrelevant Android UI signatures.
 header=source.split('# direct methods',1)[0]
 # Remove MemberClasses pointing to omitted unrelated inner marker class.
 header=re.sub(r'\.annotation system Ldalvik/annotation/MemberClasses;.*?\.end annotation\n','',header,flags=re.S)
 methods=[]
 for m in re.finditer(r'^\.method .*?(?=^\.end method)\.end method',source,re.M|re.S):
  method=m.group(0); n=re.match(r'\.method[^\n]+ ([^\s(]+)\(',method).group(1)
  if n in targets:methods.append(method)
 # If the user exercises delete, it would trigger confirmation, outside this gate.
 # Keep lambda2 unchanged; no delete callback is invoked.
 (sm/'BulkSelection.smali').write_text(header+'\n\n'.join(methods)+'\n')
 for i in (6,7,8,9):
  f='BulkSelection$$ExternalSyntheticLambda'+str(i)+'.smali'
  shutil.copy2(a.old_smali/f,sm/f)
 dex=dest/'slice.dex';jar=dest/'slice.jar'
 run(['java','-Xmx180m','-cp',str(a.tools)+'/*','com.android.tools.smali.smali.Main','assemble','-a','26','-j','1','-o',dex,sm])
 run(['python3','-m','enjarify.main',dex,'-o',jar,'-f'],stdout=subprocess.DEVNULL,env={**os.environ,'PYTHONPATH':str(a.enjarify.resolve())})
 cls=dest/'classes';cls.mkdir(exist_ok=True)
 run(['java','-Xmx180m','-jar',a.ecj,'-nowarn','-source','8','-target','8','-cp',jar,'-d',cls,*sorted((a.out/'src').rglob('*.java'))])
 p=subprocess.run(['java','-Xmx120m','-XX:+UseSerialGC','-cp',str(cls)+':'+str(jar),'e.e.a.RetentionGate'],text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
 (dest/'gate.log').write_text(p.stdout);print(name,p.returncode,p.stdout)
 if name=='old':
  assert p.returncode==1 and 'destroy/rotate selected graph retains 36 of 36' in p.stdout and 'ASSERTIONS' in p.stdout, 'unexpected negative-control behavior'
 else:
  assert p.returncode==0 and 'FAILED 0 HELD 0' in p.stdout,'new retention failure'
