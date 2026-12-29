package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketIndependentFeatureGatesTest {
    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        preferences(prefs);
    }

    @AfterEach
    void reset() throws Exception {
        for (FeatureBoolSetting setting : LocketSettings.NATIVE_ENTITLEMENT_SETTINGS) {
            LocketSettings.unmarkApplied(setting.featureId());
        }
        LocketSettings.unmarkApplied("unlockAllGated");
        LocketSettings.unmarkApplied("gold");
        LocketSettings.unmarkApplied("unlockRollcall");
        LocketSettings.unmarkApplied("unlockSocial");
        LocketSettings.unmarkApplied("musicCaption");
        LocketSettings.unmarkApplied("restorePurchases");
        LocketSettings.unmarkApplied("showGoldSubscribeButton");
        LocketSettings.unmarkApplied("hideGoldButton");
        LocketSettings.unmarkApplied("homeTripTopRefresh");
        preferences(null);
    }

    @Test
    void optionalPatchesLeaveStockDataUntouched() {
        Map<String, String> values = new HashMap<>();
        values.put("feature_gates", "{\"video\":false,\"future\":42}");
        values.put("android_feature_gates_override", "false");
        LocketRuntime.addIndependentFeatureGateConstants(values);
        assertEquals("{\"video\":false,\"future\":42}", values.get("feature_gates"));
        assertEquals("false", values.get("android_feature_gates_override"));
    }

    @Test
    void removedIndependentGatePassLeavesStockConfigUntouched() {
        LocketSettings.markApplied("unlockAllGated");
        LocketSettings.markAppIconPickerPatchApplied();
        LocketSettings.markVideoEntitlementPatchApplied();
        prefs.edit().putBoolean("locket_extra_unlock_all_gated", true)
                .putBoolean("locket_extra_app_icon_picker", false).apply();
        Map<String, String> values = new HashMap<>();
        values.put("app_icon_picker", "false");
        values.put("video", "false");
        values.put("android_other_enabled", "false");
        values.put("feature_gates", "{\"camera_theme\":false,\"future\":42}");
        LocketRuntime.addConfigConstants(values);
        assertEquals("false", values.get("app_icon_picker"));
        // bt6 (the native FeatureGates registry in Locket 2.6.2) reads these
        // entitlements from the nested feature_gates object, not from opaque
        // top-level scalars with similar names. Preserve an existing scalar
        // untouched rather than modifying an unrelated future config field.
        assertEquals("false", values.get("video"));
        assertEquals("true", values.get("android_other_enabled"));
        assertTrue(values.get("feature_gates").contains("\"future\":42"));
        assertEquals("{\"camera_theme\":false,\"future\":42}", values.get("feature_gates"));
        // The broad stock whole-registry shortcut remains untouched.
        assertFalse(LocketRuntime.shouldUnlock("app_icon_picker", "false"));
    }

    @Test
    void broadGoldEnablesUnselectedGatesButNotIndividualOff() {
        LocketSettings.markGoldPatchApplied();
        LocketSettings.markAppIconPickerPatchApplied();
        prefs.edit().putBoolean("locket_extra_unlock_gold", true)
                .putBoolean("locket_extra_app_icon_picker", false).apply();
        Map<String, String> values = new HashMap<>();
        values.put("feature_gates", "{\"future\":42}");
        LocketRuntime.addGoldConfigConstants(values);
        LocketRuntime.addIndependentFeatureGateConstants(values);
        assertEquals("false", values.get("android_feature_gates_override"));
        for (String key : new String[] {"camera_roll", "camera_theme", "custom_widget_frames",
                "locket_views", "long_captions", "longer_video", "video", "profile_badge",
                "unlimited_friends"}) {
            assertTrue(values.get("feature_gates").contains("\"" + key + "\":true"), key);
        }
        assertTrue(values.get("feature_gates").contains("\"app_icon_picker\":false"), values.toString());
        assertTrue(values.get("feature_gates").contains("\"future\":42"));
    }

    @Test
    void malformedGateJsonIsPreserved() {
        LocketSettings.markAppIconPickerPatchApplied();
        Map<String, String> values = new HashMap<>();
        values.put("feature_gates", "not json");
        LocketRuntime.addIndependentFeatureGateConstants(values);
        assertEquals("not json", values.get("feature_gates"));
    }

    @Test
    void musicRollcallAndActionsHaveIndependentConfig() {
        LocketSettings.markApplied("unlockSocial");
        LocketSettings.markApplied("unlockRollcall");
        LocketSettings.markApplied("musicCaption");
        LocketSettings.markRestorePurchasesPatchApplied();
        LocketSettings.markHomeTripTopRefreshPatchApplied();
        LocketSettings.markShowGoldSubscribeButtonPatchApplied();
        prefs.edit().putBoolean("locket_extra_unlock_social", true)
                .putBoolean("locket_extra_unlock_rollcall", false)
                .putBoolean("locket_extra_music_caption", false)
                .putBoolean("locket_extra_restore_purchases", true)
                .putBoolean("locket_extra_home_trip_top_refresh", false)
                .putBoolean("locket_extra_show_gold_subscribe_button", true).apply();
        Map<String, String> values = new HashMap<>();
        LocketRuntime.addConfigConstants(values);
        assertEquals("enabled", values.get("groups_feature_mode"),
                "socialApplied=" + LocketSettings.UNLOCK_SOCIAL.isApplied());
        assertEquals("false", values.get("android_rollcall_enabled"));
        assertEquals("false", values.get("android_music_caption_send_enabled"));
        assertEquals("true", values.get("android_restore_purchases_enabled"));
        assertEquals("false", values.get("android_home_trip_top_refresh"));
        assertEquals("true", values.get("android_subscribe_gold_button_enabled"));
        LocketSettings.unmarkApplied("unlockRollcall");
        values.clear();
        LocketRuntime.addConfigConstants(values);
        assertFalse(values.containsKey("android_rollcall_enabled"));
        LocketSettings.markHideGoldButtonPatchApplied();
        prefs.edit().putBoolean("locket_extra_hide_gold_subscribe_button", true).apply();
        LocketRuntime.addShowGoldSubscribeButtonConfigConstant(values);
        assertFalse(values.containsKey("android_subscribe_gold_button_enabled"));
    }

    private static void preferences(InMemorySharedPreferences value) throws Exception {
        Field cached = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cached.setAccessible(true);
        cached.set(null, value);
        Field context = LocketPreferences.class.getDeclaredField("appContext");
        context.setAccessible(true);
        context.set(null, null);
    }
}
