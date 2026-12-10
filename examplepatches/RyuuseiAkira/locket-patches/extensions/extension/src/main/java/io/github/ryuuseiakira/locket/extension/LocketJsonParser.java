// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketJsonParser.java
// Java / Android API 26+ / Pure-Java RFC 8259 JSON parser & string escaper (zero org.json dependency)

package io.github.ryuuseiakira.locket.extension;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lightweight, zero-dependency RFC 8259 JSON parser and string escaper so store serialization and
 * parsing work identically on Android API 26+ and pure-JVM unit tests without {@code org.json}
 * runtime stubs.
 */
final class LocketJsonParser {

    private static final int MAX_DEPTH = 32;

    private final String src;
    private final int len;
    private int pos;

    private LocketJsonParser(String src) {
        this.src = src;
        this.len = src.length();
        this.pos = 0;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> parseObject(String raw) {
        Object val = parseRoot(raw);
        if (!(val instanceof Map)) {
            throw new IllegalArgumentException("Expected JSON object");
        }
        return (Map<String, Object>) val;
    }

    @SuppressWarnings("unchecked")
    static List<Object> parseArray(String raw) {
        Object val = parseRoot(raw);
        if (!(val instanceof List)) {
            throw new IllegalArgumentException("Expected JSON array");
        }
        return (List<Object>) val;
    }

    private static Object parseRoot(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Null JSON input");
        }
        LocketJsonParser p = new LocketJsonParser(raw);
        p.skipWhitespace();
        if (p.pos >= p.len) {
            throw new IllegalArgumentException("Empty JSON input");
        }
        Object result = p.parseValue(0);
        p.skipWhitespace();
        if (p.pos != p.len) {
            throw new IllegalArgumentException("Trailing content at index " + p.pos);
        }
        return result;
    }

    static boolean isNull(Map<String, Object> obj, String key) {
        return obj == null || obj.get(key) == null;
    }

    static String optString(Map<String, Object> obj, String key, String fallback) {
        if (obj == null) {
            return fallback;
        }
        Object val = obj.get(key);
        if (val == null) {
            return fallback;
        }
        if (val instanceof String) {
            return (String) val;
        }
        return String.valueOf(val);
    }

    static long optLong(Map<String, Object> obj, String key, long fallback) {
        if (obj == null) {
            return fallback;
        }
        Object val = obj.get(key);
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        if (val instanceof String) {
            String s = ((String) val).trim();
            if (!s.isEmpty()) {
                try {
                    return Long.parseLong(s);
                } catch (NumberFormatException ignored) {
                    try {
                        double d = Double.parseDouble(s);
                        if (!Double.isNaN(d) && !Double.isInfinite(d)) {
                            return (long) d;
                        }
                    } catch (NumberFormatException ignored2) {
                    }
                }
            }
        }
        return fallback;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> optObject(Map<String, Object> obj, String key) {
        if (obj == null) {
            return null;
        }
        Object val = obj.get(key);
        return (val instanceof Map) ? (Map<String, Object>) val : null;
    }

    @SuppressWarnings("unchecked")
    static List<Object> optArray(Map<String, Object> obj, String key) {
        if (obj == null) {
            return null;
        }
        Object val = obj.get(key);
        return (val instanceof List) ? (List<Object>) val : null;
    }

    static void appendJsonString(StringBuilder sb, String value) {
        sb.append('"');
        if (value != null) {
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                switch (c) {
                    case '"':
                        sb.append("\\\"");
                        break;
                    case '\\':
                        sb.append("\\\\");
                        break;
                    case '\b':
                        sb.append("\\b");
                        break;
                    case '\f':
                        sb.append("\\f");
                        break;
                    case '\n':
                        sb.append("\\n");
                        break;
                    case '\r':
                        sb.append("\\r");
                        break;
                    case '\t':
                        sb.append("\\t");
                        break;
                    default:
                        if (c < 0x20) {
                            sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                        break;
                }
            }
        }
        sb.append('"');
    }

    private Object parseValue(int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("JSON nesting exceeds max depth");
        }
        skipWhitespace();
        if (pos >= len) {
            throw new IllegalArgumentException("Unexpected end of JSON");
        }
        char c = src.charAt(pos);
        switch (c) {
            case '{':
                return parseObjectInternal(depth + 1);
            case '[':
                return parseArrayInternal(depth + 1);
            case '"':
                return parseString();
            case 't':
                expectLiteral("true");
                return Boolean.TRUE;
            case 'f':
                expectLiteral("false");
                return Boolean.FALSE;
            case 'n':
                expectLiteral("null");
                return null;
            default:
                if (c == '-' || (c >= '0' && c <= '9')) {
                    return parseNumber();
                }
                throw new IllegalArgumentException("Unexpected character '" + c + "' at index " + pos);
        }
    }

