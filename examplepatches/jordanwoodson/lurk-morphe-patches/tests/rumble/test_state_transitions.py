#!/usr/bin/env python3
"""Run production Rumble identity/keyword, Guest chat, saved-speed and sleep-timer helpers without an APK or SDK.

speed, default-speed: on the video page only, not in feed previews and Shorts.
sleep: the sleep timer with a stream that buffers and a video that ends. Media3 reports "not playing" for a stall as for a pause; the
timer must tell them apart by the player's play-when-ready (a bridge the patch fills in, filled in here too).
cast: the sleep timer while Rumble plays on a TV, with the bridges to Rumble's cast player filled in.
"""
from pathlib import Path
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run, PACKAGE, ROOT

# RumblePlayback with its play-when-ready bridge filled in, as the Sleep timer patch fills it.
PLAYBACK = (ROOT / 'extensions/shared/src/main/java' / PACKAGE / 'rumble/RumblePlayback.java').read_text()
STUB = '''    private static boolean playWhenReady(Object listener) {
        return false;
    }'''
assert PLAYBACK.count(STUB) == 1
BRIDGED = PLAYBACK.replace(STUB, '''    private static boolean playWhenReady(Object listener) {
        try { return listener.getClass().getField("playWhenReady").getBoolean(listener); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }''')
# Its two bridges to the TV too: Rumble's cast player pauses it, which it reports like any other pause.
for name, body in (('castSetToPlay', 'return castReady;'), ('pauseCast', 'castPauses++; castReady = false; onCastPlaying(false); return true;')):
    stub = f'''    private static boolean {name}() {{
        return false;
    }}'''
    assert BRIDGED.count(stub) == 1
    BRIDGED = BRIDGED.replace(stub, f'    private static boolean {name}() {{ {body} }}')
BRIDGED = BRIDGED.replace('    private RumblePlayback() {', '    public static boolean castReady;\n    public static int castPauses;\n\n    private RumblePlayback() {', 1)

