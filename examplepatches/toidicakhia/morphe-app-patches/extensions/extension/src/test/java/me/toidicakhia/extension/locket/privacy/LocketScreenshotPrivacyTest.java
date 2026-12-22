/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles screenshot privacy tests for Locket.

package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.Window;
import android.view.WindowManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.lock.LocketBiometricLock;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

class LocketScreenshotPrivacyTest {

    @TempDir
    Path tempDir;

    private Thread.UncaughtExceptionHandler savedHandler;
    private boolean savedPatchApplied;
    private Context savedAppContext;
    private SharedPreferences savedPrefs;
    private Boolean savedPausedOverride;

    @BeforeEach
    void setUp() throws Exception {
        savedHandler = Thread.getDefaultUncaughtExceptionHandler();
        savedPatchApplied = getAppliedFeatures().contains(LocketSettings.SCREENSHOT_PRIVACY.featureId());
        savedAppContext = (Context) getPrefField("appContext");
        savedPrefs = (SharedPreferences) getPrefField("cachedPreferences");
        savedPausedOverride = (Boolean) getSettingsField("pausedOverrideForTest");
        setSettingsField("pausedOverrideForTest", null);
    }

    @AfterEach
    void tearDown() throws Exception {
        // LocketLogger.init() queues filesystem work on its IO executor using this
        // test's @TempDir as filesDir; drain it before JUnit deletes the directory.
        assertTrue(LocketLogger.flushQuietly(2_000L), "Locket logger IO must drain before temp dir cleanup");
        Thread.setDefaultUncaughtExceptionHandler(savedHandler);
        setPatchApplied(savedPatchApplied);
        setPrefField("appContext", savedAppContext);
        setPrefField("cachedPreferences", savedPrefs);
        setSettingsField("pausedOverrideForTest", savedPausedOverride);
    }

    @Test
    void shouldSkipClearFlagsRespectsBiometricLockState() {
        assertTrue(LocketScreenshotPrivacy.shouldSkipClearFlags(true),
                "Must skip clearing FLAG_SECURE while biometric lock is active");
        assertFalse(LocketScreenshotPrivacy.shouldSkipClearFlags(false),
                "Must allow clearing FLAG_SECURE when biometric lock is inactive");
    }

    @Test
    void biometricLockDefaultsToUnlocked() {
        assertFalse(LocketBiometricLock.isLocked(),
                "LocketBiometricLock.isLocked() must default to false");
    }

    @Test
    void activeClearsFlagSecure() throws Exception {
        setPatchApplied(true);
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.putBool(LocketSettings.SCREENSHOT_PRIVACY.key(), true);
        StubWindow window = allocate(StubWindow.class);
        StubActivity activity = allocateActivity(window, prefs, tempDir.toFile(), false, false);

        LocketScreenshotPrivacy.apply(activity);

        assertEquals(WindowManager.LayoutParams.FLAG_SECURE, window.clearedFlags);
        assertEquals(0, window.setFlagsMask);
    }

    @Test
    void inactiveWhenDisabledLeavesStockFlagsUntouched() throws Exception {
        setPatchApplied(true);
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.putBool(LocketSettings.SCREENSHOT_PRIVACY.key(), false);
        StubWindow window = allocate(StubWindow.class);
        StubActivity activity = allocateActivity(window, prefs, tempDir.toFile(), false, false);

        LocketScreenshotPrivacy.apply(activity);

        assertEquals(0, window.clearedFlags);
        assertEquals(0, window.setFlagsMask);
    }

    @Test
    void inactiveWhenPatchNotAppliedLeavesStockFlagsUntouched() throws Exception {
        setPatchApplied(false);
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.putBool(LocketSettings.SCREENSHOT_PRIVACY.key(), true);
        StubWindow window = allocate(StubWindow.class);
        StubActivity activity = allocateActivity(window, prefs, tempDir.toFile(), false, false);

        LocketScreenshotPrivacy.apply(activity);

        assertEquals(0, window.clearedFlags);
        assertEquals(0, window.setFlagsMask);
    }

