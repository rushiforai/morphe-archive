/*
 * Anomaly Hex in-IME Inline Menu ("Hex menu | Done" — zero focus loss).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.annotation.TargetApi;
import android.app.Dialog;
import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Scrollable in-IME Hex control drawer for styles, languages, engines, and translation toggles. */
public final class HexInlineMenuView {
    public static final String OVERLAY_TAG = "rambler_hex_inline_menu_overlay";
    static final String TAG_ENGINE_ROW = "hex_inline_engine_row";
    private static final String[] QUICK_LANG_DEFAULTS = "bn,en,auto,es,fr,de,ar,hi,ur,ja,ko,zh,pt".split(","),
            STYLE_IDS = {HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.STYLE_CASUAL,
                    HexOfflineSettings.STYLE_FORMAL, HexOfflineSettings.STYLE_NOTES, HexOfflineSettings.STYLE_VERBATIM},
            ENGINE_IDS = {HexOfflineSettings.ENGINE_TINYASR_BN, HexOfflineSettings.ENGINE_ZIPFORMER_BN,
                    HexOfflineSettings.ENGINE_PARAKEET_TDT, HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL};
    private static WeakReference<View> overlayRef = new WeakReference<>(null);

    private HexInlineMenuView() {}

    public static boolean isShowing() { View v = overlayRef.get(); return v != null && v.getParent() != null; }

    public static void dismiss() {
        View v = overlayRef.get(); overlayRef = new WeakReference<>(null);
        if (v != null) {
            if (v.getParent() instanceof ViewGroup vg) { vg.removeView(v); vg.requestLayout(); }
            RamblerVoiceTranslateStripOverlay.scheduleSyncIfStarted(null);
        }
    }

