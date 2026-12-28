"""Production CacheResult265 + ResultMotion265 + MenuOutcome265 through fake Android/native boundaries.
No network, account credentials, service launch, cache modification outside a temp test directory.
Usage: python test_cache_ticket.py ecj.jar CacheResult265.java ResultMotion265.java MenuOutcome265.java
"""
import pathlib,sys,tempfile,subprocess
ecj,*sources=map(pathlib.Path,sys.argv[1:])
files={
'android/content/Context.java':'package android.content; public class Context {public String getPackageName(){return "com.sauzask.nicoid.hls";}}',
'android/content/ComponentName.java':'package android.content; public class ComponentName {final String p,c; public ComponentName(String p,String c){this.p=p;this.c=c;}public String getPackageName(){return p;}public String getClassName(){return c;}}',
'android/content/Intent.java':'''package android.content; import java.util.*; public class Intent {public ComponentName c; final Map<String,Object> m=new HashMap<>();public Intent(Context ctx,Class<?> t){c=new ComponentName(ctx.getPackageName(),t.getName());}public Intent(Intent i){c=i.c;m.putAll(i.m);}public ComponentName getComponent(){return c;}public Intent putExtra(String k,String v){m.put(k,v);return this;}public Intent putExtra(String k,boolean v){m.put(k,v);return this;}public String getStringExtra(String k){Object v=m.get(k);return v instanceof String?(String)v:null;}public boolean getBooleanExtra(String k,boolean d){Object v=m.get(k);return v instanceof Boolean?(Boolean)v:d;}public boolean hasExtra(String k){return m.containsKey(k);}public void removeExtra(String k){m.remove(k);}}''',
'android/app/Activity.java':'package android.app; public class Activity extends android.content.Context {}',
'android/content/DialogInterface.java':'package android.content; public interface DialogInterface {interface OnClickListener {void onClick(DialogInterface d,int w);}}',
'android/app/AlertDialog.java':'package android.app; public class AlertDialog implements android.content.DialogInterface {public boolean isShowing(){return true;} public android.view.Window getWindow(){return null;}}',
'android/view/Window.java':'package android.view; public class Window {public View getDecorView(){return null;}}',
'android/os/SystemClock.java':'package android.os; public class SystemClock {public static long now=1000; public static long elapsedRealtime(){return now;}}',
'android/os/Looper.java':'package android.os; public class Looper{static final Looper M=new Looper();public static Looper getMainLooper(){return M;}public static Looper myLooper(){return M;}}',
'android/os/Handler.java':'package android.os; public class Handler{public Handler(Looper l){}public boolean post(Runnable r){return android.view.View.enqueue(r);}}',
'android/view/ViewParent.java':'package android.view; public interface ViewParent{ViewParent getParent();}',
'android/view/View.java':'''package android.view; import android.content.Context;import java.util.*;
public class View implements ViewParent {public final Context c;public boolean attached=true,enabled=true;public int role;public ViewParent parent;
static final ArrayList<Runnable> Q=new ArrayList<>();final ArrayList<OnAttachStateChangeListener> listeners=new ArrayList<>();
public View(Context c){this.c=c;}public Context getContext(){return c;}public boolean isAttachedToWindow(){return attached;}public boolean isEnabled(){return enabled;}public ViewParent getParent(){return parent;}
public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
public void addOnAttachStateChangeListener(OnAttachStateChangeListener v){listeners.add(v);}public void removeOnAttachStateChangeListener(OnAttachStateChangeListener v){listeners.remove(v);}
public void detach(){attached=false;for(OnAttachStateChangeListener l:new ArrayList<>(listeners))l.onViewDetachedFromWindow(this);}
public boolean post(Runnable r){return enqueue(r);}public static boolean enqueue(Runnable r){Q.add(r);return true;}public static void pump(){while(!Q.isEmpty())Q.remove(0).run();}
}''',
'android/view/ViewGroup.java':'package android.view; import android.content.Context;import java.util.*;public class ViewGroup extends View{final ArrayList<View> children=new ArrayList<>();public ViewGroup(Context c){super(c);}public void add(View v){children.add(v);v.parent=this;}public int getChildCount(){return children.size();}public View getChildAt(int k){return children.get(k);}}',
'com/sauzask/nicoid/NicoidVideoFragment.java':'package com.sauzask.nicoid; public class NicoidVideoFragment {public android.app.Activity A1; public String b0; public NicoidVideoFragment(android.app.Activity a,String id){A1=a;b0=id;}}',
'com/sauzask/nicoid/NicoidDownloadCache.java':'''package com.sauzask.nicoid; public class NicoidDownloadCache extends android.content.Context{public static String t="";public static boolean v=true;public boolean g=true,active=true;public Runnable action;public String lastUrl,lastCookie;public int calls;public void a(String url,String cookie){calls++;lastUrl=url;lastCookie=cookie;if(action!=null)action.run();}}''',
'e/e/a/Stubs.java':'''package e.e.a;
import android.app.Activity;import android.content.Context;import android.view.View;import java.io.*;
class HistoryRules{static String id(String id){return id==null?null:id.replace("https://nico.ms/","");}}
class VideoTabHistory248{static boolean isVideoId(String id){return id!=null&&id.matches("(sm|so|nm|ss)[0-9]+");}}
class FeedbackHud219{static Activity activity(Context c){return c instanceof Activity?(Activity)c:null;}}
class Review181{static Object field(Object o,String f){try{return o.getClass().getField(f).get(o);}catch(Exception e){return null;}}}
class ModernPosting{static void comment(Object o,String t,String cmd){}}
class DownloadUi115{static void enqueue(Activity a,String i,String t,int h){}}
class IconMotion265{
 static final int CACHE=1,SEND=12,COMMAND=22,SUCCESS=2;static int checks;static View last;static boolean enabled=true;
 static int boundRole(View v){return v.role;}static void acceptedSend(View v){}static void baseline(View v,int r,int g){}static void state(View v,int r,int g){}
 static void pulse(View v,int role,int event){if(enabled&&role==CACHE&&event==SUCCESS){checks++;last=v;}}
}
class SessionCookies194{static long epoch=1;static long generation314(Context c){return epoch;}}
class CacheControl110{static boolean cancelled;static boolean active(Object s){return ((com.sauzask.nicoid.NicoidDownloadCache)s).active;}static void check() throws IOException{if(cancelled||Thread.currentThread().isInterrupted())throw new InterruptedIOException();}}
class CacheFile extends File{CacheFile(String root,String name){super(root,name);}}
class CacheFolders{static boolean virtual;static boolean virtual(File f){return virtual;}}
class CachePackIndex {static class Entry{public long size;Entry(long s){size=s;}}}
''',
'e/e/a/Test.java':'''package e.e.a;
import android.app.Activity;import android.content.*;import android.content.DialogInterface.OnClickListener;import android.view.*;
import com.sauzask.nicoid.*;import java.io.*;import java.nio.file.*;import java.util.*;
public class Test{
 static int n;static final String KEY="nicoid_cache_motion265",ID="sm12";
 static final Activity a=new Activity();static final File ROOT=new File(System.getProperty("java.io.tmpdir"),"cacheproof");
 static final NicoidDownloadCache svc=new NicoidDownloadCache();
 static void ck(boolean yes,String name){n++;if(!yes)throw new AssertionError(n+": "+name);}
 static class UI{
  final ViewGroup root=new ViewGroup(a);final View row=new View(a);final NicoidVideoFragment f=new NicoidVideoFragment(a,ID);
  UI(){row.role=1;root.add(row);MenuOutcome265.bind(root,f);}
  Intent raw(){return new Intent(a,NicoidDownloadCache.class).putExtra("id",ID);}
  OnClickListener confirm(Intent i){MenuOutcome265.begin(row,1,f);OnClickListener cb=ResultMotion265.wrap((d,w)->CacheResult265.mark(a,i),f,1);MenuOutcome265.end();return cb;}
  Intent marked(){Intent i=raw();confirm(i).onClick(null,-1);ck(i.hasExtra(KEY),"native confirm nonce");return i;}
 }
 static UI ui;static void reset(){CacheResult265.cancelExplicit();View.pump();CacheControl110.cancelled=false;CacheFolders.virtual=false;svc.active=true;svc.g=true;svc.action=null;NicoidDownloadCache.t=ID;NicoidDownloadCache.v=true;IconMotion265.enabled=true;IconMotion265.checks=0;IconMotion265.last=null;ui=new UI();}
 static void pulse(int want,String label){View.pump();ck(IconMotion265.checks==want,label+" expected "+want+" got "+IconMotion265.checks);}
 static Intent admit(Intent source){Intent i=new Intent(source);CacheResult265.admit(svc,i);ck(!i.hasExtra(KEY),"nonce consumed");return i;}
 static Object direct(Intent i){Object w=new Object();CacheResult265.beginDispatch(svc,i);CacheResult265.bind(w,svc,false);CacheResult265.endDispatch();return w;}
 static Object meta(Intent i,Object parent){Object w=new Object();CacheResult265.beginDispatch(svc,i);CacheResult265.bind(parent,svc,true);CacheResult265.endDispatch();CacheResult265.transfer(w,parent);return w;}
 static File make(String name,int size){try{ROOT.mkdirs();File f=new File(ROOT,name);try(RandomAccessFile x=new RandomAccessFile(f,"rw")){x.setLength(size);}return f;}catch(IOException e){throw new RuntimeException(e);}}
 static File mp4(){return make(ID+".mp4",100000);}
 static void mp(File f,boolean ok,long size){CacheResult265.mp4Response(200,"video/mp4",null,0);CacheResult265.mp4Renamed(svc,f,ok,size);}
 static void run(Object w,Runnable action){svc.action=action;int before=svc.calls;CacheResult265.download(w,svc,"exact-url","exact-cookie");ck(svc.calls==before+1&&"exact-url".equals(svc.lastUrl)&&"exact-cookie".equals(svc.lastCookie),"native call arguments unchanged");}
 static class Hls {
  final File m=make(ID+".mp4",20),main=make(ID+".m3u8",200),asset=make(ID+"_asset_1.ts",65536),sub=make(ID+"_asset_2.m3u8",300),archive=make(ID+".ncache",70000);
  final List<File> files=Arrays.asList(main,asset,sub,new File(ROOT,asset.getName()+".partial"));
  final Map<String,CachePackIndex.Entry> index=new HashMap<>();
  Hls(){index.put(main.getName(),new CachePackIndex.Entry(200));index.put(asset.getName(),new CachePackIndex.Entry(65536));index.put(sub.getName(),new CachePackIndex.Entry(300));}
  void write(){CacheResult265.hlsWritten(m,65536,files);}
  void done(){CacheResult265.hlsDone(ROOT.getAbsolutePath(),ID,65536);}
  void pack(){CacheResult265.packIndex(index);CacheResult265.packCommitted(ROOT.getAbsolutePath(),ID,65536);}
 }
 public static void main(String[] args)throws Exception{
  reset();Object w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));pulse(1,"fresh direct MP4");run(w,()->mp(mp4(),true,100000));pulse(1,"worker duplicate");
  reset();Object parent=new Object();w=meta(admit(ui.marked()),parent);run(w,()->mp(mp4(),true,100000));pulse(1,"fresh metadata worker");Object other=new Object();CacheResult265.transfer(other,parent);run(other,()->mp(mp4(),true,100000));pulse(1,"duplicate metadata callback");
  reset();Intent unmarked=ui.raw();CacheResult265.mark(a,unmarked);ck(!unmarked.hasExtra(KEY),"outside confirm no nonce");w=direct(admit(unmarked));run(w,()->mp(mp4(),true,100000));pulse(0,"untracked");
  reset();Intent i=ui.raw();OnClickListener listener=ui.confirm(i);listener.onClick(null,-1);ck(i.hasExtra(KEY),"confirm nonce");Intent copy=ui.raw();i.removeExtra(KEY);listener.onClick(null,-1);ck(!i.hasExtra(KEY),"same ticket cannot be minted again");
  reset();i=ui.marked();i.putExtra(KEY,"forged");w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"forged");
  reset();i=ui.marked();i.putExtra("nicoid_mp4_job115","savejob");w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"save job not cache");
  reset();i=ui.marked();i.putExtra("cache",false);w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"comments-only path");
  reset();i=ui.marked();i.putExtra("isstop",true);w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"stop");
  reset();i=ui.marked();i.c=new ComponentName("other.package","com.sauzask.nicoid.NicoidDownloadCache");w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"external component");
  reset();i=ui.marked();Intent first=admit(i);w=direct(first);run(w,()->mp(mp4(),true,100000));pulse(1,"first replay");w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(1,"nonce replay");
  reset();i=ui.marked();Intent actual=admit(i);w=direct(new Intent(actual));run(w,()->mp(mp4(),true,100000));pulse(0,"wrong received Intent object");w=direct(actual);run(w,()->mp(mp4(),true,100000));pulse(1,"exact received Intent");
  reset();i=ui.marked();i.putExtra("id","sm13");w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"wrong id");
  reset();w=direct(admit(ui.marked()));admit(ui.raw());run(w,()->mp(mp4(),true,100000));pulse(0,"same-ID untracked admission supersedes previous");
  reset();w=direct(admit(ui.marked()));Intent later=ui.marked();run(w,()->mp(mp4(),true,100000));pulse(0,"new accepted same source supersedes old");w=direct(admit(later));run(w,()->mp(mp4(),true,100000));pulse(1,"new operation true success");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));CacheResult265.cancel();pulse(1,"normal service destruction after commit");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));CacheResult265.cancelExplicit();pulse(0,"explicit cancel before UI delivery");
  reset();w=direct(admit(ui.marked()));run(w,()->{mp(mp4(),true,100000);CacheResult265.cancelExplicit();});pulse(0,"cancel in worker");
  reset();w=direct(admit(ui.marked()));run(w,()->{mp(mp4(),true,100000);CacheControl110.cancelled=true;});pulse(0,"cancelled job");
  reset();w=direct(admit(ui.marked()));run(w,()->{mp(mp4(),true,100000);svc.active=false;});pulse(0,"deactivated service");
  reset();w=direct(admit(ui.marked()));run(w,()->{mp(mp4(),true,100000);SessionCookies194.epoch++;});pulse(0,"account changed in worker");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));SessionCookies194.epoch++;pulse(0,"account changed before UI");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));ui.row.detach();ui.row.attached=true;pulse(0,"detach/rebind invalidates ticket");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));ui.f.b0="sm13";pulse(0,"fragment video changed");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,100000));IconMotion265.enabled=false;pulse(0,"motion disabled");
  reset();i=ui.marked();android.os.SystemClock.now+=2L*60*60*1000+1;w=direct(admit(i));run(w,()->mp(mp4(),true,100000));pulse(0,"expired pending ticket");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),false,100000));pulse(0,"rename false");
  reset();w=direct(admit(ui.marked()));run(w,()->CacheResult265.mp4Renamed(svc,mp4(),true,100000));pulse(0,"no confirmed HTTP media");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(503,"video/mp4",null,0);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"HTTP 503 even media content type");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(200,"text/html",null,0);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"HTML error body");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(200,"application/octet-stream",null,20000);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"resume appended whole 200 response");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(206,"application/octet-stream","bytes 20000-99999/100000",20000);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(1,"valid full remainder 206 response");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(206,"application/octet-stream","bytes 10000-99999/100000",20000);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"wrong range start");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(206,"application/octet-stream","bytes 20000-69999/100000",20000);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"incomplete range");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(206,"application/octet-stream","bytes 20000-99999/100000",20000);CacheResult265.mp4Renamed(svc,make(ID+".mp4",99999),true,99999);});pulse(0,"known range total mismatch");
  reset();w=direct(admit(ui.marked()));run(w,()->{CacheResult265.mp4Response(200,null,null,0);CacheResult265.mp4Renamed(svc,mp4(),true,100000);});pulse(0,"unknown content type");
  reset();w=direct(admit(ui.marked()));run(w,()->mp(mp4(),true,99999));pulse(0,"short MP4");
  reset();w=direct(admit(ui.marked()));run(w,()->{File f=mp4();mp(f,true,100000);f.delete();});pulse(0,"MP4 removed before return");
  reset();w=direct(admit(ui.marked()));run(w,()->{mp(mp4(),true,100000);CacheResult265.failed();});pulse(0,"native caught failure");
  reset();w=direct(admit(ui.marked()));svc.action=()->{mp(mp4(),true,100000);throw new IllegalStateException("native failure");};try{CacheResult265.download(w,svc,"url","cookie");throw new AssertionError("lost original exception");}catch(IllegalStateException expected){}pulse(0,"native exception after commit stage");
  reset();w=direct(admit(ui.marked()));Hls h=new Hls();run(w,()->{h.write();h.done();});pulse(1,"fresh loose HLS");
  reset();w=direct(admit(ui.marked()));Hls h2=new Hls();run(w,h2::done);pulse(0,"already complete HLS no fresh marker");
  reset();w=direct(admit(ui.marked()));Hls h3=new Hls();run(w,()->{h3.write();h3.done();h3.asset.delete();});pulse(0,"missing loose segment");
  reset();w=direct(admit(ui.marked()));Hls h4=new Hls();run(w,()->{h4.write();CacheResult265.hlsDone(ROOT.getAbsolutePath(),ID,65535);});pulse(0,"HLS bytes mismatched");
  reset();CacheFolders.virtual=true;w=direct(admit(ui.marked()));Hls h5=new Hls();run(w,()->{h5.write();h5.pack();h5.done();});pulse(1,"fresh validated packed HLS");
  reset();CacheFolders.virtual=true;w=direct(admit(ui.marked()));Hls h6=new Hls();run(w,()->{h6.write();CacheResult265.packIndex(h6.index);h6.done();});pulse(0,"pack failed before rename commit");
  reset();CacheFolders.virtual=true;w=direct(admit(ui.marked()));Hls h7=new Hls();h7.index.remove(h7.asset.getName());run(w,()->{h7.write();h7.pack();h7.done();});pulse(0,"packed index incomplete");
  reset();CacheFolders.virtual=true;w=direct(admit(ui.marked()));Hls h8=new Hls();run(w,()->{h8.write();h8.pack();h8.done();h8.archive.delete();});pulse(0,"archive absent before worker complete");
  reset();CacheFolders.virtual=true;w=direct(admit(ui.marked()));Hls h9=new Hls();run(w,()->{h9.write();h9.pack();h9.done();make(h9.archive.getName(),69999);});pulse(0,"archive length changed");
  reset();w=direct(admit(ui.marked()));Object wrong=new Object();run(wrong,()->mp(mp4(),true,100000));pulse(0,"wrong worker");run(w,()->mp(mp4(),true,100000));pulse(1,"right worker remains valid");
  reset();NicoidDownloadCache foreign=new NicoidDownloadCache();w=direct(admit(ui.marked()));foreign.action=()->CacheResult265.mp4Renamed(foreign,mp4(),true,100000);CacheResult265.download(w,foreign,"u","c");pulse(0,"foreign service same id");run(w,()->mp(mp4(),true,100000));pulse(1,"exact service");
  reset();w=direct(admit(ui.marked()));Intent ignored=ui.raw().putExtra("nicoid_mp4_job115","save"); // native gated before admit
  run(w,()->mp(mp4(),true,100000));pulse(1,"independent save not admitted");
  System.out.println("Actual cache ticket + real menu source/epoch bridge: "+n+" checks PASS");
 }
}
'''
}
with tempfile.TemporaryDirectory() as d:
 root=pathlib.Path(d);out=root/'out';out.mkdir()
 for name,s in files.items():
  p=root/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
 subprocess.run(['java','-jar',str(ecj.resolve()),'-8','-proc:none','-nowarn','-d',str(out),*[str(p.resolve()) for p in sources],*[str(root/k) for k in files]],check=True)
 subprocess.run(['java','-Djava.io.tmpdir='+str(root),'-Xverify:all','-cp',str(out),'e.e.a.Test'],check=True)
