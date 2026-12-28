package app.tubestream.extension.stremio;

import java.util.List;
import java.util.Locale;

/** The Instant Play filters, shared by the automatic pick and the player's source fallback. */
final class InstantPlayRules {
    private final List<String> qualities;
    private final double maxSizeGb;
    private final List<String> languages;
    private final boolean requireLanguage;
    private int wrongQuality;
    private int tooLarge;
    private int unknownSize;
    private int wrongLanguage;

    InstantPlayRules(LibraryStore store) {
        qualities = store.getInstantPlayQualities();
        maxSizeGb = store.getInstantPlayMaxSizeGbDouble();
        languages = store.getInstantPlayLanguages();
        requireLanguage = store.getInstantPlayRequireLang();
    }

    static String qualityKey(String q) {
        if (q == null) return "auto";
        String lower = q.trim().toLowerCase(Locale.US);
        if (lower.contains("4k") || lower.contains("2160") || lower.contains("uhd")) return "4k";
        if (lower.contains("1080") || lower.contains("fhd")) return "1080p";
        if (lower.contains("720")) return "720p";
        if (lower.contains("480") || lower.contains("576") || lower.contains("360")) return "480p";
        return "auto";
    }

    /** Position of the quality in the user's list. A source that names none counts as Auto or Unknown. */
    static int qualityPriority(String quality, List<String> allowed) {
        if (allowed == null || allowed.isEmpty()) return 0;
        String key = qualityKey(quality);
        int at = allowed.indexOf(key);
        if (at < 0 && "auto".equals(key)) at = allowed.indexOf("unknown");
        return at >= 0 ? at : Integer.MAX_VALUE;
    }

    static int languagePriority(String streamLanguages, List<String> preferred) {
        if (preferred == null || preferred.isEmpty()) return 0;
        if (streamLanguages == null || streamLanguages.isEmpty()) return Integer.MAX_VALUE;
        int best = Integer.MAX_VALUE;
        for (String part : streamLanguages.split(",")) {
            int at = preferred.indexOf(part.trim().toLowerCase(Locale.US));
            if (at >= 0 && at < best) best = at;
        }
        return best;
    }

    /** True if the source passes every filter. Rejections are counted for {@link #rejections()}. */
    boolean accepts(StremioClient.StreamCandidate sc) {
        if (sc == null || sc.url == null || sc.url.trim().isEmpty()) return false;
        if (qualityPriority(sc.quality, qualities) == Integer.MAX_VALUE) {
            wrongQuality++;
            return false;
        }
        if (maxSizeGb > 0.0) {
            if (sc.sizeBytes <= 0) {
                unknownSize++;
                return false;
            }
            if (sc.sizeBytes > Math.round(maxSizeGb * 1024.0 * 1024.0 * 1024.0)) {
                tooLarge++;
                return false;
            }
        }
        if (requireLanguage && languagePriority(sc.languages, languages) == Integer.MAX_VALUE) {
            wrongLanguage++;
            return false;
        }
        return true;
    }

    /** For example "3 wrong quality, 2 too large". */
    String rejections() {
        StringBuilder out = new StringBuilder();
        add(out, wrongQuality, "wrong quality");
        add(out, tooLarge, "too large");
        add(out, unknownSize, "size unknown");
        add(out, wrongLanguage, "wrong language");
        return out.toString();
    }

    private static void add(StringBuilder out, int count, String what) {
        if (count == 0) return;
        if (out.length() > 0) out.append(", ");
        out.append(count).append(' ').append(what);
    }
}
