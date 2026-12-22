/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.app.Notification;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.view.WindowManager.LayoutParams;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraI18n;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class LocketWindowPreferencesTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private Window window;

    @Before public void setUp() {
        LocketSettings.resetAllForTests();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        window = activity.getWindow();
    }

    @After public void tearDown() {
        controller.pause().stop().destroy();
        LocketSettings.resetAllForTests();
    }

    private void enable(LocketPatchFeature feature) {
        LocketSettings.markApplied(feature.id);
        LocketSettings.setEnabled(feature, true);
    }

    @Test public void settingsKeepQuickActionsWithoutInlineCredits() {
        String previous = AuroraConfig.getLanguageMode(activity);
        try {
            for (String lang : new String[]{"vi", "en"}) {
                AuroraConfig.setLanguageMode(activity, lang);
                LocketSettings.init(activity);
                LocketSettingsDialog.show(activity);
                Dialog dialog = ShadowDialog.getLatestDialog();
                try {
                    StringBuilder labels = new StringBuilder();
                    collectLabels(dialog.getWindow().getDecorView(), labels);
                    String text = labels.toString();
                    assertTrue(text.contains("vi".equals(lang) ? "Tạm dừng mọi bản vá" : "Pause all patches"));
                    assertFalse(text.contains("Giấy phép và ghi công"));
                    assertFalse(text.contains("Licenses and credits"));
                    assertFalse(text.contains("Copyright (C)"));
                    assertFalse(text.contains("https://www.gnu.org/licenses/"));
                } finally {
                    dialog.dismiss();
                }
            }
        } finally {
            AuroraConfig.setLanguageMode(activity, previous);
            AuroraI18n.syncActiveLanguageMode(previous);
        }
    }

    private static void collectLabels(View view, StringBuilder labels) {
        if (view instanceof TextView) labels.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectLabels(group.getChildAt(i), labels);
        }
    }

    @Test public void notificationPrivacyNeverDowngradesSecretContent() {
        Notification notification = new Notification();
        notification.visibility = Notification.VISIBILITY_PUBLIC;
        assertEquals(Notification.VISIBILITY_PUBLIC, LocketHooks.filterNotification(notification).visibility);
        enable(LocketPatchFeature.RECENTS_PUSH);
        assertEquals(Notification.VISIBILITY_PRIVATE, LocketHooks.filterNotification(notification).visibility);
        notification.visibility = Notification.VISIBILITY_SECRET;
        assertEquals(Notification.VISIBILITY_SECRET, LocketHooks.filterNotification(notification).visibility);
    }

    @Test public void fullscreenDialogHasIndependentWindowState() {
        Dialog dialog = new Dialog(activity);
        Window overlay = dialog.getWindow();
        int flags = LayoutParams.FLAG_SECURE | LayoutParams.FLAG_KEEP_SCREEN_ON;
        window.addFlags(LayoutParams.FLAG_SECURE);
        overlay.clearFlags(flags);
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        LocketRuntime.applyWindowPreferences(activity);
        LocketRuntime.applyWindowPreferences(activity, overlay);
        assertEquals(flags, overlay.getAttributes().flags & flags);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity, overlay);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(0, overlay.getAttributes().flags & flags);
        assertEquals(LayoutParams.FLAG_SECURE, window.getAttributes().flags & flags);
    }

    @Test public void untouchedWindowRetainsHostFlags() {
        int flags = LayoutParams.FLAG_KEEP_SCREEN_ON | LayoutParams.FLAG_SECURE;
        window.addFlags(flags);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        LocketRuntime.applyWindowPreferences(activity);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
    }

    @Test public void pauseRestoresOnlyValuesSetByExtension() {
        int flags = LayoutParams.FLAG_KEEP_SCREEN_ON | LayoutParams.FLAG_SECURE;
        window.clearFlags(flags);
        window.setStatusBarColor(Color.BLUE);
        window.setNavigationBarColor(Color.RED);
        int mode = window.getAttributes().preferredDisplayModeId;
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        enable(LocketPatchFeature.AMOLED_THEME);
        LocketRuntime.applyWindowPreferences(activity);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        assertEquals(Color.BLACK, window.getStatusBarColor());
        assertEquals(Color.BLACK, window.getNavigationBarColor());
        window.setNavigationBarColor(Color.GREEN);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(0, window.getAttributes().flags & flags);
        assertEquals(mode, window.getAttributes().preferredDisplayModeId);
        assertEquals(Color.BLUE, window.getStatusBarColor());
        assertEquals(Color.GREEN, window.getNavigationBarColor());
        LocketSettings.setMasterPaused(false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        LocketSettings.setEnabled(LocketPatchFeature.RECENTS_PUSH, false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(LayoutParams.FLAG_KEEP_SCREEN_ON, window.getAttributes().flags & flags);
    }

    @Test public void fontScaleTracksToggleAndRestoresOriginal() {
        float before = activity.getResources().getConfiguration().fontScale;
        enable(LocketPatchFeature.CUSTOM_FONT);
        int target = before > 1.05f ? 90 : 115;
        LocketSettings.setFontScalePct(target);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(target / 100f, activity.getResources().getConfiguration().fontScale, 0.001f);
        LocketSettings.setEnabled(LocketPatchFeature.CUSTOM_FONT, false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(before, activity.getResources().getConfiguration().fontScale, 0.001f);
    }

    @Test public void shortcutRequiresPinAndDoesNotStackPromptsOnResume() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setLockPin("3724");
        LocketAppLock.onBackground();
        ActivityController<LocketSettingsActivity> shortcut =
                Robolectric.buildActivity(LocketSettingsActivity.class).setup();
        try {
            Dialog prompt = ShadowDialog.getLatestDialog();
            assertTrue(prompt instanceof android.app.AlertDialog);
            shortcut.pause().resume();
            assertTrue(prompt == ShadowDialog.getLatestDialog());
            android.app.AlertDialog lock = (android.app.AlertDialog) prompt;
            android.widget.EditText input = findInput(lock.getWindow().getDecorView());
            input.setText("3724");
            lock.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            Dialog hub = ShadowDialog.getLatestDialog();
            assertTrue(hub != prompt && hub.isShowing());
            shortcut.pause();
            LocketAppLock.onBackground();
            shortcut.resume();
            assertTrue(ShadowDialog.getLatestDialog() instanceof android.app.AlertDialog);
        } finally {
            shortcut.pause().stop().destroy();
            LocketAppLock.onBackground();
        }
    }

    private static android.widget.EditText findInput(View view) {
        if (view instanceof android.widget.EditText) return (android.widget.EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.EditText field = findInput(group.getChildAt(i));
                if (field != null) return field;
            }
        }
        return null;
    }

    @Test public void allLiveSwitchesPersistAcrossReloadAndPause() throws Exception {
        LocketSettings.init(activity);
        int count = 0;
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            LocketSettings.markApplied(f.id);
            if (!LocketSettings.hasLiveControl(f)) continue;
            count++;
            LocketSettings.setEnabled(f, true);
        }
        assertEquals(36, count);
        java.lang.reflect.Field cache = LocketSettings.class.getDeclaredField("MEM_BOOLS");
        cache.setAccessible(true);
        for (boolean enabled : new boolean[]{true, false}) {
            ((java.util.Map<?, ?>) cache.get(null)).clear();
            LocketSettings.init(activity);
            LocketSettings.setMasterPaused(true);
            assertEquals(0, LocketSettings.activeCount());
            LocketSettings.setMasterPaused(false);
            assertEquals(enabled ? count : 0, LocketSettings.activeCount());
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (!LocketSettings.hasLiveControl(f)) continue;
                assertEquals(enabled, LocketSettings.isEnabled(f));
                LocketSettings.setEnabled(f, false);
            }
        }
    }

    @Test public void profileEntryBelongsToOneDialogAndRequiresHub() {
        android.widget.FrameLayout host = new android.widget.FrameLayout(activity);
        LocketProfileEntry.add(activity, host);
        assertEquals(0, host.getChildCount());
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        LocketProfileEntry.add(activity, host);
        LocketProfileEntry.add(activity, host);
        assertEquals(1, host.getChildCount());
        assertEquals("Locket X0R", host.getChildAt(0).getContentDescription());
        assertFalse(LocketSettings.isFloatingPillEnabled());
    }

    @Test public void batterySaverKeepsFirstUpdateForEachWidget() {
        LocketPatchFeature feature = LocketPatchFeature.WIDGET_BATTERY;
        LocketSettings.markApplied(feature.id);
        LocketSettings.setEnabled(feature, true);
        LocketSettings.setWidgetIntervalMinutes(15);
        assertFalse(LocketHooks.throttleWidget(1, true, 100));
        assertFalse(LocketHooks.throttleWidget(2, true, 100));
        assertTrue(LocketHooks.throttleWidget(1, true, 900099));
        assertFalse(LocketHooks.throttleWidget(1, true, 900100));
        assertFalse(LocketHooks.throttleWidget(1, false, 900101));
        assertFalse(LocketHooks.throttleWidget(1, true, 900102));
        LocketSettings.setMasterPaused(true);
        assertFalse(LocketHooks.throttleWidget(2, true, 101));
    }
}
