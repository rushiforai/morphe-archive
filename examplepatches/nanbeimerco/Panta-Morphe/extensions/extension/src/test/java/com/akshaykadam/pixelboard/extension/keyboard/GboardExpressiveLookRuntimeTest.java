package com.akshaykadam.pixelboard.extension.keyboard;

import org.junit.Assert;
import org.junit.Test;

public class GboardExpressiveLookRuntimeTest {

    @Test
    public void sunburstPeaksTouchTheRadius() {
        Assert.assertEquals(50f, GboardExpressiveLookRuntime.sunburstRadius(50f, 0), 0.001f);
        Assert.assertEquals(50f, GboardExpressiveLookRuntime.sunburstRadius(
                50f, 2 * Math.PI / GboardExpressiveLookRuntime.SUNBURST_WAVES), 0.001f);
    }

    @Test
    public void sunburstValleysAreGentle() {
        double valley = Math.PI / GboardExpressiveLookRuntime.SUNBURST_WAVES;
        float expected = 50f * (1 - 2 * GboardExpressiveLookRuntime.SUNBURST_DEPTH);
        Assert.assertEquals(expected, GboardExpressiveLookRuntime.sunburstRadius(50f, valley), 0.001f);
        Assert.assertTrue(expected > 45f);
    }

    @Test
    public void activeToolbarKeysMorphIntoFourLeafClover() {
        // Gboard marks the open menu key and the dictating mic key as activated.
        Assert.assertEquals(1f, GboardExpressiveLookRuntime.sunburstTargetCloverWeight(true), 0.0001f);
        Assert.assertEquals(0f, GboardExpressiveLookRuntime.sunburstTargetCloverWeight(false), 0.0001f);
        Assert.assertEquals(1f, GboardExpressiveLookRuntime.sunburstTargetScale(false, true), 0.0001f);
        Assert.assertEquals(50f,
                GboardExpressiveLookRuntime.cloverRadius(50f, Math.PI / 4, GboardExpressiveLookRuntime.CLOVER_DEPTH),
                0.001f);
        Assert.assertTrue(
                GboardExpressiveLookRuntime.cloverRadius(50f, 0, GboardExpressiveLookRuntime.CLOVER_DEPTH) < 45f);
    }

    @Test
    public void restingToolbarKeysStaySunbursts() {
        Assert.assertEquals(GboardExpressiveLookRuntime.SUNBURST_DEPTH,
                GboardExpressiveLookRuntime.sunburstTargetDepth(false, false), 0.0001f);
        Assert.assertEquals(1f, GboardExpressiveLookRuntime.sunburstTargetScale(false, false), 0.0001f);
    }

    @Test
    public void pressingSquishesTheShapeAndSoftensItTowardACircle() {
        float pressedDepth = GboardExpressiveLookRuntime.sunburstTargetDepth(true, false);
        Assert.assertTrue(pressedDepth > 0f);
        Assert.assertTrue(pressedDepth < GboardExpressiveLookRuntime.SUNBURST_DEPTH);
        Assert.assertTrue(GboardExpressiveLookRuntime.sunburstTargetScale(true, false) < 1f);
        Assert.assertTrue(GboardExpressiveLookRuntime.sunburstTargetScale(true, true) < 1f);
    }

    @Test
    public void flatDepthDrawsAPerfectCircle() {
        for (int i = 0; i < 24; i++) {
            double theta = 2 * Math.PI * i / 24;
            Assert.assertEquals(50f, GboardExpressiveLookRuntime.sunburstRadius(50f, theta, 0f), 0.001f);
        }
    }

    @Test
    public void toolbarTopSpacingOnlyAppliesToTheSunburstToolbarRow() {
        int spacing = GboardExpressiveLookRuntime.TOOLBAR_TOP_SPACING_DP;
        Assert.assertEquals(spacing, GboardExpressiveLookRuntime.toolbarTopSpacingDp(true, true));
        // Non-English candidate strips reuse the header without sunburst buttons and must keep the same top spacing.
        Assert.assertEquals(spacing, GboardExpressiveLookRuntime.toolbarTopSpacingDp(true, false, true));
        // Emoji / GIF headers reuse the same holder with neither sunburst keys nor candidates.
        Assert.assertEquals(0, GboardExpressiveLookRuntime.toolbarTopSpacingDp(true, false));
        Assert.assertEquals(0, GboardExpressiveLookRuntime.toolbarTopSpacingDp(true, false, false));
        // Emoji row shown above the toolbar.
        Assert.assertEquals(0, GboardExpressiveLookRuntime.toolbarTopSpacingDp(false, true));
        Assert.assertEquals(0, GboardExpressiveLookRuntime.toolbarTopSpacingDp(false, false, true));
    }

