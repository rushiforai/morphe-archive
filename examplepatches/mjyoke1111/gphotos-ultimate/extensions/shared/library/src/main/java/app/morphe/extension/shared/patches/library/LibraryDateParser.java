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
 * versioned v1 migration manifest exporter for Library Power. Zero {@code android.*} dependencies.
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
    private static final long MAX_TAKEOUT_EPOCH_SEC = 4_102_444_800L;
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private static final Pattern[] FILENAME_DT_PATTERNS = {
            Pattern.compile("(?:^|[^A-Za-z0-9])(?:PXL|IMG|VID|MVIMG)_(\\d{4})(\\d{2})(\\d{2})_(\\d{2})(\\d{2})(\\d{2})(?:\\d{1,6})?(?=$|[^0-9])", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:^|[^A-Za-z0-9])Screenshot[_-](\\d{4})(\\d{2})(\\d{2})[_-](\\d{2})(\\d{2})(\\d{2})(?:\\d{1,6})?(?=$|[^0-9])", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:^|[^A-Za-z0-9])Screenshot[_-](\\d{4})-(\\d{2})-(\\d{2})[-_](\\d{2})-(\\d{2})-(\\d{2})(?=$|[^0-9])", Pattern.CASE_INSENSITIVE),
    };
    private static final Pattern PATTERN_WHATSAPP_DATE = Pattern.compile(
            "(?:^|[^A-Za-z0-9])(?:IMG|VID)-(\\d{4})(\\d{2})(\\d{2})-WA\\d+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_WHATSAPP_MEDIA = Pattern.compile(
            "(?:^|[^A-Za-z0-9])(?:IMG|VID|PTT|AUD|STK)-\\d{8}-WA\\d+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_ISO_SEPARATED = Pattern.compile(
            "(?:^|[^0-9])(\\d{4})-(\\d{2})-(\\d{2})[ _T-](\\d{2})[.:-](\\d{2})[.:-](\\d{2})(?=$|[^0-9])");
    private static final Pattern PATTERN_COMPACT_GENERIC = Pattern.compile(
            "(?:^|[^0-9])(\\d{4})(\\d{2})(\\d{2})[_-](\\d{2})(\\d{2})(\\d{2})(?:\\d{1,3})?(?=$|[^0-9])");
    private static final String[] SCREENSHOT_TOKENS = {"screenshot", "screen_shot", "screen shot", "screencap"};
    private static final String[] MSG_BUCKET_TOKENS = {"whatsapp", "telegram", "messenger"};
    private static final String[] MSG_FILE_PREFIXES = {"whatsapp", "telegram", "messenger", "signal-", "signal_"};

    private LibraryDateParser() {}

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
            this.formattedUtc = (formattedUtc != null && !formattedUtc.isEmpty()) ? formattedUtc : formatUtc(epochMs);
        }
    }

    public static final class MediaRecord {
        public final String filename, bucketName, mimeType;
        public final long sizeBytes, dateTakenMs;
        public final boolean cloudBackedUp, hasDateDrift;
        public final ParsedDate parsedDate;

        public MediaRecord(String filename, String bucketName, String mimeType, long sizeBytes,
                           long dateTakenMs, boolean cloudBackedUp, ParsedDate parsedDate, boolean hasDateDrift) {
            this.filename = filename != null ? filename : "";
            this.bucketName = bucketName != null ? bucketName : "";
            this.mimeType = mimeType != null ? mimeType : "";
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.dateTakenMs = dateTakenMs;
            this.cloudBackedUp = cloudBackedUp;
            this.parsedDate = parsedDate;
            this.hasDateDrift = hasDateDrift;
        }

        public MediaRecord(String filename, String bucketName, String mimeType, long sizeBytes,
                           long dateTakenMs, boolean cloudBackedUp, ParsedDate parsedDate) {
            this(filename, bucketName, mimeType, sizeBytes, dateTakenMs, cloudBackedUp,
                    parsedDate, parsedDate != null && hasDateDrift(dateTakenMs, parsedDate.epochMs));
        }
    }

    public static final class LibrarySummary {
        public final int totalItems, screenshotCount, messagingCount, largeVideoCount, localOnlyCount, driftedDateCount;
        public final long totalBytes, screenshotBytes, messagingBytes, largeVideoBytes, localOnlyBytes;
        public final List<MediaRecord> driftedSamples;

        public LibrarySummary(int totalItems, long totalBytes, int screenshotCount, long screenshotBytes,
                              int messagingCount, long messagingBytes, int largeVideoCount, long largeVideoBytes,
                              int localOnlyCount, long localOnlyBytes, int driftedDateCount, List<MediaRecord> driftedSamples) {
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
                    ? Collections.unmodifiableList(new ArrayList<>(driftedSamples)) : Collections.emptyList();
        }
    }

    public static ParsedDate parseFromFilename(String filename) {
        String base = baseName(filename);
        if (base.isEmpty()) return null;
        for (Pattern p : FILENAME_DT_PATTERNS) {
            ParsedDate hit = matchDateTimePattern(p, base);
            if (hit != null) return hit;
        }
        Matcher wa = PATTERN_WHATSAPP_DATE.matcher(base);
        if (wa.find()) {
            ParsedDate waDate = buildStrictUtcDate(parseIntSafe(wa.group(1)), parseIntSafe(wa.group(2)),
                    parseIntSafe(wa.group(3)), 12, 0, 0, SOURCE_FILENAME);
            if (waDate != null) return waDate;
        }
        ParsedDate iso = matchDateTimePattern(PATTERN_ISO_SEPARATED, base);
        return iso != null ? iso : matchDateTimePattern(PATTERN_COMPACT_GENERIC, base);
    }

    public static ParsedDate parseFromTakeoutSidecarJson(String sidecarJson) {
        if (sidecarJson == null || sidecarJson.isEmpty()) return null;
        int valStart = findObjectFieldValueStart(sidecarJson, "photoTakenTime", 0, sidecarJson.length());
        if (valStart < 0) return null;
        int braceStart = skipWhitespace(sidecarJson, valStart, sidecarJson.length());
        if (braceStart >= sidecarJson.length() || sidecarJson.charAt(braceStart) != '{') return null;
        int braceEnd = findMatchingBrace(sidecarJson, braceStart);
        if (braceEnd < 0) return null;

        int tsStart = findObjectFieldValueStart(sidecarJson, "timestamp", braceStart + 1, braceEnd);
        if (tsStart < 0) return null;
        int pos = skipWhitespace(sidecarJson, tsStart, braceEnd);
        if (pos >= braceEnd) return null;

        String rawNumber;
        if (sidecarJson.charAt(pos) == '"') {
            int closeQuote = findStringEnd(sidecarJson, pos, braceEnd);
            if (closeQuote < 0) return null;
            rawNumber = sidecarJson.substring(pos + 1, closeQuote).trim();
        } else {
            int end = pos;
            while (end < braceEnd) {
                char c = sidecarJson.charAt(end);
                if ((c >= '0' && c <= '9') || (end == pos && c == '-')) end++;
                else break;
            }
            rawNumber = sidecarJson.substring(pos, end).trim();
        }
        if (rawNumber.isEmpty()) return null;
        try {
            long sec = Long.parseLong(rawNumber);
            return (sec > 0L && sec <= MAX_TAKEOUT_EPOCH_SEC) ? new ParsedDate(sec * 1000L, SOURCE_TAKEOUT_SIDECAR) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean hasDateDrift(long mediaDateTakenMs, long parsedEpochMs) {
        if (parsedEpochMs <= 0L) return false;
        if (mediaDateTakenMs <= 0L) return true;
        return Math.abs(mediaDateTakenMs - parsedEpochMs) > DRIFT_THRESHOLD_MS;
    }

    public static boolean isScreenshot(String filename, String bucketName) {
        String base = baseName(filename).toLowerCase(Locale.US);
        String bucket = bucketName != null ? bucketName.trim().toLowerCase(Locale.US) : "";
        for (int i = 0; i < SCREENSHOT_TOKENS.length; i++) {
            String tok = SCREENSHOT_TOKENS[i];
            if ((i == 0 ? base.contains(tok) : base.startsWith(tok)) || bucket.contains(tok)) return true;
        }
        return false;
    }

    public static boolean isMessagingMedia(String filename, String bucketName) {
        String base = baseName(filename);
        String baseLower = base.toLowerCase(Locale.US);
        String bucket = bucketName != null ? bucketName.trim().toLowerCase(Locale.US) : "";
        for (String tok : MSG_BUCKET_TOKENS) {
            if (bucket.contains(tok)) return true;
        }
        if (bucket.equals("signal") || bucket.startsWith("signal ") || bucket.startsWith("signal_")
                || bucket.startsWith("signal/") || bucket.endsWith("/signal")) return true;
        for (String p : MSG_FILE_PREFIXES) {
            if (baseLower.startsWith(p)) return true;
        }
        return PATTERN_WHATSAPP_MEDIA.matcher(base).find();
    }

    public static boolean isLargeVideo(String mimeType, long sizeBytes) {
        return isLargeVideo(mimeType, sizeBytes, DEFAULT_LARGE_VIDEO_BYTES);
    }

    public static boolean isLargeVideo(String mimeType, long sizeBytes, long thresholdBytes) {
        if (mimeType == null || !mimeType.trim().toLowerCase(Locale.US).startsWith("video/")) return false;
        return sizeBytes >= (thresholdBytes > 0L ? thresholdBytes : DEFAULT_LARGE_VIDEO_BYTES);
    }

    public static LibrarySummary summarize(List<MediaRecord> records) {
        int total = 0, ss = 0, msg = 0, lv = 0, local = 0, drift = 0;
        long totalB = 0L, ssB = 0L, msgB = 0L, lvB = 0L, localB = 0L;
        List<MediaRecord> samples = new ArrayList<>();
        if (records != null) {
            for (MediaRecord r : records) {
                if (r == null) continue;
                total++;
                totalB += r.sizeBytes;
                if (isScreenshot(r.filename, r.bucketName)) { ss++; ssB += r.sizeBytes; }
                if (isMessagingMedia(r.filename, r.bucketName)) { msg++; msgB += r.sizeBytes; }
                if (isLargeVideo(r.mimeType, r.sizeBytes, DEFAULT_LARGE_VIDEO_BYTES)) { lv++; lvB += r.sizeBytes; }
                if (!r.cloudBackedUp) { local++; localB += r.sizeBytes; }
                if (r.hasDateDrift) {
                    drift++;
                    if (samples.size() < MAX_DRIFTED_SAMPLES) samples.add(r);
                }
            }
        }
        return new LibrarySummary(total, totalB, ss, ssB, msg, msgB, lv, lvB, local, localB, drift, samples);
    }

    public static String exportManifestJson(List<MediaRecord> records, long exportedAtMs) {
        List<MediaRecord> safe = new ArrayList<>();
        if (records != null) {
            for (MediaRecord r : records) if (r != null) safe.add(r);
        }
        StringBuilder sb = new StringBuilder(256 + safe.size() * 200);
        sb.append("{\n  \"manifest_version\": ").append(MANIFEST_VERSION)
                .append(",\n  \"generator\": \"").append(escapeJson(MANIFEST_GENERATOR))
                .append("\",\n  \"exported_at_ms\": ").append(exportedAtMs)
                .append(",\n  \"item_count\": ").append(safe.size()).append(",\n");
        if (safe.isEmpty()) {
            return sb.append("  \"items\": []\n}\n").toString();
        }
        sb.append("  \"items\": [\n");
        for (int i = 0; i < safe.size(); i++) {
            MediaRecord r = safe.get(i);
            sb.append("    {\n      \"filename\": \"").append(escapeJson(r.filename))
                    .append("\",\n      \"bucket\": \"").append(escapeJson(r.bucketName))
                    .append("\",\n      \"mime\": \"").append(escapeJson(r.mimeType))
                    .append("\",\n      \"sizeBytes\": ").append(r.sizeBytes)
                    .append(",\n      \"dateTakenMs\": ").append(r.dateTakenMs)
                    .append(",\n      \"parsedCaptureMs\": ").append(r.parsedDate != null ? r.parsedDate.epochMs : "null")
                    .append(",\n      \"hasDateDrift\": ").append(r.hasDateDrift)
                    .append(",\n      \"cloudBackedUp\": ").append(r.cloudBackedUp)
                    .append("\n    }").append(i + 1 < safe.size() ? ",\n" : "\n");
        }
        return sb.append("  ]\n}\n").toString();
    }

    public static String formatUtc(long epochMs) {
        Calendar cal = Calendar.getInstance(UTC, Locale.US);
        cal.setTimeInMillis(epochMs);
        return String.format(Locale.US, "%04d-%02d-%02d %02d:%02d:%02d UTC",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0L) return "0 B";
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static ParsedDate matchDateTimePattern(Pattern pattern, String input) {
        Matcher m = pattern.matcher(input);
        while (m.find()) {
            ParsedDate parsed = buildStrictUtcDate(parseIntSafe(m.group(1)), parseIntSafe(m.group(2)),
                    parseIntSafe(m.group(3)), parseIntSafe(m.group(4)), parseIntSafe(m.group(5)),
                    parseIntSafe(m.group(6)), SOURCE_FILENAME);
            if (parsed != null) return parsed;
        }
        return null;
    }

    private static ParsedDate buildStrictUtcDate(int year, int month, int day, int hour, int min, int sec, String src) {
        if (year < MIN_YEAR || year > MAX_YEAR || month < 1 || month > 12 || day < 1 || day > 31
                || hour < 0 || hour > 23 || min < 0 || min > 59 || sec < 0 || sec > 59) return null;
        try {
            Calendar cal = Calendar.getInstance(UTC, Locale.US);
            cal.clear();
            cal.setLenient(false);
            cal.set(year, month - 1, day, hour, min, sec);
            return new ParsedDate(cal.getTimeInMillis(), src);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String baseName(String filename) {
        if (filename == null) return "";
        String t = filename.trim();
        int slash = Math.max(t.lastIndexOf('/'), t.lastIndexOf('\\'));
        return slash >= 0 ? t.substring(slash + 1) : t;
    }

    private static int parseIntSafe(String s) {
        if (s == null || s.isEmpty()) return -1;
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private static String escapeJson(String s) {
        if (s == null || s.isEmpty()) return "";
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
                    if (c < 0x20) out.append(String.format(Locale.US, "\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        return out.toString();
    }

    private static int findObjectFieldValueStart(String json, String keyName, int start, int end) {
        int i = start;
        while (i < end) {
            if (json.charAt(i) == '"') {
                int strEnd = findStringEnd(json, i, end);
                if (strEnd < 0) return -1;
                int after = skipWhitespace(json, strEnd + 1, end);
                if (after < end && json.charAt(after) == ':') {
                    if (keyName.equals(json.substring(i + 1, strEnd))) return after + 1;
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
        boolean esc = false;
        for (int i = openQuote + 1; i < end; i++) {
            char c = json.charAt(i);
            if (esc) esc = false;
            else if (c == '\\') esc = true;
            else if (c == '"') return i;
        }
        return -1;
    }

    private static int findMatchingBrace(String json, int openPos) {
        boolean inStr = false, esc = false;
        int depth = 0;
        for (int i = openPos; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inStr) {
                if (esc) esc = false;
                else if (c == '\\') esc = true;
                else if (c == '"') inStr = false;
            } else if (c == '"') inStr = true;
            else if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return i;
        }
        return -1;
    }

    private static int skipWhitespace(String s, int pos, int end) {
        while (pos < end && Character.isWhitespace(s.charAt(pos))) pos++;
        return pos;
    }
}
