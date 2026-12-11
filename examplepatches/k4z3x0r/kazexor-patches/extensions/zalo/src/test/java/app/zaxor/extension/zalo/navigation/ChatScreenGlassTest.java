package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;

public class ChatScreenGlassTest {
    @Test
    public void legacySurfaceAndHairlineColorsStayStable() {
        assertEquals(0xC4161A22, ChatScreenGlass.resolveSurfaceColor(true, true));
        assertEquals(0xD912161E, ChatScreenGlass.resolveSurfaceColor(true, false));
        assertEquals(0xCCF7F9FC, ChatScreenGlass.resolveSurfaceColor(false, true));
        assertEquals(0xE2FFFFFF, ChatScreenGlass.resolveSurfaceColor(false, false));
        assertEquals(0x2EFFFFFF, ChatScreenGlass.resolveHairlineColor(true, true));
        assertEquals(0x20FFFFFF, ChatScreenGlass.resolveHairlineColor(true, false));
        assertEquals(0x24000000, ChatScreenGlass.resolveHairlineColor(false, true));
        assertEquals(0x16000000, ChatScreenGlass.resolveHairlineColor(false, false));
    }

    @Test
    public void glassConfigScalesSurfaceAlphaMonotonicallyAndSoftBlurStaysMoreTranslucent() {
        GlassConfig clear = GlassConfig.defaults();
        clear.applyPreset(GlassConfig.PRESET_CLEAR);
        GlassConfig frosted = GlassConfig.defaults();
        frosted.applyPreset(GlassConfig.PRESET_FROSTED);

        int clearDarkAlpha = (ChatScreenGlass.resolveSurfaceColor(true, false, clear) >>> 24) & 0xFF;
        int frostedDarkAlpha = (ChatScreenGlass.resolveSurfaceColor(true, false, frosted) >>> 24) & 0xFF;
        int softDarkAlpha = (ChatScreenGlass.resolveSurfaceColor(true, true, frosted) >>> 24) & 0xFF;

        assertTrue("Frosted preset should have higher surface opacity than Clear", frostedDarkAlpha > clearDarkAlpha);
        assertTrue("Soft Blur should be more translucent than standard Frosted", softDarkAlpha < frostedDarkAlpha);
        assertTrue("Alpha must remain legible >= 0x9E", clearDarkAlpha >= 0x9E);

        int clearLightAlpha = (ChatScreenGlass.resolveSurfaceColor(false, false, clear) >>> 24) & 0xFF;
        int frostedLightAlpha = (ChatScreenGlass.resolveSurfaceColor(false, false, frosted) >>> 24) & 0xFF;
        assertTrue(frostedLightAlpha > clearLightAlpha);
    }

    @Test
    public void windowBlurRadiusAndSpecularHighlightsRespectBounds() {
        GlassConfig zeroBlur = GlassConfig.defaults();
        zeroBlur.blurDp = 0;
        GlassConfig maxBlur = GlassConfig.defaults();
        maxBlur.blurDp = GlassConfig.MAX_BLUR_DP;

        int rMin = ChatScreenGlass.resolveWindowBlurRadiusDp(zeroBlur, false);
        int rSoft = ChatScreenGlass.resolveWindowBlurRadiusDp(zeroBlur, true);
        int rMax = ChatScreenGlass.resolveWindowBlurRadiusDp(maxBlur, true);

        assertTrue(rMin >= 10 && rMin <= 28);
        assertTrue(rSoft > rMin);
        assertEquals(28, rMax);

        assertTrue(((ChatScreenGlass.resolveSpecularTopColor(false, true) >>> 24) & 0xFF)
            > ((ChatScreenGlass.resolveSpecularTopColor(false, false) >>> 24) & 0xFF));
        assertTrue(((ChatScreenGlass.resolveSpecularTopColor(true, true) >>> 24) & 0xFF)
            > ((ChatScreenGlass.resolveSpecularTopColor(true, false) >>> 24) & 0xFF));
    }

    @Test
    public void composerPillBoundsSeparateInputFromCircularSideButtons() {
        int[] bounds = ChatScreenGlass.computeComposerPillBounds(60, 1020, 108, 12);
        assertEquals(60 + 54 + 12 + 3, bounds[0]);
        assertEquals(1020 - 54 - 12 - 3, bounds[1]);
        assertTrue(bounds[1] > bounds[0]);

        int[] collapsed = ChatScreenGlass.computeComposerPillBounds(100, 120, 108, 12);
        assertEquals(collapsed[0], collapsed[1]);
    }

    @Test
    public void headerTitleStartInsetClearsLeftGlassBorderAndCapsSafely() {
        // Title overlapping left border (pillLeft=159, title starts at 156, minInset=42px -> needs +45px)
        assertEquals(45, ChatScreenGlass.computeHeaderTitleExtraStartPx(159, 156, 42, 72));
        // Title flush with border (pillLeft=159, title at 159 -> needs +42px)
        assertEquals(42, ChatScreenGlass.computeHeaderTitleExtraStartPx(159, 159, 42, 72));
        // Title already comfortably inside capsule -> 0 extra padding
        assertEquals(0, ChatScreenGlass.computeHeaderTitleExtraStartPx(159, 205, 42, 72));
        // Extreme negative offset still capped by maxExtraPx so narrow headers keep title room
        assertEquals(72, ChatScreenGlass.computeHeaderTitleExtraStartPx(200, 100, 42, 72));
    }

    @Test
    public void rightmostHeaderActionBeatsIntermediateTrailingPlaceholder() {
        // Simulates My Documents chat header (width=1080): back(40), trailing slot(580), search(720), check(840), menu(960)
        int[] lefts = new int[] { 40, 580, 720, 840, 960 };
        int[] widths = new int[] { 96, 96, 96, 96, 96 };
        assertEquals(4, ChatScreenGlass.selectRightmostActionIndex(lefts, widths, 0, 1080));

        // Ignores zero-width hidden buttons and left-half views
        assertEquals(1, ChatScreenGlass.selectRightmostActionIndex(
            new int[] { 40, 880, 960 }, new int[] { 96, 96, 0 }, 0, 1080));
        assertEquals(-1, ChatScreenGlass.selectRightmostActionIndex(
            new int[] { 40, 200 }, new int[] { 96, 120 }, 0, 1080));
    }
}
