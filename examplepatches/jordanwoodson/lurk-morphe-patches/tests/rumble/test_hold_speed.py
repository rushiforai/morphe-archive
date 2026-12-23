#!/usr/bin/env python3
"""Run Rumble's production Hold for 2x speed (RumbleHoldSpeed, through RumbleTouch) on the JVM.

A finger held still on a playing recording plays it at 2x until it lifts, Rumble gets one cancel in place of the
press, and the speed goes back to the one it had. A tap, a drag, a second finger, the edges, a paused video, a live
stream, an ad, an open sheet, picture-in-picture, TalkBack, a video that already plays at 2x and the switch off are
left to Rumble.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, ROOT, STUBS, run  # noqa: E402
from test_gestures import DOUBLES as WINDOW  # noqa: E402

SOURCE = (ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'rumble/RumbleHoldSpeed.java').read_text()
BRIDGES = {
    'speed': 'return ((bridge.Player) player).speed;',
    'setSpeed': '((bridge.Player) player).set(speed, mode);',
    'twice': 'return "2x";',
    'hold': 'return "Hold";',
    'recording': 'return ((bridge.Player) player).recording;',
    'content': 'return ((bridge.Player) player).content;',
}


def bridged():
    """RumbleHoldSpeed with each empty bridge stub's body replaced, as the patch replaces them."""
    source = SOURCE
    for name, body in BRIDGES.items():
        pattern = re.compile(r'(private static \w+ ' + name + r'\([^)]*\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in RumbleHoldSpeed'
    return source


DOUBLES = WINDOW | {
    'io/github/jordanwoodson/extension/shared/rumble/Caller.java': None,
    'bridge/Player.java': '''package bridge; public class Player {public final Object content=new Object(),ad=new Object();
        public Object shown=content,speed="1x"; public boolean playing=true,recording=true; public String sets="";
        public void set(Object s,Object mode){speed=s;sets+=s+"/"+mode+" ";} }''',
    'android/os/Handler.java': STUBS['android/os/Handler.java'].replace(
        'public boolean post(Runnable r)', 'public boolean postAtTime(Runnable r,long at){return postDelayed(r,at-now);} public static long now(){return now;}\n          public boolean post(Runnable r)'),
    'android/os/SystemClock.java': 'package android.os; public class SystemClock {public static long uptimeMillis(){return Handler.now();} }',
    'android/view/ViewConfiguration.java': STUBS['android/view/ViewConfiguration.java'].replace(
        'public int getScaledTouchSlop', 'public static int getLongPressTimeout(){return 400;} public int getScaledTouchSlop'),
    'android/view/View.java': WINDOW['android/view/View.java'].replace(
        'public boolean isShown()', 'public int buzzes; public boolean performHapticFeedback(int i){buzzes++;return true;} public boolean isShown()'),
    'android/view/MotionEvent.java': WINDOW['android/view/MotionEvent.java'].replace(
        'public void recycle()', '''public static MotionEvent obtain(long d,long t,int a,float x,float y,int m){return new MotionEvent(a,x,y);}
        final long down=android.os.Handler.now(); public long getDownTime(){return down;} public void recycle()'''),
    PACKAGE + 'rumble/RumblePausedInfo.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumblePausedInfo {
        static void onTouch(android.app.Activity a,android.view.MotionEvent e){} }''',
    PACKAGE + 'rumble/RumbleRemote.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class RumbleRemote {
        public static bridge.Player player; public static android.view.View frame; public static boolean sheet;
        static Object pagePlayer(android.app.Activity a,android.view.View[] shown){shown[0]=frame;return player;}
        static boolean isPlaying(Object p){return player.playing;} static boolean sheetOpen(){return sheet;}
        static Object viewPlayer(android.view.View v){return player.shown;} }''',
    PACKAGE + 'rumble/RumbleHoldSpeed.java': bridged(),
}

