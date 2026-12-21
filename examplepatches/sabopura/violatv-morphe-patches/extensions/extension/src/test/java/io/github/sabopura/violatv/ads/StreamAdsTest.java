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
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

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
        for (String name : new String[] {"BREAKS", "COVERED", "VIDEO_COVERED", "ASIDE"}) {
            Field field = StreamAds.class.getDeclaredField(name);
            field.setAccessible(true);
            ((Map<?, ?>) field.get(null)).clear();
        }
        Field hostIds = StreamAds.class.getDeclaredField("videoHostIds");
        hostIds.setAccessible(true);
        hostIds.set(null, null);
        Field stopId = StreamAds.class.getDeclaredField("stopContainerId");
        stopId.setAccessible(true);
        stopId.set(null, 0);
        Field handler = StreamAds.class.getDeclaredField("main");
        handler.setAccessible(true);
        handler.set(null, main);
        Field rnKeys = io.github.sabopura.violatv.core.ByIdentity.class.getDeclaredField("keys");
        rnKeys.setAccessible(true);
        ((Map<?, ?>) rnKeys.get(StreamAds.RN_CHANNELS)).clear();
        StitchedAds.RENDITIONS.clear();
        StitchedAds.STREAMS.clear();
        StitchedAds.PLAYER_AD_EPOCH.clear();
        StreamAds.lastMafId = null;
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
    public void theAdBarAndItsWidgetsTurnBlackWhileAnAdPlaysAndGetTheirOwnAppearanceBack() {
        ViewGroup root = mock(ViewGroup.class);
        Drawable own = mock(Drawable.class);
        Drawable ownForeground = mock(Drawable.class);
        View countdown = mock(View.class);
        View learnMore = mock(View.class);
        View goneChild = mock(View.class);
        int[] countdownVis = {View.VISIBLE};
        int[] learnMoreVis = {View.VISIBLE};
        when(countdown.getAlpha()).thenReturn(1f);
        when(learnMore.getAlpha()).thenReturn(1f);
        when(goneChild.getAlpha()).thenReturn(0.8f);
        when(countdown.getVisibility()).thenAnswer(call -> countdownVis[0]);
        doAnswer(call -> countdownVis[0] = call.getArgument(0)).when(countdown).setVisibility(org.mockito.ArgumentMatchers.anyInt());
        when(learnMore.getVisibility()).thenAnswer(call -> learnMoreVis[0]);
        doAnswer(call -> learnMoreVis[0] = call.getArgument(0)).when(learnMore).setVisibility(org.mockito.ArgumentMatchers.anyInt());
        when(goneChild.getVisibility()).thenReturn(View.GONE);
        when(root.getBackground()).thenReturn(own);
        when(root.getForeground()).thenReturn(ownForeground);
        when(root.isClickable()).thenReturn(true);
        when(root.getChildCount()).thenReturn(4);
        when(root.getChildAt(0)).thenReturn(countdown);
        when(root.getChildAt(1)).thenReturn(learnMore);
        when(root.getChildAt(2)).thenReturn(goneChild);
        when(root.getChildAt(3)).thenReturn(null);
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
            ads.when(() -> StreamAds.countdownOf(any())).thenAnswer(call -> {
                if (!"playing".equals(call.getArgument(0))) throw new ClassCastException("another state");
                return "0:15";
            });
            assertFalse(StreamAds.bar("bar", "playing"));
            assertEquals(View.INVISIBLE, countdownVis[0]);
            assertEquals(View.INVISIBLE, learnMoreVis[0]);
            verify(goneChild, org.mockito.Mockito.atLeastOnce()).setAlpha(0f);
            verify(goneChild, never()).setVisibility(org.mockito.ArgumentMatchers.anyInt());
            // Twitch's render shows countdown again on the next second, and hides learnMore to GONE itself.
            countdownVis[0] = View.VISIBLE;
            learnMoreVis[0] = View.GONE;
            assertFalse(StreamAds.bar("bar", "playing"));
            assertEquals(View.INVISIBLE, countdownVis[0]);
            verify(root, times(1)).setBackground(any(GradientDrawable.class));
            verify(root, times(1)).setForeground(any(ColorDrawable.class));
            verify(root, times(1)).setClickable(false);
            assertFalse(StreamAds.bar("bar", "hidden"));
            verify(root).setBackground(own);
            verify(root).setForeground(ownForeground);
            verify(root).setClickable(true);
            verify(countdown).setAlpha(1f);
            verify(goneChild).setAlpha(0.8f);
            assertEquals("only views still INVISIBLE come back", View.VISIBLE, countdownVis[0]);
            assertEquals("a child Twitch set GONE stays GONE", View.GONE, learnMoreVis[0]);
            // A delayed shieldAfterRender arriving after uncover does nothing.
            StreamAds.shieldAfterRender(root);
            assertEquals(View.VISIBLE, countdownVis[0]);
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
        SupportTest.support("nightowl");
        View root = mock(View.class);
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30"));
            assertTrue(later.isEmpty());
            assertFalse(muted.getOrDefault("player", false));
            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                ads.when(() -> StreamAds.countdownOf(any())).thenReturn("0:30");
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root, never()).setBackground(any());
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
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "2"));
            assertTrue(muted.get("player"));
            assertTrue("A9 reads that a break is covered", StreamAds.covering());
            SupportTest.support("nightowl");
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "30", "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1"));
            assertFalse("the sound is back with the ad bar", muted.get("player"));
            assertFalse(StreamAds.covering());
            assertTrue(later.isEmpty());
            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                ads.when(() -> StreamAds.countdownOf(any())).thenReturn("0:30");
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root, never()).setBackground(any());
                // Another stream loads: the supported break is over, and an ad bar there is covered.
                assertFalse(StreamAds.loading("player"));
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(root).setBackground(any(GradientDrawable.class));
            }
        }
    }

    @Test
    public void aSupportedBreakLeavesTheAdBarOnlyWhileItLastsAndTheListIsOn() throws Exception {
        View root = mock(View.class);
        SupportTest.support("nightowl");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf("player")).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t");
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
            aside.put("player", StitchedAds.now() - 1);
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
    public void theCoveredAdBarShowsTheProxyTipAndOpensItsSettingInBothLanguages() {
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            DisplayMetrics metrics = new DisplayMetrics();
            metrics.density = 2f;
            Resources resources = mock(Resources.class);
            when(resources.getDisplayMetrics()).thenReturn(metrics);
            Context appContext = mock(Context.class);
            when(appContext.getResources()).thenReturn(resources);

            ViewGroup root = mock(ViewGroup.class);
            Drawable own = mock(Drawable.class);
            Drawable ownFg = mock(Drawable.class);
            View twitchCountdown = mock(View.class);
            int[] twitchVis = {View.VISIBLE};
            when(twitchCountdown.getVisibility()).thenAnswer(c -> twitchVis[0]);
            doAnswer(c -> twitchVis[0] = c.getArgument(0)).when(twitchCountdown).setVisibility(org.mockito.ArgumentMatchers.anyInt());
            List<View> children = new ArrayList<>();
            children.add(twitchCountdown);
            when(root.getContext()).thenReturn(appContext);
            when(root.getBackground()).thenReturn(own);
            when(root.getForeground()).thenReturn(ownFg);
            when(root.isClickable()).thenReturn(true);
            int[] rootHeight = {0};
            when(root.getHeight()).thenAnswer(c -> rootHeight[0]);
            when(root.getChildCount()).thenAnswer(c -> children.size());
            when(root.getChildAt(org.mockito.ArgumentMatchers.anyInt())).thenAnswer(c -> children.get(c.getArgument(0)));
            doAnswer(c -> children.add(c.getArgument(0))).when(root).addView(any(View.class), any(ViewGroup.LayoutParams.class));
            doAnswer(c -> children.remove((View) c.getArgument(0))).when(root).removeView(any(View.class));

            try (org.mockito.MockedConstruction<FrameLayout> frames = mockConstruction(FrameLayout.class,
                         (frame, ctx) -> when(frame.getVisibility()).thenReturn(View.VISIBLE));
                 org.mockito.MockedConstruction<LinearLayout> cards = mockConstruction(LinearLayout.class);
                 org.mockito.MockedConstruction<TextView> texts = mockConstruction(TextView.class);
                 org.mockito.MockedConstruction<Intent> intents = mockConstruction(Intent.class, (intent, ctx) -> {
                     when(intent.putExtra(any(), org.mockito.ArgumentMatchers.anyInt())).thenReturn(intent);
                     when(intent.addFlags(org.mockito.ArgumentMatchers.anyInt())).thenReturn(intent);
                 });
                 MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                String[] clock = {"0:29"};
                ads.when(() -> StreamAds.countdownOf(any())).thenAnswer(c -> "playing".equals(c.getArgument(0)) ? clock[0] : null);

                // Japanese, proxy off, room available: notice card added, Twitch widget hidden, notice kept visible, button shown.
                java.util.Locale.setDefault(java.util.Locale.JAPAN);
                Switches.set(Features.ADS_PLAYLIST_PROXY, false);
                assertFalse(StreamAds.bar("bar", "playing"));
                assertEquals(1, frames.constructed().size());
                assertEquals(1, cards.constructed().size());
                assertEquals(3, texts.constructed().size());
                FrameLayout notice = frames.constructed().get(0);
                TextView status = texts.constructed().get(0);
                TextView detail = texts.constructed().get(1);
                TextView action = texts.constructed().get(2);
                assertEquals(View.INVISIBLE, twitchVis[0]);
                verify(notice, never()).setVisibility(View.INVISIBLE);
                verify(notice).bringToFront();
                verify(status).setText("広告を消音・非表示中 • 0:29");
                verify(action).setText("プロキシ設定を開く");
                verify(action, org.mockito.Mockito.atLeastOnce()).setVisibility(View.VISIBLE);

                // Tapping the action button opens ViolaTV's Ads settings scrolled to ADS_PLAYLIST_PROXY (with NEW_TASK for non-Activity Context).
                org.mockito.ArgumentCaptor<View.OnClickListener> tap = org.mockito.ArgumentCaptor.forClass(View.OnClickListener.class);
                verify(action).setOnClickListener(tap.capture());
                tap.getValue().onClick(action);
                verify(appContext).startActivity(any(Intent.class));
                verify(intents.constructed().get(0)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                // Calling openFeature from an Activity needs no NEW_TASK flag; non-switch features open GROUP_CORE.
                Activity activity = mock(Activity.class);
                io.github.sabopura.violatv.ui.SettingsActivity.openFeature(activity, Features.INSTALL_SEPARATE_APP);
                verify(activity).startActivity(any(Intent.class));
                verify(intents.constructed().get(1), never()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                // English, empty countdown, proxy turned ON: button hides, detail switches to automatic return message.
                java.util.Locale.setDefault(java.util.Locale.US);
                Switches.set(Features.ADS_PLAYLIST_PROXY, true);
                clock[0] = "   ";
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(status).setText("Ad muted and hidden");
                verify(detail).setText("The stream returns automatically when the ad ends.");
                verify(action, org.mockito.Mockito.atLeastOnce()).setVisibility(View.GONE);

                // Japanese, proxy ON: Japanese automatic return message; if proxy fails self-repair, button reappears; compact height hides detail & button.
                java.util.Locale.setDefault(java.util.Locale.JAPAN);
                rootHeight[0] = 400;
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(detail).setText("広告が終わると自動で配信に戻ります。");
                Guard.failed(Features.ADS_PLAYLIST_PROXY, new IllegalStateException("proxy failed"));
                assertFalse(StreamAds.bar("bar", "playing"));
                rootHeight[0] = 200; // < 148dp * 2 = 296px
                java.util.Locale.setDefault(java.util.Locale.US);
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(detail, org.mockito.Mockito.atLeastOnce()).setVisibility(View.GONE);

                // Ad ends (countdownOf returns null), and also check feature off: notice removed and root restored.
                assertFalse(StreamAds.bar("bar", "done"));
                assertFalse(children.contains(notice));
                verify(root).setBackground(own);
                verify(root).setForeground(ownFg);
                assertEquals(View.VISIBLE, twitchVis[0]);
                switches(false);
                assertFalse(StreamAds.bar("bar", "playing"));
            } catch (ReflectiveOperationException unexpected) {
                throw new AssertionError(unexpected);
            }
        } finally {
            java.util.Locale.setDefault(before);
            Switches.reset();
        }
    }

    @Test
    public void theSiblingVideoContainerStaysShieldedWhenMinimizedToMiniPlayerAndRestoresOnBreakEnd() throws Exception {
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            DisplayMetrics metrics = new DisplayMetrics();
            metrics.density = 2f;
            metrics.scaledDensity = 2f;
            Resources resources = mock(Resources.class);
            when(resources.getDisplayMetrics()).thenReturn(metrics);
            when(resources.getIdentifier("playback_view_container", "id", "tv.twitch.android.app")).thenReturn(0x7f0b0e9d);
            when(resources.getIdentifier("player_pane", "id", "tv.twitch.android.app")).thenReturn(0x7f0b0eac);
            when(resources.getIdentifier("video_presenter_container", "id", "tv.twitch.android.app")).thenReturn(0x7f0b1632);
            Context context = mock(Context.class);
            when(context.getResources()).thenReturn(resources);
            when(context.getPackageName()).thenReturn("tv.twitch.android.app");

            ViewGroup theatre = mock(ViewGroup.class);
            when(theatre.getId()).thenReturn(0x7f0b1632);
            ViewGroup delegate = mock(ViewGroup.class);
            when(delegate.getParent()).thenReturn(theatre);
            ViewGroup adContainer = mock(ViewGroup.class);
            when(adContainer.getParent()).thenReturn(delegate);
            View video = mock(View.class);
            Drawable origVideoFg = mock(Drawable.class);
            Drawable[] videoFg = {origVideoFg};
            when(video.getForeground()).thenAnswer(c -> videoFg[0]);
            doAnswer(c -> videoFg[0] = c.getArgument(0)).when(video).setForeground(any());
            when(delegate.findViewById(0x7f0b0e9d)).thenReturn(video);

            View root = mock(View.class);
            when(root.getContext()).thenReturn(context);
            when(root.getParent()).thenReturn(adContainer);

            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.rootOf("bar")).thenReturn(root);
                String[] clock = {"0:29"};
                ads.when(() -> StreamAds.countdownOf(any())).thenAnswer(c -> "playing".equals(c.getArgument(0)) ? clock[0] : null);

                // Japanese tick 1 & tick 2 (simulating Twitch setting root GONE in Mini-Player while bar keeps ticking):
                java.util.Locale.setDefault(java.util.Locale.JAPAN);
                assertFalse(StreamAds.bar("bar", "playing"));
                org.mockito.ArgumentCaptor<Drawable> fgCap = org.mockito.ArgumentCaptor.forClass(Drawable.class);
                verify(video, times(1)).setForeground(fgCap.capture());
                StreamAds.VideoShield shield = (StreamAds.VideoShield) fgCap.getValue();
                assertEquals("広告を消音・非表示中 • 0:29", shield.label);
                assertEquals(android.graphics.PixelFormat.OPAQUE, shield.getOpacity());
                shield.setAlpha(255);
                shield.setColorFilter(null);

                // Draw at Mini-Player dimensions (via non-zero-origin bounds and via canvas size) and at tiny PiP dimensions.
                android.graphics.Canvas canvas = mock(android.graphics.Canvas.class);
                when(canvas.getWidth()).thenReturn(480);
                when(canvas.getHeight()).thenReturn(270);
                shield.draw(canvas);
                shield.setBounds(10, 20, 490, 290);
                shield.draw(canvas);
                verify(canvas, org.mockito.Mockito.atLeast(2)).drawRoundRect(
                        org.mockito.ArgumentMatchers.eq(172f), org.mockito.ArgumentMatchers.eq(210f),
                        org.mockito.ArgumentMatchers.eq(308f), org.mockito.ArgumentMatchers.eq(254f),
                        org.mockito.ArgumentMatchers.eq(22f), org.mockito.ArgumentMatchers.eq(22f), any());
                shield.setBounds(0, 0, 0, 0);
                when(canvas.getWidth()).thenReturn(100);
                shield.draw(canvas);
                when(canvas.getWidth()).thenReturn(480);
                when(canvas.getHeight()).thenReturn(60);
                shield.draw(canvas);

                // Next tick in English with empty countdown keeps original saved foreground rather than overwriting with shield.
                java.util.Locale.setDefault(java.util.Locale.US);
                clock[0] = "";
                assertFalse(StreamAds.bar("bar", "playing"));
                verify(video, times(1)).setForeground(any());
                assertEquals("Ad muted", shield.label);

                // Ad ends while root's parent was detached (orphan cleanup via bar match) -> restores origVideoFg!
                when(root.getParent()).thenReturn(null);
                assertFalse(StreamAds.bar("bar", "hidden"));
                verify(video).setForeground(origVideoFg);

                // Re-attach and verify direct uncover + cue break end cleanup + stopContainer boundary + zero-density fallback.
                when(root.getParent()).thenReturn(adContainer);
                clock[0] = "0:15";
                assertFalse(StreamAds.bar("bar", "playing"));
                assertFalse(StreamAds.bar("bar", "hidden"));
                verify(video, times(2)).setForeground(origVideoFg);

                // Cue break end (e.g. channel reload while minimized) also clears any remaining video shields.
                assertFalse(StreamAds.bar("bar", "playing"));
                ads.when(() -> StreamAds.mediaOf("player")).thenReturn("media");
                ads.when(() -> StreamAds.isMuted("media")).thenReturn(false);
                assertFalse(StreamAds.cue("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "15")));
                assertFalse(StreamAds.loading("player"));
                verify(video, times(3)).setForeground(origVideoFg);
                // Even if BREAKS was already empty (e.g. ad bar covered video without a cue entry), loading a new stream still clears stray shields.
                assertFalse(StreamAds.bar("bar", "playing"));
                assertFalse(StreamAds.loading("player"));
                verify(video, times(4)).setForeground(origVideoFg);

                // Stop boundary at video_presenter_container, self-match & ancestor-match (e.g. player_pane wrapping root) rejected!
                when(delegate.findViewById(0x7f0b0e9d)).thenReturn(null);
                when(delegate.findViewById(0x7f0b0eac)).thenReturn(adContainer); // ancestor of root must NEVER be covered!
                assertNull("an ancestor wrapping the ad overlay is never returned as the video surface", StreamAds.videoOf(root));
                when(delegate.findViewById(0x7f0b0eac)).thenReturn(root); // self-match ignored
                assertNull(StreamAds.videoOf(root));
                // WeakReference cleared on orphan VideoCover is also cleaned up on next uncoverVideo.
                Field vcField = StreamAds.class.getDeclaredField("VIDEO_COVERED");
                vcField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<View, StreamAds.VideoCover> vcMap = (Map<View, StreamAds.VideoCover>) vcField.get(null);
                View orphanVideo = mock(View.class);
                StreamAds.VideoCover orphanCover = new StreamAds.VideoCover(origVideoFg, shield, root);
                orphanCover.bar.clear();
                vcMap.put(orphanVideo, orphanCover);
                StreamAds.uncoverVideo(root);
                verify(orphanVideo).setForeground(origVideoFg);
                assertTrue(vcMap.isEmpty());
                Context bareCtx = mock(Context.class);
                View bareView = mock(View.class);
                when(bareView.getContext()).thenReturn(bareCtx);
                assertNull(StreamAds.videoOf(bareView));

                // Zero-density metrics fallback in VideoShield + player_pane fallback lookup.
                DisplayMetrics zeroDm = new DisplayMetrics();
                Resources paneRes = mock(Resources.class);
                when(paneRes.getDisplayMetrics()).thenReturn(zeroDm);
                when(paneRes.getIdentifier("playback_view_container", "id", "pkg")).thenReturn(0);
                when(paneRes.getIdentifier("player_pane", "id", "pkg")).thenReturn(0x7f0b0eac);
                Context paneCtx = mock(Context.class);
                when(paneCtx.getResources()).thenReturn(paneRes);
                when(paneCtx.getPackageName()).thenReturn("pkg");
                StreamAds.VideoShield fallbackShield = new StreamAds.VideoShield(paneCtx);
                assertEquals(android.graphics.PixelFormat.OPAQUE, fallbackShield.getOpacity());
                fallbackShield.update("0:15");
                android.graphics.Canvas fallbackCanvas = mock(android.graphics.Canvas.class);
                when(fallbackCanvas.getWidth()).thenReturn(240);
                when(fallbackCanvas.getHeight()).thenReturn(135);
                fallbackShield.draw(fallbackCanvas);
                verify(fallbackCanvas, times(2)).drawRoundRect(
                        org.mockito.ArgumentMatchers.eq(86f), org.mockito.ArgumentMatchers.eq(105f),
                        org.mockito.ArgumentMatchers.eq(154f), org.mockito.ArgumentMatchers.eq(127f),
                        org.mockito.ArgumentMatchers.eq(11f), org.mockito.ArgumentMatchers.eq(11f), any());
                Field hostIds = StreamAds.class.getDeclaredField("videoHostIds");
                hostIds.setAccessible(true);
                hostIds.set(null, null);
                View pane = mock(View.class);
                ViewGroup paneParent = mock(ViewGroup.class);
                when(paneParent.findViewById(0x7f0b0eac)).thenReturn(pane);
                View barInPane = mock(View.class);
                when(barInPane.getContext()).thenReturn(paneCtx);
                when(barInPane.getParent()).thenReturn(paneParent);
                assertEquals(pane, StreamAds.videoOf(barInPane));
            }
        } finally {
            java.util.Locale.setDefault(before);
        }
    }

    @Test
    public void multiAdPodsNormalizeToSingleAdWhileStitchedAvoidanceIsOnSoMidPodRescueUnlocksControls() throws Exception {
        // 45s two-ad pod (15s + 30s): Ad #1 keeps full 45s filled duration (never shrunk to 2*15=30s) and real timeout,
        // while pod position/length become 0/1 so an early live-source cue clears Twitch's interruptive-ad lock.
        JSONObject ad1 = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "45.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "0");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf(any())).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8");
            hear("player", ad1);
            assertTrue("ad cue marks StitchedAds active ad epoch so backup playlists stamp a live-source cue",
                    StitchedAds.playerAdEpoch("nightowl") > 0);
            assertEquals(Long.valueOf(35_000), delays.get(0));
            assertEquals("1", ad1.getString("X-TV-TWITCH-AD-POD-LENGTH"));
            assertEquals("0", ad1.getString("X-TV-TWITCH-AD-POD-POSITION"));
            assertEquals("45.000", ad1.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));
            // Non-live stream-source cue keeps epoch active; live stream-source cue clears it.
            hear("player", cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "Amazon|1"));
            assertTrue(StitchedAds.playerAdEpoch("nightowl") > 0);
            hear("player", cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "live"));
            assertEquals(0, StitchedAds.playerAdEpoch("nightowl"));
        }
        // Loading another channel does not wipe an active ad epoch on a concurrent player (e.g. mini-player + Home preview).
        StitchedAds.notePlayerAdCue("alpha");
        StitchedAds.notePlayerAdCue("beta");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf(any())).thenReturn("https://usher.ttvnw.net/api/channel/hls/beta.m3u8");
            hear("player", (JSONObject) null);
            assertTrue("other channel's ad cue stays active when beta loads", StitchedAds.playerAdEpoch("alpha") > 0);
            assertEquals("beta's own ad cue is cleared on load", 0, StitchedAds.playerAdEpoch("beta"));
            // RN player cues also sync StitchedAds ad epoch (even when A2 cover is off, and never on supported channels).
            switches(false);
            try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
                ads.when(() -> StreamAds.media(any())).thenReturn("media");
                assertFalse(StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-stitched-ad\"}"));
                assertTrue(StitchedAds.playerAdEpoch("beta") > 0);
                assertFalse(StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-stream-source\",\"X-TV-TWITCH-STREAM-SOURCE\":\"live\"}"));
                assertEquals(0, StitchedAds.playerAdEpoch("beta"));
                Switches.set(Features.ADS_STITCHED, false);
                assertFalse(StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-stitched-ad\"}"));
                assertEquals(0, StitchedAds.playerAdEpoch("beta"));
                Switches.set(Features.ADS_STITCHED, true);
            }
            switches(true);
        }
        // A failure in A1's channel sync during loading/cue does NOT skip A2 unmute cleanup and fails ADS_STITCHED (not ADS_COVER).
        hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "15"));
        assertTrue(muted.get("player"));
        StitchedAds.notePlayerAdCue("alpha");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf(any())).thenThrow(new IllegalStateException("broken pathOf"));
            hear("player", (JSONObject) null);
            assertFalse("A2 still unmutes even if A1's pathOf throws during loading", muted.get("player"));
            assertTrue(Guard.failed(Features.ADS_STITCHED));
            assertFalse(Guard.failed(Features.ADS_COVER));
            Field failed = Guard.class.getDeclaredField("FAILED");
            failed.setAccessible(true);
            Arrays.fill((boolean[]) failed.get(null), false);
            hear("player", cue("CLASS", StreamAds.STITCHED, "DURATION", "15"));
            assertTrue(Guard.failed(Features.ADS_STITCHED));
            assertFalse(Guard.failed(Features.ADS_COVER));
            Arrays.fill((boolean[]) failed.get(null), false);
        }
        StitchedAds.PLAYER_AD_EPOCH.clear();

        // If unrescued and Ad #2 arrives, its filled duration trims to remaining 15s while keeping 0/1.
        JSONObject ad2 = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "45.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1");
        hear("player", ad2);
        assertEquals(Long.valueOf(20_000), delays.get(1));
        assertEquals("1", ad2.getString("X-TV-TWITCH-AD-POD-LENGTH"));
        assertEquals("0", ad2.getString("X-TV-TWITCH-AD-POD-POSITION"));
        assertEquals("15.000", ad2.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));

        // 3-ad pod middle ad (position 1 of 3, 15s each) trims to 30s; capped at filled if smaller, floored at each.
        JSONObject mid3 = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "45.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "3", "X-TV-TWITCH-AD-POD-POSITION", "1");
        StreamAds.singleAdPod(mid3);
        assertEquals("30.000", mid3.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));
        JSONObject capped = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "20.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "3", "X-TV-TWITCH-AD-POD-POSITION", "1");
        StreamAds.singleAdPod(capped);
        assertEquals("20.000", capped.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));
        JSONObject pastEnd = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "45.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "2");
        StreamAds.singleAdPod(pastEnd);
        assertEquals("15.000", pastEnd.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));

        // Missing filled duration or zero duration still normalizes pod length/position without fabricating filled.
        JSONObject noFilled = cue("CLASS", StreamAds.STITCHED, "DURATION", "15.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1");
        StreamAds.singleAdPod(noFilled);
        assertFalse(noFilled.has("X-TV-TWITCH-AD-POD-FILLED-DURATION"));
        assertEquals("1", noFilled.getString("X-TV-TWITCH-AD-POD-LENGTH"));
        JSONObject zeroDur = cue("CLASS", StreamAds.STITCHED, "DURATION", "0",
                "X-TV-TWITCH-AD-POD-FILLED-DURATION", "45.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "1");
        StreamAds.singleAdPod(zeroDur);
        assertEquals("45.000", zeroDur.getString("X-TV-TWITCH-AD-POD-FILLED-DURATION"));
        assertEquals("1", zeroDur.getString("X-TV-TWITCH-AD-POD-LENGTH"));

        // Already single-ad pod (explicit or defaulted) and non-stitched cues are left untouched; mismatched pos>=1 still normalizes.
        JSONObject single = cue("CLASS", StreamAds.STITCHED);
        StreamAds.singleAdPod(single);
        assertFalse(single.has("X-TV-TWITCH-AD-POD-LENGTH"));
        JSONObject skewed = cue("CLASS", StreamAds.STITCHED, "X-TV-TWITCH-AD-POD-LENGTH", "1", "X-TV-TWITCH-AD-POD-POSITION", "1");
        StreamAds.singleAdPod(skewed);
        assertEquals("0", skewed.getString("X-TV-TWITCH-AD-POD-POSITION"));
        JSONObject live = cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "live");
        StreamAds.singleAdPod(live);
        assertFalse(live.has("X-TV-TWITCH-AD-POD-LENGTH"));

        // Still normalizes when ad cover is off as long as stitched-ad avoidance is on.
        switches(false);
        JSONObject coverOff = cue("CLASS", StreamAds.STITCHED, "DURATION", "30.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "0");
        hear("player", coverOff);
        assertEquals("1", coverOff.getString("X-TV-TWITCH-AD-POD-LENGTH"));
        assertEquals("0", coverOff.getString("X-TV-TWITCH-AD-POD-POSITION"));

        // Untouched when stitched-ad avoidance is off (off = original Twitch).
        Switches.set(Features.ADS_STITCHED, false);
        JSONObject stitchedOff = cue("CLASS", StreamAds.STITCHED, "DURATION", "30.000",
                "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "0");
        hear("player", stitchedOff);
        assertEquals("2", stitchedOff.getString("X-TV-TWITCH-AD-POD-LENGTH"));
        assertEquals("0", stitchedOff.getString("X-TV-TWITCH-AD-POD-POSITION"));

        // Untouched on a supported channel (A8).
        switches(true);
        Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS, "alpha");
        try (MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            support.when(() -> Support.pathOf(any())).thenReturn("https://usher.ttvnw.net/api/channel/hls/alpha.m3u8");
            JSONObject supported = cue("CLASS", StreamAds.STITCHED, "DURATION", "30.000",
                    "X-TV-TWITCH-AD-POD-LENGTH", "2", "X-TV-TWITCH-AD-POD-POSITION", "0");
            hear("player", supported);
            assertEquals("2", supported.getString("X-TV-TWITCH-AD-POD-LENGTH"));
            assertEquals("0", supported.getString("X-TV-TWITCH-AD-POD-POSITION"));
        }
    }

    @Test
    public void multiAdFormatAudioAndDisplayCuesAreSkippedExceptWhenOffOrOnASupportedChannel() throws Exception {
        JSONObject maf = cue("CLASS", StreamAds.MAF, "ID", "maf-1");
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS);
             MockedStatic<Support> support = mockStatic(Support.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.mediaOf(any())).thenReturn("media");
            ads.when(() -> StreamAds.media(any())).thenReturn("media");
            support.when(() -> Support.pathOf("media")).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8");

            // Native & RN players skip twitch-maf-ad when A2 (ADS_COVER) is on; duplicate ID is still skipped without double-counting ADS_SKIPPED.
            try (MockedStatic<io.github.sabopura.violatv.core.Totals> totals = mockStatic(io.github.sabopura.violatv.core.Totals.class)) {
                assertTrue("native player skips MAF audio/squeezeback ad cue when A2 is on", StreamAds.cue("player", maf));
                assertTrue("duplicate MAF ID is still skipped", StreamAds.cue("player", maf));
                totals.verify(() -> io.github.sabopura.violatv.core.Totals.add(io.github.sabopura.violatv.core.Totals.ADS_SKIPPED), times(1));
                assertTrue("RN player skips MAF audio/squeezeback ad cue when A2 is on", StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-maf-ad\"}"));
                totals.verify(() -> io.github.sabopura.violatv.core.Totals.add(io.github.sabopura.violatv.core.Totals.ADS_SKIPPED), times(2));
            }

            // Supported channel (A8) lets MAF cues play as Twitch's on both native and RN players.
            Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS, "nightowl");
            assertFalse("supported channel allows native MAF cue", StreamAds.cue("player", maf));
            assertFalse("supported channel allows RN MAF cue", StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-maf-ad\"}"));

            // Per-player channel isolation across concurrent Native (#EXTM3U with A1 OFF) and React Native PlaybackSlots:
            // - nativeOwl & rnOwl play supported "nightowl" -> allow MAF & stitched ads untouched
            // - nativeAlpha & rnAlpha play unsupported "alpha" concurrently -> skip MAF & sync ad epoch per slot
            // - rnVod plays a VOD -> skips MAF even while "nightowl" is playing concurrently
            Switches.set(Features.ADS_STITCHED, false);
            String owlRendition = "https://apn11.playlist.ttvnw.net/v1/playlist/owl1080.m3u8";
            String owlMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=2,RESOLUTION=1920x1080\n" + owlRendition + "\n";
            String alphaRendition = "https://apn11.playlist.ttvnw.net/v1/playlist/alpha1080.m3u8";
            String alphaMaster = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=2,RESOLUTION=1920x1080\n" + alphaRendition + "\n";
            try (MockedStatic<StitchedAds> stitched = mockStatic(StitchedAds.class, CALLS_REAL_METHODS)) {
                com.amazonaws.ivs.net.Request owlReq = new com.amazonaws.ivs.net.Request("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t");
                com.amazonaws.ivs.net.Request alphaReq = new com.amazonaws.ivs.net.Request("https://usher.ttvnw.net/api/channel/hls/alpha.m3u8?token=t");
                com.amazonaws.ivs.net.Request owlMediaReq = new com.amazonaws.ivs.net.Request(owlRendition);
                for (com.amazonaws.ivs.net.Request r : new com.amazonaws.ivs.net.Request[]{owlReq, alphaReq, owlMediaReq}) {
                    stitched.when(() -> StitchedAds.urlOf(r)).thenReturn(r.url);
                    stitched.when(() -> StitchedAds.lockOf(r)).thenReturn(r.lock);
                    stitched.when(() -> StitchedAds.cancelled(r)).thenReturn(false);
                }
                // G6: when A1 is off AND either A8 is off, A8 list is empty, or A2 is off, StitchedAds.consume returns false without reading a byte.
                Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
                assertFalse(StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                        owlReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(owlMaster.getBytes(java.nio.charset.StandardCharsets.UTF_8), 4096, null)),
                        owlReq.callback()));
                Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
                Switches.set(Features.ADS_COVER, false);
                assertFalse(StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                        owlReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(owlMaster.getBytes(java.nio.charset.StandardCharsets.UTF_8), 4096, null)),
                        owlReq.callback()));
                Switches.set(Features.ADS_COVER, true);

                // When A1 is off while A8 and A2 are on, master playlists index RENDITIONS untouched and media playlists stay unhooked.
                assertTrue(StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                        owlReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(owlMaster.getBytes(java.nio.charset.StandardCharsets.UTF_8), 4096, null)),
                        owlReq.callback()));
                assertFalse("media playlist returns false immediately when A1 is off",
                        StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                                owlMediaReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(new byte[0], 4096, null)),
                                owlMediaReq.callback()));
                assertTrue(StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                        alphaReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(alphaMaster.getBytes(java.nio.charset.StandardCharsets.UTF_8), 4096, null)),
                        alphaReq.callback()));
                // When StitchedAds itself has failed (Guard.failed) or ViolaTV is paused, trackSupport steps aside too.
                Guard.failed(Features.ADS_STITCHED, new IllegalStateException("broken stitched"));
                assertFalse(StitchedAds.consume(com.amazonaws.ivs.net.ByteBufferConsumer.of(
                        owlReq, com.amazonaws.ivs.net.ByteBufferConsumer.provider(owlMaster.getBytes(java.nio.charset.StandardCharsets.UTF_8), 4096, null)),
                        owlReq.callback()));
                Field failedStitched = Guard.class.getDeclaredField("FAILED");
                failedStitched.setAccessible(true);
                Arrays.fill((boolean[]) failedStitched.get(null), false);
            }
            assertNull(StitchedAds.channelOf(null));
            ads.when(() -> StreamAds.media("nativeOwl")).thenReturn("mediaOwl");
            ads.when(() -> StreamAds.media("nativeAlpha")).thenReturn("mediaAlpha");
            support.when(() -> Support.pathOf("mediaOwl")).thenReturn(owlMaster);
            support.when(() -> Support.pathOf("mediaAlpha")).thenReturn(alphaMaster);

            Object rnOwl = new Object();
            Object rnAlpha = new Object();
            Object rnVod = new Object();
            ads.when(() -> StreamAds.media(rnOwl)).thenReturn(null);
            ads.when(() -> StreamAds.media(rnAlpha)).thenReturn(null);
            ads.when(() -> StreamAds.media(rnVod)).thenReturn(null);
            assertFalse(StreamAds.rnLoading(rnOwl, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t"));
            assertFalse(StreamAds.rnLoading(rnAlpha, "https://usher.ttvnw.net/api/channel/hls/alpha.m3u8?token=t"));
            assertFalse(StreamAds.rnLoading(rnVod, "https://usher.ttvnw.net/vod/999.m3u8"));
            assertFalse("null URL on setStreamUrl(null) never throws NPE or fails ADS_COVER", StreamAds.rnLoading(rnVod, null));
            assertFalse(Guard.failed(Features.ADS_COVER));

            assertFalse("native supported player allows MAF when A1 is off", StreamAds.cue("nativeOwl", maf));
            assertFalse("native supported player allows stitched ad cue when A1 is off",
                    StreamAds.cue("nativeOwl", cue("CLASS", StreamAds.STITCHED, "DURATION", "15")));
            assertTrue("concurrent native unsupported player still skips MAF", StreamAds.cue("nativeAlpha", maf));
            assertFalse("RN supported slot allows MAF", StreamAds.rnCue(rnOwl, "{\"CLASS\":\"twitch-maf-ad\"}"));
            assertFalse("RN supported slot steps aside on stitched ad too",
                    StreamAds.rnCue(rnOwl, "{\"CLASS\":\"twitch-stitched-ad\",\"DURATION\":\"15\"}"));
            assertTrue("concurrent RN unsupported slot skips MAF", StreamAds.rnCue(rnAlpha, "{\"CLASS\":\"twitch-maf-ad\"}"));
            assertTrue("concurrent RN VOD slot skips MAF", StreamAds.rnCue(rnVod, "{\"CLASS\":\"twitch-maf-ad\"}"));

            // With A1 on and media(rnAlpha) == null, channelOf(rnAlpha) resolves "alpha" from RN_CHANNELS for StitchedAds epoch sync!
            Switches.set(Features.ADS_STITCHED, true);
            assertFalse(StreamAds.rnCue(rnAlpha, "{\"CLASS\":\"twitch-stitched-ad\",\"DURATION\":\"15\"}"));
            assertTrue(StitchedAds.playerAdEpoch("alpha") > 0);
            assertFalse(StreamAds.rnLoading(rnAlpha, "https://usher.ttvnw.net/vod/456.m3u8"));
            assertEquals("loading VOD on rnAlpha clears alpha's active ad epoch before removing RN_CHANNELS", 0, StitchedAds.playerAdEpoch("alpha"));
            Switches.set(Features.ADS_STITCHED, false);

            // Switching rnOwl from live "nightowl" to a VOD (or release via loading) clears its supported channel!
            assertFalse(StreamAds.rnLoading(rnOwl, "https://usher.ttvnw.net/vod/123.m3u8"));
            assertTrue("RN slot switched from supported live to VOD now skips MAF", StreamAds.rnCue(rnOwl, "{\"CLASS\":\"twitch-maf-ad\"}"));
            assertFalse(StreamAds.rnLoading(rnOwl, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t"));
            assertFalse(StreamAds.rnCue(rnOwl, "{\"CLASS\":\"twitch-maf-ad\"}"));
            assertFalse(StreamAds.loading(rnOwl));
            assertTrue("RN slot after release() clears its supported channel", StreamAds.rnCue(rnOwl, "{\"CLASS\":\"twitch-maf-ad\"}"));

            // All switches off (G6): rnLoading stores nothing in RN_CHANNELS, and rnLoading catches unexpected errors via Guard.
            switches(false);
            Switches.set(Features.ADS_STITCHED, false);
            Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
            Object rnWhileOff = new Object();
            assertFalse(StreamAds.rnLoading(rnWhileOff, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t"));
            assertNull(StreamAds.RN_CHANNELS.get(rnWhileOff));
            Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
            assertFalse(StreamAds.rnLoading(rnWhileOff, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t"));
            assertEquals("nightowl", StreamAds.RN_CHANNELS.get(rnWhileOff));
            switches(true);
            try (MockedStatic<PlaylistProxy> proxy = mockStatic(PlaylistProxy.class)) {
                proxy.when(() -> PlaylistProxy.usherOf(any())).thenThrow(new IllegalStateException("broken proxy map"));
                assertFalse(StreamAds.rnLoading(rnWhileOff, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8"));
            }
            assertTrue(Guard.failed(Features.ADS_COVER));
            Field failed0 = Guard.class.getDeclaredField("FAILED");
            failed0.setAccessible(true);
            Arrays.fill((boolean[]) failed0.get(null), false);

            Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
            assertTrue("A8 off still skips MAF even on nightowl", StreamAds.cue("nativeOwl", maf));
            Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
            ads.when(() -> StreamAds.media(any())).thenReturn("media");
            support.when(() -> Support.pathOf("media")).thenThrow(new IllegalStateException("broken pathOf"));
            assertTrue("broken pathOf fails A8 rather than A2 and still skips MAF", StreamAds.cue("player", maf));
            assertTrue(Guard.failed(Features.ADS_SUPPORT_CHANNELS));
            assertFalse(Guard.failed(Features.ADS_COVER));
            Field failed = Guard.class.getDeclaredField("FAILED");
            failed.setAccessible(true);
            Arrays.fill((boolean[]) failed.get(null), false);
            Switches.set(Features.ADS_STITCHED, true);
            Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
            support.when(() -> Support.pathOf("media")).thenReturn("https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8");

            // Cover off (even if StitchedAds A1 is still on): MAF cues pass through untouched, matching Registry.kt (G6).
            switches(false);
            assertFalse("cover off leaves native MAF cue untouched even while A1 is on", StreamAds.cue("player", maf));
            assertFalse("cover off leaves RN MAF cue untouched even while A1 is on", StreamAds.rnCue("slot", "{\"CLASS\":\"twitch-maf-ad\"}"));
            assertFalse(StreamAds.cue("player", cue("CLASS", StreamAds.SOURCE, "X-TV-TWITCH-STREAM-SOURCE", "live")));
        }
    }

    @Test
    public void theBridgesReadNothingUntilThePatchFillsThem() {
        assertNull(StreamAds.mediaOf("player"));
        assertFalse(StreamAds.isMuted("media"));
        StreamAds.setMuted("media", true);
        assertNull(StreamAds.rootOf("bar"));
        assertNull(StreamAds.countdownOf("state"));
        assertFalse(StreamAds.adoptHeldCues("replay", java.util.Collections.emptyList(), false));
    }

    @Test
    public void warmPreloadAndPreOwnsAdStateCuesMuteAndCoverImmediatelyExceptOnSupportedChannels() throws Exception {
        View edge = mock(View.class);
        com.twitchrn.player.PlaybackSlot slot = new com.twitchrn.player.PlaybackSlot(
                "custody", edge, "https://usher.ttvnw.net/api/channel/hls/alpha.m3u8?token=t");
        String stitchedCue = "{\"CLASS\":\"twitch-stitched-ad\",\"DURATION\":\"15\",\"X-TV-TWITCH-AD-POD-LENGTH\":\"2\",\"X-TV-TWITCH-AD-POD-POSITION\":\"0\"}";
        String liveCue = "{\"CLASS\":\"twitch-stream-source\",\"X-TV-TWITCH-STREAM-SOURCE\":\"live\"}";
        boolean[] muted = {false};

        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> StreamAds.playerOf("custody")).thenReturn("ivs");
            ads.when(() -> StreamAds.isMuted("ivs")).thenAnswer(c -> muted[0]);
            ads.when(() -> StreamAds.setMuted(org.mockito.ArgumentMatchers.eq("ivs"), org.mockito.ArgumentMatchers.anyBoolean()))
                    .thenAnswer(c -> {
                        muted[0] = c.getArgument(1);
                        return null;
                    });
            ads.when(() -> StreamAds.adoptHeldCues(any(), any(), org.mockito.ArgumentMatchers.anyBoolean())).thenReturn(true);

            // 1. adoptWarmPlayer while ownsAdState == false immediately attributes channel, mutes IVS, and covers edge!
            assertTrue(StreamAds.rnAdoptCues(slot, "replay", Arrays.asList(null, "plain", stitchedCue), false));
            assertEquals("alpha", StreamAds.RN_CHANNELS.get(slot));
            assertTrue("muted immediately before ownsAdState", muted[0]);
            verify(edge, times(1)).setForeground(any(ColorDrawable.class));

            // When JS later mounts and sets ownsAdState == true (replaying pending cue via routeAdCue), it stays covered cleanly,
            // and calling rnAdoptCues with ownsAdState == true delegates without re-running early cue handling.
            slot.ownsAdState = true;
            assertTrue(StreamAds.rnAdoptCues(slot, "replay", Arrays.asList(stitchedCue), true));
            assertFalse(StreamAds.rnCue(slot, stitchedCue));
            assertTrue(muted[0]);

            // Live cue via rnMetadata ("text/json", Twitch's actual RN MIME type) while ownsAdState == false unmutes and uncovers!
            slot.ownsAdState = false;
            java.nio.ByteBuffer liveBuf = java.nio.ByteBuffer.wrap(liveCue.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertFalse(StreamAds.rnMetadata(slot, "text/json", liveBuf));
            assertEquals("caller ByteBuffer position untouched", 0, liveBuf.position());
            assertFalse("live cue before ownsAdState unmutes immediately", muted[0]);
            verify(edge, times(1)).setForeground(null);

            // M1: Surfaceless load (edge == null when first metadata arrives, then edge attaches before replay cue) covers edge on second begin()!
            com.twitchrn.player.PlaybackSlot surfaceless = new com.twitchrn.player.PlaybackSlot(
                    "custody", null, "https://usher.ttvnw.net/api/channel/hls/alpha.m3u8?token=t");
            java.nio.ByteBuffer adBuf = java.nio.ByteBuffer.wrap(stitchedCue.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertFalse(StreamAds.rnMetadata(surfaceless, "application/json", adBuf));
            assertTrue(muted[0]);
            Field edgeField = com.twitchrn.player.PlaybackSlot.class.getDeclaredField("edge");
            edgeField.setAccessible(true);
            View lateEdge = mock(View.class);
            Drawable[] lateFg = {null};
            when(lateEdge.getForeground()).thenAnswer(c -> lateFg[0]);
            doAnswer(c -> {
                lateFg[0] = c.getArgument(0);
                return null;
            }).when(lateEdge).setForeground(any());
            edgeField.set(surfaceless, lateEdge);
            assertFalse(StreamAds.rnCue(surfaceless, stitchedCue));
            verify(lateEdge, times(1)).setForeground(any(ColorDrawable.class));
            // Subsequent cue while lateEdge already has a foreground does not re-allocate another ColorDrawable.
            assertFalse(StreamAds.rnCue(surfaceless, stitchedCue));
            verify(lateEdge, times(1)).setForeground(any(ColorDrawable.class));
            assertFalse(StreamAds.rnMetadata(surfaceless, "text/plain", liveBuf));
            assertFalse(muted[0]);

            // Stitched ad cue via rnMetadata ("text/plain") while ownsAdState == false mutes and covers immediately!
            StreamAds.RN_CHANNELS.remove(slot);
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", adBuf));
            assertEquals(0, adBuf.position());
            assertEquals("alpha", StreamAds.RN_CHANNELS.get(slot));
            assertTrue(muted[0]);

            // Guards on rnMetadata: ownsAdState == true, lastSourceFence != null, non-text media type, null/empty/oversized data, or switches off.
            StreamAds.rnMetadata(slot, "text/plain", liveBuf);
            assertFalse(muted[0]);
            slot.ownsAdState = true;
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", adBuf));
            assertFalse("ignored when ownsAdState == true (Twitch routes it via routeAdCue)", muted[0]);
            slot.ownsAdState = false;
            slot.lastSourceFence = () -> {};
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", adBuf));
            assertFalse("ignored while playerStillOnLastSource (lastSourceFence != null)", muted[0]);
            slot.lastSourceFence = null;
            assertFalse(StreamAds.rnMetadata(null, "text/plain", adBuf));
            assertFalse(StreamAds.rnMetadata(slot, "video/mp2t", adBuf));
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", null));
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", java.nio.ByteBuffer.allocate(0)));
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", java.nio.ByteBuffer.allocate(StitchedAds.MOST + 1)));
            assertFalse(muted[0]);

            // Supported channel via loadedUrl is respected during warm preload adoption (not muted or covered)!
            Switches.set(Features.ADS_SUPPORT_CHANNELS, true);
            Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS, "nightowl");
            com.twitchrn.player.PlaybackSlot supportedSlot = new com.twitchrn.player.PlaybackSlot(
                    "custody", edge, "https://usher.ttvnw.net/api/channel/hls/nightowl.m3u8?token=t");
            assertTrue(StreamAds.rnAdoptCues(supportedSlot, "replay", Arrays.asList(stitchedCue), false));
            assertEquals("nightowl", StreamAds.RN_CHANNELS.get(supportedSlot));
            assertFalse("supported channel ad plays unmuted during warm preload too", muted[0]);

            // Null cues, non-Usher loadedUrl, null loadedUrl, null slot, and switches off branches.
            com.twitchrn.player.PlaybackSlot nonUsher = new com.twitchrn.player.PlaybackSlot(
                    "custody", edge, "https://cdn.example/vod.m3u8");
            assertTrue(StreamAds.rnAdoptCues(nonUsher, "replay", null, false));
            assertNull(StreamAds.RN_CHANNELS.get(nonUsher));
            com.twitchrn.player.PlaybackSlot noUrl = new com.twitchrn.player.PlaybackSlot("custody", edge, null);
            assertTrue(StreamAds.rnAdoptCues(noUrl, "replay", null, false));
            assertNull(StreamAds.RN_CHANNELS.get(noUrl));
            assertTrue(StreamAds.rnAdoptCues(null, "replay", Arrays.asList(stitchedCue), false));
            switches(false);
            Switches.set(Features.ADS_STITCHED, false);
            assertFalse(StreamAds.rnMetadata(supportedSlot, "text/plain", adBuf));
            assertTrue(StreamAds.rnAdoptCues(supportedSlot, "replay", Arrays.asList(stitchedCue), false));
            Switches.set(Features.ADS_SUPPORT_CHANNELS, false);
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", adBuf));
            assertTrue(StreamAds.rnAdoptCues(slot, "replay", Arrays.asList(stitchedCue), false));
            switches(true);
            Switches.set(Features.ADS_STITCHED, true);

            // S10 error contract: adoptHeldCues throwing propagates raw error; post-call error or rnMetadata error trips Guard.
            IllegalStateException bridgeErr = new IllegalStateException("twitch replay error");
            ads.when(() -> StreamAds.adoptHeldCues(any(), any(), org.mockito.ArgumentMatchers.anyBoolean())).thenThrow(bridgeErr);
            try {
                StreamAds.rnAdoptCues(slot, "replay", Arrays.asList(stitchedCue), false);
                org.junit.Assert.fail("must propagate Twitch's adopt error");
            } catch (IllegalStateException expected) {
                org.junit.Assert.assertSame(bridgeErr, expected);
            }
            assertFalse(Guard.failed(Features.ADS_COVER));

            // H2: Non-JSON ID3 text containing "\"CLASS\"" is ignored safely without killing ADS_COVER!
            ads.when(() -> StreamAds.adoptHeldCues(any(), any(), org.mockito.ArgumentMatchers.anyBoolean())).thenReturn(true);
            assertTrue(StreamAds.rnAdoptCues(slot, "replay", Arrays.asList("{\"CLASS\":"), false));
            java.nio.ByteBuffer brokenJson = java.nio.ByteBuffer.wrap("{\"CLASS\":".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", brokenJson));
            assertFalse("malformed external ID3 text must never disable ADS_COVER", Guard.failed(Features.ADS_COVER));

            // Internal failure after adoptHeldCues or inside rnMetadata trips Guard.failed(ADS_COVER) without throwing to Twitch.
            ads.when(() -> StreamAds.rnField(any(), any())).thenThrow(new IllegalStateException("internal error"));
            assertTrue(StreamAds.rnAdoptCues(slot, "replay", Arrays.asList(stitchedCue), false));
            assertTrue(Guard.failed(Features.ADS_COVER));

            Field failed = Guard.class.getDeclaredField("FAILED");
            failed.setAccessible(true);
            Arrays.fill((boolean[]) failed.get(null), false);
            assertFalse(StreamAds.rnMetadata(slot, "text/plain", adBuf));
            assertTrue(Guard.failed(Features.ADS_COVER));
        }
    }
}
