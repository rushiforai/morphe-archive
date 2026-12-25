/*
 * Standard Voice Typing runtime: bn-XU mixed-keyboard sessionParams remap, spurious stop-event guard,
 * live Bangla/mixed cleanup, and opt-in Insert-on-Stop (buffered) delivery mode.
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
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Coordinates Standard Mode voice delivery (Live vs Insert-on-Stop) and {@code bn-XU} reliability. */
public final class RamblerStandardVoiceRuntime {
    static final long SELECTION_CHANGE_GRACE_MS = 2_000L, PENDING_START_GRACE_MS = 3_000L;

    private static final Object BUFFER_LOCK = new Object();
    private static final List<String> bufferedFinals = new ArrayList<>();
    private static String latestInterim = "";
    private static volatile Handler mainHandlerInstance;
    private static volatile boolean sessionActive;
    private static volatile long sessionStartUptimeMs, lastVoiceEventUptimeMs, lastCommitUptimeMs, pendingStartUptimeMs;
    private static volatile int sessionLayout3;
    private static volatile WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static volatile EditorInfo sessionEditorInfo;

    private RamblerStandardVoiceRuntime() {}

    private static Handler mainHandler() {
        Handler h = mainHandlerInstance;
        if (h != null) return h;
        synchronized (RamblerStandardVoiceRuntime.class) {
            if (mainHandlerInstance == null) mainHandlerInstance = new Handler(Looper.getMainLooper());
            return mainHandlerInstance;
        }
    }

    private static void runOnMain(Runnable action) {
        if (action == null) return;
        try {
            Looper ml = Looper.getMainLooper();
            if (ml == null || Looper.myLooper() == ml) action.run();
            else mainHandler().post(action);
        } catch (Throwable ignored) {
            action.run();
        }
    }

    public static void onInputViewStarted(InputMethodService service) {
        if (service != null) serviceRef = new WeakReference<>(service);
    }

    public static void onInputViewFinished() {
        sessionActive = false;
        pendingStartUptimeMs = 0L;
        sessionEditorInfo = null;
        clearBuffer();
        serviceRef = new WeakReference<>(null);
    }

    public static void onStandardVoiceStart(Context ctx) {
        long now = SystemClock.uptimeMillis();
        sessionActive = true;
        pendingStartUptimeMs = 0L;
        sessionStartUptimeMs = now;
        lastVoiceEventUptimeMs = now;
        sessionLayout3 = GboardRamblerScriptFix.currentLayout3();
        InputMethodService svc = resolveService(null);
        sessionEditorInfo = svc != null ? svc.getCurrentInputEditorInfo() : null;
        clearBuffer();
    }

    public static void onStandardVoiceStop() {
        final String combined;
        final int layoutAtStart = sessionLayout3;
        final EditorInfo startInfo = sessionEditorInfo;
        final InputMethodService svc = resolveService(null);
        synchronized (BUFFER_LOCK) {
            combined = buildCombinedBufferedTextLocked();
            bufferedFinals.clear();
            latestInterim = "";
        }
        sessionActive = false;
        pendingStartUptimeMs = 0L;
        sessionEditorInfo = null;
        if (combined.isEmpty() || svc == null) return;
        Context ctx = appContextOf(svc);
        if (ctx == null || !RamblerEnhancementsSettings.isStandardVoiceMode(ctx)
                || !RamblerEnhancementsSettings.isStandardVoiceBufferedMode(ctx)) return;
        runOnMain(() -> commitBufferedOnMain(ctx, svc, startInfo, combined, layoutAtStart));
    }

