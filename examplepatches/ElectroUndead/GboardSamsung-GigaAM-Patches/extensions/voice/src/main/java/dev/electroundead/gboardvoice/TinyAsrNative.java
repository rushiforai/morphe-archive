package dev.electroundead.gboardvoice;

import android.util.Log;

import java.io.File;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * JNI bridge to libgboard_tinyasr.so (dkaraush/tinyasr).
 * Supports multi-pack LRU cached model loading (up to 2 packs warm in RAM for instant
 * TinyLID switching across packs like en-ru-uk + kk-ky), full-context file transcription,
 * and live streaming sessions.
 */
public final class TinyAsrNative {
    private static final String TAG = "GboardVoice.TinyASR";
    private static final int DEFAULT_BEAM = 0; // 0 = TinyASR default (beam=4)
    static final int MAX_CACHED_MODELS = 2;
    public static final int LID_SPEECH_SAMPLES = 11200; // ~0.7 s at 16 kHz
    public static final long LID_MAX_WAIT_MS = 1600L; // hard ceiling so Auto-Voice never stalls

    /**
     * Sensitive speech-energy trigger for TinyLID that stays immune to high RMS noise-gate
     * settings or voice-poisoned noiseFloor calibration (TinyLID runs Silero neural VAD itself).
     */
    public static boolean isLidSpeechEnergy(double rms, double noiseFloor) {
        double floor = (Double.isNaN(noiseFloor) || noiseFloor < 0.0) ? 8.0 : Math.min(noiseFloor, 24.0);
        double thresh = Math.max(18.0, Math.min(floor * 1.6, 36.0));
        return rms >= thresh;
    }

    /** True when the initial Auto-Voice probe buffer should be sent to TinyLID now. */
    public static boolean shouldFlushLidProbe(boolean speechDetected, int bufferedSamples, long waitedMs) {
        if (bufferedSamples < LID_SPEECH_SAMPLES) return false;
        return speechDetected || waitedMs >= LID_MAX_WAIT_MS;
    }

    private static volatile boolean sLibLoaded = false;
    private static volatile Throwable sLibError = null;

    static final class LoadedModel {
        final long handle;
        final String key;
        final String[] languages;
        int activeSessions;
        boolean pendingClose;
        boolean closed;

        LoadedModel(long handle, String key, String[] languages) {
            this.handle = handle;
            this.key = key;
            this.languages = languages != null ? languages : new String[0];
        }
    }

    interface ModelOpener {
        LoadedModel open(String key);
    }

    interface ModelCloser {
        void close(long handle);
    }

    static final class ModelCache {
        private final int maxSize;
        private final ModelCloser closer;
        private final LinkedHashMap<String, LoadedModel> entries =
                new LinkedHashMap<>(4, 0.75f, true);

        ModelCache(int maxSize, ModelCloser closer) {
            this.maxSize = Math.max(1, maxSize);
            this.closer = closer;
        }

        boolean containsKey(String key) {
            return entries.containsKey(key);
        }

        int size() {
            return entries.size();
        }

        LoadedModel getOrLoad(String key, ModelOpener opener) {
            LoadedModel cached = entries.get(key);
            if (cached != null) {
                return cached;
            }
            evictIfNeeded();
            LoadedModel created = opener.open(key);
            entries.put(key, created);
            return created;
        }

        void retainSession(LoadedModel model) {
            if (model != null) {
                model.activeSessions++;
            }
        }

        void releaseSession(LoadedModel model) {
            if (model == null) return;
            if (model.activeSessions > 0) {
                model.activeSessions--;
            }
            if (model.activeSessions == 0 && model.pendingClose && !model.closed) {
                closeModelNow(model);
            }
        }

        void unloadAll() {
            for (LoadedModel m : entries.values()) {
                if (m == null || m.closed) continue;
                if (m.activeSessions > 0) {
                    m.pendingClose = true;
                } else {
                    closeModelNow(m);
                }
            }
            entries.clear();
        }

