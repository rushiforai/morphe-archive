/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo with dedicated Instants (QUICKSNAP) support.
 * See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.uploadQuality;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;

/**
 * Runtime hooks for raising Instagram's video and photo upload quality caps across Stories,
 * Instants ({@code ShareType.QUICKSNAP}), and optionally all other share types.
 * <p>
 * Every hook fails open: with switches off, uninitialized settings, or any unexpected error,
 * Instagram's own values are returned unchanged.
 */
public final class UploadQuality {
    /** Enum names from {@code com.instagram.pendingmedia.model.constants.ShareType}. */
    static final String STORY = "STORY";
    static final String QUICKSNAP = "QUICKSNAP";
    static final String SCOPE_ALL = "all";

    /** Widest width Instagram's own width step recognizes by name. */
    static final int STEP_TOP = 1440;
    static final int WIDTH_1080 = 1080;
    static final int FPS_60 = 60;
    static final int DEFAULT_INSTANTS_BITRATE_MBPS = 6;
    static final int DEFAULT_INSTANTS_FPS = 30;

    /** What the phone's video encoder accepts; fps > 0 checks size and frame rate together. */
    interface Encoder {
        boolean takes(int width, int height, int fps);
    }

    private static final class WidthRequest {
        final int original;
        final int wanted;

        WidthRequest(int original, int wanted) {
            this.original = original;
            this.wanted = wanted;
        }
    }

    /** Original and requested widths passed from {@link #resolution} to {@link #renderWidth} on the same thread. */
    private static final ThreadLocal<WidthRequest> WANTED = new ThreadLocal<>();

    private static volatile Encoder encoder;
    private static volatile boolean encoderRead;

    private UploadQuality() {
    }

