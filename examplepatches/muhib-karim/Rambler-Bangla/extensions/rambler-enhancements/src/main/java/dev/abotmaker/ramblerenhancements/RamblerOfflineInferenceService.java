/*
 * Isolated :offline_voice process Service hosting ORT / sherpa-onnx / Hex Whisper / Shobdo sessions.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Service;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Bound Service configured with {@code android:process=":offline_voice"} in
 * {@code AndroidManifest.xml} so native ONNX/Sherpa/Whisper memory stays cleanly isolated from
 * Gboard's IME process, automatically freeing native sessions after 90s idle, unbind, or memory trim.
 */
public final class RamblerOfflineInferenceService extends Service implements RamblerOfflineIpc.ServiceHandler {
    public interface OfflineTranslateDelegate {
        String translate(Context ctx, String packId, String text, String sourceLang, String targetLang) throws Exception;
    }

    private static final int MAX_AUDIO_BYTES_PER_SESSION = 120 * 16_000 * 2;
    private static final int MAX_CONCURRENT_AUDIO_SESSIONS = 16;
    private static final long STALE_AUDIO_SESSION_MS = 180_000L;
    private static final long IDLE_UNLOAD_DELAY_MS = 90_000L;

    private static final class AudioSessionBuffer {
        final ByteArrayOutputStream stream = new ByteArrayOutputStream(32_000);
        volatile long updatedAtMs = System.currentTimeMillis();
    }

    private static volatile OfflineTranslateDelegate translateDelegate;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable idleUnloadRunnable = this::unloadAllEngines;
    private final Object engineLock = new Object();
    private final AtomicInteger activeCalls = new AtomicInteger(0);
    private final AtomicLong abortEpoch = new AtomicLong(0L);
    private final ConcurrentHashMap<String, AudioSessionBuffer> audioBuffers = new ConcurrentHashMap<>();

    private String cachedPackId = "";
    private String cachedLanguage = "";
    private String loadedVadStamp = "";
    private RamblerShobdoEarEngine earEngine;
    private RamblerSherpaAsrEngine sherpaEngine;
    private volatile RamblerHexWhisperEngine hexWhisperEngine;
    private String cachedNmtPackId = "";
    private RamblerOnnxNmtEngine nmtEngine;
    private Binder serverBinder;

    public static void setTranslateDelegate(OfflineTranslateDelegate delegate) {
        translateDelegate = delegate;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        serverBinder = RamblerOfflineIpc.createServerBinder(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return serverBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        onAbort();
        audioBuffers.clear();
        unloadAllEngines();
        return super.onUnbind(intent);
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            unloadAllEngines();
        }
    }

    @Override
    public void onDestroy() {
        onAbort();
        mainHandler.removeCallbacks(idleUnloadRunnable);
        audioBuffers.clear();
        unloadAllEngines();
        super.onDestroy();
    }

    @Override
    public String onPing() {
        boolean ok = RamblerOfflineNativeLoader.ensureLoaded(this);
        String ortVer = ok ? RamblerOrtBridge.getOrtVersion(this) : "";
        String err = ok ? "" : RamblerOfflineNativeLoader.getLastError();
        try {
            return new JSONObject()
                    .put("ok", ok)
                    .put("nativeLoaded", RamblerOfflineNativeLoader.isLoaded())
                    .put("hexSpeechLoaded", RamblerOfflineNativeLoader.isHexSpeechLoaded())
                    .put("ortVersion", ortVer)
                    .put("error", err)
                    .put("process", ":offline_voice")
                    .toString();
        } catch (Throwable jsonErr) {
            return "{\"ok\":" + ok + "}";
        }
    }

