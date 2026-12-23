#!/usr/bin/env python3
"""Double tap to seek (TwitchDoubleTap, issue 150) against small doubles (no APK).

Pins what keeps the rest of the player as it is: Twitch's answer about its gesture experiment only changes for the
one question the patch marked as a tap, and only with the switch on. Then the seconds a tap adds: Twitch's 10 with
the switch off, its buttons' 10 and 30 (10 and 10 for an account in the experiment) or the VOD skip interval with it on.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import PACKAGE, STUBS, run

SETTINGS = PACKAGE + 'settings/Settings.java'
PROBE = r'''
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchDoubleTap;

public class TwitchDoubleTapProbe {
    /** Twitch's sides. */
    enum Side { LEFT, RIGHT }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static boolean tap(boolean twitch) { TwitchDoubleTap.ask(); return TwitchDoubleTap.gestures(twitch); }

    static void adds(int back, int forward, String what) {
        check(TwitchDoubleTap.total(0, Side.LEFT) == back, what + ": back");
        check(TwitchDoubleTap.total(0, Side.RIGHT) == forward, what + ": forward");
        check(TwitchDoubleTap.total(forward, Side.RIGHT) == 2 * forward, what + ": a further tap adds to the count");
    }

    public static void main(String[] args) {
        check(!tap(false) && tap(true), "patch not included: Twitch's answer");
        Settings.values.put("double_tap_seek", "false");
        Settings.values.put("vod_skip_seconds", "15");
        check(!tap(false), "off: Twitch's answer for a tap");
        adds(10, 10, "off");
        check(tap(true), "off, in Twitch's experiment");
        adds(10, 10, "off, in Twitch's experiment");

        Settings.values.put("double_tap_seek", "true");
        check(tap(false), "on: a tap");
        check(!TwitchDoubleTap.gestures(false), "on: the swipes, the hold and the layout still get Twitch's answer");
        check(TwitchDoubleTap.gestures(true), "on: and its yes");
        adds(15, 15, "on, 15 seconds");
        Settings.values.put("vod_skip_seconds", "0");
        adds(10, 30, "on, Twitch's interval");
        check(tap(true), "on, in Twitch's experiment");
        adds(10, 10, "on, in Twitch's experiment: its buttons skip 10 both ways");
        System.out.println("PASS: only a tap gets Lurk's answer about Twitch's video gestures, only while the switch is on, "
                + "and it skips by the VOD skip interval");
    }
}
'''

if __name__ == '__main__':
    # The probe has no screen: the count is not shown.
    settings = STUBS[SETTINGS].replace('public static android.content.Context appContext()',
        'public static android.app.Activity resumedActivity(){return null;} public static android.content.Context appContext()')
    view = STUBS['android/view/View.java'].replace(
        'public void addOnLayoutChangeListener(OnLayoutChangeListener l){}',
        'public void addOnLayoutChangeListener(OnLayoutChangeListener l){} '
        'public static class MeasureSpec {public static final int UNSPECIFIED=0; '
        'public static int makeMeasureSpec(int size,int mode){return size;} } '
        'public ViewGroup.LayoutParams getLayoutParams(){return null;} '
        'public void setLayoutParams(ViewGroup.LayoutParams p){} '
        'public void measure(int w,int h){} public int getMeasuredWidth(){return 0;}')
    run('TwitchDoubleTapProbe',
        ['twitch/TwitchDoubleTap.java', 'twitch/TwitchPlayer.java', 'ScreenBrightness.java', 'SleepTimer.java'], PROBE,
        extra={SETTINGS: settings, 'android/view/View.java': view,
               PACKAGE + 'twitch/TwitchHoldSpeed.java': 'package io.github.jordanwoodson.extension.shared.twitch; '
                   'final class TwitchHoldSpeed {static boolean takes(){return false;} }'})