PROBE = r'''
import android.app.Activity;
import android.os.Handler;
import android.view.*;
import android.widget.TextView;
import bridge.Player;
import io.github.jordanwoodson.extension.shared.rumble.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumbleHoldSpeedProbe {
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static Activity activity; static View frame; static Player player;
  /** A 1600x720 landscape window with the video in the middle of it. */
  static void window(){
    activity=new Activity(); activity.window.decor.at(0,0,1600,720);
    frame=new androidx.media3.ui.AspectRatioFrameLayout().at(160,0,1280,720); activity.window.decor.addView(frame,null);
    player=new Player(); RumbleRemote.player=player; RumbleRemote.frame=frame; RumbleRemote.sheet=false; Activity.audio.volume=5;
  }
  static boolean send(int action,float x,float y){return RumbleTouch.dispatch(activity,new MotionEvent(action,x,y));}
  static String indicator(){for(View v:activity.window.decor.children)if(v instanceof TextView)return ((TextView)v).text; return null;}
  /** A press of a second: whether Rumble got all of it and the speed was never touched. */
  static boolean left(float x,float y){
    boolean taken=send(MotionEvent.ACTION_DOWN,x,y); Handler.advance(1000); taken|=send(MotionEvent.ACTION_MOVE,x,y);
    taken|=send(MotionEvent.ACTION_UP,x,y); return !taken&&player.sets.isEmpty()&&activity.window.cancels==0&&indicator()==null;}

  public static void main(String[] a){
    window(); check(left(800,360),"unregistered");
    Settings.values.put("hold_speed","false"); check(left(800,360),"off");
    Settings.values.put("hold_speed","true"); Settings.values.put("player_gestures","true");

    window(); check(!send(MotionEvent.ACTION_DOWN,800,360),"Rumble must see the finger go down");
    Handler.advance(399); check(player.sets.isEmpty(),"too early"); Handler.advance(1);
    check(player.sets.equals("2x/Hold ")&&activity.window.cancels==1&&frame.buzzes==1&&"2x speed".equals(indicator()),"held: "+player.sets);
    check(send(MotionEvent.ACTION_MOVE,900,100)&&send(MotionEvent.ACTION_POINTER_DOWN,900,100)&&player.speed.equals("2x"),"a hold keeps the touch");
    check(send(MotionEvent.ACTION_UP,900,100)&&player.sets.equals("2x/Hold 1x/null ")&&indicator()==null&&activity.window.cancels==1,"let go: "+player.sets);
    player.speed="1.5x"; player.sets=""; send(MotionEvent.ACTION_DOWN,800,360); Handler.advance(400); send(MotionEvent.ACTION_CANCEL,800,360);
    check(player.sets.equals("2x/Hold 1.5x/null "),"the picked speed must come back: "+player.sets);

    // The window loses the finger, and the next touch finds the video still fast.
    window(); send(MotionEvent.ACTION_DOWN,800,360); Handler.advance(400); send(MotionEvent.ACTION_DOWN,800,360);
    check(player.speed.equals("1x"),"a lost touch left the video fast"); send(MotionEvent.ACTION_UP,800,360);
    // The next video starts during the hold, at its own speed.
    window(); send(MotionEvent.ACTION_DOWN,800,360); Handler.advance(400); player.speed="1.25x"; player.sets=""; send(MotionEvent.ACTION_UP,800,360);
    check(player.sets.isEmpty(),"the next video's speed was changed");
    // It pauses while the finger waits.
    window(); send(MotionEvent.ACTION_DOWN,800,360); player.playing=false; Handler.advance(400);
    check(player.sets.isEmpty()&&!send(MotionEvent.ACTION_UP,800,360),"paused before the hold");

    window(); send(MotionEvent.ACTION_DOWN,800,360); check(!send(MotionEvent.ACTION_UP,800,360),"a tap"); Handler.advance(1000); check(player.sets.isEmpty(),"a tap");
    window(); send(MotionEvent.ACTION_DOWN,800,360); send(MotionEvent.ACTION_MOVE,820,360); Handler.advance(1000); check(player.sets.isEmpty(),"a drag");
    window(); send(MotionEvent.ACTION_DOWN,800,360); send(MotionEvent.ACTION_POINTER_DOWN,800,360); Handler.advance(1000); check(player.sets.isEmpty(),"a second finger");
    // A swipe for the volume is still one with both switches on.
    window(); send(MotionEvent.ACTION_DOWN,1300,360); check(send(MotionEvent.ACTION_MOVE,1300,200),"the swipe wasn't taken");
    send(MotionEvent.ACTION_MOVE,1300,150); Handler.advance(1000); send(MotionEvent.ACTION_UP,1300,150);
    check(Activity.audio.volume>5&&player.sets.isEmpty(),"swipe: volume "+Activity.audio.volume+", "+player.sets);

    window(); check(left(800,40),"the top edge"); window(); check(left(800,700),"the bottom edge"); window(); check(left(60,360),"beside the video");
    window(); player.playing=false; check(left(800,360),"paused");
    window(); player.recording=false; check(left(800,360),"a live stream");
    window(); player.shown=player.ad; check(left(800,360),"an ad");
    window(); player.speed="2x"; check(left(800,360),"already 2x");
    window(); RumbleRemote.sheet=true; check(left(800,360),"a sheet over the video");
    window(); activity.pip=true; check(left(800,360),"picture-in-picture");
    window(); activity.accessibility.talkBack=true; check(left(800,360),"TalkBack");
    window(); RumbleRemote.player=null; check(!send(MotionEvent.ACTION_DOWN,800,360),"no video page"); Handler.advance(1000); check(activity.window.cancels==0,"no video page");
    System.out.println("PASS: Rumble hold for 2x speed "+checks+" checks");
  }
}
'''

if __name__ == '__main__':
    run('RumbleHoldSpeedProbe', ['ScreenBrightness.java', 'rumble/RumbleGestures.java', 'rumble/RumbleTouch.java'], PROBE, extra=DOUBLES)
