package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;

public class GlassConfigTest {
    @Test
    public void defaultsReproduceTheTunedIos27RcLook() {
        GlassConfig config = GlassConfig.defaults();
        assertEquals(8, config.blurDp);
        assertEquals(24, config.refractDp);
        assertEquals(80, config.tintLight);
        assertEquals(28, config.tintDark);
        assertEquals(100, config.dispersion);
        assertEquals(0x48, config.tintAlpha(true));
        assertEquals(0x60, config.tintAlpha(false));
        assertEquals(0.5f, config.dispersionValue(), 1e-6f);
        assertTrue(config.drop && config.drag && config.press);
        assertEquals(GlassConfig.PRESET_IOS27_RC, config.preset());
        assertEquals("iOS 27.3 RC", LiquidGlassDialog.styleName(config, true));
        assertEquals("iOS 27.3 RC", LiquidGlassDialog.styleName(config, false));
    }

    @Test
    public void tintPercentMapsToRoundedAlpha() {
        GlassConfig config = GlassConfig.defaults();
        config.tintLight = 65;
        config.tintDark = 0;
        assertEquals(166, config.tintAlpha(false));
        assertEquals(0, config.tintAlpha(true));
        config.tintDark = 80;
        assertEquals(204, config.tintAlpha(true));
    }

    @Test
    public void presetsMatchOnlyOnAllLookValues() {
        GlassConfig config = GlassConfig.defaults();
        config.applyPreset(GlassConfig.PRESET_BALANCED);
        assertEquals(GlassConfig.PRESET_BALANCED, config.preset());
        assertEquals(2, config.blurDp);
        assertEquals(14, config.refractDp);
        assertEquals(0.22f, config.dispersionValue(), 1e-6f);

        config.applyPreset(GlassConfig.PRESET_FROSTED);
        assertEquals(GlassConfig.PRESET_FROSTED, config.preset());
        config.drop = false;
        assertEquals("switches are not part of a style", GlassConfig.PRESET_FROSTED, config.preset());
        config.dispersion = 16;
        assertEquals(-1, config.preset());
        config.applyPreset(GlassConfig.PRESET_CLEAR);
        assertEquals(GlassConfig.PRESET_CLEAR, config.preset());
        assertEquals(0.3f, config.dispersionValue(), 1e-6f);

        config.applyPreset(GlassConfig.PRESET_IOS26_FLOATING);
        assertEquals(GlassConfig.PRESET_IOS26_FLOATING, config.preset());
        assertEquals(3, config.blurDp);
        assertEquals(20, config.refractDp);
        assertEquals(44, config.tintLight);
        assertEquals(24, config.tintDark);
        assertEquals(85, config.dispersion);
        assertEquals("iOS 26 Nổi", LiquidGlassDialog.styleName(config, true));
        assertEquals("iOS 26 Float", LiquidGlassDialog.styleName(config, false));
    }

    @Test
    public void compactFloatingDockWidthUses75PercentClampedToSideMargins() {
        // 1080px screen, 48px side margins -> 75% = 810px (well within 1080 - 96 = 984px)
        assertEquals(810, LiquidGlassNav.computeDockWidth(1080, 48));
        // Full-Bleed iOS 26 mode expands gracefully to 84% (907px) while staying clamped to side margins
        assertEquals(907, LiquidGlassNav.computeDockWidth(1080, 48, true));
        assertEquals(40, LiquidGlassNav.computeDockWidth(200, 80, true));
        assertEquals(0x96FFFFFF, LiquidGlassNav.resolveFullBleedRimStroke(true));
        assertEquals(0xCCFFFFFF, LiquidGlassNav.resolveFullBleedRimStroke(false));
        // Narrow container where 75% exceeds available - 2*sideMargin
        assertEquals(40, LiquidGlassNav.computeDockWidth(200, 80));
        // Degenerate zero-width fallback -> MATCH_PARENT (-1)
        assertEquals(-1, LiquidGlassNav.computeDockWidth(0, 48));
        assertEquals(-1, LiquidGlassNav.computeDockWidth(80, 48));
    }

    @Test
    public void backdropOffsetYClampsForFloatingSearchAndNearestSourceEdge() {
        // Unclamped passes through negative offsets unchanged
        assertEquals(-120f, LiquidGlassView.computeBackdropOffsetY(-120f, false, false, 2000, 120), 0f);
        // sampleBelowSource clamps negative offset (ActionBar above pager) to top edge 0f
        assertEquals(0f, LiquidGlassView.computeBackdropOffsetY(-120f, false, true, 2000, 120), 0f);
        assertEquals(450f, LiquidGlassView.computeBackdropOffsetY(450f, false, true, 2000, 120), 0f);
        // sampleNearestSourceEdge clamps both top (< 0) and bottom (> sourceHeight - glassHeight)
        assertEquals(0f, LiquidGlassView.computeBackdropOffsetY(-64f, true, false, 2000, 140), 0f);
        assertEquals(1860f, LiquidGlassView.computeBackdropOffsetY(1990f, true, false, 2000, 140), 0f);
        assertEquals(500f, LiquidGlassView.computeBackdropOffsetY(500f, true, false, 2000, 140), 0f);
    }

