package app.morphe.extension.shared.patches.storage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure Java dry-run quota and device-space planner for Storage Rescue v1. Zero Android dependencies.
 */
public final class StorageRescuePlanner {

    public static final double RATIO_JPEG = 0.42;
    public static final double RATIO_PNG = 0.35;
    public static final double RATIO_WEBP = 0.72;
    public static final double RATIO_VIDEO = 0.55;
    public static final double RATIO_HEIC = 0.70;
    public static final double RATIO_RAW = 0.25;

    public static final long MILLIS_PER_DAY = 86_400_000L;
    public static final long DEFAULT_MIN_SIZE_BYTES = 256L * 1024L;
    public static final int DEFAULT_KEEP_RECENT_DAYS = 30;
    public static final int KEEP_FOREVER = -1;
    public static final int MAX_LARGEST_CANDIDATES = 5;

    private static final Set<String> RAW_HEIC_MIMES = new HashSet<>(Arrays.asList(
            "image/heic", "image/heif", "image/heic-sequence", "image/heif-sequence",
            "image/x-adobe-dng", "image/dng", "image/x-dcraw",
            "image/x-canon-cr2", "image/x-nikon-nef", "image/x-sony-arw"));
    private static final String[] RAW_HEIC_EXTS = {
            ".dng", ".raw", ".arw", ".cr2", ".nef", ".heic", ".heif", ".mp.jpg", ".mp.jpeg"};
    private static final String[] VIDEO_EXTS = {".mp4", ".mov", ".mkv", ".webm", ".3gp"};

    private StorageRescuePlanner() {}

    public static final class MediaItem {
        public final String filename, mimeType, bucketName;
        public final long sizeBytes, captureTimeMs;
        public final boolean cloudVerified;

        public MediaItem(String filename, String mimeType, long sizeBytes,
                         long captureTimeMs, boolean cloudVerified, String bucketName) {
            this.filename = filename != null ? filename : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.captureTimeMs = captureTimeMs;
            this.cloudVerified = cloudVerified;
            this.bucketName = bucketName != null ? bucketName : "";
        }
    }

    public static final class Policy {
        public final int keepRecentDays;
        public final boolean skipRawHeicMotion;
        public final boolean skipVideos;
        public final long minSizeBytes;

        public Policy() { this(DEFAULT_KEEP_RECENT_DAYS, true, false, DEFAULT_MIN_SIZE_BYTES); }
        public Policy(int keepRecentDays, boolean skipRawHeicMotion, boolean skipVideos) {
            this(keepRecentDays, skipRawHeicMotion, skipVideos, DEFAULT_MIN_SIZE_BYTES);
        }
        public Policy(int keepRecentDays, boolean skipRawHeicMotion, boolean skipVideos, long minSizeBytes) {
            this.keepRecentDays = keepRecentDays;
            this.skipRawHeicMotion = skipRawHeicMotion;
            this.skipVideos = skipVideos;
            this.minSizeBytes = Math.max(0L, minSizeBytes);
        }
        public static Policy defaults() { return new Policy(); }
    }

    public static final class Plan {
        public final int totalScannedCount, reencodeCandidateCount, skippedRawHeicMotionCount;
        public final int skippedVideoCount, skippedSmallOrOtherCount, verifiedFreeableCount;
        public final int protectedRecentCount, unverifiedKeptLocalCount;
        public final long totalScannedBytes, reencodeSourceBytes, estimatedQuotaSavedBytes, verifiedFreeableBytes;
        public final List<MediaItem> largestCandidates;

