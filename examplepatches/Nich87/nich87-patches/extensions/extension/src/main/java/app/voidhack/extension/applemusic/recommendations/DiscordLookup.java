package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

/** Share the public iTunes request budget with recommendations. */
public final class DiscordLookup {
    private DiscordLookup() {}

    public static JSONObject get(String country, String id) throws IOException, JSONException, InterruptedException {
        return new RecommendationHttp("").get("https://itunes.apple.com/lookup?country=" + country + "&id=" + id);
    }
}
