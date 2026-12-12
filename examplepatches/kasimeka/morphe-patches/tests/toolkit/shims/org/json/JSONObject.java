package org.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JSONObject {
    private final Map<String, Object> map = new LinkedHashMap<>();

    public JSONObject() {}

    @SuppressWarnings("unchecked")
    public JSONObject(String json) {
        if (json == null) throw new JSONException("Null JSON");
        Parser p = new Parser(json);
        Object v = p.parseValue();
        p.skipWs();
        if (!(v instanceof JSONObject) || p.pos != json.length()) {
            throw new JSONException("Invalid JSONObject");
        }
        this.map.putAll(((JSONObject) v).map);
    }

    public JSONObject put(String name, boolean value) { map.put(name, value); return this; }
    public JSONObject put(String name, int value) { map.put(name, value); return this; }
    public JSONObject put(String name, long value) { map.put(name, value); return this; }
    public JSONObject put(String name, Object value) {
        if (value == null) map.remove(name); else map.put(name, value);
        return this;
    }

    public Object remove(String name) { return map.remove(name); }

    public int optInt(String name, int fallback) {
        Object v = map.get(name);
        return v instanceof Number ? ((Number) v).intValue() : fallback;
    }

    public long optLong(String name, long fallback) {
        Object v = map.get(name);
        return v instanceof Number ? ((Number) v).longValue() : fallback;
    }

    public boolean optBoolean(String name, boolean fallback) {
        Object v = map.get(name);
        return v instanceof Boolean ? (Boolean) v : fallback;
    }

    public String optString(String name, String fallback) {
        Object v = map.get(name);
        return v instanceof String ? (String) v : (v != null ? v.toString() : fallback);
    }

    public JSONArray optJSONArray(String name) {
        Object v = map.get(name);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    static String encodeValue(Object v) {
        if (v == null) return "null";
        if (v instanceof Boolean || v instanceof Number) return v.toString();
        if (v instanceof JSONObject || v instanceof JSONArray) return v.toString();
        String s = v.toString();
        StringBuilder sb = new StringBuilder("\"");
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
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            sb.append(encodeValue(e.getKey())).append(':').append(encodeValue(e.getValue()));
        }
        return sb.append('}').toString();
    }

    private static final class Parser {
        final String s;
        int pos;
        Parser(String s) { this.s = s; }

        void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        Object parseValue() {
            skipWs();
            if (pos >= s.length()) throw new JSONException("Unexpected EOF");
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't' && s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (c == 'f' && s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (c == 'n' && s.startsWith("null", pos)) { pos += 4; return null; }
            return parseNumber();
        }

        JSONObject parseObject() {
            pos++;
            JSONObject obj = new JSONObject();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return obj; }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != ':') throw new JSONException("Expected ':'");
                pos++;
                obj.put(key, parseValue());
                skipWs();
                if (pos >= s.length()) throw new JSONException("Unterminated object");
                char next = s.charAt(pos++);
                if (next == '}') return obj;
                if (next != ',') throw new JSONException("Expected ',' or '}'");
            }
        }

        JSONArray parseArray() {
            pos++;
            List<Object> list = new ArrayList<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return new JSONArray(list); }
            while (true) {
                list.add(parseValue());
                skipWs();
                if (pos >= s.length()) throw new JSONException("Unterminated array");
                char next = s.charAt(pos++);
                if (next == ']') return new JSONArray(list);
                if (next != ',') throw new JSONException("Expected ',' or ']'");
            }
        }

        String parseString() {
            if (s.charAt(pos) != '"') throw new JSONException("Expected '\"'");
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (pos >= s.length()) throw new JSONException("Unterminated escape");
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"': case '\\': case '/': sb.append(esc); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            pos += 4;
                            break;
                        default: throw new JSONException("Bad escape: " + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JSONException("Unterminated string");
        }

        Number parseNumber() {
            int start = pos;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') pos++;
                else break;
            }
            String num = s.substring(start, pos);
            if (num.indexOf('.') >= 0 || num.indexOf('e') >= 0 || num.indexOf('E') >= 0) {
                return Double.parseDouble(num);
            }
            return Long.parseLong(num);
        }
    }
}
