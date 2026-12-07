package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

/** Feature health: each feature's colour from the ledger, self-repair and the switches, and why for red and yellow. */
public class HealthTest {
    private static final String LEDGER = "{\"twitch\":\"33.0.0\",\"applied\":{\"core.self_repair\":[\"a\"],\"danmaku.chat\":[\"b\"],"
            + "\"chat.filters\":[\"c\"],\"core.player_hooks\":[\"d\"],\"install.app_name\":[\"e\"]},"
            + "\"skipped\":{\"fix.push_notifications\":\"fix.firebase matched 2 methods\"}}";
    private final Patched patched = Patched.parse(LEDGER);

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Switches.reset();
    }

    @Test
    public void greenGreyAndUnlisted() throws ReflectiveOperationException {
        Switches.set(Features.DANMAKU_CHAT, true);
        assertEquals(Health.WORKING, Health.of(patched, Features.DANMAKU_CHAT));
        assertEquals(Health.WORKING, Health.of(patched, Features.CORE_SELF_REPAIR));
        // A patch's own feature has no switch: in the app, it works.
        assertEquals(Health.WORKING, Health.of(patched, Features.INSTALL_APP_NAME));
        Switches.set(Features.DANMAKU_CHAT, false);
        assertEquals(Health.OFF, Health.of(patched, Features.DANMAKU_CHAT));
        assertNull(Health.why(patched, Features.DANMAKU_CHAT, false));
        // Paused: every feature outside the core reads as off, the core keeps working.
        Switches.set(Features.DANMAKU_CHAT, true);
        paused(true);
        assertEquals(Health.OFF, Health.of(patched, Features.DANMAKU_CHAT));
        assertEquals(Health.WORKING, Health.of(patched, Features.CORE_SELF_REPAIR));
        paused(false);
        // Not in this app, and plumbing that is fine, are not listed.
        assertEquals(Health.UNLISTED, Health.of(patched, Features.INSTALL_SEPARATE_APP));
        assertEquals(Health.UNLISTED, Health.of(patched, Features.CORE_PLAYER_HOOKS));
        assertNull(Health.why(patched, Features.INSTALL_SEPARATE_APP, true));
        // Working: self-repair, danmaku, chat filters and the app's name; left out: push notifications.
        Switches.set(Features.CHAT_FILTERS, true);
        assertArrayEquals(new int[] {0, 1, 4, 0}, Health.counts(patched));
    }

    /**
     * Q11b-3: a feature that went in without a part this Twitch lacks says so, and a report is a tap away. Q11c-3: by the
     * part's name in the viewer's language, and while off without saying it works.
     */
    @Test
    public void aPartLeftOutIsToldByItsNameAndAnOffFeatureIsNotSaidToWork() {
        Patched partly = Patched.parse("{\"twitch\":\"33.0.0\",\"applied\":{\"chat.timestamps\":[\"a\"]},"
                + "\"skipped\":{\"chat.timestamps.sent_time\":\"chat.row matched 0 methods\"}}");
        Switches.set(Features.CHAT_TIMESTAMPS, true);
        assertEquals(Health.WORKING, Health.of(partly, Features.CHAT_TIMESTAMPS));
        assertEquals("Works, but not all of it on Twitch 33.0.0: The time each message was sent (chat.row matched 0 methods)",
                Health.why(partly, Features.CHAT_TIMESTAMPS, false));
        assertEquals("効いていますが、この版の Twitch（33.0.0）では一部が使えません：発言が送られた時刻（chat.row matched 0 methods）",
                Health.why(partly, Features.CHAT_TIMESTAMPS, true));
        assertEquals("is partly left out on Twitch 33.0.0 (The time each message was sent)", Health.headline(partly, Features.CHAT_TIMESTAMPS));
        assertTrue(Health.partly(partly, Features.CHAT_TIMESTAMPS));
        Switches.set(Features.CHAT_TIMESTAMPS, false);
        assertEquals(Health.OFF, Health.of(partly, Features.CHAT_TIMESTAMPS));
        assertEquals("On Twitch 33.0.0, part of it won't work if you turn it on: The time each message was sent (chat.row matched 0 methods)",
                Health.why(partly, Features.CHAT_TIMESTAMPS, false));
        assertEquals("この版の Twitch（33.0.0）では、オンにしても一部が使えません：発言が送られた時刻（chat.row matched 0 methods）",
                Health.why(partly, Features.CHAT_TIMESTAMPS, true));
        assertFalse("the card tells the features that work now", Health.partly(partly, Features.CHAT_TIMESTAMPS));
        assertNull(Health.headline(patched, Features.CHAT_FILTERS));
        assertFalse(Health.partly(patched, Features.CHAT_FILTERS));
    }

    /** Q11c-3: a feature that works through another's part (A8 through A3's request of each check) is told it is gone too. */
    @Test
    public void aFeatureThatWorksThroughAnothersPartIsToldToo() {
        Patched partly = Patched.parse("{\"twitch\":\"33.0.0\",\"applied\":{\"ads.client_video\":[\"a\"],\"ads.support_channels\":[\"b\"]},"
                + "\"skipped\":{\"ads.client_video.supported_channels\":\"holds 2\"}}");
        Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
        assertEquals("Works, but not all of it on Twitch 33.0.0: The app's own video ads on channels you support (holds 2)",
                Health.why(partly, Features.ADS_CLIENT_VIDEO, false));
        assertEquals("Works, but not all of it on Twitch 33.0.0: The app's own video ads on channels you support "
                + "(part of \"Stop the app's own video ads\": holds 2)", Health.why(partly, Features.ADS_SUPPORT_CHANNELS, false));
        assertEquals("効いていますが、この版の Twitch（33.0.0）では一部が使えません：応援するチャンネルでのアプリの動画広告"
                + "（「アプリが流す動画広告を止める」の一部：holds 2）", Health.why(partly, Features.ADS_SUPPORT_CHANNELS, true));
        assertEquals("is partly left out on Twitch 33.0.0 (The app's own video ads on channels you support)",
                Health.headline(partly, Features.ADS_SUPPORT_CHANNELS));
        assertTrue(Health.partly(partly, Features.ADS_SUPPORT_CHANNELS));
        assertEquals("On Twitch 33.0.0, some of them work only in part.", Health.allIn(partly, false));
        assertEquals("Twitch 33.0.0 では、一部だけ使えない機能があります。", Health.allIn(partly, true));
        assertNull(Health.why(partly, Features.CHAT_TIMESTAMPS, false));
    }

    /** A part noted under a feature that is left out whole is no part gone from the features working through it. */
    @Test
    public void aPartOfAFeatureLeftOutWholeIsMissedByNoOne() {
        Patched whole = Patched.parse("{\"twitch\":\"33.0.0\",\"applied\":{\"ads.support_channels\":[\"b\"]},"
                + "\"skipped\":{\"ads.client_video\":\"no check\",\"ads.client_video.supported_channels\":\"holds 2\"}}");
        Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
        assertEquals(Health.WORKING, Health.of(whole, Features.ADS_SUPPORT_CHANNELS));
        assertFalse(Health.partly(whole, Features.ADS_SUPPORT_CHANNELS));
        assertEquals("Everything you patched works on Twitch 33.0.0.", Health.allIn(whole, false));
        assertEquals("Twitch 33.0.0 で、当てた機能はすべて使えます。", Health.allIn(whole, true));
        assertNull(Health.why(whole, Features.ADS_SUPPORT_CHANNELS, false));
        assertEquals("Not available on Twitch 33.0.0: no check", Health.why(whole, Features.ADS_CLIENT_VIDEO, false));
    }

    @Test
    public void yellowSaysWhichTwitchLeftItOutAndWhy() {
        assertEquals(Health.LEFT_OUT, Health.of(patched, Features.FIX_PUSH_NOTIFICATIONS));
        assertEquals("Not available on Twitch 33.0.0: fix.firebase matched 2 methods", Health.why(patched, Features.FIX_PUSH_NOTIFICATIONS, false));
        assertEquals("この版の Twitch（33.0.0）では使えません：fix.firebase matched 2 methods", Health.why(patched, Features.FIX_PUSH_NOTIFICATIONS, true));
    }

    @Test
    public void redSaysTheErrorAndWhetherARestartBringsItBack() {
        Switches.set(Features.DANMAKU_CHAT, true);
        Guard.failed(Features.CHAT_FILTERS, new IllegalStateException("no list"));
        assertEquals(Health.STOPPED, Health.of(patched, Features.CHAT_FILTERS));
        assertEquals("Stopped after an error (IllegalStateException: no list). Restarting the app brings it back.",
                Health.why(patched, Features.CHAT_FILTERS, false));
        assertEquals("エラーで止まりました（IllegalStateException: no list）。アプリを起動し直すと戻ります。", Health.why(patched, Features.CHAT_FILTERS, true));
        // Plumbing shows once it fails: the features working through it may not work either.
        Guard.failed(Features.CORE_PLAYER_HOOKS, new NullPointerException());
        assertEquals(Health.STOPPED, Health.of(patched, Features.CORE_PLAYER_HOOKS));
        assertTrue(Health.why(patched, Features.CORE_PLAYER_HOOKS, false).startsWith("Stopped after an error (NullPointerException)."));
        assertArrayEquals(new int[] {2, 1, 3, 0}, Health.counts(patched));
    }

    @Test
    public void withSelfRepairOffAnErrorShowsRedWhileTheFeatureRuns() {
        Switches.set(Features.CORE_SELF_REPAIR, false);
        Guard.failed(Features.DANMAKU_CHAT, new IllegalArgumentException("bad size"));
        Guard.failed(Features.DANMAKU_CHAT, new IllegalArgumentException("a second error"));
        assertEquals(Health.STOPPED, Health.of(patched, Features.DANMAKU_CHAT));
        assertEquals("It hit an error (IllegalArgumentException: bad size). Self-repair is off, so it keeps running.",
                Health.why(patched, Features.DANMAKU_CHAT, false));
        assertEquals("エラーが出ました（IllegalArgumentException: bad size）。自己修復がオフなので、動き続けています。", Health.why(patched, Features.DANMAKU_CHAT, true));
    }

    @Test
    public void aFeatureTheCrashSearchStoppedSaysSo() {
        Guard.stop(new int[] {Features.DANMAKU_CHAT});
        assertEquals(Health.STOPPED, Health.of(patched, Features.DANMAKU_CHAT));
        assertEquals("Stopped because Twitch kept closing right after it started. ViolaTV's log has the details.", Health.why(patched, Features.DANMAKU_CHAT, false));
        assertEquals("起動の直後に Twitch が閉じ続けたため、ViolaTV が止めました。くわしくは ViolaTV の記録にあります。", Health.why(patched, Features.DANMAKU_CHAT, true));
    }

    @Test
    public void theHeadlineForAReportTellsTheSameThreeWaysWithTheTypeOnly() {
        Guard.failed(Features.CHAT_FILTERS, new IllegalStateException("no list"));
        assertEquals("stopped after an error (IllegalStateException)", Health.headline(patched, Features.CHAT_FILTERS));
        assertEquals("is left out on Twitch 33.0.0", Health.headline(patched, Features.FIX_PUSH_NOTIFICATIONS));
        assertNull(Health.headline(patched, Features.DANMAKU_CHAT));
        Guard.stop(new int[] {Features.DANMAKU_CHAT});
        assertEquals("was stopped because Twitch kept closing right after it started", Health.headline(patched, Features.DANMAKU_CHAT));
        Switches.reset();
        Switches.set(Features.CORE_SELF_REPAIR, false);
        Guard.failed(Features.DANMAKU_CHAT, new IllegalArgumentException("bad size"));
        assertEquals("hit an error, self-repair off (IllegalArgumentException)", Health.headline(patched, Features.DANMAKU_CHAT));
    }

    @Test
    public void anErrorKeepsItsTypeAndTheStartOfItsMessageWithNoTokenOrEmailAddress() {
        String message = "login abcdef0123456789abcdef0123 for me@example.com " + new String(new char[5000]).replace('\0', 'z');
        Guard.failed(Features.CHAT_FILTERS, new IllegalStateException(message));
        String kept = Guard.error(Features.CHAT_FILTERS);
        assertEquals("java.lang.IllegalStateException: login … for …@… ", kept.substring(0, kept.indexOf("zzz")));
        assertEquals("java.lang.IllegalStateException: ".length() + Journal.MESSAGE, kept.length());
        assertTrue(Health.why(patched, Features.CHAT_FILTERS, false).startsWith("Stopped after an error (IllegalStateException: login … for …@… zzz"));
    }

    @Test
    public void anErrorIsCutToItsTypeAndMessage() {
        assertEquals("IllegalStateException: x at a.b", Health.shorten("java.lang.IllegalStateException: x at a.b"));
        assertEquals("NullPointerException", Health.shorten("java.lang.NullPointerException"));
        String longer = Health.shorten("E: " + new String(new char[400]).replace('\0', 'y'));
        assertEquals(Health.MOST, longer.length());
        assertTrue(longer.endsWith("…"));
        // The query of an address in a message never reaches the list (Journal.clean, as for the log).
        Guard.failed(Features.CHAT_FILTERS, new IllegalStateException("https://a.example/p?token=1"));
        assertTrue(Health.why(patched, Features.CHAT_FILTERS, false).contains("https://a.example/p?…"));
    }

    private static void paused(boolean on) throws ReflectiveOperationException {
        Field field = Settings.class.getDeclaredField("paused");
        field.setAccessible(true);
        field.set(null, on);
    }
}
