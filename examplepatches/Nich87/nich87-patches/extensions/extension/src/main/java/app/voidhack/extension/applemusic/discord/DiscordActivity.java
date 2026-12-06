package app.voidhack.extension.applemusic.discord;

import android.content.SharedPreferences;
import android.text.format.DateUtils;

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
    private DiscordActivity() {}

    static String track(String title, String artist, String album, String artwork, String storeId,
                        long persistentId, boolean playing, long positionMs, long durationMs,
                        float speed, long updatedMs, long elapsedMs, long nowMs,
                        SharedPreferences prefs, String listenButton, boolean projectButton) throws JSONException {
        if (text(title) == null) return null;
        // Apple also puts a local library persistent ID in this field for non-catalog tracks.
        String song = storeId != null && storeId.matches("[1-9][0-9]{0,18}") && !storeId.equals(Long.toString(persistentId))
                ? "https://music.apple.com/song/" + storeId : null;
        Map<String, String> fields = new HashMap<>();
        fields.put("{title}", title);
        fields.put("{artist}", artist);
        fields.put("{album}", album);
        fields.put("{applemusic}", song);
        fields.put("{status}", playing ? "Playing" : "Paused");
        fields.put("{duration}", durationMs > 0 ? DateUtils.formatElapsedTime(durationMs / 1000) : null);

        JSONObject assets = new JSONObject()
                .put("small_image", playing ? PLAY_ICON : PAUSE_ICON)
                .put("small_text", render(DiscordLine.SMALL_TEXT.read(prefs), fields))
                .put("large_text", render(DiscordLine.LARGE_TEXT.read(prefs), fields));
        if (artwork != null) assets.put("large_image", artwork).put("large_url", artwork);

        String name = render(DiscordLine.NAME.read(prefs), fields);
        String details = render(DiscordLine.DETAILS.read(prefs), fields);
        String state = render(DiscordLine.STATE.read(prefs), fields);
        JSONObject activity = new JSONObject().put("name", name != null ? name : DiscordLine.NAME.initial)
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

    private static String text(String value) {
        if (value == null) return null;
        String clean = value.replace("\u0000", "").trim();
        if (clean.isEmpty()) return null;
        int count = clean.codePointCount(0, clean.length());
        if (count == 1) return clean + " ";
        return count <= 128 ? clean : clean.substring(0, clean.offsetByCodePoints(0, 128));
    }
}
