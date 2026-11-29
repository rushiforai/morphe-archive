package io.github.sabopura.violatv.emotes;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * The emotes of BetterTTV, FrankerFaceZ and 7TV, read from their public APIs: each a code a chat message
 * types, and the address of its image at twice the base size.
 */
final class EmoteSets {
    static final String BTTV_GLOBAL = "https://api.betterttv.net/3/cached/emotes/global";
    static final String BTTV_CHANNEL = "https://api.betterttv.net/3/cached/users/twitch/";
    static final String FFZ_GLOBAL = "https://api.frankerfacez.com/v1/set/global";
    static final String FFZ_CHANNEL = "https://api.frankerfacez.com/v1/room/id/";
    static final String SEVENTV_GLOBAL = "https://7tv.io/v3/emote-sets/global";
    static final String SEVENTV_CHANNEL = "https://7tv.io/v3/users/twitch/";

    private EmoteSets() {
    }

    /** BetterTTV: a list of emotes (global), or a user's channel and shared emotes. */
    static Map<String, String> bttv(String json) throws JSONException {
        Map<String, String> emotes = new HashMap<>();
        String trimmed = json.trim();
        if (trimmed.startsWith("[")) {
            addBttv(new JSONArray(trimmed), emotes);
        } else {
            JSONObject user = new JSONObject(trimmed);
            addBttv(user.optJSONArray("channelEmotes"), emotes);
            addBttv(user.optJSONArray("sharedEmotes"), emotes);
        }
        return emotes;
    }

    private static void addBttv(JSONArray list, Map<String, String> emotes) throws JSONException {
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            JSONObject emote = list.getJSONObject(i);
            emotes.put(emote.getString("code"), "https://cdn.betterttv.net/emote/" + emote.getString("id") + "/2x");
        }
    }

    /** FrankerFaceZ: its sets (global, or a room's), each with emoticons and their images by scale. */
    static Map<String, String> ffz(String json) throws JSONException {
        Map<String, String> emotes = new HashMap<>();
        JSONObject sets = new JSONObject(json).optJSONObject("sets");
        if (sets == null) return emotes;
        for (Iterator<String> it = sets.keys(); it.hasNext(); ) {
            JSONArray list = sets.getJSONObject(it.next()).optJSONArray("emoticons");
            if (list == null) continue;
            for (int i = 0; i < list.length(); i++) {
                JSONObject emote = list.getJSONObject(i);
                JSONObject urls = emote.getJSONObject("urls");
                String url = urls.has("2") ? urls.getString("2") : urls.getString("1");
                emotes.put(emote.getString("name"), url.startsWith("//") ? "https:" + url : url);
            }
        }
        return emotes;
    }

    /** 7TV: an emote set (global), or a user with their channel's emote set. */
    static Map<String, String> seventv(String json) throws JSONException {
        Map<String, String> emotes = new HashMap<>();
        JSONObject root = new JSONObject(json);
        JSONObject set = root.has("emote_set") ? root.optJSONObject("emote_set") : root;
        JSONArray list = set == null ? null : set.optJSONArray("emotes");
        if (list == null) return emotes;
        for (int i = 0; i < list.length(); i++) {
            JSONObject emote = list.getJSONObject(i);
            JSONObject data = emote.getJSONObject("data");
            String url = data.getJSONObject("host").getString("url");
            // An animated emote's still frame: Twitch's emote picker can't draw an animated WebP, and the chat and
            // the danmaku draw the first frame anyway.
            emotes.put(emote.getString("name"), (url.startsWith("//") ? "https:" + url : url) + (data.optBoolean("animated") ? "/2x_static.webp" : "/2x.webp"));
        }
        return emotes;
    }
}
