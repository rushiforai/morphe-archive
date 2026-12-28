package app.morphe.extension.shared.patches.developer;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure JSON format for moving Morphe settings and flag overrides between installs.
 * One object holding a format tag and one {@link FlagSnapshotCodec} document per section.
 * Nothing here touches Android; validation of untrusted input lives here so it can be tested offline.
 */
public final class SettingsBackupCodec {
    private SettingsBackupCodec() {}

    public static final String HEADER = "PHOTONEST-SETTINGS-V1";
    public static final String SECTION_FLAGS = "flags";
    public static final String SECTION_CUSTOM_FLAG_IDS = "custom_flag_ids";
    /** Preference files that hold Morphe's own switches. Anything else is ignored on import. */
    public static final List<String> SETTINGS_STORES = Arrays.asList(
            "morphe_settings", "morphe_privacy_prefs", "morphe_ui_prefs", "morphe_prefs");

    public static final int MAX_BYTES = 512 * 1024;
    public static final int MAX_ENTRIES_PER_SECTION = 4000;
    public static final int MAX_VALUE_CHARS = 8192;

    /** Key fragments that mark device-, account- or time-bound state, which must not travel. */
    private static final String[] EXCLUDED_FRAGMENTS = {
            "bucket", "timed_until", "last_time", "launch_", "account", "seeded", "token", "gaia",
            "media_key", "saved_creations", "snapshot", "card_", "file_", "manifest", "hidden_since"};

    public static final class Backup {
        public final Map<String, Map<String, Object>> sections = new LinkedHashMap<>();
        public int total() { int n = 0; for (Map<String, Object> m : sections.values()) n += m.size(); return n; }
    }

    public static boolean isValidKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 120 || key.startsWith("_")) return false;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(c >= 'A' && c <= 'Z') && !(c >= '0' && c <= '9')
                    && c != '_' && c != '.' && c != '-' && c != ':') return false;
        }
        return true;
    }

    /** True when a settings key may be exported or imported (flags use {@link #isValidKey} only). */
    public static boolean isPortableSettingKey(String key) {
        if (!isValidKey(key)) return false;
        String k = key.toLowerCase(Locale.US);
        for (String f : EXCLUDED_FRAGMENTS) if (k.contains(f)) return false;
        return true;
    }

    private static boolean isPortableValue(Object v) {
        if (v instanceof Boolean || v instanceof Integer || v instanceof Long || v instanceof Float) return true;
        return v instanceof String && ((String) v).length() <= MAX_VALUE_CHARS;
    }

    /** Keeps only entries that are allowed in the given section. */
    public static Map<String, Object> filter(String section, Map<String, ?> raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (raw == null || !isKnownSection(section)) return out;
        boolean settings = SETTINGS_STORES.contains(section);
        boolean ids = SECTION_CUSTOM_FLAG_IDS.equals(section);
        for (Map.Entry<String, ?> e : raw.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (out.size() >= MAX_ENTRIES_PER_SECTION) break;
            if (!isPortableValue(v)) continue;
            if (settings ? !isPortableSettingKey(k) : !isValidKey(k)) continue;
            if (ids && !Boolean.TRUE.equals(v)) continue;
            out.put(k, v);
        }
        return out;
    }

    public static boolean isKnownSection(String section) {
        return SECTION_FLAGS.equals(section) || SECTION_CUSTOM_FLAG_IDS.equals(section) || SETTINGS_STORES.contains(section);
    }

    /**
     * One JSON object: {"format": HEADER, "created": ms, "sections": {"<name>": <snapshot>, ...}},
     * where each snapshot is a {@link FlagSnapshotCodec} document.
     */
    public static String encode(long timestampMs, Map<String, ? extends Map<String, ?>> sections) {
        StringBuilder sb = new StringBuilder("{\n\"format\":\"").append(HEADER).append("\",\n\"created\":")
                .append(timestampMs).append(",\n\"sections\":{");
        boolean first = true;
        if (sections != null) {
            for (Map.Entry<String, ? extends Map<String, ?>> e : sections.entrySet()) {
                if (!isKnownSection(e.getKey())) continue;
                Map<String, Object> clean = filter(e.getKey(), e.getValue());
                if (clean.isEmpty()) continue;
                sb.append(first ? "\n" : ",\n").append('"').append(e.getKey()).append("\":")
                  .append(FlagSnapshotCodec.encode(e.getKey(), timestampMs, clean));
                first = false;
            }
        }
        return sb.append("\n}\n}\n").toString();
    }

    /** Returns null when the text is not a settings export or breaks a size limit. */
    public static Backup decode(String text) {
        if (text == null || text.length() > MAX_BYTES) return null;
        String t = text.trim();
        if (!t.startsWith("{") || t.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) return null;
        int fmt = valueStart(t, "format", 0);
        if (fmt < 0 || !t.startsWith("\"" + HEADER + "\"", fmt)) return null;
        int secs = valueStart(t, "sections", 0);
        if (secs < 0 || t.charAt(secs) != '{') return null;
        int secsEnd = matchingBrace(t, secs);
        if (secsEnd < 0) return null;
        Backup backup = new Backup();
        List<String> names = new java.util.ArrayList<>(SETTINGS_STORES);
        names.add(SECTION_FLAGS); names.add(SECTION_CUSTOM_FLAG_IDS);
        for (String section : names) {
            int start = valueStart(t, section, secs + 1);
            if (start < 0 || start >= secsEnd || t.charAt(start) != '{') continue;
            int end = matchingBrace(t, start);
            if (end < 0 || end > secsEnd) continue;
            FlagSnapshotCodec.Snapshot snap = FlagSnapshotCodec.decode(t.substring(start, end + 1));
            if (snap == null) continue;
            Map<String, Object> clean = filter(section, snap.flags);
            if (!clean.isEmpty()) backup.sections.put(section, clean);
        }
        return backup.sections.isEmpty() ? null : backup;
    }

    /** Index of the first value character after {@code "key":}, searching from {@code from}; -1 if absent. */
    private static int valueStart(String t, String key, int from) {
        String quoted = "\"" + key + "\"";
        int at = from;
        while ((at = t.indexOf(quoted, at)) >= 0) {
            int i = at + quoted.length();
            boolean escaped = at > 0 && t.charAt(at - 1) == '\\';
            while (i < t.length() && Character.isWhitespace(t.charAt(i))) i++;
            if (!escaped && i < t.length() && t.charAt(i) == ':') {
                i++;
                while (i < t.length() && Character.isWhitespace(t.charAt(i))) i++;
                return i < t.length() ? i : -1;
            }
            at += quoted.length();
        }
        return -1;
    }

    /** Position of the brace closing the object opened at {@code open}, skipping string contents; -1 if unbalanced. */
    private static int matchingBrace(String t, int open) {
        int depth = 0;
        boolean inString = false;
        for (int i = open; i < t.length(); i++) {
            char c = t.charAt(i);
            if (inString) {
                if (c == '\\') i++;
                else if (c == '"') inString = false;
            } else if (c == '"') inString = true;
            else if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return i;
        }
        return -1;
    }
}
