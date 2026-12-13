/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import java.util.Locale;

/**
 * Codec and bitrate choices of call recordings (audio and video), as plain Java (no Android calls) so they can be unit
 * tested. Device checks live in {@link CodecSupport}.
 */
public final class RecordingCodecs {
    private RecordingCodecs() { }

    // ---- audio ----

    /** Pref value of AAC in an m4a (default, plays everywhere). */
    public static final String AAC = "aac";
    /** Pref value of Opus in an ogg (voice calls only). */
    public static final String OPUS = "opus";

    /** AAC bitrate presets in kbps (total for the file). */
    public static final int[] AAC_KBPS = { 32, 48, 64, 96, 128 };
    /** Opus bitrate presets in kbps (total for the file). */
    public static final int[] OPUS_KBPS = { 12, 16, 24, 32, 48 };
    public static final int AAC_DEFAULT_KBPS = 64;
    public static final int OPUS_DEFAULT_KBPS = 16;

    /** Sample rates the Opus encoder accepts. */
    private static final int[] OPUS_RATES = { 8000, 12000, 16000, 24000, 48000 };

    /** The stored codec pref as {@link #AAC} or {@link #OPUS}; anything unknown is AAC. */
    public static String audioCodec(String stored) {
        return OPUS.equalsIgnoreCase(stored == null ? null : stored.trim()) ? OPUS : AAC;
    }

    public static int[] audioPresets(String codec) {
        return (OPUS.equals(audioCodec(codec)) ? OPUS_KBPS : AAC_KBPS).clone();
    }

    public static int defaultAudioKbps(String codec) {
        return OPUS.equals(audioCodec(codec)) ? OPUS_DEFAULT_KBPS : AAC_DEFAULT_KBPS;
    }

    /** {@code kbps} snapped to the nearest preset of {@code codec} (the lower one on a tie); non-positive gives the default. */
    public static int snapAudioKbps(String codec, int kbps) {
        if (kbps <= 0) return defaultAudioKbps(codec);
        int[] presets = OPUS.equals(audioCodec(codec)) ? OPUS_KBPS : AAC_KBPS;
        int best = presets[0];
        for (int preset : presets) {
            if (Math.abs(preset - kbps) < Math.abs(best - kbps)) best = preset;
        }
        return best;
    }

    /**
     * AAC encoder bitrate in bit/s. The chosen value is the file's total bitrate, except the default
     * 64 kbps keeps the earlier behaviour of 96 kbps for stereo.
     */
    public static int aacBitRate(int kbps, int channels) {
        if (kbps == AAC_DEFAULT_KBPS && channels >= 2) return 96_000;
        return kbps * 1000;
    }

    public static boolean opusAcceptsRate(int sampleRate) {
        for (int rate : OPUS_RATES) if (rate == sampleRate) return true;
        return false;
    }

    /**
     * Sample rate to feed the Opus encoder: the WAV's own rate when Opus accepts it, otherwise 16 kHz
     * for low bitrates (16 kbps and below) and 48 kHz above that.
     */
    public static int opusSampleRate(int wavRate, int kbps) {
        if (opusAcceptsRate(wavRate)) return wavRate;
        return kbps <= 16 ? 16000 : 48000;
    }

    /** File extension of an audio-only recording in {@code codec}. */
    public static String audioExtension(String codec) {
        return OPUS.equals(audioCodec(codec)) ? "ogg" : "m4a";
    }

    /** Display name of an audio codec. */
    public static String audioLabel(String codec) {
        return OPUS.equals(audioCodec(codec)) ? "Opus" : "AAC";
    }

    /** Estimated size per minute, e.g. "~0,12 MB/phút" or "~0.12 MB/min" (kbps * 60 / 8 / 1000). */
    public static String mbPerMinute(int kbps, boolean vietnamese) {
        String value = String.format(Locale.ROOT, "%.2f", kbps * 60 / 8.0 / 1000.0);
        return vietnamese ? "~" + value.replace('.', ',') + " MB/phút" : "~" + value + " MB/min";
    }

    // ---- video ----

    /** Pref value of H.264 (default, plays everywhere). */
    public static final String AVC = "avc";
    /** Pref value of H.265 (smaller files at the same resolution and fps). */
    public static final String HEVC = "hevc";

