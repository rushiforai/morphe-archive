package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class RecentPlaybackTest {
    private static final String PLAYED = "/v1/me/recent/played";
    private static final String TRACKS = PLAYED + "/tracks";
    private static final String AMP = "https://amp-api.music.apple.com";

    @Test public void buildsOnlyTheRequestedTypesAndReusesOnlyTheOffset() throws Exception {
        assertEquals(AMP + TRACKS + "?types=songs&limit=30", RecentPlayback.url(false, 0));
        assertEquals(AMP + PLAYED + "?types=albums,playlists,stations&limit=10", RecentPlayback.url(true, 0));

        int next = parse(new JSONArray(), false, TRACKS + "?limit=500&offset=30&types=artists").nextOffset;
        assertEquals(AMP + TRACKS + "?types=songs&limit=30&offset=30", RecentPlayback.url(false, next));
        int collections = parse(new JSONArray(), true, AMP + PLAYED + "?offset=20").nextOffset;
        assertEquals(AMP + PLAYED + "?types=albums,playlists,stations&limit=10&offset=20",
                RecentPlayback.url(true, collections));
    }

    @Test public void stopsAtForeignMalformedDuplicateOrNonIncreasingOffsets() throws Exception {
        for (String next : List.of("https://example.com" + TRACKS + "?offset=30", PLAYED + "?offset=30",
                TRACKS + "?offset=10", TRACKS + "?offset=9", TRACKS + "?offset=-1", TRACKS + "?offset=30x",
                TRACKS + "?offset=2147483648", TRACKS + "?offset=30&offset=60", TRACKS + "?q=x%26offset=30",
                TRACKS + "?offset=30#fragment", TRACKS + "?offset=30&invalid=%")) {
            assertEquals(next, -1, parse(new JSONArray(), false, next).nextOffset);
        }
    }

    @Test public void preservesRepeatsAndShowsUnavailableSongsWithoutAPlayAction() throws Exception {
        String artwork = "https://is1.mzstatic.com/image/{w}x{h}bb.jpg";
        JSONObject first = song("42");
        first.getJSONObject("attributes").put("artistName", "Artist").put("artwork", new JSONObject().put("url", artwork));
        JSONObject unavailable = song("33");
        unavailable.getJSONObject("attributes").remove("playParams");
        JSONArray data = new JSONArray().put(first).put(unavailable).put(song("0")).put(song("x"))
                .put(song("15").put("type", "music-videos")).put(song("24")).put(first)
                .put(song("5").put("id", "6")).put(JSONObject.NULL).put(new JSONObject());

        RecentPlayback page = parse(data, false, null);

        assertEquals(List.of("42", "", "24", "42", ""), page.items.stream().map(item -> item.id).collect(Collectors.toList()));
        assertEquals("曲33", page.items.get(1).title);
        assertFalse(page.items.get(1).enabled());
        assertTrue(page.items.get(2).enabled());
        assertEquals("曲42", page.items.get(0).title);
        assertEquals("Artist", page.items.get(0).artist);
        assertEquals("https://is1.mzstatic.com/image/160x160bb.jpg", page.items.get(0).artwork);
        assertEquals("", page.items.get(1).artwork);
        assertEquals(-1, page.nextOffset);
    }

    @Test public void keepsOpenableCollectionsWithArtistOrCuratorAndOptionalArtwork() throws Exception {
        String link = "https://music.apple.com/us/playlist/mix/pl.123";
        JSONObject playlist = collection("playlists", "pl.123", link);
        playlist.getJSONObject("attributes").put("curatorName", "Curator").put("artistName", JSONObject.NULL);
        JSONArray data = new JSONArray().put(collection("albums", "123", "https://music.apple.com/us/album/123"))
                .put(playlist).put(collection("stations", "ra.1", "https://music.apple.com/us/station/ra.1"))
                .put(collection("artists", "123", link));

        RecentPlayback page = parse(data, true, PLAYED + "?offset=20");

        assertEquals(List.of("albums", "playlists", "stations"),
                page.items.stream().map(item -> item.type).collect(Collectors.toList()));
        assertEquals("Curator", page.items.get(1).artist);
        assertEquals(link, page.items.get(1).url);
        assertEquals("", page.items.get(2).artist);
        assertEquals(20, page.nextOffset);
    }

    @Test public void excludesCollectionsWithUnsafeOrMissingLinks() throws Exception {
        JSONArray data = new JSONArray();
        for (String url : List.of("", "http://music.apple.com/album/1", "https://music.apple.com.example.org/album/1",
                "https://name@music.apple.com/album/1", "https://music.apple.com@evil.example/album/1",
                "https://music.apple.com:9999/album/1", "https://music.apple.com/bad link")) {
            data.put(collection("albums", "1", url));
        }
        assertTrue(parse(data, true, null).items.isEmpty());
    }

    @Test public void distinguishesBadResponsesFromAnEmptyHistory() throws Exception {
        for (String json : List.of("{", "{}", "{\"data\":{}}", "{\"data\":[]} trailing")) {
            assertThrows(IOException.class, () -> RecentPlayback.parse(json.getBytes(StandardCharsets.UTF_8), false, 0));
        }
        assertTrue(parse(new JSONArray(), false, null).items.isEmpty());
    }

    private static RecentPlayback parse(JSONArray data, boolean collections, String next) throws Exception {
        JSONObject response = new JSONObject().put("data", data).put("next", next);
        return RecentPlayback.parse(response.toString().getBytes(StandardCharsets.UTF_8), collections, 10);
    }

    private static JSONObject song(String id) throws Exception {
        return new JSONObject().put("id", id).put("type", "songs").put("attributes",
                new JSONObject().put("name", "曲" + id).put("playParams", new JSONObject().put("id", id)));
    }

    private static JSONObject collection(String type, String id, String url) throws Exception {
        return new JSONObject().put("id", id).put("type", type).put("attributes",
                new JSONObject().put("name", "Mix").put("url", url));
    }
}