    public static boolean show(InputMethodService service, Runnable onConfigUpdated) {
        if (service == null || !RamblerEnhancementsSettings.isOfflineVoiceAvailable(service)) { dismiss(); return false; }
        try {
            FrameLayout decor = resolveDecorFrame(service); if (decor == null) return false;
            dismiss(); RamblerVoiceTranslateSheet.dismiss();
            RamblerKeyboardThemeSampler.KeyboardPalette pal = RamblerKeyboardThemeSampler.sampleFromInputView(service, decor, null, false);
            FrameLayout scrim = createOverlayScrim(service, OVERLAY_TAG, v -> dismiss());
            LinearLayout sheet = createOverlayCard(service, pal);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            applySafeSheetMargins(service, decor, lp, decor.getRootWindowInsets());
            scrim.addView(sheet, lp);
            scrim.setOnApplyWindowInsetsListener((v, wi) -> {
                if (sheet.getLayoutParams() instanceof FrameLayout.LayoutParams slp) { applySafeSheetMargins(service, decor, slp, wi); sheet.setLayoutParams(slp); }
                return wi;
            });
            renderMenu(service, sheet, pal, onConfigUpdated);
            decor.addView(scrim, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayRef = new WeakReference<>(scrim);
            decor.requestLayout();
            return true;
        } catch (Throwable err) { android.util.Log.w("HexInlineMenuView", "Failed to show Hex inline menu", err); return false; }
    }

    private static void renderMenu(InputMethodService svc, LinearLayout root, RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable onCfg) {
        root.removeAllViews();
        HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(svc);
        HexOfflineSettings.DiagnosticsSnapshot diag = HexOfflineSettings.readDiagnostics(svc);

        LinearLayout header = RamblerUiFactory.rowCenter(svc), titleBox = RamblerUiFactory.col(svc);
        titleBox.addView(RamblerUiFactory.text(svc, "Hex menu", 15.5f, pal.foreground, true));
        titleBox.addView(RamblerUiFactory.text(svc, diag.hasData()
                ? String.format(Locale.US, "Last: %.2fx RTF \u00B7 %dms ASR \u00B7 %dms post", diag.rtf, diag.asrMs, diag.postMs)
                : "Offline Beta \u00B7 TinyASR \u00B7 Parakeet \u00B7 Whisper", 11f, pal.foregroundMuted, false));
        header.addView(titleBox, RamblerUiFactory.weight1());
        TextView done = makePill(svc, "Done", true, pal); done.setOnClickListener(v -> dismiss()); header.addView(done);
        root.addView(header, RamblerUiFactory.matchWrap(svc, 0, 8));

        ScrollView scroll = new ScrollView(svc); LinearLayout body = RamblerUiFactory.col(svc); scroll.addView(body);
        root.addView(scroll, RamblerUiFactory.matchWrap());

        body.addView(sectionLabel(svc, "Writing Style", pal));
        LinearLayout styleRow = hScrollRow(svc, body, 10);
        for (String id : STYLE_IDS) addSelectableChip(svc, styleRow, HexOfflineSettings.displayStyleName(id), id.equals(hex.style), pal,
                () -> { HexOfflineSettings.writeStyle(svc, id); refreshMenu(svc, root, pal, onCfg); });

        body.addView(sectionLabel(svc, "Dictation Language (Recent first)", pal));
        LinearLayout langRow = hScrollRow(svc, body, 10);
        List<String> langs = new ArrayList<>(hex.recentLanguages);
        for (String c : QUICK_LANG_DEFAULTS) if (!langs.contains(c)) langs.add(c);
        for (String c : langs) addSelectableChip(svc, langRow, RamblerVoiceTranslateSettings.badgeForCode(c), c.equals(hex.language), pal,
                () -> { HexOfflineSettings.writeLanguage(svc, c); refreshMenu(svc, root, pal, onCfg); });

        body.addView(sectionLabel(svc, "Offline ASR Engine", pal));
        LinearLayout engineRow = hScrollRow(svc, body, 10); engineRow.setTag(TAG_ENGINE_ROW);
        for (String id : resolveMenuEngines(svc, hex.engine)) addSelectableChip(svc, engineRow, shortEngineLabel(id), id.equals(hex.engine), pal,
                () -> { HexOfflineSettings.writeEngine(svc, id); refreshMenu(svc, root, pal, onCfg); });

        body.addView(sectionLabel(svc, "Translation Mode (On-Device Only)", pal));
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(svc);
        LinearLayout tRow = RamblerUiFactory.rowCenter(svc);
        addSelectableChip(svc, tRow, tCfg.enabled ? ("\u2713 " + RamblerVoiceTranslateSettings.formatCompactBadge(svc)) : "Translate Off",
                tCfg.enabled, pal, () -> { RamblerVoiceTranslateSettings.writeEnabled(svc, !tCfg.enabled); RamblerVoiceTranslateRuntime.notifySettingsChanged(); refreshMenu(svc, root, pal, onCfg); });
        TextView tConfig = makeChip(svc, "Configure Languages...", false, pal);
        tConfig.setOnClickListener(v -> { dismiss(); RamblerVoiceTranslateSheet.show(svc); });
        tRow.addView(tConfig); body.addView(tRow, RamblerUiFactory.matchWrap(svc, 0, 10));

        body.addView(sectionLabel(svc, "Cleanup & Bar", pal));
        LinearLayout fmtRow = hScrollRow(svc, body, 10);
        Object[][] toggles = {
                {"Remove fillers", HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, hex.removeFillers, false},
                {"Smart lists", HexOfflineSettings.PREF_KEY_SMART_LISTS, hex.smartLists, false},
                {"Spoken numbers", HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, hex.spokenNumbers, false},
                {"Punctuation cmds", HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, hex.punctuationCommands, false},
                {"Live preview", HexOfflineSettings.PREF_KEY_VAD_STREAMING, hex.vadStreaming, false},
                {"Voice-only bar", HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, hex.voiceOnlyBar, true},
                {"Sounds", HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, hex.soundsEnabled, false}};
        for (Object[] t : toggles) {
            String lbl = (String) t[0], key = (String) t[1]; boolean cur = (Boolean) t[2], ntf = (Boolean) t[3];
            addToggleChip(svc, fmtRow, lbl, cur, pal, () -> { HexOfflineSettings.writeBoolean(svc, key, !cur); refreshMenu(svc, root, pal, ntf ? onCfg : null); });
        }
        TextView studioBtn = makePill(svc, "Open Offline Voice Studio", false, pal);
        studioBtn.setOnClickListener(v -> { dismiss(); openOfflineStudio(svc); });
        body.addView(studioBtn, RamblerUiFactory.matchWrap());
    }

    private static void refreshMenu(InputMethodService svc, LinearLayout root, RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable cb) {
        if (cb != null) cb.run(); renderMenu(svc, root, pal, cb);
    }

    static void addToggleChip(Context ctx, LinearLayout row, String label, boolean on, RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable click) {
        addSelectableChip(ctx, row, (on ? "\u2713 " : "") + label, on, pal, click);
    }

    private static void addSelectableChip(Context ctx, LinearLayout row, String label, boolean sel, RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable click) {
        TextView tv = makeChip(ctx, label, sel, pal); tv.setOnClickListener(v -> click.run()); row.addView(tv, RamblerUiFactory.wrap(ctx, 0, 6));
    }

    private static List<String> resolveMenuEngines(Context ctx, String currentEngine) {
        String current = HexOfflineSettings.normalizeEngine(currentEngine);
        List<String> matching = new ArrayList<>(); int inst = 0;
        for (String id : ENGINE_IDS) {
            boolean ok = RamblerDirectAsrModelManager.isPackInstalled(ctx, RamblerOfflineModelCatalog.recommendedPackFor(id, HexOfflineSettings.LANG_AUTO));
            if (ok) inst++;
            if (ok || id.equals(current)) matching.add(id);
        }
        List<String> out = new ArrayList<>(); out.add(HexOfflineSettings.ENGINE_AUTO);
        if (inst == 0) Collections.addAll(out, ENGINE_IDS); else out.addAll(matching);
        return out;
    }

    private static String shortEngineLabel(String id) {
        return switch (HexOfflineSettings.normalizeEngine(id)) {
            case HexOfflineSettings.ENGINE_TINYASR_BN -> "TinyASR Bangla";
            case HexOfflineSettings.ENGINE_SHOBDO_BANGLA -> "Shobdo Ear";
            case HexOfflineSettings.ENGINE_ZIPFORMER_BN -> "Zipformer Bangla";
            case HexOfflineSettings.ENGINE_PARAKEET_TDT -> "Parakeet";
            case HexOfflineSettings.ENGINE_HEX_WHISPER_TINY -> "Whisper Tiny";
            case HexOfflineSettings.ENGINE_HEX_WHISPER_BASE -> "Whisper Base";
            case HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL -> "Whisper Small";
            default -> "Auto";
        };
    }

    static FrameLayout resolveDecorFrame(InputMethodService svc) {
        Dialog d = svc == null ? null : svc.getWindow(); Window w = d == null ? null : d.getWindow();
        return (w != null && w.getDecorView() instanceof FrameLayout fl) ? fl : null;
    }

    static FrameLayout createOverlayScrim(Context ctx, String tag, View.OnClickListener onDismiss) {
        FrameLayout f = new FrameLayout(ctx); f.setTag(tag); f.setBackgroundColor(0x73000000); f.setClickable(true); f.setOnClickListener(onDismiss); return f;
    }

    static LinearLayout createOverlayCard(Context ctx, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        LinearLayout c = new LinearLayout(ctx); c.setOrientation(LinearLayout.VERTICAL); c.setClickable(true);
        int h = dp(ctx, 14), v = dp(ctx, 12); c.setPadding(h, v, h, v);
        c.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surface, 18, 1, pal.border)); return c;
    }

    static LinearLayout hScrollRow(Context ctx, LinearLayout parent, int bottomMarginDp) {
        HorizontalScrollView s = new HorizontalScrollView(ctx); s.setHorizontalScrollBarEnabled(false);
        LinearLayout row = RamblerUiFactory.rowCenter(ctx); s.addView(row); parent.addView(s, RamblerUiFactory.matchWrap(ctx, 0, bottomMarginDp));
        return row;
    }

    static void openOfflineStudio(Context ctx) {
        try {
            ctx.startActivity(new Intent(ctx, RamblerEnhancementsActivity.class)
                    .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        } catch (Throwable ignored) {}
    }

    static void openVoiceTranslateSettings(Context ctx) {
        try {
            ctx.startActivity(new Intent(ctx, RamblerEnhancementsActivity.class)
                    .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_VOICE_TRANSLATE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        } catch (Throwable ignored) {}
    }

    private static TextView sectionLabel(Context ctx, String title, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(ctx, title, 11.5f, pal.foregroundMuted, true); tv.setPadding(0, 0, 0, dp(ctx, 5)); return tv;
    }

    static TextView makePill(Context ctx, String text, boolean active, RamblerKeyboardThemeSampler.KeyboardPalette pal) { return makePill(ctx, text, active, pal, 8); }
    static TextView makePill(Context ctx, String text, boolean active, RamblerKeyboardThemeSampler.KeyboardPalette pal, int vPadDp) {
        TextView tv = RamblerUiFactory.text(ctx, text, 12.5f, active ? pal.onAccent : pal.foreground, true);
        tv.setGravity(Gravity.CENTER); tv.setPadding(dp(ctx, 12), dp(ctx, vPadDp), dp(ctx, 12), dp(ctx, vPadDp));
        tv.setBackground(RamblerUiFactory.roundedBg(ctx, active ? pal.accent : pal.surfaceElevated, 999, 1, active ? pal.accent : pal.border));
        return tv;
    }

    static TextView makeChip(Context ctx, String text, boolean sel, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(ctx, text, 11.5f, sel ? pal.badgeFg : pal.foreground, sel);
        tv.setGravity(Gravity.CENTER); tv.setSingleLine(true); tv.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        tv.setBackground(RamblerUiFactory.roundedBg(ctx, sel ? pal.badgeBg : pal.surfaceElevated, 10, 1, sel ? pal.accent : pal.border));
        return tv;
    }

    static int dp(Context ctx, int dp) { return Math.round(dp * ctx.getResources().getDisplayMetrics().density); }

    static void applySafeSheetMargins(Context ctx, View decor, FrameLayout.LayoutParams lp, WindowInsets wi) {
        int m = dp(ctx, 8), l = 0, t = 0, r = 0, b = 0;
        WindowInsets res = wi != null ? wi : (decor != null ? decor.getRootWindowInsets() : null);
        if (res != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    int[] sys = Api30InsetsHelper.read(res); l = sys[0]; t = sys[1]; r = sys[2]; b = sys[3];
                } else {
                    @SuppressWarnings("deprecation") int sL = res.getSystemWindowInsetLeft(), sT = res.getSystemWindowInsetTop(),
                            sR = res.getSystemWindowInsetRight(), sB = res.getSystemWindowInsetBottom();
                    l = sL; t = sT; r = sR; b = sB;
                }
            } catch (Throwable ignored) {}
        }
        lp.setMargins(Math.max(m, l), Math.max(dp(ctx, 28), t), Math.max(m, r), b > 0 ? (b + m) : m);
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        static int[] read(WindowInsets wi) {
            android.graphics.Insets s = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[] {s.left, s.top, s.right, s.bottom};
        }
    }
}
