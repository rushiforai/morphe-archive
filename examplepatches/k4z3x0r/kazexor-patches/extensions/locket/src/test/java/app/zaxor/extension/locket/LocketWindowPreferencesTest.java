/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.app.Notification;
import android.graphics.Bitmap;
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
import org.robolectric.annotation.GraphicsMode;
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

    @Test @Config(sdk = {32, 33, 35})
    public void privateCopyDropsExplicitPreviewWithoutChangingSource() {
        enable(LocketPatchFeature.RECENTS_PUSH);
        for (int visibility : new int[]{Notification.VISIBILITY_PUBLIC, Notification.VISIBILITY_PRIVATE}) {
            Notification source = new Notification();
            source.visibility = visibility;
            source.publicVersion = new Notification();
            Notification filtered = LocketHooks.filterNotification(source);
            assertTrue(filtered != source);
            assertEquals(Notification.VISIBILITY_PRIVATE, filtered.visibility);
            assertTrue(filtered.publicVersion == null);
            assertTrue(source.publicVersion != null);
            assertEquals(visibility, source.visibility);
            LocketSettings.setMasterPaused(true);
            assertTrue(source == LocketHooks.filterNotification(source));
            LocketSettings.setMasterPaused(false);
        }
    }

    @Test @Config(sdk = {32, 33, 35})
    public void quietHoursPreserveOngoingAndUrgentNotificationsAtBoundaries() {
        LocketSettings.setDndWindow(23, 7);
        Notification item = new Notification();
        for (int hour = 0; hour < 24; hour++) {
            assertEquals(hour < 7 || hour == 23, LocketHooks.suppressDuringQuietHours(item, hour));
        }
        for (int flag : new int[]{Notification.FLAG_FOREGROUND_SERVICE, Notification.FLAG_ONGOING_EVENT}) {
            item.flags = flag;
            assertFalse(LocketHooks.suppressDuringQuietHours(item, 0));
        }
        item.flags = 0;
        for (String category : new String[]{Notification.CATEGORY_CALL, Notification.CATEGORY_ALARM}) {
            item.category = category;
            assertFalse(LocketHooks.suppressDuringQuietHours(item, 0));
        }
        item.category = Notification.CATEGORY_MESSAGE;
        LocketSettings.setDndWindow(7, 7);
        assertFalse(LocketHooks.suppressDuringQuietHours(item, 7));
    }

    @Test @Config(sdk = {32, 33, 35})
    public void failedCloneUsesPrivateParcelCopyAndRetainsOriginalPreview() {
        enable(LocketPatchFeature.RECENTS_PUSH);
        Notification source = new Notification() {
            @Override public Notification clone() { throw new IllegalStateException(); }
        };
        source.visibility = Notification.VISIBILITY_PUBLIC;
        source.publicVersion = new Notification();
        Notification filtered = LocketHooks.filterNotification(source);
        assertTrue(filtered != null && filtered != source);
        assertEquals(Notification.VISIBILITY_PRIVATE, filtered.visibility);
        assertTrue(filtered.publicVersion == null);
        LocketSettings.setEnabled(LocketPatchFeature.RECENTS_PUSH, false);
        assertTrue(source == LocketHooks.filterNotification(source));
        assertEquals(Notification.VISIBILITY_PUBLIC, source.visibility);
        assertTrue(source.publicVersion != null);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void jpegCombinationsPreservePngAndWebpAndProduceDecodableImages() {
        Bitmap image = Bitmap.createBitmap(48, 32, Bitmap.Config.ARGB_8888);
        try {
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) image.setPixel(x, y, Color.rgb(x * 5, y * 7, x ^ y));
            }
            enable(LocketPatchFeature.EXIF_SCRUBBER);
            enable(LocketPatchFeature.HQ_MEDIA);
            LocketSettings.setJpegQualityPct(95);
            Bitmap.CompressFormat[] formats = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG,
                    Bitmap.CompressFormat.WEBP};
            for (int selection = 0; selection < 4; selection++) {
                boolean scrub = (selection & 1) != 0;
                boolean quality = (selection & 2) != 0;
                LocketSettings.setEnabled(LocketPatchFeature.EXIF_SCRUBBER, scrub);
                LocketSettings.setEnabled(LocketPatchFeature.HQ_MEDIA, quality);
                for (Bitmap.CompressFormat format : formats) {
                    java.io.ByteArrayOutputStream reference = new java.io.ByteArrayOutputStream();
                    java.io.ByteArrayOutputStream result = new java.io.ByteArrayOutputStream();
                    boolean jpeg = format == Bitmap.CompressFormat.JPEG;
                    assertTrue(image.compress(format, jpeg && quality ? 95 : 60, reference));
                    assertTrue(LocketHooks.compressBitmapWithPolicy(image, format, 60, result));
                    byte[] actual = result.toByteArray();
                    byte[] expected = reference.toByteArray();
                    if (jpeg && scrub) expected = LocketCameraStudioEngine.stripJpegMetadata(expected);
                    org.junit.Assert.assertArrayEquals(expected, actual);
                    Bitmap decoded = android.graphics.BitmapFactory.decodeByteArray(actual, 0, actual.length);
                    assertTrue(decoded != null);
                    assertEquals(48, decoded.getWidth());
                    assertEquals(32, decoded.getHeight());
                    decoded.recycle();
                }
            }
        } finally {
            image.recycle();
        }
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

    @Test @Config(sdk = {32, 33, 35})
    public void displayOptionsAreIndependentAndRestoreHostBehavior() {
        final int[] calls = {0};
        View target = new View(activity) {
            @Override public boolean performHapticFeedback(int constant) { calls[0]++; return true; }
            @Override public boolean performHapticFeedback(int constant, int flags) { calls[0]++; return true; }
        };
        enable(LocketPatchFeature.REFRESH_AWAKE);
        window.clearFlags(LayoutParams.FLAG_KEEP_SCREEN_ON);
        int initialMode = window.getAttributes().preferredDisplayModeId;
        for (int mask = 0; mask < 8; mask++) {
            boolean awake = (mask & 1) != 0, mute = (mask & 2) != 0, rate = (mask & 4) != 0;
            LocketSettings.DisplayOption.RATE.select(rate);
            LocketSettings.DisplayOption.AWAKE.select(awake);
            LocketSettings.DisplayOption.MUTE.select(mute);
            LocketRuntime.applyWindowPreferences(activity);
            assertEquals(awake, (window.getAttributes().flags & LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
            if (!rate) assertEquals(initialMode, window.getAttributes().preferredDisplayModeId);
            int before = calls[0];
            assertEquals(!mute, LocketHooks.performHapticIfAllowed(target, 1));
            assertEquals(!mute, LocketHooks.performHapticIfAllowed(target, 1, 0));
            assertEquals(before + (mute ? 0 : 2), calls[0]);
        }
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity);
        assertTrue(LocketHooks.performHapticIfAllowed(target, 1));
        assertEquals(initialMode, window.getAttributes().preferredDisplayModeId);
        assertEquals(0, window.getAttributes().flags & LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Test public void explicitHapticChoiceWinsUntilClearedOrPaused() {
        enable(LocketPatchFeature.REFRESH_AWAKE);
        enable(LocketPatchFeature.FLAG_LAB);
        String key = LocketSettings.UiFlag.HAPTICS.key;
        assertTrue(LocketSettings.muteTouchFeedback());
        LocketSettings.setRemoteFlagOverride(key, "true");
        assertFalse(LocketSettings.muteTouchFeedback());
        LocketSettings.setRemoteFlagOverride(key, null);
        assertTrue(LocketSettings.muteTouchFeedback());
        LocketSettings.DisplayOption.MUTE.select(false);
        LocketSettings.setRemoteFlagOverride(key, "false");
        assertTrue(LocketSettings.muteTouchFeedback());
        LocketSettings.setMasterPaused(true);
        assertFalse(LocketSettings.muteTouchFeedback());
        LocketSettings.setMasterPaused(false);
        LocketSettings.setEnabled(LocketPatchFeature.FLAG_LAB, false);
        assertFalse(LocketSettings.muteTouchFeedback());
    }

    @Test public void displayProfileRejectsInvalidValuesBeforeChangingAnySettings() {
        enable(LocketPatchFeature.REFRESH_AWAKE);
        LocketSettings.DisplayOption.AWAKE.select(false);
        LocketSettings.DisplayOption.MUTE.select(false);
        String saved = LocketSettings.exportProfileJson();
        LocketSettings.DisplayOption.AWAKE.select(true);
        assertTrue(LocketSettings.importProfileJson(saved));
        assertFalse(LocketSettings.DisplayOption.AWAKE.active());
        assertTrue(LocketSettings.DisplayOption.RATE.active());
        assertFalse(LocketSettings.importProfileJson("{\"keep_awake\":true,\"mute_touch\":1}"));
        assertFalse(LocketSettings.DisplayOption.AWAKE.selected());
        assertTrue(LocketSettings.importProfileJson("{\"refresh_hz\":90}"));
        assertFalse(LocketSettings.DisplayOption.MUTE.selected());
        LocketSettings.setPreferredRefreshHz(72);
        assertEquals(90, LocketSettings.getPreferredRefreshHz());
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

    @Test public void shortcutRequiresPinAndDoesNotStackPromptsOnResume() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setString("lk_kx_lock_pin", "3724");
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
            awaitPinWorker();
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

    @Test public void cacheCleanupOnlyRemovesExpiredArchiveStagingFiles() throws Exception {
        java.io.File cache = activity.getCacheDir();
        java.io.File old = java.io.File.createTempFile("lk-archive-", ".tmp", cache);
        java.nio.file.Files.write(old.toPath(), new byte[71]);
        long expired = System.currentTimeMillis() - 172800000L;
        assertTrue(old.setLastModified(expired));
        java.io.File fresh = java.io.File.createTempFile("lk-archive-", ".tmp", cache);
        java.io.File draft = java.io.File.createTempFile("draft-", ".tmp", cache);
        assertTrue(draft.setLastModified(expired));
        java.nio.file.Path link = cache.toPath().resolve("lk-archive-34567.tmp");
        boolean linked = false;
        try {
            java.nio.file.Files.createSymbolicLink(link, draft.toPath());
            linked = true;
        } catch (java.nio.file.FileSystemException | UnsupportedOperationException unsupported) {
            // Some Windows test hosts do not grant the symlink privilege.
        }
        assertEquals(0L, LocketRuntime.cleanCacheNow(activity));
        LocketSettings.markApplied(LocketPatchFeature.AUTOPLAY_STORAGE.id);
        assertEquals(71L, LocketRuntime.cleanCacheNow(activity));
        assertFalse(old.exists());
        assertTrue(fresh.exists());
        assertTrue(draft.exists());
        if (linked) assertTrue(java.nio.file.Files.isSymbolicLink(link));
        assertEquals(0L, LocketRuntime.cleanCacheNow(activity));
    }

    @Test public void failedWidgetDeliveryAllowsImmediateRetry() {
        enable(LocketPatchFeature.WIDGET_BATTERY);
        int[] calls = {0};
        try {
            LocketHooks.deliverWidget(931, true, 100L, () -> { throw new IllegalStateException(); });
            org.junit.Assert.fail("Host failure must propagate");
        } catch (IllegalStateException expected) {
            // The failed reservation must not suppress a retry.
        }
        LocketHooks.deliverWidget(931, true, 101L, () -> calls[0]++);
        LocketHooks.deliverWidget(931, true, 102L, () -> calls[0]++);
        assertEquals(1, calls[0]);
    }

    private static void awaitPinWorker() throws Exception {
        java.lang.reflect.Field field = LocketAppLock.class.getDeclaredField("PIN_WORKER");
        field.setAccessible(true);
        ((java.util.concurrent.ExecutorService) field.get(null)).submit(() -> {})
                .get(5, java.util.concurrent.TimeUnit.SECONDS);
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    }

    @Test public void pinMigrationRequiresCorrectInputAndSurvivesPause() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setMasterPaused(true);
        assertTrue(LocketSettings.isActive(LocketPatchFeature.APP_LOCK));
        String name = "lk_kx_lock_pin";
        LocketSettings.setString(name, "0713");
        assertEquals(LocketSettings.PinResult.WRONG, LocketSettings.verifyLockPin("0714"));
        assertEquals("0713", LocketSettings.getPrefs().getString(name, null));
        java.lang.reflect.Field store = LocketSettings.class.getDeclaredField("PIN_STORE");
        store.setAccessible(true);
        java.lang.reflect.Field key = app.zaxor.aurora.AuroraSealedValues.class.getDeclaredField("cachedKey");
        key.setAccessible(true);
        Object holder = store.get(null);
        Object original = key.get(holder);
        try {
            key.set(holder, javax.crypto.KeyGenerator.getInstance("AES").generateKey());
            assertEquals(LocketSettings.PinResult.MATCH, LocketSettings.verifyLockPin("0713"));
            String sealed = LocketSettings.getPrefs().getString(name, "");
            assertTrue(sealed.startsWith(app.zaxor.aurora.AuroraSealedValues.PREFIX));
            assertFalse(LocketSettings.exportProfileJson().contains(sealed));
            assertEquals(LocketSettings.PinResult.MATCH, LocketSettings.verifyLockPin("0713"));
            assertEquals(LocketSettings.PinResult.WRONG, LocketSettings.verifyLockPin("713"));
            key.set(holder, javax.crypto.KeyGenerator.getInstance("AES").generateKey());
            assertEquals(LocketSettings.PinResult.UNAVAILABLE, LocketSettings.verifyLockPin("0713"));
            assertEquals(sealed, LocketSettings.getPrefs().getString(name, null));
        } finally {
            key.set(holder, original);
        }
    }

    @Test public void changingPinRequiresCurrentPinAndBlankSaveNeverClearsIt() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setString("lk_kx_lock_pin", "3724");
        LocketAppLock.onBackground();
        LocketAppLock.promptSetPin(activity, null);
        android.app.AlertDialog auth = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue((auth.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
        findInput(auth.getWindow().getDecorView()).setText("3724");
        auth.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
        awaitPinWorker();
        android.app.AlertDialog edit = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue(edit != auth && edit.isShowing());
        edit.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
        assertTrue(edit.isShowing());
        assertTrue(LocketSettings.hasLockPin());
        LocketAppLock.onBackground();
        edit.getButton(android.app.AlertDialog.BUTTON_NEUTRAL).performClick();
        assertTrue(LocketSettings.hasLockPin());
        assertFalse(edit.isShowing());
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

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void nativeCameraJpegLimitResizesOnlySelectedCaptureEncodes() {
        Bitmap photo = Bitmap.createBitmap(2400, 1800, Bitmap.Config.ARGB_8888);
        try {
            LocketPatchFeature limit = LocketPatchFeature.CAMERA_JPEG_LIMIT;
            LocketSettings.markApplied(limit.id);
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            assertTrue(LocketHooks.compressCameraJpegWithLimit(photo, Bitmap.CompressFormat.JPEG, 85, buffer));
            assertJpegSize(buffer, 2400, 1800);
            LocketSettings.setEnabled(limit, true);
            buffer.reset();
            assertTrue(LocketHooks.compressCameraJpegWithLimit(photo, Bitmap.CompressFormat.JPEG, 85, buffer));
            assertJpegSize(buffer, 1600, 1200);
            assertFalse(photo.isRecycled());
            buffer.reset();
            assertTrue(LocketHooks.compressBitmapWithPolicy(photo, Bitmap.CompressFormat.JPEG, 85, buffer));
            assertJpegSize(buffer, 2400, 1800);
        } finally {
            LocketSettings.setEnabled(LocketPatchFeature.CAMERA_JPEG_LIMIT, false);
            photo.recycle();
        }
    }

    private static void assertJpegSize(java.io.ByteArrayOutputStream bytes, int width, int height) {
        byte[] jpeg = bytes.toByteArray();
        android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        android.graphics.BitmapFactory.decodeByteArray(jpeg, 0, jpeg.length, options);
        assertEquals(width, options.outWidth);
        assertEquals(height, options.outHeight);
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
        assertEquals(143, count);
        java.lang.reflect.Field cache = LocketSettings.class.getDeclaredField("MEM_BOOLS");
        cache.setAccessible(true);
        for (boolean enabled : new boolean[]{true, false}) {
            ((java.util.Map<?, ?>) cache.get(null)).clear();
            LocketSettings.init(activity);
            LocketSettings.setMasterPaused(true);
            assertEquals(enabled, LocketSettings.isActive(LocketPatchFeature.APP_LOCK));
            assertEquals(enabled ? 1 : 0, LocketSettings.activeCount());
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

    @Test public void filmStrengthStartsNeutralAndPreservesAlpha() {
        for (boolean mono : new boolean[]{false, true}) {
            float[] neutral = LocketStudioActivity.filmMatrix(mono, -1).getArray();
            float[] half = LocketStudioActivity.filmMatrix(mono, 50).getArray();
            float[] full = LocketStudioActivity.filmMatrix(mono, 101).getArray();
            org.junit.Assert.assertArrayEquals(new android.graphics.ColorMatrix().getArray(), neutral, .0001f);
            for (int i = 0; i < 20; i++) assertEquals((neutral[i] + full[i]) / 2, half[i], .0001f);
            assertEquals(1f, full[18], .0001f);
            assertEquals(mono ? .213f : 1.09f, full[0], .0001f);
            assertEquals(mono ? .072f : .85f, full[12], .0001f);
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void filmPreviewChangesPixelsOnlyAfterApply() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.GALLERY_IMPORT);
        enable(LocketPatchFeature.FILM_FILTERS);
        try (ActivityController<LocketStudioActivity> studio =
                     Robolectric.buildActivity(LocketStudioActivity.class).setup()) {
            LocketStudioActivity editor = studio.get();
            java.lang.reflect.Field image = LocketStudioActivity.class.getDeclaredField("image");
            image.setAccessible(true);
            Bitmap original = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
            original.eraseColor(Color.RED);
            image.set(editor, original);
            java.lang.reflect.Method start = LocketStudioActivity.class.getDeclaredMethod("previewFilm", boolean.class);
            start.setAccessible(true);
            java.lang.reflect.Field preview = LocketStudioActivity.class.getDeclaredField("preview");
            preview.setAccessible(true);
            android.widget.ImageView view = (android.widget.ImageView) preview.get(editor);
            view.setImageBitmap(original);
            start.invoke(editor, true);
            assertTrue(view.getColorFilter() != null);
            Bitmap sample = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);
            view.layout(0, 0, 4, 4);
            view.draw(new android.graphics.Canvas(sample));
            int expected = sample.getPixel(2, 2);
            assertTrue(Color.red(expected) > 0);
            assertEquals(Color.red(expected), Color.green(expected));
            assertEquals(Color.RED, original.getPixel(2, 2));
            editor.onBackPressed();
            assertTrue(view.getColorFilter() == null);
            assertTrue(image.get(editor) == original);
            assertFalse(editor.isFinishing());
            java.lang.reflect.Field back = LocketStudioActivity.class.getDeclaredField("filmBackCallback");
            back.setAccessible(true);
            assertTrue(back.get(editor) == null);
            start.invoke(editor, true);
            android.window.OnBackInvokedCallback gesture = (android.window.OnBackInvokedCallback) back.get(editor);
            gesture.onBackInvoked();
            assertTrue(back.get(editor) == null);
            assertTrue(view.getColorFilter() == null);
            assertTrue(image.get(editor) == original);
            assertFalse(editor.isFinishing());
            LocketSettings.setEnabled(LocketPatchFeature.FILM_FILTERS, false);
            start.invoke(editor, false);
            assertTrue(view.getColorFilter() == null);
            enable(LocketPatchFeature.FILM_FILTERS);
            start.invoke(editor, true);
            java.lang.reflect.Field controls = LocketStudioActivity.class.getDeclaredField("controls");
            controls.setAccessible(true);
            ViewGroup group = (ViewGroup) controls.get(editor);
            group.getChildAt(2).performClick();
            java.lang.reflect.Field worker = LocketStudioActivity.class.getDeclaredField("worker");
            worker.setAccessible(true);
            Thread running = (Thread) worker.get(editor);
            if (running != null) running.join(5000);
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(expected, ((Bitmap) image.get(editor)).getPixel(2, 2));
            assertEquals(Color.RED, original.getPixel(2, 2));
        }
    }

    @Test @Config(sdk = {32, 33, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void widgetStylingReusesStockWhenOffAndPreservesSource() {
        LocketSettings.init(activity);
        Bitmap original = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888);
        original.eraseColor(Color.WHITE);
        original.setDensity(320);
        assertTrue(original == LocketWidgetImageStyle.transform(original, 22));
        enable(LocketPatchFeature.WIDGET_IMAGE_STYLE);
        assertTrue(original == LocketWidgetImageStyle.transform(original, 22));
        LocketWidgetImageStyle.setDimPercent(50);
        assertTrue(original == LocketWidgetImageStyle.transform(original, 21));
        assertTrue(original == LocketWidgetImageStyle.transform(original, 7));
        for (int hour : new int[]{22, 0, 6}) {
            Bitmap dim = LocketWidgetImageStyle.transform(original, hour);
            assertEquals(128, Color.red(dim.getPixel(60, 40)), 1);
            assertEquals(255, Color.alpha(dim.getPixel(0, 0)));
        }
        LocketWidgetImageStyle.setRadiusPercent(20);
        Bitmap round = LocketWidgetImageStyle.transform(original, 14);
        assertEquals(0, Color.alpha(round.getPixel(0, 0)));
        assertEquals(Color.WHITE, round.getPixel(60, 40));
        assertEquals(320, round.getDensity());
        assertEquals(120, round.getWidth());
        assertEquals(80, round.getHeight());
        assertEquals(Color.WHITE, original.getPixel(0, 0));
        enable(LocketPatchFeature.WIDGET_PRIVACY);
        assertTrue(original == LocketWidgetImageStyle.transform(original, 22));
        LocketSettings.setEnabled(LocketPatchFeature.WIDGET_PRIVACY, false);
        LocketSettings.setMasterPaused(true);
        assertTrue(original == LocketWidgetImageStyle.transform(original, 22));
    }

    @Test @Config(sdk = {32, 33, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void widgetPngFramesAreStoredAndRemovedPerWidget() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.WIDGET_IMAGE_STYLE);
        int left = 181, right = 182;
        try {
            Bitmap red = makeFrame(Color.RED);
            Bitmap blue = makeFrame(Color.BLUE);
            LocketWidgetFrames.store(activity, left, LocketWidgetFrames.decodeFrame(png(red)), () -> true);
            LocketWidgetFrames.store(activity, right, LocketWidgetFrames.decodeFrame(png(blue)), () -> true);
            assertTrue(new java.io.File(activity.getNoBackupFilesDir(), "locket-widget-frame-181.png").exists());
            try {
                LocketWidgetFrames.store(activity, left, blue, () -> false);
                org.junit.Assert.fail("Canceled import replaced the existing frame");
            } catch (java.io.IOException expected) {
                assertEquals(Color.RED, LocketWidgetFrames.read(activity, left).getPixel(10, 2));
            }
            Bitmap photo = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
            photo.eraseColor(Color.GREEN);
            android.os.Bundle options = new android.os.Bundle();
            options.putInt("app.zaxor.locket.localWidgetId", left);
            LocketHooks.enterWidgetRender(options);
            assertEquals(Color.RED, styledRemoteWidgetPixel(photo, 10, 2));
            assertEquals(Color.GREEN, styledRemoteWidgetPixel(photo, 40, 40));
            options.putInt("app.zaxor.locket.localWidgetId", right);
            LocketHooks.enterWidgetRender(options);
            assertEquals(Color.BLUE, styledRemoteWidgetPixel(photo, 10, 2));
            LocketHooks.enterWidgetRender(new android.os.Bundle());
            assertEquals(Color.GREEN, styledRemoteWidgetPixel(photo, 10, 2));
            assertTrue(LocketWidgetFrames.remove(activity, right));
            assertTrue(LocketWidgetFrames.read(activity, right) == null);
            assertEquals(Color.RED, LocketWidgetFrames.read(activity, left).getPixel(10, 2));
            assertEquals(Color.GREEN, photo.getPixel(10, 2));
        } finally {
            LocketHooks.leaveWidgetRender();
            LocketWidgetFrames.remove(activity, left);
            LocketWidgetFrames.remove(activity, right);
        }
    }

    @Test @Config(sdk = {32, 33, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void widgetFrameImportRejectsCorruptAndOpaqueImages() throws Exception {
        Bitmap opaque = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
        opaque.eraseColor(Color.WHITE);
        for (java.io.InputStream source : new java.io.InputStream[]{
                png(opaque), png(Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)),
                new java.io.ByteArrayInputStream(new byte[]{1, 2, 3})}) {
            try {
                LocketWidgetFrames.decodeFrame(source);
                org.junit.Assert.fail("Invalid frame was accepted");
            } catch (java.io.IOException expected) {
                // A PNG frame must retain a transparent opening.
            }
        }
    }

    @Test @Config(sdk = {32, 33, 35})
    public void framePickerRetainsOriginalTargetWhenEditorSelectionChanges() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.WIDGET_IMAGE_STYLE);
        android.content.Intent intent = new android.content.Intent(activity, LocketStudioActivity.class)
                .putExtra(LocketStudioActivity.WIDGET_FRAMES, true);
        android.os.Bundle state = new android.os.Bundle();
        state.putInt("frameTarget", 182);
        state.putInt("frameRequest", 181);
        try (ActivityController<LocketStudioActivity> studio = Robolectric.buildActivity(LocketStudioActivity.class, intent).setup(state)) {
            java.lang.reflect.Field target = LocketStudioActivity.class.getDeclaredField("pendingFrameTarget");
            target.setAccessible(true);
            assertEquals(181, target.getInt(studio.get()));
            android.os.Bundle saved = new android.os.Bundle();
            studio.get().onSaveInstanceState(saved);
            assertEquals(182, saved.getInt("frameTarget"));
            assertEquals(181, saved.getInt("frameRequest"));
            studio.get().onActivityResult(10, Activity.RESULT_CANCELED, null);
            assertEquals(0, target.getInt(studio.get()));
        }
    }

    @Test @Config(sdk = {32, 33, 35})
    public void scopedWidgetOptionsKeepPlatformBundleUnchanged() {
        LocketSettings.init(activity);
        android.appwidget.AppWidgetManager manager = android.appwidget.AppWidgetManager.getInstance(activity);
        android.appwidget.AppWidgetProviderInfo provider = new android.appwidget.AppWidgetProviderInfo();
        provider.provider = new android.content.ComponentName(activity.getPackageName(), "LocketTestProvider");
        org.robolectric.shadows.ShadowAppWidgetManager shadow = org.robolectric.Shadows.shadowOf(manager);
        shadow.addInstalledProvider(provider);
        shadow.addBoundWidget(181, provider);
        android.os.Bundle host = new android.os.Bundle();
        host.putInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 120);
        manager.updateAppWidgetOptions(181, host);
        String marker = "app.zaxor.locket.localWidgetId";
        assertFalse(LocketHooks.widgetOptionsWithId(manager, 181).containsKey(marker));
        enable(LocketPatchFeature.WIDGET_IMAGE_STYLE);
        android.os.Bundle scoped = LocketHooks.widgetOptionsWithId(manager, 181);
        assertEquals(181, scoped.getInt(marker));
        assertEquals(120, scoped.getInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH));
        assertFalse(manager.getAppWidgetOptions(181).containsKey(marker));
    }

    private static Bitmap makeFrame(int color) {
        Bitmap frame = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColor(color);
        new android.graphics.Canvas(frame).drawRect(0, 0, 80, 12, paint);
        return frame;
    }

    private static java.io.InputStream png(Bitmap bitmap) {
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output));
        return new java.io.ByteArrayInputStream(output.toByteArray());
    }

    private int styledRemoteWidgetPixel(Bitmap photo, int x, int y) {
        android.widget.FrameLayout container = new android.widget.FrameLayout(activity);
        android.widget.ImageView image = new android.widget.ImageView(activity);
        image.setId(android.R.id.icon);
        container.addView(image);
        android.widget.RemoteViews views = new android.widget.RemoteViews("android", android.R.layout.activity_list_item);
        LocketHooks.setStyledWidgetBitmap(views, android.R.id.icon, photo);
        views.reapply(activity, container);
        return ((android.graphics.drawable.BitmapDrawable) image.getDrawable()).getBitmap().getPixel(x, y);
    }

    @Test public void invalidWidgetIntervalKeepsEditorOpenUntilCorrected() {
        enable(LocketPatchFeature.WIDGET_BATTERY);
        LocketSettings.setWidgetIntervalMinutes(42);
        int[] saves = {0};
        LocketStudioSheets.showProTuningDialog(activity, () -> saves[0]++);
        android.app.AlertDialog dialog = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
        android.widget.EditText input = findInput(dialog.getWindow().getDecorView());
        for (String value : new String[]{"14", "241", ""}) {
            input.setText(value);
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            assertTrue(dialog.isShowing());
            assertTrue(input.getError() != null);
            assertEquals(42, LocketSettings.getWidgetIntervalMinutes());
            assertEquals(0, saves[0]);
        }
        input.setText("60");
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
        assertFalse(dialog.isShowing());
        assertEquals(60, LocketSettings.getWidgetIntervalMinutes());
        assertEquals(1, saves[0]);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void squareFitKeepsBothEdgesAndLeavesOriginalAlone() {
        for (int width : new int[]{2, 5}) {
            int height = 7 - width;
            Bitmap source = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            source.eraseColor(Color.WHITE);
            source.setPixel(0, 0, Color.RED);
            source.setPixel(width - 1, height - 1, Color.BLUE);
            Bitmap result = LocketStudioActivity.fitSquare(source);
            int x = (5 - width) / 2, y = (5 - height) / 2;
            assertEquals(5, result.getWidth());
            assertEquals(5, result.getHeight());
            assertEquals(Color.BLACK, result.getPixel(0, 0));
            assertEquals(Color.RED, result.getPixel(x, y));
            assertEquals(Color.BLUE, result.getPixel(x + width - 1, y + height - 1));
            assertEquals(Color.RED, source.getPixel(0, 0));
            assertTrue(result == LocketStudioActivity.fitSquare(result));
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void captionPreviewMatchesJpegCompositionAndPreservesOriginal() throws Exception {
        Bitmap source = Bitmap.createBitmap(480, 800, Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.YELLOW);
        assertTrue(LocketStudioEffects.Caption.compose(source, "   ", true) == null);
        assertTrue(LocketStudioEffects.Caption.compose(source, "1\n2\n3\n4\n5", false) == null);
        Bitmap gradient = null;
        for (boolean glass : new boolean[]{false, true}) {
            LocketStudioEffects.Caption caption = LocketStudioEffects.Caption.compose(source,
                    "Bình yên bên nhau 🌙\nمساء الخير", glass);
            assertTrue(caption != null);
            Bitmap photo = caption.apply(source);
            Bitmap expected = source.copy(Bitmap.Config.ARGB_8888, true);
            caption.draw(new android.graphics.Canvas(expected));
            assertTrue(photo.sameAs(expected));
            assertFalse(source.sameAs(photo));
            if (glass) assertFalse(photo.sameAs(gradient));
            else gradient = photo;
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            assertTrue(photo.compress(Bitmap.CompressFormat.JPEG, 92, out));
            Bitmap jpeg = android.graphics.BitmapFactory.decodeByteArray(out.toByteArray(), 0, out.size());
            int white = 0, dark = 0;
            for (int y = 400; y < 800; y++) for (int x = 0; x < 480; x++) {
                int pixel = jpeg.getPixel(x, y);
                if (Color.blue(pixel) > 200 && Color.red(pixel) > 200 && Color.green(pixel) > 200) white++;
                if (Color.green(pixel) < 130) dark++;
            }
            assertTrue(white > 10 && dark > 100);
            assertEquals(Color.YELLOW, source.getPixel(240, 730));
            assertEquals(Color.YELLOW, photo.getPixel(240, 20));
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void textCardHasCenteredCaptionWithoutImport() {
        LocketStudioEffects.Caption text = LocketStudioEffects.Caption.compose(null, "Chào buổi sáng", true);
        Bitmap card = text.apply(null);
        assertEquals(1080, card.getWidth());
        assertEquals(1920, card.getHeight());
        Bitmap blank = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888);
        LocketStudioEffects.Caption.drawBackground(new android.graphics.Canvas(blank), null);
        assertEquals(blank.getPixel(540, 1800), card.getPixel(540, 1800));
        assertTrue(blank.getPixel(540, 960) != card.getPixel(540, 960));
        assertTrue(card.getPixel(0, 0) != card.getPixel(1079, 1919));
    }

    @Test public void captionEditorCancelAndPauseDiscardText() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.GALLERY_IMPORT);
        try (ActivityController<LocketStudioActivity> studio = Robolectric.buildActivity(LocketStudioActivity.class).setup()) {
            LocketStudioActivity editor = studio.get();
            java.lang.reflect.Field image = LocketStudioActivity.class.getDeclaredField("image");
            image.setAccessible(true);
            Bitmap source = Bitmap.createBitmap(500, 500, Bitmap.Config.ARGB_8888);
            image.set(editor, source);
            java.lang.reflect.Method open = LocketStudioActivity.class.getDeclaredMethod("captionDialog");
            open.setAccessible(true);
            for (boolean pause : new boolean[]{false, true}) {
                open.invoke(editor);
                android.app.AlertDialog dialog = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
                dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
                assertTrue(dialog.isShowing());
                findInput(dialog.getWindow().getDecorView()).setText("Test");
                if (pause) {
                    LocketSettings.setMasterPaused(true);
                    dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
                } else dialog.cancel();
                assertFalse(dialog.isShowing());
                assertTrue(image.get(editor) == source);
            }
        }
    }

    public static final class CameraPreviewStub extends android.widget.FrameLayout {
        CameraPreviewStub(android.content.Context context) { super(context); }
        public Object getSurfaceProvider() { return null; }
        public Object getPreviewStreamState() { return null; }
        public Object getOutputTransform() { return null; }
    }

    @Test public void viewfinderOnlyIdentifiesVisibleCameraPreview() {
        LocketViewfinderOverlay guide = new LocketViewfinderOverlay(activity);
        android.widget.FrameLayout container = new android.widget.FrameLayout(activity);
        CameraPreviewStub camera = new CameraPreviewStub(activity);
        android.widget.FrameLayout videoPlayer = new android.widget.FrameLayout(activity);
        container.addView(camera);
        container.addView(videoPlayer);
        activity.setContentView(container);
        container.layout(0, 0, 540, 800);
        camera.layout(10, 40, 530, 600);
        videoPlayer.layout(0, 0, 540, 800);
        assertTrue(guide.findCameraPreview(container, 0) == camera);
        camera.setVisibility(View.GONE);
        assertTrue(guide.findCameraPreview(container, 0) == null);
    }

    @Test public void framingRatiosFitPortraitAndLandscapeAndPersist() {
        LocketSettings.init(activity);
        android.graphics.RectF result = new android.graphics.RectF();
        for (android.graphics.Rect visible : new android.graphics.Rect[]{
                new android.graphics.Rect(12, 50, 490, 830), new android.graphics.Rect(25, 6, 1200, 340)}) {
            for (LocketViewfinderOverlay.Guide guide : LocketViewfinderOverlay.Guide.values()) {
                LocketViewfinderOverlay.fitGuide(visible, guide, result);
                assertEquals(guide.ratio, result.width() / result.height(), 0.001f);
                assertEquals(visible.exactCenterX(), result.centerX(), 0.001f);
                assertEquals(visible.exactCenterY(), result.centerY(), 0.001f);
                assertTrue(result.left >= visible.left && result.top >= visible.top);
                assertTrue(result.right <= visible.right && result.bottom <= visible.bottom);
                LocketViewfinderOverlay.chooseGuide(guide);
                assertEquals(guide.name(), LocketSettings.getPrefs().getString("lk_kx_framing_ratio", ""));
                assertEquals(guide, LocketViewfinderOverlay.currentGuide());
            }
        }
        LocketSettings.setString("lk_kx_framing_ratio", "corrupt");
        assertEquals(LocketViewfinderOverlay.Guide.SQUARE, LocketViewfinderOverlay.currentGuide());
    }

    @Test @Config(sdk = {32, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void portraitEffectSoftensLocalTextureWithoutBlurringHardEdges() throws Exception {
        Bitmap original = Bitmap.createBitmap(101, 101, Bitmap.Config.ARGB_8888);
        original.eraseColor(Color.rgb(150, 128, 116));
        original.setPixel(50, 50, Color.rgb(158, 136, 124));
        original.setPixel(51, 50, Color.WHITE);
        original.setPixel(52, 50, Color.BLACK);
        original.setPixel(53, 50, Color.TRANSPARENT);
        Bitmap before = original.copy(Bitmap.Config.ARGB_8888, false);
        assertTrue(original == LocketStudioEffects.portrait(original, .5f, .5f, 0));
        assertTrue(original == LocketStudioEffects.portrait(original, .5f, Float.NaN, 100));
        Bitmap changed = LocketStudioEffects.portrait(original, .5f, .5f, 100);
        assertFalse(original.sameAs(changed));
        assertTrue(original.sameAs(before));
        assertEquals(101, changed.getWidth());
        assertEquals(original.getPixel(4, 4), changed.getPixel(4, 4));
        assertEquals(Color.WHITE, changed.getPixel(51, 50));
        assertEquals(Color.BLACK, changed.getPixel(52, 50));
        assertEquals(Color.TRANSPARENT, changed.getPixel(53, 50));
        assertTrue(Math.abs(Color.red(changed.getPixel(50, 50)) - Color.red(changed.getPixel(49, 50))) < 8);
        assertTrue(Color.green(changed.getPixel(49, 50)) > Color.green(original.getPixel(49, 50)));
        Bitmap reopened = LocketStudioEffects.portrait(original, .05f, .05f, 100);
        assertEquals(original.getPixel(50, 50), reopened.getPixel(50, 50));
        assertTrue(reopened.getPixel(4, 4) != original.getPixel(4, 4));
    }

    @Test public void portraitDialogCancelsAndChecksToggleAgainBeforeApplying() throws Exception {
        enable(LocketPatchFeature.FILM_FILTERS);
        try (ActivityController<LocketStudioActivity> studio = Robolectric.buildActivity(LocketStudioActivity.class).setup()) {
            LocketStudioActivity editor = studio.get();
            java.lang.reflect.Field field = LocketStudioActivity.class.getDeclaredField("image");
            field.setAccessible(true);
            Bitmap original = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
            field.set(editor, original);
            java.lang.reflect.Method open = LocketStudioActivity.class.getDeclaredMethod("portraitDialog");
            open.setAccessible(true);
            open.invoke(editor);
            android.app.AlertDialog first = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
            first.cancel();
            assertTrue(field.get(editor) == original);
            open.invoke(editor);
            android.app.AlertDialog second = (android.app.AlertDialog) ShadowDialog.getLatestDialog();
            assertTrue(first != second && second.isShowing());
            LocketSettings.setMasterPaused(true);
            second.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            assertTrue(field.get(editor) == original);
        }
    }

    @Test @Config(sdk = {32, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void fisheyeWarpsTheChosenAreaWithoutCropping() throws Exception {
        Bitmap image = Bitmap.createBitmap(129, 129, Bitmap.Config.ARGB_8888);
        for (int y = 0; y < 129; y++) for (int x = 0; x < 129; x++) {
            image.setPixel(x, y, Color.rgb(2 * Math.min(127, x), 2 * Math.min(127, y), 0));
        }
        Bitmap before = image.copy(Bitmap.Config.ARGB_8888, false);
        assertTrue(image == LocketStudioEffects.fisheye(image, .5f, .5f, 0));
        Bitmap warped = LocketStudioEffects.fisheye(image, .5f, .5f, 100);
        assertEquals(129, warped.getWidth());
        assertEquals(129, warped.getHeight());
        assertEquals(image.getPixel(0, 0), warped.getPixel(0, 0));
        assertEquals(image.getPixel(64, 64), warped.getPixel(64, 64));
        assertTrue(Color.red(warped.getPixel(86, 64)) < Color.red(image.getPixel(86, 64)));
        Bitmap shifted = LocketStudioEffects.fisheye(image, .2f, .2f, 100);
        assertEquals(image.getPixel(86, 64), shifted.getPixel(86, 64));
        assertTrue(before.sameAs(image));
    }

    @Test @Config(sdk = {32, 35}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void backgroundBlurPreservesFocusAndAlpha() throws Exception {
        Bitmap image = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        for (int y = 0; y < 128; y++) for (int x = 0; x < 128; x++) {
            image.setPixel(x, y, x < 1 && y < 1 ? Color.TRANSPARENT : (x + y) % 2 == 0 ? Color.BLACK : Color.WHITE);
        }
        Bitmap before = image.copy(Bitmap.Config.ARGB_8888, false);
        assertTrue(image == LocketStudioEffects.backgroundBlur(image, .5f, .5f, 0));
        Bitmap blurred = LocketStudioEffects.backgroundBlur(image, .5f, .5f, 100);
        assertEquals(Color.TRANSPARENT, blurred.getPixel(0, 0));
        assertEquals(image.getPixel(64, 64), blurred.getPixel(64, 64));
        assertEquals(image.getPixel(65, 64), blurred.getPixel(65, 64));
        assertEquals(255, Color.alpha(blurred.getPixel(2, 2)));
        int contrast = Math.abs(Color.red(blurred.getPixel(2, 2)) - Color.red(blurred.getPixel(3, 2)));
        assertTrue("Background texture should be smoother", contrast < 12);
        assertTrue(before.sameAs(image));
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void localFramesAndEffectsPreserveTheSource() throws Exception {
        Bitmap source = Bitmap.createBitmap(160, 80, Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.GRAY);
        Bitmap story = LocketStudioEffects.frame(source, LocketStudioEffects.Frame.STORY);
        assertEquals(story.getHeight() * 9, story.getWidth() * 16);
        for (LocketStudioEffects.Frame style : LocketStudioEffects.Frame.values()) {
            Bitmap result = LocketStudioEffects.frame(source, style);
            assertEquals(Color.GRAY, result.getPixel(result.getWidth() / 2, result.getHeight() / 2));
            assertTrue(result.getPixel(0, 0) != Color.GRAY);
        }
        for (LocketStudioEffects.Effect effect : LocketStudioEffects.Effect.values()) {
            Bitmap result = LocketStudioEffects.effect(source, effect);
            assertFalse(effect.name(), result.sameAs(source));
            assertEquals(160, result.getWidth());
            assertEquals(80, result.getHeight());
        }
        Bitmap original = Bitmap.createBitmap(160, 80, Bitmap.Config.ARGB_8888);
        original.eraseColor(Color.GRAY);
        assertTrue(original.sameAs(source));
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void localLayerKeepsTransparencyAndMosaicStaysInBounds() {
        Bitmap source = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.RED);
        Bitmap layer = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888);
        layer.eraseColor(Color.BLUE);
        layer.setPixel(0, 0, Color.TRANSPARENT);
        Bitmap sticker = LocketStudioEffects.overlay(source, layer, false);
        assertEquals(Color.RED, sticker.getPixel(25, 25));
        assertEquals(Color.BLUE, sticker.getPixel(50, 50));
        Bitmap inset = LocketStudioEffects.overlay(source, layer, true);
        assertEquals(Color.BLUE, inset.getPixel(80, 20));
        assertEquals(Color.RED, inset.getPixel(50, 50));
        source.setPixel(1, 1, Color.GREEN);
        LocketStudioEffects.mosaic(source, 0, 0);
        assertEquals(Color.RED, source.getPixel(1, 1));
        LocketStudioEffects.mosaic(source, 99, 99);
        assertEquals(Color.RED, source.getPixel(50, 50));
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void mosaicReplacesPixelsEvenWhenTheSampleIsTransparent() {
        Bitmap source = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.BLUE);
        source.setPixel(0, 0, Color.TRANSPARENT);
        LocketStudioEffects.mosaic(source, 0, 0);
        assertEquals(source.getPixel(0, 0), source.getPixel(1, 1));
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void gridRequiresThreePhotosAndDiscardsLateResults() throws Exception {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.DUAL_PHOTOBOOTH);
        try (ActivityController<LocketStudioActivity> studio =
                     Robolectric.buildActivity(LocketStudioActivity.class).setup()) {
            LocketStudioActivity editor = studio.get();
            java.lang.reflect.Field image = LocketStudioActivity.class.getDeclaredField("image");
            java.lang.reflect.Field worker = LocketStudioActivity.class.getDeclaredField("worker");
            image.setAccessible(true);
            worker.setAccessible(true);
            Bitmap first = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888);
            first.eraseColor(Color.RED);
            image.set(editor, first);
            android.content.ClipData clips = null;
            for (int color : new int[]{Color.BLUE, Color.GREEN, Color.YELLOW}) {
                Bitmap photo = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888);
                photo.eraseColor(color);
                java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
                assertTrue(photo.compress(Bitmap.CompressFormat.PNG, 100, bytes));
                android.net.Uri uri = android.net.Uri.parse("content://test/photos/" + color);
                org.robolectric.Shadows.shadowOf(editor.getContentResolver()).registerInputStreamSupplier(
                        uri, () -> new java.io.ByteArrayInputStream(bytes.toByteArray()));
                if (clips == null) clips = android.content.ClipData.newRawUri("photo", uri);
                else clips.addItem(new android.content.ClipData.Item(uri));
            }
            android.content.Intent data = new android.content.Intent();
            editor.onActivityResult(7, Activity.RESULT_OK, data);
            assertTrue(worker.get(editor) == null);
            data.setClipData(clips);
            for (boolean pause : new boolean[]{true, false}) {
                LocketSettings.setMasterPaused(false);
                editor.onActivityResult(7, Activity.RESULT_OK, data);
                Thread running = (Thread) worker.get(editor);
                assertTrue(running != null);
                running.join(5000);
                LocketSettings.setMasterPaused(pause);
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
                if (pause) assertTrue(image.get(editor) == first);
            }
            Bitmap grid = (Bitmap) image.get(editor);
            assertEquals(Color.RED, grid.getPixel(10, 10));
            assertEquals(Color.BLUE, grid.getPixel(30, 10));
            assertEquals(Color.GREEN, grid.getPixel(10, 30));
            assertEquals(Color.YELLOW, grid.getPixel(30, 30));
        }
    }

    @Test public void ideasRotateAndSeasonalCaptionsRequireSelection() {
        assertFalse(LocketStudioSheets.dailyPrompt(1).equals(LocketStudioSheets.dailyPrompt(2)));
        assertEquals(LocketStudioSheets.dailyPrompt(1), LocketStudioSheets.dailyPrompt(8));
        LocketSettings.init(activity);
        assertEquals(0, LocketStudioSheets.captionItems(true, "12:00").length);
        enable(LocketPatchFeature.CAPTION_PACKS);
        assertEquals(18, LocketStudioSheets.captionItems(true, "12:00").length);
        assertEquals(9, LocketStudioSheets.captionItems(false, "12:00").length);
        LocketSettings.setMasterPaused(true);
        assertEquals(0, LocketStudioSheets.captionItems(true, "12:00").length);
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

    public static final class FakeCamera {
        float ratio;
        public void p(float next, boolean snap) { ratio = next; }
    }

    @Test public void volumeKeysZoomOnlyWithAnAttachedCamera() {
        LocketSettings.markApplied(LocketPatchFeature.VOLUME_ZOOM.id);
        LocketSettings.setEnabled(LocketPatchFeature.VOLUME_ZOOM, true);
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        android.view.KeyEvent up = new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_VOLUME_UP);
        org.junit.Assert.assertFalse(LocketHooks.onDispatchKeyEvent(activity, up));

        FakeCamera camera = new FakeCamera();
        LocketHooks.attachZoomCamera(camera, "p");
        LocketHooks.zoomState("CameraZoom(minimum=0.6, maximum=2.0, ratio=1.0)");
        org.junit.Assert.assertTrue(LocketHooks.onDispatchKeyEvent(activity, up));
        assertEquals(1.15f, camera.ratio, 0.001f);
        for (int i = 0; i < 10; i++) LocketHooks.onDispatchKeyEvent(activity, up);
        assertEquals(2f, camera.ratio, 0.001f);

        LocketHooks.detachZoomCamera();
        org.junit.Assert.assertFalse(LocketHooks.onDispatchKeyEvent(activity, up));
        LocketSettings.setEnabled(LocketPatchFeature.VOLUME_ZOOM, false);
    }
}
