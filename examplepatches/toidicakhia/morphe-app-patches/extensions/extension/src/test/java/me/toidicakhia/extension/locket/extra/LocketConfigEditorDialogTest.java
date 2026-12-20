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
package me.toidicakhia.extension.locket.extra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class LocketConfigEditorDialogTest {

    @Test
    void flipBooleanConfigValueTogglesRepeatedlyBetweenTrueAndFalse() {
        String first = LocketConfigEditorDialog.flipBooleanConfigValue("true");
        assertEquals("false", first);
        String second = LocketConfigEditorDialog.flipBooleanConfigValue(first);
        assertEquals("true", second);
        assertEquals("false", LocketConfigEditorDialog.flipBooleanConfigValue("  TRUE  "));
        assertEquals("true", LocketConfigEditorDialog.flipBooleanConfigValue("False"));
    }

    @Test
    void flipBooleanConfigValueTogglesRepeatedlyBetweenOneAndZero() {
        String first = LocketConfigEditorDialog.flipBooleanConfigValue("1");
        assertEquals("0", first);
        String second = LocketConfigEditorDialog.flipBooleanConfigValue(first);
        assertEquals("1", second);
    }

    @Test
    void flipBooleanConfigValueReturnsNullForNonBooleanValues() {
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue(null));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue(""));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue("42"));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue("{\"enabled\":true}"));
    }

    @Test
    void validateConfigKeyAcceptsValidKeysAndRejectsInvalidOnes() {
        assertNull(LocketConfigEditorDialog.validateConfigKey("android_feature.flag-1"));
        assertNotNull(LocketConfigEditorDialog.validateConfigKey(""));
        assertNotNull(LocketConfigEditorDialog.validateConfigKey("   "));
        assertNotNull(LocketConfigEditorDialog.validateConfigKey("bad key with spaces"));
        assertNotNull(LocketConfigEditorDialog.validateConfigKey("bad|key;name"));
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 129; i++) {
            tooLong.append('a');
        }
        assertNotNull(LocketConfigEditorDialog.validateConfigKey(tooLong.toString()));
    }

    @Test
    void filterConfigKeysMatchesCaseInsensitivelyAndSorts() {
        List<String> keys = Arrays.asList("zeta_flag", "alpha_Feature", "beta_feature", "gamma");
        List<String> filtered = LocketConfigEditorDialog.filterConfigKeys(keys, "FEATURE");
        assertEquals(Arrays.asList("alpha_Feature", "beta_feature"), filtered);
        assertEquals(4, LocketConfigEditorDialog.filterConfigKeys(keys, "").size());
    }

    @Test
    void isJsonLikeValueIdentifiesMultilineAndJsonPayloads() {
        assertTrue(LocketConfigEditorDialog.isJsonLikeValue("{\"a\":1}"));
        assertTrue(LocketConfigEditorDialog.isJsonLikeValue("[1,2,3]"));
        assertTrue(LocketConfigEditorDialog.isJsonLikeValue("line1\nline2"));
        assertFalse(LocketConfigEditorDialog.isJsonLikeValue("true"));
        assertFalse(LocketConfigEditorDialog.isJsonLikeValue("42"));
    }

    @Test
    void formatRemoteSnapshotTextFiltersSnapshotByQuery() {
        Map<String, String> snapshot = new LinkedHashMap<>();
        snapshot.put("camera_hdr_enabled", "true");
        snapshot.put("gold_theme_tier", "gold");
        String formatted = LocketConfigEditorDialog.formatRemoteSnapshotText(snapshot, "camera");
        assertEquals("camera_hdr_enabled = true", formatted);
    }
}
