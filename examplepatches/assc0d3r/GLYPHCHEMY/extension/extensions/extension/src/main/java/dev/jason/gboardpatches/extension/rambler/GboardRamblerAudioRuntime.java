package dev.jason.gboardpatches.extension.rambler;

import android.media.AudioRecord;
import android.util.Log;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/** Observes Rambler microphone reads without changing the recorder's return values or buffers. */
public final class GboardRamblerAudioRuntime {
    private static final String TAG = "GboardRamblerAudio";
    private static final GboardRamblerAudioDetector DETECTOR =
            new GboardRamblerAudioDetector();
    private static final AtomicBoolean FAILURE_REPORTED = new AtomicBoolean();

    private GboardRamblerAudioRuntime() {
    }

    public static int read(AudioRecord recorder, byte[] data, int offset, int size) {
        int result = recorder.read(data, offset, size);
        observe(recorder, data, offset, result);
        return result;
    }

    public static int read(AudioRecord recorder, short[] data, int offset, int size) {
        int result = recorder.read(data, offset, size);
        if (result > 0 && GboardRamblerSilenceRuntime.shouldObserveAudio()) {
            byte[] bytes = new byte[result * 2];
            for (int i = 0; i < result; i++) {
                short sample = data[offset + i];
                bytes[i * 2] = (byte) (sample & 0xFF);
                bytes[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            observe(recorder, bytes, 0, bytes.length);
        }
        return result;
    }

    public static int read(AudioRecord recorder, ByteBuffer data, int size, int mode) {
        int result = recorder.read(data, size, mode);
        observe(recorder, data, result);
        return result;
    }

    public static int read(AudioRecord recorder, ByteBuffer data, int size) {
        int result = recorder.read(data, size);
        observe(recorder, data, result);
        return result;
    }

    static void reset() {
        DETECTOR.reset();
        FAILURE_REPORTED.set(false);
    }

    private static void observe(AudioRecord recorder, byte[] data, int offset, int count) {
        if (count <= 0 || !GboardRamblerSilenceRuntime.shouldObserveAudio()) {
            return;
        }
        long now = android.os.SystemClock.elapsedRealtime();
        try {
            boolean speech = DETECTOR.process(data, offset, count, recorder.getSampleRate(),
                    recorder.getChannelCount(), recorder.getAudioFormat());
            GboardRamblerSilenceRuntime.onAudioRead(now, speech);
        } catch (RuntimeException | LinkageError failure) {
            reportFailure(failure);
            GboardRamblerSilenceRuntime.onAudioRead(now, false);
        }
    }

    private static void observe(AudioRecord recorder, ByteBuffer data, int count) {
        if (count <= 0 || !GboardRamblerSilenceRuntime.shouldObserveAudio()) {
            return;
        }
        long now = android.os.SystemClock.elapsedRealtime();
        try {
            boolean speech = DETECTOR.process(data, count, recorder.getSampleRate(),
                    recorder.getChannelCount(), recorder.getAudioFormat());
            GboardRamblerSilenceRuntime.onAudioRead(now, speech);
        } catch (RuntimeException | LinkageError failure) {
            reportFailure(failure);
            GboardRamblerSilenceRuntime.onAudioRead(now, false);
        }
    }

    private static void reportFailure(Throwable failure) {
        if (FAILURE_REPORTED.compareAndSet(false, true)) {
            Log.w(TAG, "Microphone speech detection failed; voice capture is continuing", failure);
        }
    }
}
