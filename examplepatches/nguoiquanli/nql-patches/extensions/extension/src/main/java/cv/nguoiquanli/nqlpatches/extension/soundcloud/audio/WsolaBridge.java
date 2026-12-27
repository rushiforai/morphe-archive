package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class WsolaBridge {

    private static final Map<Object, WsolaEngine> ENGINES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean enabled = true;

    private WsolaBridge() {}

    public static void setEnabled(boolean enable) {
        enabled = enable;
    }

    private static WsolaEngine engine(Object processor) {
        WsolaEngine e = ENGINES.get(processor);
        if (e == null) {
            synchronized (ENGINES) {
                e = ENGINES.get(processor);
                if (e == null) {
                    e = new WsolaEngine();
                    ENGINES.put(processor, e);
                }
            }
        }
        return e;
    }

    public static void onSeekOrTrackChange() {
        // Handled safely on the audio thread inside WsolaEngine.configure()/flush()/reset().
    }

    public static boolean shouldIntercept(Object processor) {
        if (!enabled || processor == null) return false;
        WsolaEngine e = ENGINES.get(processor);
        return e != null && e.shouldHandle();
    }

    public static void onSetSpeed(Object processor, float speed) {
        if (processor != null) engine(processor).setSpeed(speed);
    }

    public static void onSetPitch(Object processor, float pitch) {
        if (processor != null) engine(processor).setPitch(pitch);
    }

    public static void onConfigure(Object processor, Object audioFormat) {
        if (processor == null || audioFormat == null) return;
        int sr = readFormatSampleRate(audioFormat);
        int ch = readFormatChannels(audioFormat);
        int enc = readFormatEncoding(audioFormat);
        if (sr > 0 && ch > 0) {
            engine(processor).configure(sr, ch, enc);
        }
    }

    public static void onFlush(Object processor) {
        WsolaEngine e = ENGINES.get(processor);
        if (e != null) e.flush();
    }

    public static void onReset(Object processor) {
        WsolaEngine e = ENGINES.get(processor);
        if (e != null) e.reset();
    }

    public static void queueInput(Object processor, ByteBuffer input) {
        engine(processor).queueInput(input);
    }

    public static void queueEndOfStream(Object processor) {
        engine(processor).queueEndOfStream();
    }

    public static ByteBuffer getOutput(Object processor) {
        return engine(processor).getOutput();
    }

    public static boolean isEnded(Object processor) {
        return engine(processor).isEnded();
    }

    public static long getMediaDuration(Object processor, long playoutDuration) {
        return engine(processor).getMediaDuration(playoutDuration);
    }

    public static int readFormatSampleRate(Object audioFormat) { return 44100; }
    public static int readFormatChannels(Object audioFormat) { return 2; }
    public static int readFormatEncoding(Object audioFormat) { return 2; }
}