    private static void commitBufferedOnMain(Context appCtx, InputMethodService svc, EditorInfo startInfo, String combined, int layoutAtStart) {
        try {
            EditorInfo liveInfo = svc.getCurrentInputEditorInfo();
            if ((startInfo != null && !RamblerByokCleanupEngine.isSameEditorField(startInfo, liveInfo))
                    || RamblerTextPipeline.isSensitiveOrIncognitoField(liveInfo)) return;
            InputConnection ic = svc.getCurrentInputConnection();
            if (ic == null) return;

            int layout = layoutAtStart != 0 ? layoutAtStart : GboardRamblerScriptFix.currentLayout3();
            String processed = combined;
            if (layout == 1 || layout == 2) {
                try {
                    String fx = GboardRamblerScriptFix.processVoice(appCtx, processed, layout);
                    if (fx != null && !fx.isEmpty()) processed = fx;
                } catch (Throwable ignored) {}
            }
            String pkg = (liveInfo != null && liveInfo.packageName != null) ? liveInfo.packageName : "";
            int imeAct = 0;
            try {
                RamblerTextPipeline.ProcessedCommit out = RamblerTextPipeline.transformText(appCtx, processed, liveInfo, pkg);
                if (out != null && out.text != null) {
                    processed = out.text;
                    imeAct = out.imeActionToTrigger;
                }
            } catch (Throwable ignored) {}
            String trimmed = processed.trim();
            final int actionToTrigger = imeAct;
            if (trimmed.isEmpty()) {
                if (actionToTrigger != 0) {
                    mainHandler().postDelayed(() -> { try { ic.performEditorAction(actionToTrigger); } catch (Throwable ignored) {} }, 35L);
                }
                return;
            }

            CharSequence before = null, after = null;
            try { before = ic.getTextBeforeCursor(1, 0); after = ic.getTextAfterCursor(1, 0); } catch (Throwable ignored) {}
            CharSequence adjusted = RamblerFlagRuntime.adjustAppendSpacing(before, after, trimmed);
            String toCommit = adjusted == null ? trimmed : adjusted.toString();

            boolean committed;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                committed = ic.commitText(toCommit, 1);
            } finally {
                ic.endBatchEdit();
            }
            if (!committed) return;
            lastCommitUptimeMs = SystemClock.uptimeMillis();
            RamblerVoiceCommandRuntime.recordDictationCommit(liveInfo, toCommit);
            if (RamblerEnhancementsSettings.readStatsEnabled(appCtx)) RamblerDictationStats.onDictationCommitted(appCtx, trimmed);
            RamblerTextPipeline.recordHistory(appCtx, pkg, trimmed, System.currentTimeMillis());
            if (actionToTrigger != 0) {
                mainHandler().postDelayed(() -> { try { ic.performEditorAction(actionToTrigger); } catch (Throwable ignored) {} }, 35L);
            }
            RamblerVoiceTranslateRuntime.schedulePostCommitTranslate(appCtx, svc, liveInfo, toCommit);
        } catch (Throwable ignored) {}
    }

    /** Bytecode hook target wrapping {@code VoiceImeUtils.getSessionParams(EditorInfo, Object)}. */
    public static Object rewriteSessionParamsIfNeeded(Object sessionParams, EditorInfo editorInfo) {
        if (sessionParams == null) return null;
        try {
            Class<?> paramsCls = sessionParams.getClass();
            Field jetsonF = resolveField(paramsCls, RamblerDynamicConfig.SESSION_PARAMS_JETSON_FIELD, boolean.class);
            if (jetsonF != null && jetsonF.getBoolean(sessionParams)) return sessionParams;

            Context ctx = resolveContext();
            if (ctx == null || !RamblerEnhancementsSettings.isStandardVoiceMode(ctx)) return sessionParams;

            // Record a short startup grace timestamp without leaking sessionActive=true on idle eligibility probes.
            long now = SystemClock.uptimeMillis();
            if (editorInfo != null) sessionEditorInfo = editorInfo;

            Field primaryF = resolveField(paramsCls, RamblerDynamicConfig.SESSION_PARAMS_PRIMARY_LANG_FIELD, Object.class);
            Object currentPrimary = primaryF != null ? primaryF.get(sessionParams) : null;
            String primaryStr = currentPrimary == null ? "" : String.valueOf(currentPrimary);
            String primaryLower = primaryStr.toLowerCase(Locale.US).replace('_', '-');
            int layout3 = GboardRamblerScriptFix.currentLayout3();
            sessionLayout3 = layout3;

            boolean isBnXu = (GboardRamblerScriptFix.hasExplicitActiveKeyboard() && layout3 == 2) || primaryLower.contains("bn-xu");
            if (!isBnXu) return sessionParams;
            pendingStartUptimeMs = now;
            sessionStartUptimeMs = now;
            lastVoiceEventUptimeMs = now;

            String targetPrimary = primaryLower.contains("bn-in") ? "bn-IN" : "bn-BD";
            ClassLoader cl = paramsCls.getClassLoader() != null ? paramsCls.getClassLoader() : RamblerStandardVoiceRuntime.class.getClassLoader();
            Object bnTag = createLanguageTag(targetPrimary, cl);
            Object enTag = createLanguageTag("en-US", cl);
            if (bnTag == null) return sessionParams;

            Field secF = resolveField(paramsCls, RamblerDynamicConfig.SESSION_PARAMS_SECONDARY_LANGS_FIELD, Collection.class);
            ArrayList<Object> secList = new ArrayList<>();
            boolean hasEn = false;
            if (secF != null && secF.get(sessionParams) instanceof Collection<?> existing) {
                for (Object item : existing) {
                    if (item == null) continue;
                    String s = String.valueOf(item).toLowerCase(Locale.US).replace('_', '-');
                    if (s.contains("bn-xu") || s.equals(targetPrimary.toLowerCase(Locale.US))) continue;
                    if (s.equals("en") || s.startsWith("en-")) hasEn = true;
                    secList.add(item);
                }
            }
            if (!hasEn && enTag != null) secList.add(enTag);

            Class<?> builderCls = RamblerReflect.classOrNull(RamblerDynamicConfig.SESSION_PARAMS_BUILDER_CLASS, cl);
            if (builderCls == null) return sessionParams;
            Constructor<?> copyCtor = builderCls.getDeclaredConstructor(paramsCls);
            copyCtor.setAccessible(true);
            Object builder = copyCtor.newInstance(sessionParams);

            Field bPrimaryF = resolveField(builderCls, RamblerDynamicConfig.SESSION_PARAMS_BUILDER_PRIMARY_FIELD, Object.class);
            Field bSecF = resolveField(builderCls, RamblerDynamicConfig.SESSION_PARAMS_BUILDER_SECONDARY_FIELD, Collection.class);
            Method buildM = RamblerReflect.findMethod(builderCls, RamblerDynamicConfig.SESSION_PARAMS_BUILDER_BUILD_METHOD);
            if (bPrimaryF == null || bSecF == null || buildM == null) return sessionParams;

            bPrimaryF.set(builder, bnTag);
            bSecF.set(builder, secList);
            Object rebuilt = buildM.invoke(builder);
            return rebuilt != null ? rebuilt : sessionParams;
        } catch (Throwable ignored) {
            return sessionParams;
        }
    }

    /** Bytecode hook target guarding {@code VoiceInputManagerWrapper.f(Lsgp;)V}. */
    public static boolean shouldIgnoreStopEvent(Object sgpReason) {
        if (sgpReason == null) return false;
        long now = SystemClock.uptimeMillis();
        boolean inPendingStart = pendingStartUptimeMs > 0L && (now - pendingStartUptimeMs) >= 0L
                && (now - pendingStartUptimeMs) < PENDING_START_GRACE_MS;
        if (!sessionActive && !RamblerStandardWaveformHost.isSessionActive() && !inPendingStart) return false;
        String name = sgpReason instanceof Enum<?> e ? e.name() : String.valueOf(sgpReason);
        if ("ABORT_COMPOSING".equals(name)) return true;
        if ("SELECTION_CHANGE".equals(name)) {
            long lastGuardMs = 0L;
            if (sessionStartUptimeMs > lastGuardMs) lastGuardMs = sessionStartUptimeMs;
            if (lastVoiceEventUptimeMs > lastGuardMs) lastGuardMs = lastVoiceEventUptimeMs;
            if (lastCommitUptimeMs > lastGuardMs) lastGuardMs = lastCommitUptimeMs;
            if (lastGuardMs <= 0L) return false;
            long delta = now - lastGuardMs;
            return delta >= 0L && delta < SELECTION_CHANGE_GRACE_MS;
        }
        return false;
    }

    /**
     * Bytecode hook target called BEFORE {@code LatinIme.j(Laaru;Lsgm;Ljava/lang/String;)V}.
     * Returns {@code true} to suppress stock live insertion (buffered Insert-on-Stop mode).
     */
    public static boolean beforeStandardLatinVoiceResult(Object latinImeObj, Object aaruObj, Object sgmObj, String tag) {
        try {
            if (aaruObj == null) return false;
            InputMethodService svc = resolveService(latinImeObj);
            Context ctx = svc != null ? appContextOf(svc) : resolveContext();
            if (ctx == null || !RamblerEnhancementsSettings.isStandardVoiceMode(ctx)) return false;

            lastVoiceEventUptimeMs = SystemClock.uptimeMillis();
            EditorInfo info = svc != null ? svc.getCurrentInputEditorInfo() : null;
            if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return false;

            Field listF = resolveFieldWithFallback(aaruObj.getClass(), RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD, List.class, true);
            if (listF == null || !(listF.get(aaruObj) instanceof List<?> items) || items.isEmpty()) return false;

            if (RamblerEnhancementsSettings.isStandardVoiceBufferedMode(ctx)) {
                if (!sessionActive) {
                    sessionActive = true;
                    sessionStartUptimeMs = lastVoiceEventUptimeMs;
                    sessionLayout3 = GboardRamblerScriptFix.currentLayout3();
                }
                if (sessionEditorInfo == null && info != null) sessionEditorInfo = info;
                synchronized (BUFFER_LOCK) {
                    for (Object tok : items) {
                        if (tok == null) continue;
                        Field textF = resolveFieldWithFallback(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD, CharSequence.class, true);
                        Object rawObj = textF != null ? textF.get(tok) : null;
                        String raw = rawObj == null ? "" : rawObj.toString();
                        if (raw.trim().isEmpty()) continue;
                        boolean isFinal = isTokenFinal(tok);
                        if (isFinal) {
                            String trimmedRaw = raw.trim();
                            if (bufferedFinals.isEmpty() || !bufferedFinals.get(bufferedFinals.size() - 1).trim().equals(trimmedRaw)) {
                                bufferedFinals.add(raw);
                            }
                            latestInterim = "";
                        } else {
                            latestInterim = raw;
                        }
                    }
                }
                return true;
            }

            // Live dictation mode (default): clean finalized tokens in-place for Bangla/Mixed keyboards.
            int layout3 = GboardRamblerScriptFix.currentLayout3();
            if (layout3 == 1 || layout3 == 2) {
                for (Object tok : items) {
                    if (tok == null || !isTokenFinal(tok)) continue;
                    Field textF = resolveFieldWithFallback(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD, String.class, false);
                    if (textF == null) textF = resolveFieldWithFallback(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD, CharSequence.class, true);
                    if (textF == null || !(textF.get(tok) instanceof String raw) || raw.trim().isEmpty()) continue;
                    String cleaned = cleanPreservingEdgeWhitespace(ctx, raw);
                    if (!cleaned.equals(raw)) {
                        try { textF.set(tok, cleaned); } catch (Throwable ignored) {}
                    }
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String cleanPreservingEdgeWhitespace(Context ctx, String raw) {
        int start = 0, end = raw.length();
        while (start < end && Character.isWhitespace(raw.charAt(start))) start++;
        while (end > start && Character.isWhitespace(raw.charAt(end - 1))) end--;
        if (start >= end) return raw;
        String core = raw.substring(start, end);
        String fx = GboardRamblerScriptFix.processVoice(ctx, core);
        if (fx == null || fx.isEmpty() || fx.equals(core)) return raw;
        return raw.substring(0, start) + fx + raw.substring(end);
    }

    private static boolean isTokenFinal(Object tok) {
        try {
            Field finalF = resolveFieldWithFallback(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD, boolean.class, false);
            if (finalF != null) return finalF.getBoolean(tok);
            Field partialF = resolveFieldWithFallback(tok.getClass(), RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD, boolean.class, false);
            return partialF == null || !partialF.getBoolean(tok);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Object createLanguageTag(String tag, ClassLoader cl) {
        try {
            Class<?> tagCls = RamblerReflect.classOrNull(RamblerDynamicConfig.LANGUAGE_TAG_CLASS, cl);
            if (tagCls == null) return null;
            Method factory = RamblerReflect.findMethod(tagCls, RamblerDynamicConfig.LANGUAGE_TAG_FACTORY_METHOD, String.class);
            if (factory == null) factory = RamblerReflect.findMethod(tagCls, "f", String.class);
            if (factory == null) factory = RamblerReflect.findMethod(tagCls, "g", String.class);
            return factory != null ? factory.invoke(null, tag) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String buildCombinedBufferedTextLocked() {
        StringBuilder sb = new StringBuilder();
        for (String chunk : bufferedFinals) appendJoined(sb, chunk);
        if (!latestInterim.trim().isEmpty()) {
            String last = bufferedFinals.isEmpty() ? "" : bufferedFinals.get(bufferedFinals.size() - 1).trim();
            String inter = latestInterim.trim();
            if (last.isEmpty() || (!last.equals(inter) && !last.endsWith(inter))) appendJoined(sb, latestInterim);
        }
        return sb.toString().trim();
    }

    private static void appendJoined(StringBuilder sb, String chunk) {
        if (chunk == null || chunk.isEmpty()) return;
        String piece = chunk;
        if (sb.length() == 0) piece = piece.replaceAll("^\\s+", "");
        if (piece.isEmpty()) return;
        if (sb.length() > 0 && !Character.isWhitespace(sb.charAt(sb.length() - 1)) && !Character.isWhitespace(piece.charAt(0))) {
            sb.append(' ');
        }
        sb.append(piece);
    }

    private static void clearBuffer() {
        synchronized (BUFFER_LOCK) {
            bufferedFinals.clear();
            latestInterim = "";
        }
    }

    private static InputMethodService resolveService(Object latinImeObj) {
        InputMethodService svc = serviceRef.get();
        if (svc == null) svc = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (svc == null) svc = RamblerAtMentionStripRuntime.getActiveService();
        if (svc == null && latinImeObj instanceof InputMethodService ims) svc = ims;
        return svc;
    }

    private static Context resolveContext() {
        InputMethodService svc = resolveService(null);
        return svc != null ? appContextOf(svc) : RamblerOfflineVoiceController.getActiveContext();
    }

    private static Context appContextOf(Context ctx) {
        if (ctx == null) return null;
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }

    private static Field resolveField(Class<?> cls, String name, Class<?> expectedType) {
        Field f = RamblerReflect.findField(cls, name);
        return (f != null && expectedType.isAssignableFrom(f.getType())) ? f : null;
    }

    private static Field resolveFieldWithFallback(Class<?> cls, String preferred, Class<?> expectedType, boolean publicFallback) {
        Field direct = resolveField(cls, preferred, expectedType);
        if (direct != null) return direct;
        if (publicFallback) for (Field f : cls.getFields()) if (expectedType.isAssignableFrom(f.getType())) return f;
        return null;
    }

    static boolean isSessionActiveForTesting() { return sessionActive; }
    static String peekBufferedTextForTesting() { synchronized (BUFFER_LOCK) { return buildCombinedBufferedTextLocked(); } }
    static void setSessionTimesForTesting(boolean active, long startMs, long lastEventMs, long lastCommitMs) {
        sessionActive = active;
        sessionStartUptimeMs = startMs;
        lastVoiceEventUptimeMs = lastEventMs;
        lastCommitUptimeMs = lastCommitMs;
    }
    static void resetForTesting() {
        sessionActive = false;
        sessionStartUptimeMs = lastVoiceEventUptimeMs = lastCommitUptimeMs = pendingStartUptimeMs = 0L;
        sessionLayout3 = 0;
        sessionEditorInfo = null;
        serviceRef = new WeakReference<>(null);
        clearBuffer();
    }
}
