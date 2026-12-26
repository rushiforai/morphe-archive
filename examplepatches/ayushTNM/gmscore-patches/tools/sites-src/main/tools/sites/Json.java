package tools.sites;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A strict reader for the ledger's JSON subset: objects, arrays, strings and nonnegative integers. It refuses
 * malformed UTF-8, duplicate keys, `null`, booleans, fractions, exponents, leading zeros and trailing data.
 */
final class Json {
    private final String text;
    private int at;

    private Json(String text) {
        this.text = text;
    }

    /** Parses [bytes]; a syntax the ledger does not use fails. */
    static Object parse(byte[] bytes) {
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new Ledger.Invalid("json", "malformed UTF-8");
        }
        if (text.startsWith("﻿")) throw new Ledger.Invalid("json", "byte order mark");
        Json json = new Json(text);
        json.space();
        Object value = json.value();
        json.space();
        if (json.at != text.length()) throw new Ledger.Invalid("json", "trailing data at " + json.at);
        return value;
    }

    private Object value() {
        if (at >= text.length()) throw fail("end of input");
        char c = text.charAt(at);
        if (c == '{') return object();
        if (c == '[') return array();
        if (c == '"') return string();
        if (c >= '0' && c <= '9') return number();
        throw fail("unsupported value");
    }

    private Map<String, Object> object() {
        at++;
        Map<String, Object> out = new LinkedHashMap<>();
        space();
        if (peek('}')) {
            at++;
            return Collections.unmodifiableMap(out);
        }
        while (true) {
            space();
            if (!peek('"')) throw fail("expected key");
            String key = string();
            space();
            expect(':');
            space();
            Object value = value();
            if (out.putIfAbsent(key, value) != null) throw new Ledger.Invalid("json", "duplicate key " + key);
            space();
            if (peek(',')) {
                at++;
                continue;
            }
            expect('}');
            return Collections.unmodifiableMap(out);
        }
    }

    private List<Object> array() {
        at++;
        List<Object> out = new ArrayList<>();
        space();
        if (peek(']')) {
            at++;
            return Collections.unmodifiableList(out);
        }
        while (true) {
            space();
            out.add(value());
            space();
            if (peek(',')) {
                at++;
                continue;
            }
            expect(']');
            return Collections.unmodifiableList(out);
        }
    }

    private String string() {
        expect('"');
        StringBuilder out = new StringBuilder();
        while (true) {
            if (at >= text.length()) throw fail("unterminated string");
            char c = text.charAt(at++);
            if (c == '"') return out.toString();
            if (c < 0x20) throw fail("control character in string");
            if (c != '\\') {
                out.append(c);
                continue;
            }
            if (at >= text.length()) throw fail("unterminated escape");
            char e = text.charAt(at++);
            switch (e) {
                case '"' -> out.append('"');
                case '\\' -> out.append('\\');
                case '/' -> out.append('/');
                case 'b' -> out.append('\b');
                case 'f' -> out.append('\f');
                case 'n' -> out.append('\n');
                case 'r' -> out.append('\r');
                case 't' -> out.append('\t');
                case 'u' -> {
                    if (at + 4 > text.length()) throw fail("short unicode escape");
                    String hex = text.substring(at, at + 4);
                    if (!hex.matches("[0-9a-fA-F]{4}")) throw fail("bad unicode escape");
                    out.append((char) Integer.parseInt(hex, 16));
                    at += 4;
                }
                default -> throw fail("bad escape");
            }
        }
    }

    private Long number() {
        int start = at;
        while (at < text.length() && text.charAt(at) >= '0' && text.charAt(at) <= '9') at++;
        String digits = text.substring(start, at);
        if (digits.length() > 1 && digits.startsWith("0")) throw fail("leading zero");
        if (at < text.length() && (text.charAt(at) == '.' || text.charAt(at) == 'e' || text.charAt(at) == 'E')) throw fail("non-integer number");
        if (digits.length() > 9) throw fail("number too large");
        return Long.parseLong(digits);
    }

    private void space() {
        while (at < text.length()) {
            char c = text.charAt(at);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') at++;
            else return;
        }
    }

    private boolean peek(char c) {
        return at < text.length() && text.charAt(at) == c;
    }

    private void expect(char c) {
        if (!peek(c)) throw fail("expected '" + c + "'");
        at++;
    }

    private Ledger.Invalid fail(String what) {
        return new Ledger.Invalid("json", what + " at " + at);
    }

    /** Writes [value] as a JSON string literal with only the escapes the reader requires. */
    static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }
}
