/*
 * Zero-focus-loss in-IME Overlay Sheet for On-Device Bangla AI (Rewrite, Summarize & Smart Replies).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.annotation.TargetApi;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Theme-synced in-IME sheet for 100% local on-device Bangla Rewrite/Summarize and Smart Replies
 * without leaving the host app or losing cursor focus.
 */
public final class RamblerBanglaAiSheet {
    public static final String SHEET_OVERLAY_TAG = "rambler_bangla_ai_sheet_overlay";
    static final String TAG_REPLACE_BTN = "bangla_ai_replace_btn";
    static final String TAG_ORIGINAL_TEXT = "bangla_ai_original_text";
    static final String TAG_PREVIEW_TEXT = "bangla_ai_preview_text";
    static final String TAG_REPLY_CONTEXT_INPUT = "bangla_ai_reply_context_input";
    static final String TAG_REPLY_CHIPS_ROW = "bangla_ai_reply_chips_row";
    static final String TAG_SETTINGS_BTN = "bangla_ai_settings_btn";
    static final String TAG_DONE_BTN = "bangla_ai_done_btn";

    private static final String[] REWRITE_MODES = {
            RamblerBanglaRewriteEngine.MODE_PROOFREAD,
            RamblerBanglaRewriteEngine.MODE_FORMAL,
            RamblerBanglaRewriteEngine.MODE_CASUAL,
            RamblerBanglaRewriteEngine.MODE_SHORTER,
            RamblerBanglaRewriteEngine.MODE_SUMMARIZE
    };

    private static final int BEFORE_LOOKBACK_CHARS = 512;
    private static final int AFTER_LOOKBACK_CHARS = 128;

    static final class TargetTextSnapshot {
        final String originalRaw;
        final String cleanText;
        final boolean fromSelection;
        final int deleteBefore;
        final int deleteAfter;
        final boolean trailingSpace;
        final String leadingContextBefore;

        TargetTextSnapshot(
                String originalRaw,
                String cleanText,
                boolean fromSelection,
                int deleteBefore,
                int deleteAfter,
                boolean trailingSpace,
                String leadingContextBefore) {
            this.originalRaw = originalRaw == null ? "" : originalRaw;
            this.cleanText = cleanText == null ? "" : cleanText;
            this.fromSelection = fromSelection;
            this.deleteBefore = Math.max(0, deleteBefore);
            this.deleteAfter = Math.max(0, deleteAfter);
            this.trailingSpace = trailingSpace;
            this.leadingContextBefore = leadingContextBefore == null ? "" : leadingContextBefore;
        }

        static TargetTextSnapshot empty(String leadingContextBefore) {
            return new TargetTextSnapshot("", "", false, 0, 0, false, leadingContextBefore);
        }

        boolean hasTargetText() {
            return !cleanText.isEmpty();
        }
    }

    private static WeakReference<View> activeOverlayRef = new WeakReference<>(null);
    private static String activeMode = RamblerBanglaRewriteEngine.MODE_PROOFREAD;
    private static String activeReplyContext = "";

    private RamblerBanglaAiSheet() {}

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

