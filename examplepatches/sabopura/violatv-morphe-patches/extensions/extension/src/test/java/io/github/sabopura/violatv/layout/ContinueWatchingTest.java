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

/** Tidy up Continue Watching: the videos watched to the end and the listed ones leave, nothing else does. */
public class ContinueWatchingTest {
    /**
     * The Following tab's answer (MwebFollowingTabSections) as Twitch 32.2.0's bundle asks for it, cut down to its
     * Continue Watching and one live channel: 111 an hour watched to 50 s before its end; 222 an hour watched to
     * 1000 s; 333 ten hours watched to 1000 s before its end (within its last 3%); 444 ten hours watched to 2000 s
     * before; 555 with no history; then an edge that is no object and one with no video.
     */
    private static final String FOLLOWING = "{\"data\":{\"user\":{\"id\":\"me\",\"viewedVideos\":{\"edges\":["
            + video("111", 3600, 3550) + "," + video("222", 3600, 1000) + "," + video("333", 36000, 35000) + ","
            + video("444", 36000, 34000) + ",{\"node\":{\"id\":\"555\",\"lengthSeconds\":600,\"self\":null}},\"odd\",{}]},"
            + "\"followedLiveUsers\":{\"edges\":[{\"node\":{\"id\":\"u\",\"stream\":{\"id\":\"s\"}}}]}}},"
            + "\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}";

    /** The feed's card (ContinueWatchingFeedVod): one video, its history on the edge. */
    private static String card(int position) {
        return "{\"data\":{\"currentUser\":{\"id\":\"me\",\"viewedVideos\":{\"edges\":[{\"history\":{\"position\":" + position + "},"
                + "\"node\":{\"id\":\"9\",\"lengthSeconds\":600,\"title\":\"t\"}}]}}},\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}}";
    }

    private static String video(String id, int length, int position) {
        return "{\"node\":{\"id\":\"" + id + "\",\"lengthSeconds\":" + length + ",\"self\":{\"viewingHistory\":{\"position\":" + position + "}},"
                + "\"title\":\"v" + id + "\"}}";
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
        Switches.set(Features.INTERFACE_CONTINUE_WATCHING, true);
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static String response(String body) {
        byte[] sent = bytes(body), got = ContinueWatching.response(sent);
        return got == sent ? null : new String(got, StandardCharsets.UTF_8);
    }

    private static String ids(String body, String owner) throws JSONException {
        JSONArray edges = new JSONObject(body).getJSONObject("data").getJSONObject(owner).getJSONObject("viewedVideos").getJSONArray("edges");
        StringBuilder ids = new StringBuilder();
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            ids.append(i == 0 ? "" : ",").append(edge == null ? edges.opt(i) : node == null ? "-" : node.getString("id"));
        }
        return ids.toString();
    }

    @Test
    public void offChangesNothing() {
        Switches.set(Features.INTERFACE_CONTINUE_WATCHING, false);
        byte[] following = bytes(FOLLOWING);
        assertSame(following, ContinueWatching.response(following));
    }

    @Test
    public void videosWatchedToTheEndLeaveTheRow() throws JSONException {
        String changed = response(FOLLOWING);
        assertEquals("222,444,555,odd,-", ids(changed, "user"));
        // The rest of the answer stays.
        assertEquals(1, new JSONObject(changed).getJSONObject("data").getJSONObject("user").getJSONObject("followedLiveUsers")
                .getJSONArray("edges").length());
    }

    @Test
    public void theListedVideosLeaveByLinkOrNumber() throws JSONException {
        Switches.tick(Features.CHECK_INTERFACE_CONTINUE_WATCHING_FINISHED, false);
        byte[] following = bytes(FOLLOWING);
        // Unticked, with nothing listed, nothing leaves.
        assertSame(following, ContinueWatching.response(following));
        Switches.list(Features.LIST_INTERFACE_CONTINUE_WATCHING_VIDEOS, "https://www.twitch.tv/videos/222?t=1h2m", "v444", " 555 ", "nonsense");
        assertEquals("111,333,odd,-", ids(response(FOLLOWING), "user"));
        // Listed and watched to the end alike.
        Switches.tick(Features.CHECK_INTERFACE_CONTINUE_WATCHING_FINISHED, true);
        assertEquals("odd,-", ids(response(FOLLOWING), "user"));
    }

    @Test
    public void theFeedsCardGoesWhenItsVideoLeaves() throws JSONException {
        assertEquals("", ids(response(card(590)), "currentUser"));
        // Ten minutes, watched to the fifth: it stays.
        assertNull(response(card(300)));
        Switches.list(Features.LIST_INTERFACE_CONTINUE_WATCHING_VIDEOS, "9");
        assertEquals("", ids(response(card(300)), "currentUser"));
    }

