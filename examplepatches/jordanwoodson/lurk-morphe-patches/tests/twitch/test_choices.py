#!/usr/bin/env python3
"""The hooks that only choose between Twitch's value and Lurk's, on the JVM (no APK): Fix notifications' request
headers, Use native player's route and the background audio default. Each keeps Twitch's value while it is off.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run, STUBS

VIEW = 'android/view/View.java'
EXTRA = {
    VIEW: STUBS[VIEW].replace('int VISIBLE=0', 'int NO_ID=-1,GONE=8,VISIBLE=0'),
}

PROBE = r'''
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.*;

public class TwitchChoicesProbe {
  static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  public static void main(String[] args){
    // Firebase Installations gets Twitch's package and certificate, not the re-signed app's.
    Settings.values.put("fix_notifications","true");
    check(TwitchNotifications.firebaseHeader("resigned","original").equals("original"),"on: the original header");
    Settings.values.put("fix_notifications","false");
    check(TwitchNotifications.firebaseHeader("resigned","original").equals("resigned"),"off: the app's own header");
    // The native player is chosen by answering that a live channel can't open in the React Native theatre.
    // Only then is the switch on trial for crashes.
    for(boolean on:new boolean[]{false,true}){
      Settings.values.put("native_player",String.valueOf(on));
      check(TwitchPlayback.routeToReactNative()==!on,"live channel, native player "+on);
      check(Settings.trials.size()==(on?1:0),"on trial, native player "+on+": "+Settings.trials);
    }
    String[] audio={"stock","always","headphones_speaker"};
    for(int choice=0;choice<3;choice++){
      Settings.values.put("background_audio",String.valueOf(choice));
      check(TwitchPlayback.backgroundAudioDefault("stock").equals(audio[choice]),"background audio "+choice);
    }
    for(boolean on:new boolean[]{false,true}){
      Settings.values.put("no_auto_pip",String.valueOf(on));
      check(TwitchPlayback.autoPip(true)==!on&&!TwitchPlayback.autoPip(false),"Twitch's pop-out switch, no automatic picture-in-picture "+on);
    }
    System.out.println("PASS notification headers, player route, background audio default and pop-out switch, on and off");
  }
}
'''

if __name__ == '__main__':
    run('TwitchChoicesProbe', ['twitch/TwitchNotifications.java', 'twitch/TwitchPlayback.java'], PROBE, [''], extra=EXTRA)
