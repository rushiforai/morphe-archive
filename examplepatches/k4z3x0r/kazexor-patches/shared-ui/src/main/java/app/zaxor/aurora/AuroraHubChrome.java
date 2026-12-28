/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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
        AuroraGraphics.AuroraHeroContainer hero = new AuroraGraphics.AuroraHeroContainer(activity, p);
        AuroraI18n.applyLayoutDirection(hero, lang);
        hero.setBannerSurfaceMode(true);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(p.dark ? 0xFF1C1C1E : 0xFFFFFFFF);
        surface.setCornerRadius(AuroraMotion.dp(activity, 20));
        if (safeCfg.bannerGlow) {
            surface.setStroke(AuroraMotion.dp(activity, 1), AuroraTokens.withAlpha(p.accent, 60));
        }
        hero.setBackground(surface);

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        // Narrow card padding lets all seven dock actions fit; the telemetry row adds its own.
        int edge = AuroraMotion.dp(activity, 4);
        col.setPadding(edge, pad, edge, AuroraMotion.dp(activity, 8));

        // Telemetry row: ring, app identity with version and refresh rate, close.
        LinearLayout top = new LinearLayout(activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(pad - edge, 0, pad - edge, 0);
        int denom = Math.max(appliedCount, activeCount);
        float ratio = denom > 0 ? (float) activeCount / denom : 0f;
        int ringSize = AuroraMotion.dp(activity, 56);
        AuroraComponents.AuroraRingGauge ring = new AuroraComponents.AuroraRingGauge(activity, p, ratio);
        ring.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(ringSize, ringSize);
        ringLp.setMarginEnd(AuroraMotion.dp(activity, 12));
        top.addView(ring, ringLp);

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView title = heroLine(activity, brand.appName, 17f, p.textPrimary, true);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        info.addView(title);
        String count = denom > 0
            ? AuroraI18n.sf(lang, AuroraGlobalStrings.K_FEATURES_ACTIVE_RATIO, activeCount, denom)
            : AuroraI18n.sf(lang, AuroraGlobalStrings.K_FEATURES_ACTIVE_COUNT, activeCount);
        if (denom > 0 && AuroraI18n.isRtl(lang)) {
            String isolated = "\u2066\u200E" + activeCount + "\u200E / \u200E" + denom + "\u200E\u2069";
            count = count.replace(activeCount + " / " + denom, isolated)
                .replace(activeCount + "/" + denom, isolated);
        }
        info.addView(heroLine(activity, count, 12.5f, p.textSecondary, false));

        StringBuilder telemetry = new StringBuilder();
        if (!brand.bundleVersion.isEmpty()) {
            telemetry.append('v').append(AuroraDiagnosticReport.stripLeadingV(brand.bundleVersion)).append(" \u2022 ");
        }
        if (!brand.hostVersion.isEmpty()) {
            telemetry.append(compactHostVersion(brand.hostVersion)).append(" \u2022 ");
        }
        telemetry.append(String.format(Locale.US, "%.0fHz", AuroraMotion.detectRefreshRate(activity)));
        // LTR isolate keeps version order inside RTL layouts.
        TextView pill = heroLine(activity, "\u2066" + telemetry + "\u2069", 10.5f, p.textPrimary, true);
        pill.setPadding(AuroraMotion.dp(activity, 8), AuroraMotion.dp(activity, 3),
            AuroraMotion.dp(activity, 8), AuroraMotion.dp(activity, 3));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
        pillBg.setCornerRadius(AuroraMotion.dp(activity, 10));
        pill.setBackground(pillBg);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.topMargin = AuroraMotion.dp(activity, 5);
        info.addView(pill, pillLp);
        info.setClickable(true);
        info.setFocusable(true);
        info.setContentDescription(AuroraI18n.s(lang, AuroraGlobalStrings.K_ABOUT_CHANGELOG) + ": " + brand.appName);
        info.setOnClickListener(v -> AuroraAboutDialog.show(activity, brand, activeCount, appliedCount, vi));
        top.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int touch = AuroraMotion.dp(activity, 48);
        if (showTopActions && onOptionalClose != null) {
            top.addView(AuroraComponents.makeIconButton(activity, p, AuroraGraphics.Icon.CLOSE, p.textSecondary,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_CLOSE), v -> onOptionalClose.run()),
                new LinearLayout.LayoutParams(touch, touch));
        }
        col.addView(top);

        // Utility dock: seven 1-tap actions; scrolls only when the width cannot fit them.
        LinearLayout dock = new LinearLayout(activity);
        String langMode = AuroraConfig.getLanguageMode(activity);
        boolean safe = AuroraSafeMode.isEnabled(activity);
        int health = AuroraHookHealth.computeHealthScore(safe);
        View theme = dockItem(activity, p, AuroraGraphics.Icon.PALETTE, p.accentInk, tr(lang, "Theme", "Giao diện"),
            v -> AuroraThemeStudioDialog.show(activity, brand, vi, onThemeChanged));
        theme.setOnLongClickListener(v -> {
            AuroraConfig.cycleSurfaceMode(activity);
            if (onThemeChanged != null) onThemeChanged.run();
            return true;
        });
        dock.addView(theme, dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.GLOBE, p.accentInk, tr(lang, "Language", "Ngôn ngữ"),
            v -> AuroraLanguagePickerDialog.show(activity, brand, langMode, chosen -> {
                if (onThemeChanged != null) onThemeChanged.run();
            })), dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.BOLT, p.accentInk, tr(lang, "Presets", "Kịch bản"),
            v -> AuroraPresetProfiles.showScenarioSheet(activity, brand, onThemeChanged)), dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.SHIELD, safe ? p.warning : p.accentInk,
            tr(lang, "Safe Mode", "An toàn"),
            v -> AuroraSafeMode.showSafeModeSheet(activity, brand, onThemeChanged)), dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.CHECK, health >= 90 ? p.success : p.warning,
            health + "%",
            v -> AuroraHookHealth.showHealthDashboardSheet(activity, brand, activeCount, appliedCount)),
            dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.EXPORT, p.accentInk, ".kxprof",
            v -> AuroraProfileBackup.showProfileBackupSheet(activity, brand, onThemeChanged)), dockSlot(activity));
        dock.addView(dockItem(activity, p, AuroraGraphics.Icon.SUPPORT, p.accentInk, tr(lang, "Support", "Hỗ trợ"),
            v -> AuroraSupportCenterDialog.show(activity, brand, activeCount, appliedCount, lang)),
            dockSlot(activity));
        HorizontalScrollView dockScroll = new HorizontalScrollView(activity);
        dockScroll.setFillViewport(true);
        dockScroll.setHorizontalScrollBarEnabled(false);
        dockScroll.addView(dock);
        LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dockLp.topMargin = AuroraMotion.dp(activity, 10);
        col.addView(dockScroll, dockLp);

        hero.addView(col);
        AuroraMotion.animateEntrance(hero, 0, p);
        return hero;
    }

    private static String tr(String lang, String en, String vi) {
        return AuroraI18n.localize(lang, en, vi);
    }

    private static TextView heroLine(Context ctx, String text, float sp, int color, boolean bold) {
        TextView view = new TextView(ctx);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setMaxLines(1);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return view;
    }

    private static LinearLayout.LayoutParams dockSlot(Context ctx) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private static View dockItem(Context ctx, AuroraTokens.AuroraPalette p, AuroraGraphics.Icon icon,
            int tint, String label, View.OnClickListener onClick) {
        LinearLayout item = new LinearLayout(ctx);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setMinimumWidth(AuroraMotion.dp(ctx, 48));
        item.setMinimumHeight(AuroraMotion.dp(ctx, 56));
        item.setPadding(0, AuroraMotion.dp(ctx, 4), 0, AuroraMotion.dp(ctx, 4));
        item.setContentDescription(label);
        item.setClickable(true);
        item.setFocusable(true);
        AuroraComponents.setButtonRole(item);
        item.addView(new AuroraGraphics.IconMedallionView(ctx, icon, tint, p),
            new LinearLayout.LayoutParams(AuroraMotion.dp(ctx, 34), AuroraMotion.dp(ctx, 34)));
        TextView text = heroLine(ctx, label, 10f, p.textSecondary, false);
        text.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        text.setGravity(Gravity.CENTER);
        item.addView(text, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AuroraMotion.attachSpringPress(item, p);
        item.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            onClick.onClick(v);
        });
        return item;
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
