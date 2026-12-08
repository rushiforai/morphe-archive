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
import java.util.Comparator;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/** Renders an installed Android voice to WAV for the DJ's existing mixer. */
final class AndroidTtsClient {
    private static final int MAX_WAV_BYTES = 8 * 1024 * 1024;

    GeminiTtsClient.TtsResult synthesize(Context context, String text, String language,
                                        BooleanSupplier cancelled) {
        long start = SystemClock.elapsedRealtime();
        if (context == null || Looper.myLooper() == Looper.getMainLooper()) {
            return GeminiTtsClient.TtsResult.fail(0, "Voz de Android no disponible", 0);
        }

        Handler main = new Handler(Looper.getMainLooper());
        CountDownLatch initialized = new CountDownLatch(1);
        AtomicBoolean ready = new AtomicBoolean();
        AtomicReference<TextToSpeech> engine = new AtomicReference<>();
        File output = null;
        try {
            main.post(() -> {
                try {
                    engine.set(new TextToSpeech(context, status -> main.post(() -> {
                        ready.set(status == TextToSpeech.SUCCESS);
                        initialized.countDown();
                    })));
                } catch (RuntimeException e) {
                    initialized.countDown();
                }
            });
            if (!await(initialized, 8_000, cancelled) || !ready.get() || engine.get() == null) {
                return GeminiTtsClient.TtsResult.fail(0, "No se pudo iniciar la voz de Android", 0);
            }
            TextToSpeech tts = engine.get();
            Locale locale = Locale.forLanguageTag(language);
            Set<Voice> voices = tts.getVoices();
            Voice voice = voices == null ? null : voices.stream()
                    .filter(v -> !v.isNetworkConnectionRequired()
                            && v.getLocale().getLanguage().equals(locale.getLanguage())
                            && (v.getFeatures() == null
                            || !v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)))
                    .min(Comparator.<Voice>comparingInt(v -> v.getLocale().equals(locale) ? 0 : 1)
                            .thenComparing(Comparator.comparingInt(Voice::getQuality).reversed())
                            .thenComparing(Voice::getName))
                    .orElse(null);
            if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS) {
                return GeminiTtsClient.TtsResult.fail(0,
                        "Descarga una voz sin conexión para " + locale.getDisplayLanguage() + " en Ajustes de Android", 0);
            }

            output = File.createTempFile("patchlab-dj-", ".wav", context.getCacheDir());
            CountDownLatch finished = new CountDownLatch(1);
            AtomicBoolean success = new AtomicBoolean();
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) {
                    success.set(true);
                    finished.countDown();
                }
                @Override public void onError(String id) { finished.countDown(); }
            });
            String spoken = text.replaceAll("<[^>]{1,80}>", ", ").trim();
            if (tts.synthesizeToFile(spoken, new Bundle(), output, "patchlab-dj") != TextToSpeech.SUCCESS
                    || !await(finished, 20_000, cancelled) || !success.get()) {
                tts.stop();
                return GeminiTtsClient.TtsResult.fail(0, "La voz de Android no pudo generar el audio",
                        SystemClock.elapsedRealtime() - start);
            }
            try (FileInputStream input = new FileInputStream(output)) {
                byte[] wav = VoiceProviderManager.readBytes(input, MAX_WAV_BYTES);
                if (!DjAudioEngine.isWav(wav)) {
                    return GeminiTtsClient.TtsResult.fail(0, "La voz de Android no generó un WAV válido", 0);
                }
                return GeminiTtsClient.TtsResult.success(wav, "audio/wav", SystemClock.elapsedRealtime() - start);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return GeminiTtsClient.TtsResult.fail(0, "Voz cancelada", 0);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "Error de voz Android: " + e.getClass().getSimpleName(), 0);
        } finally {
            // Run after construction even when initialization timed out or was cancelled.
            main.post(() -> {
                TextToSpeech tts = engine.getAndSet(null);
                if (tts != null) tts.shutdown();
            });
            if (output != null) output.delete();
        }
    }

    private static boolean await(CountDownLatch latch, long timeoutMs, BooleanSupplier cancelled)
            throws InterruptedException {
        long deadline = SystemClock.elapsedRealtime() + timeoutMs;
        while (SystemClock.elapsedRealtime() < deadline
                && (cancelled == null || !cancelled.getAsBoolean())) {
            if (latch.await(100, TimeUnit.MILLISECONDS)) return true;
        }
        return false;
    }
}
