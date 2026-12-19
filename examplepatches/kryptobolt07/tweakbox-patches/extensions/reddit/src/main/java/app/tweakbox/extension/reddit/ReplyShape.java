package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * The structure of a reply without any of its content: keys, {@code __typename}s, value kinds and whether a value is
 * null. Used once per operation to learn the shapes of replies we will fill later (profiles and communities Reddit no
 * longer serves). No names, ids, text or numbers are ever included.
 */
final class ReplyShape {
    private static final int MAX_DEPTH = 9;
    private static final int MAX_CHARS = 3500;

    private ReplyShape() {}

    static String of(Object value) {
        StringBuilder out = new StringBuilder();
        write(value, 0, out);
        return out.length() > MAX_CHARS ? out.substring(0, MAX_CHARS) + "…" : out.toString();
    }

    private static void write(Object value, int depth, StringBuilder out) {
        if (value == null || value == JSONObject.NULL) {
            out.append("null");
        } else if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            if (depth >= MAX_DEPTH) {
                out.append("{…}");
                return;
            }
            out.append('{');
            String type = object.optString("__typename", "");
            if (!type.isEmpty() && type.matches("[A-Za-z_]{1,60}")) out.append('@').append(type).append(' ');
            List<String> keys = new ArrayList<>();
            Iterator<String> names = object.keys();
            while (names.hasNext()) keys.add(names.next());
            Collections.sort(keys);
            boolean first = true;
            for (String key : keys) {
                if ("__typename".equals(key)) continue;
                if (!first) out.append(',');
                first = false;
                out.append(key.matches("[A-Za-z0-9_]{1,60}") ? key : "?").append(':');
                write(object.opt(key), depth + 1, out);
            }
            out.append('}');
        } else if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            out.append('[');
            if (array.length() > 0) write(array.opt(0), depth + 1, out);
            out.append(array.length() > 1 ? ",…]" : "]");
        } else if (value instanceof String) {
            out.append('s');
        } else if (value instanceof Boolean) {
            out.append('b');
        } else {
            out.append('n');
        }
    }
}
