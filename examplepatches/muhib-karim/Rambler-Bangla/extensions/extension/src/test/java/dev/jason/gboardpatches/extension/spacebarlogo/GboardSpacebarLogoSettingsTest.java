package dev.jason.gboardpatches.extension.spacebarlogo;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardSpacebarLogoSettingsTest {
    @Test public void normalizesSupportedColorFormats() {
        assertEquals("#4285F4", GboardSpacebarLogoSettings.normalizeColorValue("4285f4"));
        assertEquals("#804285F4", GboardSpacebarLogoSettings.normalizeColorValue("#804285f4"));
        assertEquals("AUTO", GboardSpacebarLogoSettings.normalizeColorValue("auto"));
        assertNull(GboardSpacebarLogoSettings.tryNormalizeColorHex("#12345"));
    }
    @Test public void normalizesIconsToGoogleG() {
        assertEquals("HEART", GboardSpacebarLogoContract.normalizeIcon("heart")); assertEquals("EMOJI", GboardSpacebarLogoContract.normalizeIcon("emoji"));
        assertEquals("GOOGLE_G", GboardSpacebarLogoContract.normalizeIcon("unknown"));
    }
    @Test public void defaultsMatchAcceptedFeature() {
        assertFalse(GboardSpacebarLogoSettings.DEFAULT_ENABLED); assertEquals("GOOGLE_G", GboardSpacebarLogoSettings.DEFAULT_ICON);
        assertEquals("#4285F4", GboardSpacebarLogoSettings.DEFAULT_COLOR_HEX);
    }
    @Test public void customColorSurvivesSelectingAnotherPreset() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardSpacebarLogoSettings.ensureDefaults(preferences);
        assertTrue(GboardSpacebarLogoSettings.writeCustomColor(preferences, "#80123456"));
        assertEquals("#80123456", GboardSpacebarLogoSettings.readCustomColorHex(preferences));
        assertEquals("CUSTOM", GboardSpacebarLogoSettings.readColorSelection(preferences));
        assertTrue(GboardSpacebarLogoSettings.writeColorHex(preferences, GboardSpacebarLogoSettings.GOOGLE_RED));
        assertEquals(GboardSpacebarLogoSettings.GOOGLE_RED, GboardSpacebarLogoSettings.readColorSelection(preferences));
        assertEquals("#80123456", GboardSpacebarLogoSettings.readCustomColorHex(preferences));
    }
    @Test public void defaultsSeedAllOwnedValuesWithoutErasingExistingCustomColor() {
        InMemoryPrefs preferences = new InMemoryPrefs(); preferences.values.put(GboardSpacebarLogoSettings.PREF_KEY_CUSTOM_COLOR, "#123456");
        GboardSpacebarLogoSettings.ensureDefaults(preferences); assertFalse(GboardSpacebarLogoSettings.readEnabled(preferences));
        assertEquals("GOOGLE_G", GboardSpacebarLogoSettings.readIcon(preferences));
        assertEquals("#123456", GboardSpacebarLogoSettings.readCustomColorHex(preferences));
    }
}
