package io.github.sabopura.violatv.core;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Reading answers from outside (Twitch's GQL, the third-party emote and badge lists) strictly: Android's getString and
 * optString read a JSON null as the text "null", which would register a badge, an emote or a URL named "null"
 * (QA 1.1.0, Q6-V5).
 */
public final class Json {
    private Json() {
    }

    /** The text under [key] of [object], or null when there is none, it is JSON null, another type or empty. */
    public static String text(JSONObject object, String key) {
        Object value = object == null ? null : object.opt(key);
        return value instanceof String && !((String) value).isEmpty() ? (String) value : null;
    }

    /** The text at [index] of [array] (a number as its digits), or null when there is none, it is JSON null, another type or empty. */
    public static String text(JSONArray array, int index) {
        Object value = array == null ? null : array.opt(index);
        if (value instanceof Number) return String.valueOf(value);
        return value instanceof String && !((String) value).isEmpty() ? (String) value : null;
    }
}
