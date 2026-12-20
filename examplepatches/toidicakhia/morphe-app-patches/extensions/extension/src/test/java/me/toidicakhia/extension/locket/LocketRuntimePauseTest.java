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
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.settings.LocketPreferences;

class LocketRuntimePauseTest {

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
            LocketRuntime.addStreakConfigConstant(values);
            LocketRuntime.addGoldConfigConstants(values);
            LocketRuntime.addCameraConfigConstant(values);
            LocketRuntime.addBackCameraConfigConstant(values);
            LocketRuntime.addCameraRotationConfigConstant(values);
            LocketRuntime.addHistoryAdsConfigConstant(values);
            LocketRuntime.addRecordVideoConfigConstant(values);
            LocketRuntime.addUnsendMessageConfigConstant(values);
            LocketRuntime.addGhostChatConfigConstant(values);
            LocketRuntime.addGhostLocketsConfigConstant(values);
            LocketRuntime.addQrScannerConfigConstant(values);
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
    void presetCaptionsSectionIsNotDuplicatedWhenCalledTwice() {
        LocketSettings.markPresetCaptionsPatchApplied();
        LocketSettings.setPausedForTest(false);
        try {
            Map<String, String> values = new HashMap<>();
            values.put("overlay_items", "[]");
            LocketRuntime.addOverlayItemsConfigConstant(values);
            LocketRuntime.addOverlayItemsConfigConstant(values);
            String json = values.get("overlay_items");
            assertEquals(1, json.split("✨ Ideas", -1).length - 1);
            assertTrue(json.contains("\"overlay_id\":\"caption:fit_check\""));
        } finally {
            LocketSettings.setPausedForTest(null);
        }
    }

    @Test
    void keepHolidayCaptionsStripsDateFieldsAndPreservesOtherFields() {
        LocketSettings.markKeepHolidayCaptionsPatchApplied();
        LocketSettings.markPresetCaptionsPatchApplied();
        LocketSettings.setPausedForTest(false);
        try {
            Map<String, String> values = new HashMap<>();
            values.put(
                    "overlay_items",
                    "[{\"section\":\"Holiday\",\"items\":[{\"overlay_id\":\"holiday_1\","
                            + "\"startDate\":\"2026-01-01\",\"endAt\":12345,\"active\":true}]}]");
            LocketRuntime.addOverlayItemsConfigConstant(values);
            String json = values.get("overlay_items");
            assertFalse(json.contains("startDate"));
            assertFalse(json.contains("endAt"));
            assertTrue(json.contains("\"overlay_id\":\"holiday_1\""));
            assertTrue(json.contains("\"active\":true"));
            assertEquals(1, json.split("✨ Ideas", -1).length - 1);
        } finally {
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
        Field field = LocketPreferences.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
