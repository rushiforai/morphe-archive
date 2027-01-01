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
package me.toidicakhia.extension.wifikey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WiFiKeyExtraSettingsTest {

    private InMemorySharedPreferences prefs;

    private static void bindPreferences(InMemorySharedPreferences preferences) throws Exception {
        ReflectField field = Reflect.declaredField(WiFiKeyExtraPreferences.class, "cachedPreferences");
        field.set(null, preferences);
    }

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        bindPreferences(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        bindPreferences(null);
    }

    @Test
    void defaultsEnableEverySwitch() {
        assertTrue(WiFiKeyExtraSettings.REMOVE_ADS.get());
        assertTrue(WiFiKeyExtraSettings.DISABLE_ANALYTICS.get());
        assertTrue(WiFiKeyExtraSettings.DISABLE_PUSH_NOTIFICATIONS.get());
        assertTrue(WiFiKeyExtraSettings.DISABLE_UPDATE_CHECK.get());
        assertTrue(WiFiKeyExtraSettings.HIDE_ROOT_STATUS.get());
        assertTrue(WiFiKeyExtraSettings.SPOOF_DEVICE_IDENTIFIERS.get());
        assertTrue(WiFiKeyExtraSettings.BLOCK_APP_LIST_UPLOAD.get());
        assertTrue(WiFiKeyExtraSettings.BLOCK_KEY_SHARE.get());
        assertTrue(WiFiKeyExtraSettings.SKIP_REVIEW_PROMPTS.get());
        assertTrue(WiFiKeyExtraSettings.SKIP_REGION_CHECK.get());
        assertTrue(WiFiKeyExtraSettings.SKIP_HOT_SPLASH.get());
        assertTrue(WiFiKeyExtraSettings.SPOOF_PURCHASE.get());
        assertTrue(WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE.get());
        assertTrue(WiFiKeyExtraSettings.SAVE_PASSWORD_TO_SYSTEM.get());
    }

    @Test
    void runtimeHelpersFollowSavedSwitches() {
        WiFiKeyExtraSettings.REMOVE_ADS.set(prefs, false);
        WiFiKeyExtraSettings.DISABLE_ANALYTICS.set(prefs, false);
        WiFiKeyExtraSettings.DISABLE_PUSH_NOTIFICATIONS.set(prefs, false);
        WiFiKeyExtraSettings.DISABLE_UPDATE_CHECK.set(prefs, false);
        WiFiKeyExtraSettings.HIDE_ROOT_STATUS.set(prefs, false);
        WiFiKeyExtraSettings.SPOOF_DEVICE_IDENTIFIERS.set(prefs, false);
        WiFiKeyExtraSettings.BLOCK_APP_LIST_UPLOAD.set(prefs, false);
        WiFiKeyExtraSettings.BLOCK_KEY_SHARE.set(prefs, false);
        WiFiKeyExtraSettings.SKIP_REVIEW_PROMPTS.set(prefs, false);
        WiFiKeyExtraSettings.SKIP_REGION_CHECK.set(prefs, false);
        WiFiKeyExtraSettings.SKIP_HOT_SPLASH.set(prefs, false);
        WiFiKeyExtraSettings.SPOOF_PURCHASE.set(prefs, false);
        WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE.set(prefs, false);
        WiFiKeyExtraSettings.SAVE_PASSWORD_TO_SYSTEM.set(prefs, false);

        assertFalse(WiFiKeyExtraRuntime.removeAds());
        assertFalse(WiFiKeyExtraRuntime.disableAnalytics());
        assertFalse(WiFiKeyExtraRuntime.disablePushNotifications());
        assertFalse(WiFiKeyExtraRuntime.disableUpdateCheck());
        assertFalse(WiFiKeyExtraRuntime.hideRootStatus());
        assertFalse(WiFiKeyExtraRuntime.spoofDeviceIdentifiers());
        assertFalse(WiFiKeyExtraRuntime.blockAppListUpload());
        assertFalse(WiFiKeyExtraRuntime.blockKeyShare());
        assertFalse(WiFiKeyExtraRuntime.skipReviewPrompts());
        assertFalse(WiFiKeyExtraRuntime.skipRegionCheck());
        assertFalse(WiFiKeyExtraRuntime.skipHotSplash());
        assertFalse(WiFiKeyExtraRuntime.spoofPurchase());
        assertFalse(WiFiKeyExtraRuntime.followSystemDarkMode());
        assertFalse(WiFiKeyExtraRuntime.savePasswordToSystem());
        // Stock forced-light mode is restored while the dark-mode switch is off.
        assertEquals(1, WiFiKeyDarkMode.defaultNightMode(null));
    }

    @Test
    void runtimeHelpersWithoutBoundPreferencesFallBackToDefaults() throws Exception {
        bindPreferences(null);
        assertTrue(WiFiKeyExtraRuntime.removeAds());
        assertTrue(WiFiKeyExtraRuntime.disableAnalytics());
        assertTrue(WiFiKeyExtraRuntime.followSystemDarkMode());
        assertEquals(-1, WiFiKeyDarkMode.defaultNightMode(null));
    }

    @Test
    void resetRestoresDefaults() {
        WiFiKeyExtraSettings.REMOVE_ADS.set(prefs, false);
        WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE.set(prefs, false);
        WiFiKeyExtraSettings.SPOOF_PURCHASE.set(prefs, false);

        WiFiKeyExtraSettings.reset(null);

        assertTrue(WiFiKeyExtraSettings.REMOVE_ADS.get());
        assertTrue(WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE.get());
        assertTrue(WiFiKeyExtraSettings.SPOOF_PURCHASE.get());
    }
}
