package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.view.View;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** A stream's ad turns the player's sound off until the stream is back, and Twitch's ad bar black while it plays. */
public class StreamAdsTest {
    private final Handler main = mock(Handler.class);
    /** What waits on the main thread: the time it is due, and the work. */
    private final List<Runnable> later = new ArrayList<>();
    private final List<Long> delays = new ArrayList<>();
    /** Each player's IVS player and whether its sound is off. */
    private final Map<Object, Boolean> muted = new HashMap<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
        for (String name : new String[] {"BREAKS", "COVERED", "ASIDE"}) {
            Field field = StreamAds.class.getDeclaredField(name);
            field.setAccessible(true);
            ((Map<?, ?>) field.get(null)).clear();
        }
        Field handler = StreamAds.class.getDeclaredField("main");
        handler.setAccessible(true);
        handler.set(null, main);
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
    }

    @Before
    public void mainThread() {
        when(main.post(any())).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        when(main.postDelayed(any(), anyLong())).thenAnswer(call -> {
            later.add(call.getArgument(0));
            delays.add(call.getArgument(1));
            return true;
        });
        doAnswer(call -> later.remove((Runnable) call.getArgument(0))).when(main).removeCallbacks(any());
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.ADS_COVER] = on;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static JSONObject cue(String... pairs) throws Exception {
        JSONObject cue = new JSONObject();
        for (int i = 0; i < pairs.length; i += 2) cue.put(pairs[i], pairs[i + 1]);
        return cue;
    }

    /** Hands [player] its [cues] (or loads a stream, for null) with the bridges reading [muted]. */
    private void hear(String player, JSONObject... cues) {
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.mediaOf(any())).thenAnswer(call -> "gone".equals(call.getArgument(0)) ? null : call.getArgument(0));
            ads.when(() -> StreamAds.isMuted(any())).thenAnswer(call -> muted.getOrDefault(call.getArgument(0), false));
            ads.when(() -> StreamAds.setMuted(any(), anyBoolean())).thenAnswer(call -> muted.put(call.getArgument(0), call.getArgument(1)));
            for (JSONObject cue : cues) {
                if (cue == null) assertFalse(StreamAds.loading(player));
                else assertFalse(StreamAds.cue(player, cue));
            }
            List<Runnable> due = new ArrayList<>(later);
            if (cues.length == 0) for (Runnable timeout : due) timeout.run();
        }
    }

    @Test
    public void aTimeoutThatFailsStopsTheFeatureInsteadOfTheApp() throws Exception {
        // The timeout runs from the main thread's queue, outside any hook's catch (QA 1.1.0, R3-18).
        hear("player", cue("CLASS", "twitch-stitched-ad", "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "1", "X-TV-TWITCH-AD-POD-POSITION", "0"));
        List<Runnable> due = new ArrayList<>(later);
        assertEquals(1, due.size());
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.mediaOf(any())).thenThrow(new IllegalStateException("released"));
            due.get(0).run();
        }
        assertTrue(Guard.failed(Features.ADS_COVER));
    }

    @Test
    public void anAdTurnsTheSoundOffUntilTheStreamIsBack() throws Exception {
        hear("player", cue("CLASS", "twitch-stitched-ad", "DURATION", "30.000", "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "0"));
        assertTrue(muted.get("player"));
        assertEquals(Long.valueOf(65_000), delays.get(0));
        // The second ad of the break keeps it, with its own length.
        hear("player", cue("CLASS", "twitch-stitched-ad", "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1"));
        assertEquals(1, later.size());
        assertEquals(Long.valueOf(35_000), delays.get(1));
        hear("player", cue("CLASS", "twitch-ad-quartile"), cue("CLASS", "twitch-stream-source", "X-TV-TWITCH-STREAM-SOURCE", "ad"));
        assertTrue(muted.get("player"));
        hear("player", cue("CLASS", "twitch-stream-source", "X-TV-TWITCH-STREAM-SOURCE", "live"));
        assertFalse(muted.get("player"));
        assertTrue(later.isEmpty());
    }

    @Test
    public void theViewersOwnMuteIsLeftAsItWas() throws Exception {
        muted.put("player", true);
        hear("player", cue("CLASS", "twitch-stitched-ad", "DURATION", "15"));
        hear("player", (JSONObject) null);
        assertTrue(muted.get("player"));
        assertTrue(later.isEmpty());
    }

    @Test
    public void theSoundComesBackOnANewStreamOrWhenTheBreakRunsLong() throws Exception {
        hear("player", cue("CLASS", "twitch-stitched-ad", "DURATION", "600"));
        assertEquals(Long.valueOf(StreamAds.LONGEST_MILLIS + StreamAds.SLACK_MILLIS), delays.get(0));
        hear("player");
        assertFalse(muted.get("player"));
        hear("player", cue("CLASS", "twitch-stitched-ad"));
        assertEquals(Long.valueOf(35_000), delays.get(1));
        hear("player", (JSONObject) null);
        assertFalse(muted.get("player"));
        hear("player", (JSONObject) null);
        // A player whose IVS player is gone has no sound to turn off.
        hear("gone", cue("CLASS", "twitch-stitched-ad"));
        assertTrue(later.isEmpty());
    }

    @Test
    public void nothingChangesWhileTheSwitchIsOffAndAFailureTurnsTheFeatureOff() throws Exception {
        switches(false);
        hear("player", cue("CLASS", "twitch-stitched-ad"));
        assertNull(muted.get("player"));
        switches(true);
        assertFalse(StreamAds.cue("player", null));
        assertTrue(Guard.failed(Features.ADS_COVER));
    }

    @Test
    public void workOnTheMainThreadThatFailsTurnsTheFeatureOff() throws ReflectiveOperationException {
        StreamAds.post(() -> {
            throw new IllegalStateException("a newer Twitch");
        });
        assertTrue(Guard.failed(Features.ADS_COVER));
        Field handler = StreamAds.class.getDeclaredField("main");
        handler.setAccessible(true);
        handler.set(null, null);
        assertTrue(StreamAds.main() instanceof Handler);
        doThrow(new IllegalStateException("no main thread")).when(main).post(any());
        handler.set(null, main);
        assertFalse(StreamAds.loading("player"));
    }

    @Test
    public void theAdBarTurnsBlackWhileAnAdPlaysAndGetsItsBackgroundBack() {
        View root = mock(View.class);
        Drawable own = mock(Drawable.class);
        when(root.getBackground()).thenReturn(own);
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
            ads.when(() -> StreamAds.countdownOf(any())).thenAnswer(call -> {
                if (!"playing".equals(call.getArgument(0))) throw new ClassCastException("another state");
                return "0:15";
            });
            assertFalse(StreamAds.bar("bar", "playing"));
            assertFalse(StreamAds.bar("bar", "playing"));
            verify(root, times(1)).setBackgroundColor(Color.BLACK);
            assertFalse(StreamAds.bar("bar", "hidden"));
            verify(root).setBackground(own);
            assertFalse(StreamAds.bar("bar", "hidden"));
            verify(root, times(1)).setBackground(own);
            assertFalse(StreamAds.bar("none", "playing"));
            ads.when(() -> StreamAds.rootOf("broken")).thenThrow(new IllegalStateException("a newer Twitch"));
            assertFalse(StreamAds.bar("broken", "playing"));
        }
        assertTrue(Guard.failed(Features.ADS_COVER));
    }

    @Test
    public void aBreakOnAChannelYouSupportPlaysAsTwitchsWithItsAdBar() throws Exception {
        SupportTest.support("cohhcarnage");
        View root = mock(View.class);
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?token=t");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertTrue(later.isEmpty());
            assertFalse(muted.getOrDefault("player", false));
            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                ads.when(() -> StreamAds.countdownOf(any())).thenReturn("0:30");
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root, never()).setBackgroundColor(Color.BLACK);
            }
            // The stream is back; the next break, on another channel, is covered.
            hear("player", cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "live"));
            support.when(() -> Support.pathOf("other")).thenReturn("https://usher.ttvnw.net/api/channel/hls/someone_else.m3u8");
            hear("other", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertTrue(muted.get("other"));
        }
    }

    @Test
    public void aChannelAddedDuringItsBreakGetsItsSoundAndAdBarBackAtTheNextAd() throws Exception {
        View root = mock(View.class);
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?token=t");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "2"));
            assertTrue(muted.get("player"));
            assertTrue("A9 reads that a break is covered", StreamAds.covering());
            SupportTest.support("cohhcarnage");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1"));
            assertFalse("the sound is back with the ad bar", muted.get("player"));
            assertFalse(StreamAds.covering());
            assertTrue(later.isEmpty());
            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                ads.when(() -> StreamAds.countdownOf(any())).thenReturn("0:30");
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root, never()).setBackgroundColor(Color.BLACK);
                // Another stream loads: the supported break is over, and an ad bar there is covered.
                assertFalse(StreamAds.loading("player"));
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root).setBackgroundColor(Color.BLACK);
            }
        }
    }

    @Test
    public void aSupportedBreakLeavesTheAdBarOnlyWhileItLastsAndTheListIsOn() throws Exception {
        View root = mock(View.class);
        SupportTest.support("cohhcarnage");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/cohhcarnage.m3u8?token=t");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertTrue(StreamAds.aside());
            Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
            assertFalse("off, the bar is covered as any", StreamAds.aside());
            Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
            assertTrue(StreamAds.aside());
            // A covered break on another player: its bar is black.
            support.when(() -> Support.pathOf("other")).thenReturn("https://usher.ttvnw.net/api/channel/hls/someone_else.m3u8");
            hear("other", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertFalse(StreamAds.aside());
            hear("other", cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "live"));
            assertTrue(StreamAds.aside());
            // A break whose length has passed doesn't hold the bar.
            Field field = StreamAds.class.getDeclaredField("ASIDE");
            field.setAccessible(true);
            @SuppressWarnings("unchecked") Map<Object, Long> aside = (Map<Object, Long>) field.get(null);
            aside.put("player", System.currentTimeMillis() - 1);
            assertFalse(StreamAds.aside());
            // The next ad of a long break logs it again and holds the bar.
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertTrue(StreamAds.aside());
        } finally {
            Switches.reset();
        }
    }

    @Test
    public void theReactNativePlayersAdsAreMutedAndItsVideoCoveredToo() {
        View video = mock(View.class);
        com.twitchrn.player.PlaybackSlot slot = new com.twitchrn.player.PlaybackSlot("custody", video);
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.playerOf("custody")).thenReturn("media");
            ads.when(() -> StreamAds.isMuted(any())).thenAnswer(call -> muted.getOrDefault(call.getArgument(0), false));
            ads.when(() -> StreamAds.setMuted(any(), anyBoolean())).thenAnswer(call -> muted.put(call.getArgument(0), call.getArgument(1)));
            assertFalse(StreamAds.rnCue(slot, "{\"CLASS\": \"twitch-stitched-ad\", \"DURATION\": \"30\"}"));
            assertTrue(muted.get("media"));
            verify(video).setForeground(any(Drawable.class));
            // The router also gets text that is no cue.
            assertFalse(StreamAds.rnCue(slot, "ID3"));
            assertFalse(StreamAds.rnCue(slot, null));
            assertFalse(StreamAds.loading(slot));
            assertFalse(muted.get("media"));
            verify(video).setForeground((Drawable) null);
            // A playback without its IVS player has no sound to turn off.
            assertFalse(StreamAds.rnCue(new com.twitchrn.player.PlaybackSlot(null, "not a view"), "{\"CLASS\": \"twitch-stitched-ad\"}"));
            assertFalse(StreamAds.rnCue(slot, "{\"CLASS\": broken"));
        }
        assertTrue(Guard.failed(Features.ADS_COVER));
        assertNull(StreamAds.rnField(slot, "missing"));
        assertNull(StreamAds.rnVideo("native player"));
        assertNull(StreamAds.playerOf("custody"));
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(StreamAds.mediaOf("player"));
        assertFalse(StreamAds.isMuted("media"));
        StreamAds.setMuted("media", true);
        assertNull(StreamAds.rootOf("bar"));
        assertNull(StreamAds.countdownOf("state"));
    }
}
