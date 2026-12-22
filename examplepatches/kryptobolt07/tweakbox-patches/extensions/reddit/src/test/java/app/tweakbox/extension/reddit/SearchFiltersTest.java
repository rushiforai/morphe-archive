package app.tweakbox.extension.reddit;

import static org.junit.Assert.*;

import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class SearchFiltersTest {
    private static final PersonalFilters.Selection NONE = PersonalFilters.none("posts");

    private static JSONObject navigation(String pane) throws Exception {
        return new JSONObject().put("behaviors", new JSONArray().put(new JSONObject()
                .put("pane", pane).put("telemetry", new JSONObject())));
    }

    private static JSONObject post(String community, String author, long score, boolean nsfw) throws Exception {
        return new JSONObject().put("id", "t3_a").put("isSelfPost", true).put("isNsfw", nsfw).put("score", score)
                .put("subreddit", new JSONObject().put("name", community))
                .put("authorInfo", new JSONObject().put("name", author))
                .put("flair", new JSONObject().put("text", "Help"));
    }

    private static int bar(String pane, boolean anyCommunity, boolean anyAuthor, boolean adult) throws Exception {
        PersonalFilters.Choices names = new PersonalFilters.Choices();
        names.add("Cats", "Ana");
        names.flairs.add("Help");
        return new PersonalFilters().searchBar(navigation(pane), PersonalFilters.none(pane), names,
                anyCommunity, anyAuthor, adult).length();
    }

    @Test public void eachTabOffersWhatItCanNarrow() throws Exception {
        assertEquals(5, bar("posts", true, true, true));
        assertEquals(4, bar("posts", true, true, false));
        assertEquals("flair takes the place of the community", 5, bar("posts", false, true, true));
        assertEquals(4, bar("posts", true, false, true));
        assertEquals(4, bar("comments", true, true, true));
        assertEquals(4, bar("media", true, true, true));
        assertEquals(0, bar("communities", true, true, true));
        assertEquals(0, bar("people", true, true, true));
    }

    @Test public void operatorsLeaveOutTheScopeAndWhatRedditCannotDo() {
        PersonalFilters.Selection both = NONE.choose(PersonalFilters.COMMUNITY_AXIS, Arrays.asList("Cats", "Dogs"))
                .choose(PersonalFilters.AUTHOR_AXIS, Arrays.asList("Ana"));
        assertEquals("(subreddit:Cats OR subreddit:Dogs) author:\"Ana\"", SearchFilters.terms(both, false, false));
        assertEquals("", SearchFilters.terms(both, true, true));
        assertEquals("flair_name:\"Help me\" nsfw:no self:yes", SearchFilters.terms(NONE.change(0, "TEXT")
                .change(PersonalFilters.NSFW_AXIS, "hide").change(PersonalFilters.FLAIR_AXIS, "Help \"me\""), true, false));
        assertEquals("", SearchFilters.terms(NONE.change(0, "IMAGE").change(PersonalFilters.SCORE_AXIS, "100"), false, false));
        assertEquals("", SearchFilters.terms(NONE.change(0, "TEXT").change(0, ""), false, false));
        assertEquals("nsfw:no (a OR b)", SearchFilters.withTerms("nsfw:no", " a OR b "));
        assertEquals("nsfw:no", SearchFilters.withTerms("nsfw:no", ""));
    }

    @Test public void rowsMatchOnWhatRedditSaid() throws Exception {
        JSONObject row = post("Cats", "Ana", 50, false);
        assertTrue(SearchFilters.matches(NONE, row));
        assertTrue(SearchFilters.matches(NONE.choose(2, Arrays.asList("cats")).change(6, "10").change(5, "hide")
                .change(7, "help").change(0, "TEXT"), row));
        assertFalse(SearchFilters.matches(NONE.choose(2, Arrays.asList("Dogs")), row));
        assertFalse(SearchFilters.matches(NONE.choose(3, Arrays.asList("Sam")), row));
        assertFalse(SearchFilters.matches(NONE.change(6, "100"), row));
        assertTrue(SearchFilters.matches(NONE.change(6, "100"), row.put("isScoreHidden", true)));
        assertFalse(SearchFilters.matches(NONE.change(5, "only"), row));
        assertFalse(SearchFilters.matches(NONE.change(7, "News"), row));
        assertFalse(SearchFilters.matches(NONE.change(0, "IMAGE"), row));
        JSONObject comment = new JSONObject().put("score", 5).put("authorInfo", new JSONObject().put("name", "Sam"))
                .put("postInfo", post("Cats", "Ana", 50, true));
        assertTrue(SearchFilters.matches(NONE.choose(2, Arrays.asList("Cats")).choose(3, Arrays.asList("Sam"))
                .change(5, "only"), comment));
        assertFalse(SearchFilters.matches(NONE.change(6, "10"), comment));
    }

    @Test public void postTypesFollowTheMedia() throws Exception {
        assertEquals("TEXT", SearchFilters.type(new JSONObject().put("isSelfPost", true)));
        assertEquals("LINK", SearchFilters.type(new JSONObject()));
        assertEquals("IMAGE", SearchFilters.type(media("IMAGE")));
        assertEquals("GIF", SearchFilters.type(media("GIFVIDEO")));
        assertEquals("VIDEO", SearchFilters.type(media("VIDEO")));
        assertEquals("EMBED", SearchFilters.type(media("EMBED")));
        assertEquals("GALLERY", SearchFilters.type(media("IMAGE").put("gallery",
                new JSONObject().put("items", new JSONArray().put(new JSONObject())))));
        assertEquals("VIDEO", SearchFilters.type(new JSONObject().put("crosspostRoot",
                new JSONObject().put("post", media("VIDEO")))));
    }

    private static JSONObject media(String hint) throws Exception {
        return new JSONObject().put("media", new JSONObject().put("typeHint", hint));
    }

    @Test public void choicesFollowToAnotherTabLessATypeItLacks() {
        PersonalFilters.Selection text = NONE.change(0, "TEXT").change(5, "hide").choose(3, Arrays.asList("Ana"));
        PersonalFilters.Selection media = text.on("media");
        assertEquals("", media.type);
        assertEquals("hide", media.one(5));
        assertTrue(media.authors.contains("Ana"));
        assertEquals("GIF", NONE.change(0, "GIF").on("media").type);
        assertFalse(text.change(0, "").change(5, "").choose(3, Arrays.asList()).active());
    }

    @Test public void operatorsNeverReachTheReplyOrStayInTheFilters() throws Exception {
        JSONObject payload = new JSONObject().put("variables", new JSONObject().put("filters", new JSONArray()
                .put(new JSONObject().put("key", "subreddit_names").put("value", "Cats"))
                .put(new JSONObject().put("key", SearchFilters.TERMS).put("value", "nsfw:no"))));
        assertEquals("nsfw:no", SearchFilters.take(payload, SearchFilters.TERMS));
        assertFalse(payload.toString().contains("tbx_"));
        assertNull(SearchFilters.take(payload, SearchFilters.TERMS));
        JSONObject reply = new JSONObject().put("query", "nsfw:no cat").put("tabs", new JSONArray()
                .put(new JSONObject().put("query", "nsfw:no cat").put("text", "nsfw:no cats")).put("nsfw:no cat"));
        SearchFilters.replace(reply, "nsfw:no cat", "cat");
        assertEquals("cat", reply.getString("query"));
        assertEquals("cat", reply.getJSONArray("tabs").getJSONObject(0).getString("query"));
        assertEquals("nsfw:no cats", reply.getJSONArray("tabs").getJSONObject(0).getString("text"));
        assertEquals("cat", reply.getJSONArray("tabs").getString(1));
    }

    @Test public void redditsOwnTypeFilterIsPutBack() throws Exception {
        assertEquals("gif", SearchFilters.kind("GIF"));
        assertEquals("", SearchFilters.kind("LINK"));
        for (String before : new String[]{null, "image,gif,video,gallery"}) {
            JSONArray filters = new JSONArray().put(new JSONObject().put("key", "sort").put("value", "gif"));
            if (before != null) filters.put(new JSONObject().put("key", "post_types").put("value", before));
            JSONObject payload = new JSONObject().put("variables", new JSONObject().put("filters", filters));
            assertEquals(before, SearchFilters.ask(payload, "gif"));
            assertEquals(2, filters.length());
            assertEquals("gif", filters.getJSONObject(1).getString("value"));
            JSONObject reply = new JSONObject().put("state", new JSONObject().put("filters", filters));
            SearchFilters.unask(reply, "gif", before);
            assertEquals(before == null ? 1 : 2, filters.length());
            assertEquals("gif", filters.getJSONObject(0).getString("value"));
            if (before != null) assertEquals(before, filters.getJSONObject(1).getString("value"));
        }
    }
}
