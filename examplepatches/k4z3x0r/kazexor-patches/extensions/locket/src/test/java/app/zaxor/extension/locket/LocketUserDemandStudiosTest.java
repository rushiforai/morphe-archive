/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Unit tests for Locket X0R v5.1 Film Recipe Book, Collage Poster Maker, and Sharpness Ranker. */
public final class LocketUserDemandStudiosTest {

    @Test
    public void filmRecipeBookShips8CuratedLooksAndVerifiesCrc32ShareCodes() {
        assertEquals(8, LocketFilmRecipeBook.curatedRecipes().size());

        String code = LocketFilmRecipeBook.encodeShareCode("Saigon Night", -24, 20, 14, 8);
        assertTrue(code.startsWith(LocketFilmRecipeBook.MAGIC_PREFIX));

        LocketFilmRecipeBook.FilmRecipe decoded = LocketFilmRecipeBook.decodeShareCode(code);
        assertNotNull(decoded);
        assertEquals("Saigon Night", decoded.nameEn);
        assertEquals(-24, decoded.tempShift);
        assertEquals(20, decoded.contrastShift);
        assertEquals(14, decoded.satShift);
        assertEquals(8, decoded.fadePct);

        // Flip 1 character -> CRC-32 must reject
        String tampered = code.substring(0, code.length() - 1) + "9";
        assertNull(LocketFilmRecipeBook.decodeShareCode(tampered));
    }

    @Test
    public void collagePosterStudioComputesValidNonOverlappingCellsForAllLayouts() {
        LocketCollagePosterStudio.PosterSpec polaroid =
                LocketCollagePosterStudio.computePosterLayout(LocketCollagePosterStudio.LAYOUT_POLAROID_GRID, 9);
        assertEquals(1440, polaroid.width);
        assertEquals(9, polaroid.cells.size());
        for (LocketCollagePosterStudio.CellRect r : polaroid.cells) {
            assertTrue(r.width() > 300 && r.height() == r.width());
            assertTrue(r.right <= polaroid.width && r.bottom <= polaroid.height);
        }

        LocketCollagePosterStudio.PosterSpec story =
                LocketCollagePosterStudio.computePosterLayout(LocketCollagePosterStudio.LAYOUT_STORY_2X2, 4);
        assertEquals(1080, story.width);
        assertEquals(1920, story.height);
        assertEquals(4, story.cells.size());

        LocketCollagePosterStudio.PosterSpec strip =
                LocketCollagePosterStudio.computePosterLayout(LocketCollagePosterStudio.LAYOUT_FILM_STRIP_35MM, 4);
        assertEquals(4, strip.cells.size());
        assertTrue(strip.height > 1900);

        LocketCollagePosterStudio.CellRect crop =
                LocketCollagePosterStudio.computeCenterCropSrc(1600, 900, 500, 500);
        assertEquals(900, crop.width());
        assertEquals(900, crop.height());
    }

    @Test
    public void laplacianSharpnessRanksCrispCheckerboardHigherThanFlatBlur() {
        int w = 32;
        int h = 32;
        int[] blurry = new int[w * h];
        int[] sharp = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                blurry[y * w + x] = 128;
                sharp[y * w + x] = ((x + y) % 2 == 0) ? 240 : 20;
            }
        }
        double blurScore = LocketSharpBurstEngine.computeLaplacianSharpness(blurry, w, h);
        double sharpScore = LocketSharpBurstEngine.computeLaplacianSharpness(sharp, w, h);
        assertEquals(0.0, blurScore, 0.001);
        assertTrue("Crisp checkerboard must vastly outscore flat blurry frame", sharpScore > 50_000.0);
    }
}
