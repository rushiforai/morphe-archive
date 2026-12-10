/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.shared;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal, strict, zero-dependency RFC-8259 JSON parser and serializer.
 * Works identically on Android ART and plain JVM unit tests (no android.jar org.json stub quirks).
 */
public final class SimpleJson {
    private SimpleJson() { }

    private static final int MAX_DEPTH = 16;

    public static final class ParseException extends Exception {
        public ParseException(String message) {
            super(message);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) throws ParseException {
        Object value = parse(json);
        if (!(value instanceof Map)) throw new ParseException("Expected JSON object");
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> parseArray(String json) throws ParseException {
        Object value = parse(json);
        if (!(value instanceof List)) throw new ParseException("Expected JSON array");
        return (List<Object>) value;
    }

    public static Object parse(String json) throws ParseException {
        if (json == null) throw new ParseException("Null JSON");
        Parser parser = new Parser(json);
        Object value = parser.parseValue(0);
        parser.skipWhitespace();
        if (parser.pos != parser.len) throw new ParseException("Trailing characters at " + parser.pos);
        return value;
    }

    public static String stringify(Object value) {
        return stringify(value, false);
    }

    public static String stringify(Object value, boolean pretty) {
        StringBuilder sb = new StringBuilder();
        writeValue(sb, value, pretty, 0);
        return sb.toString();
    }

    private static void writeValue(StringBuilder sb, Object value, boolean pretty, int depth) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof Boolean) {
            sb.append(((Boolean) value) ? "true" : "false");
        } else if (value instanceof Number) {
            if (value instanceof Double || value instanceof Float) {
                double d = ((Number) value).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) sb.append("null");
                else sb.append(value.toString());
            } else {
                sb.append(value.toString());
            }
        } else if (value instanceof String) {
            writeString(sb, (String) value);
        } else if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            if (map.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!(entry.getKey() instanceof String)) continue;
                if (!first) sb.append(',');
                first = false;
                if (pretty) indent(sb, depth + 1);
                writeString(sb, (String) entry.getKey());
                sb.append(pretty ? ": " : ":");
                writeValue(sb, entry.getValue(), pretty, depth + 1);
            }
            if (pretty) indent(sb, depth);
            sb.append('}');
        } else if (value instanceof Iterable) {
            sb.append('[');
            boolean first = true;
            for (Object elem : (Iterable<?>) value) {
                if (!first) sb.append(',');
                first = false;
                if (pretty) indent(sb, depth + 1);
                writeValue(sb, elem, pretty, depth + 1);
            }
            if (!first && pretty) indent(sb, depth);
            sb.append(']');
        } else {
            writeString(sb, value.toString());
        }
    }

    private static void indent(StringBuilder sb, int depth) {
        sb.append('\n');
        for (int i = 0; i < depth; i++) sb.append("  ");
    }

    private static void writeString(StringBuilder sb, String s) {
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
                        sb.append(String.format(java.util.Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    private static final class Parser {
        final String src;
        final int len;
        int pos;

        Parser(String src) {
            this.src = src;
            this.len = src.length();
        }

        void skipWhitespace() {
            while (pos < len) {
                char c = src.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') pos++;
                else break;
            }
        }

        Object parseValue(int depth) throws ParseException {
            if (depth > MAX_DEPTH) throw new ParseException("Max nesting depth exceeded");
            skipWhitespace();
            if (pos >= len) throw new ParseException("Unexpected end of input");
            char c = src.charAt(pos);
            if (c == '{') return parseObject(depth + 1);
            if (c == '[') return parseArray(depth + 1);
            if (c == '"') return parseString();
            if (c == 't') return parseLiteral("true", Boolean.TRUE);
            if (c == 'f') return parseLiteral("false", Boolean.FALSE);
            if (c == 'n') return parseLiteral("null", null);
            if (c == '-' || (c >= '0' && c <= '9')) return parseNumber();
            throw new ParseException("Unexpected char '" + c + "' at " + pos);
        }

        Map<String, Object> parseObject(int depth) throws ParseException {
            pos++; // '{'
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (pos < len && src.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                if (pos >= len || src.charAt(pos) != '"') throw new ParseException("Expected string key at " + pos);
                String key = parseString();
                skipWhitespace();
                if (pos >= len || src.charAt(pos) != ':') throw new ParseException("Expected ':' at " + pos);
                pos++;
                Object val = parseValue(depth);
                map.put(key, val);
                skipWhitespace();
                if (pos >= len) throw new ParseException("Unterminated object");
                char sep = src.charAt(pos++);
                if (sep == '}') return map;
                if (sep != ',') throw new ParseException("Expected ',' or '}' at " + (pos - 1));
            }
        }

        List<Object> parseArray(int depth) throws ParseException {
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
                if (pos >= len) throw new ParseException("Unterminated array");
                char sep = src.charAt(pos++);
                if (sep == ']') return list;
                if (sep != ',') throw new ParseException("Expected ',' or ']' at " + (pos - 1));
            }
        }

        String parseString() throws ParseException {
            pos++; // opening '"'
            StringBuilder sb = new StringBuilder();
            while (pos < len) {
                char c = src.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c < 0x20) throw new ParseException("Unescaped control char in string");
                if (c == '\\') {
                    if (pos >= len) throw new ParseException("Unterminated escape");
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
                            if (pos + 4 > len) throw new ParseException("Short unicode escape");
                            String hex = src.substring(pos, pos + 4);
                            pos += 4;
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException e) {
                                throw new ParseException("Invalid unicode escape \\u" + hex);
                            }
                            break;
                        default:
                            throw new ParseException("Invalid escape \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new ParseException("Unterminated string");
        }

        Object parseLiteral(String expected, Object value) throws ParseException {
            if (src.startsWith(expected, pos)) {
                pos += expected.length();
                return value;
            }
            throw new ParseException("Invalid literal at " + pos);
        }

        Number parseNumber() throws ParseException {
            int start = pos;
            if (src.charAt(pos) == '-') pos++;
            if (pos >= len) throw new ParseException("Invalid number");
            if (src.charAt(pos) == '0') {
                pos++;
            } else if (src.charAt(pos) >= '1' && src.charAt(pos) <= '9') {
                while (pos < len && src.charAt(pos) >= '0' && src.charAt(pos) <= '9') pos++;
            } else {
                throw new ParseException("Invalid number at " + pos);
            }
            boolean floating = false;
            if (pos < len && src.charAt(pos) == '.') {
                floating = true;
                pos++;
                if (pos >= len || src.charAt(pos) < '0' || src.charAt(pos) > '9') {
                    throw new ParseException("Invalid decimal at " + pos);
                }
                while (pos < len && src.charAt(pos) >= '0' && src.charAt(pos) <= '9') pos++;
            }
            if (pos < len && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
                floating = true;
                pos++;
                if (pos < len && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) pos++;
                if (pos >= len || src.charAt(pos) < '0' || src.charAt(pos) > '9') {
                    throw new ParseException("Invalid exponent at " + pos);
                }
                while (pos < len && src.charAt(pos) >= '0' && src.charAt(pos) <= '9') pos++;
            }
            String token = src.substring(start, pos);
            try {
                if (floating) return Double.valueOf(token);
                return Long.valueOf(token);
            } catch (NumberFormatException e) {
                throw new ParseException("Number out of range: " + token);
            }
        }
    }
}
