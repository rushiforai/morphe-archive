package com.akshaykadam.pixelboard.extension.settings;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class GboardKeyboardStyleSettingsTest {
    @Test
    public void invalidOrMissingThemeUsesTheCurrentGboardTheme() {
        assertEquals(GboardKeyboardStyleSettings.Style.CURRENT,
                GboardKeyboardStyleSettings.Style.fromValue(null));
        assertEquals(GboardKeyboardStyleSettings.Style.CURRENT,
                GboardKeyboardStyleSettings.Style.fromValue("invalid"));
    }

    @Test
    public void themePreferenceUsesStableValues() {
        assertEquals(GboardKeyboardStyleSettings.Style.DARK_3D,
                GboardKeyboardStyleSettings.Style.fromValue("dark_3d"));
        assertEquals(GboardKeyboardStyleSettings.Style.LIQUID_GLASS,
                GboardKeyboardStyleSettings.Style.fromValue("liquid_glass"));
    }
}
