package me.toidicakhia.extension.locket.camera;

import android.content.Context;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Caps the Media3 crop encoder so a 60-second video still fits Locket's
 * roughly 6 MB upload limit.
 *
 * <p>Locket crops the recorded video with Media3 Transformer. The stock
 * encoder picks its bitrate from the resolution, which makes a one-minute clip
 * far too large. This hook swaps in the same encoder factory with an explicit
 * 600 kbps video bitrate. Audio keeps Media3's default settings.
 *
 * <p>The transformer classes are referenced reflectively because the extension
 * does not compile against Media3.
 */
@SuppressWarnings("unused")
public final class LocketVideoEncoder {

    private static final int VIDEO_BITRATE_BPS = 600_000;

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
            Object settings = buildVideoEncoderSettings();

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

    private static Object buildVideoEncoderSettings() throws Exception {
        Class<?> settingsBuilderType =
                Class.forName("androidx.media3.transformer.M$b");
        Object settingsBuilder = settingsBuilderType.getConstructor().newInstance();
        settingsBuilderType.getMethod("b", int.class)
                .invoke(settingsBuilder, VIDEO_BITRATE_BPS);
        return settingsBuilderType.getMethod("a").invoke(settingsBuilder);
    }
}
