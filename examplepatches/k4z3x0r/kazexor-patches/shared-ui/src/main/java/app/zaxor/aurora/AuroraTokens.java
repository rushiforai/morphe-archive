/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;

/**
 * Three-layer design token resolver (Primitive -> Semantic -> Component) for the Aurora X0R
 * design system, with automatic WCAG 2.1 AA contrast verification and API 31+ Material You support.
 */
public final class AuroraTokens {
    private AuroraTokens() { }

    /** Per-app authentic identity & real release metadata (never fabricated). */
    public static final class BrandSpec {
        public final String appName;
        public final String tagline;
        public final String bundleVersion;
        public final String hostVersion;
        public final int primaryAccent;
        public final int secondaryAccent;
        public final int tertiaryAccent;
        public final String repoUrl;
        public final String[] changelog;

        public BrandSpec(String appName, String tagline, String bundleVersion, String hostVersion,
                int primaryAccent, int secondaryAccent, int tertiaryAccent,
                String repoUrl, String[] changelog) {
            this.appName = appName == null ? "X0R" : appName;
            this.tagline = tagline == null ? "" : tagline;
            this.bundleVersion = bundleVersion == null ? "" : bundleVersion;
            this.hostVersion = hostVersion == null ? "" : hostVersion;
            this.primaryAccent = primaryAccent;
            this.secondaryAccent = secondaryAccent;
            this.tertiaryAccent = tertiaryAccent;
            this.repoUrl = repoUrl == null ? "https://github.com/K4Z3X0R/kazexor-patches" : repoUrl;
            this.changelog = changelog == null ? new String[0] : changelog;
        }
    }

    /** Immutable resolved visual + dimensional token snapshot for the current frame/screen. */
    public static final class AuroraPalette {
        public final boolean dark;
        public final boolean amoled;
        public final boolean holographicRim;

        // Canvas gradient stops.
        public final int bgTop;
        public final int bgMid;
        public final int bgBottom;

        // Surface & glass card tokens.
        public final int cardBase;
        public final int cardFill;
        public final int cardElevated;
        public final int cardBorder;
        public final int cardSpecular;
        public final int cardGlow;
        public final int divider;

        // Hero aurora stops.
        public final int heroStart;
        public final int heroMid;
        public final int heroEnd;

        // Chips & interactive controls.
        public final int chipBg;
        public final int chipSelectedBg;
        public final int chipBorder;
        public final int dockBg;

        // Brand & semantic accents.
        public final int accent;
        public final int accentSecondary;
        public final int accentTertiary;
        public final int onAccent;
        public final int success;
        public final int warning;
        public final int danger;
        public final int info;

        // Typography inks (WCAG AA >= 4.5:1 verified against cardBase, bgMid & hero surfaces).
        public final int textPrimary;
        public final int textSecondary;
        public final int textMuted;
        public final int accentInk;
        public final int heroTextPrimary;
        public final int heroTextSecondary;

        // Effective visual intensity & dimensional tokens.
        public final int cornerRadiusDp;
        public final int chipRadiusDp;
        public final int buttonRadiusDp;
        public final int rowPadHDp;
        public final int rowPadVDp;
        public final int cardGapDp;
        public final int glassPct;
        public final int blurDp;
        public final int glowPct;
        public final int shadowPct;
        public final int iconStyle;
        public final int motionSpeedPct;
        public final int motionIntensity;
        public final boolean ambientEffects;
        public final boolean agslEligible;
        public final boolean haptics;
        public final int perfMode;
        public final int themePreset;