    @Test
    void pausedLeavesStockFlagsUntouched() throws Exception {
        setPatchApplied(true);
        setSettingsField("pausedOverrideForTest", Boolean.TRUE);
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.putBool(LocketSettings.SCREENSHOT_PRIVACY.key(), true);
        StubWindow window = allocate(StubWindow.class);
        StubActivity activity = allocateActivity(window, prefs, tempDir.toFile(), false, false);

        LocketScreenshotPrivacy.apply(activity);

        assertEquals(0, window.clearedFlags);
        assertEquals(0, window.setFlagsMask);
    }

    @Test
    void ignoresNullFinishingDestroyedAndNullWindow() throws Exception {
        setPatchApplied(true);
        InMemoryPrefs prefs = new InMemoryPrefs();
        prefs.putBool(LocketSettings.SCREENSHOT_PRIVACY.key(), true);
        StubWindow window = allocate(StubWindow.class);

        assertDoesNotThrow(() -> LocketScreenshotPrivacy.apply(null));
        LocketScreenshotPrivacy.apply(allocateActivity(window, prefs, tempDir.toFile(), true, false));
        LocketScreenshotPrivacy.apply(allocateActivity(window, prefs, tempDir.toFile(), false, true));
        LocketScreenshotPrivacy.apply(allocateActivity(null, prefs, tempDir.toFile(), false, false));

        assertEquals(0, window.clearedFlags);
        assertEquals(0, window.setFlagsMask);
    }

    private static StubActivity allocateActivity(
            Window window, SharedPreferences prefs, File filesDir, boolean finishing, boolean destroyed
    ) throws Exception {
        StubActivity activity = allocate(StubActivity.class);
        activity.window = window;
        activity.prefs = prefs;
        activity.filesDir = filesDir;
        activity.finishing = finishing;
        activity.destroyed = destroyed;
        return activity;
    }

    @SuppressWarnings("unchecked")
    private static Set<String> getAppliedFeatures() throws Exception {
        return (Set<String>) getSettingsField("APPLIED_FEATURES");
    }

    private static void setPatchApplied(boolean applied) throws Exception {
        String id = LocketSettings.SCREENSHOT_PRIVACY.featureId();
        Set<String> features = getAppliedFeatures();
        if (applied) {
            features.add(id);
        } else {
            features.remove(id);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        return (T) unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, type);
    }

