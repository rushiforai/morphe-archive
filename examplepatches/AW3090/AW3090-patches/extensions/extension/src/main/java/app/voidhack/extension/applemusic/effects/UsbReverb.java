package app.voidhack.extension.applemusic.effects;

/** Reverb for the little-endian PCM that USB Direct takes before the processor chain. */
public final class UsbReverb {
    private static Reverb reverb;
    private static int rate;

    public static synchronized void process(byte[] data, int encoding, int channels, int sampleRate) {
        process(data, encoding, channels, sampleRate, ReverbPlayback.amount);
    }

    static void process(byte[] data, int encoding, int channels, int sampleRate, float amount) {
        int width = Pcm.width(encoding);
        // At 0% the bytes stay untouched, so output remains bit-perfect.
        if (width == 0 || channels < 2 || sampleRate <= 0 || (amount <= 0 && reverb == null)) return;
        if (reverb == null || rate != sampleRate) {
            reverb = new Reverb(sampleRate);
            rate = sampleRate;
        }
        int stride = width * channels, frames = data.length / stride;
        float[] samples = new float[frames * 2];
        for (int i = 0; i < samples.length; i++) {
            int at = (i / 2) * stride + (i % 2) * width;
            int bits = Pcm.read(data, at, width);
            samples[i] = encoding == 4 ? Float.intBitsToFloat(bits) : bits / 2147483648f;
        }
        reverb.process(samples, frames, amount);
        for (int i = 0; i < samples.length; i++) {
            int at = (i / 2) * stride + (i % 2) * width;
            float value = Math.max(-1f, Math.min(1f, samples[i]));
            int bits = encoding == 4 ? Float.floatToIntBits(value)
                    : (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, Math.round(value * 2147483648d)));
            Pcm.write(data, at, width, bits);
        }
    }

    /** Drops the echoes after a seek or track change. */
    public static synchronized void flush() {
        reverb = null;
    }
}
