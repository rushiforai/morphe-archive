package app.morphe.extension.baidumap.search;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PlaceDetailFilter {
    private PlaceDetailFilter() {}

    public static String hideFeed(String json) {
        return filter(json, true, false);
    }

    public static String hideHotels(String json) {
        return filter(json, false, true);
    }

    public static String hideBoth(String json) {
        return filter(json, true, true);
    }

    private static String filter(String json, boolean feed, boolean hotels) {
        if (json == null || !json.contains("avocado")) return json;
        feed = feed && json.contains("mediafeedcard");
        hotels = hotels && json.contains("hotelnearbyhotsale2");
        if (!feed && !hotels) return json;
        try {
            JSONObject root = new JSONObject(json);
            JSONObject avocado = root.optJSONObject("avocado");
            if (avocado == null) return json;
            JSONArray cards = avocado.optJSONArray("cards");
            if (cards == null) return json;

            JSONArray filtered = new JSONArray();
            for (int i = 0; i < cards.length(); i++) {
                JSONObject card = cards.optJSONObject(i);
                if (card != null && card.optJSONObject("card_info") != null) {
                    JSONObject info = card.optJSONObject("info");
                    if ((feed && matches(info, "mediafeedcard"))
                            || (hotels && matches(info, "hotelnearbyhotsale2"))) continue;
                }
                filtered.put(cards.opt(i));
            }
            if (filtered.length() == cards.length()) return json;
            avocado.put("cards", filtered);
            return root.toString();
        } catch (JSONException ignored) {
            return json;
        }
    }

    private static boolean matches(JSONObject info, String module) {
        if (info == null) return false;
        String file = info.isNull("file_name") ? "" : info.optString("file_name", "");
        if (!file.isEmpty()) return file.startsWith(module + ".") && file.endsWith(".js");
        return module.equals(info.optString("name", ""));
    }
}
