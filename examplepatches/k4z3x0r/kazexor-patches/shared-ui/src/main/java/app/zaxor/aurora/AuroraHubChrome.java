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

    private static volatile String cachedHostVersion;

    /** Safely resolves the actual installed host application's versionName (cached, never fabricated). */
    public static String resolveHostVersion(Context ctx) {
        if (ctx == null) return "";
        String cached = cachedHostVersion;
        if (cached != null) return cached;
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            String ver = pi != null && pi.versionName != null ? pi.versionName : "";
            cachedHostVersion = ver;
            return ver;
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
        hero.setBannerSurfaceMode(true);
        GradientDrawable heroSurface = new GradientDrawable();
        heroSurface.setColor(p.dark ? 0xFF1C1C1E : 0xFFFFFFFF);
        heroSurface.setCornerRadius(AuroraMotion.dp(activity, 20));
        hero.setBackground(heroSurface);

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
        AuroraTextSafety.configureTitle(title, 2);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        titleCol.addView(title);

        float hz = AuroraMotion.detectRefreshRate(activity);
        StringBuilder subSb = new StringBuilder();
        if (!brand.bundleVersion.isEmpty()) {
            subSb.append("v").append(AuroraDiagnosticReport.stripLeadingV(brand.bundleVersion));
        }
        if (!brand.hostVersion.isEmpty()) {
            String compactHost = compactHostVersion(brand.hostVersion);
            if (subSb.length() > 0) subSb.append(" \u2022 ");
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
            String spaced = activeCount + " / " + denom;
            String compact = activeCount + "/" + denom;
            String isolated = "\u2066\u200E" + activeCount + "\u200E / \u200E" + denom + "\u200E\u2069";
            if (rawStat.contains(spaced)) {
                rawStat = rawStat.replace(spaced, isolated);
            } else if (rawStat.contains(compact)) {
                rawStat = rawStat.replace(compact, "\u2066\u200E" + activeCount + "\u200E/\u200E" + denom + "\u200E\u2069");
            }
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

        String modeTag = compactPerfBadge(AuroraConfig.perfModeLabel(safeCfg.perfMode, lang));
        TextView perfPill = new TextView(activity);
        perfPill.setText(hero.isAgslActive() ? (modeTag + " \u2022 AGSL") : modeTag);
        perfPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        perfPill.setTypeface(Typeface.DEFAULT_BOLD);
        perfPill.setMaxLines(1);
        perfPill.setEllipsize(TextUtils.TruncateAt.END);
        perfPill.setTextColor(p.textPrimary);
        perfPill.setPadding(AuroraMotion.dp(activity, 9), AuroraMotion.dp(activity, 4),
            AuroraMotion.dp(activity, 9), AuroraMotion.dp(activity, 4));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
        pillBg.setCornerRadius(AuroraMotion.dp(activity, 10));
        perfPill.setBackground(pillBg);
        statsRow.addView(perfPill);
        col.addView(statsRow, stLp);

        col.addView(AuroraComponents.makeProgressMeter(activity, p, ratio));

        // Subtle luminous hairline separating Status Hero from the sleek 2-row Bento Command Dock
        View dockDivider = new View(activity);
        dockDivider.setBackgroundColor(AuroraTokens.withAlpha(p.accent, p.dark ? 42 : 34));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, AuroraMotion.dp(activity, 1f)));
        divLp.topMargin = AuroraMotion.dp(activity, 12);
        divLp.bottomMargin = AuroraMotion.dp(activity, 10);
        col.addView(dockDivider, divLp);

        // Action Dock Row 1 (Zero duplicate buttons): Theme Studio pill + 1-tap Surface Mode + About
        Set<String> favs = AuroraConfig.getFavorites(activity);
        List<String> recents = AuroraConfig.getRecents(activity);
        LinearLayout bentoRow = new LinearLayout(activity);
        bentoRow.setOrientation(LinearLayout.HORIZONTAL);
        bentoRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        View themePill = makeVectorPillButton(activity, p, AuroraGraphics.Icon.PALETTE, p.accentInk,
            AuroraConfig.themePresetName(safeCfg.themePreset, lang),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_OPEN_THEME_STUDIO), v ->
                AuroraThemeStudioDialog.show(activity, brand, vi, onThemeChanged));
        LinearLayout.LayoutParams c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c1.setMarginEnd(AuroraMotion.dp(activity, 8));
        bentoRow.addView(themePill, c1);

        if (showTopActions) {
            FrameLayout modeBtn = AuroraComponents.makeIconButton(activity, p,
                p.dark ? AuroraGraphics.Icon.SUN : AuroraGraphics.Icon.MOON,
                AuroraTokens.ensureReadableInk(p.accentSecondary, p.chipBg, 4.5),
                AuroraI18n.s(lang, AuroraGlobalStrings.K_CYCLE_SURFACE_MODE), v -> {
                    AuroraConfig next = AuroraConfig.cycleSurfaceMode(activity);
                    boolean viNow = "vi".equals(lang);
                    String modeLabel;
                    if (next.surfaceMode == AuroraConfig.SURFACE_DARK) {
                        modeLabel = viNow ? "Chế độ Tối" : "Dark Mode";
                    } else if (next.surfaceMode == AuroraConfig.SURFACE_AMOLED) {
                        modeLabel = viNow ? "AMOLED Đen tuyền" : "AMOLED Black";
                    } else if (next.surfaceMode == AuroraConfig.SURFACE_LIGHT) {
                        modeLabel = viNow ? "Chế độ Sáng" : "Light Mode";
                    } else {
                        modeLabel = viNow ? "Tự động theo Zalo / Hệ thống" : "Auto (Follow App & System)";
                    }
                    android.widget.Toast.makeText(activity, modeLabel, android.widget.Toast.LENGTH_SHORT).show();
                    if (onThemeChanged != null) onThemeChanged.run();
                });
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(btnSz, btnSz);
            bLp.setMarginEnd(AuroraMotion.dp(activity, 6));
            bentoRow.addView(modeBtn, bLp);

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

        // Action Dock Row 2 (Universal across ALL apps):
        // Left = SINGLE unified auto-detect Language tile (Vietnamese / Foreign auto-applied, 1 tap to change among 222+);
        // Right = Prominent Support & Feedback Center tile (Export Logs -> GitHub / Telegram).
        LinearLayout globalRow = new LinearLayout(activity);
        globalRow.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        globalRow.setBaselineAligned(false);
        globalRow.setMeasureWithLargestChildEnabled(!largeText);
        globalRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams grLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        grLp.topMargin = AuroraMotion.dp(activity, 8);

        String currentLangMode = AuroraConfig.getLanguageMode(activity);
        String unifiedLangTitle = AuroraI18n.formatUnifiedLanguageBadge(currentLangMode);
        String unifiedLangSub = AuroraI18n.formatUnifiedLanguageHint(lang);
        View langTile = makeBentoActionTile(activity, p, AuroraGraphics.Icon.GLOBE, p.accentInk,
            unifiedLangTitle, unifiedLangSub,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_LANGUAGE_PICKER), v ->
                AuroraLanguagePickerDialog.show(activity, brand, currentLangMode, chosen -> {
                    if (onThemeChanged != null) onThemeChanged.run();
                }));

        String supportTitle = AuroraI18n.formatCompactSupportTitle(lang);
        String supportSub = "GitHub \u2022 Telegram";
        View supportTile = makeBentoActionTile(activity, p, AuroraGraphics.Icon.SUPPORT,
            AuroraTokens.ensureReadableInk(p.accentSecondary, p.cardElevated, 4.6),
            supportTitle, supportSub,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SUPPORT_TITLE), v ->
                AuroraSupportCenterDialog.show(activity, brand, activeCount, appliedCount, lang));

        if (largeText) {
            LinearLayout.LayoutParams gl1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gl1.bottomMargin = AuroraMotion.dp(activity, 8);
            globalRow.addView(langTile, gl1);
            globalRow.addView(supportTile, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout.LayoutParams gl1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            gl1.setMarginEnd(AuroraMotion.dp(activity, 8));
            globalRow.addView(langTile, gl1);
            globalRow.addView(supportTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        col.addView(globalRow, grLp);

        // Action Dock Row 3 (Aurora v5.1 Pro-Grade Command Strip — universal across ALL 4 apps):
        // 1-Tap Scenarios • 1-Tap Safe Mode • Live Hook Health & Flight Recorder • Portable .kxprof
        LinearLayout proStrip = new LinearLayout(activity);
        proStrip.setOrientation(LinearLayout.HORIZONTAL);
        proStrip.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        psLp.topMargin = AuroraMotion.dp(activity, 8);

        boolean safeActive = AuroraSafeMode.isEnabled(activity);
        boolean isViLang = "vi".equals(lang);
        String activePreset = AuroraPresetProfiles.getActivePreset(activity, brand.appName);
        boolean hasPreset = activePreset != null && !activePreset.isEmpty();
        String presetLabel = isViLang ? "Kịch bản" : "Presets";
        TextView presetPill = AuroraComponents.makeChip(activity, p, presetLabel, hasPreset,
            hasPreset ? p.accent : 0, v ->
                AuroraPresetProfiles.showScenarioSheet(activity, brand, onThemeChanged));

        String safeLabel = safeActive
            ? (isViLang ? "An toàn: BẬT" : "Safe: ON")
            : (isViLang ? "An toàn" : "Safe Mode");
        TextView safePill = AuroraComponents.makeChip(activity, p, safeLabel, safeActive,
            safeActive ? p.warning : 0, v ->
                AuroraSafeMode.showSafeModeSheet(activity, brand, onThemeChanged));

        int healthScore = AuroraHookHealth.computeHealthScore(safeActive);
        String healthLabel = "\u2713 " + healthScore + "%";
        TextView healthPill = AuroraComponents.makeChip(activity, p, healthLabel, false,
            healthScore >= 90 ? p.success : p.warning, v ->
                AuroraHookHealth.showHealthDashboardSheet(activity, brand, activeCount, appliedCount));

        String backupLabel = isViLang ? ".kxprof" : ".kxprof";
        TextView backupPill = AuroraComponents.makeChip(activity, p, backupLabel, false, 0, v ->
            AuroraProfileBackup.showProfileBackupSheet(activity, brand, onThemeChanged));

        TextView[] stripPills = { presetPill, safePill, healthPill, backupPill };
        for (TextView sp : stripPills) {
            if ((sp == presetPill && hasPreset) || (sp == safePill && safeActive)) continue;
            GradientDrawable cleanPillBg = new GradientDrawable();
            cleanPillBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
            cleanPillBg.setCornerRadius(AuroraMotion.dp(activity, 12));
            sp.setBackground(cleanPillBg);
        }

        int pGap = AuroraMotion.dp(activity, 5);
        if (largeText) {
            proStrip.setOrientation(LinearLayout.VERTICAL);
            LinearLayout rA = new LinearLayout(activity);
            rA.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            a1.setMarginEnd(pGap);
            rA.addView(presetPill, a1);
            rA.addView(safePill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout rB = new LinearLayout(activity);
            rB.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            b1.setMarginEnd(pGap);
            rB.addView(healthPill, b1);
            rB.addView(backupPill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams rbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rbLp.topMargin = pGap;
            proStrip.addView(rA);
            proStrip.addView(rB, rbLp);
        } else {
            LinearLayout.LayoutParams p0 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p0.setMarginEnd(pGap);
            LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p1.setMarginEnd(pGap);
            LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p2.setMarginEnd(pGap);
            LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            proStrip.addView(presetPill, p0);
            proStrip.addView(safePill, p1);
            proStrip.addView(healthPill, p2);
            proStrip.addView(backupPill, p3);
        }
        col.addView(proStrip, psLp);

        hero.addView(col);
        AuroraMotion.animateEntrance(hero, 0, p);
        return hero;
    }

    /**
     * Sleek 2-line interactive glass Bento tile with vector medallion, crisp primary label,
     * subtle status hint, >=54dp accessible touch target, and full RTL mirroring.
     */
    public static LinearLayout makeBentoActionTile(Context ctx, AuroraTokens.AuroraPalette p,
            AuroraGraphics.Icon icon, int iconTint, String title, String subtitle,
            String contentDesc, View.OnClickListener onClick) {
        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.HORIZONTAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setMinimumHeight(AuroraMotion.dp(ctx, 54));
        int hPad = AuroraMotion.dp(ctx, 10);
        int vPad = AuroraMotion.dp(ctx, 9);
        tile.setPaddingRelative(hPad, vPad, hPad, vPad);
        GradientDrawable bentoBg = new GradientDrawable();
        bentoBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
        bentoBg.setCornerRadius(AuroraMotion.dp(ctx, 14));
        tile.setBackground(bentoBg);
        String fullDesc = (contentDesc != null && !contentDesc.isEmpty())
            ? (contentDesc + ": " + title)
            : title;
        tile.setContentDescription(fullDesc);
        tile.setClickable(true);
        tile.setFocusable(true);
        AuroraComponents.setButtonRole(tile);

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(ctx, icon, iconTint, p);
        int mSz = AuroraMotion.dp(ctx, 28);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(mSz, mSz);
        mLp.setMarginEnd(AuroraMotion.dp(ctx, 8));
        tile.addView(med, mLp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(p.textPrimary);
        AuroraTextSafety.configureTitle(tvTitle, 2);
        textCol.addView(tvTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView tvSub = new TextView(ctx);
            tvSub.setText(subtitle);
            tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.6f);
            tvSub.setTextColor(p.textSecondary);
            AuroraTextSafety.configureSubtitle(tvSub, 2);
            tvSub.setPadding(0, AuroraMotion.dp(ctx, 2.5f), 0, 0);
            textCol.addView(tvSub);
        }

        tile.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraMotion.attachSpringPress(tile, p);
        tile.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return tile;
    }

    /** Compacts overly long host build versions (e.g. {@code 8.3.0.1035852144} -> {@code 8.3.0}) so 120Hz never clips. */
    static String compactHostVersion(String raw) {
        if (raw == null) return "";
        String v = raw.trim();
        int buildIdx = v.indexOf(" build ");
        if (buildIdx > 0) v = v.substring(0, buildIdx).trim();
        int dashIdx = v.indexOf("-googleplay");
        if (dashIdx > 0) v = v.substring(0, dashIdx).trim();
        int parenIdx = v.indexOf(" (");
        if (parenIdx > 0 && v.length() > 12) v = v.substring(0, parenIdx).trim();
        if (v.length() > 11) {
            String[] parts = v.split("\\.");
            if (parts.length >= 4 && parts[parts.length - 1].length() >= 6) {
                return parts[0] + "." + parts[1] + "." + parts[2];
            }
        }
        return v;
    }

    /** Strips redundant English prefix when localized mode string already carries a clean translation. */
    static String compactPerfBadge(String raw) {
        if (raw == null) return "";
        int sep = raw.indexOf(" \u2022 ");
        if (sep > 0 && sep + 3 < raw.length()) {
            return raw.substring(sep + 3).trim();
        }
        return raw.trim();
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
        GradientDrawable focalBg = new GradientDrawable();
        focalBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
        focalBg.setCornerRadius(AuroraMotion.dp(ctx, 14));
        pill.setBackground(focalBg);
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
        return makeFavoriteStarButton(ctx, p, featureId, AuroraConfig.isFavorite(ctx, featureId),
            addDesc, removeDesc, activeStarColor, onToggled);
    }

    /** Fast-path overload accepting pre-resolved i18n strings, contrast color, and favorite membership. */
    public static View makeFavoriteStarButton(Context ctx, AuroraTokens.AuroraPalette p,
            String featureId, boolean initialFav, String addDesc, String removeDesc,
            int activeStarColor, Runnable onToggled) {
        final boolean[] fav = { initialFav };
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
