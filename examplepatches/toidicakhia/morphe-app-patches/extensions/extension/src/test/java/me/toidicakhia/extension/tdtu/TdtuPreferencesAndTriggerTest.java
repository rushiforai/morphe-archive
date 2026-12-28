package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.ui.TdtuExtraDialog;

class TdtuPreferencesAndTriggerTest {

    static final class FakeSharedPreferences implements SharedPreferences {

        private final Map<String, Object> values = new HashMap<>();

        void putRawForTest(String key, Object value) {
            values.put(key, value);
        }

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = values.get(key);
            if (v == null) {
                return defValue;
            }
            return (String) v;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = values.get(key);
            if (v == null) {
                return defValues;
            }
            return new HashSet<>((Set<String>) v);
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = values.get(key);
            if (v == null) {
                return defValue;
            }
            return (Integer) v;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = values.get(key);
            if (v == null) {
                return defValue;
            }
            return (Long) v;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = values.get(key);
            if (v == null) {
                return defValue;
            }
            return (Float) v;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            if (v == null) {
                return defValue;
            }
            return (Boolean) v;
        }

        @Override
        public boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new FakeEditor();
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        private final class FakeEditor implements Editor {

            private final Map<String, Object> staged = new HashMap<>();
            private final Set<String> removals = new HashSet<>();
            private boolean clearAll;

            @Override
            public Editor putString(String key, String value) {
                if (value == null) {
                    removals.add(key);
                    staged.remove(key);
                } else {
                    staged.put(key, value);
                    removals.remove(key);
                }
                return this;
            }

            @Override
            public Editor putStringSet(String key, Set<String> value) {
                if (value == null) {
                    removals.add(key);
                    staged.remove(key);
                } else {
                    staged.put(key, new HashSet<>(value));
                    removals.remove(key);
                }
                return this;
            }

            @Override
            public Editor putInt(String key, int value) {
                staged.put(key, value);
                removals.remove(key);
                return this;
            }

            @Override
            public Editor putLong(String key, long value) {
                staged.put(key, value);
                removals.remove(key);
                return this;
            }

            @Override
            public Editor putFloat(String key, float value) {
                staged.put(key, value);
                removals.remove(key);
                return this;
            }

            @Override
            public Editor putBoolean(String key, boolean value) {
                staged.put(key, value);
                removals.remove(key);
                return this;
            }

            @Override
            public Editor remove(String key) {
                removals.add(key);
                staged.remove(key);
                return this;
            }

            @Override
            public Editor clear() {
                clearAll = true;
                staged.clear();
                removals.clear();
                return this;
            }

            @Override
            public boolean commit() {
                apply();
                return true;
            }

            @Override
            public void apply() {
                if (clearAll) {
                    values.clear();
                }
                for (String key : removals) {
                    values.remove(key);
                }
                values.putAll(staged);
            }
        }
    }

    @BeforeEach
    void setUp() {
        TdtuRuntimeConfig.resetDefaults();
        TdtuPreferences.resetForTest();
    }

    @AfterEach
    void tearDown() {
        TdtuPreferences.resetForTest();
        TdtuRuntimeConfig.resetDefaults();
    }

    @Test
    void runtimeConfigCaptureAndRestoreBuildDefaultsAndBitflags() {
        // Verify the 6 active extension-backed bitflags retain their original shift values and are mutually disjoint
        int[] bits = {
                TdtuRuntimeConfig.BIT_KEEP_SCREEN_ON,
                TdtuRuntimeConfig.BIT_DISABLE_UPDATES,
                TdtuRuntimeConfig.BIT_NOTIFICATION_FIX,
                TdtuRuntimeConfig.BIT_SETTINGS_MENU,
                TdtuRuntimeConfig.BIT_M3E_UI,
                TdtuRuntimeConfig.BIT_WIDGETS,
        };
        int[] expectedShifts = {6, 7, 11, 15, 16, 17};
        int combined = 0;
        for (int i = 0; i < bits.length; i++) {
            assertEquals(1 << expectedShifts[i], bits[i]);
            assertEquals(0, combined & bits[i]);
            combined |= bits[i];
        }
        assertEquals(0x388C0, combined);

        // Simulate bytecode patch values set during init()
        TdtuRuntimeConfig.keepScreenOn = true;
        TdtuRuntimeConfig.disableUpdatePrompts = true;
        TdtuRuntimeConfig.notificationChannelName = "Patch Channel";
        TdtuRuntimeConfig.notificationChannelDescription = "Patch Desc";
        TdtuRuntimeConfig.settingsMenuEnabled = true;
        TdtuRuntimeConfig.appliedPatchesMask = TdtuRuntimeConfig.BIT_M3E_UI | TdtuRuntimeConfig.BIT_SETTINGS_MENU;

        TdtuRuntimeConfig.captureBuildDefaults();

        // Mutate runtime fields away from build defaults
        TdtuRuntimeConfig.keepScreenOn = false;
        TdtuRuntimeConfig.disableUpdatePrompts = false;
        TdtuRuntimeConfig.notificationChannelName = "Changed";
        TdtuRuntimeConfig.notificationChannelDescription = "Changed Desc";

        TdtuRuntimeConfig.restoreBuildDefaults();

        assertTrue(TdtuRuntimeConfig.keepScreenOn);
        assertTrue(TdtuRuntimeConfig.disableUpdatePrompts);
        assertEquals("Patch Channel", TdtuRuntimeConfig.notificationChannelName);
        assertEquals("Patch Desc", TdtuRuntimeConfig.notificationChannelDescription);

        // resetDefaults clears settingsMenuEnabled and appliedPatchesMask as well
        TdtuRuntimeConfig.resetDefaults();
        assertFalse(TdtuRuntimeConfig.settingsMenuEnabled);
        assertEquals(0, TdtuRuntimeConfig.appliedPatchesMask);
        assertFalse(TdtuRuntimeConfig.keepScreenOn);
        assertFalse(TdtuRuntimeConfig.disableUpdatePrompts);
    }

    @Test
    void preferencesLayerOverridesOnlyPresentKeysAndPreservesNonPrefKeysOnReset() {
        // Build defaults baked in by patches
        TdtuRuntimeConfig.keepScreenOn = true;
        TdtuRuntimeConfig.disableUpdatePrompts = true;
        TdtuRuntimeConfig.notificationChannelName = "Baked Channel";
        TdtuRuntimeConfig.notificationChannelDescription = "Baked Desc";
        TdtuRuntimeConfig.captureBuildDefaults();

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putString("today_schedule_date", "2026-12-19")
                .putString("today_schedule_summary_vi", "1 buổi • Tiết 1-3")
                .putBoolean(TdtuPreferences.KEEP_SCREEN_ON.key(), false)
                .putString(TdtuPreferences.NOTIFICATION_CHANNEL_NAME.key(), "Custom Alerts")
                .apply();

        TdtuPreferences.initForTest(prefs);

        // Modified keys override build defaults
        assertFalse(TdtuRuntimeConfig.keepScreenOn);
        assertEquals("Custom Alerts", TdtuRuntimeConfig.notificationChannelName);

        // Unmodified keys inherit build defaults
        assertTrue(TdtuRuntimeConfig.disableUpdatePrompts);
        assertEquals("Baked Desc", TdtuRuntimeConfig.notificationChannelDescription);

        // Reset clears ONLY pref_* keys and restores build defaults while keeping non-pref keys intact
        TdtuPreferences.resetToBuildDefaults(null);

        assertTrue(TdtuRuntimeConfig.keepScreenOn);
        assertTrue(TdtuRuntimeConfig.disableUpdatePrompts);
        assertEquals("Baked Channel", TdtuRuntimeConfig.notificationChannelName);

        assertFalse(prefs.contains(TdtuPreferences.KEEP_SCREEN_ON.key()));
        assertFalse(prefs.contains(TdtuPreferences.NOTIFICATION_CHANNEL_NAME.key()));

        // Non-pref_* keys remain untouched
        assertEquals("2026-12-19", prefs.getString("today_schedule_date", null));
        assertEquals("1 buổi • Tiết 1-3", prefs.getString("today_schedule_summary_vi", null));
    }

    @Test
    void upgradeCompatIgnoresStaleLegacyKeysAndSweepsLegacyPrefKeysOnReset() {
        TdtuRuntimeConfig.keepScreenOn = true;
        TdtuRuntimeConfig.notificationChannelName = "Baked Channel";
        TdtuRuntimeConfig.captureBuildDefaults();

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putString("pref_dark_mode", "force_dark")
                .putString("pref_dark_surface_color", "#000000")
                .putString("pref_font_scale", "1.25")
                .putBoolean("pref_webview_zoom", true)
                .putBoolean("pref_pdf_night_mode", true)
                .putBoolean("pref_block_i18n_ota_cache", true)
                .putBoolean("pref_fix_today_schedule", true)
                .putString("today_schedule_date", "2026-12-19")
                .putString("today_schedule_raw_timetable", "{\"lstThoiKhoaBieu\":[]}")
                .putBoolean(TdtuPreferences.KEEP_SCREEN_ON.key(), false)
                .apply();

        assertDoesNotThrow(() -> TdtuPreferences.initForTest(prefs));
        assertFalse(TdtuRuntimeConfig.keepScreenOn);
        assertEquals("Baked Channel", TdtuRuntimeConfig.notificationChannelName);

        TdtuPreferences.resetToBuildDefaults(null);

        assertTrue(TdtuRuntimeConfig.keepScreenOn);
        assertFalse(prefs.contains("pref_dark_mode"));
        assertFalse(prefs.contains("pref_dark_surface_color"));
        assertFalse(prefs.contains("pref_font_scale"));
        assertFalse(prefs.contains("pref_webview_zoom"));
        assertFalse(prefs.contains("pref_pdf_night_mode"));
        assertFalse(prefs.contains("pref_block_i18n_ota_cache"));
        assertFalse(prefs.contains("pref_fix_today_schedule"));
        assertFalse(prefs.contains(TdtuPreferences.KEEP_SCREEN_ON.key()));

        // Non-pref_* legacy keys remain untouched
        assertEquals("2026-12-19", prefs.getString("today_schedule_date", null));
        assertEquals("{\"lstThoiKhoaBieu\":[]}", prefs.getString("today_schedule_raw_timetable", null));
    }

    @Test
    void invalidPreferenceValuesAreSafelyIgnoredAndFallBackToDefaults() {
        TdtuRuntimeConfig.notificationChannelName = "Valid Name";
        TdtuRuntimeConfig.notificationChannelDescription = "Valid Desc";
        TdtuRuntimeConfig.captureBuildDefaults();

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit()
                .putString(TdtuPreferences.NOTIFICATION_CHANNEL_NAME.key(), "   ")
                .putString(TdtuPreferences.NOTIFICATION_CHANNEL_DESC.key(), "")
                .apply();

        TdtuPreferences.initForTest(prefs);

        assertEquals("Valid Name", TdtuRuntimeConfig.notificationChannelName);
        assertEquals("Valid Desc", TdtuRuntimeConfig.notificationChannelDescription);
    }

    @Test
    void semanticsTriggerNormalizationAndMatchingHandlesVietnameseAndEnglish() {
        assertEquals("caidat", TdtuSemanticsTrigger.normalizeLabel("Cài đặt"));
        assertEquals("quanlyungdung", TdtuSemanticsTrigger.normalizeLabel("Quản lý ứng dụng"));
        assertEquals("manhinhtoi", TdtuSemanticsTrigger.normalizeLabel("Màn hình tối"));
        assertEquals("homnay19122026", TdtuSemanticsTrigger.normalizeLabel("Hôm nay: 19/12/2026"));
        assertEquals("lichtrong", TdtuSemanticsTrigger.normalizeLabel("Lịch trống"));
        assertEquals("tdtustudent", TdtuSemanticsTrigger.normalizeLabel("TDTU Student"));
        assertEquals("congthongtinsinhvien", TdtuSemanticsTrigger.normalizeLabel("CỔNG THÔNG TIN SINH VIÊN"));
        assertEquals("xemthoikhoabieu", TdtuSemanticsTrigger.normalizeLabel("Xem thời khóa biểu"));
        assertEquals("", TdtuSemanticsTrigger.normalizeLabel(null));
        assertEquals("", TdtuSemanticsTrigger.normalizeLabel("   ---   "));

        // Positive matches
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Cài đặt"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Quản lý ứng dụng"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Màn hình tối"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Dark Mode"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Hôm nay: 19/12/2026"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Lịch trống"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("TDTU Student"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("CỔNG THÔNG TIN SINH VIÊN"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Student Portal"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Xem thời khóa biểu"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("View timetable"));
        assertTrue(TdtuSemanticsTrigger.matchesTriggerLabel("Settings"));

        // Negative non-matching labels
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel("Học phí"));
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel("Kết quả học tập"));
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel("Thời khóa biểu"));
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel("Lịch thi"));
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel(""));
        assertFalse(TdtuSemanticsTrigger.matchesTriggerLabel(null));
    }

    @Test
    void enableAccessibilityStateListenersInvokesBridgeListenerStructurally() {
        final int[] calls = {0};
        final boolean[] lastState = {false};

        AccessibilityManager.AccessibilityStateChangeListener listener =
                new AccessibilityManager.AccessibilityStateChangeListener() {
                    @Override
                    public void onAccessibilityStateChanged(boolean enabled) {
                        calls[0]++;
                        lastState[0] = enabled;
                    }
                };

        Object fakeBridge = new Object() {
            @SuppressWarnings("unused")
            private final AccessibilityManager.AccessibilityStateChangeListener a = listener;
            @SuppressWarnings("unused")
            private final Object duplicateRef = listener;
            @SuppressWarnings("unused")
            private final String unrelated = "ignore";
        };

        assertFalse(TdtuSemanticsTrigger.enableAccessibilityStateListeners(null));
        assertTrue(TdtuSemanticsTrigger.enableAccessibilityStateListeners(fakeBridge));
        assertEquals(1, calls[0]);
        assertTrue(lastState[0]);
    }

    @Test
    void preferencesHandleClassCastExceptions() {
        TdtuRuntimeConfig.keepScreenOn = true;
        TdtuRuntimeConfig.notificationChannelName = "Baked Name";
        TdtuRuntimeConfig.notificationChannelDescription = "Baked Desc";
        TdtuRuntimeConfig.captureBuildDefaults();

        // Inject wrong types to trigger ClassCastException inside SharedPreferences getters
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.putRawForTest(TdtuPreferences.KEEP_SCREEN_ON.key(), "not-a-boolean");
        prefs.putRawForTest(TdtuPreferences.NOTIFICATION_CHANNEL_NAME.key(), 999);
        prefs.putRawForTest(TdtuPreferences.DISABLE_UPDATE_PROMPTS.key(), Boolean.TRUE);

        assertDoesNotThrow(() -> TdtuPreferences.initForTest(prefs));
        // Wrong-type keys safely fall back to build defaults; valid keys still apply
        assertTrue(TdtuRuntimeConfig.keepScreenOn);
        assertEquals("Baked Name", TdtuRuntimeConfig.notificationChannelName);
        assertTrue(TdtuRuntimeConfig.disableUpdatePrompts);
    }

    @Test
    void m3eSchedulePreferencesDefaultsValidationSyncAndReset() {
        assertEquals("pref_m3e_schedule_view", TdtuPreferences.M3E_SCHEDULE_VIEW.key());
        assertEquals("agenda", TdtuPreferences.M3E_SCHEDULE_VIEW.defaultValue());
        assertEquals(
                Arrays.asList("agenda", "grid"),
                new ArrayList<>(TdtuPreferences.M3E_SCHEDULE_VIEW.choices())
        );
        assertEquals("pref_m3e_schedule_hide_absent", TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.key());
        assertFalse(TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.defaultValue());
        assertEquals("pref_m3e_schedule_room_hints", TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key());
        assertFalse(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.defaultValue());
        assertEquals("pref_m3e_subject_colors", TdtuPreferences.M3E_SUBJECT_COLORS.key());
        assertEquals("", TdtuPreferences.M3E_SUBJECT_COLORS.defaultValue());

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);

        assertEquals("agenda", TdtuRuntimeConfig.m3eScheduleView);
        assertFalse(TdtuRuntimeConfig.m3eScheduleHideAbsent);
        assertFalse(TdtuRuntimeConfig.m3eScheduleRoomHints);
        assertEquals("", TdtuRuntimeConfig.m3eSubjectColors);

        // Capture non-default build defaults to verify fallback & reset behavior
        TdtuRuntimeConfig.m3eScheduleView = "grid";
        TdtuRuntimeConfig.m3eScheduleHideAbsent = true;
        TdtuRuntimeConfig.m3eScheduleRoomHints = true;
        TdtuRuntimeConfig.m3eSubjectColors = "501001=cobalt";
        TdtuRuntimeConfig.captureBuildDefaults();

        // Invalid view choice and wrong types fall back to build defaults
        prefs.edit()
                .putString(TdtuPreferences.M3E_SCHEDULE_VIEW.key(), "invalid_view")
                .apply();
        prefs.putRawForTest(TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.key(), "not-bool");
        prefs.putRawForTest(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key(), 123);
        prefs.putRawForTest(TdtuPreferences.M3E_SUBJECT_COLORS.key(), Boolean.TRUE);
        assertDoesNotThrow(TdtuPreferences::syncToRuntimeConfig);

        assertEquals("grid", TdtuRuntimeConfig.m3eScheduleView);
        assertTrue(TdtuRuntimeConfig.m3eScheduleHideAbsent);
        assertTrue(TdtuRuntimeConfig.m3eScheduleRoomHints);
        assertEquals("501001=cobalt", TdtuRuntimeConfig.m3eSubjectColors);

        // Valid persisted overrides sync cleanly
        prefs.edit()
                .putString(TdtuPreferences.M3E_SCHEDULE_VIEW.key(), "agenda")
                .putBoolean(TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.key(), false)
                .putBoolean(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key(), false)
                .putString(TdtuPreferences.M3E_SUBJECT_COLORS.key(), "502002=teal;503003=coral")
                .apply();
        TdtuPreferences.syncToRuntimeConfig();

        assertEquals("agenda", TdtuRuntimeConfig.m3eScheduleView);
        assertFalse(TdtuRuntimeConfig.m3eScheduleHideAbsent);
        assertFalse(TdtuRuntimeConfig.m3eScheduleRoomHints);
        assertEquals("502002=teal;503003=coral", TdtuRuntimeConfig.m3eSubjectColors);

        // Explicit empty string clears subject colors instead of falling back to build default
        prefs.edit()
                .putString(TdtuPreferences.M3E_SUBJECT_COLORS.key(), "")
                .apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("", TdtuRuntimeConfig.m3eSubjectColors);

        // Reset restores all four build defaults and removes pref_* keys
        TdtuPreferences.resetToBuildDefaults(null);
        assertEquals("grid", TdtuRuntimeConfig.m3eScheduleView);
        assertTrue(TdtuRuntimeConfig.m3eScheduleHideAbsent);
        assertTrue(TdtuRuntimeConfig.m3eScheduleRoomHints);
        assertEquals("501001=cobalt", TdtuRuntimeConfig.m3eSubjectColors);
        assertFalse(prefs.contains(TdtuPreferences.M3E_SCHEDULE_VIEW.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key()));
        assertFalse(prefs.contains(TdtuPreferences.M3E_SUBJECT_COLORS.key()));

        // resetDefaults restores hardcoded defaults
        TdtuRuntimeConfig.resetDefaults();
        assertEquals("agenda", TdtuRuntimeConfig.m3eScheduleView);
        assertFalse(TdtuRuntimeConfig.m3eScheduleHideAbsent);
        assertFalse(TdtuRuntimeConfig.m3eScheduleRoomHints);
        assertEquals("", TdtuRuntimeConfig.m3eSubjectColors);
    }

    @Test
    void m3eDefaultSemesterDefaultsValidationSyncResetAndLabels() {
        assertEquals("pref_m3e_default_semester", TdtuPreferences.M3E_DEFAULT_SEMESTER.key());
        assertEquals("auto", TdtuPreferences.M3E_DEFAULT_SEMESTER.defaultValue());
        assertEquals(
                Arrays.asList("auto", "hk1", "hk2", "hk3"),
                new ArrayList<>(TdtuPreferences.M3E_DEFAULT_SEMESTER.choices())
        );

        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester(null));
        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester(""));
        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester("   "));
        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester("invalid"));
        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester("20261"));
        assertEquals("auto", TdtuPreferences.normalizeDefaultSemester("AUTO"));
        assertEquals("hk1", TdtuPreferences.normalizeDefaultSemester("hk1"));
        assertEquals("hk1", TdtuPreferences.normalizeDefaultSemester(" HK1 "));
        assertEquals("hk2", TdtuPreferences.normalizeDefaultSemester("hk2"));
        assertEquals("hk3", TdtuPreferences.normalizeDefaultSemester("HK3"));

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        assertEquals("auto", TdtuRuntimeConfig.m3eDefaultSemester);

        // Capture non-default build default to verify fallback & reset behavior
        TdtuRuntimeConfig.m3eDefaultSemester = "hk2";
        TdtuRuntimeConfig.captureBuildDefaults();

        prefs.edit().putString(TdtuPreferences.M3E_DEFAULT_SEMESTER.key(), "hk99").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("hk2", TdtuRuntimeConfig.m3eDefaultSemester);

        prefs.putRawForTest(TdtuPreferences.M3E_DEFAULT_SEMESTER.key(), 123);
        assertDoesNotThrow(TdtuPreferences::syncToRuntimeConfig);
        assertEquals("hk2", TdtuRuntimeConfig.m3eDefaultSemester);

        for (String choice : Arrays.asList("hk1", "hk2", "hk3", "auto")) {
            prefs.edit().putString(TdtuPreferences.M3E_DEFAULT_SEMESTER.key(), choice).apply();
            TdtuPreferences.syncToRuntimeConfig();
            assertEquals(choice, TdtuRuntimeConfig.m3eDefaultSemester);
        }

        prefs.edit().putString(TdtuPreferences.M3E_DEFAULT_SEMESTER.key(), " HK3 ").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("hk3", TdtuRuntimeConfig.m3eDefaultSemester);

        TdtuPreferences.resetToBuildDefaults(null);
        assertEquals("hk2", TdtuRuntimeConfig.m3eDefaultSemester);
        assertFalse(prefs.contains(TdtuPreferences.M3E_DEFAULT_SEMESTER.key()));

        TdtuRuntimeConfig.resetDefaults();
        assertEquals("auto", TdtuRuntimeConfig.m3eDefaultSemester);

        // Year-stripped bilingual labels
        assertEquals("T\u1ef1 \u0111\u1ed9ng", TdtuExtraDialog.formatDefaultSemesterLabel("auto", true));
        assertEquals("HK1", TdtuExtraDialog.formatDefaultSemesterLabel("hk1", true));
        assertEquals("HK2", TdtuExtraDialog.formatDefaultSemesterLabel("hk2", true));
        assertEquals("HK H\u00e8", TdtuExtraDialog.formatDefaultSemesterLabel("hk3", true));
        assertEquals("T\u1ef1 \u0111\u1ed9ng", TdtuExtraDialog.formatDefaultSemesterLabel("invalid", true));
        assertEquals("T\u1ef1 \u0111\u1ed9ng", TdtuExtraDialog.formatDefaultSemesterLabel(null, true));

        assertEquals("Auto", TdtuExtraDialog.formatDefaultSemesterLabel("auto", false));
        assertEquals("HK1", TdtuExtraDialog.formatDefaultSemesterLabel("hk1", false));
        assertEquals("HK2", TdtuExtraDialog.formatDefaultSemesterLabel("hk2", false));
        assertEquals("Summer", TdtuExtraDialog.formatDefaultSemesterLabel("hk3", false));
        assertEquals("Auto", TdtuExtraDialog.formatDefaultSemesterLabel("invalid", false));
        assertEquals("Auto", TdtuExtraDialog.formatDefaultSemesterLabel(null, false));
    }

    @Test
    void m3eQuickAccessCatalogParsingSerializationSyncAndReset() {
        assertEquals("pref_m3e_quick_access", TdtuPreferences.M3E_QUICK_ACCESS.key());
        assertEquals("", TdtuPreferences.M3E_QUICK_ACCESS.defaultValue());

        List<String> expectedCatalog = Arrays.asList(
                "id_pass",
                "scan_qr",
                "tuition",
                "drl",
                "exams",
                "schedule_grid",
                "elearning",
                "profile",
                "handbook",
                "notices",
                "patches",
                "classic"
        );
        List<String> expectedDefaults = Arrays.asList(
                "id_pass",
                "scan_qr",
                "tuition",
                "drl",
                "exams",
                "elearning",
                "handbook",
                "classic"
        );
        assertEquals(expectedCatalog, TdtuPreferences.QUICK_ACCESS_CATALOG);
        assertEquals(expectedDefaults, TdtuPreferences.DEFAULT_QUICK_ACCESS_IDS);

        // Empty / null / garbage fall back to DEFAULT_QUICK_ACCESS_IDS
        assertEquals(expectedDefaults, TdtuPreferences.parseQuickAccessIds(null));
        assertEquals(expectedDefaults, TdtuPreferences.parseQuickAccessIds(""));
        assertEquals(expectedDefaults, TdtuPreferences.parseQuickAccessIds("   "));
        assertEquals(expectedDefaults, TdtuPreferences.parseQuickAccessIds(",,,"));
        assertEquals(expectedDefaults, TdtuPreferences.parseQuickAccessIds("unknown,foo,bar"));

        // Custom order round-trip
        List<String> custom = Arrays.asList("patches", "notices", "schedule_grid", "id_pass");
        String serialized = TdtuPreferences.serializeQuickAccessIds(custom);
        assertEquals("patches,notices,schedule_grid,id_pass", serialized);
        assertEquals(custom, TdtuPreferences.parseQuickAccessIds(serialized));

        // Deduplication, trimming, case normalization, and unknown-ID stripping
        assertEquals(
                Arrays.asList("elearning", "notices", "classic"),
                TdtuPreferences.parseQuickAccessIds(" elearning , BAD_ID , notices , ELEARNING , , classic , unknown ")
        );
        assertEquals(
                "drl,exams",
                TdtuPreferences.serializeQuickAccessIds(Arrays.asList(" DRL ", "nope", "exams", "drl", null, ""))
        );
        assertEquals("", TdtuPreferences.serializeQuickAccessIds(null));
        assertEquals("", TdtuPreferences.serializeQuickAccessIds(Collections.emptyList()));
        assertEquals("", TdtuPreferences.serializeQuickAccessIds(Arrays.asList("bad_id", "  ")));

        // RuntimeConfig sync, invalid-type fallback, and reset
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        assertEquals("", TdtuRuntimeConfig.m3eQuickAccess);

        TdtuRuntimeConfig.m3eQuickAccess = "drl,exams";
        TdtuRuntimeConfig.captureBuildDefaults();

        prefs.putRawForTest(TdtuPreferences.M3E_QUICK_ACCESS.key(), Boolean.TRUE);
        assertDoesNotThrow(TdtuPreferences::syncToRuntimeConfig);
        assertEquals("drl,exams", TdtuRuntimeConfig.m3eQuickAccess);

        prefs.edit().putString(TdtuPreferences.M3E_QUICK_ACCESS.key(), "patches,classic").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("patches,classic", TdtuRuntimeConfig.m3eQuickAccess);

        prefs.edit().putString(TdtuPreferences.M3E_QUICK_ACCESS.key(), "").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("", TdtuRuntimeConfig.m3eQuickAccess);

        prefs.edit().putString(TdtuPreferences.M3E_QUICK_ACCESS.key(), "notices,profile").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("notices,profile", TdtuRuntimeConfig.m3eQuickAccess);

        TdtuPreferences.resetToBuildDefaults(null);
        assertEquals("drl,exams", TdtuRuntimeConfig.m3eQuickAccess);
        assertFalse(prefs.contains(TdtuPreferences.M3E_QUICK_ACCESS.key()));

        TdtuRuntimeConfig.resetDefaults();
        assertEquals("", TdtuRuntimeConfig.m3eQuickAccess);
    }

    @Test
    void m3eBlurLevelPreferenceContractAndNormalization() {
        assertEquals("pref_m3e_blur_level", TdtuPreferences.M3E_BLUR_LEVEL.key());
        assertEquals("medium", TdtuPreferences.M3E_BLUR_LEVEL.defaultValue());
        assertEquals(
                Arrays.asList("off", "subtle", "medium", "strong"),
                new ArrayList<>(TdtuPreferences.M3E_BLUR_LEVEL.choices())
        );
        assertEquals("medium", TdtuPreferences.normalizeBlurLevel(null));
        assertEquals("medium", TdtuPreferences.normalizeBlurLevel("invalid"));
        assertEquals("strong", TdtuPreferences.normalizeBlurLevel(" STRONG "));
        assertEquals("off", TdtuPreferences.normalizeBlurLevel("off"));

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        TdtuRuntimeConfig.resetDefaults();
        TdtuRuntimeConfig.captureBuildDefaults();
        assertEquals("medium", TdtuRuntimeConfig.m3eBlurLevel);

        prefs.edit().putString(TdtuPreferences.M3E_BLUR_LEVEL.key(), "bogus").apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("medium", TdtuRuntimeConfig.m3eBlurLevel);

        prefs.putRawForTest(TdtuPreferences.M3E_BLUR_LEVEL.key(), 42);
        TdtuPreferences.syncToRuntimeConfig();
        assertEquals("medium", TdtuRuntimeConfig.m3eBlurLevel);

        for (String choice : TdtuPreferences.M3E_BLUR_LEVEL.choices()) {
            prefs.edit().putString(TdtuPreferences.M3E_BLUR_LEVEL.key(), choice).apply();
            TdtuPreferences.syncToRuntimeConfig();
            assertEquals(choice, TdtuRuntimeConfig.m3eBlurLevel);
        }

        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(prefs.contains(TdtuPreferences.M3E_BLUR_LEVEL.key()));
        assertEquals("medium", TdtuRuntimeConfig.m3eBlurLevel);
    }

    @Test
    void m3eMaskMeAvatarPreferenceContractAndReset() {
        assertEquals("pref_m3e_mask_me_avatar", TdtuPreferences.M3E_MASK_ME_AVATAR.key());
        assertFalse(TdtuPreferences.M3E_MASK_ME_AVATAR.defaultValue());

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        TdtuRuntimeConfig.resetDefaults();
        assertFalse(TdtuRuntimeConfig.m3eMaskMeAvatar);

        TdtuRuntimeConfig.m3eMaskMeAvatar = true;
        TdtuRuntimeConfig.captureBuildDefaults();
        TdtuPreferences.syncToRuntimeConfig();
        assertTrue(TdtuRuntimeConfig.m3eMaskMeAvatar);

        // Wrong-type value must not throw and must keep build default
        prefs.putRawForTest(TdtuPreferences.M3E_MASK_ME_AVATAR.key(), "not_a_bool");
        assertDoesNotThrow(TdtuPreferences::syncToRuntimeConfig);
        assertTrue(TdtuRuntimeConfig.m3eMaskMeAvatar);

        prefs.edit().putBoolean(TdtuPreferences.M3E_MASK_ME_AVATAR.key(), false).apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertFalse(TdtuRuntimeConfig.m3eMaskMeAvatar);

        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(prefs.contains(TdtuPreferences.M3E_MASK_ME_AVATAR.key()));
        assertTrue(TdtuRuntimeConfig.m3eMaskMeAvatar);

        TdtuRuntimeConfig.resetDefaults();
        assertFalse(TdtuRuntimeConfig.m3eMaskMeAvatar);

        String previousLang = TdtuM3eStrings.getLanguage();
        try {
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            String titleVi = TdtuM3eStrings.get("me_mask_avatar_title");
            String subVi = TdtuM3eStrings.get("me_mask_avatar_sub");
            assertFalse(titleVi.isEmpty());
            assertFalse(subVi.isEmpty());
            assertNotEquals(titleVi, subVi);

            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_EN);
            String titleEn = TdtuM3eStrings.get("me_mask_avatar_title");
            String subEn = TdtuM3eStrings.get("me_mask_avatar_sub");
            assertFalse(titleEn.isEmpty());
            assertFalse(subEn.isEmpty());
            assertNotEquals(titleEn, subEn);

            assertNotEquals(titleVi, titleEn);
            assertNotEquals(subVi, subEn);
        } finally {
            TdtuM3eStrings.setLanguage(previousLang);
        }
    }

    @Test
    void m3eShowNewsPreferenceDefaultsTrueSyncsAndResetsToBuildDefault() {
        assertEquals("pref_m3e_show_news", TdtuPreferences.M3E_SHOW_NEWS.key());
        assertTrue(TdtuPreferences.M3E_SHOW_NEWS.defaultValue());

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TdtuPreferences.initForTest(prefs);
        TdtuRuntimeConfig.resetDefaults();
        assertTrue(TdtuRuntimeConfig.m3eShowNews);

        // Wrong type keeps build default
        TdtuRuntimeConfig.m3eShowNews = true;
        TdtuRuntimeConfig.captureBuildDefaults();
        prefs.putRawForTest(TdtuPreferences.M3E_SHOW_NEWS.key(), "not_a_bool");
        assertDoesNotThrow(TdtuPreferences::syncToRuntimeConfig);
        assertTrue(TdtuRuntimeConfig.m3eShowNews);

        // Override to false syncs to runtime config
        prefs.edit().putBoolean(TdtuPreferences.M3E_SHOW_NEWS.key(), false).apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertFalse(TdtuRuntimeConfig.m3eShowNews);

        // Reset restores build default and removes pref key
        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(prefs.contains(TdtuPreferences.M3E_SHOW_NEWS.key()));
        assertTrue(TdtuRuntimeConfig.m3eShowNews);

        // Non-true build default is respected on reset
        TdtuRuntimeConfig.m3eShowNews = false;
        TdtuRuntimeConfig.captureBuildDefaults();
        prefs.edit().putBoolean(TdtuPreferences.M3E_SHOW_NEWS.key(), true).apply();
        TdtuPreferences.syncToRuntimeConfig();
        assertTrue(TdtuRuntimeConfig.m3eShowNews);
        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(TdtuRuntimeConfig.m3eShowNews);

        TdtuRuntimeConfig.resetDefaults();
        assertTrue(TdtuRuntimeConfig.m3eShowNews);
    }

    @Test
    void flushTogglesNonPrefMarkerAndCommitsWithoutDisturbingPrefKeys() {
        assertTrue(TdtuPreferences.flush(null));

        FakeSharedPreferences prefs = new FakeSharedPreferences();
        prefs.edit().putBoolean(TdtuPreferences.KEEP_SCREEN_ON.key(), true).apply();
        TdtuPreferences.initForTest(prefs);

        assertTrue(TdtuPreferences.flush(null));
        assertTrue(prefs.getBoolean("_flush_marker", false));
        assertTrue(prefs.getBoolean(TdtuPreferences.KEEP_SCREEN_ON.key(), false));

        assertTrue(TdtuPreferences.flush(null));
        assertFalse(prefs.getBoolean("_flush_marker", true));

        // Wrong-type marker value recovers cleanly without throwing.
        prefs.putRawForTest("_flush_marker", "corrupted");
        assertTrue(TdtuPreferences.flush(null));
        assertTrue(prefs.getBoolean("_flush_marker", false));

        // Marker uses a non-pref_* key so resetToBuildDefaults leaves it alone.
        TdtuPreferences.resetToBuildDefaults(null);
        assertFalse(prefs.contains(TdtuPreferences.KEEP_SCREEN_ON.key()));
        assertTrue(prefs.contains("_flush_marker"));
    }
}
