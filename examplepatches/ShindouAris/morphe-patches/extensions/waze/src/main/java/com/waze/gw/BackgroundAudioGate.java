package com.waze.gw;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Local playback gate for API-managed background sessions. Silences Waze's own
 * Media3 ExoPlayer, MediaPlayer, Android TTS, and audio focus requests while muted
 * without altering Waze's saved sound preferences or device stream volumes.
 */
public final class BackgroundAudioGate {
    private static final String TAG = "WazeGW-BgAudio";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, float[]> PLAYERS = new WeakHashMap<>();
    private static final Map<TextToSpeech, SpeechRecord> SPEECH = new WeakHashMap<>();
    private static final Map<Object, Boolean> FOCUS_OWNERS = new WeakHashMap<>();
    private static final AtomicLong UTTERANCES = new AtomicLong();

    private static volatile Context appContext;
    private static boolean appliedMuted;

    private static final class SpeechRecord {
        volatile WeakReference<Progress> listener = new WeakReference<>(null);
        final Map<String, String> pending = new HashMap<>();
    }

    private static final class Progress extends UtteranceProgressListener {
        final SpeechRecord record;
        final UtteranceProgressListener nativeListener;

        Progress(SpeechRecord record, UtteranceProgressListener listener) {
            this.record = record;
            this.nativeListener = listener;
        }

        private String id(String token, boolean remove) {
            synchronized (BackgroundAudioGate.class) {
                return remove ? record.pending.remove(token) : record.pending.get(token);
            }
        }

        @Override public void onStart(String token) { String v = id(token, false); if (v != null) nativeListener.onStart(v); }
        @Override public void onDone(String token) { String v = id(token, true); if (v != null) nativeListener.onDone(v); }
        @Override public void onError(String token) { String v = id(token, true); if (v != null) nativeListener.onError(v); }
        @Override public void onError(String token, int code) { String v = id(token, true); if (v != null) nativeListener.onError(v, code); }
        @Override public void onStop(String token, boolean interrupted) { String v = id(token, true); if (v != null) nativeListener.onStop(v, interrupted); }
        @Override public void onBeginSynthesis(String token, int rate, int format, int channels) { String v = id(token, false); if (v != null) nativeListener.onBeginSynthesis(v, rate, format, channels); }
        @Override public void onAudioAvailable(String token, byte[] bytes) { String v = id(token, false); if (v != null) nativeListener.onAudioAvailable(v, bytes); }
        @Override public void onRangeStart(String token, int start, int end, int frame) { String v = id(token, false); if (v != null) nativeListener.onRangeStart(v, start, end, frame); }
    }

    private static final Runnable PULSE = new Runnable() {
        @Override
        public void run() {
            applyCurrentState();
            Context safe = appContext;
            if (appliedMuted || (safe != null && (BackgroundSession.isLeased() || BackgroundSession.isStopping()))) {
                MAIN.postDelayed(this, 1_000L);
            }
        }
    };

    private BackgroundAudioGate() { }

    public static boolean isMuted() {
        return BackgroundSession.shouldMuteAudio();
    }

    static void sync(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        MAIN.removeCallbacks(PULSE);
        MAIN.post(PULSE);
    }

    private static void applyCurrentState() {
        boolean mute = isMuted();
        if (mute == appliedMuted) return;

        Map<Object, float[]> players;
        ArrayList<TextToSpeech> speech;
        ArrayList<Object> focusOwners;
        synchronized (BackgroundAudioGate.class) {
            players = new HashMap<>(PLAYERS);
            speech = new ArrayList<>(SPEECH.keySet());
            focusOwners = new ArrayList<>(FOCUS_OWNERS.keySet());
            appliedMuted = mute;
        }
        if (mute) {
            Gateway.clearVoiceQueue();
        }
        for (Map.Entry<Object, float[]> entry : players.entrySet()) {
            applyVolume(entry.getKey(), mute ? new float[]{0f, 0f} : entry.getValue());
        }
        if (mute) {
            for (TextToSpeech tts : speech) {
                cancelSpeech(tts);
            }
            for (Object owner : focusOwners) {
                invokeVoid(owner, "a");
            }
        }
    }

    /** Completes suppressed Waze sound requests using Waze's own completion callback so queues never stall. */
    public static boolean skip(Object completion) {
        if (!isMuted()) return false;
        invokeVoid(completion, "invoke");
        return true;
    }

