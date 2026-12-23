package io.github.jordanwoodson.extension.shared.twitch;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.StreamFilter;

/**
 * Hide streams: takes the items to hide out of the answers Twitch's lists are filled from, before the app reads them.
 * Only the lists named in {@link #prune} are looked at. An answer it doesn't understand goes through as it came.
 */
public final class TwitchLists {
    private TwitchLists() {
    }

    /** Called with every finished HTTP response of the app, on the thread that made the request. */
    public static Object filter(Object response) throws IOException {
        if (!StreamFilter.active()) return response;
        String url = url(response);
        if (url == null || !url.startsWith("https://gql") || !url.contains(".twitch.tv/gql")) return response;
        Object type = type(response);
        if (type == null || !type.toString().contains("json")) return response;
        // A connection that breaks here throws the exception the app's own reading would have met.
        return with(response, type, prune(bytes(response)));
    }

    // Filled in by the patch, which knows the names of OkHttp's classes.
    static String url(Object response) {
        return null;
    }

    static Object type(Object response) {
        return null;
    }

    static byte[] bytes(Object response) throws IOException {
        return null;
    }

    static Object with(Object response, Object type, byte[] body) {
        return null;
    }

    /** The answer without the hidden items; the same array when there are none. */
    static byte[] prune(byte[] body) {
        try {
            Object root = new JSONTokener(new String(body, StandardCharsets.UTF_8)).nextValue();
            int hidden = 0;
            if (root instanceof JSONArray) {
                // Several requests sent as one: each has its own answer.
                JSONArray answers = (JSONArray) root;
                for (int i = 0; i < answers.length(); i++) hidden += prune(answers.optJSONObject(i));
            } else if (root instanceof JSONObject) {
                hidden = prune((JSONObject) root);
            }
            if (hidden == 0) return body;
            Logger.d("Hide streams: left out " + hidden);
            return root.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException | RuntimeException | StackOverflowError e) {
            // Only the class: a JSONException's message holds the whole answer, channels and titles included.
            Logger.w("Hide streams: can't read a list: " + e.getClass().getSimpleName());
            return body;
        }
    }

    private static int prune(JSONObject answer) throws JSONException {
        JSONObject data = answer == null ? null : answer.optJSONObject("data");
        if (data == null) return 0;
        // Home and the feeds.
        int hidden = edges(data.optJSONObject("feedItems"), true, true);
        hidden += edges(data.optJSONObject("recommendedStreams"), true, true);
        hidden += sections(data.optJSONArray("personalSections"));
        // Browse.
        hidden += edges(data.optJSONObject("streams"), true, true);
        hidden += edges(data.optJSONObject("topClips"), true, true);
        JSONObject game = data.optJSONObject("game");
        if (game != null) {
            // A category's own page: whoever opens a hidden category wants to see it.
            for (String list : new String[]{"streams", "videos", "listVideos", "clips"}) {
                hidden += edges(game.optJSONObject(list), false, true);
            }
        }
        // Search.
        hidden += edges(data.optJSONObject("searchStreams"), true, true);
        hidden += edges(data.optJSONObject("searchSuggestions"), false, false);
        JSONObject search = data.optJSONObject("searchFor");
        if (search != null) {
            // Channels found by their name are left out by their name only, whatever they stream right now.
            hidden += results(search.optJSONObject("channels"), false);
            hidden += results(search.optJSONObject("channelsWithTag"), true);
            hidden += results(search.optJSONObject("relatedLiveChannels"), true);
            hidden += results(search.optJSONObject("videos"), true);
        }
        return hidden;
    }

