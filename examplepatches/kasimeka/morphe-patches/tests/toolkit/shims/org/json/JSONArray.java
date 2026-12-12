package org.json;

import java.util.ArrayList;
import java.util.List;

public class JSONArray {
    private final List<Object> list = new ArrayList<>();

    public JSONArray() {}

    JSONArray(List<Object> parsed) {
        this.list.addAll(parsed);
    }

    public int length() { return list.size(); }

    public JSONArray put(Object value) {
        list.add(value);
        return this;
    }

    public String optString(int index) {
        if (index < 0 || index >= list.size() || list.get(index) == null) return "";
        return list.get(index).toString();
    }

    public JSONObject optJSONObject(int index) {
        if (index < 0 || index >= list.size()) return null;
        Object v = list.get(index);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(JSONObject.encodeValue(list.get(i)));
        }
        return sb.append(']').toString();
    }
}