        private void evictIfNeeded() {
            while (entries.size() >= maxSize) {
                String victimKey = null;
                LoadedModel victim = null;
                // Prefer evicting the eldest idle model so active LiveSessions stay warm.
                for (Map.Entry<String, LoadedModel> e : entries.entrySet()) {
                    LoadedModel candidate = e.getValue();
                    if (candidate != null && candidate.activeSessions == 0) {
                        victimKey = e.getKey();
                        victim = candidate;
                        break;
                    }
                }
                if (victimKey == null) {
                    Iterator<Map.Entry<String, LoadedModel>> it = entries.entrySet().iterator();
                    if (!it.hasNext()) break;
                    Map.Entry<String, LoadedModel> eldest = it.next();
                    victimKey = eldest.getKey();
                    victim = eldest.getValue();
                }
                entries.remove(victimKey);
                if (victim != null && !victim.closed) {
                    if (victim.activeSessions > 0) {
                        victim.pendingClose = true;
                    } else {
                        closeModelNow(victim);
                    }
                }
            }
        }

        private void closeModelNow(LoadedModel model) {
            model.closed = true;
            model.pendingClose = false;
            if (model.handle != 0L && closer != null) {
                closer.close(model.handle);
            }
        }
    }

    private static final Object ASR_LOCK = new Object();
    private static final Object LID_LOCK = new Object();
    private static final ModelCache MODEL_CACHE = new ModelCache(MAX_CACHED_MODELS, handle -> {
        nativeClose(handle);
        Log.i(TAG, "Closed TinyASR native model handle");
    });
    private static long sLidHandle = 0L;
    private static String sLoadedLidPath = null;
    private static String sLoadedLidVadPath = null;

    private TinyAsrNative() {}

    public static synchronized boolean ensureLibraryLoaded() {
        if (sLibLoaded) return true;
        if (sLibError != null) return false;
        try {
            System.loadLibrary("gboard_tinyasr");
            sLibLoaded = true;
            return true;
        } catch (Throwable t) {
            sLibError = t;
            Log.e(TAG, "Failed to load libgboard_tinyasr.so", t);
            return false;
        }
    }

    public static String getLibraryError() {
        return sLibError == null ? null : sLibError.toString();
    }

    public static boolean isModelLoaded(File asrFile, File vadFile, int threads) {
        if (asrFile == null || !asrFile.isFile() || vadFile == null || !vadFile.isFile()) {
            return false;
        }
        String key = buildCacheKey(asrFile, vadFile, clampThreads(threads));
        synchronized (ASR_LOCK) {
            return MODEL_CACHE.containsKey(key);
        }
    }

    public static void preload(File asrFile, File vadFile, int threads) {
        if (asrFile == null || !asrFile.isFile() || vadFile == null || !vadFile.isFile()) return;
        if (!ensureLibraryLoaded()) return;
        int effectiveThreads = clampThreads(threads);
        synchronized (ASR_LOCK) {
            ensureHandleLocked(asrFile, vadFile, effectiveThreads);
        }
    }

    public static String transcribeFile(File asrFile, File vadFile, float[] pcm, String lang, int threads) {
        if (!ensureLibraryLoaded()) {
            throw new IllegalStateException("Нативная библиотека TinyASR не загружена: " + getLibraryError());
        }
        if (asrFile == null || !asrFile.isFile() || vadFile == null || !vadFile.isFile()) {
            throw new IllegalStateException("Файлы модели TinyASR не найдены");
        }
        if (pcm == null || pcm.length == 0) return "";
        int effectiveThreads = clampThreads(threads);

        synchronized (ASR_LOCK) {
            LoadedModel model = ensureHandleLocked(asrFile, vadFile, effectiveThreads);
            String effectiveLang = resolveLanguageLocked(model.languages, lang);
            String chunksJson = nativeTranscribeFile(model.handle, pcm, effectiveLang, DEFAULT_BEAM);
            return TinyAsrTranscriptAccumulator.parseFileChunksJson(chunksJson);
        }
    }

