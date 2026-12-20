/*
 * Zero-focus-loss in-IME Overlay Sheet for On-Device Bangla AI (Rewrite, Summarize & Smart Replies).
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
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Theme-synced in-IME sheet for local on-device Bangla Rewrite/Summarize and Smart Replies. */
public final class RamblerBanglaAiSheet {
    public static final String SHEET_OVERLAY_TAG = "rambler_bangla_ai_sheet_overlay";
    static final String TAG_REPLACE_BTN = "bangla_ai_replace_btn", TAG_ORIGINAL_TEXT = "bangla_ai_original_text",
            TAG_PREVIEW_TEXT = "bangla_ai_preview_text", TAG_REPLY_CONTEXT_INPUT = "bangla_ai_reply_context_input",
            TAG_REPLY_PASTE_BTN = "bangla_ai_reply_paste_btn", TAG_REPLY_CLEAR_BTN = "bangla_ai_reply_clear_btn",
            TAG_REPLY_CHIPS_ROW = "bangla_ai_reply_chips_row", TAG_SETTINGS_BTN = "bangla_ai_settings_btn", TAG_DONE_BTN = "bangla_ai_done_btn",
            TAG_CONTEXT_SOURCE_BADGE = "bangla_ai_context_source_badge", TAG_LLM_STATUS_TEXT = "bangla_ai_llm_status_text";

    private static final String[] REWRITE_MODES = {
            RamblerBanglaRewriteEngine.MODE_PROOFREAD, RamblerBanglaRewriteEngine.MODE_FORMAL,
            RamblerBanglaRewriteEngine.MODE_CASUAL, RamblerBanglaRewriteEngine.MODE_SHORTER,
            RamblerBanglaRewriteEngine.MODE_SUMMARIZE, RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY
    };
    private static final int BEFORE_LOOKBACK_CHARS = 512, AFTER_LOOKBACK_CHARS = 128;

    private static final class SheetAsyncState {
        final int sheetGen; final View overlay; final TextView llmStatusTv;
        boolean rewriteLlmPending, replyLlmPending;
        Runnable deferredReplyLlm;
        SheetAsyncState(int sheetGen, View overlay, TextView llmStatusTv) {
            this.sheetGen = sheetGen; this.overlay = overlay; this.llmStatusTv = llmStatusTv;
        }
        boolean isCurrent() { return sheetGen == SHEET_GEN.get() && isShowing() && activeOverlayRef.get() == overlay; }
        void updateLlmStatus() {
            if (llmStatusTv == null) return;
            if (rewriteLlmPending || replyLlmPending) {
                llmStatusTv.setText("Refining with On-Device LLM\u2026");
                llmStatusTv.setVisibility(View.VISIBLE);
            } else {
                llmStatusTv.setVisibility(View.GONE);
            }
        }
        void runDeferredReplyLlmIfIdle() {
            if (rewriteLlmPending || deferredReplyLlm == null || !isCurrent()) return;
            Runnable next = deferredReplyLlm;
            deferredReplyLlm = null;
            next.run();
        }
    }

    static final class TargetTextSnapshot {
        final String originalRaw, cleanText, leadingContextBefore; final boolean fromSelection, trailingSpace; final int deleteBefore, deleteAfter;
        TargetTextSnapshot(String originalRaw, String cleanText, boolean fromSelection, int deleteBefore, int deleteAfter, boolean trailingSpace, String leadingBefore) {
            this.originalRaw = originalRaw == null ? "" : originalRaw; this.cleanText = cleanText == null ? "" : cleanText;
            this.fromSelection = fromSelection; this.deleteBefore = Math.max(0, deleteBefore); this.deleteAfter = Math.max(0, deleteAfter);
            this.trailingSpace = trailingSpace; this.leadingContextBefore = leadingBefore == null ? "" : leadingBefore;
        }
        static TargetTextSnapshot empty(String leadingBefore) { return new TargetTextSnapshot("", "", false, 0, 0, false, leadingBefore); }
        boolean hasTargetText() { return !cleanText.isEmpty(); }
    }

    private static final AtomicInteger SHEET_GEN = new AtomicInteger(0),
            REWRITE_GEN = new AtomicInteger(0), REPLY_GEN = new AtomicInteger(0);
    private static WeakReference<View> activeOverlayRef = new WeakReference<>(null);
    private static volatile WeakReference<SheetAsyncState> activeAsyncStateRef = new WeakReference<>(null);
    private static String activeMode = RamblerBanglaRewriteEngine.MODE_PROOFREAD, activeReplyContext = "", activeReplyContextSource = "";

    private RamblerBanglaAiSheet() {}