    @Test
    public void toolbarSideSpacingAndIconScaleApplyToSunburstToolbar() {
        Assert.assertEquals(
                GboardExpressiveLookRuntime.TOOLBAR_SIDE_SPACING_DP,
                GboardExpressiveLookRuntime.toolbarSideSpacingDp(true));
        Assert.assertEquals(0, GboardExpressiveLookRuntime.toolbarSideSpacingDp(false));
        Assert.assertTrue(GboardExpressiveLookRuntime.TOOLBAR_ACCESS_POINT_ICON_SCALE > 1.0f);
    }

    @Test
    public void keyboardEntranceSlideSkipsViewsGboardHasTransformed() {
        Assert.assertTrue(GboardExpressiveLookRuntime.canSlideKeyboardEntrance(1f, 1f, 0f, 0f));
        // One-handed mode shrinks and shifts the keyboard view.
        Assert.assertFalse(GboardExpressiveLookRuntime.canSlideKeyboardEntrance(0.8f, 0.8f, 0f, 0f));
        Assert.assertFalse(GboardExpressiveLookRuntime.canSlideKeyboardEntrance(1f, 1f, 120f, 0f));
        Assert.assertFalse(GboardExpressiveLookRuntime.canSlideKeyboardEntrance(1f, 1f, 0f, 40f));
    }

    @Test
    public void headerSunburstIsFifteenPercentWiderAndFitsInsideTheKey() {
        Assert.assertEquals(36.8f, GboardExpressiveLookRuntime.sunburstDiameter(40, 1f, false), 0.001f);
        Assert.assertEquals(32f, GboardExpressiveLookRuntime.sunburstDiameter(40, 1f, true), 0.001f);
    }

    @Test
    public void headerSunburstStopsGrowingAboveTheStockCircleSize() {
        Assert.assertEquals(39.1f, GboardExpressiveLookRuntime.sunburstDiameter(60, 1f, false), 0.001f);
        Assert.assertEquals(78.2f, GboardExpressiveLookRuntime.sunburstDiameter(120, 2f, false), 0.001f);
        Assert.assertEquals(48f, GboardExpressiveLookRuntime.sunburstDiameter(60, 1f, true), 0.001f);
    }

    @Test
    public void extraSideSpacingDoesNotOverIndentWideOrFoldableToolbars() {
        // Narrow phone with no built-in edge inset receives the full side spacing.
        Assert.assertEquals(36, GboardExpressiveLookRuntime.computeExtraSideSpacing(36, 0, 0));
        // Partial inset receives only the remaining difference.
        Assert.assertEquals(20, GboardExpressiveLookRuntime.computeExtraSideSpacing(36, 16, 24));
        // Foldable / wide layout already inset beyond the target receives zero extra padding.
        Assert.assertEquals(0, GboardExpressiveLookRuntime.computeExtraSideSpacing(36, 48, 48));
    }

    @Test
    public void sunburstGeometryCentersOnIconAndRespectsAsymmetricPadding() {
        // Asymmetric paddingEnd on a header key (like key_pos_header_access_points_menu).
        float[] padded = GboardExpressiveLookRuntime.computeSunburstGeometry(
                72, 48, 0, 0, 24, 0, Float.NaN, Float.NaN, 1f, false);
        Assert.assertEquals(24f, padded[0], 0.001f);
        Assert.assertEquals(24f, padded[1], 0.001f);
        Assert.assertEquals(19.55f, padded[2], 0.001f);

        // Explicit icon center inside a wide foldable SoftKeyView aligns exactly with the icon.
        float[] iconCentered = GboardExpressiveLookRuntime.computeSunburstGeometry(
                84, 48, 0, 0, 20, 0, 26f, 24f, 1f, false);
        Assert.assertEquals(26f, iconCentered[0], 0.001f);
        Assert.assertEquals(24f, iconCentered[1], 0.001f);
        Assert.assertEquals(19.55f, iconCentered[2], 0.001f);

        // Clamps radius when icon sits near an edge so the sunburst never clips.
        float[] clamped = GboardExpressiveLookRuntime.computeSunburstGeometry(
                60, 48, 0, 0, 0, 0, 14f, 24f, 1f, false);
        Assert.assertEquals(14f, clamped[0], 0.001f);
        Assert.assertEquals(14f, clamped[2], 0.001f);
    }
}
