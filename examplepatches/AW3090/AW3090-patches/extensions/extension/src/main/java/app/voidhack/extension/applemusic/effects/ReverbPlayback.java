package app.voidhack.extension.applemusic.effects;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.WeakHashMap;

/** Applies the reverb to 16-bit stereo PCM; anything else passes unchanged. */
public final class ReverbPlayback {
    static volatile float amount;

    private static final class State {
        Reverb reverb;
        int rate;
        float[] samples = new float[0];
        ByteBuffer out;
    }

    private static final WeakHashMap<Object, State> STATES = new WeakHashMap<>();

    public static synchronized ByteBuffer process(Object owner, ByteBuffer in, int rate, int channels, int encoding) {
        float asked = amount;
        // 2 is ENCODING_PCM_16BIT and 4 is ENCODING_PCM_FLOAT (hi-res output).
        boolean floating = encoding == 4;
        int width = floating ? 4 : 2;
        if ((!floating && encoding != 2) || channels < 2 || in.remaining() % (width * channels) != 0) return in;
        State state = STATES.get(owner);
        if (state == null) STATES.put(owner, state = new State());
        if (asked <= 0 && state.reverb == null) return in;
        if (state.reverb == null || state.rate != rate) {
            state.reverb = new Reverb(rate);
            state.rate = rate;
        }
        int bytes = in.remaining();
        ByteBuffer read = in.duplicate().order(ByteOrder.nativeOrder());
        if (state.out == null || state.out.capacity() < bytes) {
            state.out = ByteBuffer.allocateDirect(bytes).order(ByteOrder.nativeOrder());
        }
        state.out.clear();
        state.out.put(in.duplicate());
        state.out.flip();
        int frames = bytes / (width * channels);
        int stride = width * channels;
        if (state.samples.length < frames * 2) state.samples = new float[frames * 2];
        for (int i = 0; i < frames * 2; i++) {
            int at = read.position() + (i / 2) * stride + (i % 2) * width;
            state.samples[i] = floating ? read.getFloat(at) : read.getShort(at) / 32768f;
        }
        state.reverb.process(state.samples, frames, asked);
        for (int i = 0; i < frames * 2; i++) {
            int at = (i / 2) * stride + (i % 2) * width;
            if (floating) {
                state.out.putFloat(at, Math.max(-1f, Math.min(1f, state.samples[i])));
            } else {
                int value = Math.round(state.samples[i] * 32768f);
                state.out.putShort(at, (short) Math.max(-32768, Math.min(32767, value)));
            }
        }
        in.position(in.limit());
        return state.out;
    }

    /** Returns the sink's processors with the reverb first. */
    public static Object[] prepend(Object[] processors) {
        if (processors == null) return null;
        Class<?> type = processors.getClass().getComponentType();
        Object[] result = (Object[]) java.lang.reflect.Array.newInstance(type, processors.length + 1);
        // The patch gives this class the processor superclass, so it fits the array.
        result[0] = new ReverbAudioProcessor();
        System.arraycopy(processors, 0, result, 1, processors.length);
        return result;
    }

    /** Hi-res output uses a second processor chain, which needs its own reverb. */
    public static void appendFloat(Object sink) {
        try {
            java.lang.reflect.Field field = sink.getClass().getDeclaredField("toFloatPcmAvailableAudioProcessors");
            field.setAccessible(true);
            Object[] chain = (Object[]) field.get(sink);
            if (chain == null) return;
            Object[] longer = java.util.Arrays.copyOf(chain, chain.length + 1);
            longer[chain.length] = new ReverbAudioProcessor();
            field.set(sink, longer);
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("voidhack_reverb", "No float chain", error);
        }
    }

    /** Drops the echoes after a seek or track change. */
    public static synchronized void flush(Object owner) {
        STATES.remove(owner);
    }
}
