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
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import me.toidicakhia.extension.locket.captions.LocketCaptionPresets;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketRuntimePauseTest {

    private Set<String> appliedFeaturesBefore;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void snapshotAppliedFeatures() throws Exception {
        Set<String> applied = (Set<String>) appliedFeaturesField().get(null);
        appliedFeaturesBefore = new HashSet<>(applied);
    }

    @AfterEach
    @SuppressWarnings("unchecked")
    void restoreAppliedFeatures() throws Exception {
        // Several tests mark patches applied as a precondition; restore the
        // shared registry so later test classes (e.g. the viewfinder drawer
        // tests) do not see leaked features such as recordVideo or presetCaptions.
        Set<String> applied = (Set<String>) appliedFeaturesField().get(null);
        applied.clear();
        if (appliedFeaturesBefore != null) {
            applied.addAll(appliedFeaturesBefore);
        }
        LocketSettings.setPausedForTest(null);
        setPreferencesField("cachedPreferences", null);
        setPreferencesField("appContext", null);
    }

    private static ReflectField appliedFeaturesField() throws Exception {
        return Reflect.declaredField(LocketSettings.class, "APPLIED_FEATURES");
    }

    @Test
    void addConfigConstantsLeavesStockMapUntouchedWhenPaused() {
        LocketSettings.markGoldPatchApplied();
        LocketSettings.markUnlockSocialPatchApplied();
        LocketSettings.markHideClutterPatchApplied();
        LocketSettings.markStreakSilencerPatchApplied();
        LocketSettings.markFastCameraPatchApplied();
        LocketSettings.markBackCameraPatchApplied();
        LocketSettings.markCameraRotationPatchApplied();
        LocketSettings.markHistoryAdsPatchApplied();
        LocketSettings.markRecordVideoPatchApplied();
        LocketSettings.markUnsendMessagePatchApplied();
        LocketSettings.markGhostChatPatchApplied();
        LocketSettings.markGhostLocketsPatchApplied();
        LocketSettings.markQrScannerPatchApplied();
        LocketSettings.markEmailLoginPatchApplied();
        LocketSettings.markUploadDebugPatchApplied();
        LocketSettings.markPresetCaptionsPatchApplied();
        LocketSettings.setPausedForTest(true);
        try {
            Map<String, String> values = new HashMap<>();
            values.put("groups_feature_mode", "enabled");
            values.put("android_auth_config", "{\"email\":false}");
            values.put("android_history_ads_enabled", "false");
            values.put("streak_config", "{\"a\":true}");
            values.put("android_full_capture", "false");
            values.put("android_unsend_message_enabled", "false");
            values.put("overlay_items", "[]");
            LocketRuntime.addConfigConstants(values);

            assertEquals("enabled", values.get("groups_feature_mode"));
            assertEquals("{\"email\":false}", values.get("android_auth_config"));
            assertEquals("false", values.get("android_history_ads_enabled"));
            assertEquals("{\"a\":true}", values.get("streak_config"));
            assertEquals("false", values.get("android_full_capture"));
            assertEquals("false", values.get("android_unsend_message_enabled"));
            assertEquals("[]", values.get("overlay_items"));
            assertFalse(values.containsKey("android_gold_subscription_override"));
            assertFalse(values.containsKey("android_camera_video_recording"));
            assertFalse(values.containsKey("android_ghost_chat"));
            assertFalse(values.containsKey("android_mark_moment_as_viewed"));
            assertFalse(values.containsKey("android_qr_code_config"));
            assertFalse(values.containsKey("android_upload_debug"));
            assertFalse(values.containsKey("android_back_camera"));
            assertFalse(values.containsKey("android_orientation_rotation_enabled"));
            assertFalse(values.containsKey("android_history_friend_card_enabled"));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("cameraRotation");
        }
    }

    @Test
    void individualConfigConstantMethodsLeaveStockMapUntouchedWhenPaused() {
        LocketSettings.markGoldPatchApplied();
        LocketSettings.markUnlockSocialPatchApplied();
        LocketSettings.markHideClutterPatchApplied();
        LocketSettings.markStreakSilencerPatchApplied();
        LocketSettings.markFastCameraPatchApplied();
        LocketSettings.markBackCameraPatchApplied();
        LocketSettings.markCameraRotationPatchApplied();
        LocketSettings.markHistoryAdsPatchApplied();
        LocketSettings.markRecordVideoPatchApplied();
        LocketSettings.markUnsendMessagePatchApplied();
        LocketSettings.markGhostChatPatchApplied();
        LocketSettings.markGhostLocketsPatchApplied();
        LocketSettings.markQrScannerPatchApplied();
        LocketSettings.markEmailLoginPatchApplied();
        LocketSettings.markUploadDebugPatchApplied();
        LocketSettings.setPausedForTest(true);
        try {
            Map<String, String> values = new HashMap<>();
            values.put("groups_feature_mode", "enabled");
            values.put("android_auth_config", "{\"email\":false}");
            values.put("streak_config", "{\"a\":true}");

            LocketRuntime.addUnlockSocialConfigConstants(values);
            LocketRuntime.addHideClutterConfigConstants(values);
            LocketRuntime.addGoldConfigConstants(values);
            LocketRuntime.addCameraConfigConstant(values);
            LocketRuntime.addBackCameraConfigConstant(values);
            LocketRuntime.addCameraRotationConfigConstant(values);
            LocketRuntime.addHistoryAdsConfigConstant(values);
            LocketRuntime.addRecordVideoConfigConstant(values);
            LocketRuntime.addUnsendMessageConfigConstant(values);
            LocketRuntime.addGhostChatConfigConstant(values);
            LocketRuntime.addGhostLocketsConfigConstant(values);
            LocketRuntime.addEmailLoginConfigConstant(values);
            LocketRuntime.addUploadDebugConfigConstant(values);

            assertEquals(3, values.size());
            assertEquals("enabled", values.get("groups_feature_mode"));
            assertEquals("{\"email\":false}", values.get("android_auth_config"));
            assertEquals("{\"a\":true}", values.get("streak_config"));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("cameraRotation");
        }
    }

    @Test
    void cameraRotationConfigConstantEmitsTrueWhenEnabledFalseWhenDisabledAndOmitsWhenUnappliedOrPaused()
            throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.unmarkApplied("cameraRotation");
        LocketSettings.setPausedForTest(false);
        try {
            // Unapplied: key is omitted.
            Map<String, String> unapplied = new HashMap<>();
            LocketRuntime.addCameraRotationConfigConstant(unapplied);
            assertFalse(unapplied.containsKey("android_orientation_rotation_enabled"));

            // Applied + enabled (default true): emits "true".
            LocketSettings.markCameraRotationPatchApplied();
            Map<String, String> enabled = new HashMap<>();
            LocketRuntime.addCameraRotationConfigConstant(enabled);
            assertEquals("true", enabled.get("android_orientation_rotation_enabled"));

            // Applied + toggled OFF: explicitly emits "false" so stock default-true is overridden.
            prefs.edit().putBoolean(LocketSettings.CAMERA_ROTATION.key(), false).apply();
            Map<String, String> disabled = new HashMap<>();
            LocketRuntime.addCameraRotationConfigConstant(disabled);
            assertEquals("false", disabled.get("android_orientation_rotation_enabled"));

            // Applied + paused: key is omitted regardless of toggle state.
            LocketSettings.setPausedForTest(true);
            Map<String, String> pausedOff = new HashMap<>();
            LocketRuntime.addCameraRotationConfigConstant(pausedOff);
            assertFalse(pausedOff.containsKey("android_orientation_rotation_enabled"));

            prefs.edit().putBoolean(LocketSettings.CAMERA_ROTATION.key(), true).apply();
            Map<String, String> pausedOn = new HashMap<>();
            LocketRuntime.addCameraRotationConfigConstant(pausedOn);
            assertFalse(pausedOn.containsKey("android_orientation_rotation_enabled"));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("cameraRotation");
            setPreferencesField("cachedPreferences", null);
            setPreferencesField("appContext", null);
        }
    }

    @Test
    void qrConfigReadAppliesBothNativeGatesEvenWithoutAConfigSnapshot() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.unmarkApplied("qrScanner");
        LocketSettings.setPausedForTest(false);
        String stock = "{\"profile_enabled\":false,\"scanning_enabled\":true}";
        try {
            assertNull(LocketRuntime.resolveQrScannerConfig(null));
            assertEquals(stock, LocketRuntime.resolveQrScannerConfig(stock));

            LocketSettings.markQrScannerPatchApplied();
            assertQrGates(LocketRuntime.resolveQrScannerConfig(null), true);
            assertQrGates(LocketRuntime.resolveQrScannerConfig(stock), true);

            prefs.edit().putBoolean(LocketSettings.QR_SCANNER.key(), false).apply();
            assertQrGates(LocketRuntime.resolveQrScannerConfig(stock), false);

            LocketSettings.setPausedForTest(true);
            assertNull(LocketRuntime.resolveQrScannerConfig(null));
            assertEquals(stock, LocketRuntime.resolveQrScannerConfig(stock));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("qrScanner");
            setPreferencesField("cachedPreferences", null);
        }
    }

    @Test
    void qrToggleLeavesSourceSnapshotsAvailableWhenPaused() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.markQrScannerPatchApplied();
        LocketSettings.setPausedForTest(false);
        String key = "android_qr_code_config";
        String stock = "{\"profile_enabled\":false,\"scanning_enabled\":true}";
        try {
            Map<String, String> snapshot = new HashMap<>();
            snapshot.put(key, stock);
            LocketRuntime.addConfigConstants(snapshot);
            assertEquals(stock, snapshot.get(key));
            assertQrGates(LocketRuntime.resolveQrScannerConfig(snapshot.get(key)), true);

            LocketSettings.setPausedForTest(true);
            assertEquals(stock, LocketRuntime.resolveQrScannerConfig(snapshot.get(key)));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("qrScanner");
            setPreferencesField("cachedPreferences", null);
        }
    }

    @Test
    void qrConfigReadHonorsExplicitConfigEditorOverride() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.markQrScannerPatchApplied();
        LocketSettings.markConfigEditorPatchApplied();
        LocketSettings.setPausedForTest(false);
        String manual = "{\"profile_enabled\":true,\"scanning_enabled\":false}";
        try {
            prefs.edit().putString(LocketSettings.CONFIG_OVERRIDES.key(), "android_qr_code_config=" + manual).apply();
            assertEquals(manual, LocketRuntime.resolveQrScannerConfig(null));

            Map<String, String> snapshot = new HashMap<>();
            LocketRuntime.applyUserConfigOverrides(snapshot);
            assertEquals(manual, snapshot.get("android_qr_code_config"));

            prefs.edit().putBoolean(LocketSettings.CONFIG_OVERRIDES_ENABLED.key(), false).apply();
            assertQrGates(LocketRuntime.resolveQrScannerConfig(null), true);
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("configEditor");
            LocketSettings.unmarkApplied("qrScanner");
            setPreferencesField("cachedPreferences", null);
        }
    }

    private static void assertQrGates(String config, boolean enabled) throws JSONException {
        JSONObject gates = new JSONObject(config);
        assertEquals(enabled, gates.getBoolean("profile_enabled"));
        assertEquals(enabled, gates.getBoolean("scanning_enabled"));
    }

    @Test
    void emptyCatalogKeepsGeneralFirst() throws Throwable {
        withCaptionFeatures(() -> {
            LocketSettings.markPresetCaptionsPatchApplied();
            for (String original : new String[] {null, "", "  ", "[]"}) {
                Map<String, String> values = new HashMap<>();
                if (original != null) values.put("overlay_items", original);
                LocketRuntime.addOverlayItemsConfigConstant(values);
                LocketRuntime.addOverlayItemsConfigConstant(values);
                JSONArray catalog = new JSONArray(values.get("overlay_items"));
                assertStockGeneral(catalog.getJSONObject(0));
                assertEquals(2, catalog.length());
                JSONObject ideas = catalog.getJSONObject(1);
                assertEquals("✨ Ideas", ideas.getString("section"));
                assertEquals("caption:fit_check", ideas.getJSONArray("items").getJSONObject(0)
                        .getString("overlay_id"));
            }
        });
    }

    @Test
    void customOnlyKeepsGeneralFirst() throws Throwable {
        withCaptionFeatures(() -> {
            LocketSettings.markCustomCaptionsStudioPatchApplied();
            LocketSettings.CUSTOM_CAPTIONS_SPEC.set(LocketPreferences.get(), "👍|Check|#112233|#445566");
            Map<String, String> values = new HashMap<>();
            LocketRuntime.addOverlayItemsConfigConstant(values);
            JSONArray catalog = new JSONArray(values.get("overlay_items"));
            assertStockGeneral(catalog.getJSONObject(0));
            assertEquals(2, catalog.length());
            JSONObject custom = catalog.getJSONObject(1);
            assertEquals(LocketCaptionPresets.CUSTOM_SECTION_TITLE, custom.getString("section"));
            assertEquals("Check", custom.getJSONArray("items").getJSONObject(0).getJSONObject("caption")
                    .getString("text"));
        });
    }

    private static void assertStockGeneral(JSONObject general) throws JSONException {
        assertEquals("General", general.getString("section"));
        JSONArray items = general.getJSONArray("items");
        assertEquals(2, items.length());
        for (int i = 0; i < items.length(); i++) {
            String type = i == 0 ? "standard" : "time";
            JSONObject item = items.getJSONObject(i);
            assertEquals("caption:" + type, item.getString("overlay_id"));
            assertEquals("local", item.getString("source"));
            assertEquals(type, item.getJSONObject("caption").getString("type"));
        }
    }

    @Test
    void doesNotSynthesizeWithoutAnAddition() throws Throwable {
        withCaptionFeatures(() -> {
            Map<String, String> values = new HashMap<>();
            LocketSettings.markKeepHolidayCaptionsPatchApplied();
            LocketRuntime.addOverlayItemsConfigConstant(values);
            assertFalse(values.containsKey("overlay_items"));

            LocketSettings.markPresetCaptionsPatchApplied();
            values.put("overlay_items", "{");
            LocketRuntime.addOverlayItemsConfigConstant(values);
            assertEquals("{", values.get("overlay_items"));
        });
    }

    @Test
    void keepHolidayCaptionsStripsDateFieldsAndPreservesOtherFields() throws Throwable {
        withCaptionFeatures(() -> {
            LocketSettings.markKeepHolidayCaptionsPatchApplied();
            LocketSettings.markPresetCaptionsPatchApplied();
            Map<String, String> values = new HashMap<>();
            values.put("overlay_items", "[{\"section\":\"Holiday\",\"items\":[{\"overlay_id\":\"holiday_1\","
                    + "\"startDate\":\"2026-01-01\",\"endAt\":12345,\"active\":true}]}]");
            LocketRuntime.addOverlayItemsConfigConstant(values);
            LocketRuntime.addOverlayItemsConfigConstant(values);
            JSONArray catalog = new JSONArray(values.get("overlay_items"));
            JSONObject holiday = catalog.getJSONObject(0);
            assertEquals("Holiday", holiday.getString("section"));
            JSONObject item = holiday.getJSONArray("items").getJSONObject(0);
            assertEquals("holiday_1", item.getString("overlay_id"));
            assertTrue(item.getBoolean("active"));
            assertFalse(item.has("startDate"));
            assertFalse(item.has("endAt"));
            assertEquals("✨ Ideas", catalog.getJSONObject(1).getString("section"));
            assertEquals(2, catalog.length());
        });
    }

    private static void withCaptionFeatures(Executable test) throws Throwable {
        String[] ids = {"presetCaptions", "keepHolidayCaptions", "customCaptionsStudio"};
        Set<String> previous = new HashSet<>();
        for (String id : ids) {
            if (LocketSettings.isApplied(id)) previous.add(id);
            LocketSettings.unmarkApplied(id);
        }
        ReflectField preferences = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object oldPreferences = preferences.get(null);
        preferences.set(null, new InMemorySharedPreferences());
        LocketSettings.setPausedForTest(false);
        try {
            test.execute();
        } finally {
            for (String id : ids) LocketSettings.unmarkApplied(id);
            for (String id : previous) LocketSettings.markApplied(id);
            preferences.set(null, oldPreferences);
            LocketSettings.setPausedForTest(null);
        }
    }

    @Test
    void unsendAndPrivacyActiveHelpersRespectPause() {
        LocketSettings.markUnsendMessagePatchApplied();
        LocketSettings.markScreenshotPrivacyPatchApplied();
        LocketSettings.markHideFromRecentsPatchApplied();
        LocketSettings.setPausedForTest(true);
        try {
            assertFalse(!LocketSettings.isPaused() && LocketSettings.UNSEND_MESSAGE.get());
            assertFalse(LocketSettings.applyUnsendGate("unsend", false));
            assertTrue(LocketSettings.applyUnsendGate("unsend", true));
            assertFalse(LocketSettings.SCREENSHOT_PRIVACY.isActive());
            assertFalse(LocketSettings.HIDE_FROM_RECENTS.isActive());
        } finally {
            LocketSettings.setPausedForTest(null);
        }
    }

    @Test
    void initNullDoesNotThrowAndHistoryReactionConsumesOnce() {
        assertDoesNotThrow(() -> LocketSettings.init(null));
        LocketSettings.markHistoryReactionPatchApplied();
        LocketSettings.markHistoryReactionContext();
        assertTrue(LocketSettings.consumeHistoryReaction());
        assertFalse(LocketSettings.consumeHistoryReaction());
    }

    private static void setPreferencesField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