    @Test
    public void compactDockDropCentersOnEqualIconSlotsAndCapsWidthAcrossTabCounts() {
        // 4-tab dock (294dp @ 3x = 882px, padX=18px, maxDropW=168px = 56dp):
        // Equal slotWidth = 220.5px; tab 0 icon center = 110.25px -> drop [26.25, 194.25], width=168px (56dp)
        float[] fourTab0 = GlassTabIndicator.computeCompactDropBounds(0f, 882f, 4, 0f, 18f, 168f);
        assertEquals(168f, fourTab0[1], 0.01f);
        assertEquals(110.25f, fourTab0[0] + fourTab0[1] / 2f, 0.01f);
        assertEquals(26.25f, fourTab0[0], 0.01f);

        // 5-tab dock (882px / 5 = 176.4px; 176.4 - 36 = 140.4px < 168px cap -> shrinks cleanly)
        float[] fiveTab2 = GlassTabIndicator.computeCompactDropBounds(0f, 882f, 5, 2f, 18f, 168f);
        assertEquals(140.4f, fiveTab2[1], 0.01f);
        assertEquals(2.5f * 176.4f, fiveTab2[0] + fiveTab2[1] / 2f, 0.01f);

        // 2-tab dock (882px / 2 = 441px -> capped strictly at 168px, never bloats!)
        float[] twoTab1 = GlassTabIndicator.computeCompactDropBounds(0f, 882f, 2, 1f, 18f, 168f);
        assertEquals(168f, twoTab1[1], 0.01f);
        assertEquals(1.5f * 441f, twoTab1[0] + twoTab1[1] / 2f, 0.01f);

        // Weighted Zalo CustomMainTab widths (1.7x selected tab 0 vs 1x others) resolve to exact slot 0.0
        assertEquals(0f, GlassTabIndicator.resolveWeightedSlotPosition(new int[] { 319, 188, 188, 187 }, 2), 0.01f);
        assertEquals(2f, GlassTabIndicator.resolveWeightedSlotPosition(new int[] { 188, 188, 319, 187 }, 0), 0.01f);
        // Mid-transition between tab 0 and tab 1 interpolates smoothly to 0.5
        assertEquals(0.5f, GlassTabIndicator.resolveWeightedSlotPosition(new int[] { 253, 253, 188, 188 }, 0), 0.01f);
        // Equal widths fall back cleanly to pager item
        assertEquals(3f, GlassTabIndicator.resolveWeightedSlotPosition(new int[] { 220, 220, 220, 220 }, 3), 0.01f);

        // Vertical inset stays concentric: 52dp (156px) -> 21px (7dp) => 38dp height; 46dp (138px) -> 19.32px
        assertEquals(21f, GlassTabIndicator.resolveEffectivePadY(21f, 156), 0.01f);
        assertEquals(138f * GlassTabIndicator.MAX_PAD_Y_RATIO, GlassTabIndicator.resolveEffectivePadY(21f, 138), 0.01f);

        // Equal-slot hit-testing maps finger X onto the exact icon slot
        assertEquals(0, GlassTabIndicator.resolveEqualSlotTabIndex(10f, 882f, 4));
        assertEquals(1, GlassTabIndicator.resolveEqualSlotTabIndex(240f, 882f, 4));
        assertEquals(3, GlassTabIndicator.resolveEqualSlotTabIndex(900f, 882f, 4));
    }

    @Test
    public void dockNotificationBadgeSizesAndAnchorCenterStayBalancedInsideDock() {
        float density = 3f;
        // 1-char ("N", "5"): exact 16x16dp circle (48x48px @ 3x)
        int[] oneChar = GlassTabIndicator.computeDockBadgeSizePx("N", density);
        assertEquals(48, oneChar[0]);
        assertEquals(48, oneChar[1]);
        // 2-char ("5+"): balanced 19x16dp pill (57x48px @ 3x)
        int[] twoChar = GlassTabIndicator.computeDockBadgeSizePx("5+", density);
        assertEquals(57, twoChar[0]);
        assertEquals(48, twoChar[1]);
        // 3-char ("99+"): compact 23x16dp pill (69x48px @ 3x)
        int[] threeChar = GlassTabIndicator.computeDockBadgeSizePx("99+", density);
        assertEquals(69, threeChar[0]);
        assertEquals(48, threeChar[1]);

        // Anchor center hugs icon upper-right shoulder and clamps safely inside dock [100..900, 1800..1956]
        float[] anchored = GlassTabIndicator.computeDockBadgeCenter(
            210f, 1840f, twoChar[0], twoChar[1], 100f, 1800f, 900f, 1956f, density);
        assertEquals(210f - 4.5f, anchored[0], 0.01f);
        assertEquals(1840f + 6.0f, anchored[1], 0.01f);

        // Near top edge of dock -> clamped with >= 3dp top clearance so badge never clips
        float[] clampedTop = GlassTabIndicator.computeDockBadgeCenter(
            210f, 1800f, twoChar[0], twoChar[1], 100f, 1800f, 900f, 1956f, density);
        assertEquals(1800f + 24f + 9f, clampedTop[1], 0.01f);
    }

