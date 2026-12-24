/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchRequest.ChannelSearchResult;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistSearchRequest.Video;

public class PlaylistSearchRequestTest {

    private static final String PAGE = """
            {"contents": [
              {"playlistVideoRenderer": {"videoId": "a", "title": {"runs": [{"text": "Café "}, {"text": "Jazz"}]},
                "shortBylineText": {"runs": [{"text": "Night Channel"}]}, "lengthText": {"simpleText": "3:05"},
                "videoInfo": {"runs": [{"text": "1.2M views"}, {"text": " • "}, {"text": "3 years ago"}]},
                "thumbnail": {"thumbnails": [{"url": "small", "width": 168}, {"url": "big", "width": 720}]}}},
              {"playlistVideoRenderer": {"videoId": "b", "title": {"simpleText": "Rock mix"}}},
              {"playlistVideoRenderer": {"title": {"simpleText": "Deleted video"}}},
              {"messageRenderer": {}}
            ], "continuations": [{"nextContinuationData": {"continuation": "next"}}]}""";

    @Test
    public void membershipKeepsEntryIdsAcrossPagesAndSkipsDeletedRows() throws JSONException {
        var ids = new java.util.HashMap<String, String>();
        PlaylistSearchRequest.collectIds(new JSONObject(PAGE), ids);
        PlaylistSearchRequest.collectIds(new JSONObject("""
                {"contents":[{"playlistVideoRenderer":{"videoId":"c","setVideoId":"row-c"}}]}"""), ids);
        assertEquals(java.util.Map.of("a", "", "b", "", "c", "row-c"), ids);
    }

    private static String matchingIds(List<Video> videos, String query) {
        return PlaylistSearchRequest.matches(videos, ChannelUploadsRequest.normalizedWords(query)).stream()
                .map(result -> result.videoId)
                .collect(Collectors.joining(","));
    }

    @Test
    public void findsVideosByTitleAndChannel() throws JSONException {
        List<Video> videos = PlaylistSearchRequest.parsePage(new JSONObject(PAGE));

        assertEquals(2, videos.size());
        assertEquals("a", matchingIds(videos, "cafe jazz"));
        assertEquals("a", matchingIds(videos, "JAZZ night"));
        assertEquals("b", matchingIds(videos, "rock"));
        assertEquals("", matchingIds(videos, "rock jazz"));
    }

    @Test
    public void showsTheDetailsOfAVideo() throws JSONException {
        ChannelSearchResult result = PlaylistSearchRequest.parsePage(new JSONObject(PAGE)).get(0).result();

        assertEquals("Café Jazz", result.title);
        assertEquals("small", result.thumbnailUrl);
        for (String detail : List.of("3:05", "Night Channel", "1.2M views", "3 years ago")) {
            assertEquals(detail, 1, result.metadata.split(detail, -1).length - 1);
        }
    }

    @Test
    public void readsTheNextPageUntilTheLastOne() throws JSONException {
        assertEquals("next", PlaylistSearchRequest.parseContinuation(new JSONObject(PAGE)));
        assertEquals("", PlaylistSearchRequest.parseContinuation(new JSONObject("{\"contents\": []}")));
        assertEquals("", PlaylistSearchRequest.parseContinuation(new JSONObject("{\"continuations\": []}")));
    }

    @Test
    public void findsTheVideoListInOrOutsideOfAnItemSection() throws JSONException {
        String list = "{\"playlistVideoListRenderer\": " + PAGE + "}";

        for (String section : List.of(list, "{\"itemSectionRenderer\": {\"contents\": [{}, " + list + "]}}")) {
            JSONObject page = PlaylistSearchRequest.findPlaylistRenderer(browseResponse(section));
            assertEquals(2, PlaylistSearchRequest.parsePage(page).size());
        }
    }

    @Test
    public void hasNoVideosInAnEmptyPlaylist() throws JSONException {
        assertNull(PlaylistSearchRequest.findPlaylistRenderer(new JSONObject("{}")));
        assertNull(PlaylistSearchRequest.findPlaylistRenderer(browseResponse("{\"messageRenderer\": {}}")));
    }

    private static JSONObject browseResponse(String section) throws JSONException {
        return new JSONObject("{\"contents\": {\"singleColumnBrowseResultsRenderer\": {\"tabs\": [{\"tabRenderer\": "
                + "{\"content\": {\"sectionListRenderer\": {\"contents\": [" + section + "]}}}}]}}}");
    }
}
