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
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketFoundationSettingsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", prefs);
        LocketSettings.unmarkApplied("exifScrubber");
        LocketFonts.clearCacheForTest();
    }

    @AfterEach
    void tearDown() throws Exception {
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", null);
        LocketSettings.unmarkApplied("exifScrubber");
        LocketFonts.clearCacheForTest();
    }

    @Test
    void exifScrubberUsesCanonicalKeyAndMigratesLegacyKey() {
        assertEquals("locket_extra_exif_scrubber", LocketSettings.KEY_EXIF_SCRUBBER);
        assertEquals("locket_extra_exif_scrubber", LocketSettings.EXIF_SCRUBBER.key());
        assertFalse(LocketSettings.EXIF_SCRUBBER.get());
        assertFalse(LocketSettings.EXIF_SCRUBBER.isActive());

        // Legacy key still respected for existing users before they re-toggle
        prefs.edit().putBoolean("exif_scrubber", true).apply();
        LocketSettings.markExifScrubberPatchApplied();
        assertTrue(LocketSettings.EXIF_SCRUBBER.get());
        assertTrue(LocketSettings.EXIF_SCRUBBER.isActive());

        // Writing via setter writes canonical key and clears legacy key
        LocketSettings.EXIF_SCRUBBER.set((Context) null, true);
        assertTrue(prefs.contains(LocketSettings.KEY_EXIF_SCRUBBER));
        assertFalse(prefs.contains("exif_scrubber"));
        assertTrue(LocketSettings.EXIF_SCRUBBER.get());

        LocketSettings.EXIF_SCRUBBER.set((Context) null, false);
        assertFalse(LocketSettings.EXIF_SCRUBBER.get());
        assertFalse(LocketSettings.EXIF_SCRUBBER.isActive());
    }

    @Test
    void exifScrubberMigratesLegacyKeyViaDirectSharedPreferencesAndCleansUpOnNullRemove() {
        InMemorySharedPreferences directPrefs = new InMemorySharedPreferences();
        directPrefs.edit().putBoolean("exif_scrubber", true).apply();

        // Direct SharedPreferences read falls back to legacy key
        assertTrue(LocketSettings.EXIF_SCRUBBER.get(directPrefs));

        // Direct SharedPreferences write persists canonical key and deletes legacy key
        LocketSettings.EXIF_SCRUBBER.set(directPrefs, true);
        assertTrue(directPrefs.contains(LocketSettings.KEY_EXIF_SCRUBBER));
        assertFalse(directPrefs.contains("exif_scrubber"));
        assertTrue(LocketSettings.EXIF_SCRUBBER.get(directPrefs));

        // Direct SharedPreferences null/remove clears both canonical and legacy keys
        directPrefs.edit().putBoolean("exif_scrubber", true).apply();
        LocketSettings.EXIF_SCRUBBER.set(directPrefs, null);
        assertFalse(directPrefs.contains(LocketSettings.KEY_EXIF_SCRUBBER));
        assertFalse(directPrefs.contains("exif_scrubber"));
        assertFalse(LocketSettings.EXIF_SCRUBBER.get(directPrefs));
    }

    @Test
    void setConfigOverrideValidatesKeysAndStripsCarriageReturnsAndNewlines() {
        LocketSettings.setConfigOverride(null, "bad key=injected\nfoo", "true");
        LocketSettings.setConfigOverride(null, "", "true");
        LocketSettings.setConfigOverride(null, "bad;key", "true");
        assertTrue(LocketSettings.getConfigOverrides().isEmpty());

        LocketSettings.setConfigOverride(null, "valid.flag-1_test", "line1\r\nline2\rline3\nline4");
        Map<String, String> overrides = LocketSettings.getConfigOverrides();
        assertEquals(1, overrides.size());
        assertEquals("line1  line2 line3 line4", overrides.get("valid.flag-1_test"));

        // Removing valid key succeeds
        LocketSettings.setConfigOverride(null, "valid.flag-1_test", null);
        assertTrue(LocketSettings.getConfigOverrides().isEmpty());
    }

    @Test
    void fontWeightExtractionAndClampingPreserveExactWeights() {
        assertEquals(400, LocketFonts.clampWeight(0));
        assertEquals(100, LocketFonts.clampWeight(50));
        assertEquals(500, LocketFonts.clampWeight(500));
        assertEquals(600, LocketFonts.clampWeight(600));
        assertEquals(700, LocketFonts.clampWeight(700));
        assertEquals(1000, LocketFonts.clampWeight(1500));

        FakeResourceFont mediumFont = new FakeResourceFont(new FakeWeight(500));
        FakeResourceFont semiBoldFont = new FakeResourceFont(new FakeWeight(600));
        FakeResourceFont boldFont = new FakeResourceFont(new FakeWeight(700));
        assertEquals(500, LocketFonts.extractResourceWeight(mediumFont));
        assertEquals(600, LocketFonts.extractResourceWeight(semiBoldFont));
        assertEquals(700, LocketFonts.extractResourceWeight(boldFont));
        assertEquals(400, LocketFonts.extractResourceWeight(null));
    }

    private static final class FakeWeight {
        @SuppressWarnings("unused")
        final int a;

        FakeWeight(int a) {
            this.a = a;
        }
    }

    private static final class FakeResourceFont {
        @SuppressWarnings("unused")
        final FakeWeight b;

        FakeResourceFont(FakeWeight b) {
            this.b = b;
        }
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
