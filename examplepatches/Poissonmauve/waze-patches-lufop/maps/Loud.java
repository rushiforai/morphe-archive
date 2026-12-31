package org.ungoogled.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.Locale;

/**
 * For a helmet: beeps above the wind, which is mostly low, then the alert is spoken, with its distance and limit, and
 * felt. A Bluetooth headset at rest swallows the start of a sound: the first one is preceded by a moment nobody hears.
 */
final class Loud {
    private static final int RATE = 44100, LEAD_MS = 400;
    private static final long REST_MS = 6000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long soundAt;
    private static TextToSpeech engine;
    private static volatile boolean ready;
    private static final Quiet QUIET = new Quiet();
    /** Longer than the 3 seconds between two beeps: else the music comes back up between them, and covers the next one. */
    private static final long HOLD_MS = 3500;
    private static final long TALK_MS = 8000;
    /** Of its own: Android takes all requests without one for the same, and the end of a beep would end ours. */
    private static final Listener LISTENER = new Listener();
    private static volatile long talkingUntil;
    private static AudioFocusRequest focus;
    /** What was said last: for the tests. */
    static String said = "";

    private Loud() {
    }

    /** Our beep, two rising notes, so many times. As in our Waze. */
    static short[] beeps(int times) {
        int one = RATE * 110 / 1000, gap = RATE * 55 / 1000, two = RATE * 130 / 1000, rest = RATE * 150 / 1000;
        int step = one + gap + two + rest;
        short[] out = new short[times * step - rest];
        for (int t = 0; t < times; t++) {
            note(out, t * step, one, 2000);
            note(out, t * step + one + gap, two, 2600);
        }
        return out;
    }

    private static void note(short[] out, int from, int length, double hertz) {
        int edge = RATE * 5 / 1000; // no click
        for (int i = 0; i < length; i++) {
            double loud = Math.min(1, Math.min(i, length - i) / (double) edge);
            out[from + i] = (short) (0.9 * Short.MAX_VALUE * loud * Math.sin(2 * Math.PI * hertz * i / RATE));
        }
    }

    /** Chime's sound, after a hardly audible lead if nothing has sounded for a while. */
    static synchronized short[] lead(short[] pcm) {
        long now = SystemClock.elapsedRealtime();
        boolean rested = soundAt == 0 || now - soundAt > REST_MS || now < soundAt;
        soundAt = now;
        if (!rested || pcm.length == 0) return pcm;
        int lead = RATE * LEAD_MS / 1000;
        short[] out = new short[lead + pcm.length];
        for (int i = 0; i < lead; i++) out[i] = (short) (30 * Math.sin(2 * Math.PI * 440 * i / RATE)); // -60 dB
        System.arraycopy(pcm, 0, out, lead, pcm.length);
        return out;
    }

    /** Starts the voice ahead of time: it takes a second or two. */
    static void warmUp(Context c) {
        if (engine != null || c == null) return;
        try {
            engine = new TextToSpeech(c.getApplicationContext(), new Started());
        } catch (Throwable t) {
            Log.w("UA", "alert voice: none", t);
        }
    }

    /** From the first beeps to just after the voice: a beep would cover it. */
    static boolean talking() {
        return SystemClock.elapsedRealtime() < talkingUntil;
    }

    /** With the first beeps. */
    static void first(MobileSpeedCameras.MobileCamera cam, double metres, boolean loud) {
        vibrate(new long[] {0, 400, 150, 400, 150, 400});
        if (MobileSpeedCameras.MOBILE_SOUND == Chime.SOUND_SILENT || (!loud && NavMute.muted())) return;
        said = words(cam, metres);
        if (!ready || metres < 250) return;
        talkingUntil = SystemClock.elapsedRealtime() + TALK_MS; // if its end is never told
        MAIN.postDelayed(new Say(said), LEAD_MS + 1350);
    }

    static void tooFast() {
        vibrate(new long[] {0, 180});
    }

    /** "Radar fixe dans 600 mètres. Limite 50." */
    static String words(MobileSpeedCameras.MobileCamera cam, double metres) {
        int step = metres >= 300 ? 100 : 50, m = (int) Math.max(step, Math.round(metres / step) * step);
        int limit = OverLimit.limit(cam);
        return MoreCameras.what(cam) + MoreCameras.text(" in ", " dans ") + m + MoreCameras.text(" metres.", " mètres.")
                + (limit > 0 ? MoreCameras.text(" Limit ", " Limite ") + limit + "." : "");
    }

    private static void vibrate(long[] pattern) {
        try {
            Context c = Shapes.appContext();
            Vibrator v = c == null ? null : (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            // as an alarm: Android drops the others of an app in the background
            if (v != null && v.hasVibrator()) v.vibrate(VibrationEffect.createWaveform(pattern, -1),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        } catch (Throwable t) {
            Log.w("UA", "alert: no vibration: " + t);
        }
    }

    private static AudioAttributes attributes() {
        return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
    }

    /** After a beep, before it lets go of the music itself. */
    static void hold() {
        quieterMusic(true);
        MAIN.postDelayed(QUIET, HOLD_MS);
    }

    private static synchronized void quieterMusic(boolean on) {
        MAIN.removeCallbacks(QUIET);
        try {
            AudioManager am = (AudioManager) Shapes.appContext().getSystemService(Context.AUDIO_SERVICE);
            if (on) {
                focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(attributes()).setOnAudioFocusChangeListener(LISTENER, MAIN).build();
                am.requestAudioFocus(focus); // replaces the one before
            } else if (focus != null) {
                am.abandonAudioFocusRequest(focus);
                focus = null;
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class Started implements TextToSpeech.OnInitListener {
        @Override
        public void onInit(int status) {
            try {
                if (status != TextToSpeech.SUCCESS || engine == null) return;
                Locale l = "fr".equals(Locale.getDefault().getLanguage()) ? Locale.getDefault() : Locale.UK;
                if (engine.setLanguage(l) < TextToSpeech.LANG_AVAILABLE) return; // beeps alone
                engine.setAudioAttributes(attributes());
                engine.setOnUtteranceProgressListener(new Ended());
                ready = true;
            } catch (Throwable t) {
                Log.w("UA", "alert voice: not ready", t);
            }
        }
    }

    private static final class Say implements Runnable {
        private final String words;

        Say(String words) {
            this.words = words;
        }

        @Override
        public void run() {
            quieterMusic(true);
            if (engine.speak(words, TextToSpeech.QUEUE_FLUSH, null, "more_cameras") != TextToSpeech.SUCCESS) ended();
            else Log.i("UA", "alert voice: " + words);
        }
    }

    private static final class Ended extends UtteranceProgressListener {
        @Override
        public void onStart(String id) {
        }

        @Override
        public void onDone(String id) {
            ended();
        }

        @Override
        public void onError(String id) {
            ended();
        }
    }

    private static void ended() {
        talkingUntil = SystemClock.elapsedRealtime() + 500;
        MAIN.removeCallbacks(QUIET);
        MAIN.postDelayed(QUIET, HOLD_MS); // a beep may follow
    }

    private static final class Listener implements AudioManager.OnAudioFocusChangeListener {
        @Override
        public void onAudioFocusChange(int change) {
        }
    }

    private static final class Quiet implements Runnable {
        @Override
        public void run() {
            quieterMusic(false);
        }
    }
}
