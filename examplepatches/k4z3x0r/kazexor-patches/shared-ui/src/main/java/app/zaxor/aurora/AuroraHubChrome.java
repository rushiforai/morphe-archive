/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Reusable futuristic Dashboard Control Center chrome (Living Aurora Hero Banner with configurable
 * Glass/Compact/Minimal presentation & glow, real active/applied progress gauge, 1-tap Aurora Studio /
 * Surface Cycle / permanently pinned 1-tap Tiếng Việt & English quick-switch / Global 200+-Language
 * Center / In-App Support Center / About actions, Bento quick-metrics strip, and Smart Filter chips
 * for All / Active / Inactive / Favorites / Recents) shared across all patched applications.
 */
public final class AuroraHubChrome {
    private AuroraHubChrome() { }

    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_ACTIVE = "ACTIVE";
    public static final String FILTER_INACTIVE = "INACTIVE";
    public static final String FILTER_FAVORITES = "FAVORITES";
    public static final String FILTER_RECENTS = "RECENTS";

    public interface OnFilterSelected {
        void onSelect(String filterId);
    }

    /** Safely resolves the actual installed host application's versionName (never fabricated). */
    public static String resolveHostVersion(Context ctx) {
        if (ctx == null) return "";
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return pi != null && pi.versionName != null ? pi.versionName : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Builds the living futuristic Aurora X0R Hero Control Banner with:
     * - Configurable Patch Banner presentation (Aurora Glass / Compact Pill / Minimal Line) & glow
     * - Dynamic app identity badge + real active/applied patch progress bar & radial ring gauge
     * - Permanently pinned 1-tap Tiếng Việt & English quick-switch pills (Patch Settings only)
     * - 1-tap Aurora Theme Studio, Quick Surface Cycle, Global 200+-Language Center, and Support Center
     */
    public static View buildHeroDashboard(Activity activity, AuroraTokens.BrandSpec brand,
            AuroraConfig config, AuroraTokens.AuroraPalette p,
            int activeCount, int appliedCount, boolean vi,
            Runnable onThemeChanged, Runnable onOptionalClose) {
        return buildHeroDashboard(activity, brand, config, p, activeCount, appliedCount,
            vi, onThemeChanged, onOptionalClose, true);
    }

    public static View buildHeroDashboard(Activity activity, AuroraTokens.BrandSpec brand,
            AuroraConfig config, AuroraTokens.AuroraPalette p,
            int activeCount, int appliedCount, boolean vi,
            Runnable onThemeChanged, Runnable onOptionalClose, boolean showTopActions) {
        String lang = AuroraI18n.resolveForAurora(activity, vi);
        AuroraConfig safeCfg = config != null ? config : AuroraConfig.load(activity);
        boolean plainBannerSurface = safeCfg.bannerStyle == AuroraConfig.BANNER_STYLE_MINIMAL || !safeCfg.bannerGlow;
        int bannerPrimaryInk = plainBannerSurface ? p.textPrimary : p.heroTextPrimary;
        int bannerSecondaryInk = plainBannerSurface ? p.textSecondary : p.heroTextSecondary;
        AuroraGraphics.AuroraHeroContainer hero = new AuroraGraphics.AuroraHeroContainer(activity, p);
        AuroraI18n.applyLayoutDirection(hero, lang);
        if (plainBannerSurface) {
            hero.setBannerSurfaceMode(true);
            hero.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        }

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity,
            safeCfg.bannerStyle != AuroraConfig.BANNER_STYLE_GLASS ? 12 : 16);
        col.setPadding(pad, pad, pad, AuroraMotion.dp(activity,
            safeCfg.bannerStyle == AuroraConfig.BANNER_STYLE_MINIMAL ? 10 : 14));

        // Top row: Brand medallion + full-width Title/Version + Ring Gauge + optional Close button.
        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.SPARKLE, p.accent, p);
        int mSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(mSz, mSz);
        mlp.setMarginEnd(AuroraMotion.dp(activity, 11));
        topRow.addView(med, mlp);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(brand.appName);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(bannerPrimaryInk);
        title.setGravity(Gravity.START);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        titleCol.addView(title);

