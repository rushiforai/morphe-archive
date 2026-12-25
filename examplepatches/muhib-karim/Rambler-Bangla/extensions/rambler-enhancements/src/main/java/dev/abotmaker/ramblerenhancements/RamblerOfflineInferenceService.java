/*
 * Isolated :offline_voice process Service hosting ORT / sherpa-onnx / Hex Whisper / Shobdo sessions.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Service;
import android.content.*;
import android.os.*;
import org.json.JSONObject;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Bound Service running in {@code :offline_voice} so native ASR/NMT memory stays isolated from the IME. */
public final class RamblerOfflineInferenceService extends Service implements RamblerOfflineIpc.ServiceHandler {
    public interface OfflineTranslateDelegate {
        String translate(Context ctx, String packId, String text, String sourceLang, String targetLang) throws Exception;
    }

    private static final int MAX_AUDIO_BYTES_PER_SESSION = 600 * 16_000 * 2, MAX_CONCURRENT_AUDIO_SESSIONS = 16;
    private static final long STALE_AUDIO_SESSION_MS = 180_000L, IDLE_UNLOAD_DELAY_MS = 90_000L;

    private static final class AudioSessionBuffer {
        final ByteArrayOutputStream stream = new ByteArrayOutputStream(32_000);
        volatile long updatedAtMs = System.currentTimeMillis();
    }

