package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** The player's shared hooks and the features that only watch the player: who gets each event, and what they do. */
public class PlayerHooksTest {
    @Test
    public void onlyThePresenterOwningTheIvsCanExposeItsVideo() {
        View root = mock(View.class), video = mock(View.class);
        Object media = new String("same");
        try (MockedStatic<OnScreen> screen = mockStatic(OnScreen.class)) {
            assertNull(PlayerEvents.visiblePlayer());
            screen.when(OnScreen::presenter).thenReturn("presenter");
            fixture.events.when(() -> PlayerEvents.wrapperOf("presenter")).thenReturn(player);
            assertNull(PlayerEvents.visiblePlayer());
            screen.when(() -> OnScreen.media("presenter")).thenReturn(media);
            assertSame(player, PlayerEvents.visiblePlayer());
            screen.when(OnScreen::view).thenReturn(root);
            fixture.events.when(() -> PlayerEvents.id(root, "playback_view_container")).thenReturn(0, 78);
            when(root.findViewById(78)).thenReturn(video);
            assertNull(PlayerEvents.videoFor(null));
            assertNull(PlayerEvents.videoFor(new String("same")));
            assertNull(PlayerEvents.videoFor(media));
            assertSame(video, PlayerEvents.videoFor(media));
        }
    }

    private PlayerFixture fixture;
    private final Object player = new Object();
    private final Object media = new Object();

    @Before
    public void start() {
        fixture = new PlayerFixture();
    }

    @After
    public void stop() {
        fixture.close();
    }

