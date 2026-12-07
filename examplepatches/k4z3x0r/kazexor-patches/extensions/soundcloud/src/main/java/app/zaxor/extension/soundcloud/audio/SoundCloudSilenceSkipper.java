// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudSilenceSkipper.java
// Java / Pure JVM DSP / Threshold-based extended silence trimmer for Media3 AudioProcessor

package app.zaxor.extension.soundcloud.audio;

import java.nio.ByteBuffer;

import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;

@SuppressWarnings("unused")
public final class SoundCloudSilenceSkipper {

    private static final float SILENCE_THRESHOLD = 0.0056f; // ~ -45 dBFS
    private static final long MIN_SILENCE_MS = 450L;

    private long consecutiveSilentFrames;

    public void reset() {
        consecutiveSilentFrames = 0L;
    }

    public boolean shouldSkip(ByteBuffer input, int sampleRate, int channels, int encoding) {
        if (!SoundCloudSettings.isActive("silence_skipper")) {
            consecutiveSilentFrames = 0L;
            return false;
        }
        return shouldSkipInternal(input, sampleRate, channels, encoding);
    }

    public boolean shouldSkipInternal(ByteBuffer input, int sampleRate, int channels, int encoding) {
        if (input == null || !input.hasRemaining() || sampleRate <= 0 || channels <= 0) {
            return false;
        }
        int bytesPerSample = encoding == SoftEffects.ENCODING_PCM_FLOAT ? 4 : 2;
        int frameBytes = bytesPerSample * channels;
        int frames = input.remaining() / frameBytes;
        if (frames <= 0) return false;

        int pos = input.position();
        boolean silent = true;
        if (encoding == SoftEffects.ENCODING_PCM_FLOAT) {
            for (int i = 0; i < frames * channels; i++) {
                float s = Math.abs(input.getFloat(pos + i * 4));
                if (s > SILENCE_THRESHOLD) {
                    silent = false;
                    break;
                }
            }
        } else if (encoding == SoftEffects.ENCODING_PCM_16BIT) {
            for (int i = 0; i < frames * channels; i++) {
                float s = Math.abs(input.getShort(pos + i * 2) / 32768f);
                if (s > SILENCE_THRESHOLD) {
                    silent = false;
                    break;
                }
            }
        } else {
            return false;
        }

        if (!silent) {
            consecutiveSilentFrames = 0L;
            return false;
        }
        consecutiveSilentFrames += frames;
        long silentMs = (consecutiveSilentFrames * 1000L) / sampleRate;
        if (silentMs >= MIN_SILENCE_MS) {
            input.position(input.limit());
            return true;
        }
        return false;
    }
}
