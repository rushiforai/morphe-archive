package e.e.a;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class HistoryRecord {
    static JSONArray merge(JSONArray prior, JSONObject video, int limit) throws JSONException {
        String id = video.getString("videourl");
        int views = 1;
        int length = prior.length();
        // An unset preference keeps the stock history window.
        int start = limit < 0 ? Math.max(0, length - 100) : 0;
        JSONArray updated = new JSONArray();
        for (int index = start; index < length; index++) {
            JSONObject entry = prior.getJSONObject(index);
            if (id.equals(entry.getString("videourl"))) {
                views = entry.optInt("viewCount", 0) + 1;
            } else {
                updated.put(entry);
            }
        }
        video.put("viewCount", views);
        updated.put(video);
        if (limit <= 0 || updated.length() <= limit) {
            return updated;
        }

        JSONArray retained = new JSONArray();
        for (int index = updated.length() - limit; index < updated.length(); index++) {
            retained.put(updated.get(index));
        }
        return retained;
    }
}
