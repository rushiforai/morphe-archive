"""Run retained-return and extra popup contracts on real candidate DEX projections.

No app source is rebuilt. Legacy notification fixture still supplies the
service/decoder and Android endpoints; actual Dev140 and the inline dispatcher
are projected. Inline mount/surface handover itself requires device coverage.
"""
import ast
import os
from pathlib import Path
import subprocess

EXACT = {'e/e/a/'+name for name in (
    'Dev140','VideoTabInlineController248','VideoDescriptionLinks248$Host',
    'VideoTabMenu248$Navigator','VideoTabInlineController248$Return248',
    'PopupReturn244$Pending')}
METHODS = {
    'e/e/a/VideoTabInlineController248': {'<clinit>','dispatchNotification248',
        'notificationReturn248','abortReturn248','inlinePlayer','retainedReturn248'},
    # The verifier needs the real declared types in the non-taken mount branch.
    # Do not fabricate their methods or try to run an Android window mount here.
    'e/e/a/VideoTabInlineController248$Return248': set(),
    'e/e/a/PopupReturn244$Pending': set(),
}
CONTRACT_OWNERS = ('Dev140','VideoTabInlineController248','MediaControls',
    'Dev115','PlaybackNavigation114','PlayerGestures219','PopupPinchLayout')


def select_notification_methods(name, dex_class):
    if name not in METHODS:
        return
    required = METHODS[name]
    dex_class.parseData()
    dex_class.data.methods = [m for m in dex_class.data.methods if m.id.name.decode() in required]
    if {m.id.name.decode() for m in dex_class.data.methods} != required:
        raise ValueError('retained-return method missing: '+name)


def notification_fixture(shared):
    tree = ast.parse((shared/'retained-notification-regression.py').read_text(encoding='utf8'))
    (literal,) = [n.value for n in tree.body if isinstance(n, ast.Assign) and
                  isinstance(n.targets[0], ast.Name) and n.targets[0].id == 'fixtures']
    fixtures = ast.literal_eval(literal)

    def replace(key,old,new):
        if fixtures[key].count(old) != 1:
            raise ValueError('review historical notification fixture '+key)
        fixtures[key] = fixtures[key].replace(old,new)

    intent = 'android/content/Intent.java'
    replace(intent,'private String data;','private android.net.Uri data;')
    replace(intent,'public String getData()','public android.net.Uri getData()')
    replace(intent,'public Intent setData(String data)','public Intent setData(android.net.Uri data)')
    fixtures['android/net/Uri.java'] = """package android.net; public final class Uri {
        final String data; private Uri(String s){data=s;}
        public static Uri parse(String s){return new Uri(s);}
        public String toString(){return data;} }"""
    fixtures['android/content/Context.java'] = """package android.content; public class Context {
        public String getPackageName(){return "com.sauzask.nicoid";}}"""
    replace('android/app/Activity.java','class Activity {','class Activity extends android.content.Context {')
    replace('android/app/Service.java','class Service {}','class Service extends android.content.Context {}')
    probe='e/e/a/BridgeTest.java'
    # Preserve all 12 original assertions, adjusting only framework ABI.
    if fixtures[probe].count('check(') != 13: raise ValueError('notification checks changed')
    replace(probe,'.setData("watch")','.setData(android.net.Uri.parse("watch"))')
    replace(probe,'"watch".equals(target.intent.getData())','"watch".equals(target.intent.getData().toString())')
    # The real outer bridge and dispatcher execute their existing callbacks
    # even if a simulated decoder endpoint throws. Keep verification on the
    # actual public scoped signal; the full inline mount branch is not covered.
    replace(probe,'static boolean pending, unready; static int launches;',
        'static boolean pending, unready, fail; static int launches;')
    replace(probe,'if(unready)return false;',
        '''if(!Dev140.isNotificationDispatch())throw new AssertionError("delegate lost scoped owner");
  if(fail)throw new IllegalStateException("decoder endpoint unavailable");
  if(unready)return false;''')
    replace(probe,'Activity ordinary=new Activity();',
        '''Dev115.unready=false;Dev115.pending=false;Dev115.fail=true;
  Activity failed=tap(state);
  check(!Dev140.prepare(failed)&&failed.isFinishing(),"decoder exception closes failed notification");
  check(!Dev140.isNotificationDispatch(),"outer dispatcher scope cleaned on exception");
  Dev115.fail=false;
  Activity ordinary=new Activity();''')
    # Model no pending inline transfer. Use actual VideoTabInlineController's
    # expected Activity class name, main Looper and absent transfer nonce.
    fixtures['android/os/Build.java']="package android.os; public class Build { public static class VERSION { public static int SDK_INT=28; }}"
    fixtures['android/os/Looper.java']="package android.os; public class Looper { static final Looper main=new Looper(); public static Looper myLooper(){return main;} public static Looper getMainLooper(){return main;} }"
    fixtures['com/sauzask/nicoid/NicoidVideoActivity.java']="package com.sauzask.nicoid; public class NicoidVideoActivity extends android.app.Activity {}"
    replace(probe,'static Activity target;','static Activity target; static PopupReturn244$Pending pending;')
    replace(probe,'System.out.println("Retained notification bridge: "+checks+" assertions passed");',
        '''Dev115.pending=false;
  Activity inline=new com.sauzask.nicoid.NicoidVideoActivity();
  Dev140.markNotification(state,inline.intent);
  check(Dev140.prepare(inline)&&inline.intent.hasExtra(TOKEN),"no pending inline mount falls back to retained destination");
  check(Dev115.launches==0&&!Dev140.isNotificationDispatch(),"fallback does not start another Activity or leak scope");
  check(!VideoTabInlineController248.notificationReturn248((Service)state.owner,new Intent(),inline.intent),"outside dispatch never claims inline return");
  System.out.println("Current retained notification bridge and dispatcher: "+checks+" assertions passed");''')
    return fixtures


