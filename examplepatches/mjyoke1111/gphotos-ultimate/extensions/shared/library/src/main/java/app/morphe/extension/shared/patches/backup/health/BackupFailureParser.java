package app.morphe.extension.shared.patches.backup.health;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Parses MORPHE_BACKUP diagnostic lines into classified backup failures.
 *
 * <p>Source of truth is the existing {@code LogBufferManager} ring buffer, which is fed by
 * {@code PhotosBackupHelper.logBackupError(...)} under the {@code MORPHE_BACKUP} tag. No new
 * logging path is introduced, so this view is honest: it shows exactly what the backup
 * pipeline already reported, nothing invented.
 */
public final class BackupFailureParser {

    public static final String CATEGORY_IDENTITY = "Identity";
    public static final String CATEGORY_ACCOUNT = "Account";
    public static final String CATEGORY_QUOTA = "Quota";
    public static final String CATEGORY_NETWORK = "Network";
    public static final String CATEGORY_PERMISSION = "Permission";
    public static final String CATEGORY_SERVER = "Server";
    public static final String CATEGORY_OTHER = "Other";

    private BackupFailureParser() {
    }

    public static final class Failure {
        public final String raw;
        public final String category;
        public final String detail;

        Failure(String raw, String category, String detail) {
            this.raw = raw;
            this.category = category;
            this.detail = detail;
        }
    }

    /**
     * @param lines raw log lines (already snapshotted from the buffer)
     * @return classified failures, newest last, capped by caller
     */
    public static List<Failure> parse(List<String> lines) {
        List<Failure> out = new ArrayList<>();
        if (lines == null) {
            return out;
        }
        for (String line : lines) {
            if (line == null || !line.contains("MORPHE_BACKUP")) {
                continue;
            }
            // Only error-level entries represent failures.
            String lower = line.toLowerCase(Locale.US);
            boolean isError = lower.contains(" e/") || lower.contains("error")
                    || lower.contains("exception") || lower.contains("failed")
                    || lower.contains("cannot");
            if (!isError) {
                continue;
            }
            out.add(new Failure(line, classify(lower), extractDetail(line)));
        }
        return out;
    }

    /**
     * Groups parsed failures into a deterministic category → count map.
     */
    public static Map<String, Integer> summarizeByCategory(List<Failure> failures) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (failures == null) {
            return counts;
        }
        for (Failure f : failures) {
            if (f == null || f.category == null) continue;
            Integer cur = counts.get(f.category);
            counts.put(f.category, cur == null ? 1 : cur + 1);
        }
        return counts;
    }

    static String classify(String lowerLine) {
        if (containsAny(lowerLine, "spoof", "profile", "build.model", "build.device",
                "identity", "pixel", "entitlement")) {
            return CATEGORY_IDENTITY;
        }
        if (containsAny(lowerLine, "account", "gmscore", "microg", "sign-in", "signin",
                "login", "auth", "resolvebackupaccount")) {
            return CATEGORY_ACCOUNT;
        }
        if (containsAny(lowerLine, "quota", "storage full", "no space", "exceeded",
                "metered", "storagepolicy")) {
            return CATEGORY_QUOTA;
        }
        if (containsAny(lowerLine, "permission", "denied", "all files", "manage_external",
                "securityexception")) {
            return CATEGORY_PERMISSION;
        }
        if (containsAny(lowerLine, "timeout", "timed out", "network", "connect", "socket",
                "ssl", "unreachable", "offline")) {
            return CATEGORY_NETWORK;
        }
        if (containsAny(lowerLine, "server", "http 5", "status 5", "rejected", "unavailable")) {
            return CATEGORY_SERVER;
        }
        return CATEGORY_OTHER;
    }

    private static String extractDetail(String line) {
        int idx = line.indexOf("MORPHE_BACKUP");
        String detail = idx >= 0 ? line.substring(idx + "MORPHE_BACKUP".length()) : line;
        detail = detail.replaceFirst("^[:\\s/]+", "").trim();
        if (detail.length() > 180) {
            detail = detail.substring(0, 177) + "...";
        }
        return detail.isEmpty() ? line.trim() : detail;
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String n : needles) {
            if (haystack.contains(n)) {
                return true;
            }
        }
        return false;
    }
}
