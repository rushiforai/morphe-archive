package app.template.extension.zalo.video;

import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;

import java.io.IOException;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Send videos in high quality": raises the settings Zalo compresses a chat video with, up to 1080p, 8 Mbps, 60 fps. */
@SuppressWarnings("unused")
public final class SendVideoQuality {
    private static final int AUDIO_BIT_RATE = 131_072;

    private SendVideoQuality() { }

    /**
     * {@code config} is Zalo's VideoNativeCompressConfig (a: resolution, b and c: bitrate without and with effects,
     * d: frame rate, e: profile, f: preset). Returns it unchanged when this video would not gain anything.
     */
    public static Object raise(Object config, Object job, Object limits, Object target) {
        try {
            String type = ((Enum<?>) target).name();
            if (!type.equals("Chat") && !type.equals("ChatHd") || !isEnabled()) return config;
            Object input = field(job, "a");
            String path = (String) field(input, "a");
            int shortSide = Math.min((int) field(input, "b"), (int) field(input, "c"));
            int duration = (int) field(input, "d");
            int limitMb = (int) limits.getClass().getMethod("e").invoke(limits);
            int bitRate = Integer.parseInt((String) field(config, "b"));
            int[] better = choose(shortSide, duration, limitMb, sourceBitRate(path), sourceFrameRate(path), bitRate);
            if (better == null) return config;
            String resolution = (String) field(config, "a");
            String rate = String.valueOf(better[1]);
            Object raised = config.getClass()
                .getConstructor(String.class, String.class, String.class, String.class, String.class, String.class)
                .newInstance(better[0] > height(resolution) ? better[0] + "p" : resolution, rate, rate,
                    better[2] > 0 ? String.valueOf(better[2]) : field(config, "d"), field(config, "e"), field(config, "f"));
            NezumiLog.i(Patch.SEND_VIDEOS_IN_HIGH_QUALITY, "SendVideoQuality", type + " " + duration + " ms: " + raised);
            return raised;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.e(Patch.SEND_VIDEOS_IN_HIGH_QUALITY, "SendVideoQuality", "kept Zalo's settings", failure);
            return config;
        }
    }

    /**
     * {height, bitrate, frame rate or 0 to keep Zalo's}, or null to keep Zalo's settings. The bitrate goes down for
     * a long video so it still fits Zalo's size limit, and the picture is never made larger than the source.
     */
    static int[] choose(int shortSide, int durationMs, int limitMb, int sourceBitRate, int sourceFrameRate, int zaloBitRate) {
        if (durationMs <= 0 || limitMb <= 0) return null;
        long fitting = limitMb * 8_388_608L * 9 / 10 * 1000 / durationMs - AUDIO_BIT_RATE;
        // The source may use a codec that needs fewer bits than the H.264 Zalo writes.
        if (sourceBitRate > 0) fitting = Math.min(fitting, sourceBitRate * 3L / 2);
        int height = shortSide >= 1080 && fitting >= 4_000_000 ? 1080 : shortSide >= 720 && fitting >= 2_000_000 ? 720 : 480;
        int bitRate = (int) Math.min(fitting, height == 1080 ? 8_000_000 : height == 720 ? 5_000_000 : 2_500_000);
        if (bitRate <= zaloBitRate) return null;
        return new int[] {height, bitRate, sourceFrameRate > 40 && bitRate >= 4_000_000 ? 60 : 0};
    }

    private static int height(String resolution) {
        return resolution.matches("\\d{3,4}p") ? Integer.parseInt(resolution.substring(0, resolution.length() - 1)) : 480;
    }

    private static int sourceBitRate(String path) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            String value = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE);
            return value == null ? 0 : Integer.parseInt(value);
        } catch (RuntimeException unknown) {
            return 0;
        } finally {
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
                // Nothing left to free.
            }
        }
    }

    private static int sourceFrameRate(String path) {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(path);
            for (int track = 0; track < extractor.getTrackCount(); track++) {
                MediaFormat format = extractor.getTrackFormat(track);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("video/") && format.containsKey(MediaFormat.KEY_FRAME_RATE)) {
                    return format.getInteger(MediaFormat.KEY_FRAME_RATE);
                }
            }
            return 0;
        } catch (IOException | RuntimeException unknown) {
            return 0;
        } finally {
            extractor.release();
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return owner.getClass().getField(name).get(owner);
    }

    private static boolean isEnabled() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.SEND_VIDEOS_IN_HIGH_QUALITY), NezumiPrefs.SEND_VIDEOS_IN_HIGH_QUALITY, false);
    }
}