    @Test
    public void loadingReachesEachFeatureInAndNeverSkips() {
        Object native_ = new Object();
        fixture.events.when(() -> PlayerEvents.mediaOf(native_)).thenReturn(media);
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class)) {
            assertFalse(PlayerEvents.loading(native_));
            ads.verify(() -> StreamAds.loading(native_));
        }
        fixture.events.verify(() -> PlayerEvents.setLowLatency(media, false));
    }

    @Test
    public void aHookThatThrowsTurnsTheSharedHooksOffAndStillNeverSkips() {
        fixture.events.when(() -> PlayerEvents.applied(anyInt())).thenThrow(new IllegalStateException("ledger"));
        assertFalse(PlayerEvents.loading(new Object()));
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
        Switches.reset();
        fixture.events.when(() -> PlayerEvents.viewOf(any())).thenThrow(new IllegalStateException("bridge"));
        assertFalse(PlayerEvents.attached(player, new Object()));
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void aPlayerInTheStreamScreenIsTheOneOnScreenAndTicks() {
        View view = fixture.theatreView();
        Object delegate = new Object();
        fixture.events.when(() -> PlayerEvents.viewOf(delegate)).thenReturn(view);
        assertFalse(PlayerEvents.attached(player, delegate));
        assertSame(player, OnScreen.presenter());
        assertSame(player, OnScreen.last());
        assertSame(view, OnScreen.view());
        assertEquals(1, fixture.posted.size());
        // A second player while ticking starts no second tick.
        PlayerEvents.attached(player, delegate);
        assertEquals(1, fixture.posted.size());
        fixture.onScreen(player, view, media, 0);
        fixture.runPosted();
        assertEquals("the tick goes on while the view is in the window", 1, fixture.posted.size());
        when(view.isAttachedToWindow()).thenReturn(false);
        assertNull(OnScreen.presenter());
        fixture.runPosted();
        assertTrue("the tick stops with the view", fixture.posted.isEmpty());
    }

    @Test
    public void aPlayerInTheStreamScreenGetsTheDanmakuLayerWhileDanmakuIsOn() {
        Switches.set(Features.DANMAKU_CHAT, true);
        OnScreen.attached(player, fixture.theatreView());
        assertTrue(Fields.read(io.github.sabopura.violatv.danmaku.Danmaku.class, "current") != null);
        Fields.write(io.github.sabopura.violatv.danmaku.Danmaku.class, "current", null);
    }

    @Test
    public void noViewNoPlayer() {
        fixture.events.when(() -> PlayerEvents.viewOf(any())).thenReturn(null);
        PlayerEvents.attached(player, new Object());
        assertNull(OnScreen.last());
    }

    @Test
    public void previewsAndScreensWithoutTheContainerAreNotOnScreen() {
        View preview = fixture.view();
        FrameLayout feed = mock(FrameLayout.class);
        when(feed.getId()).thenReturn(99);
        when(preview.getParent()).thenReturn(feed);
        OnScreen.attached(player, preview);
        assertNull(OnScreen.last());
        assertFalse(OnScreen.inTheatre(fixture.view()));
        Context other = mock(Context.class, org.mockito.Answers.RETURNS_DEEP_STUBS);
        View noContainer = mock(View.class);
        when(noContainer.getContext()).thenReturn(other);
        ((java.util.Map<?, ?>) PlayerFixture.read(Ids.class, "KNOWN")).clear();
        assertFalse(OnScreen.inTheatre(noContainer));
    }

    @Test
    public void aPlayerThatFailsToShowTurnsTheSharedHooksOff() {
        View broken = fixture.view();
        when(broken.getContext()).thenThrow(new IllegalStateException("gone"));
        OnScreen.attached(player, broken);
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void liveIsAPlayerWithoutLength() {
        View view = fixture.theatreView();
        assertNull(OnScreen.media(null));
        Object wrapper = fixture.onScreen(player, view, media, 0);
        assertSame(media, OnScreen.media(player));
        assertTrue(OnScreen.live(player));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(OnScreen.LIVE_LENGTH);
        assertTrue(OnScreen.live(player));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(60_000L);
        assertFalse("a video", OnScreen.live(player));
        fixture.events.when(() -> PlayerEvents.mediaOf(wrapper)).thenThrow(new ClassCastException("not IVS"));
        assertNull(OnScreen.media(player));
        assertFalse(OnScreen.live(player));
        fixture.events.when(() -> PlayerEvents.wrapperOf(player)).thenReturn(null);
        assertNull(OnScreen.media(player));
    }

    @Test
    public void theMainThreadIsMadeOnce() {
        PlayerFixture.write(OnScreen.class, "main", null);
        assertSame(OnScreen.main(), OnScreen.main());
    }

    @Test
    public void landscapeTurnsTheScreenAndTurnsItBack() {
        Activity activity = mock(Activity.class);
        int[] requested = {ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED};
        when(activity.getRequestedOrientation()).thenAnswer(call -> requested[0]);
        doAnswer(call -> requested[0] = call.getArgument(0)).when(activity).setRequestedOrientation(anyInt());
        View view = fixture.theatreView();
        when(view.getContext()).thenReturn(activity);
        List<View.OnAttachStateChangeListener> listeners = new ArrayList<>();
        doAnswer(call -> listeners.add(call.getArgument(0))).when(view).addOnAttachStateChangeListener(any());
        Landscape.turn(view);
        assertEquals(Landscape.TURNED, requested[0]);
        Landscape.turn(view);
        assertEquals("already turned: one listener", 1, listeners.size());
        listeners.get(0).onViewAttachedToWindow(view);
        listeners.get(0).onViewDetachedFromWindow(view);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, requested[0]);
        // Turned upright by Twitch's button meanwhile: left as the viewer set it.
        Landscape.turn(view);
        requested[0] = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        listeners.get(1).onViewDetachedFromWindow(view);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, requested[0]);
        Landscape.turn(view);
        when(activity.getRequestedOrientation()).thenThrow(new IllegalStateException("destroyed"));
        listeners.get(2).onViewDetachedFromWindow(view);
        assertTrue(Guard.failed(Features.PLAYBACK_LANDSCAPE));
    }

    @Test
    public void landscapeSwitchedOffWhileTheStreamIsOpenTurnsTheScreenBackAtTheNextTick() {
        // The screen stayed turned until the viewer left the stream, with the switch off or ViolaTV paused (G6, QA 1.1.0, Q6-V3).
        Activity activity = mock(Activity.class);
        int[] requested = {ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED};
        when(activity.getRequestedOrientation()).thenAnswer(call -> requested[0]);
        doAnswer(call -> requested[0] = call.getArgument(0)).when(activity).setRequestedOrientation(anyInt());
        View view = fixture.theatreView();
        when(view.getContext()).thenReturn(activity);
        List<View.OnAttachStateChangeListener> listeners = new ArrayList<>();
        doAnswer(call -> listeners.add(call.getArgument(0))).when(view).addOnAttachStateChangeListener(any());
        PlayerFixture.write(PlayerEvents.class, "patched", io.github.sabopura.violatv.core.Patched.parse(
                "{\"twitch\":\"32.2.0\",\"applied\":{\"core.player_hooks\":[],\"playback.landscape\":[]},\"skipped\":{}}"));
        fixture.onScreen(player, view, media, 0);
        Landscape.turn(view);
        assertEquals(Landscape.TURNED, requested[0]);
        OnScreen.tick();
        assertEquals("on, it stays turned", Landscape.TURNED, requested[0]);
        Switches.set(Features.PLAYBACK_LANDSCAPE, false);
        OnScreen.tick();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, requested[0]);
        requested[0] = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
        OnScreen.tick();
        assertEquals("once only: the viewer's own turn stays", ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, requested[0]);
        // Turned to landscape by Twitch's own button (the same orientation this feature asks for), then the stream
        // closes: the switch is off, so the screen stays as the viewer set it (G6, QA 1.1.0, Q6-W5).
        requested[0] = Landscape.TURNED;
        listeners.get(0).onViewDetachedFromWindow(view);
        assertEquals(Landscape.TURNED, requested[0]);
        requested[0] = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        Switches.set(Features.PLAYBACK_LANDSCAPE, true);
        Landscape.turn(view);
        when(activity.getRequestedOrientation()).thenThrow(new IllegalStateException("destroyed"));
        Switches.set(Features.PLAYBACK_LANDSCAPE, false);
        Landscape.tick();
        assertTrue(Guard.failed(Features.PLAYBACK_LANDSCAPE));
    }

    @Test
    public void landscapeStaysOffAndOutsideActivities() {
        View view = fixture.theatreView();
        Switches.set(Features.PLAYBACK_LANDSCAPE, false);
        Landscape.turn(view);
        Switches.set(Features.PLAYBACK_LANDSCAPE, true);
        ContextWrapper wrapper = mock(ContextWrapper.class);
        when(wrapper.getBaseContext()).thenReturn(mock(Context.class));
        when(view.getContext()).thenReturn(wrapper);
        Landscape.turn(view);
        assertFalse(Guard.failed(Features.PLAYBACK_LANDSCAPE));
        when(view.getContext()).thenThrow(new IllegalStateException("gone"));
        Landscape.turn(view);
        assertTrue(Guard.failed(Features.PLAYBACK_LANDSCAPE));
    }

    @Test
    public void aLiveStreamBufferingTooLongIsReloadedOnceInAWhile() {
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
        long[] now = {100_000};
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now[0]);
            Reload.tick(player, view);
            now[0] += Reload.STALL_MILLIS;
            Reload.tick(player, view);
            fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
            assertEquals("Reloading the stream", fixture.notes.get(0));
            now[0] += Reload.STALL_MILLIS;
            Reload.tick(player, view);
            Reload.tick(player, view);
            assertEquals("not again within the rest", 1, fixture.notes.size());
            fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("PLAYING");
            Reload.tick(player, view);
            now[0] += Reload.REST_MILLIS;
            fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
            Reload.tick(player, view);
            assertEquals("playing again resets the count", 1, fixture.notes.size());
        }
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenThrow(new IllegalStateException("released"));
        Reload.tick(player, view);
        assertTrue(Guard.failed(Features.PLAYBACK_RELOAD));
    }

    @Test
    public void aLongPressOnTheLiveVideoReloadsIt() {
        View view = fixture.theatreView();
        when(view.getWidth()).thenReturn(100);
        when(view.getHeight()).thenReturn(50);
        doAnswer(call -> {
            int[] at = call.getArgument(0);
            at[0] = 10;
            at[1] = 20;
            return null;
        }).when(view).getLocationOnScreen(any());
        MotionEvent inside = press(50, 40);
        assertFalse("no player yet", Reload.longPress(this, inside));
        fixture.onScreen(player, view, media, 0);
        assertFalse(Reload.longPress(this, null));
        assertFalse("on the chat, not the video", Reload.longPress(this, press(50, 200)));
        assertFalse(Reload.longPress(this, press(5, 40)));
        assertFalse(Reload.longPress(this, press(50, 10)));
        assertFalse(Reload.longPress(this, press(120, 40)));
        assertTrue(Reload.longPress(this, inside));
        fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
        fixture.kind(player, false);
        assertFalse("a video keeps Twitch's hold for 2x", Reload.longPress(this, inside));
        Switches.set(Features.PLAYBACK_RELOAD, false);
        assertFalse(Reload.longPress(this, inside));
        Switches.set(Features.PLAYBACK_RELOAD, true);
        MotionEvent broken = mock(MotionEvent.class);
        when(broken.getRawX()).thenThrow(new IllegalStateException("recycled"));
        assertFalse(Reload.longPress(this, broken));
        assertTrue(Guard.failed(Features.PLAYBACK_RELOAD));
    }

    @Test
    public void theMenuReloadsThePlayerOnScreen() {
        Reload.fromMenu();
        fixture.events.verify(() -> PlayerEvents.retry(any(), any(), anyBoolean()), never());
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        Reload.fromMenu();
        fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
        assertTrue(Reload.shown());
        // A video would start over at 0:00: no row, and a tap does nothing (QA 1.1.0, R1-24).
        fixture.kind(player, false);
        assertFalse(Reload.shown());
        Reload.fromMenu();
        fixture.events.verify(() -> PlayerEvents.retry(player, 0, true), org.mockito.Mockito.times(1));
    }

    @Test
    public void reloadTellsALiveStreamByItsPresenterNotByTheLengthIvsKnows() {
        // A video still loading has no length yet, and a live stream that failed early has no IVS player: by the length,
        // the video got Reload (starting it over at 0:00) and the failed stream had none (QA 1.1.0, Q6-V7).
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        fixture.kind(player, false);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenReturn("BUFFERING");
        assertFalse("a video still loading", Reload.shown());
        Reload.fromMenu();
        long[] now = {100_000};
        try (MockedStatic<SystemClock> clock = mockStatic(SystemClock.class)) {
            clock.when(SystemClock::uptimeMillis).thenAnswer(call -> now[0]);
            Reload.tick(player, view);
            now[0] += Reload.STALL_MILLIS;
            Reload.tick(player, view);
        }
        fixture.events.verify(() -> PlayerEvents.retry(any(), any(), anyBoolean()), never());
        fixture.events.when(() -> PlayerEvents.mediaOf(any())).thenReturn(null);
        fixture.kind(player, true);
        assertNull("no IVS player", OnScreen.media(player));
        assertTrue("a live stream that failed before IVS started", Reload.shown());
        Reload.fromMenu();
        fixture.events.verify(() -> PlayerEvents.retry(player, 0, true));
    }

    @Test
    public void reloadTellsALivePresenterByItsKindEvenBeforeItsStreamComes() {
        // A live stream that fails before Twitch has its stream: its presenter is live all the same, and Reload shows
        // (QA 1.1.0, Q6-W2). The kind is read through the channel memory's read of the stream, else the stream rhythm's.
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        fixture.reloads.when(() -> Reload.live(player)).thenCallRealMethod();
        try (MockedStatic<ChannelMemory> memory = mockStatic(ChannelMemory.class, org.mockito.Mockito.CALLS_REAL_METHODS);
                MockedStatic<StreamRhythm> rhythm = mockStatic(StreamRhythm.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            memory.when(() -> ChannelMemory.streamOf(player)).thenReturn(null);
            assertTrue("a live presenter without its stream yet", Reload.shown());
            memory.when(() -> ChannelMemory.streamOf(player)).thenThrow(new ClassCastException("a video's presenter"));
            assertFalse(Reload.shown());
            fixture.appliedWithout("playback.channel_memory");
            rhythm.when(() -> StreamRhythm.streamOf(player)).thenReturn(null);
            assertTrue("through the stream rhythm", Reload.live(player));
            rhythm.when(() -> StreamRhythm.streamOf(player)).thenThrow(new ClassCastException("a video's presenter"));
            assertFalse(Reload.live(player));
            // Neither in the app (a Twitch where the live presenter is not found): Reload is still there, by the length IVS knows.
            fixture.appliedWithout("playback.channel_memory", "playback.stream_rhythm");
            assertTrue("a live length", Reload.live(player));
            fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(60_000L);
            assertFalse("a video's length", Reload.live(player));
        }
    }

    @Test
    public void normalLatencyTurnsLowLatencyOffBeforeEachLoad() {
        Object loading = new Object();
        NormalLatency.loading(loading);
        fixture.events.when(() -> PlayerEvents.mediaOf(loading)).thenReturn(media);
        NormalLatency.loading(loading);
        fixture.events.verify(() -> PlayerEvents.setLowLatency(media, false));
        Switches.set(Features.PLAYBACK_NORMAL_LATENCY, false);
        NormalLatency.loading(loading);
        fixture.events.verify(() -> PlayerEvents.setLowLatency(media, false));
        Switches.set(Features.PLAYBACK_NORMAL_LATENCY, true);
        fixture.events.when(() -> PlayerEvents.mediaOf(loading)).thenThrow(new IllegalStateException("released"));
        NormalLatency.loading(loading);
        assertTrue(Guard.failed(Features.PLAYBACK_NORMAL_LATENCY));
    }

    @Test
    public void videoStatsShowWhileOn() {
        assertTrue(VideoStats.show());
        Switches.set(Features.PLAYBACK_VIDEO_STATS, false);
        assertFalse(VideoStats.show());
        try (MockedStatic<Settings> settings = mockStatic(Settings.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            settings.when(() -> Settings.enabled(Features.PLAYBACK_VIDEO_STATS)).thenThrow(new IllegalStateException("unread")).thenReturn(false);
            assertFalse(VideoStats.show());
        }
        assertTrue(Guard.failed(Features.PLAYBACK_VIDEO_STATS));
    }

    @Test
    public void keepLatencyHoldsTheDelayBySpeed() {
        assertEquals(KeepLatency.FASTER, KeepLatency.next(1f, 7_000, 4_000), 0);
        assertEquals(KeepLatency.FASTER, KeepLatency.next(KeepLatency.FASTER, 4_500, 4_000), 0);
        assertEquals(1f, KeepLatency.next(KeepLatency.FASTER, 4_000, 4_000), 0);
        assertEquals(KeepLatency.SLOWER, KeepLatency.next(1f, 2_000, 4_000), 0);
        assertEquals(KeepLatency.SLOWER, KeepLatency.next(KeepLatency.SLOWER, 3_500, 4_000), 0);
        assertEquals(1f, KeepLatency.next(KeepLatency.SLOWER, 4_000, 4_000), 0);
        assertEquals(1f, KeepLatency.next(1f, 4_800, 4_000), 0);
        assertEquals(4_000, KeepLatency.target());
        Switches.choose(Features.CHOICE_PLAYBACK_KEEP_LATENCY_SECONDS, "6");
        assertEquals(6_000, KeepLatency.target());
        Switches.choose(Features.CHOICE_PLAYBACK_KEEP_LATENCY_SECONDS, "?");
        assertEquals(4_000, KeepLatency.target());
    }

    @Test
    public void keepLatencySpeedsUpALiveStreamAndSettles() {
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        long[] latency = {0};
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenAnswer(call -> latency[0]);
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(any(), anyFloat()), never());
        latency[0] = 9_000;
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, KeepLatency.FASTER));
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, KeepLatency.FASTER));
        // A speed the viewer chose wins.
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1.5f);
        KeepLatency.tick(player);
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(1f);
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, KeepLatency.FASTER), org.mockito.Mockito.times(2));
        // A new load drops ViolaTV's speed; another player's load doesn't.
        Object other = new Object();
        KeepLatency.loading(other);
        fixture.events.when(() -> PlayerEvents.mediaOf(other)).thenReturn(media);
        KeepLatency.loading(other);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, 1f));
        KeepLatency.loading(other);
        // Off: back to 1x.
        KeepLatency.tick(player);
        Switches.set(Features.PLAYBACK_KEEP_LATENCY, false);
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, 1f), org.mockito.Mockito.times(2));
        Switches.set(Features.PLAYBACK_KEEP_LATENCY, true);
        fixture.events.when(() -> PlayerEvents.mediaOf(other)).thenThrow(new IllegalStateException("released"));
        KeepLatency.tick(player);
        KeepLatency.loading(other);
        assertTrue(Guard.failed(Features.PLAYBACK_KEEP_LATENCY));
        Switches.reset();
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenThrow(new IllegalStateException("released"));
        Switches.set(Features.PLAYBACK_KEEP_LATENCY, true);
        KeepLatency.tick(player);
        assertTrue(Guard.failed(Features.PLAYBACK_KEEP_LATENCY));
    }

    @Test
    public void keepLatencyLetsAClosedPlayerGoAndPutsNothingBackOnOneTwitchReleased() {
        View view = fixture.theatreView();
        fixture.onScreen(player, view, media, 0);
        fixture.events.when(() -> PlayerEvents.latencyOf(media)).thenReturn(9_000L);
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, KeepLatency.FASTER));
        // The stream closed while it caught up; IVS refuses the player Twitch let go. A video comes next.
        fixture.events.when(() -> PlayerEvents.setSpeed(media, 1f)).thenThrow(new IllegalStateException("released"));
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(60_000L);
        KeepLatency.tick(player);
        assertFalse(Guard.failed(Features.PLAYBACK_KEEP_LATENCY));
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(media, 1f), org.mockito.Mockito.times(1));
    }

    @Test
    public void aLoadOffTheMainThreadIsToldOnce() {
        io.github.sabopura.violatv.Fields.write(PlayerEvents.class, "toldOffMain", false);
        android.os.Looper main = mock(android.os.Looper.class);
        android.os.Looper other = mock(android.os.Looper.class);
        try (org.mockito.MockedStatic<android.os.Looper> loopers = org.mockito.Mockito.mockStatic(android.os.Looper.class);
             org.mockito.MockedStatic<android.util.Log> log = org.mockito.Mockito.mockStatic(android.util.Log.class)) {
            loopers.when(android.os.Looper::getMainLooper).thenReturn(main);
            loopers.when(android.os.Looper::myLooper).thenReturn(main);
            PlayerEvents.loading(new Object());
            log.verifyNoInteractions();
            loopers.when(android.os.Looper::myLooper).thenReturn(other);
            PlayerEvents.loading(new Object());
            PlayerEvents.loading(new Object());
            log.verify(() -> android.util.Log.w(eq(Guard.TAG), org.mockito.ArgumentMatchers.contains("off the main thread")), org.mockito.Mockito.times(1));
        }
    }

    @Test
    public void keepLatencyWaitsForADelay() {
        View view = fixture.theatreView();
        fixture.onScreen(player, view, null, 0);
        KeepLatency.tick(player);
        fixture.events.verify(() -> PlayerEvents.setSpeed(any(), anyFloat()), never());
    }

    @Test
    public void theLiveControlsGetTheirViewsAfterTheDelaySawTheCount() {
        View root = fixture.view();
        View count = fixture.view();
        View counted = fixture.view();
        fixture.events.when(() -> PlayerEvents.find(PlayerFixture.STATS, root)).thenReturn(count);
        fixture.events.when(() -> PlayerEvents.find(5, root)).thenReturn(root);
        try (MockedStatic<Latency> latency = mockStatic(Latency.class)) {
            latency.when(() -> Latency.stats(count)).thenReturn(counted);
            assertSame(counted, PlayerEvents.liveControl(PlayerFixture.STATS, root));
            assertSame(root, PlayerEvents.liveControl(5, root));
            assertNull(PlayerEvents.liveControl(6, root));
            latency.verify(() -> Latency.stats(any()), org.mockito.Mockito.times(1));
        }
        // Twitch's lookup runs once and its error goes on to Twitch, as without ViolaTV.
        fixture.events.when(() -> PlayerEvents.find(7, root)).thenThrow(new IllegalStateException("bridge"));
        try {
            PlayerEvents.liveControl(7, root);
            org.junit.Assert.fail("Twitch's error was swallowed");
        } catch (IllegalStateException expected) {
            fixture.events.verify(() -> PlayerEvents.find(7, root), org.mockito.Mockito.times(1));
        }
        // ViolaTV's own part failing leaves Twitch's view as found and stops the hooks.
        try (MockedStatic<Latency> latency = mockStatic(Latency.class)) {
            latency.when(() -> Latency.stats(count)).thenThrow(new IllegalStateException("broken"));
            assertSame(count, PlayerEvents.liveControl(PlayerFixture.STATS, root));
        }
        assertTrue(Guard.failed(Features.CORE_PLAYER_HOOKS));
    }

    @Test
    public void bridgesAreEmptyUntilPatched() {
        fixture.events.close();
        assertNull(PlayerEvents.viewOf(null));
        assertNull(PlayerEvents.wrapperOf(null));
        assertNull(PlayerEvents.mediaOf(null));
        PlayerEvents.retry(null, 0, true);
        PlayerEvents.setRate(null, 1f);
        assertNull(PlayerEvents.rateOf(null));
        PlayerEvents.pause(null);
        assertNull(PlayerEvents.stateOf(null));
        assertEquals(0, PlayerEvents.durationOf(null));
        assertEquals(0, PlayerEvents.latencyOf(null));
        PlayerEvents.setSpeed(null, 1f);
        PlayerEvents.setLowLatency(null, true);
        assertNull(PlayerEvents.find(0, null));
        Fields.forgetLedger();
        assertFalse("an unpatched ledger has nothing", PlayerEvents.applied(Features.PLAYBACK_RELOAD));
    }

    private static MotionEvent press(float x, float y) {
        MotionEvent event = mock(MotionEvent.class);
        when(event.getRawX()).thenReturn(x);
        when(event.getRawY()).thenReturn(y);
        return event;
    }
}
