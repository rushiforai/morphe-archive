package android.media;

/**
 * Minimal AudioTrack shim recording Chime.mobileCamera() / Chime.camera() plays in JVM tests.
 */
public class AudioTrack {
    public static final int MODE_STREAM = 1;
    public static final int STATE_INITIALIZED = 1;

    private static volatile int testPlayCount = 0;
    private static volatile int testLastUsage = -1;

    private final AudioAttributes attributes;
    private volatile int state = STATE_INITIALIZED;

    private AudioTrack(AudioAttributes attributes) {
        this.attributes = attributes;
    }

    public static int getMinBufferSize(int sampleRateInHz, int channelConfig, int audioFormat) {
        return 4096;
    }

    public int getState() {
        return state;
    }

    public void play() {
        testLastUsage = attributes != null ? attributes.getUsage() : -1;
        testPlayCount++;
    }

    public int write(short[] audioData, int offsetInShorts, int sizeInShorts) {
        return Math.max(0, sizeInShorts);
    }

    public void stop() {}

    public void release() {}

    public static int getTestPlayCount() {
        return testPlayCount;
    }

    public static int getTestLastUsage() {
        return testLastUsage;
    }

    public static void resetTestStats() {
        testPlayCount = 0;
        testLastUsage = -1;
    }

    public static class Builder {
        private AudioAttributes attributes;

        public Builder setAudioAttributes(AudioAttributes attributes) {
            this.attributes = attributes;
            return this;
        }

        public Builder setAudioFormat(AudioFormat format) {
            return this;
        }

        public Builder setBufferSizeInBytes(int bufferSizeInBytes) {
            return this;
        }

        public Builder setTransferMode(int mode) {
            return this;
        }

        public AudioTrack build() {
            return new AudioTrack(attributes);
        }
    }
}
