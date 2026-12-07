package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

/** G3 on the React Native home: Continue Watching and offline channels leave Twitch's answers, nothing else does. */
public class HomeResponsesTest {
    /** Following's sections as Twitch 31.9.0 receives them, cut down to what the home reads (Sabopura's sample). */
    private static final String TAB = "{\"data\":{\"user\":{\"id\":\"1\","
            + "\"follows\":{\"edges\":[{\"cursor\":\"c\",\"__typename\":\"FollowEdge\"}]},"
            + "\"followedGames\":{\"nodes\":[{\"id\":\"509658\",\"displayName\":\"雑談\"}]},"
            + "\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v1\",\"title\":\"\\\"quoted\\\" / title\"}}]},"
            + "\"followedLiveUsers\":{\"edges\":[{\"node\":{\"id\":\"9\",\"stream\":{\"id\":\"s\",\"viewersCount\":12}}}]}}},"
            + "\"extensions\":{\"durationMilliseconds\":41,\"operationName\":\"MwebFollowingTabSections\"}}";

    /** The shape of Twitch 32.2.0's MwebFollowedOfflineChannelsQuery, as its bundle asks for it. */
    private static final String OFFLINE = "{\"data\":{\"user\":{\"id\":\"1\",\"follows\":{"
            + "\"pageInfo\":{\"hasNextPage\":true,\"endCursor\":\"e\"},\"edges\":["
            + "{\"cursor\":\"a\",\"node\":{\"id\":\"10\",\"lastBroadcast\":{\"id\":\"b\"},\"stream\":null}},"
            + "{\"cursor\":\"b\",\"node\":{\"id\":\"11\",\"lastBroadcast\":{\"id\":\"c\"},\"stream\":{\"id\":\"s\"}}},"
            + "{\"cursor\":\"c\",\"node\":{\"id\":\"12\",\"lastBroadcast\":{\"id\":null},\"stream\":null}}]}},"
            + "\"currentUser\":{\"id\":\"1\",\"followedVideos\":{\"edges\":[{\"node\":{\"id\":\"v\"}}]}}}}";

    /** The feed's Continue Watching card (ContinueWatchingFeedVod in Twitch 32.2.0's bundle). */
    private static final String CARD = "{\"data\":{\"currentUser\":{\"id\":\"1\",\"viewedVideos\":{\"edges\":[{\"history\":{\"position\":30},"
            + "\"node\":{\"id\":\"v\"}}]}}},\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}}";

