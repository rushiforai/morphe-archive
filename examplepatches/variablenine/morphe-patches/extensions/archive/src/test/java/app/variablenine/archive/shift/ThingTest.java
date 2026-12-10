package app.variablenine.archive.shift;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** What is taken from the archive's record of a post or comment, and what is not. */
public class ThingTest {

    @Before
    public void setTheTime() {
        Thing.clock = ShiftTesting.NOW;
    }

    @After
    public void restoreTheClock() {
        Thing.clock = 0;
    }

    private static JSONObject post() throws Exception {
        return new JSONObject().put("id", "abc123").put("created_utc", 1_800_000_000L).put("author", "someone")
                .put("title", "A title").put("subreddit", "test");
    }

    @Test
    public void picturesAreTakenFromRedditsOwnServersOnly() {
        // The app loads the pictures of a row by itself. Any other server would learn who is looking.
        assertNotNull(Thing.picture("https://preview.redd.it/a.jpg?width=640&s=1", 640, 480));
        assertNotNull(Thing.picture("https://i.redd.it/a.jpg", 1, 1));
        assertNotNull(Thing.picture("https://external-preview.redd.it/a.jpg", 10, 10));
        assertNotNull(Thing.picture("https://b.thumbs.redditmedia.com/a.jpg", 140, 78));

        String[] refused = {
                "http://i.redd.it/a.jpg",
                "https://example.com/a.jpg",
                "https://redd.it/a.jpg",
                "https://evilredd.it/a.jpg",
                "https://i.redd.it.example.com/a.jpg",
                "https://example.com/i.redd.it/a.jpg",
                "https://example.com/?x=.redd.it",
                "https://example.com#.redd.it",
                "https://i.redd.it@example.com/a.jpg",
                "https://example.com\\@i.redd.it/a.jpg",
                "https://i.redd.it:8443/a.jpg",
                "https://I.REDD.IT/a.jpg",
                "https://i.redd.it%2eexample.com/a.jpg",
                "https://i.redd.it/a b.jpg",
                "https://i.redd.it/a\".jpg",
                "https://i.redd.it/a\n.jpg",
                "https://i.redd.it/ä.jpg",
                "//i.redd.it/a.jpg",
                "self",
                "default",
                "nsfw",
                "",
        };
        for (String url : refused) assertNull(url, Thing.picture(url, 100, 100));
        assertNull(Thing.picture(null, 100, 100));
        // A picture without a size cannot be laid out, and one of an absurd size is no picture.
        assertNull(Thing.picture("https://i.redd.it/a.jpg", 0, 100));
        assertNull(Thing.picture("https://i.redd.it/a.jpg", 100, -1));
        assertNull(Thing.picture("https://i.redd.it/a.jpg", 20_001, 100));
        StringBuilder longUrl = new StringBuilder("https://i.redd.it/");
        while (longUrl.length() <= 2_000) longUrl.append('a');
        assertNull(Thing.picture(longUrl.toString(), 100, 100));
    }

