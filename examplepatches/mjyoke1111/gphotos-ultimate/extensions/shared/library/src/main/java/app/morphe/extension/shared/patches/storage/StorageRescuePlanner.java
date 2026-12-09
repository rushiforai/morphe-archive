package app.morphe.extension.shared.patches.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Pure Java dry-run quota and device-space planner for Storage Rescue v1.
 *
 * <p>Kept strictly free of Android framework dependencies so every format rule, compression
 * estimate, keep-recent-originals floor, cloud-verification gate, and report formatter can be
 * verified directly by offline {@code javac --release 17} unit tests.
 *
 * <p>Honesty contract: all Storage Saver quota figures are explicitly labelled {@code estimated}
 * and computed from documented per-format retention ratios. Zero files are modified or deleted.
 */
public final class StorageRescuePlanner {

    /** Estimated Storage Saver retained-size ratio for JPEG images (~58% estimated reduction). */
    public static final double RATIO_JPEG = 0.42;

    /** Estimated Storage Saver retained-size ratio for PNG images (~65% estimated reduction). */
    public static final double RATIO_PNG = 0.35;

    /** Estimated Storage Saver retained-size ratio for WebP images (~28% estimated reduction). */
    public static final double RATIO_WEBP = 0.72;

    /** Estimated Storage Saver retained-size ratio for video files (~45% estimated reduction). */
    public static final double RATIO_VIDEO = 0.55;

    /** Estimated Storage Saver retained-size ratio for HEIC/HEIF when user disables RAW/HEIC skip (~30% estimated reduction). */
    public static final double RATIO_HEIC = 0.70;

    /** Estimated Storage Saver retained-size ratio for RAW/DNG when user disables RAW/HEIC skip (~75% estimated reduction). */
    public static final double RATIO_RAW = 0.25;

    public static final long MILLIS_PER_DAY = 86_400_000L;
    public static final long DEFAULT_MIN_SIZE_BYTES = 256L * 1024L;
    public static final int DEFAULT_KEEP_RECENT_DAYS = 30;
    public static final int KEEP_FOREVER = -1;
    public static final int MAX_LARGEST_CANDIDATES = 5;

    private StorageRescuePlanner() {
    }

    /**
     * Snapshot of a single local media item considered by the dry-run planner.
     */
    public static final class MediaItem {
        public final String filename;
        public final String mimeType;
        public final long sizeBytes;
        public final long captureTimeMs;
        public final boolean cloudVerified;
        public final String bucketName;

        public MediaItem(
                String filename,
                String mimeType,
                long sizeBytes,
                long captureTimeMs,
                boolean cloudVerified,
                String bucketName
        ) {
            this.filename = filename != null ? filename : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = sizeBytes < 0L ? 0L : sizeBytes;
            this.captureTimeMs = captureTimeMs;
            this.cloudVerified = cloudVerified;
            this.bucketName = bucketName != null ? bucketName : "";
        }
    }

    /**
     * User-configured dry-run safety policy.
     */
    public static final class Policy {
        /** Days to keep recent originals local: {@code 0} = none, {@code 7/30/90}, {@code -1} = forever. */
        public final int keepRecentDays;
        public final boolean skipRawHeicMotion;
        public final boolean skipVideos;
        public final long minSizeBytes;

        public Policy() {
            this(DEFAULT_KEEP_RECENT_DAYS, true, false, DEFAULT_MIN_SIZE_BYTES);
        }

        public Policy(int keepRecentDays, boolean skipRawHeicMotion, boolean skipVideos) {
            this(keepRecentDays, skipRawHeicMotion, skipVideos, DEFAULT_MIN_SIZE_BYTES);
        }

        public Policy(int keepRecentDays, boolean skipRawHeicMotion, boolean skipVideos, long minSizeBytes) {
            this.keepRecentDays = keepRecentDays;
            this.skipRawHeicMotion = skipRawHeicMotion;
            this.skipVideos = skipVideos;
            this.minSizeBytes = minSizeBytes < 0L ? 0L : minSizeBytes;
        }

        public static Policy defaults() {
            return new Policy();
        }
    }

