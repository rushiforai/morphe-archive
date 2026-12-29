package app.voidhack.extension.applemusic.glass;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GlassPyramidLayoutTest {
    private final GlassPyramidLayout layout = new GlassPyramidLayout();

    @Test public void sixExactHalfResolutionTilesFitWithoutOverlap() {
        assertTrue(layout.update(1289, 477, 40f));
        assertEquals(6, layout.count);
        assertTrue(layout.width >= 1289 && layout.height >= 477);
        int width = layout.width;
        int height = layout.height;
        for (int tile = 0; tile < layout.count * 4; tile += 4) {
            assertEquals(0, width % 2);
            assertEquals(0, height % 2);
            width /= 2;
            height /= 2;
            float[] tiles = layout.tiles;
            assertEquals(width, tiles[tile + 2], 0f);
            assertEquals(height, tiles[tile + 3], 0f);
            assertTrue(tiles[tile] >= 0 && tiles[tile] + width <= layout.atlasWidth());
            assertTrue(tiles[tile + 1] >= 0 && tiles[tile + 1] + height <= layout.atlasHeight());
            for (int prior = 0; prior < tile; prior += 4) {
                assertTrue(tiles[tile] >= tiles[prior] + tiles[prior + 2]
                        || tiles[tile + 1] >= tiles[prior + 1] + tiles[prior + 3]);
            }
        }
    }

    @Test public void compactCropOnlyRemovesSolidGuttersAndPreservesSampleGrid() {
        layout.update(1310, 484, 32f);
        layout.crop(115f, 0f, 0, layout.height);
        int fullWidth = layout.inputWidth();
        float[] fullTiles = layout.tiles.clone();
        assertTrue(layout.crop(115f, 0f, 1080, 356f));
        assertTrue(layout.inputWidth() < fullWidth);
        assertTrue(layout.trim <= 113 && layout.trim + layout.inputWidth() >= 1197);
        assertTrue(layout.inputWidth() >= fullWidth / 2);
        assertEquals(0, layout.trim % 2);
        assertTrue(layout.inputHeight < layout.height && layout.inputHeight >= 358);
        assertEquals(0, layout.inputHeight % 2);
        assertArrayEquals(fullTiles, layout.tiles, 0f);
        assertFalse(layout.crop(116f, 0f, 1080, 355f));
        assertTrue(layout.crop(-1f, 0f, 1080, layout.height));
        assertEquals(fullWidth, layout.inputWidth());
        assertEquals(layout.height, layout.inputHeight);
    }

    @Test public void scrollingSourceDamageReachesTheFirstChangedHalfResolutionTexel() {
        layout.update(1100 + 320, 120 + 320, 32f);
        layout.crop(110f, -380f, 0, layout.height);
        assertTrue(110 - layout.trim - layout.tileLeft <= 55);
        assertTrue(110 + 1200 - layout.trim - layout.tileLeft >= layout.atlasWidth());
        assertTrue(layout.tileLeft >= 0 && layout.tileLeft + layout.tiles[2] <= layout.inputWidth());
        assertEquals(0, layout.tileTop);
        assertTrue(layout.crop(111f, 73f, 0, layout.height));
        assertTrue(111 - layout.tileLeft <= 55);
        assertTrue(73 - layout.tileTop <= layout.tiles[5]);
        assertTrue(layout.tileTop + layout.tiles[3] <= layout.inputHeight);
        assertTrue(layout.crop(110f, -380f, 1200, 356f));
        assertTrue(110 - layout.trim - layout.tileLeft <= 55);
        assertEquals(0, layout.tileLeft);
    }

    @Test public void rowMotionKeepsTheSameMipLayoutUntilTheLodChanges() {
        CompactBarLayout row = new CompactBarLayout(974, 126, 37, 18, true);
        GlassAppearance appearance = new GlassAppearance(50, 50);
        for (int step = 0; step <= 100; step++) {
            row.update(step / 100f, 165);
            float radius = appearance.maxRadius(Math.min(row.miniWidth, 146) / 2.625f, 2.625f / 2);
            int screenX = 53 + row.left;
            assertEquals(step == 0, layout.update(row.width + 336, 482, radius));
            assertEquals(step == 0, layout.crop(168 + row.left - screenX, 0f, 1080, layout.height));
        }
        assertTrue(layout.update(1310, 482, 0f));
        assertEquals(2, layout.count);
    }
}