PROBE = '''
import java.lang.reflect.*;
import java.util.*;
import io.github.jordanwoodson.extension.shared.ChatFilter;
import io.github.jordanwoodson.extension.shared.rumble.RumbleChat;
import io.github.jordanwoodson.extension.shared.rumble.RumblePlayback;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumbleStateProbe {
  public static class User {long id;String userName;User(long i,String n){id=i;userName=n;}}
  public static class Dto {List<User> users;Dto(User... u){users=List.of(u);}}
  public static class Message {long userId=7,id=1;String text="hi";}
  enum Speed {NORMAL,FAST,SLOW,SPEED_1_5}
  enum Scope {VideoDetails,Other}
  /** The player service's listener, with the player's play-when-ready as the patched bridge reads it. */
  public static class Listener {public boolean playWhenReady;public int pauses;}
  static Listener listener=new Listener();
  static void play(){listener.playWhenReady=true;RumblePlayback.onPlayingChanged(listener,true);android.os.Handler.advance(0);}
  static void pause(){listener.playWhenReady=false;RumblePlayback.onPlayingChanged(listener,false);}
  static void stall(long millis){RumblePlayback.onPlayingChanged(listener,false);android.os.Handler.advance(millis);RumblePlayback.onPlayingChanged(listener,true);android.os.Handler.advance(0);}
  /** The end as Media3 reports it: the state (4), then "not playing", with the player still set to play. */
  static void end(){RumblePlayback.onPlaybackState(listener,4);RumblePlayback.onPlayingChanged(listener,false);}
  /** Another video in the same player, or the same one again: buffering (2), ready (3), playing. */
  static void begin(){listener.playWhenReady=true;RumblePlayback.onPlaybackState(listener,2);RumblePlayback.onPlaybackState(listener,3);
    RumblePlayback.onPlayingChanged(listener,true);android.os.Handler.advance(0);}
  /** The timer's pause as Rumble carries it out: play-when-ready cleared, and "not playing" reported if it was playing. */
  static void install(boolean[] playing)throws Exception{
    RumblePlayback.onPlayingChanged(null,false);
    io.github.jordanwoodson.extension.shared.SleepTimer.setPauseAction(()->{
      for(Object started:io.github.jordanwoodson.extension.shared.SleepTimer.started()){Listener l=(Listener)started;l.pauses++;l.playWhenReady=false;
        if(playing[0]){playing[0]=false;RumblePlayback.onPlayingChanged(l,false);}}
      try{Method m=RumblePlayback.class.getDeclaredMethod("pauseStarted");m.setAccessible(true);m.invoke(null);}catch(Exception e){throw new AssertionError(e);}
    });
  }
  /** What Rumble's player hears of the TV, with the cast player set to play or not. */
  static void cast(boolean playing){RumblePlayback.castReady=playing;RumblePlayback.onCastPlaying(playing);android.os.Handler.advance(0);}
  static List<Object> started(){return io.github.jordanwoodson.extension.shared.SleepTimer.started();}
  static boolean nothingStarted(){return started().isEmpty();}
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static String self()throws Exception{Field f=RumbleChat.class.getDeclaredField("self");f.setAccessible(true);return (String)f.get(null);}
  static int mention(String text)throws Exception{return ChatFilter.classify("viewer",text,ChatFilter.lists(self(),""));}
  static void account(long id){RumbleChat.currentUserId("_u"+Long.toString(id,36));}
  public static void main(String[] args)throws Exception{
    Settings.values.put("chat_keywords","true");Settings.values.put("chat_highlight_mentions","true");
    List<Message> messages=List.of(new Message());Dto first=new Dto(new User(42," Lurker "));
    account(42);
    switch(args[0]){
      case "empty":
        List<?> empty=Collections.emptyList();
        check(RumbleChat.messages(empty,first)==empty,"empty list instance changed");
        check(mention("hi @LURKER")==ChatFilter.HIGHLIGHT,"empty join did not learn identity");break;
      case "off":
        Settings.values.put("chat_keywords","false");
        check(RumbleChat.messages(messages,first)==messages,"disabled keywords changed messages");
        Settings.values.put("chat_keywords","true");
        check(mention("hi @lurker")==ChatFilter.NONE,"keywords-off join read the users list");
        RumbleChat.messages(messages,first);
        check(mention("hi @lurker")==ChatFilter.HIGHLIGHT,"keywords-on update did not learn identity");break;
      case "account":
        RumbleChat.messages(messages,first);
        check(mention("hi @lurker")==ChatFilter.HIGHLIGHT,"first account not learned");
        account(43);
        check(mention("hi @lurker")==ChatFilter.NONE,"account transition retained old identity");
        RumbleChat.messages(Collections.emptyList(),new Dto(new User(42,"Lurker"),new User(43,"Second")));
        check(mention("hi @second")==ChatFilter.HIGHLIGHT,"empty join did not learn second account");
        check(mention("hi @lurker")==ChatFilter.NONE,"old account mentions survived transition");
        RumbleChat.currentUserId("");
        check(mention("hi @second")==ChatFilter.NONE,"sign-out retained second identity");break;
      case "anonymous":
        java.net.URLConnection on=new java.net.URL("http://127.0.0.1/chat/1/stream").openConnection();
        RumbleChat.streamCookie(on,"Cookie","u_s=session");
        check(on.getRequestProperty("Cookie").equals("u_s=session"),"unregistered switch dropped the cookie");
        check(!RumbleChat.sendBlocked(),"unregistered switch blocked sending");
        Settings.values.put("chat_anonymous","false");
        java.net.URLConnection off=new java.net.URL("http://127.0.0.1/chat/1/stream").openConnection();
        RumbleChat.streamCookie(off,"Cookie","u_s=session");
        check("u_s=session".equals(off.getRequestProperty("Cookie")),"switch off dropped the cookie");
        check(!RumbleChat.sendBlocked(),"switch off blocked sending");
        Settings.values.put("chat_anonymous","true");
        java.net.URLConnection guest=new java.net.URL("http://127.0.0.1/chat/1/stream").openConnection();
        guest.setRequestProperty("Accept","text/event-stream");
        RumbleChat.streamCookie(guest,"Cookie","u_s=session");
        check(guest.getRequestProperty("Cookie")==null,"switch on still sent the session cookie");
        check("text/event-stream".equals(guest.getRequestProperty("Accept")),"switch on changed other headers");
        check(RumbleChat.sendBlocked(),"switch on let a message out");
        RumbleChat.streamCookie(null,"Cookie","u_s=session");break;
      case "speed":
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==null,"speed enabled by default");
        Settings.values.put("remember_speed","true");
        RumblePlayback.onSpeedPicked(Speed.FAST);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.FAST,"enabled speed not remembered");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.Other)==null,"a feed preview or Short plays at the remembered speed");
        Settings.values.put("remember_speed","false");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==null,"off still overrides speed");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        Settings.values.put("remember_speed","true");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.FAST,"off/on lost previously saved speed");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.SLOW,"new enabled pick did not replace speed");break;
      case "default-speed":
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==null,"default speed unregistered still applies");
        Settings.values.put("default_speed","150");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.SPEED_1_5,"default speed not applied");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.Other)==null&&RumblePlayback.rememberedSpeed(Speed.NORMAL,null)==null,
          "a feed preview or Short plays at the default speed");
        RumblePlayback.onSpeedPicked(Speed.FAST);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==null,"default speed overrode a pick");
        RumblePlayback.onSpeedReset();
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.SPEED_1_5,"default speed not back after a reset");
        Settings.values.put("remember_speed","true");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        RumblePlayback.onSpeedReset();
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==Speed.SLOW,"remembered pick lost to the default");
        Settings.values.put("default_speed","0");
        Settings.values.put("remember_speed","false");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL,Scope.VideoDetails)==null,"1x default changed the speed");break;
      case "sleep":{
        // The sleep timer and a stream that buffers: Media3 reports "not playing" for a stall too.
        Settings.values.put("sleep_timer","30");long minute=60_000;boolean[] playing={true};
        install(playing);
        play();android.os.Handler.advance(20*minute);
        stall(5_000);android.os.Handler.advance(9*minute);
        check(listener.pauses==0,"paused early");
        android.os.Handler.advance(minute);
        check(listener.pauses==1,"a stall started the 30 minutes over: paused "+listener.pauses+" times after 30 minutes");
        // The time runs out during a stall: paused all the same, and the play after that starts a new timer.
        playing[0]=true;play();android.os.Handler.advance(29*minute+30_000);
        RumblePlayback.onPlayingChanged(listener,false);playing[0]=false;android.os.Handler.advance(minute);
        check(listener.pauses==2,"time ran out while buffering and nothing was paused");
        playing[0]=true;play();android.os.Handler.advance(29*minute);check(listener.pauses==2,"paused before the new 30 minutes");
        android.os.Handler.advance(minute);check(listener.pauses==3,"the play after a pause during a stall started no timer");
        // A real pause stops the timer, and the resume starts it from then.
        playing[0]=true;play();android.os.Handler.advance(20*minute);
        pause();android.os.Handler.advance(60*minute);check(listener.pauses==3,"paused something the user had paused");
        play();android.os.Handler.advance(29*minute);check(listener.pauses==3,"a resume didn't start the timer over");
        android.os.Handler.advance(minute);check(listener.pauses==4,"30 minutes after the resume");
        // Several stalls in a row, and a stall right at the start.
        playing[0]=true;play();
        for(int i=0;i<5;i++){android.os.Handler.advance(5*minute);stall(2_000);}
        android.os.Handler.advance(5*minute);
        check(listener.pauses==5,"five stalls in 30 minutes kept it playing: "+listener.pauses);
        // A video ends (still set to play). The next one autoplay starts goes on with the same 30 minutes.
        pause();playing[0]=true;play();android.os.Handler.advance(20*minute);
        end();android.os.Handler.advance(10_000);begin();
        android.os.Handler.advance(10*minute-10_000);
        check(listener.pauses==6,"the next video started the 30 minutes over: "+listener.pauses);
        // It was the last one: nothing plays any more, so nothing is paused and no message says so.
        playing[0]=true;play();android.os.Handler.advance(20*minute);
        end();android.os.Handler.advance(60*minute);
        check(listener.pauses==6,"paused a video that had ended");
        check(io.github.jordanwoodson.extension.shared.SleepTimer.started().isEmpty(),"an ended video still counts as playing");
        // Played again after that: a new 30 minutes.
        begin();android.os.Handler.advance(29*minute);check(listener.pauses==6,"the replay kept the old timer");
        android.os.Handler.advance(minute);check(listener.pauses==7,"no timer for the replay: "+listener.pauses);
        // Ended, played again at once and ended once more: the first end's minute doesn't count for the second.
        playing[0]=true;play();end();android.os.Handler.advance(30_000);begin();end();android.os.Handler.advance(40_000);
        check(!io.github.jordanwoodson.extension.shared.SleepTimer.started().isEmpty(),"the second end was cut short by the first");
        android.os.Handler.advance(minute);
        check(io.github.jordanwoodson.extension.shared.SleepTimer.started().isEmpty(),"the second end never counted");
        break;}
      case "cast":{
        // Casting: the phone's player is paused, and Rumble's player hears that the TV plays.
        Settings.values.put("sleep_timer","30");long minute=60_000;
        play();android.os.Handler.advance(20*minute);pause();cast(true);
        android.os.Handler.advance(29*minute);check(RumblePlayback.castPauses==0,"the TV was paused early");
        android.os.Handler.advance(minute);check(RumblePlayback.castPauses==1,"the TV plays on: "+RumblePlayback.castPauses);
        check(listener.pauses==0&&nothingStarted(),"something still counts as playing after the TV was paused");
        // The page is opened again (the same playback reported once more) and the TV loads for a moment.
        cast(true);android.os.Handler.advance(20*minute);cast(true);
        RumblePlayback.onCastPlaying(false);android.os.Handler.advance(5_000);cast(true);
        android.os.Handler.advance(10*minute);check(RumblePlayback.castPauses==2,"the 30 minutes started over: "+RumblePlayback.castPauses);
        // Paused on the TV: nothing to pause. Resumed: 30 minutes from then.
        cast(true);android.os.Handler.advance(20*minute);cast(false);android.os.Handler.advance(60*minute);
        check(RumblePlayback.castPauses==2&&nothingStarted(),"paused a TV that was paused");
        cast(true);android.os.Handler.advance(29*minute);check(RumblePlayback.castPauses==2,"a resume didn't start the timer over");
        android.os.Handler.advance(minute);check(RumblePlayback.castPauses==3,"30 minutes after the resume");
        // Casting ends and the phone plays on: its own 30 minutes, and the TV is left alone.
        cast(true);android.os.Handler.advance(20*minute);cast(false);play();android.os.Handler.advance(29*minute);
        check(started().equals(List.of(listener)),"the TV still counts after casting ended: "+started());
        pause();android.os.Handler.advance(60*minute);check(RumblePlayback.castPauses==3,"paused a TV that isn't cast to");
        // The video on the TV ended, with nothing after it.
        cast(true);RumblePlayback.onCastPlaying(false);android.os.Handler.advance(2*minute);
        check(nothingStarted(),"a video that ended on the TV still counts as playing");
        // The timer off, as shipped.
        Settings.values.put("sleep_timer","0");cast(true);android.os.Handler.advance(300*minute);
        check(RumblePlayback.castPauses==3,"paused the TV with the timer off");
        break;}
      default:throw new AssertionError(args[0]);
    }
    System.out.println("PASS: Rumble "+args[0]+" "+checks+" state checks");
  }
}
'''

if __name__ == '__main__':
    run('RumbleStateProbe', ['SleepTimer.java', 'ChatFilter.java', 'rumble/RumbleChat.java'], PROBE,
        ['empty', 'off', 'account', 'anonymous', 'speed', 'default-speed', 'sleep', 'cast'],
        extra={PACKAGE + 'rumble/RumblePlayback.java': BRIDGED})
