package org.ungoogled.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Synthesized navigation alert chimes & female voice warning ("Blitzer!").
 * Plays over Bluetooth / Android Auto / speaker while ducking background music,
 * with user-selectable speed trap alert tones and reliable MODE_STREAM playback.
 *
 * Uses named static classes exclusively (zero anonymous/lambda risks on D8).
 */
final class Chime {
    private Chime() {}

    static final int SOUND_BLITZER_BEEP = 0;
    static final int SOUND_VOICE_BLITZER = 1;
    static final int SOUND_SOFT_BELL = 2;
    static final int SOUND_SONAR_PING = 3;
    static final int SOUND_URGENT_PULSE = 4;
    static final int SOUND_SILENT = 5;

    static final String[] MOBILE_SOUND_LABELS = {
            "Classic double beep",
            "Voice alert (\"Blitzer!\")",
            "Soft acoustic bell",
            "Sonar proximity ping",
            "Urgent highway pulse",
            "Silent (visual alert only)",
    };

    static String[] mobileSoundLabels() {
        if (!I18n.isGerman()) return MOBILE_SOUND_LABELS;
        return new String[] {
                "Klassischer Doppelton",
                "Sprachansage (\"Blitzer!\")",
                "Sanfte Glocke",
                "Sonar-Ping",
                "Dringender Autobahn-Puls",
                "Lautlos (nur optische Warnung)",
        };
    }

    private static final int RATE = 44100;
    private static final int MODE_BELL = -1;
    private static final String VOICE_WORD = "Blitzer!";
    private static final String UTTERANCE_ID = "ua_blitzer_voice";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(new AudioThreadFactory());

    private static final Object TTS_LOCK = new Object();
    private static TextToSpeech ttsEngine;
    private static volatile boolean ttsInitializing;
    private static volatile boolean ttsReady;
    private static volatile boolean ttsInitFailed;
    private static volatile long pendingVoiceAtElapsed;
    private static volatile boolean pendingVoiceForceAudio;
    private static volatile AudioManager ttsAudioManager;
    private static volatile AudioFocusRequest ttsFocusRequest;
    private static final FocusReleaseRunnable FOCUS_RELEASE = new FocusReleaseRunnable();

    /** Over the speed limit: two rising notes, a soft "ding-ding". */
    static void speeding() {
        play(new float[]{988f, 1319f}, 150, 30, MODE_BELL, false);
    }

    /** A camera ahead: three quick high notes, unlike the speeding chime. */
    static void camera() {
        play(new float[]{1568f, 1568f, 2093f}, 110, 50, MODE_BELL, false);
    }

    /** A speed trap ahead: plays the user's selected speed-trap alert tone. */
    static void mobileCamera() {
        mobileCamera(false);
    }

    /** Speed trap ahead, optionally forcing audio (Test Navigation Mode). */
    static void mobileCamera(boolean forceAudio) {
        int sound = MobileSpeedCameras.MOBILE_SOUND;
        if (sound == SOUND_SILENT) return;
        if (sound == SOUND_VOICE_BLITZER) {
            speakBlitzer(forceAudio);
            return;
        }
        play(null, 0, 0, sound, forceAudio);
    }

    /** Immediately previews a sound choice from Settings (bypasses NavMute & uses MEDIA stream). */
    static void previewMobileSound(int soundIdx) {
        if (soundIdx == SOUND_SILENT) return;
        if (soundIdx == SOUND_VOICE_BLITZER) {
            speakBlitzer(true);
            return;
        }
        play(null, 0, 0, soundIdx, true);
    }

    /** Pre-warms TextToSpeech when voice mode is opened or selected so playback has zero lag. */
    static void warmUpVoice(Context c) {
        Context app = c != null ? c.getApplicationContext() : Shapes.appContext();
        if (app == null) return;
        MAIN.post(new TtsWarmUpTask(app, false, false));
    }

    /** A Waze alert ahead: down a note and back up, unlike the other two. */
    static void alert() {
        play(new float[]{1319f, 988f, 1319f}, 130, 40, MODE_BELL, false);
    }