    public static LiveSession openLiveSession(File asrFile, File vadFile, String lang, int threads) {
        if (!ensureLibraryLoaded()) {
            throw new IllegalStateException("Нативная библиотека TinyASR не загружена: " + getLibraryError());
        }
        if (asrFile == null || !asrFile.isFile() || vadFile == null || !vadFile.isFile()) {
            throw new IllegalStateException("Файлы модели TinyASR не найдены");
        }
        int effectiveThreads = clampThreads(threads);
        synchronized (ASR_LOCK) {
            LoadedModel model = ensureHandleLocked(asrFile, vadFile, effectiveThreads);
            String effectiveLang = resolveLanguageLocked(model.languages, lang);
            long sessionHandle = nativeSessionOpen(model.handle, effectiveLang, DEFAULT_BEAM, false);
            if (sessionHandle == 0L) {
                throw new IllegalStateException("Не удалось запустить стриминг TinyASR");
            }
            MODEL_CACHE.retainSession(model);
            return new LiveSession(sessionHandle, model);
        }
    }

    public static final class LiveSession {
        private long sessionHandle;
        private final LoadedModel model;
        private final TinyAsrTranscriptAccumulator accumulator = new TinyAsrTranscriptAccumulator();

        LiveSession(long sessionHandle, LoadedModel model) {
            this.sessionHandle = sessionHandle;
            this.model = model;
        }

        public String push(float[] pcm, int offset, int length) {
            if (pcm == null || length <= 0) return accumulator.getCurrentText();
            synchronized (ASR_LOCK) {
                if (sessionHandle == 0L || model == null || model.closed) {
                    return accumulator.getCurrentText();
                }
                String events = nativeSessionPush(sessionHandle, pcm, offset, length);
                return accumulator.applyEventsJson(events);
            }
        }

        public String finish() {
            synchronized (ASR_LOCK) {
                if (sessionHandle == 0L) {
                    return accumulator.getCurrentText();
                }
                try {
                    if (model != null && !model.closed) {
                        String events = nativeSessionFinish(sessionHandle);
                        return accumulator.applyEventsJson(events);
                    }
                    return accumulator.getCurrentText();
                } finally {
                    nativeSessionClose(sessionHandle);
                    sessionHandle = 0L;
                    MODEL_CACHE.releaseSession(model);
                }
            }
        }

        public void close() {
            synchronized (ASR_LOCK) {
                if (sessionHandle != 0L) {
                    nativeSessionClose(sessionHandle);
                    sessionHandle = 0L;
                    MODEL_CACHE.releaseSession(model);
                }
            }
        }
    }

    /** Result of spoken language identification ({@link #nativeLidDetect}). */
    public static final class LidResult {
        public final String lang;
        public final float probability;

        public LidResult(String lang, float probability) {
            this.lang = lang == null ? "" : lang;
            this.probability = probability;
        }
    }

    /** Parses {@code "lang:0.9530"} returned by {@link #nativeLidDetect}, or null when empty/invalid. */
    public static LidResult parseLidResult(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        int colon = s.indexOf(':');
        if (colon <= 0) {
            return new LidResult(s, 1.0f);
        }
        String code = s.substring(0, colon).trim();
        if (code.isEmpty()) return null;
        float prob = 0.0f;
        try {
            prob = Float.parseFloat(s.substring(colon + 1).trim());
        } catch (Throwable ignored) {
        }
        return new LidResult(code, prob);
    }

    /**
     * Detects the spoken language among {@code candidates} using TinyLID.
     * Returns null when TinyLID is unavailable or no speech was heard.
     */
    public static LidResult detectLanguage(
            File lidFile, File vadFile, float[] pcm, String[] candidates, int threads) {
        if (lidFile == null || !lidFile.isFile() || pcm == null || pcm.length < 3200) {
            return null;
        }
        if (!ensureLibraryLoaded()) return null;
        int effectiveThreads = clampThreads(threads);
        String lidPath = lidFile.getAbsolutePath();
        String vadPath = (vadFile != null && vadFile.isFile()) ? vadFile.getAbsolutePath() : "";
        StringBuilder csv = new StringBuilder();
        if (candidates != null) {
            for (String c : candidates) {
                if (c == null || c.trim().isEmpty()) continue;
                if (csv.length() > 0) csv.append(',');
                csv.append(c.trim());
            }
        }
        synchronized (LID_LOCK) {
            try {
                if (sLidHandle == 0L
                        || !lidPath.equals(sLoadedLidPath)
                        || !vadPath.equals(sLoadedLidVadPath)) {
                    if (sLidHandle != 0L) {
                        nativeLidFree(sLidHandle);
                        sLidHandle = 0L;
                        sLoadedLidPath = null;
                        sLoadedLidVadPath = null;
                    }
                    long t0 = System.currentTimeMillis();
                    long h = nativeLidLoad(lidPath, vadPath, Math.min(2, effectiveThreads));
                    if (h == 0L) {
                        Log.w(TAG, "Failed to load TinyLID model: " + lidFile.getName());
                        return null;
                    }
                    sLidHandle = h;
                    sLoadedLidPath = lidPath;
                    sLoadedLidVadPath = vadPath;
                    Log.i(TAG, "Loaded TinyLID " + lidFile.getName() + " in " + (System.currentTimeMillis() - t0) + "ms");
                }
                String raw = nativeLidDetect(sLidHandle, pcm, csv.toString());
                return parseLidResult(raw);
            } catch (Throwable t) {
                Log.w(TAG, "TinyLID detect failed", t);
                return null;
            }
        }
    }

