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
package me.toidicakhia.extension.shared.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.locket.LocketSettings;

class SettingValueTest {

    @Test
    void boolSettingDefaultsAndRoundTrips() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        BoolSetting setting = new BoolSetting("k_bool", true);

        assertTrue(setting.get(prefs));
        assertTrue(setting.get(null));

        setting.set(prefs, false);
        assertFalse(setting.get(prefs));

        // Writing without preferences is a no-op, not an error.
        setting.set((android.content.Context) null, true);
        assertFalse(setting.get(prefs));
    }

    @Test
    void intSettingClampsOnReadAndWrite() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        IntSetting setting = new IntSetting("k_int", 80, 50, 100);

        assertEquals(80, setting.get(prefs));

        setting.set(prefs, 1000);
        assertEquals(100, setting.get(prefs));

        setting.set(prefs, 1);
        assertEquals(50, setting.get(prefs));

        // A stored out-of-range value is clamped on read too.
        prefs.data.put("k_int", 500);
        assertEquals(100, setting.get(prefs));

        assertEquals(50, setting.clamp(-1));
        assertEquals(100, setting.clamp(500));
    }

    @Test
    void unboundedIntSettingDoesNotClamp() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        IntSetting setting = new IntSetting("k_int_unbounded", 60);

        setting.set(prefs, -5);
        assertEquals(-5, setting.get(prefs));
        assertEquals(-5, setting.clamp(-5));
    }

    @Test
    void choiceSettingFallsBackToDefault() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        ChoiceSetting<Integer> setting = new ChoiceSetting<>("k_choice", 3, 3, 5, 10);

        assertEquals(3, setting.get(prefs));

        setting.set(prefs, 10);
        assertEquals(10, setting.get(prefs));

        setting.set(prefs, 7);
        assertEquals(3, setting.get(prefs));

        prefs.data.put("k_choice", 42);
        assertEquals(3, setting.get(prefs));
    }

    @Test
    void stringAndLongSettingsRoundTrip() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        StringSetting text = new StringSetting("k_text", null);
        LongSetting time = new LongSetting("k_long", 7L);

        assertNull(text.get(prefs));
        text.set(prefs, "hello");
        assertEquals("hello", text.get(prefs));

        assertEquals(7L, time.get(prefs));
        time.set(prefs, 123456789L);
        assertEquals(123456789L, time.get(prefs));
    }

    @Test
    void boundSettingUsesProviderForGetAndPut() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        PrefsProvider provider = new PrefsProvider() {
            @Override
            public SharedPreferences read() {
                return prefs;
            }

            @Override
            public SharedPreferences write(android.content.Context context) {
                return prefs;
            }
        };
        BoolSetting bound = new BoolSetting("k_bound_bool", true, provider);
        IntSetting boundInt = new IntSetting("k_bound_int", 80, 50, 100, provider);

        assertTrue(bound.get());
        bound.set((android.content.Context) null, false);
        assertFalse(bound.get());
        assertFalse(bound.get(prefs));

        boundInt.set((android.content.Context) null, 500);
        assertEquals(100, boundInt.get());

        // Unbound settings read as the default and ignore bound-style writes.
        BoolSetting unbound = new BoolSetting("k_unbound_bool", false);
        assertFalse(unbound.get());
        unbound.set((android.content.Context) null, true);
        assertFalse(unbound.get(prefs));
        assertFalse(prefs.contains("k_unbound_bool"));
    }

    @Test
    void featureBoolSettingKnowsItsAppliedState() {
        // The value itself answers isApplied()/isActive() for its feature.
        assertEquals(LocketSettings.FEATURE_GATES.isApplied(), LocketSettings.UNLOCK_GOLD.isApplied());
        LocketSettings.markGoldPatchApplied();
        assertTrue(LocketSettings.UNLOCK_GOLD.isApplied());
        assertEquals(!LocketSettings.isPaused() && LocketSettings.UNLOCK_GOLD.get(),
                LocketSettings.UNLOCK_GOLD.isActive());
        assertEquals("gold", LocketSettings.UNLOCK_GOLD.featureId());
    }

    @Test
    void featureIntAndStringSettingsKnowTheirAppliedState() {
        LocketSettings.markPhotoQualityPatchApplied();
        assertTrue(LocketSettings.PHOTO_QUALITY.isApplied());
        assertEquals("photoQuality", LocketSettings.PHOTO_QUALITY.featureId());

        LocketSettings.markCustomFontPatchApplied();
        assertTrue(LocketSettings.CUSTOM_FONT.isApplied());
        assertEquals("customFont", LocketSettings.CUSTOM_FONT.featureId());
    }

    @Test
    void featureLongAndChoiceSettingsKnowTheirAppliedState() {
        LocketSettings.markTimeSpoofPatchApplied();
        assertTrue(LocketSettings.TIME_SPOOF_MILLIS.isApplied());
        assertEquals("timeSpoof", LocketSettings.TIME_SPOOF_MILLIS.featureId());

        LocketSettings.markVideoCropPatchApplied();
        assertTrue(LocketSettings.VIDEO_SIZE.isApplied());
        assertEquals("videoCrop", LocketSettings.VIDEO_SIZE.featureId());
    }

    @Test
    void featureHandleKnowsItsAppliedState() {
        // Features without a primary setting are asked via their handle.
        assertFalse(LocketSettings.COMPACT_PREVIEW.isApplied());
        assertEquals("compactPreview", LocketSettings.COMPACT_PREVIEW.featureId());
        LocketSettings.markCompactPreviewPatchApplied();
        assertTrue(LocketSettings.COMPACT_PREVIEW.isApplied());

        // CUSTOM_WIDGET has settings but no master toggle: the handle
        // answers at feature level and agrees with its bound settings.
        assertEquals("customWidget", LocketSettings.CUSTOM_WIDGET.featureId());
        assertEquals(LocketSettings.WIDGET_HIDE_CAPTIONS.isApplied(),
                LocketSettings.CUSTOM_WIDGET.isApplied());
        assertEquals(LocketSettings.CUSTOM_WIDGET.isApplied() && !LocketSettings.isPaused(),
                LocketSettings.CUSTOM_WIDGET.isActive());
    }

    @Test
    void descriptionsLiveOnTheSettings() {
        // Static description from the registry definition.
        assertEquals("Treats this account as Gold. Applies after refresh/restart.",
                LocketSettings.UNLOCK_GOLD.description());

        // Value-dependent descriptions.
        assertTrue(LocketSettings.PHOTO_QUALITY.descriptionFor(80).startsWith("80%"));
        assertEquals("Light (40%)", LocketSettings.WIDGET_BLUR_STRENGTH.descriptionFor(40));
        assertEquals("Hot pink. Applies after restart.",
                LocketSettings.GOLD_COLOR.descriptionFor("#FF2D65"));
        assertEquals("System", LocketSettings.CUSTOM_FONT.descriptionFor(""));
        assertEquals("Real streak", LocketSettings.STREAK_SPOOF_DAYS.descriptionFor(0));
    }

    @Test
    void locketSettingsRegistryDefaultsAndAppliedShims() {
        // No context is bound in unit tests: facades must read defaults.
        assertTrue(LocketSettings.UNLOCK_GOLD.get());
        assertEquals(80, LocketSettings.PHOTO_QUALITY.get());
        assertEquals(LocketSettings.PHOTO_QUALITY.defaultValue(), LocketSettings.PHOTO_QUALITY.get());
        assertEquals(20, LocketSettings.WIDGET_BLUR_STRENGTH.clamp(1));
        assertEquals(60, LocketSettings.BIOMETRIC_TIMEOUT.get());

        // Generic applied registry round-trip (unique id, no cross-test leakage).
        String id = "settingValueTestFeature";
        LocketSettings.unmarkApplied(id);
        assertFalse(LocketSettings.isApplied(id));
        LocketSettings.markApplied(id);
        assertTrue(LocketSettings.isApplied(id));
        LocketSettings.unmarkApplied(id);
        assertFalse(LocketSettings.isApplied(id));

        // Named shim methods delegate to the same registry.
        LocketSettings.markGoldPatchApplied();
        assertTrue(LocketSettings.UNLOCK_GOLD.isApplied());
        assertTrue(LocketSettings.UNLOCK_GOLD.isApplied());

        // Null ids are ignored rather than throwing.
        LocketSettings.markApplied(null);
        LocketSettings.unmarkApplied(null);
        assertFalse(LocketSettings.isApplied(null));
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(data);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = data.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = data.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = data.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key);
            return v instanceof Set ? (Set<String>) v : defValues;
        }

        @Override
        public boolean contains(String key) {
            return data.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                @Override
                public Editor putString(String key, String value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    data.put(key, values);
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    data.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    data.remove(key);
                    return this;
                }

                @Override
                public Editor clear() {
                    data.clear();
                    return this;
                }

                @Override
                public boolean commit() {
                    return true;
                }

                @Override
                public void apply() {
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }
    }
}
