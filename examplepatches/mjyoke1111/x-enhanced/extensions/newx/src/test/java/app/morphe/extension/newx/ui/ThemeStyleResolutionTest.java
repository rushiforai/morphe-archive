package app.morphe.extension.newx.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Guards the theme chooser resolution. Unregistered (patch absent) resolves to default so
 * Material You isn't forced when DynamicColorPatch is excluded; legacy AMOLED and unknown stored
 * values resolve to high contrast.
 */
public final class ThemeStyleResolutionTest {
    @Test
    public void unregisteredThemeFallsBackToDefault() {
        assertEquals("default", Theme.resolveThemeStyle(false, "contrast"));
        assertEquals("default", Theme.resolveThemeStyle(false, "material"));
        assertEquals("default", Theme.resolveThemeStyle(false, "dim"));
        assertEquals("default", Theme.resolveThemeStyle(false, "amoled_black"));
        assertEquals("default", Theme.resolveThemeStyle(false, "unexpected"));
    }

    @Test
    public void registeredThemeFollowsTheUserChoice() {
        assertEquals("default", Theme.resolveThemeStyle(true, "default"));
        assertEquals("contrast", Theme.resolveThemeStyle(true, "contrast"));
        assertEquals("material", Theme.resolveThemeStyle(true, "material"));
        assertEquals("dim", Theme.resolveThemeStyle(true, "dim"));
        assertEquals("amoled_black", Theme.resolveThemeStyle(true, "amoled_black"));
    }

    @Test
    public void legacyAmoledValueMigratesToHighContrast() {
        assertEquals("contrast", Theme.resolveThemeStyle(true, "amoled"));
    }

    @Test
    public void unknownStoredValueStaysOnHighContrast() {
        assertEquals("contrast", Theme.resolveThemeStyle(true, "unexpected"));
        assertEquals("contrast", Theme.resolveThemeStyle(true, ""));
    }
}
