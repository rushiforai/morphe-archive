#!/usr/bin/env python3
"""Run Kick's production Keep the chosen quality logic (KickQuality, with KickPlayer's ceilings) on the JVM.

Usage: python3 tests/kick/test_quality.py
Requires the configured JDK; no APK, Android SDK or device. The bridges are filled with calls into a player double, as
the patches fill them with calls into Kick's player. The double sets a ceiling the way Kick's player does: the field at
once, the track selection (where the smallest size goes in) later on the main thread. It loads sources and picks
qualities the way Kick's player store does, and picks a track by Media3's rule: with a smallest and a largest size only
a track within both plays, else the best one below the largest.

Checks that a picked quality is held and starts the next players, that Auto ends it, the mobile-data limit, the
quality menu's answer, streams without that quality, upright videos and the clip editor; that the second stall within
a minute or eight seconds without playing goes down a quality, while seeks, picks, pauses and single stalls don't, and
that the pick is tried again later; and that nothing at all is set or stored while the switch is off.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run  # noqa: E402
import test_speed  # noqa: E402

KICK = 'io/github/jordanwoodson/extension/shared/kick/'
SOURCES = Path(__file__).resolve().parents[2] / 'extensions/shared/src/main/java'
BRIDGES = {
    'KickPlayer': {
        'playerContext': 'return new Context();',
        'videoTracks': 'return ((bridge.Player) player).tracks();',
        'trackHeight': 'return ((int[]) track)[1];',
        'sizeWidth': 'return ((int[]) size)[0];',
        'sizeHeight': 'return ((int[]) size)[1];',
        'videoSize': 'return new int[]{width, height};',
    },
    'KickQuality': {
        'exoPlayer': 'return ((bridge.Player) player).exo;',
        'playing': 'return ((bridge.Player) player).playing;',
        'setMaxResolution': '((bridge.Player) player).setMaxResolution((int[]) size);',
        'setMinVideoSize': '((bridge.Player.Builder) builder).min = height;',
    },
    'KickSpeed': {'id': 'return ((bridge.Player) player).id;'},
}


def bridged(name):
    """The class with its empty bridge stubs' bodies replaced, as the patches replace them."""
    source = (SOURCES / KICK / f'{name}.java').read_text()
    for bridge, body in BRIDGES[name].items():
        pattern = re.compile(r'((?:private )?static [\w.<>?]+ ' + bridge + r'\([^)]*\) \{)\s*(?:return \w+;\s*)?(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one empty {bridge} stub in {name}'
    return source


DOUBLES = {
    'bridge/Player.java': '''package bridge;
        import io.github.jordanwoodson.extension.shared.kick.*;
        import java.util.*;
        public class Player {
          public static class Builder {public int min; public int[] max;}
          public String id="MainPlayer"; public boolean playing=true; public final Object exo=new Object();
          public int[] ceiling; public int min; public int[] max; public int builds;
          public List<int[]> tracks=new ArrayList<>(), loaded=new ArrayList<>();
          public Player(int... heights){for(int h:heights)loaded.add(new int[]{h*16/9,h});}
          public List<int[]> tracks(){KickPlayer.onVideoTracksRead(this);return tracks;}
          // Kick's own code, patched: prepare(), setMaxResolution(), its main-thread half and getMaxResolution().
          public void prepare(){KickQuality.onLoad(this);tracks=new ArrayList<>();if(ceiling==null)build(null);}
          public void setMaxResolution(int[] size){size=(int[])KickQuality.maxResolution(this,size);ceiling=size;
            int[] set=size;new android.os.Handler(null).post(()->build(set));}
          void build(int[] size){Builder b=new Builder();b.min=min;b.max=size;KickQuality.constrain(exo,b);
            min=b.min;max=b.max;builds++;}
          public int[] getMaxResolution(){return (int[])KickQuality.picked(this,ceiling);}
          // Kick's JavaScript: a source is ready, Auto, a pick, and what the quality menu ticks.
          public void sourceLoad(){tracks=loaded;int[] c=getMaxResolution();if(c==null||c[1]==0)auto();}
          public void auto(){int[] best={0,0};for(int[] t:tracks())if(t[1]<=720&&t[1]>best[1])best=t;
            if(best[1]>0)setMaxResolution(best);}
          public void pick(int height){for(int[] t:loaded)if(t[1]==height){setMaxResolution(t);return;}throw new AssertionError(height);}
          public String ticked(){int[] c=getMaxResolution();return c==null?"Auto":c[1]+"p";}
          /** The heights Media3 may play. */
          public String plays(){StringBuilder in=new StringBuilder();int best=0,low=0;
            for(int[] t:loaded){if(max!=null&&t[1]>max[1]){if(low==0||t[1]<low)low=t[1];continue;}
              best=Math.max(best,t[1]);if(t[1]>=min)in.append(in.length()>0?",":"").append(t[1]);}
            return in.length()>0?in.toString():String.valueOf(best>0?best:low);}
          public void state(int state){KickQuality.onPlaybackState(this,state);}
        }''',
    'android/os/SystemClock.java': '''package android.os; public class SystemClock {
        public static long uptimeMillis(){return 1000+Handler.now;} }''',
    'android/content/SharedPreferences.java': '''package android.content; public class SharedPreferences {
        public final java.util.Map<String,Object> values=new java.util.HashMap<>();
        public int getInt(String k,int d){Object v=values.get(k);return v==null?d:(Integer)v;}
        public float getFloat(String k,float d){return d;}
        public Editor edit(){return new Editor();}
        public class Editor {public Editor putInt(String k,int v){values.put(k,v);return this;}
          public Editor putFloat(String k,float v){return this;} public void apply(){}} }''',
    'android/content/Context.java': test_speed.DOUBLES['android/content/Context.java'].replace(
        'MODE_PRIVATE=0;', 'MODE_PRIVATE=0; public static final String AUDIO_SERVICE="audio";'),
    'io/github/jordanwoodson/extension/shared/Network.java': '''package io.github.jordanwoodson.extension.shared;
        public class Network {public static boolean metered;
        public static boolean isMetered(android.content.Context c){return metered;} }''',
    'android/media/AudioManager.java': '''package android.media; public class AudioManager {
        public static final int AUDIOFOCUS_LOSS=-1,AUDIOFOCUS_LOSS_TRANSIENT=-2,AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK=-3,
          MODE_RINGTONE=1,MODE_IN_CALL=2,MODE_IN_COMMUNICATION=3;
        public int getMode(){return 0;} public boolean isMusicActive(){return false;}
        public interface OnAudioFocusChangeListener {void onAudioFocusChange(int change);} }''',
    'io/github/jordanwoodson/extension/shared/SleepTimer.java': '''package io.github.jordanwoodson.extension.shared;
        public class SleepTimer {public static void setPauseAction(Runnable r){} public static void onPlay(Object p){}
        public static void onStop(Object p){} public static java.util.List<Object> started(){return java.util.List.of();} }''',
    'io/github/jordanwoodson/extension/shared/settings/Settings.java':
        test_speed.DOUBLES['io/github/jordanwoodson/extension/shared/settings/Settings.java'],
}

PROBE = r'''
package io.github.jordanwoodson.extension.shared.kick;
import android.content.Context;
import android.os.Handler;
import bridge.Player;
import io.github.jordanwoodson.extension.shared.Network;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.util.Map;

public class QualityChecks {
  static final int BUFFERING=2, READY=3, ENDED=4;
  static final int[] STREAM={1080,720,480,360,160};
  static int failures;
  static void check(boolean ok,String what){System.out.println((ok?"ok  ":"FAIL ")+what);if(!ok)failures++;}
  static void is(String found,String expected,String what){check(found.equals(expected),what+(found.equals(expected)?"":": "+found+", not "+expected));}
  static Map<String,Object> stored(){return Context.state.values;}
  static void on(boolean on){Settings.values.put("pin_quality",String.valueOf(on));KickQuality.on=null;}

  /** A source loads and plays, as Kick does it. */
  static Player load(Player player){
    player.prepare(); player.state(BUFFERING); Handler.advance(300);
    player.sourceLoad(); Handler.advance(200); player.state(READY); Handler.advance(5000);
    return player;
  }
  static Player stream(int... heights){return load(new Player(heights));}
  static void stall(Player player,long millis){player.state(BUFFERING);Handler.advance(millis);player.state(READY);}

  public static void main(String[] a){
    off(); pick(); others(); metered(); slow(); patient();
    if(failures>0){System.out.println("FAIL: "+failures+" check(s)");System.exit(1);}
    System.out.println("PASS: Keep the chosen quality");
  }

  static void off(){
    for(String state:new String[]{"unregistered","off"}){
      if(state.equals("off"))on(false);
      stored().put("quality",480);
      Player player=stream(STREAM);
      check(player.min==0&&player.max[1]==720&&player.builds==2,state+": a stream starts as Kick starts it");
      player.pick(480); Handler.advance(100);
      check(player.min==0&&player.max[1]==480&&player.getMaxResolution()==player.ceiling,state+": a pick is a ceiling");
      stall(player,20000); stall(player,20000);
      check(player.builds==3&&stored().get("quality").equals(480),state+": stalls change nothing, nothing is stored");
      stored().clear();
    }
  }

  static void pick(){
    on(true);
    Player player=stream(STREAM);
    is(player.plays(),"720,480,360,160","on, nothing picked yet: Auto"); is(player.ticked(),"Auto","and the menu says so");
    check(stored().isEmpty(),"and nothing is stored");
    player.pick(480); is(player.ticked(),"480p","the menu ticks a pick at once"); Handler.advance(100);
    is(player.plays(),"480","only the picked quality plays");
    Player next=new Player(STREAM); next.prepare(); Handler.advance(1);
    is(next.plays(),"480","the next stream starts at it, before its tracks are known");
    next.sourceLoad(); Handler.advance(100);
    is(next.plays(),"480","and stays when they are"); is(next.ticked(),"480p","and its menu ticks it");
    next.pick(720); Handler.advance(100); is(next.plays(),"720","another pick, of the height Kick starts at");
    load(next); is(next.plays(),"720","holds for the same player's next source");
    next.auto(); is(next.ticked(),"Auto","Auto"); Handler.advance(100);
    is(next.plays(),"720,480,360,160","ends it"); load(next); is(next.plays(),"720,480,360,160","for the next source");
    is(stream(STREAM).plays(),"720,480,360,160","and the next player");
  }

  static void others(){
    stored().put("quality",480);
    Player player=stream(1080,720,360,160);
    is(player.plays(),"360","a stream without that quality plays the next one below"); is(player.ticked(),"360p","ticked too");
    check(stored().get("quality").equals(480),"and the pick is kept for the next");
    player=stream(1080,720); is(player.plays(),"720","one that has only higher ones plays the lowest"); is(player.ticked(),"720p","ticked too");
    Player editor=new Player(STREAM); editor.id="ClipCreator"; load(editor);
    check(editor.min==0&&editor.max[1]==720&&editor.getMaxResolution()==editor.ceiling,"the clip editor stays Kick's");
    editor.pick(360); Handler.advance(100);
    check(editor.min==0&&stored().get("quality").equals(480),"also a pick there");
    player=new Player(); player.loaded.add(new int[]{1080,1920}); player.loaded.add(new int[]{720,1280}); player.loaded.add(new int[]{480,852});
    load(player); player.pick(1280); Handler.advance(100);
    check(player.plays().equals("1280")&&stored().get("quality").equals(720),"an upright 720x1280 is held, and is 720p for the next");
    stored().put("quality","text"); is(stream(STREAM).plays(),"720,480,360,160","an unreadable stored quality is ignored");
  }

  static void metered(){
    Settings.values.put("quality_metered","480"); Network.metered=true;
    stored().put("quality",720);
    Player player=stream(STREAM);
    is(player.plays(),"480","on mobile data its limit holds a start"); is(player.ticked(),"480p","and the menu says so");
    check(stored().get("quality").equals(720),"without changing the pick");
    player.pick(720); Handler.advance(100); is(player.plays(),"720","but not a pick in the player");
    player.auto(); Handler.advance(100); is(player.plays(),"480,360,160","Auto is capped");
    stored().put("quality",360); is(stream(STREAM).plays(),"360","a lower kept quality stays");
    Network.metered=false; stored().put("quality",720); is(stream(STREAM).plays(),"720","and on Wi-Fi the kept one");
    Settings.values.remove("quality_metered");
  }

  static void slow(){
    stored().put("quality",480);
    Player player=stream(STREAM);
    stall(player,1000); Handler.advance(20000);
    is(player.plays(),"480","one short stall changes nothing");
    stall(player,1000); Handler.advance(100);
    is(player.plays(),"360,160","the second within a minute goes below it"); is(player.ticked(),"480p","the pick is still the pick");
    check(stored().get("quality").equals(480),"and stays kept");
    Handler.advance(3000); stall(player,1000); is(player.plays(),"360,160","one more stall there");
    Handler.advance(3000); stall(player,1000); Handler.advance(100); is(player.plays(),"160","and a second: the next one below");
    int builds=player.builds; stall(player,3000); stall(player,30000);
    check(player.builds==builds,"below the lowest there is none");
    Handler.advance(119000-30000); is(player.plays(),"160","almost two minutes without a stall"); // The last one began 30 s before.
    Handler.advance(2000); is(player.plays(),"480","after two the pick is tried again");
    player.state(BUFFERING); Handler.advance(1000); player.state(READY); Handler.advance(1000);
    stall(player,1000); is(player.plays(),"480","what that buffers is no stall");
    Handler.advance(1000); stall(player,1000); Handler.advance(100); is(player.plays(),"360,160","still too slow: below it again");
    Handler.advance(130000); is(player.plays(),"360,160","for longer this time");
    Handler.advance(111000); is(player.plays(),"480","four minutes");
    player.pick(360); Handler.advance(100); is(player.plays(),"360","another pick is held at once");
    Handler.advance(4000000); is(player.plays(),"360","and nothing of the last one comes back");

    stored().put("quality",480); player=stream(STREAM);
    player.state(BUFFERING); Handler.advance(7900); is(player.plays(),"480","almost eight seconds without playing");
    Handler.advance(200); is(player.plays(),"360,160","eight go below it");
    Handler.advance(8000); is(player.plays(),"160","and eight more to the next");
    Handler.advance(3600000); is(player.plays(),"160","offline for an hour: nothing is tried");
    player.state(READY); Handler.advance(120000); is(player.plays(),"480","until it played again");
    load(player); is(player.plays(),"480","another source starts at the pick");
    player=new Player(STREAM); player.prepare(); player.state(BUFFERING); Handler.advance(4000);
    player.sourceLoad(); Handler.advance(4100);
    is(player.plays(),"360,160","also when a source never got to play");
    player=stream(720,360); player.state(BUFFERING); Handler.advance(60000);
    is(player.plays(),"360","a stream that is already at its lowest stays");
  }

  static void patient(){
    Player player=stream(STREAM);
    stall(player,1000); Handler.advance(60000); stall(player,1000); Handler.advance(100);
    is(player.plays(),"480","two stalls more than a minute apart");
    player=stream(STREAM);
    for(int i=0;i<4;i++){KickQuality.onSeek(player);stall(player,1500);Handler.advance(3000);}
    is(player.plays(),"480","seeks aren't stalls");
    KickQuality.onSeek(player);player.state(BUFFERING);Handler.advance(8100);
    is(player.plays(),"360,160","but one that takes eight seconds is");
    player=stream(STREAM);
    for(int i=0;i<3;i++){player.pick(i%2==0?720:480);player.state(BUFFERING);Handler.advance(500);player.state(READY);Handler.advance(500);}
    is(player.plays(),"720","nor what a pick buffers");
    stored().put("quality",480);
    player=stream(STREAM); player.playing=false; stall(player,30000); stall(player,30000);
    is(player.plays(),"480","nor a paused player that buffers");
    player.state(BUFFERING); Handler.advance(20000); player.playing=true; Handler.advance(8000);
    is(player.plays(),"360,160","but still buffering once it should play is");
    player=stream(STREAM); player.state(BUFFERING); KickQuality.onClose(player); Handler.advance(60000);
    is(player.plays(),"480","a closed player is left alone");
    player.state(BUFFERING); Handler.advance(60000); is(player.plays(),"480","also by a late event");
    player=stream(STREAM); player.state(ENDED); Handler.advance(60000); is(player.plays(),"480","an ended one too");
    player=stream(STREAM); player.auto(); Handler.advance(100); int builds=player.builds; stall(player,20000); stall(player,20000);
    check(player.builds==builds,"on Auto there is nothing to let go of");
    stored().put("quality",480); int waiting=Handler.advanceLeft();
    player=stream(STREAM); player.state(BUFFERING); Handler.advance(8100); KickQuality.onClose(player);
    check(player.plays().equals("360,160")&&Handler.advanceLeft()<=waiting,"and closed below the pick: nothing is left waiting");
  }
}
'''


def main():
    from host_java import STUBS
    handler = STUBS['android/os/Handler.java'].replace(
        'public static void advance(', 'public static int advanceLeft(){return tasks.size();}\n          public static void advance(')
    run('KickQualityProbe', [], '''public class KickQualityProbe {
        public static void main(String[] a){io.github.jordanwoodson.extension.shared.kick.QualityChecks.main(a);} }''',
        extra=DOUBLES | {'android/os/Handler.java': handler, KICK + 'QualityChecks.java': PROBE.strip()}
        | {f'{KICK}{name}.java': bridged(name) for name in BRIDGES})


if __name__ == '__main__':
    main()