    public static void unload() {
        synchronized (ASR_LOCK) {
            MODEL_CACHE.unloadAll();
        }
        synchronized (LID_LOCK) {
            if (sLidHandle != 0L) {
                nativeLidFree(sLidHandle);
                sLidHandle = 0L;
                sLoadedLidPath = null;
                sLoadedLidVadPath = null;
            }
        }
    }

    private static int clampThreads(int threads) {
        return Math.max(1, Math.min(8, threads));
    }

    private static String buildCacheKey(File asrFile, File vadFile, int effectiveThreads) {
        return asrFile.getAbsolutePath() + "\0" + vadFile.getAbsolutePath() + "\0" + effectiveThreads;
    }

    private static LoadedModel ensureHandleLocked(File asrFile, File vadFile, int effectiveThreads) {
        String key = buildCacheKey(asrFile, vadFile, effectiveThreads);
        return MODEL_CACHE.getOrLoad(key, k -> {
            long t0 = System.currentTimeMillis();
            long h = nativeOpen(asrFile.getAbsolutePath(), vadFile.getAbsolutePath(), effectiveThreads);
            if (h == 0L) {
                throw new IllegalStateException("Не удалось загрузить модель TinyASR: " + asrFile.getName());
            }
            String[] langs = nativeGetLanguages(h);
            LoadedModel created = new LoadedModel(h, k, langs);
            Log.i(TAG, "Loaded TinyASR " + asrFile.getName() + " in " + (System.currentTimeMillis() - t0)
                    + "ms (cached=" + (MODEL_CACHE.size() + 1) + ")");
            return created;
        });
    }

    private static String resolveLanguageLocked(String[] loadedLanguages, String requestedLang) {
        if (loadedLanguages == null || loadedLanguages.length == 0) {
            return (requestedLang == null || requestedLang.trim().isEmpty()) ? "ru" : requestedLang.trim();
        }
        if (requestedLang != null && !requestedLang.trim().isEmpty()) {
            String req = requestedLang.trim().toLowerCase(Locale.US);
            for (String code : loadedLanguages) {
                if (code != null && code.toLowerCase(Locale.US).equals(req)) {
                    return code;
                }
            }
            String prefix = req + "-";
            for (String code : loadedLanguages) {
                if (code != null && code.toLowerCase(Locale.US).startsWith(prefix)) {
                    return code;
                }
            }
        }
        return loadedLanguages[0];
    }

    private static native long nativeOpen(String asrPath, String vadPath, int threads);
    private static native void nativeClose(long handle);
    private static native String[] nativeGetLanguages(long handle);
    private static native String nativeTranscribeFile(long handle, float[] pcm, String lang, int beam);
    private static native long nativeSessionOpen(long handle, String lang, int beam, boolean lowCpu);
    private static native String nativeSessionPush(long sessionHandle, float[] pcm, int offset, int length);
    private static native String nativeSessionFinish(long sessionHandle);
    private static native void nativeSessionClose(long sessionHandle);
    private static native long nativeLidLoad(String lidPath, String vadPath, int threads);
    private static native void nativeLidFree(long lidHandle);
    private static native String nativeLidDetect(long lidHandle, float[] pcm, String candidatesCsv);
}