    @Test
    public void theWidestReadyMadeSizeThatFitsAPhoneIsTaken() throws Exception {
        JSONArray sizes = new JSONArray();
        for (int width : new int[]{108, 216, 320, 640, 960, 1080, 1440}) {
            sizes.put(new JSONObject().put("url", "https://preview.redd.it/a.jpg?width=" + width + "&amp;s=x")
                    .put("width", width).put("height", width / 2));
        }
        JSONObject image = new JSONObject().put("resolutions", sizes)
                .put("source", new JSONObject().put("url", "https://preview.redd.it/a.jpg?s=y").put("width", 4000)
                        .put("height", 2000));
        Thing thing = Thing.post(post().put("preview", new JSONObject().put("images", new JSONArray().put(image))));
        assertEquals("https://preview.redd.it/a.jpg?width=1080&s=x", thing.picture.url);
        assertEquals(1080, thing.picture.width);
        assertEquals(540, thing.picture.height);

        // A small picture comes in one size only.
        JSONObject small = new JSONObject().put("resolutions", new JSONArray())
                .put("source", new JSONObject().put("url", "https://preview.redd.it/s.png?s=z").put("width", 90)
                        .put("height", 60));
        thing = Thing.post(post().put("preview", new JSONObject().put("images", new JSONArray().put(small))));
        assertEquals(90, thing.picture.width);

        // Nothing but a picture too large to send to a phone: none.
        JSONObject huge = new JSONObject().put("source", new JSONObject().put("url", "https://preview.redd.it/h.png")
                .put("width", 6000).put("height", 4000));
        thing = Thing.post(post().put("preview", new JSONObject().put("images", new JSONArray().put(huge))));
        assertNull(thing.picture);

        // Whatever stands where the pictures should be, a post is still a post.
        for (Object odd : new Object[]{"text", 7, new JSONArray(), new JSONObject().put("images", "x"),
                new JSONObject().put("images", new JSONArray().put(7)),
                new JSONObject().put("images", new JSONArray().put(new JSONObject().put("resolutions", 7)))}) {
            thing = Thing.post(post().put("preview", odd));
            assertNotNull(String.valueOf(odd), thing);
            assertNull(String.valueOf(odd), thing.picture);
        }
        // A comment has no pictures, whatever its record says.
        thing = Thing.comment(post().put("link_id", "t3_abc").put("body", "x")
                .put("preview", new JSONObject().put("images", new JSONArray().put(image)))
                .put("thumbnail", "https://b.thumbs.redditmedia.com/a.jpg").put("thumbnail_width", 140)
                .put("thumbnail_height", 78));
        assertNull(thing.picture);
        assertNull(thing.thumbnail);
    }

    @Test
    public void aYesAboutTheMarkIsTakenInAnyFormAndANoOnlyAsANo() throws Exception {
        // What says yes, however it is written.
        for (Object yes : new Object[]{true, "true", "True", " TRUE ", 1, 1.0, "1"}) {
            Thing thing = Thing.post(post().put("over_18", yes));
            assertTrue(String.valueOf(yes), thing.over18);
            assertTrue(String.valueOf(yes), thing.over18Known);
            assertEquals(String.valueOf(yes), Boolean.TRUE, Thing.mark(post().put("over_18", yes)));
        }
        // The one thing that says no.
        Thing plain = Thing.post(post().put("over_18", false));
        assertFalse(plain.over18);
        assertTrue(plain.over18Known);
        // Everything else says nothing, and nothing is never a no.
        for (Object nothing : new Object[]{"false", "no", "", 0, 0.0, "0", JSONObject.NULL, new JSONObject(),
                new JSONArray()}) {
            Thing thing = Thing.post(post().put("over_18", nothing));
            assertFalse(String.valueOf(nothing), thing.over18);
            assertFalse(String.valueOf(nothing), thing.over18Known);
            assertNull(String.valueOf(nothing), Thing.mark(post().put("over_18", nothing)));
        }
        Thing silent = Thing.post(post());
        assertFalse(silent.over18);
        assertFalse(silent.over18Known);
    }

    @Test
    public void onlyIdsTheAppAcceptsAreLetThrough() {
        assertTrue(Thing.isId("abc123"));
        assertTrue(Thing.isId("1"));
        assertTrue(Thing.isId("zzzzzzzzzzzzzzzzzzzz"));
        for (String id : new String[]{"", "ABC", "abc_1", "t3_abc", "abc-1", "a b", "a\"b", "../x", "é",
                "zzzzzzzzzzzzzzzzzzzzz"}) {
            assertFalse(id, Thing.isId(id));
        }
        assertFalse(Thing.isId(null));
    }

