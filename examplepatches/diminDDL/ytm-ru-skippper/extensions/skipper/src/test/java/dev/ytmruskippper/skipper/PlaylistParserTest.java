package dev.ytmruskippper.skipper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;

public class PlaylistParserTest {
    private static String track(String... texts) {
        StringBuilder runs = new StringBuilder();
        for (String text : texts) runs.append(runs.length() == 0 ? "" : ",").append("{'text':'").append(text).append("'}");
        return "{'musicTwoColumnItemRenderer':{'subtitle':{'runs':[" + runs + "]}}}";
    }

    private static String playlist(String browseId) {
        return "{'musicTwoColumnItemRenderer':{'subtitle':{'runs':[{'text':'Auto playlist'}]},"
                + "'navigationEndpoint':{'browseEndpoint':{'browseId':'" + browseId + "'}}}}";
    }

    private static JSONObject page(String shelf, String contents, String more) throws JSONException {
        return new JSONObject("{'contents':{'singleColumnBrowseResultsRenderer':{'tabs':[{'tabRenderer':{'content':"
                + "{'sectionListRenderer':{'contents':[{'" + shelf + "':{'contents':[" + contents + "]" + more
                + "}},{}]}}}}]}}}");
    }

    private static LinkedHashSet<String> set(String... values) {
        return new LinkedHashSet<>(Arrays.asList(values));
    }

    @Test
    public void readsEveryArtistOfATrack() throws JSONException {
        JSONObject page = page("musicPlaylistShelfRenderer", track("One", " • ", "3:21") + ","
                + track("Two", ", ", "Three & Co", " & ", "Four", " • ", "2:05") + ",{}," + track("Unknown layout"), "");
        assertEquals(set("One", "Two", "Three & Co", "Four"), PlaylistParser.artists(page));
        assertNull(PlaylistParser.continuation(page));
    }

    @Test
    public void readsContinuationPages() throws JSONException {
        String more = ",'continuations':[{'nextContinuationData':{'continuation':'token'}}]";
        assertEquals("token", PlaylistParser.continuation(page("musicPlaylistShelfRenderer", "", more)));
        JSONObject next = new JSONObject("{'continuationContents':{'musicPlaylistShelfContinuation':{'contents':["
                + track("Five", " • ", "1:00") + "]" + more + "}}}");
        assertEquals(set("Five"), PlaylistParser.artists(next));
        assertEquals("token", PlaylistParser.continuation(next));
    }

    @Test
    public void readsLibraryPlaylistsWithoutPodcasts() throws JSONException {
        JSONObject page = page("musicShelfRenderer", playlist("VLLM") + "," + playlist("VLRDPN") + ","
                + playlist("VLSE") + "," + playlist("VLPL123") + "," + playlist("FEmusic_x"), "");
        assertEquals(set("VLLM", "VLPL123"), PlaylistParser.playlists(page));
    }

    @Test
    public void unexpectedResponsesAreEmpty() throws JSONException {
        JSONObject page = new JSONObject("{'contents':[]}");
        assertTrue(PlaylistParser.artists(page).isEmpty());
        assertTrue(PlaylistParser.playlists(page).isEmpty());
        assertNull(PlaylistParser.continuation(page));
    }
}
