/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import org.junit.Before;
import org.junit.Test;

import app.zaxor.extension.messenger.liquidglass.MessengerGlassStyle;
import app.zaxor.extension.messenger.liquidglass.MessengerLiquidGlassView;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class MessengerLiquidGlassTest {

    @Before
    public void setUp() {
        MessengerSettings.clearTestState();
        MessengerAppearanceWave3Helpers.clearTestState();
    }

    @Test
    public void ios27RcPresetIsDefaultAndAllFivePresetsResolveCleanly() {
        assertEquals(MessengerGlassStyle.STYLE_IOS27_RC, MessengerGlassStyle.normalizeStyle(null));
        assertEquals(MessengerGlassStyle.STYLE_IOS27_RC, MessengerGlassStyle.normalizeStyle("unknown"));
        assertEquals(5, MessengerGlassStyle.ALL_STYLES.length);

        MessengerGlassStyle.PresetSpec ios27 = MessengerGlassStyle.specFor(MessengerGlassStyle.STYLE_IOS27_RC);
        assertEquals(3, ios27.blurDp);
        assertEquals(26, ios27.refractDp);
        assertEquals(0x26, ios27.tintLightAlpha);
        assertEquals(0x20, ios27.tintDarkAlpha);
        assertEquals(0.55f, ios27.dispersion, 1e-6f);
        assertEquals(170f, ios27.saturation, 1e-6f);
        assertFalse(ios27.blurOnly);

        MessengerGlassStyle.PresetSpec soft = MessengerGlassStyle.specFor(MessengerGlassStyle.STYLE_SOFT_BLUR);
        assertTrue(soft.blurOnly);
        assertEquals(0, soft.refractDp);
        assertEquals(0f, soft.dispersion, 1e-6f);

        assertEquals("iOS 27.3 RC", MessengerGlassStyle.displayName(MessengerGlassStyle.STYLE_IOS27_RC, true));
        assertEquals("iOS 27.3 RC", MessengerGlassStyle.displayName(MessengerGlassStyle.STYLE_IOS27_RC, false));
        assertEquals("Trong suốt", MessengerGlassStyle.displayName(MessengerGlassStyle.STYLE_CLEAR, true));
        assertEquals("Clear", MessengerGlassStyle.displayName(MessengerGlassStyle.STYLE_CLEAR, false));
    }

    @Test
    public void opticalTintsMaintainTranslucentContrastInDarkAndLightThemes() {
        MessengerGlassStyle.PresetSpec ios27 = MessengerGlassStyle.specFor(MessengerGlassStyle.STYLE_IOS27_RC);
        int darkGlass = MessengerGlassStyle.resolveGlassTint(ios27, true);
        int lightGlass = MessengerGlassStyle.resolveGlassTint(ios27, false);
        assertNotEquals(darkGlass, lightGlass);
        assertEquals(0x20, (darkGlass >>> 24) & 0xFF);
        assertEquals(0x26, (lightGlass >>> 24) & 0xFF);

        int darkFlat = MessengerGlassStyle.resolveFlatTint(ios27, true);
        int lightFlat = MessengerGlassStyle.resolveFlatTint(ios27, false);
        assertTrue(((darkFlat >>> 24) & 0xFF) >= 0x58);
        assertTrue(((darkFlat >>> 24) & 0xFF) <= 0xA8);
        assertTrue(((lightFlat >>> 24) & 0xFF) >= 0x68);
        assertTrue(((lightFlat >>> 24) & 0xFF) <= 0xB8);

        int darkRim = MessengerGlassStyle.resolveHairline(ios27, true);
        int lightRim = MessengerGlassStyle.resolveHairline(ios27, false);
        assertTrue(((darkRim >>> 24) & 0xFF) >= 0x40);
        assertTrue(((lightRim >>> 24) & 0xFF) >= 0x35);
    }

    @Test
    public void compactFloatingDockWidthAndBackdropOffsetClampingWork() {
        // 1080px screen, 48px side margins -> 82% = 886px (within 1080 - 96 = 984px)
        assertEquals(886, MessengerGlassStyle.computeDockWidth(1080, 48));
        // Narrow container clamps to available - 2*sideMargin
        assertEquals(40, MessengerGlassStyle.computeDockWidth(200, 80));
        // Degenerate fallback -> MATCH_PARENT (-1)
        assertEquals(-1, MessengerGlassStyle.computeDockWidth(0, 48));

        // Backdrop offset clamping prevents black seams on chat headers/composers & top search bar
        assertEquals(-90f, MessengerLiquidGlassView.computeBackdropOffsetY(-90f, false, false, 2000, 120), 0f);
        assertEquals(0f, MessengerLiquidGlassView.computeBackdropOffsetY(-90f, false, true, 2000, 120), 0f);
        assertEquals(0f, MessengerLiquidGlassView.computeBackdropOffsetY(-64f, true, false, 2000, 140), 0f);
        assertEquals(1860f, MessengerLiquidGlassView.computeBackdropOffsetY(2100f, true, false, 2000, 140), 0f);
        assertEquals(420f, MessengerLiquidGlassView.computeBackdropOffsetY(420f, true, false, 2000, 140), 0f);
    }

    @Test
    public void messengerLiquidGlassSettingsAndSmoothPresetRoundTrip() {
        assertEquals(MessengerGlassStyle.STYLE_IOS27_RC, MessengerSettings.getLiquidGlassStyle());
        assertTrue(MessengerSettings.isGlassSearchBarEnabled());
        assertTrue(MessengerSettings.isGlassDockStretchEnabled());
        assertTrue(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR.defaultEnabled);
        assertTrue(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS.defaultEnabled);

        MessengerSettings.setLiquidGlassStyle(MessengerGlassStyle.STYLE_FROSTED);
        MessengerSettings.setGlassSearchBarEnabled(false);
        MessengerSettings.setGlassDockStretchEnabled(false);

        String exported = MessengerSettings.exportJson();
        assertTrue(exported.contains("\"msg_liquid_glass_style\": \"frosted\""));
        assertTrue(exported.contains("\"msg_liquid_glass_search_bar\": false"));
        assertTrue(exported.contains("\"msg_liquid_glass_dock_stretch\": false"));

        MessengerSettings.resetAllToDefaults();
        assertEquals(MessengerGlassStyle.STYLE_IOS27_RC, MessengerSettings.getLiquidGlassStyle());
        assertTrue(MessengerSettings.isGlassSearchBarEnabled());
        assertTrue(MessengerSettings.isGlassDockStretchEnabled());

        assertTrue(MessengerSettings.importJson(exported) > 10);
        assertEquals(MessengerGlassStyle.STYLE_FROSTED, MessengerSettings.getLiquidGlassStyle());
        assertFalse(MessengerSettings.isGlassSearchBarEnabled());
        assertFalse(MessengerSettings.isGlassDockStretchEnabled());

        // Smooth quick preset activates both iOS 27.3 RC Liquid Glass dock and chat bars
        MessengerSettings.markApplied(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR.id);
        MessengerSettings.markApplied(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR, false);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS, false);
        MessengerSettings.applyQuickPreset("smooth");
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.LIQUID_GLASS_TAB_BAR));
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS));
    }
}