    private static void speakBlitzer(boolean forceAudio) {
        if (!forceAudio && NavMute.muted()) {
            android.util.Log.i("UA", "chime: voice alert skipped (navigation is muted)");
            return;
        }
        Context app = Shapes.appContext();
        if (app == null) {
            play(null, 0, 0, SOUND_BLITZER_BEEP, forceAudio);
            return;
        }
        MAIN.post(new TtsWarmUpTask(app, true, forceAudio));
    }

    private static void handleTtsWarmUpOrSpeak(Context app, boolean speakNow, boolean forceAudio) {
        TextToSpeech engine;
        boolean ready;
        boolean failed;
        synchronized (TTS_LOCK) {
            if (ttsEngine == null && !ttsInitializing && !ttsInitFailed) {
                ttsInitializing = true;
                try {
                    ttsEngine = new TextToSpeech(app, new TtsInitListener());
                } catch (Throwable t) {
                    android.util.Log.w("UA", "chime: TextToSpeech init failed", t);
                    ttsInitializing = false;
                    ttsInitFailed = true;
                    ttsEngine = null;
                }
            }
            engine = ttsEngine;
            ready = ttsReady;
            failed = ttsInitFailed;
            if (speakNow && !ready && !failed) {
                pendingVoiceAtElapsed = SystemClock.elapsedRealtime();
                pendingVoiceForceAudio = forceAudio;
            }
        }
        if (!speakNow) return;
        if (failed) {
            play(null, 0, 0, SOUND_BLITZER_BEEP, forceAudio);
            return;
        }
        if (ready && engine != null) {
            if (!speakWithEngine(app, engine, forceAudio)) {
                play(null, 0, 0, SOUND_BLITZER_BEEP, forceAudio);
            }
        }
    }

