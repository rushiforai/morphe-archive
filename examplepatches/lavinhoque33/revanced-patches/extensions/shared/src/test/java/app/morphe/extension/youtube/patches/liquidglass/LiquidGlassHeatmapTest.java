/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.liquidglass;

import static org.junit.Assert.assertArrayEquals;

import android.graphics.Path;
import android.graphics.RectF;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, instrumentedPackages = "heatmap.glass.fixture")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LiquidGlassHeatmapTest {
    @Test
    public void clippedChapterUsesThePeakNotTheClosingBaselineInEitherDirection() throws Exception {
        LiquidGlassTestApp.install();
        RectF chapter = new RectF(10, 0, 30, 40);
        float[] heights = new float[5];
        for (boolean reversed : new boolean[]{false, true}) {
            Path graph = new Path();
            graph.moveTo(reversed ? 40 : 0, 20);
            graph.lineTo(20, 0);
            graph.lineTo(reversed ? 0 : 40, 20);
            graph.lineTo(reversed ? 0 : 40, 40);
            graph.lineTo(reversed ? 40 : 0, 40);
            graph.close();

            LiquidGlassHeatmap.sampleCurve(graph, chapter, heights);
            assertArrayEquals(new float[]{10, 5, 0, 5, 10}, heights, 0.001f);
        }
    }
}
