package org.json;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Pure-Java org.json.JSONArray shim replacing Android Stub! implementation on JVM.
 */
public class JSONArray {
    final List<Object> values;

    public JSONArray() {
        this.values = new ArrayList<>();
    }

    public JSONArray(String json) throws JSONException {
        Object parsed = new JSONObject.Parser(json).parseRoot();
        if (!(parsed instanceof JSONArray)) {
            throw new JSONException("Value is not a JSONArray");
        }
        this.values = ((JSONArray) parsed).values;
    }

    public JSONArray(Collection<?> copyFrom) {
        this.values = new ArrayList<>();
        if (copyFrom != null) {
            for (Object o : copyFrom) {
                values.add(o == null ? JSONObject.NULL : o);
            }
        }
    }

    public int length() {
        return values.size();
    }

    public JSONArray put(Object value) {
        values.add(value == null ? JSONObject.NULL : value);
        return this;
    }

    public JSONArray put(int value) {
        values.add(Integer.valueOf(value));
        return this;
    }

    public JSONArray put(long value) {
        values.add(Long.valueOf(value));
        return this;
    }

    public JSONArray put(double value) {
        values.add(Double.valueOf(value));
        return this;
    }

    public JSONArray put(boolean value) {
        values.add(Boolean.valueOf(value));
        return this;
    }

    public Object opt(int index) {
        if (index < 0 || index >= values.size()) return null;
        return values.get(index);
    }

    public boolean isNull(int index) {
        Object v = opt(index);
        return v == null || v == JSONObject.NULL;
    }

    public Object get(int index) throws JSONException {
        if (index < 0 || index >= values.size()) {
            throw new JSONException("Index " + index + " out of range [0.." + values.size() + ")");
        }
        return values.get(index);
    }

    public String optString(int index) {
        return optString(index, "");
    }

    public String optString(int index, String fallback) {
        Object v = opt(index);
        if (v == null) return fallback;
        if (v == JSONObject.NULL) return "null";
        return String.valueOf(v);
    }

    public String getString(int index) throws JSONException {
        Object v = get(index);
        if (v == JSONObject.NULL) throw new JSONException("Null at " + index);
        return String.valueOf(v);
    }

    public int optInt(int index) {
        return optInt(index, 0);
    }

    public int optInt(int index, int fallback) {
        Integer n = JSONObject.toInteger(opt(index));
        return n != null ? n.intValue() : fallback;
    }

    public long optLong(int index) {
        return optLong(index, 0L);
    }

    public long optLong(int index, long fallback) {
        Long n = JSONObject.toLong(opt(index));
        return n != null ? n.longValue() : fallback;
    }

    public double optDouble(int index) {
        return optDouble(index, Double.NaN);
    }

    public double optDouble(int index, double fallback) {
        Double n = JSONObject.toDouble(opt(index));
        return n != null ? n.doubleValue() : fallback;
    }

    public boolean optBoolean(int index) {
        return optBoolean(index, false);
    }

    public boolean optBoolean(int index, boolean fallback) {
        Boolean b = JSONObject.toBoolean(opt(index));
        return b != null ? b.booleanValue() : fallback;
    }

    public JSONObject optJSONObject(int index) {
        Object v = opt(index);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONObject getJSONObject(int index) throws JSONException {
        Object v = get(index);
        if (!(v instanceof JSONObject)) {
            throw new JSONException("Not a JSONObject at " + index);
        }
        return (JSONObject) v;
    }

    public JSONArray optJSONArray(int index) {
        Object v = opt(index);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONArray getJSONArray(int index) throws JSONException {
        Object v = get(index);
        if (!(v instanceof JSONArray)) {
            throw new JSONException("Not a JSONArray at " + index);
        }
        return (JSONArray) v;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(',');
            JSONObject.appendJsonValue(sb, values.get(i));
        }
        sb.append(']');
        return sb.toString();
    }
}