    /** Reflective entry point called from Gboard's Second Toolbar and Toolbar Access Point. */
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
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
            dismiss();
            try {
                Toast.makeText(
                        service,
                        "On-Device Bangla AI disabled in password/incognito fields",
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
            return false;
        }
        try {
            Dialog winDialog = service.getWindow();
            Window window = winDialog == null ? null : winDialog.getWindow();
            View decor = window == null ? null : window.getDecorView();
            if (!(decor instanceof FrameLayout decorView)) return false;

            dismiss();
            RamblerVoiceTranslateSheet.dismiss();
            RamblerVoiceOrbRuntime.dismissHexInlineMenuIfOpen();

            TargetTextSnapshot target = resolveTargetText(service);
            String preferred = RamblerBanglaAiSettings.readPreferredRewriteMode(service);
            activeMode = isValidMode(preferred) ? preferred : RamblerBanglaRewriteEngine.MODE_PROOFREAD;
            activeReplyContext = resolveInitialReplyContext(service, liveInfo, target.leadingContextBefore);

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
            applySafeSheetMargins(service, decorView, cardLp, decorView.getRootWindowInsets());
            scrim.addView(card, cardLp);
            scrim.setOnApplyWindowInsetsListener((v, wi) -> {
                if (card.getLayoutParams() instanceof FrameLayout.LayoutParams lp) {
                    applySafeSheetMargins(service, decorView, lp, wi);
                    card.setLayoutParams(lp);
                }
                return wi;
            });

            renderCardContents(service, card, kbPal, liveInfo, target);
            decorView.addView(scrim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            activeOverlayRef = new WeakReference<>(scrim);
            return true;
        } catch (Throwable err) {
            return false;
        }
    }

    static TargetTextSnapshot resolveTargetText(InputMethodService service) {
        if (service == null) return TargetTextSnapshot.empty("");
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
            return TargetTextSnapshot.empty("");
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return TargetTextSnapshot.empty("");

        CharSequence sel = ic.getSelectedText(0);
        CharSequence beforeCs = ic.getTextBeforeCursor(BEFORE_LOOKBACK_CHARS, 0);
        CharSequence afterCs = ic.getTextAfterCursor(AFTER_LOOKBACK_CHARS, 0);
        String before = beforeCs == null ? "" : beforeCs.toString();
        String after = afterCs == null ? "" : afterCs.toString();

        if (sel != null && sel.length() > 0) {
            String raw = sel.toString();
            return new TargetTextSnapshot(
                    raw, raw.trim(), true, 0, 0, endsWithHorizontalSpace(raw), before);
        }
        return extractSentenceAroundCursor(before, after);
    }

    static TargetTextSnapshot extractSentenceAroundCursor(String before, String after) {
        String safeBefore = before == null ? "" : before;
        String safeAfter = after == null ? "" : after;

        int endInAfter = 0;
        while (endInAfter < safeAfter.length()) {
            char c = safeAfter.charAt(endInAfter);
            if (isLineBreak(c)) break;
            endInAfter++;
            if (isTerminalStopAt(safeAfter, endInAfter - 1)) break;
        }

        boolean hasAfterContent = false;
        for (int i = 0; i < endInAfter; i++) {
            if (!isHorizontalSpace(safeAfter.charAt(i))) {
                hasAfterContent = true;
                break;
            }
        }

        int startInBefore = safeBefore.length();
        int scanEnd = safeBefore.length();
        if (!hasAfterContent) {
            while (scanEnd > 0 && isHorizontalSpace(safeBefore.charAt(scanEnd - 1))) {
                scanEnd--;
            }
        }
        if (scanEnd > 0 && isLineBreak(safeBefore.charAt(scanEnd - 1))) {
            startInBefore = safeBefore.length();
        } else {
            int pos = scanEnd;
            if (!hasAfterContent && pos > 0 && isTerminalChar(safeBefore.charAt(pos - 1))) {
                while (pos > 0 && isTerminalChar(safeBefore.charAt(pos - 1))) {
                    pos--;
                }
            }
            while (pos > 0) {
                char ch = safeBefore.charAt(pos - 1);
                if (isLineBreak(ch) || isTerminalStopAt(safeBefore, pos - 1)) {
                    break;
                }
                pos--;
            }
            while (pos < safeBefore.length() && isHorizontalSpace(safeBefore.charAt(pos))) {
                pos++;
            }
            startInBefore = pos;
        }

        String beforeSlice = safeBefore.substring(startInBefore);
        String afterSlice = safeAfter.substring(0, endInAfter);
        String rawSlice = beforeSlice + afterSlice;
        String trimmed = rawSlice.trim();
        if (trimmed.isEmpty()) {
            return TargetTextSnapshot.empty(safeBefore);
        }
        return new TargetTextSnapshot(
                rawSlice,
                trimmed,
                false,
                beforeSlice.length(),
                afterSlice.length(),
                endsWithHorizontalSpace(rawSlice),
                safeBefore);
    }

    public static boolean replaceTargetText(
            InputMethodService service,
            int deleteBefore,
            String replacement,
            String original) {
        return replaceTargetText(service, deleteBefore, 0, replacement, original, null);
    }

    static boolean replaceTargetText(
            InputMethodService service,
            int deleteBefore,
            int deleteAfter,
            String replacement,
            String original,
            EditorInfo expectedInfo) {
        if (service == null || replacement == null || replacement.isEmpty()) return false;
        if (deleteBefore < 0 || deleteAfter < 0) return false;
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) return false;
        if (expectedInfo != null && !RamblerByokCleanupEngine.isSameEditorField(expectedInfo, liveInfo)) {
            return false;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;

        boolean committed = false;
        String undoOriginal = original == null ? "" : original;
        if (deleteBefore == 0 && deleteAfter == 0) {
            CharSequence sel = ic.getSelectedText(0);
            if (sel == null || sel.length() == 0) return false;
            String selStr = sel.toString();
            if (original != null && !original.isEmpty() && !original.equals(selStr)) return false;
            undoOriginal = selStr;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                committed = ic.commitText(replacement, 1);
            } finally {
                ic.endBatchEdit();
            }
        } else {
            CharSequence sel = ic.getSelectedText(0);
            if (sel != null && sel.length() > 0) return false;
            CharSequence liveBefore = deleteBefore > 0 ? ic.getTextBeforeCursor(deleteBefore, 0) : "";
            CharSequence liveAfter = deleteAfter > 0 ? ic.getTextAfterCursor(deleteAfter, 0) : "";
            if (liveBefore == null || liveBefore.length() != deleteBefore) return false;
            if (liveAfter == null || liveAfter.length() != deleteAfter) return false;
            String liveSlice = liveBefore.toString() + liveAfter.toString();
            if (original != null && !original.isEmpty() && !original.equals(liveSlice)) return false;
            if (undoOriginal.isEmpty()) undoOriginal = liveSlice;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                if (ic.deleteSurroundingText(deleteBefore, deleteAfter)) {
                    committed = ic.commitText(replacement, 1);
                }
            } finally {
                ic.endBatchEdit();
            }
        }

