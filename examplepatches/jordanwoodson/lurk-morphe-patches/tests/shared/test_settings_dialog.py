#!/usr/bin/env python3
"""Drive the production SettingsDialog, the settings screen of a root mount install, on JVM doubles.

Android closes a dialog with its activity, and makes the activity again for a change the app doesn't handle itself
(dark mode, language, font size). The screen has to come back over the new activity at the same place, once, and must
not come back after the person closed it or the activity finished. No APK or Android SDK required.
"""
import sys

sys.dont_write_bytecode = True
from host_java import PACKAGE, run

SETTINGS = PACKAGE + 'settings/'
DOUBLES = {
    'android/os/Build.java': '''package android.os; public class Build {
        public static class VERSION {public static int SDK_INT=37;} public static class VERSION_CODES {public static final int TIRAMISU=33;} }''',
    'android/os/Bundle.java': '''package android.os; public class Bundle {
        final java.util.Map<String,String> values=new java.util.HashMap<>();
        public void putString(String k,String v){values.put(k,v);}
        public String getString(String k){return values.get(k);}
        public String getString(String k,String other){return values.getOrDefault(k,other);} }''',
    'android/content/Intent.java': 'package android.content; public class Intent {}',
    'android/window/OnBackInvokedDispatcher.java': 'package android.window; public interface OnBackInvokedDispatcher {}',
    'android/view/ViewGroup.java': '''package android.view; public class ViewGroup extends View {
        public static class LayoutParams {public static final int MATCH_PARENT=-1;} }''',
    'android/view/Window.java': 'package android.view; public class Window {public void setLayout(int w,int h){} }',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public static final Application APP=new Application(); public boolean finishing,destroyed,changing;
        public Application getApplication(){return APP;} public boolean isFinishing(){return finishing;}
        public boolean isDestroyed(){return destroyed;} public boolean isChangingConfigurations(){return changing;} }''',
    'android/app/Application.java': '''package android.app; public class Application extends android.content.ContextWrapper {
        public final java.util.List<ActivityLifecycleCallbacks> callbacks=new java.util.ArrayList<>();
        public interface ActivityLifecycleCallbacks {
          void onActivityCreated(Activity a,android.os.Bundle b); void onActivityStarted(Activity a);
          void onActivityResumed(Activity a); void onActivityPaused(Activity a); void onActivityStopped(Activity a);
          void onActivitySaveInstanceState(Activity a,android.os.Bundle b); void onActivityDestroyed(Activity a);}
        public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){callbacks.add(c);}
        public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){callbacks.remove(c);} }''',
    # As Android's: dismiss() calls onStop() also when the window is already gone, and then throws.
    'android/app/Dialog.java': '''package android.app; public class Dialog {
        public static final java.util.List<Dialog> open=new java.util.ArrayList<>(); public static boolean windowGone;
        final android.content.Context context; Activity owner; final android.view.Window window=new android.view.Window();
        public Dialog(android.content.Context c,int theme){context=c;}
        public android.content.Context getContext(){return context;} public void setContentView(android.view.View v){}
        public void setOwnerActivity(Activity a){owner=a;} public Activity getOwnerActivity(){return owner;}
        public android.view.Window getWindow(){return window;} public boolean isShowing(){return open.contains(this);}
        public void show(){open.add(this);}
        public void dismiss(){if(!open.remove(this))return; onStop();
          if(windowGone)throw new IllegalArgumentException("View not attached to window manager");}
        public void onBackPressed(){dismiss();} public void onWindowFocusChanged(boolean focus){}
        public android.window.OnBackInvokedDispatcher getOnBackInvokedDispatcher(){return null;}
        protected void onStop(){} }''',
    SETTINGS + 'SettingsScreen.java': '''package io.github.jordanwoodson.extension.shared.settings;
        import android.os.Bundle;
        public class SettingsScreen {
          static final String STATE_QUERY="query"; public static SettingsScreen last;
          public String query="",place="top"; public int attached,detached; Bundle restored;
          interface Host {android.view.Window window(); void close(); boolean pick(android.content.Intent i,int request);
            android.window.OnBackInvokedDispatcher backDispatcher();}
          SettingsScreen(android.content.Context c,Host h,String q){if(q!=null)query=q;last=this;}
          static boolean dark(android.content.Context c){return false;} static int theme(boolean dark){return 0;}
          android.view.View create(){return null;} void restore(Bundle state){restored=state;} void resumed(){}
          void attached(){attached++;if(restored!=null)place=restored.getString("place");} void detached(){detached++;}
          void save(Bundle state){state.putString(STATE_QUERY,query);state.putString("place",place);}
          boolean onBack(){return false;} }''',
    SETTINGS + 'Access.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public class Access {public static void show(android.app.Activity a){SettingsDialog.show(a);} }''',
}

PROBE = '''
import android.app.*;
import io.github.jordanwoodson.extension.shared.settings.*;
public class SettingsDialogProbe {
  public static class Main extends Activity {} public static class Other extends Activity {}
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
  static java.util.List<Application.ActivityLifecycleCallbacks> following(){return Activity.APP.callbacks;}
  static void destroy(Activity a,boolean changing){a.destroyed=true;a.changing=changing;a.finishing=!changing;
    for(Application.ActivityLifecycleCallbacks c:new java.util.ArrayList<>(following()))c.onActivityDestroyed(a);}
  static void resume(Activity a){
    for(Application.ActivityLifecycleCallbacks c:new java.util.ArrayList<>(following()))c.onActivityResumed(a);}
  static SettingsScreen open(Activity a,String query,String place){
    Access.show(a);SettingsScreen screen=SettingsScreen.last;screen.query=query;screen.place=place;return screen;}
  public static void main(String[] args){
    Main first=new Main(); SettingsScreen screen=open(first,"ads","row 7");
    Dialog.windowGone=args[0].equals("window-gone");
    switch(args[0]){
      case "again": case "window-gone":
        for(int change=0;change<3;change++){
          destroy(first,true);
          check(Dialog.open.isEmpty()&&screen.detached==1,"the old screen closed with its activity");
          resume(new Other());
          check(Dialog.open.isEmpty(),"another activity doesn't get the screen");
          first=new Main();resume(first);
          check(Dialog.open.size()==1&&Dialog.open.get(0).getOwnerActivity()==first,"the screen opened over the new activity");
          check(SettingsScreen.last!=screen,"with views of its own");
          screen=SettingsScreen.last;
          check(screen.query.equals("ads")&&screen.place.equals("row 7")&&screen.attached==1,"at the same place");
          resume(first);
          check(Dialog.open.size()==1&&following().size()==1,"once");
        }
        break;
      case "closed":
        Dialog.open.get(0).onBackPressed();
        check(Dialog.open.isEmpty()&&following().isEmpty(),"nothing is followed after Back");
        destroy(first,true);resume(new Main());
        check(Dialog.open.isEmpty(),"a closed screen stays closed");
        break;
      case "finished":
        destroy(first,false);resume(new Main());
        check(Dialog.open.isEmpty()&&following().isEmpty(),"the screen goes with an activity that finished");
        break;
      case "twice":
        Access.show(first);
        check(Dialog.open.size()==1&&following().size()==1&&SettingsScreen.last==screen,"a second tap does nothing");
        break;
      default: throw new AssertionError(args[0]);
    }
    System.out.println("PASS settings dialog: "+args[0]);
  }
}
'''

if __name__ == '__main__':
    run('SettingsDialogProbe', ['settings/SettingsDialog.java'], PROBE,
        ('again', 'window-gone', 'closed', 'finished', 'twice'), extra=DOUBLES)
