/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = SleepTimerTest.Menu.class)
public class SleepTimerTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Player player = new Player();
    private SleepTimer.Telegram stock;

    @Before public void setUp() {
        stock = SleepTimer.telegram;
        restore();
        SleepTimer.telegram = player;
        PatchFamilyForTests.inBuild(PatchFamily.LYRICS);
    }

    @After public void restore() {
        SleepTimer.telegram = stock;
        SleepTimer.resetForTests();
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.SLEEP_TIMER.resetToDefault();
        Settings.LYRICS.resetToDefault();
        HookStatus.clear();
        ShadowToast.reset();
        Menu.items.clear();
    }

    /** A player that has a song in it. */
    private static final class Player implements SleepTimer.Telegram {
        final List<String> calls = new ArrayList<>();
        Object playing = "song";
        boolean paused;
        boolean endsAgainWhenPaused;
        Boolean answeredAgain;

        @Override public Object playing() { return playing; }

        @Override public boolean paused() { return paused; }

        @Override public void pause(Object message, boolean fade) {
            calls.add((fade ? "fade " : "pause ") + message);
            paused = true;
            if (endsAgainWhenPaused) answeredAgain = SleepTimer.trackEnded();
        }

        @Override public void seekStart(Object message) { calls.add("start " + message); }
    }

    @Implements(Lyrics.class)
    public static class Menu {
        static final List<String> items = new ArrayList<>();
        static Runnable last;

        @Implementation protected static void addItem(Object options, int icon, CharSequence text, Runnable action) {
            items.add(String.valueOf(text));
            last = action;
        }
    }

    private static void idle(long seconds) {
        ShadowLooper.idleMainLooper(seconds, TimeUnit.SECONDS);
    }

    private static List<String> openMenu() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View dots = new View(activity);
        Menu.items.clear();
        Lyrics.anchor(new FrameLayout(activity), dots);
        Lyrics.menu(new Object());
        return new ArrayList<>(Menu.items);
    }

    private static AlertDialog openPicker() {
        openMenu();
        Menu.last.run();
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static List<String> rows(AlertDialog dialog) {
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < dialog.getListView().getAdapter().getCount(); i++) {
            rows.add(String.valueOf(dialog.getListView().getAdapter().getItem(i)));
        }
        return rows;
    }

    private static void tap(AlertDialog dialog, String row) {
        int at = rows(dialog).indexOf(row);
        assertTrue(row + " in " + rows(dialog), at >= 0);
        shadowOf(dialog).clickOnItem(at);
        ShadowLooper.idleMainLooper();
    }

    @Test public void offByDefaultTheMenuAndTheEndOfATrackAreTelegrams() {
        assertFalse(Settings.SLEEP_TIMER.get());
        assertEquals(Collections.emptyList(), openMenu());
        SleepTimer.start(5);
        SleepTimer.startAtTrackEnd();
        assertFalse(SleepTimer.armed());
        assertFalse(SleepTimer.trackEnded());
        assertEquals(Collections.emptyList(), player.calls);
    }

    @Test public void eachMenuItemHasItsOwnSwitch() {
        Settings.LYRICS.save(true);
        assertEquals(Collections.singletonList("Lyrics"), openMenu());
        Settings.SLEEP_TIMER.save(true);
        assertEquals(Arrays.asList("Lyrics", "Sleep timer"), openMenu());
        Settings.LYRICS.save(false);
        assertEquals(Collections.singletonList("Sleep timer"), openMenu());
        PatchFamilyForTests.installed();
        assertEquals("a build without the end of a track", Collections.emptyList(), openMenu());
    }

    @Test public void thePickerSetsATimeShowsWhatsLeftAndTurnsItOff() {
        Settings.SLEEP_TIMER.save(true);
        AlertDialog picker = openPicker();
        assertEquals("Sleep timer", String.valueOf(shadowOf(picker).getTitle()));
        assertEquals(Arrays.asList("5 minutes", "15 minutes", "30 minutes", "45 minutes", "60 minutes", "End of this track"), rows(picker));

        tap(picker, "15 minutes");
        assertEquals("Pausing in 15 minutes", ShadowToast.getTextOfLatestToast());
        assertEquals(Collections.singletonList("Sleep timer: 15 min left"), openMenu());
        idle(150);
        assertEquals(Collections.singletonList("Sleep timer: 13 min left"), openMenu());

        picker = openPicker();
        assertEquals("Turn off timer", rows(picker).get(6));
        tap(picker, "Turn off timer");
        assertEquals("Sleep timer off", ShadowToast.getTextOfLatestToast());
        assertEquals(Collections.singletonList("Sleep timer"), openMenu());
        idle(3600);
        assertEquals("nothing is paused after it's off", Collections.emptyList(), player.calls);
    }

    @Test public void theTimePausesThePlayerOnceAndNothingElse() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.start(5);
        idle(299);
        assertEquals(Collections.emptyList(), player.calls);
        idle(2);
        assertEquals(Collections.singletonList("fade song"), player.calls);
        assertFalse(SleepTimer.armed());
        player.paused = false;
        idle(600);
        assertEquals("only once", 1, player.calls.size());
        assertTrue(String.join("\n", HookStatus.report()).contains("sleep timer paused the player"));
    }

    @Test public void aNewTimeReplacesTheOldOne() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.start(5);
        idle(60);
        SleepTimer.start(15);
        idle(600);
        assertEquals(Collections.emptyList(), player.calls);
        SleepTimer.startAtTrackEnd();
        idle(600);
        assertEquals("the end of the track replaces the time too", Collections.emptyList(), player.calls);
        assertEquals("Sleep timer: end of track", SleepTimer.title());
    }

    /** A phone asleep stops the clock a Handler runs on, never the one the timer reads. */
    @Test public void sleepCountsTowardTheTime() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.start(15);
        ShadowSystemClock.simulateDeepSleep(Duration.ofSeconds(895));
        idle(10);
        assertEquals("the next look at the clock sees the time is up", Collections.singletonList("fade song"), player.calls);
    }

    @Test public void aTimeThatRanOutLongAgoIsForgotten() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.start(5);
        // Paused by hand, the phone slept for hours, and the song was started again in the morning.
        ShadowSystemClock.simulateDeepSleep(Duration.ofHours(7));
        idle(10);
        assertEquals(Collections.emptyList(), player.calls);
        assertFalse(SleepTimer.armed());
        assertEquals("Sleep timer", SleepTimer.title());
    }

    @Test public void aPausedOrEmptyPlayerIsLeftAlone() {
        Settings.SLEEP_TIMER.save(true);
        player.paused = true;
        SleepTimer.start(5);
        idle(301);
        player.paused = false;
        player.playing = null;
        SleepTimer.start(5);
        idle(301);
        assertEquals(Collections.emptyList(), player.calls);
        assertFalse(SleepTimer.armed());
    }

    @Test public void theEndOfTheTrackGoesBackToItsStartAndPauses() {
        Settings.SLEEP_TIMER.save(true);
        AlertDialog picker = openPicker();
        tap(picker, "End of this track");
        assertEquals("Pausing when this track ends", ShadowToast.getTextOfLatestToast());
        assertEquals(Collections.singletonList("Sleep timer: end of track"), openMenu());
        assertTrue(SleepTimer.trackEnded());
        assertEquals("the start comes first", Arrays.asList("start song", "pause song"), player.calls);
        assertFalse(SleepTimer.armed());
    }

    @Test public void thePlayerReportingTheSameEndTwiceStaysPaused() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.startAtTrackEnd();
        player.endsAgainWhenPaused = true;
        assertTrue(SleepTimer.trackEnded());
        assertEquals(Boolean.TRUE, player.answeredAgain);
        assertTrue("and once it's back in Telegram's hands", SleepTimer.trackEnded());
        assertEquals(2, player.calls.size());
        SystemClock.sleep(SleepTimer.HELD);
        assertFalse("the next time that track ends is Telegram's", SleepTimer.trackEnded());
        player.playing = "next song";
        assertFalse(SleepTimer.trackEnded());
    }

    @Test public void turningTheSwitchOffOrPausingDropsTheTimer() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.start(5);
        Settings.SLEEP_TIMER.save(false);
        idle(301);
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.startAtTrackEnd();
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(Collections.emptyList(), openMenu());
        assertFalse(SleepTimer.trackEnded());
        PauseForTests.resume();
        SleepTimer.start(5);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        idle(301);
        PauseForTests.resume();
        idle(301);
        assertEquals(Collections.emptyList(), player.calls);
    }

    @Test public void aPlayerThatRefusesLeavesTheEndToTelegram() {
        Settings.SLEEP_TIMER.save(true);
        SleepTimer.telegram = new SleepTimer.Telegram() {
            @Override public Object playing() { return "song"; }

            @Override public boolean paused() { return false; }

            @Override public void pause(Object message, boolean fade) { throw new IllegalStateException("gone"); }

            @Override public void seekStart(Object message) {}
        };
        SleepTimer.startAtTrackEnd();
        assertFalse(SleepTimer.trackEnded());
        assertFalse(SleepTimer.trackEnded());
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.LYRICS));
    }
}
