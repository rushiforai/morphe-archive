package app.morphe.extension.shared.patches.library;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java date parser, smart library filter classifier, drift detector, and
 * versioned v1 migration manifest exporter for Library Power.
 *
 * <p>Zero {@code android.*} dependencies so every filename heuristic, Takeout
 * sidecar parser, drift check, filter rule, summary aggregation, and RFC 8259
 * JSON manifest output can be verified directly with offline {@code javac} unit tests.
 */
public final class LibraryDateParser {

    public static final String SOURCE_FILENAME = "Filename";
    public static final String SOURCE_TAKEOUT_SIDECAR = "Takeout Sidecar";

    public static final long DEFAULT_LARGE_VIDEO_BYTES = 50L * 1024L * 1024L;
    public static final long DRIFT_THRESHOLD_MS = 86_400_000L;
    public static final int MAX_DRIFTED_SAMPLES = 10;

    public static final int MANIFEST_VERSION = 1;
    public static final String MANIFEST_GENERATOR = "GPhotos Ultimate";

    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2035;
    private static final long MAX_TAKEOUT_EPOCH_SEC = 4_102_444_800L; // 2100-01-01T00:00:00Z
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    // PXL_YYYYMMDD_HHMMSS... / IMG_YYYYMMDD_HHMMSS... / VID_YYYYMMDD_HHMMSS... / MVIMG_YYYYMMDD_HHMMSS...
    private static final Pattern PATTERN_CAMERA_PREFIX = Pattern.compile(
            "(?:^|[^A-Za-z0-9])(?:PXL|IMG|VID|MVIMG)_(\\d{4})(\\d{2})(\\d{2})_(\\d{2})(\\d{2})(\\d{2})(?:\\d{1,6})?(?=$|[^0-9])",
            Pattern.CASE_INSENSITIVE);

    // Screenshot_YYYYMMDD-HHMMSS... or Screenshot_YYYYMMDD_HHMMSS...
    private static final Pattern PATTERN_SCREENSHOT_COMPACT = Pattern.compile(
            "(?:^|[^A-Za-z0-9])Screenshot[_-](\\d{4})(\\d{2})(\\d{2})[_-](\\d{2})(\\d{2})(\\d{2})(?:\\d{1,6})?(?=$|[^0-9])",
            Pattern.CASE_INSENSITIVE);

    // Screenshot_YYYY-MM-DD-HH-MM-SS... or Screenshot_YYYY-MM-DD_HH-MM-SS...
    private static final Pattern PATTERN_SCREENSHOT_HYPHENATED = Pattern.compile(
            "(?:^|[^A-Za-z0-9])Screenshot[_-](\\d{4})-(\\d{2})-(\\d{2})[-_](\\d{2})-(\\d{2})-(\\d{2})(?=$|[^0-9])",
            Pattern.CASE_INSENSITIVE);

    // IMG-YYYYMMDD-WAxxxx / VID-YYYYMMDD-WAxxxx (WhatsApp date-only -> noon UTC 12:00:00)
    private static final Pattern PATTERN_WHATSAPP_DATE = Pattern.compile(
            "(?:^|[^A-Za-z0-9])(?:IMG|VID)-(\\d{4})(\\d{2})(\\d{2})-WA\\d+",
            Pattern.CASE_INSENSITIVE);

    // Messaging filename token check for WhatsApp media (IMG/VID/PTT/STK-YYYYMMDD-WAxxxx)
    private static final Pattern PATTERN_WHATSAPP_MEDIA = Pattern.compile(
            "(?:^|[^A-Za-z0-9])(?:IMG|VID|PTT|AUD|STK)-\\d{8}-WA\\d+",
            Pattern.CASE_INSENSITIVE);

    // YYYY-MM-DD HH.MM.SS / YYYY-MM-DD HH:MM:SS / YYYY-MM-DD_HH-MM-SS / YYYY-MM-DD-HH-MM-SS
    private static final Pattern PATTERN_ISO_SEPARATED = Pattern.compile(
            "(?:^|[^0-9])(\\d{4})-(\\d{2})-(\\d{2})[ _T-](\\d{2})[.:-](\\d{2})[.:-](\\d{2})(?=$|[^0-9])");

