package app.morphe.extension.shared.patches.developer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Pure Java JSON codec, diff engine, and risk classifier for Phenotype flag snapshots.
 *
 * <p>Zero Android framework dependencies so every serialization, escaping, type-preservation,
 * and diff case is verified offline in JVM unit tests.
 */
public final class FlagSnapshotCodec {

    public static final String RISK_SAFE_UI = "Safe UI";
    public static final String RISK_FEATURE_GATE = "Feature Gate";
    public static final String RISK_HIGH_IMPACT = "High Impact";

    private FlagSnapshotCodec() {
    }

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
        public final Object before;
        public final Object after;

        public Change(Object before, Object after) {
            this.before = before;
            this.after = after;
        }
    }

    public static final class Diff {
        public final Map<String, Object> added = new LinkedHashMap<>();
        public final Map<String, Object> removed = new LinkedHashMap<>();
        public final Map<String, Change> changed = new LinkedHashMap<>();

        public boolean isEmpty() {
            return added.isEmpty() && removed.isEmpty() && changed.isEmpty();
        }

        public int totalChanges() {
            return added.size() + removed.size() + changed.size();
        }
    }

    public static String encode(String label, long timestampMs, Map<String, ?> rawFlags) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"label\":\"").append(escape(label != null ? label : "Snapshot")).append("\",");
        sb.append("\"timestampMs\":").append(timestampMs).append(',');
        sb.append("\"entries\":[");
        boolean first = true;
        if (rawFlags != null) {
            for (Map.Entry<String, ?> e : rawFlags.entrySet()) {
                String key = e.getKey();
                Object val = e.getValue();
                if (key == null || key.startsWith("_") || val == null) {
                    continue;
                }
                String typeTag = typeTagOf(val);
                if (typeTag == null) {
                    continue;
                }
                if (!first) sb.append(',');
                first = false;
                sb.append("{\"k\":\"").append(escape(key))
                        .append("\",\"t\":\"").append(typeTag)
                        .append("\",\"v\":\"").append(escape(String.valueOf(val)))
                        .append("\"}");
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    public static Snapshot decode(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            String label = extractStringField(json, "\"label\":");
            long ts = extractLongField(json, "\"timestampMs\":");
            Map<String, Object> map = new LinkedHashMap<>();
            int arrIdx = json.indexOf("\"entries\":[");
            if (arrIdx >= 0) {
                int i = arrIdx + "\"entries\":[".length();
                int len = json.length();
                while (i < len) {
                    int objStart = json.indexOf('{', i);
                    if (objStart < 0) break;
                    int objEnd = findMatchingBrace(json, objStart);
                    if (objEnd < 0) break;
                    String entryJson = json.substring(objStart, objEnd + 1);
                    String k = extractStringField(entryJson, "\"k\":");
                    String t = extractStringField(entryJson, "\"t\":");
                    String v = extractStringField(entryJson, "\"v\":");
                    if (k != null && t != null && v != null) {
                        Object parsed = parseTypedValue(t, v);
                        if (parsed != null) {
                            map.put(k, parsed);
                        }
                    }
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
        Map<String, Object> b = filterUserFlags(baseline);
        Map<String, Object> c = filterUserFlags(current);

        for (Map.Entry<String, Object> e : c.entrySet()) {
            String k = e.getKey();
            Object curVal = e.getValue();
            if (!b.containsKey(k)) {
                result.added.put(k, curVal);
            } else {
                Object baseVal = b.get(k);
                if (!valuesEqual(baseVal, curVal)) {
                    result.changed.put(k, new Change(baseVal, curVal));
                }
            }
        }
        for (Map.Entry<String, Object> e : b.entrySet()) {
            if (!c.containsKey(e.getKey())) {
                result.removed.put(e.getKey(), e.getValue());
            }
        }
        return result;
    }

    public static String getRiskLevel(String flagKey) {
        if (flagKey == null) return RISK_FEATURE_GATE;
        switch (flagKey) {
            case "45763041":
            case "45762615":
            case "45754250":
            case "45774010":
            case "45781251":
            case "45531621":
            case "45732792":
            case "45743215":
                return RISK_SAFE_UI;
            case "45724258":
            case "45753336":
            case "45815512":
            case "45815130":
                return RISK_HIGH_IMPACT;
            default:
                return RISK_FEATURE_GATE;
        }
    }

    private static Map<String, Object> filterUserFlags(Map<String, ?> input) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (input == null) return out;
        for (Map.Entry<String, ?> e : input.entrySet()) {
            if (e.getKey() != null && !e.getKey().startsWith("_") && e.getValue() != null) {
                out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }

    private static boolean valuesEqual(Object a, Object b) {
        if (Objects.equals(a, b)) return true;
        if (a instanceof Number && b instanceof Number) {
            return String.valueOf(a).equals(String.valueOf(b));
        }
        return false;
    }

    private static String typeTagOf(Object val) {
        if (val instanceof Boolean) return "B";
        if (val instanceof Long) return "L";
        if (val instanceof Integer) return "I";
        if (val instanceof Float) return "F";
        if (val instanceof String) return "S";
        return null;
    }

    private static Object parseTypedValue(String typeTag, String raw) {
        switch (typeTag) {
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
                default:
                    if (c < 0x20) {
                        out.append(String.format(java.util.Locale.US, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                    break;
            }
        }
        return out.toString();
    }

    private static String extractStringField(String json, String token) {
        int idx = json.indexOf(token);
        if (idx < 0) return null;
        int startQuote = json.indexOf('"', idx + token.length());
        if (startQuote < 0) return null;
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) {
                switch (c) {
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            String hex = json.substring(i + 1, i + 5);
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                                i += 4;
                            } catch (NumberFormatException ignored) {
                                sb.append('u');
                            }
                        } else {
                            sb.append('u');
                        }
                        break;
                    default: sb.append(c); break;
                }
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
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
        if (end <= start) return 0L;
        return Long.parseLong(json.substring(start, end));
    }

    private static int findMatchingBrace(String json, int openPos) {
        boolean inStr = false;
        boolean esc = false;
        int depth = 0;
        for (int i = openPos; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inStr) {
                if (esc) {
                    esc = false;
                } else if (c == '\\') {
                    esc = true;
                } else if (c == '"') {
                    inStr = false;
                }
            } else {
                if (c == '"') {
                    inStr = true;
                } else if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) return i;
                }
            }
        }
        return -1;
    }
}
