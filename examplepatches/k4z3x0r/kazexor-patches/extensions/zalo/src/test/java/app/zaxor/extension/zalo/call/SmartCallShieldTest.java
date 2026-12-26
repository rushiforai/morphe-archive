/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import java.util.Arrays;
import java.util.Collections;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SmartCallShieldTest {

    private ActivityController<Activity> controller;
    private Activity activity;

    @Test public void listOnlyNeverSilencesUnlistedStrangers() {
        for (boolean quiet : new boolean[]{false, true}) {
            assertEquals(SmartCallShield.Decision.ALLOW,
                SmartCallShield.evaluate(true, false, false, quiet, 2, false, false, false, 0));
            assertEquals(SmartCallShield.Decision.SILENCE,
                SmartCallShield.evaluate(true, false, true, quiet, 2, false, true, true, 0));
            assertEquals(SmartCallShield.Decision.ALLOW,
                SmartCallShield.evaluate(true, false, false, quiet, 2, true, true, false, 1));
        }
    }

    @Before
    public void setUp() {
        SmartCallShield.invalidateCache();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void blockingFromTheChatMenuEnablesOnlyTheBlocklist() {
        assertTrue(SmartCallShield.toggleBlocked(activity, "123"));
        assertTrue(ZaxorPrefs.bool(activity, ZaxorPrefs.CALL_SHIELD_ENABLED, false));
        assertEquals(SmartCallShield.SCOPE_BLOCKLIST_ONLY,
            ZaxorPrefs.integer(activity, ZaxorPrefs.CALL_SHIELD_SCOPE, 0));
        assertFalse(SmartCallShield.toggleBlocked(activity, "123"));
        assertFalse(SmartCallShield.loadState(activity).blocked.contains("123"));
    }

    @Test
    public void quietWindowHandlesOvernightDaytimeAndFullDayCleanly() {
        // Overnight 22:00 -> 07:00
        assertTrue(SmartCallShield.isWithinQuietWindow(22, 22, 7));
        assertTrue(SmartCallShield.isWithinQuietWindow(23, 22, 7));
        assertTrue(SmartCallShield.isWithinQuietWindow(0, 22, 7));
        assertTrue(SmartCallShield.isWithinQuietWindow(6, 22, 7));
        assertFalse(SmartCallShield.isWithinQuietWindow(7, 22, 7));
        assertFalse(SmartCallShield.isWithinQuietWindow(15, 22, 7));

        // Daytime 12:00 -> 14:00
        assertTrue(SmartCallShield.isWithinQuietWindow(12, 12, 14));
        assertTrue(SmartCallShield.isWithinQuietWindow(13, 12, 14));
        assertFalse(SmartCallShield.isWithinQuietWindow(14, 12, 14));
        assertFalse(SmartCallShield.isWithinQuietWindow(11, 12, 14));

        // Equal hours -> full day
        assertTrue(SmartCallShield.isWithinQuietWindow(10, 0, 0));
        assertEquals("22:00 \u2013 07:00", SmartCallShield.formatWindow(true, 22, 7));
        assertEquals("24/7", SmartCallShield.formatWindow(false, 22, 7));
    }

    @Test
    public void evaluationMatrixEnforcesVipBypassFailOpenStrangersAndExplicitBlocklist() {
        // Disabled or master-paused always allows
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            false, false, false, true, SmartCallShield.SCOPE_ALL_NON_VIP, false, true, false, SmartCallShield.MODE_DECLINE));
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            true, true, false, true, SmartCallShield.SCOPE_ALL_NON_VIP, false, true, false, SmartCallShield.MODE_DECLINE));

        // VIP always bypasses even when quiet hours & explicit blocklist are active
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            true, false, false, true, SmartCallShield.SCOPE_ALL_NON_VIP, true, true, false, SmartCallShield.MODE_DECLINE));

        // Explicit blocklist triggers even outside quiet hours
        assertEquals(SmartCallShield.Decision.DECLINE, SmartCallShield.evaluate(
            true, false, true, false, SmartCallShield.SCOPE_STRANGERS_ONLY, false, true, true, SmartCallShield.MODE_DECLINE));

        // Quiet-only allows calls outside window
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            true, false, true, false, SmartCallShield.SCOPE_ALL_NON_VIP, false, false, false, SmartCallShield.MODE_SILENCE));

        // All-non-VIP inside quiet window silences or declines per mode
        assertEquals(SmartCallShield.Decision.SILENCE, SmartCallShield.evaluate(
            true, false, true, true, SmartCallShield.SCOPE_ALL_NON_VIP, false, false, true, SmartCallShield.MODE_SILENCE));
        assertEquals(SmartCallShield.Decision.DECLINE, SmartCallShield.evaluate(
            true, false, true, true, SmartCallShield.SCOPE_ALL_NON_VIP, false, false, true, SmartCallShield.MODE_DECLINE));

        // Strangers-only allows friends AND fails open when friend status is unknown (null)
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            true, false, false, true, SmartCallShield.SCOPE_STRANGERS_ONLY, false, false, Boolean.TRUE, SmartCallShield.MODE_DECLINE));
        assertEquals(SmartCallShield.Decision.ALLOW, SmartCallShield.evaluate(
            true, false, false, true, SmartCallShield.SCOPE_STRANGERS_ONLY, false, false, null, SmartCallShield.MODE_DECLINE));
        assertEquals(SmartCallShield.Decision.SILENCE, SmartCallShield.evaluate(
            true, false, false, true, SmartCallShield.SCOPE_STRANGERS_ONLY, false, false, Boolean.FALSE, SmartCallShield.MODE_SILENCE));
    }

    @Test
    public void identityMatchingAndJsonRoundTripWorkAcrossVietnameseNamesAndUids() {
        assertTrue(SmartCallShield.matchesIdentityList("100200", "Mẹ Yêu", Arrays.asList("me yeu", "999")));
        assertTrue(SmartCallShield.matchesIdentityList("999", "Unknown", Arrays.asList("me yeu", "999")));
        assertFalse(SmartCallShield.matchesIdentityList("555", "Người Lạ", Arrays.asList("me yeu", "999")));

        SmartCallShield.ShieldState original = new SmartCallShield.ShieldState(
            Arrays.asList("Gia Đình", "12345"),
            Collections.singletonList("Spam Telemarketing"),
            Collections.singletonList(new SmartCallShield.ShieldEvent(
                "888", "Quảng Cáo", SmartCallShield.MODE_SILENCE, "quiet_hours", 1_797_000_000_000L)));
        String json = SmartCallShield.serializeState(original);
        SmartCallShield.ShieldState restored = SmartCallShield.parseState(json);
        assertEquals(2, restored.vips.size());
        assertEquals("Gia Đình", restored.vips.get(0));
        assertEquals(1, restored.blocked.size());
        assertEquals(1, restored.history.size());
        assertEquals("Quảng Cáo", restored.history.get(0).callerName);
        assertEquals(SmartCallShield.MODE_SILENCE, restored.history.get(0).action);

        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.CALL_SHIELD_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.CALL_SHIELD_MODE));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.CALL_SHIELD_START_HOUR));
    }

    @Test
    public void diskPersistenceAndSettingsUiRenderCleanly() throws Exception {
        SmartCallShield.addVip(activity, "Bố Mẹ");
        SmartCallShield.addBlocked(activity, "Telesales 099");
        SmartCallShield.recordEvent(activity, "777", "Telesales 099", SmartCallShield.MODE_DECLINE, "blocked_list");
        CallIoBarrier.shield();
        SmartCallShield.invalidateCache();

        SmartCallShield.ShieldState reloaded = SmartCallShield.loadState(activity);
        assertTrue(reloaded.vips.contains("Bố Mẹ"));
        assertTrue(reloaded.blocked.contains("Telesales 099"));
        assertEquals(1, reloaded.history.size());

        SmartCallShield.showSettingsPage(activity, true, true, null);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Dialog dlg = ShadowDialog.getLatestDialog();
        assertNotNull("Smart Call Shield settings dialog should render", dlg);
        assertTrue(dlg.isShowing());
        dlg.dismiss();
    }
}
