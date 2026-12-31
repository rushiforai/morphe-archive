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
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import org.junit.jupiter.api.Test;

class LocketCustomFiltersTest {

    private static LocketCubeLut parse(String text) throws IOException {
        return LocketCubeLut.parse(new StringReader(text));
    }

    private static String cube(boolean inverted) {
        StringBuilder out = new StringBuilder("\uFEFFTITLE \"x\"\n# note\nLUT_3D_SIZE 2\n");
        for (int b = 0; b < 2; b++) {
            for (int g = 0; g < 2; g++) {
                for (int r = 0; r < 2; r++) {
                    out.append(inverted ? (1 - r) + " " + (1 - g) + " " + (1 - b) : r + " " + g + " " + b).append('\n');
                }
            }
        }
        return out.toString();
    }

    @Test
    void identityAndInvertedCubesInterpolateEveryChannel() throws IOException {
        LocketCubeLut identity = parse(cube(false));
        assertEquals(0x0A80F0, identity.map(0x0A, 0x80, 0xF0));
        assertEquals(0xFFFFFF, identity.map(255, 255, 255));
        assertEquals(0xF57F0F, parse(cube(true)).map(0x0A, 0x80, 0xF0));
    }

    @Test
    void readsOneDimensionalTablesAndDomains() throws IOException {
        assertEquals(0xFF0080, parse("LUT_1D_SIZE 2\n1 0 0\n0 1 1\n").map(0, 0, 128));
        LocketCubeLut wide = parse("LUT_1D_SIZE 2\nDOMAIN_MIN 0 0 0\nDOMAIN_MAX 2 2 2\n0 0 0\n1 1 1\n");
        assertEquals(0x808080, wide.map(255, 255, 255));
    }

    @Test
    void rejectsBrokenFiles() {
        for (String text : new String[] {
            "", "hello world", "LUT_3D_SIZE 2\n0 0 0\n", "LUT_3D_SIZE 500\n", "LUT_1D_SIZE 2\n0 0 0\n1 1\n",
            "LUT_1D_SIZE 2\n0 0 0\n1 1 NaN\n", "LUT_1D_SIZE 2\n0 0 0\n1 1 1\n1 1 1\n", "0 0 0\n",
            "LUT_1D_SIZE 2\nDOMAIN_MAX 0 0 0\n0 0 0\n1 1 1\n"
        }) {
            assertThrows(IOException.class, () -> parse(text), text);
        }
    }

    @Test
    void importedNamesAreSafeFileNames() {
        assertEquals("Teal Orange", LocketLutStore.safeName("Teal_Orange.cube".replace('_', ' ')));
        assertEquals("etc passwd", LocketLutStore.safeName("../../etc/passwd.CUBE"));
        assertEquals("LUT", LocketLutStore.safeName("///"));
        assertEquals("LUT", LocketLutStore.safeName(null));
        assertEquals("Phim ấm", LocketLutStore.safeName("Phim ấm.cube"));
    }

    @Test
    void monochromeStylesAreGreyAndOrderedByContrast() {
        int previousRange = 0;
        for (String id : new String[] {"soft_gray", "mono", "noir"}) {
            LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor(id);
            assertEquals(id, preset.id);
            double[] tinted = LocketFilmStyle.gradePixel(preset, 220, 90, 40);
            assertEquals(tinted[0], tinted[1], 1e-6);
            assertEquals(tinted[1], tinted[2], 1e-6);
            int range = (int) (LocketFilmStyle.gradePixel(preset, 180, 180, 180)[0]
                    - LocketFilmStyle.gradePixel(preset, 70, 70, 70)[0]);
            assertTrue(range > previousRange, id);
            previousRange = range;
        }
    }

    @Test
    void mosaicAveragesTilesAndCoversTheEdges() {
        int[] pixels = new int[5 * 4];
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = 0xFF000000 | (i * 10);
        }
        LocketFilmProcessor.mosaicPixels(pixels, 5, 4, 2, null);
        assertEquals(pixels[0], pixels[6]);
        assertEquals(0xFF000000 | (0 + 10 + 50 + 60) / 4, pixels[0]);
        assertEquals(0xFF000000 | (40 + 90) / 2, pixels[4]);
        assertFalse(pixels[0] == pixels[2]);
    }

    @Test
    void retroPixelPresetsUseDistinctPalettes() {
        String[] ids = {"pixel_game_boy", "pixel_pastel", "pixel_pico8"};
        int[] expected = {0xFF306230, 0xFF47415E, 0xFF5F574F};
        for (int i = 0; i < ids.length; i++) {
            assertTrue(LocketFilmStyle.isValidId(ids[i]));
            LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor(ids[i]);
            assertEquals("Special", preset.category);
            assertTrue(preset.pixelTiles > 0);
            int[] pixel = {0xFF555555};
            LocketFilmProcessor.mosaicPixels(pixel, 1, 1, preset.pixelTiles, preset.pixelPalette);
            assertEquals(expected[i], pixel[0], ids[i]);
        }
    }

    @Test
    void pixelArtQuantizesAveragedTilesAndPreservesEdgeTransparency() {
        int[] pixels = {
                0xFF000000, 0xFFFFFFFF, 0xFF29ADFF,
                0xFFFFFFFF, 0xFF000000, 0x00000000,
        };
        int[] palette = LocketFilmStyle.presetFor("pixel_pico8").pixelPalette;

        LocketFilmProcessor.mosaicPixels(pixels, 3, 2, 1, palette);

        assertArrayEquals(new int[] {
                0xFF83769C, 0xFF83769C, 0x7F29ADFF,
                0xFF83769C, 0xFF83769C, 0x7F29ADFF,
        }, pixels);
    }

    @Test
    void emptyPixelPaletteFallsBackWithoutCrashing() {
        LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor("pixel_game_boy");
        int[] originalPalette = preset.pixelPalette;
        preset.pixelPalette = new int[0];
        try {
            assertDoesNotThrow(() -> LocketFilmProcessor.applyToPixelPacked(
                    preset, 0x12, 0x34, 0x56, 0, 0, 1, 1, new double[3]));
            int[] pixels = {0xFF123456};
            LocketFilmProcessor.mosaicPixels(pixels, 1, 1, 1, preset.pixelPalette);
            assertEquals(0xFF123456, pixels[0]);
        } finally {
            preset.pixelPalette = originalPalette;
        }
    }

    @Test
    void unknownImportedStyleFallsBackToOriginal() {
        assertFalse(LocketFilmStyle.isValidId("lut_gone"));
        assertEquals("original", LocketFilmStyle.presetFor("lut_gone").id);
    }
}
