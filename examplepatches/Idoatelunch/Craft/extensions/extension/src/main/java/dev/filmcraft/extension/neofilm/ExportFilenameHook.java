package dev.filmcraft.extension.neofilm;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Formats custom MediaStore filenames, gallery albums, and JPEG compression quality
 * for NeoFilm camera, RAW DNG, Darkroom, Studio, and Collage exports.
 * Reads live user settings from {@link NeoFilmPrefs} (falling back to patch-time
 * defaults in {@link FilmCraftConfig}).
 *
 * Supported placeholders:
 *   {date}   -> yyyyMMdd (e.g. 20261126)
 *   {time}   -> HHmmss   (e.g. 184209)
 *   {yyyy}   -> 4-digit year
 *   {MM}     -> 2-digit month
 *   {dd}     -> 2-digit day
 *   {HH}     -> 2-digit hour (24h)
 *   {mm}     -> 2-digit minute
 *   {ss}     -> 2-digit second
 *   {preset} -> Active film preset name/id (sanitized, fallback "Original")
 *   {seq}    -> Zero-padded 4-digit persistent export counter (0001..9999+)
 *   {source} -> CAM, RAW, DARKROOM, EXPORT, or COLLAGE
 *   {ts}     -> Unix timestamp in milliseconds
 */
@SuppressWarnings("unused")
public final class ExportFilenameHook {
    private ExportFilenameHook() {
    }

    public static String getFilenamePattern() {
        return NeoFilmPrefs.getExportTemplate();
    }

    public static String getExportAlbum() {
        return NeoFilmPrefs.getExportAlbum();
    }

    public static int getJpegQuality() {
        return NeoFilmPrefs.getJpegQuality();
    }

    /**
     * Generates a realistic live example filename preview for FilmCraft Settings
     * without incrementing the persistent export sequence counter.
     */
    public static String previewFilename(Context context, String candidateTemplate) {
        try {
            String tpl = candidateTemplate != null ? candidateTemplate.trim() : "";
            if (tpl.isEmpty()) {
                return "(empty — NeoFilm default will be used)";
            }
            if (tpl.contains("/") || tpl.contains("\\")) {
                return "(invalid — remove / or \\ characters)";
            }
            long ts = System.currentTimeMillis();
            int nextSeq = NeoFilmPrefs.peekNextExportSequence(context);
            String rendered = renderTemplate(context, tpl, "CAM", ts, nextSeq);
            if (rendered.isEmpty()) {
                return "(invalid template)";
            }
            if (rendered.length() > 96) {
                rendered = rendered.substring(0, 96);
            }
            return rendered + ".jpg";
        } catch (Exception ignored) {
            return "NeoFilm_preview.jpg";
        }
    }

    public static void recordPreset(String presetName, String presetId) {
        if (presetName != null && !presetName.trim().isEmpty() && !"NONE".equalsIgnoreCase(presetName.trim())) {
            NeoFilmPrefs.recordActivePreset(presetName);
        } else if (presetId != null && !presetId.trim().isEmpty() && !"NONE".equalsIgnoreCase(presetId.trim())) {
            NeoFilmPrefs.recordActivePreset(formatPresetId(presetId));
        }
    }

    public static void recordPresetId(String presetId) {
        if (presetId != null && !presetId.trim().isEmpty() && !"NONE".equalsIgnoreCase(presetId.trim())) {
            NeoFilmPrefs.recordActivePreset(formatPresetId(presetId));
        }
    }

    /**
     * Formats displayNamePrefix entering pa.a.u (Camera film, Pro capture, Darkroom, Studio Export)
     * or the modular 1.6.6 exporters (pa.a.E, pa.a.k, pa.a.l).
     * Returns a stem without extension (exporters append ".jpg" / ".dng" cleanly).
     */
    public static String galleryStem(String prefix, long timestamp) {
        return formatGalleryName(null, prefix, timestamp);
    }

    public static String rawStem(String prefix, long timestamp) {
        return fileStem(prefix, timestamp, "RAW");
    }

    public static String studioStem(String prefix, long timestamp) {
        return fileStem(prefix, timestamp, "EXPORT");
    }

    private static String fileStem(String prefix, long timestamp, String source) {
        try {
            return buildFilename(
                NeoFilmPrefs.getAppContext(),
                prefix,
                source,
                timestamp > 0L ? timestamp : System.currentTimeMillis(),
                false,
                ""
            );
        } catch (RuntimeException unavailable) {
            return prefix;
        }
    }

    public static String formatGalleryName(Context context, String originalPrefix, long timestampMs) {
        try {
            if (context != null) {
                NeoFilmPrefs.init(context);
            }
            String source = inferSource(originalPrefix);
            long ts = timestampMs > 0L ? timestampMs : System.currentTimeMillis();
            return buildFilename(context, originalPrefix, source, ts, false, "");
        } catch (Exception ignored) {
            return originalPrefix;
        }
    }

