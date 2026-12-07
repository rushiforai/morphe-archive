/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Writes a Telegram object (a message, a user, a chat and their full details) as indented JSON,
 * read field by field through reflection (#144). Telegram's build keeps the TL classes and their
 * fields under their schema names, so {@code from_id}, {@code fwd_from} and the rest come out as
 * the API names them.
 *
 * <p>Every TL object opens with {@code "_"}, its class's own name ({@code TL_message}), and its
 * constructor number when the class carries one. Fields follow from the base class down, each
 * class's in name order. Bytes come out in Base64, lists as arrays, and anything that isn't a TL
 * object, a list, a map, text, a number or a flag as its class's name only, so nothing outside
 * Telegram's own data gets walked. An object met again on its own path, or past {@link #MAX_DEPTH},
 * stops there with a note.
 *
 * <p>Unless asked for them, the fields that work as keys come out as {@value #HIDDEN}: an
 * {@code access_hash} or {@code file_reference} (with the ID beside it, any API client can reach that
 * person, chat or file as this account), and a secret chat file's {@code key} and {@code iv} bytes.
 * A pasted or shared dump then holds nothing that opens anything.
 */
final class TlJson {
    private TlJson() {}

    /** How deep the walk goes before it stops with a note. */
    static final int MAX_DEPTH = 24;
    /** The most items written of one list; the rest are counted. */
    static final int MAX_ITEMS = 2000;
    /** The longest byte array written out whole. */
    static final int MAX_BYTES = 4096;

    private static final String TL_PACKAGE = "org.telegram.tgnet.";
    /** TLObject's own fields are Telegram's bookkeeping, not the object's. */
    private static final String TL_BASE = "org.telegram.tgnet.TLObject";
    private static final String INDENT = "  ";
    /** What a key field shows until the dialog's Show box is ticked. */
    static final String HIDDEN = "<hidden>";

    /** The whole object as JSON, two spaces an indent, its key fields hidden. */
    static String of(Object value) {
        return of(value, false);
    }

    /** The whole object as JSON, its key fields written out when [keys] is true. */
    static String of(Object value, boolean keys) {
        StringBuilder out = new StringBuilder();
        new Walk(keys).write(out, value, 0);
        return out.toString();
    }

    /**
     * Several objects under their names, in the order given, as one JSON object: a profile's
     * {@code "user"} and its {@code "full"} details, say. A null object is written as null.
     */
    static String named(Map<String, Object> parts) {
        return named(parts, false);
    }

    /** {@link #named(Map)} with its key fields written out when [keys] is true. */
    static String named(Map<String, Object> parts, boolean keys) {
        StringBuilder out = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> part : parts.entrySet()) {
            out.append(first ? "\n" : ",\n").append(INDENT);
            quote(out, part.getKey());
            out.append(": ");
            new Walk(keys).write(out, part.getValue(), 1);
            first = false;
        }
        return out.append(first ? "}" : "\n}").toString();
    }

    /**
     * Whether a field works as a key: any {@code access_hash} or {@code file_reference},
     * and {@code key} or {@code iv} bytes (a secret chat file's). A {@code key} that's text, like a
     * JSON value's name, is only a name.
     */
    static boolean isKey(String field, Object value) {
        if ("access_hash".equals(field) || "file_reference".equals(field)) return true;
        return value instanceof byte[] && ("key".equals(field) || "iv".equals(field));
    }

    /** Whether the walk opens this object up: a TL object of Telegram's. */
    static boolean isTl(Object value) {
        for (Class<?> type = value.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().startsWith(TL_PACKAGE)) return true;
        }
        return false;
    }

    /** One walk: whether key fields are written, and the objects on the current path. */
    private static final class Walk {
        private final boolean keys;
        private final Set<Object> path = Collections.newSetFromMap(new IdentityHashMap<>());

        Walk(boolean keys) {
            this.keys = keys;
        }

        void write(StringBuilder out, Object value, int depth) {
            if (value == null) {
                out.append("null");
            } else if (value instanceof Boolean) {
                out.append(value);
            } else if (value instanceof Double || value instanceof Float) {
                double number = ((Number) value).doubleValue();
                if (Double.isNaN(number) || Double.isInfinite(number)) quote(out, String.valueOf(number));
                else out.append(value);
            } else if (value instanceof Number) {
                out.append(value);
            } else if (value instanceof String || value instanceof Character) {
                quote(out, value.toString());
            } else if (value instanceof Enum) {
                quote(out, ((Enum<?>) value).name());
            } else if (value instanceof byte[]) {
                byte[] bytes = (byte[]) value;
                quote(out, bytes.length <= MAX_BYTES ? Base64.getEncoder().encodeToString(bytes) : "<" + bytes.length + " bytes>");
            } else if (depth >= MAX_DEPTH) {
                quote(out, "<deeper than " + MAX_DEPTH + " levels>");
            } else if (path.contains(value)) {
                quote(out, "<" + simpleName(value.getClass()) + " again>");
            } else if (value.getClass().isArray()) {
                List<Object> items = new ArrayList<>();
                for (int i = 0, n = Array.getLength(value); i < n; i++) items.add(Array.get(value, i));
                path.add(value);
                list(out, items, depth);
                path.remove(value);
            } else if (value instanceof Collection) {
                path.add(value);
                list(out, new ArrayList<>((Collection<?>) value), depth);
                path.remove(value);
            } else if (value instanceof Map) {
                Map<String, Object> entries = new LinkedHashMap<>();
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) entries.put(String.valueOf(entry.getKey()), entry.getValue());
                path.add(value);
                object(out, entries, depth);
                path.remove(value);
            } else if (isTl(value)) {
                path.add(value);
                object(out, fields(value), depth);
                path.remove(value);
            } else {
                quote(out, "<" + simpleName(value.getClass()) + ">");
            }
        }

        private void list(StringBuilder out, List<Object> items, int depth) {
            if (items.isEmpty()) {
                out.append("[]");
                return;
            }
            out.append('[');
            int shown = Math.min(items.size(), MAX_ITEMS);
            for (int i = 0; i < shown; i++) {
                out.append(i == 0 ? "\n" : ",\n");
                indent(out, depth + 1);
                write(out, items.get(i), depth + 1);
            }
            if (items.size() > shown) {
                out.append(",\n");
                indent(out, depth + 1);
                quote(out, "<" + (items.size() - shown) + " more>");
            }
            out.append('\n');
            indent(out, depth);
            out.append(']');
        }

        private void object(StringBuilder out, Map<String, Object> entries, int depth) {
            if (entries.isEmpty()) {
                out.append("{}");
                return;
            }
            out.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> entry : entries.entrySet()) {
                out.append(first ? "\n" : ",\n");
                indent(out, depth + 1);
                quote(out, entry.getKey());
                out.append(": ");
                if (!keys && entry.getValue() != null && isKey(entry.getKey(), entry.getValue())) quote(out, HIDDEN);
                else write(out, entry.getValue(), depth + 1);
                first = false;
            }
            out.append('\n');
            indent(out, depth);
            out.append('}');
        }
    }

    /**
     * A TL object's name, constructor and fields: from the base class down, each class's own in
     * name order, a field a subclass declares again keeping the subclass's value.
     */
    static Map<String, Object> fields(Object value) {
        List<Class<?>> line = new ArrayList<>();
        for (Class<?> type = value.getClass(); type != null && type != Object.class && !TL_BASE.equals(type.getName()); type = type.getSuperclass()) {
            line.add(0, type);
        }
        Map<String, Object> entries = new LinkedHashMap<>();
        entries.put("_", simpleName(value.getClass()));
        Integer constructor = constructor(value.getClass());
        if (constructor != null) entries.put("constructor", String.format(Locale.ROOT, "0x%08x", constructor));
        for (Class<?> type : line) {
            List<Field> declared = new ArrayList<>();
            for (Field field : type.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers) || field.isSynthetic()) continue;
                declared.add(field);
            }
            Collections.sort(declared, (a, b) -> a.getName().compareTo(b.getName()));
            for (Field field : declared) {
                Object read;
                try {
                    field.setAccessible(true);
                    read = field.get(value);
                } catch (Throwable unreadable) {
                    read = "<unreadable>";
                }
                entries.remove(field.getName());
                entries.put(field.getName(), read);
            }
        }
        return entries;
    }

    /** The class's own static {@code constructor} number, which TL classes carry, or null. */
    private static Integer constructor(Class<?> type) {
        try {
            Field field = type.getDeclaredField("constructor");
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) return null;
            field.setAccessible(true);
            return field.getInt(null);
        } catch (Throwable none) {
            return null;
        }
    }

    /** The class's own name past its package and outer classes: {@code TL_message} for {@code TLRPC$TL_message}. */
    static String simpleName(Class<?> type) {
        String name = type.getName();
        int cut = Math.max(name.lastIndexOf('.'), name.lastIndexOf('$'));
        return cut < 0 ? name : name.substring(cut + 1);
    }

    private static void indent(StringBuilder out, int depth) {
        for (int i = 0; i < depth; i++) out.append(INDENT);
    }

    /** A JSON string: quotes, backslashes and control characters escaped, the rest as is. */
    static void quote(StringBuilder out, String text) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                case '\b': out.append("\\b"); break;
                case '\f': out.append("\\f"); break;
                default:
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    else out.append(c);
            }
        }
        out.append('"');
    }

    /**
     * The lines of [json] holding [query], case aside, each still indented as it was. An empty
     * query keeps every line.
     */
    static String filter(String json, String query) {
        if (query == null || query.trim().isEmpty()) return json;
        String wanted = query.trim().toLowerCase(Locale.ROOT);
        StringBuilder kept = new StringBuilder();
        for (String line : json.split("\n", -1)) {
            if (!line.toLowerCase(Locale.ROOT).contains(wanted)) continue;
            if (kept.length() > 0) kept.append('\n');
            kept.append(line);
        }
        return kept.toString();
    }
}