    @Override
    public void onBeginAudio(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) return;
        pruneStaleAudioSessions();
        audioBuffers.put(sessionId, new AudioSessionBuffer());
    }

    @Override
    public void onAppendAudio(String sessionId, byte[] pcm16Le) {
        if (sessionId == null || pcm16Le == null || pcm16Le.length == 0) return;
        AudioSessionBuffer buf = audioBuffers.computeIfAbsent(sessionId, k -> new AudioSessionBuffer());
        buf.updatedAtMs = System.currentTimeMillis();
        synchronized (buf.stream) {
            int remaining = MAX_AUDIO_BYTES_PER_SESSION - buf.stream.size();
            if (remaining > 0) {
                buf.stream.write(pcm16Le, 0, Math.min(remaining, pcm16Le.length));
            }
        }
    }

    @Override
    public String onTranscribe(
            String sessionId, String packId, String language, boolean isPartial, boolean useVad) {
        return onTranscribe(sessionId, packId, language, isPartial, useVad, "");
    }

    @Override
    public String onTranscribe(
            String sessionId,
            String packId,
            String language,
            boolean isPartial,
            boolean useVad,
            String vocabPrompt) {
        AudioSessionBuffer buf = sessionId == null ? null : audioBuffers.get(sessionId);
        if (buf == null) return "";
        byte[] raw;
        synchronized (buf.stream) {
            raw = buf.stream.toByteArray();
        }
        short[] samples = RamblerOfflineIpc.littleEndianBytesToShorts(raw);
        return transcribeBufferedShorts(
                this, packId, language, samples, samples.length, isPartial, useVad, vocabPrompt);
    }

    @Override
    public void onEndAudio(String sessionId) {
        if (sessionId != null) {
            audioBuffers.remove(sessionId);
        }
    }

    @Override
    public void onAbort() {
        abortEpoch.incrementAndGet();
        RamblerHexWhisperEngine hw = hexWhisperEngine;
        if (hw != null) {
            hw.abortActiveJob();
        }
        RamblerHexWhisperEngine.abortActive();
    }

    @Override
    public void onUnloadIdle() {
        unloadAllEngines();
    }

    @Override
    public String onTranslateOffline(String packId, String text, String sourceLang, String targetLang) {
        return translateWithFallback(this, packId, text, sourceLang, targetLang);
    }

    String translateWithFallback(
            Context ctx, String packId, String text, String sourceLang, String targetLang) {
        Context safeCtx = ctx != null ? ctx : this;
        OfflineTranslateDelegate delegate = translateDelegate;
        if (delegate != null) {
            try {
                return delegate.translate(safeCtx, packId, text, sourceLang, targetLang);
            } catch (RuntimeException re) {
                throw re;
            } catch (Exception err) {
                throw new IllegalStateException(err.getMessage(), err);
            }
        }
        return translateWithOnnxNmt(safeCtx, packId, text, sourceLang, targetLang);
    }

    String translateWithOnnxNmt(
            Context ctx, String packId, String text, String sourceLang, String targetLang) {
        if (text == null || text.trim().isEmpty()) return "";
        Context safeCtx = ctx != null ? ctx : this;
        activeCalls.incrementAndGet();
        mainHandler.removeCallbacks(idleUnloadRunnable);
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId);
            if (pack == null
                    || !RamblerOfflineModelCatalog.ENGINE_TYPE_ONNX_NMT.equals(pack.engineType)
                    || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, pack)) {
                throw new IllegalStateException("Offline NMT pack not installed: " + packId);
            }
            File packDir = RamblerDirectAsrModelManager.getPackDir(safeCtx, pack.id);
            if (packDir == null || !packDir.isDirectory()) {
                throw new IllegalStateException("Offline NMT directory missing: " + pack.id);
            }
            if (!RamblerOfflineNativeLoader.ensureLoaded(safeCtx)) {
                throw new IllegalStateException(
                        "Native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
            }

            synchronized (engineLock) {
                if (nmtEngine == null || !pack.id.equals(cachedNmtPackId)) {
                    closeNmtLocked();
                    nmtEngine = RamblerOnnxNmtEngine.open(
                            safeCtx, packDir, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    cachedNmtPackId = pack.id;
                }
                return nmtEngine.translate(text, targetLang);
            }
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception err) {
            throw new IllegalStateException(err.getMessage(), err);
        } finally {
            if (activeCalls.decrementAndGet() <= 0) {
                mainHandler.postDelayed(idleUnloadRunnable, IDLE_UNLOAD_DELAY_MS);
            }
        }
    }

    String transcribeBufferedShorts(
            Context ctx, String packId, String language, short[] pcm16, int count, boolean isPartial, boolean useVad) {
        return transcribeBufferedShorts(ctx, packId, language, pcm16, count, isPartial, useVad, "");
    }

    String transcribeBufferedShorts(
            Context ctx,
            String packId,
            String language,
            short[] pcm16,
            int count,
            boolean isPartial,
            boolean useVad,
            String vocabPrompt) {
        if (pcm16 == null || count <= 0) return "";
        Context safeCtx = ctx != null ? ctx : this;
        long startAbortEpoch = abortEpoch.get();
        activeCalls.incrementAndGet();
        mainHandler.removeCallbacks(idleUnloadRunnable);
        try {
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(packId);
            if (pack == null || !RamblerDirectAsrModelManager.isPackInstalled(safeCtx, pack)) {
                throw new IllegalStateException("Offline model pack not installed: " + packId);
            }
            File packDir = RamblerDirectAsrModelManager.getPackDir(safeCtx, pack.id);
            if (packDir == null || !packDir.isDirectory()) {
                throw new IllegalStateException("Offline model directory missing: " + pack.id);
            }

            boolean isShobdoEar = RamblerOfflineModelCatalog.ENGINE_TYPE_SHOBDO_EAR.equals(pack.engineType);
            boolean isHexWhisper = RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_WHISPER.equals(pack.engineType);

            if (isHexWhisper) {
                if (!RamblerOfflineNativeLoader.ensureHexSpeechLoaded(safeCtx)) {
                    throw new IllegalStateException(
                            "HexSpeech native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
                }
            } else if (!RamblerOfflineNativeLoader.ensureLoaded(safeCtx)) {
                throw new IllegalStateException(
                        "Native runtime load failed: " + RamblerOfflineNativeLoader.getLastError());
            }

            if (abortEpoch.get() != startAbortEpoch) {
                return "";
            }

            synchronized (engineLock) {
                if (abortEpoch.get() != startAbortEpoch) {
                    return "";
                }
                String langKey = language == null ? "" : language.trim();
                File vadFile = isShobdoEar ? null : resolveInstalledSileroVad(safeCtx);
                String currentVadStamp = isShobdoEar ? "" : computeVadStamp(vadFile);
                boolean hasLoadedEngine = isShobdoEar ? (earEngine != null)
                        : (isHexWhisper ? (hexWhisperEngine != null) : (sherpaEngine != null));
                boolean vadChanged = !isShobdoEar && hasLoadedEngine && !currentVadStamp.equals(loadedVadStamp);
                boolean needReload = !pack.id.equals(cachedPackId)
                        || !hasLoadedEngine
                        || vadChanged
                        || (sherpaEngine != null && !langKey.equals(cachedLanguage)
                        && (RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_WHISPER.equals(pack.engineType)
                        || RamblerOfflineModelCatalog.ENGINE_TYPE_SHERPA_SENSEVOICE.equals(pack.engineType)));
                if (needReload) {
                    closeEnginesLocked();
                    if (isShobdoEar) {
                        earEngine = RamblerShobdoEarEngine.open(
                                safeCtx, packDir, RamblerSherpaAsrEngine.resolvePerformanceThreads());
                    } else if (isHexWhisper) {
                        hexWhisperEngine = RamblerHexWhisperEngine.open(safeCtx, pack, packDir, vadFile);
                        loadedVadStamp = currentVadStamp;
                    } else {
                        sherpaEngine = RamblerSherpaAsrEngine.open(safeCtx, pack, packDir, vadFile, langKey);
                        loadedVadStamp = currentVadStamp;
                    }
                    cachedPackId = pack.id;
                    cachedLanguage = langKey;
                }

                if (abortEpoch.get() != startAbortEpoch) {
                    return "";
                }
                if (earEngine != null) {
                    return earEngine.transcribePcm16(pcm16, count);
                }
                if (hexWhisperEngine != null) {
                    return hexWhisperEngine.transcribePcm16(
                            pcm16, count, langKey, false, vocabPrompt, useVad && !isPartial);
                }
                if (sherpaEngine != null) {
                    return sherpaEngine.transcribePcm16(pcm16, count, useVad && !isPartial);
                }
                return "";
            }
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception err) {
            throw new IllegalStateException(err.getMessage(), err);
        } finally {
            if (activeCalls.decrementAndGet() <= 0) {
                mainHandler.postDelayed(idleUnloadRunnable, IDLE_UNLOAD_DELAY_MS);
            }
        }
    }

    int getActiveAudioSessionCountForTesting() {
        return audioBuffers.size();
    }

    int getActiveCallsForTesting() {
        return activeCalls.get();
    }

    long getAbortEpochForTesting() {
        return abortEpoch.get();
    }

    private void pruneStaleAudioSessions() {
        long cutoff = System.currentTimeMillis() - STALE_AUDIO_SESSION_MS;
        Iterator<Map.Entry<String, AudioSessionBuffer>> it = audioBuffers.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, AudioSessionBuffer> e = it.next();
            if (e.getValue().updatedAtMs < cutoff) {
                it.remove();
            }
        }
        if (audioBuffers.size() >= MAX_CONCURRENT_AUDIO_SESSIONS) {
            audioBuffers.clear();
        }
    }

    static String computeVadStamp(File vadFile) {
        if (vadFile == null || !vadFile.isFile()) return "";
        return vadFile.getAbsolutePath() + ":" + vadFile.length() + ":" + vadFile.lastModified();
    }

    String getLoadedVadStampForTesting() {
        synchronized (engineLock) {
            return loadedVadStamp;
        }
    }

    boolean isVadReloadRequired(Context ctx) {
        synchronized (engineLock) {
            if (sherpaEngine == null && hexWhisperEngine == null) return false;
            String current = computeVadStamp(resolveInstalledSileroVad(ctx != null ? ctx : this));
            return !current.equals(loadedVadStamp);
        }
    }

    private File resolveInstalledSileroVad(Context ctx) {
        RamblerDirectAsrModelManager.ModelPackDescriptor vadPack =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        if (vadPack == null || !RamblerDirectAsrModelManager.isPackInstalled(ctx, vadPack)) return null;
        File dir = RamblerDirectAsrModelManager.getPackDir(ctx, vadPack.id);
        File onnx = dir == null ? null : new File(dir, "silero_vad.int8.onnx");
        return (onnx != null && onnx.isFile() && onnx.length() > 0L) ? onnx : null;
    }

    public void unloadAllEngines() {
        if (activeCalls.get() > 0) return;
        synchronized (engineLock) {
            closeEnginesLocked();
        }
        pruneStaleAudioSessions();
    }

    private void closeEnginesLocked() {
        cachedPackId = "";
        cachedLanguage = "";
        loadedVadStamp = "";
        if (earEngine != null) {
            try { earEngine.close(); } catch (Throwable ignored) {}
            earEngine = null;
        }
        if (hexWhisperEngine != null) {
            try { hexWhisperEngine.close(); } catch (Throwable ignored) {}
            hexWhisperEngine = null;
        }
        if (sherpaEngine != null) {
            try { sherpaEngine.close(); } catch (Throwable ignored) {}
            sherpaEngine = null;
        }
        closeNmtLocked();
    }

    private void closeNmtLocked() {
        cachedNmtPackId = "";
        if (nmtEngine != null) {
            try { nmtEngine.close(); } catch (Throwable ignored) {}
            nmtEngine = null;
        }
    }
}
