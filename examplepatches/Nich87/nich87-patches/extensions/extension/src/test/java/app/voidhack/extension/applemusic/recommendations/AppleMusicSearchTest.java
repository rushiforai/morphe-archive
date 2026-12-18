package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class AppleMusicSearchTest {
    private static JSONObject track(long id, String title) throws JSONException {
        return new JSONObject("{wrapperType:'track',kind:'song',isStreamable:true,artistName:'YOASOBI',"
                + "collectionId:42,collectionName:'THE BOOK - EP',primaryGenreName:'J-Pop',"
                + "artworkUrl100:'https://is1-ssl.mzstatic.com/image/thumb/100x100bb.jpg',"
                + "trackViewUrl:'https://example.org/'}").put("trackId", id).put("trackName", title);
    }

    @Test public void ambiguousArtistIdsRequireAnAlbumToDisambiguate() throws Exception {
        JSONArray items = new JSONArray()
                .put(track(1, "One").put("artistId", 23))
                .put(track(2, "Two").put("artistId", 24).put("collectionName", "Other (Remastered)"));
        AppleMusicSearch search = new AppleMusicSearch("us", url -> new JSONObject().put("results", items));

        assertTrue(search.find("YOASOBI", "").isEmpty());
        List<Song> songs = search.find("YOASOBI", "Other");
        assertEquals(1, songs.size());
        assertEquals("2", songs.get(0).id);
    }

    @Test public void resolvesOnlyMatchingArtistAndAlbumWithTrackMetadata() throws Exception {
        JSONArray items = new JSONArray()
                .put(track(1, "Cover").put("artistName", "YOASOBI Tribute"))
                .put(track(2, "Duet").put("artistName", "YOASOBI & Someone"))
                .put(track(3, "Other album").put("collectionName", "THE BOOK 2"))
                .put(track(4, "Concert").put("collectionName", "THE BOOK (Live)"))
                .put(track(6843905102L, "群青"));
        AppleMusicSearch search = new AppleMusicSearch("JP", url -> new JSONObject().put("results", items));

        List<Song> songs = search.find(" Ｙｏａｓｏｂｉ ", "the　 Book");

        assertEquals(1, songs.size());
        Song song = songs.get(0);
        assertEquals("6843905102", song.id);
        assertEquals("群青", song.title);
        assertEquals("YOASOBI", song.artist);
        assertEquals("J-Pop", song.genre);
        assertEquals("THE BOOK - EP", song.album);
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/300x300bb.jpg", song.artwork);
        assertEquals("https://music.apple.com/jp/song/6843905102", song.url);
    }

    @Test public void skipsNonSongsUnplayableTracksAndMalformedEntries() throws Exception {
        JSONArray items = new JSONArray().put(JSONObject.NULL)
                .put(track(1, "Film").put("kind", "music-video"))
                .put(track(2, "Album").put("wrapperType", "collection"))
                .put(track(3, "Store only").put("isStreamable", false))
                .put(track(4, "Availability unknown").put("isStreamable", JSONObject.NULL))
                .put(track(0, "Invalid ID"))
                .put(track(6, "Invalid ID").put("trackId", "6&term=a"))
                .put(track(7, "   "))
                .put(track(8, "Missing artist").put("artistName", JSONObject.NULL))
                .put(track(9, "Missing title").put("trackName", JSONObject.NULL));
        AppleMusicSearch search = new AppleMusicSearch("us", url -> new JSONObject().put("results", items));

        assertTrue(search.find("YOASOBI", null).isEmpty());
    }

    @Test public void prefersFirstRankedSongAcrossReissuesAndDropsUntrustedArtwork() throws Exception {
        JSONArray items = new JSONArray()
                .put(track(11, "群青").put("artworkUrl100", "https://is1-ssl.mzstatic.com.invalid/image.jpg"))
                .put(track(11, "Alternate title"))
                .put(track(13, "群青").put("collectionName", "群青 - Single"))
                .put(track(14, "ハルジオン").put("collectionName", "ハルジオン - Single"));
        AppleMusicSearch search = new AppleMusicSearch("../", url -> new JSONObject().put("results", items));

        List<Song> songs = search.find("YOASOBI", "");

        assertEquals(2, songs.size());
        assertEquals("https://music.apple.com/us/song/11", songs.get(0).url);
        assertEquals("", songs.get(0).artwork);
        assertEquals("14", songs.get(1).id);
    }

    @Test public void chartKeepsOnlyRankedPlayableIdsInChartOrder() throws Exception {
        AppleMusicSearch search = new AppleMusicSearch("JP", url -> {
            if (url.equals("https://itunes.apple.com/jp/rss/topsongs/limit=25/genre=27/json")) {
                return new JSONObject("{feed:{entry:[{id:{attributes:{'im:id':'3'}}},"
                        + "{id:{attributes:{'im:id':'2'}}},{id:{attributes:{'im:id':'1'}}},"
                        + "{id:{attributes:{'im:id':'3'}}},{id:{attributes:{'im:id':'1&country=us'}}},{}]}}");
            }
            if (url.equals("https://itunes.apple.com/lookup?country=jp&id=3,2,1")) {
                return new JSONObject().put("results", new JSONArray().put(track(1, "一"))
                        .put(track(2, "二").put("isStreamable", false))
                        .put(track(3, "三")).put(track(4, "J-Pop")));
            }
            throw new AssertionError(url);
        });

        List<Song> songs = search.chart("Ｊ－ＰＯＰ");

        assertEquals(2, songs.size());
        assertEquals("三", songs.get(0).title);
        assertEquals("一", songs.get(1).title);
    }

    @Test public void unknownGenresAndBlankArtistsNeverTriggerFreeTextSearch() throws Exception {
        AppleMusicSearch search = new AppleMusicSearch("jp", url -> { throw new AssertionError(url); });
        assertTrue(search.chart("Rock the World").isEmpty());
        assertTrue(search.find("　", "Album").isEmpty());
    }

    @Test public void appleEndpointsAreRestrictedAndReceiveNoDiscogsCredentials() throws Exception {
        RecommendationHttp http = new RecommendationHttp("test");
        String chart = "https://itunes.apple.com/jp/rss/topsongs/limit=25/genre=27/json";
        for (String url : List.of(chart, "https://itunes.apple.com/lookup?country=jp&id=123")) {
            HttpURLConnection request = (HttpURLConnection) new URL(url).openConnection();
            http.configure(request);
            assertNull(request.getRequestProperty("Authorization"));
            assertFalse(request.getInstanceFollowRedirects());
        }
        for (String url : List.of(chart.replace("apple.com", "apple.com.invalid"),
                chart.replace("https:", "http:"), chart + "?extra", "https://itunes.apple.com@invalid/lookup?id=1")) {
            assertThrows(IOException.class, () -> http.configure((HttpURLConnection) new URL(url).openConnection()));
        }
    }
}