        if (committed) {
            RamblerAtMentionStripRuntime.onAiRewriteCommitted(service, undoOriginal, replacement);
        }
        return committed;
    }

    private static void renderCardContents(
            InputMethodService service,
            LinearLayout card,
            RamblerKeyboardThemeSampler.KeyboardPalette pal,
            EditorInfo startInfo,
            TargetTextSnapshot target) {
        card.removeAllViews();
        Context ctx = service;

        // Header: Title + Gear Settings + Done
        LinearLayout header = RamblerUiFactory.rowCenter(ctx);
        LinearLayout titleCol = RamblerUiFactory.col(ctx);
        titleCol.addView(RamblerUiFactory.text(ctx, "On-Device Bangla AI", 15.5f, pal.foreground, true));
        titleCol.addView(RamblerUiFactory.text(
                ctx, "100% local \u00B7 Offline rewrite & smart replies", 11.5f, pal.foregroundMuted, false));
        header.addView(titleCol, RamblerUiFactory.weight1());

        TextView settingsBtn = makePill(ctx, "\u2699", false, pal);
        settingsBtn.setTag(TAG_SETTINGS_BTN);
        settingsBtn.setContentDescription("Open On-Device Bangla AI settings");
        settingsBtn.setOnClickListener(v -> {
            dismiss();
            Intent intent = new Intent(ctx, RamblerEnhancementsActivity.class)
                    .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                            RamblerEnhancementsActivity.SECTION_BANGLA_AI)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            try { ctx.startActivity(intent); } catch (Throwable ignored) {}
        });
        header.addView(settingsBtn, RamblerUiFactory.wrap(ctx, 0, 6));

        TextView doneBtn = makePill(ctx, "Done", true, pal);
        doneBtn.setTag(TAG_DONE_BTN);
        doneBtn.setContentDescription("Close On-Device Bangla AI sheet");
        doneBtn.setOnClickListener(v -> dismiss());
        header.addView(doneBtn);
        card.addView(header, RamblerUiFactory.matchWrap(ctx, 0, 8));

        ScrollView bodyScroll = new ScrollView(ctx);
        LinearLayout body = RamblerUiFactory.col(ctx);
        bodyScroll.addView(body);
        card.addView(bodyScroll, RamblerUiFactory.matchWrap());

        // 1. Rewrite & Summarize section
        body.addView(sectionLabel(ctx, "Rewrite & Summarize", pal));
        HorizontalScrollView modeScroll = new HorizontalScrollView(ctx);
        modeScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout modeRow = RamblerUiFactory.rowCenter(ctx);

        TextView originalTv = RamblerUiFactory.text(ctx, "", 12f, pal.foregroundMuted, false);
        originalTv.setTag(TAG_ORIGINAL_TEXT);
        TextView previewTv = RamblerUiFactory.text(ctx, "", 13f, pal.foreground, false);
        previewTv.setTag(TAG_PREVIEW_TEXT);
        TextView replaceBtn = makePill(ctx, "Replace", true, pal);
        replaceBtn.setTag(TAG_REPLACE_BTN);
        replaceBtn.setContentDescription("Replace target text with rewritten Bangla text");

        LinearLayout previewCard = RamblerUiFactory.col(ctx, 10, 8, 10, 8);
        previewCard.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surfaceElevated, 12, 1, pal.border));
        previewCard.addView(originalTv, RamblerUiFactory.matchWrap(ctx, 0, 4));
        previewCard.addView(previewTv, RamblerUiFactory.matchWrap(ctx, 0, 8));
        previewCard.addView(replaceBtn, RamblerUiFactory.matchWrap());

        final RamblerBanglaRewriteEngine.RewriteResult[] latestResult = {null};

        renderRewriteState(ctx, target, originalTv, previewTv, replaceBtn, latestResult, modeRow, pal);
        modeScroll.addView(modeRow);
        body.addView(modeScroll, RamblerUiFactory.matchWrap(ctx, 0, 8));
        body.addView(previewCard, RamblerUiFactory.matchWrap(ctx, 0, 12));

        replaceBtn.setOnClickListener(v -> {
            RamblerBanglaRewriteEngine.RewriteResult res = latestResult[0];
            if (!target.hasTargetText() || res == null || res.rewritten == null || res.rewritten.isEmpty()) {
                return;
            }
            String replacement = res.rewritten;
            if (target.trailingSpace && !endsWithHorizontalSpace(replacement)) {
                replacement = replacement + " ";
            }
            if (replaceTargetText(
                    service,
                    target.deleteBefore,
                    target.deleteAfter,
                    replacement,
                    target.originalRaw,
                    startInfo)) {
                dismiss();
            }
        });

        // 2. Smart Reply section
        body.addView(sectionLabel(ctx, "Smart Replies (1-tap insert)", pal));
        EditText replyInput = new EditText(ctx);
        replyInput.setTag(TAG_REPLY_CONTEXT_INPUT);
        replyInput.setHint("Incoming message context (optional)...");
        replyInput.setSingleLine(true);
        replyInput.setTextColor(pal.foreground);
        replyInput.setHintTextColor(pal.foregroundMuted);
        replyInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        replyInput.setPadding(dp(ctx, 10), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
        replyInput.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surfaceElevated, 10, 1, pal.border));
        if (!activeReplyContext.isEmpty()) {
            replyInput.setText(activeReplyContext);
            replyInput.setSelection(activeReplyContext.length());
        }
        body.addView(replyInput, RamblerUiFactory.matchWrap(ctx, 0, 8));

        HorizontalScrollView repliesScroll = new HorizontalScrollView(ctx);
        repliesScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout repliesRow = RamblerUiFactory.rowCenter(ctx);
        repliesRow.setTag(TAG_REPLY_CHIPS_ROW);
        repliesScroll.addView(repliesRow);
        body.addView(repliesScroll, RamblerUiFactory.matchWrap(ctx, 0, 2));

        Runnable populateReplies = () -> renderSmartReplyChips(
                service, repliesRow, activeReplyContext, startInfo, pal);
        RamblerUiFactory.onTextChanged(replyInput, text -> {
            activeReplyContext = text == null ? "" : text;
            populateReplies.run();
        });
        populateReplies.run();
    }

    private static void renderRewriteState(
            Context ctx,
            TargetTextSnapshot target,
            TextView originalTv,
            TextView previewTv,
            TextView replaceBtn,
            RamblerBanglaRewriteEngine.RewriteResult[] latestResult,
            LinearLayout modeRow,
            RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        modeRow.removeAllViews();
        for (String modeId : REWRITE_MODES) {
            boolean selected = modeId.equals(activeMode);
            String chipLabel = modeChipLabel(modeId);
            TextView chip = makeChip(ctx, chipLabel, selected, pal);
            chip.setTag("bangla_ai_mode_" + modeId);
            chip.setContentDescription("Rewrite mode: " + chipLabel + (selected ? ", selected" : ""));
            chip.setOnClickListener(v -> {
                activeMode = modeId;
                RamblerBanglaAiSettings.writePreferredRewriteMode(ctx, modeId);
                renderRewriteState(ctx, target, originalTv, previewTv, replaceBtn, latestResult, modeRow, pal);
            });
            modeRow.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
        }

        if (!target.hasTargetText()) {
            latestResult[0] = null;
            originalTv.setText("Original: (empty)");
            previewTv.setText("Select text or place the cursor in a sentence to rewrite or summarize.");
            replaceBtn.setEnabled(false);
            replaceBtn.setAlpha(0.42f);
            return;
        }

        RamblerBanglaRewriteEngine.RewriteResult result =
                RamblerBanglaRewriteEngine.rewrite(ctx, target.cleanText, activeMode);
        latestResult[0] = result;
        originalTv.setText("Original: " + target.cleanText);
        if (result == null || result.rewritten == null || result.rewritten.isEmpty()) {
            previewTv.setText("Preview unavailable.");
            replaceBtn.setEnabled(false);
            replaceBtn.setAlpha(0.42f);
        } else {
            String suffix = result.changed ? (" (" + result.elapsedMs + " ms)") : " (no changes needed)";
            previewTv.setText(result.rewritten + suffix);
            boolean canReplace = !result.rewritten.equals(target.cleanText) || result.changed;
            replaceBtn.setEnabled(canReplace);
            replaceBtn.setAlpha(canReplace ? 1.0f : 0.45f);
        }
    }

    private static void renderSmartReplyChips(
            InputMethodService service,
            LinearLayout repliesRow,
            String contextText,
            EditorInfo startInfo,
            RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        repliesRow.removeAllViews();
        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> suggestions =
                RamblerBanglaSmartReplyEngine.generateReplies(service, contextText);
        if (suggestions == null || suggestions.isEmpty()) {
            repliesRow.addView(RamblerUiFactory.text(
                    service, "No reply suggestions for this context.", 11.5f, pal.foregroundMuted, false));
            return;
        }
        int count = 0;
        for (RamblerBanglaSmartReplyEngine.ReplySuggestion reply : suggestions) {
            if (reply == null || reply.replyText == null || reply.replyText.isEmpty()) continue;
            if (count++ >= 3) break;
            String labelPrefix = (reply.label == null || reply.label.isEmpty()) ? "" : (reply.label + ": ");
            TextView chip = makeChip(service, labelPrefix + reply.replyText, false, pal);
            chip.setTag("bangla_ai_reply_" + (reply.tone == null ? count : reply.tone));
            chip.setContentDescription("Insert " + labelPrefix + reply.replyText);
            chip.setOnClickListener(v -> {
                EditorInfo liveInfo = service.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)
                        || !RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo)) {
                    dismiss();
                    return;
                }
                InputConnection ic = service.getCurrentInputConnection();
                if (ic != null) {
                    ic.beginBatchEdit();
                    boolean ok;
                    try {
                        ic.finishComposingText();
                        ok = ic.commitText(reply.replyText, 1);
                    } finally {
                        ic.endBatchEdit();
                    }
                    if (ok && reply.tone != null && !reply.tone.isEmpty()) {
                        RamblerWritingStyleStore.recordAcceptedTone(service, reply.tone);
                    }
                }
                dismiss();
            });
            repliesRow.addView(chip, RamblerUiFactory.wrap(service, 0, 6));
        }
    }

    private static String resolveInitialReplyContext(
            Context ctx, EditorInfo liveInfo, String beforeText) {
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) return "";
        String quoted = RamblerBanglaSmartReplyEngine.extractSafeQuotedContext(beforeText);
        if (quoted != null && !quoted.trim().isEmpty()) {
            return quoted.trim();
        }
        if (RamblerBanglaAiSettings.readClipboardReplyContextEnabled(ctx)) {
            return readSafeClipboardSnippet(ctx);
        }
        return "";
    }

    static String readSafeClipboardSnippet(Context ctx) {
        if (ctx == null) return "";
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return "";
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() <= 0) return "";
            ClipData.Item item = clip.getItemAt(0);
            if (item == null) return "";
            CharSequence text = item.getText();
            if (TextUtils.isEmpty(text)) {
                text = item.coerceToText(ctx);
            }
            if (TextUtils.isEmpty(text)) return "";
            if (!RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(text)) return "";
            return text.toString().trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String modeChipLabel(String modeId) {
        if (RamblerBanglaRewriteEngine.MODE_PROOFREAD.equals(modeId)) return "Proofread";
        if (RamblerBanglaRewriteEngine.MODE_FORMAL.equals(modeId)) return "Formal (\u0986\u09AA\u09A8\u09BF)";
        if (RamblerBanglaRewriteEngine.MODE_CASUAL.equals(modeId)) return "Casual (\u09A4\u09C1\u09AE\u09BF)";
        if (RamblerBanglaRewriteEngine.MODE_SHORTER.equals(modeId)) return "Shorter";
        if (RamblerBanglaRewriteEngine.MODE_SUMMARIZE.equals(modeId)) return "Summarize";
        return RamblerBanglaRewriteEngine.displayModeLabel(modeId);
    }

    private static boolean isValidMode(String mode) {
        for (String m : REWRITE_MODES) {
            if (m.equals(mode)) return true;
        }
        return false;
    }

    private static boolean isHorizontalSpace(char c) {
        return c == ' ' || c == '\t' || c == '\u00A0';
    }

    private static boolean endsWithHorizontalSpace(String s) {
        return s != null && !s.isEmpty() && isHorizontalSpace(s.charAt(s.length() - 1));
    }

    private static boolean isLineBreak(char c) {
        return c == '\n' || c == '\r';
    }

    private static boolean isTerminalChar(char c) {
        return c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == '.';
    }

    private static boolean isTerminalStopAt(String text, int index) {
        char c = text.charAt(index);
        if (c == '\u0964' || c == '\u0965' || c == '?' || c == '!') return true;
        if (c == '.') {
            return index == text.length() - 1
                    || Character.isWhitespace(text.charAt(index + 1));
        }
        return false;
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
