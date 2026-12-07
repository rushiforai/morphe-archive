package androidx.media3.common.audio;

import java.nio.ByteBuffer;

/**
 * Compile-only stub matching SoundCloud 2026.12.03 shrunk Media3 AudioProcessor:
 * b=isEnded, c=queueInput, d=queueEndOfStream, e=getOutput, g=configure.
 */
public interface AudioProcessor {
    boolean b();

    void c(ByteBuffer input);

    void d();

    ByteBuffer e();

    AudioFormat g(AudioFormat inputFormat) throws Exception;

    default void flush() {
    }

    boolean isActive();

    void reset();

    final class AudioFormat {
        public static final AudioFormat e = new AudioFormat(-1, -1, -1);

        public final int a;
        public final int b;
        public final int c;

        public AudioFormat(int sampleRate, int channelCount, int encoding) {
            this.a = sampleRate;
            this.b = channelCount;
            this.c = encoding;
        }
    }
}
