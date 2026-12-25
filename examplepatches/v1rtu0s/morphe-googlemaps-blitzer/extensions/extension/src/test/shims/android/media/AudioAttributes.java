package android.media;

/**
 * Minimal AudioAttributes shim for Chime audio alert tests.
 */
public final class AudioAttributes {
    public static final int USAGE_MEDIA = 1;
    public static final int USAGE_ASSISTANCE_NAVIGATION_GUIDANCE = 12;
    public static final int CONTENT_TYPE_SPEECH = 1;
    public static final int CONTENT_TYPE_SONIFICATION = 4;

    private final int usage;
    private final int contentType;

    private AudioAttributes(int usage, int contentType) {
        this.usage = usage;
        this.contentType = contentType;
    }

    public int getUsage() { return usage; }
    public int getContentType() { return contentType; }

    public static class Builder {
        private int usage = USAGE_MEDIA;
        private int contentType = CONTENT_TYPE_SONIFICATION;

        public Builder setUsage(int usage) { this.usage = usage; return this; }
        public Builder setContentType(int contentType) { this.contentType = contentType; return this; }
        public Builder setLegacyStreamType(int streamType) { return this; }
        public AudioAttributes build() { return new AudioAttributes(usage, contentType); }
    }
}