    @Test
    public void numbersAreReadHoweverTheyAreWritten() throws Exception {
        // Reddit writes times and counts as whole numbers, with .0, and now and then as text.
        assertEquals(1_800_000_000L, Thing.post(post().put("created_utc", 1.8e9)).created);
        assertEquals(1_800_000_000L, Thing.post(post().put("created_utc", "1800000000")).created);
        assertEquals(1_800_000_000L, Thing.post(post().put("created_utc", "1800000000.0")).created);
        assertNull(Thing.post(post().put("created_utc", "soon")));
        assertNull(Thing.post(post().put("created_utc", 0)));
        assertNull(Thing.post(post().put("created_utc", -5)));
        assertNull(Thing.post(post().put("created_utc", JSONObject.NULL)));
        assertNull(Thing.post(null));

        Thing thing = Thing.post(post().put("score", "12").put("num_comments", 3.0).put("retrieved_on", -4)
                .put("_meta", new JSONObject().put("retrieved_2nd_on", "1800100000")));
        assertEquals(12, thing.score);
        assertEquals(3, thing.comments);
        assertEquals(0, thing.retrieved);
        assertTrue(thing.lookedAgain);
        assertFalse(Thing.post(post().put("_meta", new JSONObject().put("retrieved_2nd_on", JSONObject.NULL))).lookedAgain);
        assertFalse(Thing.post(post().put("_meta", "nothing")).lookedAgain);
    }

    @Test
    public void aTimeThatCannotBeIsNoTime() throws Exception {
        // In milliseconds, as some of Reddit's data is: a year of five digits, which the
        // app cannot read. One such row fails the whole page.
        assertNull(Thing.post(post().put("created_utc", 1_800_000_000_000L)));
        assertNull(Thing.post(post().put("created_utc", Thing.LAST_SECOND + 1)));
        assertNull(Thing.post(post().put("created_utc", Long.MAX_VALUE)));
        assertNull(Thing.post(post().put("created_utc", 1e300)));
        assertNull(Thing.post(post().put("created_utc", "1e400")));
        assertNull(Thing.post(post().put("created_utc", "Infinity")));
        assertNull(Thing.post(post().put("created_utc", "NaN")));
        assertNull(Thing.comment(post().put("body", "x").put("link_id", "t3_abc").put("created_utc", 1_800_000_000_000L)));

        // From the future: it would stand at the top of the list on every visit.
        assertNotNull(Thing.post(post().put("created_utc", ShiftTesting.NOW)));
        assertNotNull(Thing.post(post().put("created_utc", ShiftTesting.NOW + 3_600)));
        assertNull(Thing.post(post().put("created_utc", ShiftTesting.NOW + 2 * 24 * 3_600)));

        // Without a time set by a test, the clock decides.
        Thing.clock = 0;
        long now = System.currentTimeMillis() / 1000;
        assertNotNull(Thing.post(post().put("created_utc", now - 60)));
        assertNull(Thing.post(post().put("created_utc", now + 3 * 24 * 3_600)));

        // Counts that are no numbers fall back to nothing, and never to the largest number there is.
        Thing.clock = ShiftTesting.NOW;
        Thing thing = Thing.post(post().put("score", "Infinity").put("num_comments", "NaN"));
        assertEquals(0, thing.score);
        assertEquals(0, thing.comments);
    }

    @Test
    public void whereTheArchiveFiledItIsWorkedOutWhenItDoesNotSay() throws Exception {
        assertEquals("r/test", Thing.post(post()).subredditPrefixed);
        assertEquals("u/someone", Thing.post(post().put("subreddit", "u_someone")
                .put("subreddit_name_prefixed", "u/someone")).subredditPrefixed);
        assertNull(Thing.post(post().put("subreddit", JSONObject.NULL)).subredditPrefixed);
        // A comment without the post it is under cannot be shown or opened.
        assertNull(Thing.comment(post().put("body", "x")));
        assertNull(Thing.comment(post().put("body", "x").put("link_id", "t3_NOPE")));
        assertEquals("abc", Thing.comment(post().put("body", "x").put("link_id", "t3_abc")).linkId);
    }
}
