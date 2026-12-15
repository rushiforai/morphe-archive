package app.patchlab.music.aidj;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/**
 * Upgraded Android TTS client with:
 * - Persistent warm TextToSpeech instance (eliminates 600-1500ms cold init on every utterance!)
 * - Neural-first voice selection: prefers high-quality Google Neural/Network voices when available
 *   with automatic instant fallback to the best offline local voice if synthesis fails offline.
 * - Native speech rate & pitch control (`nativeSpeedApplied = true`), avoiding WSOLA artifacts.
 */
final class AndroidTtsClient {
    private static final int MAX_WAV_BYTES = 8 * 1024 * 1024;

    private final Object synthesisLock = new Object();
    private final AtomicInteger utteranceSeq = new AtomicInteger(1);
    private volatile TextToSpeech warmEngine;
    private volatile boolean warmReady = false;

    GeminiTtsClient.TtsResult synthesize(Context context, String text, String language,
                                        BooleanSupplier cancelled) {
        long start = SystemClock.elapsedRealtime();
        if (context == null || Looper.myLooper() == Looper.getMainLooper()) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Voz de Android no disponible", "Android voice unavailable"), 0);
        }
        String spoken = VoiceProviderManager.cleanTextForTts(text);
        if (spoken.isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Guión vacío", "Empty script"), 0);
        }

        synchronized (synthesisLock) {
            TextToSpeech tts = ensureWarmEngine(context, cancelled);
            if (tts == null) {
                return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("No se pudo iniciar la voz de Android", "Could not initialize Android voice"),
                        SystemClock.elapsedRealtime() - start);
            }

