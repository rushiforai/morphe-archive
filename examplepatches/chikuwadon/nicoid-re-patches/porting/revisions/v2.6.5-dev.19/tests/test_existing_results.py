"""Run production ResultMotion265 in deterministic fake Android/operation boundary (no network/clipboard/disk side effect)."""
import sys,tempfile,subprocess,pathlib
ecj,source=map(pathlib.Path,sys.argv[1:])
files={
'android/content/Context.java':'package android.content; public class Context {}',
'android/app/Activity.java':'package android.app; public class Activity extends android.content.Context {}',
'android/content/DialogInterface.java':'package android.content; public interface DialogInterface {interface OnClickListener {void onClick(DialogInterface d,int w);}}',
'android/view/View.java':'package android.view; public class View {public final android.content.Context c; public View(android.content.Context c){this.c=c;} public android.content.Context getContext(){return c;}}',
'com/sauzask/nicoid/NicoidVideoFragment.java':'package com.sauzask.nicoid; public class NicoidVideoFragment {public android.app.Activity A1; public String b0; public NicoidVideoFragment(android.app.Activity a,String id){A1=a;b0=id;}}',
'e/e/a/Stub.java':'''package e.e.a;
import android.app.Activity;import android.content.Context;import android.view.View;import java.lang.ref.WeakReference;
class MenuOutcome265 {
 static Ticket origin; static int results; static class Binding {int role;long epoch; Binding(int r){role=r;}}
 static class Ticket {Binding binding; String id; WeakReference<View> source;boolean used;long bindingEpoch,generation;
 Ticket(View v,int r,String id){binding=new Binding(r);this.id=id;source=new WeakReference<>(v);}}
 static Ticket capture(Context c,int r,String video){Ticket t=origin;if(t!=null&&t.binding.role==r&&t.id.equals(HistoryRules.id(video))&&t.source.get().getContext()==c){origin=null;return t;}return null;}
 static Ticket capture(View v,int r,String id){return new Ticket(v,r,id);}
 static void success(Ticket t){if(t!=null&&!t.used){t.used=true;results++;}}
}
class HistoryRules {static String id(String id){return id==null?null:id.replace("https://nico.ms/","");}}
class FeedbackHud219 {static Activity activity(Context c){return c instanceof Activity?(Activity)c:null;}}
class Review181 {static Object field(Object o,String field){try{return o.getClass().getField(field).get(o);}catch(Exception e){return null;}}}
class ModernPosting {static Object task; static boolean fail; static void comment(Object owner,String text,String cmd){if(fail)throw new RuntimeException("fake failure");ResultMotion265.commentAttach(owner,task);}}
class DownloadUi115 {static Object worker;static boolean fail;static void enqueue(Activity a,String id,String title,int h){if(fail)throw new RuntimeException("fake failure");ResultMotion265.attachScope(worker);}}
class SessionCookies194 {static long generation314(Context c){return 0;}}
class IconMotion265 {static final int CACHE=1;static int accepts;static void acceptedSend(View v){accepts++;}}
''',
'e/e/a/ResultTest.java':'''package e.e.a;
import android.app.Activity;import android.view.View;import android.content.DialogInterface.OnClickListener;import com.sauzask.nicoid.NicoidVideoFragment;import java.lang.ref.WeakReference;
public class ResultTest {
 static int n; static Activity a=new Activity(),b=new Activity();static View v=new View(a);
 static NicoidVideoFragment f=new NicoidVideoFragment(a,"sm12");
 static void ck(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static void origin(int r){MenuOutcome265.origin=new MenuOutcome265.Ticket(v,r,"sm12");}
 static void count(int n){ck(MenuOutcome265.results==n);}
 public static void main(String[] args){
  final Object worker=new Object();final Object choice=new Object();final Object another=new Object();
  origin(9);OnClickListener c=ResultMotion265.wrap((d,w)->{if(w==1)ResultMotion265.scopeSuccess(9);},f,9);
  count(0);c.onClick(null,0);count(0);c.onClick(null,1);count(1);c.onClick(null,1);count(1);
  origin(6);OnClickListener outer=ResultMotion265.wrap((d,w)->{
   OnClickListener inner=ResultMotion265.wrapContext((d2,w2)->ResultMotion265.attachScope(worker),a,6,"sm12");
   ck(inner!=null);inner.onClick(null,1);},f,6);
  outer.onClick(null,-1);count(1);ResultMotion265.complete(another);count(1);ResultMotion265.complete(worker);count(2);ResultMotion265.complete(worker);count(2);
  origin(7);ResultMotion265.capture(choice,b,7,"sm12");ResultMotion265.complete(choice);count(2);
  ResultMotion265.capture(choice,a,5,"sm12");ResultMotion265.complete(choice);count(2);
  ResultMotion265.capture(choice,a,7,"sm13");ResultMotion265.complete(choice);count(2);
  ResultMotion265.capture(choice,a,7,"https://nico.ms/sm12");ResultMotion265.finish(choice,false);ResultMotion265.complete(choice);count(2);
  origin(5);ResultMotion265.capture(choice,a,5,"sm12");ResultMotion265.complete(choice);count(3);
  // Exception cleans scope; another job cannot steal a previous ticket.
  origin(11);OnClickListener bad=ResultMotion265.wrapContext((d,w)->{throw new RuntimeException("fake");},a,11,"sm12");
  try{bad.onClick(null,-1);throw new AssertionError();}catch(RuntimeException expected){}
  ResultMotion265.attachScope(worker);ResultMotion265.complete(worker);count(3);
  origin(11);OnClickListener save=ResultMotion265.wrapContext((d,w)->ResultMotion265.attachScope(choice),a,11,"sm12");
  save.onClick(null,-1);DownloadUi115.worker=worker;ResultMotion265.enqueueFolder(choice,a,"sm12","title",720);ResultMotion265.complete(worker);count(4);
  origin(11);save=ResultMotion265.wrapContext((d,w)->ResultMotion265.attachScope(choice),a,11,"sm12");
  save.onClick(null,-1);ResultMotion265.discard(choice);ResultMotion265.enqueueFolder(choice,a,"sm12","title",720);ResultMotion265.complete(worker);count(4);
  origin(11);save=ResultMotion265.wrapContext((d,w)->ResultMotion265.attachScope(worker),a,11,"sm12");save.onClick(null,-1);
  ResultMotion265.attachScope(worker);ResultMotion265.complete(worker);count(4);
  ModernPosting.task=worker;WeakReference<View> wr=new WeakReference<>(v);ResultMotion265.commentBegin(f,wr);ck(IconMotion265.accepts==1);
  ResultMotion265.submitComment(f,"text","cmd");count(4);ResultMotion265.finish(worker,false);count(4);
  ResultMotion265.commentBegin(f,wr);ResultMotion265.submitComment(f,"text","cmd");ResultMotion265.finish(worker,true);count(5);
  ResultMotion265.commentBegin(f,wr);ModernPosting.fail=true;try{ResultMotion265.submitComment(f,"text","cmd");throw new AssertionError();}catch(RuntimeException expected){}
  ResultMotion265.attachScope(worker);ResultMotion265.complete(worker);count(5);
  ResultMotion265.commentBegin(new Object(),wr);ck(IconMotion265.accepts==3);
  System.out.println("Actual result adapter: "+n+" checks PASS");
 }
}'''
}
with tempfile.TemporaryDirectory() as d:
 root=pathlib.Path(d);out=root/'out';out.mkdir()
 for name,s in files.items():
  p=root/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
 subprocess.run(['java','-jar',str(ecj.resolve()),'-8','-proc:none','-nowarn','-d',str(out),str(source.resolve()),*[str(root/k) for k in files]],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(out),'e.e.a.ResultTest'],check=True)
