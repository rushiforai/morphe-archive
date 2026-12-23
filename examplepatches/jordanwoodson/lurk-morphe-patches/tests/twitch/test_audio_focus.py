#!/usr/bin/env python3
"""Audio interruptions (TwitchAudioFocus) against small doubles (no APK).

Pins what each choice ignores, that a loss to another of Twitch's own players and any call still pause, and that a
call after an ignored loss, which Android no longer reports to the player, pauses it and lets it go on afterwards.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, STUBS, run

SETTINGS = PACKAGE + 'settings/Settings.java'
PROBE = r'''
import android.media.AudioManager;
import android.os.SystemClock;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchAudioFocus;
import java.util.*;

public class TwitchAudioFocusProbe {
    static final AudioManager AUDIO = Settings.AUDIO;
    static final boolean OLD = android.os.Build.VERSION.SDK_INT < 31;

    /** A Twitch player: pauses on a loss and plays again on a gain after one, unless the hook ignores it. */
    static class Player implements AudioManager.OnAudioFocusChangeListener {
        boolean playing = true;
        public void onAudioFocusChange(int change) {
            if (TwitchAudioFocus.ignores(this, change)) return;
            if (change == -1 || change == -2) playing = false;
            if (change == 1) playing = true;
        }
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static boolean playsOn(int change) { Player player = new Player(); player.onAudioFocusChange(change); return player.playing; }

    static void mode(int mode) {
        AUDIO.mode = mode;
        for (AudioManager.OnModeChangedListener listener : new ArrayList<>(AUDIO.listeners)) listener.onModeChanged(mode);
        // Before Android 12 Lurk looks once a second.
        android.os.Handler.advance(OLD ? 1000 : 0);
    }

    public static void main(String[] args) {
        SystemClock.now = 100_000;
        check(!playsOn(-1) && !playsOn(-2), "patch not included");
        Settings.values.put("audio_focus", "0");
        check(!playsOn(-1) && !playsOn(-2), "Twitch's default");
        check(AUDIO.listeners.isEmpty(), "Twitch's default watches no calls");
        Settings.values.put("audio_focus", "1");
        check(playsOn(-2) && !playsOn(-1), "short sounds");
        Settings.values.put("audio_focus", "2");
        check(playsOn(-2) && playsOn(-1), "any sound");
        Player loud = new Player();
        check(!TwitchAudioFocus.ignores(loud, -3) && !TwitchAudioFocus.ignores(loud, 1), "turning down and gains stay Twitch's");

        check(TwitchAudioFocus.request(AUDIO, null) == 1 && AUDIO.requests == 1, "the request reaches Android");
        SystemClock.now += 20;
        check(!playsOn(-1), "another of Twitch's players took the sound");
        SystemClock.now += 5_000;
        check(playsOn(-1), "another app took the sound later");

        AUDIO.mode = AudioManager.MODE_RINGTONE;
        check(!playsOn(-2), "a call rings");
        AUDIO.mode = 0;

        Player player = new Player();
        player.onAudioFocusChange(-1);
        check(player.playing && AUDIO.listeners.size() == (OLD ? 0 : 1), "one watch for calls");
        mode(AudioManager.MODE_RINGTONE);
        check(!player.playing, "a call after an ignored loss pauses");
        mode(AudioManager.MODE_IN_CALL);
        check(!player.playing, "still paused while in the call");
        mode(0);
        check(player.playing != OLD, "and it goes on after the call");
        player.playing = true;
        SystemClock.now += 5_000;
        player.onAudioFocusChange(-1);
        TwitchAudioFocus.request(AUDIO, player, 3, 1);
        mode(AudioManager.MODE_IN_CALL);
        check(player.playing, "Twitch has the focus again: Lurk no longer looks for calls");
        mode(0);
        check(AUDIO.listeners.isEmpty() && AUDIO.requests == 2, "Android reports calls itself");
        System.out.println("PASS: other apps' sound pauses Twitch as chosen; calls and Twitch's own players always do");
    }
}
'''

if __name__ == '__main__':
    audio = STUBS['android/media/AudioManager.java']
    manager = audio.replace('public int getMode(){return 0;}', '''
        public static final int AUDIOFOCUS_GAIN=1,MODE_NORMAL=0;
        public interface OnModeChangedListener {void onModeChanged(int mode);}
        public final java.util.List<OnModeChangedListener> listeners=new java.util.ArrayList<>();
        public void addOnModeChangedListener(java.util.concurrent.Executor e,OnModeChangedListener l){listeners.add(l);}
        public void removeOnModeChangedListener(OnModeChangedListener l){listeners.remove(l);}
        public int mode,requests; public int getMode(){return mode;}
        public int requestAudioFocus(AudioFocusRequest r){requests++;return 1;}
        public int requestAudioFocus(OnAudioFocusChangeListener l,int s,int h){requests++;return 1;}''')
    settings = STUBS[SETTINGS].replace('public static android.content.Context appContext(){return null;}', '''
        public static final android.media.AudioManager AUDIO=new android.media.AudioManager();
        public static android.content.Context appContext(){return new android.content.Context(){
          public <T>T getSystemService(Class<T> c){return c.cast(AUDIO);}
          public Object getSystemService(String name){return AUDIO;} };}''')
    assert manager != audio and settings != STUBS[SETTINGS]
    build = STUBS['android/os/Build.java']
    assert 'SDK_INT=36' in build
    for sdk in ('36', '30'):
        run('TwitchAudioFocusProbe', ['AudioInterruptions.java', 'twitch/TwitchAudioFocus.java'], PROBE, extra={
            'android/os/Build.java': build.replace('SDK_INT=36', 'SDK_INT=' + sdk), SETTINGS: settings, 'android/media/AudioManager.java': manager,
            'android/media/AudioFocusRequest.java': 'package android.media; public class AudioFocusRequest {}',
            'android/os/SystemClock.java': 'package android.os; public class SystemClock {public static long now; '
                'public static long uptimeMillis(){return now;} }'})
