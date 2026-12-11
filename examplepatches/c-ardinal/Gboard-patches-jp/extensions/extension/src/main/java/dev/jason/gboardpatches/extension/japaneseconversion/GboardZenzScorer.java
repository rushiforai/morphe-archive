package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * {@link CandidateScorer} backed by zenz-v3.2-xsmall over llama.cpp. The engine is created on the
 * first call (on the scoring thread): assets are installed, the library loaded and the model read.
 * After a failure it waits {@link #RETRY_DELAY_MS} before trying again.
 */
final class GboardZenzScorer implements CandidateScorer {
    private static final int THREADS = 2;
    private static final long RETRY_DELAY_MS = 60_000L;
    private static final GboardZenzScorer INSTANCE = new GboardZenzScorer();

    private long handle;
    private long failedAt = -1;

    private GboardZenzScorer() {
    }

    static GboardZenzScorer instance() {
        return INSTANCE;
    }

    @Override
    public synchronized float[] score(Context context, String leftContext, String reading,
            List<String> candidates) {
        long engine = engine(context);
        if (engine == 0) {
            return null;
        }
        byte[][] texts = new byte[candidates.size()][];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = candidates.get(i).getBytes(StandardCharsets.UTF_8);
        }
        byte[] prompt = ZenzPrompt.build(leftContext, reading).getBytes(StandardCharsets.UTF_8);
        return GboardZenzNative.nativeScore(engine, prompt, texts);
    }

    private long engine(Context context) {
        if (handle != 0) {
            return handle;
        }
        if (failedAt >= 0 && SystemClock.elapsedRealtime() - failedAt < RETRY_DELAY_MS) {
            return 0;
        }
        long start = SystemClock.elapsedRealtime();
        try {
            if (!GboardZenzAssets.supportsAbi()) {
                throw new UnsatisfiedLinkError("zenz only supports " + GboardZenzAssets.ABI);
            }
            GboardZenzAssets.Installed installed = GboardZenzAssets.install(context);
            System.load(installed.library.getAbsolutePath());
            long created = GboardZenzNative.nativeCreate(installed.model.getAbsolutePath(), THREADS);
            if (created == 0) {
                throw new IllegalStateException("llama.cpp could not load " + installed.model);
            }
            handle = created;
            failedAt = -1;
            Log.i(GboardJapaneseCandidatePipeline.TAG, "zenz: engine ready in "
                    + (SystemClock.elapsedRealtime() - start) + " ms");
        } catch (Throwable failure) {
            failedAt = SystemClock.elapsedRealtime();
            Log.w(GboardJapaneseCandidatePipeline.TAG, "zenz: engine unavailable", failure);
        }
        return handle;
    }
}