            Locale targetLocale = resolvePreferredLocale(language);
            List<Voice> candidates = selectRankedVoices(tts.getVoices(), targetLocale);
            if (candidates.isEmpty()) {
                int langRes = tts.setLanguage(targetLocale);
                if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    return GeminiTtsClient.TtsResult.fail(0,
                            DjI18n.t("Descarga una voz para ", "Download a voice for ") + targetLocale.getDisplayLanguage()
                                    + DjI18n.t(" en Ajustes de Android", " in Android Settings"),
                            SystemClock.elapsedRealtime() - start);
                }
                return synthesizeWithCurrentVoice(context, tts, spoken, start, cancelled);
            }

            // Try top candidate first (typically Google Neural/Network voice if available),
            // and if it fails (e.g. device offline), automatically fall back to the best offline voice!
            GeminiTtsClient.TtsResult lastErr = null;
            int attempts = Math.min(2, candidates.size());
            for (int i = 0; i < attempts; i++) {
                if (cancelled != null && cancelled.getAsBoolean()) {
                    return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Voz cancelada", "Voice cancelled"), SystemClock.elapsedRealtime() - start);
                }
                Voice chosen = candidates.get(i);
                if (tts.setVoice(chosen) != TextToSpeech.SUCCESS) continue;
                GeminiTtsClient.TtsResult res = synthesizeWithCurrentVoice(context, tts, spoken, start, cancelled);
                if (res.ok) return res;
                lastErr = res;
            }
            return lastErr != null ? lastErr : GeminiTtsClient.TtsResult.fail(
                    0, DjI18n.t("La voz de Android no pudo generar el audio", "Android voice could not generate audio"), SystemClock.elapsedRealtime() - start);
        }
    }

    private GeminiTtsClient.TtsResult synthesizeWithCurrentVoice(
            Context context, TextToSpeech tts, String spoken, long start, BooleanSupplier cancelled
    ) {
        File output = null;
        try {
            float speed = Math.max(0.80f, Math.min(1.30f, DjSettings.getVoiceSpeed()));
            float pitch = Math.max(0.88f, Math.min(1.14f, DjSettings.getVoicePitch()));
            tts.setSpeechRate(speed);
            tts.setPitch(pitch);

            output = File.createTempFile("patchlab-dj-", ".wav", context.getCacheDir());
            String uttId = "patchlab-dj-" + utteranceSeq.incrementAndGet();
            CountDownLatch finished = new CountDownLatch(1);
            AtomicBoolean success = new AtomicBoolean();
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) {
                    if (uttId.equals(id)) {
                        success.set(true);
                        finished.countDown();
                    }
                }
                @Override public void onError(String id) {
                    if (uttId.equals(id)) finished.countDown();
                }
                @Override public void onError(String id, int errorCode) {
                    if (uttId.equals(id)) finished.countDown();
                }
            });

            if (tts.synthesizeToFile(spoken, new Bundle(), output, uttId) != TextToSpeech.SUCCESS
                    || !await(finished, 18_000, cancelled) || !success.get()) {
                tts.stop();
                return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("La voz de Android no pudo generar el audio", "Android voice could not generate audio"),
                        SystemClock.elapsedRealtime() - start);
            }
            try (FileInputStream input = new FileInputStream(output)) {
                byte[] wav = VoiceProviderManager.readBytes(input, MAX_WAV_BYTES);
                if (!DjAudioEngine.isWav(wav)) {
                    return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("La voz de Android no generó un WAV válido", "Android voice did not produce a valid WAV"),
                            SystemClock.elapsedRealtime() - start);
                }
                return GeminiTtsClient.TtsResult.success(wav, "audio/wav",
                        SystemClock.elapsedRealtime() - start, true);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Voz cancelada", "Voice cancelled"), SystemClock.elapsedRealtime() - start);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Error de voz Android: ", "Android voice error: ") + e.getClass().getSimpleName(),
                    SystemClock.elapsedRealtime() - start);
        } finally {
            if (output != null) output.delete();
        }
    }

    private TextToSpeech ensureWarmEngine(Context context, BooleanSupplier cancelled) {
        if (warmEngine != null && warmReady) {
            return warmEngine;
        }
        Context appCtx = context.getApplicationContext();
        if (appCtx == null) appCtx = context;
        final Context targetCtx = appCtx;

        Handler main = new Handler(Looper.getMainLooper());
        CountDownLatch initialized = new CountDownLatch(1);
        AtomicBoolean ready = new AtomicBoolean();
        TextToSpeech[] created = new TextToSpeech[1];

        main.post(() -> {
            try {
                created[0] = new TextToSpeech(targetCtx, status -> {
                    ready.set(status == TextToSpeech.SUCCESS);
                    initialized.countDown();
                });
            } catch (RuntimeException e) {
                initialized.countDown();
            }
        });
        try {
            if (!await(initialized, 8_000, cancelled) || !ready.get() || created[0] == null) {
                if (created[0] != null) {
                    final TextToSpeech failed = created[0];
                    main.post(() -> { try { failed.shutdown(); } catch (Throwable ignored) {} });
                }
                return null;
            }
            warmEngine = created[0];
            warmReady = true;
            return warmEngine;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    void shutdown() {
        TextToSpeech engine = warmEngine;
        warmEngine = null;
        warmReady = false;
        if (engine != null) {
            try {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try { engine.stop(); } catch (Throwable ignored) {}
                    try { engine.shutdown(); } catch (Throwable ignored) {}
                });
            } catch (Throwable ignored) {}
        }
    }

    private static Locale resolvePreferredLocale(String language) {
        if (language != null && language.toLowerCase(Locale.ROOT).startsWith("en")) {
            return Locale.US;
        }
        Locale device = Locale.getDefault();
        if (device != null && "es".equalsIgnoreCase(device.getLanguage())) {
            return device;
        }
        return Locale.forLanguageTag("es-US");
    }

    /**
     * Picks up to 2 voices: best overall (preferring Google Neural/Network very-high-quality voice)
     * plus best guaranteed-offline voice as automatic secondary fallback.
     */
    private static List<Voice> selectRankedVoices(Set<Voice> voices, Locale targetLocale) {
        List<Voice> result = new ArrayList<>();
        if (voices == null || voices.isEmpty()) return result;

        String targetLang = targetLocale.getLanguage();
        List<Voice> matching = new ArrayList<>();
        for (Voice v : voices) {
            if (v == null || v.getLocale() == null) continue;
            if (!targetLang.equalsIgnoreCase(v.getLocale().getLanguage())) continue;
            Set<String> features = v.getFeatures();
            if (features != null && features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
                continue;
            }
            matching.add(v);
        }
        if (matching.isEmpty()) return result;

        Comparator<Voice> ranker = Comparator
                .<Voice>comparingInt(v -> scoreVoice(v, targetLocale))
                .reversed()
                .thenComparing(Voice::getName);

        matching.sort(ranker);
        Voice bestOverall = matching.get(0);
        result.add(bestOverall);

        if (bestOverall.isNetworkConnectionRequired()) {
            for (Voice v : matching) {
                if (!v.isNetworkConnectionRequired()) {
                    result.add(v);
                    break;
                }
            }
        }
        return result;
    }

    private static int scoreVoice(Voice v, Locale target) {
        int score = v.getQuality(); // 100..500 (QUALITY_VERY_HIGH = 500)
        String name = v.getName() == null ? "" : v.getName().toLowerCase(Locale.ROOT);
        Locale loc = v.getLocale();

        // Exact locale match bonus, plus Latin American Spanish preference over Spain when target is es-US/es-CO/es-MX
        if (loc.equals(target)) {
            score += 90;
        } else if ("es".equalsIgnoreCase(target.getLanguage())) {
            String country = loc.getCountry().toUpperCase(Locale.ROOT);
            if ("CO".equals(country) || "MX".equals(country) || "US".equals(country) || "AR".equals(country)) {
                score += 65;
            }
        }
        // Google Neural / Wavenet / Network high-fidelity voices sound dramatically more human
        if (name.contains("neural") || name.contains("wavenet") || name.contains("network")) {
            score += 110;
        }
        // Prefer lower latency among equal-quality voices
        if (v.getLatency() <= Voice.LATENCY_NORMAL) {
            score += 20;
        }
        return score;
    }

    private static boolean await(CountDownLatch latch, long timeoutMs, BooleanSupplier cancelled)
            throws InterruptedException {
        long deadline = SystemClock.elapsedRealtime() + timeoutMs;
        while (SystemClock.elapsedRealtime() < deadline
                && (cancelled == null || !cancelled.getAsBoolean())) {
            if (latch.await(80, TimeUnit.MILLISECONDS)) return true;
        }
        return false;
    }
}
