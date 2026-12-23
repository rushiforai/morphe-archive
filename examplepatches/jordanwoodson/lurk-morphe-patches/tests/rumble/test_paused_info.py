#!/usr/bin/env python3
"""Run Rumble's production Video info while paused (RumblePausedInfo) on the JVM with small view doubles.

What is checked is when the bar over the paused video comes and goes: after a pause with the remote's keys or a mouse
pointer, and after any pause on a device without a touchscreen; never after a finger's, a stream that buffers, a
video that ended or with the switch off. It steps aside while Rumble's own controls or one of its sheets are up. The
patch-time bridges are swapped for reads of a small player, as the patch swaps them for calls into Rumble and Media3.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, ROOT, STUBS, run  # noqa: E402

INFO = (ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'rumble/RumblePausedInfo.java').read_text()
BRIDGES = {
    'video': 'return player;',
    'title': 'return "A title";',
    'channel': 'return "A channel";',
    'playing': 'return ((bridge.Player) player).playing;',
    'media': 'return view instanceof bridge.PlayerView ? ((bridge.PlayerView) view).player : null;',
    'playWhenReady': 'return ((bridge.Player) media).playWhenReady;',
    'position': 'return 5000L;',
    'duration': 'return 60000L;',
}


def bridged():
    """RumblePausedInfo with each empty bridge stub's body replaced, as the patch replaces them."""
    source = INFO
    for name, body in BRIDGES.items():
        pattern = re.compile(r'(private static [\w.]+ ' + name + r'\((?:Object|View) \w+\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in RumblePausedInfo'
    return source


PARAMS = 'MATCH_PARENT=-1,WRAP_CONTENT=-2'
DOUBLES = {
    'bridge/Player.java': 'package bridge; public class Player {public boolean playing=true,playWhenReady=true;}',
    'bridge/PlayerView.java': 'package bridge; public class PlayerView extends android.view.ViewGroup {public Player player;}',
    'android/R.java': 'package android; public class R {public static class attr {public static final int progressBarStyleHorizontal=1;}}',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public final android.view.Window window=new android.view.Window(); public android.view.Window getWindow(){return window;} }''',
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int TOUCHSCREEN_NOTOUCH=1,ORIENTATION_LANDSCAPE=2; public int touchscreen=3,orientation; }''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public static final Configuration CURRENT=new Configuration(); public Configuration getConfiguration(){return CURRENT;}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} }''',
    'android/content/res/ColorStateList.java': '''package android.content.res; public class ColorStateList {
        public static ColorStateList valueOf(int c){return null;} }''',
    'android/graphics/Rect.java': STUBS['android/graphics/Rect.java'].replace('public class Rect {', '''public class Rect {public Rect(){}
        public boolean isEmpty(){return left>=right||top>=bottom;} public int hashCode(){return left;}
        public boolean equals(Object o){Rect r=(Rect)o;return r!=null&&r.left==left&&r.top==top&&r.right==right&&r.bottom==bottom;}''', 1),
    'android/graphics/Typeface.java': 'package android.graphics; public class Typeface {public static final Typeface DEFAULT_BOLD=null;}',
    'android/graphics/drawable/GradientDrawable.java': '''package android.graphics.drawable; public class GradientDrawable {
        public enum Orientation {TOP_BOTTOM} public GradientDrawable(Orientation o,int[] c){} }''',
    'android/os/SystemClock.java': '''package android.os; public class SystemClock {public static long now=50_000;
        public static long uptimeMillis(){return now;} }''',
    'android/text/TextUtils.java': '''package android.text; public class TextUtils {public enum TruncateAt {END}
        public static boolean isEmpty(CharSequence s){return s==null||s.length()==0;} }''',
    'android/view/Gravity.java': 'package android.view; public class Gravity {public static final int TOP=48,LEFT=3,BOTTOM=80,CENTER_VERTICAL=16;}',
    'android/view/InputDevice.java': '''package android.view; public class InputDevice {
        public static final int SOURCE_TOUCHSCREEN=0x1002,SOURCE_MOUSE=0x2002;}''',
    'android/view/MotionEvent.java': '''package android.view; public class MotionEvent {public static final int ACTION_DOWN=0,ACTION_UP=1;
        final int action,source; public MotionEvent(int a,int s){action=a;source=s;} public int getActionMasked(){return action;}
        public boolean isFromSource(int s){return (source&s)==s;} }''',
    'android/view/View.java': '''package android.view; public class View implements ViewParent {
        public static final int VISIBLE=0,INVISIBLE=4,GONE=8,IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS=4;
        public int width=1280,height=720,visibility; public ViewGroup parent; public ViewParent getParent(){return parent;}
        public int getVisibility(){return visibility;} public void setVisibility(int v){visibility=v;}
        public boolean isShown(){return visibility==VISIBLE;} public boolean isAttachedToWindow(){return true;}
        public boolean getGlobalVisibleRect(android.graphics.Rect r){r.right=width;r.bottom=height;return true;}
        public void setPadding(int l,int t,int r,int b){} public void setBackground(Object o){}
        public void setImportantForAccessibility(int i){} }''',
    'android/view/ViewGroup.java': f'''package android.view; public class ViewGroup extends View {{
        public static class LayoutParams {{public static final int {PARAMS}; public int width;}}
        public final java.util.List<View> children=new java.util.ArrayList<>();
        public void addView(View v,Object p){{children.add(v);v.parent=this;}} public void removeView(View v){{children.remove(v);v.parent=null;}} }}''',
    'android/view/Window.java': '''package android.view; public class Window {public final android.widget.FrameLayout decor=new android.widget.FrameLayout(null);
        public View getDecorView(){return decor;} }''',
    'android/widget/FrameLayout.java': '''package android.widget; public class FrameLayout extends android.view.ViewGroup {
        public FrameLayout(android.content.Context c){}
        public static class LayoutParams extends android.view.ViewGroup.LayoutParams {public int leftMargin,topMargin;
          public LayoutParams(int w,int h,int g){}} }''',
    'android/widget/LinearLayout.java': '''package android.widget; public class LinearLayout extends android.view.ViewGroup {
        public static final int VERTICAL=1,HORIZONTAL=0; public LinearLayout(android.content.Context c){}
        public void setOrientation(int o){} public void setGravity(int g){}
        public static class LayoutParams extends android.view.ViewGroup.LayoutParams {public int leftMargin,topMargin;
          public LayoutParams(int w,int h){} public LayoutParams(int w,int h,float g){}} }''',
    'android/widget/ProgressBar.java': '''package android.widget; public class ProgressBar extends android.view.View {
        public ProgressBar(android.content.Context c,Object a,int s){} public void setMax(int m){} public void setIndeterminate(boolean b){}
        public void setProgressTintList(Object o){} public void setProgressBackgroundTintList(Object o){} public void setProgress(int p){} }''',
    'android/widget/TextView.java': '''package android.widget; public class TextView extends android.view.View {
        public TextView(android.content.Context c){} public void setTextColor(int c){} public void setTextSize(int s){}
        public void setEllipsize(Object o){} public void setShadowLayer(float r,float x,float y,int c){} public void setTypeface(Object t){}
        public void setMaxLines(int n){} public void setText(String s){} }''',
    PACKAGE + 'rumble/RumbleRemote.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumbleRemote {
        public static boolean sheet; public static Object player; public static android.view.View frame;
        static boolean sheetOpen(){return sheet;} static boolean embedded(Object p,Object media){return p==media;}
        static Object pagePlayer(android.app.Activity a,android.view.View[] shown){shown[0]=frame;return player;} }''',
    # In the class's package: the methods RumbleRemote and RumbleTouch call aren't public.
    PACKAGE + 'rumble/Caller.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class Caller {
        public static void touch(android.app.Activity a,int action,int source){RumblePausedInfo.onTouch(a,new android.view.MotionEvent(action,source));}
        public static void remote(android.app.Activity a,Object player,boolean paused){RumblePausedInfo.onRemote(a,RumbleRemote.frame,player,paused);}
        public static void seen(android.app.Activity a){RumblePausedInfo.seen(a);} }''',
    PACKAGE + 'rumble/RumblePausedInfo.java': bridged(),
}

