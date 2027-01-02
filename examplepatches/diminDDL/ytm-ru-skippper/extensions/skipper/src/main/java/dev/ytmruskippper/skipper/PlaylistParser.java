package dev.ytmruskippper.skipper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Reads the browse responses that {@link PlaylistClient} requests with {@link #FIELDS}. */
final class PlaylistParser {
    private static final String SHELF_FIELDS = "(contents.musicTwoColumnItemRenderer(subtitle.runs.text,"
            + "navigationEndpoint.browseEndpoint.browseId),continuations.nextContinuationData.continuation)";
    /** Without this selection, a page of 20 tracks is more than 2 MB. */
    static final String FIELDS = "contents.singleColumnBrowseResultsRenderer.tabs.tabRenderer.content"
            + ".sectionListRenderer.contents(musicShelfRenderer" + SHELF_FIELDS
            + ",musicPlaylistShelfRenderer" + SHELF_FIELDS + ")"
            + ",continuationContents(musicShelfContinuation" + SHELF_FIELDS
            + ",musicPlaylistShelfContinuation" + SHELF_FIELDS + ")";
    private static final String[] SHELVES = {"musicShelfRenderer", "musicPlaylistShelfRenderer",
            "musicShelfContinuation", "musicPlaylistShelfContinuation"};

    private PlaylistParser() {}

    /** Returns the browse IDs of the playlists on a library page, without the automatic ones for podcasts. */
    static Set<String> playlists(JSONObject page) {
        Set<String> ids = new LinkedHashSet<>();
        for (JSONObject item : items(page)) {
            String id = object(object(item, "navigationEndpoint"), "browseEndpoint").optString("browseId");
            if (id.startsWith("VL") && !id.startsWith("VLRD") && !id.equals("VLSE")) ids.add(id);
        }
        return ids;
    }

    /**
     * Returns the artists of the tracks on a playlist page. A track's subtitle has a text for each
     * artist, with separators between them, and then a bullet and the duration:
     * "First", " &amp; ", "Second", " • ", "3:02".
     */
    static Set<String> artists(JSONObject page) {
        Set<String> artists = new LinkedHashSet<>();
        for (JSONObject item : items(page)) {
            JSONArray runs = object(item, "subtitle").optJSONArray("runs");
            if (runs == null || runs.length() < 3) continue;
            List<String> names = new ArrayList<>();
            for (int i = 0; i < runs.length(); i++) {
                String text = runs.optJSONObject(i) == null ? "" : runs.optJSONObject(i).optString("text").trim();
                if (text.equals("•")) {
                    artists.addAll(names);
                    break;
                }
                if (i % 2 == 0 && !text.isEmpty()) names.add(text);
            }
        }
        return artists;
    }

    /** Returns the token of the next page, or null on the last one. */
    static String continuation(JSONObject page) {
        for (JSONObject shelf : shelves(page)) {
            JSONArray continuations = shelf.optJSONArray("continuations");
            if (continuations == null) continue;
            String token = object(continuations.optJSONObject(0), "nextContinuationData").optString("continuation");
            if (!token.isEmpty()) return token;
        }
        return null;
    }

    private static List<JSONObject> items(JSONObject page) {
        List<JSONObject> items = new ArrayList<>();
        for (JSONObject shelf : shelves(page)) {
            JSONArray contents = shelf.optJSONArray("contents");
            for (int i = 0; contents != null && i < contents.length(); i++) {
                items.add(object(contents.optJSONObject(i), "musicTwoColumnItemRenderer"));
            }
        }
        return items;
    }

    private static List<JSONObject> shelves(JSONObject page) {
        List<JSONObject> shelves = new ArrayList<>();
        addShelves(object(page, "continuationContents"), shelves);
        JSONArray tabs = object(object(page, "contents"), "singleColumnBrowseResultsRenderer").optJSONArray("tabs");
        JSONObject tab = tabs == null ? null : tabs.optJSONObject(0);
        JSONArray sections = object(object(object(tab, "tabRenderer"), "content"), "sectionListRenderer")
                .optJSONArray("contents");
        for (int i = 0; sections != null && i < sections.length(); i++) addShelves(sections.optJSONObject(i), shelves);
        return shelves;
    }

    private static void addShelves(JSONObject parent, List<JSONObject> shelves) {
        for (String name : SHELVES) {
            JSONObject shelf = parent == null ? null : parent.optJSONObject(name);
            if (shelf != null) shelves.add(shelf);
        }
    }

    /** Returns an empty object when it is missing. */
    private static JSONObject object(JSONObject parent, String name) {
        JSONObject child = parent == null ? null : parent.optJSONObject(name);
        return child == null ? new JSONObject() : child;
    }
}
