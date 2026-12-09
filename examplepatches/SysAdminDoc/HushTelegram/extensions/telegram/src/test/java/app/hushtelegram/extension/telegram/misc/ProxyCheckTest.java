/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Check all now on Telegram's proxy screen (#163). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ProxyCheckTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** One saved proxy: whether Telegram is timing it and when it last did. */
    private static final class Entry {
        boolean checking;
        long at = SystemClock.elapsedRealtime();
    }

    /** Telegram's proxy screen: its view, its saved proxies, and its row update, which times every proxy due as Telegram's does. */
    private static final class FakeScreen implements ProxyCheck.Host {
        final FrameLayout view = new FrameLayout(RuntimeEnvironment.getApplication());
        final List<Entry> entries = new ArrayList<>(Arrays.asList(new Entry(), new Entry(), new Entry()));
        int updates;

        @Override public View viewOf(Object screen) {
            assertSame(this, screen);
            return view;
        }

        @Override public List<?> entries() { return entries; }
        @Override public boolean checking(Object entry) { return ((Entry) entry).checking; }
        @Override public void checkedAt(Object entry, long at) { ((Entry) entry).at = at; }

        @Override public void update(Object screen) {
            assertSame(this, screen);
            updates++;
            for (Entry entry : entries) {
                if (!entry.checking && SystemClock.elapsedRealtime() - entry.at >= ProxyCheck.RECHECK_MS) entry.checking = true;
            }
        }

        void answered() {
            for (Entry entry : entries) {
                entry.checking = false;
                entry.at = SystemClock.elapsedRealtime();
            }
        }
    }

    private FakeScreen screen;

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.PROXY_CHECK_ALL);
        screen = new FakeScreen();
        ProxyCheck.host = screen;
    }

    @After public void restore() {
        ProxyCheck.host = ProxyCheck.TELEGRAM;
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PROXY_CHECK_ALL);
        Settings.PROXY_CHECK_ALL.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    private TextView button() {
        return (TextView) screen.view.findViewWithTag(ProxyCheck.TAG);
    }

    private TextView resumed() {
        ProxyCheck.resumed(screen);
        shadowOf(Looper.getMainLooper()).idle();
        return button();
    }

    private String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void theSwitchStartsOffAndAddsNothing() {
        assertFalse(Settings.PROXY_CHECK_ALL.get());
        assertNull(resumed());
        assertEquals(0, screen.view.getChildCount());
    }

    @Test public void aTapChecksEveryProxyAgainTheWayTelegramDoes() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        assertNotNull(button);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertEquals("Check all now", button.getText().toString());
        assertTrue(report(), report().contains("Check all now shown on the proxy screen"));

        // Each timed a moment ago, so Telegram's own update would skip them all.
        screen.update(screen);
        assertFalse(screen.entries.get(0).checking);

        button.performClick();
        assertEquals(2, screen.updates);
        for (Entry entry : screen.entries) assertTrue(entry.checking);
        assertEquals("Checking proxies", button.getText().toString());
        assertTrue(report(), report().contains("every proxy checked again"));
    }

    @Test public void longAfterThePhoneStartedADueProxyIsTelegramsOwnNever() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(10));
        Settings.PROXY_CHECK_ALL.save(true);
        screen.answered();
        assertTrue(ProxyCheck.checkAll(screen));
        for (Entry entry : screen.entries) {
            assertEquals(0L, entry.at);
            assertTrue(entry.checking);
        }
    }

    @Test public void aTapWhileARoundIsGoingDoesNothing() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        screen.entries.get(1).checking = true;
        long before = screen.entries.get(0).at;
        button.performClick();
        assertEquals(0, screen.updates);
        assertEquals(before, screen.entries.get(0).at);
        assertFalse(screen.entries.get(0).checking);
        assertTrue(report(), report().contains("Check all now waited for the round going on"));
    }

    @Test public void theButtonComesBackOnceEveryAnswerIsIn() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        button.performClick();
        assertEquals("Checking proxies", button.getText().toString());
        assertTrue(button.getAlpha() < 1f);
        screen.answered();
        ProxyCheck.place(screen);
        assertEquals("Check all now", button.getText().toString());
        assertEquals(1f, button.getAlpha(), 0f);
        button.performClick();
        assertEquals("a second round once the first is done", 2, screen.updates);
    }

    @Test public void noSavedProxyNoButton() {
        Settings.PROXY_CHECK_ALL.save(true);
        screen.entries.clear();
        TextView button = resumed();
        assertNotNull(button);
        assertEquals(View.GONE, button.getVisibility());
        assertFalse(ProxyCheck.checkAll(screen));
    }

    @Test public void resumingAgainAddsNoSecondButton() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView first = resumed();
        TextView second = resumed();
        assertSame(first, second);
        assertEquals(1, screen.view.getChildCount());
    }

    @Test public void turningTheSwitchOffPutsTheButtonAway() {
        Settings.PROXY_CHECK_ALL.save(true);
        TextView button = resumed();
        Settings.PROXY_CHECK_ALL.save(false);
        ProxyCheck.place(screen);
        assertEquals(View.GONE, button.getVisibility());
    }

    @Test public void aBuildWithoutThePatchsPartAddsNothing() {
        PatchFamilyForTests.installed();
        Settings.PROXY_CHECK_ALL.save(true);
        assertNull(resumed());
    }

    @Test public void pausingOrAnUnreadableSwitchAddsNothing() {
        Settings.PROXY_CHECK_ALL.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertNull(reason.name(), resumed());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.PROXY_CHECK_ALL);
        assertNull(resumed());
        assertFalse(HookStatus.missing(FamilyNames.FREE_PROXIES).isEmpty());
    }
}
