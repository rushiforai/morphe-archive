/*
 * Universal Dictation Translation Runtime across Offline, Rambler+, and Standard modes.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.view.inputmethod.*;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Coordinates dictation translation across Offline, Rambler+, and Standard Gboard modes. */
public final class RamblerVoiceTranslateRuntime {
    private static final long STANDARD_SETTLE_DELAY_MS = 45L, RAMBLER_SETTLE_DELAY_MS = 60L;
    static final String UNDO_CONFIRMED_NOTICE = "Undid translation \u00B7 restored original";

    public static final class PendingTranslationUndo {
        public final String originalText, translatedText; public final long createdAtMs;
        public PendingTranslationUndo(String originalText, String translatedText, long createdAtMs) {
            this.originalText = originalText; this.translatedText = translatedText; this.createdAtMs = createdAtMs;
        }
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-voice-translate"); t.setDaemon(true); return t;
    });
    private static volatile Handler mainHandler;
    private static final AtomicLong TRANSLATE_GEN = new AtomicLong(0L);
    private static volatile PendingTranslationUndo pendingUndo;
    private static volatile String lastStatusNotice = "";
    private static volatile WeakReference<Context> appContextRef = new WeakReference<>(null);
    private static volatile WeakReference<Runnable> stripBadgeRefreshListener = new WeakReference<>(null);

    private RamblerVoiceTranslateRuntime() {}

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h != null) return h;
        try {
            Looper looper = Looper.getMainLooper();
            if (looper != null) { h = new Handler(looper); mainHandler = h; return h; }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void postMain(Runnable r) {
        if (r == null) return;
        Handler h = mainHandler();
        if (h != null) h.post(r);
        else r.run();
    }

    public static void seedContext(Context ctx) {
        if (ctx != null) { Context app = ctx.getApplicationContext(); appContextRef = new WeakReference<>(app != null ? app : ctx); }
    }
    public static void setStripBadgeRefreshListener(Runnable l) { stripBadgeRefreshListener = new WeakReference<>(l); }
    public static PendingTranslationUndo peekPendingUndo() { return pendingUndo; }
    public static void clearPendingUndo() { pendingUndo = null; }
    public static String readLastStatusNotice() { return lastStatusNotice; }
    static void clearLastStatusNotice() { lastStatusNotice = ""; }

    public static void notifySettingsChanged() {
        Runnable r = stripBadgeRefreshListener.get();
        postMain(r != null ? r : RamblerVoiceTranslateStripOverlay::syncIfStarted);
        postMain(RamblerVoiceTranslateSheet::refreshIfShowing);
        try { Class.forName("dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime").getMethod("requestLiveRefresh").invoke(null); }
        catch (Throwable ignored) {}
    }

    public static boolean revertPendingUndo(InputMethodService service) {
        PendingTranslationUndo undo = pendingUndo;
        InputConnection ic = (undo != null && service != null) ? service.getCurrentInputConnection() : null;
        if (ic == null) return false;
        boolean swapped = RamblerByokCleanupEngine.applyAtomicTextSwap(ic, undo.translatedText, undo.originalText);
        if (!swapped && !undo.translatedText.isEmpty() && !Character.isWhitespace(undo.translatedText.charAt(undo.translatedText.length() - 1))) {
            String origWithSpace = (!undo.originalText.isEmpty() && Character.isWhitespace(undo.originalText.charAt(undo.originalText.length() - 1)))
                    ? undo.originalText : (undo.originalText + " ");
            swapped = RamblerByokCleanupEngine.applyAtomicTextSwap(ic, undo.translatedText + " ", origWithSpace);
        }
        if (!swapped) return false;
        pendingUndo = null; lastStatusNotice = UNDO_CONFIRMED_NOTICE;
        RamblerAtMentionStripRuntime.clearTranslationUndoChip(service);
        if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.showCommandFeedbackPill(UNDO_CONFIRMED_NOTICE, null);
        else try { Toast.makeText(service, UNDO_CONFIRMED_NOTICE, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
        return true;
    }

    /** Offline voice entry point: uses On-Device NMT when explicit or installed, else Auto falls back to Google Translate. */
    public static String translateForOfflineCommit(
            Context ctx, EditorInfo info, String cleanedSourceText, HexOfflineSettings.Snapshot hexCfg) {
        if (ctx == null || cleanedSourceText == null || cleanedSourceText.trim().isEmpty()) return cleanedSourceText;
        pendingUndo = null;
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        if (!tCfg.enabled) return cleanedSourceText;
        RamblerVoiceTranslateEngine.TranslationResult res = RamblerVoiceTranslateEngine.translateSync(ctx, info, cleanedSourceText, tCfg, true);
        if (!res.ok) {
            String msg = RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING.equals(res.reason)
                    ? "Download On-Device NMT pack in Auto Translation settings"
                    : "Translation unavailable \u2014 check internet or download NMT pack";
            lastStatusNotice = msg;
            android.util.Log.w("RamblerVoiceTranslate", "Offline commit translation failed (" + res.engineUsed + "): " + res.reason);
            postStatusToast(ctx, msg);
            return cleanedSourceText;
        }
        String finalOut = res.translatedText;
        if (tCfg.applyStyleAfterTranslate && hexCfg != null) {
            String effTarget = res.effectiveTargetLang.isEmpty() ? tCfg.targetLang : res.effectiveTargetLang;
            HexOfflineSettings.Snapshot targetHexCfg = new HexOfflineSettings.Snapshot(
                    hexCfg.style, effTarget, hexCfg.recentLanguages, hexCfg.engine, false, hexCfg.hedgeMode,
                    false, false, false, false, hexCfg.sentenceEnds, hexCfg.letterCase, hexCfg.frenchSpacing, hexCfg.signature,
                    hexCfg.vadStreaming, hexCfg.vadPauseMs, hexCfg.silenceAutoStopMs, hexCfg.voiceOnlyBar, hexCfg.soundsEnabled, hexCfg.learnFromFixes);
            finalOut = HexSpokenText.format(finalOut, targetHexCfg, null, null, false).text;
            if (finalOut.isEmpty()) finalOut = res.translatedText;
        }
        if (!cleanedSourceText.equals(finalOut) && tCfg.showUndoOriginalChip) pendingUndo = new PendingTranslationUndo(cleanedSourceText, finalOut, SystemClock.uptimeMillis());
        if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(ctx)) notifySettingsChanged();
        lastStatusNotice = "";
        return finalOut;
    }

    public static boolean schedulePostCommitTranslate(Context ctx, InputMethodService service, EditorInfo startInfo, String committedText) {
        if (ctx == null || service == null || committedText == null || committedText.trim().isEmpty()
                || RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)) return false;
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        return tCfg.enabled && dispatchAsyncReplace(ctx, service, startInfo, committedText, tCfg, RamblerEnhancementsSettings.isOfflineVoiceMode(ctx), RAMBLER_SETTLE_DELAY_MS);
    }

    /** Bytecode hook target called after {@code LatinIme.j(Laaru;Lsgm;Ljava/lang/String;)V}. */
    public static void onStandardLatinVoiceResult(Object latinImeObj, Object aaruObj, Object sgmObj, String tag) {
        try {
            InputMethodService svc = RamblerVoiceOrbRuntime.getActiveInputMethodService();
            if (svc == null) svc = RamblerAtMentionStripRuntime.getActiveService();
            if (svc == null && latinImeObj instanceof InputMethodService ims) svc = ims;
            if (svc == null || aaruObj == null) return;
            Context ctx = svc.getApplicationContext() != null ? svc.getApplicationContext() : svc;
            seedContext(ctx);
            if (!RamblerEnhancementsSettings.isStandardVoiceMode(ctx)) return;
            RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
            EditorInfo info = tCfg.enabled ? svc.getCurrentInputEditorInfo() : null;
            if (!tCfg.enabled || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return;
            String finalText = extractFinalVoiceTextFromLaaru(aaruObj);
            if (finalText != null && !finalText.trim().isEmpty()) dispatchAsyncReplace(ctx, svc, info, finalText, tCfg, false, STANDARD_SETTLE_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    private static boolean dispatchAsyncReplace(
            Context ctx, InputMethodService service, EditorInfo startInfo, String committedText,
            RamblerVoiceTranslateSettings.Snapshot tCfg, boolean offlineOnly, long settleDelayMs) {
        long gen = TRANSLATE_GEN.incrementAndGet();
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        WORKER.execute(() -> {
            if (settleDelayMs > 0L) try { Thread.sleep(settleDelayMs); } catch (InterruptedException ignored) { return; }
            if (TRANSLATE_GEN.get() != gen) return;
            RamblerVoiceTranslateEngine.TranslationResult res = RamblerVoiceTranslateEngine.translateSync(appCtx, startInfo, committedText, tCfg, offlineOnly);
            if (!res.ok || TRANSLATE_GEN.get() != gen) {
                if (TRANSLATE_GEN.get() == gen) {
                    String msg = "";
                    if (RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING.equals(res.reason)) msg = "On-Device NMT pack missing (check Auto Translation settings)";
                    else if (RamblerVoiceTranslateEngine.REASON_BYOK_MISSING_KEY.equals(res.reason)) msg = "API key missing (set in Rambler Hub or switch to Auto)";
                    else if (RamblerVoiceTranslateEngine.REASON_HTTP_ERROR.equals(res.reason)) msg = "Translation unavailable (check internet connection)";
                    if (!msg.isEmpty()) {
                        lastStatusNotice = msg;
                        android.util.Log.w("RamblerVoiceTranslate", "Translation failed (" + res.engineUsed + "): " + res.reason);
                        postStatusToast(appCtx, msg);
                    }
                }
                return;
            }
            String out = preserveEdgeSpaces(committedText, res.translatedText);
            if (out.equals(committedText)) { if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(appCtx)) notifySettingsChanged(); return; }
            postMain(() -> {
                if (TRANSLATE_GEN.get() != gen) return;
                EditorInfo liveInfo = service.getCurrentInputEditorInfo();
                if (!RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo) || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) return;
                InputConnection ic = service.getCurrentInputConnection();
                String trimmedIn = committedText.trim(), trimmedOut = out.trim();
                boolean swapped = RamblerByokCleanupEngine.applyAtomicTextSwap(ic, committedText, out);
                String appliedOrig = committedText, appliedOut = out;
                if (!swapped && RamblerByokCleanupEngine.applyAtomicTextSwap(ic, committedText + " ", out + " ")) {
                    swapped = true; appliedOrig = committedText + " "; appliedOut = out + " ";
                }
                if (!swapped && !trimmedIn.equals(committedText)) {
                    if (RamblerByokCleanupEngine.applyAtomicTextSwap(ic, trimmedIn, trimmedOut)) {
                        swapped = true; appliedOrig = trimmedIn; appliedOut = trimmedOut;
                    } else if (RamblerByokCleanupEngine.applyAtomicTextSwap(ic, trimmedIn + " ", trimmedOut + " ")) {
                        swapped = true; appliedOrig = trimmedIn + " "; appliedOut = trimmedOut + " ";
                    }
                }
                if (swapped) recordUndoAndConsume(appCtx, service, appliedOrig, appliedOut, tCfg);
            });
        });
        return true;
    }

    private static void recordUndoAndConsume(Context ctx, InputMethodService service, String orig, String trans, RamblerVoiceTranslateSettings.Snapshot tCfg) {
        if (tCfg.showUndoOriginalChip) {
            pendingUndo = new PendingTranslationUndo(orig, trans, SystemClock.uptimeMillis());
            RamblerAtMentionStripRuntime.onTranslationCommitted(service, pendingUndo);
        }
        if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(ctx)) notifySettingsChanged();
        lastStatusNotice = "";
    }

    static String extractFinalVoiceTextFromLaaru(Object aaruObj) {
        if (aaruObj == null) return null;
        try {
            Field listF = resolveField(aaruObj.getClass(), RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD, List.class, true);
            if (listF == null || !(listF.get(aaruObj) instanceof List<?> items) || items.isEmpty()) return null;
            StringBuilder sb = new StringBuilder();
            for (Object tok : items) {
                if (tok == null) continue;
                Field finalF = resolveField(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD, boolean.class, false);
                if (finalF != null) { if (!finalF.getBoolean(tok)) return null; }
                else { Field partialF = resolveField(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD, boolean.class, false); if (partialF != null && partialF.getBoolean(tok)) return null; }
                Field textF = resolveField(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD, CharSequence.class, true);
                Object v = textF != null ? textF.get(tok) : null;
                if (v != null) sb.append(v);
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable err) { return null; }
    }

    private static Field resolveField(Class<?> cls, String preferred, Class<?> type, boolean publicFallback) {
        Field direct = RamblerReflect.findField(cls, preferred);
        if (direct != null && type.isAssignableFrom(direct.getType())) return direct;
        if (publicFallback) for (Field f : cls.getFields()) if (type.isAssignableFrom(f.getType())) return f;
        return null;
    }

    private static void postStatusToast(Context ctx, String msg) {
        if (ctx == null || msg == null || msg.isEmpty()) return;
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        postMain(() -> { try { Toast.makeText(app, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} });
    }

    private static String preserveEdgeSpaces(String original, String translated) {
        String t = translated == null ? "" : translated.trim();
        boolean lead = !original.isEmpty() && original.charAt(0) == ' ', trail = original.length() > 1 && original.charAt(original.length() - 1) == ' ';
        return (lead ? " " : "") + t + (trail ? " " : "");
    }
}
