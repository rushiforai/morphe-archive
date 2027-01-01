/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;

import app.morphe.extension.shared.innertube.requests.InnerTubeRequestBody;

/** Ordered, uncached snapshot. Unlike search, do not silently accept a truncated result. */
public final class PlaylistTranscriptRequest {
    private static final List<String> CONTAINERS =
            List.of("onResponseReceivedActions", "onResponseReceivedEndpoints");
    private static final List<String> APPEND =
            List.of("appendContinuationItemsAction", "appendContinuationItemsCommand");

    public record Video(String id, String title) {}
    public record Playlist(String title, List<Video> videos) {}

    public static final class RateLimited extends IOException {}

    @FunctionalInterface
    interface Pages {
        JSONObject load(String continuation) throws IOException, JSONException;
    }

    private PlaylistTranscriptRequest() {}

    public static Playlist fetch(String playlistId, PlaylistTransport transport, IntConsumer progress)
            throws IOException, JSONException {
        return list(token -> transport.browse(token.isEmpty()
                ? InnerTubeRequestBody.browsePlaylistRequestBody(playlistId)
                : InnerTubeRequestBody.browseContinuationRequestBody(token)), progress);
    }

    static Playlist list(Pages pages, IntConsumer progress) throws IOException, JSONException {
        List<Video> videos = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String title = "";
        String token = "";
        do {
            JSONObject response = pages.load(token);
            JSONObject page;
            if (token.isEmpty()) {
                title = PlaylistSearchRequest.parsePlaylistTitle(response);
                page = PlaylistSearchRequest.findPlaylistRenderer(response);
                if (page == null) throw new IOException("Missing playlist");
            } else {
                page = continuationPage(response);
            }

            token = collectPage(page, videos);
            progress.accept(videos.size());
            if (token.isEmpty()) return new Playlist(title, videos);
            // YouTube caps playlists at 5000 items. Allow even pages of just one video.
        } while (seen.add(token) && seen.size() < 5000);
        throw new IOException("Invalid playlist pagination");
    }

    private static JSONObject continuationPage(JSONObject response) throws JSONException {
        JSONObject contents = response.optJSONObject("continuationContents");
        if (contents != null && contents.has("playlistVideoListContinuation")) {
            return contents.getJSONObject("playlistVideoListContinuation");
        }

        JSONArray items = null;
        for (String field : CONTAINERS) {
            if (!response.has(field)) continue;
            JSONArray actions = response.getJSONArray(field);
            for (int i = 0; i < actions.length(); i++) {
                JSONObject action = actions.getJSONObject(i);
                for (String key : APPEND) {
                    if (!action.has(key)) continue;
                    if (items != null) throw new JSONException("Ambiguous playlist continuation");
                    items = action.getJSONObject(key).getJSONArray("continuationItems");
                }
            }
        }
        if (items == null) throw new JSONException("Missing playlist continuation");
        return new JSONObject().put("contents", items);
    }

    private static String collectPage(JSONObject page, List<Video> videos) throws JSONException, IOException {
        String token = "";
        if (page.has("continuations")) {
            JSONArray continuations = page.getJSONArray("continuations");
            for (int i = 0; i < continuations.length(); i++) {
                JSONObject data = continuations.getJSONObject(i).getJSONObject("nextContinuationData");
                token = nextToken(token, data.get("continuation"));
            }
        }

        JSONArray items = page.getJSONArray("contents");
        for (int i = 0; i < items.length(); i++) {
            JSONObject row = items.getJSONObject(i);
            if (row.has("continuationItemRenderer")) {
                JSONObject command = row.getJSONObject("continuationItemRenderer")
                        .getJSONObject("continuationEndpoint").getJSONObject("continuationCommand");
                token = nextToken(token, command.get("token"));
                continue;
            }

            if (!row.has("playlistVideoRenderer")) continue;
            JSONObject video = row.getJSONObject("playlistVideoRenderer");
            String id = video.optBoolean("isPlayable", true) ? video.optString("videoId") : "";
            String name = ChannelSearchRequest.parseText(video.optJSONObject("title"));
            videos.add(new Video(id, name.isEmpty() ? id : name));
        }
        return token;
    }

    private static String nextToken(String previous, Object value) throws IOException {
        if (!(value instanceof String token) || token.trim().isEmpty()
                || (!previous.isEmpty() && !previous.equals(token))) {
            throw new IOException("Invalid playlist continuation");
        }
        return token;
    }
}
