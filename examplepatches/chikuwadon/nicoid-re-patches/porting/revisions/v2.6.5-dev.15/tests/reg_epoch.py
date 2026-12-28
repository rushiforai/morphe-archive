"""Run actual compiled Registration265 against deterministic fake Android dispatch/identity/network.
Usage: reg_epoch.py lane-build/classes ecj.jar api28.jar mutable-compile-only.jar
Never opens sockets, reads personal state, creates accounts, or issues actual writes.
"""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess, sys
types={
'android.content.Context':'public class Context {}',
'android.app.Activity':'public class Activity extends android.content.Context {public boolean isFinishing(){return false;} public boolean isDestroyed(){return false;}}',
'android.app.AlertDialog':'public class AlertDialog {}',
'android.os.Looper':'public class Looper {public static Looper getMainLooper(){return null;}}',
'android.os.Handler':'public class Handler {public static Runnable next;public Handler(Looper l){} public boolean post(Runnable r){if(next!=null)throw new AssertionError();next=r;return true;}public static void drain(){Runnable r=next;next=null;r.run();}}',
'android.widget.Toast':'public class Toast {public static int shown; public void show(){shown++;}}',
'org.json.JSONObject':'public class JSONObject {public JSONObject getJSONObject(String s){return this;}public JSONArray getJSONArray(String s){return new JSONArray();}}',
'org.json.JSONArray':'public class JSONArray {public int length(){return 0;}}',
'e.e.a.PlaybackSession':'class PlaybackSession {public static android.content.Context dialogContext(android.content.Context c){return c;}}',
'e.e.a.UiDialogs':'class UiDialogs {static boolean glassPref27(android.content.Context c,String s){return true;}}',
'e.e.a.Review181':'class Review181 {static Object field(Object x,String n)throws Exception{return x.getClass().getField(n).get(x);}}',
'e.e.a.FeedbackHud219':'class FeedbackHud219 {static android.app.Activity activity(android.content.Context c){return (android.app.Activity)c;}public static android.widget.Toast makeText(android.content.Context c,CharSequence m,int n){if(!m.toString().contains("Account changed"))throw new AssertionError(m);return new android.widget.Toast();}}',
'e.e.a.PanelUi':'class PanelUi {static String tr(android.content.Context c,String ja,String en,String zh){return en;}}',
'e.e.a.SessionCookies194':'class SessionCookies194 {static long epoch;static long generation314(android.content.Context c){return epoch;}}',
'e.e.a.HistoryRules':'class HistoryRules {static String id(String s){return s;}}',
'e.e.a.NetworkTask':'class NetworkTask {}',
'e.e.a.VideoDetails':'''class VideoDetails {static int reads,initializes;static boolean switchOnInit;
static void initializeCookies(android.content.Context c){initializes++;if(switchOnInit)SessionCookies194.epoch++;}
static org.json.JSONObject request(String u,String m,boolean auth,NetworkTask t){
if(!auth||!m.equals("GET")||!u.startsWith("https://nvapi.nicovideo.jp/v1/users/me/mylists?"))throw new AssertionError();reads++;return new org.json.JSONObject();}}''',
'e.e.a.AccountLists':'''class AccountLists {static Runnable queued;interface Created{void done(String id,String name);}
static void runOnWorker265(Runnable r){if(queued!=null)throw new AssertionError();queued=r;}
static void drain(){Runnable r=queued;queued=null;r.run();}
static boolean post265(String id,String v,String m){throw new AssertionError("Unexpected authenticated write");}}''',
'e.e.a.BulkVideoActions215':'class BulkVideoActions215 {static int finished;static void finish(android.app.Activity a){finished++;}static class Video{String id;Video(String id){this.id=id;}}}',
'e.e.a.RegEpochTest':'''import java.util.*;import android.os.Handler;import android.app.Activity;import android.app.AlertDialog;import android.widget.Toast;
public class RegEpochTest {
 static int checks;
 public static class Owner{public boolean f=true;public Activity b=new Activity();}
 static void ck(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
 public static void main(String[] a){
  Owner o=new Owner();
  // Account switch after scheduling, before the GET: neither cookies nor rows for the new account may be loaded into the old dialog.
  Registration265.fetchSingle(o,o.b,"sm1");SessionCookies194.epoch++;AccountLists.drain();Handler.drain();ck(VideoDetails.reads==0);ck(VideoDetails.initializes==0);ck(!o.f);ck(Toast.shown==1);
  // Old successful GET -> main callback hasn't run -> account switch. No show() even for success.
  o.f=true;Registration265.fetchSingle(o,o.b,"sm1");AccountLists.drain();ck(VideoDetails.reads==1);ck(o.f);SessionCookies194.epoch++;Handler.drain();ck(!o.f);ck(Toast.shown==2);
  // Native account list without provenance must get a fresh authenticated listing, not reuse its argument.
  Registration265.account(o,new ArrayList<Object>(Arrays.asList("deliberate stale list")),"sm1");AccountLists.drain();ck(VideoDetails.reads==2);SessionCookies194.epoch++;Handler.drain();ck(Toast.shown==3);
  // Bulk completion must both reject stale UI and clear the previous busy owner.
  ArrayList<BulkVideoActions215.Video> videos=new ArrayList<>();videos.add(new BulkVideoActions215.Video("sm2"));
  Registration265.fetchBulk(o.b,videos);AccountLists.drain();ck(VideoDetails.reads==3);SessionCookies194.epoch++;Handler.drain();ck(BulkVideoActions215.finished==1);ck(Toast.shown==4);
  // Session changed during cookie setup itself: must prevent GET.
  VideoDetails.switchOnInit=true;Registration265.fetchSingle(o,o.b,"sm7");AccountLists.drain();Handler.drain();ck(VideoDetails.reads==3);ck(Toast.shown==5);VideoDetails.switchOnInit=false;
  // Stale user click must never touch the POST endpoint or spawn a second dialog.
  Registration265 p=new Registration265(o.b,true);p.pending.add("sm3");p.chosen="3";SessionCookies194.epoch++;p.remoteSave();ck(Toast.shown==6);ck(AccountLists.queued==null);ck(p.pending.size()==1);
  AlertDialog d=new AlertDialog();ck(!Registration265.allowCreation(o.b,d));Registration265.bindCreation(o.b,d);ck(Registration265.allowCreation(o.b,d));SessionCookies194.epoch++;ck(!Registration265.allowCreation(o.b,d));ck(Handler.next==null);
  System.out.println("R04 production identity-bound controller: "+checks+" checks passed");
 }}'''
}
def run(compiled,ecj,api,abi):
    with TemporaryDirectory(prefix='reg-epoch-') as tmp:
        out=Path(tmp)/'classes';out.mkdir();paths=[]
        for typ,txt in types.items():
            p=Path(tmp)/'src'/(typ.replace('.','/')+'.java');p.parent.mkdir(parents=True,exist_ok=True)
            p.write_text('package '+typ.rsplit('.',1)[0]+';\n'+txt);paths.append(str(p))
        cp=':'.join(map(str,(compiled,api,abi)))
        subprocess.run(['java','-jar',str(ecj),'-8','-nowarn','-proc:none','-classpath',cp,'-d',str(out),*paths],check=True)
        subprocess.run(['java','-Xverify:all','-cp',str(out)+':'+cp,'e.e.a.RegEpochTest'],check=True)
if __name__=='__main__':run(*(Path(s).resolve() for s in sys.argv[1:]))