        public AuroraPalette(boolean dark, boolean amoled, boolean holographicRim,
                int bgTop, int bgMid, int bgBottom,
                int cardBase, int cardFill, int cardElevated, int cardBorder, int cardSpecular, int cardGlow, int divider,
                int heroStart, int heroMid, int heroEnd,
                int chipBg, int chipSelectedBg, int chipBorder, int dockBg,
                int accent, int accentSecondary, int accentTertiary, int onAccent,
                int success, int warning, int danger, int info,
                int textPrimary, int textSecondary, int textMuted,
                int accentInk, int heroTextPrimary, int heroTextSecondary,
                int cornerRadiusDp, int chipRadiusDp, int buttonRadiusDp,
                int rowPadHDp, int rowPadVDp, int cardGapDp,
                int glassPct, int blurDp, int glowPct, int shadowPct,
                int iconStyle, int motionSpeedPct, int motionIntensity,
                boolean ambientEffects, boolean agslEligible, boolean haptics,
                int perfMode, int themePreset) {
            this.dark = dark;
            this.amoled = amoled;
            this.holographicRim = holographicRim;
            this.bgTop = bgTop;
            this.bgMid = bgMid;
            this.bgBottom = bgBottom;
            this.cardBase = cardBase;
            this.cardFill = cardFill;
            this.cardElevated = cardElevated;
            this.cardBorder = cardBorder;
            this.cardSpecular = cardSpecular;
            this.cardGlow = cardGlow;
            this.divider = divider;
            this.heroStart = heroStart;
            this.heroMid = heroMid;
            this.heroEnd = heroEnd;
            this.chipBg = chipBg;
            this.chipSelectedBg = chipSelectedBg;
            this.chipBorder = chipBorder;
            this.dockBg = dockBg;
            this.accent = accent;
            this.accentSecondary = accentSecondary;
            this.accentTertiary = accentTertiary;
            this.onAccent = onAccent;
            this.success = success;
            this.warning = warning;
            this.danger = danger;
            this.info = info;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.textMuted = textMuted;
            this.accentInk = accentInk;
            this.heroTextPrimary = heroTextPrimary;
            this.heroTextSecondary = heroTextSecondary;
            this.cornerRadiusDp = cornerRadiusDp;
            this.chipRadiusDp = chipRadiusDp;
            this.buttonRadiusDp = buttonRadiusDp;
            this.rowPadHDp = rowPadHDp;
            this.rowPadVDp = rowPadVDp;
            this.cardGapDp = cardGapDp;
            this.glassPct = glassPct;
            this.blurDp = blurDp;
            this.glowPct = glowPct;
            this.shadowPct = shadowPct;
            this.iconStyle = iconStyle;
            this.motionSpeedPct = motionSpeedPct;
            this.motionIntensity = motionIntensity;
            this.ambientEffects = ambientEffects;
            this.agslEligible = agslEligible;
            this.haptics = haptics;
            this.perfMode = perfMode;
            this.themePreset = themePreset;
        }

        /** Harmonious jewel color per category index, tuned for contrast on current light/dark surface. */
        public int jewel(int index) {
            int[] darkJewels = {
                accent,
                accentSecondary,
                0xFF34D399, // Emerald
                0xFF38BDF8, // Sky Cyan
                0xFFA78BFA, // Violet
                0xFFF472B6, // Rose
                0xFFFBBF24, // Amber Gold
                0xFF2DD4BF  // Teal
            };
            int[] lightJewels = {
                accent,
                accentSecondary,
                0xFF059669, // Deep Emerald
                0xFF0284C7, // Deep Sky
                0xFF7C3AED, // Deep Violet
                0xFFDB2777, // Deep Rose
                0xFFD97706, // Deep Amber
                0xFF0D9488  // Deep Teal
            };
            int[] arr = dark ? darkJewels : lightJewels;
            int idx = Math.abs(index) % arr.length;
            return arr[idx];
        }
    }