    public static boolean isShowing() {
        View v = activeOverlayRef.get();
        return v != null && v.getParent() != null && (isRobolectric() || Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT || v.isAttachedToWindow());
    }
    public static void dismiss() {
        SHEET_GEN.incrementAndGet();
        SheetAsyncState prev = activeAsyncStateRef.get();
        activeAsyncStateRef = new WeakReference<>(null);
        abortPendingLlm(prev);
        View v = activeOverlayRef.get(); activeOverlayRef = new WeakReference<>(null);
        if (v != null && v.getParent() instanceof ViewGroup vg) { vg.removeView(v); vg.requestLayout(); }
    }
    private static void abortPendingLlm(SheetAsyncState state) {
        if (state != null) {
            boolean pending = state.rewriteLlmPending || state.replyLlmPending;
            state.deferredReplyLlm = null;
            if (pending) {
                try { RamblerOfflineVoiceBackendClient.getInstance().abortActiveJob(); } catch (Throwable ignored) {}
            }
        }
    }
    private static void abortPendingLlmRewrite(SheetAsyncState state) {
        if (state != null && state.rewriteLlmPending) {
            state.rewriteLlmPending = false;
            try { RamblerOfflineVoiceBackendClient.getInstance().abortActiveJob(); } catch (Throwable ignored) {}
        }
    }
    private static void abortPendingLlmReply(SheetAsyncState state) {
        if (state != null) {
            state.deferredReplyLlm = null;
            if (state.replyLlmPending) {
                state.replyLlmPending = false;
                try { RamblerOfflineVoiceBackendClient.getInstance().abortActiveJob(); } catch (Throwable ignored) {}
            }
        }
    }
    public static boolean toggleFromSecondToolbar(InputMethodService service) {
        if (service == null) return false;
        View active = activeOverlayRef.get();
        if (active != null && active.getParent() != null) {
            FrameLayout cur = resolveDecorView(service);
            if (cur == null || active.getParent() == cur) { dismiss(); return true; }
            dismiss();
        }
        return show(service);
    }