    @Test
    public void crystalDockOpticsPreserveClearSeeThroughBlurAndLowAlphaTint() {
        // Default 8dp slider maps to ultra-clear 1.60dp optical mist (<=1.8dp cap, 0 stays 0)
        assertEquals(0f, LiquidGlassNav.resolveDockBlurDp(0), 0.001f);
        assertEquals(1.60f, LiquidGlassNav.resolveDockBlurDp(8), 0.01f);
        assertEquals(1.8f, LiquidGlassNav.resolveDockBlurDp(16), 0.001f);

        // Edge refraction bends light gracefully along outer sapphire bevel without erasing text
        assertEquals(0f, LiquidGlassNav.resolveDockRefractDp(0), 0.001f);
        assertEquals(12.0f, LiquidGlassNav.resolveDockRefractDp(24), 0.01f);
        assertEquals(13.5f, LiquidGlassNav.resolveDockRefractDp(40), 0.001f);

        // Dispersion stays refined diamond-prism glint (<=0.14f, zero neon color smear)
        assertEquals(0f, LiquidGlassNav.resolveDockDispersion(0f), 0.001f);
        assertEquals(0.13f, LiquidGlassNav.resolveDockDispersion(0.5f), 0.001f);
        assertEquals(0.14f, LiquidGlassNav.resolveDockDispersion(1.0f), 0.001f);

        // Dark mode stays ultra-transparent deep crystal obsidian (alpha <= 0x20 = ~12.5%)
        int darkTint = LiquidGlassNav.resolveDockTintArgb(true, 0x48);
        int darkAlpha = (darkTint >>> 24) & 0xFF;
        assertTrue("Dark dock tint must stay crystal-transparent (<= 0x20), got " + darkAlpha,
            darkAlpha >= 0x0C && darkAlpha <= 0x20);
        assertEquals(0x00090D14, darkTint & 0x00FFFFFF);

        // Light mode stays ultra-clear see-through crystal glass (alpha <= 0x2A = ~16%)
        int lightTint = LiquidGlassNav.resolveDockTintArgb(false, 0x60);
        int lightAlpha = (lightTint >>> 24) & 0xFF;
        assertTrue("Light dock tint must stay ultra-clear glass (<= 0x2A), got " + lightAlpha,
            lightAlpha >= 0x14 && lightAlpha <= 0x2A);
        assertEquals(0x00FFFFFF, lightTint & 0x00FFFFFF);
    }

    @Test
    public void unifiedCrystalSurfaceOpticsMatchDockClarityWhilePreservingTextContrast() {
        assertEquals(0f, LiquidGlassNav.resolveSurfaceCrystalBlurDp(0), 0.001f);
        assertEquals(3.36f, LiquidGlassNav.resolveSurfaceCrystalBlurDp(8), 0.01f);
        assertEquals(3.4f, LiquidGlassNav.resolveSurfaceCrystalBlurDp(16), 0.001f);

        assertEquals(0f, LiquidGlassNav.resolveSurfaceCrystalRefractDp(0), 0.001f);
        assertEquals(12.96f, LiquidGlassNav.resolveSurfaceCrystalRefractDp(24), 0.01f);
        assertEquals(14.5f, LiquidGlassNav.resolveSurfaceCrystalRefractDp(40), 0.001f);

        assertEquals(0f, LiquidGlassNav.resolveSurfaceCrystalDispersion(0f), 0.001f);
        assertEquals(0.15f, LiquidGlassNav.resolveSurfaceCrystalDispersion(0.5f), 0.001f);
        assertEquals(0.16f, LiquidGlassNav.resolveSurfaceCrystalDispersion(1.0f), 0.001f);

        int darkSurface = LiquidGlassNav.resolveSurfaceCrystalTintArgb(true, 0x48, false);
        int darkSurfaceA = (darkSurface >>> 24) & 0xFF;
        assertTrue("Dark crystal bar tint stays translucent [0x1C..0x36], got " + darkSurfaceA,
            darkSurfaceA >= 0x1C && darkSurfaceA <= 0x36);
        int lightSurface = LiquidGlassNav.resolveSurfaceCrystalTintArgb(false, 0x60, false);
        int lightSurfaceA = (lightSurface >>> 24) & 0xFF;
        assertTrue("Light crystal bar tint stays legible ice [0x32..0x54], got " + lightSurfaceA,
            lightSurfaceA >= 0x32 && lightSurfaceA <= 0x54);

        // Long-press popup overlay carries slightly stronger frosted opacity for dense menu rows
        int darkOverlayA = (LiquidGlassNav.resolveSurfaceCrystalTintArgb(true, 0x48, true) >>> 24) & 0xFF;
        int lightOverlayA = (LiquidGlassNav.resolveSurfaceCrystalTintArgb(false, 0x60, true) >>> 24) & 0xFF;
        assertTrue(darkOverlayA > darkSurfaceA && darkOverlayA <= 0x58);
        assertTrue(lightOverlayA > lightSurfaceA && lightOverlayA <= 0x78);
    }
}
