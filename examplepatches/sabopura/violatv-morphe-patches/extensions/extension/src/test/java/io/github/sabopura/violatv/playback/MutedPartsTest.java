package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import android.os.SystemClock;
import android.view.View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** P3: a video playing into a part Twitch muted jumps to its end, once, through the video's own seek. */
public class MutedPartsTest {
    private static final long MINUTE = 60_000L;
    private static final String ANSWER = "{\"data\":{\"video\":{\"muteInfo\":{\"mutedSegmentConnection\":{\"nodes\":["
            + "{\"duration\":180,\"offset\":600},{\"duration\":180,\"offset\":0},{\"duration\":180,\"offset\":180},"
            + "{\"duration\":180,\"offset\":3420}]}}}}}";
    private PlayerFixture fixture;
    private MockedStatic<SystemClock> clock;
    private long elapsed = 120_000L;
    private MockedStatic<MutedParts> bridges;
    private MockedStatic<StitchedAds> gql;
    private final List<String> asked = new ArrayList<>();
    private final Executor io = Gql.io;
    private final Executor main = Gql.main;
    private final Object presenter = new Object();
    private final Object media = new Object();
    private final Object video = new Object();
    private String answer = ANSWER;
    private String state = "PLAYING";
    private long position;
    private long length = 60 * MINUTE;
    /** How long each tick comes after the one before. */
    private long step = 2_000;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        clock = mockStatic(SystemClock.class);
        clock.when(SystemClock::elapsedRealtime).thenAnswer(call -> elapsed);
        View view = fixture.theatreView();
        fixture.onScreen(presenter, view, media, 60 * MINUTE);
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenAnswer(call -> length);
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenAnswer(call -> position);
        fixture.events.when(() -> PlayerEvents.stateOf(media)).thenAnswer(call -> state);
        bridges = mockStatic(MutedParts.class, CALLS_REAL_METHODS);
        bridges.when(() -> MutedParts.videoOf(presenter)).thenReturn(video);
        bridges.when(() -> MutedParts.idOf(video)).thenReturn("v2940728802");
        gql = mockStatic(StitchedAds.class);
        gql.when(() -> StitchedAds.fetchText(eq(StitchedAds.GQL), anyString(), eq(Gql.MOST_BYTES))).thenAnswer(call -> {
            asked.add(new JSONObject((String) call.getArgument(1)).getJSONObject("variables").getString("id"));
            if (answer == null) throw new IOException("offline");
            return answer;
        });
        Gql.io = Runnable::run;
        Gql.main = Runnable::run;
        MutedParts.KNOWN.clear();
        for (String name : new String[]{"asking", "failedVideo", "video"}) PlayerFixture.write(MutedParts.class, name, null);
        PlayerFixture.write(MutedParts.class, "failedAt", 0L);
        PlayerFixture.write(MutedParts.class, "last", MutedParts.FRESH);
        PlayerFixture.write(MutedParts.class, "handled", -1L);
        PlayerFixture.write(KeepPlace.class, "reloaded", 0L);
        PlayerFixture.write(KeepPlace.class, "putBack", 0L);
    }

    @After
    public void stop() {
        Gql.io = io;
        Gql.main = main;
        gql.close();
        bridges.close();
        fixture.close();
        clock.close();
    }

    private void tick() {
        elapsed += step;
        MutedParts.tick(presenter, fixture.context);
    }

    private void at(long millis) {
        position = millis;
        tick();
    }

    private void neverSought() {
        bridges.verify(() -> MutedParts.seekTo(any(), anyInt()), never());
    }

    @Test
    public void thePartsAreAskedForOnceAndJoinedWhereTheyTouch() {
        at(30_000);
        at(32_000);
        assertEquals(Collections.singletonList("2940728802"), asked);
        List<long[]> parts = MutedParts.KNOWN.get("2940728802");
        assertEquals(3, parts.size());
        assertArrayEquals(new long[]{0, 6 * MINUTE}, parts.get(0));
        assertArrayEquals(new long[]{10 * MINUTE, 13 * MINUTE}, parts.get(1));
        assertArrayEquals(new long[]{57 * MINUTE, 60 * MINUTE}, parts.get(2));
    }

    @Test
    public void playingIntoAPartJumpsToItsEndOnceWithANote() {
        at(0);
        at(9 * MINUTE + 59_000);
        neverSought();
        at(10 * MINUTE + 1_000);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (13 * MINUTE)));
        assertEquals("Skipped a muted part (3:00)", fixture.notes.get(0));
        // The player hasn't moved yet at the next tick: no second jump.
        at(10 * MINUTE + 3_000);
        bridges.verify(() -> MutedParts.seekTo(any(), anyInt()), times(1));
    }

    @Test
    public void aVideoThatOpensInAPartSkipsItAtItsStart() {
        at(0);
        at(1_500);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (6 * MINUTE)));
    }

    @Test
    public void aSeekIntoTheMiddleOfAPartIsTheViewersOwn() {
        at(0);
        at(4 * MINUTE + 59_000);
        at(11 * MINUTE);
        at(11 * MINUTE + 2_000);
        neverSought();
        // Out of it and played into again later, it is skipped as usual.
        at(13 * MINUTE + 5_000);
        at(9 * MINUTE + 59_000);
        at(10 * MINUTE + 1_000);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (13 * MINUTE)));
    }

    @Test
    public void aSeekToAPartsStartOrJustBeforeItIsTheViewersOwn() {
        at(0);
        at(9 * MINUTE + 55_000);
        // Ten seconds on in one tick: a jump of the viewer's, which lands just past the part's start.
        at(10 * MINUTE + 5_000);
        neverSought();
        at(13 * MINUTE + 1_000);
        // Back to its very start by hand: heard out too.
        at(10 * MINUTE);
        at(10 * MINUTE + 2_000);
        neverSought();
    }

    @Test
    public void atTwiceTheSpeedATickGoesTwiceAsFar() {
        fixture.events.when(() -> PlayerEvents.rateOf(presenter)).thenReturn(2f);
        at(0);
        at(9 * MINUTE + 57_000);
        at(10 * MINUTE + 1_000);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (13 * MINUTE)));
    }

    @Test
    public void nothingIsSkippedWhileTheVideosPlaceIsPutBack() {
        Switches.set(Features.PLAYBACK_KEEP_PLACE, true);
        at(0);
        // The stream broke off and Twitch loads the video again at its start, a muted part: the place waits to be put back.
        PlayerFixture.write(KeepPlace.class, "reloaded", elapsed);
        at(1_000);
        PlayerFixture.write(KeepPlace.class, "reloaded", 0L);
        // Keep the place sought back this tick: its seek still lands.
        PlayerFixture.write(KeepPlace.class, "putBack", elapsed);
        at(1_500);
        neverSought();
        // Landed in the middle of a part it played in before: heard out.
        elapsed += KeepPlace.SETTLE_MILLIS + 1;
        at(11 * MINUTE);
        at(11 * MINUTE + 2_000);
        neverSought();
        // Played on into the next part, it is skipped as usual.
        at(56 * MINUTE + 59_000);
        length = 70 * MINUTE;
        at(57 * MINUTE + 1_000);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (60 * MINUTE)));
    }

    @Test
    public void whileTheSleepTimerWaitsForTheEndAPartNearItPlays() {
        length = 60 * MINUTE + 8_000;
        at(0);
        at(56 * MINUTE + 59_000);
        try (MockedStatic<Sleep> sleep = mockStatic(Sleep.class, CALLS_REAL_METHODS)) {
            sleep.when(() -> Sleep.endsVideo(presenter)).thenReturn(true);
            at(57 * MINUTE + 1_000);
            neverSought();
        }
        // Without the timer the same part is skipped (eight seconds are left after it).
        PlayerFixture.write(MutedParts.class, "handled", -1L);
        at(56 * MINUTE + 59_000);
        at(57 * MINUTE + 1_000);
        bridges.verify(() -> MutedParts.seekTo(presenter, (int) (60 * MINUTE)));
        assertFalse(Sleep.endsVideo(presenter));
        assertFalse(Sleep.endsVideo(null));
    }

    @Test
    public void anAnswerForAVideoLeftKeepsTheAskOfTheOneOnScreen() {
        List<Runnable> answers = new ArrayList<>();
        Gql.main = answers::add;
        at(0);
        bridges.when(() -> MutedParts.idOf(video)).thenReturn("2940000000");
        at(0);
        assertEquals("2940000000", PlayerFixture.read(MutedParts.class, "asking"));
        answers.get(0).run();
        assertEquals("2940000000", PlayerFixture.read(MutedParts.class, "asking"));
        assertTrue(MutedParts.KNOWN.containsKey("2940728802"));
        at(2_000);
        assertEquals(2, asked.size());
        answer = null;
        bridges.when(() -> MutedParts.idOf(video)).thenReturn("2941111111");
        at(0);
        answers.get(1).run();
        answers.get(2).run();
        assertNull(PlayerFixture.read(MutedParts.class, "asking"));
        assertEquals("2941111111", PlayerFixture.read(MutedParts.class, "failedVideo"));
    }

    @Test
    public void onlyANumberIsAVideosId() {
        for (String id : new String[]{"", "v", "12a", "1/2", "123456789012345678901"}) {
            bridges.when(() -> MutedParts.idOf(video)).thenReturn(id);
            assertNull(id, MutedParts.videoId(presenter));
        }
        bridges.when(() -> MutedParts.idOf(video)).thenReturn("12345678901234567890");
        assertEquals("12345678901234567890", MutedParts.videoId(presenter));
    }

    @Test
    public void aPartRunningToTheEndOrAPausedVideoIsLeft() {
        at(0);
        at(56 * MINUTE + 59_000);
        at(57 * MINUTE + 1_000);
        state = "PAUSED";
        at(10 * MINUTE + 1_000);
        neverSought();
        assertTrue(fixture.notes.isEmpty());
    }

    @Test
    public void liveStreamsClipsAndOffDoNothing() {
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(0L);
        at(1_000);
        bridges.when(() -> MutedParts.videoOf(presenter)).thenThrow(new ClassCastException("a clip's presenter"));
        at(1_000);
        bridges.when(() -> MutedParts.videoOf(presenter)).thenReturn(null);
        at(1_000);
        assertTrue(asked.isEmpty());
        bridges.when(() -> MutedParts.videoOf(presenter)).thenReturn(video);
        length = 60 * MINUTE;
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenAnswer(call -> length);
        Switches.set(Features.PLAYBACK_SKIP_MUTED, false);
        at(1_000);
        assertTrue(asked.isEmpty());
        assertNull(PlayerFixture.read(MutedParts.class, "video"));
        Switches.set(Features.PLAYBACK_SKIP_MUTED, true);
        at(1_000);
        assertEquals(1, asked.size());
        MutedParts.tick(new Object(), fixture.context);
        assertEquals(1, asked.size());
    }

    @Test
    public void anotherVideoStartsOverAndAFailedAskWaitsBeforeTheNext() {
        answer = null;
        at(0);
        at(2_000);
        assertEquals(1, asked.size());
        assertNull(MutedParts.KNOWN.get("2940728802"));
        elapsed += MutedParts.RETRY_MILLIS + 1;
        answer = "{\"data\":{\"video\":{\"muteInfo\":null}}}";
        at(4_000);
        assertEquals(2, asked.size());
        assertTrue(MutedParts.KNOWN.get("2940728802").isEmpty());
        at(6_000);
        assertEquals(2, asked.size());
        bridges.when(() -> MutedParts.idOf(video)).thenReturn("2940000000");
        answer = "{\"data\":{\"video\":null}}";
        at(0);
        assertEquals("2940000000", PlayerFixture.read(MutedParts.class, "video"));
        assertEquals(3, asked.size());
        assertNull(MutedParts.KNOWN.get("2940000000"));
    }

    @Test
    public void aPendingAskIsNotSentAgain() {
        Gql.main = work -> { };
        at(0);
        at(2_000);
        assertEquals(1, asked.size());
        assertEquals("2940728802", PlayerFixture.read(MutedParts.class, "asking"));
    }

    @Test
    public void aBrokenAnswerSkipsItsBadPartsAndKeepsAtMostSoMany() throws Exception {
        StringBuilder nodes = new StringBuilder("null,{\"offset\":-5,\"duration\":180},{\"offset\":60,\"duration\":0},{\"offset\":999999999,\"duration\":180}");
        // Seconds so large that in milliseconds they would wrap round to a small number.
        nodes.append(",{\"offset\":18446744073709552,\"duration\":180},{\"offset\":60,\"duration\":18446744073709552}");
        for (int i = 0; i < 600; i++) nodes.append(",{\"offset\":").append(i * 1000).append(",\"duration\":180}");
        List<long[]> parts = MutedParts.read(new JSONObject("{\"video\":{\"muteInfo\":{\"mutedSegmentConnection\":{\"nodes\":[" + nodes + "]}}}}"));
        // Only the first MOST nodes are read: six bad ones, then the good.
        assertEquals(MutedParts.MOST - 6, parts.size());
        assertArrayEquals(new long[]{0, 3 * MINUTE}, parts.get(0));
        assertTrue(MutedParts.read(new JSONObject("{\"video\":{}}")).isEmpty());
        assertTrue(MutedParts.read(new JSONObject("{\"video\":{\"muteInfo\":{}}}")).isEmpty());
        assertNull(MutedParts.read(new JSONObject("{}")));
        assertNull(MutedParts.partAt(parts, -1));
    }

    @Test
    public void anErrorTurnsTheFeatureOff() {
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenThrow(new IllegalStateException("broken"));
        MutedParts.KNOWN.put("2940728802", new ArrayList<>());
        tick();
        assertTrue(Guard.failed(Features.PLAYBACK_SKIP_MUTED));
        assertFalse(MutedParts.on());
    }

    @Test
    public void thePlayerOnScreenTicksIt() {
        OnScreen.tick();
        assertEquals(1, asked.size());
    }

    @Test
    public void theBridgesAreEmptyUntilPatched() {
        bridges.close();
        assertNull(MutedParts.videoOf(presenter));
        assertNull(MutedParts.idOf(video));
        MutedParts.seekTo(presenter, 1);
        assertNull(MutedParts.videoId(presenter));
        bridges = mockStatic(MutedParts.class, CALLS_REAL_METHODS);
    }
}
