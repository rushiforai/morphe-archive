/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraAppL10nGenerated;
import app.zaxor.aurora.AuroraI18n;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketLanguagePackTest {
    @Test public void featureGettersUseTheSelectedLanguage() {
        String previous = AuroraI18n.getActiveLanguageMode();
        try {
            AuroraI18n.syncActiveLanguageMode("fr");
            LocketPatchFeature text = LocketPatchFeature.CUSTOM_FONT;
            assertEquals("Taille du texte", text.getTitle());
            assertTrue(text.matchesQuery("taille du texte"));
            assertTrue(text.matchesQuery("text size"));
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                assertEquals(AuroraI18n.localize("fr", f.titleEn, f.titleVi), f.getTitle());
                assertEquals(AuroraI18n.localize("fr", f.descEn, f.descVi), f.getDescription());
                assertEquals(AuroraI18n.localize("fr", f.section.titleEn, f.section.titleVi),
                        f.section.getLocalizedTitle());
            }
            AuroraI18n.syncActiveLanguageMode("vi");
            assertEquals(text.titleVi, text.getTitle());
            assertEquals(text.descVi, text.getDescription());
            assertEquals(text.section.titleVi, text.section.getLocalizedTitle());
        } finally {
            AuroraI18n.syncActiveLanguageMode(previous);
        }
    }

    @Test public void localizedLabelsKeepRegionalScriptsSeparate() {
        LocketPatchFeature light = LocketPatchFeature.SELFIE_FLASH;
        assertEquals("螢幕補光", AuroraI18n.localize("zh-TW", light.titleEn, light.titleVi));
        assertEquals("螢幕補光", AuroraI18n.localize("zh-HK", light.titleEn, light.titleVi));
        assertEquals("屏幕补光", AuroraI18n.localize("zh-CN", light.titleEn, light.titleVi));
        assertEquals(light.titleVi, AuroraI18n.localize("vi", light.titleEn, light.titleVi));
        assertEquals(light.titleEn, AuroraI18n.localize("en", light.titleEn, light.titleVi));
    }

    @Test public void widgetStylingHasNativeTurkishCopy() {
        LocketPatchFeature style = LocketPatchFeature.WIDGET_IMAGE_STYLE;
        assertEquals("Widget görseli biçimi", AuroraI18n.localize("tr", style.titleEn, style.titleVi));
        assertTrue(AuroraI18n.localize("tr", style.descEn, style.descVi).contains("gece parlaklığını"));
    }

    @Test public void packedKeysMatchTheCurrentFeaturesAndSections() throws Exception {
        Set<String> expected = new HashSet<>();
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            expected.add(feature.titleEn);
            expected.add(feature.descEn);
        }
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            expected.add(section.titleEn);
        }
        expected.addAll(Arrays.asList("All", "Photos", "Videos", "Bookmarks", "Open History first",
                "Use the original camera direction.",
                "Use the original capture time.",
                "Use the original weather location.",
                "Keep the original upload alerts.",
                "Leave the battery level out of captions.",
                "Keep the original chat gestures and receipt settings.",
                "Let the camera control the torch.",
                "Hide the camera tools button.",
                "Encode every imported video.",
                "Import the motion clip when available.",
                "Keep the original photo gestures.",
                "Hide History search and retain bookmarks.",
                "Open the widget with one tap.",
                "Show all eligible widget updates.",
                "Use the original app behavior."));
        expected.addAll(Arrays.asList("All", "Command Studios", "Configure", "Disable all", "Enable all", "Feature Settings", "Featured", "Language", "No settings match your search.", "Pause all patches", "Presets", "Resume", "Safe Mode", "Search settings", "Studios & Flags", "Support", "Theme", "Utilities"));
        Set<String> visible = new HashSet<>();
        LocketSettings.resetAllForTests();
        try {
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                LocketSettings.markApplied(feature.id);
                if (LocketSettings.hasLiveControl(feature)) {
                    visible.add(feature.titleEn);
                    visible.add(feature.descEn);
                }
            }
        } finally {
            LocketSettings.resetAllForTests();
        }
        String[] keys = AuroraAppL10nGenerated.KEYS;
        assertEquals(expected.size(), keys.length);
        assertEquals(expected, new HashSet<>(Arrays.asList(keys)));
        String encoded = String.join("", AuroraAppL10nGenerated.PACKED_CHUNKS);
        Set<String> languages = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new GZIPInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(encoded))),
                StandardCharsets.UTF_8))) {
            String row;
            while ((row = reader.readLine()) != null) {
                String[] fields = row.split("\t", -1);
                assertEquals(keys.length + 1, fields.length);
                assertTrue(languages.add(fields[0]));
                for (int i = 0; i < keys.length; i++) {
                    String translation = fields[i + 1];
                    assertFalse(fields[0] + " " + keys[i], translation.trim().isEmpty());
                    if (visible.contains(keys[i])) {
                        assertFalse(fields[0] + " " + keys[i], translation.equals(keys[i]));
                        assertEquals(fields[0] + " " + keys[i], translation,
                                AuroraI18n.localize(fields[0], keys[i], null));
                    }
                    assertFalse(translation.matches(".*[\\[【]1[0-9]{3}.*"));
                }
            }
        }
        assertEquals(AuroraAppL10nGenerated.LANGUAGE_COUNT, languages.size());
        assertTrue(languages.size() >= 55);
        assertTrue(languages.containsAll(Arrays.asList("zh-cn", "zh-tw", "zh-hk")));
    }
}
