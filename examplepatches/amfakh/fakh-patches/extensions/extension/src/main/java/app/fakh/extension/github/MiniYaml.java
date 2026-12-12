/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the part of YAML that issue forms use: nested maps and lists by indentation, plain and quoted scalars, inline
 * lists such as {@code [bug, help]}, and block scalars ({@code |} and {@code >}). Every scalar is a string; anchors,
 * tags and flow maps are not supported. The result is made of {@link Map}, {@link List} and {@link String}.
 */
final class MiniYaml {
    private final List<String> lines = new ArrayList<>();
    private int pos;

    private MiniYaml(String text) {
        for (String line : text.replace("\r\n", "\n").replace('\t', ' ').split("\n", -1)) lines.add(line);
    }

    /**
     * Parses a document.
     *
     * @param text The YAML text.
     * @return A map, a list or a string, or null for an empty document.
     */
    static Object parse(String text) {
        MiniYaml yaml = new MiniYaml(text);
        yaml.skipBlank();
        return yaml.pos >= yaml.lines.size() ? null : yaml.block(indent(yaml.lines.get(yaml.pos)));
    }

    private static int indent(String line) {
        int count = 0;
        while (count < line.length() && line.charAt(count) == ' ') count++;
        return count;
    }

    private static boolean blank(String line) {
        String trimmed = line.trim();
        return trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.equals("---");
    }

    private void skipBlank() {
        while (pos < lines.size() && blank(lines.get(pos))) pos++;
    }

    private static boolean isItem(String line) {
        String trimmed = line.trim();
        return trimmed.equals("-") || trimmed.startsWith("- ");
    }

    /** The map or list that starts at the current line, indented by {@code indent}. */
    private Object block(int indent) {
        return isItem(lines.get(pos)) ? list(indent) : map(indent);
    }

    private List<Object> list(int indent) {
        List<Object> items = new ArrayList<>();
        while (true) {
            skipBlank();
            if (pos >= lines.size() || indent(lines.get(pos)) != indent || !isItem(lines.get(pos))) break;
            String rest = lines.get(pos).substring(indent + 1);
            int inner = indent + 1 + indent(rest);
            String content = rest.trim();
            if (content.isEmpty()) {
                pos++;
                skipBlank();
                items.add(pos < lines.size() && indent(lines.get(pos)) > indent ? block(indent(lines.get(pos))) : "");
            } else if (isKey(content)) {
                // The item is a map whose first entry sits on the dash's line: read it as if indented.
                lines.set(pos, " ".repeat(inner) + content);
                items.add(map(inner));
            } else {
                pos++;
                items.add(scalar(continued(content, indent)));
            }
        }
        return items;
    }

    private Map<String, Object> map(int indent) {
        Map<String, Object> entries = new LinkedHashMap<>();
        while (true) {
            skipBlank();
            if (pos >= lines.size() || indent(lines.get(pos)) != indent || isItem(lines.get(pos))) break;
            String content = lines.get(pos).trim();
            int colon = keyEnd(content);
            if (colon < 0) {
                pos++;
                continue;
            }
            String key = unquote(content.substring(0, colon).trim());
            String value = stripComment(content.substring(colon + 1).trim());
            pos++;
            if (value.isEmpty()) {
                skipBlank();
                if (pos < lines.size() && (indent(lines.get(pos)) > indent
                        || indent(lines.get(pos)) == indent && isItem(lines.get(pos)))) {
                    entries.put(key, block(indent(lines.get(pos))));
                } else {
                    entries.put(key, "");
                }
            } else if (value.charAt(0) == '|' || value.charAt(0) == '>') {
                entries.put(key, blockScalar(indent, value));
            } else {
                entries.put(key, scalar(continued(value, indent)));
            }
        }
        return entries;
    }

    /** Joins the lines that continue a scalar, which are indented deeper than its key or dash, with spaces. */
    private String continued(String first, int indent) {
        StringBuilder text = new StringBuilder(first);
        while (pos < lines.size() && !lines.get(pos).trim().isEmpty() && indent(lines.get(pos)) > indent
                && !blank(lines.get(pos))) {
            text.append(' ').append(stripComment(lines.get(pos).trim()));
            pos++;
        }
        return text.toString();
    }

    /** The lines under a {@code |} or {@code >} header, which are indented deeper than the key. */
    private String blockScalar(int indent, String header) {
        List<String> body = new ArrayList<>();
        int base = -1;
        while (pos < lines.size()) {
            String line = lines.get(pos);
            if (line.trim().isEmpty()) {
                body.add("");
                pos++;
                continue;
            }
            int depth = indent(line);
            if (depth <= indent) break;
            if (base < 0) base = depth;
            body.add(line.substring(Math.min(base, depth)));
            pos++;
        }
        while (!body.isEmpty() && body.get(body.size() - 1).isEmpty()) body.remove(body.size() - 1);
        StringBuilder text = new StringBuilder();
        boolean fold = header.charAt(0) == '>';
        for (int i = 0; i < body.size(); i++) {
            String line = body.get(i);
            if (i > 0) {
                boolean paragraph = line.isEmpty() || body.get(i - 1).isEmpty();
                text.append(fold && !paragraph ? " " : "\n");
            }
            text.append(line);
        }
        return text.toString();
    }

    /** The index of the colon that ends a key, or -1 when the text is not a {@code key: value} entry. */
    private static int keyEnd(String text) {
        char quote = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '"' || c == '\'') {
                if (i == 0) quote = c;
            } else if (c == ':' && (i + 1 == text.length() || text.charAt(i + 1) == ' ')) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isKey(String text) {
        return keyEnd(text) > 0 && text.charAt(0) != '[' && text.charAt(0) != '{';
    }

    private static Object scalar(String text) {
        String value = stripComment(text);
        if (value.startsWith("[") && value.endsWith("]")) {
            List<Object> items = new ArrayList<>();
            for (String part : splitFlow(value.substring(1, value.length() - 1))) items.add(unquote(part.trim()));
            return items;
        }
        return unquote(value);
    }

    /** Splits the inside of an inline list at the commas that are not in quotes. */
    private static List<String> splitFlow(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        char quote = 0;
        for (char c : text.toCharArray()) {
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == ',') {
                parts.add(current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        if (current.toString().trim().length() > 0) parts.add(current.toString());
        return parts;
    }

    /** Removes a trailing {@code # comment} that is outside quotes. */
    private static String stripComment(String text) {
        char quote = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quote != 0) {
                if (c == quote) quote = 0;
            } else if (c == '"' || c == '\'') {
                if (i == 0 || text.charAt(i - 1) == ' ' || text.charAt(i - 1) == '[' || text.charAt(i - 1) == ',') {
                    quote = c;
                }
            } else if (c == '#' && (i == 0 || text.charAt(i - 1) == ' ')) {
                return text.substring(0, i).trim();
            }
        }
        return text.trim();
    }

    private static String unquote(String text) {
        if (text.length() >= 2) {
            char first = text.charAt(0);
            if (first == '"' && text.endsWith("\"")) {
                return text.substring(1, text.length() - 1).replace("\\\"", "\"").replace("\\n", "\n")
                        .replace("\\\\", "\\");
            }
            if (first == '\'' && text.endsWith("'")) return text.substring(1, text.length() - 1).replace("''", "'");
        }
        return text;
    }
}
