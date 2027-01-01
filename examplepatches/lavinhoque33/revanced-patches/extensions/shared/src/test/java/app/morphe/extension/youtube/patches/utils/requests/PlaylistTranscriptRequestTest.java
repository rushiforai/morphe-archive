/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.Video;

public class PlaylistTranscriptRequestTest {
    private static JSONObject page(String id, String next) throws JSONException {
        JSONObject items = new JSONObject().put("contents", new JSONArray()
                .put(new JSONObject().put("playlistVideoRenderer", new JSONObject().put("videoId", id)))
                .put(new JSONObject().put("playlistVideoRenderer", new JSONObject()
                        .put("title", new JSONObject().put("simpleText", "Deleted")))));
        if (!next.isEmpty()) {
            items.put("continuations", new JSONArray().put(new JSONObject().put("nextContinuationData",
                    new JSONObject().put("continuation", next))));
        }
        return items;
    }

    private static JSONObject first() throws JSONException {
        return first(page("a", "one"));
    }

    private static JSONObject first(JSONObject page) throws JSONException {
        JSONObject response = new JSONObject("""
                {"header":{"pageHeaderRenderer":{"pageTitle":"Lectures"}},
                 "contents":{"singleColumnBrowseResultsRenderer":{"tabs":[{"tabRenderer":{"content":{
                    "sectionListRenderer":{"contents":[]}}}}]}}}
                """);
        response.getJSONObject("contents").getJSONObject("singleColumnBrowseResultsRenderer")
                .getJSONArray("tabs").getJSONObject(0).getJSONObject("tabRenderer").getJSONObject("content")
                .getJSONObject("sectionListRenderer").getJSONArray("contents")
                .put(new JSONObject().put("playlistVideoListRenderer", page));
        return response;
    }

    private static JSONObject continuation(String id, String next) throws JSONException {
        return new JSONObject().put("continuationContents", new JSONObject()
                .put("playlistVideoListContinuation", page(id, next)));
    }

    @Test
    public void followsEveryPageIncludingRepeatedVideosAndUnavailablePositions() throws Exception {
        var sizes = new ArrayList<Integer>();
        var playlist = PlaylistTranscriptRequest.list(token -> switch (token) {
            case "" -> first();
            case "one" -> continuation("b", "two");
            case "two" -> continuation("a", "");
            default -> throw new AssertionError(token);
        }, sizes::add);

        var deleted = new Video("", "Deleted");
        assertEquals("Lectures", playlist.title());
        assertEquals(List.of(2, 4, 6), sizes);
        assertEquals(List.of(new Video("a", "a"), deleted, new Video("b", "b"), deleted,
                new Video("a", "a"), deleted), playlist.videos());
    }

    private static JSONObject inline(String id, String token) throws JSONException {
        JSONObject page = page(id, "");
        JSONObject command = new JSONObject().put("token", token);
        JSONObject endpoint = new JSONObject().put("continuationCommand", command);
        JSONObject renderer = new JSONObject().put("continuationEndpoint", endpoint);
        page.getJSONArray("contents").put(new JSONObject().put("continuationItemRenderer", renderer));
        return page;
    }

    private static JSONObject append(String container, String kind, JSONObject page) throws JSONException {
        JSONObject action = new JSONObject().put("continuationItems", page.getJSONArray("contents"));
        return new JSONObject().put(container, new JSONArray().put(new JSONObject())
                .put(new JSONObject().put(kind, action)));
    }

    @Test
    public void followsInlineTokensAcrossActionsEndpointsAndLegacyPages() throws Exception {
        var playlist = PlaylistTranscriptRequest.list(token -> switch (token) {
            case "" -> first(inline("a", "one"));
            case "one" -> append("onResponseReceivedActions", "appendContinuationItemsAction", inline("b", "two"));
            case "two" -> append("onResponseReceivedEndpoints", "appendContinuationItemsCommand",
                    inline("c", "three"));
            case "three" -> continuation("d", "");
            default -> throw new AssertionError(token);
        }, size -> {});

        assertEquals(List.of("a", "", "b", "", "c", "", "d", ""),
                playlist.videos().stream().map(Video::id).collect(java.util.stream.Collectors.toList()));
    }

    @Test
    public void malformedAndRepeatedInlineTokensCannotBeMistakenForTheLastPage() {
        assertThrows(IOException.class, () -> PlaylistTranscriptRequest.list(
                token -> first(inline("a", " ")), size -> {}));
        assertThrows(IOException.class, () -> PlaylistTranscriptRequest.list(
                token -> token.isEmpty() ? first(inline("a", "one"))
                        : append("onResponseReceivedActions", "appendContinuationItemsCommand", inline("b", "one")),
                size -> {}));
        assertThrows(JSONException.class, () -> PlaylistTranscriptRequest.list(token -> {
            JSONObject page = page("a", "");
            page.getJSONArray("contents").put(new JSONObject().put("continuationItemRenderer", new JSONObject()));
            return first(page);
        }, size -> {}));
    }

    @Test
    public void cyclicOrBrokenContinuationsNeverReturnATruncatedPlaylist() {
        assertThrows(IOException.class, () -> PlaylistTranscriptRequest.list(
                token -> token.isEmpty() ? first() : continuation("b", token), size -> {}));
        assertThrows(JSONException.class, () -> PlaylistTranscriptRequest.list(
                token -> token.isEmpty() ? first() : new JSONObject(), size -> {}));
    }
}
