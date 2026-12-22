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
package me.toidicakhia.extension.azota;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.util.Locale;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzotaSettingsTest {

    @BeforeEach
    void setUp() {
        AzotaSettings.resetForTest();
    }

    @Test
    void runtimeDefaultsAreOffOnlyForBuildsWithPatchesSettings() {
        assertTrue(AzotaSettings.runtimeDefault(1));
        assertTrue(AzotaSettings.runtimeDefault(3));
        assertFalse(AzotaSettings.runtimeDefault(5));
        assertFalse(AzotaSettings.runtimeDefault(7));
    }

    @Test
    void savedSwitchValuesOverrideBuildDefaults() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        prefs.edit().putBoolean("azota_app_leave_master", true)
                .putBoolean("azota_allow_screenshots_master", false).apply();
        AzotaSettings.setPrefsForTest(prefs, new InMemorySharedPreferences());

        assertTrue(AzotaSettings.APP_LEAVE_MASTER.get());
        assertFalse(AzotaSettings.ALLOW_SCREENSHOTS_MASTER.get());
    }

    @Test
    void headlessUnboundDefaultsAreAllActive() {
        assertTrue(AzotaSettings.isKeepAppResumedActive());
        assertTrue(AzotaSettings.isKeepWebViewVisibleActive());
        assertTrue(AzotaSettings.isWebAntiWatcherActive());
        assertTrue(AzotaSettings.isClearExamLogsOnStartupActive());
        assertTrue(AzotaSettings.isBypassFlagSecureActive());
        assertTrue(AzotaSettings.isSuppressCaptureCallbacksActive());
        assertEquals(0, AzotaSettings.getAppliedRuntimePatchCount());
        assertEquals("", AzotaSettings.getActiveBadgeText());
    }

    @Test
    void initFallsBackToDirectContextWhenApplicationContextIsNull() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        Context stub = new DirectPrefsContext(prefs);
        AzotaSettings.init(stub);
        AzotaSettings.KEEP_APP_RESUMED.set(stub, false);
        assertFalse(AzotaSettings.isKeepAppResumedActive());
    }

    @Test
    void masterToggleDisablesAllChildrenWithoutMutatingChildPrefs() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        AzotaSettings.setPrefsForTest(prefs, new InMemorySharedPreferences());
        AzotaSettings.markAppLeaveWatcherPatchApplied();
        AzotaSettings.APP_LEAVE_MASTER.set(prefs, false);
        assertFalse(AzotaSettings.isKeepAppResumedActive());
        assertFalse(AzotaSettings.isKeepWebViewVisibleActive());
        assertFalse(AzotaSettings.isWebAntiWatcherActive());
        assertFalse(AzotaSettings.isClearExamLogsOnStartupActive());
        assertTrue(AzotaSettings.KEEP_APP_RESUMED.get());
        assertEquals("0/1", AzotaSettings.getActiveBadgeText());

        // Screenshot master toggle disables both children without mutating child prefs
        AzotaSettings.markAllowScreenshotsPatchApplied();
        AzotaSettings.ALLOW_SCREENSHOTS_MASTER.set(prefs, false);
        assertFalse(AzotaSettings.isBypassFlagSecureActive());
        assertFalse(AzotaSettings.isSuppressCaptureCallbacksActive());
        assertTrue(AzotaSettings.BYPASS_FLAG_SECURE.get());
        assertTrue(AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.get());
        assertEquals("0/2", AzotaSettings.getActiveBadgeText());
    }

    @Test
    void languageResolutionOrderMatchesSpec() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        InMemorySharedPreferences flutter = new InMemorySharedPreferences();
        AzotaSettings.setPrefsForTest(prefs, flutter);

        // 1) Explicit DISPLAY_LANGUAGE override wins over Flutter prefs
        flutter.edit().putString("flutter.APP_LANGUAGE_CODE", "vi_VN").apply();
        AzotaSettings.DISPLAY_LANGUAGE.set(prefs, "en");
        assertEquals("en", AzotaSettings.resolveEffectiveLanguage());

        // 2) "auto" reads flutter.APP_LANGUAGE_CODE first
        AzotaSettings.DISPLAY_LANGUAGE.set(prefs, "auto");
        assertEquals("vi", AzotaSettings.resolveEffectiveLanguage());
        flutter.edit().putString("flutter.APP_LANGUAGE_CODE", "en_US").apply();
        assertEquals("en", AzotaSettings.resolveEffectiveLanguage());

        // 3) Blank APP_LANGUAGE_CODE falls back to flutter.LANG_CODE_AZT_STUDENT
        flutter.edit().putString("flutter.APP_LANGUAGE_CODE", "   ")
                .putString("flutter.LANG_CODE_AZT_STUDENT", "en").apply();
        assertEquals("en", AzotaSettings.resolveEffectiveLanguage());

        // 4) Falls back to flutter.LANG_CODE_AZT_STUDENT when APP_LANGUAGE_CODE is absent
        flutter.edit().remove("flutter.APP_LANGUAGE_CODE").putString("flutter.LANG_CODE_AZT_STUDENT", "vi").apply();
        assertEquals("vi", AzotaSettings.resolveEffectiveLanguage());

        // 4) Falls back to Locale.getDefault() when both Flutter keys are absent
        flutter.edit().clear().apply();
        Locale prev = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            assertEquals("en", AzotaSettings.resolveEffectiveLanguage());
            Locale.setDefault(new Locale("vi", "VN"));
            assertEquals("vi", AzotaSettings.resolveEffectiveLanguage());
        } finally {
            Locale.setDefault(prev);
        }
    }

    @Test
    void clearExamLogsNowRemovesOnlyExamKeysAndReportsExactCount() {
        InMemorySharedPreferences flutter = new InMemorySharedPreferences();
        flutter.edit()
                .putString("flutter.exam_active", "1")
                .putString("flutter.exam_detail", "{}")
                .putString("flutter.pending_test_logs", "[]")
                .putString("flutter.dead_test_logs", "[]")
                .putString("flutter.APP_CURRENT_USER", "keep")
                .putString("flutter.APP_LANGUAGE_CODE", "vi")
                .apply();
        AzotaSettings.setPrefsForTest(new InMemorySharedPreferences(), flutter);
        assertEquals(4, AzotaSettings.clearExamLogsNow(null));
        assertFalse(flutter.contains("flutter.exam_active"));
        assertFalse(flutter.contains("flutter.pending_test_logs"));
        assertFalse(flutter.contains("flutter.dead_test_logs"));
        assertTrue(flutter.contains("flutter.APP_CURRENT_USER"));
        assertTrue(flutter.contains("flutter.APP_LANGUAGE_CODE"));
    }

    @Test
    void clearExamLogsOnStartupRespectsMasterAndChildTogglesAndPreservesUserKeys() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        InMemorySharedPreferences flutter = new InMemorySharedPreferences();
        flutter.edit()
                .putString("flutter.exam_active", "1")
                .putString("flutter.exam_alive_at", "123")
                .putString("flutter.exam_detail", "{}")
                .putString("flutter.exam_start_1", "100")
                .putString("flutter.exam_session_1", "s1")
                .putString("flutter.exam_log_seq_1", "2")
                .putString("flutter.pending_test_logs", "[]")
                .putString("flutter.dead_test_logs", "[]")
                .putString("flutter.APP_CURRENT_USER", "keep")
                .putString("flutter.APP_LANGUAGE_CODE", "vi")
                .putString("flutter.DOMAIN_CONFIG_AZT_STUDENT", "student2.azota.vn")
                .apply();
        AzotaSettings.setPrefsForTest(prefs, flutter);

        // Master OFF keeps all exam keys
        AzotaSettings.APP_LEAVE_MASTER.set(prefs, false);
        AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.set(prefs, true);
        AzotaSettings.clearExamLogsOnStartup();
        assertTrue(flutter.contains("flutter.exam_active"));
        assertTrue(flutter.contains("flutter.pending_test_logs"));
        assertTrue(flutter.contains("flutter.dead_test_logs"));

        // Child OFF keeps all exam keys
        AzotaSettings.APP_LEAVE_MASTER.set(prefs, true);
        AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.set(prefs, false);
        AzotaSettings.clearExamLogsOnStartup();
        assertTrue(flutter.contains("flutter.exam_active"));
        assertTrue(flutter.contains("flutter.pending_test_logs"));
        assertTrue(flutter.contains("flutter.dead_test_logs"));

        // Both ON removes only exam keys and preserves user settings
        AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.set(prefs, true);
        AzotaSettings.clearExamLogsOnStartup();
        assertFalse(flutter.contains("flutter.exam_active"));
        assertFalse(flutter.contains("flutter.exam_alive_at"));
        assertFalse(flutter.contains("flutter.exam_detail"));
        assertFalse(flutter.contains("flutter.exam_start_1"));
        assertFalse(flutter.contains("flutter.exam_session_1"));
        assertFalse(flutter.contains("flutter.exam_log_seq_1"));
        assertFalse(flutter.contains("flutter.pending_test_logs"));
        assertFalse(flutter.contains("flutter.dead_test_logs"));
        assertTrue(flutter.contains("flutter.APP_CURRENT_USER"));
        assertTrue(flutter.contains("flutter.APP_LANGUAGE_CODE"));
        assertTrue(flutter.contains("flutter.DOMAIN_CONFIG_AZT_STUDENT"));
    }

    @Test
    void activeBadgeCountsEnabledAppliedRuntimePatches() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        AzotaSettings.setPrefsForTest(prefs, new InMemorySharedPreferences());
        AzotaSettings.markAppLeaveWatcherPatchApplied();
        AzotaSettings.markAllowScreenshotsPatchApplied();
        assertEquals(2, AzotaSettings.getAppliedRuntimePatchCount());
        assertEquals(2, AzotaSettings.getEnabledRuntimePatchCount());
        assertEquals("2/2", AzotaSettings.getActiveBadgeText());

        // Disabling all sub-toggles of one patch counts it as disabled even with master ON
        AzotaSettings.BYPASS_FLAG_SECURE.set(prefs, false);
        AzotaSettings.SUPPRESS_CAPTURE_CALLBACKS.set(prefs, false);
        assertEquals(1, AzotaSettings.getEnabledRuntimePatchCount());
        assertEquals("1/2", AzotaSettings.getActiveBadgeText());

        // Disabling all 4 app-leave sub-toggles with master ON yields 0 enabled patches
        AzotaSettings.KEEP_APP_RESUMED.set(prefs, false);
        AzotaSettings.KEEP_WEBVIEW_VISIBLE.set(prefs, false);
        AzotaSettings.WEB_ANTI_WATCHER_JS.set(prefs, false);
        AzotaSettings.CLEAR_EXAM_LOGS_STARTUP.set(prefs, false);
        assertEquals(0, AzotaSettings.getEnabledRuntimePatchCount());
        assertEquals("0/2", AzotaSettings.getActiveBadgeText());
    }

    private static final class DirectPrefsContext extends ContextWrapper {
        private final SharedPreferences prefs;

        DirectPrefsContext(SharedPreferences prefs) {
            super(null);
            this.prefs = prefs;
        }

        @Override
        public Context getApplicationContext() {
            return null;
        }

        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            return "azota_patches_prefs".equals(name) ? prefs : null;
        }
    }
}