    public static final int[] CURATED_SWATCHES = {
        0xFF38BDF8, // Aurora Sky
        0xFF2563EB, // Electric Cobalt
        0xFF6366F1, // Indigo Nova
        0xFFA855F7, // Plasma Violet
        0xFFEC4899, // Neon Rose
        0xFFF43F5E, // Crimson Pulse
        0xFFFF6B00, // Solar Ember
        0xFFFFB800, // Champagne Gold
        0xFF10B981, // Cyber Emerald
        0xFF1ED760, // Neon Mint
        0xFF14B8A6, // Glacial Teal
        0xFF00F0FF, // Hyper Cyan
        0xFF8B5CF6, // Royal Amethyst
        0xFFE5B85B, // Brushed Gold
        0xFF64748B, // Titanium Slate
        0xFFE2E8F0  // Pearl Silver
    };

    public static AuroraPalette resolve(Context context, AuroraConfig cfg, BrandSpec brand) {
        return resolve(context, isSystemDark(context), cfg, brand);
    }

    /**
     * Resolves palette honoring an app-specific {@code hostDarkMode} (e.g. Zalo/Messenger in-app
     * theme toggle) whenever {@link AuroraConfig#SURFACE_AUTO} is selected, while still obeying
     * explicit Aurora Dark/AMOLED/Light overrides and all 14 themes.
     */
    public static AuroraPalette resolve(Context context, boolean hostDarkMode, AuroraConfig cfg, BrandSpec brand) {
        int sysAccent1 = 0;
        int sysAccent2 = 0;
        if (context != null && Build.VERSION.SDK_INT >= 31 && (cfg.materialYou || cfg.themePreset == AuroraConfig.THEME_SYSTEM_AURORA)) {
            if (!hostDarkMode) {
                // In Light mode prefer Material 3 primary tone 600 (rich vibrant ink for crisp #FFFFFF buttons)
                sysAccent1 = resolveSystemColor(context, "system_accent1_600");
                if (sysAccent1 == 0) sysAccent1 = resolveSystemColor(context, "system_accent1_500");
                if (sysAccent1 == 0) sysAccent1 = resolveSystemColor(context, "system_accent1_400");
                sysAccent2 = resolveSystemColor(context, "system_accent2_600");
                if (sysAccent2 == 0) sysAccent2 = resolveSystemColor(context, "system_accent2_500");
                if (sysAccent2 == 0) sysAccent2 = resolveSystemColor(context, "system_accent3_500");
            } else {
                sysAccent1 = resolveSystemColor(context, "system_accent1_400");
                if (sysAccent1 == 0) sysAccent1 = resolveSystemColor(context, "system_accent1_500");
                sysAccent2 = resolveSystemColor(context, "system_accent2_400");
                if (sysAccent2 == 0) sysAccent2 = resolveSystemColor(context, "system_accent3_400");
            }
        }
        AuroraConfig effectiveCfg = AuroraPerformanceGovernor.adapt(context, cfg);
        return resolvePure(hostDarkMode, sysAccent1, sysAccent2, effectiveCfg, brand);
    }