    private Map<String, Object> parseObjectInternal(int depth) {
        pos++; // '{'
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        skipWhitespace();
        if (pos < len && src.charAt(pos) == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace();
            if (pos >= len || src.charAt(pos) != '"') {
                throw new IllegalArgumentException("Expected string key at index " + pos);
            }
            String key = parseString();
            skipWhitespace();
            if (pos >= len || src.charAt(pos) != ':') {
                throw new IllegalArgumentException("Expected ':' at index " + pos);
            }
            pos++;
            Object value = parseValue(depth);
            map.put(key, value);
            skipWhitespace();
            if (pos >= len) {
                throw new IllegalArgumentException("Unterminated JSON object");
            }
            char next = src.charAt(pos);
            if (next == '}') {
                pos++;
                return map;
            }
            if (next != ',') {
                throw new IllegalArgumentException("Expected ',' or '}' at index " + pos);
            }
            pos++;
        }
    }

    private List<Object> parseArrayInternal(int depth) {
        pos++; // '['
        List<Object> list = new ArrayList<>();
        skipWhitespace();
        if (pos < len && src.charAt(pos) == ']') {
            pos++;
            return list;
        }
        while (true) {
            list.add(parseValue(depth));
            skipWhitespace();
            if (pos >= len) {
                throw new IllegalArgumentException("Unterminated JSON array");
            }
            char next = src.charAt(pos);
            if (next == ']') {
                pos++;
                return list;
            }
            if (next != ',') {
                throw new IllegalArgumentException("Expected ',' or ']' at index " + pos);
            }
            pos++;
        }
    }

    private String parseString() {
        pos++; // '"'
        StringBuilder sb = new StringBuilder();
        while (pos < len) {
            char c = src.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= len) {
                    throw new IllegalArgumentException("Unterminated escape sequence");
                }
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    case '/':
                        sb.append('/');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'u':
                        if (pos + 4 > len) {
                            throw new IllegalArgumentException("Incomplete \\u escape at index " + pos);
                        }
                        int code = 0;
                        for (int i = 0; i < 4; i++) {
                            int digit = hexDigit(src.charAt(pos++));
                            if (digit < 0) {
                                throw new IllegalArgumentException("Invalid hex digit in \\u escape");
                            }
                            code = (code << 4) | digit;
                        }
                        sb.append((char) code);
                        break;
                    default:
                        throw new IllegalArgumentException("Invalid escape '\\" + esc + "'");
                }
            } else if (c < 0x20) {
                throw new IllegalArgumentException("Unescaped control char in JSON string");
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated JSON string");
    }

    private Number parseNumber() {
        int start = pos;
        if (src.charAt(pos) == '-') {
            pos++;
            if (pos >= len) {
                throw new IllegalArgumentException("Invalid number at index " + start);
            }
        }
        char first = src.charAt(pos);
        if (first == '0') {
            pos++;
        } else if (first >= '1' && first <= '9') {
            while (pos < len && isDigit(src.charAt(pos))) {
                pos++;
            }
        } else {
            throw new IllegalArgumentException("Invalid number at index " + start);
        }
        boolean isFloat = false;
        if (pos < len && src.charAt(pos) == '.') {
            isFloat = true;
            pos++;
            if (pos >= len || !isDigit(src.charAt(pos))) {
                throw new IllegalArgumentException("Invalid fractional number at index " + start);
            }
            while (pos < len && isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        if (pos < len && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
            isFloat = true;
            pos++;
            if (pos < len && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
                pos++;
            }
            if (pos >= len || !isDigit(src.charAt(pos))) {
                throw new IllegalArgumentException("Invalid exponent at index " + start);
            }
            while (pos < len && isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        String token = src.substring(start, pos);
        if (!isFloat) {
            try {
                return Long.valueOf(Long.parseLong(token));
            } catch (NumberFormatException ignored) {
                // Fall through to double for out-of-long-range integers.
            }
        }
        double d = Double.parseDouble(token);
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw new IllegalArgumentException("Non-finite number at index " + start);
        }
        return Double.valueOf(d);
    }

    private void expectLiteral(String literal) {
        if (!src.regionMatches(pos, literal, 0, literal.length())) {
            throw new IllegalArgumentException("Expected '" + literal + "' at index " + pos);
        }
        pos += literal.length();
    }

    private void skipWhitespace() {
        while (pos < len) {
            char c = src.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static int hexDigit(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return 10 + (c - 'a');
        }
        if (c >= 'A' && c <= 'F') {
            return 10 + (c - 'A');
        }
        return -1;
    }
}
