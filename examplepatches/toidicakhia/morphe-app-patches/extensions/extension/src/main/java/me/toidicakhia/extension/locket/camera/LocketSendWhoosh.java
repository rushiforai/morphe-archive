package me.toidicakhia.extension.locket.camera;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

/** Plays an original, locally synthesized whoosh after a queued Locket is published. */
public final class LocketSendWhoosh {
    private static final String TAG = "LocketSendWhoosh";
    private static final int SAMPLE_RATE = 22050;
    private static final int DURATION_MS = 260;
    private static final int RECENT_LIMIT = 128;
    private static final Map<String, Boolean> RECENT = new LinkedHashMap<String, Boolean>(RECENT_LIMIT, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > RECENT_LIMIT;
        }
    };
    private static final ExecutorService PLAYER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "LocketSendWhoosh");
        thread.setDaemon(true);
        return thread;
    });

    private LocketSendWhoosh() {}

    /** Called from the queued-upload constructor. Never interrupts Locket's upload pipeline. */
    public static void onUpload(Object upload) {
        if (upload == null || !LocketSettings.SEND_WHOOSH.isActive()) return;
        try {
            Object id = field(upload, "a");
            Object stage = field(upload, "m");
            if (id != null && stage instanceof Enum && shouldPlay(id.toString(), ((Enum<?>) stage).name())) {
                PLAYER.execute(LocketSendWhoosh::play);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Send sound unavailable", error);
        }
    }

    static synchronized boolean shouldPlay(String id, String stage) {
        if (id == null || id.isEmpty() || !"PUBLISHED".equals(stage) || RECENT.containsKey(id)) return false;
        RECENT.put(id, Boolean.TRUE);
        return true;
    }

    private static Object field(Object value, String name) throws ReflectiveOperationException {
        ReflectField field = Reflect.declaredField(value.getClass(), name);
        return field.get(value);
    }

    /** Deterministic, original noise sweep with a soft attack and fade. */
    static short[] renderPcm() {
        int count = SAMPLE_RATE * DURATION_MS / 1000;
        short[] pcm = new short[count];
        int seed = 0x4c6f636b;
        double low = 0;
        double phase = 0;
        for (int i = 0; i < count; i++) {
            double t = (double) i / count;
            seed = seed * 1664525 + 1013904223;
            double noise = ((seed >>> 8) / 16777216.0) * 2.0 - 1.0;
            double cutoff = 0.33 - 0.29 * t;
            low += cutoff * (noise - low);
            phase += 2.0 * Math.PI * (620.0 - 430.0 * t) / SAMPLE_RATE;
            double attack = Math.min(1.0, i / (SAMPLE_RATE * 0.018));
            double envelope = attack * Math.pow(1.0 - t, 2.2);
            double sample = (low * 0.8 + Math.sin(phase) * 0.12) * envelope;
            pcm[i] = (short) Math.round(Math.max(-1.0, Math.min(1.0, sample)) * 12000);
        }
        return pcm;
    }

    private static void play() {
        AudioTrack track = null;
        try {
            short[] pcm = renderPcm();
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC).build();
            if (track.write(pcm, 0, pcm.length) != pcm.length) return;
            track.play();
            Thread.sleep(DURATION_MS + 40L);
        } catch (Exception | LinkageError error) {
            LocketLogger.w(TAG, "Could not play send sound", error);
        } finally {
            if (track != null) track.release();
        }
    }

    static synchronized void resetForTest() {
        RECENT.clear();
    }
}