    /**
     * Video recording profiles: { width, height, fps } for levels 0..6:
     * 0: 480p 15fps | 1: 720p 20fps | 2: 720p 30fps | 3: 1080p 30fps |
     * 4: 1080p 60fps | 5: 2K QHD 60fps | 6: 4K UHD 60fps.
     */
    public static final int[][] VIDEO_QUALITIES = {
        { 480, 854, 15 },
        { 720, 1280, 20 },
        { 720, 1280, 30 },
        { 1080, 1920, 30 },
        { 1080, 1920, 60 },
        { 1440, 2560, 60 },
        { 2160, 3840, 60 },
    };

    /** H.264 bitrates of levels 0..6 (480p..4K 60fps), bit/s. */
    public static final int[] AVC_BIT_RATES = {
        1_500_000, 3_000_000, 5_000_000, 8_000_000, 12_000_000, 18_000_000, 28_000_000
    };
    /** H.265 bitrates of levels 0..6 (480p..4K 60fps), bit/s. */
    public static final int[] HEVC_BIT_RATES = {
        900_000, 1_800_000, 3_000_000, 5_000_000, 8_000_000, 12_000_000, 18_000_000
    };
    /** Special level: auto-detects the highest smooth resolution/fps supported by this phone's encoder & RAM. */
    public static final int LEVEL_AUTO_MAX = 7;
    /** Highest valid stored video quality preference value (includes {@link #LEVEL_AUTO_MAX}). */
    public static final int MAX_VIDEO_LEVEL = LEVEL_AUTO_MAX;
    /** Standard (720p 20fps). */
    public static final int DEFAULT_VIDEO_LEVEL = 1;

    /**
     * Pure-JVM hardware-tier selector for {@link #LEVEL_AUTO_MAX}: caps the encoder-supported
     * level by total device RAM so flagships unlock up to 4K 60fps while low-RAM phones stay smooth.
     */
    public static int pickAutoMaxLevel(long totalRamBytes, int maxEncoderLevel) {
        int enc = Math.max(0, Math.min(VIDEO_QUALITIES.length - 1, maxEncoderLevel));
        long gb = 1024L * 1024L * 1024L;
        int ramCap;
        if (totalRamBytes <= 0L) {
            ramCap = 3; // safe 1080p30 if RAM query unavailable
        } else if (totalRamBytes >= (11L * gb)) {
            ramCap = 6; // 12GB+ flagship -> up to 4K 60fps
        } else if (totalRamBytes >= (75L * gb) / 10L) {
            ramCap = 5; // 8GB -> up to 2K 60fps
        } else if (totalRamBytes >= (55L * gb) / 10L) {
            ramCap = 4; // 6GB -> up to 1080p 60fps
        } else if (totalRamBytes >= (35L * gb) / 10L) {
            ramCap = 3; // 4GB -> up to 1080p 30fps
        } else if (totalRamBytes >= (25L * gb) / 10L) {
            ramCap = 2; // 3GB -> up to 720p 30fps
        } else {
            ramCap = 1; // <=2GB weak phone -> 720p 20fps
        }
        return Math.max(0, Math.min(enc, ramCap));
    }

    /**
     * Pure-JVM descending { width, height, fps } negotiation chain starting from {@code level}.
     * Guarantees high presets (4K/2K/1080p60) gracefully step down to 30fps or lower resolutions
     * if a device encoder refuses the requested size/rate.
     */
    public static int[][] fallbackChainForLevel(int level) {
        int clamped = Math.max(0, Math.min(VIDEO_QUALITIES.length - 1, level));
        java.util.List<int[]> chain = new java.util.ArrayList<>();
        int[] base = VIDEO_QUALITIES[clamped];
        chain.add(new int[] { base[0], base[1], base[2] });
        int alignedW = base[0] / 16 * 16;
        int alignedH = base[1] / 16 * 16;
        if (alignedW != base[0] || alignedH != base[1]) {
            chain.add(new int[] { alignedW, alignedH, base[2] });
        }
        // Step down 60fps -> 30fps at same resolution before dropping resolution
        if (base[2] > 30) {
            chain.add(new int[] { base[0], base[1], 30 });
        }
        for (int i = clamped - 1; i >= 0; i--) {
            int[] lower = VIDEO_QUALITIES[i];
            chain.add(new int[] { lower[0], lower[1], lower[2] });
        }
        return chain.toArray(new int[0][]);
    }

