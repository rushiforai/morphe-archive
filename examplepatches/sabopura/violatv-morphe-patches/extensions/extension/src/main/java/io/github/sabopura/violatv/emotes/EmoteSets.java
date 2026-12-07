package io.github.sabopura.violatv.emotes;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import io.github.sabopura.violatv.core.Json;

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
    /** Where FrankerFaceZ and 7TV serve their images, as the registry lists them: an answer naming another place is not followed. */
    static final String FFZ_IMAGES = "cdn.frankerfacez.com";
    static final String SEVENTV_IMAGES = "cdn.7tv.app";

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

    private static void addBttv(JSONArray list, Map<String, String> emotes) {
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject emote = list.getJSONObject(i);
                String code = Json.text(emote, "code");
                String id = Json.text(emote, "id");
                if (code != null && id != null) emotes.put(code, "https://cdn.betterttv.net/emote/" + id + "/2x");
            } catch (JSONException broken) {
                // One broken entry leaves out that emote only, as with 7TV (QA 1.1.0, R2-43).
            }
        }
    }

    /** FrankerFaceZ: its sets (global, or a room's), each with emoticons and their images by scale. */
    static Map<String, String> ffz(String json) throws JSONException {
        Map<String, String> emotes = new HashMap<>();
        JSONObject sets = new JSONObject(json).optJSONObject("sets");
        if (sets == null) return emotes;
        for (Iterator<String> it = sets.keys(); it.hasNext(); ) {
            // A set that is null or not an object leaves out that set only (QA 1.1.0, Q6-V5).
            JSONObject one = sets.optJSONObject(it.next());
            JSONArray list = one == null ? null : one.optJSONArray("emoticons");
            if (list == null) continue;
            for (int i = 0; i < list.length(); i++) {
                try {
                    JSONObject emote = list.getJSONObject(i);
                    JSONObject urls = emote.getJSONObject("urls");
                    String url = Json.text(urls, "2") != null ? Json.text(urls, "2") : Json.text(urls, "1");
                    String name = Json.text(emote, "name");
                    String image = url == null ? null : image(url, FFZ_IMAGES);
                    if (image != null && name != null) emotes.put(name, image);
                } catch (JSONException broken) {
                    // One broken entry leaves out that emote only (QA 1.1.0, R2-43).
                }
            }
        }
        return emotes;
    }

    /**
     * 7TV: an emote set (global), or a user with their channel's emote set. An animated emote is given as its still
     * frame, which Twitch's emote picker and danmaku draw ([moving] gives the chat its moving image). The codes of the
     * emotes 7TV marks zero-width, which go over the emote before them, are added to [overlays]. An emote whose entry
     * is broken is left out, and the rest kept.
     */
    static Map<String, String> seventv(String json, Set<String> overlays) throws JSONException {
        Map<String, String> emotes = new HashMap<>();
        JSONObject root = new JSONObject(json);
        JSONObject set = root.has("emote_set") ? root.optJSONObject("emote_set") : root;
        JSONArray list = set == null ? null : set.optJSONArray("emotes");
        if (list == null) return emotes;
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject emote = list.getJSONObject(i);
                JSONObject data = emote.getJSONObject("data");
                String url = Json.text(data.getJSONObject("host"), "url");
                String name = Json.text(emote, "name");
                String image = url == null ? null : image(url, SEVENTV_IMAGES);
                if (image == null || name == null) continue;
                emotes.put(name, image + (data.optBoolean("animated") ? STILL : MOVING));
                // The set's flag 1 (ZERO_WIDTH) is how the channel uses it; the emote's own flag 256 is how it was made.
                if ((emote.optInt("flags") & 1) != 0 || (data.optInt("flags") & 256) != 0) overlays.add(name);
            } catch (JSONException broken) {
                // One broken entry leaves out that emote only.
            }
        }
        return emotes;
    }

    /**
     * [url], an image address an answer gave ("//host/…" made https), or null when it is not https on [host]: a list
     * that names another place, or plain http, would have the chat ask a host the registry doesn't list, in the clear
     * (QA 1.1.0, R1a-2). A port is another place too, and the host comes back as [host] writes it: [moving] knows an
     * address by its start.
     */
    static String image(String url, String host) {
        String full = url.startsWith("//") ? "https:" + url : url;
        try {
            URI address = new URI(full);
            boolean listed = "https".equals(address.getScheme()) && host.equalsIgnoreCase(address.getHost())
                    && address.getRawUserInfo() == null && address.getPort() == -1;
            return listed ? "https://" + host + full.substring("https://".length() + host.length()) : null;
        } catch (URISyntaxException notOne) {
            return null;
        }
    }

    /** The end of a 7TV address for its still frame, and for its moving image (or the only one of an emote that doesn't move). */
    static final String STILL = "/2x_static.webp";
    static final String MOVING = "/2x.webp";

    /** The address of the moving image of the emote at [url]: a 7TV emote's still frame becomes its moving image; others are as they are. */
    static String moving(String url) {
        return url.startsWith("https://cdn.7tv.app/") && url.endsWith(STILL) ? url.substring(0, url.length() - STILL.length()) + MOVING : url;
    }
}
