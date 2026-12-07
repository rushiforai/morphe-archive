package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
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

/** Live channels you follow in your order: the live channels move among their own places, nothing else does. */
public class FollowingOrderTest {
    /**
     * The Following tab's answer in the shape Twitch 32.2.0's bundle asks for (MwebFollowingTabSections), cut down:
     * a: alpha, 50 viewers; b: nightowl (shown as 夜ふかし), 900; c: a channel whose stream ended; d: zed, 5; e: an account
     * that is gone; f: beta_x, no count and no display name; g: no channel at all.
     */
    private static final String FOLLOWING = "{\"data\":{\"user\":{\"id\":\"me\",\"follows\":{\"edges\":[{\"cursor\":\"x\"}]},"
            + "\"viewedVideos\":{\"edges\":[]},\"followedLiveUsers\":{\"edges\":["
            + live("a", "alpha", "Alpha", "50") + ","
            + live("b", "nightowl", "夜ふかし", "900") + ","
            + "{\"id\":\"c\",\"node\":{\"id\":\"uc\",\"stream\":null}},"
            + live("d", "zed", "zed", "5") + ","
            + "{\"id\":\"e\",\"node\":null},"
            + "{\"id\":\"f\",\"node\":{\"id\":\"uf\",\"stream\":{\"id\":\"sf\",\"broadcaster\":{\"login\":\"beta_x\"}}}},"
            + "\"g\"]}}},"
            + "\"extensions\":{\"durationMilliseconds\":80,\"operationName\":\"MwebFollowingTabSections\"}}";

    /** The feed's row of channels you follow (MwebFeedFollowedChannelsRecs): a stream, an offline user, a stream; then a section of recommendations. */
    private static final String ROW = "{\"data\":{\"sideNav\":{\"sections\":{\"edges\":["
            + "{\"node\":{\"id\":\"provider-side-nav-followed-channels-1\",\"content\":{\"edges\":["
            + "{\"node\":{\"__typename\":\"Stream\",\"id\":\"p\",\"viewersCount\":10,\"broadcaster\":{\"login\":\"low\",\"displayName\":\"Low\"}}},"
            + "{\"node\":{\"__typename\":\"User\",\"id\":\"q\",\"login\":\"away\",\"displayName\":\"Away\"}},"
            + "{\"node\":{\"__typename\":\"Stream\",\"id\":\"r\",\"viewersCount\":100,\"broadcaster\":{\"login\":\"high\",\"displayName\":\"High\"}}}]}}},"
            + "{\"node\":{\"id\":\"provider-side-nav-recommended-channels-1\",\"content\":{\"edges\":["
            + "{\"node\":{\"__typename\":\"Stream\",\"id\":\"s\",\"viewersCount\":1,\"broadcaster\":{\"login\":\"few\"}}},"
            + "{\"node\":{\"__typename\":\"Stream\",\"id\":\"t\",\"viewersCount\":1000,\"broadcaster\":{\"login\":\"many\"}}}]}}},"
            + "{\"node\":{\"content\":{}}},\"odd\"]}}},"
            + "\"extensions\":{\"operationName\":\"MwebFeedFollowedChannelsRecs\"}}";

    private static String live(String edge, String login, String shown, String viewers) {
        return "{\"id\":\"" + edge + "\",\"node\":{\"id\":\"u" + edge + "\",\"stream\":{\"id\":\"s" + edge + "\",\"viewersCount\":" + viewers
                + ",\"broadcaster\":{\"id\":\"b" + edge + "\",\"login\":\"" + login + "\",\"displayName\":\"" + shown + "\"}}}}";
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
        byte[] sent = bytes(body), got = FollowingOrder.response(sent);
        return got == sent ? null : new String(got, StandardCharsets.UTF_8);
    }

