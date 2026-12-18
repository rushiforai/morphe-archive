package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketRuntimeUnlockAllTest {

    @Test
    void flipsSwitchedOffFeatureGates() {
        assertTrue(LocketRuntime.shouldUnlock("android_catch_up_enabled", "false"));
        assertTrue(LocketRuntime.shouldUnlock("android_rollcall_enabled", "0"));
        assertTrue(LocketRuntime.shouldUnlock("android_some_future_feature_enabled", "false"));
        assertTrue(LocketRuntime.shouldUnlock("android_feature_unlock_v2", "false"));
        assertTrue(LocketRuntime.shouldUnlock("android_gold_subscription_override", "false"));
    }

    @Test
    void leavesEnabledAndNonBooleanValuesAlone() {
        assertFalse(LocketRuntime.shouldUnlock("android_catch_up_enabled", "true"));
        assertFalse(LocketRuntime.shouldUnlock("android_upsell_features", "{}"));
        assertFalse(LocketRuntime.shouldUnlock("groups_user_limit", "0"));
        assertFalse(LocketRuntime.shouldUnlock("android_history_share_config", "false"));
    }

    @Test
    void skipsAdsTelemetryDebugAndInvertedKeys() {
        assertFalse(LocketRuntime.shouldUnlock("android_history_ads_enabled", "false"));
        assertFalse(LocketRuntime.shouldUnlock("android_history_ads_reporting_enabled", "false"));
        assertFalse(LocketRuntime.shouldUnlock("android_telemetry_enabled", "false"));
        assertFalse(LocketRuntime.shouldUnlock("android_history_ads_debug_mode_enabled", "false"));
        assertFalse(LocketRuntime.shouldUnlock("android_recaptcha_disabled_actions_enabled", "false"));
        assertFalse(LocketRuntime.shouldUnlock("android_subscribe_gold_button_enabled", "false"));
    }
}