    /**
     * Formats direct MediaStore _display_name values (RAW DNG, unfiltered JPEG, Collage).
     */
    public static String formatDirectName(String originalName, String source, String extension) {
        try {
            long ts = System.currentTimeMillis();
            boolean appendExt = extension != null && !extension.isEmpty();
            return buildFilename(NeoFilmPrefs.getAppContext(), originalName, source, ts, appendExt, extension);
        } catch (Exception ignored) {
            return originalName;
        }
    }

    public static String formatDirectRawName(String originalName) {
        return formatDirectName(originalName, "RAW", ".dng");
    }

    public static String formatDirectCameraName(String originalName) {
        return formatDirectName(originalName, "CAM", ".jpg");
    }

    public static String formatDirectCollageName(String originalName) {
        return formatDirectName(originalName, "COLLAGE", ".jpg");
    }

    private static String inferSource(String originalPrefix) {
        if (originalPrefix == null) {
            return "CAM";
        }
        String lower = originalPrefix.toLowerCase(Locale.ROOT);
        if (lower.contains("darkroom")) {
            return "DARKROOM";
        }
        if (lower.contains("export")) {
            return "EXPORT";
        }
        if (lower.contains("collage")) {
            return "COLLAGE";
        }
        return "CAM";
    }

    private static String buildFilename(
        Context context,
        String fallback,
        String source,
        long timestampMs,
        boolean appendExt,
        String extension
    ) {
        String pattern = getFilenamePattern();
        if (pattern == null || pattern.trim().isEmpty()) {
            return fallback;
        }

        int seqNum = NeoFilmPrefs.nextExportSequence(context);
        String result = renderTemplate(context, pattern, source, timestampMs, seqNum);
        if (result.isEmpty()) {
            return fallback;
        }
        if (result.length() > 96) {
            result = result.substring(0, 96);
        }
        if (appendExt && extension != null && !extension.isEmpty()) {
            if (!result.toLowerCase(Locale.ROOT).endsWith(extension.toLowerCase(Locale.ROOT))) {
                result = result + extension;
            }
        } else {
            String lower = result.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".jpeg")) {
                result = result.substring(0, result.length() - 5);
            } else if (lower.endsWith(".jpg") || lower.endsWith(".dng")) {
                result = result.substring(0, result.length() - 4);
            }
            if (result.isEmpty()) {
                return fallback;
            }
        }
        return result;
    }

    private static String renderTemplate(
        Context context,
        String pattern,
        String source,
        long timestampMs,
        int seqNum
    ) {
        Date date = new Date(timestampMs);
        String yyyy = new SimpleDateFormat("yyyy", Locale.US).format(date);
        String mm = new SimpleDateFormat("MM", Locale.US).format(date);
        String dd = new SimpleDateFormat("dd", Locale.US).format(date);
        String hh = new SimpleDateFormat("HH", Locale.US).format(date);
        String min = new SimpleDateFormat("mm", Locale.US).format(date);
        String ss = new SimpleDateFormat("ss", Locale.US).format(date);

        String preset = sanitizeToken(NeoFilmPrefs.getActivePreset(context));
        if (preset.isEmpty()) {
            preset = "N_Classic";
        }

        String seq = String.format(Locale.US, "%04d", seqNum);

        String result = pattern
            .replace("{date}", yyyy + mm + dd)
            .replace("{time}", hh + min + ss)
            .replace("{yyyy}", yyyy)
            .replace("{MM}", mm)
            .replace("{dd}", dd)
            .replace("{HH}", hh)
            .replace("{mm}", min)
            .replace("{ss}", ss)
            .replace("{preset}", preset)
            .replace("{seq}", seq)
            .replace("{source}", source != null ? source : "CAM")
            .replace("{ts}", String.valueOf(timestampMs));

        return sanitizeFilename(result);
    }

    private static String formatPresetId(String rawId) {
        String cleaned = rawId.trim().replace('-', '_');
        if (cleaned.startsWith("user_")) {
            return "Custom";
        }
        StringBuilder sb = new StringBuilder(cleaned.length());
        boolean upperNext = true;
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (c == '_' || c == ' ') {
                sb.append('_');
                upperNext = true;
            } else if (Character.isLetterOrDigit(c)) {
                sb.append(upperNext ? Character.toUpperCase(c) : c);
                upperNext = false;
            }
        }
        return sb.toString();
    }

    private static String sanitizeToken(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        boolean lastWasSep = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '-') {
                sb.append(c);
                lastWasSep = false;
            } else if (c == ' ' || c == '_' || c == '.') {
                if (!lastWasSep && sb.length() > 0) {
                    sb.append('_');
                    lastWasSep = true;
                }
            }
        }
        int len = sb.length();
        while (len > 0 && (sb.charAt(len - 1) == '_' || sb.charAt(len - 1) == '-')) {
            sb.setLength(--len);
        }
        return sb.toString();
    }

    private static String sanitizeFilename(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '/' || c == '\\' || c == ':' || c == '*' || c == '?' ||
                c == '"' || c == '<' || c == '>' || c == '|' || c < 32) {
                sb.append('_');
            } else {
                sb.append(c);
            }
        }
        String out = sb.toString().trim();
        while (out.startsWith(".")) {
            out = out.substring(1).trim();
        }
        return out;
    }
}
