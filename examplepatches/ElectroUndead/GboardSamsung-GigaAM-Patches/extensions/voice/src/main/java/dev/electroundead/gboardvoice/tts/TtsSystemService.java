package dev.electroundead.gboardvoice.tts;

import android.media.AudioFormat;
import android.os.SystemClock;
import android.speech.tts.SynthesisCallback;
import android.speech.tts.SynthesisRequest;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeechService;
import android.speech.tts.Voice;
import android.util.Log;

import dev.electroundead.gboardvoice.VoiceSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Registers Gboard ASR's built-in Silero v5 (RuVoice) and Sherpa-ONNX Piper offline voices
 * as a standard Android system {@link TextToSpeechService}, allowing any third-party app
 * (e-book readers, TalkBack, browsers) to use the downloaded voices without external apps.
 */
public final class TtsSystemService extends TextToSpeechService {
    private static final String TAG = "GboardTtsSysSvc";
    private static final long READY_CACHE_TTL_MS = 3000L;

    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private volatile long lastReadyCheckMs = 0L;
    private volatile boolean cachedSileroReady = false;
    private volatile boolean cachedSherpaReady = false;

    private void refreshReadyCacheIfNeeded() {
        long now = SystemClock.uptimeMillis();
        if (now - lastReadyCheckMs < READY_CACHE_TTL_MS && lastReadyCheckMs > 0L) {
            return;
        }
        try {
            cachedSileroReady = SileroTtsEngine.isInstalled(this);
        } catch (Throwable ignored) {
            cachedSileroReady = false;
        }
        try {
            cachedSherpaReady = SherpaTtsEngine.hasAnyInstalledVoice(this);
        } catch (Throwable ignored) {
            cachedSherpaReady = false;
        }
        lastReadyCheckMs = now;
    }

    @Override
    protected int onIsLanguageAvailable(String lang, String country, String variant) {
        try {
            refreshReadyCacheIfNeeded();
            if (!cachedSileroReady && !cachedSherpaReady) {
                return TextToSpeech.LANG_MISSING_DATA;
            }
            String l = lang != null ? lang.toLowerCase(Locale.ROOT) : "";
            if (l.startsWith("ru") || l.startsWith("uk") || l.startsWith("en")) {
                return TextToSpeech.LANG_COUNTRY_AVAILABLE;
            }
            return TextToSpeech.LANG_AVAILABLE;
        } catch (Throwable t) {
            Log.w(TAG, "onIsLanguageAvailable failed", t);
            return TextToSpeech.LANG_NOT_SUPPORTED;
        }
    }

    @Override
    public List<Voice> onGetVoices() {
        try {
            refreshReadyCacheIfNeeded();
            if (!cachedSileroReady && !cachedSherpaReady) {
                return Collections.emptyList();
            }
            List<Voice> voices = new ArrayList<>(3);
            voices.add(new Voice(
                    "gboard-asr-ru-RU",
                    new Locale("ru", "RU"),
                    Voice.QUALITY_HIGH,
                    Voice.LATENCY_NORMAL,
                    false,
                    Collections.emptySet()));
            if (cachedSherpaReady) {
                voices.add(new Voice(
                        "gboard-asr-en-US",
                        Locale.US,
                        Voice.QUALITY_HIGH,
                        Voice.LATENCY_NORMAL,
                        false,
                        Collections.emptySet()));
                voices.add(new Voice(
                        "gboard-asr-uk-UA",
                        new Locale("uk", "UA"),
                        Voice.QUALITY_HIGH,
                        Voice.LATENCY_NORMAL,
                        false,
                        Collections.emptySet()));
            }
            return voices;
        } catch (Throwable t) {
            Log.w(TAG, "onGetVoices failed", t);
            return Collections.emptyList();
        }
    }

    @Override
    protected String[] onGetLanguage() {
        try {
            refreshReadyCacheIfNeeded();
            if (TtsBridge.shouldUseBuiltinSilero(this) && cachedSileroReady) {
                return new String[]{"rus", "RUS", ""};
            }
            SherpaTtsEngine.VoiceModel v = SherpaTtsEngine.resolveActiveVoice(this);
            if (v != null && "en".equals(v.lang)) return new String[]{"eng", "USA", ""};
            if (v != null && "uk".equals(v.lang)) return new String[]{"ukr", "UKR", ""};
        } catch (Throwable ignored) {
        }
        return new String[]{"rus", "RUS", ""};
    }

    @Override
    protected int onLoadLanguage(String lang, String country, String variant) {
        return onIsLanguageAvailable(lang, country, variant);
    }

    @Override
    protected void onStop() {
        cancelled.set(true);
    }

    @Override
    protected void onSynthesizeText(SynthesisRequest request, SynthesisCallback callback) {
        if (request == null || callback == null) return;
        cancelled.set(false);
        try {
            CharSequence cs = request.getCharSequenceText();
            String text = cs != null ? cs.toString().trim() : "";
            if (text.isEmpty()) {
                callback.done();
                return;
            }
            if (VoiceSettings.isTtsSmartClean(this)) {
                text = TtsTextCleaner.cleanForSpeech(text);
            }
            if (text.isEmpty()) {
                callback.done();
                return;
            }

            int reqRate = request.getSpeechRate();
            float speed = reqRate > 0
                    ? Math.max(0.5f, Math.min(2.0f, reqRate / 100f))
                    : VoiceSettings.getTtsSpeechRate(this);
            final boolean[] started = {false};

            boolean useSilero = TtsBridge.shouldUseBuiltinSilero(this) && SileroTtsEngine.isInstalled(this);
            SherpaTtsEngine.PcmChunkSink sink = (sr, pcm, len) -> {
                if (cancelled.get()) return false;
                if (!started[0]) {
                    callback.start(sr, AudioFormat.ENCODING_PCM_16BIT, 1);
                    started[0] = true;
                }
                int maxChunk = Math.max(1024, callback.getMaxBufferSize());
                int off = 0;
                while (off < len && !cancelled.get()) {
                    int n = Math.min(maxChunk, len - off);
                    if (callback.audioAvailable(pcm, off, n) != TextToSpeech.SUCCESS) {
                        return false;
                    }
                    off += n;
                }
                return !cancelled.get();
            };

            boolean ok = useSilero
                    ? SileroTtsEngine.synthesizeForSystemService(this, text, speed, cancelled, sink)
                    : SherpaTtsEngine.synthesizeForSystemService(this, text, speed, cancelled, sink);

            if (ok || started[0]) {
                callback.done();
            } else {
                callback.error();
            }
        } catch (Throwable t) {
            Log.e(TAG, "onSynthesizeText failed", t);
            try {
                callback.error();
            } catch (Throwable ignored) {
            }
        }
    }
}
