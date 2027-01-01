/*
 * Client implementing RamblerOfflineVoiceController.OfflineSpeechBackend over :offline_voice IPC.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.*;
import android.os.*;
import android.util.Log;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Offline SpeechBackend & OfflineTranslatorBackend communicating with {@link RamblerOfflineInferenceService}. */
public final class RamblerOfflineVoiceBackendClient
        implements RamblerOfflineVoiceController.OfflineSpeechBackend, RamblerVoiceTranslateEngine.OfflineTranslatorBackend {
    private static final String TAG = "RamblerOfflineClient";
    private static final RamblerOfflineVoiceBackendClient INSTANCE = new RamblerOfflineVoiceBackendClient();
    private static final long BIND_TIMEOUT_MS = 5_000L, LLM_TIMEOUT_MS = 150_000L, PREWARM_CACHE_TTL_MS = 30_000L;
    private static final int MAX_VOCAB_PROMPT_CHARS = 400;

    private interface BinderCall<T> { T run(IBinder binder) throws RemoteException; }
    private interface LocalCall<T> { T run(); }

    private final Object bindLock = new Object(), fallbackLock = new Object();
    private final AtomicBoolean prewarmInFlight = new AtomicBoolean(false);
    private volatile String lastPrewarmedKey = "";
    private volatile long lastPrewarmedAtMs;
    private final AtomicInteger inFlightCalls = new AtomicInteger(0);
    private volatile Context boundAppContext;
    private volatile IBinder remoteBinder;
    private volatile ServiceConnection activeConnection;
    private volatile CountDownLatch bindLatch;
    private volatile RamblerOfflineInferenceService fallbackService;

    private RamblerOfflineVoiceBackendClient() {}
    public static RamblerOfflineVoiceBackendClient getInstance() { return INSTANCE; }

    private static final class ResolvedPackLang {
        final RamblerDirectAsrModelManager.ModelPackDescriptor pack;
        final String ipcLang;
        final boolean mixMode;
        ResolvedPackLang(RamblerDirectAsrModelManager.ModelPackDescriptor p, String l, boolean m) {
            pack = p; ipcLang = l; mixMode = m;
        }
    }

    private static ResolvedPackLang resolvePackAndIpcLang(Context app, String eng, String lang, boolean partial, int layout3) {
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.resolveInstalledPackFor(app, eng, lang);
        if (pack == null) return null;
        String rawEng = HexOfflineSettings.normalizeEngine(eng), normLang = HexOfflineSettings.normalizeLanguage(lang);
        boolean isBnFusionPack = RamblerOfflineModelCatalog.PACK_TINYASR_BN.equals(pack.id)
                || RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN_V2.equals(pack.id)
                || RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN.equals(pack.id);
        RamblerDirectAsrModelManager.ModelPackDescriptor enPack =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        // TinyASR bn.tzf writes spoken English loanwords in Bengali script (verified live on Android 15);
        // pair it (or legacy Zipformer Bangla) with Parakeet English when installed for real Latin-script Mix.
        boolean dualEnabled = !partial && isBnFusionPack
                && (HexOfflineSettings.ENGINE_AUTO.equals(rawEng)
                || HexOfflineSettings.ENGINE_TINYASR_BN.equals(rawEng)
                || HexOfflineSettings.ENGINE_ZIPFORMER_BN.equals(rawEng))
                && ("bn".equals(normLang) || normLang.startsWith("bn-") || ("auto".equals(normLang) && (layout3 == 1 || layout3 == 2)))
                && enPack != null && RamblerDirectAsrModelManager.isPackInstalled(app, enPack);
        boolean mixMode = layout3 == 2;
        if (dualEnabled) {
            return new ResolvedPackLang(pack,
                    mixMode ? RamblerBilingualFusionEngine.IPC_LANG_BN_MIX : RamblerBilingualFusionEngine.IPC_LANG_BN_DUAL,
                    mixMode);
        }
        // On English keyboard with Auto engine + Auto language setting, enable TinyASR Bangla fallback
        // so spoken Bangla returns accurate phonetic Banglish instead of garbled English words.
        boolean enAutoBn = !partial && layout3 == 3
                && RamblerOfflineModelCatalog.PACK_PARAKEET_FAST.equals(pack.id)
                && HexOfflineSettings.ENGINE_AUTO.equals(rawEng)
                && HexOfflineSettings.LANG_AUTO.equals(HexOfflineSettings.normalizeLanguage(HexOfflineSettings.snapshot(app).language))
                && RamblerOfflineNativeLoader.hasTinyAsrAsset(app)
                && isTinyAsrPairInstalled(app);
        return new ResolvedPackLang(pack, enAutoBn ? RamblerBilingualFusionEngine.IPC_LANG_EN_AUTO_BN : lang, mixMode);
    }

    private static boolean isTinyAsrPairInstalled(Context app) {
        RamblerDirectAsrModelManager.ModelPackDescriptor tiny =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN);
        RamblerDirectAsrModelManager.ModelPackDescriptor tvad =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_VAD);
        return tiny != null && tvad != null
                && RamblerDirectAsrModelManager.isPackInstalled(app, tiny)
                && RamblerDirectAsrModelManager.isPackInstalled(app, tvad);
    }

    public static void prewarmAsync(Context ctx) {
        if (ctx == null) return;
        Context app = appContextOf(ctx);
        if (!RamblerOfflineNativeLoader.isUserUnlockedSafely(app)) return;
        HexOfflineSettings.Snapshot cfg = HexOfflineSettings.snapshot(app);
        prewarmForSessionAsync(app, cfg.engine, cfg.language);
    }

    public static void prewarmForSessionAsync(Context ctx, String eng, String lang) {
        if (ctx == null) return;
        Context app = appContextOf(ctx);
        if (!RamblerOfflineNativeLoader.isUserUnlockedSafely(app)) return;
        IBinder ex = INSTANCE.remoteBinder;
        ResolvedPackLang resolved = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(app)
                ? resolvePackAndIpcLang(app, eng, lang, false, GboardRamblerScriptFix.currentLayout3()) : null;
        String key = resolved == null ? "" : (resolved.pack.id + "|" + resolved.ipcLang);
        boolean binderReady = ex != null && ex.isBinderAlive();
        long ageMs = SystemClock.uptimeMillis() - INSTANCE.lastPrewarmedAtMs;
        if (binderReady && (key.isEmpty() || (key.equals(INSTANCE.lastPrewarmedKey) && ageMs >= 0L && ageMs < PREWARM_CACHE_TTL_MS))) return;
        if (!INSTANCE.prewarmInFlight.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                IBinder b = INSTANCE.ensureBound(app);
                if (b != null && b.isBinderAlive() && resolved != null
                        && RamblerOfflineIpc.prewarmPack(b, resolved.pack.id, resolved.ipcLang)) {
                    INSTANCE.lastPrewarmedKey = key;
                    INSTANCE.lastPrewarmedAtMs = SystemClock.uptimeMillis();
                }
            } catch (Throwable ignored) {} finally { INSTANCE.prewarmInFlight.set(false); }
        }, "rambler-offline-prewarm");
        t.setDaemon(true); t.start();
    }

    @Override public boolean isReady(Context ctx, String engineId, String lang) {
        if (ctx == null || !RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) return false;
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, engineId, lang);
        if (pack == null) return false;
        if (RamblerOfflineModelCatalog.ENGINE_TYPE_TINYASR.equals(pack.engineType)) {
            if (!RamblerOfflineNativeLoader.hasTinyAsrAsset(ctx)) return false;
            RamblerDirectAsrModelManager.ModelPackDescriptor tvad = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_VAD);
            return tvad != null && RamblerDirectAsrModelManager.isPackInstalled(ctx, tvad);
        }
        return true;
    }

    @Override public String getMissingModelMessage(Context ctx, String engineId, String lang) {
        if (!RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx)) return "Offline native runtime assets missing in this APK build.";
        String eng = HexOfflineSettings.normalizeEngine(engineId), normLang = HexOfflineSettings.normalizeLanguage(lang);
        if (HexOfflineSettings.ENGINE_AUTO.equals(eng)) {
            if ("en".equals(normLang) || normLang.startsWith("en-")) return "Download Parakeet English (99.5 MB)";
            if ("bn".equals(normLang) || normLang.startsWith("bn-") || "auto".equals(normLang)) return "Download TinyASR Bangla (34.2 MB)";
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor rec = RamblerOfflineModelCatalog.recommendedPackFor(engineId, lang);
        return "Download " + (rec != null ? (rec.displayName + String.format(Locale.US, " (%.1f MB)", rec.sizeBytes / (1024.0 * 1024.0))) : "TinyASR Bangla (34.2 MB)");
    }

    @Override public String transcribePartial(Context ctx, short[] pcm16, int cnt, String eng, String lang) throws Exception {
        return transcribePartial(ctx, pcm16, cnt, eng, lang, buildVocabPrompt(ctx));
    }
    public String transcribePartial(Context ctx, short[] pcm16, int cnt, String eng, String lang, String prompt) throws Exception {
        return executeTranscription(ctx, pcm16, cnt, eng, lang, true, prompt, 0);
    }
    @Override public String transcribeFinal(Context ctx, short[] pcm16, int cnt, String eng, String lang) throws Exception {
        return transcribeFinal(ctx, pcm16, cnt, eng, lang, buildVocabPrompt(ctx));
    }
    public String transcribeFinal(Context ctx, short[] pcm16, int cnt, String eng, String lang, String prompt) throws Exception {
        return executeTranscription(ctx, pcm16, cnt, eng, lang, false, prompt, GboardRamblerScriptFix.currentLayout3());
    }
    @Override public String transcribeFinal(Context ctx, short[] pcm16, int cnt, String eng, String lang, int layout) throws Exception {
        return executeTranscription(ctx, pcm16, cnt, eng, lang, false, buildVocabPrompt(ctx), layout);
    }

    public String pingIsolatedService(Context ctx) throws Exception {
        IBinder b = ensureBound(ctx);
        if (b == null) {
            boolean ok = RamblerOfflineNativeLoader.ensureLoaded(ctx);
            String err = ok ? "" : RamblerOfflineNativeLoader.getLastError();
            return "{\"ok\":" + ok + ",\"nativeLoaded\":" + RamblerOfflineNativeLoader.isLoaded() + ",\"process\":\"in-process-fallback\",\"error\":\"" + err.replace("\"", "'") + "\"}";
        }
        return RamblerOfflineIpc.ping(b);
    }

    public void unloadIdleIfBound() {
        IBinder b = remoteBinder; if (b != null && b.isBinderAlive()) try { RamblerOfflineIpc.unloadIdle(b); } catch (Throwable ignored) {}
        RamblerOfflineInferenceService loc = fallbackService; if (loc != null) loc.unloadAllEngines();
    }

    public void unbindIfIdle() {
        if (inFlightCalls.get() > 0) return;
        unloadIdleIfBound();
        synchronized (bindLock) { if (inFlightCalls.get() == 0) resetBinderLocked(boundAppContext); }
    }

    public void abortActiveJob() {
        RamblerOfflineInferenceService loc = fallbackService; if (loc != null) try { loc.onAbort(); } catch (Throwable ignored) {}
        IBinder b = remoteBinder; if (b != null && b.isBinderAlive()) try { RamblerOfflineIpc.abort(b); } catch (Throwable ignored) {}
    }

    public static String generateLlm(Context ctx, String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) throws Exception {
        if (ctx == null || userPrompt == null || userPrompt.trim().isEmpty()) return "";
        if (packId == null || packId.trim().isEmpty()) throw new IllegalArgumentException("Offline LLM pack id is required.");
        Context app = appContextOf(ctx);
        String safePack = packId.trim(), safeSys = systemPrompt == null ? "" : systemPrompt;
        FutureTask<String> task = new FutureTask<>(() -> {
            INSTANCE.inFlightCalls.incrementAndGet();
            try {
                String out = INSTANCE.callWithBinderRetry(app,
                        b -> RamblerOfflineIpc.generateLlm(b, safePack, safeSys, userPrompt, maxTokens, temperature),
                        () -> INSTANCE.getFallbackService().generateLlm(app, safePack, safeSys, userPrompt, maxTokens, temperature));
                return out == null ? "" : out;
            } finally {
                INSTANCE.inFlightCalls.decrementAndGet();
            }
        });
        Thread worker = new Thread(task, "rambler-offline-llm");
        worker.setDaemon(true);
        worker.start();
        try {
            return task.get(LLM_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException timeout) {
            INSTANCE.abortActiveJob();
            task.cancel(true);
            throw new TimeoutException("Offline LLM generation timed out after " + (LLM_TIMEOUT_MS / 1000L) + "s");
        } catch (ExecutionException exec) {
            Throwable cause = exec.getCause();
            if (cause instanceof Exception ex) throw ex;
            throw new IllegalStateException(cause == null ? "Offline LLM error" : cause.getMessage(), cause);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            INSTANCE.abortActiveJob();
            task.cancel(true);
            throw ie;
        }
    }

    @Override public boolean isPairSupported(Context ctx, String src, String dst) {
        return ctx != null && RamblerDirectAsrModelManager.hasNativeRuntimeSupport(ctx) && !RamblerOfflineModelCatalog.resolveTranslationPlan(ctx, src, dst, null).isEmpty();
    }

    @Override public String translate(Context ctx, String text, String src, String dst) throws Exception {
        if (ctx == null || text == null || text.trim().isEmpty()) return "";
        Context app = appContextOf(ctx);
        List<RamblerOfflineModelCatalog.TranslationHop> plan = RamblerOfflineModelCatalog.resolveTranslationPlan(app, src, dst, text);
        if (plan.isEmpty()) throw new IllegalStateException("Offline NMT pack not installed for " + src + " -> " + dst);
        inFlightCalls.incrementAndGet();
        try {
            String cur = text.trim();
            for (RamblerOfflineModelCatalog.TranslationHop hop : plan) {
                String in = cur;
                cur = callWithBinderRetry(app, b -> RamblerOfflineIpc.translateOffline(b, hop.packId, in, hop.sourceLang, hop.targetLang),
                        () -> getFallbackService().translateWithFallback(app, hop.packId, in, hop.sourceLang, hop.targetLang));
                if (cur == null || cur.trim().isEmpty()) return "";
                cur = cur.trim();
            }
            return cur;
        } finally { inFlightCalls.decrementAndGet(); }
    }

    private String executeTranscription(Context ctx, short[] pcm16, int cnt, String eng, String lang, boolean partial, String prompt, int layout) throws Exception {
        if (ctx == null || pcm16 == null || cnt <= 0) return "";
        Context app = appContextOf(ctx);
        ResolvedPackLang resolved = resolvePackAndIpcLang(app, eng, lang, partial, layout);
        if (resolved == null) throw new IllegalStateException(getMissingModelMessage(app, eng, lang));
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = resolved.pack;
        if (partial && !RamblerOfflineModelCatalog.supportsStreamingPartials(pack)) return "";
        String safePrompt = RamblerHexWhisperEngine.sanitizePrompt(prompt);
        boolean mixMode = resolved.mixMode;
        String ipcLang = resolved.ipcLang;
        inFlightCalls.incrementAndGet();
        try {
            String raw = callWithBinderRetry(app, b -> transcribeViaBinder(b, pack.id, ipcLang, pcm16, cnt, partial, safePrompt),
                    () -> getFallbackService().transcribeBufferedShorts(app, pack.id, ipcLang, pcm16, cnt, partial, !partial, safePrompt));
            boolean usedDualFusion = false;
            if (raw != null && raw.startsWith(RamblerBilingualFusionEngine.DUAL_PAYLOAD_PREFIX)) {
                usedDualFusion = true;
                RamblerBilingualFusionEngine.TimedPair pair = RamblerBilingualFusionEngine.parseDualPayload(raw);
                if (pair == null) return "";
                if (RamblerBilingualFusionEngine.IPC_LANG_EN_AUTO_BN.equals(ipcLang)) {
                    return RamblerBilingualFusionEngine.fuseEnglishKeyboardAutoBangla(pair.bn, pair.en);
                }
                raw = RamblerBilingualFusionEngine.fuse(pair.bn, pair.en, mixMode);
            }
            boolean restoreMixed = mixMode && raw != null && (
                    (!usedDualFusion && RamblerOfflineModelCatalog.PACK_TINYASR_BN.equals(pack.id))
                    || (usedDualFusion && RamblerBilingualFusionEngine.containsLatinLetters(raw)));
            return restoreMixed ? GboardRamblerLoanSpell.restoreOfflineMixedLoans(raw) : raw;
        } finally { inFlightCalls.decrementAndGet(); }
    }

    private <T> T callWithBinderRetry(Context app, BinderCall<T> remoteCall, LocalCall<T> localCall) throws RemoteException {
        IBinder b = ensureBound(app);
        if (b == null) return localCall.run();
        try { return remoteCall.run(b); }
        catch (DeadObjectException dead) {
            synchronized (bindLock) { if (remoteBinder == b) resetBinderLocked(app); }
            IBinder rb = ensureBound(app);
            return rb != null ? remoteCall.run(rb) : localCall.run();
        }
    }

    private static String transcribeViaBinder(IBinder b, String packId, String lang, short[] pcm16, int cnt, boolean partial, String prompt) throws RemoteException {
        String sid = UUID.randomUUID().toString();
        RamblerOfflineIpc.beginAudio(b, sid);
        try {
            for (int off = 0; off < cnt; off += RamblerOfflineIpc.MAX_SHORTS_PER_CHUNK) {
                RamblerOfflineIpc.appendAudioShorts(b, sid, pcm16, off, Math.min(RamblerOfflineIpc.MAX_SHORTS_PER_CHUNK, cnt - off));
            }
            return RamblerOfflineIpc.transcribe(b, sid, packId, lang, partial, !partial, prompt);
        } finally { try { RamblerOfflineIpc.endAudio(b, sid); } catch (Throwable ignored) {} }
    }

    static String buildVocabPrompt(Context ctx) {
        if (ctx == null) return "";
        try {
            HexVocabularyStore.VocabSnapshot vocab = HexVocabularyStore.snapshot(ctx);
            if (vocab == null || vocab.words.isEmpty()) return "";
            StringBuilder sb = new StringBuilder();
            for (String w : vocab.words) {
                if (w == null) continue;
                String clean = w.replace('\r', ' ').replace('\n', ' ').trim();
                if (clean.isEmpty()) continue;
                if (sb.length() + (sb.length() > 0 ? 2 : 0) + clean.length() > MAX_VOCAB_PROMPT_CHARS) break;
                if (sb.length() > 0) sb.append(", ");
                sb.append(clean);
            }
            return sb.toString();
        } catch (Throwable ignored) { return ""; }
    }

    IBinder ensureBound(Context ctx) {
        if (ctx == null) return null;
        IBinder cur = remoteBinder; if (cur != null && cur.isBinderAlive()) return cur;
        Context app = appContextOf(ctx); boundAppContext = app;
        CountDownLatch latchToAwait;
        synchronized (bindLock) {
            cur = remoteBinder; if (cur != null && cur.isBinderAlive()) return cur;
            if (bindLatch == null || bindLatch.getCount() == 0) {
                unbindQuietlyLocked(app); remoteBinder = null;
                CountDownLatch nl = bindLatch = new CountDownLatch(1);
                ServiceConnection conn = new ServiceConnection() {
                    @Override public void onServiceConnected(ComponentName n, IBinder s) { synchronized (bindLock) { if (activeConnection == this) remoteBinder = s; } nl.countDown(); }
                    @Override public void onServiceDisconnected(ComponentName n) { synchronized (bindLock) { if (activeConnection == this) remoteBinder = null; } nl.countDown(); }
                    @Override public void onBindingDied(ComponentName n) { clearDeadConn(this, nl, app); }
                    @Override public void onNullBinding(ComponentName n) { clearDeadConn(this, nl, app); }
                };
                activeConnection = conn;
                boolean bound = false;
                try { bound = app.bindService(new Intent(app, RamblerOfflineInferenceService.class), conn, Context.BIND_AUTO_CREATE); } catch (Throwable ignored) {}
                if (!bound) { unbindQuietlyLocked(app); bindLatch = null; nl.countDown(); return null; }
            }
            latchToAwait = bindLatch;
        }
        IBinder imm = remoteBinder; if (imm != null && imm.isBinderAlive()) return imm;
        if (Looper.getMainLooper() == Looper.myLooper()) { Log.w(TAG, "ensureBound called on main thread before :offline_voice connected; skipping await"); return null; }
        boolean done = false;
        try { done = latchToAwait.await(BIND_TIMEOUT_MS, TimeUnit.MILLISECONDS); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        IBinder res = remoteBinder; if (res != null && res.isBinderAlive()) return res;
        if (!done) {
            synchronized (bindLock) {
                if (bindLatch == latchToAwait && (remoteBinder == null || !remoteBinder.isBinderAlive())) { remoteBinder = null; bindLatch = null; unbindQuietlyLocked(app); }
            }
            latchToAwait.countDown();
        }
        return null;
    }

    private void clearDeadConn(ServiceConnection conn, CountDownLatch expected, Context app) {
        synchronized (bindLock) {
            if (activeConnection == conn) { remoteBinder = null; if (bindLatch == expected) bindLatch = null; unbindQuietlyLocked(app); }
        }
        expected.countDown();
    }

    private RamblerOfflineInferenceService getFallbackService() {
        RamblerOfflineInferenceService cur = fallbackService;
        if (cur == null) synchronized (fallbackLock) { if ((cur = fallbackService) == null) fallbackService = cur = new RamblerOfflineInferenceService(); }
        return cur;
    }

    private void resetBinderLocked(Context app) {
        remoteBinder = null; CountDownLatch prev = bindLatch; bindLatch = null;
        if (prev != null) prev.countDown();
        unbindQuietlyLocked(app);
    }

    private void unbindQuietlyLocked(Context ctx) {
        ServiceConnection c = activeConnection; activeConnection = null;
        if (c != null && ctx != null) try { ctx.unbindService(c); } catch (Throwable ignored) {}
    }

    private static Context appContextOf(Context ctx) { Context a = ctx.getApplicationContext(); return a != null ? a : ctx; }

    void resetBindingForTesting(Context ctx) {
        prewarmInFlight.set(false); lastPrewarmedKey = "";
        synchronized (bindLock) { resetBinderLocked(ctx != null ? ctx : boundAppContext); boundAppContext = null; }
        synchronized (fallbackLock) { if (fallbackService != null) { fallbackService.unloadAllEngines(); fallbackService = null; } }
    }

    RamblerOfflineInferenceService peekFallbackServiceForTesting() { return fallbackService; }
}