    // Generic YYYYMMDD_HHMMSS or YYYYMMDD-HHMMSS
    private static final Pattern PATTERN_COMPACT_GENERIC = Pattern.compile(
            "(?:^|[^0-9])(\\d{4})(\\d{2})(\\d{2})[_-](\\d{2})(\\d{2})(\\d{2})(?:\\d{1,3})?(?=$|[^0-9])");

    private LibraryDateParser() {
    }

    public static final class ParsedDate {
        public final long epochMs;
        public final String source;
        public final String formattedUtc;

        public ParsedDate(long epochMs, String source) {
            this(epochMs, source, formatUtc(epochMs));
        }

        public ParsedDate(long epochMs, String source, String formattedUtc) {
            this.epochMs = epochMs;
            this.source = source != null ? source : SOURCE_FILENAME;
            this.formattedUtc = (formattedUtc != null && !formattedUtc.isEmpty())
                    ? formattedUtc
                    : formatUtc(epochMs);
        }
    }

    public static final class MediaRecord {
        public final String filename;
        public final String bucketName;
        public final String mimeType;
        public final long sizeBytes;
        public final long dateTakenMs;
        public final boolean cloudBackedUp;
        public final ParsedDate parsedDate;
        public final boolean hasDateDrift;

        public MediaRecord(String filename, String bucketName, String mimeType,
                           long sizeBytes, long dateTakenMs, boolean cloudBackedUp,
                           ParsedDate parsedDate, boolean hasDateDrift) {
            this.filename = filename != null ? filename : "";
            this.bucketName = bucketName != null ? bucketName : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = dateTakenMs;
            this.cloudBackedUp = cloudBackedUp;
            this.parsedDate = parsedDate;
            this.hasDateDrift = hasDateDrift;
        }

        public MediaRecord(String filename, String bucketName, String mimeType,
                           long sizeBytes, long dateTakenMs, boolean cloudBackedUp,
                           ParsedDate parsedDate) {
            this(filename, bucketName, mimeType, sizeBytes, dateTakenMs, cloudBackedUp,
                    parsedDate, parsedDate != null && LibraryDateParser.hasDateDrift(dateTakenMs, parsedDate.epochMs));
        }
    }

    public static final class LibrarySummary {
        public final int totalItems;
        public final long totalBytes;
        public final int screenshotCount;
        public final long screenshotBytes;
        public final int messagingCount;
        public final long messagingBytes;
        public final int largeVideoCount;
        public final long largeVideoBytes;
        public final int localOnlyCount;
        public final long localOnlyBytes;
        public final int driftedDateCount;
        public final List<MediaRecord> driftedSamples;

        public LibrarySummary(int totalItems, long totalBytes,
                              int screenshotCount, long screenshotBytes,
                              int messagingCount, long messagingBytes,
                              int largeVideoCount, long largeVideoBytes,
                              int localOnlyCount, long localOnlyBytes,
                              int driftedDateCount, List<MediaRecord> driftedSamples) {
            this.totalItems = totalItems;
            this.totalBytes = totalBytes;
            this.screenshotCount = screenshotCount;
            this.screenshotBytes = screenshotBytes;
            this.messagingCount = messagingCount;
            this.messagingBytes = messagingBytes;
            this.largeVideoCount = largeVideoCount;
            this.largeVideoBytes = largeVideoBytes;
            this.localOnlyCount = localOnlyCount;
            this.localOnlyBytes = localOnlyBytes;
            this.driftedDateCount = driftedDateCount;
            this.driftedSamples = driftedSamples != null
                    ? Collections.unmodifiableList(new ArrayList<>(driftedSamples))
                    : Collections.emptyList();
        }
    }

    /**
     * Parses a capture timestamp from common Android camera, screenshot, and messaging
     * filenames using strict UTC calendar bounds (2000–2035).
     */
    public static ParsedDate parseFromFilename(String filename) {
        String base = baseName(filename);
        if (base.isEmpty()) {
            return null;
        }

        ParsedDate parsed = matchDateTimePattern(PATTERN_CAMERA_PREFIX, base);
        if (parsed != null) return parsed;

        parsed = matchDateTimePattern(PATTERN_SCREENSHOT_COMPACT, base);
        if (parsed != null) return parsed;

        parsed = matchDateTimePattern(PATTERN_SCREENSHOT_HYPHENATED, base);
        if (parsed != null) return parsed;

        Matcher wa = PATTERN_WHATSAPP_DATE.matcher(base);
        if (wa.find()) {
            ParsedDate waDate = buildStrictUtcDate(
                    parseIntSafe(wa.group(1)),
                    parseIntSafe(wa.group(2)),
                    parseIntSafe(wa.group(3)),
                    12, 0, 0,
                    SOURCE_FILENAME);
            if (waDate != null) {
                return waDate;
            }
        }

        parsed = matchDateTimePattern(PATTERN_ISO_SEPARATED, base);
        if (parsed != null) return parsed;

        return matchDateTimePattern(PATTERN_COMPACT_GENERIC, base);
    }

