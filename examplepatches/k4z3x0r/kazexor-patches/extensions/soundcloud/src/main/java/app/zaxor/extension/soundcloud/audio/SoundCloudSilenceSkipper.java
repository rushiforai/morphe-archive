// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudSilenceSkipper.java
// Java / Pure JVM DSP / Threshold-based extended silence trimmer for Media3 AudioProcessor

package app.zaxor.extension.soundcloud.audio;

import java.nio.ByteBuffer;

import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;

@SuppressWarnings("unused")
public final class SoundCloudSilenceSkipper {

    private static final float DEFAULT_SILENCE_THRESHOLD = 0.0056f; // ~ -45 dBFS
    private static final long DEFAULT_MIN_SILENCE_MS = 450L;
    private static final Object STATS_LOCK = new Object();

    private static volatile boolean settingsLoaded;
    private static volatile float cachedThreshold = DEFAULT_SILENCE_THRESHOLD;
    private static volatile long cachedMinSilenceMs = DEFAULT_MIN_SILENCE_MS;

    private long consecutiveSilentFrames;
    private long pendingSavedMs;

    public static void onSettingChanged() {
        cachedThreshold = dbfsToLinear(SoundCloudSettings.getSilenceThresholdDbfs());
        cachedMinSilenceMs = SoundCloudSettings.getSilenceMinMs();
        settingsLoaded = true;
    }

    public void reset() {
        flushSavedMs();
        consecutiveSilentFrames = 0L;
    }

    public static float dbfsToLinear(int dbfs) {
        int clamped = Math.max(-55, Math.min(-25, dbfs));
        return (float) Math.pow(10.0, clamped / 20.0);
    }

    public static long getTotalSilenceSavedMs() {
        synchronized (STATS_LOCK) {
            return SoundCloudSettings.getLong(SoundCloudSettings.KEY_STATS_SILENCE_SAVED_MS, 0L);
        }
    }

    public static void resetSilenceSavedStats() {
        synchronized (STATS_LOCK) {
            SoundCloudSettings.putLong(SoundCloudSettings.KEY_STATS_SILENCE_SAVED_MS, 0L);
        }
    }

    public boolean shouldSkip(ByteBuffer input, int sampleRate, int channels, int encoding) {
        if (!SoundCloudSettings.isActive("silence_skipper")) {
            consecutiveSilentFrames = 0L;
            return false;
        }
        if (!settingsLoaded) {
            onSettingChanged();
        }
        return shouldSkipInternal(input, sampleRate, channels, encoding, cachedThreshold, cachedMinSilenceMs);
    }

    public boolean shouldSkipInternal(ByteBuffer input, int sampleRate, int channels, int encoding) {
        return shouldSkipInternal(input, sampleRate, channels, encoding, DEFAULT_SILENCE_THRESHOLD, DEFAULT_MIN_SILENCE_MS);
    }

    public boolean shouldSkipInternal(
            ByteBuffer input, int sampleRate, int channels, int encoding, float threshold, long minSilenceMs) {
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
                if (s > threshold) {
                    silent = false;
                    break;
                }
            }
        } else if (encoding == SoftEffects.ENCODING_PCM_16BIT) {
            for (int i = 0; i < frames * channels; i++) {
                float s = Math.abs(input.getShort(pos + i * 2) / 32768f);
                if (s > threshold) {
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
        if (silentMs >= minSilenceMs) {
            long chunkMs = Math.max(1L, (frames * 1000L) / sampleRate);
            pendingSavedMs += chunkMs;
            if (pendingSavedMs >= 1000L) {
                flushSavedMs();
            }
            input.position(input.limit());
            return true;
        }
        return false;
    }

    private void flushSavedMs() {
        if (pendingSavedMs > 0L) {
            synchronized (STATS_LOCK) {
                long cur = SoundCloudSettings.getLong(SoundCloudSettings.KEY_STATS_SILENCE_SAVED_MS, 0L);
                SoundCloudSettings.putLong(SoundCloudSettings.KEY_STATS_SILENCE_SAVED_MS, cur + pendingSavedMs);
                pendingSavedMs = 0L;
            }
        }
    }
}
