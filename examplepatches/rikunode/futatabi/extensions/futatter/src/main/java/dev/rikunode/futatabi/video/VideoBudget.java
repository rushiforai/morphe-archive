package dev.rikunode.futatabi.video;

/** Size budgeting independent of Android and the upload transport. */
public final class VideoBudget {
    public static final long STOCK_LIMIT = 3_000_000L;
    public static final long IMG_LIMIT = 3_072_000L;
    public static final long MAY_LIMIT = 8_192_000L;
    private static final int[] SHORT_EDGES = {720, 480, 360};
    private VideoBudget() {}

    public static long hardLimit(long verifiedBoardLimit) {
        return verifiedBoardLimit > 0 ? Math.min(STOCK_LIMIT, verifiedBoardLimit) : STOCK_LIMIT;
    }

    public static long target(long verifiedBoardLimit) {
        return hardLimit(verifiedBoardLimit) * 95 / 100;
    }

    public static boolean needsCompression(long size, long boardLimit) {
        if (size < 0) throw new IllegalArgumentException("Unknown input size");
        return size > hardLimit(boardLimit);
    }

    public static boolean accepts(long size, long boardLimit) {
        return size > 0 && size <= hardLimit(boardLimit);
    }

    public static final class Plan {
        public final int width, height, bitrate;
        Plan(int width, int height, int bitrate) {
            this.width = width; this.height = height; this.bitrate = bitrate;
        }
    }

    /** Audio bytes are measured from the source samples, not inferred from silence. */
    public static Plan plan(int width, int height, long durationUs, long audioBytes,
                            long boardLimit, int attempt) {
        if (width < 2 || height < 2 || durationUs <= 0 || audioBytes < 0
                || attempt < 0 || attempt >= SHORT_EDGES.length)
            throw new IllegalArgumentException("Invalid video metadata");
        long target = target(boardLimit);
        // Reserve mux overhead and progressively reduce rate on a bounded retry.
        long videoBytes = target - Math.max(64_000L, target / 25) - audioBytes;
        if (videoBytes <= 0) throw new IllegalArgumentException("Audio exceeds budget");
        double rate = videoBytes * 8_000_000.0 / durationUs * Math.pow(0.75, attempt);
        if (rate < 96_000) throw new IllegalArgumentException("Video too long for budget");
        double scale = Math.min(1.0, Math.min((double) SHORT_EDGES[attempt] / Math.min(width, height),
                SHORT_EDGES[attempt] * 16.0 / 9 / Math.max(width, height)));
        // Most encoders require at least even dimensions; 16-pixel alignment
        // is intentionally left to the platform codec's capabilities.
        int w = Math.max(2, ((int) (width * scale)) & ~1);
        int h = Math.max(2, ((int) (height * scale)) & ~1);
        return new Plan(w, h, (int) Math.min(8_000_000, rate));
    }
}
