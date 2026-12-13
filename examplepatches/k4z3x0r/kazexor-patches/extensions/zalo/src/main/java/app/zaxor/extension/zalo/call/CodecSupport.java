/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.ActivityManager;
import android.content.Context;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.os.Build;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/** What this device can encode for call recordings, and the codec settings in effect. */
public final class CodecSupport {
    private CodecSupport() { }

    private static final String TAG = "CodecSupport";
    private static volatile Boolean opus;
    private static volatile Boolean hevc;
    private static volatile int cachedMaxAvcLevel = -1;
    private static volatile int cachedMaxHevcLevel = -1;

    /** Opus in ogg needs Android 10 (MediaMuxer ogg output) and an Opus encoder. */
    public static boolean canEncodeOpus() {
        Boolean known = opus;
        if (known == null) {
            known = Build.VERSION.SDK_INT >= 29 && hasEncoder(MediaFormat.MIMETYPE_AUDIO_OPUS);
            opus = known;
        }
        return known;
    }

    /** Whether the device has an H.265 (HEVC) video encoder. */
    public static boolean canEncodeHevc() {
        Boolean known = hevc;
        if (known == null) {
            known = hasEncoder(MediaFormat.MIMETYPE_VIDEO_HEVC);
            hevc = known;
        }
        return known;
    }

    private static boolean hasEncoder(String mime) {
        try {
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (!info.isEncoder()) continue;
                for (String type : info.getSupportedTypes()) {
                    if (type.equalsIgnoreCase(mime)) return true;
                }
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "codec list unavailable", failure);
        }
        return false;
    }

    /** The stored audio codec ({@link RecordingCodecs#AAC} or {@link RecordingCodecs#OPUS}), whether or not the device can use it. */
    public static String storedAudioCodec(Context context) {
        String stored = null;
        if (context != null) {
            try {
                stored = ZaxorPrefs.of(context).getString(ZaxorPrefs.CALL_RECORDING_AUDIO_CODEC, null);
            } catch (ClassCastException wrongType) {
                stored = null;
            }
        }
        return RecordingCodecs.audioCodec(stored);
    }

    /** The audio codec voice recordings are encoded with: the stored one, or AAC when Opus is not available. */
    public static String effectiveAudioCodec(Context context) {
        String codec = storedAudioCodec(context);
        return RecordingCodecs.OPUS.equals(codec) && !canEncodeOpus() ? RecordingCodecs.AAC : codec;
    }

    /** The stored bitrate of {@code codec} in kbps, snapped to its presets. */
    public static int audioKbps(Context context, String codec) {
        String key = RecordingCodecs.OPUS.equals(RecordingCodecs.audioCodec(codec))
            ? ZaxorPrefs.CALL_RECORDING_OPUS_KBPS : ZaxorPrefs.CALL_RECORDING_AAC_KBPS;
        int stored = ZaxorPrefs.integer(context, key, RecordingCodecs.defaultAudioKbps(codec));
        return RecordingCodecs.snapAudioKbps(codec, stored);
    }

    /** The stored video codec ({@link RecordingCodecs#AVC} or {@link RecordingCodecs#HEVC}), whether or not the device can use it. */
    public static String storedVideoCodec(Context context) {
        String stored = null;
        if (context != null) {
            try {
                stored = ZaxorPrefs.of(context).getString(ZaxorPrefs.CALL_RECORDING_VIDEO_CODEC, null);
            } catch (ClassCastException wrongType) {
                stored = null;
            }
        }
        return RecordingCodecs.videoCodec(stored);
    }

    /** The video codec recordings start with: the stored one, or H.264 when there is no H.265 encoder. */
    public static String effectiveVideoCodec(Context context) {
        String codec = storedVideoCodec(context);
        return RecordingCodecs.HEVC.equals(codec) && !canEncodeHevc() ? RecordingCodecs.AVC : codec;
    }

    /**
     * Resolves the optimal {@link RecordingCodecs#LEVEL_AUTO_MAX} recording level (0..6) for this
     * specific device by combining hardware {@link MediaCodecInfo.VideoCapabilities} with total RAM.
     */
    public static int resolveAutoMaxVideoLevel(Context context, String codec) {
        boolean useHevc = RecordingCodecs.HEVC.equals(RecordingCodecs.videoCodec(codec)) && canEncodeHevc();
        int encMax = probeMaxEncoderLevel(useHevc);
        long totalRam = readTotalRamBytes(context);
        return RecordingCodecs.pickAutoMaxLevel(totalRam, encMax);
    }

    private static int probeMaxEncoderLevel(boolean hevcCodec) {
        int cached = hevcCodec ? cachedMaxHevcLevel : cachedMaxAvcLevel;
        if (cached >= 0) return cached;
        String mime = hevcCodec ? MediaFormat.MIMETYPE_VIDEO_HEVC : MediaFormat.MIMETYPE_VIDEO_AVC;
        int best = 1; // 720p20 baseline
        try {
            for (MediaCodecInfo info : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                if (!info.isEncoder()) continue;
                MediaCodecInfo.CodecCapabilities caps = null;
                for (String type : info.getSupportedTypes()) {
                    if (type.equalsIgnoreCase(mime)) {
                        caps = info.getCapabilitiesForType(type);
                        break;
                    }
                }
                if (caps == null) continue;
                MediaCodecInfo.VideoCapabilities vc = caps.getVideoCapabilities();
                if (vc == null) continue;
                for (int i = RecordingCodecs.VIDEO_QUALITIES.length - 1; i > best; i--) {
                    int[] q = RecordingCodecs.VIDEO_QUALITIES[i];
                    if (vc.areSizeAndRateSupported(q[0], q[1], q[2])) {
                        best = i;
                        break;
                    }
                }
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "video capability probe failed", failure);
        }
        if (hevcCodec) cachedMaxHevcLevel = best;
        else cachedMaxAvcLevel = best;
        return best;
    }

    private static long readTotalRamBytes(Context context) {
        if (context == null) return 0L;
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return 0L;
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return mi.totalMem;
        } catch (RuntimeException ignored) {
            return 0L;
        }
    }
}
