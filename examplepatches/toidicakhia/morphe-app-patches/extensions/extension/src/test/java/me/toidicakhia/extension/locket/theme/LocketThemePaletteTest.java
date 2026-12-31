/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.theme;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocketThemePaletteTest {
    @Test
    void stockValuesAreOriginalNativeAndComposeTokens() {
        LocketThemePalette stock = LocketThemePalette.stock();
        assertEquals(0xff171717, stock.getBackgroundColor());
        assertEquals(0xff242326, stock.getSurfaceColor());
        assertEquals(0xffffffff, stock.getTextColor());
        assertEquals(0xffffb800, stock.getAccentColor());
        assertEquals(0xffffed87, stock.getButtonColor());
        assertEquals(0.65f, stock.getAccentSurfaceAlpha());
        assertEquals(0.04f, stock.getAccentBorderAlpha());
        assertEquals(0xffa7a7a8, LocketThemePalette.blend(0xffffffff,
                stock.getSurfaceColor(), .6f));
        assertTrue(stock.isBackgroundFadeEnabled());
        assertTrue(stock.isSurfaceFadeEnabled());
        assertFalse(stock.isBackgroundGradientEnabled());
    }

    @Test
    void paletteChangesPreserveUnchangedValuesAndExistingInstances() {
        LocketThemePalette oldPalette = LocketThemePalette.stock();
        LocketThemePalette changed = oldPalette.withBackgroundColor(0xff112233)
                .withSurfaceColor(0xff445566).withTextColor(0xff778899)
                .withAccentColor(0xff99aabb).withButtonColor(0xffccddee)
                .withGradientEndColor(0xff010203);
        assertEquals(0xff171717, oldPalette.getBackgroundColor());
        assertEquals(0xff112233, changed.getBackgroundColor());
        assertEquals(0xff445566, changed.getSurfaceColor());
        assertEquals(0xff778899, changed.getTextColor());
        assertEquals(0xff99aabb, changed.getAccentColor());
        assertEquals(0xffccddee, changed.getButtonColor());
        assertEquals(0xff010203, changed.getGradientEndColor());
        assertEquals(oldPalette.isSurfaceFadeEnabled(), changed.isSurfaceFadeEnabled());
        assertNotEquals(oldPalette, changed);
        assertEquals(changed, changed.withColors(0xff112233, 0xff445566, 0xff778899,
                0xff99aabb, 0xffccddee, 0xff010203));
        assertEquals(changed.hashCode(), changed.withColors(0xff112233, 0xff445566,
                0xff778899, 0xff99aabb, 0xffccddee, 0xff010203).hashCode());
    }

    @Test
    void backgroundAndSurfaceFadesMatchPatchRenderingPolicy() {
        LocketThemePalette stock = LocketThemePalette.stock();
        // Equivalent opaque HSV + blend anchors, without Android Color's mocked JVM methods.
        assertEquals(0xff141414, stock.fadeBackground());
        assertEquals(0xff000000, stock.fadeBackground(0xff000000));
        assertEquals(0xffe0e0e0, stock.fadeBackground(0xffffffff));
        assertEquals(0xff5de05d, stock.fadeBackground(0xff00ff00));
        assertEquals(0xff5d5de0, stock.fadeBackground(0xff0000ff));
        assertEquals(0xff161618, stock.deepSurface());
        assertEquals(0xffad7f08, stock.accentSurface());
        assertEquals(0xff201d16, stock.accentBorder());
        assertFalse(stock.withBackgroundFade(false).isBackgroundFadeEnabled());
        assertEquals(0xff060505, stock.withBackgroundFade(false).fadeBackground(0xff060505));
        assertEquals(stock.getSurfaceColor(), stock.withSurfaceFade(false).accentSurface());
        assertEquals(LocketThemePalette.blend(LocketThemePalette.STOCK_SURFACE,
                stock.getBackgroundColor(), .8f),
                stock.withSurfaceFade(false).accentBorder());
        assertEquals(0xffe0bc5d,
                stock.withBackgroundColor(stock.getAccentColor()).fadeBackground());
        assertEquals(stock.getAccentColor(),
                stock.withBackgroundFade(false).fadeBackground(stock.getAccentColor()));
    }

    @Test
    void gradientSpansBothCornersWithoutDistortingTheAngle() {
        double diagonal = Math.sqrt(.5);
        for (int width : new int[]{100, 200}) {
            int height = 300 - width;
            assertEquals(75f, LocketThemePalette.gradientOffset(diagonal, diagonal, width, height), .001f);
            assertEquals(75f, LocketThemePalette.gradientOffset(diagonal, diagonal, height, width), .001f);
            assertEquals(-75f, LocketThemePalette.gradientOffset(-diagonal, diagonal, width, height), .001f);
            assertEquals(width / 2f, LocketThemePalette.gradientOffset(1, 0, width, height), .001f);
            assertEquals(0f, LocketThemePalette.gradientOffset(0, 1, width, height), .001f);
        }
    }

    @Test
    void gradientsAndFadesAreBoundedWithoutMutation() {
        LocketThemePalette palette = LocketThemePalette.solid(0xff010203, 0xff040506,
                0xffffffff, 0xff123456, 0xfff0f0f0);
        assertEquals(0, palette.withGradient(true, 0xff334455, 0).getGradientAngle());
        assertEquals(360, palette.withGradient(true, 0xff334455, 360).getGradientAngle());
        assertTrue(palette.withGradient(true, 0xff334455, 180).isBackgroundGradientEnabled());
        assertEquals(0f, palette.withAccentSurfaceAlpha(0f).getAccentSurfaceAlpha());
        assertEquals(.40f, palette.withAccentSurfaceAlpha(.40f).getAccentSurfaceAlpha());
        assertEquals(1f, palette.withAccentSurfaceAlpha(1f).getAccentSurfaceAlpha());
        assertEquals(1f, palette.withAccentBorderAlpha(1f).getAccentBorderAlpha());
        assertThrows(IllegalArgumentException.class,
                () -> palette.withGradient(true, 0xff334455, -1));
        assertThrows(IllegalArgumentException.class,
                () -> palette.withGradient(true, 0xff334455, 361));
        assertThrows(IllegalArgumentException.class, () -> palette.withAccentSurfaceAlpha(-.01f));
        assertThrows(IllegalArgumentException.class, () -> palette.withAccentBorderAlpha(1.01f));
        assertThrows(IllegalArgumentException.class,
                () -> palette.withAccentBorderAlpha(Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> palette.withAccentSurfaceAlpha(Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class,
                () -> palette.withAccentBorderAlpha(Float.NEGATIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> palette.withTextColor(0x00112233));
        assertFalse(palette.isBackgroundGradientEnabled());
    }

    @Test
    void hexParsingIsStrictOpaqueAndRoundTrips() {
        assertEquals(0xff123456, LocketThemePalette.parseColor("#123456"));
        assertEquals(0xff123456, LocketThemePalette.parseColor(" ff123456 "));
        assertEquals(0x80123456, LocketThemePalette.parseColor("#80123456"));
        assertEquals("#ff123456", LocketThemePalette.colorString(0xff123456));
        for (String invalid : new String[]{null, "", "#fff", "0x123456", "#12345g",
                "#1234567", "#123456789", "12 345678", "#123456\n90", "#-00001",
                "+12345", "#-0123456", "+0123456", "#１２３４５６"}) {
            assertNull(LocketThemePalette.parseColor(invalid));
        }
        assertThrows(IllegalArgumentException.class, () -> LocketThemePalette.stock()
                .withAccentColor(0x00112233));
        assertThrows(IllegalArgumentException.class, () -> LocketThemePalette.stock()
                .withSurfaceColor(0x7f242326));
    }

    @Test
    void blendsAreOpaqueAndButtonTextUsesMeasuredContrast() {
        assertEquals(0xffffffff, LocketThemePalette.blend(0xff000000, 0xffffffff, 0f));
        assertEquals(0xff000000, LocketThemePalette.blend(0xff000000, 0xffffffff, 1f));
        assertEquals(0xff, LocketThemePalette.blend(0, 0, .5f) >>> 24);
        assertEquals(0xffffffff, LocketThemePalette.readableText(0xff000000));
        assertEquals(0xff000000, LocketThemePalette.readableText(0xffffffff));
        assertTrue(LocketThemePalette.contrastRatio(0xffffffff, 0xff000000) > 21f - .01f);
        assertThrows(IllegalArgumentException.class,
                () -> LocketThemePalette.blend(0xffffffff, 0xff000000, Float.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> LocketThemePalette.blend(0xffffffff, 0xff000000, 1.1f));
    }
}
