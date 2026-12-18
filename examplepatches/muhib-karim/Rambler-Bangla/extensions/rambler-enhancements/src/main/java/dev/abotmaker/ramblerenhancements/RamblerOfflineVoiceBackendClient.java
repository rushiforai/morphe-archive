/*
 * Client implementing RamblerOfflineVoiceController.OfflineSpeechBackend over :offline_voice IPC.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Default {@link RamblerOfflineVoiceController.OfflineSpeechBackend} and
 * {@link RamblerVoiceTranslateEngine.OfflineTranslatorBackend} communicating with
 * {@link RamblerOfflineInferenceService} in the isolated {@code :offline_voice} process.
 */
public final class RamblerOfflineVoiceBackendClient
        implements RamblerOfflineVoiceController.OfflineSpeechBackend,
        RamblerVoiceTranslateEngine.OfflineTranslatorBackend {
    private static final String TAG = "RamblerOfflineClient";
    private static final RamblerOfflineVoiceBackendClient INSTANCE = new RamblerOfflineVoiceBackendClient();
    private static final long BIND_TIMEOUT_MS = 5_000L;
    private static final int MAX_VOCAB_PROMPT_CHARS = 400;

    private final Object bindLock = new Object();
    private final Object fallbackLock = new Object();
    private final AtomicBoolean prewarmInFlight = new AtomicBoolean(false);
    private final AtomicInteger inFlightCalls = new AtomicInteger(0);
    private volatile Context boundAppContext;
    private volatile IBinder remoteBinder;
    private volatile ServiceConnection activeConnection;
    private volatile CountDownLatch bindLatch;
    private volatile RamblerOfflineInferenceService fallbackService;

    private RamblerOfflineVoiceBackendClient() {}

    public static RamblerOfflineVoiceBackendClient getInstance() {
        return INSTANCE;
    }

    public static void prewarmAsync(Context ctx) {
        if (ctx == null) return;
        Context appCtx = appContextOf(ctx);
        if (!RamblerOfflineNativeLoader.isUserUnlockedSafely(appCtx)) return;
        IBinder existing = INSTANCE.remoteBinder;
        if (existing != null && existing.isBinderAlive()) return;
        if (!INSTANCE.prewarmInFlight.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                INSTANCE.ensureBound(appCtx);
            } catch (Throwable ignored) {
            } finally {
                INSTANCE.prewarmInFlight.set(false);
            }
        }, "rambler-offline-prewarm");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public boolean isReady(Context ctx, String engineId, String languageCode) {
        if (ctx == null) return false;
        if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) {
            return false;
        }
        return RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, engineId, languageCode) != null;
    }

    @Override
    public String getMissingModelMessage(Context ctx, String engineId, String languageCode) {
        if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) {
            return "Offline native runtime assets missing in this APK build.";
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor rec =
                RamblerOfflineModelCatalog.recommendedPackFor(engineId, languageCode);
        String name = rec != null ? rec.displayName : "Shobdo / Whisper";
        return "Download " + name + " in Offline Studio to start offline dictation.";
    }

    @Override
    public String transcribePartial(
            Context ctx, short[] pcm16, int count, String engineId, String languageCode) throws Exception {
        return transcribePartial(ctx, pcm16, count, engineId, languageCode, buildVocabPrompt(ctx));
    }

    public String transcribePartial(
            Context ctx, short[] pcm16, int count, String engineId, String languageCode, String vocabPrompt)
            throws Exception {
        return executeTranscription(ctx, pcm16, count, engineId, languageCode, true, vocabPrompt);
    }

    @Override
    public String transcribeFinal(
            Context ctx, short[] pcm16, int count, String engineId, String languageCode) throws Exception {
        return transcribeFinal(ctx, pcm16, count, engineId, languageCode, buildVocabPrompt(ctx));
    }

    public String transcribeFinal(
            Context ctx, short[] pcm16, int count, String engineId, String languageCode, String vocabPrompt)
            throws Exception {
        return executeTranscription(ctx, pcm16, count, engineId, languageCode, false, vocabPrompt);
    }

    public String pingIsolatedService(Context ctx) throws Exception {
        IBinder binder = ensureBound(ctx);
        if (binder == null) {
            boolean ok = RamblerOfflineNativeLoader.ensureLoaded(ctx);
            String err = ok ? "" : RamblerOfflineNativeLoader.getLastError();
            return "{\"ok\":" + ok + ",\"nativeLoaded\":" + RamblerOfflineNativeLoader.isLoaded()
                    + ",\"process\":\"in-process-fallback\",\"error\":\"" + err.replace("\"", "'") + "\"}";
        }
        return RamblerOfflineIpc.ping(binder);
    }

    public void unloadIdleIfBound() {
        IBinder binder = remoteBinder;
        if (binder != null && binder.isBinderAlive()) {
            try { RamblerOfflineIpc.unloadIdle(binder); } catch (Throwable ignored) {}
        }
        RamblerOfflineInferenceService local = fallbackService;
        if (local != null) {
            local.unloadAllEngines();
        }
    }

    /** Unloads cached engines and releases the isolated service binding when no calls are active. */
    public void unbindIfIdle() {
        if (inFlightCalls.get() > 0) return;
        unloadIdleIfBound();
        synchronized (bindLock) {
            if (inFlightCalls.get() > 0) return;
            CountDownLatch prevLatch = bindLatch;
            bindLatch = null;
            if (prevLatch != null) {
                prevLatch.countDown();
            }
            remoteBinder = null;
            unbindQuietlyLocked(boundAppContext);
        }
    }

    /** Requests immediate cancellation of any active native transcription job without blocking. */
    public void abortActiveJob() {
        RamblerOfflineInferenceService local = fallbackService;
        if (local != null) {
            try { local.onAbort(); } catch (Throwable ignored) {}
        }
        IBinder binder = remoteBinder;
        if (binder != null && binder.isBinderAlive()) {
            try { RamblerOfflineIpc.abort(binder); } catch (Throwable ignored) {}
        }
    }

    @Override
    public boolean isPairSupported(Context ctx, String sourceLang, String targetLang) {
        if (ctx == null || !RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) {
            return false;
        }
        return !RamblerOfflineModelCatalog.resolveTranslationPlan(ctx, sourceLang, targetLang, null).isEmpty();
    }

    @Override
    public String translate(Context ctx, String text, String sourceLang, String targetLang) throws Exception {
        if (ctx == null || text == null || text.trim().isEmpty()) return "";
        Context appCtx = appContextOf(ctx);
        List<RamblerOfflineModelCatalog.TranslationHop> plan =
                RamblerOfflineModelCatalog.resolveTranslationPlan(appCtx, sourceLang, targetLang, text);
        if (plan.isEmpty()) {
            throw new IllegalStateException("Offline NMT pack not installed for " + sourceLang + " -> " + targetLang);
        }
        inFlightCalls.incrementAndGet();
        try {
            IBinder binder = ensureBound(appCtx);
            String current = text.trim();
            for (int i = 0; i < plan.size(); i++) {
                RamblerOfflineModelCatalog.TranslationHop hop = plan.get(i);
                if (binder == null) {
                    current = getFallbackService().translateWithFallback(
                            appCtx, hop.packId, current, hop.sourceLang, hop.targetLang);
                } else {
                    try {
                        current = RamblerOfflineIpc.translateOffline(
                                binder, hop.packId, current, hop.sourceLang, hop.targetLang);
                    } catch (DeadObjectException dead) {
                        invalidateDeadBinder(appCtx, binder);
                        binder = ensureBound(appCtx);
                        if (binder != null) {
                            current = RamblerOfflineIpc.translateOffline(
                                    binder, hop.packId, current, hop.sourceLang, hop.targetLang);
                        } else {
                            current = getFallbackService().translateWithFallback(
                                    appCtx, hop.packId, current, hop.sourceLang, hop.targetLang);
                        }
                    }
                }
                if (current == null || current.trim().isEmpty()) {
                    return "";
                }
                current = current.trim();
            }
            return current;
        } finally {
            inFlightCalls.decrementAndGet();
        }
    }

    private String executeTranscription(
            Context ctx, short[] pcm16, int count, String engineId, String languageCode,
            boolean isPartial, String vocabPrompt) throws Exception {
        if (ctx == null || pcm16 == null || count <= 0) return "";
        Context appCtx = appContextOf(ctx);
        RamblerDirectAsrModelManager.ModelPackDescriptor pack =
                RamblerOfflineModelCatalog.resolveInstalledPackFor(appCtx, engineId, languageCode);
        if (pack == null) {
            throw new IllegalStateException(getMissingModelMessage(appCtx, engineId, languageCode));
        }
        String safePrompt = RamblerHexWhisperEngine.sanitizePrompt(vocabPrompt);

        inFlightCalls.incrementAndGet();
        try {
            IBinder binder = ensureBound(appCtx);
            if (binder == null) {
                return getFallbackService().transcribeBufferedShorts(
                        appCtx, pack.id, languageCode, pcm16, count, isPartial, !isPartial, safePrompt);
            }

            try {
                return transcribeViaBinder(binder, pack.id, languageCode, pcm16, count, isPartial, safePrompt);
            } catch (DeadObjectException dead) {
                invalidateDeadBinder(appCtx, binder);
                IBinder rebound = ensureBound(appCtx);
                if (rebound != null) {
                    return transcribeViaBinder(rebound, pack.id, languageCode, pcm16, count, isPartial, safePrompt);
                }
                return getFallbackService().transcribeBufferedShorts(
                        appCtx, pack.id, languageCode, pcm16, count, isPartial, !isPartial, safePrompt);
            }
        } finally {
            inFlightCalls.decrementAndGet();
        }
    }

    private static String transcribeViaBinder(
            IBinder binder, String packId, String languageCode, short[] pcm16, int count,
            boolean isPartial, String vocabPrompt) throws RemoteException {
        String sid = UUID.randomUUID().toString();
        RamblerOfflineIpc.beginAudio(binder, sid);
        try {
            int offset = 0;
            while (offset < count) {
                int chunk = Math.min(RamblerOfflineIpc.MAX_SHORTS_PER_CHUNK, count - offset);
                RamblerOfflineIpc.appendAudioShorts(binder, sid, pcm16, offset, chunk);
                offset += chunk;
            }
            return RamblerOfflineIpc.transcribe(
                    binder, sid, packId, languageCode, isPartial, !isPartial, vocabPrompt);
        } finally {
            try { RamblerOfflineIpc.endAudio(binder, sid); } catch (Throwable ignored) {}
        }
    }

    static String buildVocabPrompt(Context ctx) {
        if (ctx == null) return "";
        try {
            HexVocabularyStore.VocabSnapshot vocab = HexVocabularyStore.snapshot(ctx);
            if (vocab == null || vocab.words.isEmpty()) return "";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < vocab.words.size(); i++) {
                String w = vocab.words.get(i);
                if (w == null) continue;
                String clean = w.replace('\r', ' ').replace('\n', ' ').trim();
                if (clean.isEmpty()) continue;
                int extra = (sb.length() > 0 ? 2 : 0) + clean.length();
                if (sb.length() + extra > MAX_VOCAB_PROMPT_CHARS) break;
                if (sb.length() > 0) sb.append(", ");
                sb.append(clean);
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    IBinder ensureBound(Context ctx) {
        if (ctx == null) return null;
        IBinder current = remoteBinder;
        if (current != null && current.isBinderAlive()) {
            return current;
        }
        Context appCtx = appContextOf(ctx);
        boundAppContext = appCtx;
        CountDownLatch latchToAwait;
        synchronized (bindLock) {
            current = remoteBinder;
            if (current != null && current.isBinderAlive()) {
                return current;
            }
            if (bindLatch == null || bindLatch.getCount() == 0) {
                unbindQuietlyLocked(appCtx);
                remoteBinder = null;
                final CountDownLatch newLatch = new CountDownLatch(1);
                bindLatch = newLatch;
                Intent intent = new Intent(appCtx, RamblerOfflineInferenceService.class);
                ServiceConnection conn = new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        synchronized (bindLock) {
                            if (activeConnection == this) {
                                remoteBinder = service;
                            }
                        }
                        newLatch.countDown();
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        synchronized (bindLock) {
                            if (activeConnection == this) {
                                remoteBinder = null;
                            }
                        }
                        newLatch.countDown();
                    }

                    @Override
                    public void onBindingDied(ComponentName name) {
                        synchronized (bindLock) {
                            if (activeConnection == this) {
                                remoteBinder = null;
                                if (bindLatch == newLatch) bindLatch = null;
                                unbindQuietlyLocked(appCtx);
                            }
                        }
                        newLatch.countDown();
                    }

                    @Override
                    public void onNullBinding(ComponentName name) {
                        synchronized (bindLock) {
                            if (activeConnection == this) {
                                remoteBinder = null;
                                if (bindLatch == newLatch) bindLatch = null;
                                unbindQuietlyLocked(appCtx);
                            }
                        }
                        newLatch.countDown();
                    }
                };
                activeConnection = conn;
                boolean bound = false;
                try {
                    bound = appCtx.bindService(intent, conn, Context.BIND_AUTO_CREATE);
                } catch (Throwable ignored) {
                    bound = false;
                }
                if (!bound) {
                    unbindQuietlyLocked(appCtx);
                    bindLatch = null;
                    newLatch.countDown();
                    return null;
                }
            }
            latchToAwait = bindLatch;
        }
        IBinder immediate = remoteBinder;
        if (immediate != null && immediate.isBinderAlive()) {
            return immediate;
        }
        if (Looper.getMainLooper() == Looper.myLooper()) {
            Log.w(TAG, "ensureBound called on main thread before :offline_voice connected; skipping await");
            return null;
        }
        boolean completed = false;
        try {
            completed = latchToAwait.await(BIND_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
        IBinder resolved = remoteBinder;
        if (resolved != null && resolved.isBinderAlive()) {
            return resolved;
        }
        if (!completed) {
            synchronized (bindLock) {
                if (bindLatch == latchToAwait && (remoteBinder == null || !remoteBinder.isBinderAlive())) {
                    remoteBinder = null;
                    bindLatch = null;
                    unbindQuietlyLocked(appCtx);
                }
            }
            latchToAwait.countDown();
        }
        return null;
    }

    private RamblerOfflineInferenceService getFallbackService() {
        RamblerOfflineInferenceService cur = fallbackService;
        if (cur == null) {
            synchronized (fallbackLock) {
                cur = fallbackService;
                if (cur == null) {
                    cur = new RamblerOfflineInferenceService();
                    fallbackService = cur;
                }
            }
        }
        return cur;
    }

    private void invalidateDeadBinder(Context appCtx, IBinder deadBinder) {
        synchronized (bindLock) {
            if (remoteBinder == deadBinder) {
                remoteBinder = null;
                CountDownLatch prev = bindLatch;
                bindLatch = null;
                if (prev != null) prev.countDown();
                unbindQuietlyLocked(appCtx);
            }
        }
    }

    private void unbindQuietlyLocked(Context ctx) {
        ServiceConnection conn = activeConnection;
        activeConnection = null;
        if (conn != null && ctx != null) {
            try { ctx.unbindService(conn); } catch (Throwable ignored) {}
        }
    }

    private static Context appContextOf(Context ctx) {
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }

    void resetBindingForTesting(Context ctx) {
        prewarmInFlight.set(false);
        synchronized (bindLock) {
            remoteBinder = null;
            CountDownLatch prev = bindLatch;
            bindLatch = null;
            if (prev != null) prev.countDown();
            unbindQuietlyLocked(ctx != null ? ctx : boundAppContext);
            boundAppContext = null;
        }
        synchronized (fallbackLock) {
            if (fallbackService != null) {
                fallbackService.unloadAllEngines();
                fallbackService = null;
            }
        }
    }

    RamblerOfflineInferenceService peekFallbackServiceForTesting() {
        return fallbackService;
    }
}
