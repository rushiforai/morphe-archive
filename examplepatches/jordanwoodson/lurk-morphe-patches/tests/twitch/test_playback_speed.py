#!/usr/bin/env python3
"""Default and Remember playback speed (TwitchSpeed) against small doubles (no APK).

Pins which speeds are remembered: only one the viewer picked, never the speed Lurk or Twitch put in the theatre's
configuration, which reaches the same hook. Then what a video starts at: the remembered speed, else the default,
else 1x, and 1x for anything stored that isn't a speed.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, STUBS, run

SETTINGS = PACKAGE + 'settings/Settings.java'
PROBE = r'''
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchSpeed;

public class TwitchSpeedProbe {
    static void starts(float speed, String what) {
        float start = TwitchSpeed.startSpeed();
        if (start != speed) throw new AssertionError(what + ": starts at " + start + ", not " + speed);
    }

    /** A theatre opens: the player follows its configuration's first speed. */
    static void open(float speed, String what) { starts(speed, what); TwitchSpeed.onSpeed(speed); }

    static void kept(String speed, String what) {
        String kept = Settings.stored.get("speed");
        if (!java.util.Objects.equals(kept, speed)) throw new AssertionError(what + ": kept " + kept + ", not " + speed);
    }

    public static void main(String[] args) {
        open(1f, "patches not included");
        TwitchSpeed.onSpeed(2f);
        kept(null, "patches not included");

        Settings.values.put("default_speed", "150");
        Settings.values.put("remember_speed", "false");
        open(1.5f, "default speed");
        TwitchSpeed.onSpeed(2f);
        kept(null, "a pick with Remember off");
        open(1.5f, "a pick is for that video only");

        Settings.values.put("remember_speed", "true");
        open(1.5f, "nothing picked yet");
        kept(null, "the default is not a pick");
        // Audio only puts the start speed back. The player already has it, so nothing follows.
        starts(1.5f, "audio only");
        TwitchSpeed.onSpeed(1.25f);
        kept("1.25", "a pick after audio only");
        TwitchSpeed.onSpeed(1.5f);
        kept("1.5", "a pick of the default speed");
        TwitchSpeed.onSpeed(1f);
        kept("1.0", "a pick of 1x");
        open(1f, "1x was picked, so the default no longer counts");
        // A live stream opens in between: no player follows its speed.
        starts(1f, "live");
        open(1f, "the next video");
        TwitchSpeed.onSpeed(1.75f);
        open(1.75f, "remembered");
        kept("1.75", "remembered");

        Settings.values.put("remember_speed", "false");
        open(1.5f, "Remember off: the default again");
        Settings.values.put("default_speed", "0");
        open(1f, "both off");
        Settings.values.put("remember_speed", "true");
        for (String broken : new String[] {"", "fast", "0", "-1", "16", "NaN"}) {
            Settings.stored.put("speed", broken);
            open(1f, "stored '" + broken + "'");
        }
        System.out.println("PASS: past broadcasts start at the remembered or the default speed, and only a picked speed is remembered");
    }
}
'''

if __name__ == '__main__':
    settings = STUBS[SETTINGS].replace('public static android.content.Context appContext(){return null;}', '''
        public static final java.util.Map<String,String> stored=new java.util.HashMap<>();
        static final class Store implements android.content.SharedPreferences, android.content.SharedPreferences.Editor {
          public String getString(String k,String d){return stored.getOrDefault(k,d);} public Editor edit(){return this;}
          public Editor putString(String k,String v){stored.put(k,v);return this;} public void apply(){} }
        public static android.content.Context appContext(){return new android.content.Context(){
          public android.content.SharedPreferences getSharedPreferences(String s,int m){return new Store();} };}''')
    assert settings != STUBS[SETTINGS]
    run('TwitchSpeedProbe', ['twitch/TwitchSpeed.java'], PROBE, extra={SETTINGS: settings})
