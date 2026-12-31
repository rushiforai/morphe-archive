package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import android.os.SystemClock;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** D23: a video Twitch loads again after its stream broke off goes back to where it was playing. */
public class KeepPlaceTest {
    private static final long HOUR = 60 * 60_000L;
    private static final long MINUTE = 60_000L;
    private PlayerFixture fixture;
    private MockedStatic<SystemClock> clock;
    private long elapsed = 120_000L;
    private MockedStatic<KeepPlace> bridges;
    private final Object presenter = new Object();
    private final Object media = new Object();
    private Object wrapper;
    private View view;
    private final Object video = new Object();
    private String state;
    private String id;
    private long position;
    private long length;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        clock = mockStatic(SystemClock.class);
        clock.when(SystemClock::elapsedRealtime).thenAnswer(call -> elapsed);
        bridges = mockStatic(KeepPlace.class, CALLS_REAL_METHODS);
        view = fixture.theatreView();
        wrapper = fixture.onScreen(presenter, view, media, HOUR);
        length = HOUR;
        state = "PLAYING";
        id = "2943110582";
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenAnswer(call -> state);
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenAnswer(call -> position);
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenAnswer(call -> length);
        bridges.when(() -> KeepPlace.videoOf(any())).thenReturn(video);
        bridges.when(() -> KeepPlace.idOf(video)).thenAnswer(call -> id);
        PlayerFixture.write(KeepPlace.class, "place", -1L);
        PlayerFixture.write(KeepPlace.class, "reloaded", 0L);
        PlayerFixture.write(KeepPlace.class, "video", null);
        PlayerFixture.write(KeepPlace.class, "media", new java.lang.ref.WeakReference<>(null));
        PlayerFixture.write(KeepPlace.class, "presenter", new java.lang.ref.WeakReference<>(null));
    }

    @After
    public void stop() {
        bridges.close();
        fixture.close();
        clock.close();
    }

    private void tick() {
        KeepPlace.tick(presenter, fixture.context);
    }

    /** The stream broke off: the IVS player is in error when Twitch loads the video again. */
    private void brokenLoad() {
        state = "ERROR";
        PlayerEvents.loading(wrapper);
    }

    /** The place was kept [minutes] ago, and no tick kept it since. */
    private void keptAgo(long minutes) {
        elapsed += minutes * MINUTE;
    }

    private void neverSought() {
        bridges.verify(() -> KeepPlace.seekTo(any(), anyInt()), never());
    }

    @Test
    public void aLoadThatSendsTheVideoBackIsPutBackOnce() {
        position = 63 * MINUTE;
        tick();
        brokenLoad();
        assertTrue((long) PlayerFixture.read(KeepPlace.class, "reloaded") > 0);
        state = "BUFFERING";
        position = 60 * MINUTE;
        tick();
        neverSought();
        state = "PLAYING";
        tick();
        bridges.verify(() -> KeepPlace.seekTo(presenter, (int) (63 * MINUTE)));
        assertEquals("Back to where the video was", fixture.notes.get(0));
        // Once: the place is kept again from here on.
        tick();
        bridges.verify(() -> KeepPlace.seekTo(any(), anyInt()));
    }

    @Test
    public void anIdleLoadIsPutBackTooAndAnEndedOrReadyOneIsNot() {
        position = 63 * MINUTE;
        tick();
        state = "ENDED";
        KeepPlace.loading(wrapper);
        state = "READY";
        KeepPlace.loading(wrapper);
        assertEquals(0L, (long) PlayerFixture.read(KeepPlace.class, "reloaded"));
        state = "IDLE";
        KeepPlace.loading(wrapper);
        state = "PLAYING";
        position = 0;
        tick();
        bridges.verify(() -> KeepPlace.seekTo(presenter, (int) (63 * MINUTE)));
    }

    @Test
    public void theViewersOwnSeekIsLeftAlone() {
        position = 63 * MINUTE;
        tick();
        position = 10 * MINUTE;
        tick();
        tick();
        neverSought();
    }

    @Test
    public void aSeekRightAfterAQualityChangeIsLeftAlone() {
        position = 63 * MINUTE;
        tick();
        // Twitch's load for a quality, while the video plays, a second after the last tick: the place is kept from there.
        position = 63 * MINUTE + 1_000;
        KeepPlace.loading(wrapper);
        assertEquals(0L, (long) PlayerFixture.read(KeepPlace.class, "reloaded"));
        assertEquals(63 * MINUTE + 1_000, (long) PlayerFixture.read(KeepPlace.class, "place"));
        position = 10 * MINUTE;
        tick();
        tick();
        neverSought();
    }

    @Test
    public void aVideoThatPlayedOnWithoutTicksIsLeftWhereItPlays() {
        position = 63 * MINUTE;
        tick();
        // Eight minutes on with no tick, it plays at 71 minutes when the stream breaks off and loads there again.
        keptAgo(8);
        brokenLoad();
        state = "PLAYING";
        position = 71 * MINUTE;
        tick();
        neverSought();
        // Kept from there: a later broken load that goes back to 63 minutes is put back to 71.
        brokenLoad();
        state = "PLAYING";
        position = 63 * MINUTE;
        tick();
        bridges.verify(() -> KeepPlace.seekTo(presenter, (int) (71 * MINUTE)));
    }

    @Test
    public void aLoadOfAnotherVideoOrInAnotherPlayerIsLeftAlone() {
        position = 63 * MINUTE;
        tick();
        // Another video of the same length in the same player.
        brokenLoad();
        state = "PLAYING";
        id = "2942122269";
        position = 0;
        tick();
        neverSought();
        // The same video opened in another presenter (a link with a time, Continue Watching).
        id = "2943110582";
        position = 63 * MINUTE;
        tick();
        brokenLoad();
        state = "PLAYING";
        position = 20 * MINUTE;
        Object another = new Object();
        fixture.events.when(() -> PlayerEvents.wrapperOf(another)).thenReturn(wrapper);
        KeepPlace.tick(another, fixture.context);
        neverSought();
        assertEquals(20 * MINUTE, (long) PlayerFixture.read(KeepPlace.class, "place"));
        // Another player's load, and a load before any place: nothing to wait for.
        KeepPlace.loading(new Object());
        PlayerFixture.write(KeepPlace.class, "place", -1L);
        KeepPlace.loading(wrapper);
        assertEquals(0L, (long) PlayerFixture.read(KeepPlace.class, "reloaded"));
    }

    @Test
    public void aVideoStillBeingRecordedThatLoadsAtItsEndGoesBack() {
        position = 11 * MINUTE;
        tick();
        length = HOUR + 2_000;
        position += 2_000;
        tick();
        // Five minutes without ticks, then a fresh load at the end of a video grown by four.
        keptAgo(5);
        brokenLoad();
        state = "PLAYING";
        length = HOUR + 4 * MINUTE;
        position = length - 5_000;
        tick();
        bridges.verify(() -> KeepPlace.seekTo(presenter, (int) (11 * MINUTE + 2_000)));
    }

    @Test
    public void aLiveStreamOrAClipIsNeverKept() {
        // A clip's presenter is no video presenter: the read of its video fails its cast.
        bridges.when(() -> KeepPlace.videoOf(any())).thenThrow(new ClassCastException("a clip's presenter"));
        position = 40_000;
        tick();
        assertEquals(-1L, (long) PlayerFixture.read(KeepPlace.class, "place"));
        assertTrue(!Guard.failed(Features.PLAYBACK_KEEP_PLACE));
        bridges.when(() -> KeepPlace.videoOf(any())).thenReturn(null);
        tick();
        assertEquals(-1L, (long) PlayerFixture.read(KeepPlace.class, "place"));
        bridges.when(() -> KeepPlace.videoOf(any())).thenReturn(video);
        length = 0;
        tick();
        assertEquals(-1L, (long) PlayerFixture.read(KeepPlace.class, "place"));
    }

    @Test
    public void aLoadThatTakesTooLongIsLeftAsItIs() {
        position = 63 * MINUTE;
        tick();
        brokenLoad();
        elapsed += KeepPlace.WAIT_MILLIS + 1;
        state = "PLAYING";
        position = 0;
        tick();
        neverSought();
    }

    @Test
    public void offItKeepsNothingAndAFailureStopsIt() {
        Switches.set(Features.PLAYBACK_KEEP_PLACE, false);
        position = 63 * MINUTE;
        tick();
        brokenLoad();
        state = "PLAYING";
        position = 0;
        tick();
        neverSought();
        Switches.set(Features.PLAYBACK_KEEP_PLACE, true);
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenThrow(new IllegalStateException("released"));
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_KEEP_PLACE));
        PlayerFixture.write(KeepPlace.class, "place", 0L);
        fixture.events.when(() -> PlayerEvents.mediaOf(any())).thenThrow(new IllegalStateException("released"));
        Switches.reset();
        KeepPlace.loading(wrapper);
        assertTrue(Guard.failed(Features.PLAYBACK_KEEP_PLACE));
    }
}