    /** The stored video codec pref as {@link #AVC} or {@link #HEVC}; anything unknown is H.264. */
    public static String videoCodec(String stored) {
        return HEVC.equalsIgnoreCase(stored == null ? null : stored.trim()) ? HEVC : AVC;
    }

    /** Video bitrate in bit/s of a level (out of range: Standard) in {@code codec}. */
    public static int videoBitRate(int level, String codec) {
        int index = level >= 0 && level < AVC_BIT_RATES.length ? level : DEFAULT_VIDEO_LEVEL;
        return (HEVC.equals(videoCodec(codec)) ? HEVC_BIT_RATES : AVC_BIT_RATES)[index];
    }

    /** Display name of a video codec. */
    public static String videoLabel(String codec) {
        return HEVC.equals(videoCodec(codec)) ? "H.265" : "H.264";
    }

    /** A bitrate in Mbps for labels: "3", "1.5", "0.9". */
    public static String mbps(int bitRate) {
        int tenths = Math.round(bitRate / 100_000f);
        return tenths % 10 == 0 ? String.valueOf(tenths / 10) : (tenths / 10) + "." + (tenths % 10);
    }

    /**
     * Streaming linear resampler for interleaved 16-bit little-endian PCM. Feed the input in any
     * chunk sizes (whole frames); the output is the same as feeding it at once. The last
     * fraction of a frame at the very end is dropped.
     */
    public static final class Resampler {
        private final int channels;
        private final long from;
        private final long to;
        private final int[] previous;
        private boolean havePrevious;
        private long inputFrames; // frames consumed so far
        private long outputFrames; // frames produced so far

        public Resampler(int channels, int fromRate, int toRate) {
            if (channels < 1 || fromRate <= 0 || toRate <= 0) throw new IllegalArgumentException("bad layout");
            this.channels = channels;
            this.from = fromRate;
            this.to = toRate;
            this.previous = new int[channels];
        }

        /** Resamples {@code length} bytes of {@code pcm} (a multiple of the frame size); returns the new bytes. */
        public byte[] process(byte[] pcm, int offset, int length) {
            int frameBytes = channels * 2;
            int frames = length / frameBytes;
            if (frames <= 0) return new byte[0];
            // Frame index (in the whole stream) of the first frame in this chunk; previous is at first - 1.
            long first = inputFrames;
            long last = first + frames - 1;
            long lastNeeded = last - 1; // output frame k needs input floor(k*from/to) and the one after it
            long count = 0;
            long probe = outputFrames;
            // Count the output frames whose left neighbour index is <= lastNeeded.
            if (lastNeeded >= first - (havePrevious ? 1 : 0)) {
                long maxK = ((lastNeeded + 1) * to - 1) / from; // largest k with k*from/to < lastNeeded + 1
                count = Math.max(0, maxK - probe + 1);
            }
            byte[] out = new byte[(int) (count * frameBytes)];
            int position = 0;
            for (long k = outputFrames; k < outputFrames + count; k++) {
                long numerator = k * from;
                long index = numerator / to;
                long remainder = numerator % to;
                for (int channel = 0; channel < channels; channel++) {
                    int left = sample(pcm, offset, frameBytes, first, index, channel);
                    int right = sample(pcm, offset, frameBytes, first, index + 1, channel);
                    long value = left + (right - left) * remainder / to;
                    out[position++] = (byte) value;
                    out[position++] = (byte) (value >> 8);
                }
            }
            outputFrames += count;
            int tail = offset + (frames - 1) * frameBytes;
            for (int channel = 0; channel < channels; channel++) {
                previous[channel] = (short) ((pcm[tail + channel * 2] & 0xFF) | (pcm[tail + channel * 2 + 1] << 8));
            }
            havePrevious = true;
            inputFrames += frames;
            return out;
        }

        private int sample(byte[] pcm, int offset, int frameBytes, long first, long index, int channel) {
            if (index < first) return previous[channel];
            int at = offset + (int) (index - first) * frameBytes + channel * 2;
            return (short) ((pcm[at] & 0xFF) | (pcm[at + 1] << 8));
        }
    }
}
