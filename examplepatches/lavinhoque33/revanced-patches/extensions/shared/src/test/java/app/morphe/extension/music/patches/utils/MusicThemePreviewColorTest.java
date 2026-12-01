/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-30.
 */
package app.morphe.extension.music.patches.utils;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicThemePreviewColorTest {
    private static int previewOf(String themeKey) {
        Context context = RuntimeEnvironment.getApplication();

        return DrawableColorPatch.getThemeColor(context, themeKey);
    }

    @Test
    public void presetsShowTheirBackgroundColor() {
        assertEquals(0xFF000000, previewOf("amoled_black"));
        assertEquals(0xFF0F0F0F, previewOf("modern_youtube"));
        assertEquals(0xFF212121, previewOf("classic_youtube"));
        assertEquals(0xFF181825, previewOf("catppuccin_mocha"));
        assertEquals(0xFF290000, previewOf("dark_red"));
    }

    @Test
    public void appDefaultShowsTheStockBackground() {
        assertEquals(0xFF0F0F0F, previewOf("stock"));
    }

    @Test
    public void lightShowsTheLightSurface() {
        assertEquals(MusicLightTheme.SURFACE, previewOf("light"));
    }

    @Test
    public void materialYouFallsBackToTheStockBackgroundWithoutSystemColors() {
        assertEquals(0xFF0F0F0F, previewOf("material_you_primary"));
    }
}
