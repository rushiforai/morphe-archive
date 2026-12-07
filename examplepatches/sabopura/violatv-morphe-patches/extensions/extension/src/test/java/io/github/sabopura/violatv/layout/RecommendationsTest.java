package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mockStatic;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.nio.charset.StandardCharsets;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** Hide channels and categories from recommendations: the listed ones leave the recommendations' lists, nothing else does. */
public class RecommendationsTest {
    /**
     * A page of Home's feed in the shape Twitch 32.2.0's bundle asks for (MwebVerticalFeedItemsQuery), cut down: a
     * stream whose collaborator is someone else, a clip with a guest, a video, an ad, a recap and a shelf.
     */
    private static final String FEED = "{\"data\":{\"feedItems\":{\"id\":\"f\",\"fallbackCursor\":\"next\",\"isEndOfContent\":false,"
            + "\"pageInfo\":{\"hasNextPage\":true},\"edges\":["
            + "{\"id\":\"1\",\"cursor\":\"a\",\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"id\":\"s1\","
            + "\"broadcaster\":{\"id\":\"u1\",\"login\":\"loud_one\",\"displayName\":\"Loud_One\","
            + "\"channel\":{\"collaboration\":{\"collaborators\":[{\"user\":{\"login\":\"partner\"}}]}}},"
            + "\"game\":{\"id\":\"g1\",\"displayName\":\"Fortnite\",\"slug\":\"fortnite\"}}}},"
            + "{\"id\":\"2\",\"cursor\":\"b\",\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"id\":\"s2\","
            + "\"broadcaster\":{\"id\":\"u2\",\"login\":\"nightowl\",\"displayName\":\"夜ふかし\","
            + "\"channel\":{\"collaboration\":{\"collaborators\":[{\"user\":{\"login\":\"loud_one\"}}]}}},"
            + "\"game\":{\"id\":\"g2\",\"displayName\":\"雑談\",\"slug\":\"just-chatting\"}}}},"
            + "{\"id\":\"3\",\"cursor\":\"c\",\"node\":{\"__typename\":\"FeedClip\",\"content\":{\"id\":\"c1\",\"video\":{\"id\":\"v9\"},"
            + "\"broadcaster\":{\"id\":\"u3\",\"login\":\"clipper\",\"displayName\":\"Clipper\"},\"game\":{\"id\":\"g3\",\"displayName\":\"Minecraft\",\"slug\":\"minecraft\"},"
            + "\"guestStarParticipants\":{\"guests\":[{\"login\":\"loud_one\"}]}}}},"
            + "{\"id\":\"4\",\"cursor\":\"d\",\"node\":{\"__typename\":\"FeedVideo\",\"video\":{\"id\":\"v1\","
            + "\"owner\":{\"id\":\"u4\",\"login\":\"vodder\",\"displayName\":\"Vodder\"},\"game\":{\"id\":\"g4\",\"displayName\":\"Elden Ring\",\"slug\":\"elden-ring\"}}}},"
            + "{\"id\":\"5\",\"cursor\":\"e\",\"node\":{\"__typename\":\"FeedAd\",\"id\":\"ad\",\"type\":\"VIDEO\"}},"
            + "{\"id\":\"6\",\"cursor\":\"f\",\"node\":{\"__typename\":\"FeedRecap\",\"id\":\"recap\"}},"
            + "{\"id\":\"7\",\"cursor\":\"g\",\"node\":{\"__typename\":\"FeedShelf\",\"title\":\"More\",\"items\":["
            + "{\"__typename\":\"FeedStream\",\"content\":{\"id\":\"s3\",\"broadcaster\":{\"login\":\"loud_one\"},\"game\":{\"slug\":\"fortnite\"}}},"
            + "{\"__typename\":\"FeedClip\",\"content\":{\"id\":\"c4\",\"broadcaster\":{\"login\":\"quiet\"},\"game\":{\"id\":\"g9\",\"isMature\":false}}}]}},"
            + "\"broken\","
            + "{\"id\":\"8\"}]}},"
            + "\"extensions\":{\"durationMilliseconds\":80,\"operationName\":\"MwebVerticalFeedItemsQuery\"}}";

