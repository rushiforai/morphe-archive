package app.template.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Shared Morphe menu chrome contracts (FAB, shortcut, host-theme contrast). */
public class MorpheMenuChromeTest {

    @Test
    public void fabHasAccessibleLabelButNoVisibleTextRequirement() {
        assertEquals("Morphe settings", MorpheFab.CONTENT_DESCRIPTION);
        assertEquals(56, MorpheFab.SIZE_DP);
        assertEquals(16, MorpheFab.MARGIN_DP);
        assertEquals(48, MorpheFab.BOTTOM_MARGIN_DP);
    }

    @Test
    public void shortcutIdAndLabelMatchTheOtherMorpheEntries() {
        assertEquals("morphe_settings", MorpheShortcut.SHORTCUT_ID);
        assertEquals("Morphe settings", MorpheShortcut.LABEL);
        assertEquals(0, MorpheShortcut.RANK);
    }

    @Test
    public void telegramLinkMatchesEveryMorpheScreen() {
        assertEquals("https://t.me/+jbEWbaDZjNhmYzJl",
                app.template.extension.shared.MorpheLinks.TELEGRAM_URL);
    }

    @Test
    public void settingsMarkersMatchNativeRNSettingsTitles() {
        assertTrue(MorpheMenuController.isMarkerText("Settings"));
        assertTrue(MorpheMenuController.isMarkerText("App Settings"));
        assertTrue(MorpheMenuController.isMarkerText("Capsule settings"));
        assertTrue(MorpheMenuController.isMarkerText("Preferences"));
        org.junit.Assert.assertFalse(MorpheMenuController.isMarkerText("Profile"));
        org.junit.Assert.assertFalse(MorpheMenuController.isMarkerText(null));
    }

    @Test
    public void fallbackHostsAreOnlyTheWebViewAndReactNativeMainActivities() {
        assertTrue(MorpheMenuController.isFallbackHostActivity(
                "com.vmi.apneo.android.MainActivity"));
        assertTrue(MorpheMenuController.isFallbackHostActivity(
                "com.shuowang.stamina.MainActivity"));
        org.junit.Assert.assertFalse(MorpheMenuController.isFallbackHostActivity(
                "app.ninjavpn.android.app.popups.sheets.SheetSettings"));
        org.junit.Assert.assertFalse(MorpheMenuController.isFallbackHostActivity(
                "com.shuowang.stamina.SomeOtherActivity"));
    }

    @Test
    public void hostThemeContrastAndBlendAreStable() {
        assertEquals(0xFF10131A, MorpheTheme.onAccentColor(0xFFFFFF00));
        assertEquals(0xFFFFFFFF, MorpheTheme.onAccentColor(0xFF10131A));
        assertEquals(0xFF000000, MorpheTheme.blend(0xFF000000, 0xFFFFFFFF, 0f));
        assertEquals(0xFFFFFFFF, MorpheTheme.blend(0xFF000000, 0xFFFFFFFF, 1f));
        assertTrue(MorpheTheme.blend(0xFF000000, 0xFFFFFFFF, 0.5f) != 0xFF000000);
        assertNotEquals(0xFF000000, MorpheTheme.fromHostTheme(null).background);
    }

    @Test
    public void contrastRatioMatchesWcagEndpoints() {
        assertEquals(21.0, MorpheTheme.contrast(0xFFFFFFFF, 0xFF000000), 0.01);
        assertEquals(21.0, MorpheTheme.contrast(0xFF000000, 0xFFFFFFFF), 0.01);
        assertEquals(1.0, MorpheTheme.contrast(0xFF35CCB6, 0xFF35CCB6), 0.001);
    }

    @Test
    public void ensureContrastKeepsReadableColoursAndLiftsHiddenOnes() {
        assertEquals(0xFFF2F4F8,
                MorpheTheme.ensureContrast(0xFFF2F4F8, 0xFF15171C, 4.5f));
        int lifted = MorpheTheme.ensureContrast(0xFF101010, 0xFF15171C, 4.5f);
        assertTrue(MorpheTheme.contrast(lifted, 0xFF15171C) >= 4.5);
        int darkened = MorpheTheme.ensureContrast(0xFFDDDDDD, 0xFFFFFFFF, 4.5f);
        assertTrue(MorpheTheme.contrast(darkened, 0xFFFFFFFF) >= 4.5);
        int accent = MorpheTheme.ensureContrast(0xFF880167, 0xFF16161A, 3.0f);
        assertTrue(MorpheTheme.contrast(accent, 0xFF16161A) >= 3.0);
    }
}
