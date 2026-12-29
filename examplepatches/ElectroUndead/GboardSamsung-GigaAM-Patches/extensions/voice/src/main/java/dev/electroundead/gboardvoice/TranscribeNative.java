package dev.electroundead.gboardvoice;

import android.util.Log;
import java.io.File;

public final class TranscribeNative {
    private static final String TAG = "GboardVoice.Native";
    private static final int SAMPLE_RATE = 16000;
    private static final int DIRECT_MAX_SAMPLES = 25 * SAMPLE_RATE;
    private static final int CHUNK_MIN_SAMPLES = 16 * SAMPLE_RATE;
    private static final int CHUNK_MAX_SAMPLES = 24 * SAMPLE_RATE;
    private static final int ENERGY_WINDOW = 320; // 20 ms at 16 kHz
    private static volatile boolean sLibLoaded = false;
    private static volatile Throwable sLibError = null;

    private static final Object LOCK = new Object();
    private static long sHandle = 0L;
    private static String sLoadedPath = null;
    private static int sLoadedThreads = 0;

    private TranscribeNative() {}

    public static synchronized boolean ensureLibraryLoaded() {
        if (sLibLoaded) return true;
        if (sLibError != null) return false;
        try {
            System.loadLibrary("gboard_transcribe");
            sLibLoaded = true;
            return true;
        } catch (Throwable t) {
            sLibError = t;
            Log.e(TAG, "Failed to load libgboard_transcribe.so", t);
            return false;
        }
    }

    public static String getLibraryError() {
        return sLibError == null ? null : sLibError.toString();
    }

    public static boolean isModelLoaded(File modelFile, int threads) {
        if (modelFile == null || !modelFile.isFile()) return false;
        int effectiveThreads = Math.max(1, Math.min(8, threads));
        String absPath = modelFile.getAbsolutePath();
        synchronized (LOCK) {
            return sHandle != 0L && absPath.equals(sLoadedPath) && sLoadedThreads == effectiveThreads;
        }
    }

    public static void preload(File modelFile, int threads) {
        if (modelFile == null || !modelFile.isFile()) return;
        if (!ensureLibraryLoaded()) return;
        int effectiveThreads = Math.max(1, Math.min(8, threads));
        String absPath = modelFile.getAbsolutePath();
        synchronized (LOCK) {
            ensureHandleLocked(modelFile, absPath, effectiveThreads);
        }
    }

    public static String transcribe(File modelFile, float[] pcm, String lang, int threads) {
        if (!ensureLibraryLoaded()) {
            throw new IllegalStateException("Нативная библиотека transcribe.cpp не загружена: " + getLibraryError());
        }
        if (modelFile == null || !modelFile.isFile()) {
            throw new IllegalStateException("Файл модели GigaAM не найден");
        }
        if (pcm == null || pcm.length == 0) return "";
        int effectiveThreads = Math.max(1, Math.min(8, threads));
        String absPath = modelFile.getAbsolutePath();

        synchronized (LOCK) {
            ensureHandleLocked(modelFile, absPath, effectiveThreads);
            String effectiveLang;
            if (lang == null) {
                effectiveLang = "ru";
            } else {
                String trimmed = lang.trim();
                effectiveLang = (trimmed.isEmpty() || "auto".equalsIgnoreCase(trimmed)) ? "" : trimmed;
            }
            if (pcm.length <= DIRECT_MAX_SAMPLES) {
                String res = nativeTranscribe(sHandle, pcm, effectiveLang);
                return res == null ? "" : res.trim();
            }
            return transcribeChunkedLocked(pcm, effectiveLang);
        }
    }

    private static void ensureHandleLocked(File modelFile, String absPath, int effectiveThreads) {
        if (sHandle == 0L || !absPath.equals(sLoadedPath) || sLoadedThreads != effectiveThreads) {
            if (sHandle != 0L) {
                nativeClose(sHandle);
                sHandle = 0L;
                sLoadedPath = null;
            }
            long t0 = System.currentTimeMillis();
            long h = nativeOpen(absPath, effectiveThreads);
            if (h == 0L) {
                throw new IllegalStateException("Не удалось загрузить модель: " + modelFile.getName());
            }
            sHandle = h;
            sLoadedPath = absPath;
            sLoadedThreads = effectiveThreads;
            Log.i(TAG, "Loaded model " + modelFile.getName() + " in " + (System.currentTimeMillis() - t0) + "ms");
        }
    }

    private static String transcribeChunkedLocked(float[] pcm, String lang) {
        StringBuilder out = new StringBuilder();
        int offset = 0;
        int chunkIndex = 0;
        while (offset < pcm.length) {
            int remaining = pcm.length - offset;
            int end;
            if (remaining <= DIRECT_MAX_SAMPLES) {
                end = pcm.length;
            } else {
                end = findBestSplitPoint(pcm, offset + CHUNK_MIN_SAMPLES, Math.min(pcm.length, offset + CHUNK_MAX_SAMPLES));
            }
            int len = end - offset;
            if (len < SAMPLE_RATE / 4) {
                break;
            }
            float[] slice = new float[len];
            System.arraycopy(pcm, offset, slice, 0, len);
            String part = nativeTranscribe(sHandle, slice, lang);
            if (part != null) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    if (out.length() > 0) out.append(' ');
                    out.append(trimmed);
                }
            }
            chunkIndex++;
            offset = end;
        }
        Log.i(TAG, "Transcribed long audio (" + (pcm.length / SAMPLE_RATE) + "s) in " + chunkIndex + " chunks");
        return out.toString().trim();
    }

    private static int findBestSplitPoint(float[] pcm, int from, int to) {
        int bestPos = to;
        double bestEnergy = Double.MAX_VALUE;
        for (int pos = from; pos + ENERGY_WINDOW <= to; pos += ENERGY_WINDOW) {
            double energy = 0.0;
            for (int i = 0; i < ENERGY_WINDOW; i++) {
                float v = pcm[pos + i];
                energy += v * v;
            }
            if (energy < bestEnergy) {
                bestEnergy = energy;
                bestPos = pos + ENERGY_WINDOW / 2;
            }
        }
        return bestPos;
    }

    public static void unload() {
        synchronized (LOCK) {
            if (sHandle != 0L) {
                nativeClose(sHandle);
                sHandle = 0L;
                sLoadedPath = null;
                sLoadedThreads = 0;
            }
        }
    }

    private static native long nativeOpen(String modelPath, int threads);
    private static native String nativeTranscribe(long handle, float[] pcm, String lang);
    private static native void nativeClose(long handle);
}