    private static String category(String operation, String connection, String... logins) {
        StringBuilder edges = new StringBuilder();
        for (int i = 0; i < logins.length; i++) {
            if (i > 0) edges.append(',');
            String owner = connection.equals("videos") ? "owner" : "broadcaster";
            edges.append("{\"cursor\":\"cur").append(i).append("\",\"node\":{\"id\":\"n").append(i).append("\",\"").append(owner)
                    .append("\":{\"login\":\"").append(logins[i]).append("\"},\"game\":{\"name\":\"Fortnite\",\"slug\":\"fortnite\"}}}");
        }
        return "{\"data\":{\"game\":{\"id\":\"g1\",\"" + connection + "\":{\"edges\":[" + edges + "],\"pageInfo\":{\"hasNextPage\":true}}}},"
                + "\"extensions\":{\"operationName\":\"" + operation + "\"}}";
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static String response(String body) {
        byte[] sent = bytes(body), got = Recommendations.response(sent);
        return got == sent ? null : new String(got, StandardCharsets.UTF_8);
    }

    private static JSONObject feedItems(String body) throws JSONException {
        return new JSONObject(body).getJSONObject("data").getJSONObject("feedItems");
    }

    private static String ids(String body) throws JSONException {
        JSONArray edges = feedItems(body).getJSONArray("edges");
        StringBuilder ids = new StringBuilder();
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            ids.append(edge == null ? "x" : edge.getString("id"));
        }
        return ids.toString();
    }

    private static JSONArray edges(String body, String connection) throws JSONException {
        return new JSONObject(body).getJSONObject("data").getJSONObject("game").getJSONObject(connection).getJSONArray("edges");
    }