        float hz = AuroraMotion.detectRefreshRate(activity);
        StringBuilder subSb = new StringBuilder();
        if (!brand.bundleVersion.isEmpty()) {
            subSb.append("v").append(AuroraDiagnosticReport.stripLeadingV(brand.bundleVersion));
        }
        if (!brand.hostVersion.isEmpty()) {
            String compactHost = brand.hostVersion;
            int buildIdx = compactHost.indexOf(" build ");
            if (buildIdx > 0) compactHost = compactHost.substring(0, buildIdx).trim();
            int dashIdx = compactHost.indexOf("-googleplay");
            if (dashIdx > 0) compactHost = compactHost.substring(0, dashIdx).trim();
            if (subSb.length() > 0) subSb.append(" • ");
            subSb.append(compactHost);
        }
        if (subSb.length() > 0) subSb.append(" • ");
        subSb.append(String.format(Locale.US, "%.0fHz", hz));

        TextView sub = new TextView(activity);
        // Unicode LTR Isolate preserves "v1.66.0 • 9.95.0 • 120Hz" order while aligning to START in RTL!
        sub.setText("\u2066" + subSb + "\u2069");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        sub.setTextColor(bannerSecondaryInk);
        sub.setGravity(Gravity.START);
        sub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(sub);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp.setMarginEnd(AuroraMotion.dp(activity, 8));
        topRow.addView(titleCol, tLp);

