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

    @Test
    @org.robolectric.annotation.Config(sdk = 36)
    public void permissionScreenUsesPlatformActionAndKeepsCallWindowClear() throws Exception {
        java.lang.reflect.Field action = ZaloDynamicIsland.class.getDeclaredField("ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS");
        action.setAccessible(true);
        assertEquals(android.provider.Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS, action.get(null));
        try (org.robolectric.android.controller.ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            ZaloDynamicIsland.setEnabled(activity, true);
            controller.windowFocusChanged(false);
            ZaloDynamicIsland.showInAppCapsule(activity, "Test", "Incoming", true, null);
            assertNull(activity.getWindow().getDecorView().findViewWithTag("zaxor_zalo_dynamic_island_pill"));
        }
    }

    @Test
    @org.robolectric.annotation.Config(sdk = {35, 36}, shadows = PromotedManager.class)
    public void inlineReplyKeepsOriginalPopupAndAction() {
        android.app.Application app = RuntimeEnvironment.getApplication();
        ZaloDynamicIsland.setEnabled(app, true);
        Notification message = new Notification();
        message.category = Notification.CATEGORY_MESSAGE;
        message.flags = Notification.FLAG_ONLY_ALERT_ONCE;
        android.app.RemoteInput input = new android.app.RemoteInput.Builder("reply").build();
        Notification.Action reply = new Notification.Action.Builder(
                (android.graphics.drawable.Icon) null, "Reply", null).addRemoteInput(input).build();
        message.actions = new Notification.Action[] {null, reply};
        Notification result = ZaloDynamicIsland.enhanceNotification(app, message, false);
        assertSame(message, result);
        assertSame(reply, result.actions[1]);
        assertEquals("reply", result.actions[1].getRemoteInputs()[0].getResultKey());
        assertFalse(result.extras.getBoolean("android.requestPromotedOngoing"));

        Notification ringing = new Notification();
        ringing.category = Notification.CATEGORY_CALL;
        ringing.extras.putCharSequence(Notification.EXTRA_TITLE, "Alice");
        ringing.extras.putCharSequence(Notification.EXTRA_TEXT, "Incoming call");
        ZaloDynamicIsland.enhanceNotification(app, ringing, false);
        assertFalse(ringing.extras.getBoolean("android.requestPromotedOngoing"));
    }

    @org.robolectric.annotation.Implements(android.app.NotificationManager.class)
    public static class PromotedManager extends org.robolectric.shadows.ShadowNotificationManager {
        @org.robolectric.annotation.Implementation(minSdk = 36)
        protected boolean canPostPromotedNotifications() {
            return true;
        }
    }
}
