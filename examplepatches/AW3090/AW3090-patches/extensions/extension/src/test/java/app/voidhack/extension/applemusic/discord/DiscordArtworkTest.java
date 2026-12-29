package app.voidhack.extension.applemusic.discord;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DiscordArtworkTest {
    static final String RAW = "https://is1-ssl.mzstatic.com/image/thumb/Music123/cover/100x100bb.jpg";
    static final String IMAGE = RAW.replace("100x100", "512x512");

    static JSONObject track(Object id) throws JSONException {
        return new JSONObject().put("wrapperType", "track").put("kind", "song").put("trackId", id)
                .put("artworkUrl100", RAW);
    }

    static JSONObject response(JSONObject... items) throws JSONException {
        JSONArray results = new JSONArray();
        for (JSONObject item : items) results.put(item);
        return new JSONObject().put("results", results);
    }

    private static DiscordArtwork parse(JSONObject response, String id) throws Exception {
        return DiscordArtwork.lookup((country, requested) -> response, "us", id);
    }

    @Test public void validatesExactPositiveStoreIdsAndExcludesLocalIds() {
        for (String invalid : new String[]{null, "", "0", "01", "1 ", " 1", "１２", "1.0", "a1", "-1", "+1",
                "1\n", "9223372036854775808", "10000000000000000000"}) {
            assertNull(invalid, DiscordArtwork.storeId(invalid, 0));
        }
        assertNull(DiscordArtwork.storeId("42", 42));
        assertEquals("42", DiscordArtwork.storeId("42", -42));
        assertEquals("1", DiscordArtwork.storeId("1", 0));
        assertEquals("9223372036854775807", DiscordArtwork.storeId("9223372036854775807", 0));
    }

    @Test public void acceptsOnlyExactTracksIncludingMusicVideosAndLongIds() throws Exception {
        assertEquals(IMAGE, parse(response(track(42)), "42").url);
        long id = 9007199254740993L;
        JSONObject video = track(id).put("kind", "music-video").put("artworkUrl100",
                "https://mzstatic.com/cover/100x100bb.jpg");
        DiscordArtwork image = parse(response(track(id - 1), video), Long.toString(id));
        assertEquals("https://mzstatic.com/cover/512x512bb.jpg", image.url);
        assertEquals(Long.toString(id), image.storeId);
        assertNull(parse(response(track(id - 1)), Long.toString(id)));
    }

    @Test public void rejectsCoercedIdsOtherWrappersAndMediaTypes() throws Exception {
        assertNull(parse(response(track(41), track("42"), track(42.0), track(42.5),
                track(true), track(null), track(42).put("wrapperType", "collection"),
                track(42).put("wrapperType", "playlist"), track(42).put("kind", "radio"),
                track(42).put("kind", "album"), track(42).put("kind", "podcast"),
                track(42).put("artworkUrl100", JSONObject.NULL), track(42).put("artworkUrl100", 1)), "42"));
        assertNull(parse(response(), "42"));
    }

    @Test public void rejectsNonPublicOrAmbiguousImageUrls() throws Exception {
        for (String raw : new String[]{"file:///local/100x100bb.jpg", "content://provider/library/4/42",
                "http://mzstatic.com/100x100bb.jpg", "https://notmzstatic.com/100x100bb.jpg",
                "https://mzstatic.com.evil.test/100x100bb.jpg", "https://user@mzstatic.com/100x100bb.jpg",
                "https://mzstatic.com:8888/100x100bb.jpg", "https://mzstatic.com:/100x100bb.jpg",
                RAW + "?token=secret", RAW + "?", RAW + "#x", RAW + "#", RAW + "x".repeat(301 - RAW.length()),
                RAW + " ", "https://mzstatic.com", "https://mzstatic.com/cover.jpg"}) {
            assertNull(raw, parse(response(track(42).put("artworkUrl100", raw)), "42"));
        }
    }

    @Test public void usesOnlyPrimaryStorefrontAndOneExactUsFallback() throws Exception {
        List<String> calls = new ArrayList<>();
        DiscordArtwork.Lookup lookup = (country, id) -> {
            calls.add(country + id);
            return response(track("us".equals(country) ? 42 : 41));
        };
        assertEquals(IMAGE, DiscordArtwork.lookup(lookup, "jp", "42").url);
        assertEquals(List.of("jp42", "us42"), calls);
        calls.clear();
        assertEquals(IMAGE, DiscordArtwork.lookup(lookup, "jp", "41").url);
        assertEquals(List.of("jp41"), calls);
        calls.clear();
        assertNull(DiscordArtwork.lookup(lookup, "us", "41"));
        assertEquals(List.of("us41"), calls);
        calls.clear();
        assertNull(DiscordArtwork.lookup(lookup, "jp", "43"));
        assertEquals(List.of("jp43", "us43"), calls);
        calls.clear();
        assertNull(DiscordArtwork.lookup(lookup, "xx&x", "42"));
        assertNull(DiscordArtwork.lookup(lookup, "jp", "42,43"));
        assertTrue(calls.isEmpty());
    }

    @Test public void exactMatchWithUntrustedArtworkDoesNotTriggerAnotherLookup() throws Exception {
        List<String> calls = new ArrayList<>();
        assertNull(DiscordArtwork.lookup((country, id) -> {
            calls.add(country);
            return response(track(42).put("artworkUrl100", "file:///local/100x100bb.jpg"));
        }, "jp", "42"));
        assertEquals(List.of("jp"), calls);
    }

    @Test public void noFallbackOnHttpFailureOrMalformedResponse() {
        List<String> calls = new ArrayList<>();
        assertThrows(IOException.class, () -> DiscordArtwork.lookup((country, id) -> {
            calls.add(country);
            throw new IOException("HTTP 429");
        }, "jp", "42"));
        assertThrows(JSONException.class, () -> DiscordArtwork.lookup((country, id) -> {
            calls.add(country);
            return new JSONObject();
        }, "jp", "42"));
        assertEquals(List.of("jp", "jp"), calls);
    }

    @Test public void ipcAndOAuthOnlyIncludeArtworkForTheVerifiedTrack() throws Exception {
        DiscordArtwork image = parse(response(track(42)), "42");
        checkPayload("42", 7, image, true, true);
        checkPayload("42", 7, null, true, false);
        checkPayload("43", 7, image, true, false);
        checkPayload("42", 42, image, false, false);
        checkPayload(null, 42, image, false, false);
        checkPayload("042", 42, image, false, false);
    }

    private static void checkPayload(String id, long persistentId, DiscordArtwork image, boolean link, boolean artwork)
            throws JSONException {
        DiscordActivity activity = new DiscordActivity("Apple Music", "{title}", "{artist}", "{album}", "{status}");
        String ipc = activity.track("Title", "Artist", "Album", image, id, persistentId, true, 0, 90000,
                1, 100, 100, 100000, "1:30", "Listen", false);
        JSONObject headless = DiscordActivity.headlessActivity("123", ipc);
        assertEquals("android", headless.getString("platform"));
        assertEquals(100000L, headless.getJSONObject("timestamps").getLong("start"));
        assertEquals(100L, new JSONObject(ipc).getJSONObject("timestamps").getLong("start"));
        for (JSONObject body : new JSONObject[]{new JSONObject(ipc), headless}) {
            assertEquals(link, body.has("details_url"));
            assertEquals(link, body.has("buttons"));
            if (link) assertEquals("https://music.apple.com/song/" + id, body.getString("details_url"));
            JSONObject assets = body.getJSONObject("assets");
            assertTrue(assets.has("small_image"));
            for (String key : new String[]{"large_image", "large_url"}) {
                assertEquals(artwork, assets.has(key));
                if (artwork) assertEquals(IMAGE, assets.getString(key));
            }
        }
    }
}
