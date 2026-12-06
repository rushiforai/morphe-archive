package me.toidicakhia.extension.locket.camera;

import android.content.Context;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Caps the Media3 crop encoder so a 60-second video fits Locket's practical
 * upload ceiling.
 *
 * <p>Locket crops the recorded video with Media3 Transformer. The stock
 * encoder picks its bitrate from the resolution, which makes a one-minute clip
 * far too large. This hook swaps in the same encoder factory with the bitrate
 * chosen in Locket Extra. The default is 1,000 kbps (about 8 MB per minute
 * with audio); the slider ranges from 600 to 1,200 kbps. Audio keeps Media3's
 * default settings.
 *
 * <p>The transformer classes are referenced reflectively because the extension
 * does not compile against Media3.
 */
@SuppressWarnings("unused")
public final class LocketVideoEncoder {

    private LocketVideoEncoder() {
    }

    /**
     * Replaces the video encoder settings on a Media3 encoder-factory builder
     * before the factory reads them.
     */
    public static void configureEncoderBuilder(Object builder) {
        if (builder == null || !LocketSettings.isRecordVideoActive()) {
            return;
        }

        Context context = LocketSettings.getAppContext();
        if (context == null) {
            return;
        }

        try {
            Object settings = buildVideoEncoderSettings(
                    LocketSettings.getVideoBitrateKbps() * 1000
            );

            for (Field field : builder.getClass().getDeclaredFields()) {
                if (field.getType().getName().equals("androidx.media3.transformer.M")) {
                    field.setAccessible(true);
                    field.set(builder, settings);
                    return;
                }
            }
        } catch (Throwable ignored) {
            // Keep the stock encoder when Media3's internal layout changes.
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
