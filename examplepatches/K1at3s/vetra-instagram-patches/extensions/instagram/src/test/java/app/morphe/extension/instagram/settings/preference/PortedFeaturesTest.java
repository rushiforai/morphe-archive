/*
 * Copyright (C) 2026 Vetra contributors
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.instagram.settings.BooleanSetting;

public class PortedFeaturesTest {
    private static final Path STRINGS = Paths.get("../../patches/src/main/resources/addresources");

    @Test
    public void everyFeatureHasItsOwnSwitchThatStartsOff() {
        Set<String> keys = new HashSet<>();
        for (PortedFeatures feature : PortedFeatures.values()) {
            assertFalse(feature.name(), feature.setting.defaultValue);
            assertTrue(feature.name(), keys.add(feature.setting.key));
            for (BooleanSetting option : feature.options) assertTrue(option.key, keys.add(option.key));
        }
        assertEquals(26, PortedFeatures.values().length);
    }

    @Test
    public void everySwitchHasTextInBothLanguages() throws IOException {
        for (String language : new String[]{"values", "values-tr-rTR"}) {
            String strings = new String(Files.readAllBytes(STRINGS.resolve(language + "/instagram/strings.xml")), StandardCharsets.UTF_8);
            for (PortedFeatures feature : PortedFeatures.values()) {
                assertNamed(strings, language, feature.setting);
                for (BooleanSetting option : feature.options) assertNamed(strings, language, option);
            }
        }
    }

    private static void assertNamed(String strings, String language, BooleanSetting setting) {
        String title = PortedFeatures.title(setting.key);
        assertTrue(language + " " + title, strings.contains("name=\"" + title + "\""));
        assertTrue(language + " " + title + "_desc", strings.contains("name=\"" + title + "_desc\""));
    }
}