    /**
     * Injected at the start of Instagram's {@code high_quality_media_upload} check.
     * Returning {@code true} uses Instagram's high-quality path (1080p / 9 Mbps);
     * returning {@code false} lets Instagram's own check run.
     */
    public static boolean fullQuality(Object shareType) {
        try {
            return covered(shareType);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Raises video encoder bitrate to the chosen floor for covered uploads. */
    public static int bitrate(Object shareType, int instagram) {
        try {
            if (instagram <= 0 || !covered(shareType)) return instagram;
            int mbps = parseInt(SharedPref.getStringPref(Settings.UPLOAD_VIDEO_BITRATE), 0);
            if (mbps <= 0) return instagram;
            int wanted = mbps * 1_000_000;
            return Math.max(wanted, instagram);
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /**
     * Raises the width requested of Instagram's width step when the encoder can handle it.
     * Choices above 1440 ask the step for up to 1440 and store the target in {@link #WANTED}
     * so {@link #renderWidth} finishes raising it.
     */
    public static int resolution(Object shareType, int instagram) {
        WANTED.remove();
        try {
            if (!covered(shareType)) return instagram;
            int wanted = parseInt(SharedPref.getStringPref(Settings.UPLOAD_VIDEO_RESOLUTION), 0);
            if (wanted <= instagram) return instagram;
            Encoder phone = encoder();
            if (phone == null) return instagram;
            int target = Math.min(wanted, STEP_TOP);
            if (!phone.takes(target, portraitHeight(target), 0)) {
                target = instagram;
            }
            WANTED.set(new WidthRequest(instagram, wanted));
            return target;
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /** Raises the width after Instagram's width cap, bounded by source width and H.264 encoder limits. */
    public static int renderWidth(int width, int source) {
        WidthRequest request = WANTED.get();
        WANTED.remove();
        try {
            if (request == null || width <= 0) return width;
            int fallback = request.original > 0 && request.original < width ? request.original : width;
            Encoder phone = encoder();
            if (phone == null) return fallback;
            int top = Math.max(width, Math.min(request.wanted, source)) & ~1;
            int[] widths = {top, STEP_TOP, WIDTH_1080};
            for (int candidate : widths) {
                if (candidate <= fallback || candidate > top || !phone.takes(candidate, portraitHeight(candidate), 0)) continue;
                return candidate;
            }
            return fallback;
        } catch (Throwable ignored) {
            return width;
        }
    }

    /** Raises the server-supplied {@code transcode_dimension} before the upload encode is built. */
    public static int uploadSize(Object shareType, int server, int shortSide) {
        try {
            if (server <= 0 || !covered(shareType)) return server;
            int serverWidth = shortSide != 0 ? server : server * 9 / 16;
            int choice = parseInt(SharedPref.getStringPref(Settings.UPLOAD_VIDEO_RESOLUTION), 0);
            if (choice <= serverWidth) return server;
            Encoder phone = encoder();
            if (phone == null) return server;
            int[] widths = {choice, STEP_TOP, WIDTH_1080};
            for (int width : widths) {
                if (width > choice || width <= serverWidth || !phone.takes(width, portraitHeight(width), 0)) continue;
                return shortSide != 0 ? width : portraitHeight(width);
            }
            return server;
        } catch (Throwable ignored) {
            return server;
        }
    }

    /**
     * Raises video frame rate for covered uploads where the caller does not supply dimensions.
     * Above 60 fps checks against the configured resolution floor (at least 1080p).
     */
    public static int frameRate(Object shareType, int instagram) {
        try {
            int configured = parseInt(SharedPref.getStringPref(Settings.UPLOAD_VIDEO_RESOLUTION), 0);
            return frameRateForWidth(shareType, instagram, Math.max(WIDTH_1080, configured));
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /** Raises video frame rate, validating above 60 fps against this upload's own resolved size. */
    public static int frameRate(Object shareType, int instagram, int size, int shortSide) {
        int width = size > 0 ? (shortSide != 0 ? size : size * 9 / 16) : 0;
        return frameRateForWidth(shareType, instagram, width);
    }

    private static int frameRateForWidth(Object shareType, int instagram, int width) {
        try {
            if (!covered(shareType)) return instagram;
            int fps = parseInt(SharedPref.getStringPref(Settings.UPLOAD_FRAME_RATE), 0);
            if (fps <= instagram) return instagram;
            if (fps > FPS_60) {
                Encoder phone = encoder();
                if (phone == null || width <= 0 || !phone.takes(width, portraitHeight(width), fps)) fps = FPS_60;
                if (fps <= instagram) return instagram;
            }
            return fps;
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /**
     * Raises JPEG compression quality (0 keeps Instagram's value).
     * Instagram's photo setup hook has no share type, so this applies whenever either switch is on.
     */
    public static int photoQuality(int instagram) {
        try {
            if (instagram <= 0 || !anyPhotoQualityEnabled()) return instagram;
            int percent = parseInt(SharedPref.getStringPref(Settings.UPLOAD_PHOTO_QUALITY), 0);
            if (percent <= instagram) return instagram;
            return Math.min(100, percent);
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /**
     * Enables Instagram's 3072 / 4096 / 8192 photo size tiers up to the chosen longest side.
     * Instagram's photo size hook has no share type, so this applies whenever either switch is on.
     */
    public static int photoTier(int edge, int instagram) {
        try {
            if (instagram != 0 || !anyPhotoQualityEnabled()) return instagram;
            int choice = parseInt(SharedPref.getStringPref(Settings.UPLOAD_PHOTO_SIZE), 0);
            if (choice < edge) return instagram;
            return 1;
        } catch (Throwable ignored) {
            return instagram;
        }
    }

    /** Bitrate (bps) used by {@code InstantsVideoTranscoder} when converting non-H.264 gallery videos. */
    public static int instantsTranscodeBitrate() {
        try {
            if (!SettingsStatus.uploadFullQuality) return DEFAULT_INSTANTS_BITRATE_MBPS * 1_000_000;
            int mbps = parseInt(SharedPref.getStringPref(Settings.INSTANTS_TRANSCODE_BITRATE), DEFAULT_INSTANTS_BITRATE_MBPS);
            if (mbps < DEFAULT_INSTANTS_BITRATE_MBPS) mbps = DEFAULT_INSTANTS_BITRATE_MBPS;
            if (mbps > 25) mbps = 25;
            return mbps * 1_000_000;
        } catch (Throwable ignored) {
            return DEFAULT_INSTANTS_BITRATE_MBPS * 1_000_000;
        }
    }

    /** Frame rate used by {@code InstantsVideoTranscoder}, falling back to 30 fps if unsupported. */
    public static int instantsTranscodeFrameRate(int width, int height) {
        try {
            if (!SettingsStatus.uploadFullQuality) return DEFAULT_INSTANTS_FPS;
            int fps = parseInt(SharedPref.getStringPref(Settings.INSTANTS_TRANSCODE_FRAME_RATE), DEFAULT_INSTANTS_FPS);
            if (fps <= DEFAULT_INSTANTS_FPS) return DEFAULT_INSTANTS_FPS;
            Encoder phone = encoder();
            if (phone == null || width <= 0 || height <= 0 || !phone.takes(width, height, FPS_60)) {
                return DEFAULT_INSTANTS_FPS;
            }
            return FPS_60;
        } catch (Throwable ignored) {
            return DEFAULT_INSTANTS_FPS;
        }
    }

    public static boolean anyVideoQualityEnabled() {
        try {
            return SettingsStatus.uploadFullQuality && (storiesEnabled() || instantsEnabled());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean anyPhotoQualityEnabled() {
        return storiesEnabled() || instantsEnabled();
    }

    private static boolean storiesEnabled() {
        return Boolean.TRUE.equals(SharedPref.getBooleanPref(Settings.UPLOAD_STORIES_AT_FULL_QUALITY));
    }

    private static boolean instantsEnabled() {
        return Boolean.TRUE.equals(SharedPref.getBooleanPref(Settings.INSTANTS_FULL_QUALITY));
    }

    private static boolean covered(Object shareType) {
        if (!(shareType instanceof Enum)) return false;
        String name = ((Enum<?>) shareType).name();
        if (QUICKSNAP.equals(name) && instantsEnabled()) return true;
        if (!storiesEnabled()) return false;
        if (STORY.equals(name)) return true;
        return SCOPE_ALL.equals(SharedPref.getStringPref(Settings.UPLOAD_QUALITY_APPLIES_TO));
    }

    static int portraitHeight(int width) {
        return Math.round(width * 16f / 9f) & ~1;
    }

    private static int parseInt(String value, int fallback) {
        if (value == null || value.isEmpty()) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static Encoder encoder() {
        if (encoderRead) return encoder;
        Encoder found = null;
        try {
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (!info.isEncoder() || !supportsAvc(info)) continue;
                MediaCodecInfo.VideoCapabilities video =
                        info.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC).getVideoCapabilities();
                if (video != null) {
                    found = (width, height, fps) -> fps > 0
                            ? video.areSizeAndRateSupported(width, height, fps)
                            : video.isSizeSupported(width, height);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        encoder = found;
        encoderRead = true;
        return found;
    }

    private static boolean supportsAvc(MediaCodecInfo info) {
        for (String type : info.getSupportedTypes()) {
            if (MediaFormat.MIMETYPE_VIDEO_AVC.equalsIgnoreCase(type)) return true;
        }
        return false;
    }

    static void encoderForTests(Encoder stand) {
        encoder = stand;
        encoderRead = true;
    }

    static void resetForTests() {
        encoder = null;
        encoderRead = false;
        WANTED.remove();
    }
}