    /**
     * Deterministic, read-only dry-run plan output.
     */
    public static final class Plan {
        public final int totalScannedCount;
        public final long totalScannedBytes;
        public final int reencodeCandidateCount;
        public final long reencodeSourceBytes;
        public final long estimatedQuotaSavedBytes;
        public final int skippedRawHeicMotionCount;
        public final int skippedVideoCount;
        public final int skippedSmallOrOtherCount;
        public final int verifiedFreeableCount;
        public final long verifiedFreeableBytes;
        public final int protectedRecentCount;
        public final int unverifiedKeptLocalCount;
        public final List<MediaItem> largestCandidates;

        public Plan(
                int totalScannedCount,
                long totalScannedBytes,
                int reencodeCandidateCount,
                long reencodeSourceBytes,
                long estimatedQuotaSavedBytes,
                int skippedRawHeicMotionCount,
                int skippedVideoCount,
                int skippedSmallOrOtherCount,
                int verifiedFreeableCount,
                long verifiedFreeableBytes,
                int protectedRecentCount,
                int unverifiedKeptLocalCount,
                List<MediaItem> largestCandidates
        ) {
            this.totalScannedCount = totalScannedCount;
            this.totalScannedBytes = totalScannedBytes;
            this.reencodeCandidateCount = reencodeCandidateCount;
            this.reencodeSourceBytes = reencodeSourceBytes;
            this.estimatedQuotaSavedBytes = estimatedQuotaSavedBytes;
            this.skippedRawHeicMotionCount = skippedRawHeicMotionCount;
            this.skippedVideoCount = skippedVideoCount;
            this.skippedSmallOrOtherCount = skippedSmallOrOtherCount;
            this.verifiedFreeableCount = verifiedFreeableCount;
            this.verifiedFreeableBytes = verifiedFreeableBytes;
            this.protectedRecentCount = protectedRecentCount;
            this.unverifiedKeptLocalCount = unverifiedKeptLocalCount;
            this.largestCandidates = largestCandidates == null
                    ? Collections.<MediaItem>emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(largestCandidates));
        }
    }

    /**
     * Detects RAW camera files, HEIC/HEIF containers, and Motion Photos that should be protected
     * from silent transcoding by default.
     */
    public static boolean isRawHeicOrMotion(String filename, String mimeType) {
        String mime = normalizeLower(mimeType);
        if (mime.equals("image/heic")
                || mime.equals("image/heif")
                || mime.equals("image/heic-sequence")
                || mime.equals("image/heif-sequence")
                || mime.equals("image/x-adobe-dng")
                || mime.equals("image/dng")
                || mime.equals("image/x-dcraw")
                || mime.equals("image/x-canon-cr2")
                || mime.equals("image/x-nikon-nef")
                || mime.equals("image/x-sony-arw")
                || mime.startsWith("image/x-raw")) {
            return true;
        }

        String baseLower = extractBaseNameLower(filename);
        if (baseLower.isEmpty()) {
            return false;
        }
        return baseLower.endsWith(".dng")
                || baseLower.endsWith(".raw")
                || baseLower.endsWith(".arw")
                || baseLower.endsWith(".cr2")
                || baseLower.endsWith(".nef")
                || baseLower.endsWith(".heic")
                || baseLower.endsWith(".heif")
                || baseLower.endsWith(".mp.jpg")
                || baseLower.endsWith(".mp.jpeg")
                || baseLower.startsWith("mvimg_");
    }

    /**
     * Detects video media items by MIME prefix or standard video container extensions.
     */
    public static boolean isVideo(String filename, String mimeType) {
        String mime = normalizeLower(mimeType);
        if (mime.startsWith("video/")) {
            return true;
        }
        String baseLower = extractBaseNameLower(filename);
        if (baseLower.isEmpty()) {
            return false;
        }
        return baseLower.endsWith(".mp4")
                || baseLower.endsWith(".mov")
                || baseLower.endsWith(".mkv")
                || baseLower.endsWith(".webm")
                || baseLower.endsWith(".3gp");
    }

    /**
     * Evaluates the keep-recent-originals hard floor using capture time (UTC epoch milliseconds).
     *
     * <ul>
     *   <li>{@code keepRecentDays < 0}: always protected ({@code true}) — keep forever.</li>
     *   <li>{@code keepRecentDays == 0}: never protected ({@code false}) — all eligible.</li>
     *   <li>{@code keepRecentDays > 0}: protected when {@code captureTimeMs > nowMs - keepRecentDays * 86_400_000L}.</li>
     * </ul>
     */
    public static boolean isProtectedByRecentFloor(long captureTimeMs, long nowMs, int keepRecentDays) {
        if (keepRecentDays < 0) {
            return true;
        }
        if (keepRecentDays == 0) {
            return false;
        }
        if (captureTimeMs <= 0L) {
            return true;
        }
        long floorMs = nowMs - (long) keepRecentDays * MILLIS_PER_DAY;
        return captureTimeMs > floorMs;
    }

    /**
     * Computes estimated Storage Saver quota savings for a single item using the documented
     * per-format compression ratios (with default RAW/HEIC/Motion skip enabled).
     */
    public static long estimateSavedBytes(String filename, String mimeType, long sizeBytes) {
        return estimateSavedBytes(filename, mimeType, sizeBytes, true);
    }

    /**
     * Computes estimated Storage Saver quota savings for a single item honoring {@code skipRawHeicMotion}.
     */
    public static long estimateSavedBytes(String filename, String mimeType, long sizeBytes, boolean skipRawHeicMotion) {
        if (sizeBytes <= 0L) {
            return 0L;
        }
        if (skipRawHeicMotion && isRawHeicOrMotion(filename, mimeType)) {
            return 0L;
        }
        double ratio = resolveEstimatedRatio(filename, mimeType, skipRawHeicMotion);
        if (ratio <= 0.0 || ratio >= 1.0) {
            return 0L;
        }
        return Math.max(0L, Math.round(sizeBytes * (1.0 - ratio)));
    }

    /**
     * Policy-aware estimated quota savings for an item (respects skip lists and {@code minSizeBytes}).
     */
    public static long estimateSavedBytes(MediaItem item, Policy policy) {
        if (item == null || item.sizeBytes <= 0L) {
            return 0L;
        }
        Policy effectivePolicy = policy != null ? policy : Policy.defaults();
        if (effectivePolicy.skipRawHeicMotion && isRawHeicOrMotion(item.filename, item.mimeType)) {
            return 0L;
        }
        if (effectivePolicy.skipVideos && isVideo(item.filename, item.mimeType)) {
            return 0L;
        }
        if (item.sizeBytes < effectivePolicy.minSizeBytes) {
            return 0L;
        }
        return estimateSavedBytes(item.filename, item.mimeType, item.sizeBytes, effectivePolicy.skipRawHeicMotion);
    }

    /**
     * Builds a deterministic dry-run Storage Rescue plan from scanned media items.
     */
    public static Plan buildDryRunPlan(List<MediaItem> items, Policy policy, long nowMs) {
        Policy effectivePolicy = policy != null ? policy : Policy.defaults();
        if (items == null || items.isEmpty()) {
            return new Plan(0, 0L, 0, 0L, 0L, 0, 0, 0, 0, 0L, 0, 0, Collections.<MediaItem>emptyList());
        }

        int totalScannedCount = 0;
        long totalScannedBytes = 0L;
        int reencodeCandidateCount = 0;
        long reencodeSourceBytes = 0L;
        long estimatedQuotaSavedBytes = 0L;
        int skippedRawHeicMotionCount = 0;
        int skippedVideoCount = 0;
        int skippedSmallOrOtherCount = 0;
        int verifiedFreeableCount = 0;
        long verifiedFreeableBytes = 0L;
        int protectedRecentCount = 0;
        int unverifiedKeptLocalCount = 0;

        List<MediaItem> notableCandidates = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            MediaItem item = items.get(i);
            if (item == null) {
                continue;
            }
            totalScannedCount++;
            totalScannedBytes += item.sizeBytes;

            boolean isReencodeCandidate = false;
            boolean rawHeicMotion = isRawHeicOrMotion(item.filename, item.mimeType);
            boolean video = isVideo(item.filename, item.mimeType);

            if (effectivePolicy.skipRawHeicMotion && rawHeicMotion) {
                skippedRawHeicMotionCount++;
            } else if (effectivePolicy.skipVideos && video) {
                skippedVideoCount++;
            } else if (item.sizeBytes < effectivePolicy.minSizeBytes) {
                skippedSmallOrOtherCount++;
            } else {
                long estimatedSaved = estimateSavedBytes(item, effectivePolicy);
                if (estimatedSaved > 0L) {
                    reencodeCandidateCount++;
                    reencodeSourceBytes += item.sizeBytes;
                    estimatedQuotaSavedBytes += estimatedSaved;
                    isReencodeCandidate = true;
                } else {
                    skippedSmallOrOtherCount++;
                }
            }

            boolean isVerifiedFreeable = false;
            if (!item.cloudVerified) {
                unverifiedKeptLocalCount++;
            } else if (isProtectedByRecentFloor(item.captureTimeMs, nowMs, effectivePolicy.keepRecentDays)) {
                protectedRecentCount++;
            } else {
                verifiedFreeableCount++;
                verifiedFreeableBytes += item.sizeBytes;
                isVerifiedFreeable = true;
            }

            if (isReencodeCandidate || isVerifiedFreeable) {
                notableCandidates.add(item);
            }
        }

        Collections.sort(notableCandidates, new Comparator<MediaItem>() {
            @Override
            public int compare(MediaItem a, MediaItem b) {
                int bySize = Long.compare(b.sizeBytes, a.sizeBytes);
                if (bySize != 0) {
                    return bySize;
                }
                int byNameIgnoreCase = a.filename.compareToIgnoreCase(b.filename);
                if (byNameIgnoreCase != 0) {
                    return byNameIgnoreCase;
                }
                int byName = a.filename.compareTo(b.filename);
                if (byName != 0) {
                    return byName;
                }
                return Long.compare(b.captureTimeMs, a.captureTimeMs);
            }
        });

        List<MediaItem> topCandidates = notableCandidates.size() > MAX_LARGEST_CANDIDATES
                ? new ArrayList<>(notableCandidates.subList(0, MAX_LARGEST_CANDIDATES))
                : notableCandidates;

        return new Plan(
                totalScannedCount,
                totalScannedBytes,
                reencodeCandidateCount,
                reencodeSourceBytes,
                estimatedQuotaSavedBytes,
                skippedRawHeicMotionCount,
                skippedVideoCount,
                skippedSmallOrOtherCount,
                verifiedFreeableCount,
                verifiedFreeableBytes,
                protectedRecentCount,
                unverifiedKeptLocalCount,
                topCandidates
        );
    }

    /**
     * Renders a crisp human-readable dry-run report. Always labels quota figures as
     * {@code estimated} and states that zero files were modified.
     */
    public static String formatPlanReport(Plan plan, Policy policy) {
        Policy effectivePolicy = policy != null ? policy : Policy.defaults();
        Plan effectivePlan = plan != null
                ? plan
                : new Plan(0, 0L, 0, 0L, 0L, 0, 0, 0, 0, 0L, 0, 0, Collections.<MediaItem>emptyList());

        StringBuilder sb = new StringBuilder();
        sb.append("Storage Rescue — Dry-Run Estimate (zero files modified)\n");
        sb.append("Policy: Keep recent ")
                .append(formatKeepDays(effectivePolicy.keepRecentDays))
                .append(" • Skip RAW/HEIC/Motion: ")
                .append(effectivePolicy.skipRawHeicMotion ? "ON" : "OFF")
                .append(" • Skip Videos: ")
                .append(effectivePolicy.skipVideos ? "ON" : "OFF")
                .append(" • Min size: ")
                .append(formatBytes(effectivePolicy.minSizeBytes))
                .append("\n\n");

        sb.append("Scanned Media:\n");
        sb.append("  Total scanned: ")
                .append(effectivePlan.totalScannedCount)
                .append(" items (")
                .append(formatBytes(effectivePlan.totalScannedBytes))
                .append(")\n\n");

        sb.append("Cloud Quota Ladder (estimated):\n");
        sb.append("  Re-encode candidates: ")
                .append(effectivePlan.reencodeCandidateCount)
                .append(" items (")
                .append(formatBytes(effectivePlan.reencodeSourceBytes))
                .append(" source)\n");
        sb.append("  Estimated quota savings: ~")
                .append(formatBytes(effectivePlan.estimatedQuotaSavedBytes))
                .append(" (estimated via Storage Saver ratios)\n");
        sb.append("  Skipped — RAW/HEIC/Motion: ")
                .append(effectivePlan.skippedRawHeicMotionCount)
                .append(" • Videos: ")
                .append(effectivePlan.skippedVideoCount)
                .append(" • Small/Other: ")
                .append(effectivePlan.skippedSmallOrOtherCount)
                .append("\n\n");

        sb.append("Device Space Freeing (cloud-verified only):\n");
        sb.append("  Verified freeable: ")
                .append(effectivePlan.verifiedFreeableCount)
                .append(" items (")
                .append(formatBytes(effectivePlan.verifiedFreeableBytes))
                .append(")\n");
        sb.append("  Protected by recent floor: ")
                .append(effectivePlan.protectedRecentCount)
                .append(" items\n");
        sb.append("  Unverified (kept local): ")
                .append(effectivePlan.unverifiedKeptLocalCount)
                .append(" items\n\n");

        sb.append("Top Candidates:\n");
        if (effectivePlan.largestCandidates.isEmpty()) {
            sb.append("  None matching current dry-run policy.");
        } else {
            for (int i = 0; i < effectivePlan.largestCandidates.size(); i++) {
                MediaItem item = effectivePlan.largestCandidates.get(i);
                if (i > 0) {
                    sb.append('\n');
                }
                String displayName = item.filename.isEmpty() ? "(unnamed)" : item.filename;
                sb.append("  ").append(i + 1).append(". ")
                        .append(displayName)
                        .append(" — ")
                        .append(formatBytes(item.sizeBytes));
                if (!item.bucketName.isEmpty()) {
                    sb.append(" [").append(item.bucketName).append(']');
                }
                long estSaved = estimateSavedBytes(item, effectivePolicy);
                sb.append(" (").append(item.cloudVerified ? "cloud-verified" : "local-only");
                if (estSaved > 0L) {
                    sb.append(", ~").append(formatBytes(estSaved)).append(" estimated saved");
                }
                sb.append(')');
            }
        }
        return sb.toString();
    }

    /**
     * Human-readable label for the keep-recent-originals policy floor.
     */
    public static String formatKeepDays(int keepRecentDays) {
        if (keepRecentDays < 0) {
            return "Forever";
        }
        if (keepRecentDays == 0) {
            return "0 days";
        }
        return keepRecentDays + (keepRecentDays == 1 ? " day" : " days");
    }

    /**
     * Formats byte counts into compact human-readable units.
     */
    public static String formatBytes(long bytes) {
        if (bytes <= 0L) {
            return "0 B";
        }
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static double resolveEstimatedRatio(String filename, String mimeType, boolean skipRawHeicMotion) {
        if (isVideo(filename, mimeType)) {
            return RATIO_VIDEO;
        }
        String mime = normalizeLower(mimeType);
        String baseLower = extractBaseNameLower(filename);

        if (mime.equals("image/jpeg")
                || mime.equals("image/jpg")
                || baseLower.endsWith(".jpg")
                || baseLower.endsWith(".jpeg")) {
            return RATIO_JPEG;
        }
        if (mime.equals("image/png") || baseLower.endsWith(".png")) {
            return RATIO_PNG;
        }
        if (mime.equals("image/webp") || baseLower.endsWith(".webp")) {
            return RATIO_WEBP;
        }
        if (!skipRawHeicMotion) {
            if (mime.equals("image/heic")
                    || mime.equals("image/heif")
                    || baseLower.endsWith(".heic")
                    || baseLower.endsWith(".heif")) {
                return RATIO_HEIC;
            }
            if (isRawHeicOrMotion(filename, mimeType)) {
                return RATIO_RAW;
            }
        }
        return 0.0;
    }

    private static String normalizeLower(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.US);
    }

    private static String extractBaseNameLower(String filename) {
        if (filename == null) {
            return "";
        }
        String trimmed = filename.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        int slash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        String base = slash >= 0 ? trimmed.substring(slash + 1) : trimmed;
        return base.toLowerCase(Locale.US);
    }
}
