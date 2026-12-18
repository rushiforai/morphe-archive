/*
 * Anomaly Hex in-IME Inline Menu ("Hex menu | Done" — zero focus loss).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.annotation.TargetApi;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Scrollable in-IME Hex control drawer allowing 1-tap switching between {@code Offline},
 * {@code Rambler+}, and {@code Standard} voice modes, Hex writing styles, recent languages,
 * formatting rules, universal translation toggle, and RTF diagnostics without leaving the editor.
 */
public final class HexInlineMenuView {
    public static final String OVERLAY_TAG = "rambler_hex_inline_menu_overlay";
    private static final String[] QUICK_LANG_DEFAULTS = {
            "bn", "en", "auto", "es", "fr", "de", "ar", "hi", "ur", "ja", "ko", "zh", "pt"
    };

    private static WeakReference<View> overlayRef = new WeakReference<>(null);

    private HexInlineMenuView() {}

    public static boolean isShowing() {
        View v = overlayRef.get();
        return v != null && v.getParent() != null;
    }

    public static void dismiss() {
        View v = overlayRef.get();
        overlayRef = new WeakReference<>(null);
        if (v != null && v.getParent() instanceof ViewGroup vg) {
            vg.removeView(v);
        }
    }

    public static boolean show(InputMethodService service, Runnable onConfigUpdated) {
        if (service == null || !RamblerEnhancementsSettings.isOfflineVoiceAvailable(service)) {
            dismiss();
            return false;
        }
        try {
            Dialog d = service.getWindow();
            Window w = d == null ? null : d.getWindow();
            View decor = w == null ? null : w.getDecorView();
            if (!(decor instanceof FrameLayout decorView)) return false;

            dismiss();
            RamblerVoiceTranslateSheet.dismiss();

            RamblerKeyboardThemeSampler.KeyboardPalette pal =
                    RamblerKeyboardThemeSampler.sampleFromInputView(service, decorView, null, false);

            FrameLayout scrim = new FrameLayout(service);
            scrim.setTag(OVERLAY_TAG);
            scrim.setBackgroundColor(0x73000000);
            scrim.setClickable(true);
            scrim.setOnClickListener(v -> dismiss());

            LinearLayout sheet = new LinearLayout(service);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            int pad = dp(service, 14);
            sheet.setPadding(pad, dp(service, 12), pad, dp(service, 12));
            sheet.setBackground(RamblerUiFactory.roundedBg(
                    service, pal.surface, 18, 1, pal.border));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            applySafeSheetMargins(service, decorView, lp, decorView.getRootWindowInsets());
            scrim.addView(sheet, lp);
            scrim.setOnApplyWindowInsetsListener((v, wi) -> {
                if (sheet.getLayoutParams() instanceof FrameLayout.LayoutParams sheetLp) {
                    applySafeSheetMargins(service, decorView, sheetLp, wi);
                    sheet.setLayoutParams(sheetLp);
                }
                return wi;
            });

            renderMenu(service, sheet, pal, onConfigUpdated);
            decorView.addView(scrim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayRef = new WeakReference<>(scrim);
            return true;
        } catch (Throwable err) {
            return false;
        }
    }

    private static void renderMenu(
            InputMethodService service,
            LinearLayout root,
            RamblerKeyboardThemeSampler.KeyboardPalette pal,
            Runnable onConfigUpdated) {
        root.removeAllViews();
        Context ctx = service;
        HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(ctx);
        HexOfflineSettings.DiagnosticsSnapshot diag = HexOfflineSettings.readDiagnostics(ctx);

        // Header: Hex menu | Done
        LinearLayout header = RamblerUiFactory.rowCenter(ctx);
        LinearLayout titleBox = RamblerUiFactory.col(ctx);
        titleBox.addView(RamblerUiFactory.text(ctx, "Hex menu", 15.5f, pal.foreground, true));
        String diagSub = diag.hasData()
                ? String.format(Locale.US, "Last: %.2fx RTF \u00B7 %dms ASR \u00B7 %dms post",
                diag.rtf, diag.asrMs, diag.postMs)
                : "Hex \u00D7 Humming \u00D7 Shobdo";
        titleBox.addView(RamblerUiFactory.text(ctx, diagSub, 11f, pal.foregroundMuted, false));
        header.addView(titleBox, RamblerUiFactory.weight1());

        TextView doneBtn = makePill(ctx, "Done", true, pal);
        doneBtn.setOnClickListener(v -> dismiss());
        header.addView(doneBtn);
        root.addView(header, RamblerUiFactory.matchWrap(ctx, 0, 8));

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout body = RamblerUiFactory.col(ctx);
        scroll.addView(body);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(scroll, scrollLp);

        // Writing Style (mode switching lives cleanly in Settings -> Voice typing)
        body.addView(sectionLabel(ctx, "Writing Style", pal));
        HorizontalScrollView styleScroll = new HorizontalScrollView(ctx);
        styleScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout styleRow = RamblerUiFactory.rowCenter(ctx);
        String[] styles = {
                HexOfflineSettings.STYLE_POLISHED,
                HexOfflineSettings.STYLE_CASUAL,
                HexOfflineSettings.STYLE_FORMAL,
                HexOfflineSettings.STYLE_NOTES,
                HexOfflineSettings.STYLE_VERBATIM
        };
        for (String styleId : styles) {
            boolean sel = styleId.equals(hex.style);
            TextView chip = makeChip(ctx, HexOfflineSettings.displayStyleName(styleId), sel, pal);
            chip.setOnClickListener(v -> {
                HexOfflineSettings.writeStyle(ctx, styleId);
                if (onConfigUpdated != null) onConfigUpdated.run();
                renderMenu(service, root, pal, onConfigUpdated);
            });
            styleRow.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
        }
        styleScroll.addView(styleRow);
        body.addView(styleScroll, RamblerUiFactory.matchWrap(ctx, 0, 10));

        // 3. Dictation Language (Recent First)
        body.addView(sectionLabel(ctx, "Dictation Language (Recent first)", pal));
        HorizontalScrollView langScroll = new HorizontalScrollView(ctx);
        langScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout langRow = RamblerUiFactory.rowCenter(ctx);
        List<String> orderedLangs = new ArrayList<>(hex.recentLanguages);
        for (String code : QUICK_LANG_DEFAULTS) {
            if (!orderedLangs.contains(code)) orderedLangs.add(code);
        }
        for (String code : orderedLangs) {
            boolean sel = code.equals(hex.language);
            String label = RamblerVoiceTranslateSettings.badgeForCode(code);
            TextView chip = makeChip(ctx, label, sel, pal);
            chip.setOnClickListener(v -> {
                HexOfflineSettings.writeLanguage(ctx, code);
                if (onConfigUpdated != null) onConfigUpdated.run();
                renderMenu(service, root, pal, onConfigUpdated);
            });
            langRow.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
        }
        langScroll.addView(langRow);
        body.addView(langScroll, RamblerUiFactory.matchWrap(ctx, 0, 10));

        // 4. Universal Translation Quick Bar
        body.addView(sectionLabel(ctx, "Translation Mode (On-Device Only)", pal));
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        LinearLayout tRow = RamblerUiFactory.rowCenter(ctx);
        TextView tToggle = makeChip(ctx, tCfg.enabled ? ("\u2713 " + RamblerVoiceTranslateSettings.formatCompactBadge(ctx))
                : "Translate Off", tCfg.enabled, pal);
        tToggle.setOnClickListener(v -> {
            RamblerVoiceTranslateSettings.writeEnabled(ctx, !tCfg.enabled);
            RamblerVoiceTranslateRuntime.notifySettingsChanged();
            if (onConfigUpdated != null) onConfigUpdated.run();
            renderMenu(service, root, pal, onConfigUpdated);
        });
        tRow.addView(tToggle, RamblerUiFactory.wrap(ctx, 0, 6));

        TextView tConfig = makeChip(ctx, "Configure Languages...", false, pal);
        tConfig.setOnClickListener(v -> {
            dismiss();
            RamblerVoiceTranslateSheet.show(service);
        });
        tRow.addView(tConfig);
        body.addView(tRow, RamblerUiFactory.matchWrap(ctx, 0, 10));

        // 5. Formatting & Bar Toggles
        body.addView(sectionLabel(ctx, "Cleanup & Bar", pal));
        HorizontalScrollView fmtScroll = new HorizontalScrollView(ctx);
        fmtScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout fmtRow = RamblerUiFactory.rowCenter(ctx);
        addToggleChip(ctx, fmtRow, "Remove fillers", hex.removeFillers, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, !hex.removeFillers);
            renderMenu(service, root, pal, onConfigUpdated);
        });
        addToggleChip(ctx, fmtRow, "Smart lists", hex.smartLists, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_SMART_LISTS, !hex.smartLists);
            renderMenu(service, root, pal, onConfigUpdated);
        });
        addToggleChip(ctx, fmtRow, "Spoken numbers", hex.spokenNumbers, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, !hex.spokenNumbers);
            renderMenu(service, root, pal, onConfigUpdated);
        });
        addToggleChip(ctx, fmtRow, "Punctuation cmds", hex.punctuationCommands, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, !hex.punctuationCommands);
            renderMenu(service, root, pal, onConfigUpdated);
        });
        addToggleChip(ctx, fmtRow, "Voice-only bar", hex.voiceOnlyBar, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, !hex.voiceOnlyBar);
            if (onConfigUpdated != null) onConfigUpdated.run();
            renderMenu(service, root, pal, onConfigUpdated);
        });
        addToggleChip(ctx, fmtRow, "Sounds", hex.soundsEnabled, pal, () -> {
            HexOfflineSettings.writeBoolean(ctx, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, !hex.soundsEnabled);
            renderMenu(service, root, pal, onConfigUpdated);
        });
        fmtScroll.addView(fmtRow);
        body.addView(fmtScroll, RamblerUiFactory.matchWrap(ctx, 0, 10));

        // 6. Footer action
        TextView studioBtn = makePill(ctx, "Open Offline Voice Studio", false, pal);
        studioBtn.setOnClickListener(v -> {
            dismiss();
            Intent intent = new Intent(ctx, RamblerEnhancementsActivity.class)
                    .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                            RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            try { ctx.startActivity(intent); } catch (Throwable ignored) {}
        });
        body.addView(studioBtn, RamblerUiFactory.matchWrap());
    }

    private static void addToggleChip(
            Context ctx, LinearLayout row, String label, boolean on,
            RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable onClick) {
        TextView tv = makeChip(ctx, (on ? "\u2713 " : "") + label, on, pal);
        tv.setOnClickListener(v -> onClick.run());
        row.addView(tv, RamblerUiFactory.wrap(ctx, 0, 6));
    }

    private static TextView sectionLabel(
            Context ctx, String title, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(ctx, title, 11.5f, pal.foregroundMuted, true);
        tv.setPadding(0, 0, 0, dp(ctx, 5));
        return tv;
    }

    private static TextView makePill(
            Context ctx, String text, boolean active, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(
                ctx, text, 12.5f, active ? pal.onAccent : pal.foreground, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
        tv.setBackground(RamblerUiFactory.roundedBg(
                ctx, active ? pal.accent : pal.surfaceElevated, 999, 1,
                active ? pal.accent : pal.border));
        return tv;
    }

    private static TextView makeChip(
            Context ctx, String text, boolean selected, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(
                ctx, text, 11.5f, selected ? pal.badgeFg : pal.foreground, selected);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        tv.setBackground(RamblerUiFactory.roundedBg(
                ctx, selected ? pal.badgeBg : pal.surfaceElevated, 10, 1,
                selected ? pal.accent : pal.border));
        return tv;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static void applySafeSheetMargins(
            Context ctx, View decorView, FrameLayout.LayoutParams lp, WindowInsets wi) {
        int m = dp(ctx, 8);
        int insetL = 0, insetT = 0, insetR = 0, insetB = 0;
        WindowInsets resolved = wi != null ? wi : (decorView != null ? decorView.getRootWindowInsets() : null);
        if (resolved != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    int[] sys = Api30InsetsHelper.readSystemAndCutoutInsets(resolved);
                    insetL = sys[0];
                    insetT = sys[1];
                    insetR = sys[2];
                    insetB = sys[3];
                } else {
                    @SuppressWarnings("deprecation") int sysL = resolved.getSystemWindowInsetLeft();
                    @SuppressWarnings("deprecation") int sysT = resolved.getSystemWindowInsetTop();
                    @SuppressWarnings("deprecation") int sysR = resolved.getSystemWindowInsetRight();
                    @SuppressWarnings("deprecation") int sysB = resolved.getSystemWindowInsetBottom();
                    insetL = sysL;
                    insetT = sysT;
                    insetR = sysR;
                    insetB = sysB;
                }
            } catch (Throwable ignored) {}
        }
        lp.setMargins(
                Math.max(m, insetL),
                Math.max(dp(ctx, 28), insetT),
                Math.max(m, insetR),
                insetB > 0 ? (insetB + m) : m);
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        private Api30InsetsHelper() {}

        static int[] readSystemAndCutoutInsets(WindowInsets wi) {
            android.graphics.Insets sys = wi.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[] {sys.left, sys.top, sys.right, sys.bottom};
        }
    }
}
