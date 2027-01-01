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
package me.toidicakhia.extension.httpmock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class HttpMockExtraSettingsTest {

    private static void bindPreferences(InMemorySharedPreferences preferences) throws Exception {
        ReflectField field = Reflect.declaredField(HttpMockExtraPreferences.class, "cachedPreferences");
        field.set(null, preferences);
    }

    @AfterEach
    void resetStaticState() throws Exception {
        bindPreferences(null);
        HttpMockExtraSettings.sync();
    }

    @Test
    void defaultsEnableAllFourSwitches() {
        HttpMockExtraSettings.sync();
        assertTrue(HttpMockExtraSettings.FLAG_BLOCK_ADS);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_FEATURES);
        assertTrue(HttpMockExtraSettings.FLAG_AI_PROFESSIONAL);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_THEMES);
    }

    @Test
    void reloadCopiesSavedPreferencesIntoVolatileFlags() throws Exception {
        InMemorySharedPreferences preferences = new InMemorySharedPreferences();
        bindPreferences(preferences);
        HttpMockExtraSettings.BLOCK_ADS.set(preferences, false);
        HttpMockExtraSettings.AI_PROFESSIONAL.set(preferences, false);
        HttpMockExtraSettings.reload(null);

        assertFalse(HttpMockExtraSettings.FLAG_BLOCK_ADS);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_FEATURES);
        assertFalse(HttpMockExtraSettings.FLAG_AI_PROFESSIONAL);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_THEMES);

        HttpMockExtraSettings.UNLOCK_FEATURES.set(preferences, false);
        HttpMockExtraSettings.UNLOCK_THEMES.set(preferences, false);
        HttpMockExtraSettings.reload(null);
        assertFalse(HttpMockExtraSettings.FLAG_UNLOCK_FEATURES);
        assertFalse(HttpMockExtraSettings.FLAG_UNLOCK_THEMES);
    }

    @Test
    void resetRestoresDefaultFlags() throws Exception {
        InMemorySharedPreferences preferences = new InMemorySharedPreferences();
        preferences.edit()
                .putBoolean(HttpMockExtraSettings.BLOCK_ADS.key(), false)
                .putBoolean(HttpMockExtraSettings.UNLOCK_THEMES.key(), false)
                .apply();
        bindPreferences(preferences);
        HttpMockExtraSettings.reload(null);
        assertFalse(HttpMockExtraSettings.FLAG_BLOCK_ADS);
        assertFalse(HttpMockExtraSettings.FLAG_UNLOCK_THEMES);

        HttpMockExtraSettings.reset(null);
        assertTrue(HttpMockExtraSettings.FLAG_BLOCK_ADS);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_FEATURES);
        assertTrue(HttpMockExtraSettings.FLAG_AI_PROFESSIONAL);
        assertTrue(HttpMockExtraSettings.FLAG_UNLOCK_THEMES);
    }
}