    private static volatile OfflineTranslateDelegate translateDelegate;
    private static final ExecutorService DUAL_ASR_POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-dual-asr"); t.setDaemon(true); return t;
    });
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable idleUnloadRunnable = this::unloadAllEngines;
    private final Object engineLock = new Object();
    private final AtomicInteger activeCalls = new AtomicInteger(0);
    private final AtomicLong abortEpoch = new AtomicLong(0L), partialEpoch = new AtomicLong(0L);
    private final ConcurrentHashMap<String, AudioSessionBuffer> audioBuffers = new ConcurrentHashMap<>();

    private String cachedPackId = "", cachedSecondaryPackId = "", cachedLanguage = "", loadedVadStamp = "", cachedNmtPackId = "", cachedLlmPackId = "";
    private RamblerShobdoEarEngine earEngine;
    private RamblerSherpaAsrEngine sherpaEngine, secondarySherpaEngine;
    private volatile RamblerHexWhisperEngine hexWhisperEngine;
    private RamblerOnnxNmtEngine nmtEngine;
    private volatile RamblerBanglaLlmEngine llmEngine;
    private Binder serverBinder;

    public static void setTranslateDelegate(OfflineTranslateDelegate delegate) { translateDelegate = delegate; }

    @Override public void onCreate() { super.onCreate(); serverBinder = RamblerOfflineIpc.createServerBinder(this); }
    @Override public IBinder onBind(Intent intent) { return serverBinder; }
    @Override public boolean onUnbind(Intent intent) { onAbort(); audioBuffers.clear(); unloadAllEngines(); return super.onUnbind(intent); }
    @Override public void onTrimMemory(int level) { super.onTrimMemory(level); if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) unloadAllEngines(); }
    @Override public void onDestroy() { onAbort(); mainHandler.removeCallbacks(idleUnloadRunnable); audioBuffers.clear(); unloadAllEngines(); super.onDestroy(); }

    @Override public String onPing() {
        boolean ok = RamblerOfflineNativeLoader.ensureLoaded(this);
        String ortVer = ok ? RamblerOrtBridge.getOrtVersion(this) : "", err = ok ? "" : RamblerOfflineNativeLoader.getLastError();
        try {
            return new JSONObject().put("ok", ok).put("nativeLoaded", RamblerOfflineNativeLoader.isLoaded())
                    .put("hexSpeechLoaded", RamblerOfflineNativeLoader.isHexSpeechLoaded())
                    .put("hexLlmLoaded", RamblerOfflineNativeLoader.isHexLlmLoaded())
                    .put("hexLlmAvailable", RamblerOfflineNativeLoader.hasHexLlmAsset(this))
                    .put("ortVersion", ortVer).put("error", err).put("process", ":offline_voice").toString();
        } catch (Throwable jsonErr) { return "{\"ok\":" + ok + "}"; }
    }

    @Override public void onBeginAudio(String sid) {
        if (sid == null || sid.isEmpty()) return;
        pruneStaleAudioSessions(); audioBuffers.put(sid, new AudioSessionBuffer());
    }

    @Override public void onAppendAudio(String sid, byte[] pcm16Le) {
        if (sid == null || pcm16Le == null || pcm16Le.length == 0) return;
        AudioSessionBuffer buf = audioBuffers.computeIfAbsent(sid, k -> new AudioSessionBuffer());
        buf.updatedAtMs = System.currentTimeMillis();
        synchronized (buf.stream) { int rem = MAX_AUDIO_BYTES_PER_SESSION - buf.stream.size(); if (rem > 0) buf.stream.write(pcm16Le, 0, Math.min(rem, pcm16Le.length)); }
    }

    @Override public String onTranscribe(String sid, String packId, String lang, boolean partial, boolean useVad) {
        return onTranscribe(sid, packId, lang, partial, useVad, "");
    }
    @Override public String onTranscribe(String sid, String packId, String lang, boolean partial, boolean useVad, String prompt) {
        AudioSessionBuffer buf = sid == null ? null : audioBuffers.get(sid); if (buf == null) return "";
        byte[] raw; synchronized (buf.stream) { raw = buf.stream.toByteArray(); }
        short[] samples = RamblerOfflineIpc.littleEndianBytesToShorts(raw);
        return transcribeBufferedShorts(this, packId, lang, samples, samples.length, partial, useVad, prompt);
    }

    @Override public void onEndAudio(String sid) { if (sid != null) audioBuffers.remove(sid); }
    @Override public void onAbort() {
        abortEpoch.incrementAndGet();
        RamblerHexWhisperEngine hw = hexWhisperEngine;
        if (hw != null) hw.abortActiveJob();
        RamblerHexWhisperEngine.abortActive();
        RamblerBanglaLlmEngine llm = llmEngine;
        if (llm != null) llm.abortActive();
    }
    @Override public void onUnloadIdle() { unloadAllEngines(); }
    @Override public String onTranslateOffline(String packId, String text, String src, String dst) { return translateWithFallback(this, packId, text, src, dst); }
    @Override public String onLlmGenerate(String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) {
        return generateLlm(this, packId, systemPrompt, userPrompt, maxTokens, temperature);
    }
    @Override public void onPrewarmPack(String packId, String lang) { onPrewarmPackConfirmed(packId, lang); }
    @Override public boolean onPrewarmPackConfirmed(String packId, String lang) {
        if (packId == null || packId.trim().isEmpty()) return false;
        beginActiveCall();
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId.trim());
            if (pack == null || !RamblerDirectAsrModelManager.isPackInstalled(this, pack)) return false;
            File packDir = requirePackDir(this, pack.id, "Offline model directory missing: ");
            boolean isEar = RamblerOfflineModelCatalog.ENGINE_TYPE_SHOBDO_EAR.equals(pack.engineType),
                    isHex = RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_WHISPER.equals(pack.engineType);
            if (isHex) {
                if (!RamblerOfflineNativeLoader.ensureHexSpeechLoaded(this)) return false;
            } else if (!RamblerOfflineNativeLoader.ensureLoaded(this)) return false;
            synchronized (engineLock) {
                closeLlmLocked();
                String langKey = lang == null ? "" : lang.trim();
                File vadFile = isEar ? null : resolveInstalledSileroVad(this);
                String vadStamp = isEar ? "" : computeVadStamp(vadFile);
                boolean hasEng = isEar ? (earEngine != null) : (isHex ? (hexWhisperEngine != null) : (sherpaEngine != null));
                boolean langChanged = sherpaEngine != null && !langKey.equals(cachedLanguage)
                        && (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER.equals(pack.engineType)
                        || RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_SENSEVOICE.equals(pack.engineType));
                if (!pack.id.equals(cachedPackId) || !hasEng || (!isEar && hasEng && !vadStamp.equals(loadedVadStamp)) || langChanged) {
                    closeEnginesLocked();
                    if (isEar) earEngine = RamblerShobdoEarEngine.open(this, packDir, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    else if (isHex) { hexWhisperEngine = RamblerHexWhisperEngine.open(this, pack, packDir, vadFile); loadedVadStamp = vadStamp; }
                    else { sherpaEngine = RamblerSherpaAsrEngine.open(this, pack, packDir, vadFile, langKey); loadedVadStamp = vadStamp; }
                    cachedPackId = pack.id; cachedLanguage = langKey;
                }
                if (sherpaEngine != null && (RamblerBilingualFusionEngine.IPC_LANG_BN_MIX.equals(langKey)
                        || RamblerBilingualFusionEngine.IPC_LANG_BN_DUAL.equals(langKey))) {
                    ensureSecondaryParakeetLocked(this, vadFile, vadStamp);
                }
                return isEar ? (earEngine != null) : (isHex ? (hexWhisperEngine != null) : (sherpaEngine != null));
            }
        } catch (Throwable ignored) {
            return false;
        } finally { endActiveCall(); }
    }

    private void ensureSecondaryParakeetLocked(Context safeCtx, File vadFile, String vadStamp) {
        RamblerDirectAsrModelManager.ModelPackDescriptor enPack =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        if (enPack == null || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, enPack)) return;
        File enDir = requirePackDir(safeCtx, enPack.id, "Offline secondary model directory missing: ");
        if (secondarySherpaEngine == null || !enPack.id.equals(cachedSecondaryPackId) || !vadStamp.equals(loadedVadStamp)) {
            RamblerIo.closeQuietly(secondarySherpaEngine); secondarySherpaEngine = null;
            int dualThreads = Math.max(2, RamblerSherpaAsrEngine.resolvePerformanceThreads() / 2);
            secondarySherpaEngine = RamblerSherpaAsrEngine.open(safeCtx, enPack, enDir, vadFile, "en", dualThreads);
            cachedSecondaryPackId = enPack.id;
        }
    }

    String generateLlm(Context ctx, String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) {
        if (userPrompt == null || userPrompt.trim().isEmpty()) return "";
        Context safeCtx = ctx != null ? ctx : this;
        long startEpoch = abortEpoch.get();
        beginActiveCall();
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId);
            if (pack == null || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, pack)) {
                throw new IllegalStateException("Offline LLM pack not installed: " + packId);
            }
            File packDir = requirePackDir(safeCtx, pack.id, "Offline LLM directory missing: ");
            if (!RamblerOfflineNativeLoader.ensureHexLlmLoaded(safeCtx)) {
                throw new IllegalStateException("HexLLM native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
            }
            if (abortEpoch.get() != startEpoch) return "";
            synchronized (engineLock) {
                if (abortEpoch.get() != startEpoch) return "";
                if (llmEngine == null || !pack.id.equals(cachedLlmPackId)) {
                    closeAsrAndNmtLocked();
                    closeLlmLocked();
                    llmEngine = RamblerBanglaLlmEngine.open(safeCtx, packDir, pack, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    cachedLlmPackId = pack.id;
                }
                if (abortEpoch.get() != startEpoch) return "";
                return llmEngine.generate(systemPrompt, userPrompt, maxTokens, temperature);
            }
        } catch (RuntimeException re) { throw re; } catch (Exception err) { throw new IllegalStateException(err.getMessage(), err); }
        finally { endActiveCall(); }
    }

    String translateWithFallback(Context ctx, String packId, String text, String src, String dst) {
        Context safeCtx = ctx != null ? ctx : this; OfflineTranslateDelegate del = translateDelegate;
        if (del != null) {
            try { return del.translate(safeCtx, packId, text, src, dst); }
            catch (RuntimeException re) { throw re; } catch (Exception err) { throw new IllegalStateException(err.getMessage(), err); }
        }
        return translateWithOnnxNmt(safeCtx, packId, text, src, dst);
    }

    String translateWithOnnxNmt(Context ctx, String packId, String text, String src, String dst) {
        if (text == null || text.trim().isEmpty()) return "";
        Context safeCtx = ctx != null ? ctx : this; beginActiveCall();
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId);
            if (pack == null || !RamblerOfflineModelCatalog.ENGINE_TYPE_ONNX_NMT.equals(pack.engineType)
                    || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, pack)) throw new IllegalStateException("Offline NMT pack not installed: " + packId);
            File packDir = requirePackDir(safeCtx, pack.id, "Offline NMT directory missing: "); ensureOrtLoaded(safeCtx);
            synchronized (engineLock) {
                closeLlmLocked();
                if (nmtEngine == null || !pack.id.equals(cachedNmtPackId)) {
                    closeNmtLocked(); nmtEngine = RamblerOnnxNmtEngine.open(safeCtx, packDir, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    cachedNmtPackId = pack.id;
                }
                return nmtEngine.translate(text, dst);
            }
        } catch (RuntimeException re) { throw re; } catch (Exception err) { throw new IllegalStateException(err.getMessage(), err); }
        finally { endActiveCall(); }
    }

    String transcribeBufferedShorts(Context ctx, String packId, String lang, short[] pcm16, int count, boolean partial, boolean useVad) {
        return transcribeBufferedShorts(ctx, packId, lang, pcm16, count, partial, useVad, "");
    }

    String transcribeBufferedShorts(Context ctx, String packId, String lang, short[] pcm16, int count, boolean partial, boolean useVad, String prompt) {
        if (pcm16 == null || count <= 0) return "";
        Context safeCtx = ctx != null ? ctx : this; long startEpoch = abortEpoch.get(); beginActiveCall();
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId);
            if (pack == null || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, pack)) throw new IllegalStateException("Offline model pack not installed: " + packId);
            if (partial && !RamblerOfflineModelCatalog.supportsStreamingPartials(pack)) return "";
            long pEpoch = partial ? partialEpoch.get() : partialEpoch.incrementAndGet();
            File packDir = requirePackDir(safeCtx, pack.id, "Offline model directory missing: ");
            boolean isEar = RamblerOfflineModelCatalog.ENGINE_TYPE_SHOBDO_EAR.equals(pack.engineType),
                    isHex = RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_WHISPER.equals(pack.engineType);
            if (isHex) {
                if (!RamblerOfflineNativeLoader.ensureHexSpeechLoaded(safeCtx)) throw new IllegalStateException("HexSpeech native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
            } else ensureOrtLoaded(safeCtx);
            if (abortEpoch.get() != startEpoch || (partial && partialEpoch.get() != pEpoch)) return "";
            synchronized (engineLock) {
                if (abortEpoch.get() != startEpoch || (partial && partialEpoch.get() != pEpoch)) return "";
                closeLlmLocked();
                String langKey = lang == null ? "" : lang.trim();
                File vadFile = isEar ? null : resolveInstalledSileroVad(safeCtx);
                String vadStamp = isEar ? "" : computeVadStamp(vadFile);
                boolean hasEng = isEar ? (earEngine != null) : (isHex ? (hexWhisperEngine != null) : (sherpaEngine != null));
                boolean langChanged = sherpaEngine != null && !langKey.equals(cachedLanguage)
                        && (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER.equals(pack.engineType)
                        || RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_SENSEVOICE.equals(pack.engineType));
                if (!pack.id.equals(cachedPackId) || !hasEng || (!isEar && hasEng && !vadStamp.equals(loadedVadStamp)) || langChanged) {
                    closeEnginesLocked();
                    if (isEar) earEngine = RamblerShobdoEarEngine.open(safeCtx, packDir, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    else if (isHex) { hexWhisperEngine = RamblerHexWhisperEngine.open(safeCtx, pack, packDir, vadFile); loadedVadStamp = vadStamp; }
                    else { sherpaEngine = RamblerSherpaAsrEngine.open(safeCtx, pack, packDir, vadFile, langKey); loadedVadStamp = vadStamp; }
                    cachedPackId = pack.id; cachedLanguage = langKey;
                }
                if (abortEpoch.get() != startEpoch) return "";
                if (earEngine != null) return earEngine.transcribePcm16(pcm16, count);
                if (hexWhisperEngine != null) return hexWhisperEngine.transcribePcm16(pcm16, count, langKey, false, prompt, useVad && !partial);
                if (sherpaEngine != null) {
                    boolean dualMode = !partial && (RamblerBilingualFusionEngine.IPC_LANG_BN_MIX.equals(langKey)
                            || RamblerBilingualFusionEngine.IPC_LANG_BN_DUAL.equals(langKey));
                    if (dualMode) {
                        try { ensureSecondaryParakeetLocked(safeCtx, vadFile, vadStamp); }
                        catch (RuntimeException unavailable) {
                            // A broken or concurrently removed English pack must not discard the Bangla segment.
                            RamblerIo.closeQuietly(secondarySherpaEngine);
                            secondarySherpaEngine = null;
                        }
                        if (secondarySherpaEngine != null) {
                            if (abortEpoch.get() != startEpoch) return "";
                            boolean doVad = useVad && !partial;
                            RamblerSherpaAsrEngine bnEng = sherpaEngine, enEng = secondarySherpaEngine;
                            float[] floats = RamblerSherpaAsrEngine.pcm16ToFloats(pcm16, count);
                            if (floats.length < 1600) return "";
                            float[] stats = RamblerHexWhisperEngine.computeRmsAndPeak(floats);
                            if (stats[0] < RamblerHexWhisperEngine.MIN_SPEECH_RMS || stats[1] < RamblerHexWhisperEngine.MIN_SPEECH_PEAK) return "";
                            List<int[]> effRanges = doVad ? bnEng.extractVadRangesForFloats(floats) : null;
                            RamblerSherpaAsrEngine.TimedTranscript bnRes, enRes;
                            FutureTask<RamblerSherpaAsrEngine.TimedTranscript> english = new FutureTask<>(
                                    () -> enEng.transcribeFloatPcmTimedWithRanges(floats, effRanges, doVad));
                            boolean parallel = Runtime.getRuntime().availableProcessors() >= 4;
                            if (parallel) DUAL_ASR_POOL.execute(english);
                            bnRes = bnEng.transcribeFloatPcmTimedWithRanges(floats, effRanges, doVad);
                            if (!parallel) english.run();
                            try { enRes = english.get(); }
                            catch (ExecutionException failed) {
                                if (!(failed.getCause() instanceof RuntimeException)) throw failed;
                                return abortEpoch.get() != startEpoch ? "" : bnRes.text;
                            }
                            return abortEpoch.get() != startEpoch ? "" : RamblerBilingualFusionEngine.serializeDualPayload(bnRes, enRes);
                        }
                    }
                    return sherpaEngine.transcribePcm16(pcm16, count, useVad && !partial);
                }
                return "";
            }
        } catch (RuntimeException re) { throw re; } catch (Exception err) { throw new IllegalStateException(err.getMessage(), err); }
        finally { endActiveCall(); }
    }

    private void beginActiveCall() { activeCalls.incrementAndGet(); mainHandler.removeCallbacks(idleUnloadRunnable); }
    private void endActiveCall() { if (activeCalls.decrementAndGet() <= 0) mainHandler.postDelayed(idleUnloadRunnable, IDLE_UNLOAD_DELAY_MS); }

    private static File requirePackDir(Context ctx, String packId, String prefix) {
        File d = RamblerDirectAsrModelManager.getPackDir(ctx, packId);
        if (d == null || !d.isDirectory()) throw new IllegalStateException(prefix + packId);
        return d;
    }
    private static void ensureOrtLoaded(Context ctx) {
        if (!RamblerOfflineNativeLoader.ensureLoaded(ctx)) throw new IllegalStateException("Native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
    }

    int getActiveAudioSessionCountForTesting() { return audioBuffers.size(); }
    int getActiveCallsForTesting() { return activeCalls.get(); }
    long getAbortEpochForTesting() { return abortEpoch.get(); }
    String getLoadedVadStampForTesting() { synchronized (engineLock) { return loadedVadStamp; } }

    private void pruneStaleAudioSessions() {
        long cutoff = System.currentTimeMillis() - STALE_AUDIO_SESSION_MS;
        for (Iterator<Map.Entry<String, AudioSessionBuffer>> it = audioBuffers.entrySet().iterator(); it.hasNext(); ) if (it.next().getValue().updatedAtMs < cutoff) it.remove();
        if (audioBuffers.size() >= MAX_CONCURRENT_AUDIO_SESSIONS) audioBuffers.clear();
    }

    static String computeVadStamp(File vf) { return (vf == null || !vf.isFile()) ? "" : (vf.getAbsolutePath() + ":" + vf.length() + ":" + vf.lastModified()); }

    boolean isVadReloadRequired(Context ctx) {
        synchronized (engineLock) {
            return (sherpaEngine != null || hexWhisperEngine != null) && !computeVadStamp(resolveInstalledSileroVad(ctx != null ? ctx : this)).equals(loadedVadStamp);
        }
    }

    private File resolveInstalledSileroVad(Context ctx) {
        RamblerDirectAsrModelManager.ModelPackDescriptor vp = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        if (vp == null || !RamblerDirectAsrModelManager.isPackInstalled(ctx, vp)) return null;
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, vp.id), onnx = dir == null ? null : new File(dir, "silero_vad.int8.onnx");
        return (onnx != null && onnx.isFile() && onnx.length() > 0L) ? onnx : null;
    }

    public void unloadAllEngines() { if (activeCalls.get() > 0) return; synchronized (engineLock) { closeEnginesLocked(); } pruneStaleAudioSessions(); }

    private void closeEnginesLocked() {
        closeAsrAndNmtLocked();
        closeLlmLocked();
    }
    private void closeAsrAndNmtLocked() {
        cachedPackId = cachedSecondaryPackId = cachedLanguage = loadedVadStamp = "";
        RamblerIo.closeQuietly(earEngine); earEngine = null; RamblerIo.closeQuietly(hexWhisperEngine); hexWhisperEngine = null;
        RamblerIo.closeQuietly(secondarySherpaEngine); secondarySherpaEngine = null;
        RamblerIo.closeQuietly(sherpaEngine); sherpaEngine = null; closeNmtLocked();
    }
    private void closeNmtLocked() { cachedNmtPackId = ""; RamblerIo.closeQuietly(nmtEngine); nmtEngine = null; }
    private void closeLlmLocked() { cachedLlmPackId = ""; RamblerIo.closeQuietly(llmEngine); llmEngine = null; }
}
