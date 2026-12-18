/*
 * Universal Dictation Translation Runtime across Offline, Rambler+, and Standard modes.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Coordinates dictation translation across all 3 voice typing modes:
 * <ul>
 *   <li><b>Offline:</b> synchronous on-device-only translation inside
 *       {@link RamblerOfflineVoiceController} before/at commit (network strictly disabled).</li>
 *   <li><b>Rambler+:</b> post-commit translation triggered from {@link RamblerTextPipeline}.</li>
 *   <li><b>Standard:</b> hooked cleanly on stock {@code LatinIme.j(Laaru;Lsgm;Ljava/lang/String;)V}
 *       for final voice commits with atomic {@link InputConnection} replacement.</li>
 * </ul>
 */
public final class RamblerVoiceTranslateRuntime {
    private static final long STANDARD_SETTLE_DELAY_MS = 45L;

    public static final class PendingTranslationUndo {
        public final String originalText;
        public final String translatedText;
        public final long createdAtMs;

        public PendingTranslationUndo(String originalText, String translatedText, long createdAtMs) {
            this.originalText = originalText;
            this.translatedText = translatedText;
            this.createdAtMs = createdAtMs;
        }
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-voice-translate");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicLong TRANSLATE_GEN = new AtomicLong(0L);

    private static volatile PendingTranslationUndo pendingUndo;
    private static volatile String lastStatusNotice = "";
    private static volatile WeakReference<Context> appContextRef = new WeakReference<>(null);
    private static volatile WeakReference<Runnable> stripBadgeRefreshListener = new WeakReference<>(null);

    private RamblerVoiceTranslateRuntime() {}

    public static void seedContext(Context ctx) {
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            appContextRef = new WeakReference<>(app != null ? app : ctx);
        }
    }

    public static void setStripBadgeRefreshListener(Runnable listener) {
        stripBadgeRefreshListener = listener == null ? new WeakReference<>(null) : new WeakReference<>(listener);
    }

    public static void notifySettingsChanged() {
        Runnable r = stripBadgeRefreshListener.get();
        if (r != null) {
            MAIN.post(r);
        }
        try {
            Class<?> rt = Class.forName(
                    "dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime");
            rt.getMethod("requestLiveRefresh").invoke(null);
        } catch (Throwable ignored) {}
    }

    public static PendingTranslationUndo peekPendingUndo() {
        return pendingUndo;
    }

    public static void clearPendingUndo() {
        pendingUndo = null;
    }

    public static String readLastStatusNotice() {
        return lastStatusNotice;
    }