    /**
     * Extracts {@code "photoTakenTime" -> "timestamp"} (Unix epoch seconds as JSON string or number)
     * from a Google Takeout JSON sidecar without external JSON dependencies.
     */
    public static ParsedDate parseFromTakeoutSidecarJson(String sidecarJson) {
        if (sidecarJson == null || sidecarJson.isEmpty()) {
            return null;
        }
        int valStart = findObjectFieldValueStart(sidecarJson, "photoTakenTime", 0, sidecarJson.length());
        if (valStart < 0) {
            return null;
        }
        int braceStart = skipWhitespace(sidecarJson, valStart, sidecarJson.length());
        if (braceStart >= sidecarJson.length() || sidecarJson.charAt(braceStart) != '{') {
            return null;
        }
        int braceEnd = findMatchingBrace(sidecarJson, braceStart);
        if (braceEnd < 0) {
            return null;
        }

        int tsStart = findObjectFieldValueStart(sidecarJson, "timestamp", braceStart + 1, braceEnd);
        if (tsStart < 0) {
            return null;
        }
        int pos = skipWhitespace(sidecarJson, tsStart, braceEnd);
        if (pos >= braceEnd) {
            return null;
        }

        String rawNumber;
        if (sidecarJson.charAt(pos) == '"') {
            int closeQuote = findStringEnd(sidecarJson, pos, braceEnd);
            if (closeQuote < 0) {
                return null;
            }
            rawNumber = sidecarJson.substring(pos + 1, closeQuote).trim();
        } else {
            int end = pos;
            while (end < braceEnd) {
                char c = sidecarJson.charAt(end);
                if ((c >= '0' && c <= '9') || (end == pos && c == '-')) {
                    end++;
                } else {
                    break;
                }
            }
            rawNumber = sidecarJson.substring(pos, end).trim();
        }

        if (rawNumber.isEmpty()) {
            return null;
        }
        try {
            long epochSec = Long.parseLong(rawNumber);
            if (epochSec <= 0L || epochSec > MAX_TAKEOUT_EPOCH_SEC) {
                return null;
            }
            return new ParsedDate(epochSec * 1000L, SOURCE_TAKEOUT_SIDECAR);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Returns {@code true} when {@code parsedEpochMs} is valid and {@code mediaDateTakenMs} is
     * missing or differs by strictly more than 24 hours ({@value #DRIFT_THRESHOLD_MS} ms).
     */
    public static boolean hasDateDrift(long mediaDateTakenMs, long parsedEpochMs) {
        if (parsedEpochMs <= 0L) {
            return false;
        }
        if (mediaDateTakenMs <= 0L) {
            return true;
        }
        long diff = mediaDateTakenMs >= parsedEpochMs
                ? (mediaDateTakenMs - parsedEpochMs)
                : (parsedEpochMs - mediaDateTakenMs);
        return diff > DRIFT_THRESHOLD_MS;
    }

    public static boolean isScreenshot(String filename, String bucketName) {
        String base = baseName(filename).toLowerCase(Locale.US);
        String bucket = bucketName != null ? bucketName.trim().toLowerCase(Locale.US) : "";
        return base.contains("screenshot")
                || base.startsWith("screen_shot")
                || base.startsWith("screen shot")
                || base.startsWith("screencap")
                || bucket.contains("screenshot")
                || bucket.contains("screen_shot")
                || bucket.contains("screen shot")
                || bucket.contains("screencap");
    }

    public static boolean isMessagingMedia(String filename, String bucketName) {
        String base = baseName(filename);
        String baseLower = base.toLowerCase(Locale.US);
        String bucket = bucketName != null ? bucketName.trim().toLowerCase(Locale.US) : "";

        if (bucket.contains("whatsapp")
                || bucket.contains("telegram")
                || bucket.contains("messenger")
                || isSignalBucket(bucket)) {
            return true;
        }

        if (baseLower.startsWith("whatsapp")
                || baseLower.startsWith("telegram")
                || baseLower.startsWith("messenger")
                || baseLower.startsWith("signal-")
                || baseLower.startsWith("signal_")) {
            return true;
        }

        return PATTERN_WHATSAPP_MEDIA.matcher(base).find();
    }

    public static boolean isLargeVideo(String mimeType, long sizeBytes) {
        return isLargeVideo(mimeType, sizeBytes, DEFAULT_LARGE_VIDEO_BYTES);
    }

    public static boolean isLargeVideo(String mimeType, long sizeBytes, long thresholdBytes) {
        if (mimeType == null) {
            return false;
        }
        String normalizedMime = mimeType.trim().toLowerCase(Locale.US);
        if (!normalizedMime.startsWith("video/")) {
            return false;
        }
        long effectiveThreshold = thresholdBytes > 0L ? thresholdBytes : DEFAULT_LARGE_VIDEO_BYTES;
        return sizeBytes >= effectiveThreshold;
    }

    public static LibrarySummary summarize(List<MediaRecord> records) {
        int totalItems = 0;
        long totalBytes = 0L;
        int screenshotCount = 0;
        long screenshotBytes = 0L;
        int messagingCount = 0;
        long messagingBytes = 0L;
        int largeVideoCount = 0;
        long largeVideoBytes = 0L;
        int localOnlyCount = 0;
        long localOnlyBytes = 0L;
        int driftedDateCount = 0;
        List<MediaRecord> driftedSamples = new ArrayList<>();

        if (records != null) {
            for (MediaRecord record : records) {
                if (record == null) {
                    continue;
                }
                totalItems++;
                totalBytes += record.sizeBytes;

                if (isScreenshot(record.filename, record.bucketName)) {
                    screenshotCount++;
                    screenshotBytes += record.sizeBytes;
                }
                if (isMessagingMedia(record.filename, record.bucketName)) {
                    messagingCount++;
                    messagingBytes += record.sizeBytes;
                }
                if (isLargeVideo(record.mimeType, record.sizeBytes, DEFAULT_LARGE_VIDEO_BYTES)) {
                    largeVideoCount++;
                    largeVideoBytes += record.sizeBytes;
                }
                if (!record.cloudBackedUp) {
                    localOnlyCount++;
                    localOnlyBytes += record.sizeBytes;
                }
                if (record.hasDateDrift) {
                    driftedDateCount++;
                    if (driftedSamples.size() < MAX_DRIFTED_SAMPLES) {
                        driftedSamples.add(record);
                    }
                }
            }
        }

        return new LibrarySummary(
                totalItems, totalBytes,
                screenshotCount, screenshotBytes,
                messagingCount, messagingBytes,
                largeVideoCount, largeVideoBytes,
                localOnlyCount, localOnlyBytes,
                driftedDateCount, driftedSamples);
    }

    /**
     * Generates a valid RFC 8259 versioned JSON manifest ready for Immich / PhotoPrism migration.
     */
    public static String exportManifestJson(List<MediaRecord> records, long exportedAtMs) {
        List<MediaRecord> safeRecords = new ArrayList<>();
        if (records != null) {
            for (MediaRecord r : records) {
                if (r != null) {
                    safeRecords.add(r);
                }
            }
        }

        StringBuilder sb = new StringBuilder(256 + safeRecords.size() * 220);
        sb.append("{\n");
        sb.append("  \"manifest_version\": ").append(MANIFEST_VERSION).append(",\n");
        sb.append("  \"generator\": \"").append(escapeJson(MANIFEST_GENERATOR)).append("\",\n");
        sb.append("  \"exported_at_ms\": ").append(exportedAtMs).append(",\n");
        sb.append("  \"item_count\": ").append(safeRecords.size()).append(",\n");
        if (safeRecords.isEmpty()) {
            sb.append("  \"items\": []\n");
        } else {
            sb.append("  \"items\": [\n");
            for (int i = 0; i < safeRecords.size(); i++) {
                MediaRecord r = safeRecords.get(i);
                sb.append("    {\n");
                sb.append("      \"filename\": \"").append(escapeJson(r.filename)).append("\",\n");
                sb.append("      \"bucket\": \"").append(escapeJson(r.bucketName)).append("\",\n");
                sb.append("      \"mime\": \"").append(escapeJson(r.mimeType)).append("\",\n");
                sb.append("      \"sizeBytes\": ").append(r.sizeBytes).append(",\n");
                sb.append("      \"dateTakenMs\": ").append(r.dateTakenMs).append(",\n");
                sb.append("      \"parsedCaptureMs\": ");
                if (r.parsedDate != null) {
                    sb.append(r.parsedDate.epochMs);
                } else {
                    sb.append("null");
                }
                sb.append(",\n");
                sb.append("      \"hasDateDrift\": ").append(r.hasDateDrift).append(",\n");
                sb.append("      \"cloudBackedUp\": ").append(r.cloudBackedUp).append('\n');
                sb.append("    }");
                if (i + 1 < safeRecords.size()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  ]\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    public static String formatUtc(long epochMs) {
        Calendar cal = Calendar.getInstance(UTC, Locale.US);
        cal.setTimeInMillis(epochMs);
        return String.format(Locale.US, "%04d-%02d-%02d %02d:%02d:%02d UTC",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND));
    }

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

    private static ParsedDate matchDateTimePattern(Pattern pattern, String input) {
        Matcher m = pattern.matcher(input);
        while (m.find()) {
            ParsedDate parsed = buildStrictUtcDate(
                    parseIntSafe(m.group(1)),
                    parseIntSafe(m.group(2)),
                    parseIntSafe(m.group(3)),
                    parseIntSafe(m.group(4)),
                    parseIntSafe(m.group(5)),
                    parseIntSafe(m.group(6)),
                    SOURCE_FILENAME);
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private static ParsedDate buildStrictUtcDate(int year, int month, int day,
                                                 int hour, int minute, int second,
                                                 String source) {
        if (year < MIN_YEAR || year > MAX_YEAR) return null;
        if (month < 1 || month > 12) return null;
        if (day < 1 || day > 31) return null;
        if (hour < 0 || hour > 23) return null;
        if (minute < 0 || minute > 59) return null;
        if (second < 0 || second > 59) return null;

        try {
            Calendar cal = Calendar.getInstance(UTC, Locale.US);
            cal.clear();
            cal.setLenient(false);
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month - 1);
            cal.set(Calendar.DAY_OF_MONTH, day);
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, second);
            cal.set(Calendar.MILLISECOND, 0);
            long epochMs = cal.getTimeInMillis();
            return new ParsedDate(epochMs, source);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean isSignalBucket(String bucketLower) {
        return bucketLower.equals("signal")
                || bucketLower.startsWith("signal ")
                || bucketLower.startsWith("signal_")
                || bucketLower.startsWith("signal/")
                || bucketLower.endsWith("/signal");
    }

    private static String baseName(String filename) {
        if (filename == null) {
            return "";
        }
        String trimmed = filename.trim();
        int slash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        return slash >= 0 ? trimmed.substring(slash + 1) : trimmed;
    }

    private static int parseIntSafe(String s) {
        if (s == null || s.isEmpty()) return -1;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String escapeJson(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': out.append("\\\\"); break;
                case '"': out.append("\\\""); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        out.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                    break;
            }
        }
        return out.toString();
    }

    /**
     * Scans a JSON slice for an object property key {@code "keyName":} outside string literals,
     * returning the index immediately after {@code ':'} or {@code -1} if not found.
     */
    private static int findObjectFieldValueStart(String json, String keyName, int start, int end) {
        int i = start;
        while (i < end) {
            char c = json.charAt(i);
            if (c == '"') {
                int strEnd = findStringEnd(json, i, end);
                if (strEnd < 0) return -1;
                String candidate = json.substring(i + 1, strEnd);
                int after = skipWhitespace(json, strEnd + 1, end);
                if (after < end && json.charAt(after) == ':') {
                    if (keyName.equals(candidate)) {
                        return after + 1;
                    }
                    i = after + 1;
                } else {
                    i = strEnd + 1;
                }
            } else {
                i++;
            }
        }
        return -1;
    }

    private static int findStringEnd(String json, int openQuote, int end) {
        boolean escaped = false;
        for (int i = openQuote + 1; i < end; i++) {
            char c = json.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private static int findMatchingBrace(String json, int openPos) {
        boolean inString = false;
        boolean escaped = false;
        int depth = 0;
        for (int i = openPos; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
            } else {
                if (c == '"') {
                    inString = true;
                } else if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    private static int skipWhitespace(String s, int pos, int end) {
        int i = pos;
        while (i < end && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        return i;
    }
}