    public static void volume(Object player, float requested) {
        if (player == null) return;
        synchronized (BackgroundAudioGate.class) {
            PLAYERS.put(player, new float[]{requested, requested});
        }
        applyVolume(player, isMuted() ? new float[]{0f, 0f} : new float[]{requested, requested});
    }

    public static void start(MediaPlayer player) {
        if (player == null) return;
        if (isMuted()) {
            synchronized (BackgroundAudioGate.class) {
                PLAYERS.putIfAbsent(player, new float[]{1f, 1f});
            }
            applyVolume(player, new float[]{0f, 0f});
        }
        player.start();
    }

    public static int speak(TextToSpeech speech, CharSequence text, int queueMode, Bundle params, String id) {
        Bundle copy = params == null ? new Bundle() : new Bundle(params);
        if (isMuted()) {
            copy.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 0f);
        }
        String token = nextUtteranceToken(speech, id);
        int result = speech.speak(text, queueMode, copy, token);
        if (result == TextToSpeech.ERROR) {
            discardUtterance(speech, token);
        }
        return result;
    }

    public static int synthesize(TextToSpeech speech, CharSequence text, Bundle params, File file, String id) {
        String token = nextUtteranceToken(speech, id);
        int result = speech.synthesizeToFile(text, params, file, token);
        if (result == TextToSpeech.ERROR) {
            discardUtterance(speech, token);
        }
        return result;
    }

    public static int setListener(TextToSpeech speech, UtteranceProgressListener listener) {
        SpeechRecord record;
        synchronized (BackgroundAudioGate.class) {
            record = SPEECH.get(speech);
            if (record == null) {
                record = new SpeechRecord();
                SPEECH.put(speech, record);
            }
            record.pending.clear();
        }
        Progress progress = listener == null ? null : new Progress(record, listener);
        record.listener = new WeakReference<>(progress);
        return speech.setOnUtteranceProgressListener(progress);
    }

    public static void trackWazeFocus(Object owner) {
        if (owner == null) return;
        synchronized (BackgroundAudioGate.class) {
            FOCUS_OWNERS.put(owner, Boolean.TRUE);
        }
        if (isMuted()) {
            MAIN.post(() -> { if (isMuted()) invokeVoid(owner, "a"); });
        }
    }

    private static String nextUtteranceToken(TextToSpeech speech, String id) {
        synchronized (BackgroundAudioGate.class) {
            SpeechRecord record = SPEECH.get(speech);
            if (record == null || record.listener.get() == null) return id;
            String token = "wazemod-bg-audio-" + UTTERANCES.incrementAndGet();
            record.pending.put(token, id);
            return token;
        }
    }

    private static void discardUtterance(TextToSpeech speech, String token) {
        synchronized (BackgroundAudioGate.class) {
            SpeechRecord record = SPEECH.get(speech);
            if (record != null) record.pending.remove(token);
        }
    }

    private static void cancelSpeech(TextToSpeech speech) {
        ArrayList<String> ids;
        Progress listener;
        synchronized (BackgroundAudioGate.class) {
            SpeechRecord record = SPEECH.get(speech);
            if (record == null || record.pending.isEmpty() || (listener = record.listener.get()) == null) return;
            ids = new ArrayList<>(record.pending.values());
            record.pending.clear();
        }
        try {
            speech.stop();
        } catch (RuntimeException error) {
            Log.w(TAG, "TTS stop failed", error);
        }
        for (String id : ids) {
            try {
                listener.nativeListener.onError(id);
            } catch (RuntimeException error) {
                Log.w(TAG, "TTS cancellation callback failed", error);
            }
        }
    }

    private static void applyVolume(Object player, float[] volume) {
        try {
            if (player instanceof MediaPlayer) {
                ((MediaPlayer) player).setVolume(volume[0], volume[1]);
            } else {
                Method setter = player.getClass().getMethod("setVolume", float.class);
                setter.setAccessible(true);
                setter.invoke(player, volume[0]);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Player volume update failed", error);
        }
    }

    private static void invokeVoid(Object target, String methodName) {
        if (target == null) return;
        try {
            Method method = target.getClass().getMethod(methodName);
            method.setAccessible(true);
            method.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Audio helper invocation failed (" + methodName + ")", error);
        }
    }
}
