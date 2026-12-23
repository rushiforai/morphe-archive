package app.tikkamasalla.stremio.introskip;

import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.util.Range;

/**
 * Maximum video height in lines this device can decode per codec.
 * {@link #DEFAULT} queries {@link MediaCodecList} once for HEVC, AVC and AV1 decoders
 * and caches the largest supported height per codec, assuming {@link #FALLBACK_HEIGHT}
 * (2160) when the platform gives no answer.
 */
public interface DecodeLimit {

    /** Assumed max height when the platform gives no answer. */
    int FALLBACK_HEIGHT = 2160;

    /**
     * Tallest video height in lines supported for {@code codec} ("HEVC", "H264"/"AVC", "AV1",
     * or "unknown"/null for the largest limit across codecs). Non-positive means unknown.
     */
    int maxHeight(String codec);

    /** Cached device limit backed by {@link MediaCodecList}. */
    DecodeLimit DEFAULT = new Platform();

    final class Platform implements DecodeLimit {
        private volatile int[] cached; // {hevc, avc, av1}

        @Override
        public int maxHeight(String codec) {
            int[] caps = load();
            if ("HEVC".equalsIgnoreCase(codec)) return caps[0] > 0 ? caps[0] : FALLBACK_HEIGHT;
            if ("H264".equalsIgnoreCase(codec) || "AVC".equalsIgnoreCase(codec)) {
                return caps[1] > 0 ? caps[1] : FALLBACK_HEIGHT;
            }
            if ("AV1".equalsIgnoreCase(codec)) return caps[2] > 0 ? caps[2] : FALLBACK_HEIGHT;
            int best = Math.max(caps[0], Math.max(caps[1], caps[2]));
            return best > 0 ? best : FALLBACK_HEIGHT;
        }

        private int[] load() {
            int[] hit = cached;
            if (hit != null) return hit;
            synchronized (this) {
                if (cached != null) return cached;
                cached = queryPlatform();
                return cached;
            }
        }

        private static int[] queryPlatform() {
            int[] max = new int[3];
            try {
                MediaCodecInfo[] infos = new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos();
                if (infos == null) return max;
                for (MediaCodecInfo info : infos) {
                    if (info == null || info.isEncoder()) continue;
                    String[] types = info.getSupportedTypes();
                    if (types == null) continue;
                    for (String type : types) {
                        int idx = "video/hevc".equalsIgnoreCase(type) ? 0
                                : "video/avc".equalsIgnoreCase(type) ? 1
                                : "video/av01".equalsIgnoreCase(type) ? 2 : -1;
                        if (idx < 0) continue;
                        try {
                            MediaCodecInfo.CodecCapabilities cc = info.getCapabilitiesForType(type);
                            MediaCodecInfo.VideoCapabilities vc = cc == null ? null : cc.getVideoCapabilities();
                            Range<Integer> heights = vc == null ? null : vc.getSupportedHeights();
                            Integer upper = heights == null ? null : heights.getUpper();
                            if (upper != null && upper.intValue() > max[idx]) max[idx] = upper.intValue();
                        } catch (Throwable ignored) {
                            // Try remaining codecs.
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Non-Android JVM or unavailable codec list: caller uses FALLBACK_HEIGHT.
            }
            return max;
        }
    }
}
