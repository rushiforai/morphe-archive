#!/usr/bin/env python3
"""Run Kick's production Reconnect after an outage (KickReconnect) on the JVM, with its bridges filled by doubles.

Usage: python3 tests/kick/test_reconnect.py
Requires the configured JDK; no APK, Android SDK or device.

With the switch off nothing changes. With it on, a failure of the network has no limit while there is no network and for
15 seconds after it was last gone, five minutes at most; a failure with a network gets those 15 seconds; a refusal by
the server, or no error, keeps the caller's limit. Falling behind the live window sends the player to the live edge, but
not twice within ten seconds, and every other player error is Kick's.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run  # noqa: E402

PACKAGE = 'io/github/jordanwoodson/extension/shared/'
SOURCE = Path(__file__).resolve().parents[2] / 'extensions/shared/src/main/java' / PACKAGE / 'kick/KickReconnect.java'
BRIDGES = {
    'behindLive': 'return error.equals(1002);',
    'toLiveEdge': '((java.util.concurrent.atomic.AtomicInteger) player).incrementAndGet();',
}


def bridged():
    source = SOURCE.read_text()
    for name, body in BRIDGES.items():
        source, count = re.subn(r'(private static \w+ ' + name + r'\([^)]*\) \{)[^}]*(\})', lambda m: f'{m[1]} {body} {m[2]}', source)
        assert count == 1, f'expected one {name} stub in KickReconnect'
    return source


DOUBLES = {
    PACKAGE + 'kick/KickReconnect.java': bridged(),
    PACKAGE + 'Network.java': '''package io.github.jordanwoodson.extension.shared; public class Network {
        public static boolean gone; public static int asked;
        public static boolean isGone(android.content.Context c){asked++;return gone;} }''',
    'android/os/SystemClock.java': '''package android.os; public class SystemClock { public static long now=1000;
        public static long elapsedRealtime(){return now;} }''',
}

PROBE = r'''
import android.os.SystemClock;
import io.github.jordanwoodson.extension.shared.Network;
import io.github.jordanwoodson.extension.shared.kick.KickReconnect;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

public class KickReconnectProbe {
    /** Media3 wraps the cause in its own IOException. */
    static final IOException LOOKUP = new IOException("source", new java.net.UnknownHostException("video"));
    static final IOException TIMEOUT = new IOException("source", new java.net.SocketTimeoutException());
    static final IOException REFUSED = new IOException("Response code: 403");

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
    static boolean waits(IOException error) {
        int allowed = KickReconnect.failuresAllowed(error, 3);
        check(allowed == 3 || allowed == Integer.MAX_VALUE, "the caller's limit or none: " + allowed);
        return allowed != 3;
    }
    /** Seconds of failing, asked every quarter of a second as the player does, until the limit is the caller's again. */
    static double until(IOException error, double most) {
        long start = SystemClock.now;
        while (waits(error) && SystemClock.now - start < most * 1000) SystemClock.now += 250;
        return (SystemClock.now - start) / 1000.0;
    }

    public static void main(String[] args) {
        Network.gone = true;
        check(!waits(LOOKUP), "off: the caller's limit");
        Settings.values.put("reconnect_after_outage", "true");
        check(!waits(null) && !waits(REFUSED), "no error, or an answer: the caller's limit");

        check(until(LOOKUP, 60) == 60 && until(TIMEOUT, 60) == 60, "no network: goes on");
        Network.gone = false;
        double after = until(LOOKUP, 60);
        check(after > 14 && after <= 15.5, "15 seconds after the network returned: " + after);

        SystemClock.now += 60_000;
        double blocked = until(TIMEOUT, 60);
        check(blocked > 14 && blocked <= 15.5, "15 seconds with a network: " + blocked);

        SystemClock.now += 60_000;
        Network.gone = true;
        double longest = until(LOOKUP, 1000);
        check(longest > 299 && longest <= 300.5, "five minutes at most: " + longest);
        check(!waits(LOOKUP), "and not again while it goes on");
        SystemClock.now += 11_000;
        check(waits(LOOKUP), "a new outage waits again");
        int asked = Network.asked;
        for (int i = 0; i < 20; i++) waits(LOOKUP);
        check(Network.asked == asked, "the network is asked twice a second at most");

        AtomicInteger player = new AtomicInteger(); // how often it was sent to the live edge
        check(!KickReconnect.onError(player, null) && !KickReconnect.onError(player, 2001) && player.get() == 0, "other errors are Kick's");
        check(KickReconnect.onError(player, 1002) && player.get() == 1, "behind: to the live edge");
        SystemClock.now += 2000;
        check(!KickReconnect.onError(player, 1002) && player.get() == 1, "again right after: Kick's");
        SystemClock.now += 10_000;
        check(KickReconnect.onError(player, 1002) && player.get() == 2, "later: to the live edge again");
        SystemClock.now += 20_000;
        check(!KickReconnect.onError("no player", 1002), "a bridge that fails leaves the error to Kick");
        Settings.values.put("reconnect_after_outage", "false");
        SystemClock.now += 20_000;
        check(!KickReconnect.onError(player, 1002) && player.get() == 2, "off: every error is Kick's");
        System.out.println("PASS: Kick's player waits for the network, and only for that, and returns to the live edge");
    }
}
'''

if __name__ == '__main__':
    run('KickReconnectProbe', [], PROBE, extra=DOUBLES)
