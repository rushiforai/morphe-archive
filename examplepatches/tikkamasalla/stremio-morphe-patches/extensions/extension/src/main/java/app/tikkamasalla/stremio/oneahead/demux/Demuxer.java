package app.tikkamasalla.stremio.oneahead.demux;

import java.util.Arrays;
import java.util.List;

/** Container-independent reader of one audio track's frames over byte ranges. */
public interface Demuxer {
    /** Receives one access unit. The array is reused after the call returns. */
    interface FrameSink {
        void onFrame(byte[] data, int off, int len, long ptsUs) throws DemuxException;
    }

    /** Reads the file's index. Costs a few small requests, never media data. */
    void open() throws DemuxException;

    List<TrackInfo> tracks();

    void select(TrackInfo track);

    /** Container's stated duration in seconds, or -1 when it states none and none could be found. */
    double durationSec();

    /** Bytes a read of this window would span (exact from an index, proportional without one); -1 when unknown. */
    long estimateBytes(long fromUs, long toUs);

    /** Sends the chosen track's frames whose time falls in [fromUs, toUs]. */
    ReadStats read(long fromUs, long toUs, FrameSink sink) throws DemuxException;

    /**
     * Fetch-level ceiling for the next read: abort once source.bytesFetched() past
     * startBytes exceeds ceilingBytes (-1 disables). Set by AudioWindowReader
     * before read(); the walk checks it where bytes are fetched, so a frame-silent
     * runaway still aborts. Default no-op (MP4 clamps by sample tables; MKV overrides).
     */
    default void setFetchCeiling(long startBytes, long ceilingBytes) {
    }

    /** SPEED-1: how the last window was fetched, for the timing line: "yes" (ranges of sound only) or "no why=...". */
    default String sparseNote() {
        return "no why=none";
    }

    /**
     * SP-359: what {@link #read} plans for this window: {bytes really asked for, seconds at the pace in force}; null when it has no
     * plan of its own (no index, a source without long or many-range requests).
     */
    default double[] plannedRead(long fromUs, long toUs) {
        return null;
    }

    /** Video keyframe times seen so far. */
    KeyframeLog keyframes();

    /**
     * Byte range {fileOffset, size} of the video keyframe at ptsUs, or null when the time is
     * not a video keyframe or the container cannot map it. MP4 only (sample tables); MKV
     * overrides with a cue-anchored cluster scan. Must be called after open() and before
     * select() clears the non-chosen tracks. Additive: the audio path never calls this.
     */
    default long[] videoKeyframeRange(long ptsUs) throws DemuxException {
        return null;
    }

    /** Video MIME (video/avc, video/hevc, video/vp9, video/av01) or null when unknown. */
    default String videoMime() {
        return null;
    }

    /** Video CodecPrivate (avcC/hvcC) or null when the codec needs none or it is unknown. */
    default byte[] videoCodecPrivate() {
        return null;
    }

    /** NAL length size for AVC/HEVC (1/2/4); 0 when Annex-B, VP9/AV1 or unknown. */
    default int videoNalLengthSize() {
        return 0;
    }

    /** Video pixel width from the container, or 0 when unknown. */
    default int videoWidth() {
        return 0;
    }

    /** Video pixel height from the container, or 0 when unknown. */
    default int videoHeight() {
        return 0;
    }

    /** What one read did. */
    final class ReadStats {
        public long frames;
        public long firstPtsUs = Long.MIN_VALUE, lastPtsUs = Long.MIN_VALUE;
        /** The stream really ends before the window does: no more data in the file for this track. */
        public boolean endOfStream;
        /** The file stops in the middle of an element, or before the place its index or header promised. */
        public boolean truncated;
        /** Times a damaged stretch had to be skipped. */
        public int resyncs;
        public long spanBytes, audioBytes, otherBytes;
        public long clusters, blocks, lacedBlocks, blockGroups;
        public final long[] laceKinds = new long[4];
        /** Largest gap between a cluster's start time and an audio block's time in it. */
        public long maxAudioSkewUs;
    }

    /**
     * Video keyframe times, from the index (Cues, stss) and from block flags actually read. The two
     * are kept apart: Matroska's Cues are normally keyframes, but only a block's own flag proves it.
     */
    final class KeyframeLog {
        private long[] indexed = new long[256], indexedOffsets = new long[256], seen = new long[256];
        private int indexedCount, seenCount;

        synchronized void add(long ptsUs, boolean fromBlock) {
            if (fromBlock) {
                if (seenCount == seen.length) seen = Arrays.copyOf(seen, seenCount * 2);
                seen[seenCount++] = ptsUs;
            } else {
                addIndexed(ptsUs, -1L);
            }
        }

        /** SP-311: records an indexed video keyframe time alongside its container byte offset (-1 if unknown). */
        public synchronized void addIndexed(long ptsUs, long byteOffset) {
            if (indexedCount == indexed.length) {
                indexed = Arrays.copyOf(indexed, indexedCount * 2);
                indexedOffsets = Arrays.copyOf(indexedOffsets, indexedCount * 2);
            }
            indexed[indexedCount] = ptsUs;
            indexedOffsets[indexedCount] = byteOffset;
            indexedCount++;
        }

        /** Times the index lists, sorted and distinct. */
        public synchronized long[] fromIndex() {
            return distinct(indexed, indexedCount);
        }

        /**
         * SP-311: returns {ptsUs[], byteOffsets[]} sorted ascending by ptsUs, deduplicated
         * (keeping earliest non-negative byte offset per timestamp), for zero-decode bitrate profiling.
         */
        public synchronized long[][] fromIndexWithOffsets() {
            int valid = 0;
            for (int i = 0; i < indexedCount; i++) {
                if (indexedOffsets[i] >= 0L) valid++;
            }
            if (valid == 0) return new long[][]{new long[0], new long[0]};
            Integer[] ord = new Integer[valid];
            int p = 0;
            for (int i = 0; i < indexedCount; i++) {
                if (indexedOffsets[i] >= 0L) ord[p++] = i;
            }
            Arrays.sort(ord, (a, b) -> {
                int c = Long.compare(indexed[a], indexed[b]);
                return c != 0 ? c : Long.compare(indexedOffsets[a], indexedOffsets[b]);
            });
            long[] ts = new long[valid];
            long[] os = new long[valid];
            int n = 0;
            for (int i = 0; i < valid; i++) {
                long t = indexed[ord[i]];
                long o = indexedOffsets[ord[i]];
                if (n == 0 || t != ts[n - 1]) {
                    ts[n] = t;
                    os[n] = o;
                    n++;
                }
            }
            return new long[][]{Arrays.copyOf(ts, n), Arrays.copyOf(os, n)};
        }

        /** Times whose own block said keyframe, sorted and distinct. */
        public synchronized long[] fromBlocks() {
            return distinct(seen, seenCount);
        }

        private static long[] distinct(long[] times, int count) {
            long[] all = Arrays.copyOf(times, count);
            Arrays.sort(all);
            int n = 0;
            for (int i = 0; i < all.length; i++) {
                if (n == 0 || all[i] != all[n - 1]) all[n++] = all[i];
            }
            return Arrays.copyOf(all, n);
        }
    }
}