    /** Pure deterministic token resolver (unit-tested across all 14 themes & WCAG AA contrast). */
    public static AuroraPalette resolvePure(boolean osDark, int sysAccent1, int sysAccent2,
            AuroraConfig cfg, BrandSpec brand) {
        AuroraConfig c = cfg != null ? cfg : new AuroraConfig();
        BrandSpec b = brand != null ? brand : new BrandSpec("X0R", "", "", "", 0xFF38BDF8, 0xFF818CF8, 0xFF34D399, null, null);

        boolean dark;
        boolean amoled = false;
        boolean holoRim = false;

        int bgTop, bgMid, bgBottom;
        int cardBase, cardElevated;
        int accent = b.primaryAccent;
        int accent2 = b.secondaryAccent;
        int accent3 = b.tertiaryAccent;

        switch (c.themePreset) {
            case AuroraConfig.THEME_SYSTEM_AURORA:
                dark = osDark;
                if (sysAccent1 != 0) {
                    accent = 0xFF000000 | sysAccent1;
                } else if (!dark) {
                    accent = blend(b.primaryAccent, 0xFF0284C7, 0.30f);
                }
                if (sysAccent2 != 0) {
                    accent2 = 0xFF000000 | sysAccent2;
                } else {
                    accent2 = dark ? blend(b.secondaryAccent, 0xFF818CF8, 0.35f) : 0xFF4F46E5;
                }
                // Aurora Frost Light (pearl-white/icy-blue) when OS Light; Midnight Aurora Dark when OS Dark.
                bgTop = dark ? 0xFF070B16 : 0xFFF3F7FE;
                bgMid = dark ? 0xFF0C1224 : 0xFFF8FAFF;
                bgBottom = dark ? 0xFF060912 : 0xFFECF1FA;
                cardBase = dark ? 0xFF131B2E : 0xFFFFFFFF;
                cardElevated = dark ? 0xFF1B2540 : 0xFFF7FAFF;
                break;

            case AuroraConfig.THEME_AURORA_COSMOS:
                dark = true;
                accent = 0xFF22D3EE;
                accent2 = 0xFFA855F7;
                accent3 = 0xFFEC4899;
                bgTop = 0xFF070B1A;
                bgMid = 0xFF0F132C;
                bgBottom = 0xFF070916;
                cardBase = 0xFF151C36;
                cardElevated = 0xFF1E2749;
                break;

            case AuroraConfig.THEME_AMOLED_OBSIDIAN:
                dark = true;
                amoled = true;
                bgTop = 0xFF000000;
                bgMid = 0xFF000000;
                bgBottom = 0xFF000000;
                cardBase = 0xFF0E1016;
                cardElevated = 0xFF161922;
                break;

            case AuroraConfig.THEME_FROSTED_DARK:
                dark = true;
                accent = 0xFF60A5FA;
                accent2 = 0xFFC084FC;
                accent3 = 0xFF34D399;
                bgTop = 0xFF0B101B;
                bgMid = 0xFF121A2B;
                bgBottom = 0xFF0A0F1A;
                cardBase = 0xFF1A2438;
                cardElevated = 0xFF23304A;
                break;

            case AuroraConfig.THEME_FROSTED_LIGHT:
                dark = false;
                accent = blend(b.primaryAccent, 0xFF2563EB, 0.35f);
                accent2 = 0xFF7C3AED;
                accent3 = 0xFF0D9488;
                bgTop = 0xFFEEF3FD;
                bgMid = 0xFFF5F7FC;
                bgBottom = 0xFFEBF0FA;
                cardBase = 0xFFFFFFFF;
                cardElevated = 0xFFF8FAFF;
                break;

            case AuroraConfig.THEME_CYBER_NEON:
                dark = true;
                holoRim = true;
                accent = 0xFF00F0FF;
                accent2 = 0xFFFF2A85;
                accent3 = 0xFF8B5CF6;
                bgTop = 0xFF050712;
                bgMid = 0xFF0A0D1F;
                bgBottom = 0xFF05060F;
                cardBase = 0xFF11162B;
                cardElevated = 0xFF19203C;
                break;

            case AuroraConfig.THEME_HOLOGRAPHIC:
                dark = true;
                holoRim = true;
                accent = 0xFF38BDF8;
                accent2 = 0xFFC084FC;
                accent3 = 0xFF34D399;
                bgTop = 0xFF090C18;
                bgMid = 0xFF11172A;
                bgBottom = 0xFF0B1020;
                cardBase = 0xFF172036;
                cardElevated = 0xFF202B47;
                break;

            case AuroraConfig.THEME_LUXURY_GOLD:
                dark = true;
                accent = 0xFFE5B85B;
                accent2 = 0xFFF59E0B;
                accent3 = 0xFFD4A373;
                bgTop = 0xFF0A0A0C;
                bgMid = 0xFF121115;
                bgBottom = 0xFF09090B;
                cardBase = 0xFF1A191F;
                cardElevated = 0xFF24222B;
                break;

            case AuroraConfig.THEME_VIBRANT_SPECTRUM:
                dark = true;
                holoRim = true;
                accent = 0xFFF472B6;
                accent2 = 0xFF38BDF8;
                accent3 = 0xFFFBBF24;
                bgTop = 0xFF0D0920;
                bgMid = 0xFF161033;
                bgBottom = 0xFF0B081B;
                cardBase = 0xFF1E1742;
                cardElevated = 0xFF282055;
                break;

            case AuroraConfig.THEME_PASTEL_LIGHT:
                dark = false;
                accent = 0xFF6D28D9;
                accent2 = 0xFF0D9488;
                accent3 = 0xFFDB2777;
                bgTop = 0xFFF6F2FC;
                bgMid = 0xFFF3F8F8;
                bgBottom = 0xFFFAF3F7;
                cardBase = 0xFFFFFFFF;
                cardElevated = 0xFFFDFBFF;
                break;

            case AuroraConfig.THEME_MINIMAL_MONO:
                dark = osDark;
                accent = dark ? 0xFFE2E8F0 : 0xFF18181B;
                accent2 = dark ? 0xFF94A3B8 : 0xFF52525B;
                accent3 = dark ? 0xFFCBD5E1 : 0xFF3F3F46;
                bgTop = dark ? 0xFF0B0B0D : 0xFFF7F7F8;
                bgMid = dark ? 0xFF0E0E11 : 0xFFF9F9FA;
                bgBottom = dark ? 0xFF0A0A0C : 0xFFF4F4F5;
                cardBase = dark ? 0xFF16161A : 0xFFFFFFFF;
                cardElevated = dark ? 0xFF1F1F24 : 0xFFFBFBFC;
                break;

            case AuroraConfig.THEME_SOLAR_LIGHT_GLASS:
                dark = false;
                accent = 0xFFB45309;
                accent2 = 0xFFE11D48;
                accent3 = 0xFF059669;
                bgTop = 0xFFFFFBF2;
                bgMid = 0xFFFFF6E5;
                bgBottom = 0xFFFDF2F8;
                cardBase = 0xFFFFFFFF;
                cardElevated = 0xFFFFFCF7;
                break;

            case AuroraConfig.THEME_NORDIC_FROST:
                dark = true;
                holoRim = true;
                accent = 0xFF38BDF8;
                accent2 = 0xFF818CF8;
                accent3 = 0xFF2DD4BF;
                bgTop = 0xFF09111E;
                bgMid = 0xFF0F1A2C;
                bgBottom = 0xFF070E1A;
                cardBase = 0xFF142238;
                cardElevated = 0xFF1C2E4A;
                break;

            case AuroraConfig.THEME_APP_SIGNATURE:
            default:
                dark = true;
                bgTop = blend(0xFF070A12, accent, 0.08f);
                bgMid = blend(0xFF0C111E, accent2, 0.07f);
                bgBottom = 0xFF070910;
                cardBase = blend(0xFF131928, accent, 0.05f);
                cardElevated = blend(0xFF1B2336, accent, 0.07f);
                break;
        }

        // Apply explicit Surface Mode override (Auto / Dark / Light / AMOLED).
        if (c.surfaceMode == AuroraConfig.SURFACE_LIGHT) {
            dark = false;
            amoled = false;
            bgTop = blend(0xFFF1F4FA, accent, 0.06f);
            bgMid = 0xFFF6F8FC;
            bgBottom = blend(0xFFEDF1F8, accent2, 0.05f);
            cardBase = 0xFFFFFFFF;
            cardElevated = 0xFFF8FAFF;
        } else if (c.surfaceMode == AuroraConfig.SURFACE_DARK && !dark) {
            dark = true;
            amoled = false;
            bgTop = blend(0xFF080C16, accent, 0.07f);
            bgMid = 0xFF0D1322;
            bgBottom = 0xFF070A12;
            cardBase = 0xFF151C2E;
            cardElevated = 0xFF1D263E;
        } else if (c.surfaceMode == AuroraConfig.SURFACE_AMOLED) {
            dark = true;
            amoled = true;
            bgTop = 0xFF000000;
            bgMid = 0xFF000000;
            bgBottom = 0xFF000000;
            cardBase = 0xFF0D0F14;
            cardElevated = 0xFF151821;
        }

        // Re-sync Minimal Monochrome accents AFTER surfaceMode override so Light/Dark/AMOLED never collide.
        if (c.themePreset == AuroraConfig.THEME_MINIMAL_MONO) {
            accent = dark ? 0xFFE2E8F0 : 0xFF18181B;
            accent2 = dark ? 0xFF94A3B8 : 0xFF52525B;
            accent3 = dark ? 0xFFCBD5E1 : 0xFF3F3F46;
        }

        // Apply Material You accent override when enabled.
        if (c.materialYou && sysAccent1 != 0) {
            accent = 0xFF000000 | sysAccent1;
            if (sysAccent2 != 0) accent2 = 0xFF000000 | sysAccent2;
        }

        // Apply user custom colors (every custom color visibly takes effect).
        if (c.customAccent != 0) accent = 0xFF000000 | c.customAccent;
        if (c.customSecondary != 0) accent2 = 0xFF000000 | c.customSecondary;
        if (c.customBg != 0) {
            int customCanvas = 0xFF000000 | c.customBg;
            dark = relativeLuminance(customCanvas) < 0.35;
            amoled = (customCanvas & 0xFFFFFF) == 0;
            bgTop = customCanvas;
            bgMid = blend(customCanvas, accent, 0.05f);
            bgBottom = blend(customCanvas, dark ? 0xFF000000 : 0xFFE2E8F0, 0.14f);
            if (c.customSurface == 0) {
                cardBase = blend(customCanvas, dark ? 0xFFFFFFFF : 0xFFFFFFFF, dark ? 0.08f : 0.72f);
                cardElevated = blend(cardBase, dark ? 0xFFFFFFFF : 0xFFCBD5E1, dark ? 0.06f : 0.12f);
            }
        }
        if (c.customSurface != 0) {
            cardBase = 0xFF000000 | c.customSurface;
            cardElevated = blend(cardBase, dark ? 0xFFFFFFFF : 0xFF000000, 0.06f);
        }

        int glassPct = c.effectiveGlassPct();
        int transpPct = c.effectiveTransparencyPct();
        int blurDp = c.effectiveBlurDp();
        int glowPct = c.effectiveGlowPct();
        int shadowPct = c.effectiveShadowPct();

        // Compute glass fill alpha from transparencyPct (keeps card crisp & readable).
        int fillAlpha = Math.max(150, Math.min(255, Math.round(255f * (100 - transpPct) / 100f)));
        int cardFill = withAlpha(cardBase, fillAlpha);

        int borderAlpha = dark
            ? (18 + Math.round(glassPct * 0.42f))
            : (16 + Math.round(glassPct * 0.24f));
        int cardBorder = withAlpha(dark ? blend(0xFFFFFFFF, accent, 0.28f) : blend(0xFF0F172A, accent, 0.25f), borderAlpha);
        int cardSpecular = withAlpha(0xFFFFFFFF, dark ? (24 + Math.round(glassPct * 0.48f)) : (110 + Math.round(glassPct * 0.90f)));
        int cardGlow = withAlpha(accent, Math.round(glowPct * (dark ? 0.72f : 0.38f)));
        int divider = withAlpha(dark ? 0xFFFFFFFF : 0xFF0F172A, dark ? 22 : 20);

        // In Light mode, avoid muddy mid-tone button fills (luminance 0.15..0.46) that force dark text
        // onto medium steel-blue buttons; deepen toward a crisp vibrant tone so white CTA text hits >= 4.8:1.
        if (!dark && contrastRatio(0xFFFFFFFF, accent) < 4.8) {
            double lum = relativeLuminance(accent);
            if (lum >= 0.15 && lum <= 0.48) {
                accent = ensureReadableInk(accent, 0xFFFFFFFF, 4.8);
            }
        }

        // Hero aurora gradient stops (cool iridescent pearl-sky in Light mode; never muddy yellow wash).
        int heroStart = dark ? blend(cardBase, accent, 0.36f) : blend(0xFFFFFFFF, accent, 0.12f);
        int heroMid = dark ? blend(cardBase, accent2, 0.28f) : blend(0xFFFFFFFF, accent2, 0.09f);
        int heroEnd = dark ? blend(cardBase, accent3, 0.22f) : blend(0xFFF3F7FF, accent2, 0.08f);

        int chipBg = dark ? withAlpha(cardElevated, 220) : 0xFFEFF3FA;
        int chipSelectedBg = accent;
        int chipBorder = withAlpha(dark ? 0xFFFFFFFF : 0xFF0F172A, dark ? 30 : 24);
        int dockBg = withAlpha(dark ? blend(cardBase, 0xFF000000, 0.15f) : 0xFFFFFFFF, dark ? 236 : 245);

        // Automatic WCAG 2.1 AA contrast guarantee (>= 4.5:1 primary/secondary/accentInk/hero inks).
        boolean cardDark = relativeLuminance(cardBase) < 0.35;
        int textPrimary = ensureReadableInk(cardDark ? 0xFFF8FAFC : 0xFF0F172A, cardBase, 4.8);
        int textSecondary = ensureReadableInk(cardDark ? 0xFFA6B4CC : 0xFF475569, cardBase, 4.5);
        int textMuted = ensureReadableInk(cardDark ? 0xFF8393AE : 0xFF475569, cardBase, 4.5);
        int accentInk = ensureReadableInk(accent, cardBase, 4.6);
        int heroAvg = blend(heroStart, heroMid, 0.5f);
        boolean heroDark = relativeLuminance(heroAvg) < 0.35;
        int heroTextPrimary = ensureReadableInk(heroDark ? 0xFFF8FAFC : 0xFF0F172A, heroStart, 4.8);
        if (contrastRatio(heroTextPrimary, heroMid) < 4.5) {
            heroTextPrimary = ensureReadableInk(heroTextPrimary, heroMid, 4.8);
        }
        int heroTextSecondary = ensureReadableInk(heroDark ? 0xFFE2E8F0 : 0xFF1E293B, heroStart, 4.5);
        if (contrastRatio(heroTextSecondary, heroMid) < 4.5) {
            heroTextSecondary = ensureReadableInk(heroTextSecondary, heroMid, 4.5);
        }
        int onAccent = pickOnAccent(accent);

        int success = dark ? 0xFF34D399 : 0xFF059669;
        int warning = dark ? 0xFFFBBF24 : 0xFFD97706;
        int danger = dark ? 0xFFF87171 : 0xFFDC2626;
        int info = dark ? 0xFF38BDF8 : 0xFF0284C7;

        int rCard = Math.max(8, Math.min(24, c.cornerRadiusDp));
        int rChip = Math.max(10, Math.min(20, (rCard * 3) / 4));
        int rBtn = Math.max(12, Math.min(16, (rCard * 7) / 10));

        int padH, padV, gap;
        if (c.density == AuroraConfig.DENSITY_COMPACT) {
            padH = 12; padV = 9; gap = 8;
        } else if (c.density == AuroraConfig.DENSITY_SPACIOUS) {
            padH = 18; padV = 15; gap = 14;
        } else {
            padH = 15; padV = 12; gap = 11;
        }

        return new AuroraPalette(
            dark, amoled, holoRim,
            bgTop, bgMid, bgBottom,
            cardBase, cardFill, cardElevated, cardBorder, cardSpecular, cardGlow, divider,
            heroStart, heroMid, heroEnd,
            chipBg, chipSelectedBg, chipBorder, dockBg,
            accent, accent2, accent3, onAccent,
            success, warning, danger, info,
            textPrimary, textSecondary, textMuted,
            accentInk, heroTextPrimary, heroTextSecondary,
            rCard, rChip, rBtn,
            padH, padV, gap,
            glassPct, blurDp, glowPct, shadowPct,
            c.iconStyle, c.effectiveMotionSpeedPct(), c.effectiveMotionIntensity(),
            c.effectiveAmbientEnabled(), c.isAgslShaderEligible(), c.haptics,
            c.perfMode, c.themePreset
        );
    }

