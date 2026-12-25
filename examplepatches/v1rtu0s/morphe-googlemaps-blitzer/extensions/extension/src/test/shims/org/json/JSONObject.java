package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure-Java org.json.JSONObject + RFC 8259 recursive-descent parser replacing Android Stub! on JVM.
 */
public class JSONObject {
    public static final Object NULL = new Object() {
        @Override public boolean equals(Object o) { return o == this || o == null; }
        @Override public String toString() { return "null"; }
    };

    private final Map<String, Object> map = new LinkedHashMap<>();

    public JSONObject() {}

    public JSONObject(String json) throws JSONException {
        Object parsed = new Parser(json).parseRoot();
        if (!(parsed instanceof JSONObject)) {
            throw new JSONException("Value cannot be converted to JSONObject");
        }
        this.map.putAll(((JSONObject) parsed).map);
    }

    public int length() {
        return map.size();
    }

    public boolean has(String name) {
        return name != null && map.containsKey(name);
    }

    public boolean isNull(String name) {
        Object v = map.get(name);
        return v == null || v == NULL;
    }

    public Iterator<String> keys() {
        return map.keySet().iterator();
    }

    public Object opt(String name) {
        return name == null ? null : map.get(name);
    }

    public Object get(String name) throws JSONException {
        if (name == null || !map.containsKey(name)) {
            throw new JSONException("No value for " + name);
        }
        return map.get(name);
    }

    public JSONObject put(String name, Object value) throws JSONException {
        if (name == null) throw new JSONException("Null key");
        if (value == null) {
            map.remove(name);
        } else {
            map.put(name, value);
        }
        return this;
    }

    public JSONObject put(String name, int value) throws JSONException {
        return put(name, Integer.valueOf(value));
    }

    public JSONObject put(String name, long value) throws JSONException {
        return put(name, Long.valueOf(value));
    }

    public JSONObject put(String name, double value) throws JSONException {
        return put(name, Double.valueOf(value));
    }

    public JSONObject put(String name, boolean value) throws JSONException {
        return put(name, Boolean.valueOf(value));
    }

    public Object remove(String name) {
        return map.remove(name);
    }

    public String optString(String name) {
        return optString(name, "");
    }

    public String optString(String name, String fallback) {
        Object v = opt(name);
        if (v == null) return fallback;
        if (v == NULL) return "null";
        return String.valueOf(v);
    }

    public String getString(String name) throws JSONException {
        Object v = get(name);
        if (v == NULL) throw new JSONException("Null value for " + name);
        return String.valueOf(v);
    }

    public int optInt(String name) {
        return optInt(name, 0);
    }

    public int optInt(String name, int fallback) {
        Integer n = toInteger(opt(name));
        return n != null ? n.intValue() : fallback;
    }

    public int getInt(String name) throws JSONException {
        Integer n = toInteger(get(name));
        if (n == null) throw new JSONException("Value for " + name + " is not int");
        return n.intValue();
    }

    public long optLong(String name) {
        return optLong(name, 0L);
    }

    public long optLong(String name, long fallback) {
        Long n = toLong(opt(name));
        return n != null ? n.longValue() : fallback;
    }

    public long getLong(String name) throws JSONException {
        Long n = toLong(get(name));
        if (n == null) throw new JSONException("Value for " + name + " is not long");
        return n.longValue();
    }

    public double optDouble(String name) {
        return optDouble(name, Double.NaN);
    }

    public double optDouble(String name, double fallback) {
        Double n = toDouble(opt(name));
        return n != null ? n.doubleValue() : fallback;
    }

    public double getDouble(String name) throws JSONException {
        Double n = toDouble(get(name));
        if (n == null) throw new JSONException("Value for " + name + " is not double");
        return n.doubleValue();
    }

    public boolean optBoolean(String name) {
        return optBoolean(name, false);
    }

    public boolean optBoolean(String name, boolean fallback) {
        Boolean b = toBoolean(opt(name));
        return b != null ? b.booleanValue() : fallback;
    }

    public boolean getBoolean(String name) throws JSONException {
        Boolean b = toBoolean(get(name));
        if (b == null) throw new JSONException("Value for " + name + " is not boolean");
        return b.booleanValue();
    }

