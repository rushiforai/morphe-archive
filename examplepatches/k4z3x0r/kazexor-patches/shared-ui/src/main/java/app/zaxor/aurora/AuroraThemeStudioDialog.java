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
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Full-screen interactive Aurora X0R Appearance, Dynamic Theme & Adaptive Visual Performance Studio.
 *
 * <p>100% localized across all 200+ distinct verified Aurora X0R languages with full RTL layout
 * mirroring. Every single control updates the live interactive preview card at the top of the
 * Studio and persists cleanly to {@link AuroraConfig} on Apply.
 */
public final class AuroraThemeStudioDialog {
    private AuroraThemeStudioDialog() { }

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand, boolean vi, Runnable onApplied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        final String lang = AuroraI18n.resolveForAurora(activity, vi);
        AuroraConfig draft = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette initialPalette = AuroraTokens.resolve(activity, draft, brand);
        Dialog dialog = AuroraComponents.createFullscreenDialog(activity, initialPalette, draft);

        FrameLayout host = new FrameLayout(activity);
        AuroraI18n.applyLayoutDirection(host, lang);
        dialog.setContentView(host);

        final int[] savedScrollY = { 0 };
        final int[] targetSlot = { 0 }; // 0=accent, 1=secondary, 2=bg, 3=surface
        final FrameLayout[] previewHostRef = new FrameLayout[1];
        final Runnable updatePreviewOnly = () -> {
            FrameLayout ph = previewHostRef[0];
            if (ph == null) return;
            AuroraTokens.AuroraPalette liveP = AuroraTokens.resolve(activity, draft, brand);
            ph.removeAllViews();
            ph.addView(buildLivePreview(activity, draft, liveP, brand, lang));
        };
        final Runnable[] render = new Runnable[1];
        render[0] = () -> {
            AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, draft, brand);
            Window w = dialog.getWindow();
            if (w != null) {
                AuroraMotion.applyWindowChrome(w, p, draft);
                if (AuroraComponents.isHostSecure(activity)) {
                    w.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
            host.setBackground(AuroraGraphics.makeCanvasBackground(p));

            View prevScroll = host.findViewWithTag("studio-scroll");
            if (prevScroll instanceof ScrollView) {
                savedScrollY[0] = prevScroll.getScrollY();
            }
            host.removeAllViews();

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            AuroraI18n.applyLayoutDirection(root, lang);
            AuroraMotion.applySafeSystemBarInsets(root, 16, 10, 10, 720);
            int padH = AuroraMotion.dp(activity, 4);

            // --- Top Navigation Bar ---
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setPaddingRelative(padH, AuroraMotion.dp(activity, 4), padH, AuroraMotion.dp(activity, 10));

            AuroraGraphics.IconMedallionView logo = new AuroraGraphics.IconMedallionView(
                activity, AuroraGraphics.Icon.PALETTE, p.accent, p);
            int logoSz = AuroraMotion.dp(activity, 36);
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(logoSz, logoSz);
            logoLp.setMarginEnd(AuroraMotion.dp(activity, 10));
            topBar.addView(logo, logoLp);

            LinearLayout titleCol = new LinearLayout(activity);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(activity);
            title.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_THEME_STUDIO_TITLE));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(p.textPrimary);
            title.setMaxLines(2);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
            titleCol.addView(title);

