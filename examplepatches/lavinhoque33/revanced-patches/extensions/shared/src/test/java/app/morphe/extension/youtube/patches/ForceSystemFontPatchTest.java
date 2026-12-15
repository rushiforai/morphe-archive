/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.BOLD_ITALIC;
import static android.graphics.Typeface.NORMAL;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getMarqueeRoleTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getRegistryTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.getSystemTypeface;
import static app.morphe.extension.youtube.patches.ForceSystemFontPatch.isRegistryTypefaceAvailable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.PackageInfo;
import android.graphics.Typeface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ForceSystemFontPatchTest {
    private enum BundledFont {
        YOUTUBE_SANS_EXTRABOLD, ROBOTO_MONOSPACE, YOUTUBE_ICONS, NOTO_COLOR_EMOJI
    }

    @Before
    public void enableForceSystemFont() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.49.128";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        Settings.FORCE_SYSTEM_FONT.save(true);
    }

    @After
    public void resetForceSystemFont() {
        Settings.FORCE_SYSTEM_FONT.resetToDefault();
    }

    @Test
    public void marqueeVariationSettingsAreHonoredBeforeTheProviderLoads() {
        assertTrue(isRegistryTypefaceAvailable("youtube-marquee"));
        assertEquals(Typeface.create(Typeface.DEFAULT, 600, false),
                getRegistryTypeface("youtube-marquee", 400, NORMAL, "'opsz' 24, 'wdth' 25, 'wght' 600"));
        assertEquals(Typeface.create(Typeface.DEFAULT, 500, true),
                getRegistryTypeface("youtube-marquee", 400, NORMAL, "'wght' 500, 'ital' 1"));
    }

    @Test
    public void marqueeTypographyUsesLegacyRoleWeight() {
        assertEquals(700, getMarqueeRoleTypeface(700).getWeight()); // Default headline.
        assertEquals(900, getMarqueeRoleTypeface(900).getWeight()); // Heavy headline.
        assertEquals(300, getMarqueeRoleTypeface(300).getWeight()); // Default display.
        assertEquals(400, getMarqueeRoleTypeface(400).getWeight()); // Regular body.
    }

    @Test
    public void derivedBoldBitDoesNotTurnSemiboldIntoBold() {
        assertEquals(Typeface.create(Typeface.DEFAULT, 600, true),
                getRegistryTypeface("youtube-marquee", 600, BOLD_ITALIC, null));
        assertEquals(Typeface.create(Typeface.DEFAULT, 400, false),
                getRegistryTypeface("youtube_sans", 0, -1, null));
        assertEquals(Typeface.create(Typeface.DEFAULT, 700, false),
                getRegistryTypeface("youtube_sans", 0, BOLD, null));
    }

    @Test
    public void nonBrandFontsKeepStockResolutionAndLoadTiming() {
        for (String family : new String[]{"sans-serif", "press-start-2p", "monospace", "emoji", "icons"}) {
            assertFalse(isRegistryTypefaceAvailable(family));
            assertNull(getRegistryTypeface(family, 400, NORMAL, "'wght' 700"));
        }

        assertNull(getSystemTypeface(BundledFont.ROBOTO_MONOSPACE, NORMAL));
        assertNull(getSystemTypeface(BundledFont.YOUTUBE_ICONS, NORMAL));
        assertNull(getSystemTypeface(BundledFont.NOTO_COLOR_EMOJI, NORMAL));
    }

    @Test
    public void disablingThePreferenceReturnsBrandFontsToStock() {
        assertEquals(Typeface.create(Typeface.DEFAULT, 800, false),
                getSystemTypeface(BundledFont.YOUTUBE_SANS_EXTRABOLD, NORMAL));

        Settings.FORCE_SYSTEM_FONT.save(false);

        assertFalse(isRegistryTypefaceAvailable("youtube-marquee"));
        assertNull(getMarqueeRoleTypeface(700));
        assertNull(getRegistryTypeface("youtube-marquee", 600, BOLD, null));
        assertNull(getSystemTypeface(BundledFont.YOUTUBE_SANS_EXTRABOLD, NORMAL));
    }
}
