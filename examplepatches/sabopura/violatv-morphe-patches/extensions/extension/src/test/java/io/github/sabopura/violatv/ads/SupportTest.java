package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.core.Trace;

/** The channels the viewer supports are read from their list, and the app's ad request is noted with its channel. */
public class SupportTest {
    private static final String USHER = "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t&sig=s";
    /** The calls the tracker got, as Twitch's own call would have. */
    private final List<Object> tracked = new ArrayList<>();

    @Before
    @After
    public void reset() {
        Switches.reset();
        tracked.clear();
    }

    /** The viewer supports [names] (and the feature's switch is on). */
    static void support(String... names) {
        Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
        Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS, names);
    }

    /** Twitch's content modes, as the request's snapshot names them. */
    enum Mode { LIVE, VOD }

    /** The app makes an ad request for [channel]'s live stream (null: one whose channel can't be read); returns it. */
    private Object noteRequest(String channel) {
        return noteRequest(channel, Mode.LIVE);
    }

    private Object noteRequest(String channel, Mode mode) {
        return noteRequest(channel, mode, tracked);
    }

    /** The app makes an ad request for [channel], for content of [mode] (null: unset), handed to [tracked]; returns it. */
    static Object noteRequest(String channel, Mode mode, List<Object> tracked) {
        return noteRequest(channel, mode, tracked, new Object());
    }

    /** The app makes the ad request [request] for [channel], for content of [mode], handed to [tracked]; returns it. */
    static Object noteRequest(String channel, Mode mode, List<Object> tracked, Object request) {
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.infoOf(request)).thenReturn("info");
            support.when(() -> Support.snapshotOf("info")).thenReturn("snapshot");
            support.when(() -> Support.modeOf("snapshot")).thenReturn(mode);
            support.when(() -> Support.channelOf("info")).thenReturn("channel");
            support.when(() -> Support.nameOf("channel")).thenReturn(channel);
            support.when(() -> Support.track(any(), any())).thenAnswer(call -> tracked.add(call.getArgument(1)));
            Support.request("tracker", request);
        }
        return request;
    }

    @Test
    public void aChannelCountsWhenItsNameIsInTheList() {
        assertFalse("an empty list supports no one", Support.watches("nightowl"));
        support(" @NightOwl ", "alpha");
        assertTrue(Support.watches("nightowl"));
        assertTrue(Support.watches("NIGHTOWL"));
        assertTrue(Support.watches("@alpha"));
        assertFalse(Support.watches("someone_else"));
        assertFalse(Support.watches(null));
        assertTrue("a space after the @", Support.watches("@ alpha"));
        // A phone's other spaces (a full-width one, a no-break one) count as spaces too (QA 1.1.0, Q6-W8).
        assertEquals("mochi", Support.normal("\u3000@\u00A0Mochi\u3000"));
        // A zero-width space after the @, which no normal form turns into a plain one (QA 1.1.0, R1a-4).
        assertEquals("mochi", Support.normal("@\u200BMochi"));
        support("@", "nightowl");
        assertFalse("a line of just an @ names no one", Support.watches(""));
        assertFalse(Support.watches(" @ "));
        Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
        assertFalse("off, the list counts for nothing", Support.watches("nightowl"));
    }

    /** A name typed in full-width letters, as a Japanese keyboard may, is the same name (QA 1.1.0, R1a-4). */
    @Test
    public void aFullWidthNameIsTheSameName() {
        support("ｓｏｍｅ＿ｓｔｒｅａｍｅｒ２");
        assertTrue(Support.watches("some_streamer2"));
    }

    /** The detailed log, which a viewer attaches to a report, names no channel (QA 1.1.0, R1a-1). */
    @Test
    public void theDetailedLogNamesNoChannel() {
        support("somestreamer");
        List<String> notes = new ArrayList<>();
        try (MockedStatic<Trace> trace = mockStatic(Trace.class)) {
            trace.when(() -> Trace.note(anyInt(), anyString())).thenAnswer(call -> notes.add(call.getArgument(1)));
            noteRequest("somestreamer");
        }
        assertEquals(1, notes.size());
        assertFalse(notes.get(0), notes.get(0).contains("somestreamer"));
    }

    @Test
    public void aPlayersChannelIsItsStreamsAddresss() {
        support("nightowl");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn(USHER);
            support.when(() -> Support.pathOf("proxied")).thenReturn("https://eu2.luminous.dev/live/nightowl");
            PlaylistProxy.ORIGINS.put("https://eu2.luminous.dev/live/nightowl", USHER);
            support.when(() -> Support.pathOf("video")).thenReturn("https://usher.ttvnw.net/vod/1.m3u8");
            // A path that is one of the stream's renditions, or the master's text listing them (Twitch's native
            // player's): the stream A1 noted the rendition for.
            String rendition = "https://apn11.playlist.ttvnw.net/v1/playlist/main1080.m3u8";
            String master = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=640x360\nhttps://apn11.playlist.ttvnw.net/v1/playlist/other.m3u8\n"
                    + "#EXT-X-STREAM-INF:BANDWIDTH=2,RESOLUTION=1920x1080\n" + rendition + "\n";
            StitchedAds.RENDITIONS.put(rendition, new StitchedAds.Rendition(new StitchedAds.Stream("nightowl", USHER, USHER),
                    Master.read(master).variants.get(1)));
            String otherRendition = "https://apn11.playlist.ttvnw.net/v1/playlist/alpha1080.m3u8";
            String otherMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=2,RESOLUTION=1920x1080\n" + otherRendition + "\n";
            String alphaUsher = "https://usher.ttvnw.net/api/channel/hls/alpha.m3u8?token=t";
            StitchedAds.RENDITIONS.put(otherRendition, new StitchedAds.Rendition(new StitchedAds.Stream("alpha", alphaUsher, alphaUsher),
                    Master.read(otherMaster).variants.get(0)));
            support.when(() -> Support.pathOf("rendition")).thenReturn(rendition);
            support.when(() -> Support.pathOf("master")).thenReturn(master);
            support.when(() -> Support.pathOf("masterOther")).thenReturn(otherMaster);
            support.when(() -> Support.pathOf("unknown")).thenReturn("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nhttps://a/b.m3u8\n");
            assertEquals("nightowl", Support.channelOfPlayer("rendition"));
            assertEquals("nightowl", Support.channelOfPlayer("master"));
            assertEquals("alpha", Support.channelOfPlayer("masterOther"));
            assertTrue(Support.watchesPlayer("master"));
            assertFalse(Support.watchesPlayer("masterOther"));
            assertNull("a master whose renditions A1 never saw", Support.channelOfPlayer("unknown"));
            assertFalse(Support.watchesPlayer("unknown"));
            assertFalse(Support.watchesPlayer(null));
            StitchedAds.RENDITIONS.clear();
            assertNull(Support.channelOfPlayer("rendition"));
            assertEquals("nightowl", Support.channelOfPlayer("player"));
            assertEquals("nightowl", Support.channelOfPlayer("proxied"));
            PlaylistProxy.ORIGINS.clear();
            assertTrue(Support.watchesPlayer("player"));
            assertNull(Support.channelOfPlayer("video"));
            assertFalse(Support.watchesPlayer("video"));
            assertNull(Support.channelOfPlayer("idle"));
            assertNull(Support.channelOfPlayer(null));
            support.when(() -> Support.pathOf("broken")).thenThrow(new IllegalStateException("a newer IVS"));
            assertFalse(Support.watchesPlayer("broken"));
        }
        assertTrue(Guard.failed(Features.ADS_SUPPORT_CHANNELS));
        assertFalse("once failed, no channel counts", Support.watches("nightowl"));
    }

    @Test
    public void theAppsAdRequestIsNotedWithItsChannelAndHandedOn() {
        support("nightowl");
        Object liveSupported = noteRequest("nightowl");
        assertTrue(Support.requestWatched(liveSupported));
        assertEquals("nightowl", Support.REQUESTED.get(liveSupported));
        Object liveOther = noteRequest("someone_else");
        assertFalse(Support.requestWatched(liveOther));
        assertEquals("someone_else", Support.REQUESTED.get(liveOther));
        Object unknownReq = noteRequest(null);
        assertFalse(Support.requestWatched(unknownReq));
        assertNull(Support.REQUESTED.get(unknownReq));
        Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
        Object whileOff = noteRequest("nightowl");
        assertNull(Support.REQUESTED.get(whileOff));
        Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
        assertFalse("a request made while off isn't noted", Support.requestWatched(whileOff));
        Object nullModeReq = noteRequest("nightowl", null);
        assertTrue("no content mode is a live stream's, as Twitch takes it", Support.requestWatched(nullModeReq));
        assertEquals("nightowl", Support.REQUESTED.get(nullModeReq));
        Object vodReq = noteRequest("nightowl", Mode.VOD);
        assertFalse("a video's ads: only live streams are supported", Support.requestWatched(vodReq));
        assertNull("a VOD request is never recorded as live", Support.REQUESTED.get(vodReq));
        assertTrue("earlier live request keeps its own supported channel untouched by VOD request", Support.requestWatched(liveSupported));
        assertFalse("a request never noted", Support.requestWatched(new Object()));
        assertFalse(Support.requestWatched(null));
        assertEquals(6, tracked.size());
    }

    /**
     * Two players ask for ads at once (a stream and Home's autoplay, say): each request keeps its own channel, so the
     * one made later doesn't decide for the one made first (QA 1.1.0, Q4-1).
     */
    @Test
    public void twoPlayersRequestsKeepTheirOwnChannels() {
        support("channel_a");
        Object first = noteRequest("channel_a");
        Object second = noteRequest("channel_b");
        assertTrue("the first request is still the supported channel's", Support.requestWatched(first));
        assertFalse(Support.requestWatched(second));
        Object third = noteRequest("channel_a");
        assertFalse("the second request is still another channel's", Support.requestWatched(second));
        assertTrue(Support.requestWatched(third));
    }

    /**
     * Twitch 32.2.0's ad request is a data class whose hash follows a field Twitch writes once the request passed its
     * first check (its rads token): the request is still the supported channel's when it is checked again after that,
     * and an equal request of another channel keeps its own (QA 1.1.0, Q11c-1).
     */
    @Test
    public void aRequestTwitchChangesAfterwardsIsStillItsChannels() {
        support("channel_a");
        Request request = new Request();
        noteRequest("channel_a", Mode.LIVE, tracked, request);
        request.token = "rads";
        assertTrue("the changed request is still found", Support.requestWatched(request));
        Request equal = new Request();
        equal.token = "rads";
        assertEquals(request, equal);
        noteRequest("channel_b", Mode.LIVE, tracked, equal);
        assertTrue("an equal request of another channel doesn't take its place", Support.requestWatched(request));
        assertFalse(Support.requestWatched(equal));
    }

    /** Like Twitch's ad request: equal by a field Twitch writes after the request was made. */
    static final class Request {
        String token;

        @Override
        public boolean equals(Object other) {
            return other instanceof Request && java.util.Objects.equals(token, ((Request) other).token);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hashCode(token);
        }
    }

    @Test
    public void aFailureHandsTheRequestOnAndTurnsTheFeatureOff() {
        support("nightowl");
        Object noted = noteRequest("nightowl");
        assertEquals("nightowl", Support.REQUESTED.get(noted));
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.infoOf("request")).thenThrow(new ClassCastException("a newer Twitch"));
            support.when(() -> Support.track(any(), any())).thenAnswer(call -> tracked.add(call.getArgument(1)));
            Support.request("tracker", "request");
        }
        assertEquals(2, tracked.size());
        assertNull(Support.REQUESTED.get("request"));
        assertTrue(Guard.failed(Features.ADS_SUPPORT_CHANNELS));
        assertFalse(Support.requestWatched("request"));
        assertFalse("once failed, no request counts", Support.requestWatched(noted));
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.ADS_SUPPORT_CHANNELS)).thenThrow(new IllegalStateException("not loaded"));
            assertFalse(Support.watches("nightowl"));
        }
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(Support.pathOf("player"));
        assertNull(Support.infoOf("request"));
        assertNull(Support.channelOf("info"));
        assertNull(Support.snapshotOf("info"));
        assertNull(Support.modeOf("snapshot"));
        assertNull(Support.nameOf("channel"));
        Support.track("tracker", "request");
    }
}
