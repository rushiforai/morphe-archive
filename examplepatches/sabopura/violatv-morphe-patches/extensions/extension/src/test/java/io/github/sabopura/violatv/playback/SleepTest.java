package io.github.sabopura.violatv.playback;

import io.github.sabopura.violatv.Fields;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.view.View;

import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The sleep timer's end of a video and its fade (D8). */
public class SleepTest {
    private static final long HOUR = 60 * 60_000L;
    private PlayerFixture fixture;
    private final Object player = new Object();
    private final Object media = new Object();
    private View view;
    /** The volume the IVS player has now, as the fade's bridges read and set it. */
    private float volume;
    private long position;

    @Before
    public void start() {
        fixture = new PlayerFixture();
        view = fixture.theatreView();
        volume = 0.8f;
        fixture.events.when(() -> PlayerEvents.volumeOf(media)).thenAnswer(call -> volume);
        fixture.events.when(() -> PlayerEvents.setVolume(eq(media), anyFloat())).thenAnswer(call -> {
            volume = call.getArgument(1);
            return null;
        });
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenAnswer(call -> position);
    }

    @After
    public void stop() {
        fixture.close();
    }

    /** Picks item [which] of the timer's list, and returns the list's labels. */
    private CharSequence[] pick(int which) {
        try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
            Sleep.choose();
            ArgumentCaptor<String[]> labels = ArgumentCaptor.forClass(String[].class);
            ArgumentCaptor<PickSheet.Picked> picked = ArgumentCaptor.forClass(PickSheet.Picked.class);
            sheets.verify(() -> PickSheet.show(any(), anyInt(), any(), labels.capture(), anyInt(), picked.capture()));
            picked.getValue().picked(which);
            return labels.getValue();
        }
    }

    @Test
    public void theTimerCountsThePhonesRunningTimeNotItsClock() {
        // QA 1.1.0, R1b-2: the timer kept the wall clock, so the clock set back a day left "1455 min" and forward a
        // day paused at once. The phone's running time doesn't move with the clock.
        long[] running = {5_000_000L};
        Sleep.clock = () -> running[0];
        fixture.onScreen(player, view, media, 0);
        pick(1);
        assertEquals("Sleep timer: 15 min left", Sleep.label());
        running[0] += 14 * 60_000L + 30_000L;
        assertEquals("Sleep timer: 1 min left", Sleep.label());
        running[0] += 31_000L;
        fixture.runPosted();
        fixture.events.verify(() -> PlayerEvents.pause(player));
        assertEquals("Sleep timer: off", Sleep.label());
    }

    @Test
    public void aVideoOffersItsEndAndPausesJustBeforeIt() {
        fixture.onScreen(player, view, media, HOUR);
        position = HOUR - 5 * 60_000L;
        CharSequence[] labels = pick(Sleep.MINUTES.length);
        assertEquals("End of this video", labels[Sleep.MINUTES.length]);
        assertEquals("Sleep timer: at the end of this video", Sleep.label());
        clearInvocations(fixture.main);
        fixture.runPosted();
        assertEquals("five minutes left: no fade yet", 0.8f, volume, 0.001f);
        verify(fixture.main).postDelayed(any(Runnable.class), eq(Sleep.END_CHECK_MILLIS));
        // Twice the speed: the end comes in half the time, inside the fade.
        fixture.events.when(() -> PlayerEvents.rateOf(player)).thenReturn(2f);
        position = HOUR - 60_000L;
        fixture.runPosted();
        assertEquals(0.8f * (30_000 - Sleep.BEFORE_END_MILLIS) / Sleep.FADE_MILLIS, volume, 0.001f);
        position = HOUR - 400;
        fixture.runPosted();
        fixture.events.verify(() -> PlayerEvents.pause(player));
        assertEquals("the sound is back for the next play", 0.8f, volume, 0.001f);
        assertEquals("Sleep timer: paused", fixture.notes.get(0));
        assertEquals("Sleep timer: off", Sleep.label());
    }

    @Test
    public void aSeekNearTheEndIsCaughtWithinTwoSeconds() {
        Switches.tick(Features.CHECK_PLAYBACK_SLEEP_TIMER_FADE, false);
        fixture.onScreen(player, view, media, HOUR);
        position = 0;
        Sleep.atEnd(fixture.context, player);
        clearInvocations(fixture.main);
        fixture.runPosted();
        verify(fixture.main).postDelayed(any(Runnable.class), eq(Sleep.END_CHECK_MILLIS));
        // The viewer seeks to 15 seconds before the end: the next check, 2 seconds on, sees it, and checks closer near the end.
        position = HOUR - 15_000L;
        clearInvocations(fixture.main);
        fixture.runPosted();
        verify(fixture.main).postDelayed(any(Runnable.class), eq(Sleep.END_CHECK_MILLIS));
        position = HOUR - 7_000L;
        clearInvocations(fixture.main);
        fixture.runPosted();
        verify(fixture.main).postDelayed(any(Runnable.class), eq(Sleep.END_CHECK_CLOSE_MILLIS));
        position = HOUR - Sleep.BEFORE_END_MILLIS - 100;
        clearInvocations(fixture.main);
        fixture.runPosted();
        verify(fixture.main).postDelayed(any(Runnable.class), eq(100L));
        position = HOUR - Sleep.BEFORE_END_MILLIS;
        fixture.runPosted();
        fixture.events.verify(() -> PlayerEvents.pause(player));
    }

    @Test
    public void aVideoStillBeingRecordedGrowsAndAReloadWaits() {
        fixture.onScreen(player, view, media, HOUR);
        position = HOUR - 5 * 60_000L;
        Sleep.atEnd(fixture.context, player);
        // The recording grew: the same video, its end later.
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(HOUR + 10 * 60_000L);
        fixture.runPosted();
        assertEquals("Sleep timer: at the end of this video", Sleep.label());
        // Twitch loads it again and knows no length for now: the wait goes on, nothing paused.
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(0L);
        clearInvocations(fixture.main);
        fixture.runPosted();
        verify(fixture.main).postDelayed(any(Runnable.class), eq(Sleep.END_CHECK_MILLIS));
        assertEquals("Sleep timer: at the end of this video", Sleep.label());
        fixture.events.verify(() -> PlayerEvents.pause(any()), never());
        Sleep.set(fixture.context, 0, System.currentTimeMillis());
    }

    @Test
    public void aLiveStreamOffersNoEnd() {
        fixture.onScreen(player, view, media, 0);
        assertEquals(Sleep.MINUTES.length, pick(1).length);
        Sleep.set(fixture.context, 0, System.currentTimeMillis());
    }

    @Test
    public void anotherVideoOrAClosedPlayerEndsTheWaitWithoutAPause() {
        fixture.onScreen(player, view, media, HOUR);
        Sleep.atEnd(fixture.context, player);
        // A shorter video in the same player: another video.
        fixture.events.when(() -> PlayerEvents.durationOf(media)).thenReturn(HOUR - 60_000L);
        fixture.runPosted();
        assertEquals("Sleep timer: off", Sleep.label());
        // Another IVS player under the same presenter.
        fixture.onScreen(player, view, media, HOUR);
        Sleep.atEnd(fixture.context, player);
        fixture.onScreen(player, view, new Object(), HOUR);
        fixture.runPosted();
        assertEquals("Sleep timer: off", Sleep.label());
        fixture.onScreen(player, view, media, HOUR);
        Sleep.atEnd(fixture.context, player);
        Fields.noPlayer();
        fixture.runPosted();
        assertEquals("Sleep timer: off", Sleep.label());
        fixture.events.verify(() -> PlayerEvents.pause(any()), never());
        // A player that has no IVS player yet, or a video not loaded yet, cannot be waited for.
        Sleep.atEnd(fixture.context, new Object());
        assertEquals("Sleep timer: off", Sleep.label());
        assertEquals("The video isn't ready yet: try again in a moment", fixture.notes.get(0));
        fixture.onScreen(player, view, media, 0);
        Sleep.atEnd(fixture.context, player);
        assertEquals("Sleep timer: off", Sleep.label());
        assertEquals(2, fixture.notes.size());
    }

    @Test
    public void theFadeLowersTheTimedEndAndGivesTheVolumeBack() {
        fixture.onScreen(player, view, media, 0);
        long now = System.currentTimeMillis();
        Sleep.set(fixture.context, 15, now - 14 * 60_000L - 30_000L);
        fixture.runPosted();
        assertEquals("half the last minute left: half the volume", 0.4f, volume, 0.02f);
        // A new time gives the sound back at once.
        Sleep.set(fixture.context, 30, now);
        assertEquals(0.8f, volume, 0.001f);
        // Without the check, the last minute keeps its sound.
        Switches.tick(Features.CHECK_PLAYBACK_SLEEP_TIMER_FADE, false);
        Sleep.set(fixture.context, 15, now - 14 * 60_000L - 30_000L);
        fixture.runPosted();
        assertEquals(0.8f, volume, 0.001f);
        Sleep.set(fixture.context, 0, now);
    }

    @Test
    public void aMuteDuringTheFadeStaysToThePause() {
        fixture.onScreen(player, view, media, 0);
        long start = System.currentTimeMillis() - 14 * 60_000L - 30_000L;
        Sleep.set(fixture.context, 15, start);
        fixture.runPosted();
        volume = 0f; // Twitch's mute button
        fixture.runPosted();
        fixture.runPosted();
        assertEquals("the fade gave the player up", 0f, volume, 0.001f);
        PlayerFixture.write(Sleep.class, "deadline", System.currentTimeMillis() - 1);
        fixture.runPosted();
        fixture.events.verify(() -> PlayerEvents.pause(player));
        assertEquals("muted stays muted after the pause", 0f, volume, 0.001f);
    }

    @Test
    public void anUnmuteDuringTheFadeStaysToo() {
        fixture.onScreen(player, view, media, 0);
        volume = 0.5f;
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 14 * 60_000L - 30_000L);
        fixture.runPosted();
        assertEquals(0.25f, volume, 0.02f);
        volume = 1f; // the viewer turns the sound up
        fixture.runPosted();
        fixture.runPosted();
        assertEquals(1f, volume, 0.001f);
        // A new time: nothing puts the old volume back over the viewer's.
        Sleep.set(fixture.context, 30, System.currentTimeMillis());
        assertEquals(1f, volume, 0.001f);
        // The next timer fades again.
        Sleep.set(fixture.context, 15, System.currentTimeMillis() - 14 * 60_000L - 30_000L);
        fixture.runPosted();
        assertEquals(0.5f, volume, 0.02f);
        // A mute right after a step, then the timer off: the mute stays.
        volume = 0f;
        Sleep.set(fixture.context, 0, System.currentTimeMillis());
        assertEquals(0f, volume, 0.001f);
    }

    @Test
    public void theTimerOffOrAFailedBridgeStopsTheFadeAndTheFeature() {
        fixture.onScreen(player, view, media, HOUR);
        position = HOUR - 30_000L;
        Sleep.atEnd(fixture.context, player);
        fixture.runPosted();
        assertTrue(volume < 0.8f);
        Switches.set(Features.PLAYBACK_SLEEP_TIMER, false);
        fixture.runPosted();
        assertEquals("off: the sound is back, nothing paused", 0.8f, volume, 0.001f);
        fixture.events.verify(() -> PlayerEvents.pause(any()), never());
        Switches.set(Features.PLAYBACK_SLEEP_TIMER, true);
        Sleep.atEnd(fixture.context, player);
        fixture.events.when(() -> PlayerEvents.positionOf(media)).thenThrow(new IllegalStateException("released"));
        fixture.runPosted();
        assertTrue(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
    }

    @Test
    public void aChoiceThatFailsTurnsTheTimerOffNotTheApp() {
        fixture.onScreen(player, view, media, HOUR);
        try (MockedStatic<PickSheet> sheets = mockStatic(PickSheet.class)) {
            Sleep.choose();
            ArgumentCaptor<PickSheet.Picked> picked = ArgumentCaptor.forClass(PickSheet.Picked.class);
            sheets.verify(() -> PickSheet.show(any(), anyInt(), any(), any(), anyInt(), picked.capture()));
            fixture.events.when(() -> PlayerEvents.durationOf(media)).thenThrow(new IllegalStateException("released"));
            picked.getValue().picked(Sleep.MINUTES.length);
        }
        assertTrue(Guard.failed(Features.PLAYBACK_SLEEP_TIMER));
    }

    @Test
    public void theEndIsNamedInJapanese() {
        Locale.setDefault(Locale.JAPANESE);
        fixture.onScreen(player, view, media, HOUR);
        assertEquals("この動画の終わり", pick(Sleep.MINUTES.length)[Sleep.MINUTES.length]);
        assertEquals("スリープタイマー：この動画の終わり", Sleep.label());
        Sleep.set(fixture.context, 0, System.currentTimeMillis());
    }
}
