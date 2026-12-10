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
    }

    @Test
    public void compactFloatingDockWidthUses75PercentClampedToSideMargins() {
        // 1080px screen, 48px side margins -> 75% = 810px (well within 1080 - 96 = 984px)
        assertEquals(810, LiquidGlassNav.computeDockWidth(1080, 48));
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
}