        int denom = Math.max(appliedCount, activeCount);
        float ratio = denom > 0 ? ((float) activeCount / (float) denom) : 0f;
        int btnSz = AuroraMotion.dp(activity, 48);
        if (denom > 0) {
            AuroraComponents.AuroraRingGauge ring = new AuroraComponents.AuroraRingGauge(activity, p, ratio);
            ring.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(btnSz, btnSz);
            if (showTopActions && onOptionalClose != null) {
                rLp.setMarginEnd(AuroraMotion.dp(activity, 6));
            }
            topRow.addView(ring, rLp);
        }
        if (showTopActions && onOptionalClose != null) {
            FrameLayout closeBtn = AuroraComponents.makeIconButton(activity, p,
                AuroraGraphics.Icon.CLOSE, p.textSecondary,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_CLOSE), v -> onOptionalClose.run());
            topRow.addView(closeBtn, new LinearLayout.LayoutParams(btnSz, btnSz));
        }
        col.addView(topRow);

        boolean largeText = activity.getResources().getConfiguration().fontScale >= 1.5f;

        // Metrics row + Live progress gauge (stacks cleanly at >=1.5x font scale)
        LinearLayout statsRow = new LinearLayout(activity);
        statsRow.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        statsRow.setGravity(largeText ? Gravity.START : Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = AuroraMotion.dp(activity, 12);
        stLp.bottomMargin = AuroraMotion.dp(activity, 6);

        TextView statText = new TextView(activity);
        String rawStat = denom > 0
            ? AuroraI18n.sf(lang, AuroraGlobalStrings.K_FEATURES_ACTIVE_RATIO, activeCount, denom)
            : AuroraI18n.sf(lang, AuroraGlobalStrings.K_FEATURES_ACTIVE_COUNT, activeCount);
        if (denom > 0 && AuroraI18n.isRtl(lang)) {
            String ratioStr = activeCount + " / " + denom;
            rawStat = rawStat.replace(ratioStr, "\u2066" + ratioStr + "\u2069");
        }
        statText.setText(rawStat);
        statText.setGravity(Gravity.START);
        statText.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        statText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statText.setTypeface(Typeface.DEFAULT_BOLD);
        statText.setTextColor(bannerPrimaryInk);
        if (largeText) {
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sl.bottomMargin = AuroraMotion.dp(activity, 4);
            statsRow.addView(statText, sl);
        } else {
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            sl.setMarginEnd(AuroraMotion.dp(activity, 8));
            statsRow.addView(statText, sl);
        }

        String modeTag = AuroraConfig.perfModeLabel(safeCfg.perfMode, lang);
        TextView perfPill = new TextView(activity);
        perfPill.setText(hero.isAgslActive() ? (modeTag + " • AGSL") : modeTag);
        perfPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        perfPill.setTypeface(Typeface.DEFAULT_BOLD);
        perfPill.setMaxLines(1);
        perfPill.setEllipsize(TextUtils.TruncateAt.END);
        perfPill.setTextColor(p.textPrimary);
        perfPill.setPadding(AuroraMotion.dp(activity, 9), AuroraMotion.dp(activity, 4),
            AuroraMotion.dp(activity, 9), AuroraMotion.dp(activity, 4));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(AuroraTokens.withAlpha(p.cardBase, p.dark ? 190 : 215));
        pillBg.setCornerRadius(AuroraMotion.dp(activity, 12));
        pillBg.setStroke(AuroraMotion.dp(activity, 1f), AuroraTokens.withAlpha(p.accent, 110));
        perfPill.setBackground(pillBg);
        statsRow.addView(perfPill);
        col.addView(statsRow, stLp);

        col.addView(AuroraComponents.makeProgressMeter(activity, p, ratio));

        // Action Dock Row 1: Theme Studio + Surface Mode + About & Changelog
        Set<String> favs = AuroraConfig.getFavorites(activity);
        List<String> recents = AuroraConfig.getRecents(activity);
        LinearLayout bentoRow = new LinearLayout(activity);
        bentoRow.setOrientation(LinearLayout.HORIZONTAL);
        bentoRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.topMargin = AuroraMotion.dp(activity, 10);

        TextView chipStudio = AuroraComponents.makeChip(activity, p,
            "✦ " + AuroraConfig.themePresetName(safeCfg.themePreset, lang),
            false, 0, v -> AuroraThemeStudioDialog.show(activity, brand, vi, onThemeChanged));
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c1.setMarginEnd(AuroraMotion.dp(activity, 8));
        bentoRow.addView(chipStudio, c1);

        if (showTopActions) {
            FrameLayout modeBtn = AuroraComponents.makeIconButton(activity, p,
                p.dark ? AuroraGraphics.Icon.SUN : AuroraGraphics.Icon.MOON,
                AuroraTokens.ensureReadableInk(p.accentSecondary, p.chipBg, 4.5),
                AuroraI18n.s(lang, AuroraGlobalStrings.K_CYCLE_SURFACE_MODE), v -> {
                    AuroraConfig.cycleSurfaceMode(activity);
                    if (onThemeChanged != null) onThemeChanged.run();
                });
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(btnSz, btnSz);
            bLp.setMarginEnd(AuroraMotion.dp(activity, 6));
            bentoRow.addView(modeBtn, bLp);

            FrameLayout studioBtn = AuroraComponents.makeIconButton(activity, p,
                AuroraGraphics.Icon.PALETTE, p.accentInk,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_OPEN_THEME_STUDIO), v ->
                    AuroraThemeStudioDialog.show(activity, brand, vi, onThemeChanged));
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(btnSz, btnSz);
            sLp.setMarginEnd(AuroraMotion.dp(activity, 6));
            bentoRow.addView(studioBtn, sLp);

            FrameLayout infoBtn = AuroraComponents.makeIconButton(activity, p,
                AuroraGraphics.Icon.INFO, p.textPrimary,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_ABOUT_CHANGELOG), v ->
                    AuroraAboutDialog.show(activity, brand, activeCount, appliedCount, vi));
            bentoRow.addView(infoBtn, new LinearLayout.LayoutParams(btnSz, btnSz));
        } else {
            TextView chipMeta = AuroraComponents.makeChip(activity, p,
                "★ " + favs.size() + "  •  ◷ " + recents.size(),
                false, 0, v -> AuroraAboutDialog.show(activity, brand, activeCount, appliedCount, vi));
            bentoRow.addView(chipMeta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(bentoRow, brLp);

        // Action Dock Row 2 (Mandatory §15.4): Permanently pinned 1-tap Tiếng Việt & English Quick Switch
        // Always accessible on the Patch Settings homepage even when another language is active;
        // 1 tap applies immediately with zero confirmation dialog and strict Patch-Settings-only isolation.
        LinearLayout quickLangRow = new LinearLayout(activity);
        quickLangRow.setOrientation(LinearLayout.HORIZONTAL);
        quickLangRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams qlLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlLp.topMargin = AuroraMotion.dp(activity, 8);

        boolean viSelected = AuroraI18n.LANG_VI.equals(lang);
        boolean enSelected = AuroraI18n.LANG_EN.equals(lang) || lang.startsWith("en-");
        TextView viQuickBtn = AuroraComponents.makeChip(activity, p,
            viSelected ? "✓ Tiếng Việt" : "Tiếng Việt",
            viSelected, p.accent, v -> {
                AuroraConfig.setLanguageMode(activity, AuroraI18n.LANG_VI);
                AuroraI18n.syncActiveLanguageMode(AuroraI18n.LANG_VI);
                if (onThemeChanged != null) onThemeChanged.run();
            });
        TextView enQuickBtn = AuroraComponents.makeChip(activity, p,
            enSelected ? "✓ English" : "English",
            enSelected, p.accent, v -> {
                AuroraConfig.setLanguageMode(activity, AuroraI18n.LANG_EN);
                AuroraI18n.syncActiveLanguageMode(AuroraI18n.LANG_EN);
                if (onThemeChanged != null) onThemeChanged.run();
            });
        LinearLayout.LayoutParams qvLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        qvLp.setMarginEnd(AuroraMotion.dp(activity, 8));
        quickLangRow.addView(viQuickBtn, qvLp);
        quickLangRow.addView(enQuickBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(quickLangRow, qlLp);

        // Action Dock Row 3 (Universal across ALL apps): 200+ Offline Language Center + In-App Support Center
        LinearLayout globalRow = new LinearLayout(activity);
        globalRow.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        globalRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams grLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        grLp.topMargin = AuroraMotion.dp(activity, 8);

        String currentLangMode = AuroraConfig.getLanguageMode(activity);
        String langLabel = (AuroraI18n.LANG_AUTO.equals(currentLangMode)
            ? AuroraGlobalStrings.findLocale(lang).nativeName
            : AuroraI18n.displayLabel(currentLangMode))
            + " (\u2066" + AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + "+\u2069)";
        View langPill = makeVectorPillButton(activity, p, AuroraGraphics.Icon.GLOBE, p.accentInk,
            langLabel, AuroraI18n.s(lang, AuroraGlobalStrings.K_LANGUAGE_PICKER), v ->
                AuroraLanguagePickerDialog.show(activity, brand, currentLangMode, chosen -> {
                    if (onThemeChanged != null) onThemeChanged.run();
                }));
        View supportPill = makeVectorPillButton(activity, p, AuroraGraphics.Icon.SUPPORT,
            AuroraTokens.ensureReadableInk(p.accentSecondary, p.chipBg, 4.5),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SUPPORT_CENTER),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SUPPORT_TITLE), v ->
                AuroraSupportCenterDialog.show(activity, brand, activeCount, appliedCount, lang));
        if (largeText) {
            LinearLayout.LayoutParams gl1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gl1.bottomMargin = AuroraMotion.dp(activity, 6);
            globalRow.addView(langPill, gl1);
            globalRow.addView(supportPill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout.LayoutParams gl1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            gl1.setMarginEnd(AuroraMotion.dp(activity, 8));
            globalRow.addView(langPill, gl1);
            globalRow.addView(supportPill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(globalRow, grLp);

        hero.addView(col);
        AuroraMotion.animateEntrance(hero, 0, p);
        return hero;
    }

    /** Crisp vector-icon glass pill button (>=48dp height, Button role, zero raw emojis, full RTL mirroring). */
    public static LinearLayout makeVectorPillButton(Context ctx, AuroraTokens.AuroraPalette p,
            AuroraGraphics.Icon icon, int iconTint, String label, String contentDesc,
            View.OnClickListener onClick) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setMinimumHeight(AuroraMotion.dp(ctx, 48));
        int hPad = AuroraMotion.dp(ctx, 12);
        int vPad = AuroraMotion.dp(ctx, 10);
        pill.setPaddingRelative(hPad, vPad, hPad, vPad);
        pill.setBackground(AuroraGraphics.makePill(ctx, p, false, true, 0));
        String fullDesc = (contentDesc != null && !contentDesc.isEmpty() && !contentDesc.equals(label))
            ? (contentDesc + ": " + label)
            : label;
        pill.setContentDescription(fullDesc);
        pill.setClickable(true);
        pill.setFocusable(true);
        AuroraComponents.setButtonRole(pill);

        View glyph = new View(ctx) {
            private final Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            {
                sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeCap(Paint.Cap.ROUND);
                sp.setStrokeJoin(Paint.Join.ROUND);
                sp.setStrokeWidth(AuroraMotion.dp(ctx, 1.7f));
                sp.setColor(iconTint);
                fp.setStyle(Paint.Style.FILL);
                fp.setColor(iconTint);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            @Override protected void onDraw(Canvas c) {
                boolean mirrorRtl = AuroraGraphics.isDirectionalIcon(icon)
                    && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int save = mirrorRtl ? c.save() : -1;
                if (mirrorRtl) {
                    c.scale(-1f, 1f, getWidth() * 0.5f, getHeight() * 0.5f);
                }
                AuroraGraphics.drawGlyph(c, icon, getWidth() * 0.5f, getHeight() * 0.5f,
                    getWidth() * 0.40f, sp, fp, path);
                if (mirrorRtl) {
                    c.restoreToCount(save);
                }
            }
        };
        int gSz = AuroraMotion.dp(ctx, 17);
        LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(gSz, gSz);
        gLp.setMarginEnd(AuroraMotion.dp(ctx, 7));
        pill.addView(glyph, gLp);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(p.textPrimary);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(tv);

        AuroraMotion.attachSpringPress(pill, p);
        pill.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return pill;
    }

    /**
     * Builds a sleek horizontal smart filter bar (All, Active, Inactive, Favorites, Recents)
     * with real live counts and smooth spring chip selection across all 200+ supported languages.
     */
    public static HorizontalScrollView buildSmartFilterStrip(Context ctx, AuroraTokens.AuroraPalette p,
            String selectedFilter, int totalCount, int activeCount, int favCount, int recentCount,
            boolean vi, OnFilterSelected listener) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        String lang = AuroraI18n.resolveForAurora(ctx, vi);
        AuroraI18n.applyLayoutDirection(hsv, lang);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, AuroraMotion.dp(ctx, 4), 0, AuroraMotion.dp(ctx, 4));

        int inactiveCount = Math.max(0, totalCount - activeCount);
        String[][] items = {
            { FILTER_ALL, AuroraI18n.s(lang, AuroraGlobalStrings.K_ALL) + (totalCount > 0 ? " (" + totalCount + ")" : "") },
            { FILTER_ACTIVE, AuroraI18n.s(lang, AuroraGlobalStrings.K_ACTIVE) + " (" + activeCount + ")" },
            { FILTER_INACTIVE, AuroraI18n.s(lang, AuroraGlobalStrings.K_INACTIVE) + " (" + inactiveCount + ")" },
            { FILTER_FAVORITES, AuroraI18n.s(lang, AuroraGlobalStrings.K_FILTER_FAVORITES) + " (" + favCount + ")" },
            { FILTER_RECENTS, AuroraI18n.s(lang, AuroraGlobalStrings.K_FILTER_RECENT) + " (" + recentCount + ")" }
        };
        for (int i = 0; i < items.length; i++) {
            final String fid = items[i][0];
            boolean sel = fid.equals(selectedFilter);
            int accentOverride = FILTER_FAVORITES.equals(fid) ? 0xFFF59E0B
                : (FILTER_ACTIVE.equals(fid) ? p.success : p.accent);
            TextView chip = AuroraComponents.makeChip(ctx, p, items[i][1], sel, accentOverride, v -> {
                if (listener != null) listener.onSelect(fid);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(AuroraMotion.dp(ctx, 7));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        return hsv;
    }

    /** Creates an accessible 48dp 1-tap Star Favorite toggle button with WCAG AA contrast & Button role. */
    public static View makeFavoriteStarButton(Context ctx, AuroraTokens.AuroraPalette p,
            String featureId, Runnable onToggled) {
        String lang = AuroraI18n.resolveForAurora(ctx, false);
        String addDesc = AuroraI18n.s(lang, AuroraGlobalStrings.K_ADD_FAVORITE);
        String removeDesc = AuroraI18n.s(lang, AuroraGlobalStrings.K_REMOVE_FAVORITE);
        int activeStarColor = AuroraTokens.ensureReadableInk(p.dark ? 0xFFFBBF24 : 0xFFB45309, p.cardBase, 4.5);
        final boolean[] fav = { AuroraConfig.isFavorite(ctx, featureId) };
        TextView star = new TextView(ctx);
        star.setText(fav[0] ? "★" : "☆");
        star.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        star.setGravity(Gravity.CENTER);
        star.setMinWidth(AuroraMotion.dp(ctx, 48));
        star.setMinHeight(AuroraMotion.dp(ctx, 48));
        star.setTextColor(fav[0] ? activeStarColor : p.textMuted);
        star.setSelected(fav[0]);
        star.setClickable(true);
        star.setFocusable(true);
        star.setContentDescription(fav[0] ? removeDesc : addDesc);
        AuroraComponents.setButtonRole(star);
        AuroraMotion.attachSpringPress(star, p);
        star.setOnClickListener(v -> {
            fav[0] = AuroraConfig.toggleFavorite(ctx, featureId);
            star.setText(fav[0] ? "★" : "☆");
            star.setTextColor(fav[0] ? activeStarColor : p.textMuted);
            star.setSelected(fav[0]);
            star.setContentDescription(fav[0] ? removeDesc : addDesc);
            AuroraMotion.hapticTick(v, p);
            if (onToggled != null) onToggled.run();
        });
        return star;
    }
}