    public static boolean show(InputMethodService service) {
        if (service == null) return false;
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
            dismiss(); try { Toast.makeText(service, "On-Device Bangla AI disabled in password/incognito fields", Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} return false;
        }
        try {
            FrameLayout decor = resolveDecorView(service); if (decor == null) return false;
            dismiss(); RamblerVoiceTranslateSheet.dismiss(); RamblerVoiceOrbRuntime.dismissHexInlineMenuIfOpen();
            TargetTextSnapshot target = resolveTargetText(service);
            String preferred = RamblerBanglaAiSettings.readPreferredRewriteMode(service);
            activeMode = isValidMode(preferred) ? preferred : RamblerBanglaRewriteEngine.MODE_PROOFREAD;
            RamblerBanglaSmartReplyEngine.ContextSource ctxSource =
                    RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(service, liveInfo, target.leadingContextBefore);
            activeReplyContext = ctxSource.hasContext() ? ctxSource.text : "";
            activeReplyContextSource = ctxSource.hasContext() ? ctxSource.source : "";

            Dialog d = service.getWindow();
            RamblerKeyboardThemeSampler.KeyboardPalette kbPal = RamblerKeyboardThemeSampler.sampleFromInputView(
                    service, findThemeSampleRoot(d == null ? null : d.getWindow(), decor), null, false);
            if (kbPal == null) kbPal = RamblerKeyboardThemeSampler.fallbackPalette(service, null);

            FrameLayout scrim = new FrameLayout(service);
            scrim.setTag(SHEET_OVERLAY_TAG); scrim.setBackgroundColor(0x73000000); scrim.setClickable(true); scrim.setOnClickListener(v -> dismiss());
            LinearLayout card = RamblerUiFactory.col(service, 14, 12, 14, 12); card.setClickable(true);
            card.setBackground(RamblerUiFactory.roundedBg(service, kbPal.surface, 18, 1, kbPal.border));
            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            applySafeSheetMargins(service, decor, cardLp, decor.getRootWindowInsets());
            scrim.addView(card, cardLp);
            scrim.setOnApplyWindowInsetsListener((v, wi) -> {
                if (card.getLayoutParams() instanceof FrameLayout.LayoutParams lp) { applySafeSheetMargins(service, decor, lp, wi); card.setLayoutParams(lp); }
                return wi;
            });
            int mySheetGen = SHEET_GEN.get();
            activeOverlayRef = new WeakReference<>(scrim);
            decor.addView(scrim, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            renderCardContents(service, scrim, mySheetGen, card, kbPal, liveInfo, target);
            decor.requestLayout();
            return true;
        } catch (Throwable err) { return false; }
    }

    static TargetTextSnapshot resolveTargetText(InputMethodService service) {
        if (service == null || RamblerTextPipeline.isSensitiveOrIncognitoField(service.getCurrentInputEditorInfo())) return TargetTextSnapshot.empty("");
        InputConnection ic = service.getCurrentInputConnection(); if (ic == null) return TargetTextSnapshot.empty("");
        CharSequence sel = ic.getSelectedText(0), bCs = ic.getTextBeforeCursor(BEFORE_LOOKBACK_CHARS, 0), aCs = ic.getTextAfterCursor(AFTER_LOOKBACK_CHARS, 0);
        String before = bCs == null ? "" : bCs.toString(), after = aCs == null ? "" : aCs.toString();
        if (sel != null && sel.length() > 0) { String r = sel.toString(); return new TargetTextSnapshot(r, r.trim(), true, 0, 0, endsWithHSp(r), before); }
        return extractSentenceAroundCursor(before, after);
    }

    static TargetTextSnapshot extractSentenceAroundCursor(String before, String after) {
        String sBefore = before == null ? "" : before, sAfter = after == null ? "" : after;
        int endAfter = 0; boolean hitAfter = false;
        while (endAfter < sAfter.length()) {
            char c = sAfter.charAt(endAfter); if (c == '\n' || c == '\r') { hitAfter = true; break; }
            endAfter++; if (isTerminalStopAt(sAfter, endAfter - 1)) { hitAfter = true; break; }
        }
        boolean snapped = false;
        if (!hitAfter && sAfter.length() >= AFTER_LOOKBACK_CHARS && endAfter > 0 && isSnapChar(sAfter.charAt(endAfter - 1))) {
            snapped = true;
            while (endAfter > 0 && isSnapChar(sAfter.charAt(endAfter - 1))) endAfter--;
            while (endAfter > 0 && isHSp(sAfter.charAt(endAfter - 1))) endAfter--;
        }
        if (endAfter > 0 && endAfter < sAfter.length()) {
            while (endAfter > 0 && (RamblerBanglaContextSuggester.isClusterContinuationChar(sAfter.charAt(endAfter)) || sAfter.charAt(endAfter - 1) == '\u09CD')) endAfter--;
        }
        boolean hasAfter = false; for (int i = 0; i < endAfter; i++) if (!isHSp(sAfter.charAt(i))) { hasAfter = true; break; }
        int startBefore = sBefore.length(), scanEnd = sBefore.length();
        if (!hasAfter) while (scanEnd > 0 && isHSp(sBefore.charAt(scanEnd - 1))) scanEnd--;
        if (scanEnd == 0 || (sBefore.charAt(scanEnd - 1) != '\n' && sBefore.charAt(scanEnd - 1) != '\r')) {
            int pos = scanEnd;
            if (!hasAfter) while (pos > 0 && "\u0964\u0965?!.".indexOf(sBefore.charAt(pos - 1)) >= 0) pos--;
            boolean hitBefore = false;
            while (pos > 0) { char ch = sBefore.charAt(pos - 1); if (ch == '\n' || ch == '\r' || isTerminalStopAt(sBefore, pos - 1)) { hitBefore = true; break; } pos--; }
            if (!hitBefore && pos == 0 && sBefore.length() >= BEFORE_LOOKBACK_CHARS && pos < sBefore.length() && isSnapChar(sBefore.charAt(pos))) {
                while (pos < sBefore.length() && isSnapChar(sBefore.charAt(pos))) pos++;
                while (pos < sBefore.length() && (sBefore.charAt(pos) == ',' || sBefore.charAt(pos) == ';')) pos++;
            }
            while (pos < sBefore.length() && isHSp(sBefore.charAt(pos))) pos++;
            while (pos < sBefore.length() && (RamblerBanglaContextSuggester.isClusterContinuationChar(sBefore.charAt(pos)) || (pos > 0 && sBefore.charAt(pos - 1) == '\u09CD'))) pos++;
            while (pos < sBefore.length() && isHSp(sBefore.charAt(pos))) pos++;
            startBefore = pos;
        }
        int effEnd = sBefore.length();
        if (snapped && endAfter == 0 && !sAfter.isEmpty() && isSnapChar(sAfter.charAt(0))) {
            while (effEnd > startBefore && isSnapChar(sBefore.charAt(effEnd - 1))) effEnd--;
        }
        String bSlice = sBefore.substring(startBefore, effEnd), aSlice = sAfter.substring(0, endAfter), raw = bSlice + aSlice, trimmed = raw.trim();
        return trimmed.isEmpty() ? TargetTextSnapshot.empty(sBefore) : new TargetTextSnapshot(raw, trimmed, false, bSlice.length(), aSlice.length(), endsWithHSp(raw), sBefore);
    }

    public static boolean replaceTargetText(InputMethodService service, int delBefore, String repl, String orig) {
        return replaceTargetText(service, delBefore, 0, repl, orig, null);
    }

    static boolean replaceTargetText(InputMethodService service, int delBefore, int delAfter, String repl, String orig, EditorInfo expectedInfo) {
        if (service == null || repl == null || repl.isEmpty() || delBefore < 0 || delAfter < 0) return false;
        EditorInfo liveInfo = service.getCurrentInputEditorInfo();
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo) || (expectedInfo != null && !RamblerByokCleanupEngine.isSameEditorField(expectedInfo, liveInfo))) return false;
        InputConnection ic = service.getCurrentInputConnection(); if (ic == null) return false;
        boolean ok = false; String undoOrig = orig == null ? "" : orig; CharSequence sel = ic.getSelectedText(0);
        if (delBefore == 0 && delAfter == 0) {
            if (sel == null || sel.length() == 0) return false;
            String selStr = sel.toString(); if (orig != null && !orig.isEmpty() && !orig.equals(selStr)) return false;
            undoOrig = selStr; ok = commitBatch(ic, 0, 0, repl);
        } else {
            if (sel != null && sel.length() > 0) return false;
            CharSequence lb = delBefore > 0 ? ic.getTextBeforeCursor(delBefore, 0) : "", la = delAfter > 0 ? ic.getTextAfterCursor(delAfter, 0) : "";
            if (lb == null || lb.length() != delBefore || la == null || la.length() != delAfter) return false;
            String slice = lb.toString() + la.toString(); if (orig != null && !orig.isEmpty() && !orig.equals(slice)) return false;
            if (undoOrig.isEmpty()) undoOrig = slice;
            ok = commitBatch(ic, delBefore, delAfter, repl);
        }
        if (ok) RamblerAtMentionStripRuntime.onAiRewriteCommitted(service, undoOrig, repl);
        return ok;
    }

    private static boolean commitBatch(InputConnection ic, int db, int da, String text) {
        ic.beginBatchEdit();
        try { ic.finishComposingText(); return (db > 0 || da > 0) ? (ic.deleteSurroundingText(db, da) && ic.commitText(text, 1)) : ic.commitText(text, 1); }
        finally { ic.endBatchEdit(); }
    }

    private static void renderCardContents(InputMethodService service, View overlay, int sheetGen, LinearLayout card,
            RamblerKeyboardThemeSampler.KeyboardPalette pal, EditorInfo startInfo, TargetTextSnapshot target) {
        card.removeAllViews(); Context ctx = service;
        LinearLayout header = RamblerUiFactory.rowCenter(ctx), titleCol = RamblerUiFactory.col(ctx);
        titleCol.addView(RamblerUiFactory.text(ctx, "On-Device Bangla AI", 15.5f, ensureMinContrast(pal.foreground, pal.surface), true));
        titleCol.addView(RamblerUiFactory.text(ctx, "100% local \u00B7 Offline rewrite & smart replies", 11.5f, pal.foregroundMuted, false));
        TextView llmStatusTv = RamblerUiFactory.text(ctx, "", 11f, ensureMinContrast(pal.accent, pal.surface), true);
        llmStatusTv.setTag(TAG_LLM_STATUS_TEXT); llmStatusTv.setVisibility(View.GONE);
        titleCol.addView(llmStatusTv, RamblerUiFactory.matchWrap(ctx, 2, 0));
        SheetAsyncState asyncState = new SheetAsyncState(sheetGen, overlay, llmStatusTv);
        activeAsyncStateRef = new WeakReference<>(asyncState);
        RamblerBanglaAiSettings.Snapshot aiSnap = RamblerBanglaAiSettings.snapshot(ctx);
        boolean showRewrite = aiSnap.rewriteEnabled || !aiSnap.smartRepliesEnabled;
        boolean showReplies = aiSnap.smartRepliesEnabled || !aiSnap.rewriteEnabled;
        header.addView(titleCol, RamblerUiFactory.weight1());
        TextView settingsBtn = taggedBtn(ctx, "\u2699", false, true, pal, TAG_SETTINGS_BTN, "Open On-Device Bangla AI settings");
        settingsBtn.setOnClickListener(v -> {
            dismiss();
            try { ctx.startActivity(new Intent(ctx, RamblerEnhancementsActivity.class).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BANGLA_AI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)); } catch (Throwable ignored) {}
        });
        header.addView(settingsBtn, RamblerUiFactory.wrap(ctx, 0, 6));
        TextView doneBtn = taggedBtn(ctx, "Done", true, true, pal, TAG_DONE_BTN, "Close On-Device Bangla AI sheet");
        doneBtn.setOnClickListener(v -> dismiss());
        header.addView(doneBtn); card.addView(header, RamblerUiFactory.matchWrap(ctx, 0, 8));

        LinearLayout body = RamblerUiFactory.col(ctx); card.addView(RamblerUiFactory.wrapScroll(ctx, body), RamblerUiFactory.matchWrap());
        TextView rewriteSectionLabel = sectionLabel(ctx, "Rewrite & Summarize", pal);
        body.addView(rewriteSectionLabel);
        HorizontalScrollView modeScroll = new HorizontalScrollView(ctx); modeScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout modeRow = RamblerUiFactory.rowCenter(ctx), previewCard = RamblerUiFactory.col(ctx, 10, 8, 10, 8);
        TextView originalTv = RamblerUiFactory.text(ctx, "", 12f, pal.foregroundMuted, false),
                previewTv = RamblerUiFactory.text(ctx, "", 13f, ensureMinContrast(pal.foreground, pal.surfaceElevated), false),
                replaceBtn = taggedBtn(ctx, "Replace", true, true, pal, TAG_REPLACE_BTN, "Replace target text with rewritten Bangla text");
        originalTv.setTag(TAG_ORIGINAL_TEXT); previewTv.setTag(TAG_PREVIEW_TEXT);
        previewCard.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surfaceElevated, 12, 1, pal.border));
        previewCard.addView(originalTv, RamblerUiFactory.matchWrap(ctx, 0, 4)); previewCard.addView(previewTv, RamblerUiFactory.matchWrap(ctx, 0, 8)); previewCard.addView(replaceBtn, RamblerUiFactory.matchWrap());

        RamblerBanglaRewriteEngine.RewriteResult[] latest = {null};
        modeScroll.addView(modeRow); body.addView(modeScroll, RamblerUiFactory.matchWrap(ctx, 0, 8)); body.addView(previewCard, RamblerUiFactory.matchWrap(ctx, 0, 12));
        if (showRewrite) {
            renderRewriteState(ctx, asyncState, target, originalTv, previewTv, replaceBtn, latest, modeRow, pal);
        } else {
            rewriteSectionLabel.setVisibility(View.GONE);
            modeScroll.setVisibility(View.GONE);
            previewCard.setVisibility(View.GONE);
        }
        replaceBtn.setOnClickListener(v -> {
            RamblerBanglaRewriteEngine.RewriteResult r = latest[0];
            if (r == null || r.rewritten == null || r.rewritten.isEmpty()) return;
            if (!target.hasTargetText()) {
                if (!RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY.equals(r.mode)) return;
                EditorInfo live = service.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(live) || !RamblerByokCleanupEngine.isSameEditorField(startInfo, live)) { dismiss(); return; }
                InputConnection ic = service.getCurrentInputConnection();
                if (ic != null && commitBatch(ic, 0, 0, r.rewritten)) dismiss();
                return;
            }
            String repl = (target.trailingSpace && !endsWithHSp(r.rewritten)) ? (r.rewritten + " ") : r.rewritten;
            if (replaceTargetText(service, target.deleteBefore, target.deleteAfter, repl, target.originalRaw, startInfo)) dismiss();
        });

        LinearLayout replyHeaderRow = RamblerUiFactory.rowCenter(ctx);
        replyHeaderRow.addView(sectionLabel(ctx, "Smart Replies (1-tap insert)", pal), RamblerUiFactory.weight1(ctx, 0, 6));
        TextView sourceBadge = RamblerUiFactory.text(ctx, "", 10.5f, ensureMinContrast(pal.badgeFg, pal.badgeBg), true);
        sourceBadge.setTag(TAG_CONTEXT_SOURCE_BADGE);
        sourceBadge.setPadding(RamblerUiFactory.dp(ctx, 7), RamblerUiFactory.dp(ctx, 2), RamblerUiFactory.dp(ctx, 7), RamblerUiFactory.dp(ctx, 2));
        sourceBadge.setBackground(RamblerUiFactory.roundedBg(ctx, pal.badgeBg, 999, 1, pal.border));
        updateSourceBadge(sourceBadge, activeReplyContextSource);
        replyHeaderRow.addView(sourceBadge, RamblerUiFactory.wrap());
        body.addView(replyHeaderRow, RamblerUiFactory.matchWrap(ctx, 0, 2));

        LinearLayout replyRow = RamblerUiFactory.rowCenter(ctx);
        EditText replyInput = new EditText(ctx);
        replyInput.setTag(TAG_REPLY_CONTEXT_INPUT); replyInput.setHint("Incoming message context (optional)..."); replyInput.setSingleLine(true);
        replyInput.setTextColor(ensureMinContrast(pal.foreground, pal.surfaceElevated)); replyInput.setHintTextColor(pal.foregroundMuted);
        replyInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        replyInput.setPadding(RamblerUiFactory.dp(ctx, 10), RamblerUiFactory.dp(ctx, 7), RamblerUiFactory.dp(ctx, 10), RamblerUiFactory.dp(ctx, 7));
        replyInput.setBackground(RamblerUiFactory.roundedBg(ctx, pal.surfaceElevated, 10, 1, pal.border));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) replyInput.setShowSoftInputOnFocus(false);
        replyInput.setFocusable(false); replyInput.setFocusableInTouchMode(false); replyInput.setCursorVisible(false);
        if (!activeReplyContext.isEmpty()) { replyInput.setText(activeReplyContext); replyInput.setSelection(activeReplyContext.length()); }
        replyRow.addView(replyInput, RamblerUiFactory.weight1(ctx, 0, 6));

        TextView pasteBtn = taggedBtn(ctx, "Paste", false, false, pal, TAG_REPLY_PASTE_BTN, "Paste message context from clipboard"),
                clearBtn = taggedBtn(ctx, "Clear", false, false, pal, TAG_REPLY_CLEAR_BTN, "Clear reply context");
        boolean hasCtx = !activeReplyContext.isEmpty(); clearBtn.setEnabled(hasCtx); clearBtn.setAlpha(hasCtx ? 1f : 0.45f);
        replyRow.addView(pasteBtn, RamblerUiFactory.wrap(ctx, 0, 4)); replyRow.addView(clearBtn);
        body.addView(replyRow, RamblerUiFactory.matchWrap(ctx, 0, 8));

        HorizontalScrollView repliesScroll = new HorizontalScrollView(ctx); repliesScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout repliesRow = RamblerUiFactory.rowCenter(ctx); repliesRow.setTag(TAG_REPLY_CHIPS_ROW); repliesScroll.addView(repliesRow);
        body.addView(repliesScroll, RamblerUiFactory.matchWrap(ctx, 0, 2));

        Runnable populateReplies = () -> { if (showReplies) renderSmartReplyChips(service, asyncState, repliesRow, activeReplyContext, startInfo, pal); };
        RamblerUiFactory.onTextChanged(replyInput, t -> {
            activeReplyContext = t == null ? "" : t; boolean ne = !activeReplyContext.isEmpty();
            if (!ne) activeReplyContextSource = "";
            updateSourceBadge(sourceBadge, activeReplyContextSource);
            clearBtn.setEnabled(ne); clearBtn.setAlpha(ne ? 1f : 0.45f);
            populateReplies.run();
            if (showRewrite && RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY.equals(activeMode)) {
                renderRewriteState(ctx, asyncState, target, originalTv, previewTv, replaceBtn, latest, modeRow, pal);
            }
        });
        pasteBtn.setOnClickListener(v -> {
            if (RamblerTextPipeline.isManualIncognitoActive() || RamblerTextPipeline.isSensitiveOrIncognitoField(service.getCurrentInputEditorInfo())) { dismiss(); return; }
            String s = readSafeClipboardSnippet(service);
            if (!s.isEmpty()) { activeReplyContextSource = "clipboard"; replyInput.setText(s); replyInput.setSelection(s.length()); }
        });
        clearBtn.setOnClickListener(v -> { activeReplyContextSource = ""; replyInput.setText(""); });
        if (showReplies) {
            populateReplies.run();
        } else {
            replyHeaderRow.setVisibility(View.GONE);
            replyRow.setVisibility(View.GONE);
            repliesScroll.setVisibility(View.GONE);
        }
    }

    static String resolveEffectiveRewriteInput(String mode, TargetTextSnapshot target, String replyContext) {
        String safeCtx = replyContext == null ? "" : replyContext;
        String safeTarget = (target == null || target.cleanText == null) ? "" : target.cleanText;
        if (RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY.equals(mode) && !safeCtx.trim().isEmpty()) {
            return safeCtx;
        }
        return safeTarget;
    }

    private static void renderRewriteState(Context ctx, SheetAsyncState asyncState, TargetTextSnapshot target, TextView origTv, TextView prevTv,
            TextView replBtn, RamblerBanglaRewriteEngine.RewriteResult[] latest, LinearLayout modeRow, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        modeRow.removeAllViews();
        int myRewriteGen = REWRITE_GEN.incrementAndGet();
        abortPendingLlmRewrite(asyncState);
        asyncState.updateLlmStatus();
        for (String id : REWRITE_MODES) {
            boolean sel = id.equals(activeMode);
            String label = RamblerBanglaRewriteEngine.MODE_FORMAL.equals(id) ? "Formal (\u0986\u09AA\u09A8\u09BF)"
                    : (RamblerBanglaRewriteEngine.MODE_CASUAL.equals(id) ? "Casual (\u09A4\u09C1\u09AE\u09BF)" : RamblerBanglaRewriteEngine.displayModeLabel(id));
            TextView chip = taggedBtn(ctx, label, sel, false, pal, "bangla_ai_mode_" + id, "Rewrite mode: " + label + (sel ? ", selected" : ""));
            chip.setOnClickListener(v -> { activeMode = id; RamblerBanglaAiSettings.writePreferredRewriteMode(ctx, id); renderRewriteState(ctx, asyncState, target, origTv, prevTv, replBtn, latest, modeRow, pal); });
            modeRow.addView(chip, RamblerUiFactory.wrap(ctx, 0, 6));
        }
        boolean isDraft = RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY.equals(activeMode);
        boolean usingReplyCtx = isDraft && activeReplyContext != null && !activeReplyContext.trim().isEmpty();
        String effectiveInput = resolveEffectiveRewriteInput(activeMode, target, activeReplyContext);
        replBtn.setText(isDraft && !target.hasTargetText() ? "Insert" : "Replace");
        if (effectiveInput == null || effectiveInput.trim().isEmpty()) {
            latest[0] = null; origTv.setText("Original: (empty)");
            prevTv.setText(isDraft
                    ? "Add incoming message context below or select a message to draft a reply."
                    : "Select text or place the cursor in a sentence to rewrite or summarize.");
            replBtn.setEnabled(false); replBtn.setAlpha(0.42f);
            asyncState.runDeferredReplyLlmIfIdle();
            return;
        }
        RamblerBanglaRewriteEngine.RewriteResult res = RamblerBanglaRewriteEngine.rewrite(ctx, effectiveInput, activeMode);
        latest[0] = res; origTv.setText((usingReplyCtx ? "Context: " : "Original: ") + effectiveInput);
        if (res == null || res.rewritten == null || res.rewritten.isEmpty()) { prevTv.setText("Preview unavailable."); replBtn.setEnabled(false); replBtn.setAlpha(0.42f); }
        else {
            prevTv.setText(res.rewritten + (res.changed ? (" (" + res.elapsedMs + " ms)") : " (no changes needed)"));
            boolean can = (isDraft && !target.hasTargetText()) || !res.rewritten.equals(target.cleanText) || res.changed;
            replBtn.setEnabled(can); replBtn.setAlpha(can ? 1f : 0.45f);
        }
        if (isNeuralLlmReady(ctx)) {
            asyncState.rewriteLlmPending = true;
            asyncState.updateLlmStatus();
            String draftCtx = isDraft ? activeReplyContext : "";
            RamblerBanglaRewriteEngine.rewriteWithOptionalLlm(ctx, target.cleanText, draftCtx, activeMode, llmRes -> {
                if (!asyncState.isCurrent() || myRewriteGen != REWRITE_GEN.get()) return;
                asyncState.rewriteLlmPending = false;
                asyncState.updateLlmStatus();
                if (llmRes != null && llmRes.usedLlm && llmRes.rewritten != null && !llmRes.rewritten.isEmpty()) {
                    latest[0] = llmRes;
                    prevTv.setText(llmRes.rewritten + " (LLM \u00B7 " + llmRes.elapsedMs + " ms)");
                    boolean can = (isDraft && !target.hasTargetText()) || !llmRes.rewritten.equals(target.cleanText) || llmRes.changed;
                    replBtn.setEnabled(can); replBtn.setAlpha(can ? 1f : 0.45f);
                }
                asyncState.runDeferredReplyLlmIfIdle();
            });
        } else {
            asyncState.runDeferredReplyLlmIfIdle();
        }
    }

    private static void renderSmartReplyChips(InputMethodService service, SheetAsyncState asyncState, LinearLayout row,
            String ctxText, EditorInfo startInfo, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        int myReplyGen = REPLY_GEN.incrementAndGet();
        abortPendingLlmReply(asyncState);
        asyncState.updateLlmStatus();
        populateReplyChipViews(service, row, RamblerBanglaSmartReplyEngine.generateReplies(service, ctxText), startInfo, pal);
        if (ctxText != null && !ctxText.trim().isEmpty() && isNeuralLlmReady(service)) {
            Runnable startReplyLlm = () -> {
                if (!asyncState.isCurrent() || myReplyGen != REPLY_GEN.get()) return;
                asyncState.replyLlmPending = true;
                asyncState.updateLlmStatus();
                RamblerBanglaSmartReplyEngine.generateRepliesWithOptionalLlm(service, ctxText, list -> {
                    if (!asyncState.isCurrent() || myReplyGen != REPLY_GEN.get()) return;
                    asyncState.replyLlmPending = false;
                    asyncState.updateLlmStatus();
                    if (list != null && !list.isEmpty()) populateReplyChipViews(service, row, list, startInfo, pal);
                });
            };
            if (asyncState.rewriteLlmPending) asyncState.deferredReplyLlm = startReplyLlm;
            else startReplyLlm.run();
        }
    }

    private static void populateReplyChipViews(InputMethodService service, LinearLayout row,
            List<RamblerBanglaSmartReplyEngine.ReplySuggestion> list, EditorInfo startInfo, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        row.removeAllViews();
        if (list == null || list.isEmpty()) { row.addView(RamblerUiFactory.text(service, "No reply suggestions for this context.", 11.5f, pal.foregroundMuted, false)); return; }
        int cnt = 0;
        for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : list) {
            if (r == null || r.replyText == null || r.replyText.isEmpty()) continue;
            if (cnt++ >= 3) break;
            String prefix = (r.label == null || r.label.isEmpty()) ? "" : (r.label + ": ");
            TextView chip = taggedBtn(service, prefix + r.replyText, false, false, pal, "bangla_ai_reply_" + (r.tone == null ? cnt : r.tone), "Insert " + prefix + r.replyText);
            chip.setOnClickListener(v -> {
                EditorInfo live = service.getCurrentInputEditorInfo();
                if (RamblerTextPipeline.isSensitiveOrIncognitoField(live) || !RamblerByokCleanupEngine.isSameEditorField(startInfo, live)) { dismiss(); return; }
                InputConnection ic = service.getCurrentInputConnection();
                if (ic != null && commitBatch(ic, 0, 0, r.replyText) && r.tone != null && !r.tone.isEmpty()) RamblerWritingStyleStore.recordAcceptedTone(service, live, r.tone);
                dismiss();
            });
            row.addView(chip, RamblerUiFactory.wrap(service, 0, 6));
        }
    }

    private static boolean isNeuralLlmReady(Context ctx) {
        if (ctx == null || !RamblerBanglaAiSettings.readNeuralLlmEnabled(ctx)) return false;
        return RamblerOfflineModelCatalog.resolveInstalledLlmPack(ctx, RamblerBanglaAiSettings.readPreferredLlmPackId(ctx)) != null;
    }

    private static void updateSourceBadge(TextView badge, String source) {
        if (badge == null) return;
        String label = sourceBadgeLabel(source);
        if (label.isEmpty()) { badge.setVisibility(View.GONE); badge.setText(""); }
        else { badge.setText(label); badge.setContentDescription("Reply context source: " + label); badge.setVisibility(View.VISIBLE); }
    }

    static String sourceBadgeLabel(String source) {
        if (source == null) return "";
        return switch (source.trim().toLowerCase(java.util.Locale.US)) {
            case "quote" -> "Quote";
            case "screen" -> "Screen";
            case "notification" -> "Notification";
            case "clipboard" -> "Clipboard";
            default -> "";
        };
    }

    static String readSafeClipboardSnippet(Context ctx) { return RamblerBanglaContextSuggester.readSafeClipboardSnippetCached(ctx); }
    private static boolean isRobolectric() { return "robolectric".equals(Build.FINGERPRINT); }
    private static FrameLayout resolveDecorView(InputMethodService s) {
        Dialog d = s == null ? null : s.getWindow(); View decor = (d == null || d.getWindow() == null) ? null : d.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout fl) || fl.getContext() == null) return null;
        return (isRobolectric() || Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT || fl.isAttachedToWindow()) ? fl : null;
    }
    private static View findThemeSampleRoot(Window w, FrameLayout decor) {
        if (w != null && w.findViewById(android.R.id.inputArea) instanceof ViewGroup g) {
            View fb = null;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (c == null || SHEET_OVERLAY_TAG.equals(c.getTag()) || RamblerVoiceTranslateSheet.SHEET_OVERLAY_TAG.equals(c.getTag()) || RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(c.getTag())) continue;
                if (c.getVisibility() == View.VISIBLE) return c; if (fb == null) fb = c;
            }
            if (fb != null) return fb;
        }
        return decor;
    }
    private static boolean isSnapChar(char c) { return Character.isLetterOrDigit(c) || RamblerBanglaContextSuggester.isClusterContinuationChar(c) || Character.isHighSurrogate(c) || c == '\'' || c == '-' || c == '_'; }
    private static int ensureMinContrast(int fg, int bg) {
        return RamblerKeyboardThemeSampler.contrastRatio(fg, bg) >= 4.5 ? fg
                : (RamblerKeyboardThemeSampler.contrastRatio(0xFFFFFFFF, bg) >= RamblerKeyboardThemeSampler.contrastRatio(0xFF111318, bg) ? 0xFFFFFFFF : 0xFF111318);
    }
    private static boolean isValidMode(String m) { for (String x : REWRITE_MODES) if (x.equals(m)) return true; return false; }
    private static boolean isHSp(char c) { return c == ' ' || c == '\t' || c == '\u00A0'; }
    private static boolean endsWithHSp(String s) { return s != null && !s.isEmpty() && isHSp(s.charAt(s.length() - 1)); }
    private static boolean isTerminalStopAt(String text, int idx) {
        char c = text.charAt(idx);
        return c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || (c == '.' && (idx == text.length() - 1 || Character.isWhitespace(text.charAt(idx + 1))));
    }
    private static TextView sectionLabel(Context ctx, String t, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        TextView tv = RamblerUiFactory.text(ctx, t, 11.5f, pal.foregroundMuted, true); tv.setPadding(0, 0, 0, RamblerUiFactory.dp(ctx, 5)); return tv;
    }
    private static TextView taggedBtn(Context ctx, String t, boolean active, boolean pill, RamblerKeyboardThemeSampler.KeyboardPalette pal, String tag, String desc) {
        int bg = active ? (pill ? pal.accent : pal.badgeBg) : pal.surfaceElevated, fg = ensureMinContrast(active ? (pill ? pal.onAccent : pal.badgeFg) : pal.foreground, bg);
        TextView tv = RamblerUiFactory.text(ctx, t, pill ? 12.5f : 11.5f, fg, pill || active);
        tv.setGravity(Gravity.CENTER); if (!pill) tv.setSingleLine(true);
        tv.setPadding(RamblerUiFactory.dp(ctx, pill ? 12 : 10), RamblerUiFactory.dp(ctx, pill ? 7 : 6), RamblerUiFactory.dp(ctx, pill ? 12 : 10), RamblerUiFactory.dp(ctx, pill ? 7 : 6));
        tv.setBackground(RamblerUiFactory.roundedBg(ctx, bg, pill ? 999 : 10, 1, active ? pal.accent : pal.border));
        tv.setTag(tag); tv.setContentDescription(desc); return tv;
    }

    private static void applySafeSheetMargins(Context ctx, View decorView, FrameLayout.LayoutParams lp, WindowInsets wi) {
        int m = RamblerUiFactory.dp(ctx, 8), l = 0, t = 0, r = 0, b = 0;
        WindowInsets res = wi != null ? wi : (decorView != null ? decorView.getRootWindowInsets() : null);
        if (res != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { int[] s = Api30InsetsHelper.readInsets(res); l = s[0]; t = s[1]; r = s[2]; b = s[3]; }
                else { @SuppressWarnings("deprecation") int dl = res.getSystemWindowInsetLeft(), dt = res.getSystemWindowInsetTop(), dr = res.getSystemWindowInsetRight(), db = res.getSystemWindowInsetBottom(); l = dl; t = dt; r = dr; b = db; }
            } catch (Throwable ignored) {}
        }
        lp.setMargins(Math.max(m, l), Math.max(RamblerUiFactory.dp(ctx, 28), t), Math.max(m, r), b > 0 ? (b + m) : m);
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        private Api30InsetsHelper() {}
        static int[] readInsets(WindowInsets wi) {
            android.graphics.Insets sys = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[]{sys.left, sys.top, sys.right, sys.bottom};
        }
    }
}
