#!/usr/bin/env python3
"""Run production Rumble identity/keyword, Anonymous chat, saved-speed and sleep-timer helpers without an APK or SDK.

sleep: the sleep timer with a stream that buffers. Media3 reports "not playing" for a stall as for a pause; the
timer must tell them apart by the player's play-when-ready (a bridge the patch fills in, filled in here too).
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
  /** The player service's listener, with the player's play-when-ready as the patched bridge reads it. */
  public static class Listener {public boolean playWhenReady;public int pauses;}
  static Listener listener=new Listener();
  static void play(){listener.playWhenReady=true;RumblePlayback.onPlayingChanged(listener,true);android.os.Handler.advance(0);}
  static void pause(){listener.playWhenReady=false;RumblePlayback.onPlayingChanged(listener,false);}
  static void stall(long millis){RumblePlayback.onPlayingChanged(listener,false);android.os.Handler.advance(millis);RumblePlayback.onPlayingChanged(listener,true);android.os.Handler.advance(0);}
  /** The timer's pause as Rumble carries it out: play-when-ready cleared, and "not playing" reported if it was playing. */
  static void install(boolean[] playing)throws Exception{
    RumblePlayback.onPlayingChanged(null,false);
    io.github.jordanwoodson.extension.shared.SleepTimer.setPauseAction(()->{
      for(Object started:io.github.jordanwoodson.extension.shared.SleepTimer.started()){Listener l=(Listener)started;l.pauses++;l.playWhenReady=false;
        if(playing[0]){playing[0]=false;RumblePlayback.onPlayingChanged(l,false);}}
      try{Method m=RumblePlayback.class.getDeclaredMethod("pauseStarted");m.setAccessible(true);m.invoke(null);}catch(Exception e){throw new AssertionError(e);}
    });
  }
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
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==null,"speed enabled by default");
        Settings.values.put("remember_speed","true");
        RumblePlayback.onSpeedPicked(Speed.FAST);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.FAST,"enabled speed not remembered");
        Settings.values.put("remember_speed","false");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==null,"off still overrides speed");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        Settings.values.put("remember_speed","true");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.FAST,"off/on lost previously saved speed");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.SLOW,"new enabled pick did not replace speed");break;
      case "default-speed":
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==null,"default speed unregistered still applies");
        Settings.values.put("default_speed","150");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.SPEED_1_5,"default speed not applied");
        RumblePlayback.onSpeedPicked(Speed.FAST);
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==null,"default speed overrode a pick");
        RumblePlayback.onSpeedReset();
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.SPEED_1_5,"default speed not back after a reset");
        Settings.values.put("remember_speed","true");
        RumblePlayback.onSpeedPicked(Speed.SLOW);
        RumblePlayback.onSpeedReset();
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==Speed.SLOW,"remembered pick lost to the default");
        Settings.values.put("default_speed","0");
        Settings.values.put("remember_speed","false");
        check(RumblePlayback.rememberedSpeed(Speed.NORMAL)==null,"1x default changed the speed");break;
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
        break;}
      default:throw new AssertionError(args[0]);
    }
    System.out.println("PASS: Rumble "+args[0]+" "+checks+" state checks");
  }
}
'''

if __name__ == '__main__':
    run('RumbleStateProbe', ['SleepTimer.java', 'ChatFilter.java', 'rumble/RumbleChat.java'], PROBE,
        ['empty', 'off', 'account', 'anonymous', 'speed', 'default-speed', 'sleep'],
        extra={PACKAGE + 'rumble/RumblePlayback.java': BRIDGED})
