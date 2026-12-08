package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Caps the Media3 crop encoder so a 60-second video fits Locket's practical
 * upload ceiling.
 *
 * <p>Locket crops the recorded video with Media3 Transformer. The stock
 * encoder picks its bitrate from the resolution, which makes a one-minute clip
 * far too large. {@link LocketVideoCrop} first probes the source and stages a
 * bitrate/resolution plan for a ~10 MB upload ceiling; this hook applies that
 * plan when present. Otherwise it falls back to Locket Extra's 600-1,200 kbps
 * slider (default 1,000 kbps, about 8 MB per minute with audio). Audio keeps
 * Media3's default settings.
 *
 * <p>The transformer classes are referenced reflectively because the extension
 * does not compile against Media3.
 */
@SuppressWarnings("unused")
public final class LocketVideoEncoder {

    private static final String TAG = "LocketVideoEncoder";

    private LocketVideoEncoder() {
    }

    /**
     * Replaces the video encoder settings on a Media3 encoder-factory builder
     * before the factory reads them.
     */
    public static void configureEncoderBuilder(Object builder) {
        if (builder == null) {
            return;
        }

        // LocketVideoCrop probes the source and stages a bitrate that keeps the
        // transcode under the ~10 MB upload ceiling. The Extra slider remains
        // the fallback (and an upper cap) for clips without a staged plan.
        int pendingBitrateBps = LocketVideoCrop.consumePendingBitrateBps();
        int bitrateBps;
        if (pendingBitrateBps > 0) {
            bitrateBps = pendingBitrateBps;
            if (LocketSettings.isRecordVideoActive()) {
                bitrateBps = Math.min(
                        bitrateBps,
                        LocketSettings.getVideoBitrateKbps() * 1000
                );
            }
        } else if (LocketSettings.isRecordVideoActive()) {
            bitrateBps = LocketSettings.getVideoBitrateKbps() * 1000;
        } else {
            return;
        }

        try {
            Object settings = buildVideoEncoderSettings(bitrateBps);

            for (Field field : builder.getClass().getDeclaredFields()) {
                if (field.getType().getName().equals("androidx.media3.transformer.M")) {
                    field.setAccessible(true);
                    field.set(builder, settings);
                    LocketLogger.i(TAG, "Video encoder bitrate: "
                            + (bitrateBps / 1000) + " kbps"
                            + (pendingBitrateBps > 0 ? " (crop plan)" : " (Extra slider)"));
                    return;
                }
            }
        } catch (Throwable error) {
            // Keep the stock encoder when Media3's internal layout changes.
            LocketLogger.w(TAG, "Could not apply the video encoder settings", error);
        }
    }

    private static Object buildVideoEncoderSettings(int bitrateBps) throws Exception {
        Class<?> settingsBuilderType =
                Class.forName("androidx.media3.transformer.M$b");
        Object settingsBuilder = settingsBuilderType.getConstructor().newInstance();
        settingsBuilderType.getMethod("b", int.class)
                .invoke(settingsBuilder, bitrateBps);
        return settingsBuilderType.getMethod("a").invoke(settingsBuilder);
    }
}