def run_notification_cases(shared,work,projected_cp,ecj):
    src=work/'notification-src'; out=work/'notification-classes'
    files=[]
    for name,s in notification_fixture(shared).items():
        f=src/name;f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s,encoding='utf8');files.append(f)
    out.mkdir()
    subprocess.run(['java','-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',projected_cp,'-d',out,*files],check=True,timeout=30)
    subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join((str(out),projected_cp)),'e.e.a.BridgeTest'],check=True,timeout=15)


def verify_notification_wiring(source,method,ordered):
    ordered('MediaControls','open','Dev140;->markNotification(','PendingIntent;->getActivity(')
    ordered('Dev140','prepare','->ticket(','ThreadLocal;->set(','VideoTabInlineController248;->dispatchNotification248(','Dev111;->notificationReturnOpened(','ThreadLocal;->remove(')
    ordered('VideoTabInlineController248','dispatchNotification248','ThreadLocal;->get(','ThreadLocal;->set(','Dev115;->seamlessReturn(','ThreadLocal;->remove(')
    ordered('PlaybackNavigation114','launch','Dev140;->consumeLaunch(','VideoTabInlineController248;->returnToVideoTab248(','->launchNative248(')
    ordered('Dev140','consumeLaunch','Dev139;->remember(','VideoTabInlineController248;->notificationReturn248(','->replaceExtras(','->setData(')
    ordered('VideoTabInlineController248','notificationReturn248','ThreadLocal;->get(','com.sauzask.nicoid.NicoidVideoActivity','"nicoid_popup_return_244"','"nicoid_notification_return_140"','->retainedReturn248(')
    ordered('Dev140','abortFailedReturn','VideoTabInlineController248;->abortReturn248(','Dev111;->cancelPendingReturn(')
    if 'Dev140;->isNotificationDispatch(' not in method('Dev115','seamlessReturn'):
        raise ValueError('return dispatch guard removed')
    if 'Dev140;->retireReturnToken(' not in method('PlayerGestures219','fullscreen'):
        raise ValueError('completed return token not retired')
    ordered('PopupPinchLayout','dispatchTouchEvent','PopupTouch125;->cancel(','PopupTouch125;->dispatch(')


# These specific edge cases from regression155.py are not covered by the
# main tap-region suite. Reuse its actual DEX projections and Android doubles.
def popup_additional_sources():
    return {'e/e/a/PopupAdditionalCase.java': """package e.e.a;
import android.view.*;import android.os.Handler;import android.preference.PreferenceManager;
public class PopupAdditionalCase {
 static int checks;
 static void check(boolean ok,String text){checks++;if(!ok)throw new AssertionError(text);}
 static boolean send(View root,Tap141Test.Owner o,int action,long start,long at,float x){
   return PopupTouch125.dispatch(root,o,Tap141Test.event(action,start,at,x));
 }
 public static void main(String[] args){
   ViewGroup r=new ViewGroup();Tap141Test.mode("all");PreferenceManager.PREFS.seek=false;
   Tap141Test.Owner o=new Tap141Test.Owner();
   check(send(r,o,0,1000,1000,120)&&!o.e.controls.shown,"first down never toggles");
   send(r,o,1,1000,1050,120);
   check(!o.e.controls.shown,"first up awaits confirmation");
   send(r,o,0,1150,1150,121);
   check(o.stops==0,"second down never closes");
   send(r,o,1,1150,1200,121);Handler.advance(1600);
   check(o.stops==1&&!o.e.controls.shown,"second up closes once without detector or stale toggle");
   Tap141Test.Owner far=new Tap141Test.Owner();Tap141Test.stream(r,far,2000,120);
   send(r,far,0,2150,2150,121);send(r,far,1,2150,2200,500);Handler.advance(2600);
   check(far.stops==0,"distant second UP without MOVE never closes");
   Tap141Test.Owner single=new Tap141Test.Owner();send(r,single,0,3000,3000,120);
   send(r,single,1,3000,3050,500);Handler.advance(3500);
   check(!single.e.controls.shown,"distant first UP without MOVE never toggles");
   Tap141Test.Owner cancel=new Tap141Test.Owner();send(r,cancel,0,4000,4000,120);
   send(r,cancel,3,4000,4030,120);send(r,cancel,1,4000,4050,120);Handler.advance(4500);
   check(cancel.stops==0&&!cancel.e.controls.shown,"cancelled stream cannot act");
   Tap141Test.Owner pinch=new Tap141Test.Owner();Tap141Test.stream(r,pinch,5000,120);
   send(r,pinch,5,5100,5100,120);Tap141Test.stream(r,pinch,5150,120);Handler.advance(5600);
   check(pinch.stops==0,"pointer change clears double tap close candidate");
   System.out.println("Current popup edge cases: "+checks+" assertions passed");
 }
}"""}