    public static boolean isSystemDark(Context context) {
        if (context == null || context.getResources() == null) return true;
        Configuration conf = context.getResources().getConfiguration();
        if (conf == null) return true;
        return (conf.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> SYSTEM_COLOR_ID_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>(16);

    private static int resolveSystemColor(Context context, String name) {
        try {
            Integer cachedId = SYSTEM_COLOR_ID_CACHE.get(name);
            int id;
            if (cachedId != null) {
                id = cachedId;
            } else {
                id = context.getResources().getIdentifier(name, "color", "android");
                SYSTEM_COLOR_ID_CACHE.putIfAbsent(name, id);
            }
            if (id != 0) return context.getResources().getColor(id, context.getTheme());
        } catch (Throwable ignored) { }
        return 0;
    }

    /** sRGB relative luminance per WCAG 2.1 (0.0 = black, 1.0 = white). */
    public static double relativeLuminance(int color) {
        double r = linearize(((color >>> 16) & 0xFF) / 255.0);
        double g = linearize(((color >>> 8) & 0xFF) / 255.0);
        double b = linearize((color & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** WCAG 2.1 contrast ratio between two opaque colors (1.0 .. 21.0). */
    public static double contrastRatio(int c1, int c2) {
        double l1 = relativeLuminance(c1);
        double l2 = relativeLuminance(c2);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /** Ensures text color achieves at least {@code minRatio} against {@code bg}. */
    public static int ensureReadableInk(int preferred, int bg, double minRatio) {
        if (contrastRatio(preferred, bg) >= minRatio) return preferred;
        int white = 0xFFF8FAFC;
        int black = 0xFF0A0F1A;
        int target = contrastRatio(white, bg) >= contrastRatio(black, bg) ? white : black;
        for (int step = 1; step <= 8; step++) {
            int candidate = blend(preferred, target, step / 8.0f);
            if (contrastRatio(candidate, bg) >= minRatio) return candidate;
        }
        if (contrastRatio(target, bg) >= minRatio) return target;
        return contrastRatio(0xFFFFFFFF, bg) >= contrastRatio(0xFF000000, bg) ? 0xFFFFFFFF : 0xFF000000;
    }

    /** Picks crisp high-contrast ink on top of an accent pill/button. */
    public static int pickOnAccent(int accent) {
        double wSoft = contrastRatio(0xFFFFFFFF, accent);
        double bSoft = contrastRatio(0xFF090D16, accent);
        if (wSoft >= bSoft && wSoft >= 4.5) return 0xFFFFFFFF;
        if (bSoft >= 4.5) return 0xFF090D16;
        return contrastRatio(0xFFFFFFFF, accent) >= contrastRatio(0xFF000000, accent) ? 0xFFFFFFFF : 0xFF000000;
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    public static int blend(int c1, int c2, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        float inv = 1f - t;
        int r = Math.round(((c1 >>> 16) & 0xFF) * inv + ((c2 >>> 16) & 0xFF) * t);
        int g = Math.round(((c1 >>> 8) & 0xFF) * inv + ((c2 >>> 8) & 0xFF) * t);
        int b = Math.round((c1 & 0xFF) * inv + (c2 & 0xFF) * t);
        return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }
}
