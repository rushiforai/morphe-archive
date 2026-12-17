package app.template.extension.zalo.notes;

import java.util.Map;

import app.template.extension.zalo.chat.richtext.RichTextParser;

/**
 * Keys and the stored form of a {@link Note}. A note is keyed by {@code <account id>:<conversation uid>}
 * (the uid is a user id or {@code group_<id>}; Zalo account ids are digits, so the first colon splits the
 * key) and stored as one JSON object {@code {"text":"..","styles":"..","updatedAt":123}} ({@code styles}
 * left out for a plain note). Pure Java with its own string escaping, so it runs in plain JVM unit tests
 * (org.json is a stub there).
 */
public final class NoteCodec {
    private NoteCodec() { }

    private static final char SEPARATOR = ':';

    /** The key of one conversation's note for one account; null when either id is blank or the account has a colon. */
    public static String key(String account, String uid) {
        if (isBlank(account) || isBlank(uid) || account.indexOf(SEPARATOR) >= 0) return null;
        return account + SEPARATOR + uid;
    }

    /** Account id of a key; null when the key is malformed. */
    public static String accountOf(String key) {
        int split = key == null ? -1 : key.indexOf(SEPARATOR);
        return split <= 0 || split == key.length() - 1 ? null : key.substring(0, split);
    }

    /** Conversation uid of a key; null when the key is malformed. */
    public static String uidOf(String key) {
        return accountOf(key) == null ? null : key.substring(key.indexOf(SEPARATOR) + 1);
    }

    /** The stored form of {@code note}. */
    public static String encode(Note note) {
        StringBuilder out = new StringBuilder("{\"text\":");
        quote(out, note.text);
        if (note.styles != null) {
            out.append(",\"styles\":");
            quote(out, note.styles);
        }
        return out.append(",\"updatedAt\":").append(note.updatedAt).append('}').toString();
    }

    /** The note stored in {@code value}; null when it is missing or malformed. */
    public static Note decode(String value) {
        if (value == null || value.isEmpty()) return null;
        Object root;
        try {
            root = new RichTextParser.JsonReader(value).readDocument();
        } catch (IllegalArgumentException malformed) {
            return null;
        }
        return fromMap(root instanceof Map ? (Map<?, ?>) root : null);
    }

    /** A note from an object with the stored fields; null when {@code text} or {@code updatedAt} is missing or of the wrong type. */
    static Note fromMap(Map<?, ?> map) {
        if (map == null) return null;
        Object text = map.get("text");
        Object styles = map.get("styles");
        Object updatedAt = map.get("updatedAt");
        if (!(text instanceof String) || !(updatedAt instanceof Number)) return null;
        if (styles != null && !(styles instanceof String)) return null;
        double time = ((Number) updatedAt).doubleValue();
        if (Double.isNaN(time) || time < 0) return null;
        return new Note((String) text, (String) styles, (long) time);
    }

    /** {@code value} as a JSON string literal, quotes included. */
    static String quoted(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2);
        quote(out, value);
        return out.toString();
    }

    private static void quote(StringBuilder out, String value) {
        out.append('"');
        for (int index = 0; index < value.length(); index++) {
            char c = value.charAt(index);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    // Control characters, surrogates (a lone one cannot go through an XML preferences file) and the
                    // JavaScript line separators are written as escapes; a surrogate pair reads back as the same two chars.
                    if (c < 0x20 || (c >= 0xD800 && c <= 0xDFFF) || c == 0x2028 || c == 0x2029) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }
}
