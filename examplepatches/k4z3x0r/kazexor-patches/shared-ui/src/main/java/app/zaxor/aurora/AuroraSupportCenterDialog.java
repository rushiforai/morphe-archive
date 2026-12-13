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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Unified Global In-App Support & Feedback Center for Aurora X0R across all patched applications.
 *
 * <p>Provides:
 * <ul>
 *   <li>Direct GitHub Issues reporting, Feature Requests, and Issue Search (zero embedded tokens).</li>
 *   <li>Direct Developer Email ({@link AuroraSupportConfig#DEVELOPER_EMAIL}) via {@code mailto:}
 *       with safe clipboard fallback and zero silent background sending.</li>
 *   <li>Truthful Telegram channel status (explicitly unconfigured when no official channel exists).</li>
 *   <li>Interactive, fully editable, privacy-redacted diagnostic report preview with explicit
 *       opt-in toggles and public GitHub visibility warning.</li>
 *   <li>100% localized across all 200+ distinct supported languages with full RTL layout & icon mirroring.</li>
 * </ul>
 */
public final class AuroraSupportCenterDialog {
    private AuroraSupportCenterDialog() { }

    /** Optional per-app provider returning non-sensitive active patch flags & last error excerpt. */
    public interface SupportDiagnosticsProvider {
        String getNonSensitiveFlagsSummary();
        String getLastErrorExcerpt();
        /** Optional: returns true when the app's local diagnostic/bug logger is currently turned OFF. */
        default boolean isLoggingDisabled() { return false; }
        /** Optional: enables local diagnostic/bug logging live (returns true if state changed to ON). */
        default boolean enableLoggingNow(Activity activity) { return false; }
    }

    private static final Map<String, SupportDiagnosticsProvider> PROVIDERS = new ConcurrentHashMap<>();

    /** Registers an optional app-specific non-sensitive diagnostic provider (keyed by appName or package). */
    public static void registerDiagnosticsProvider(String key, SupportDiagnosticsProvider provider) {
        if (key == null || key.trim().isEmpty()) return;
        if (provider == null) {
            PROVIDERS.remove(key.trim());
        } else {
            PROVIDERS.put(key.trim(), provider);
        }
    }

    private static SupportDiagnosticsProvider findProvider(Activity activity, AuroraTokens.BrandSpec brand) {
        if (brand != null && brand.appName != null) {
            SupportDiagnosticsProvider p = PROVIDERS.get(brand.appName.trim());
            if (p != null) return p;
        }
        if (activity != null) {
            try {
                SupportDiagnosticsProvider p = PROVIDERS.get(activity.getPackageName());
                if (p != null) return p;
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static final int[] CATEGORY_KEYS = new int[] {
        AuroraGlobalStrings.K_CAT_CRASH,
        AuroraGlobalStrings.K_CAT_STARTUP,
        AuroraGlobalStrings.K_CAT_LOGIN,
        AuroraGlobalStrings.K_CAT_BROKEN_FEATURE,
        AuroraGlobalStrings.K_CAT_PATCH_CONFLICT,
        AuroraGlobalStrings.K_CAT_PERFORMANCE,
        AuroraGlobalStrings.K_CAT_SETTINGS,
        AuroraGlobalStrings.K_CAT_TRANSLATION,
        AuroraGlobalStrings.K_CAT_COMPAT,
        AuroraGlobalStrings.K_CAT_UI_MOTION,
        AuroraGlobalStrings.K_CAT_INSTALL,
        AuroraGlobalStrings.K_CAT_UPDATE,
        AuroraGlobalStrings.K_CAT_OTHER
    };

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand,
            int activeCount, int appliedCount, String languageMode) {
        return show(activity, brand, activeCount, appliedCount, languageMode, null, null);
    }

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand,
            int activeCount, int appliedCount, String languageMode,
            String nonSensitiveFlagsSummary, String appCrashExcerpt) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        final String uiLang = AuroraI18n.resolveEffective(
            languageMode != null ? languageMode : AuroraConfig.getLanguageMode(activity));
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final SupportDiagnosticsProvider provider = findProvider(activity, brand);
        final AuroraDiagnosticReport.SupportContext[] supportCtxRef = new AuroraDiagnosticReport.SupportContext[] {
            collectSupportContext(activity, brand, activeCount, appliedCount, nonSensitiveFlagsSummary, appCrashExcerpt, provider)
        };

        Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, uiLang);
        dialog.setContentView(host);

        final int[] screenMode = { 0 }; // 0 = Main Hub, 1 = Bug Composer, 2 = Feature Composer, 3 = Error History
        final AuroraDiagnosticReport.ReportDraft draft = new AuroraDiagnosticReport.ReportDraft();
        draft.categoryLabel = AuroraI18n.s(uiLang, CATEGORY_KEYS[0]);
        final int[] selectedCatIdx = { 0 };
        final String[] manualPreviewOverride = { null };

        final Runnable[] render = new Runnable[1];
        final Runnable refreshContextAndRender = () -> {
            supportCtxRef[0] = collectSupportContext(
                activity, brand, activeCount, appliedCount, nonSensitiveFlagsSummary, appCrashExcerpt, provider);
            render[0].run();
        };
        render[0] = () -> {
            AuroraConfig liveCfg = AuroraConfig.load(activity);
            AuroraTokens.AuroraPalette liveP = AuroraTokens.resolve(activity, liveCfg, brand);
            final AuroraDiagnosticReport.SupportContext supportCtx = supportCtxRef[0];
            host.setBackground(AuroraGraphics.makeCanvasBackground(liveP));
            Window dw = dialog.getWindow();
            if (dw != null) AuroraMotion.applyWindowChrome(dw, liveP, liveCfg);
            host.removeAllViews();
            View content;
            if (screenMode[0] == 0) {
                content = buildHubView(activity, brand, liveP, uiLang, supportCtx, provider, dialog,
                    () -> {
                        draft.isFeatureRequest = false;
                        draft.includeCrashExcerpt = true;
                        draft.isTranslationIssue = (CATEGORY_KEYS[selectedCatIdx[0]] == AuroraGlobalStrings.K_CAT_TRANSLATION);
                        screenMode[0] = 1;
                        render[0].run();
                    },
                    () -> {
                        draft.isFeatureRequest = false;
                        draft.includeCrashExcerpt = true;
                        draft.categoryLabel = AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CAT_CRASH);
                        screenMode[0] = 1;
                        render[0].run();
                    },
                    () -> {
                        draft.isFeatureRequest = true;
                        draft.includeCrashExcerpt = false;
                        draft.isTranslationIssue = false;
                        screenMode[0] = 2;
                        render[0].run();
                    },
                    () -> {
                        screenMode[0] = 3;
                        render[0].run();
                    },
                    refreshContextAndRender);
            } else if (screenMode[0] == 3) {
                content = buildErrorHistoryView(activity, liveP, uiLang, supportCtx, draft, dialog,
                    () -> {
                        screenMode[0] = 0;
                        render[0].run();
                    });
            } else {
                content = buildComposerView(activity, liveP, uiLang, supportCtx, provider, draft, selectedCatIdx,
                    manualPreviewOverride, dialog, refreshContextAndRender,
                    () -> {
                        screenMode[0] = 0;
                        render[0].run();
                    });
            }
            host.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            String announcement = screenMode[0] == 0
                ? AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TITLE)
                : (screenMode[0] == 3
                    ? AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_ERROR_HISTORY)
                    : AuroraI18n.s(uiLang, draft.isFeatureRequest
                        ? AuroraGlobalStrings.K_SUPPORT_REQUEST_FEATURE
                        : AuroraGlobalStrings.K_SUPPORT_REPORT_BUG));
            host.post(() -> {
                try {
                    host.announceForAccessibility(announcement);
                } catch (Throwable ignored) { }
            });
        };

        render[0].run();
        AuroraComponents.attachLiveSystemThemeObserver(activity, dialog, () -> {
            if (AuroraConfig.load(activity).isFollowSystem()) {
                render[0].run();
            }
        });
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        return dialog;
    }

    private static AuroraDiagnosticReport.SupportContext collectSupportContext(
            Activity activity, AuroraTokens.BrandSpec brand,
            int activeCount, int appliedCount, String nonSensitiveFlagsSummary,
            String appCrashExcerpt, SupportDiagnosticsProvider provider) {
        String flags = nonSensitiveFlagsSummary;
        String crash = appCrashExcerpt;
        if (provider != null) {
            try {
                if (flags == null || flags.isEmpty()) flags = provider.getNonSensitiveFlagsSummary();
            } catch (Throwable ignored) { }
            try {
                if (crash == null || crash.isEmpty()) crash = provider.getLastErrorExcerpt();
            } catch (Throwable ignored) { }
        }
        return AuroraDiagnosticReport.SupportContext.collect(
            activity, brand, activeCount, appliedCount, flags, crash);
    }

    private static boolean isProviderLoggingDisabled(SupportDiagnosticsProvider provider) {
        if (provider == null) return false;
        try {
            return provider.isLoggingDisabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Renders a high-clarity Live Log Readiness Status Card so users immediately see whether a
     * redacted crash/error log is ready to attach, missing (with repro steps), or turned OFF
     * (with a 1-tap enable button).
     */
    private static View buildLogReadinessCard(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, SupportDiagnosticsProvider provider, Runnable onRefresh) {
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        AuroraDiagnosticReport.LogReadiness readiness = AuroraDiagnosticReport.assessLogReadiness(
            activity, ctx, isProviderLoggingDisabled(provider));

        int accentColor;
        String titleText;
        String bodyText;
        if (readiness.state == AuroraDiagnosticReport.LogReadinessState.LOG_READY) {
            accentColor = p.success;
            titleText = isVi
                ? ("\u2713 \u0110\u00e3 s\u1eb5n s\u00e0ng Log l\u1ed7i s\u1ea1ch (" + readiness.lineCount + " d\u00f2ng \u2022 \u0111\u00e3 che b\u00ed m\u1eadt)")
                : ("\u2713 Clean Error Log Ready (" + readiness.lineCount + " lines \u2022 PII-redacted)");
            bodyText = isVi
                ? "Log ch\u1ee9a s\u1eb5n d\u1ea5u v\u1ebft l\u1ed7i v\u00e0 c\u1ea5u h\u00ecnh b\u1ea3n v\u00e1 (kh\u00f4ng ch\u1ee9a tin nh\u1eafn, S\u0110T hay m\u1eadt kh\u1ea9u). G\u1eedi k\u00e8m log n\u00e0y \u0111\u1ec3 Dev s\u1eeda nhanh g\u1ea5p 10 l\u1ea7n!"
                : "Contains redacted error trace & patch config (zero messages, phone numbers, or passwords). Attach this log so we can pinpoint and fix the bug 10x faster!";
        } else if (readiness.state == AuroraDiagnosticReport.LogReadinessState.LOGGING_DISABLED) {
            accentColor = p.danger;
            titleText = isVi
                ? "\u26a0 Ghi nh\u1eadt k\u00fd l\u1ed7i \u0111ang T\u1eaeT"
                : "\u26a0 Diagnostic Logging is OFF";
            bodyText = isVi
                ? "Khi t\u1eaft ghi log, Dev s\u1ebd kh\u00f4ng th\u1ea5y d\u00f2ng code g\u00e2y v\u0103ng/l\u1ed7i. B\u1ea5m n\u00fat b\u00ean d\u01b0\u1edbi \u0111\u1ec3 b\u1eadt ghi log ngay, g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n r\u1ed3i quay l\u1ea1i g\u1eedi nh\u00e9!"
                : "Without logs, we cannot see which hook crashed. Tap below to turn logging ON, reproduce the issue once, then return here to send the clean log.";
        } else {
            accentColor = p.warning;
            titleText = isVi
                ? "\u24d8 Ch\u01b0a ghi nh\u1eadn log crash m\u1edbi trong phi\u00ean n\u00e0y"
                : "\u24d8 No Crash / Error Captured Yet";
            bodyText = isVi
                ? "M\u1eb9o \u0111\u1ec3 Dev s\u1eeda \u0111\u00fang l\u1ed7i trong 1 n\u1ed1t nh\u1ea1c: (1) Thao t\u00e1c g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n \u2192 (2) M\u1edf l\u1ea1i m\u1ee5c n\u00e0y \u2192 (3) B\u1ea5m [Xu\u1ea5t .ZIP] (l\u01b0u th\u1eb3ng v\u00e0o Downloads/KazeXorLogs) ho\u1eb7c [M\u1edf GitHub]."
                : "Tip for fastest fix: (1) Trigger the bug once \u2192 (2) Reopen this screen \u2192 (3) Tap [Export .ZIP] (saved straight to Downloads/KazeXorLogs) or [Open GitHub].";
        }

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 12);
        card.setPaddingRelative(pad, pad, pad, pad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, true, false, accentColor));

        TextView t = new TextView(activity);
        t.setText(titleText);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(AuroraTokens.ensureReadableInk(accentColor, p.cardBase, 4.6));
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        card.addView(t);

        TextView b = new TextView(activity);
        b.setText(bodyText);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        b.setTextColor(p.textSecondary);
        b.setLineSpacing(AuroraMotion.dp(activity, 2), 1.05f);
        b.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        b.setPadding(0, AuroraMotion.dp(activity, 4), 0, 0);
        card.addView(b);

        if (readiness.state == AuroraDiagnosticReport.LogReadinessState.LOGGING_DISABLED && provider != null) {
            TextView enableBtn = AuroraComponents.makeButton(activity, p,
                isVi ? "B\u1eadt ghi nh\u1eadt k\u00fd l\u1ed7i ngay (1 ch\u1ea1m)" : "Enable Diagnostic Logging Now (1-Tap)",
                0, v -> {
                    boolean enabled = false;
                    try {
                        enabled = provider.enableLoggingNow(activity);
                    } catch (Throwable ignored) { }
                    Toast.makeText(activity,
                        enabled
                            ? (isVi ? "\u0110\u00e3 b\u1eadt ghi nh\u1eadt k\u00fd l\u1ed7i! H\u00e3y g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n r\u1ed3i g\u1eedi b\u00e1o c\u00e1o nh\u00e9."
                                : "Logging enabled! Trigger the issue once, then return here to send the log.")
                            : (isVi ? "H\u00e3y b\u1eadt Nh\u1eadt k\u00fd l\u1ed7i trong C\u00e0i \u0111\u1eb7t \u1ee9ng d\u1ee5ng."
                                : "Please enable Diagnostic Logging in app settings."),
                        Toast.LENGTH_LONG).show();
                    if (onRefresh != null) onRefresh.run();
                });
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = AuroraMotion.dp(activity, 8);
            card.addView(enableBtn, elp);
        }
        return card;
    }

    private static View buildHubView(Activity activity, AuroraTokens.BrandSpec brand,
            AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, SupportDiagnosticsProvider provider, Dialog dialog,
            Runnable onReportBug, Runnable onReportCrash, Runnable onRequestFeature,
            Runnable onOpenErrorHistory, Runnable onRefresh) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 12));

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.SUPPORT, p.accent, p);
        int mSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(mSz, mSz);
        mlp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(med, mlp);

        LinearLayout tCol = new LinearLayout(activity);
        tCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        tCol.addView(title);

        TextView sub = new TextView(activity);
        boolean isViHeader = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        sub.setText(isViHeader
            ? "B\u00e1o l\u1ed7i, g\u00f3p \u00fd ho\u1eb7c g\u1eedi log s\u1ea1ch"
            : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SUBTITLE));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(p.textSecondary);
        sub.setMaxLines(2);
        tCol.addView(sub);
        LinearLayout.LayoutParams tColLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tColLp.setMarginEnd(AuroraMotion.dp(activity, 12));
        header.addView(tCol, tColLp);

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(AuroraMotion.dp(activity, 18));
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, AuroraMotion.dp(activity, 4), 0, AuroraMotion.dp(activity, 20));

        // Context summary strip
        LinearLayout metaCard = new LinearLayout(activity);
        metaCard.setOrientation(LinearLayout.VERTICAL);
        int mPad = AuroraMotion.dp(activity, 12);
        metaCard.setPaddingRelative(mPad, mPad, mPad, mPad);
        metaCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, p.accent));
        TextView metaTitle = new TextView(activity);
        metaTitle.setText("\u2066" + ctx.appName + " • v" + AuroraDiagnosticReport.stripLeadingV(ctx.bundleVersion) + "\u2069");
        metaTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        metaTitle.setTypeface(Typeface.DEFAULT_BOLD);
        metaTitle.setTextColor(p.textPrimary);
        metaTitle.setGravity(Gravity.START);
        metaTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        metaCard.addView(metaTitle);

        TextView metaSub = new TextView(activity);
        String shortVer = AuroraHubChrome.compactHostVersion(ctx.hostVersion);
        metaSub.setText("\u2066" + ctx.packageName + " \u2022 v" + shortVer + "\u2069\n"
            + "\u2066" + ctx.androidVersionLabel + " (API " + ctx.apiLevel + ") \u2022 " + ctx.deviceModel + "\u2069");
        metaSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        metaSub.setTextColor(p.textSecondary);
        metaSub.setLineSpacing(AuroraMotion.dp(activity, 2), 1.0f);
        metaSub.setGravity(Gravity.START);
        metaSub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        metaSub.setPadding(0, AuroraMotion.dp(activity, 4), 0, 0);
        metaCard.addView(metaSub);
        LinearLayout.LayoutParams mcLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mcLp.bottomMargin = AuroraMotion.dp(activity, 10);
        body.addView(metaCard, mcLp);

        int gap = AuroraMotion.dp(activity, 9);
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));

        // 0. Live Log Readiness Card (immediately shows Ready / OFF / No Crash Yet + 1-tap enable)
        LinearLayout.LayoutParams lrLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrLp.bottomMargin = AuroraMotion.dp(activity, 10);
        body.addView(buildLogReadinessCard(activity, p, uiLang, ctx, provider, onRefresh), lrLp);

        // 1. Crystal-Clear 3-Step Guide Card + 1-Tap Quick Log Export / Copy / Telegram Share Strip
        LinearLayout guideCard = new LinearLayout(activity);
        guideCard.setOrientation(LinearLayout.VERTICAL);
        int gPad = AuroraMotion.dp(activity, 13);
        guideCard.setPaddingRelative(gPad, gPad, gPad, gPad);
        guideCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, true, false, p.info));

        TextView guideTitle = new TextView(activity);
        guideTitle.setText(isVi
            ? "H\u01b0\u1edbng d\u1eabn xu\u1ea5t Log (GitHub & Telegram)"
            : "How to Export & Send Clean Logs");
        guideTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        guideTitle.setTypeface(Typeface.DEFAULT_BOLD);
        guideTitle.setTextColor(p.textPrimary);
        guideTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        guideCard.addView(guideTitle);

        String[] stepTexts = isVi
            ? new String[] {
                "B\u1ea5m [Xu\u1ea5t .ZIP] (l\u01b0u th\u1eb3ng v\u00e0o Downloads/KazeXorLogs) ho\u1eb7c [Ch\u00e9p Log] \u2014 t\u1ef1 \u0111\u1ed9ng t\u1ea9y s\u1ea1ch m\u1eadt kh\u1ea9u, cookie, token & S\u0110T.",
                "B\u1ea5m [B\u00e1o l\u1ed7i] \u0111\u1ec3 m\u1edf GitHub Issues \u0111i\u1ec1n s\u1eb5n \u2192 ch\u1ecdn n\u00fat \u0111\u00ednh k\u00e8m (\ud83d\udcce) \u2192 l\u1ea5y t\u1ec7p .ZIP trong th\u01b0 m\u1ee5c T\u1ea3i xu\u1ed1ng (Downloads) / KazeXorLogs.",
                "Ho\u1eb7c b\u1ea5m [Telegram] \u0111\u1ec3 g\u1eedi th\u1eb3ng b\u1ea3n log s\u1ea1ch sang \u1ee9ng d\u1ee5ng Telegram / Chia s\u1ebb Android."
            }
            : new String[] {
                "Tap [Export .ZIP] (saved straight to Downloads/KazeXorLogs) or [Copy Log] \u2014 passwords, cookies, tokens & PII are auto-redacted.",
                "Tap [Report Bug] to open pre-filled GitHub Issues \u2192 tap Attach (\ud83d\udcce) \u2192 pick the .ZIP in Downloads/KazeXorLogs.",
                "Or tap [Telegram] to share the clean log straight to Telegram / Android Share Sheet."
            };
        LinearLayout stepsBox = new LinearLayout(activity);
        stepsBox.setOrientation(LinearLayout.VERTICAL);
        stepsBox.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 10));
        for (int si = 0; si < stepTexts.length; si++) {
            LinearLayout sRow = new LinearLayout(activity);
            sRow.setOrientation(LinearLayout.HORIZONTAL);
            sRow.setGravity(Gravity.TOP);
            TextView numBadge = new TextView(activity);
            numBadge.setText(String.valueOf(si + 1));
            numBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            numBadge.setTypeface(Typeface.DEFAULT_BOLD);
            numBadge.setGravity(Gravity.CENTER);
            numBadge.setTextColor(AuroraTokens.ensureReadableInk(p.info, p.cardBase, 4.8));
            GradientDrawable nbBg = new GradientDrawable();
            nbBg.setShape(GradientDrawable.OVAL);
            nbBg.setColor(AuroraTokens.withAlpha(p.info, p.dark ? 48 : 30));
            numBadge.setBackground(nbBg);
            int nbSz = AuroraMotion.dp(activity, 20);
            LinearLayout.LayoutParams nbLp = new LinearLayout.LayoutParams(nbSz, nbSz);
            nbLp.topMargin = AuroraMotion.dp(activity, 1);
            nbLp.setMarginEnd(AuroraMotion.dp(activity, 8));
            sRow.addView(numBadge, nbLp);

            TextView stTv = new TextView(activity);
            stTv.setText(stepTexts[si]);
            stTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            stTv.setTextColor(p.textSecondary);
            stTv.setLineSpacing(AuroraMotion.dp(activity, 2), 1.05f);
            stTv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            sRow.addView(stTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (si < stepTexts.length - 1) srLp.bottomMargin = AuroraMotion.dp(activity, 6);
            stepsBox.addView(sRow, srLp);
        }
        guideCard.addView(stepsBox);

        // Quick 1-Tap Log Bar right on the Hub: [Export .ZIP] [Copy Log] [Telegram]
        LinearLayout quickLogRow = new LinearLayout(activity);
        quickLogRow.setOrientation(LinearLayout.HORIZONTAL);
        int qGap = AuroraMotion.dp(activity, 6);

        AuroraDiagnosticReport.ReportDraft hubQuickDraft = new AuroraDiagnosticReport.ReportDraft();
        hubQuickDraft.includeDeviceMeta = true;
        hubQuickDraft.includePatchMeta = true;
        hubQuickDraft.includeCrashExcerpt = true;

        TextView quickZipBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "Xu\u1ea5t .ZIP" : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EXPORT_ZIP), 0, v ->
                runExportAsync(activity, p, uiLang, ctx, hubQuickDraft, () ->
                    AuroraDiagnosticReport.exportReportZip(activity, ctx, hubQuickDraft, null)));
        TextView quickCopyBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "Ch\u00e9p Log" : "Copy Log", 1, v -> {
                String clean = AuroraRedactor.redactSecrets(
                    AuroraDiagnosticReport.buildMarkdownBody(ctx, hubQuickDraft));
                AuroraDiagnosticReport.copyToClipboard(activity, "KazeXor Support Report", clean, true);
                Toast.makeText(activity,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORT_COPIED),
                    Toast.LENGTH_SHORT).show();
            });
        TextView quickTgBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "Telegram" : "Telegram", 1, v -> {
                String clean = AuroraRedactor.redactSecrets(
                    AuroraDiagnosticReport.buildMarkdownBody(ctx, hubQuickDraft));
                String subject = AuroraDiagnosticReport.buildEmailSubject(ctx, hubQuickDraft);
                AuroraDiagnosticReport.shareToTelegramOrChooser(activity, subject, clean, uiLang);
            });
        LinearLayout.LayoutParams q1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        q1.setMarginEnd(qGap);
        LinearLayout.LayoutParams q2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        q2.setMarginEnd(qGap);
        quickLogRow.addView(quickZipBtn, q1);
        quickLogRow.addView(quickCopyBtn, q2);
        quickLogRow.addView(quickTgBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        guideCard.addView(quickLogRow);

        TextView fullGuideLink = AuroraComponents.makeChip(activity, p,
            isVi ? "Xem h\u01b0\u1edbng d\u1eabn chi ti\u1ebft t\u1eebng b\u01b0\u1edbc (GitHub & Telegram)"
                : "View Full Step-by-Step Guide (GitHub & Telegram)",
            false, p.info, v -> showFeedbackGuideModal(activity, p, uiLang, ctx, hubQuickDraft));
        LinearLayout.LayoutParams fgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fgLp.topMargin = AuroraMotion.dp(activity, 8);
        guideCard.addView(fullGuideLink, fgLp);

        LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gLp.bottomMargin = AuroraMotion.dp(activity, 12);
        body.addView(guideCard, gLp);

        if (AuroraDiagnosticReport.hasPreviousSessionCrash(activity)) {
            addActionCard(body, activity, p, AuroraGraphics.Icon.SHIELD, p.warning,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CAT_CRASH),
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_PREV_CRASH_BANNER),
                true, gap, v -> onReportCrash.run());
        }

        body.addView(AuroraComponents.makeSectionHeading(activity, p,
            isVi ? "B\u00e1o l\u1ed7i & Ph\u1ea3n h\u1ed3i (GitHub)" : "Bug Reports & Feedback (GitHub)"));

        addActionCard(body, activity, p, AuroraGraphics.Icon.BUG, p.danger,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORT_BUG),
            isVi ? "T\u1ea1o b\u00e1o c\u00e1o chu\u1ea9n k\u00e8m log \u0111\u00e3 \u1ea9n d\u1eef\u00A0li\u1ec7u nh\u1ea1y\u00A0c\u1ea3m"
                : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORT_BUG_DESC),
            true, gap, v -> onReportBug.run());

        addActionCard(body, activity, p, AuroraGraphics.Icon.SPARKLE, p.accent,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REQUEST_FEATURE),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REQUEST_FEATURE_DESC),
            true, gap, v -> onRequestFeature.run());

        addActionCard(body, activity, p, AuroraGraphics.Icon.SEARCH, p.info,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SEARCH_ISSUES),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SEARCH_ISSUES_DESC),
            true, gap, v -> AuroraDiagnosticReport.openHttpsUrl(activity, AuroraSupportConfig.GITHUB_ISSUES_URL, uiLang));

        body.addView(AuroraComponents.makeSectionHeading(activity, p,
            isVi ? "Telegram, Email & K\u00eanh Ch\u00ednh Th\u1ee9c" : "Telegram, Email & Official Channels"));

        if (AuroraSupportConfig.hasTelegramSupport()) {
            addActionCard(body, activity, p, AuroraGraphics.Icon.SUPPORT, p.info,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TELEGRAM),
                AuroraSupportConfig.TELEGRAM_SUPPORT_URL,
                true, gap, v -> AuroraDiagnosticReport.openHttpsUrl(activity, AuroraSupportConfig.TELEGRAM_SUPPORT_URL, uiLang));
        } else {
            String tgDesc = AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TELEGRAM_UNCONFIGURED)
                + (isVi
                    ? " \u2022 Ch\u1ea1m \u0111\u1ec3 m\u1edf h\u01b0\u1edbng d\u1eabn & g\u1eedi log s\u1ea1ch qua app Telegram"
                    : " \u2022 Tap for log-sharing guide & direct Telegram Share");
            addActionCard(body, activity, p, AuroraGraphics.Icon.SUPPORT, p.info,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TELEGRAM),
                tgDesc,
                true, gap, v -> showTelegramGuideModal(activity, p, uiLang, ctx, hubQuickDraft));
        }

        addActionCard(body, activity, p, AuroraGraphics.Icon.MAIL, p.accentSecondary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EMAIL_DEV),
            AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_SUPPORT_EMAIL_DEV_DESC, AuroraSupportConfig.DEVELOPER_EMAIL),
            true, gap, v -> {
                AuroraDiagnosticReport.ReportDraft quickDraft = new AuroraDiagnosticReport.ReportDraft();
                quickDraft.isFeatureRequest = false;
                quickDraft.includeDeviceMeta = true;
                quickDraft.includePatchMeta = true;
                quickDraft.includeCrashExcerpt = false;
                String subject = AuroraDiagnosticReport.buildEmailSubject(ctx, quickDraft);
                String reportBody = AuroraDiagnosticReport.buildMarkdownBody(ctx, quickDraft);
                AuroraDiagnosticReport.launchEmailComposer(activity, subject, reportBody, uiLang);
            });

        addActionCard(body, activity, p, AuroraGraphics.Icon.LINK, p.success,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_GITHUB_PROJECT),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_GITHUB_PROJECT_DESC),
            true, gap, v -> AuroraDiagnosticReport.openHttpsUrl(activity, AuroraSupportConfig.GITHUB_REPO_URL, uiLang));

        body.addView(AuroraComponents.makeSectionHeading(activity, p,
            isVi ? "Ch\u1ea9n \u0111o\u00e1n & C\u1ee9u h\u1ed9" : "Diagnostics & Safe Recovery"));

        int errCount = AuroraDiagnosticReport.getErrorHistory(activity).size();
        addActionCard(body, activity, p, AuroraGraphics.Icon.INFO, p.warning,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_ERROR_HISTORY),
            AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_SUPPORT_ERROR_HISTORY_DESC, errCount),
            true, gap, v -> onOpenErrorHistory.run());

        addActionCard(body, activity, p, AuroraGraphics.Icon.SPARKLE, p.info,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TROUBLESHOOTING),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TROUBLESHOOTING_DESC),
            true, gap, v -> showTroubleshootingModal(activity, p, uiLang));

        addActionCard(body, activity, p, AuroraGraphics.Icon.GLOBE, p.accent,
            isVi ? "Kiểm tra bản KazeXor X0R mới (Thủ công)" : "Check Latest KazeXor X0R Release (Manual)",
            isVi ? "100% chủ động khi bạn bấm • Không tự kết nối ngầm • Đọc bản phát hành chính thức trên GitHub"
                : "100% user-initiated • Zero background pings • Checks official GitHub release manifest",
            true, gap, v -> AuroraUpdateRadar.checkNowAsync(activity, brand, uiLang));

        // Safe Recovery Mode toggle card
        LinearLayout recoveryCard = new LinearLayout(activity);
        recoveryCard.setOrientation(LinearLayout.VERTICAL);
        int rPad = AuroraMotion.dp(activity, 13);
        recoveryCard.setPaddingRelative(rPad, AuroraMotion.dp(activity, 4), rPad, AuroraMotion.dp(activity, 4));
        recoveryCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, p.warning));
        recoveryCard.addView(AuroraComponents.makeSwitchRow(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SAFE_RECOVERY),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SAFE_RECOVERY_DESC),
            AuroraConfig.isSafeRecoveryMode(activity),
            (sw, checked) -> AuroraConfig.setSafeRecoveryMode(activity, checked)));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = gap;
        body.addView(recoveryCard, rlp);

        addActionCard(body, activity, p, AuroraGraphics.Icon.CLOSE, p.danger,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_DELETE_REPORTS),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_DELETE_REPORTS_DESC),
            true, gap, v -> {
                AuroraDiagnosticReport.clearAllSavedDiagnostics(activity);
                Toast.makeText(activity,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORTS_DELETED),
                    Toast.LENGTH_SHORT).show();
                onRefresh.run();
            });

        // Privacy & Diagnostics Notice
        body.addView(AuroraComponents.makeSectionHeading(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_PRIVACY_HEADING)));
        LinearLayout privCard = new LinearLayout(activity);
        privCard.setOrientation(LinearLayout.VERTICAL);
        int pPad = AuroraMotion.dp(activity, 13);
        privCard.setPaddingRelative(pPad, pPad, pPad, pPad);
        privCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, p.success));
        TextView privBody = new TextView(activity);
        privBody.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_PRIVACY_BODY));
        privBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        privBody.setTextColor(p.textSecondary);
        privCard.addView(privBody);
        body.addView(privCard);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View footDiv = new View(activity);
        footDiv.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams fdLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, AuroraMotion.dp(activity, 1f)));
        fdLp.topMargin = AuroraMotion.dp(activity, 4);
        root.addView(footDiv, fdLp);

        TextView closeFooter = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> dialog.dismiss());
        LinearLayout.LayoutParams cflp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cflp.topMargin = AuroraMotion.dp(activity, 10);
        root.addView(closeFooter, cflp);
        return root;
    }

    private static final ExecutorService EXPORT_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "AuroraSupportExport");
        t.setDaemon(true);
        return t;
    });

    private static void runExportAsync(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, AuroraDiagnosticReport.ReportDraft draft,
            java.util.concurrent.Callable<java.io.File> task) {
        final Handler main = new Handler(Looper.getMainLooper());
        EXPORT_EXEC.execute(() -> {
            java.io.File saved = null;
            try {
                saved = task.call();
            } catch (Throwable ignored) { }
            final java.io.File result = saved;
            if (result != null) {
                main.post(() -> {
                    try {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            showPostExportGuideModal(activity, p, uiLang, ctx, draft, result);
                        }
                    } catch (Throwable ignored) { }
                });
            }
        });
    }

    private static View buildComposerView(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, SupportDiagnosticsProvider provider,
            AuroraDiagnosticReport.ReportDraft draft,
            int[] selectedCatIdx, String[] manualPreviewOverride, Dialog dialog, Runnable onRefresh, Runnable onBack) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        // Header with RTL-mirroring Back button
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 10));

        FrameLayout backBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.BACK, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_BACK), v -> onBack.run());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
            AuroraMotion.dp(activity, 48), AuroraMotion.dp(activity, 48));
        blp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(backBtn, blp);

        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, draft.isFeatureRequest
            ? AuroraGlobalStrings.K_SUPPORT_REQUEST_FEATURE
            : AuroraGlobalStrings.K_SUPPORT_REPORT_BUG));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 16));

        // Public Visibility Warning Banner (ink verified >=4.6:1 against composited banner background)
        TextView warn = new TextView(activity);
        warn.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_PUBLIC_WARNING));
        warn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        int warnCompositeBg = AuroraTokens.blend(p.cardBase, p.warning, p.dark ? 0.14f : 0.09f);
        warn.setTextColor(AuroraTokens.ensureReadableInk(p.warning, warnCompositeBg, 4.6));
        int wPad = AuroraMotion.dp(activity, 12);
        warn.setPaddingRelative(wPad, AuroraMotion.dp(activity, 10), wPad, AuroraMotion.dp(activity, 10));
        GradientDrawable wBg = new GradientDrawable();
        wBg.setColor(AuroraTokens.withAlpha(p.warning, p.dark ? 36 : 24));
        wBg.setCornerRadius(AuroraMotion.dp(activity, 12));
        wBg.setStroke(AuroraMotion.dp(activity, 1f), AuroraTokens.withAlpha(p.warning, 120));
        warn.setBackground(wBg);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.bottomMargin = AuroraMotion.dp(activity, 10);
        body.addView(warn, wlp);

        boolean isViComposer = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        if (!draft.isFeatureRequest) {
            LinearLayout.LayoutParams cLrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLrLp.bottomMargin = AuroraMotion.dp(activity, 10);
            body.addView(buildLogReadinessCard(activity, p, uiLang, ctx, provider, onRefresh), cLrLp);
        }

        // Editable Diagnostic Preview widget with 150ms debounce & manual-edit preservation
        final EditText previewEdit = new EditText(activity);
        final boolean[] programmaticUpdate = { false };
        final boolean[] userEditedPreview = { manualPreviewOverride[0] != null };
        final Handler debounceHandler = new Handler(Looper.getMainLooper());
        final Runnable applyPreviewNow = () -> {
            programmaticUpdate[0] = true;
            try {
                if (userEditedPreview[0] && manualPreviewOverride[0] != null) {
                    previewEdit.setText(manualPreviewOverride[0]);
                } else {
                    previewEdit.setText(AuroraDiagnosticReport.buildMarkdownBody(ctx, draft));
                }
            } finally {
                programmaticUpdate[0] = false;
            }
        };
        final Runnable refreshPreviewDebounced = () -> {
            if (userEditedPreview[0]) return;
            debounceHandler.removeCallbacks(applyPreviewNow);
            debounceHandler.postDelayed(applyPreviewNow, 150L);
        };
        final Runnable refreshPreviewForce = () -> {
            userEditedPreview[0] = false;
            manualPreviewOverride[0] = null;
            debounceHandler.removeCallbacks(applyPreviewNow);
            applyPreviewNow.run();
        };
        final Runnable flushPreviewBeforeRead = () -> {
            if (!userEditedPreview[0]) {
                debounceHandler.removeCallbacks(applyPreviewNow);
                applyPreviewNow.run();
            }
        };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                debounceHandler.removeCallbacks(applyPreviewNow);
            }
        });
        previewEdit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!programmaticUpdate[0]) {
                    userEditedPreview[0] = true;
                    manualPreviewOverride[0] = s == null ? "" : s.toString();
                }
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        // Category selector (Bug mode)
        if (!draft.isFeatureRequest) {
            body.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_CATEGORY_LABEL)));
            HorizontalScrollView catHsv = new HorizontalScrollView(activity);
            catHsv.setHorizontalScrollBarEnabled(false);
            catHsv.setHorizontalFadingEdgeEnabled(true);
            catHsv.setFadingEdgeLength(AuroraMotion.dp(activity, 20));
            catHsv.setClipToPadding(false);
            LinearLayout catRow = new LinearLayout(activity);
            catRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView[] catChips = new TextView[CATEGORY_KEYS.length];
            for (int i = 0; i < CATEGORY_KEYS.length; i++) {
                final int idx = i;
                String catLabel = AuroraI18n.s(uiLang, CATEGORY_KEYS[i]);
                catChips[i] = AuroraComponents.makeChip(activity, p, catLabel, selectedCatIdx[0] == i, p.accent, v -> {
                    selectedCatIdx[0] = idx;
                    draft.categoryLabel = AuroraI18n.s(uiLang, CATEGORY_KEYS[idx]);
                    draft.isTranslationIssue = (CATEGORY_KEYS[idx] == AuroraGlobalStrings.K_CAT_TRANSLATION);
                    for (int k = 0; k < catChips.length; k++) {
                        boolean sel = (k == idx);
                        catChips[k].setSelected(sel);
                        catChips[k].setBackground(AuroraGraphics.makePill(activity, p, sel, true, p.accent));
                        catChips[k].setTextColor(sel ? AuroraTokens.pickOnAccent(p.accent) : p.textSecondary);
                    }
                    refreshPreviewDebounced.run();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.setMarginEnd(AuroraMotion.dp(activity, 7));
                catRow.addView(catChips[i], clp);
            }
            catHsv.addView(catRow);
            LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chlp.bottomMargin = AuroraMotion.dp(activity, 10);
            body.addView(catHsv, chlp);
        }

        // Inputs with persistent visible labels (SC 3.3.2) & inline error identification (SC 3.3.1)
        TextView summaryError = new TextView(activity);
        summaryError.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        summaryError.setTextColor(AuroraTokens.ensureReadableInk(p.danger, p.cardBase, 4.6));
        summaryError.setVisibility(View.GONE);
        summaryError.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        summaryError.setPadding(0, 0, 0, AuroraMotion.dp(activity, 6));

        EditText summaryInput = addLabeledField(body, activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TITLE_HINT), draft.summary, 160, false, 4);
        body.addView(summaryError);
        summaryInput.addTextChangedListener(simpleWatcher(s -> {
            draft.summary = s;
            if (s != null && !s.trim().isEmpty()) {
                summaryError.setVisibility(View.GONE);
                summaryInput.setError(null);
            }
            refreshPreviewDebounced.run();
        }));

        EditText featureInput = addLabeledField(body, activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_FEATURE_HINT), draft.affectedFeature, 120, false, 9);
        featureInput.addTextChangedListener(simpleWatcher(s -> {
            draft.affectedFeature = s;
            refreshPreviewDebounced.run();
        }));

        EditText stepsInput = addLabeledField(body, activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_STEPS_HINT), draft.stepsOrDetails, 2000, true, 10);
        stepsInput.setMinLines(3);
        stepsInput.addTextChangedListener(simpleWatcher(s -> {
            draft.stepsOrDetails = s;
            refreshPreviewDebounced.run();
        }));

        // Diagnostic Section Toggles Card (shared accessible >=48dp Switch rows)
        LinearLayout togglesCard = new LinearLayout(activity);
        togglesCard.setOrientation(LinearLayout.VERTICAL);
        int tPad = AuroraMotion.dp(activity, 12);
        togglesCard.setPaddingRelative(tPad, AuroraMotion.dp(activity, 4), tPad, AuroraMotion.dp(activity, 4));
        togglesCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

        togglesCard.addView(AuroraComponents.makeSwitchRow(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_INCLUDE_DEVICE), null,
            draft.includeDeviceMeta, (sw, checked) -> {
                draft.includeDeviceMeta = checked;
                refreshPreviewForce.run();
            }));
        togglesCard.addView(AuroraComponents.makeSwitchRow(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_INCLUDE_PATCHES), null,
            draft.includePatchMeta, (sw, checked) -> {
                draft.includePatchMeta = checked;
                refreshPreviewForce.run();
            }));
        AuroraDiagnosticReport.LogReadiness toggleReadiness = AuroraDiagnosticReport.assessLogReadiness(
            activity, ctx, isProviderLoggingDisabled(provider));
        String crashSwitchSub = toggleReadiness.state == AuroraDiagnosticReport.LogReadinessState.LOG_READY
            ? (isViComposer
                ? ("Khuy\u00ean b\u1eadt \u2022 \u0110\u00ednh k\u00e8m " + toggleReadiness.lineCount + " d\u00f2ng log s\u1ea1ch \u0111\u00e3 che b\u00ed m\u1eadt")
                : ("Recommended \u2022 Attaches " + toggleReadiness.lineCount + " redacted log lines"))
            : (isViComposer
                ? "Khuy\u00ean b\u1eadt \u0111\u1ec3 Dev b\u1eaft \u0111\u00fang d\u00f2ng code g\u00e2y l\u1ed7i (t\u1ef1 \u0111\u1ed9ng che b\u00ed m\u1eadt)"
                : "Recommended so we can pinpoint the exact crash line (auto-redacted)");
        togglesCard.addView(AuroraComponents.makeSwitchRow(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_INCLUDE_CRASH), crashSwitchSub,
            draft.includeCrashExcerpt, (sw, checked) -> {
                draft.includeCrashExcerpt = checked;
                refreshPreviewForce.run();
            }));
        body.addView(togglesCard, fieldParams(activity, 6));

        // Editable Diagnostic Preview (LTR-isolated for clean Markdown in RTL locales + linked label)
        int previewId = View.generateViewId();
        TextView previewHeading = AuroraComponents.makeSectionHeading(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_PREVIEW_TITLE));
        previewHeading.setLabelFor(previewId);
        body.addView(previewHeading);
        previewEdit.setId(previewId);
        previewEdit.setTextColor(p.textPrimary);
        previewEdit.setHintTextColor(p.textMuted);
        previewEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        previewEdit.setTypeface(Typeface.MONOSPACE);
        previewEdit.setTextDirection(View.TEXT_DIRECTION_LTR);
        previewEdit.setGravity(Gravity.TOP | Gravity.START);
        previewEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        previewEdit.setMinLines(7);
        previewEdit.setFilters(new InputFilter[] { new InputFilter.LengthFilter(AuroraSupportConfig.MAX_DIAGNOSTIC_CHARS) });
        int prPad = AuroraMotion.dp(activity, 12);
        previewEdit.setPaddingRelative(prPad, prPad, prPad, prPad);
        previewEdit.setBackground(AuroraGraphics.makeGlassCard(activity, p, true, false, 0));
        applyPreviewNow.run();
        body.addView(previewEdit, fieldParams(activity, 12));

        // Export TXT / JSON / ZIP strip (app-private redacted diagnostic exports)
        LinearLayout exportRow = new LinearLayout(activity);
        exportRow.setOrientation(LinearLayout.HORIZONTAL);
        int expGap = AuroraMotion.dp(activity, 6);
        TextView expTxtBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EXPORT_TXT), 1, v -> {
                flushPreviewBeforeRead.run();
                final String bodyText = previewEdit.getText().toString();
                runExportAsync(activity, p, uiLang, ctx, draft, () ->
                    AuroraDiagnosticReport.exportReportTxt(activity, ctx, draft, bodyText));
            });
        TextView expJsonBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EXPORT_JSON), 1, v -> {
                flushPreviewBeforeRead.run();
                runExportAsync(activity, p, uiLang, ctx, draft, () ->
                    AuroraDiagnosticReport.exportReportJson(activity, ctx, draft));
            });
        TextView expZipBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EXPORT_ZIP), 1, v -> {
                flushPreviewBeforeRead.run();
                final String bodyText = previewEdit.getText().toString();
                runExportAsync(activity, p, uiLang, ctx, draft, () ->
                    AuroraDiagnosticReport.exportReportZip(activity, ctx, draft, bodyText));
            });
        LinearLayout.LayoutParams ex1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ex1.setMarginEnd(expGap);
        LinearLayout.LayoutParams ex2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ex2.setMarginEnd(expGap);
        LinearLayout.LayoutParams ex3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        exportRow.addView(expTxtBtn, ex1);
        exportRow.addView(expJsonBtn, ex2);
        exportRow.addView(expZipBtn, ex3);
        body.addView(exportRow, fieldParams(activity, 10));

        // 2x2 Action Footer (moves inside ScrollView at >=1.5x font scale to prevent viewport starvation)
        boolean largeText = activity.getResources().getConfiguration().fontScale >= 1.5f;
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 4));

        int btnGap = AuroraMotion.dp(activity, 8);
        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);

        TextView githubBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_OPEN_GITHUB), 0, v -> {
                if (draft.summary == null || draft.summary.trim().isEmpty()) {
                    String errMsg = AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_ENTER_SUMMARY);
                    summaryError.setText(errMsg);
                    summaryError.setVisibility(View.VISIBLE);
                    summaryInput.setError(errMsg);
                    summaryInput.requestFocus();
                    summaryError.announceForAccessibility(errMsg);
                    return;
                }
                flushPreviewBeforeRead.run();
                String finalBody = AuroraRedactor.redactSecrets(previewEdit.getText().toString());
                String issueTitle = AuroraDiagnosticReport.buildIssueTitle(ctx, draft);
                AuroraDiagnosticReport.GitHubLaunchSpec spec =
                    AuroraDiagnosticReport.buildGitHubIssueUrl(issueTitle, finalBody, draft.isFeatureRequest);
                if (spec.bodyCopiedFallback) {
                    AuroraDiagnosticReport.copyToClipboard(activity, "KazeXor GitHub Report", finalBody, true);
                    showClipboardPasteBeforeGitHubModal(activity, p, uiLang, spec.url);
                } else {
                    AuroraDiagnosticReport.openHttpsUrl(activity, spec.url, uiLang);
                }
            });
        TextView emailBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SEND_EMAIL), 1, v -> {
                flushPreviewBeforeRead.run();
                String finalBody = AuroraRedactor.redactSecrets(previewEdit.getText().toString());
                String subject = AuroraDiagnosticReport.buildEmailSubject(ctx, draft);
                AuroraDiagnosticReport.launchEmailComposer(activity, subject, finalBody, uiLang);
            });
        if (largeText) {
            LinearLayout.LayoutParams r1c1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r1c1.bottomMargin = btnGap;
            row1.addView(githubBtn, r1c1);
            row1.addView(emailBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout.LayoutParams r1c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            r1c1.setMarginEnd(btnGap);
            row1.addView(githubBtn, r1c1);
            row1.addView(emailBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1lp.bottomMargin = btnGap;
        footer.addView(row1, r1lp);

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        TextView copyBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_COPY_REPORT), 1, v -> {
                flushPreviewBeforeRead.run();
                String finalBody = AuroraRedactor.redactSecrets(previewEdit.getText().toString());
                AuroraDiagnosticReport.copyToClipboard(activity, "KazeXor Support Report", finalBody, true);
                Toast.makeText(activity,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_REPORT_COPIED),
                    Toast.LENGTH_SHORT).show();
            });
        TextView shareBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang))
                ? "Telegram / Chia s\u1ebb"
                : ("Telegram / " + AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_SHARE_REPORT)),
            1, v -> {
                flushPreviewBeforeRead.run();
                String finalBody = AuroraRedactor.redactSecrets(previewEdit.getText().toString());
                String subject = AuroraDiagnosticReport.buildEmailSubject(ctx, draft);
                AuroraDiagnosticReport.shareToTelegramOrChooser(activity, subject, finalBody, uiLang);
            });
        if (largeText) {
            LinearLayout.LayoutParams r2c1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r2c1.bottomMargin = btnGap;
            row2.addView(copyBtn, r2c1);
            row2.addView(shareBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            LinearLayout.LayoutParams r2c1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            r2c1.setMarginEnd(btnGap);
            row2.addView(copyBtn, r2c1);
            row2.addView(shareBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        footer.addView(row2);

        if (largeText) {
            body.addView(footer);
            scroll.addView(body);
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            scroll.addView(body);
            root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            root.addView(footer);
        }
        return root;
    }

    private static View buildErrorHistoryView(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, AuroraDiagnosticReport.ReportDraft draft,
            Dialog dialog, Runnable onBack) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 10));

        FrameLayout backBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.BACK, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_BACK), v -> onBack.run());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
            AuroraMotion.dp(activity, 48), AuroraMotion.dp(activity, 48));
        blp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(backBtn, blp);

        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_ERROR_HISTORY));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        java.util.List<AuroraDiagnosticReport.ErrorEntry> entries = AuroraDiagnosticReport.getErrorHistory(activity);
        if (entries.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_SUPPORT_ERROR_HISTORY_DESC, 0));
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setTextColor(p.textSecondary);
            int pad = AuroraMotion.dp(activity, 16);
            empty.setPaddingRelative(pad, pad, pad, pad);
            empty.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
            list.addView(empty);
        } else {
            for (AuroraDiagnosticReport.ErrorEntry e : entries) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                int pad = AuroraMotion.dp(activity, 12);
                card.setPaddingRelative(pad, pad, pad, pad);
                card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, p.warning));
                TextView h = new TextView(activity);
                h.setText(e.timestampUtc + " • " + e.tag);
                h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                h.setTypeface(Typeface.DEFAULT_BOLD);
                h.setTextColor(p.accentInk);
                card.addView(h);

                TextView ex = new TextView(activity);
                ex.setText(e.excerpt);
                ex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                ex.setTypeface(Typeface.MONOSPACE);
                ex.setTextDirection(View.TEXT_DIRECTION_LTR);
                ex.setTextColor(p.textSecondary);
                ex.setPadding(0, AuroraMotion.dp(activity, 4), 0, 0);
                card.addView(ex);

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = AuroraMotion.dp(activity, 8);
                list.addView(card, clp);
            }
        }
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView zipBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_EXPORT_ZIP), 0, v ->
                runExportAsync(activity, p, uiLang, ctx, draft, () ->
                    AuroraDiagnosticReport.exportReportZip(activity, ctx, draft, null)));
        LinearLayout.LayoutParams zlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        zlp.topMargin = AuroraMotion.dp(activity, 8);
        root.addView(zipBtn, zlp);
        return root;
    }

    private static void showTroubleshootingModal(Activity activity, AuroraTokens.AuroraPalette p, String uiLang) {
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroller = new ScrollView(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView hdr = new TextView(activity);
        hdr.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TROUBLESHOOTING));
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(p.textPrimary);
        hdr.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        box.addView(hdr);

        TextView body = new TextView(activity);
        body.setText(AuroraDiagnosticReport.buildTroubleshootingChecklist(uiLang));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setTextColor(p.textSecondary);
        body.setPadding(0, 0, 0, AuroraMotion.dp(activity, 12));
        box.addView(body);
        scroller.addView(box);
        outer.addView(scroller, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Dialog[] modalRef = new Dialog[1];
        TextView okBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
            });
        outer.addView(okBtn);
        modalRef[0] = AuroraComponents.createGlassModal(activity, p, AuroraConfig.load(activity), outer);
        modalRef[0].show();
    }

    private static void showFeedbackGuideModal(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, AuroraDiagnosticReport.ReportDraft draft) {
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroller = new ScrollView(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView hdr = new TextView(activity);
        hdr.setText(isVi
            ? "H\u01b0\u1edbng D\u1eabn Xu\u1ea5t Log & G\u1eedi Feedback"
            : "Step-by-Step: Export Logs & Send Feedback");
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(p.textPrimary);
        hdr.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        box.addView(hdr);

        TextView guide = new TextView(activity);
        guide.setText(AuroraDiagnosticReport.buildFeedbackGuideText(uiLang, ctx != null ? ctx.packageName : ""));
        guide.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.4f);
        guide.setTextColor(p.textSecondary);
        guide.setPadding(0, 0, 0, AuroraMotion.dp(activity, 12));
        box.addView(guide);

        scroller.addView(box);
        outer.addView(scroller, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final Dialog[] modalRef = new Dialog[1];
        int gap = AuroraMotion.dp(activity, 7);
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        TextView ghBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "M\u1edf GitHub Issues" : "GitHub Issues", 0, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                AuroraDiagnosticReport.openHttpsUrl(activity, AuroraSupportConfig.GITHUB_ISSUES_URL, uiLang);
            });
        TextView tgBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "G\u1eedi Telegram" : "Send to Telegram", 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                String clean = AuroraRedactor.redactSecrets(AuroraDiagnosticReport.buildMarkdownBody(ctx, draft));
                AuroraDiagnosticReport.shareToTelegramOrChooser(
                    activity, AuroraDiagnosticReport.buildEmailSubject(ctx, draft), clean, uiLang);
            });
        LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        a1.setMarginEnd(gap);
        actions.addView(ghBtn, a1);
        actions.addView(tgBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.bottomMargin = gap;
        outer.addView(actions, actLp);

        TextView closeBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
            });
        outer.addView(closeBtn);
        modalRef[0] = AuroraComponents.createGlassModal(activity, p, AuroraConfig.load(activity), outer);
        modalRef[0].show();
    }

    private static void showTelegramGuideModal(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, AuroraDiagnosticReport.ReportDraft draft) {
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);

        TextView hdr = new TextView(activity);
        hdr.setText(isVi ? "Ph\u1ea3n H\u1ed3i & G\u1eedi Log qua Telegram" : "Send Feedback & Logs via Telegram");
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(p.textPrimary);
        hdr.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        outer.addView(hdr);

        TextView notice = new TextView(activity);
        String msg = AuroraI18n.s(uiLang, AuroraGlobalStrings.K_SUPPORT_TELEGRAM_UNCONFIGURED) + "\n\n"
            + (isVi
                ? "B\u1ea1n v\u1eabn c\u00f3 th\u1ec3 g\u1eedi nhanh b\u00e1o c\u00e1o log \u0111\u00e3 \u1ea9n danh PII tr\u1ef1c ti\u1ebfp qua \u1ee9ng d\u1ee5ng Telegram tr\u00ean m\u00e1y b\u1eb1ng c\u00e1c n\u00fat b\u00ean d\u01b0\u1edbi, ho\u1eb7c g\u1eedi l\u00ean GitHub Issues / Email dev ("
                    + AuroraSupportConfig.DEVELOPER_EMAIL + ")."
                : "You can still share a PII-redacted diagnostic report directly through your installed Telegram app below, or submit via GitHub Issues / Developer Email ("
                    + AuroraSupportConfig.DEVELOPER_EMAIL + ").");
        notice.setText(msg);
        notice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        notice.setTextColor(p.textSecondary);
        notice.setPadding(0, 0, 0, AuroraMotion.dp(activity, 12));
        outer.addView(notice);

        final Dialog[] modalRef = new Dialog[1];
        int gap = AuroraMotion.dp(activity, 7);

        TextView sendTgBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "G\u1eedi Log S\u1ea1ch qua App Telegram" : "Share Redacted Log via Telegram App", 0, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                String clean = AuroraRedactor.redactSecrets(AuroraDiagnosticReport.buildMarkdownBody(ctx, draft));
                AuroraDiagnosticReport.shareToTelegramOrChooser(
                    activity, AuroraDiagnosticReport.buildEmailSubject(ctx, draft), clean, uiLang);
            });
        LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s1.bottomMargin = gap;
        outer.addView(sendTgBtn, s1);

        TextView ghBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "M\u1edf GitHub Issues Ch\u00ednh Th\u1ee9c" : "Open Official GitHub Issues", 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                AuroraDiagnosticReport.openHttpsUrl(activity, AuroraSupportConfig.GITHUB_ISSUES_URL, uiLang);
            });
        LinearLayout.LayoutParams s2 = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s2.bottomMargin = gap;
        outer.addView(ghBtn, s2);

        TextView closeBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
            });
        outer.addView(closeBtn);
        modalRef[0] = AuroraComponents.createGlassModal(activity, p, AuroraConfig.load(activity), outer);
        modalRef[0].show();
    }

    private static void showClipboardPasteBeforeGitHubModal(Activity activity, AuroraTokens.AuroraPalette p,
            String uiLang, String githubUrl) {
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);

        TextView hdr = new TextView(activity);
        hdr.setText(isVi ? "\u2713 \u0110\u00e3 ch\u00e9p s\u1eb5n B\u00e1o c\u00e1o & Log v\u00e0o B\u1ed9 nh\u1edb t\u1ea1m"
            : "\u2713 Report & Log Copied to Clipboard");
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(AuroraTokens.ensureReadableInk(p.success, p.cardBase, 4.6));
        hdr.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        outer.addView(hdr);

        TextView info = new TextView(activity);
        info.setText(isVi
            ? "B\u1ea3n log l\u1ed7i d\u00e0i n\u00ean kh\u00f4ng th\u1ec3 nh\u00e9t h\u1ebft v\u00e0o \u0111\u01b0\u1eddng link \u2014 h\u1ec7 th\u1ed1ng \u0111\u00e3 sao ch\u00e9p s\u1eb5n to\u00e0n b\u1ed9 b\u00e1o c\u00e1o s\u1ea1ch v\u00e0o B\u1ed9 nh\u1edb t\u1ea1m (Clipboard).\n\n"
                + "2 b\u01b0\u1edbc g\u1eedi l\u00ean GitHub:\n"
                + "1. B\u1ea5m [M\u1edf GitHub ngay] b\u00ean d\u01b0\u1edbi.\n"
                + "2. Ch\u1ea1m gi\u1eef v\u00e0o \u00f4 n\u1ed9i dung tr\u00ean GitHub \u2192 ch\u1ecdn D\u00e1n (Paste) r\u1ed3i b\u1ea5m Submit!"
            : "Your log is detailed and exceeds URL limits, so the full redacted report has been copied to your Clipboard.\n\n"
                + "2 quick steps on GitHub:\n"
                + "1. Tap [Open GitHub Now] below.\n"
                + "2. Long-press the issue description box \u2192 tap Paste, then Submit!");
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        info.setTextColor(p.textSecondary);
        info.setLineSpacing(AuroraMotion.dp(activity, 2), 1.05f);
        info.setPadding(0, 0, 0, AuroraMotion.dp(activity, 12));
        outer.addView(info);

        final Dialog[] modalRef = new Dialog[1];
        TextView openBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "M\u1edf GitHub ngay" : "Open GitHub Now", 0, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                AuroraDiagnosticReport.openHttpsUrl(activity, githubUrl, uiLang);
            });
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        olp.bottomMargin = AuroraMotion.dp(activity, 7);
        outer.addView(openBtn, olp);

        TextView closeBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
            });
        outer.addView(closeBtn);
        modalRef[0] = AuroraComponents.createGlassModal(activity, p, AuroraConfig.load(activity), outer);
        modalRef[0].show();
    }

    private static void showPostExportGuideModal(Activity activity, AuroraTokens.AuroraPalette p, String uiLang,
            AuroraDiagnosticReport.SupportContext ctx, AuroraDiagnosticReport.ReportDraft draft, java.io.File savedFile) {
        boolean isVi = AuroraI18n.LANG_VI.equals(AuroraI18n.resolveEffective(uiLang));
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);

        TextView hdr = new TextView(activity);
        hdr.setText(isVi ? "\u2713 \u0110\u00e3 Xu\u1ea5t G\u00f3i Log S\u1ea1ch Th\u00e0nh C\u00f4ng" : "\u2713 Clean Diagnostic Log Exported");
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(AuroraTokens.ensureReadableInk(p.success, p.cardBase, 4.6));
        hdr.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        outer.addView(hdr);

        String pathHint = AuroraDiagnosticReport.formatExportLocationHint(activity, savedFile);
        TextView info = new TextView(activity);
        info.setText(isVi
            ? ("V\u1ecb tr\u00ed t\u1ec7p (d\u1ec5 t\u00ecm, \u0111\u00e3 x\u00f3a s\u1ea1ch PII/token):\n" + pathHint + "\n\n"
                + "C\u00e1ch g\u1eedi cho Dev trong 2 ch\u1ea1m:\n"
                + "1. B\u1ea5m [M\u1edf GitHub Issue] \u2192 b\u1ea5m bi\u1ec3u t\u01b0\u1ee3ng \u0111\u00ednh k\u00e8m (\ud83d\udcce) \u2192 v\u00e0o T\u1ea3i xu\u1ed1ng (Downloads) / KazeXorLogs \u2192 ch\u1ecdn t\u1ec7p tr\u00ean.\n"
                + "2. Ho\u1eb7c b\u1ea5m [G\u1eedi Telegram] \u0111\u1ec3 chia s\u1ebb ngay b\u1ea3n log s\u1ea1ch.")
            : ("Saved file (easy to pick, PII & tokens auto-redacted):\n" + pathHint + "\n\n"
                + "Send to Dev in 2 taps:\n"
                + "1. Tap [Open GitHub Issue] \u2192 tap Attach (\ud83d\udcce) \u2192 open Downloads / KazeXorLogs \u2192 select this file.\n"
                + "2. Or tap [Send to Telegram] to share the clean report immediately."));
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.4f);
        info.setTextColor(p.textSecondary);
        info.setPadding(0, 0, 0, AuroraMotion.dp(activity, 12));
        outer.addView(info);

        final Dialog[] modalRef = new Dialog[1];
        int gap = AuroraMotion.dp(activity, 7);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView ghBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "M\u1edf GitHub Issue" : "Open GitHub", 0, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                String clean = AuroraRedactor.redactSecrets(AuroraDiagnosticReport.buildMarkdownBody(ctx, draft));
                String issueTitle = AuroraDiagnosticReport.buildIssueTitle(ctx, draft);
                AuroraDiagnosticReport.GitHubLaunchSpec spec =
                    AuroraDiagnosticReport.buildGitHubIssueUrl(issueTitle, clean, draft != null && draft.isFeatureRequest);
                if (spec.bodyCopiedFallback) {
                    AuroraDiagnosticReport.copyToClipboard(activity, "KazeXor GitHub Report", clean, true);
                }
                AuroraDiagnosticReport.openHttpsUrl(activity, spec.url, uiLang);
            });
        TextView tgBtn = AuroraComponents.makeButton(activity, p,
            isVi ? "G\u1eedi Telegram" : "Telegram", 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
                String clean = AuroraRedactor.redactSecrets(AuroraDiagnosticReport.buildMarkdownBody(ctx, draft));
                AuroraDiagnosticReport.shareToTelegramOrChooser(
                    activity, AuroraDiagnosticReport.buildEmailSubject(ctx, draft), clean, uiLang);
            });
        LinearLayout.LayoutParams r1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        r1.setMarginEnd(gap);
        row.addView(ghBtn, r1);
        row.addView(tgBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = gap;
        outer.addView(row, rlp);

        TextView closeBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 1, v -> {
                if (modalRef[0] != null) modalRef[0].dismiss();
            });
        outer.addView(closeBtn);
        modalRef[0] = AuroraComponents.createGlassModal(activity, p, AuroraConfig.load(activity), outer);
        modalRef[0].show();
    }

    private static void addActionCard(LinearLayout parent, Activity activity, AuroraTokens.AuroraPalette p,
            AuroraGraphics.Icon icon, int jewelColor, String title, String subtitle,
            boolean enabled, int bottomGapPx, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(AuroraMotion.dp(activity, 64));
        int hPad = AuroraMotion.dp(activity, 13);
        int vPad = AuroraMotion.dp(activity, 11);
        card.setPaddingRelative(hPad, vPad, hPad, vPad);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, enabled, enabled ? jewelColor : 0));
        card.setEnabled(enabled);
        card.setClickable(enabled);
        card.setFocusable(enabled);
        if (enabled) {
            AuroraComponents.setButtonRole(card);
        }

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(activity, icon, jewelColor, p);
        int mSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(mSz, mSz);
        mlp.setMarginEnd(AuroraMotion.dp(activity, 12));
        card.addView(med, mlp);

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(p.textPrimary);
        col.addView(t);

        TextView s = new TextView(activity);
        s.setText(subtitle);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        s.setTextColor(p.textSecondary);
        s.setPadding(0, AuroraMotion.dp(activity, 2), 0, 0);
        col.addView(s);
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (enabled && onClick != null) {
            AuroraGraphics.IconMedallionView chev = new AuroraGraphics.IconMedallionView(
                activity, AuroraGraphics.Icon.CHEVRON, p.textSecondary, p);
            int cSz = AuroraMotion.dp(activity, 26);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(cSz, cSz);
            clp.setMarginStart(AuroraMotion.dp(activity, 8));
            card.addView(chev, clp);

            AuroraMotion.attachSpringPress(card, p);
            card.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                onClick.onClick(v);
            });
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = bottomGapPx;
        parent.addView(card, lp);
    }

    private static EditText addLabeledField(LinearLayout parent, Activity activity, AuroraTokens.AuroraPalette p,
            String labelText, String initial, int maxLen, boolean multiline, int bottomDp) {
        int inputId = View.generateViewId();
        TextView lbl = new TextView(activity);
        lbl.setText(labelText);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        lbl.setTextColor(p.textSecondary);
        lbl.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        lbl.setLabelFor(inputId);
        lbl.setPadding(AuroraMotion.dp(activity, 2), AuroraMotion.dp(activity, 4),
            AuroraMotion.dp(activity, 2), AuroraMotion.dp(activity, 4));
        parent.addView(lbl);

        EditText et = makeInputField(activity, p, labelText, initial, maxLen, multiline);
        et.setId(inputId);
        parent.addView(et, fieldParams(activity, bottomDp));
        return et;
    }

    private static EditText makeInputField(Activity activity, AuroraTokens.AuroraPalette p,
            String hint, String initial, int maxLen, boolean multiline) {
        EditText et = new EditText(activity);
        et.setHint(hint);
        et.setText(initial == null ? "" : initial);
        et.setHintTextColor(p.textMuted);
        et.setTextColor(p.textPrimary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        et.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        et.setMinHeight(AuroraMotion.dp(activity, 48));
        if (multiline) {
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            et.setGravity(Gravity.TOP | Gravity.START);
        } else {
            et.setSingleLine(true);
            et.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        et.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLen) });
        int hPad = AuroraMotion.dp(activity, 13);
        int vPad = AuroraMotion.dp(activity, 10);
        et.setPaddingRelative(hPad, vPad, hPad, vPad);
        et.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        return et;
    }

    private static LinearLayout.LayoutParams fieldParams(Activity activity, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AuroraMotion.dp(activity, bottomDp);
        return lp;
    }

    private interface StringConsumer { void accept(String s); }

    private static TextWatcher simpleWatcher(StringConsumer consumer) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                consumer.accept(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) { }
        };
    }
}
