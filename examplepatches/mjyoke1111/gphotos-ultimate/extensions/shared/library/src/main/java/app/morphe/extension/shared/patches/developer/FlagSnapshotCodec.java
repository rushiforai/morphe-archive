package app.morphe.extension.shared.patches.developer;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Pure Java JSON codec, diff engine, and risk classifier for Phenotype flag snapshots.
 */
public final class FlagSnapshotCodec {

    public static final String RISK_SAFE_UI = "Safe UI";
    public static final String RISK_FEATURE_GATE = "Feature Gate";
    public static final String RISK_HIGH_IMPACT = "High Impact";

    private static final Set<String> SAFE_UI_KEYS = new HashSet<>(Arrays.asList(
            "45763041", "45762615", "45754250", "45774010", "45781251", "45531621", "45732792", "45743215"));
    private static final Set<String> HIGH_IMPACT_KEYS = new HashSet<>(Arrays.asList(
            "45724258", "45753336", "45815512", "45815130"));

    private FlagSnapshotCodec() {}

    public static final class Snapshot {
        public final String label;
        public final long timestampMs;
        public final Map<String, Object> flags;

        public Snapshot(String label, long timestampMs, Map<String, Object> flags) {
            this.label = label != null ? label : "Snapshot";
            this.timestampMs = timestampMs;
            this.flags = flags != null ? flags : new LinkedHashMap<>();
        }
    }

    public static final class Change {
        public final Object before, after;
        public Change(Object before, Object after) { this.before = before; this.after = after; }
    }

    public static final class Diff {
        public final Map<String, Object> added = new LinkedHashMap<>();
        public final Map<String, Object> removed = new LinkedHashMap<>();
        public final Map<String, Change> changed = new LinkedHashMap<>();

        public boolean isEmpty() { return added.isEmpty() && removed.isEmpty() && changed.isEmpty(); }
        public int totalChanges() { return added.size() + removed.size() + changed.size(); }
    }

    public static String encode(String label, long timestampMs, Map<String, ?> rawFlags) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"label\":\"").append(escape(label != null ? label : "Snapshot"))
                .append("\",\"timestampMs\":").append(timestampMs).append(",\"entries\":[");
        boolean first = true;
        if (rawFlags != null) {
            for (Map.Entry<String, ?> e : rawFlags.entrySet()) {
                String k = e.getKey(), tag = typeTagOf(e.getValue());
                if (k == null || k.startsWith("_") || tag == null) continue;
                if (!first) sb.append(',');
                first = false;
                sb.append("{\"k\":\"").append(escape(k)).append("\",\"t\":\"").append(tag)
                        .append("\",\"v\":\"").append(escape(String.valueOf(e.getValue()))).append("\"}");
            }
        }
        return sb.append("]}").toString();
    }

    public static Snapshot decode(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            String label = extractStringField(json, "\"label\":");
            long ts = extractLongField(json, "\"timestampMs\":");
            Map<String, Object> map = new LinkedHashMap<>();
            int arrIdx = json.indexOf("\"entries\":[");
            if (arrIdx >= 0) {
                for (int i = arrIdx + "\"entries\":[".length(); i < json.length(); ) {
                    int objStart = json.indexOf('{', i);
                    if (objStart < 0) break;
                    int objEnd = findMatchingBrace(json, objStart);
                    if (objEnd < 0) break;
                    String entry = json.substring(objStart, objEnd + 1);
                    String k = extractStringField(entry, "\"k\":");
                    String t = extractStringField(entry, "\"t\":");
                    String v = extractStringField(entry, "\"v\":");
                    Object parsed = (k != null && t != null && v != null) ? parseTypedValue(t, v) : null;
                    if (parsed != null) map.put(k, parsed);
                    i = objEnd + 1;
                }
            }
            return new Snapshot(label != null ? label : "Snapshot", ts, map);
        } catch (Throwable t) {
            return null;
        }
    }

    public static Diff diff(Map<String, ?> baseline, Map<String, ?> current) {
        Diff result = new Diff();
        Map<String, Object> b = filterUserFlags(baseline), c = filterUserFlags(current);
        for (Map.Entry<String, Object> e : c.entrySet()) {
            String k = e.getKey();
            Object cur = e.getValue();
            if (!b.containsKey(k)) result.added.put(k, cur);
            else if (!valuesEqual(b.get(k), cur)) result.changed.put(k, new Change(b.get(k), cur));
        }
        for (Map.Entry<String, Object> e : b.entrySet()) {
            if (!c.containsKey(e.getKey())) result.removed.put(e.getKey(), e.getValue());
        }
        return result;
    }

    public static String getRiskLevel(String flagKey) {
        if (SAFE_UI_KEYS.contains(flagKey)) return RISK_SAFE_UI;
        return HIGH_IMPACT_KEYS.contains(flagKey) ? RISK_HIGH_IMPACT : RISK_FEATURE_GATE;
    }

    private static Map<String, Object> filterUserFlags(Map<String, ?> input) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (input != null) {
            for (Map.Entry<String, ?> e : input.entrySet()) {
                if (e.getKey() != null && !e.getKey().startsWith("_") && e.getValue() != null) out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }

    private static boolean valuesEqual(Object a, Object b) {
        return Objects.equals(a, b) || (a instanceof Number && b instanceof Number && String.valueOf(a).equals(String.valueOf(b)));
    }

    private static String typeTagOf(Object v) {
        if (v instanceof Boolean) return "B";
        if (v instanceof Long) return "L";
        if (v instanceof Integer) return "I";
        if (v instanceof Float) return "F";
        return v instanceof String ? "S" : null;
    }

    private static Object parseTypedValue(String tag, String raw) {
        switch (tag) {
            case "B": return Boolean.parseBoolean(raw);
            case "L": return Long.parseLong(raw);
            case "I": return Integer.parseInt(raw);
            case "F": return Float.parseFloat(raw);
            case "S": return raw;
            default: return null;
        }
    }

    private static String escape(String s) {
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
                default: out.append(c < 0x20 ? String.format(Locale.US, "\\u%04x", (int) c) : c);
            }
        }
        return out.toString();
    }

    private static String extractStringField(String json, String token) {
        int idx = json.indexOf(token);
        int q = idx >= 0 ? json.indexOf('"', idx + token.length()) : -1;
        if (q < 0) return null;
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (int i = q + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) {
                switch (c) {
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case '"': case '\\': sb.append(c); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            try { sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16)); i += 4; }
                            catch (NumberFormatException ignored) { sb.append('u'); }
                        } else sb.append('u');
                        break;
                    default: sb.append(c);
                }
                esc = false;
            } else if (c == '\\') esc = true;
            else if (c == '"') return sb.toString();
            else sb.append(c);
        }
        return null;
    }

    private static long extractLongField(String json, String token) {
        int idx = json.indexOf(token);
        if (idx < 0) return 0L;
        int start = idx + token.length();
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
        return end > start ? Long.parseLong(json.substring(start, end)) : 0L;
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
}
