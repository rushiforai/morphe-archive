/*
 * In-IME Universal Dictation Translation Mode bottom sheet (zero focus loss).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.inputmethodservice.InputMethodService;
import android.text.TextUtils;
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

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

/**
 * Theme-synced in-IME sheet for configuring Dictation Translation Mode ("dictate in Source
 * -> output in Target") without leaving the host app or losing cursor focus.
 */
public final class RamblerVoiceTranslateSheet {
    public static final String SHEET_OVERLAY_TAG = "rambler_voice_translate_sheet_overlay";

    private static WeakReference<View> activeOverlayRef = new WeakReference<>(null);
    private static boolean pickingSource;
    private static String filterQuery = "";

    private RamblerVoiceTranslateSheet() {}

    public static boolean isShowing() {
        View v = activeOverlayRef.get();
        return v != null && v.getParent() != null;
    }

    public static void dismiss() {
        View v = activeOverlayRef.get();
        activeOverlayRef = new WeakReference<>(null);
        if (v != null && v.getParent() instanceof ViewGroup vg) {
            vg.removeView(v);
        }
    }

    /** Reflective entry point called from Gboard's Second Toolbar and Strip buttons. */
    public static boolean toggleFromSecondToolbar(InputMethodService service) {
        if (service == null) return false;
        if (isShowing()) {
            dismiss();
            return true;
        }
        return show(service);
    }