            float hz = AuroraMotion.detectRefreshRate(activity);
            float measuredFps = AuroraMotion.getLastMeasuredFps();
            TextView sub = new TextView(activity);
            String rateText = measuredFps > 1f
                ? String.format(Locale.US, " • %.0fHz (%.0f FPS)", hz, measuredFps)
                : String.format(Locale.US, " • %.0fHz", hz);
            sub.setText(AuroraConfig.themePresetName(draft.themePreset, lang)
                + " • " + AuroraConfig.perfModeLabel(draft.perfMode, lang) + rateText);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sub.setTextColor(p.textSecondary);
            titleCol.addView(sub);
            topBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout closeBtn = AuroraComponents.makeIconButton(
                activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
            topBar.addView(closeBtn);
            root.addView(topBar);

            boolean largeText = activity.getResources().getConfiguration().fontScale >= 1.5f;

            // --- Live Interactive Preview (pinned at normal font scale; scrolls cleanly at >=1.5x) ---
            FrameLayout previewHost = new FrameLayout(activity);
            previewHost.setPaddingRelative(padH, 0, padH, AuroraMotion.dp(activity, 10));
            previewHost.addView(buildLivePreview(activity, draft, p, brand, lang));
            previewHostRef[0] = previewHost;
            if (!largeText) {
                root.addView(previewHost);
            }

            // --- Scrollable Studio Controls ---
            ScrollView scroll = new ScrollView(activity);
            scroll.setTag("studio-scroll");
            scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPaddingRelative(padH, AuroraMotion.dp(activity, 4), padH, AuroraMotion.dp(activity, 24));
            if (largeText) {
                content.addView(previewHost);
            }

            // Flagship 5-Mode Appearance quick bar (§14: Follow System, Aurora Frost Light, Midnight Aurora Dark, Obsidian AMOLED, Personal Custom)
            content.addView(buildFiveModeAppearanceBar(activity, draft, p, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_PERF)));
            content.addView(buildPerfModeSelector(activity, draft, p, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.sf(lang, AuroraGlobalStrings.K_STUDIO_SEC_GALLERY, AuroraConfig.THEME_COUNT)));
            content.addView(buildThemeGallery(activity, draft, p, brand, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_SURFACE)));
            content.addView(buildSurfaceAndMaterialYouCard(activity, draft, p, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_COLORS)));
            content.addView(buildCustomColorCard(activity, draft, p, lang, targetSlot, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_EFFECTS)));
            content.addView(buildEffectsSlidersCard(activity, draft, p, lang, updatePreviewOnly, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_LAYOUT)));
            content.addView(buildLayoutAndIconsCard(activity, draft, p, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_MOTION)));
            content.addView(buildMotionAndDisplayCard(activity, draft, p, lang, () -> render[0].run()));

            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_STUDIO_SEC_BACKUP)));
            content.addView(buildBackupResetCard(activity, draft, p, lang, () -> render[0].run()));

            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // --- Bottom Apply Action Bar ---
            LinearLayout footer = new LinearLayout(activity);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setPaddingRelative(padH, AuroraMotion.dp(activity, 10), padH, AuroraMotion.dp(activity, 14));
            footer.setBackgroundColor(p.dockBg);

            TextView applyBtn = AuroraComponents.makeButton(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_APPLY_THEME), 0, v -> {
                    draft.save(activity);
                    dialog.dismiss();
                    if (onApplied != null) onApplied.run();
                });
            footer.addView(applyBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(footer);

            host.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (savedScrollY[0] > 0) {
                scroll.post(() -> scroll.scrollTo(0, savedScrollY[0]));
            }
        };

        render[0].run();
        AuroraComponents.attachLiveSystemThemeObserver(activity, dialog, () -> {
            if (draft.isFollowSystem()) {
                render[0].run();
            }
        });
        AuroraMotion.measureFrameTiming(host, 16, null);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        return dialog;
    }

    private static View buildLivePreview(Activity activity, AuroraConfig cfg, AuroraTokens.AuroraPalette p,
            AuroraTokens.BrandSpec brand, String lang) {
        AuroraGraphics.AuroraHeroContainer hero = new AuroraGraphics.AuroraHeroContainer(activity, p);
        AuroraI18n.applyLayoutDirection(hero, lang);
        boolean plainBanner = cfg.bannerStyle == AuroraConfig.BANNER_STYLE_MINIMAL || !cfg.bannerGlow;
        int bannerPrimary = plainBanner ? p.textPrimary : p.heroTextPrimary;
        int bannerSecondary = plainBanner ? p.textSecondary : p.heroTextSecondary;
        if (plainBanner) {
            hero.setBannerSurfaceMode(true);
            hero.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        }
        LinearLayout inner = new LinearLayout(activity);
        inner.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, cfg.bannerStyle == AuroraConfig.BANNER_STYLE_GLASS ? 14 : 10);
        inner.setPadding(pad, pad, pad, pad);

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.SPARKLE, p.accent, p);
        int mSz = AuroraMotion.dp(activity, 34);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(mSz, mSz);
        mlp.setMarginEnd(AuroraMotion.dp(activity, 10));
        top.addView(med, mlp);

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView hdr = new TextView(activity);
        hdr.setText(brand.appName + " • " + AuroraI18n.s(lang, AuroraGlobalStrings.K_LIVE_PREVIEW));
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(bannerPrimary);
        col.addView(hdr);

        double ratio = AuroraTokens.contrastRatio(p.textPrimary, p.cardBase);
        TextView meta = new TextView(activity);
        meta.setText(String.format(Locale.US, "WCAG %.1f:1 %s • R%ddp • Blur %ddp • Shadow %d%%",
            ratio, ratio >= 7.0 ? "AAA" : "AA", p.cornerRadiusDp, p.blurDp, p.shadowPct));
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        meta.setTextColor(bannerSecondary);
        col.addView(meta);
        top.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraComponents.AuroraSwitch demoSw = new AuroraComponents.AuroraSwitch(activity, p, true);
        demoSw.setClickable(false);
        demoSw.setFocusable(false);
        demoSw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        top.addView(demoSw);
        inner.addView(top);

        LinearLayout miniCard = new LinearLayout(activity);
        miniCard.setOrientation(LinearLayout.HORIZONTAL);
        miniCard.setGravity(Gravity.CENTER_VERTICAL);
        miniCard.setPaddingRelative(AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 8),
            AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 8));
        miniCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        LinearLayout.LayoutParams mclp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mclp.topMargin = AuroraMotion.dp(activity, 10);

        TextView chipOn = AuroraComponents.makeChip(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_ACTIVE), true, p.accent, null);
        TextView chipOff = AuroraComponents.makeChip(activity, p,
            hero.isAgslActive() ? "AGSL GPU" : (p.blurDp > 0 ? ("Blur " + p.blurDp + "dp") : AuroraI18n.s(lang, AuroraGlobalStrings.K_CLEAN)),
            false, 0, null);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.setMarginEnd(AuroraMotion.dp(activity, 8));
        miniCard.addView(chipOn, clp);
        miniCard.addView(chipOff);

        View sp = new View(activity);
        miniCard.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView accentTag = new TextView(activity);
        accentTag.setText(AuroraConfig.formatHexRgb(p.accent));
        accentTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        accentTag.setTypeface(Typeface.MONOSPACE);
        accentTag.setTextColor(p.accentInk);
        miniCard.addView(accentTag);

        inner.addView(miniCard, mclp);
        hero.addView(inner);
        return hero;
    }

    private static View buildFiveModeAppearanceBar(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onChange) {
        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(AuroraMotion.dp(activity, 20));
        hsv.setPadding(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 6));
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int activeMode = cfg.resolveAppearanceMode();
        int[] modes = {
            AuroraConfig.APPEARANCE_FOLLOW_SYSTEM,
            AuroraConfig.APPEARANCE_AURORA_FROST,
            AuroraConfig.APPEARANCE_MIDNIGHT_AURORA,
            AuroraConfig.APPEARANCE_OBSIDIAN_AMOLED,
            AuroraConfig.APPEARANCE_PERSONAL_CUSTOM
        };
        int[] keys = {
            AuroraGlobalStrings.K_MODE_FOLLOW_SYSTEM,
            AuroraGlobalStrings.K_MODE_AURORA_FROST,
            AuroraGlobalStrings.K_MODE_MIDNIGHT_AURORA,
            AuroraGlobalStrings.K_MODE_OBSIDIAN_AMOLED,
            AuroraGlobalStrings.K_MODE_PERSONAL_CUSTOM
        };
        for (int i = 0; i < modes.length; i++) {
            final int mode = modes[i];
            TextView chip = AuroraComponents.makeChip(activity, p,
                AuroraI18n.s(lang, keys[i]), activeMode == mode, p.accent, v -> {
                    cfg.applyAppearanceMode(mode);
                    onChange.run();
                });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < modes.length - 1) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        return hsv;
    }

    private static View buildPerfModeSelector(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onChange) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 12);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(AuroraMotion.dp(activity, 20));
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int[] modes = {
            AuroraConfig.PERF_ULTRA, AuroraConfig.PERF_BALANCED,
            AuroraConfig.PERF_PERFORMANCE, AuroraConfig.PERF_MINIMAL, AuroraConfig.PERF_CUSTOM
        };
        for (int m : modes) {
            TextView chip = AuroraComponents.makeChip(activity, p,
                AuroraConfig.perfModeLabel(m, lang), cfg.perfMode == m, p.accent, v -> {
                    cfg.perfMode = m;
                    onChange.run();
                });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        card.addView(hsv);

        int descKey;
        switch (cfg.perfMode) {
            case AuroraConfig.PERF_ULTRA: descKey = AuroraGlobalStrings.K_PERF_ULTRA_DESC; break;
            case AuroraConfig.PERF_PERFORMANCE: descKey = AuroraGlobalStrings.K_PERF_PERFORMANCE_DESC; break;
            case AuroraConfig.PERF_MINIMAL: descKey = AuroraGlobalStrings.K_PERF_MINIMAL_DESC; break;
            case AuroraConfig.PERF_CUSTOM: descKey = AuroraGlobalStrings.K_PERF_CUSTOM_DESC; break;
            default: descKey = AuroraGlobalStrings.K_PERF_BALANCED_DESC; break;
        }
        TextView note = new TextView(activity);
        note.setText(AuroraI18n.s(lang, descKey));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        note.setTextColor(p.textSecondary);
        note.setPaddingRelative(AuroraMotion.dp(activity, 2), AuroraMotion.dp(activity, 8), 0, 0);
        card.addView(note);
        return card;
    }

    private static View buildThemeGallery(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, AuroraTokens.BrandSpec brand, String lang, Runnable onChange) {
        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);
        int gap = AuroraMotion.dp(activity, 8);
        for (int i = 0; i < AuroraConfig.THEME_COUNT; i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = gap;

            for (int col = 0; col < 2; col++) {
                int idx = i + col;
                if (idx >= AuroraConfig.THEME_COUNT) break;
                AuroraConfig probe = new AuroraConfig();
                probe.themePreset = idx;
                probe.surfaceMode = AuroraConfig.SURFACE_AUTO;
                AuroraTokens.AuroraPalette previewP = AuroraTokens.resolve(activity, probe, brand);
                boolean selected = cfg.themePreset == idx;

                LinearLayout tile = new LinearLayout(activity);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 10),
                    AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 10));
                GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[] { previewP.bgTop, previewP.cardBase });
                bg.setCornerRadius(AuroraMotion.dp(activity, 16));
                bg.setStroke(AuroraMotion.dp(activity, selected ? 2f : 1f),
                    selected ? p.accent : previewP.cardBorder);
                tile.setBackground(bg);

                LinearLayout dots = new LinearLayout(activity);
                dots.setOrientation(LinearLayout.HORIZONTAL);
                dots.setGravity(Gravity.CENTER_VERTICAL);
                int[] sw = { previewP.accent, previewP.accentSecondary, previewP.accentTertiary };
                for (int c : sw) {
                    View dot = new View(activity);
                    GradientDrawable d = new GradientDrawable();
                    d.setShape(GradientDrawable.OVAL);
                    d.setColor(c);
                    dot.setBackground(d);
                    int ds = AuroraMotion.dp(activity, 12);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ds, ds);
                    dlp.setMarginEnd(AuroraMotion.dp(activity, 5));
                    dots.addView(dot, dlp);
                }
                if (selected) {
                    View sp = new View(activity);
                    dots.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
                    TextView tick = new TextView(activity);
                    tick.setText("✓");
                    tick.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    tick.setTypeface(Typeface.DEFAULT_BOLD);
                    tick.setTextColor(previewP.accentInk);
                    dots.addView(tick);
                }
                tile.addView(dots);

                TextView name = new TextView(activity);
                name.setText(AuroraConfig.themePresetName(idx, lang));
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setTextColor(previewP.textPrimary);
                name.setMaxLines(2);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                name.setPadding(0, AuroraMotion.dp(activity, 8), 0, 0);
                tile.addView(name);

                tile.setSelected(selected);
                tile.setClickable(true);
                tile.setFocusable(true);
                AuroraComponents.setButtonRole(tile);
                AuroraMotion.attachSpringPress(tile, p);
                final int presetIdx = idx;
                tile.setOnClickListener(v -> {
                    AuroraMotion.hapticTick(v, p);
                    cfg.themePreset = presetIdx;
                    cfg.surfaceMode = AuroraConfig.SURFACE_AUTO;
                    cfg.materialYou = false;
                    cfg.customAccent = 0;
                    cfg.customSecondary = 0;
                    cfg.customBg = 0;
                    cfg.customSurface = 0;
                    onChange.run();
                });

                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (col == 0) tlp.setMarginEnd(gap);
                row.addView(tile, tlp);
            }
            grid.addView(row, rlp);
        }
        return grid;
    }

    private static View buildSurfaceAndMaterialYouCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onChange) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        HorizontalScrollView chipHsv = new HorizontalScrollView(activity);
        chipHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_AUTO),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SURFACE_DARK),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SURFACE_LIGHT),
            "AMOLED"
        };
        for (int i = 0; i < 4; i++) {
            final int mode = i;
            TextView ch = AuroraComponents.makeChip(activity, p, labels[i], cfg.surfaceMode == mode, p.accent, v -> {
                cfg.surfaceMode = mode;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 3) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            chipRow.addView(ch, lp);
        }
        chipHsv.addView(chipRow);
        card.addView(chipHsv);

        if (Build.VERSION.SDK_INT >= 31) {
            card.addView(makeSwitchRow(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_MATERIAL_YOU_TITLE),
                AuroraI18n.s(lang, AuroraGlobalStrings.K_MATERIAL_YOU_DESC),
                cfg.materialYou, checked -> {
                    cfg.materialYou = checked;
                    if (checked) cfg.customAccent = 0;
                    onChange.run();
                }));
        }
        return card;
    }

    private static View buildCustomColorCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, int[] targetSlot, Runnable onChange) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        HorizontalScrollView tabsHsv = new HorizontalScrollView(activity);
        tabsHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = new LinearLayout(activity);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] tabNames = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_COLOR_ACCENT),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_COLOR_GRADIENT2),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_COLOR_CANVAS),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_COLOR_CARD)
        };
        TextView[] tabViews = new TextView[4];

        HorizontalScrollView swatchScroll = new HorizontalScrollView(activity);
        swatchScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout swatchRow = new LinearLayout(activity);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        swatchRow.setGravity(Gravity.CENTER_VERTICAL);
        swatchRow.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 8));

        Runnable rebuildSwatches = () -> {
            swatchRow.removeAllViews();
            int curColor = getColorSlot(cfg, targetSlot[0]);
            TextView autoChip = AuroraComponents.makeChip(activity, p,
                AuroraI18n.s(lang, AuroraGlobalStrings.K_DEFAULT_LABEL), curColor == 0, p.accent, v -> {
                    setColorSlot(cfg, targetSlot[0], 0);
                    onChange.run();
                });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.setMarginEnd(AuroraMotion.dp(activity, 6));
            swatchRow.addView(autoChip, alp);

            int hitSz = AuroraMotion.dp(activity, 48);
            int dotSz = AuroraMotion.dp(activity, 36);
            for (int col : AuroraTokens.CURATED_SWATCHES) {
                boolean picked = (curColor & 0xFFFFFF) == (col & 0xFFFFFF) && curColor != 0;
                FrameLayout swWrap = new FrameLayout(activity);
                swWrap.setClickable(true);
                swWrap.setFocusable(true);
                swWrap.setSelected(picked);
                swWrap.setContentDescription(tabNames[targetSlot[0]] + " " + AuroraConfig.formatHexRgb(col));
                AuroraComponents.setButtonRole(swWrap);

                View dot = new View(activity);
                dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.OVAL);
                gd.setColor(col);
                gd.setStroke(AuroraMotion.dp(activity, picked ? 3f : 1.2f),
                    picked ? 0xFFFFFFFF : AuroraTokens.withAlpha(0xFFFFFFFF, 88));
                dot.setBackground(gd);
                swWrap.addView(dot, new FrameLayout.LayoutParams(dotSz, dotSz, Gravity.CENTER));

                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(hitSz, hitSz);
                slp.setMarginEnd(AuroraMotion.dp(activity, 4));
                AuroraMotion.attachSpringPress(swWrap, p);
                swWrap.setOnClickListener(v -> {
                    AuroraMotion.hapticTick(v, p);
                    setColorSlot(cfg, targetSlot[0], col);
                    onChange.run();
                });
                swatchRow.addView(swWrap, slp);
            }
        };

        for (int i = 0; i < 4; i++) {
            final int slot = i;
            tabViews[i] = AuroraComponents.makeChip(activity, p, tabNames[i], slot == targetSlot[0], p.accent, v -> {
                targetSlot[0] = slot;
                for (int k = 0; k < 4; k++) {
                    boolean sel = (k == slot);
                    tabViews[k].setSelected(sel);
                    tabViews[k].setBackground(AuroraGraphics.makePill(activity, p, sel, true, p.accent));
                    tabViews[k].setTextColor(sel ? p.onAccent : p.textSecondary);
                }
                rebuildSwatches.run();
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 3) tlp.setMarginEnd(AuroraMotion.dp(activity, 8));
            tabs.addView(tabViews[i], tlp);
        }
        tabsHsv.addView(tabs);
        card.addView(tabsHsv);
        rebuildSwatches.run();
        swatchScroll.addView(swatchRow);
        card.addView(swatchScroll);

        // Persistent visible Hex label + 48dp LTR input + inline error message
        int hexId = View.generateViewId();
        TextView hexLbl = new TextView(activity);
        hexLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_SET_HEX) + " (#RRGGBB)");
        hexLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hexLbl.setTypeface(Typeface.DEFAULT_BOLD);
        hexLbl.setTextColor(p.textSecondary);
        hexLbl.setLabelFor(hexId);
        hexLbl.setPadding(0, AuroraMotion.dp(activity, 4), 0, AuroraMotion.dp(activity, 4));
        card.addView(hexLbl);

        TextView hexErr = new TextView(activity);
        hexErr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hexErr.setTextColor(AuroraTokens.ensureReadableInk(p.danger, p.cardBase, 4.6));
        hexErr.setVisibility(View.GONE);
        hexErr.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        hexErr.setPadding(0, AuroraMotion.dp(activity, 4), 0, 0);

        LinearLayout hexRow = new LinearLayout(activity);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText hexInput = new EditText(activity);
        hexInput.setId(hexId);
        hexInput.setHint("#00F0FF");
        hexInput.setHintTextColor(p.textMuted);
        hexInput.setTextColor(p.textPrimary);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        hexInput.setTextDirection(View.TEXT_DIRECTION_LTR);
        hexInput.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        hexInput.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        hexInput.setMinHeight(AuroraMotion.dp(activity, 48));
        hexInput.setSingleLine(true);
        hexInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(16) });
        hexInput.setBackground(AuroraGraphics.makePill(activity, p, false, false, 0));
        hexInput.setPaddingRelative(AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 10),
            AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 10));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hlp.setMarginEnd(AuroraMotion.dp(activity, 8));
        hexRow.addView(hexInput, hlp);

        TextView setBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SET_HEX), 1, v -> {
                int parsed = AuroraConfig.parseHexColorOrZero(hexInput.getText().toString());
                if (parsed == 0) {
                    String errMsg = AuroraI18n.s(lang, AuroraGlobalStrings.K_INVALID_HEX);
                    hexErr.setText(errMsg);
                    hexErr.setVisibility(View.VISIBLE);
                    hexInput.setError(errMsg);
                    hexInput.requestFocus();
                    hexErr.announceForAccessibility(errMsg);
                    return;
                }
                hexErr.setVisibility(View.GONE);
                hexInput.setError(null);
                setColorSlot(cfg, targetSlot[0], parsed);
                onChange.run();
            });
        hexRow.addView(setBtn);
        card.addView(hexRow);
        card.addView(hexErr);
        return card;
    }

    private static View buildEffectsSlidersCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onLivePreview, Runnable onReleaseCommit) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_TRANSPARENCY),
            0, 40, 2, cfg.effectiveTransparencyPct(), "%", val -> {
                cfg.snapshotEffectiveToCustom();
                cfg.transparencyPct = val;
                onLivePreview.run();
            }, onReleaseCommit));
        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_GLASS),
            0, 100, 5, cfg.effectiveGlassPct(), "%", val -> {
                cfg.snapshotEffectiveToCustom();
                cfg.glassPct = val;
                onLivePreview.run();
            }, onReleaseCommit));
        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_BLUR),
            0, 24, 2, cfg.effectiveBlurDp(), "dp", val -> {
                cfg.snapshotEffectiveToCustom();
                cfg.blurDp = val;
                onLivePreview.run();
            }, onReleaseCommit));
        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_GLOW),
            0, 100, 5, cfg.effectiveGlowPct(), "%", val -> {
                cfg.snapshotEffectiveToCustom();
                cfg.glowPct = val;
                onLivePreview.run();
            }, onReleaseCommit));
        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_SHADOW),
            0, 100, 5, cfg.effectiveShadowPct(), "%", val -> {
                cfg.snapshotEffectiveToCustom();
                cfg.shadowPct = val;
                onLivePreview.run();
            }, onReleaseCommit));
        card.addView(makeSliderRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_SLIDER_RADIUS),
            8, 28, 2, cfg.cornerRadiusDp, "dp", val -> {
                cfg.cornerRadiusDp = val;
                onLivePreview.run();
            }, onReleaseCommit));
        return card;
    }

    private static View buildLayoutAndIconsCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onChange) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        TextView dLbl = new TextView(activity);
        dLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_DENSITY_TITLE));
        dLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        dLbl.setTypeface(Typeface.DEFAULT_BOLD);
        dLbl.setTextColor(p.textPrimary);
        dLbl.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        card.addView(dLbl);

        HorizontalScrollView dHsv = new HorizontalScrollView(activity);
        dHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout dRow = new LinearLayout(activity);
        dRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] dLabels = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_DENSITY_COMPACT),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_DENSITY_COMFORTABLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_DENSITY_SPACIOUS)
        };
        for (int i = 0; i < 3; i++) {
            final int val = i;
            TextView ch = AuroraComponents.makeChip(activity, p, dLabels[i], cfg.density == val, p.accent, v -> {
                cfg.density = val;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 2) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            dRow.addView(ch, lp);
        }
        dHsv.addView(dRow);
        card.addView(dHsv);

        TextView iLbl = new TextView(activity);
        iLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_ICON_STYLE_TITLE));
        iLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        iLbl.setTypeface(Typeface.DEFAULT_BOLD);
        iLbl.setTextColor(p.textPrimary);
        iLbl.setPadding(0, AuroraMotion.dp(activity, 14), 0, AuroraMotion.dp(activity, 8));
        card.addView(iLbl);

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(AuroraMotion.dp(activity, 20));
        LinearLayout iRow = new LinearLayout(activity);
        iRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] iLabels = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_ICON_SQUIRCLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_ICON_CIRCLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_ICON_OUTLINE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_ICON_HOLO)
        };
        for (int i = 0; i < 4; i++) {
            final int val = i;
            TextView ch = AuroraComponents.makeChip(activity, p, iLabels[i], cfg.iconStyle == val, p.accent, v -> {
                cfg.iconStyle = val;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(AuroraMotion.dp(activity, 6));
            iRow.addView(ch, lp);
        }
        hsv.addView(iRow);
        card.addView(hsv);

        TextView bLbl = new TextView(activity);
        bLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_STYLE_TITLE));
        bLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        bLbl.setTypeface(Typeface.DEFAULT_BOLD);
        bLbl.setTextColor(p.textPrimary);
        bLbl.setPadding(0, AuroraMotion.dp(activity, 14), 0, AuroraMotion.dp(activity, 8));
        card.addView(bLbl);

        HorizontalScrollView bHsv = new HorizontalScrollView(activity);
        bHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout bRow = new LinearLayout(activity);
        bRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] bLabels = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_STYLE_GLASS),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_STYLE_COMPACT),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_STYLE_MINIMAL)
        };
        for (int i = 0; i < 3; i++) {
            final int val = i;
            TextView ch = AuroraComponents.makeChip(activity, p, bLabels[i], cfg.bannerStyle == val, p.accent, v -> {
                cfg.bannerStyle = val;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 2) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            bRow.addView(ch, lp);
        }
        bHsv.addView(bRow);
        card.addView(bHsv);

        card.addView(makeSwitchRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_GLOW_TITLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_BANNER_GLOW_DESC),
            cfg.bannerGlow, checked -> {
                cfg.bannerGlow = checked;
                onChange.run();
            }));
        return card;
    }

    private static View buildMotionAndDisplayCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onChange) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        TextView sLbl = new TextView(activity);
        sLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_MOTION_SPEED_TITLE));
        sLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        sLbl.setTypeface(Typeface.DEFAULT_BOLD);
        sLbl.setTextColor(p.textPrimary);
        sLbl.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        card.addView(sLbl);

        HorizontalScrollView sHsv = new HorizontalScrollView(activity);
        sHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout sRow = new LinearLayout(activity);
        sRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] speeds = { 0, 50, 100, 150 };
        String[] sNames = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_OFF),
            "0.5x",
            "1.0x",
            "1.5x"
        };
        int curSpeed = cfg.effectiveMotionSpeedPct();
        for (int i = 0; i < 4; i++) {
            final int sp = speeds[i];
            TextView ch = AuroraComponents.makeChip(activity, p, sNames[i], curSpeed == sp, p.accent, v -> {
                cfg.snapshotEffectiveToCustom();
                cfg.motionSpeedPct = sp;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 3) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            sRow.addView(ch, lp);
        }
        sHsv.addView(sRow);
        card.addView(sHsv);

        TextView intLbl = new TextView(activity);
        intLbl.setText(AuroraI18n.s(lang, AuroraGlobalStrings.K_MOTION_INTENSITY_TITLE));
        intLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        intLbl.setTypeface(Typeface.DEFAULT_BOLD);
        intLbl.setTextColor(p.textPrimary);
        intLbl.setPadding(0, AuroraMotion.dp(activity, 12), 0, AuroraMotion.dp(activity, 8));
        card.addView(intLbl);

        HorizontalScrollView intHsv = new HorizontalScrollView(activity);
        intHsv.setHorizontalScrollBarEnabled(false);
        LinearLayout intRow = new LinearLayout(activity);
        intRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] intNames = new String[] {
            AuroraI18n.s(lang, AuroraGlobalStrings.K_OFF),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_MOTION_SUBTLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_MOTION_EXPRESSIVE)
        };
        int curInt = cfg.effectiveMotionIntensity();
        for (int i = 0; i < 3; i++) {
            final int val = i;
            TextView ch = AuroraComponents.makeChip(activity, p, intNames[i], curInt == val, p.accent, v -> {
                cfg.snapshotEffectiveToCustom();
                cfg.motionIntensity = val;
                onChange.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < 2) lp.setMarginEnd(AuroraMotion.dp(activity, 8));
            intRow.addView(ch, lp);
        }
        intHsv.addView(intRow);
        card.addView(intHsv);

        card.addView(makeSwitchRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_AMBIENT_TITLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_AMBIENT_DESC),
            cfg.effectiveAmbientEnabled(), checked -> {
                cfg.snapshotEffectiveToCustom();
                cfg.ambientEffects = checked;
                onChange.run();
            }));
        card.addView(makeSwitchRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_HAPTICS_TITLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_HAPTICS_DESC),
            cfg.haptics, checked -> {
                cfg.haptics = checked;
                onChange.run();
            }));
        float hz = AuroraMotion.detectRefreshRate(activity);
        card.addView(makeSwitchRow(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_HIGH_REFRESH_TITLE),
            AuroraI18n.s(lang, AuroraGlobalStrings.K_HIGH_REFRESH_DESC)
                + String.format(Locale.US, " (%.0f Hz)", hz),
            cfg.highRefreshRate, checked -> {
                cfg.highRefreshRate = checked;
                onChange.run();
            }));
        return card;
    }

    private static View buildBackupResetCard(Activity activity, AuroraConfig cfg,
            AuroraTokens.AuroraPalette p, String lang, Runnable onReload) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        boolean largeText = activity.getResources().getConfiguration().fontScale >= 1.5f;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        TextView exp = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_EXPORT_JSON), 1, v -> {
                try {
                    String json = cfg.toJson();
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Aurora X0R Theme", json));
                        Toast.makeText(activity,
                            AuroraI18n.s(lang, AuroraGlobalStrings.K_EXPORTED_CLIPBOARD),
                            Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) { }
            });
        TextView imp = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_IMPORT_JSON), 1, v -> {
                CharSequence txt = null;
                try {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = cm != null ? cm.getPrimaryClip() : null;
                    if (clip != null && clip.getItemCount() > 0) {
                        ClipData.Item item = clip.getItemAt(0);
                        txt = item != null ? item.getText() : null;
                    }
                } catch (Throwable ignored) { }
                AuroraConfig parsed = (txt != null && txt.length() <= AuroraConfig.MAX_IMPORT_CHARS)
                    ? AuroraConfig.parseJsonOrNull(txt.toString()) : null;
                if (parsed != null) {
                    copyFields(parsed, cfg);
                    Toast.makeText(activity,
                        AuroraI18n.s(lang, AuroraGlobalStrings.K_IMPORTED_OK),
                        Toast.LENGTH_SHORT).show();
                    onReload.run();
                } else {
                    Toast.makeText(activity,
                        AuroraI18n.s(lang, AuroraGlobalStrings.K_IMPORT_INVALID),
                        Toast.LENGTH_SHORT).show();
                }
            });
        TextView rst = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(lang, AuroraGlobalStrings.K_RESET), 2, v -> {
                copyFields(new AuroraConfig(), cfg);
                Toast.makeText(activity,
                    AuroraI18n.s(lang, AuroraGlobalStrings.K_RESET_DONE),
                    Toast.LENGTH_SHORT).show();
                onReload.run();
            });
        if (largeText) {
            int vGap = AuroraMotion.dp(activity, 8);
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            b1.bottomMargin = vGap;
            LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            b2.bottomMargin = vGap;
            LinearLayout.LayoutParams b3 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            row.addView(exp, b1);
            row.addView(imp, b2);
            row.addView(rst, b3);
        } else {
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            b1.setMarginEnd(AuroraMotion.dp(activity, 6));
            LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            b2.setMarginEnd(AuroraMotion.dp(activity, 6));
            LinearLayout.LayoutParams b3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(exp, b1);
            row.addView(imp, b2);
            row.addView(rst, b3);
        }
        card.addView(row);
        return card;
    }

    private interface BoolConsumer { void accept(boolean v); }
    private interface IntConsumer { void accept(int v); }

    private static View makeSwitchRow(Activity activity, AuroraTokens.AuroraPalette p,
            String title, String sub, boolean checked, BoolConsumer onToggle) {
        return AuroraComponents.makeSwitchRow(activity, p, title, sub, checked, (v, isChecked) -> onToggle.accept(isChecked));
    }

    private static View makeSliderRow(Activity activity, AuroraTokens.AuroraPalette p,
            String label, int min, int max, int step, int value, String unit,
            IntConsumer onDrag, Runnable onRelease) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, AuroraMotion.dp(activity, 4), 0, AuroraMotion.dp(activity, 4));

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView t = new TextView(activity);
        t.setText(label);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        t.setTextColor(p.textPrimary);
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valView = new TextView(activity);
        valView.setText(value + unit);
        valView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        valView.setTypeface(Typeface.DEFAULT_BOLD);
        valView.setTextColor(p.accentInk);
        top.addView(valView);
        box.addView(top);

        AuroraComponents.AuroraSlider slider = new AuroraComponents.AuroraSlider(activity, p, min, max, step, value);
        slider.setUnit(unit);
        slider.setContentDescription(label);
        slider.setOnSliderChangeListener((v, fromUser) -> {
            valView.setText(v + unit);
            if (fromUser && onDrag != null) onDrag.accept(v);
        });
        if (onRelease != null) {
            slider.setOnSliderReleaseListener(onRelease);
        }
        box.addView(slider, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    private static int getColorSlot(AuroraConfig cfg, int slot) {
        switch (slot) {
            case 1: return cfg.customSecondary;
            case 2: return cfg.customBg;
            case 3: return cfg.customSurface;
            default: return cfg.customAccent;
        }
    }

    private static void setColorSlot(AuroraConfig cfg, int slot, int color) {
        switch (slot) {
            case 1: cfg.customSecondary = color; break;
            case 2: cfg.customBg = color; break;
            case 3: cfg.customSurface = color; break;
            default: cfg.customAccent = color; break;
        }
    }

    private static void copyFields(AuroraConfig src, AuroraConfig dst) {
        dst.perfMode = src.perfMode;
        dst.themePreset = src.themePreset;
        dst.surfaceMode = src.surfaceMode;
        dst.materialYou = src.materialYou;
        dst.customAccent = src.customAccent;
        dst.customSecondary = src.customSecondary;
        dst.customBg = src.customBg;
        dst.customSurface = src.customSurface;
        dst.transparencyPct = src.transparencyPct;
        dst.glassPct = src.glassPct;
        dst.blurDp = src.blurDp;
        dst.glowPct = src.glowPct;
        dst.shadowPct = src.shadowPct;
        dst.cornerRadiusDp = src.cornerRadiusDp;
        dst.density = src.density;
        dst.iconStyle = src.iconStyle;
        dst.motionSpeedPct = src.motionSpeedPct;
        dst.motionIntensity = src.motionIntensity;
        dst.ambientEffects = src.ambientEffects;
        dst.haptics = src.haptics;
        dst.highRefreshRate = src.highRefreshRate;
        dst.bannerStyle = src.bannerStyle;
        dst.bannerGlow = src.bannerGlow;
    }
}
