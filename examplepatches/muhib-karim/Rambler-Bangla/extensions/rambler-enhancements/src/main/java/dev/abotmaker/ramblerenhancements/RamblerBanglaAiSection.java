/*
 * On-Device Bangla AI Settings Section (SECTION_BANGLA_AI): Strictly Opt-In Toggles,
 * Mode Picker, Safe Clipboard Opt-In, Learned Writing Profile Inspector & Reset Controls.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * Renders the {@code SECTION_BANGLA_AI} settings screen inside {@link RamblerEnhancementsActivity}.
 * Completely independent of {@code OFFLINE_VOICE_MODE_PUBLIC}.
 */
final class RamblerBanglaAiSection {
    static final String TAG_PRIVACY_HEADER_CARD = "bangla_ai_privacy_header_card";
    static final String TAG_PROFILE_CARD = "bangla_ai_profile_card";
    static final String TAG_VIEW_PHRASES_BTN = "bangla_ai_view_phrases_btn";
    static final String TAG_RESET_PROFILE_BTN = "bangla_ai_reset_profile_btn";

    private static final String[] REWRITE_MODES = {
            RamblerBanglaRewriteEngine.MODE_PROOFREAD,
            RamblerBanglaRewriteEngine.MODE_FORMAL,
            RamblerBanglaRewriteEngine.MODE_CASUAL,
            RamblerBanglaRewriteEngine.MODE_SHORTER,
            RamblerBanglaRewriteEngine.MODE_SUMMARIZE
    };

    private RamblerBanglaAiSection() {}

