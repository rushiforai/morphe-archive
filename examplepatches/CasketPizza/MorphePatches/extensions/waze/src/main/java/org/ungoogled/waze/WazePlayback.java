package org.ungoogled.waze;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.io.IOException;

/** One suspended Waze sound queue item. All engine and player transitions run on MAIN. */
public final class WazePlayback {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ThreadLocal<Boolean> REFRESH = new ThreadLocal<>();
    private static TextToSpeech engine;
    private static boolean ready;
    private static int engineGeneration;
    private static long sequence;
    private static WazePlayback active;

    private final Context app;
    private final Object player, sound, continuation;
    private final boolean direction;
    private final float volume;
    private final String original, label;
    private MediaPlayer audio;
    private String pending, utterance;
    private boolean retryOriginal;
    private final Runnable timeout = this::checkProgress;

    private WazePlayback(Context app, Object player, Object sound, Object continuation, boolean direction,
                         int volume, String original, String label) {
        this.app = app;
        this.player = player;
        this.sound = sound;
        this.continuation = continuation;
        this.direction = direction;
        // Same logarithmic scale as Waze's sound.er.
        this.volume = (float) ((Math.pow(10, Math.min(100, volume) / 100.0) - 1) / 9);
        this.original = original;
        this.label = label;
    }

    static void init(Context app) {
        MAIN.post(() -> ensureEngine(app));
    }

    private static void ensureEngine(Context app) {
        if (engine != null) return;
        int generation = ++engineGeneration;
        try {
            engine = new TextToSpeech(app, status -> MAIN.post(() -> {
                if (generation != engineGeneration) return;
                try {
                    if (status == TextToSpeech.SUCCESS) {
                        engine.setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                        ready = engine.setOnUtteranceProgressListener(LISTENER) == TextToSpeech.SUCCESS;
                    }
                } catch (RuntimeException ignored) {
                    ready = false;
                }
                if (!ready) resetEngine();
                if (active != null && active.pending != null) {
                    if (ready) active.speakPending();
                    else active.finish(true);
                }
            }));
        } catch (RuntimeException ignored) {
            resetEngine();
        }
    }

    private static void resetEngine() {
        engineGeneration++;
        ready = false;
        if (engine != null) {
            try { engine.shutdown(); } catch (RuntimeException ignored) {}
            engine = null;
        }
    }

    static void start(Context app, Object player, Object sound, Object continuation, boolean direction,
                      int volume, WazePromptAudio clip, String speech, String original, String label) {
        WazePlayback item = new WazePlayback(app, player, sound, continuation, direction, volume, original, label);
        MAIN.post(() -> {
            if (active != null) active.cancel();
            active = item;
            if (!WazeVoicePrompts.isEnabled()) item.finish(true);
            else if (clip != null) item.playAudio(clip);
            else item.speak(speech);
        });
    }

    private void playAudio(WazePromptAudio clip) {
        try {
            audio = clip.newPlayer();
            audio.setVolume(volume, volume);
            MediaPlayer current = audio;
            WazePromptAudio.prepare(current, () -> {
                if (audio == current) finish(false);
            }, () -> {
                if (audio == current) audioFailed();
            });
            MAIN.postDelayed(timeout, 6000);
        } catch (IOException | RuntimeException ignored) {
            audioFailed();
        }
    }

    private void audioFailed() {
        releaseAudio();
        speak(original);
    }

    private void releaseAudio() {
        MAIN.removeCallbacks(timeout);
        MediaPlayer old = audio;
        audio = null;
        if (old != null) old.release();
    }

    private void speak(String text) {
        if (text == null || text.trim().isEmpty()) {
            finish(true);
            return;
        }
        pending = text;
        retryOriginal = !text.equals(original);
        ensureEngine(app);
        if (ready) speakPending();
        else if (engine == null) finish(true);
        else MAIN.postDelayed(timeout, 2500);
    }

    private void speakPending() {
        MAIN.removeCallbacks(timeout);
        String text = pending;
        pending = null;
        utterance = "waze-" + ++sequence;
        Bundle options = new Bundle();
        options.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume);
        try {
            if (engine.speak(text, TextToSpeech.QUEUE_ADD, options, utterance) == TextToSpeech.SUCCESS) {
                MAIN.postDelayed(timeout, 6000);
                return;
            }
        } catch (RuntimeException ignored) {}
        speechFailed();
    }

    private void speechFailed() {
        MAIN.removeCallbacks(timeout);
        utterance = null;
        if (retryOriginal) speak(original);
        else {
            resetEngine();
            finish(true);
        }
    }

    // A dead service or a missing callback must not leave Waze suspended. Never limit a
    // playing replacement to the duration of the recording, or to a fixed time budget.
    private void checkProgress() {
        if (active != this) return;
        try {
            if (audio != null ? audio.isPlaying() : ready && engine.isSpeaking()) {
                MAIN.postDelayed(timeout, 6000);
                return;
            }
        } catch (RuntimeException ignored) {}
        if (audio != null) audioFailed();
        else {
            resetEngine();
            speechFailed();
        }
    }

    private static final UtteranceProgressListener LISTENER = new UtteranceProgressListener() {
        @Override public void onStart(String id) {}
        @Override public void onDone(String id) { result(id, true); }
        @Override public void onError(String id) { result(id, false); }
        @Override public void onStop(String id, boolean interrupted) { result(id, false); }

        private void result(String id, boolean success) {
            MAIN.post(() -> {
                if (active == null || id == null || !id.equals(active.utterance)) return;
                if (success) active.finish(false);
                else active.speechFailed();
            });
        }
    };

    public static void beginRefresh() { REFRESH.set(true); }
    public static void endRefresh() { REFRESH.remove(); }
    public static void stopPlayer() {
        boolean refresh = Boolean.TRUE.equals(REFRESH.get());
        MAIN.post(() -> {
            if (active != null && (!refresh || active.direction)) active.cancel();
        });
    }

    public static void stop() {
        MAIN.post(() -> { if (active != null) active.cancel(); });
    }

    private void cancel() {
        if (utterance != null && engine != null) {
            try { engine.stop(); } catch (RuntimeException ignored) {}
        }
        finish(false);
    }

    private void finish(boolean failed) {
        if (active != this) return;
        active = null;
        releaseAudio();
        if (failed) {
            WazeVoicePrompts.fallbackNotice(label);
            try {
                if (playOriginal(player, sound, continuation)) return; // Waze now owns the continuation.
            } catch (Exception | LinkageError ignored) {
                // A missing original must not block subsequent guidance.
            }
        }
        resume(continuation);
    }

    // Bound to Waze's private suspend function and Kotlin dispatcher by WazeSystemVoicePatch.
    static boolean playOriginal(Object player, Object sound, Object continuation) { return false; }
    static void resume(Object continuation) {}
}