    public static boolean revertPendingUndo(InputMethodService service) {
        PendingTranslationUndo undo = pendingUndo;
        if (undo == null || service == null) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        boolean ok = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                ic, undo.translatedText, undo.originalText);
        if (ok) {
            pendingUndo = null;
            RamblerAtMentionStripRuntime.clearTranslationUndoChip(service);
        }
        return ok;
    }

    /**
     * Offline voice mode entry point: guarantees zero network traffic even if user previously
     * picked a cloud translation option in Standard/Rambler+ mode.
     */
    public static String translateForOfflineCommit(
            Context ctx,
            EditorInfo info,
            String cleanedSourceText,
            HexOfflineSettings.Snapshot hexCfg) {
        if (ctx == null || cleanedSourceText == null || cleanedSourceText.trim().isEmpty()) {
            return cleanedSourceText;
        }
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        if (!tCfg.enabled) return cleanedSourceText;

        RamblerVoiceTranslateEngine.TranslationResult res =
                RamblerVoiceTranslateEngine.translateSync(ctx, info, cleanedSourceText, tCfg, true);
        if (!res.ok) {
            if (RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING.equals(res.reason)) {
                lastStatusNotice = "Download offline translation pack in Offline Studio";
            }
            return cleanedSourceText;
        }

        String finalOut = res.translatedText;
        if (tCfg.applyStyleAfterTranslate && hexCfg != null) {
            HexOfflineSettings.Snapshot targetHexCfg = new HexOfflineSettings.Snapshot(
                    hexCfg.style, tCfg.targetLang, hexCfg.recentLanguages, hexCfg.engine,
                    false, hexCfg.hedgeMode, false, false, false, false,
                    hexCfg.sentenceEnds, hexCfg.letterCase, hexCfg.frenchSpacing, hexCfg.signature,
                    hexCfg.vadStreaming, hexCfg.vadPauseMs, hexCfg.silenceAutoStopMs,
                    hexCfg.voiceOnlyBar, hexCfg.soundsEnabled, hexCfg.learnFromFixes);
            finalOut = HexSpokenText.format(finalOut, targetHexCfg, null, null, false).text;
            if (finalOut.isEmpty()) finalOut = res.translatedText;
        }

        if (!cleanedSourceText.equals(finalOut) && tCfg.showUndoOriginalChip) {
            pendingUndo = new PendingTranslationUndo(
                    cleanedSourceText, finalOut, SystemClock.uptimeMillis());
        }
        if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(ctx)) {
            notifySettingsChanged();
        }
        lastStatusNotice = "";
        return finalOut;
    }

    /**
     * Rambler+ post-commit translation entry point (invoked asynchronously after commit).
     */
    public static boolean schedulePostCommitTranslate(
            Context ctx, InputMethodService service, EditorInfo startInfo, String committedText) {
        if (ctx == null || service == null || committedText == null || committedText.trim().isEmpty()) {
            return false;
        }
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(startInfo)) return false;
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        if (!tCfg.enabled) return false;

        boolean strictOffline = RamblerEnhancementsSettings.isOfflineVoiceMode(ctx);
        return dispatchAsyncReplace(ctx, service, startInfo, committedText, tCfg, strictOffline, 0L);
    }

    /**
     * Standard Gboard bytecode hook target called right after {@code LatinIme.j(Laaru;Lsgm;Ljava/lang/String;)V}.
     * Ignores interim composing results and only translates final Standard-mode voice commits.
     */
    public static void onStandardLatinVoiceResult(
            Object latinImeObj, Object aaruObj, Object sgmObj, String tag) {
        try {
            InputMethodService service = RamblerVoiceOrbRuntime.getActiveInputMethodService();
            if (service == null) service = RamblerAtMentionStripRuntime.getActiveService();
            if (service == null && latinImeObj instanceof InputMethodService ims) service = ims;
            if (service == null || aaruObj == null) return;
            Context ctx = service.getApplicationContext();
            if (ctx == null) ctx = service;
            seedContext(ctx);
            if (!RamblerEnhancementsSettings.isStandardVoiceMode(ctx)) return;
            RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
            if (!tCfg.enabled) return;

            EditorInfo info = service.getCurrentInputEditorInfo();
            if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return;

            String finalText = extractFinalVoiceTextFromLaaru(aaruObj);
            if (finalText == null || finalText.trim().isEmpty()) return;

            dispatchAsyncReplace(ctx, service, info, finalText, tCfg, false, STANDARD_SETTLE_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    private static boolean dispatchAsyncReplace(
            Context ctx,
            InputMethodService service,
            EditorInfo startInfo,
            String committedText,
            RamblerVoiceTranslateSettings.Snapshot tCfg,
            boolean offlineModeOnly,
            long settleDelayMs) {
        long gen = TRANSLATE_GEN.incrementAndGet();
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        WORKER.execute(() -> {
            if (settleDelayMs > 0L) {
                try { Thread.sleep(settleDelayMs); } catch (InterruptedException ignored) { return; }
            }
            if (TRANSLATE_GEN.get() != gen) return;
            RamblerVoiceTranslateEngine.TranslationResult res =
                    RamblerVoiceTranslateEngine.translateSync(
                            appCtx, startInfo, committedText, tCfg, offlineModeOnly);
            if (!res.ok || TRANSLATE_GEN.get() != gen) {
                if (RamblerVoiceTranslateEngine.REASON_OFFLINE_PACK_MISSING.equals(res.reason)) {
                    lastStatusNotice = "Offline NMT pack missing (check Offline Studio)";
                }
                return;
            }
            String out = preserveEdgeSpaces(committedText, res.translatedText);
            if (out.equals(committedText)) {
                if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(appCtx)) {
                    notifySettingsChanged();
                }
                return;
            }
            MAIN.post(() -> {
                if (TRANSLATE_GEN.get() != gen) return;
                EditorInfo liveInfo = service.getCurrentInputEditorInfo();
                if (!RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo)
                        || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) {
                    return;
                }
                InputConnection ic = service.getCurrentInputConnection();
                boolean applied = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                        ic, committedText, out);
                if (!applied && settleDelayMs > 0L) {
                    // Standard Gboard decoder may append a trailing space during settle
                    String withSpace = committedText + " ";
                    applied = RamblerByokCleanupEngine.applyAtomicPostCommitReplacement(
                            ic, withSpace, out + " ");
                    if (applied) {
                        recordUndoAndConsume(appCtx, service, withSpace, out + " ", tCfg);
                        return;
                    }
                }
                if (applied) {
                    recordUndoAndConsume(appCtx, service, committedText, out, tCfg);
                }
            });
        });
        return true;
    }

    private static void recordUndoAndConsume(
            Context ctx,
            InputMethodService service,
            String originalText,
            String translatedText,
            RamblerVoiceTranslateSettings.Snapshot tCfg) {
        if (tCfg.showUndoOriginalChip) {
            PendingTranslationUndo undo = new PendingTranslationUndo(
                    originalText, translatedText, SystemClock.uptimeMillis());
            pendingUndo = undo;
            RamblerAtMentionStripRuntime.onTranslationCommitted(service, undo);
        }
        if (RamblerVoiceTranslateSettings.consumeNextDictationIfNeeded(ctx)) {
            notifySettingsChanged();
        }
        lastStatusNotice = "";
    }

    static String extractFinalVoiceTextFromLaaru(Object aaruObj) {
        if (aaruObj == null) return null;
        try {
            Field listField = resolveField(
                    aaruObj.getClass(), RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD, List.class);
            if (listField == null) return null;
            Object rawList = listField.get(aaruObj);
            if (!(rawList instanceof List<?> items) || items.isEmpty()) return null;

            StringBuilder sb = new StringBuilder();
            for (Object token : items) {
                if (token == null) continue;
                Field partialField = resolveBooleanField(
                        token.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD);
                if (partialField != null && partialField.getBoolean(token)) {
                    // Interim composing hypothesis -> wait for final commit
                    return null;
                }
                Field textField = resolveField(
                        token.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD, String.class);
                if (textField != null) {
                    Object val = textField.get(token);
                    if (val instanceof String s) sb.append(s);
                }
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable err) {
            return null;
        }
    }

    private static Field resolveField(Class<?> cls, String preferred, Class<?> expectedType) {
        try {
            Field f = cls.getField(preferred);
            if (expectedType.isAssignableFrom(f.getType())) return f;
        } catch (Throwable ignored) {}
        for (Field f : cls.getFields()) {
            if (expectedType.isAssignableFrom(f.getType())) return f;
        }
        return null;
    }

    private static Field resolveBooleanField(Class<?> cls, String preferred) {
        try {
            Field f = cls.getField(preferred);
            if (f.getType() == boolean.class) return f;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String preserveEdgeSpaces(String original, String translated) {
        if (translated == null) return "";
        String t = translated.trim();
        boolean lead = !original.isEmpty() && original.charAt(0) == ' ';
        boolean trail = original.length() > 1 && original.charAt(original.length() - 1) == ' ';
        return (lead ? " " : "") + t + (trail ? " " : "");
    }
}
