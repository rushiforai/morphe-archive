package dev.jason.gboardpatches.extension.toprowswipe;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shared persistent key-value storage codec and quota-enforced session for QuickJS scripts. */
public final class GboardTopRowSwipeStorage {
    public static final int DEFAULT_LIMIT_BYTES = 64 * 1024;
    public static final int MIN_LIMIT_BYTES = 4 * 1024;
    public static final int MAX_LIMIT_BYTES = 1024 * 1024;
    public static final int MAX_KEY_COUNT = 256;
    public static final int MAX_KEY_UTF8_BYTES = 128;

    private GboardTopRowSwipeStorage() {}

    public static int sanitizeLimitBytes(int limitBytes) {
        return Math.max(MIN_LIMIT_BYTES, Math.min(limitBytes, MAX_LIMIT_BYTES));
    }

    public static LinkedHashMap<String, String> parseJson(String json) {
        if (json == null || json.trim().isEmpty()) return new LinkedHashMap<>();
        try { return parseJsonStrict(json); } catch (RuntimeException ignored) { return new LinkedHashMap<>(); }
    }

    public static LinkedHashMap<String, String> parseJsonStrict(String json) {
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) return result;
        Object parsed = new SimpleJsonParser(json).parse();
        if (!(parsed instanceof Map<?, ?> map)) throw new IllegalArgumentException("Storage JSON root must be an object");
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (entry.getKey() instanceof String key && !key.isEmpty()
                    && key.getBytes(StandardCharsets.UTF_8).length <= MAX_KEY_UTF8_BYTES
                    && entry.getValue() instanceof String value) {
                result.put(key, value);
                if (result.size() >= MAX_KEY_COUNT) break;
            }
        }
        return result;
    }

    public static String serializeJson(Map<String, String> entries) {
        if (entries == null || entries.isEmpty()) return "{}";
        StringBuilder b = new StringBuilder().append('{');
        boolean first = true;
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isEmpty()) continue;
            if (!first) b.append(',');
            first = false;
            b.append('"'); appendEscapedJson(b, key); b.append("\":\""); appendEscapedJson(b, entry.getValue()); b.append('"');
        }
        return b.append('}').toString();
    }

    public static int measureUsedBytes(Map<String, String> entries) {
        return (entries == null || entries.isEmpty()) ? 0 : serializeJson(entries).getBytes(StandardCharsets.UTF_8).length;
    }

    public static int measureUsedBytes(String json) { return measureUsedBytes(parseJson(json)); }

    public enum EditResult { SAVED, INVALID_KEY, DUPLICATE_KEY, OVER_LIMIT }

    public static EditResult editEntry(LinkedHashMap<String, String> entries, String originalKey,
            String newKey, String newValue, int limitBytes) {
        if (entries == null) return EditResult.INVALID_KEY;
        String key = newKey != null ? newKey : "";
        if (key.isEmpty() || key.getBytes(StandardCharsets.UTF_8).length > MAX_KEY_UTF8_BYTES) return EditResult.INVALID_KEY;
        if (!key.equals(originalKey) && entries.containsKey(key)) return EditResult.DUPLICATE_KEY;
        String value = newValue != null ? newValue : "";
        LinkedHashMap<String, String> edited = new LinkedHashMap<>();
        boolean placed = false;
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            if (entry.getKey().equals(originalKey)) { edited.put(key, value); placed = true; }
            else edited.put(entry.getKey(), entry.getValue());
        }
        if (!placed) {
            if (edited.size() >= MAX_KEY_COUNT) return EditResult.OVER_LIMIT;
            edited.put(key, value);
        }
        if (measureUsedBytes(edited) > sanitizeLimitBytes(limitBytes)) return EditResult.OVER_LIMIT;
        entries.clear();
        entries.putAll(edited);
        return EditResult.SAVED;
    }

    public static String escapeJson(String value) {
        if (value == null || value.isEmpty()) return "";
        StringBuilder b = new StringBuilder(value.length());
        appendEscapedJson(b, value);
        return b.toString();
    }

    public static void appendEscapedJson(StringBuilder b, String value) {
        if (value == null || value.isEmpty()) return;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\b' -> b.append("\\b");
                case '\f' -> b.append("\\f");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (ch < 0x20 || ch == '\u2028' || ch == '\u2029') {
                        b.append("\\u");
                        String hex = Integer.toHexString(ch);
                        for (int pad = hex.length(); pad < 4; pad++) b.append('0');
                        b.append(hex);
                    } else b.append(ch);
                }
            }
        }
    }

    public static final class Session {
        private final LinkedHashMap<String, String> entries;
        private final int limitBytes;
        private boolean dirty;

        public Session(String initialJson, int limitBytes) {
            this.entries = parseJson(initialJson);
            this.limitBytes = sanitizeLimitBytes(limitBytes);
        }

        public synchronized String get(String key) { validateKeyForRead(key); return entries.get(key); }

        public synchronized void set(String key, String value) {
            validateKeyForWrite(key);
            String safeValue = value != null ? value : "";
            boolean existed = entries.containsKey(key);
            if (!existed && entries.size() >= MAX_KEY_COUNT) {
                throw new IllegalStateException("Storage key limit exceeded (max " + MAX_KEY_COUNT + " keys)");
            }
            String previous = entries.put(key, safeValue);
            int candidateBytes = measureUsedBytes(entries);
            if (candidateBytes > limitBytes) {
                if (existed) entries.put(key, previous); else entries.remove(key);
                throw new IllegalStateException("Storage quota exceeded (" + candidateBytes + " / " + limitBytes + " bytes)");
            }
            dirty = true;
        }

        public synchronized boolean remove(String key) {
            validateKeyForRead(key);
            if (entries.remove(key) != null) { dirty = true; return true; }
            return false;
        }

        public synchronized void clear() { if (!entries.isEmpty()) { entries.clear(); dirty = true; } }
        public synchronized String[] keys() { return entries.keySet().toArray(new String[0]); }
        public synchronized int usedBytes() { return measureUsedBytes(entries); }
        public int limitBytes() { return limitBytes; }
        public synchronized int count() { return entries.size(); }
        public synchronized boolean isDirty() { return dirty; }
        public synchronized String toJson() { return serializeJson(entries); }
        public synchronized Map<String, String> snapshot() { return Collections.unmodifiableMap(new LinkedHashMap<>(entries)); }

        private static void validateKeyForRead(String key) {
            if (key == null || key.isEmpty()) throw new IllegalArgumentException("Storage key must not be empty");
        }

        private static void validateKeyForWrite(String key) {
            validateKeyForRead(key);
            if (key.getBytes(StandardCharsets.UTF_8).length > MAX_KEY_UTF8_BYTES) {
                throw new IllegalArgumentException("Storage key exceeds " + MAX_KEY_UTF8_BYTES + " UTF-8 bytes");
            }
        }
    }

    static final class SimpleJsonParser {
        private final String text;
        private final boolean strict;
        private final int maxDepth;
        private int position, depth;

        SimpleJsonParser(String text) { this(text, false); }
        SimpleJsonParser(String text, boolean strict) {
            this.text = text != null ? text : "";
            this.strict = strict;
            this.maxDepth = strict ? 64 : 32;
        }

        Object parse() {
            Object value = parseValue();
            skipWhitespace();
            if (position != text.length()) throw error("Unexpected trailing JSON content.");
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (position >= text.length()) throw error("Unexpected end of JSON.");
            char ch = text.charAt(position);
            if (ch == '{') return parseObject();
            if (ch == '[') return parseArray();
            if (ch == '"') return parseString();
            if (ch == '-' || isDigit(ch)) return parseNumber();
            if (consumeLiteral("true")) return Boolean.TRUE;
            if (consumeLiteral("false")) return Boolean.FALSE;
            if (consumeLiteral("null")) return null;
            throw error("Unexpected JSON token.");
        }

        private Map<String, Object> parseObject() {
            enterNesting();
            try {
                expect('{');
                LinkedHashMap<String, Object> map = new LinkedHashMap<>();
                skipWhitespace();
                if (consume('}')) return map;
                while (true) {
                    skipWhitespace();
                    if (strict && (position >= text.length() || text.charAt(position) != '"')) {
                        throw error("JSON object keys must be strings.");
                    }
                    String key = parseString();
                    skipWhitespace();
                    expect(':');
                    map.put(key, parseValue());
                    skipWhitespace();
                    if (consume('}')) return map;
                    expect(',');
                }
            } finally { depth--; }
        }

        private List<Object> parseArray() {
            enterNesting();
            try {
                expect('[');
                List<Object> list = new ArrayList<>();
                skipWhitespace();
                if (consume(']')) return list;
                while (true) {
                    list.add(parseValue());
                    skipWhitespace();
                    if (consume(']')) return list;
                    expect(',');
                }
            } finally { depth--; }
        }

        private void enterNesting() { if (++depth > maxDepth) throw error("JSON nesting depth exceeded."); }

        private String parseString() {
            expect('"');
            StringBuilder b = new StringBuilder();
            while (position < text.length()) {
                char ch = text.charAt(position++);
                if (ch == '"') return b.toString();
                if (ch != '\\') {
                    if (strict && ch < 0x20) throw error("Unescaped control character in JSON string.");
                    b.append(ch);
                    continue;
                }
                if (position >= text.length()) throw error("Unterminated escape.");
                char esc = text.charAt(position++);
                switch (esc) {
                    case '"', '\\', '/' -> b.append(esc);
                    case 'b' -> b.append('\b');
                    case 'f' -> b.append('\f');
                    case 'n' -> b.append('\n');
                    case 'r' -> b.append('\r');
                    case 't' -> b.append('\t');
                    case 'u' -> b.append(parseUnicodeEscape());
                    default -> throw error("Invalid escape.");
                }
            }
            throw error("Unterminated string.");
        }

        private char parseUnicodeEscape() {
            if (position + 4 > text.length()) throw error("Incomplete unicode escape.");
            int code = 0;
            for (int h = 0; h < 4; h++) {
                int d = Character.digit(text.charAt(position++), 16);
                if (d < 0) throw error("Invalid unicode escape.");
                code = (code << 4) | d;
            }
            return (char) code;
        }

        private Number parseNumber() {
            int start = position;
            boolean floating = false;
            if (strict) {
                consume('-');
                if (!consume('0')) { consumeDigits("Invalid JSON number."); }
                if (consume('.')) { floating = true; consumeDigits("Invalid JSON number fraction."); }
                if (position < text.length() && (text.charAt(position) == 'e' || text.charAt(position) == 'E')) {
                    floating = true;
                    position++;
                    if (position < text.length() && (text.charAt(position) == '+' || text.charAt(position) == '-')) position++;
                    consumeDigits("Invalid JSON number exponent.");
                }
            } else {
                consume('-');
                while (position < text.length()) {
                    char ch = text.charAt(position);
                    if (isDigit(ch) || ch == '.' || ch == 'e' || ch == 'E' || ch == '+' || ch == '-') position++;
                    else break;
                }
            }
            String token = text.substring(start, position);
            floating = floating || token.indexOf('.') >= 0 || token.indexOf('e') >= 0 || token.indexOf('E') >= 0;
            try { if (floating) return Double.valueOf(token); return Long.valueOf(token); }
            catch (NumberFormatException ignored) { throw error("Invalid JSON number."); }
        }

        private void consumeDigits(String msg) {
            if (position >= text.length() || !isDigit(text.charAt(position))) throw error(msg);
            while (position < text.length() && isDigit(text.charAt(position))) position++;
        }

        private void skipWhitespace() {
            while (position < text.length()) {
                char ch = text.charAt(position);
                if (ch == ' ' || ch == '\n' || ch == '\r' || ch == '\t') position++;
                else break;
            }
        }

        private boolean consume(char expected) {
            if (position < text.length() && text.charAt(position) == expected) { position++; return true; }
            return false;
        }

        private boolean consumeLiteral(String literal) {
            if (text.startsWith(literal, position)) { position += literal.length(); return true; }
            return false;
        }

        private void expect(char expected) { if (!consume(expected)) throw error("Expected '" + expected + "'."); }
        private IllegalArgumentException error(String msg) { return new IllegalArgumentException(strict ? msg + " Position: " + position : msg); }
        private static boolean isDigit(char ch) { return ch >= '0' && ch <= '9'; }
    }
}