    public JSONObject optJSONObject(String name) {
        Object v = opt(name);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONObject getJSONObject(String name) throws JSONException {
        Object v = get(name);
        if (!(v instanceof JSONObject)) {
            throw new JSONException("Value for " + name + " is not JSONObject");
        }
        return (JSONObject) v;
    }

    public JSONArray optJSONArray(String name) {
        Object v = opt(name);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONArray getJSONArray(String name) throws JSONException {
        Object v = get(name);
        if (!(v instanceof JSONArray)) {
            throw new JSONException("Value for " + name + " is not JSONArray");
        }
        return (JSONArray) v;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            appendJsonString(sb, e.getKey());
            sb.append(':');
            appendJsonValue(sb, e.getValue());
        }
        sb.append('}');
        return sb.toString();
    }

    static Integer toInteger(Object v) {
        if (v instanceof Integer) return (Integer) v;
        if (v instanceof Number) return Integer.valueOf(((Number) v).intValue());
        if (v instanceof String) {
            try { return Integer.valueOf((int) Double.parseDouble(((String) v).trim())); }
            catch (NumberFormatException ignored) {}
        }
        return null;
    }

    static Long toLong(Object v) {
        if (v instanceof Long) return (Long) v;
        if (v instanceof Number) return Long.valueOf(((Number) v).longValue());
        if (v instanceof String) {
            try { return Long.valueOf((long) Double.parseDouble(((String) v).trim())); }
            catch (NumberFormatException ignored) {}
        }
        return null;
    }

    static Double toDouble(Object v) {
        if (v instanceof Double) return (Double) v;
        if (v instanceof Number) return Double.valueOf(((Number) v).doubleValue());
        if (v instanceof String) {
            try { return Double.valueOf(Double.parseDouble(((String) v).trim())); }
            catch (NumberFormatException ignored) {}
        }
        return null;
    }

    static Boolean toBoolean(Object v) {
        if (v instanceof Boolean) return (Boolean) v;
        if (v instanceof String) {
            String s = ((String) v).trim();
            if ("true".equalsIgnoreCase(s)) return Boolean.TRUE;
            if ("false".equalsIgnoreCase(s)) return Boolean.FALSE;
        }
        return null;
    }

    static void appendJsonValue(StringBuilder sb, Object v) {
        if (v == null || v == NULL) {
            sb.append("null");
        } else if (v instanceof JSONObject || v instanceof JSONArray || v instanceof Boolean || v instanceof Number) {
            sb.append(v.toString());
        } else {
            appendJsonString(sb, String.valueOf(v));
        }
    }

    static void appendJsonString(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
    }

    static final class Parser {
        private final String src;
        private final int len;
        private int pos;

        Parser(String src) throws JSONException {
            if (src == null) throw new JSONException("Null JSON input");
            this.src = src;
            this.len = src.length();
            this.pos = 0;
        }

        Object parseRoot() throws JSONException {
            skipWhitespace();
            if (pos >= len) throw new JSONException("Empty JSON");
            if (src.charAt(pos) == '\uFEFF') {
                pos++;
                skipWhitespace();
            }
            Object v = readValue();
            skipWhitespace();
            if (pos < len) {
                throw new JSONException("Trailing characters at pos " + pos);
            }
            return v;
        }

        private void skipWhitespace() {
            while (pos < len) {
                char c = src.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') pos++;
                else break;
            }
        }

        private Object readValue() throws JSONException {
            skipWhitespace();
            if (pos >= len) throw new JSONException("Unexpected end of JSON");
            char c = src.charAt(pos);
            switch (c) {
                case '{': return readObject();
                case '[': return readArray();
                case '"': return readString();
                case 't': return readLiteral("true", Boolean.TRUE);
                case 'f': return readLiteral("false", Boolean.FALSE);
                case 'n': return readLiteral("null", NULL);
                default:
                    if (c == '-' || (c >= '0' && c <= '9')) return readNumber();
                    throw new JSONException("Unexpected char '" + c + "' at pos " + pos);
            }
        }

        private JSONObject readObject() throws JSONException {
            JSONObject obj = new JSONObject();
            pos++; // '{'
            skipWhitespace();
            if (pos < len && src.charAt(pos) == '}') {
                pos++;
                return obj;
            }
            while (true) {
                skipWhitespace();
                if (pos >= len || src.charAt(pos) != '"') {
                    throw new JSONException("Expected string key at pos " + pos);
                }
                String key = readString();
                skipWhitespace();
                if (pos >= len || src.charAt(pos) != ':') {
                    throw new JSONException("Expected ':' after key at pos " + pos);
                }
                pos++;
                Object val = readValue();
                obj.put(key, val);
                skipWhitespace();
                if (pos >= len) throw new JSONException("Unterminated object");
                char sep = src.charAt(pos++);
                if (sep == '}') return obj;
                if (sep != ',') throw new JSONException("Expected ',' or '}' at pos " + (pos - 1));
            }
        }

        private JSONArray readArray() throws JSONException {
            JSONArray arr = new JSONArray();
            pos++; // '['
            skipWhitespace();
            if (pos < len && src.charAt(pos) == ']') {
                pos++;
                return arr;
            }
            while (true) {
                arr.put(readValue());
                skipWhitespace();
                if (pos >= len) throw new JSONException("Unterminated array");
                char sep = src.charAt(pos++);
                if (sep == ']') return arr;
                if (sep != ',') throw new JSONException("Expected ',' or ']' at pos " + (pos - 1));
            }
        }

        private String readString() throws JSONException {
            pos++; // opening '"'
            StringBuilder sb = new StringBuilder();
            while (pos < len) {
                char c = src.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (pos >= len) throw new JSONException("Unterminated escape");
                    char esc = src.charAt(pos++);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 > len) throw new JSONException("Invalid unicode escape");
                            String hex = src.substring(pos, pos + 4);
                            pos += 4;
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException e) {
                                throw new JSONException("Bad unicode escape: " + hex);
                            }
                            break;
                        default:
                            sb.append(esc);
                            break;
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JSONException("Unterminated string");
        }

        private Object readLiteral(String expected, Object value) throws JSONException {
            if (!src.startsWith(expected, pos)) {
                throw new JSONException("Expected " + expected + " at pos " + pos);
            }
            pos += expected.length();
            return value;
        }

        private Number readNumber() throws JSONException {
            int start = pos;
            boolean isFloat = false;
            if (src.charAt(pos) == '-') pos++;
            while (pos < len) {
                char c = src.charAt(pos);
                if (c >= '0' && c <= '9') {
                    pos++;
                } else if (c == '.' || c == 'e' || c == 'E') {
                    isFloat = true;
                    pos++;
                    if ((c == 'e' || c == 'E') && pos < len && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
                        pos++;
                    }
                } else {
                    break;
                }
            }
            String numStr = src.substring(start, pos);
            try {
                if (isFloat) return Double.valueOf(numStr);
                long l = Long.parseLong(numStr);
                if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) {
                    return Integer.valueOf((int) l);
                }
                return Long.valueOf(l);
            } catch (NumberFormatException e) {
                try {
                    return Double.valueOf(numStr);
                } catch (NumberFormatException e2) {
                    throw new JSONException("Invalid number: " + numStr);
                }
            }
        }
    }
}
