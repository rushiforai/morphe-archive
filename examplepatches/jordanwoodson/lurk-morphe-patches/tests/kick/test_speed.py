#!/usr/bin/env python3
"""Run Kick's production playback speed logic (KickSpeed) on the JVM with a small player double.

Usage: python3 tests/kick/test_speed.py
Requires the configured JDK; no APK, Android SDK or device. KickSpeed's patch-time bridges (live, playing, speed,
setSpeed, videoPlayer) are filled with calls into the double, as the patch fills them with calls into Kick's player.

Default and Remember playback speed: with both off nothing is set or stored; a recording starts at the default speed
the first time it is ready and not again after a stall; a live stream goes to 1x; the clip editor is left alone; a speed picked in Kick's menu stands
for that player's next videos, and with Remember on for new players and after a restart too.

Hold for 2x speed: takes a playing recording only; the hold sets 2x and lifting puts the earlier speed back, unless the
speed was changed meanwhile; a recording that already plays at 2x is left alone.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run  # noqa: E402

PATH = 'io/github/jordanwoodson/extension/shared/kick/KickSpeed.java'
SOURCE = Path(__file__).resolve().parents[2] / 'extensions/shared/src/main/java' / PATH
BRIDGES = {
    'videoPlayer': 'return view;',
    'id': 'return ((bridge.Player) player).id;',
    'live': 'return ((bridge.Player) player).live;',
    'playing': 'return ((bridge.Player) player).playing;',
    'speed': 'return ((bridge.Player) player).speed;',
    'setSpeed': '((bridge.Player) player).set(speed);',
}


def bridged(bridges):
    """KickSpeed with each empty bridge stub's body replaced, as the patch replaces them (test_touch.py uses it too)."""
    source = SOURCE.read_text()
    for name, body in bridges.items():
        pattern = re.compile(r'(private static [\w.]+ ' + name + r'\([^)]*\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in KickSpeed'
    return source


DOUBLES = {
    # A player view that is its own player.
    'bridge/Player.java': '''package bridge; public class Player extends android.view.View {
        public boolean live,playing=true; public float speed=1; public int sets; public String id="MainPlayer";
        public void set(float s){speed=s;sets++;} }''',
    'android/content/SharedPreferences.java': '''package android.content; public class SharedPreferences {
        public final java.util.Map<String,Object> values=new java.util.HashMap<>();
        public float getFloat(String k,float d){Object v=values.get(k);return v==null?d:(Float)v;}
        public Editor edit(){return new Editor();}
        public class Editor {public Editor putFloat(String k,float v){values.put(k,v);return this;} public void apply(){}} }''',
    'android/content/Context.java': '''package android.content; public class Context {
        public static final int MODE_PRIVATE=0; public static final SharedPreferences state=new SharedPreferences();
        public android.content.res.Resources getResources(){return new android.content.res.Resources();}
        public Object getSystemService(String s){return null;}
        public SharedPreferences getSharedPreferences(String s,int m){
          if(!s.equals("lurk_kick"))throw new AssertionError(s);return state;} }''',
    'io/github/jordanwoodson/extension/shared/settings/Settings.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public class Settings {public static final java.util.Map<String,String> values=new java.util.HashMap<>();
        public static boolean isRegistered(String k){return values.containsKey(k);}
        public static boolean isEnabled(String k){return Boolean.parseBoolean(values.getOrDefault(k,"false"));}
        public static int getInt(String k){return Integer.parseInt(values.getOrDefault(k,"0"));}
        public static android.content.Context appContext(){return new android.content.Context();} }''',
}

PROBE = r'''
package io.github.jordanwoodson.extension.shared.kick;
import android.content.Context;
import android.os.Handler;
import bridge.Player;
import io.github.jordanwoodson.extension.shared.settings.Settings;

public class SpeedChecks {
  static int failures;
  static void check(boolean ok,String what){System.out.println((ok?"ok  ":"FAIL ")+what);if(!ok)failures++;}
  /** A source loads, stalls once while it does and is ready. */
  static void load(Player player){
    KickSpeed.onLoad(player); KickSpeed.onPlaybackState(player,2); KickSpeed.onPlaybackState(player,3);
  }
  static Player started(boolean live){Player player=new Player();player.live=live;load(player);return player;}

  public static void main(String[] a){
    start();
    hold();
    if(failures>0){System.out.println("FAIL: "+failures+" check(s)");System.exit(1);}
    System.out.println("PASS: Kick playback speed");
  }

  static void start(){
    Player player=started(false); KickSpeed.onPicked(player,1.5f); load(player);
    check(player.sets==0&&Context.state.values.isEmpty(),"unregistered: nothing is set or stored");
    Settings.values.put("default_speed","0"); Settings.values.put("remember_speed","false");
    player=started(false); KickSpeed.onPicked(player,1.5f); load(player);
    check(player.sets==0&&Context.state.values.isEmpty(),"both off: nothing is set or stored");

    Settings.values.put("default_speed","150");
    player=started(false);
    check(player.speed==1.5f&&player.sets==1,"a recording starts at the default speed: "+player.speed);
    player.speed=1; KickSpeed.onPlaybackState(player,2); KickSpeed.onPlaybackState(player,3);
    check(player.sets==1,"a stall later doesn't set it again");
    check(started(true).sets==0,"a live stream at 1x is left alone");
    player=new Player(); player.id="ClipCreator"; load(player);
    check(player.sets==0,"and so is the clip editor");
    player=new Player(); player.live=true; player.speed=1.5f; load(player);
    check(player.speed==1,"a live stream in a player that was faster goes to 1x");
    player=started(false); KickSpeed.onPicked(player,1.25f); player.speed=1.25f; load(player);
    check(player.speed==1.25f,"a pick stands for the same player's next video");
    player.live=true; load(player); player.live=false; load(player);
    check(player.speed==1.25f,"and for the one after a live stream: "+player.speed);
    check(started(false).speed==1.5f&&Context.state.values.isEmpty(),"another player starts at the default; nothing is stored");

    Settings.values.put("remember_speed","true");
    check(started(false).speed==1.5f,"Remember on without a pick yet: the default speed");
    KickSpeed.onPicked(new Player(),1.75f);
    check(started(false).speed==1.75f,"after a pick every recording starts at it, not at the default");
    check(started(true).speed==1,"but not a live stream");
    KickSpeed.onPicked(new Player(),1f);
    check(started(false).sets==0,"1x picked is remembered over the default too");
    Settings.values.put("default_speed","0"); KickSpeed.onPicked(new Player(),0.75f);
    check(started(false).speed==0.75f,"Remember works without a default speed");
    Settings.values.put("remember_speed","false");
    check(started(false).sets==0,"both off again: nothing is set");
    Settings.values.put("remember_speed","true"); Context.state.values.put("speed","text");
    check(started(false).sets==0,"an unreadable stored speed is ignored");
    Settings.values.clear(); Context.state.values.clear();
  }

  static void hold(){
    Player player=new Player();
    check(!KickSpeed.takes(player),"unregistered: a long press isn't taken");
    Settings.values.put("hold_speed","false"); check(!KickSpeed.takes(player),"nor while off");
    Settings.values.put("hold_speed","true"); check(KickSpeed.takes(player),"on: a playing recording is");
    player.live=true; check(!KickSpeed.takes(player),"a live stream isn't");
    player.live=false; player.playing=false; check(!KickSpeed.takes(player),"nor a paused recording");
    player.playing=true; player.speed=1.25f;
    check(KickSpeed.hold(player)&&player.speed==2,"the hold plays it at 2x");
    KickSpeed.release(); Handler.advance(0);
    check(player.speed==1.25f,"lifting puts the earlier speed back: "+player.speed);
    KickSpeed.release(); Handler.advance(0);
    check(player.sets==2,"a second end does nothing");
    KickSpeed.hold(player); player.speed=0.5f; KickSpeed.release(); Handler.advance(0);
    check(player.speed==0.5f,"a speed changed during the hold stays");
    player.speed=2; int sets=player.sets;
    check(!KickSpeed.hold(player)&&player.sets==sets,"already at 2x: nothing to do");
  }
}
'''


def main():
    run('KickSpeedProbe', [], '''public class KickSpeedProbe {public static void main(String[] a){
        io.github.jordanwoodson.extension.shared.kick.SpeedChecks.main(a);} }''', extra=DOUBLES | {
        PATH: bridged(BRIDGES), PATH.replace('KickSpeed', 'SpeedChecks'): PROBE.strip()})


if __name__ == '__main__':
    main()
