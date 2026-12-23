#!/usr/bin/env python3
"""Run Rumble's production Remote control key handling (RumbleRemote) on the JVM with small window doubles.

The patch-time bridges (the player's play, pause and seek, the sheet state, the video page's full screen and mini
player) are swapped for recorders, as the patch swaps them for calls into Rumble. The Android side is a view tree
with Media3's frame class, key events with a source and a keyboard type, and a configuration the probe turns.

back: Back in full screen on a display that stays in landscape (issue #145) closes the page to the mini player
      after the display had time to turn, and at once from the second time on; a display that turns, a tablet that
      left full screen by itself, the switch off and a closed page are left to Rumble.
keys: which keys the player takes, what they do, and that the matching key up is taken too.
typing: a text field that can be seen keeps a keyboard's keys, and any field a remote's while the on-screen keyboard
        shows.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, ROOT, STUBS, run  # noqa: E402

REMOTE = (ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'rumble/RumbleRemote.java').read_text()
BRIDGES = {
    'fullScreen': 'return ((bridge.Page) page).fullScreen;',
    'collapsed': 'return ((bridge.Page) page).collapsed;',
    'collapse': '((bridge.Page) page).collapse();',
    'viewPlayer': 'return view instanceof bridge.PlayerView ? ((bridge.PlayerView) view).media : null;',
    'plays': 'return ((bridge.Player) player).media == media;',
    'isPlaying': 'return ((bridge.Player) player).playing;',
    'sheetVisible': 'return ((boolean[]) state)[0];',
    'play': '((bridge.Player) player).playing = true;',
    'pause': '((bridge.Player) player).playing = false;',
    'canSeek': 'return ((bridge.Player) player).seekable;',
    'seekBack': '((bridge.Player) player).position -= millis;',
    'seekForward': '((bridge.Player) player).position += millis;',
}


def bridged():
    """RumbleRemote with each empty bridge stub's body replaced, as the patch replaces them."""
    source = REMOTE
    for name, body in BRIDGES.items():
        pattern = re.compile(r'((?:private )?static [\w.]+ ' + name + r'\([^)]*\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in RumbleRemote'
    return source


CODES = dict(BACK=4, DPAD_UP=19, DPAD_LEFT=21, DPAD_RIGHT=22, DPAD_CENTER=23, SPACE=62, ENTER=66, MEDIA_PLAY_PAUSE=85,
             MEDIA_REWIND=89, MEDIA_FAST_FORWARD=90, BUTTON_A=96, ESCAPE=111, MEDIA_PLAY=126, MEDIA_PAUSE=127,
             NUMPAD_ENTER=160)

DOUBLES = {
    'android/widget/FrameLayout.java': None,
    'bridge/Page.java': '''package bridge; public class Page {public boolean fullScreen=true,collapsed; public int collapses;
        public void collapse(){collapses++;collapsed=true;} }''',
    'bridge/Player.java': '''package bridge; public class Player {public final Object media=new Object();
        public boolean playing=true,seekable=true; public int position=100_000;}''',
    'bridge/PlayerView.java': 'package bridge; public class PlayerView extends android.view.ViewGroup {public Object media;}',
    'androidx/media3/ui/AspectRatioFrameLayout.java':
        'package androidx.media3.ui; public class AspectRatioFrameLayout extends android.view.ViewGroup {}',
    'android/content/ComponentCallbacks.java': '''package android.content; public interface ComponentCallbacks {
        void onConfigurationChanged(android.content.res.Configuration c); void onLowMemory(); }''',
    'android/content/Context.java': STUBS['android/content/Context.java'].replace(
        'public class Context {', '''public class Context {
        public final java.util.Set<ComponentCallbacks> callbacks=new java.util.HashSet<>();
        public void registerComponentCallbacks(ComponentCallbacks c){callbacks.add(c);}
        public void unregisterComponentCallbacks(ComponentCallbacks c){callbacks.remove(c);}'''),
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_PORTRAIT=1,ORIENTATION_LANDSCAPE=2,TOUCHSCREEN_NOTOUCH=1;
        public int orientation=ORIENTATION_LANDSCAPE,screenWidthDp=960,screenHeightDp=540,touchscreen=3; }''',
    'android/content/res/Resources.java': STUBS['android/content/res/Resources.java'].replace(
        'public Configuration getConfiguration(){return new Configuration();}',
        'public static final Configuration CURRENT=new Configuration(); public Configuration getConfiguration(){return CURRENT;}'),
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public final android.view.Window window=new android.view.Window(); public android.view.View focus; public int backs;
        public android.view.Window getWindow(){return window;} public android.view.View getCurrentFocus(){return focus;}
        public void onBackPressed(){backs++;} public boolean isInPictureInPictureMode(){return false;} }''',
    'android/view/Window.java': '''package android.view; public class Window {public final ViewGroup decor=new ViewGroup();
        public View getDecorView(){return decor;} }''',
    'android/view/WindowInsets.java': '''package android.view; public class WindowInsets {public static boolean keyboard;
        public static class Type {public static int ime(){return 8;}} public boolean isVisible(int t){return keyboard;} }''',
    'android/view/InputDevice.java': '''package android.view; public class InputDevice {
        public static final int SOURCE_KEYBOARD=0x101,SOURCE_DPAD=0x201,SOURCE_GAMEPAD=0x401,SOURCE_MOUSE=0x2002; }''',
    'android/view/KeyCharacterMap.java': '''package android.view; public class KeyCharacterMap {
        public static final int NUMERIC=1,ALPHA=3,FULL=4; final int type; KeyCharacterMap(int t){type=t;}
        public int getKeyboardType(){return type;} }''',
    'android/view/KeyEvent.java': 'package android.view; public class KeyEvent {public static final int ACTION_DOWN=0,ACTION_UP=1,'
        + ','.join(f'KEYCODE_{name}={code}' for name, code in CODES.items()) + ''';
        final int action,code,source,repeat; final KeyCharacterMap map;
        public KeyEvent(int action,int code,int source,int keyboard,int repeat){
          this.action=action;this.code=code;this.source=source;this.repeat=repeat;map=new KeyCharacterMap(keyboard);}
        public int getAction(){return action;} public int getKeyCode(){return code;} public int getRepeatCount(){return repeat;}
        public boolean isCanceled(){return false;} public boolean isFromSource(int s){return (source&s)==s;}
        public KeyCharacterMap getKeyCharacterMap(){return map;} }''',
    'android/view/View.java': '''package android.view; public class View implements ViewParent {
        public static final int VISIBLE=0,GONE=8; public int left,top,width,height,visibility; public ViewGroup parent; public boolean editor;
        /** The focused field's place in this view, or null for the whole view. */
        public android.graphics.Rect field;
        public View at(int l,int t,int w,int h){left=l;top=t;width=w;height=h;return this;}
        public int getWidth(){return width;} public int getHeight(){return height;} public int getVisibility(){return visibility;}
        public boolean isShown(){return visibility==VISIBLE&&(parent==null||parent.isShown());} public ViewParent getParent(){return parent;}
        public View getRootView(){return this;} public boolean onCheckIsTextEditor(){return editor;}
        public void getLocationInWindow(int[] xy){xy[0]=left;xy[1]=top;}
        public void getFocusedRect(android.graphics.Rect r){android.graphics.Rect f=field!=null?field:new android.graphics.Rect(0,0,width,height);
          r.left=f.left;r.top=f.top;r.right=f.right;r.bottom=f.bottom;}
        public WindowInsets getRootWindowInsets(){return new WindowInsets();} public void getWindowVisibleDisplayFrame(android.graphics.Rect r){} }''',
    'android/view/ViewGroup.java': '''package android.view; public class ViewGroup extends View {
        public final java.util.List<View> children=new java.util.ArrayList<>(); public int getChildCount(){return children.size();}
        public View getChildAt(int i){return children.get(i);} public <T extends View> T add(T v){children.add(v);v.parent=this;return v;} }''',
    'android/graphics/Rect.java': STUBS['android/graphics/Rect.java'].replace('public class Rect {', 'public class Rect {public Rect(){} ', 1),
    'android/os/Build.java': '''package android.os; public class Build {public static class VERSION {public static final int SDK_INT=36;}
        public static class VERSION_CODES {public static final int R=30;} }''',
    PACKAGE + 'settings/Settings.java': STUBS[PACKAGE + 'settings/Settings.java'].replace(
        'public static android.content.Context appContext(){return null;}',
        'public static final android.content.Context APP=new android.content.Context(); public static android.content.Context appContext(){return APP;}'),
    PACKAGE + 'rumble/RumbleGestures.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumbleGestures {
        public static String said; static void flash(android.app.Activity a,String text,android.view.View over){said=text;} }''',
    PACKAGE + 'rumble/RumblePausedInfo.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumblePausedInfo {
        public static Boolean paused; static void onRemote(android.app.Activity a,android.view.View f,Object p,boolean now){paused=now;}
        static void seen(android.app.Activity a){} }''',
    PACKAGE + 'rumble/RumblePlayer.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumblePlayer {
        static int seekMillis(int millis){return millis;} }''',
    PACKAGE + 'rumble/RumbleRemote.java': bridged(),
}

PROBE = r'''
import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Handler;
import android.view.*;
import bridge.*;
import io.github.jordanwoodson.extension.shared.rumble.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumbleRemoteProbe {
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static final int REMOTE=InputDevice.SOURCE_DPAD|InputDevice.SOURCE_KEYBOARD, KEYBOARD=InputDevice.SOURCE_KEYBOARD;

  static void turn(int orientation,int width,int height){
    Configuration c=Resources.CURRENT; c.orientation=orientation; c.screenWidthDp=width; c.screenHeightDp=height;
    for(android.content.ComponentCallbacks l:Settings.APP.callbacks)l.onConfigurationChanged(c);
  }

  static Activity activity; static Player player; static PlayerView view;
  /** The video page's player in the left part of a TV's window. */
  static void window(String type){
    activity=new Activity(); activity.window.decor.at(0,0,1920,1080);
    player=new Player(); view=activity.window.decor.add(new PlayerView()); view.at(0,0,1152,1080); view.media=player.media;
    view.add(new androidx.media3.ui.AspectRatioFrameLayout()).at(0,216,1152,648);
    RumbleRemote.onPlayerType(player,type);
  }
  static boolean key(int action,int code,int source,int keyboard){return RumbleRemote.dispatch(activity,new KeyEvent(action,code,source,keyboard,0));}
  /** A remote's key pressed and let go: whether the player took both halves, neither, or (an error) one. */
  static boolean press(int code){return press(code,REMOTE,KeyCharacterMap.NUMERIC);}
  static boolean press(int code,int source,int keyboard){
    boolean down=key(KeyEvent.ACTION_DOWN,code,source,keyboard),up=key(KeyEvent.ACTION_UP,code,source,keyboard);
    check(down==up,"key "+code+": down taken "+down+", up taken "+up); return down;}

  public static void main(String[] args){
    Settings.values.put("remote_keys","true");
    switch(args[0]){
      case "back": back(); break;
      case "keys": keys(); break;
      case "typing": typing(); break;
      default: throw new AssertionError(args[0]);
    }
    System.out.println("PASS: Rumble remote "+args[0]+" "+checks+" checks");
  }

  static void back(){
    // A phone: the display turns, Rumble leaves full screen, and the check afterwards finds nothing to do.
    Page phone=new Page();
    check(!RumbleRemote.onFullScreenBack(phone),"the first Back must still ask Rumble for portrait");
    Handler.advance(400); turn(Configuration.ORIENTATION_PORTRAIT,443,961); phone.fullScreen=false; Handler.advance(5000);
    check(phone.collapses==0,"closed the page of a phone that turned");
    // Turned to landscape by hand, Back again: nothing was remembered about that phone.
    turn(Configuration.ORIENTATION_LANDSCAPE,961,443); phone.fullScreen=true;
    check(!RumbleRemote.onFullScreenBack(phone)&&RumbleRemote.landscape(phone,true),"a phone that turns was taken for a fixed display");
    turn(Configuration.ORIENTATION_PORTRAIT,443,961); Handler.advance(5000);
    check(phone.collapses==0,"closed the page of a phone that turned the second time");
    // A tablet leaves full screen without turning.
    turn(Configuration.ORIENTATION_LANDSCAPE,1280,800); Page tablet=new Page();
    check(!RumbleRemote.onFullScreenBack(tablet),"a tablet's Back was taken"); tablet.fullScreen=false; Handler.advance(5000);
    check(tablet.collapses==0,"closed a tablet's page");
    // In portrait there is nothing to wait for.
    turn(Configuration.ORIENTATION_PORTRAIT,443,961); Page portrait=new Page();
    check(!RumbleRemote.onFullScreenBack(portrait),"portrait Back was taken");
    turn(Configuration.ORIENTATION_LANDSCAPE,960,540); Handler.advance(5000);
    check(portrait.collapses==0,"a Back in portrait closed the page later");

    // A TV box: the display stays in landscape.
    Page box=new Page();
    check(!RumbleRemote.onFullScreenBack(box),"the first Back on a TV box must still ask Rumble");
    check(!RumbleRemote.onFullScreenBack(box),"a second Back while waiting must not close it early");
    Handler.advance(1000); check(box.collapses==0,"closed before the display had time to turn");
    Handler.advance(1000); check(box.collapses==1,"the page stayed open: "+box.collapses);
    check(!RumbleRemote.landscape(box,true),"the closed page still picks a full screen player");
    check(!RumbleRemote.landscape(box,false),"portrait became landscape");
    box.collapsed=false; check(RumbleRemote.landscape(box,true),"the opened page lost its full screen");
    check(RumbleRemote.onFullScreenBack(box)&&box.collapses==2,"the next Back must close it at once");
    Page second=new Page(); check(RumbleRemote.onFullScreenBack(second)&&second.collapses==1,"nor for the next video");
    // Another window size is another question (a foldable's other display).
    turn(Configuration.ORIENTATION_LANDSCAPE,1280,720); Page other=new Page();
    check(!RumbleRemote.onFullScreenBack(other)&&RumbleRemote.landscape(second,true),"the answer was kept for another size");
    Handler.advance(2000); check(other.collapses==1,"the other size's page stayed open");
    // Seen in portrait after all: forgotten.
    turn(Configuration.ORIENTATION_PORTRAIT,720,1280); turn(Configuration.ORIENTATION_LANDSCAPE,1280,720);
    check(!RumbleRemote.onFullScreenBack(new Page()),"a display that turned is still taken for a fixed one");
    Handler.advance(2000);

    // Off, or no such switch: Rumble's.
    Settings.values.put("remote_keys","false"); Page off=new Page();
    check(!RumbleRemote.onFullScreenBack(off)&&RumbleRemote.landscape(second,true),"off: Back was taken");
    Handler.advance(5000); check(off.collapses==0,"off: the page was closed");
    Settings.values.put("remote_keys","true"); Page turnedOff=new Page(); turn(Configuration.ORIENTATION_PORTRAIT,1,2); turn(2,960,540);
    RumbleRemote.onFullScreenBack(turnedOff); Settings.values.clear(); Handler.advance(5000);
    check(turnedOff.collapses==0,"switched off while waiting: the page was closed");
    check(!RumbleRemote.onFullScreenBack(null)&&RumbleRemote.landscape(null,true),"no page");
  }

  static void keys(){
    for(String type:new String[]{"EMBEDDED","FULL_SCREEN_LANDSCAPE","FULL_SCREEN_PORTRAIT"}){
      window(type);
      check(press(KeyEvent.KEYCODE_DPAD_CENTER)&&!player.playing,type+": OK must pause");
      check("Paused".equals(RumbleGestures.said)&&RumblePausedInfo.paused,type+": said "+RumbleGestures.said);
      check(press(KeyEvent.KEYCODE_DPAD_CENTER)&&player.playing&&!RumblePausedInfo.paused,type+": OK must play");
    }
    for(int code:new int[]{KeyEvent.KEYCODE_ENTER,KeyEvent.KEYCODE_NUMPAD_ENTER,KeyEvent.KEYCODE_SPACE,KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE}){
      check(press(code)&&!player.playing&&press(code)&&player.playing,"key "+code+" must pause and play");}
    check(press(KeyEvent.KEYCODE_MEDIA_PLAY)&&player.playing&&press(KeyEvent.KEYCODE_MEDIA_PAUSE)&&!player.playing,"play and pause keys");
    check(press(KeyEvent.KEYCODE_MEDIA_PAUSE)&&!player.playing,"pause must stay paused");
    check(press(KeyEvent.KEYCODE_DPAD_RIGHT)&&player.position==110_000&&RumblePausedInfo.paused,"right must skip 10 s and stay paused");
    check(press(KeyEvent.KEYCODE_MEDIA_REWIND)&&press(KeyEvent.KEYCODE_DPAD_LEFT)&&player.position==90_000,"left and rewind must skip back");
    // Holding: a skip repeats, a pause doesn't.
    player.playing=true;
    RumbleRemote.dispatch(activity,new KeyEvent(0,KeyEvent.KEYCODE_ENTER,REMOTE,1,0));
    check(RumbleRemote.dispatch(activity,new KeyEvent(0,KeyEvent.KEYCODE_ENTER,REMOTE,1,1))&&!player.playing,"holding OK must not toggle again");
    key(1,KeyEvent.KEYCODE_ENTER,REMOTE,1); player.position=0;
    RumbleRemote.dispatch(activity,new KeyEvent(0,KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,REMOTE,1,0));
    RumbleRemote.dispatch(activity,new KeyEvent(0,KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,REMOTE,1,1)); key(1,KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,REMOTE,1);
    check(player.position==20_000,"holding fast forward must keep skipping: "+player.position);
    player.seekable=false; check(press(KeyEvent.KEYCODE_DPAD_RIGHT)&&player.position==20_000,"a live stream must not skip");
    check(press(KeyEvent.KEYCODE_BACK)&&activity.backs==1,"Back must reach the activity once: "+activity.backs);
    check(press(KeyEvent.KEYCODE_ESCAPE,KEYBOARD,KeyCharacterMap.FULL)&&activity.backs==2,"Escape must be Back: "+activity.backs);
    check(!press(KeyEvent.KEYCODE_DPAD_UP),"up is Rumble's");

    // A sheet over the player: its keys, except the media ones.
    boolean[] sheet={true}; RumbleRemote.onSheet(sheet); player.playing=true;
    check(!press(KeyEvent.KEYCODE_DPAD_CENTER)&&!press(KeyEvent.KEYCODE_DPAD_LEFT)&&player.playing,"a sheet's OK and left were taken");
    check(press(KeyEvent.KEYCODE_MEDIA_PAUSE)&&!player.playing&&press(KeyEvent.KEYCODE_BACK),"a sheet's media key and Back");
    sheet[0]=false; check(press(KeyEvent.KEYCODE_DPAD_CENTER)&&player.playing,"after the sheet closed OK is the player's");

    for(String type:new String[]{"IN_LIST","MINIMIZED","PIP","SHORTS","DISCOVER"}){
      window(type); check(!press(KeyEvent.KEYCODE_DPAD_CENTER)&&!press(KeyEvent.KEYCODE_BACK)&&player.playing,type+": the keys are Rumble's");}
    window("EMBEDDED"); view.visibility=View.GONE; check(!press(KeyEvent.KEYCODE_DPAD_CENTER),"a hidden player took a key");
    window("EMBEDDED"); view.media=new Object(); check(!press(KeyEvent.KEYCODE_DPAD_CENTER),"another player's video took a key");
    window("EMBEDDED"); Settings.values.put("remote_keys","false");
    check(!press(KeyEvent.KEYCODE_DPAD_CENTER)&&!press(KeyEvent.KEYCODE_BACK)&&player.playing,"off: a key was taken");
    Settings.values.clear(); check(!press(KeyEvent.KEYCODE_DPAD_CENTER),"unregistered: a key was taken");
    check(!RumbleRemote.dispatch(null,new KeyEvent(0,23,REMOTE,1,0))&&!RumbleRemote.dispatch(activity,null),"missing arguments");
  }

  static void typing(){
    window("EMBEDDED");
    View field=activity.window.decor.add(new View()); field.at(1152,900,768,100); field.editor=true; activity.focus=field;
    check(!press(KeyEvent.KEYCODE_SPACE,KEYBOARD,KeyCharacterMap.FULL)&&!press(KeyEvent.KEYCODE_DPAD_LEFT,KEYBOARD,KeyCharacterMap.FULL)
        &&player.playing,"a keyboard's keys in a text field were taken");
    check(press(KeyEvent.KEYCODE_DPAD_CENTER)&&!player.playing,"a remote's OK with the keyboard down is the player's");
    WindowInsets.keyboard=true;
    check(!press(KeyEvent.KEYCODE_DPAD_CENTER)&&!press(KeyEvent.KEYCODE_BACK),"a remote's keys with the keyboard up are the field's");
    check(press(KeyEvent.KEYCODE_MEDIA_PLAY)&&player.playing,"a media key never types");
    WindowInsets.keyboard=false; field.editor=false;
    check(press(KeyEvent.KEYCODE_SPACE,KEYBOARD,KeyCharacterMap.FULL)&&!player.playing,"a keyboard's space outside a field must pause");

    // Compose is one view that says where in it the focused field is. A comment field beside or under the video can
    // be seen: the keyboard types into it, except Back, Escape and OK, which type nothing.
    window("EMBEDDED"); View compose=activity.window.decor.add(new View()); compose.at(0,0,1920,1080); compose.editor=true; activity.focus=compose;
    compose.field=new android.graphics.Rect(1200,1000,1900,1060);
    check(!press(KeyEvent.KEYCODE_SPACE,KEYBOARD,KeyCharacterMap.FULL)&&!press(KeyEvent.KEYCODE_DPAD_RIGHT,KEYBOARD,KeyCharacterMap.FULL)
        &&player.playing,"a keyboard's keys in a chat field were taken");
    check(press(KeyEvent.KEYCODE_BACK,KEYBOARD,KeyCharacterMap.FULL)&&press(KeyEvent.KEYCODE_ESCAPE,KEYBOARD,KeyCharacterMap.FULL)
        &&activity.backs==2,"a keyboard's Back and Escape in a chat field: "+activity.backs);
    check(press(KeyEvent.KEYCODE_DPAD_CENTER,KEYBOARD,KeyCharacterMap.FULL)&&!player.playing,"OK of a remote that says it is a keyboard");
    // The search field keeps the focus behind the video: a remote that calls itself a full keyboard still pauses.
    player.playing=true; compose.field=new android.graphics.Rect(232,60,1852,150);
    check(press(KeyEvent.KEYCODE_SPACE,KEYBOARD,KeyCharacterMap.FULL)&&!player.playing,"space went to a field the video covers");
    int before=player.position;
    check(press(KeyEvent.KEYCODE_DPAD_RIGHT,KEYBOARD,KeyCharacterMap.FULL)&&player.position==before+10_000,"right went to a field the video covers");
    WindowInsets.keyboard=true;
    check(!press(KeyEvent.KEYCODE_SPACE,KEYBOARD,KeyCharacterMap.FULL),"with the on-screen keyboard up the field has the keys");
    WindowInsets.keyboard=false;
  }
}
'''

if __name__ == '__main__':
    run('RumbleRemoteProbe', [], PROBE, ['back', 'keys', 'typing'], extra=DOUBLES)
