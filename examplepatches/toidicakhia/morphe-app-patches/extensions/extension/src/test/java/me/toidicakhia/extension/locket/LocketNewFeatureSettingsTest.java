package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketNewFeatureSettingsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        resetSettingsState(null);
    }

    @Test
    void testCustomWidgetDefaultsAndClamping() {
        assertFalse(LocketSettings.isCustomWidgetPatchApplied());
        assertFalse(LocketSettings.isCustomWidgetActive());

        LocketSettings.markCustomWidgetPatchApplied();

        assertTrue(LocketSettings.isCustomWidgetPatchApplied());
        assertTrue(LocketSettings.isCustomWidgetActive());
        assertTrue(LocketSettings.isWidgetHideCaptions());
        assertTrue(LocketSettings.isWidgetHideBadges());
        assertFalse(LocketSettings.isWidgetHideSenderAvatar());
        assertFalse(LocketSettings.isWidgetHideFrame());
        assertFalse(LocketSettings.isWidgetPrivacyBlur());
        assertEquals(70, LocketSettings.getWidgetBlurStrength());

        assertEquals(20, LocketSettings.clampWidgetBlurStrength(5));
        assertEquals(100, LocketSettings.clampWidgetBlurStrength(200));
        assertEquals(65, LocketSettings.clampWidgetBlurStrength(65));

        prefs.edit().putInt(LocketSettings.KEY_WIDGET_BLUR_STRENGTH, 5).apply();
        assertEquals(20, LocketSettings.getWidgetBlurStrength());
        prefs.edit().putInt(LocketSettings.KEY_WIDGET_BLUR_STRENGTH, 200).apply();
        assertEquals(100, LocketSettings.getWidgetBlurStrength());
        prefs.edit().putInt(LocketSettings.KEY_WIDGET_BLUR_STRENGTH, 65).apply();
        assertEquals(65, LocketSettings.getWidgetBlurStrength());

        prefs.edit().putBoolean(LocketSettings.KEY_PAUSED, true).apply();
        assertTrue(LocketSettings.isPaused());
        assertFalse(LocketSettings.isCustomWidgetActive());
    }

    @Test
    void testAvatarDraftsAndCustomCaptionsActiveGuards() {
        // Inactive when unapplied
        assertFalse(LocketSettings.isFullResAvatarPatchApplied());
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertFalse(LocketSettings.isMomentDraftsPatchApplied());
        assertFalse(LocketSettings.isMomentDraftsActive());
        assertFalse(LocketSettings.isCustomCaptionsStudioPatchApplied());
        assertFalse(LocketSettings.isCustomCaptionsStudioActive());

        // Defaults before toggling
        assertTrue(LocketSettings.isFullResAvatarEnabled());
        assertTrue(LocketSettings.isMomentDraftsEnabled());
        assertTrue(LocketSettings.isMomentDraftsShowPill());
        assertTrue(LocketSettings.isCustomCaptionsStudioEnabled());
        assertEquals("", LocketSettings.getCustomCaptionsSpec());

        // Active when applied and unpaused
        LocketSettings.markFullResAvatarPatchApplied();
        LocketSettings.markMomentDraftsPatchApplied();
        LocketSettings.markCustomCaptionsStudioPatchApplied();

        assertTrue(LocketSettings.isFullResAvatarPatchApplied());
        assertTrue(LocketSettings.isFullResAvatarActive());
        assertTrue(LocketSettings.isMomentDraftsPatchApplied());
        assertTrue(LocketSettings.isMomentDraftsActive());
        assertTrue(LocketSettings.isCustomCaptionsStudioPatchApplied());
        assertTrue(LocketSettings.isCustomCaptionsStudioActive());

        // Suppressed when disabled individually
        prefs.edit()
                .putBoolean(LocketSettings.KEY_FULL_RES_AVATAR, false)
                .putBoolean(LocketSettings.KEY_MOMENT_DRAFTS, false)
                .putBoolean(LocketSettings.KEY_MOMENT_DRAFTS_SHOW_PILL, false)
                .putBoolean(LocketSettings.KEY_CUSTOM_CAPTIONS_STUDIO, false)
                .putString(LocketSettings.KEY_CUSTOM_CAPTIONS_SPEC, "[{\"id\":\"1\"}]")
                .apply();

        assertFalse(LocketSettings.isFullResAvatarEnabled());
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertFalse(LocketSettings.isMomentDraftsEnabled());
        assertFalse(LocketSettings.isMomentDraftsActive());
        assertFalse(LocketSettings.isMomentDraftsShowPill());
        assertFalse(LocketSettings.isCustomCaptionsStudioEnabled());
        assertFalse(LocketSettings.isCustomCaptionsStudioActive());
        assertEquals("[{\"id\":\"1\"}]", LocketSettings.getCustomCaptionsSpec());

        // Re-enable individually, then verify pause-mode suppression
        prefs.edit()
                .putBoolean(LocketSettings.KEY_FULL_RES_AVATAR, true)
                .putBoolean(LocketSettings.KEY_MOMENT_DRAFTS, true)
                .putBoolean(LocketSettings.KEY_CUSTOM_CAPTIONS_STUDIO, true)
                .putBoolean(LocketSettings.KEY_PAUSED, true)
                .apply();

        assertTrue(LocketSettings.isPaused());
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertFalse(LocketSettings.isMomentDraftsActive());
        assertFalse(LocketSettings.isCustomCaptionsStudioActive());
    }

    private static void resetSettingsState(SharedPreferences mockPrefs) throws Exception {
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", mockPrefs);
        setStaticField("customWidgetPatchApplied", false);
        setStaticField("fullResAvatarPatchApplied", false);
        setStaticField("momentDraftsPatchApplied", false);
        setStaticField("customCaptionsStudioPatchApplied", false);
    }

    private static void setStaticField(String name, Object value) throws Exception {
        Field field = LocketSettings.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = values.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = values.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = values.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = values.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = values.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new InMemoryEditor(values);
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {
        }
    }

    private static final class InMemoryEditor implements SharedPreferences.Editor {
        private final Map<String, Object> target;
        private final Map<String, Object> staged = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clear;

        InMemoryEditor(Map<String, Object> target) {
            this.target = target;
        }

        @Override
        public SharedPreferences.Editor putString(String key, String value) {
            if (value == null) {
                removals.add(key);
            } else {
                staged.put(key, value);
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            if (values == null) {
                removals.add(key);
            } else {
                staged.put(key, new HashSet<>(values));
                removals.remove(key);
            }
            return this;
        }

        @Override
        public SharedPreferences.Editor putInt(String key, int value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putLong(String key, long value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putFloat(String key, float value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor putBoolean(String key, boolean value) {
            staged.put(key, value);
            removals.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor remove(String key) {
            removals.add(key);
            staged.remove(key);
            return this;
        }

        @Override
        public SharedPreferences.Editor clear() {
            clear = true;
            return this;
        }

        @Override
        public boolean commit() {
            apply();
            return true;
        }

        @Override
        public void apply() {
            if (clear) {
                target.clear();
            }
            for (String key : removals) {
                target.remove(key);
            }
            target.putAll(staged);
        }
    }
}
