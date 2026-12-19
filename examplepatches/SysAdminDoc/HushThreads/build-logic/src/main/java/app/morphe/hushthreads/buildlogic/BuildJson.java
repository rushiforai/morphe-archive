/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import java.util.Iterator;
import java.util.Map;

import org.gradle.api.GradleException;

/**
 * The JSON the release SBOM and the build classpath inventory are written in: maps and lists in the
 * order they were built, two spaces a level, ASCII only. Strings, numbers, booleans, null, maps and
 * anything iterable; nothing else.
 */
public final class BuildJson {
    private BuildJson() {
    }

    /** [text] as a JSON string, every character outside printable ASCII escaped. */
    public static String quote(String text) {
        StringBuilder out = new StringBuilder(text.length() + 2).append('"');
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\\') {
                out.append("\\\\");
            } else if (ch == '"') {
                out.append("\\\"");
            } else if (ch == '\n') {
                out.append("\\n");
            } else if (ch < 0x20 || ch > 0x7e) {
                out.append(String.format("\\u%04x", (int) ch));
            } else {
                out.append(ch);
            }
        }
        return out.append('"').toString();
    }

    public static String write(Object value) {
        return write(value, "");
    }

    /** [value] as JSON, its nested lines indented two spaces past [indent]. */
    public static String write(Object value, String indent) {
        String inner = indent + "  ";
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return quote((String) value);
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            if (map.isEmpty()) {
                return "{}";
            }
            StringBuilder out = new StringBuilder("{\n");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    out.append(",\n");
                }
                first = false;
                out.append(inner).append(quote(String.valueOf(entry.getKey()))).append(": ").append(write(entry.getValue(), inner));
            }
            return out.append('\n').append(indent).append('}').toString();
        }
        if (value instanceof Iterable) {
            Iterator<?> items = ((Iterable<?>) value).iterator();
            if (!items.hasNext()) {
                return "[]";
            }
            StringBuilder out = new StringBuilder("[\n");
            boolean first = true;
            while (items.hasNext()) {
                if (!first) {
                    out.append(",\n");
                }
                first = false;
                out.append(inner).append(write(items.next(), inner));
            }
            return out.append('\n').append(indent).append(']').toString();
        }
        throw new GradleException("JSON can't hold a " + value.getClass().getSimpleName() + ".");
    }
}