    private static boolean speakWithEngine(Context app, TextToSpeech tts, boolean forceAudio) {
        try {
            boolean useNavBus = MobileSpeedCameras.isNavigating() && !forceAudio;
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(useNavBus
                            ? AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE
                            : AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            tts.setAudioAttributes(attrs);
            configureFemaleGermanVoice(tts);

            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                abandonTtsFocus();
                AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(attrs)
                        .build();
                am.requestAudioFocus(focus);
                ttsAudioManager = am;
                ttsFocusRequest = focus;
                MAIN.removeCallbacks(FOCUS_RELEASE);
                MAIN.postDelayed(FOCUS_RELEASE, 3200L);
            }

            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);
            int res = tts.speak(VOICE_WORD, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID);
            if (res == TextToSpeech.SUCCESS) {
                return true;
            }
            abandonTtsFocus();
        } catch (Throwable t) {
            android.util.Log.w("UA", "chime: TTS speak error", t);
            abandonTtsFocus();
        }
        return false;
    }

    private static void configureFemaleGermanVoice(TextToSpeech tts) {
        try {
            int deAvail = tts.isLanguageAvailable(Locale.GERMANY);
            if (deAvail >= TextToSpeech.LANG_AVAILABLE) {
                tts.setLanguage(Locale.GERMANY);
            } else if (tts.isLanguageAvailable(Locale.GERMAN) >= TextToSpeech.LANG_AVAILABLE) {
                tts.setLanguage(Locale.GERMAN);
            }
        } catch (Throwable ignored) {}

        if (Build.VERSION.SDK_INT >= 21) {
            try {
                Set<Voice> voices = tts.getVoices();
                if (voices != null && !voices.isEmpty()) {
                    Voice best = null;
                    int bestScore = Integer.MIN_VALUE;
                    for (Voice v : voices) {
                        if (v == null || v.getLocale() == null) continue;
                        String lang = v.getLocale().getLanguage();
                        boolean isDe = "de".equalsIgnoreCase(lang);
                        boolean isEn = "en".equalsIgnoreCase(lang);
                        if (!isDe && !isEn) continue;

                        int score = isDe ? 100 : 10;
                        if (!v.isNetworkConnectionRequired()) score += 40;
                        if (v.getQuality() >= Voice.QUALITY_HIGH) score += 12;

                        String name = v.getName() != null ? v.getName().toLowerCase(Locale.ROOT) : "";
                        Set<String> feats = v.getFeatures();
                        boolean hasFemaleFeat = false;
                        boolean hasMaleFeat = false;
                        if (feats != null) {
                            for (String f : feats) {
                                if (f == null) continue;
                                String fl = f.toLowerCase(Locale.ROOT);
                                if (fl.contains("female")) hasFemaleFeat = true;
                                else if (fl.contains("male")) hasMaleFeat = true;
                            }
                        }
                        if (hasFemaleFeat
                                || name.contains("female")
                                || name.contains("-f-")
                                || name.contains("_f_")
                                || name.contains("woman")
                                || name.contains("frau")
                                || name.contains("deg")
                                || name.contains("nfh")
                                || name.contains("anna")
                                || name.contains("petra")
                                || name.contains("katrin")
                                || name.contains("marlene")
                                || name.contains("vicki")
                                || name.contains("hedda")) {
                            score += 60;
                        }
                        if (hasMaleFeat
                                || name.contains("male")
                                || name.contains("-m-")
                                || name.contains("_m_")
                                || name.contains("deb")
                                || name.contains("dfc")
                                || name.contains("mann")
                                || name.contains("stefan")
                                || name.contains("hans")) {
                            score -= 55;
                        }
                        if (score > bestScore) {
                            bestScore = score;
                            best = v;
                        }
                    }
                    if (best != null) {
                        tts.setVoice(best);
                    }
                }
            } catch (Throwable ignored) {}
        }

        try {
            tts.setPitch(1.22f);
            tts.setSpeechRate(1.06f);
        } catch (Throwable ignored) {}
    }

    private static void abandonTtsFocus() {
        MAIN.removeCallbacks(FOCUS_RELEASE);
        AudioManager am = ttsAudioManager;
        AudioFocusRequest req = ttsFocusRequest;
        ttsAudioManager = null;
        ttsFocusRequest = null;
        if (am != null && req != null) {
            try { am.abandonAudioFocusRequest(req); } catch (Throwable ignored) {}
        }
    }

    private static void play(float[] notes, int noteMs, int gapMs, int mode, boolean forceAudio) {
        if (!forceAudio && NavMute.muted()) {
            android.util.Log.i("UA", "chime: navigation is muted");
            return;
        }
        AUDIO.execute(new PlayTask(notes, noteMs, gapMs, mode, forceAudio));
    }

    /** Bell-like notes: a sine with a little of its octave, a 6 ms rise and a fast decay. */
    private static short[] synthBell(float[] notes, int noteMs, int gapMs) {
        int note = RATE * noteMs / 1000, gap = RATE * gapMs / 1000, rise = RATE * 6 / 1000;
        short[] out = new short[notes.length * (note + gap)];
        for (int n = 0; n < notes.length; n++) {
            int base = n * (note + gap);
            double w = 2 * Math.PI * notes[n] / RATE;
            for (int i = 0; i < note; i++) {
                double env = (i < rise ? i / (double) rise : 1.0) * Math.exp(-4.0 * i / note);
                double s = Math.sin(w * i) + 0.25 * Math.sin(2 * w * i);
                out[base + i] = (short) (s / 1.25 * env * 0.78 * Short.MAX_VALUE);
            }
        }
        return out;
    }

    private static short[] synthMobileSound(int soundIdx) {
        switch (soundIdx) {
            case SOUND_SOFT_BELL:
                return synthSoftBell();
            case SOUND_SONAR_PING:
                return synthSonarPing();
            case SOUND_URGENT_PULSE:
                return synthUrgentPulse();
            default:
                return synthBlitzerDoubleBeep();
        }
    }

    /** Option 0 (Standard): Classic crisp double beep (Blitzer.de style). */
    private static short[] synthBlitzerDoubleBeep() {
        int[] durMs = {115, 160};
        int[] gapMs = {75, 25};
        int total = 0;
        for (int i = 0; i < durMs.length; i++) total += RATE * (durMs[i] + gapMs[i]) / 1000;
        short[] out = new short[total];
        int offset = 0;
        int rise = RATE * 5 / 1000;
        int fall = RATE * 14 / 1000;
        double w = 2.0 * Math.PI * 1865.0 / RATE;
        for (int n = 0; n < durMs.length; n++) {
            int note = RATE * durMs[n] / 1000;
            int gap = RATE * gapMs[n] / 1000;
            for (int i = 0; i < note; i++) {
                double env = 1.0;
                if (i < rise) env = i / (double) rise;
                else if (i > note - fall) env = (note - i) / (double) fall;
                double sig = Math.sin(w * i) + 0.22 * Math.sin(2.0 * w * i);
                double sample = (sig / 1.22) * env * 0.88 * Short.MAX_VALUE;
                out[offset + i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sample)));
            }
            offset += note + gap;
        }
        return out;
    }

    /** Option 2: Warm, subtle two-tone acoustic chime (G5 -> C6) easy on the ears at night. */
    private static short[] synthSoftBell() {
        float[] freqs = {784f, 1046.5f};
        int[] durMs = {160, 260};
        int[] gapMs = {35, 25};
        int total = 0;
        for (int i = 0; i < durMs.length; i++) total += RATE * (durMs[i] + gapMs[i]) / 1000;
        short[] out = new short[total];
        int offset = 0;
        int rise = RATE * 8 / 1000;
        for (int n = 0; n < durMs.length; n++) {
            int note = RATE * durMs[n] / 1000;
            int gap = RATE * gapMs[n] / 1000;
            double w = 2.0 * Math.PI * freqs[n] / RATE;
            for (int i = 0; i < note; i++) {
                double env = (i < rise ? i / (double) rise : 1.0) * Math.exp(-3.8 * i / note);
                double sig = Math.sin(w * i) + 0.28 * Math.sin(2.0 * w * i) + 0.08 * Math.sin(3.0 * w * i);
                double sample = (sig / 1.36) * env * 0.82 * Short.MAX_VALUE;
                out[offset + i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sample)));
            }
            offset += note + gap;
        }
        return out;
    }

    /** Option 3: Crisp proximity sonar ping with a soft resonant echo. */
    private static short[] synthSonarPing() {
        int[] durMs = {210, 230};
        int[] gapMs = {85, 20};
        double[] amp = {0.88, 0.42};
        int total = 0;
        for (int i = 0; i < durMs.length; i++) total += RATE * (durMs[i] + gapMs[i]) / 1000;
        short[] out = new short[total];
        int offset = 0;
        int rise = RATE * 5 / 1000;
        double w = 2.0 * Math.PI * 1046.5 / RATE;
        for (int n = 0; n < durMs.length; n++) {
            int note = RATE * durMs[n] / 1000;
            int gap = RATE * gapMs[n] / 1000;
            for (int i = 0; i < note; i++) {
                double env = (i < rise ? i / (double) rise : 1.0) * Math.exp(-5.0 * i / note);
                double sig = Math.sin(w * i) + 0.18 * Math.sin(2.0 * w * i);
                double sample = (sig / 1.18) * env * amp[n] * Short.MAX_VALUE;
                out[offset + i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sample)));
            }
            offset += note + gap;
        }
        return out;
    }

    /** Option 4: High-contrast 4-pulse ascending warning staccato for noisy highway cabins. */
    private static short[] synthUrgentPulse() {
        float[] freqs = {1318.5f, 1568f, 1975.5f, 2349f};
        int note = RATE * 75 / 1000;
        int gap = RATE * 38 / 1000;
        int rise = RATE * 4 / 1000;
        int fall = RATE * 10 / 1000;
        short[] out = new short[freqs.length * (note + gap)];
        for (int n = 0; n < freqs.length; n++) {
            int base = n * (note + gap);
            double w = 2.0 * Math.PI * freqs[n] / RATE;
            for (int i = 0; i < note; i++) {
                double env = 1.0;
                if (i < rise) env = i / (double) rise;
                else if (i > note - fall) env = (note - i) / (double) fall;
                double sig = Math.sin(w * i) + 0.35 * Math.sin(2.0 * w * i) + 0.15 * Math.sin(3.0 * w * i);
                double sample = (sig / 1.50) * env * 0.94 * Short.MAX_VALUE;
                out[base + i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(sample)));
            }
        }
        return out;
    }

    private static final class TtsWarmUpTask implements Runnable {
        private final Context app;
        private final boolean speakNow;
        private final boolean forceAudio;

        TtsWarmUpTask(Context app, boolean speakNow, boolean forceAudio) {
            this.app = app;
            this.speakNow = speakNow;
            this.forceAudio = forceAudio;
        }

        @Override public void run() {
            handleTtsWarmUpOrSpeak(app, speakNow, forceAudio);
        }
    }

    private static final class TtsInitListener implements TextToSpeech.OnInitListener {
        @Override public void onInit(int status) {
            TextToSpeech engine;
            long pendingTs;
            boolean pendingForce;
            synchronized (TTS_LOCK) {
                ttsInitializing = false;
                engine = ttsEngine;
                pendingTs = pendingVoiceAtElapsed;
                pendingForce = pendingVoiceForceAudio;
                pendingVoiceAtElapsed = 0L;
                if (status == TextToSpeech.SUCCESS && engine != null) {
                    ttsReady = true;
                    ttsInitFailed = false;
                    try {
                        engine.setOnUtteranceProgressListener(new TtsProgressListener());
                    } catch (Throwable ignored) {}
                } else {
                    ttsReady = false;
                    ttsInitFailed = true;
                }
            }
            if (status == TextToSpeech.SUCCESS && engine != null) {
                configureFemaleGermanVoice(engine);
                if (pendingTs > 0L && (SystemClock.elapsedRealtime() - pendingTs) < 3_500L) {
                    Context app = Shapes.appContext();
                    if (app == null || !speakWithEngine(app, engine, pendingForce)) {
                        play(null, 0, 0, SOUND_BLITZER_BEEP, pendingForce);
                    }
                }
            } else if (pendingTs > 0L && (SystemClock.elapsedRealtime() - pendingTs) < 3_500L) {
                play(null, 0, 0, SOUND_BLITZER_BEEP, pendingForce);
            }
        }
    }

    private static final class TtsProgressListener extends UtteranceProgressListener {
        @Override public void onStart(String utteranceId) {}

        @Override public void onDone(String utteranceId) {
            MAIN.post(new FocusReleaseRunnable());
        }

        @Override public void onError(String utteranceId) {
            MAIN.post(new FocusReleaseRunnable());
        }
    }

    private static final class FocusReleaseRunnable implements Runnable {
        @Override public void run() {
            abandonTtsFocus();
        }
    }

    private static final class AudioThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ua-chime");
            t.setDaemon(true);
            return t;
        }
    }

    private static final class PlayTask implements Runnable {
        private final float[] notes;
        private final int noteMs;
        private final int gapMs;
        private final int mode;
        private final boolean forceAudio;

        PlayTask(float[] notes, int noteMs, int gapMs, int mode, boolean forceAudio) {
            this.notes = notes;
            this.noteMs = noteMs;
            this.gapMs = gapMs;
            this.mode = mode;
            this.forceAudio = forceAudio;
        }

        @Override
        public void run() {
            Context c = Shapes.appContext();
            if (c == null) return;
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            // Outside an active Maps turn-by-turn route (including Test Mode & Settings Preview),
            // USAGE_MEDIA routes reliably to phone/Bluetooth speakers at media volume.
            boolean useNavBus = MobileSpeedCameras.isNavigating() && !forceAudio;
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(useNavBus
                            ? AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE
                            : AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .build();
            AudioTrack track = null;
            try {
                if (am != null) {
                    am.requestAudioFocus(focus);
                }
                short[] pcm = mode == MODE_BELL
                        ? synthBell(notes, noteMs, gapMs)
                        : synthMobileSound(mode);
                if (pcm.length == 0) return;

                int minBuf = AudioTrack.getMinBufferSize(
                        RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                int bufBytes = Math.max(minBuf > 0 ? minBuf : 4096, pcm.length * 2);

                track = new AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(new AudioFormat.Builder()
                                .setSampleRate(RATE)
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(bufBytes)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();

                if (track.getState() != AudioTrack.STATE_INITIALIZED) {
                    android.util.Log.w("UA", "chime: AudioTrack failed to initialize");
                    return;
                }
                track.play();
                int written = 0;
                while (written < pcm.length) {
                    int n = track.write(pcm, written, pcm.length - written);
                    if (n <= 0) break;
                    written += n;
                }
                Thread.sleep(pcm.length * 1000L / RATE + 110L);
                try { track.stop(); } catch (Throwable ignored) {}
            } catch (Throwable t) {
                android.util.Log.w("UA", "chime", t);
            } finally {
                if (track != null) {
                    try { track.release(); } catch (Throwable ignored) {}
                }
                if (am != null) {
                    try { am.abandonAudioFocusRequest(focus); } catch (Throwable ignored) {}
                }
            }
        }
    }
}