        public Plan(int totalScannedCount, long totalScannedBytes, int reencodeCandidateCount,
                    long reencodeSourceBytes, long estimatedQuotaSavedBytes,
                    int skippedRawHeicMotionCount, int skippedVideoCount, int skippedSmallOrOtherCount,
                    int verifiedFreeableCount, long verifiedFreeableBytes,
                    int protectedRecentCount, int unverifiedKeptLocalCount, List<MediaItem> largestCandidates) {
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

    public static boolean isRawHeicOrMotion(String filename, String mimeType) {
        String mime = normalizeLower(mimeType);
        if (RAW_HEIC_MIMES.contains(mime) || mime.startsWith("image/x-raw")) return true;
        String base = extractBaseNameLower(filename);
        return base.startsWith("mvimg_") || endsWithAny(base, RAW_HEIC_EXTS);
    }

    public static boolean isVideo(String filename, String mimeType) {
        return normalizeLower(mimeType).startsWith("video/") || endsWithAny(extractBaseNameLower(filename), VIDEO_EXTS);
    }

    public static boolean isProtectedByRecentFloor(long captureTimeMs, long nowMs, int keepRecentDays) {
        if (keepRecentDays < 0) return true;
        if (keepRecentDays == 0) return false;
        return captureTimeMs <= 0L || captureTimeMs > (nowMs - (long) keepRecentDays * MILLIS_PER_DAY);
    }

    public static long estimateSavedBytes(String filename, String mimeType, long sizeBytes) {
        return estimateSavedBytes(filename, mimeType, sizeBytes, true);
    }

    public static long estimateSavedBytes(String filename, String mimeType, long sizeBytes, boolean skipRawHeicMotion) {
        if (sizeBytes <= 0L || (skipRawHeicMotion && isRawHeicOrMotion(filename, mimeType))) return 0L;
        double ratio = resolveEstimatedRatio(filename, mimeType, skipRawHeicMotion);
        return (ratio <= 0.0 || ratio >= 1.0) ? 0L : Math.max(0L, Math.round(sizeBytes * (1.0 - ratio)));
    }

    public static long estimateSavedBytes(MediaItem item, Policy policy) {
        Policy pol = policy != null ? policy : Policy.defaults();
        if (item == null || item.sizeBytes < pol.minSizeBytes || item.sizeBytes <= 0L) return 0L;
        if ((pol.skipRawHeicMotion && isRawHeicOrMotion(item.filename, item.mimeType))
                || (pol.skipVideos && isVideo(item.filename, item.mimeType))) return 0L;
        return estimateSavedBytes(item.filename, item.mimeType, item.sizeBytes, pol.skipRawHeicMotion);
    }

    public static Plan buildDryRunPlan(List<MediaItem> items, Policy policy, long nowMs) {
        Policy pol = policy != null ? policy : Policy.defaults();
        if (items == null || items.isEmpty()) {
            return new Plan(0, 0L, 0, 0L, 0L, 0, 0, 0, 0, 0L, 0, 0, Collections.<MediaItem>emptyList());
        }
        int total = 0, reenc = 0, skipRaw = 0, skipVid = 0, skipOther = 0, freeable = 0, prot = 0, unv = 0;
        long totalB = 0L, reencB = 0L, savedB = 0L, freeB = 0L;
        List<MediaItem> notable = new ArrayList<>();

        for (MediaItem item : items) {
            if (item == null) continue;
            total++;
            totalB += item.sizeBytes;
            boolean added = false;
            if (pol.skipRawHeicMotion && isRawHeicOrMotion(item.filename, item.mimeType)) {
                skipRaw++;
            } else if (pol.skipVideos && isVideo(item.filename, item.mimeType)) {
                skipVid++;
            } else if (item.sizeBytes < pol.minSizeBytes) {
                skipOther++;
            } else {
                long est = estimateSavedBytes(item, pol);
                if (est > 0L) {
                    reenc++;
                    reencB += item.sizeBytes;
                    savedB += est;
                    added = true;
                } else {
                    skipOther++;
                }
            }
            if (!item.cloudVerified) {
                unv++;
            } else if (isProtectedByRecentFloor(item.captureTimeMs, nowMs, pol.keepRecentDays)) {
                prot++;
            } else {
                freeable++;
                freeB += item.sizeBytes;
                added = true;
            }
            if (added) notable.add(item);
        }

        Collections.sort(notable, (a, b) -> {
            int c = Long.compare(b.sizeBytes, a.sizeBytes);
            if (c != 0) return c;
            c = a.filename.compareToIgnoreCase(b.filename);
            if (c != 0) return c;
            c = a.filename.compareTo(b.filename);
            return c != 0 ? c : Long.compare(b.captureTimeMs, a.captureTimeMs);
        });
        List<MediaItem> top = notable.size() > MAX_LARGEST_CANDIDATES
                ? new ArrayList<>(notable.subList(0, MAX_LARGEST_CANDIDATES)) : notable;
        return new Plan(total, totalB, reenc, reencB, savedB, skipRaw, skipVid, skipOther, freeable, freeB, prot, unv, top);
    }

    public static String formatPlanReport(Plan plan, Policy policy) {
        Policy pol = policy != null ? policy : Policy.defaults();
        Plan p = plan != null ? plan
                : new Plan(0, 0L, 0, 0L, 0L, 0, 0, 0, 0, 0L, 0, 0, Collections.<MediaItem>emptyList());
        StringBuilder sb = new StringBuilder();
        sb.append("Storage Rescue — Dry-Run Estimate (zero files modified)\nPolicy: Keep recent ")
                .append(formatKeepDays(pol.keepRecentDays))
                .append(" • Skip RAW/HEIC/Motion: ").append(pol.skipRawHeicMotion ? "ON" : "OFF")
                .append(" • Skip Videos: ").append(pol.skipVideos ? "ON" : "OFF")
                .append(" • Min size: ").append(formatBytes(pol.minSizeBytes))
                .append("\n\nScanned Media:\n  Total scanned: ").append(p.totalScannedCount)
                .append(" items (").append(formatBytes(p.totalScannedBytes))
                .append(")\n\nCloud Quota Ladder (estimated):\n  Re-encode candidates: ").append(p.reencodeCandidateCount)
                .append(" items (").append(formatBytes(p.reencodeSourceBytes))
                .append(" source)\n  Estimated quota savings: ~").append(formatBytes(p.estimatedQuotaSavedBytes))
                .append(" (estimated via Storage Saver ratios)\n  Skipped — RAW/HEIC/Motion: ").append(p.skippedRawHeicMotionCount)
                .append(" • Videos: ").append(p.skippedVideoCount)
                .append(" • Small/Other: ").append(p.skippedSmallOrOtherCount)
                .append("\n\nDevice Space Freeing (cloud-verified only):\n  Verified freeable: ").append(p.verifiedFreeableCount)
                .append(" items (").append(formatBytes(p.verifiedFreeableBytes))
                .append(")\n  Protected by recent floor: ").append(p.protectedRecentCount)
                .append(" items\n  Unverified (kept local): ").append(p.unverifiedKeptLocalCount)
                .append(" items\n\nTop Candidates:\n");
        if (p.largestCandidates.isEmpty()) {
            sb.append("  None matching current dry-run policy.");
        } else {
            for (int i = 0; i < p.largestCandidates.size(); i++) {
                MediaItem item = p.largestCandidates.get(i);
                if (i > 0) sb.append('\n');
                sb.append("  ").append(i + 1).append(". ")
                        .append(item.filename.isEmpty() ? "(unnamed)" : item.filename)
                        .append(" — ").append(formatBytes(item.sizeBytes));
                if (!item.bucketName.isEmpty()) sb.append(" [").append(item.bucketName).append(']');
                long est = estimateSavedBytes(item, pol);
                sb.append(" (").append(item.cloudVerified ? "cloud-verified" : "local-only");
                if (est > 0L) sb.append(", ~").append(formatBytes(est)).append(" estimated saved");
                sb.append(')');
            }
        }
        return sb.toString();
    }

    public static String formatKeepDays(int keepRecentDays) {
        if (keepRecentDays < 0) return "Forever";
        if (keepRecentDays == 0) return "0 days";
        return keepRecentDays + (keepRecentDays == 1 ? " day" : " days");
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0L) return "0 B";
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static double resolveEstimatedRatio(String filename, String mimeType, boolean skipRawHeicMotion) {
        if (isVideo(filename, mimeType)) return RATIO_VIDEO;
        String mime = normalizeLower(mimeType);
        String base = extractBaseNameLower(filename);
        if (mime.equals("image/jpeg") || mime.equals("image/jpg") || base.endsWith(".jpg") || base.endsWith(".jpeg")) return RATIO_JPEG;
        if (mime.equals("image/png") || base.endsWith(".png")) return RATIO_PNG;
        if (mime.equals("image/webp") || base.endsWith(".webp")) return RATIO_WEBP;
        if (!skipRawHeicMotion) {
            if (mime.equals("image/heic") || mime.equals("image/heif") || base.endsWith(".heic") || base.endsWith(".heif")) return RATIO_HEIC;
            if (isRawHeicOrMotion(filename, mimeType)) return RATIO_RAW;
        }
        return 0.0;
    }

    private static boolean endsWithAny(String value, String[] suffixes) {
        if (value.isEmpty()) return false;
        for (String s : suffixes) {
            if (value.endsWith(s)) return true;
        }
        return false;
    }

    private static String normalizeLower(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.US);
    }

    private static String extractBaseNameLower(String filename) {
        if (filename == null) return "";
        String t = filename.trim();
        if (t.isEmpty()) return "";
        int slash = Math.max(t.lastIndexOf('/'), t.lastIndexOf('\\'));
        return (slash >= 0 ? t.substring(slash + 1) : t).toLowerCase(Locale.US);
    }
}
