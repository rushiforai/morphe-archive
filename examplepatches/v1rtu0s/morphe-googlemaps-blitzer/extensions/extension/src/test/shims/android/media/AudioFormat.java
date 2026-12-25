package android.media;

/**
 * Minimal AudioFormat shim for Chime audio alert tests.
 */
public final class AudioFormat {
    public static final int ENCODING_PCM_16BIT = 2;
    public static final int CHANNEL_OUT_MONO = 4;

    private final int sampleRate;
    private final int encoding;
    private final int channelMask;

    private AudioFormat(int sampleRate, int encoding, int channelMask) {
        this.sampleRate = sampleRate;
        this.encoding = encoding;
        this.channelMask = channelMask;
    }

    public int getSampleRate() { return sampleRate; }
    public int getEncoding() { return encoding; }
    public int getChannelMask() { return channelMask; }

    public static class Builder {
        private int sampleRate = 44100;
        private int encoding = ENCODING_PCM_16BIT;
        private int channelMask = CHANNEL_OUT_MONO;

        public Builder setSampleRate(int sampleRateInHz) { this.sampleRate = sampleRateInHz; return this; }
        public Builder setEncoding(int encoding) { this.encoding = encoding; return this; }
        public Builder setChannelMask(int channelMask) { this.channelMask = channelMask; return this; }
        public AudioFormat build() { return new AudioFormat(sampleRate, encoding, channelMask); }
    }
}
