package app.template.extension.zalo.call;

import android.content.Context;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.os.Build;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

// [Antigravity 2026-12-06] Locked to best recording settings without UI toggles:
// Audio = AAC 128 kbps (.m4a, universal compatibility + highest clarity),
// Video = 720p 30fps H.265 (auto fallback to H.264 if unsupported/fails).
/** Device codec capability checks and locked best-quality recording defaults. */
public final class CodecSupport {
    private CodecSupport() { }

    private static final String TAG = "CodecSupport";
    private static final int BEST_AAC_KBPS = 128;
    private static final int BEST_VIDEO_QUALITY = 2; // 720p 30fps
    private static volatile Boolean opus;
    private static volatile Boolean hevc;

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
            ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "codec list unavailable", failure);
        }
        return false;
    }

    public static String storedAudioCodec(Context context) {
        return RecordingCodecs.AAC;
    }

    public static String effectiveAudioCodec(Context context) {
        return RecordingCodecs.AAC;
    }

    public static int audioKbps(Context context, String codec) {
        return RecordingCodecs.OPUS.equals(RecordingCodecs.audioCodec(codec))
            ? 48 : BEST_AAC_KBPS;
    }

    public static String storedVideoCodec(Context context) {
        return RecordingCodecs.HEVC;
    }

    public static String effectiveVideoCodec(Context context) {
        return canEncodeHevc() ? RecordingCodecs.HEVC : RecordingCodecs.AVC;
    }

    public static int videoQuality(Context context) {
        return BEST_VIDEO_QUALITY;
    }
}
