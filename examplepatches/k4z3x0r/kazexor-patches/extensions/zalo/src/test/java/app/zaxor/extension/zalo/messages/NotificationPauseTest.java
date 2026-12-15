/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Notification;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

@RunWith(RobolectricTestRunner.class)
public class NotificationPauseTest {
    @Test
    public void pauseAndResumeRespectSavedOptionsAndCachedState() {
        android.app.Application ctx = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(ctx).edit().clear().apply();
        FastNotifications.setEnabled(ctx, true);
        FastNotifications.setKeepAliveEnabled(ctx, true);
        ZaloDynamicIsland.setEnabled(ctx, true);
        assertTrue(FastNotifications.isKeepAliveEnabled(ctx));
        assertTrue(ZaloDynamicIsland.isEnabled(ctx));

        ZaxorPrefs.setMasterPaused(ctx, true);
        assertFalse(FastNotifications.isEnabled(ctx));
        assertFalse(FastNotifications.isKeepAliveEnabled(ctx));
        assertTrue(FastNotifications.isKeepAlivePreferenceEnabled(ctx));
        assertFalse(ZaloDynamicIsland.isEnabled(ctx));
        Notification untouched = new Notification();
        ZaloDynamicIsland.enhanceNotification(ctx, untouched, false);
        assertNull(untouched.tickerText);

        ZaxorPrefs.setMasterPaused(ctx, false);
        assertTrue(FastNotifications.isKeepAliveEnabled(ctx));
        assertTrue(ZaloDynamicIsland.isEnabled(ctx));
        ZaxorPrefs.setMasterPaused(ctx, true);
        FastNotifications.setKeepAliveEnabled(ctx, false);
        ZaloDynamicIsland.setEnabled(ctx, false);
        ZaxorPrefs.setMasterPaused(ctx, false);
        assertFalse(FastNotifications.isKeepAliveEnabled(ctx));
        assertFalse(ZaloDynamicIsland.isEnabled(ctx));
    }

    @Test
    public void pauseRemovesActiveCapsuleAndRejectsLateDelivery() {
        try (org.robolectric.android.controller.ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            View root = activity.getWindow().getDecorView();
            String tag = "zaxor_zalo_dynamic_island_pill";
            ZaloDynamicIsland.setEnabled(activity, true);
            ZaloDynamicIsland.showInAppCapsule(activity, "Test", "Call", true, null);
            assertNotNull(root.findViewWithTag(tag));
            ZaxorPrefs.setMasterPaused(activity, true);
            ShadowLooper.idleMainLooper();
            assertNull(root.findViewWithTag(tag));
            ZaloDynamicIsland.showInAppCapsule(activity, "Test", "Late", false, null);
            assertNull(root.findViewWithTag(tag));
            ZaxorPrefs.setMasterPaused(activity, false);
            ZaloDynamicIsland.showInAppCapsule(activity, "Test", "Next", false, null);
            assertNotNull(root.findViewWithTag(tag));
            ZaloDynamicIsland.dismissActiveCapsuleNow();
        }
    }
}