    private static Object getSettingsField(String name) throws Exception {
        Field f = LocketSettings.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setSettingsField(String name, Object value) throws Exception {
        Field f = LocketSettings.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    private static Object getPrefField(String name) throws Exception {
        Field f = LocketPreferences.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setPrefField(String name, Object value) throws Exception {
        Field f = LocketPreferences.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    static final class StubActivity extends Activity {
        Window window;
        SharedPreferences prefs;
        File filesDir;
        boolean finishing;
        boolean destroyed;

        @Override
        public Window getWindow() {
            return window;
        }

        @Override
        public boolean isFinishing() {
            return finishing;
        }

        @Override
        public boolean isDestroyed() {
            return destroyed;
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            return prefs;
        }

        @Override
        public File getFilesDir() {
            return filesDir;
        }
    }

    static final class StubWindow extends Window {
        int clearedFlags;
        int setFlagsMask;

        StubWindow(Context context) {
            super(context);
        }

        @Override
        public void clearFlags(int flags) {
            clearedFlags |= flags;
        }

        @Override
        public void setFlags(int flags, int mask) {
            setFlagsMask |= mask;
        }

        @Override public boolean isFloating() { return false; }
        @Override public void takeSurface(android.view.SurfaceHolder.Callback2 c) {}
        @Override public void takeInputQueue(android.view.InputQueue.Callback c) {}
        @Override public void setContentView(int layoutResID) {}
        @Override public void setContentView(android.view.View view) {}
        @Override public void setContentView(android.view.View view, android.view.ViewGroup.LayoutParams p) {}
        @Override public void addContentView(android.view.View view, android.view.ViewGroup.LayoutParams p) {}
        @Override public android.view.View getCurrentFocus() { return null; }
        @Override public android.view.LayoutInflater getLayoutInflater() { return null; }
        @Override public void setTitle(CharSequence title) {}
        @Override public void setTitleColor(int textColor) {}
        @Override public void openPanel(int featureId, android.view.KeyEvent event) {}
        @Override public void closePanel(int featureId) {}
        @Override public void togglePanel(int featureId, android.view.KeyEvent event) {}
        @Override public void invalidatePanelMenu(int featureId) {}
        @Override public boolean performPanelShortcut(int featureId, int keyCode, android.view.KeyEvent e, int flags) { return false; }
        @Override public boolean performPanelIdentifierAction(int featureId, int id, int flags) { return false; }
        @Override public void closeAllPanels() {}
        @Override public boolean performContextMenuIdentifierAction(int id, int flags) { return false; }
        @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {}
        @Override public void setBackgroundDrawable(android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableResource(int featureId, int resId) {}
        @Override public void setFeatureDrawableUri(int featureId, android.net.Uri uri) {}
        @Override public void setFeatureDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableAlpha(int featureId, int alpha) {}
        @Override public void setFeatureInt(int featureId, int value) {}
        @Override public void takeKeyEvents(boolean get) {}
        @Override public boolean superDispatchKeyEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchKeyShortcutEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchTouchEvent(android.view.MotionEvent event) { return false; }
        @Override public boolean superDispatchTrackballEvent(android.view.MotionEvent event) { return false; }
        @Override public boolean superDispatchGenericMotionEvent(android.view.MotionEvent event) { return false; }
        @Override public android.view.View getDecorView() { return null; }
        @Override public android.view.View peekDecorView() { return null; }
        @Override public android.os.Bundle saveHierarchyState() { return null; }
        @Override public void restoreHierarchyState(android.os.Bundle savedInstanceState) {}
        @Override protected void onActive() {}
        @Override public void setChildDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setChildInt(int featureId, int value) {}
        @Override public boolean isShortcutKey(int keyCode, android.view.KeyEvent event) { return false; }
        @Override public void setVolumeControlStream(int streamType) {}
        @Override public int getVolumeControlStream() { return 0; }
        @Override public int getStatusBarColor() { return 0; }
        @Override public void setStatusBarColor(int color) {}
        @Override public int getNavigationBarColor() { return 0; }
        @Override public void setNavigationBarColor(int color) {}
        @Override public void setDecorCaptionShade(int decorCaptionShade) {}
        @Override public void setResizingCaptionDrawable(android.graphics.drawable.Drawable drawable) {}
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        void putBool(String key, boolean value) {
            values.put(key, value);
        }

        @Override public Map<String, ?> getAll() { return new HashMap<>(values); }
        @Override public String getString(String key, String def) {
            Object v = values.get(key);
            return v instanceof String ? (String) v : def;
        }
        @Override @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> def) {
            Object v = values.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : def;
        }
        @Override public int getInt(String key, int def) {
            Object v = values.get(key);
            return v instanceof Integer ? (Integer) v : def;
        }
        @Override public long getLong(String key, long def) {
            Object v = values.get(key);
            return v instanceof Long ? (Long) v : def;
        }
        @Override public float getFloat(String key, float def) {
            Object v = values.get(key);
            return v instanceof Float ? (Float) v : def;
        }
        @Override public boolean getBoolean(String key, boolean def) {
            Object v = values.get(key);
            return v instanceof Boolean ? (Boolean) v : def;
        }
        @Override public boolean contains(String key) { return values.containsKey(key); }
        @Override public Editor edit() { return new InMemoryEditor(values); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    }

    private static final class InMemoryEditor implements SharedPreferences.Editor {
        private final Map<String, Object> target;
        private final Map<String, Object> pending = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clear;

        InMemoryEditor(Map<String, Object> target) {
            this.target = target;
        }

        @Override public SharedPreferences.Editor putString(String k, String v) { pending.put(k, v); return this; }
        @Override public SharedPreferences.Editor putStringSet(String k, Set<String> v) { pending.put(k, new HashSet<>(v)); return this; }
        @Override public SharedPreferences.Editor putInt(String k, int v) { pending.put(k, v); return this; }
        @Override public SharedPreferences.Editor putLong(String k, long v) { pending.put(k, v); return this; }
        @Override public SharedPreferences.Editor putFloat(String k, float v) { pending.put(k, v); return this; }
        @Override public SharedPreferences.Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
        @Override public SharedPreferences.Editor remove(String k) { removals.add(k); return this; }
        @Override public SharedPreferences.Editor clear() { clear = true; return this; }
        @Override public boolean commit() { apply(); return true; }
        @Override public void apply() {
            if (clear) target.clear();
            for (String k : removals) target.remove(k);
            target.putAll(pending);
            pending.clear();
            removals.clear();
            clear = false;
        }
    }
}
