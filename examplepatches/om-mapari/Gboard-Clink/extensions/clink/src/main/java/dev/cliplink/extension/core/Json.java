package dev.cliplink.extension.core;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Strict codec for one flat JSON object (RFC 8259 subset).
 *
 * <p>Rules: one object; string keys; values are string, number, true, false, or null; no nesting;
 * no duplicate keys; no trailing data; no control characters inside strings; only the escapes that
 * RFC 8259 defines; surrogate escapes must form valid pairs; input bytes must be valid UTF-8.
 *
 * <p>Parsed values are {@link String}, {@link Long} (integer numbers that fit in a long),
 * {@link Double} (other numbers), {@link Boolean}, or {@link #NULL}.
 */
public final class Json {
    /** Marker for the JSON value null. */
    public static final Object NULL = new Object() {
        @Override
        public String toString() {
            return "null";
        }
    };

    /** Nesting is not allowed, so a small object limit is enough. */
    private static final int MAX_MEMBERS = 64;

    private final String text;
    private int pos;

    private Json(String text) {
        this.text = text;
    }

    /** Parses UTF-8 bytes. A leading byte order mark is an error. */
    public static Map<String, Object> parse(byte[] utf8) throws JsonException {
        String decoded;
        try {
            decoded = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(utf8))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new JsonException("invalid UTF-8");
        }
        return parse(decoded);
    }

    public static Map<String, Object> parse(String text) throws JsonException {
        Json parser = new Json(text);
        Map<String, Object> result = parser.readObject();
        parser.skipWhitespace();
        if (parser.pos != text.length()) {
            throw new JsonException("trailing data");
        }
        return result;
    }

    private Map<String, Object> readObject() throws JsonException {
        skipWhitespace();
        expect('{');
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw new JsonException("object key must be a string");
            }
            String key = readString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            Object value = readValue();
            if (map.containsKey(key)) {
                throw new JsonException("duplicate key");
            }
            if (map.size() >= MAX_MEMBERS) {
                throw new JsonException("too many members");
            }
            map.put(key, value);
            skipWhitespace();
            char c = next();
            if (c == ',') {
                continue;
            }
            if (c == '}') {
                return map;
            }
            throw new JsonException("expected , or }");
        }
    }

    private Object readValue() throws JsonException {
        char c = peek();
        if (c == '"') {
            return readString();
        }
        if (c == '-' || (c >= '0' && c <= '9')) {
            return readNumber();
        }
        if (c == 't') {
            readLiteral("true");
            return Boolean.TRUE;
        }
        if (c == 'f') {
            readLiteral("false");
            return Boolean.FALSE;
        }
        if (c == 'n') {
            readLiteral("null");
            return NULL;
        }
        if (c == '{' || c == '[') {
            throw new JsonException("nesting is not allowed");
        }
        throw new JsonException("unexpected character");
    }

    private void readLiteral(String literal) throws JsonException {
        if (!text.startsWith(literal, pos)) {
            throw new JsonException("bad literal");
        }
        pos += literal.length();
    }

    private Object readNumber() throws JsonException {
        int start = pos;
        if (peek() == '-') {
            pos++;
        }
        char first = peek();
        if (first == '0') {
            pos++;
        } else if (first >= '1' && first <= '9') {
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
            }
        } else {
            throw new JsonException("bad number");
        }
        boolean integer = true;
        if (pos < text.length() && text.charAt(pos) == '.') {
            integer = false;
            pos++;
            int digits = 0;
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
                digits++;
            }
            if (digits == 0) {
                throw new JsonException("bad number");
            }
        }
        if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
            integer = false;
            pos++;
            if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
                pos++;
            }
            int digits = 0;
            while (pos < text.length() && isDigit(text.charAt(pos))) {
                pos++;
                digits++;
            }
            if (digits == 0) {
                throw new JsonException("bad number");
            }
        }
        String literal = text.substring(start, pos);
        if (integer) {
            try {
                return Long.valueOf(Long.parseLong(literal));
            } catch (NumberFormatException e) {
                // Falls through. A too large integer becomes a double.
            }
        }
        try {
            double d = Double.parseDouble(literal);
            if (Double.isInfinite(d) || Double.isNaN(d)) {
                throw new JsonException("number out of range");
            }
            return Double.valueOf(d);
        } catch (NumberFormatException e) {
            throw new JsonException("bad number");
        }
    }

    private String readString() throws JsonException {
        expect('"');
        StringBuilder out = new StringBuilder();
        while (true) {
            if (pos >= text.length()) {
                throw new JsonException("unterminated string");
            }
            char c = text.charAt(pos++);
            if (c == '"') {
                return out.toString();
            }
            if (c < 0x20) {
                throw new JsonException("control character in string");
            }
            if (c != '\\') {
                out.append(c);
                continue;
            }
            if (pos >= text.length()) {
                throw new JsonException("unterminated escape");
            }
            char e = text.charAt(pos++);
            switch (e) {
                case '"':
                    out.append('"');
                    break;
                case '\\':
                    out.append('\\');
                    break;
                case '/':
                    out.append('/');
                    break;
                case 'b':
                    out.append('\b');
                    break;
                case 'f':
                    out.append('\f');
                    break;
                case 'n':
                    out.append('\n');
                    break;
                case 'r':
                    out.append('\r');
                    break;
                case 't':
                    out.append('\t');
                    break;
                case 'u':
                    readUnicodeEscape(out);
                    break;
                default:
                    throw new JsonException("bad escape");
            }
        }
    }

    private void readUnicodeEscape(StringBuilder out) throws JsonException {
        char c = (char) readHex4();
        if (Character.isHighSurrogate(c)) {
            // A high surrogate must be followed by an escaped low surrogate.
            if (pos + 2 > text.length() || text.charAt(pos) != '\\' || text.charAt(pos + 1) != 'u') {
                throw new JsonException("lone surrogate");
            }
            pos += 2;
            char low = (char) readHex4();
            if (!Character.isLowSurrogate(low)) {
                throw new JsonException("lone surrogate");
            }
            out.append(c).append(low);
            return;
        }
        if (Character.isLowSurrogate(c)) {
            throw new JsonException("lone surrogate");
        }
        out.append(c);
    }

    private int readHex4() throws JsonException {
        if (pos + 4 > text.length()) {
            throw new JsonException("bad unicode escape");
        }
        int value = 0;
        for (int i = 0; i < 4; i++) {
            char h = text.charAt(pos + i);
            int digit;
            if (h >= '0' && h <= '9') {
                digit = h - '0';
            } else if (h >= 'a' && h <= 'f') {
                digit = h - 'a' + 10;
            } else if (h >= 'A' && h <= 'F') {
                digit = h - 'A' + 10;
            } else {
                throw new JsonException("bad unicode escape");
            }
            value = (value << 4) | digit;
        }
        pos += 4;
        return value;
    }

    private void skipWhitespace() {
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }

    private char peek() throws JsonException {
        if (pos >= text.length()) {
            throw new JsonException("unexpected end");
        }
        return text.charAt(pos);
    }

    private char next() throws JsonException {
        char c = peek();
        pos++;
        return c;
    }

    private void expect(char expected) throws JsonException {
        if (next() != expected) {
            throw new JsonException("expected " + expected);
        }
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // ---------------------------------------------------------------------------------------
    // Writer
    // ---------------------------------------------------------------------------------------

    /** Builds one flat JSON object. Keys keep the order of the calls. */
    public static final class Writer {
        private final StringBuilder out = new StringBuilder("{");
        private boolean first = true;

        public Writer string(String key, String value) {
            key(key);
            writeString(out, value);
            return this;
        }

        public Writer number(String key, long value) {
            key(key);
            out.append(value);
            return this;
        }

        public Writer bool(String key, boolean value) {
            key(key);
            out.append(value ? "true" : "false");
            return this;
        }

        private void key(String key) {
            if (!first) {
                out.append(',');
            }
            first = false;
            writeString(out, key);
            out.append(':');
        }

        /** Returns the JSON text. */
        public String build() {
            return out.toString() + "}";
        }

        public byte[] buildUtf8() {
            return build().getBytes(StandardCharsets.UTF_8);
        }
    }

    public static Writer writer() {
        return new Writer();
    }

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    static void writeString(StringBuilder out, String value) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                default:
                    if (c < 0x20) {
                        out.append("\\u00").append(HEX[c >> 4]).append(HEX[c & 0x0f]);
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }
}
