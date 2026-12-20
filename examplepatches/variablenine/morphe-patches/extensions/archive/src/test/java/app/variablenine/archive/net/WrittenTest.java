package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import app.variablenine.archive.gql.Written;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.ViewerTesting;
import app.variablenine.archive.shift.ShiftTesting;

/**
 * Holds the list in {@link Written} against what is really written.
 *
 * <p>The patch decides by that list whether an app can read this patch's rows. A field
 * that is listed and not written would let through an app that cannot; a field that is
 * written and not listed could turn away an app that can.</p>
 */
public class WrittenTest {

    private static final String USER = "Some_User-1";

    private FakeArchive archive;
    private MiniApp app;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        Profile.reset();
        Hydration.reset();
        app = new MiniApp();
    }

    @After
    public void tearDown() {
        ShiftTesting.restore();
        OwnTesting.restore();
        ViewerTesting.restore();
        archive.close();
    }

    /**
     * The lines of the list about the lists on a profile: kind, what its reader is
     * recognised by, what is written. (The lines about the page of a post are held
     * against what is written there by ForestTest.)
     */
    private static String[][] lines() {
        java.util.List<String[]> out = new java.util.ArrayList<>();
        for (String line : Written.KINDS) {
            String[] parts = line.split(" \\| ", -1);
            assertEquals(line, 4, parts.length);
            assertTrue(line, parts[0].equals(Written.PROFILE) || parts[0].equals(Written.THREAD)
                    || parts[0].equals(Written.COMMUNITY));
            if (parts[0].equals(Written.PROFILE)) out.add(new String[]{parts[1], parts[2], parts[3]});
        }
        return out.toArray(new String[0][]);
    }

    private static Set<String> words(String part) {
        Set<String> out = new TreeSet<>(Arrays.asList(part.trim().split(" ")));
        assertFalse(part, out.contains(""));
        assertEquals("a name twice in: " + part, part.trim().split(" ").length, out.size());
        return out;
    }

    @Test
    public void everyLineIsAKindWhatItIsFoundByAndWhatIsWritten() {
        Map<String, Set<String>> written = new HashMap<>();
        Set<String> foundBy = new HashSet<>();
        for (String[] line : lines()) {
            assertTrue(line[0], line[0].matches("[A-Za-z]+"));
            assertFalse(line[0], words(line[1]).isEmpty());
            // Two lines for one kind: the app reads that kind in two goes. Both say the same about what is written.
            Set<String> before = written.put(line[0], words(line[2]));
            if (before != null) assertEquals(line[0], before, words(line[2]));
            // Two lines that are found by the same names would be one line.
            assertTrue(line[1], foundBy.add(words(line[1]).toString()));
        }
    }

    @Test
    public void everyKindIsWrittenWithExactlyTheFieldsItIsListedWith() throws Exception {
        long newest = 1_800_000_000L;
        String picture = "https://preview.redd.it/pic.jpg?width=640&amp;format=pjpg&amp;auto=webp&amp;s=abc";
        JSONObject images = new JSONObject().put("images", new JSONArray().put(new JSONObject()
                .put("source", new JSONObject().put("url", picture).put("width", 640).put("height", 320))));
        // Text. A picture. A link with a small picture. Text marked as mature. A link marked as a spoiler.
        archive.post("p0", newest, USER, "text");
        archive.post("p1", newest - 10, USER, "picture").put("is_self", false).put("selftext", "")
                .put("url", "https://i.redd.it/pic.jpg").put("post_hint", "image").put("preview", images);
        archive.post("p2", newest - 20, USER, "link").put("is_self", false).put("selftext", "")
                .put("url", "https://example.com/page").put("domain", "example.com")
                .put("thumbnail", "https://b.thumbs.redditmedia.com/abc.jpg").put("thumbnail_width", 140)
                .put("thumbnail_height", 78);
        archive.post("p3", newest - 30, USER, "mature").put("over_18", true);
        archive.post("p4", newest - 40, USER, "spoiler").put("spoiler", true).put("is_self", false)
                .put("selftext", "").put("url", "https://example.com/other");
        // A removed post, one Reddit still has, and one it knows nothing of.
        archive.post("p5", newest - 50, USER, "removed").put("removed_by_category", "moderator");
        archive.post("p6", newest - 60, USER, "up");
        app.reddit.byId.put("t3_p6", FakeReddit.post("t3_p6", "up"));
        // A comment in a community, one under a post on a profile, and one Reddit still has.
        archive.comment("c0", newest, USER, "in a community");
        archive.comment("c1", newest - 10, USER, "on a profile").put("subreddit", "u_" + USER)
                .put("subreddit_name_prefixed", "u/" + USER);
        archive.comment("c2", newest - 20, USER, "up");
        app.reddit.byId.put("t1_c2", FakeReddit.comment("t1_c2", "up"));

        assertEquals(7, app.scrollPosts(USER).size());
        assertEquals(3, app.scroll(USER).size());

        Map<String, Set<String>> listed = new HashMap<>();
        for (String[] line : lines()) listed.put(line[0], words(line[2]));
        Set<String> seen = new HashSet<>();
        // Reddit had nothing here, so every row in every answer is one this patch wrote.
        for (String answer : app.answers) check(new JSONObject(answer), listed, seen);
        assertEquals("kinds that are listed and were never written", listed.keySet(), seen);
    }

    private static void check(Object value, Map<String, Set<String>> listed, Set<String> seen) throws Exception {
        if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            for (int i = 0; i < array.length(); i++) check(array.get(i), listed, seen);
            return;
        }
        if (!(value instanceof JSONObject)) return;
        JSONObject object = (JSONObject) value;
        Set<String> names = new TreeSet<>();
        for (Iterator<String> keys = object.keys(); keys.hasNext(); ) {
            String name = keys.next();
            names.add(name);
            // The second list of a row's cells holds their kinds and nothing else.
            if (!name.equals("crosspostCells")) check(object.get(name), listed, seen);
        }
        Object kind = object.opt("__typename");
        if (kind instanceof String && listed.containsKey(kind)) {
            assertEquals((String) kind, listed.get(kind), names);
            seen.add((String) kind);
        }
    }
}