    public static boolean show(InputMethodService service) {
        if (service == null) return false;
        try {
            Dialog winDialog = service.getWindow();
            Window window = winDialog == null ? null : winDialog.getWindow();
            View decor = window == null ? null : window.getDecorView();
            if (!(decor instanceof FrameLayout decorView)) return false;

            dismiss();
            RamblerVoiceOrbRuntime.dismissHexInlineMenuIfOpen();
            pickingSource = false;
            filterQuery = "";

            RamblerKeyboardThemeSampler.KeyboardPalette kbPal =
                    RamblerKeyboardThemeSampler.sampleFromInputView(service, decorView, null, false);

            FrameLayout scrim = new FrameLayout(service);
            scrim.setTag(SHEET_OVERLAY_TAG);
            scrim.setBackgroundColor(0x73000000);
            scrim.setClickable(true);
            scrim.setOnClickListener(v -> dismiss());

            LinearLayout card = new LinearLayout(service);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setClickable(true);
            int pad = dp(service, 14);
            card.setPadding(pad, dp(service, 12), pad, dp(service, 12));
            card.setBackground(RamblerUiFactory.roundedBg(
                    service, kbPal.surface, 18, 1, kbPal.border));

            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            int margin = dp(service, 8);
            cardLp.setMargins(margin, dp(service, 24), margin, dp(service, 8));
            scrim.addView(card, cardLp);

            renderCardContents(service, card, kbPal);
            decorView.addView(scrim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            activeOverlayRef = new WeakReference<>(scrim);
            return true;
        } catch (Throwable err) {
            return false;
        }
    }

    private static void renderCardContents(
            InputMethodService service,
            LinearLayout card,
            RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        card.removeAllViews();
        Context ctx = service;
        RamblerVoiceTranslateSettings.Snapshot s = RamblerVoiceTranslateSettings.snapshot(ctx);
        String voiceMode = RamblerEnhancementsSettings.readVoiceTypingMode(ctx);
        boolean offlineVoiceMode = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(voiceMode);
        String modeLabel = offlineVoiceMode ? "Offline \u2B21 (On-Device Only)"
                : (RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(voiceMode)
                ? "Standard Gboard" : "Rambler+");

        // Header row: Title + Mode pill + Done
        LinearLayout header = RamblerUiFactory.rowCenter(ctx);
        LinearLayout titleCol = RamblerUiFactory.col(ctx);
        TextView title = RamblerUiFactory.text(ctx, "Dictation Translation", 15.5f, pal.foreground, true);
        TextView sub = RamblerUiFactory.text(ctx, "Active mode: " + modeLabel, 11.5f, pal.foregroundMuted, false);
        titleCol.addView(title);
        titleCol.addView(sub);
        header.addView(titleCol, RamblerUiFactory.weight1());

        TextView doneBtn = makePill(ctx, "Done", true, pal);
        doneBtn.setOnClickListener(v -> dismiss());
        header.addView(doneBtn);
        card.addView(header, RamblerUiFactory.matchWrap(ctx, 0, 10));

        // Master Enable + Source -> Target swap row
        LinearLayout pairRow = RamblerUiFactory.rowCenter(ctx);
        TextView toggleBtn = makePill(ctx, s.enabled ? "ON \u2713" : "Off", s.enabled, pal);
        toggleBtn.setOnClickListener(v -> {
            RamblerVoiceTranslateSettings.writeEnabled(ctx, !s.enabled);
            RamblerVoiceTranslateRuntime.notifySettingsChanged();
            renderCardContents(service, card, pal);
        });
        pairRow.addView(toggleBtn, RamblerUiFactory.wrap(ctx, 0, 8));

        TextView srcBtn = makePill(ctx,
                RamblerVoiceTranslateSettings.badgeForCode(s.sourceLang) + " \u25BE", pickingSource, pal);
        srcBtn.setOnClickListener(v -> {
            pickingSource = true;
            renderCardContents(service, card, pal);
        });
        pairRow.addView(srcBtn, RamblerUiFactory.weight1(ctx, 0, 4));

        TextView swapBtn = makePill(ctx, "\u21C4", false, pal);
        swapBtn.setOnClickListener(v -> {
            RamblerVoiceTranslateSettings.swapSourceAndTarget(ctx);
            RamblerVoiceTranslateRuntime.notifySettingsChanged();
            renderCardContents(service, card, pal);
        });
        pairRow.addView(swapBtn, RamblerUiFactory.wrap(ctx, 4, 4));

        TextView dstBtn = makePill(ctx,
                RamblerVoiceTranslateSettings.badgeForCode(s.targetLang) + " \u25BE", !pickingSource, pal);
        dstBtn.setOnClickListener(v -> {
            pickingSource = false;
            renderCardContents(service, card, pal);
        });
        pairRow.addView(dstBtn, RamblerUiFactory.weight1(ctx, 4, 0));
        card.addView(pairRow, RamblerUiFactory.matchWrap(ctx, 0, 8));

        // Recent quick-pick row
        HorizontalScrollView recentsScroll = new HorizontalScrollView(ctx);
        recentsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout recentsRow = RamblerUiFactory.rowCenter(ctx);
        if (pickingSource) {
            TextView autoChip = makeChip(ctx, "Auto-detect", "auto".equals(s.sourceLang), pal);
            autoChip.setOnClickListener(v -> {
                RamblerVoiceTranslateSettings.writeSourceLang(ctx, "auto");
                RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
                RamblerVoiceTranslateRuntime.notifySettingsChanged();
                renderCardContents(service, card, pal);
            });
            recentsRow.addView(autoChip, RamblerUiFactory.wrap(ctx, 0, 6));
        }
        String currentCode = pickingSource ? s.sourceLang : s.targetLang;
        for (String code : s.recentTargets) {
            TextView chip = makeChip(ctx, RamblerVoiceTranslateSettings.displayName(code),
                    code.equals(currentCode), pal);
            chip.setOnClickListener(v -> {
                if (pickingSource) RamblerVoiceTranslateSettings.writeSourceLang(ctx, code);
                else RamblerVoiceTranslateSettings.writeTargetLang(ctx, code);
                RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
                RamblerVoiceTranslateRuntime.notifySettingsChanged();
                renderCardContents(service, card, pal);
            });
            recentsRow.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
        }
        recentsScroll.addView(recentsRow);
        card.addView(recentsScroll, RamblerUiFactory.matchWrap(ctx, 0, 8));

        // Search filter + 40+ scrollable language picker
        EditText searchBox = new EditText(ctx);
        searchBox.setHint(pickingSource ? "Search dictate-from language..." : "Search output language...");
        searchBox.setSingleLine(true);
        searchBox.setTextColor(pal.foreground);
        searchBox.setHintTextColor(pal.foregroundMuted);
        searchBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        searchBox.setPadding(dp(ctx, 10), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
        searchBox.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surfaceElevated, 10, 1, pal.border));
        if (!filterQuery.isEmpty()) {
            searchBox.setText(filterQuery);
            searchBox.setSelection(filterQuery.length());
        }
        card.addView(searchBox, RamblerUiFactory.matchWrap(ctx, 0, 6));

        ScrollView langScroll = new ScrollView(ctx);
        LinearLayout langList = RamblerUiFactory.col(ctx);
        langScroll.addView(langList);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 140));
        scrollLp.bottomMargin = dp(ctx, 8);
        card.addView(langScroll, scrollLp);

        Runnable populateLangs = () -> {
            langList.removeAllViews();
            String q = filterQuery == null ? "" : filterQuery.trim().toLowerCase(Locale.ROOT);
            for (RamblerVoiceTranslateSettings.LanguageEntry entry : RamblerVoiceTranslateSettings.LANGUAGES) {
                if (!pickingSource && "auto".equals(entry.code)) continue;
                if (!q.isEmpty() && !entry.englishName.toLowerCase(Locale.ROOT).contains(q)
                        && !entry.nativeName.toLowerCase(Locale.ROOT).contains(q)
                        && !entry.code.toLowerCase(Locale.ROOT).contains(q)) {
                    continue;
                }
                boolean selected = entry.code.equals(pickingSource ? s.sourceLang : s.targetLang);
                LinearLayout item = RamblerUiFactory.rowCenter(ctx, 10, 7, 10, 7);
                item.setBackground(RamblerUiFactory.roundedBg(
                        ctx, selected ? pal.badgeBg : pal.surfaceElevated, 8));
                TextView name = RamblerUiFactory.text(ctx,
                        RamblerVoiceTranslateSettings.displayName(entry.code), 12.5f,
                        selected ? pal.badgeFg : pal.foreground, selected);
                item.addView(name, RamblerUiFactory.weight1());
                item.addView(RamblerUiFactory.text(ctx, entry.badgeCode, 11f,
                        selected ? pal.badgeFg : pal.foregroundMuted, true));
                item.setOnClickListener(v -> {
                    if (pickingSource) RamblerVoiceTranslateSettings.writeSourceLang(ctx, entry.code);
                    else RamblerVoiceTranslateSettings.writeTargetLang(ctx, entry.code);
                    RamblerVoiceTranslateSettings.writeEnabled(ctx, true);
                    RamblerVoiceTranslateRuntime.notifySettingsChanged();
                    renderCardContents(service, card, pal);
                });
                langList.addView(item, RamblerUiFactory.matchWrap(ctx, 0, 4));
            }
        };
        RamblerUiFactory.onTextChanged(searchBox, text -> {
            filterQuery = text;
            populateLangs.run();
        });
        populateLangs.run();

        // Option toggles row
        HorizontalScrollView optsScroll = new HorizontalScrollView(ctx);
        optsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout optsRow = RamblerUiFactory.rowCenter(ctx);
        addOptionChip(ctx, optsRow, "Next dictation only", s.nextDictationOnly, pal, () -> {
            RamblerVoiceTranslateSettings.writeNextDictationOnly(ctx, !s.nextDictationOnly);
            renderCardContents(service, card, pal);
        });
        addOptionChip(ctx, optsRow, "Keep style", s.applyStyleAfterTranslate, pal, () -> {
            RamblerVoiceTranslateSettings.writeBoolean(
                    ctx, RamblerVoiceTranslateSettings.PREF_KEY_KEEP_STYLE, !s.applyStyleAfterTranslate);
            renderCardContents(service, card, pal);
        });
        addOptionChip(ctx, optsRow, "Undo chip", s.showUndoOriginalChip, pal, () -> {
            RamblerVoiceTranslateSettings.writeBoolean(
                    ctx, RamblerVoiceTranslateSettings.PREF_KEY_UNDO_CHIP, !s.showUndoOriginalChip);
            renderCardContents(service, card, pal);
        });
        addOptionChip(ctx, optsRow, "Under strip", s.showButtonUnderStrip, pal, () -> {
            RamblerVoiceTranslateSettings.writeBoolean(
                    ctx, RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, !s.showButtonUnderStrip);
            RamblerVoiceTranslateRuntime.notifySettingsChanged();
            renderCardContents(service, card, pal);
        });
        optsScroll.addView(optsRow);
        card.addView(optsScroll, RamblerUiFactory.matchWrap(ctx, 0, 8));

        // Engine row (cloud engines strictly disabled when Offline mode is active)
        HorizontalScrollView engScroll = new HorizontalScrollView(ctx);
        engScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout engRow = RamblerUiFactory.rowCenter(ctx);
        boolean offlineAvailable = RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx);
        String effective = RamblerVoiceTranslateSettings.effectiveEngine(ctx, offlineVoiceMode);
        addEngineChip(ctx, engRow, offlineVoiceMode ? "Auto (Offline ONNX)" : "Auto",
                RamblerVoiceTranslateSettings.ENGINE_AUTO, s.engine, false, pal, () -> {
                    RamblerVoiceTranslateSettings.writeEngine(ctx, RamblerVoiceTranslateSettings.ENGINE_AUTO);
                    renderCardContents(service, card, pal);
                });
        addEngineChip(ctx, engRow, offlineAvailable ? "On-Device NMT" : "On-Device NMT (Coming soon)",
                RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX, s.engine, !offlineAvailable, pal, () -> {
                    RamblerVoiceTranslateSettings.writeEngine(
                            ctx, RamblerVoiceTranslateSettings.ENGINE_OFFLINE_ONNX);
                    renderCardContents(service, card, pal);
                });
        addEngineChip(ctx, engRow, offlineVoiceMode ? "Gemini (Offline blocked)" : "Gemini BYOK",
                RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK, s.engine, offlineVoiceMode, pal, () -> {
                    RamblerVoiceTranslateSettings.writeEngine(
                            ctx, RamblerVoiceTranslateSettings.ENGINE_GEMINI_BYOK);
                    renderCardContents(service, card, pal);
                });
        addEngineChip(ctx, engRow, offlineVoiceMode ? "OpenAI (Offline blocked)" : "OpenAI BYOK",
                RamblerVoiceTranslateSettings.ENGINE_OPENAI_BYOK, s.engine, offlineVoiceMode, pal, () -> {
                    RamblerVoiceTranslateSettings.writeEngine(
                            ctx, RamblerVoiceTranslateSettings.ENGINE_OPENAI_BYOK);
                    renderCardContents(service, card, pal);
                });
        engScroll.addView(engRow);
        card.addView(engScroll, RamblerUiFactory.matchWrap(ctx, 0, 8));

        // Footer status / Offline Studio link
        LinearLayout footer = RamblerUiFactory.rowCenter(ctx);
        String notice = RamblerVoiceTranslateRuntime.readLastStatusNotice();
        String footerInfo = !notice.isEmpty() ? notice : ("Active engine: " + effective);
        TextView infoTv = RamblerUiFactory.text(ctx, footerInfo, 11f, pal.foregroundMuted, false);
        infoTv.setEllipsize(TextUtils.TruncateAt.END);
        infoTv.setSingleLine(true);
        footer.addView(infoTv, RamblerUiFactory.weight1());

        TextView studioBtn = makeChip(
                ctx, offlineAvailable ? "Offline Studio" : "Offline (Coming soon)", false, pal);
        if (offlineAvailable) {
            studioBtn.setOnClickListener(v -> {
                dismiss();
                Intent intent = new Intent(ctx, RamblerEnhancementsActivity.class)
                        .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                                RamblerEnhancementsActivity.SECTION_OFFLINE_VOICE)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                try { ctx.startActivity(intent); } catch (Throwable ignored) {}
            });
        } else {
            studioBtn.setEnabled(false);
            studioBtn.setClickable(false);
            studioBtn.setFocusable(false);
            studioBtn.setAlpha(0.45f);
        }
        footer.addView(studioBtn);
        card.addView(footer);
    }

    private static void addOptionChip(
            Context ctx, LinearLayout row, String label, boolean checked,
            RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable onClick) {
        TextView chip = makeChip(ctx, (checked ? "\u2713 " : "") + label, checked, pal);
        chip.setOnClickListener(v -> onClick.run());
        row.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
    }

    private static void addEngineChip(
            Context ctx, LinearLayout row, String label, String engineId, String selectedEngine,
            boolean blocked, RamblerKeyboardThemeSampler.KeyboardPalette pal, Runnable onClick) {
        boolean selected = !blocked && engineId.equals(selectedEngine);
        TextView chip = makeChip(ctx, label, selected, pal);
        chip.setEnabled(!blocked);
        chip.setAlpha(blocked ? 0.42f : 1.0f);
        if (!blocked) chip.setOnClickListener(v -> onClick.run());
        row.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
    }

    private static TextView makePill(
            Context ctx, String text, boolean active, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(
                ctx, text, 12.5f, active ? pal.onAccent : pal.foreground, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 12), dp(ctx, 7));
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
}