    /** A list with edges. The next page starts after the last edge's cursor, so that cursor is kept. */
    private static int edges(JSONObject list, boolean categories, boolean words) throws JSONException {
        JSONArray edges = list == null ? null : list.optJSONArray("edges");
        if (edges == null) return 0;
        JSONArray kept = new JSONArray();
        int hidden = 0;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            JSONArray shelf = node == null ? null : node.optJSONArray("items");
            if (shelf != null) {
                int before = shelf.length();
                JSONArray items = items(shelf);
                hidden += before - items.length();
                if (before > 0 && items.length() == 0) continue;
                node.put("items", items);
            } else if (hides(node, categories, words)) {
                hidden++;
                continue;
            }
            kept.put(edges.opt(i));
        }
        JSONObject page = list.optJSONObject("pageInfo");
        if (kept.length() == 0 && page != null && page.optBoolean("hasNextPage")) {
            JSONObject stays = stays(edges);
            if (stays != null) {
                kept.put(stays);
                hidden--;
            }
        }
        if (hidden == 0) return 0;
        JSONObject last = edges.optJSONObject(edges.length() - 1);
        JSONObject end = kept.optJSONObject(kept.length() - 1);
        if (end != null && last != null && last.has("cursor") && end.has("cursor")) end.put("cursor", last.get("cursor"));
        // Without a cursor to go on from, the app would ask for the first page again. The feeds have a cursor of their own.
        if (kept.length() == 0 && page != null && !list.has("fallbackCursor")) page.put("hasNextPage", false);
        list.put("edges", kept);
        return hidden;
    }

    /**
     * The item that stays when all of a page would go although there are more pages. Without one a list ends there, and
     * native Home, whose pages have seven items, shows its loading picture for ever. It is one that would go for its
     * category or a word; a hidden channel never stays.
     */
    private static JSONObject stays(JSONArray edges) {
        for (int i = edges.length() - 1; i >= 0; i--) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node != null && node.optJSONArray("items") == null && !hides(node, false, false)) return edge;
        }
        return null;
    }

    /** Recommended channels in titled groups. The groups of followed channels stay as they are. */
    private static int sections(JSONArray sections) throws JSONException {
        int hidden = 0;
        for (int i = 0; sections != null && i < sections.length(); i++) {
            JSONObject section = sections.optJSONObject(i);
            JSONArray items = section == null ? null : section.optJSONArray("items");
            if (items == null || section.optString("type").contains("FOLLOWED")) continue;
            JSONArray kept = items(items);
            hidden += items.length() - kept.length();
            section.put("items", kept);
        }
        return hidden;
    }

    /** A list of search results, with a list of the same length that names each result for Twitch's statistics. */
    private static int results(JSONObject list, boolean streams) throws JSONException {
        JSONArray items = list == null ? null : list.optJSONArray("items");
        if (items == null) return 0;
        JSONArray tracking = list.optJSONArray("trackingEdges");
        boolean paired = tracking != null && tracking.length() == items.length();
        JSONArray keptTracking = new JSONArray();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            if (hides(items.optJSONObject(i), streams, streams)) continue;
            kept.put(items.opt(i));
            if (paired) keptTracking.put(tracking.opt(i));
        }
        int hidden = items.length() - kept.length();
        if (hidden > 0) {
            list.put("items", kept);
            if (paired) list.put("trackingEdges", keptTracking);
        }
        return hidden;
    }

    private static JSONArray items(JSONArray items) {
        JSONArray kept = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            if (!hides(items.optJSONObject(i), true, true)) kept.put(items.opt(i));
        }
        return kept;
    }

    /**
     * Whether to hide an item: a stream, video, clip or channel, or what a feed wraps one in. The names are those the
     * app's queries ask for; its native ones rename some fields (streamTitle: title).
     *
     * @param categories whether its category counts
     * @param words      whether its title and tags count
     */
    private static boolean hides(JSONObject item, boolean categories, boolean words) {
        if (item == null) return false;
        // A feed wraps an item in "content", or in a field that says what it is; a clip has a "video" of its own.
        JSONObject channel = channel(item);
        JSONObject card = item.optJSONObject("content");
        if (card == null && channel == null) card = item.optJSONObject("video");
        if (card == null && channel == null) card = item.optJSONObject("shout");
        if (card == null) card = item;
        if (channel == null) channel = channel(card);
        // A search result is the channel itself, with its stream inside.
        JSONObject stream = channel == card && card.optJSONObject("stream") != null ? card.optJSONObject("stream") : card;

        String category = categories ? text(stream.optJSONObject("game"), "displayName", "name") : null;
        String title = words ? text(stream, "title", "streamTitle", "videoTitle", "vodTitle") : null;
        if (words && title == null) {
            // In a group of recommended channels, only the stream's own channel has the title.
            for (JSONObject from : new JSONObject[]{card.optJSONObject("broadcaster"), channel}) {
                if (title == null && from != null) title = text(from.optJSONObject("broadcastSettings"), "title");
            }
        }
        return StreamFilter.hides(text(channel, "login"), text(channel, "displayName"), category, title,
                words ? tags(stream) : null);
    }

    private static JSONObject channel(JSONObject card) {
        for (String name : new String[]{"streamBroadcaster", "broadcaster", "owner", "creator", "user"}) {
            if (card.optJSONObject(name) != null) return card.optJSONObject(name);
        }
        return card.has("login") ? card : null;
    }

    private static List<String> tags(JSONObject stream) {
        List<String> names = new ArrayList<>();
        for (String list : new String[]{"freeformTags", "streamTags", "contentTags", "tags"}) {
            JSONArray tags = stream.optJSONArray(list);
            for (int i = 0; tags != null && i < tags.length(); i++) {
                String name = text(tags.optJSONObject(i), "name", "localizedName", "tagName");
                if (name != null) names.add(name);
            }
        }
        return names;
    }

    private static String text(JSONObject from, String... names) {
        for (String name : names) {
            Object value = from == null ? null : from.opt(name);
            if (value instanceof String) return (String) value;
        }
        return null;
    }
}
