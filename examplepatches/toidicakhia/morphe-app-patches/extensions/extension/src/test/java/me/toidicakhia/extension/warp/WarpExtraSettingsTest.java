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
package me.toidicakhia.extension.warp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WarpExtraSettingsTest {

    private InMemorySharedPreferences prefs;

    private static void bindPreferences(InMemorySharedPreferences preferences) throws Exception {
        ReflectField field = Reflect.declaredField(WarpExtraPreferences.class, "cachedPreferences");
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
        assertTrue(WarpExtraSettings.DISABLE_UPDATE_NAG.get());
        assertTrue(WarpExtraSettings.DISABLE_SSL_PINNING.get());
        assertTrue(WarpExtraSettings.SPOOF_WARP_PLUS.get());
        assertTrue(WarpExtraSettings.HIDE_UPSELL.get());
        assertTrue(WarpExtraSettings.UNLOCK_CONNECTION_MODES.get());
        assertTrue(WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE.get());
        assertTrue(WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.get());
    }

    @Test
    void runtimeHelpersFollowSavedSwitches() {
        WarpExtraSettings.DISABLE_UPDATE_NAG.set(prefs, false);
        WarpExtraSettings.DISABLE_SSL_PINNING.set(prefs, false);
        WarpExtraSettings.HIDE_UPSELL.set(prefs, false);
        WarpExtraSettings.UNLOCK_CONNECTION_MODES.set(prefs, false);
        WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE.set(prefs, false);
        WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.set(prefs, false);

        assertFalse(WarpExtraRuntime.disableUpdateNag());
        assertFalse(WarpExtraRuntime.disableSslPinning());
        assertFalse(WarpExtraRuntime.hideUpsell());
        assertEquals(Boolean.TRUE, WarpExtraRuntime.unlockSwitchLocked(Boolean.TRUE));
        assertEquals(Boolean.FALSE, WarpExtraRuntime.unlockAllowModeSwitch(Boolean.FALSE));
        assertEquals(Boolean.FALSE, WarpExtraRuntime.unlockManagedMode(Boolean.FALSE));
        assertEquals(Boolean.TRUE, WarpExtraRuntime.unlockAllowedToLeave(Boolean.TRUE));
        assertFalse(WarpExtraRuntime.manageDevicesPermission(false));
        assertTrue(WarpExtraRuntime.manageDevicesPermission(true));
        assertFalse(WarpExtraRuntime.managedDevicePostureBypass());
        assertTrue(WarpExtraRuntime.managedDeviceAlwaysOn(true));
        assertTrue(WarpExtraRuntime.managedDeviceSwitchLocked(true));

        WarpExtraSettings.DISABLE_UPDATE_NAG.set(prefs, true);
        WarpExtraSettings.DISABLE_SSL_PINNING.set(prefs, true);
        WarpExtraSettings.HIDE_UPSELL.set(prefs, true);
        WarpExtraSettings.UNLOCK_CONNECTION_MODES.set(prefs, true);
        WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE.set(prefs, true);
        WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.set(prefs, true);

        assertTrue(WarpExtraRuntime.disableUpdateNag());
        assertTrue(WarpExtraRuntime.disableSslPinning());
        assertTrue(WarpExtraRuntime.hideUpsell());
        assertEquals(Boolean.FALSE, WarpExtraRuntime.unlockSwitchLocked(Boolean.TRUE));
        assertEquals(Boolean.TRUE, WarpExtraRuntime.unlockAllowModeSwitch(Boolean.FALSE));
        assertEquals(Boolean.FALSE, WarpExtraRuntime.unlockManagedMode(Boolean.TRUE));
        assertEquals(Boolean.TRUE, WarpExtraRuntime.unlockAllowedToLeave(Boolean.FALSE));
        assertTrue(WarpExtraRuntime.manageDevicesPermission(false));
        assertTrue(WarpExtraRuntime.managedDevicePostureBypass());
        assertFalse(WarpExtraRuntime.managedDeviceAlwaysOn(true));
        assertFalse(WarpExtraRuntime.managedDeviceSwitchLocked(true));
    }

    @Test
    void runtimeHelpersWithoutBoundPreferencesFallBackToDefaults() throws Exception {
        bindPreferences(null);
        assertTrue(WarpExtraRuntime.disableUpdateNag());
        assertTrue(WarpExtraRuntime.hideUpsell());
        assertEquals(Boolean.FALSE, WarpExtraRuntime.unlockSwitchLocked(Boolean.TRUE));
        assertTrue(WarpExtraRuntime.managedDevicePostureBypass());
    }

    @Test
    void resetRestoresDefaults() {
        WarpExtraSettings.DISABLE_UPDATE_NAG.set(prefs, false);
        WarpExtraSettings.SPOOF_WARP_PLUS.set(prefs, false);
        WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.set(prefs, false);

        WarpExtraSettings.reset(null);

        assertTrue(WarpExtraSettings.DISABLE_UPDATE_NAG.get());
        assertTrue(WarpExtraSettings.SPOOF_WARP_PLUS.get());
        assertTrue(WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.get());
    }
}
