package android.media;

/**
 * Minimal AudioFocusRequest shim for Chime audio alert tests.
 */
public final class AudioFocusRequest {
    private final int focusGain;
    private final AudioAttributes attrs;

    private AudioFocusRequest(int focusGain, AudioAttributes attrs) {
        this.focusGain = focusGain;
        this.attrs = attrs;
    }

    public int getFocusGain() { return focusGain; }
    public AudioAttributes getAudioAttributes() { return attrs; }

    public static final class Builder {
        private final int focusGain;
        private AudioAttributes attrs;

        public Builder(int focusGain) {
            this.focusGain = focusGain;
        }

        public Builder setAudioAttributes(AudioAttributes attributes) {
            this.attrs = attributes;
            return this;
        }

        public AudioFocusRequest build() {
            return new AudioFocusRequest(focusGain, attrs);
        }
    }
}
