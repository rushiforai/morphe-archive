package app.voidhack.extension.applemusic.discord;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.HashMap;
import java.util.Map;

final class DiscordActivity {
    private static final Pattern FIELD = Pattern.compile("\\{[a-z]+\\}");
    private static final String PLAY_ICON = "https://assets.voidhack.app/am/play.png";
    private static final String PAUSE_ICON = "https://assets.voidhack.app/am/pause.png";
    static final String DEFAULT_NAME = "Apple Music";
    private final String heading, detailsFormat, stateFormat, largeText, smallText;

    DiscordActivity(String heading, String detailsFormat, String stateFormat, String largeText, String smallText) {
        this.heading = heading;
        this.detailsFormat = detailsFormat;
        this.stateFormat = stateFormat;
        this.largeText = largeText;
        this.smallText = smallText;
    }

    String track(String title, String artist, String album, DiscordArtwork artwork, String mediaId,
                 long persistentId, boolean playing, long positionMs, long durationMs,
                 float speed, long updatedMs, long elapsedMs, long nowMs,
                 String duration, String listenButton, boolean projectButton) throws JSONException {
        if (text(title) == null) return null;
        String storeId = DiscordArtwork.storeId(mediaId, persistentId);
        String song = storeId == null ? null : "https://music.apple.com/song/" + storeId;
        Map<String, String> fields = new HashMap<>();
        fields.put("{title}", title);
        fields.put("{artist}", artist);
        fields.put("{album}", album);
        fields.put("{applemusic}", song);
        fields.put("{status}", playing ? "Playing" : "Paused");
        fields.put("{duration}", duration);

        JSONObject assets = new JSONObject()
                .put("small_image", playing ? PLAY_ICON : PAUSE_ICON)
                .put("small_text", render(smallText, fields))
                .put("large_text", render(largeText, fields));
        if (artwork != null && artwork.storeId.equals(storeId)) {
            assets.put("large_image", artwork.url).put("large_url", artwork.url);
        }

        String name = render(heading, fields);
        String details = render(detailsFormat, fields);
        String state = render(stateFormat, fields);
        JSONObject activity = new JSONObject().put("name", name != null ? name : DEFAULT_NAME)
                .put("type", 2).put("details", details).put("state", state).put("assets", assets);
        if (name != null && name.equals(details)) activity.put("status_display_type", 2);
        else if (name != null && name.equals(state)) activity.put("status_display_type", 1);
        JSONArray buttons = new JSONArray();
        if (song != null) {
            if (details != null) activity.put("details_url", song);
            if (listenButton != null) buttons.put(new JSONObject().put("label", listenButton).put("url", song));
        }
        if (projectButton) buttons.put(new JSONObject().put("label", "Morphe-patches")
                .put("url", "https://github.com/Nich87/nich87-patches"));
        if (buttons.length() != 0) activity.put("buttons", buttons);
        if (playing && positionMs >= 0 && updatedMs > 0 && updatedMs <= elapsedMs
                && speed > 0 && Float.isFinite(speed)) {
            double playedMs = positionMs / (double) speed + (elapsedMs - updatedMs);
            if (durationMs > 0) playedMs = Math.min(playedMs, durationMs / (double) speed);
            long startMs = nowMs - Math.round(playedMs);
            if (startMs > 0) {
                JSONObject timestamps = new JSONObject().put("start", startMs / 1000);
                if (durationMs > 0) timestamps.put("end", (startMs + Math.round(durationMs / (double) speed)) / 1000);
                activity.put("timestamps", timestamps);
            }
        }
        return activity.toString();
    }

    static JSONObject headlessActivity(String id, String ipc) throws JSONException {
        JSONObject activity = new JSONObject(ipc).put("application_id", id).put("platform", "android");
        JSONObject timestamps = activity.optJSONObject("timestamps");
        if (timestamps != null) {
            for (String key : new String[]{"start", "end"}) {
                if (timestamps.has(key)) timestamps.put(key, timestamps.getLong(key) * 1000L);
            }
        }
        return activity;
    }

    private static String render(String format, Map<String, String> fields) {
        if (fields.containsKey(format)) return text(fields.get(format));
        Matcher tokens = FIELD.matcher(format);
        StringBuffer result = new StringBuffer();
        while (tokens.find()) {
            String token = tokens.group();
            if (!fields.containsKey(token)) continue;
            String value = fields.get(token);
            tokens.appendReplacement(result, Matcher.quoteReplacement(value == null ? "" : value));
        }
        return text(tokens.appendTail(result).toString());
    }

    static String text(String value) {
        if (value == null) return null;
        String clean = value.replace("\u0000", "").trim();
        if (clean.isEmpty()) return null;
        int count = clean.codePointCount(0, clean.length());
        if (count == 1) return clean + " ";
        return count <= 128 ? clean : clean.substring(0, clean.offsetByCodePoints(0, 128));
    }
}