    static void build(
            RamblerEnhancementsActivity act,
            LinearLayout container,
            Runnable onRefresh) {
        if (act == null || container == null) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        RamblerBanglaAiSettings.Snapshot snap = RamblerBanglaAiSettings.snapshot(act);
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(act);

        // 1. Privacy & Opt-in Header Card
        LinearLayout headerCard = RamblerUiFactory.card(act, 16, 13, false);
        headerCard.setTag(TAG_PRIVACY_HEADER_CARD);
        headerCard.setContentDescription(
                "100% local on-device Bangla AI. Strictly opt-in, all off by default, never learns in passwords, incognito, or locked Direct Boot.");
        headerCard.addView(RamblerUiFactory.text(
                act, "100% Local On-Device Bangla AI", 15.5f, pal.primary, true));
        headerCard.addView(RamblerUiFactory.text(
                act,
                "100% local on-device \u00B7 Strictly opt-in (all OFF by default) \u00B7 "
                        + "Never learns in passwords, incognito fields, or Locked Direct-Boot storage.",
                12.5f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 4, 0));
        container.addView(headerCard, RamblerUiFactory.matchWrap(act, 0, 12));

        // 2. Main 4 Opt-in Features
        RamblerUiFactory.addSectionHeader(act, container, "On-device AI features (opt-in)", pal);

        addToggle(act, container,
                "Offline Bangla Rewrite & Summarize",
                "Proofread, Formal (\u0986\u09AA\u09A8\u09BF), Casual (\u09A4\u09C1\u09AE\u09BF), Shorter & Summarize locally inside the Bangla AI toolbar sheet.",
                snap.rewriteEnabled, v -> {
                    RamblerBanglaAiSettings.writeRewriteEnabled(act, v);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
                    refreshToolbarReflective();
                    if (onRefresh != null) onRefresh.run();
                });

        if (snap.rewriteEnabled) {
            String modeLabel = RamblerBanglaRewriteEngine.displayModeLabel(snap.preferredRewriteMode);
            LinearLayout modeRow = RamblerUiFactory.addSettingsRow(
                    act, container,
                    "Default rewrite mode",
                    "Preselected rewrite style when opening the Bangla AI sheet.",
                    modeLabel,
                    true,
                    () -> showRewriteModePicker(act, snap.preferredRewriteMode, onRefresh));
            applyTouchAndA11y(act, modeRow, "Default rewrite mode: " + modeLabel);
        }

        if (snap.rewriteEnabled || snap.smartRepliesEnabled) {
            addToggle(act, container,
                    "Show Bangla AI toolbar button",
                    "Exposes the Bangla AI button in Gboard's toolbar catalog and Second Toolbar.",
                    snap.showToolbarButton, v -> {
                        RamblerBanglaAiSettings.writeShowToolbarButton(act, v);
                        RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
                        refreshToolbarReflective();
                        if (onRefresh != null) onRefresh.run();
                    });
        }

        addToggle(act, container,
                "Bangla Smart Replies (Short / Polite / Formal)",
                "Shows 1-tap Short, Polite, and Formal Bangla reply chips in empty compose bars and the Bangla AI sheet.",
                snap.smartRepliesEnabled, v -> {
                    RamblerBanglaAiSettings.writeSmartRepliesEnabled(act, v);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
                    refreshToolbarReflective();
                    if (onRefresh != null) onRefresh.run();
                });

        if (snap.smartRepliesEnabled) {
            addToggle(act, container,
                    "Use safe clipboard text as reply prompt",
                    "Opt-in: inspects safe non-sensitive clipboard text as incoming message context for Smart Replies (OFF by default).",
                    snap.clipboardReplyContextEnabled, v -> {
                        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(act, v);
                        if (onRefresh != null) onRefresh.run();
                    });
        }

        addToggle(act, container,
                "Context-Aware Bangla Suggestions",
                "RBLM v5 next-word & prefix completions blended with your personal writing-style profile.",
                snap.contextSuggestionsEnabled, v -> {
                    RamblerBanglaAiSettings.writeContextSuggestionsEnabled(act, v);
                    if (onRefresh != null) onRefresh.run();
                });

        if (snap.contextSuggestionsEnabled) {
            addToggle(act, container,
                    "Prioritize Bangla context chips",
                    "Prioritize context-aware Bangla chips on Gboard's native suggestion strip when available.",
                    snap.prioritizeContextChips, v -> {
                        RamblerBanglaAiSettings.writePrioritizeContextChips(act, v);
                        if (onRefresh != null) onRefresh.run();
                    });
        }

        addToggle(act, container,
                "Personal Writing-Style Learning",
                "CE-only local profile of sentence rhythm, \u0986\u09AA\u09A8\u09BF/\u09A4\u09C1\u09AE\u09BF register, \u0964/. punctuation & 3-hit favorite phrases (excluded from backups).",
                snap.styleLearningEnabled, v -> {
                    RamblerBanglaAiSettings.writeStyleLearningEnabled(act, v);
                    if (onRefresh != null) onRefresh.run();
                });

        // 3. Learned Writing Profile Inspector Card
        RamblerUiFactory.addSectionHeader(act, container, "Learned writing profile (device-only)", pal);
        LinearLayout profileCard = RamblerUiFactory.card(act, 16, 13, false);
        profileCard.setTag(TAG_PROFILE_CARD);

        if (style != null && style.hasData()) {
            profileCard.addView(RamblerUiFactory.text(
                    act, style.registerSummary(), 12.5f, pal.accent, true),
                    RamblerUiFactory.matchWrap(act, 0, 6));
        }

        String registerVal = (style != null && style.hasData())
                ? formatRegisterLabel(style.dominantRegister)
                : "No data yet (Balanced)";
        String rhythmVal = (style != null && style.hasData())
                ? String.format(Locale.US, "%.1f words/sentence (%d samples)",
                style.avgWordsPerSentence, style.sampleCount)
                : "0 samples";
        String punctVal = style != null
                ? ("\u0964 Dari: " + style.dariCount + " \u00B7 . Period: " + style.periodCount
                + " \u00B7 Bare: " + style.bareCount)
                : "No punctuation stats yet";
        String scriptVal = style != null
                ? ("Pure Bangla: " + style.pureBnCount + " \u00B7 Mixed: " + style.mixedCount
                + " \u00B7 Digits (\u09E6-\u09EF/0-9): " + style.bnDigitCount + "/" + style.asciiDigitCount)
                : "No script mix stats yet";
        int phraseCount = (style != null && style.promotedPhrases != null) ? style.promotedPhrases.size() : 0;
        String phrasesVal = phraseCount + " promoted phrase" + (phraseCount == 1 ? "" : "s");

        addMetricLine(act, profileCard, "Preferred register", registerVal, pal);
        addMetricLine(act, profileCard, "Avg words/sentence", rhythmVal, pal);
        addMetricLine(act, profileCard, "Ending punctuation", punctVal, pal);
        addMetricLine(act, profileCard, "Script mix", scriptVal, pal);
        addMetricLine(act, profileCard, "Promoted phrases count", phrasesVal, pal);

        LinearLayout actionRow = RamblerUiFactory.rowCenter(act);
        TextView viewPhrasesBtn = RamblerUiFactory.chipButton(
                act, "View & remove phrases", pal, false, 10, pal.surface, 10, 10);
        viewPhrasesBtn.setTag(TAG_VIEW_PHRASES_BTN);
        viewPhrasesBtn.setContentDescription("View and remove learned phrases");
        viewPhrasesBtn.setOnClickListener(v -> showPhrasesDialog(act, onRefresh));
        actionRow.addView(viewPhrasesBtn, RamblerUiFactory.weight1(act, 0, 4));

        TextView resetBtn = RamblerUiFactory.chipButton(
                act, "Reset writing profile", pal, false, 10, pal.surface, 10, 10);
        resetBtn.setTag(TAG_RESET_PROFILE_BTN);
        resetBtn.setContentDescription("Reset personal writing profile");
        resetBtn.setOnClickListener(v -> showResetConfirmDialog(act, onRefresh));
        actionRow.addView(resetBtn, RamblerUiFactory.weight1(act, 4, 0));

        profileCard.addView(actionRow, RamblerUiFactory.matchWrap(act, 8, 0));
        container.addView(profileCard, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    private static String formatRegisterLabel(String reg) {
        if ("formal".equals(reg)) return "Formal (\u0986\u09AA\u09A8\u09BF)";
        if ("casual_tumi".equals(reg)) return "Casual (\u09A4\u09C1\u09AE\u09BF)";
        if ("casual_tui".equals(reg)) return "Casual (\u09A4\u09C1\u0987)";
        return "Balanced";
    }

    private static void addMetricLine(
            Context ctx,
            LinearLayout card,
            String label,
            String value,
            RamblerWaveformDialogs.Palette pal) {
        LinearLayout row = RamblerUiFactory.rowCenter(ctx);
        row.setMinimumHeight(RamblerUiFactory.dp(ctx, 32));
        TextView lbl = RamblerUiFactory.text(ctx, label, 13f, pal.secondary, false);
        TextView val = RamblerUiFactory.text(ctx, value, 13f, pal.primary, true);
        row.addView(lbl, RamblerUiFactory.weight1(ctx, 0, 8));
        row.addView(val, RamblerUiFactory.wrap());
        card.addView(row, RamblerUiFactory.matchWrap(ctx, 0, 4));
    }

    private static void showRewriteModePicker(
            RamblerEnhancementsActivity act,
            String currentMode,
            Runnable onRefresh) {
        String[] labels = new String[REWRITE_MODES.length];
        for (int i = 0; i < REWRITE_MODES.length; i++) {
            labels[i] = RamblerBanglaRewriteEngine.displayModeLabel(REWRITE_MODES[i]);
        }
        RamblerUiFactory.showSingleChoiceDialog(
                act,
                "Default rewrite mode",
                labels,
                REWRITE_MODES,
                currentMode,
                chosen -> {
                    RamblerBanglaAiSettings.writePreferredRewriteMode(act, chosen);
                    if (onRefresh != null) onRefresh.run();
                });
    }

    private static void showPhrasesDialog(RamblerEnhancementsActivity act, Runnable onRefresh) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        LinearLayout listBox = RamblerUiFactory.col(act, 16, 8, 16, 8);
        ScrollView scroll = RamblerUiFactory.wrapScroll(act, listBox);

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            listBox.removeAllViews();
            RamblerWritingStyleStore.StyleSnapshot fresh = RamblerWritingStyleStore.snapshot(act);
            List<RamblerWritingStyleStore.PhraseEntry> phrases =
                    fresh != null ? fresh.promotedPhrases : null;
            if (phrases == null || phrases.isEmpty()) {
                listBox.addView(RamblerUiFactory.emptyMessage(
                        act, "No promoted phrases learned yet (phrases promote after 3 repeated uses).", pal));
                return;
            }
            for (RamblerWritingStyleStore.PhraseEntry entry : phrases) {
                if (entry == null || entry.phrase == null || entry.phrase.isEmpty()) continue;
                LinearLayout row = RamblerUiFactory.rowCenter(act, 8, 4, 8, 4);
                int minTouch = RamblerUiFactory.dp(act, 48);
                row.setMinimumHeight(minTouch);
                row.setBackground(RamblerUiFactory.subTileBackground(act, pal));

                LinearLayout textCol = RamblerUiFactory.col(act);
                textCol.addView(RamblerUiFactory.text(act, entry.phrase, 14f, pal.primary, true));
                textCol.addView(RamblerUiFactory.text(
                        act, "Used " + entry.count + " time(s)", 11.5f, pal.secondary, false));
                row.addView(textCol, RamblerUiFactory.weight1(act, 0, 8));

                TextView removeBtn = RamblerUiFactory.linkAction(
                        act, "Remove", 13f, pal.accent, 10, 8, 10, 8, () -> {
                            RamblerWritingStyleStore.removePromotedPhrase(act, entry.phrase);
                            Toast.makeText(act, "Removed \"" + entry.phrase + "\".", Toast.LENGTH_SHORT).show();
                            rebuild[0].run();
                            if (onRefresh != null) onRefresh.run();
                        });
                removeBtn.setMinimumHeight(minTouch);
                removeBtn.setMinimumWidth(minTouch);
                removeBtn.setContentDescription("Remove phrase " + entry.phrase);
                row.addView(removeBtn);

                listBox.addView(row, RamblerUiFactory.matchWrap(act, 0, 6));
            }
        };
        rebuild[0].run();

        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act)
                .setTitle("Learned phrases")
                .setView(scroll)
                .setNegativeButton("Close", null));
    }

    private static void showResetConfirmDialog(RamblerEnhancementsActivity act, Runnable onRefresh) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act)
                .setTitle("Reset writing profile?")
                .setMessage("Clears all locally learned writing register stats, punctuation tendencies, and promoted phrases. Your feature toggles stay unchanged.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    RamblerWritingStyleStore.resetAll(act);
                    Toast.makeText(act, "Writing profile reset.", Toast.LENGTH_SHORT).show();
                    if (onRefresh != null) onRefresh.run();
                })
                .setNegativeButton("Cancel", null));
    }

    private static void addToggle(
            Context ctx,
            LinearLayout container,
            String title,
            String summary,
            boolean checked,
            java.util.function.Consumer<Boolean> onToggle) {
        LinearLayout row = RamblerUiFactory.addToggleRow(ctx, container, title, null, summary, checked, onToggle);
        applyTouchAndA11y(ctx, row, title + ". " + summary);
    }

    private static void applyTouchAndA11y(Context ctx, View view, String contentDesc) {
        if (view == null) return;
        view.setMinimumHeight(RamblerUiFactory.dp(ctx, 48));
        if (contentDesc != null && !contentDesc.isEmpty()) {
            view.setContentDescription(contentDesc);
        }
    }

    private static void refreshToolbarReflective() {
        try {
            Class<?> rt = Class.forName(
                    "dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime");
            rt.getMethod("requestLiveRefresh").invoke(null);
        } catch (Throwable ignored) {}
    }
}