    private static JSONObject user(String body) throws JSONException {
        return new JSONObject(body).getJSONObject("data").getJSONObject("user");
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    /** The changed answer as text, or null when [body] came back as it was. */
    private static String without(String body) throws JSONException {
        byte[] sent = bytes(body), got = HomeResponses.without(sent);
        return got == sent ? null : new String(got, StandardCharsets.UTF_8);
    }

    @Test
    public void continueWatchingLeavesFollowingAndTheRestStays() throws JSONException {
        String changed = without(TAB);
        JSONObject user = user(changed);
        assertEquals(0, user.getJSONObject("viewedVideos").getJSONArray("edges").length());
        assertEquals("雑談", user.getJSONObject("followedGames").getJSONArray("nodes").getJSONObject(0).getString("displayName"));
        assertEquals(12, user.getJSONObject("followedLiveUsers").getJSONArray("edges").getJSONObject(0)
                .getJSONObject("node").getJSONObject("stream").getInt("viewersCount"));
        // "Is anyone followed" keeps its answer.
        assertEquals("c", user.getJSONObject("follows").getJSONArray("edges").getJSONObject(0).getString("cursor"));
        assertEquals("MwebFollowingTabSections", new JSONObject(changed).getJSONObject("extensions").getString("operationName"));
    }

    @Test
    public void theFeedsContinueWatchingCardIsLeftWithoutAVideo() throws JSONException {
        JSONObject current = new JSONObject(without(CARD)).getJSONObject("data").getJSONObject("currentUser");
        assertEquals(0, current.getJSONObject("viewedVideos").getJSONArray("edges").length());
        // The same videos asked for by another query are that screen's.
        assertNull(without(CARD.replace("ContinueWatchingFeedVod", "VideoHistory")));
        assertNull(without(CARD.replace(",\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}", "")));
    }

    @Test
    public void videosAskedForByAnotherScreenAreLeftAlone() throws JSONException {
        String browse = "{\"data\":{\"user\":{\"id\":\"1\",\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v\"}}]}}}}";
        assertNull(without(browse));
        String empty = "{\"data\":{\"user\":{\"followedLiveUsers\":{\"edges\":[]},\"viewedVideos\":{\"edges\":[]}}}}";
        assertNull(without(empty));
    }

    @Test
    public void offlineChannelsLeaveTheListAndLiveOnesStay() throws JSONException {
        JSONObject root = new JSONObject(without(OFFLINE));
        JSONObject follows = root.getJSONObject("data").getJSONObject("user").getJSONObject("follows");
        assertEquals(1, follows.getJSONArray("edges").length());
        assertEquals("11", follows.getJSONArray("edges").getJSONObject(0).getJSONObject("node").getString("id"));
        // No further page is asked for: it would only bring more channels to drop.
        assertFalse(follows.getJSONObject("pageInfo").getBoolean("hasNextPage"));
        assertEquals("e", follows.getJSONObject("pageInfo").getString("endCursor"));
        assertEquals(1, root.getJSONObject("data").getJSONObject("currentUser").getJSONObject("followedVideos").getJSONArray("edges").length());
    }

    @Test
    public void aPageWithoutOfflineChannelsIsLeftAlone() throws JSONException {
        String live = "{\"data\":{\"user\":{\"follows\":{\"pageInfo\":{\"hasNextPage\":true},\"edges\":["
                + "{\"node\":{\"id\":\"11\",\"lastBroadcast\":{\"id\":\"c\"},\"stream\":{\"id\":\"s\"}}}]}}}}";
        assertNull(without(live));
        // A page without pageInfo still loses its offline channels.
        String bare = "{\"data\":{\"user\":{\"follows\":{\"edges\":[{\"node\":{\"id\":\"10\",\"lastBroadcast\":{},\"stream\":null}}]}}}}";
        assertEquals(0, user(without(bare)).getJSONObject("follows").getJSONArray("edges").length());
    }

    @Test
    public void aFollowedAccountThatIsGoneDoesNotKeepTheOfflineList() throws JSONException {
        String page = "{\"data\":{\"user\":{\"follows\":{\"pageInfo\":{\"hasNextPage\":false},\"edges\":["
                + "{\"cursor\":\"a\",\"node\":null},"
                + "{\"cursor\":\"b\",\"node\":{\"id\":\"10\",\"lastBroadcast\":{\"id\":\"b\"},\"stream\":null}},"
                + "{\"cursor\":\"c\",\"node\":{\"id\":\"11\",\"lastBroadcast\":{\"id\":\"c\"},\"stream\":{\"id\":\"s\"}}}]}}}}";
        JSONArray edges = user(without(page)).getJSONObject("follows").getJSONArray("edges");
        assertEquals(1, edges.length());
        assertEquals("11", edges.getJSONObject(0).getJSONObject("node").getString("id"));
        // Nothing but gone accounts tells nothing about what the list is.
        assertNull(without("{\"data\":{\"user\":{\"follows\":{\"edges\":[{\"cursor\":\"a\",\"node\":null}]}}}}"));
        // A list of channels that don't name a last broadcast is another screen's.
        assertNull(without("{\"data\":{\"user\":{\"follows\":{\"edges\":[{\"node\":{\"id\":\"10\",\"stream\":null}}]}}}}"));
    }

    @Test
    public void queriesAnsweredTogetherAreEachLookedAt() throws JSONException {
        String other = "{\"data\":{\"requestInfo\":{\"countryCodeAlpha2\":\"JP\"}}}";
        JSONArray answers = new JSONArray(without("[" + other + "," + TAB + "," + OFFLINE + ",7]"));
        assertEquals(4, answers.length());
        assertEquals("JP", answers.getJSONObject(0).getJSONObject("data").getJSONObject("requestInfo").getString("countryCodeAlpha2"));
        assertEquals(0, answers.getJSONObject(1).getJSONObject("data").getJSONObject("user").getJSONObject("viewedVideos").getJSONArray("edges").length());
        assertEquals(1, answers.getJSONObject(2).getJSONObject("data").getJSONObject("user").getJSONObject("follows").getJSONArray("edges").length());
        assertNull(without("[" + other + "]"));
    }

    @Test
    public void answersOfAnotherShapeAreLeftAlone() throws JSONException {
        assertNull(without("{\"errors\":[{\"message\":\"service timeout\"}]}"));
        assertNull(without("{\"data\":null}"));
        assertNull(without("{\"data\":{\"user\":null}}"));
        assertNull(without("{\"data\":{\"user\":{\"followedLiveUsers\":null,\"viewedVideos\":{\"edges\":null},\"follows\":{\"edges\":[null]}}}}"));
        assertNull(without("\"text\""));
        assertNull(without(TAB + "\n" + TAB));
        assertEquals(0, user(without(TAB + " \r\n")).getJSONObject("viewedVideos").getJSONArray("edges").length());
    }

    @Test(expected = JSONException.class)
    public void aBrokenBodyIsReportedNotGuessedAt() throws JSONException {
        HomeResponses.without(bytes("{\"data\":{\"user\":{\"viewedVideos\":{\"edges\":[{\"id\":"));
    }

    @Test
    public void bodiesWithoutAHiddenPartComeBackUnparsed() throws JSONException {
        byte[] feed = bytes("{\"data\":{\"feedItems\":{\"edges\":[]}}}"), image = {(byte) 0x89, 'P', 'N', 'G'}, empty = {};
        assertSame(feed, HomeResponses.without(feed));
        assertSame(image, HomeResponses.without(image));
        assertSame(empty, HomeResponses.without(empty));
        assertNull(HomeResponses.without((byte[]) null));
        // The name is there but the section is already empty: nothing to write back.
        byte[] bare = bytes("{\"data\":{\"user\":{\"followedLiveUsers\":{\"edges\":[]},\"viewedVideos\":{\"edges\":[]}}}}");
        assertSame(bare, HomeResponses.without(bare));
        byte[] changed = HomeResponses.without(bytes(TAB));
        assertEquals(0, user(new String(changed, StandardCharsets.UTF_8)).getJSONObject("viewedVideos").getJSONArray("edges").length());
        assertTrue(HomeResponses.without(bytes(OFFLINE)).length < bytes(OFFLINE).length);
    }

    private static boolean holds(String body, String name) {
        return GqlAnswers.holds(bytes(body), name);
    }

    @Test
    public void aPartIsFoundByItsQuotedNameOnly() {
        assertTrue(holds(TAB, HomeResponses.VIDEOS));
        assertFalse(holds(TAB, HomeResponses.OFFLINE));
        assertTrue(holds(OFFLINE, HomeResponses.OFFLINE));
        assertTrue(holds("\"viewedVideos\"", HomeResponses.VIDEOS));
        assertFalse(holds("{\"viewedVideosCount\":3}", HomeResponses.VIDEOS));
        assertFalse(holds("{\"unviewedVideos\":3}", HomeResponses.VIDEOS));
        assertFalse(holds("{\"viewedVideo\":3}", HomeResponses.VIDEOS));
        assertFalse(holds("viewedVideos", HomeResponses.VIDEOS));
        assertFalse(holds("\"", HomeResponses.VIDEOS));
    }

    /** Turbo's button as Twitch 32.2.0's bundle asks for it (TurboUpsellButton): offers open to you, or not. */
    private static final String TURBO = "{\"data\":{\"subscriptionProduct\":{\"id\":\"p\",\"self\":{\"benefit\":null},\"offers\":["
            + "{\"id\":\"o1\",\"eligibility\":{\"isEligible\":true}},{\"id\":\"o2\",\"eligibility\":{\"isEligible\":false}},"
            + "null,{\"id\":\"o3\"}]}},\"extensions\":{\"operationName\":\"TurboUpsellButton\"}}";

    private static JSONArray offers(JSONObject answer) throws JSONException {
        return answer.getJSONObject("data").getJSONObject("subscriptionProduct").getJSONArray("offers");
    }

    @Test
    public void turbosButtonIsToldNoOfferIsOpenToYou() throws JSONException {
        JSONArray offers = offers(new JSONObject(new String(HomeResponses.withoutTurboOffers(bytes(TURBO)), StandardCharsets.UTF_8)));
        assertFalse(offers.getJSONObject(0).getJSONObject("eligibility").getBoolean("isEligible"));
        assertFalse(offers.getJSONObject(1).getJSONObject("eligibility").getBoolean("isEligible"));
        assertEquals("o3", offers.getJSONObject(3).getString("id"));
        // Queries answered together: each is looked at.
        JSONArray both = new JSONArray(new String(HomeResponses.withoutTurboOffers(bytes("[" + TAB + "," + TURBO + "]")), StandardCharsets.UTF_8));
        assertFalse(offers(both.getJSONObject(1)).getJSONObject(0).getJSONObject("eligibility").getBoolean("isEligible"));
    }

    @Test
    public void otherAnswersAboutTurboAreLeftAlone() throws JSONException {
        // The purchase screen asks for the same offers by another query; it keeps them.
        byte[] tray = bytes(TURBO.replace("\"operationName\":\"TurboUpsellButton\"", "\"operationName\":\"MWebTurboSubscriptionProduct\",\"from\":\"TurboUpsellButton\""));
        assertSame(tray, HomeResponses.withoutTurboOffers(tray));
        byte[] closed = bytes(TURBO.replace("true", "false"));
        assertSame(closed, HomeResponses.withoutTurboOffers(closed));
        byte[] none = bytes("{\"data\":{\"subscriptionProduct\":null},\"extensions\":{\"operationName\":\"TurboUpsellButton\"}}");
        assertSame(none, HomeResponses.withoutTurboOffers(none));
        byte[] feed = bytes(TAB), image = {(byte) 0x89, 'P', 'N', 'G'};
        assertSame(feed, HomeResponses.withoutTurboOffers(feed));
        assertSame(image, HomeResponses.withoutTurboOffers(image));
        assertNull(HomeResponses.withoutTurboOffers(null));
    }
}