PROBE = r'''
import android.app.Activity;
import android.content.res.*;
import android.os.*;
import android.view.*;
import bridge.*;
import io.github.jordanwoodson.extension.shared.rumble.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumblePausedInfoProbe {
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static Activity activity; static Player player;
  static void window(){
    activity=new Activity(); player=new Player(); PlayerView view=new PlayerView(); view.player=player;
    View frame=new View(); view.addView(frame,null); RumbleRemote.frame=frame; RumbleRemote.player=player; RumbleRemote.sheet=false;
  }
  /** What lies over the window: nothing, the bar, or the bar stepped aside. */
  static String bar(){java.util.List<View> over=activity.window.decor.children;
    return over.isEmpty()?"none":over.size()>1?"several":over.get(0).visibility==View.VISIBLE?"shown":"aside";}
  static void bar(String want,String when){check(bar().equals(want),when+": "+bar()+", not "+want);}
  static void click(int source){Caller.touch(activity,MotionEvent.ACTION_DOWN,source);Caller.touch(activity,MotionEvent.ACTION_UP,source);}
  static void playing(boolean now,boolean wants){player.playing=now;player.playWhenReady=wants;RumblePausedInfo.onPlayingChanged(now);Handler.advance(1000);}
  static void pause(){playing(false,false);}
  static void play(){playing(true,true);}
  static void later(long millis){SystemClock.now+=millis;}

  public static void main(String[] args){
    Settings.values.put("remote_paused_info","true");
    int mouse=InputDevice.SOURCE_MOUSE,finger=InputDevice.SOURCE_TOUCHSCREEN;
    window(); pause(); bar("none","no key or touch yet, so no window to draw in");
    Caller.seen(activity); player.playing=true; pause(); bar("none","a pause from elsewhere on a phone");
    play(); click(mouse); pause(); bar("shown","a pause by the pointer");
    play(); bar("none","playing again");
    click(finger); pause(); bar("none","a pause by a finger");
    play(); click(mouse); click(finger); pause(); bar("none","a finger after the pointer");
    play(); click(mouse); later(5000); pause(); bar("none","a pause long after the click");
    play(); click(mouse); playing(false,true); bar("none","a stall or the end after a click");
    play(); click(mouse); player.playing=false; player.playWhenReady=false; RumblePausedInfo.onPlayingChanged(false);
    player.playing=true; player.playWhenReady=true; RumblePausedInfo.onPlayingChanged(true); Handler.advance(1000);
    bar("none","stopped for a moment (another quality)");
    RumbleRemote.player=null; click(mouse); pause(); bar("none","a pause that isn't on the video page"); RumbleRemote.player=player; play();

    // Rumble's own controls are up after a click; the bar waits until they go.
    RumbleControls.onEmbedded(true,false,player); click(mouse); pause(); bar("aside","Rumble's controls are up");
    RumbleControls.onEmbedded(false,false,player); Handler.advance(0); bar("shown","Rumble's controls went");
    RumbleControls.onFullScreen(true,false,player); Handler.advance(0); bar("aside","Rumble's full screen controls came");
    RumbleControls.onFullScreen(false,false,player); RumbleRemote.sheet=true; Handler.advance(1000); bar("aside","a sheet is up");
    RumbleRemote.sheet=false; RumbleControls.onEmbedded(true,false,new Player()); Handler.advance(1000); bar("shown","another player's controls");
    play(); bar("none","playing again");

    // The remote's own pause says so itself, and the listener's word on it changes nothing.
    player.playing=false; player.playWhenReady=false; Caller.remote(activity,player,true); bar("shown","a pause by the remote");
    RumblePausedInfo.onPlayingChanged(false); Handler.advance(1000); bar("shown","and the player's report of it");
    player.playing=true; Caller.remote(activity,player,false); bar("none","played by the remote");

    // A TV box has no touchscreen: whatever paused it, the bar shows.
    Resources.CURRENT.touchscreen=Configuration.TOUCHSCREEN_NOTOUCH;
    play(); later(60_000); pause(); bar("shown","any pause without a touchscreen");
    play(); playing(false,true); bar("none","a stall without a touchscreen");
    Settings.values.put("remote_paused_info","false"); play(); pause(); click(mouse); play(); pause(); bar("none","switched off");
    Settings.values.clear(); play(); pause(); bar("none","unregistered");
    System.out.println("PASS: Rumble paused info "+checks+" checks");
  }
}
'''

if __name__ == '__main__':
    run('RumblePausedInfoProbe', ['rumble/RumbleControls.java'], PROBE, extra=DOUBLES)
