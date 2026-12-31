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
package me.toidicakhia.extension.shopee;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopeeThemeColorsTest {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SHOPEE_ORANGE = 0xFFEE4D2A;

    @Test
    void modeParsingAndNormalsation() {
        assertEquals(ShopeeThemeColors.MODE_OFF, ShopeeThemeColors.parseMode("off"));
        assertEquals(ShopeeThemeColors.MODE_DARK, ShopeeThemeColors.parseMode("DARK"));
        assertEquals(ShopeeThemeColors.MODE_AMOLED, ShopeeThemeColors.parseMode(" amoled "));
        assertEquals(ShopeeThemeColors.MODE_DARK, ShopeeThemeColors.parseMode(null));
        assertEquals(ShopeeThemeColors.MODE_DARK, ShopeeThemeColors.parseMode("unknown"));

        assertEquals("off", ShopeeThemeColors.modeKey(ShopeeThemeColors.MODE_OFF));
        assertEquals("dark", ShopeeThemeColors.modeKey(ShopeeThemeColors.MODE_DARK));
        assertEquals("amoled", ShopeeThemeColors.modeKey(ShopeeThemeColors.MODE_AMOLED));

        assertEquals(ShopeeThemeColors.MODE_OFF, ShopeeThemeColors.normalizeMode(ShopeeThemeColors.MODE_OFF));
        assertEquals(ShopeeThemeColors.MODE_AMOLED, ShopeeThemeColors.normalizeMode(ShopeeThemeColors.MODE_AMOLED));
        assertEquals(ShopeeThemeColors.MODE_DARK, ShopeeThemeColors.normalizeMode(42));

        assertFalse(ShopeeThemeColors.isActive(ShopeeThemeColors.MODE_OFF));
        assertTrue(ShopeeThemeColors.isActive(ShopeeThemeColors.MODE_DARK));
        assertTrue(ShopeeThemeColors.isActive(ShopeeThemeColors.MODE_AMOLED));
    }

    @Test
    void amoledUsesTrueBlackForLightNeutralSurfaces() {
        assertEquals(0xFF000000, ShopeeThemeColors.surfaceColor(ShopeeThemeColors.MODE_AMOLED));
        assertEquals(0xFF000000, ShopeeThemeColors.raisedSurfaceColor(ShopeeThemeColors.MODE_AMOLED));
        assertEquals(0xFF000000, ShopeeThemeColors.mapBackgroundColor(WHITE, ShopeeThemeColors.MODE_AMOLED));
        assertEquals(0xFF000000, ShopeeThemeColors.mapBackgroundColor(0xFFF5F5F5, ShopeeThemeColors.MODE_AMOLED));
        assertEquals(0xFF000000, ShopeeThemeColors.mapBackgroundColor(0xFFFDFCFC, ShopeeThemeColors.MODE_AMOLED));
        assertEquals(0xFF000000, ShopeeThemeColors.mapBackgroundColor(0xFF0A0A0A, ShopeeThemeColors.MODE_AMOLED));
    }

    @Test
    void darkModeMapsLightNeutralSurfacesToCharcoalSurfaces() {
        assertEquals(0xFF121212, ShopeeThemeColors.surfaceColor(ShopeeThemeColors.MODE_DARK));
        assertEquals(0xFF1E1E1E, ShopeeThemeColors.raisedSurfaceColor(ShopeeThemeColors.MODE_DARK));
        int mappedWhite = ShopeeThemeColors.mapBackgroundColor(WHITE, ShopeeThemeColors.MODE_DARK);
        assertEquals(0xFF1E1E1E, mappedWhite);
        assertNotEquals(WHITE, mappedWhite);
        assertNotEquals(0xFF000000, mappedWhite);
        int mappedMid = ShopeeThemeColors.mapBackgroundColor(0xFFF5F5F5, ShopeeThemeColors.MODE_DARK);
        assertEquals(0xFF181818, mappedMid);
        int mappedAccent = ShopeeThemeColors.mapBackgroundColor(SHOPEE_ORANGE, ShopeeThemeColors.MODE_DARK);
        assertEquals(SHOPEE_ORANGE, mappedAccent);
    }

    @Test
    void transparentAndTintedBackgroundsPreserveAlphaAndHue() {
        assertEquals(0x10101010, ShopeeThemeColors.mapBackgroundColor(0x10101010, ShopeeThemeColors.MODE_DARK));
        assertEquals(0x00FFFFFF, ShopeeThemeColors.mapBackgroundColor(0x00FFFFFF, ShopeeThemeColors.MODE_AMOLED));

        int tinted = 0x80FFE7D8;
        int mappedDark = ShopeeThemeColors.mapBackgroundColor(tinted, ShopeeThemeColors.MODE_DARK);
        assertEquals(0x80, mappedDark >>> 24);
        assertTrue((mappedDark & 0x00FFFFFF) != (tinted & 0x00FFFFFF));
        assertTrue(((mappedDark >>> 16) & 0xFF) > ((mappedDark >>> 8) & 0xFF));
        assertTrue(((mappedDark >>> 8) & 0xFF) > (mappedDark & 0xFF));

        int mappedAmoled = ShopeeThemeColors.mapBackgroundColor(tinted, ShopeeThemeColors.MODE_AMOLED);
        assertEquals(0x80, mappedAmoled >>> 24);
        assertTrue(((mappedAmoled >>> 16) & 0xFF) > 0);
    }

    @Test
    void textColorsGetLegibleContrastWhileKeepingHue() {
        int mappedBlackDark = ShopeeThemeColors.mapTextColor(0xFF000000, ShopeeThemeColors.MODE_DARK);
        int mappedBlackAmoled = ShopeeThemeColors.mapTextColor(0xFF000000, ShopeeThemeColors.MODE_AMOLED);
        assertTrue(((mappedBlackDark >>> 16) & 0xFF) >= 210);
        assertTrue(((mappedBlackAmoled >>> 16) & 0xFF) >= 210);
        assertEquals(0xFFEBEBEB, mappedBlackDark);
        assertEquals(0xFFFFFFFF, ShopeeThemeColors.mapTextColor(WHITE, ShopeeThemeColors.MODE_DARK));
        assertEquals(SHOPEE_ORANGE, ShopeeThemeColors.mapTextColor(SHOPEE_ORANGE, ShopeeThemeColors.MODE_DARK));

        int mutedGrey = ShopeeThemeColors.mapTextColor(0xFF555555, ShopeeThemeColors.MODE_DARK);
        assertTrue(((mutedGrey >>> 16) & 0xFF) > 0x55);

        int darkRed = ShopeeThemeColors.mapTextColor(0xFF7A1010, ShopeeThemeColors.MODE_DARK);
        assertTrue(((darkRed >>> 16) & 0xFF) > 0x7A);
        assertTrue(((darkRed >>> 16) & 0xFF) > ((darkRed >>> 8) & 0xFF));

        int translucentBlack = ShopeeThemeColors.mapTextColor(0x80000000, ShopeeThemeColors.MODE_DARK);
        assertEquals(0x80, translucentBlack >>> 24);
        assertTrue(((translucentBlack >>> 16) & 0xFF) >= 210);
    }

    @Test
    void repeatedMappingIsIdempotentForFrequentPreDrawPasses() {
        int[] colors = {
                WHITE,
                0xFFF5F5F5,
                0xFF000000,
                0xFF121212,
                0xFF1E1E1E,
                SHOPEE_ORANGE,
                0xFFFFE7D8,
                0x80FFE7D8,
                0x10101010,
                0xFF7A1010,
                0xFF555555,
                0xFFEEEEEE,
                0xFF1A1A1A,
        };
        for (int mode : new int[]{ShopeeThemeColors.MODE_DARK, ShopeeThemeColors.MODE_AMOLED}) {
            for (int color : colors) {
                int mappedBackground = ShopeeThemeColors.mapBackgroundColor(color, mode);
                assertEquals(
                        mappedBackground,
                        ShopeeThemeColors.mapBackgroundColor(mappedBackground, mode),
                        "background color " + Integer.toHexString(color) + " mode " + mode);
                int mappedText = ShopeeThemeColors.mapTextColor(color, mode);
                assertEquals(
                        mappedText,
                        ShopeeThemeColors.mapTextColor(mappedText, mode),
                        "text color " + Integer.toHexString(color) + " mode " + mode);
            }
        }
    }

    @Test
    void disabledModeLeavesEveryColorUnchanged() {
        assertEquals(WHITE, ShopeeThemeColors.mapBackgroundColor(WHITE, ShopeeThemeColors.MODE_OFF));
        assertEquals(0xFF000000, ShopeeThemeColors.mapTextColor(0xFF000000, ShopeeThemeColors.MODE_OFF));
        assertEquals(SHOPEE_ORANGE, ShopeeThemeColors.mapBackgroundColor(SHOPEE_ORANGE, ShopeeThemeColors.MODE_OFF));
    }
}
