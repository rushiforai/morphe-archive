package app.southstar21.extension.shared.community;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reports are read from and written to plain maps and lists, so what is sent can be checked without a phone. */
final class Json {
    private Json() {
    }

    /** {@code json} as maps, lists and plain values; JSON's null as null. */
    static Object plain(Object json) {
        if (json == null || json == JSONObject.NULL) return null;
        if (json instanceof JSONArray) {
            JSONArray array = (JSONArray) json;
            List<Object> out = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) out.add(plain(array.opt(i)));
            return out;
        }
        if (!(json instanceof JSONObject)) return json;
        JSONObject object = (JSONObject) json;
        Map<String, Object> out = new LinkedHashMap<>();
        for (Iterator<String> keys = object.keys(); keys.hasNext(); ) {
            String key = keys.next();
            out.put(key, plain(object.opt(key)));
        }
        return out;
    }

    static Object json(Object plain) throws JSONException {
        if (plain == null) return JSONObject.NULL;
        if (plain instanceof Map) {
            JSONObject out = new JSONObject();
            for (Map.Entry<?, ?> e : ((Map<?, ?>) plain).entrySet()) out.put(String.valueOf(e.getKey()), json(e.getValue()));
            return out;
        }
        if (plain instanceof List) {
            JSONArray out = new JSONArray();
            for (Object one : (List<?>) plain) out.put(json(one));
            return out;
        }
        return plain;
    }

    /** An empty map for anything that isn't one, so it reads as an answer with nothing in it. */
    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object plain) {
        return plain instanceof Map ? (Map<String, Object>) plain : new LinkedHashMap<>();
    }

    static List<?> list(Object plain) {
        return plain instanceof List ? (List<?>) plain : new ArrayList<>();
    }

    static String text(Map<String, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    static int number(Map<String, ?> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return value instanceof String ? (int) Double.parseDouble((String) value) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static boolean yes(Map<String, ?> map, String key) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : "true".equalsIgnoreCase(String.valueOf(value));
    }
}
