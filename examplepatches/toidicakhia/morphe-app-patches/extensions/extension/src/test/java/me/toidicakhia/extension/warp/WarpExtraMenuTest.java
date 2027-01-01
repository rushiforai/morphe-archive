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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import me.toidicakhia.extension.shared.settings.BoolSetting;
import org.junit.jupiter.api.Test;

class WarpExtraMenuTest {

    private static final List<BoolSetting> ALL_SETTINGS = Arrays.asList(
            WarpExtraSettings.DISABLE_UPDATE_NAG,
            WarpExtraSettings.DISABLE_SSL_PINNING,
            WarpExtraSettings.SPOOF_WARP_PLUS,
            WarpExtraSettings.HIDE_UPSELL,
            WarpExtraSettings.UNLOCK_CONNECTION_MODES,
            WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE,
            WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS);

    @Test
    void sectionsFollowTheAppSettingsOrder() {
        List<String> titles = new ArrayList<>();
        for (WarpExtraMenu.Section section : WarpExtraMenu.sections()) {
            titles.add(section.title);
        }
        assertEquals(Arrays.asList(
                "Connection",
                "Account & WARP+",
                "Managed devices",
                "Privacy & security",
                "Updates"), titles);
    }

    @Test
    void everyRuntimeSwitchIsListedOnceUnderItsSection() {
        List<BoolSetting> listed = new ArrayList<>();
        for (WarpExtraMenu.Section section : WarpExtraMenu.sections()) {
            for (WarpExtraMenu.Row row : section.rows) {
                if (row.kind == WarpExtraMenu.Kind.TOGGLE) {
                    listed.add(row.setting);
                }
            }
        }
        assertEquals(ALL_SETTINGS.size(), listed.size());
        Set<BoolSetting> unique = new HashSet<>(listed);
        assertEquals(ALL_SETTINGS.size(), unique.size());
        for (BoolSetting setting : ALL_SETTINGS) {
            assertTrue(unique.contains(setting), "Missing switch on the Extra screen: " + setting.key());
        }
    }

    @Test
    void connectionSectionKeepsShortcutRowsAndResetRowIsSeparate() {
        List<WarpExtraMenu.Section> sections = WarpExtraMenu.sections();
        WarpExtraMenu.Section connection = sections.get(0);
        assertEquals(2, connection.rows.size());
        assertEquals(WarpExtraMenu.Kind.CUSTOM_SNI, connection.rows.get(0).kind);
        assertEquals(WarpExtraMenu.Kind.TURN_OFF_ACTION, connection.rows.get(1).kind);

        WarpExtraMenu.Row reset = WarpExtraMenu.resetRow();
        assertSame(WarpExtraMenu.Kind.RESET, reset.kind);
        assertEquals("Reset to defaults", reset.title);
    }
}