    @Test
    public void aLineNamesAVideoByItsLinkOrItsNumber() {
        assertEquals("123", ContinueWatching.video("  https://www.twitch.tv/videos/123?t=5m  "));
        assertEquals("123", ContinueWatching.video("twitch.tv/videos/123"));
        assertEquals("77", ContinueWatching.video("v77"));
        assertEquals("77", ContinueWatching.video("V77"));
        assertEquals("123456", ContinueWatching.video("https://www.twitch.tv/somebody/video/123456"));
        assertEquals("123456", ContinueWatching.video("https://www.twitch.tv/v/123456"));
        assertEquals("123456", ContinueWatching.video("https://www.twitch.tv/videos/v123456"));
        assertEquals("123456", ContinueWatching.video("https://www.Twitch.tv/Videos/123456?t=1h"));
        assertEquals("2612345678", ContinueWatching.video("2612345678"));
        assertNull(ContinueWatching.video("12a"));
        assertNull(ContinueWatching.video("abc"));
        assertNull(ContinueWatching.video("https://www.twitch.tv/videos/"));
        assertNull(ContinueWatching.video(""));
    }

    @Test
    public void theEndIsTheLast3PercentOrTheLast2Minutes() {
        // An hour: the last 2 minutes.
        assertTrue(ContinueWatching.watchedToEnd(3480, 3600));
        assertFalse(ContinueWatching.watchedToEnd(3479, 3600));
        // Ten hours: the last 3%, 18 minutes.
        assertTrue(ContinueWatching.watchedToEnd(34920.0, 36000L));
        assertFalse(ContinueWatching.watchedToEnd(34919, 36000));
        // A short video: the end is at most its last tenth, so one just started stays.
        assertFalse(ContinueWatching.watchedToEnd(5, 90));
        assertFalse(ContinueWatching.watchedToEnd(80, 90));
        assertTrue(ContinueWatching.watchedToEnd(81, 90));
        assertFalse(ContinueWatching.watchedToEnd(60, 180));
        assertTrue(ContinueWatching.watchedToEnd(162, 180));
        // Not started at all.
        assertFalse(ContinueWatching.watchedToEnd(0, 60));
        // A video that says no length, or a history that says no place.
        assertFalse(ContinueWatching.watchedToEnd(10, 0));
        assertFalse(ContinueWatching.watchedToEnd(null, 600));
        assertFalse(ContinueWatching.watchedToEnd(10, "600"));
    }

    @Test
    public void otherAnswersAndOtherShapesAreLeftAsTheyCame() {
        byte[] other = bytes(FOLLOWING.replace("MwebFollowingTabSections", "ChannelVideos"));
        assertSame(other, ContinueWatching.response(other));
        byte[] image = {(byte) 0x89, 'P', 'N', 'G'};
        assertSame(image, ContinueWatching.response(image));
        assertSame(null, ContinueWatching.response(null));
        assertNull(response("{\"errors\":[],\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        assertNull(response("{\"data\":{\"user\":null},\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        assertNull(response("{\"data\":{\"user\":{\"viewedVideos\":{}}},\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
        // The feed card's video under the Following tab's user, or no query named: not where each looks.
        assertNull(response(card(590).replace("currentUser", "user")));
        assertNull(response("[" + card(590).replace("\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}", "\"x\":1")
                + ",{\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}}]"));
    }

    @Test
    public void answersSentTogetherAreEachTidied() throws JSONException {
        JSONArray answers = new JSONArray(response("[" + FOLLOWING + "," + card(590) + "]"));
        assertEquals("222,444,555,odd,-", ids(answers.getJSONObject(0).toString(), "user"));
        assertEquals("", ids(answers.getJSONObject(1).toString(), "currentUser"));
    }

    @Test
    public void aBrokenAnswerPassesAsItCameAndTheFeatureGoesOn() throws JSONException {
        byte[] broken = bytes("{\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"},\"data\":{\"user\":{\"viewedVideos\":");
        assertSame(broken, ContinueWatching.response(broken));
        byte[] trailing = bytes(FOLLOWING + "{}");
        assertSame(trailing, ContinueWatching.response(trailing));
        StringBuilder deep = new StringBuilder("{\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"},\"data\":");
        for (int i = 0; i < 100_000; i++) deep.append('[');
        byte[] nested = bytes(deep.toString());
        assertSame(nested, ContinueWatching.response(nested));
        assertFalse(Guard.failed(Features.INTERFACE_CONTINUE_WATCHING));
        assertEquals("222,444,555,odd,-", ids(response(FOLLOWING), "user"));
    }

    @Test
    public void tooMuchIsLeftAsItCame() {
        StringBuilder padding = new StringBuilder();
        while (padding.length() <= ContinueWatching.MAX_LENGTH) padding.append("          ");
        byte[] big = bytes(FOLLOWING.replace("\"id\":\"me\"", "\"id\":\"" + padding + "\""));
        assertSame(big, ContinueWatching.response(big));
        StringBuilder edges = new StringBuilder(video("1", 600, 599));
        for (int i = 0; i < ContinueWatching.MAX_ITEMS; i++) edges.append(',').append(video("2", 600, 599));
        assertNull(response("{\"data\":{\"user\":{\"viewedVideos\":{\"edges\":[" + edges + "]}}},"
                + "\"extensions\":{\"operationName\":\"MwebFollowingTabSections\"}}"));
    }

    @Test
    public void aFailureHandsTheAnswerOver() {
        byte[] following = bytes(FOLLOWING);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_CONTINUE_WATCHING)).thenThrow(new IllegalStateException("no settings"));
            assertSame(following, ContinueWatching.response(following));
        }
    }
}
