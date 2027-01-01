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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketGoldBadgeSettingsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", prefs);
        LocketSettings.unmarkApplied("goldBadge");
        LocketSettings.setPausedForTest(null);
    }

    @AfterEach
    void tearDown() throws Exception {
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", null);
        LocketSettings.unmarkApplied("goldBadge");
        LocketSettings.setPausedForTest(null);
    }

    @Test
    void disabledPatchLeavesServerBadgeAndPendingUntouched() {
        assertNull(LocketSettings.goldBadgeServerValue(null, null));
        assertEquals(Boolean.TRUE, LocketSettings.goldBadgeServerValue(Boolean.TRUE, Boolean.FALSE));
        assertFalse(LocketSettings.goldBadgeVisible(false));
        assertTrue(LocketSettings.goldBadgeVisible(true));
        assertFalse(prefs.contains("locket_extra_gold_badge"));
    }

    @Test
    void enabledPatchDefaultsVisibleAndPersistsPendingToggle() {
        LocketSettings.markGoldBadgePatchApplied();

        assertEquals(Boolean.TRUE, LocketSettings.goldBadgeServerValue(null, null));
        assertTrue(LocketSettings.goldBadgeVisible(false));

        assertEquals(Boolean.FALSE, LocketSettings.goldBadgeServerValue(Boolean.TRUE, Boolean.FALSE));
        assertFalse(prefs.getBoolean("locket_extra_gold_badge", true));
        assertEquals(Boolean.FALSE, LocketSettings.goldBadgeServerValue(null, null));
        assertFalse(LocketSettings.goldBadgeVisible(false));

        assertEquals(Boolean.TRUE, LocketSettings.goldBadgeServerValue(Boolean.FALSE, Boolean.TRUE));
        assertTrue(prefs.getBoolean("locket_extra_gold_badge", false));
        assertEquals(Boolean.TRUE, LocketSettings.goldBadgeServerValue(null, null));
        assertTrue(LocketSettings.goldBadgeVisible(false));
    }

    @Test
    void pausedPatchFallsBackToServerBadgeAndDoesNotPersistPending() {
        LocketSettings.markGoldBadgePatchApplied();
        LocketSettings.setPausedForTest(Boolean.TRUE);

        assertEquals(Boolean.FALSE, LocketSettings.goldBadgeServerValue(Boolean.FALSE, Boolean.TRUE));
        assertFalse(prefs.contains("locket_extra_gold_badge"));
        assertTrue(LocketSettings.goldBadgeVisible(true));
        assertFalse(LocketSettings.goldBadgeVisible(false));
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
