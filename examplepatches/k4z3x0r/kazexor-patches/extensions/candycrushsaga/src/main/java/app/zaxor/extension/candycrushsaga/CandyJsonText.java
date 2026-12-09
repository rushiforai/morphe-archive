/*
 * Copyright (C) 2026 hxreborn & KazeXor Contributors
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional term under GPLv3 Section 7(b): Preserve credit to hxreborn
 * (https://github.com/hxreborn/morphe-patches) in Appropriate Legal Notices.
 */
package app.zaxor.extension.candycrushsaga;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class CandyJsonText {

    private static final int MAX_DEPTH = 64;
    private static final int MAX_NODES = 100000;
    private static final int SHALLOW_FIELDS_DEPTH = 2;
    private static final int UNICODE_ESCAPE_DIGITS = 4;
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");

    final String text;
    final int start;
    int end;
    final Map<String, CandyJsonText> fields = new LinkedHashMap<>();
    final List<CandyJsonText> values = new ArrayList<>();

    private CandyJsonText(String text, int start) {
        this.text = text;
        this.start = start;
    }

    static CandyJsonText parse(String text) throws JSONException {
        return parse(text, MAX_DEPTH);
    }

    static CandyJsonText parseShallow(String text) throws JSONException {
        return parse(text, SHALLOW_FIELDS_DEPTH);
    }

    static CandyJsonText expand(CandyJsonText value) throws JSONException {
        CandyJsonText expanded = read(value.text, value.start, 0, new int[]{MAX_NODES}, MAX_DEPTH);
        if (expanded.end != value.end) throw new JSONException("JSON span rejected");
        return expanded;
    }

    private static CandyJsonText parse(String text, int expandedDepth) throws JSONException {
        CandyJsonText root = read(text, whitespace(text, 0), 0, new int[]{MAX_NODES}, expandedDepth);
        if (whitespace(text, root.end) != text.length()) throw new JSONException("Trailing JSON data");
        return root;
    }

    String raw() { return this.text.substring(this.start, this.end); }

    String string() throws JSONException {
        if (this.text.charAt(this.start) != '"') throw new JSONException("JSON string expected");
        return new JSONArray("[" + raw() + "]").getString(0);
    }

    private static int whitespace(String text, int pos) {
        while (pos < text.length() && " \t\r\n".indexOf(text.charAt(pos)) >= 0) pos++;
        return pos;
    }

    private static CandyJsonText read(String text, int start, int depth, int[] rem, int expandedDepth) throws JSONException {
        if (depth >= MAX_DEPTH || start >= text.length() || rem[0]-- <= 0) throw new JSONException("JSON bounds rejected");
        CandyJsonText node = new CandyJsonText(text, start);
        if (depth == expandedDepth) {
            node.end = skip(text, start, depth);
            return node;
        }
        char first = text.charAt(start);
        if (first == '"') {
            node.end = stringEnd(text, start);
            return node;
        }
        int pos = start + 1;
        if (first == '{' || first == '[') {
            char close = (first == '{') ? '}' : ']';
            pos = whitespace(text, pos);
            if (pos < text.length() && text.charAt(pos) == close) {
                node.end = pos + 1;
                return node;
            }
            while (pos < text.length()) {
                String key = null;
                if (first == '{') {
                    if (text.charAt(pos) != '"') throw new JSONException("JSON key rejected");
                    CandyJsonText name = read(text, pos, depth + 1, rem, expandedDepth);
                    key = name.string();
                    pos = whitespace(text, name.end);
                    if (pos >= text.length() || text.charAt(pos++) != ':') throw new JSONException("JSON separator rejected");
                    pos = whitespace(text, pos);
                }
                CandyJsonText value = read(text, pos, depth + 1, rem, expandedDepth);
                node.values.add(value);
                if (key != null && node.fields.put(key, value) != null) throw new JSONException("Duplicate JSON key");
                pos = whitespace(text, value.end);
                if (pos >= text.length()) break;
                char sep = text.charAt(pos++);
                if (sep == close) {
                    node.end = pos;
                    return node;
                }
                if (sep != ',') throw new JSONException("JSON separator rejected");
                pos = whitespace(text, pos);
            }
            throw new JSONException("Unterminated JSON collection");
        }
        node.end = literalEnd(text, start);
        return node;
    }

    private static int skip(String text, int start, int depth) throws JSONException {
        if (depth >= MAX_DEPTH || start >= text.length()) throw new JSONException("JSON bounds rejected");
        char first = text.charAt(start);
        if (first == '"') return stringEnd(text, start);
        if (first != '{' && first != '[') return literalEnd(text, start);
        char close = (first == '{') ? '}' : ']';
        int pos = whitespace(text, start + 1);
        if (pos < text.length() && text.charAt(pos) == close) return pos + 1;
        while (pos < text.length()) {
            if (first == '{') {
                if (text.charAt(pos) != '"') throw new JSONException("JSON key rejected");
                pos = whitespace(text, stringEnd(text, pos));
                if (pos >= text.length() || text.charAt(pos++) != ':') throw new JSONException("JSON separator rejected");
                pos = whitespace(text, pos);
            }
            pos = whitespace(text, skip(text, pos, depth + 1));
            if (pos >= text.length()) break;
            char sep = text.charAt(pos++);
            if (sep == close) return pos;
            if (sep != ',') throw new JSONException("JSON separator rejected");
            pos = whitespace(text, pos);
        }
        throw new JSONException("Unterminated JSON collection");
    }

    private static int stringEnd(String text, int start) throws JSONException {
        int pos = start + 1;
        while (pos < text.length()) {
            char cur = text.charAt(pos++);
            if (cur == '"') return pos;
            if (cur < ' ') throw new JSONException("JSON string rejected");
            if (cur != '\\') continue;
            if (pos >= text.length()) break;
            char esc = text.charAt(pos++);
            if (esc == 'u') {
                if (UNICODE_ESCAPE_DIGITS > text.length() - pos) throw new JSONException("JSON unicode escape rejected");
                for (int i = 0; i < UNICODE_ESCAPE_DIGITS; i++) {
                    if ("0123456789abcdefABCDEF".indexOf(text.charAt(pos++)) < 0) throw new JSONException("JSON unicode escape rejected");
                }
            } else if (esc != '"' && esc != '\\' && esc != '/' && "bfnrt".indexOf(esc) < 0) {
                throw new JSONException("JSON escape rejected");
            }
        }
        throw new JSONException("Unterminated JSON string");
    }

    private static int literalEnd(String text, int start) throws JSONException {
        int pos = start;
        while (pos < text.length() && ",]} \t\r\n".indexOf(text.charAt(pos)) < 0) pos++;
        String lit = text.substring(start, pos);
        if (!"null".equals(lit) && !"true".equals(lit) && !"false".equals(lit) && !NUMBER.matcher(lit).matches()) {
            throw new JSONException("JSON literal rejected");
        }
        return pos;
    }
}
