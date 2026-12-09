/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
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

/** Proxy off while a VPN is on (#163). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class VpnProxyTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Telegram's proxy settings as two saved proxies, a and b, with Use proxy kept where Telegram keeps it. */
    private static final class FakeTelegram implements VpnProxy.Telegram {
        final SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences("vpn_proxy_test_mainconfig", Context.MODE_PRIVATE);
        final List<String> saved = new ArrayList<>(Arrays.asList("a", "b"));
        String current = "a";
        int disables;
        int uses;

        @Override public SharedPreferences settings() { return prefs; }
        @Override public boolean enabled() { return prefs.getBoolean("proxy_enabled", false); }
        @Override public Object current() { return current; }
        @Override public List<?> entries() { return saved; }
        @Override public String key(Object entry) { return "key-" + entry; }

        @Override public void disable(Object entry) {
            assertSame(current, entry);
            disables++;
            prefs.edit().putBoolean("proxy_enabled", false).commit();
        }

        @Override public void use(Object entry) {
            uses++;
            current = (String) entry;
            prefs.edit().putBoolean("proxy_enabled", true).commit();
        }

        /** What tapping in Telegram's proxy screen does. */
        void byHand(String entry, boolean on) {
            current = entry;
            prefs.edit().putBoolean("proxy_enabled", on).commit();
        }
    }

    private FakeTelegram fake;

    @Before public void setUp() {
        restore();
        fake = new FakeTelegram();
        fake.prefs.edit().clear().putBoolean("proxy_enabled", true).commit();
        VpnProxy.telegram = fake;
    }

    @After public void restore() {
        VpnProxy.forget();
        VpnProxy.telegram = new VpnProxy.TelegramSide();
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.VPN_PROXY_OFF);
        Settings.VPN_PROXY_OFF.resetToDefault();
        VpnProxy.Stored.HELD.resetToDefault();
        HookStatus.clear();
    }

    private void switchOn() {
        Settings.VPN_PROXY_OFF.save(true);
        VpnProxy.switched();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test public void theSwitchStartsOffAndAVpnLeavesTheProxyOn() {
        assertFalse(Settings.VPN_PROXY_OFF.get());
        VpnProxy.seen(true);
        assertTrue(fake.enabled());
        assertEquals(0, fake.disables);
        assertEquals("", VpnProxy.Stored.HELD.get());
    }

    @Test public void aVpnTurnsTheProxyOffAndItsEndTurnsTheSameOneBackOn() {
        switchOn();
        VpnProxy.seen(true);
        assertFalse(fake.enabled());
        assertEquals("key-a", VpnProxy.Stored.HELD.get());
        assertTrue(report(), report().contains("proxy turned off while a VPN is on"));

        VpnProxy.seen(true);
        assertEquals("a VPN that stays changes nothing more", 1, fake.disables);

        VpnProxy.seen(false);
        assertTrue(fake.enabled());
        assertEquals("a", fake.current);
        assertEquals(1, fake.uses);
        assertEquals("", VpnProxy.Stored.HELD.get());
        assertTrue(report(), report().contains("proxy turned back on after the VPN"));
    }

    @Test public void aProxyPickedByHandMeanwhileStaysAsItWasPicked() {
        switchOn();
        VpnProxy.seen(true);
        fake.byHand("b", true);
        assertEquals("", VpnProxy.Stored.HELD.get());
        VpnProxy.seen(false);
        assertEquals(0, fake.uses);
        assertEquals("b", fake.current);
    }

    @Test public void aProxyTurnedOnAndOffByHandMeanwhileStaysOff() {
        switchOn();
        VpnProxy.seen(true);
        fake.byHand("a", true);
        fake.byHand("a", false);
        VpnProxy.seen(false);
        assertFalse(fake.enabled());
        assertEquals(0, fake.uses);
    }

    @Test public void aRestartInTheMiddleStillBringsItBack() {
        switchOn();
        VpnProxy.seen(true);
        // A new process: nothing heard yet, only what was kept.
        VpnProxy.forget();
        assertFalse(VpnProxy.holding());
        switchOn();
        VpnProxy.seen(true);
        assertEquals("still off, and only once", 1, fake.disables);
        VpnProxy.seen(false);
        assertTrue(fake.enabled());
        assertEquals("a", fake.current);
    }

    @Test public void aProxyAlreadyOffIsLeftAlone() {
        fake.byHand("a", false);
        switchOn();
        VpnProxy.seen(true);
        assertEquals(0, fake.disables);
        assertEquals("", VpnProxy.Stored.HELD.get());
        VpnProxy.seen(false);
        assertFalse(fake.enabled());
        assertEquals(0, fake.uses);
    }

    @Test public void aProxyDeletedMeanwhileIsntBroughtBack() {
        switchOn();
        VpnProxy.seen(true);
        fake.saved.remove("a");
        VpnProxy.seen(false);
        assertFalse(fake.enabled());
        assertEquals(0, fake.uses);
        assertEquals("", VpnProxy.Stored.HELD.get());
    }

    @Test public void onlyAnAnswerThatHoldsCounts() {
        switchOn();
        VpnProxy.reported(true);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VpnProxy.SETTLE_MS / 2));
        VpnProxy.reported(false);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VpnProxy.SETTLE_MS * 2));
        assertTrue("a VPN that came and went at once never turned the proxy off", fake.enabled());
        assertEquals(0, fake.disables);

        VpnProxy.reported(true);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VpnProxy.SETTLE_MS * 2));
        assertFalse(fake.enabled());
    }

    @Test public void turningTheSwitchOffBringsTheProxyBackAtOnce() {
        switchOn();
        VpnProxy.seen(true);
        Settings.VPN_PROXY_OFF.save(false);
        VpnProxy.switched();
        assertTrue(fake.enabled());
        assertEquals("", VpnProxy.Stored.HELD.get());
        assertFalse(VpnProxy.holding());
    }

    @Test public void turningTheSwitchOnDuringAVpnTurnsTheProxyOff() {
        switchOn();
        VpnProxy.seen(false);
        Settings.VPN_PROXY_OFF.save(false);
        VpnProxy.switched();
        VpnProxy.reported(true);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VpnProxy.SETTLE_MS * 2));
        assertTrue("off, a VPN is only listened for", fake.enabled());
        switchOn();
        VpnProxy.reported(true);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(VpnProxy.SETTLE_MS * 2));
        assertFalse(fake.enabled());
    }

    @Test public void freeProxiesHoldsOffOnlyWhileTheSwitchIsOnAndAVpnIs() {
        VpnProxy.seen(true);
        assertFalse(VpnProxy.holding());
        switchOn();
        VpnProxy.seen(true);
        assertTrue(VpnProxy.holding());
        VpnProxy.seen(false);
        assertFalse(VpnProxy.holding());
    }

    @Test public void pausedOrAnUnreadableSwitchLeavesTheProxyOn() {
        Settings.VPN_PROXY_OFF.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            VpnProxy.seen(true);
            assertTrue(reason.name(), fake.enabled());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.VPN_PROXY_OFF);
        VpnProxy.seen(true);
        assertTrue(fake.enabled());
        assertFalse(HookStatus.missing(FamilyNames.FREE_PROXIES).isEmpty());
    }
}