    @Test
    public void listedChannelsLeaveEveryKindOfFeedItem() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "LOUD_ONE", "clipper", "@Vodder");
        String changed = response(FEED);
        // The stream, the clip and the video go; the ad, the recap, the shelf and what is no item stay.
        assertEquals("2567x8", ids(changed));
        JSONArray shelf = feedItems(changed).getJSONArray("edges").getJSONObject(3).getJSONObject("node").getJSONArray("items");
        assertEquals(1, shelf.length());
        assertEquals("c4", shelf.getJSONObject(0).getJSONObject("content").getString("id"));
        // The feed pages on from its own cursor, which stays.
        assertEquals("next", feedItems(changed).getString("fallbackCursor"));
        assertTrue(feedItems(changed).getJSONObject("pageInfo").getBoolean("hasNextPage"));
    }

    @Test
    public void aCollaboratorOrAGuestIsNoItem() throws JSONException {
        // loud_one is nightowl's collaborator and the clip's guest: those streams and clips are not of loud_one.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "partner");
        assertNull(response(FEED));
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        String changed = response(FEED);
        assertEquals("234567x8", ids(changed));
        JSONObject nightowl = feedItems(changed).getJSONArray("edges").getJSONObject(0).getJSONObject("node").getJSONObject("content");
        assertEquals("loud_one", nightowl.getJSONObject("broadcaster").getJSONObject("channel").getJSONObject("collaboration")
                .getJSONArray("collaborators").getJSONObject(0).getJSONObject("user").getString("login"));
        JSONObject clip = feedItems(changed).getJSONArray("edges").getJSONObject(1).getJSONObject("node").getJSONObject("content");
        assertEquals(1, clip.getJSONObject("guestStarParticipants").getJSONArray("guests").length());
    }

    @Test
    public void aShelfLeftWithNothingGoes() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one", "quiet");
        // An empty shelf would be drawn as an empty row.
        assertEquals("23456x8", ids(response(FEED)));
        // An empty shelf as it came stays as it came.
        String empty = FEED.replace("\"items\":[", "\"items\":[],\"was\":[");
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "nobody");
        assertNull(response(empty));
    }

    @Test
    public void aChannelIsFoundByItsDisplayNameToo() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, " 夜ふかし ");
        assertEquals("134567x8", ids(response(FEED)));
    }

    @Test
    public void namesThatDifferOnlyByAnUnderscoreAreTwoChannels() {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loudone");
        assertNull(response(FEED));
        assertEquals("loud_one", Recommendations.channel(" @Loud_One "));
    }

    /** A name typed in full-width letters, as a Japanese keyboard may, is the same channel (QA 1.1.0, R1a-4). */
    @Test
    public void aFullWidthNameIsTheSameChannel() {
        assertEquals("loud_one", Recommendations.channel("＠Ｌｏｕｄ＿Ｏｎｅ"));
    }

    @Test
    public void listedCategoriesLeaveTheFeedByTheirNameOrTheirSlug() throws JSONException {
        // Just Chatting reads 雑談 in Japanese: its slug is just-chatting either way.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES, "Just Chatting", "elden  ring", "  ", "FORTNITE");
        String changed = response(FEED);
        assertEquals("3567x8", ids(changed));
        // The shelf's clip names its category by id alone, so it stays.
        assertEquals(1, feedItems(changed).getJSONArray("edges").getJSONObject(3).getJSONObject("node").getJSONArray("items").length());
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES, "雑談", "minecraft");
        assertEquals("14567x8", ids(response(FEED)));
    }

    @Test
    public void namesAreComparedWithoutMakingTwoOne() {
        assertEquals("just chatting", Recommendations.category("  Just   Chatting "));
        // A phone's other spaces (a full-width one, a no-break one) count as spaces too (QA 1.1.0, Q6-W8).
        assertEquals("just chatting", Recommendations.category("\u3000Just\u00A0\u3000Chatting\u00A0"));
        assertEquals("mochi_1", Recommendations.channel("\u3000@\u00A0Mochi_1\u3000"));
        assertEquals("just-chatting", Recommendations.slug("Just Chatting"));
        assertEquals("just-chatting", Recommendations.slug("just-chatting"));
        assertEquals("tom-clancys-rainbow-six-siege", Recommendations.slug("Tom Clancy's Rainbow Six Siege"));
        assertEquals("pokemon-legends-arceus", Recommendations.slug("Pokémon Legends: Arceus"));
        assertEquals("", Recommendations.slug("--"));
        // Words joined or apart are two names.
        assertFalse(Recommendations.category("foo bar").equals(Recommendations.category("foobar")));
        assertFalse(Recommendations.OPERATIONS.contains("MwebFollowingTabSections"));
    }

    @Test
    public void theChannelsYouFollowAreLeftAlone() {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        // The list of followed channels above the feed (sorted by recommendation, but yours).
        String followed = "{\"data\":{\"sideNav\":{\"sections\":{\"edges\":[{\"node\":{\"content\":{\"edges\":["
                + "{\"node\":{\"__typename\":\"Stream\",\"broadcaster\":{\"login\":\"loud_one\"}}}]}}}]}}},"
                + "\"extensions\":{\"operationName\":\"MwebFeedFollowedChannelsRecs\"}}";
        assertNull(response(followed));
        assertFalse(Recommendations.OPERATIONS.contains("MwebFeedFollowedChannelsRecs"));
    }

    @Test
    public void aCategorysListsKeepEveryCursorSoTheyPageOn() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one", "other");
        // Twitch pages a category's clips and videos from its last edge's cursor and skips an edge with no item.
        for (String[] list : new String[][]{{"BrowseCategoryClips", "clips"}, {"BrowseCategoryVideos", "videos"}, {"BrowseCategoryStreams", "streams"}}) {
            JSONArray edges = edges(response(category(list[0], list[1], "fine", "loud_one", "other")), list[1]);
            assertEquals(3, edges.length());
            assertEquals("n0", edges.getJSONObject(0).getJSONObject("node").getString("id"));
            assertTrue(edges.getJSONObject(1).isNull("node"));
            assertTrue(edges.getJSONObject(2).isNull("node"));
            // The last edge, hidden, still says where the next page starts.
            assertEquals("cur2", edges.getJSONObject(2).getString("cursor"));
        }
        // A page all hidden still pages on.
        JSONArray all = edges(response(category("BrowseCategoryClips", "clips", "loud_one", "other")), "clips");
        assertEquals(2, all.length());
        assertEquals("cur1", all.getJSONObject(1).getString("cursor"));
    }

    @Test
    public void aCategorysOwnPageKeepsItsCategory() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES, "Fortnite");
        assertNull(response(category("BrowseCategoryStreams", "streams", "fine")));
        String clips = "{\"data\":{\"feedItems\":{\"fallbackCursor\":\"x\",\"edges\":[{\"id\":\"1\",\"node\":{\"__typename\":\"FeedClip\",\"content\":"
                + "{\"broadcaster\":{\"login\":\"loud_one\"},\"game\":{\"displayName\":\"Fortnite\",\"slug\":\"fortnite\"}}}}]}},"
                + "\"extensions\":{\"operationName\":\"BrowseCategoryRecommendedClips\"}}";
        assertNull(response(clips));
        // Its clips recommended there come as a feed's page, paged by its own cursor: a listed channel's clip goes.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        assertEquals("", ids(response(clips)));
    }

    @Test
    public void theShelfOfACategorysClipsLosesTheirEdges() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        // The shelf pages no further and reads each edge's item as there.
        JSONArray edges = edges(response(category("CategoryClipsShelf", "clips", "loud_one", "fine")), "clips");
        assertEquals(1, edges.length());
        assertEquals("n1", edges.getJSONObject(0).getJSONObject("node").getString("id"));
        assertNull(response(category("CategoryClipsShelf", "clips", "fine")));
    }

    @Test
    public void aJsonNullIsNoName() {
        // Android's org.json reads a JSON null as the text "null"; a channel called null is not one.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "null");
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES, "null");
        String nulls = "{\"data\":{\"feedItems\":{\"edges\":[{\"id\":\"1\",\"node\":{\"__typename\":\"FeedStream\",\"content\":"
                + "{\"broadcaster\":{\"login\":null,\"displayName\":null},\"game\":{\"name\":null,\"displayName\":null,\"slug\":null}}}},"
                + "{\"id\":\"2\",\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"broadcaster\":null,\"game\":null}}},"
                + "{\"id\":\"3\",\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"broadcaster\":{\"login\":\"\"}}}},"
                + "{\"id\":\"4\",\"node\":null}]}},"
                + "\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}";
        assertNull(response(nulls));
    }

    @Test
    public void otherAnswersAreLeftAsTheyCame() {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        String browse = category("BrowseCategoryStreams", "streams", "loud_one");
        // Search and the channels you follow are yours to see.
        assertNull(response(browse.replace("BrowseCategoryStreams", "SearchResultsPage")));
        assertNull(response(browse.replace("BrowseCategoryStreams", "MwebFollowingTabSections")));
        assertNull(response(browse.replace(",\"extensions\":{\"operationName\":\"BrowseCategoryStreams\"}", "")));
        // An answer without the parts it should have.
        assertNull(response("{\"data\":{\"game\":null},\"extensions\":{\"operationName\":\"BrowseCategoryStreams\"}}"));
        assertNull(response("{\"data\":{\"game\":{\"streams\":{}}},\"extensions\":{\"operationName\":\"BrowseCategoryStreams\"}}"));
        assertNull(response("{\"errors\":[],\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}"));
        assertNull(response("{\"data\":{\"feedItems\":{}},\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}"));
        byte[] image = {(byte) 0x89, 'P', 'N', 'G'}, empty = {};
        assertSame(image, Recommendations.response(image));
        assertSame(empty, Recommendations.response(empty));
        assertNull(Recommendations.response(null));
    }

    @Test
    public void answersSentTogetherAreEachLookedAt() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        String browse = category("BrowseCategoryStreams", "streams", "loud_one", "fine");
        // Another query with a game in its answer, and one that does not say which query it answers.
        String other = browse.replace("BrowseCategoryStreams", "ChannelProfileHome");
        String unnamed = browse.replace(",\"extensions\":{\"operationName\":\"BrowseCategoryStreams\"}", "");
        JSONArray answers = new JSONArray(response("[" + other + "," + unnamed + "," + browse + "]"));
        assertFalse(answers.getJSONObject(0).getJSONObject("data").getJSONObject("game").getJSONObject("streams").getJSONArray("edges").getJSONObject(0).isNull("node"));
        assertFalse(answers.getJSONObject(1).getJSONObject("data").getJSONObject("game").getJSONObject("streams").getJSONArray("edges").getJSONObject(0).isNull("node"));
        assertTrue(answers.getJSONObject(2).getJSONObject("data").getJSONObject("game").getJSONObject("streams").getJSONArray("edges").getJSONObject(0).isNull("node"));
    }

    @Test
    public void offOrWithEmptyListsNothingIsRead() {
        byte[] feed = bytes(FEED);
        assertSame(feed, Recommendations.response(feed));
        assertSame(FEED, Recommendations.preload(FEED));
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        Switches.set(Features.INTERFACE_HIDE_RECOMMENDED, false);
        assertSame(feed, Recommendations.response(feed));
        assertSame(FEED, Recommendations.preload(FEED));
    }

    @Test
    public void theFeedsFirstPageIsChangedWhicheverWayItIsHandedOver() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        String preload = FEED.replace(",\"extensions\":{\"durationMilliseconds\":80,\"operationName\":\"MwebVerticalFeedItemsQuery\"}", "");
        assertEquals("234567x8", ids((String) Recommendations.preload(preload)));
        String other = preload.replace("loud_one", "someone").replace("Loud_One", "Someone");
        assertSame(other, Recommendations.preload(other));
        // While React Native waits for it, the wait answers with a marker, which goes on as it is.
        Object suspended = new Object();
        assertSame(suspended, Recommendations.preload(suspended));
        assertNull(Recommendations.preload(null));
        assertEquals("not json", Recommendations.preload("not json"));
        assertEquals("{}", Recommendations.preload("{}"));
    }

    @Test
    public void thePreloadedFirstPageIsTheQuerysDataUnwrapped() throws JSONException {
        // The app writes the preloaded page as the query's data: feedItems at the top, with no "data" around it.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        String unwrapped = FEED.substring("{\"data\":".length(), FEED.lastIndexOf(",\"extensions\""));
        assertEquals("234567x8", ids("{\"data\":" + Recommendations.preload(unwrapped) + "}"));
    }

    @Test
    public void aPageOfAListedCategorysOwnClipsKeepsThem() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES, "Fortnite");
        String clip = "{\"id\":\"%s\",\"cursor\":\"%s\",\"node\":{\"__typename\":\"FeedClip\",\"content\":{\"id\":\"c%s\","
                + "\"broadcaster\":{\"login\":\"%s\"},\"game\":{\"displayName\":\"Fortnite\",\"slug\":\"fortnite\"}}}}";
        String page = "{\"data\":{\"feedItems\":{\"fallbackCursor\":\"next\",\"edges\":["
                + String.format(clip, "1", "a", "1", "someone") + "," + String.format(clip, "2", "b", "2", "loud_one")
                + ",{\"id\":\"3\",\"cursor\":\"c\",\"node\":{\"__typename\":\"FeedAd\",\"id\":\"ad\"}}]}},"
                + "\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}";
        // The category's page asked for its clips: they all stay.
        assertNull(response(page));
        // A listed channel still leaves it.
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        assertEquals("13", ids(response(page)));
    }

    @Test
    public void theListsAreReadAgainOnceSaved() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        assertEquals("234567x8", ids(response(FEED)));
        assertEquals("234567x8", ids(response(FEED)));
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "quiet");
        String changed = response(FEED);
        assertEquals("1234567x8", ids(changed));
        assertEquals(1, feedItems(changed).getJSONArray("edges").getJSONObject(6).getJSONObject("node").getJSONArray("items").length());
    }

    @Test
    public void aBrokenAnswerPassesAsItCameAndTheFeatureGoesOn() throws JSONException {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        // Cut off mid-way, after the name of its query.
        byte[] broken = bytes("{\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"},\"data\":{\"feedItems\":{\"edges\":[{\"id\":");
        assertSame(broken, Recommendations.response(broken));
        byte[] trailing = bytes(FEED + "{}");
        assertSame(trailing, Recommendations.response(trailing));
        String cut = FEED.substring(0, FEED.length() / 2);
        assertSame(cut, Recommendations.preload(cut));
        // Nested past what can be read.
        StringBuilder deep = new StringBuilder("{\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"},\"data\":");
        for (int i = 0; i < 100_000; i++) deep.append('[');
        byte[] nested = bytes(deep.toString());
        assertSame(nested, Recommendations.response(nested));
        // The feature is still on: the next answer loses its listed channel.
        assertFalse(Guard.failed(Features.INTERFACE_HIDE_RECOMMENDED));
        assertEquals("234567x8", ids(response(FEED)));
    }

    @Test
    public void tooMuchIsLeftAsItCame() {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        StringBuilder padding = new StringBuilder();
        while (padding.length() <= Recommendations.MAX_LENGTH) padding.append("          ");
        String big = FEED.replace("\"id\":\"f\"", "\"id\":\"" + padding + "\"");
        byte[] bigBytes = bytes(big);
        assertSame(bigBytes, Recommendations.response(bigBytes));
        assertSame(big, Recommendations.preload(big));
        // More items in one list than a page ever has.
        String[] logins = new String[Recommendations.MAX_ITEMS + 1];
        java.util.Arrays.fill(logins, "loud_one");
        assertNull(response(category("BrowseCategoryStreams", "streams", logins)));
        StringBuilder items = new StringBuilder("{\"__typename\":\"FeedStream\",\"content\":{\"broadcaster\":{\"login\":\"loud_one\"}}}");
        for (int i = 0; i < Recommendations.MAX_ITEMS; i++) items.append(",{\"__typename\":\"FeedAd\"}");
        String shelf = "{\"data\":{\"feedItems\":{\"edges\":[{\"id\":\"1\",\"node\":{\"__typename\":\"FeedShelf\",\"items\":[" + items + "]}}]}},"
                + "\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}";
        assertNull(response(shelf));
        // A feed page that long, even with a listed channel's stream on it.
        StringBuilder edges = new StringBuilder("{\"id\":\"0\",\"node\":{\"__typename\":\"FeedStream\",\"content\":{\"broadcaster\":{\"login\":\"loud_one\"}}}}");
        for (int i = 0; i < Recommendations.MAX_ITEMS; i++) edges.append(",{\"id\":\"x\"}");
        assertNull(response("{\"data\":{\"feedItems\":{\"edges\":[" + edges + "]}},\"extensions\":{\"operationName\":\"MwebVerticalFeedItemsQuery\"}}"));
    }

    @Test
    public void aFailureHandsTheAnswerOver() {
        Switches.list(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS, "loud_one");
        byte[] feed = bytes(FEED);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_HIDE_RECOMMENDED)).thenThrow(new IllegalStateException("no settings"));
            // Without self-repair (the mock answers it off), each call fails on its own and hands the page over.
            assertSame(FEED, Recommendations.preload(FEED));
            assertSame(feed, Recommendations.response(feed));
        }
    }
}
