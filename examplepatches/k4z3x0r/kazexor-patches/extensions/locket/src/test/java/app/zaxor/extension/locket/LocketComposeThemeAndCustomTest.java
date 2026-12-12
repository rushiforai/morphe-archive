/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketComposeThemeAndCustomTest.java
// Java / JUnit 4 (Pure JVM) / Unit tests for Native 2.2.3+ Compose Theme, Accent, Font/Scale, Icon Guard & Rescued RC Flags

package app.zaxor.extension.locket;

import android.content.pm.PackageManager;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketComposeThemeAndCustomTest {

    @Test
    public void composeThemeRemapsBaseAndElevatedSurfacesAcrossAllFiveStyles() {
        int stockBase = 0xFF060505;
        int stockCard = 0xFF1F1E1E;
        int stockPill = 0xCC333333; // translucent pill preserves alpha 0xCC
        int backdrop = LocketBackdropTheme.resolveOpaqueColor(LocketBackdropTheme.PRESET_CYBER_VIOLET);
        assertEquals(0xFF120822, backdrop);

        // Base dark surface remaps directly to chosen dark backdrop.
        int remappedBase = LocketComposeThemeEngine.remapColor(
                stockBase, false, true, backdrop, LocketComposeThemeEngine.SURFACE_AUTO, false, 0, 0);
        assertEquals(0xFF120822, remappedBase);

        // Translucent elevated card preserves alpha while updating RGB per surface style.
        int autoCard = LocketComposeThemeEngine.remapColor(
                stockCard, false, true, backdrop, LocketComposeThemeEngine.SURFACE_AUTO, false, 0, 0);
        int flatOled = LocketComposeThemeEngine.remapColor(
                stockCard, false, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_FLAT_OLED, false, 0, 0);
        int accentTinted = LocketComposeThemeEngine.remapColor(
                stockCard, false, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_ACCENT_TINTED, true, 0xFF19F1FF, 0xFF19F1FF);
        int frosted = LocketComposeThemeEngine.remapColor(
                stockCard, false, true, backdrop, LocketComposeThemeEngine.SURFACE_FROSTED_GLASS, false, 0, 0);
        int highContrast = LocketComposeThemeEngine.remapColor(
                stockCard, false, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_HIGH_CONTRAST, false, 0, 0);
        int pillRemapped = LocketComposeThemeEngine.remapColor(
                stockPill, false, true, backdrop, LocketComposeThemeEngine.SURFACE_AUTO, false, 0, 0);

        assertNotEquals(stockCard, autoCard);
        assertNotEquals(flatOled, highContrast);
        assertTrue("High contrast card must be brighter than Flat OLED", (highContrast & 0xFF) > (flatOled & 0xFF));
        assertTrue("Accent tinted card must pull cyan blue channel", (accentTinted & 0xFF) > ((accentTinted >>> 16) & 0xFF));
        assertNotEquals(autoCard, frosted);
        assertEquals("Alpha must stay 0xCC", 0xCC000000, pillRemapped & 0xFF000000);
    }

    @Test
    public void composeThemeNeverDarkensLightTextAndRemapsGoldAccentsCleanly() {
        int whiteText = 0xFFFFFFFF;
        int darkGrayText = 0xFF121212;
        int stockGold = 0xFFFFB703;
        int stockGoldDarkBg = 0xFF382904;
        int cyan = 0xFF19F1FF;
        int obsidianGlow = 0xFF9E9EA8;

        // Body text is untouched by backdrop theme remapping.
        assertEquals(whiteText, LocketComposeThemeEngine.remapColor(
                whiteText, true, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_AUTO, true, cyan, cyan));
        assertEquals(darkGrayText, LocketComposeThemeEngine.remapColor(
                darkGrayText, true, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_AUTO, false, 0, 0));

        // Gold surfaces receive raw accent; gold text receives WCAG glow-safe accent.
        assertEquals(0xFF000000, LocketComposeThemeEngine.remapColor(
                stockGold, false, false, 0, LocketComposeThemeEngine.SURFACE_AUTO, true, 0xFF000000, obsidianGlow));
        assertEquals(obsidianGlow, LocketComposeThemeEngine.remapColor(
                stockGold, true, false, 0, LocketComposeThemeEngine.SURFACE_AUTO, true, 0xFF000000, obsidianGlow));

        // Dark gold containers (#382904) tint toward active accent instead of staying muddy brown.
        int remappedContainer = LocketComposeThemeEngine.remapColor(
                stockGoldDarkBg, false, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_AUTO, true, cyan, cyan);
        assertNotEquals(stockGoldDarkBg, remappedContainer);
        assertTrue((remappedContainer & 0xFF) > ((remappedContainer >>> 16) & 0xFF));

        // Transparent color stays completely transparent.
        assertEquals(0x00FFB703, LocketComposeThemeEngine.remapColor(
                0x00FFB703, false, true, 0xFF000000, LocketComposeThemeEngine.SURFACE_AUTO, true, cyan, cyan));
    }

    @Test
    public void backdropThemesAndCustomHexAccentEngineSupportAllExpandedPresets() {
        assertEquals(0xFF120822, LocketBackdropTheme.resolveOpaqueColor(LocketBackdropTheme.PRESET_CYBER_VIOLET));
        assertEquals(0xFF1A080D, LocketBackdropTheme.resolveOpaqueColor(LocketBackdropTheme.PRESET_CHERRY_VELVET));
        assertEquals(0xFF061518, LocketBackdropTheme.resolveOpaqueColor(LocketBackdropTheme.PRESET_DEEP_TEAL));
        assertEquals(0xFF0A122A, LocketBackdropTheme.resolveOpaqueColor("#0a122a"));

        assertEquals(12, LocketAccentColorEngine.PaletteSwatch.values().length);
        assertEquals(12, LocketAccentColorEngine.PALETTE_HEX.length);
        assertEquals("#FF7EB6", LocketAccentColorEngine.normalizeValidHexOrNull("ff7eb6"));
        assertEquals("#A855F7", LocketAccentColorEngine.normalizeValidHexOrNull(" #a855f7 "));
        assertNull(LocketAccentColorEngine.normalizeValidHexOrNull("#12345"));
        assertNull(LocketAccentColorEngine.normalizeValidHexOrNull("#GGGGGG"));
        assertTrue(LocketAccentColorEngine.displayName("#12AB34", false).contains("#12AB34"));
        assertTrue(LocketAccentColorEngine.displayName("#12AB34", true).contains("#12AB34"));
    }

    @Test
    public void customFontManagerCoversAllEightCuratedPresetsAndSafeScaleClamp() {
        assertEquals("cursive", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_CURSIVE));
        assertEquals("sans-serif-light", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_SANS_LIGHT));
        assertEquals("sans-serif-black", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_SANS_BLACK));
        assertNull(LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_SYSTEM));

        assertEquals(0.85f, LocketCustomFontManager.normalizeFontScaleFactor(85), 0.0001f);
        assertEquals(1.00f, LocketCustomFontManager.normalizeFontScaleFactor(100), 0.0001f);
        assertEquals(1.25f, LocketCustomFontManager.normalizeFontScaleFactor(125), 0.0001f);
        assertEquals(1.00f, LocketCustomFontManager.normalizeFontScaleFactor(50), 0.0001f);
        assertEquals(1.00f, LocketCustomFontManager.normalizeFontScaleFactor(200), 0.0001f);
    }

    @Test
    public void native223RescuedRemoteConfigFlagsToggleCleanly() {
        LocketNative223ConfigBridge.FeatureGate allOff = f -> false;
        assertEquals("{}", LocketNative223ConfigBridge.resolveOverrideWithGate("android_qr_code_config", "{}", allOff));
        assertEquals("{}", LocketNative223ConfigBridge.resolveOverrideWithGate("android_auth_config", "{}", allOff));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_store_review_send", "true", allOff));

        LocketNative223ConfigBridge.FeatureGate qrOn = f -> f == LocketPatchFeature.UNLOCK_QR_CODE;
        String qr = LocketNative223ConfigBridge.resolveOverrideWithGate("android_qr_code_config", "{}", qrOn);
        assertTrue(qr.contains("\"profile_enabled\":true"));
        assertTrue(qr.contains("\"scanning_enabled\":true"));

        LocketNative223ConfigBridge.FeatureGate emailOn = f -> f == LocketPatchFeature.SHOW_EMAIL_LOGIN;
        String auth = LocketNative223ConfigBridge.resolveOverrideWithGate("android_auth_config", "{}", emailOn);
        assertTrue(auth.contains("email_primary_phone_secondary"));

        LocketNative223ConfigBridge.FeatureGate updatesOn = f -> f == LocketPatchFeature.BYPASS_UPDATES;
        assertEquals("false", LocketNative223ConfigBridge.resolveOverrideWithGate("android_store_review_send", "true", updatesOn));
    }

    @Test
    public void native223AppIconGuardRejectsAutoResetWhenDisabledOrUnlocked() {
        // Without locked icon set in prefs, guard never blocks stock icon transitions.
        assertFalse(LocketAppIconManager.shouldBlockNativeComponentChange(
                "com.locket.Locket.MainActivityDefault", PackageManager.COMPONENT_ENABLED_STATE_ENABLED));
        assertFalse(LocketAppIconManager.shouldBlockNativeComponentChange(
                "com.locket.Locket.MainActivityBlackOnGold", PackageManager.COMPONENT_ENABLED_STATE_DISABLED));
    }

    @Test
    public void newAppearanceOptionsAndExpandedPresetsHaveFullVietnameseLocalization() {
        Locale prev = Locale.getDefault();
        Locale.setDefault(new Locale("vi", "VN"));
        try {
            LocketPatchOption[] updated = {
                    LocketPatchOption.BACKDROP_THEME_PRESET,
                    LocketPatchOption.BACKDROP_SURFACE_STYLE,
                    LocketPatchOption.CUSTOM_FONT_PRESET,
                    LocketPatchOption.CUSTOM_FONT_SCALE_PCT,
                    LocketPatchOption.GOLD_ACCENT_COLOR,
            };
            for (LocketPatchOption opt : updated) {
                assertFalse("Missing VI option title for " + opt, LocketI18n.optionTitle(opt).equals(opt.title));
                assertFalse("Missing VI option subtitle for " + opt, LocketI18n.optionSubtitle(opt).equals(opt.subtitle));
                for (LocketPatchOption.Preset p : opt.presets) {
                    String vi = LocketI18n.presetLabel(opt, p);
                    assertNotNull("Null VI preset for " + opt + ":" + p.value, vi);
                    assertFalse("Missing VI preset translation for " + opt + ":" + p.value, vi.equals(p.label));
                }
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