    private static String ids(JSONArray edges) {
        StringBuilder ids = new StringBuilder();
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            ids.append(edge == null ? edges.opt(i) : edge.has("id") ? edge.optString("id") : edge.optJSONObject("node").optString("id"));
        }
        return ids.toString();
    }

    private static String following(String body) throws JSONException {
        return ids(new JSONObject(body).getJSONObject("data").getJSONObject("user").getJSONObject("followedLiveUsers").getJSONArray("edges"));
    }

    private static String section(String body, int section) throws JSONException {
        return ids(new JSONObject(body).getJSONObject("data").getJSONObject("sideNav").getJSONObject("sections").getJSONArray("edges")
                .getJSONObject(section).getJSONObject("node").getJSONObject("content").getJSONArray("edges"));
    }

    private static void sort(String order) {
        Switches.choose(Features.CHOICE_INTERFACE_FOLLOWING_ORDER_SORT, order);
    }

    private static void favorites(String... names) {
        Switches.list(Features.LIST_INTERFACE_FOLLOWING_ORDER_FAVORITES, names);
    }

    @Test
    public void twitchsOrderWithNoFavoritesChangesNothing() {
        // On by default, in Twitch's order, with no favorites.
        byte[] following = bytes(FOLLOWING);
        assertSame(following, FollowingOrder.response(following));
        sort("not_a_choice");
        assertSame(following, FollowingOrder.response(following));
    }

    @Test
    public void offChangesNothing() {
        Switches.set(Features.INTERFACE_FOLLOWING_ORDER, false);
        sort(FollowingOrder.MOST_VIEWERS);
        favorites("zed");
        byte[] following = bytes(FOLLOWING);
        assertSame(following, FollowingOrder.response(following));
    }

    @Test
    public void favoritesComeFirstAsListedAndTheRestKeepTwitchsOrder() throws JSONException {
        // By user name and display name alike; nightowl is listed by the name shown, beta_x by its user name.
        favorites("ZED", "@夜ふかし", "zed", "beta_x");
        // The live channels take the live channels' places (a, b, d, f); c, e and g stay where they are.
        assertEquals("dbcfeag", following(response(FOLLOWING)));
    }

    @Test
    public void afterTheFavoritesByViewersOrByName() throws JSONException {
        sort(FollowingOrder.MOST_VIEWERS);
        // A channel without a count goes last.
        assertEquals("bacdefg", following(response(FOLLOWING)));
        sort(FollowingOrder.FEWEST_VIEWERS);
        assertEquals("dacbefg", following(response(FOLLOWING)));
        sort(FollowingOrder.NAME);
        // By the name shown (the user name when there is none), letter case let go: Alpha, beta_x, zed, 夜ふかし.
        assertEquals("afcdebg", following(response(FOLLOWING)));
        favorites("beta_x");
        sort(FollowingOrder.MOST_VIEWERS);
        assertEquals("fbcaedg", following(response(FOLLOWING)));
    }

    @Test
    public void anOrderThatMovesNothingLeavesTheAnswerAsItCame() {
        // alpha first, then by viewers, is the order Twitch gave.
        favorites("alpha", "nightowl");
        sort(FollowingOrder.MOST_VIEWERS);
        assertNull(response(FOLLOWING));
    }

    @Test
    public void theFeedRowsFollowedChannelsMoveAndItsRecommendationsDoNot() throws JSONException {
        sort(FollowingOrder.MOST_VIEWERS);
        String changed = response(ROW);
        // The offline user keeps its place between the two streams.
        assertEquals("rqp", section(changed, 0));
        assertEquals("st", section(changed, 1));
        favorites("away", "high");
        // A favorite offline stays offline, in its place; a favorite live comes first.
        assertEquals("rqp", section(response(ROW), 0));
        favorites("away", "low");
        // low before high is Twitch's order, so nothing moves.
        assertNull(response(ROW));
    }

    @Test
    public void answersSentTogetherAreEachPutInOrder() throws JSONException {
        sort(FollowingOrder.MOST_VIEWERS);
        String changed = response("[" + FOLLOWING + ",{\"data\":{\"x\":1},\"extensions\":{\"operationName\":\"Other\"}}," + ROW + "]");
        JSONArray answers = new JSONArray(changed);
        assertEquals("bacdefg", following(answers.getJSONObject(0).toString()));
        assertEquals("rqp", section(answers.getJSONObject(2).toString(), 0));
    }

    @Test
    public void otherAnswersAndOtherShapesAreLeftAsTheyCame() {
        sort(FollowingOrder.MOST_VIEWERS);
        byte[] other = bytes(FOLLOWING.replace("MwebFollowingTabSections", "MwebFollowedOfflineChannelsQuery"));
        assertSame(other, FollowingOrder.response(other));
        byte[] image = {(byte) 0x89, 'P', 'N', 'G'};
        assertSame(image, FollowingOrder.response(image));
        assertSame(null, FollowingOrder.response(null));
        // The query's name, without the answer it names.
        assertNull(response("{\"errors\":[],\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        assertNull(response("{\"data\":{\"user\":null},\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        assertNull(response("{\"data\":{\"user\":{\"followedLiveUsers\":{}}},\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        assertNull(response("{\"data\":{},\"extensions\":{\"operationName\":\"MwebFeedFollowedChannelsRecs\"}}"));
        assertNull(response("{\"data\":{\"sideNav\":{\"sections\":{}}},\"extensions\":{\"operationName\":\"MwebFeedFollowedChannelsRecs\"}}"));
        // A list named in an answer that says no query.
        assertNull(response("[{\"data\":{\"user\":{\"followedLiveUsers\":{\"edges\":[]}}}}, {\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}]"));
    }

    @Test
    public void aBrokenAnswerPassesAsItCameAndTheFeatureGoesOn() throws JSONException {
        sort(FollowingOrder.MOST_VIEWERS);
        byte[] broken = bytes("{\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"},\"data\":{\"user\":{\"followedLiveUsers\":");
        assertSame(broken, FollowingOrder.response(broken));
        byte[] trailing = bytes(FOLLOWING + "{}");
        assertSame(trailing, FollowingOrder.response(trailing));
        StringBuilder deep = new StringBuilder("{\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"},\"data\":");
        for (int i = 0; i < 100_000; i++) deep.append('[');
        byte[] nested = bytes(deep.toString());
        assertSame(nested, FollowingOrder.response(nested));
        assertFalse(Guard.failed(Features.INTERFACE_FOLLOWING_ORDER));
        assertEquals("bacdefg", following(response(FOLLOWING)));
    }

    @Test
    public void tooMuchIsLeftAsItCame() {
        sort(FollowingOrder.MOST_VIEWERS);
        StringBuilder padding = new StringBuilder();
        while (padding.length() <= FollowingOrder.MAX_LENGTH) padding.append("          ");
        byte[] big = bytes(FOLLOWING.replace("\"id\":\"me\"", "\"id\":\"" + padding + "\""));
        assertSame(big, FollowingOrder.response(big));
        StringBuilder edges = new StringBuilder(live("0", "one", "One", "1"));
        for (int i = 0; i < FollowingOrder.MAX_ITEMS; i++) edges.append(',').append(live("1", "two", "Two", "2"));
        assertNull(response("{\"data\":{\"user\":{\"followedLiveUsers\":{\"edges\":[" + edges + "]}}},"
                + "\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        StringBuilder sections = new StringBuilder("{}");
        for (int i = 0; i < FollowingOrder.MAX_ITEMS; i++) sections.append(",{}");
        assertNull(response("{\"data\":{\"sideNav\":{\"sections\":{\"edges\":[" + sections + "]}}},"
                + "\"extensions\":{\"operationName\":\"MwebFeedFollowedChannelsRecs\"}}"));
    }

    @Test
    public void aFailureHandsTheAnswerOver() {
        byte[] following = bytes(FOLLOWING);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_FOLLOWING_ORDER)).thenThrow(new IllegalStateException("no settings"));
            assertSame(following, FollowingOrder.response(following));
        }
    }
}
