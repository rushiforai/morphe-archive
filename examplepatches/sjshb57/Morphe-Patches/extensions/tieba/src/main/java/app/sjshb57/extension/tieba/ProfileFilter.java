package app.sjshb57.extension.tieba;

import org.json.JSONArray;
import org.json.JSONObject;

public final class ProfileFilter {
    private ProfileFilter() {}

    private static boolean hideWallet() {
        return false;
    }

    private static boolean hideBanners() {
        return false;
    }

    private static boolean hideGames() {
        return false;
    }

    public static void filterZones(JSONArray zones) {
        if (zones == null) return;
        for (int i = zones.length() - 1; i >= 0; i--) {
            JSONObject zone = zones.optJSONObject(i);
            if (zone == null) continue;
            String type = zone.optString("type");
            if ((hideWallet() && "commerce".equals(type))
                    || (hideBanners() && "banner".equals(type))
                    || (hideGames() && "game".equals(type))) {
                zones.remove(i);
            } else if (hideWallet()) {
                zone.remove("namoaixud_entry");
            }
        }
    }
}
