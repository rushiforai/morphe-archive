/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class VideoLoopingTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /**
     * The patch is in Morphe Manager's default selection with its switch off. These tests turn it
     * on, and clear everything first so a test that stopped half way leaves nothing behind.
     */
    @Before public void turnTheSwitchOn() {
        restore();
        Settings.DISABLE_VIDEO_LOOPING.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.DISABLE_VIDEO_LOOPING.resetToDefault();
        HookStatus.clear();
    }

    /** The switch starts off, so a default build loops videos as Threads does until it's turned on. */
    @Test public void theSwitchStartsOffAndOnStopsAVideoThreadsWouldLoop() {
        assertFalse("the switch starts on", Settings.DISABLE_VIDEO_LOOPING.defaultValue);
        assertTrue(Settings.DISABLE_VIDEO_LOOPING.get());
        assertFalse(VideoLooping.loop(true));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.VIDEO_LOOPING + ": invoked 1"));
        assertTrue(report, report.contains(VideoLooping.STOPPED + " 1"));
    }

    /** Off, a video Threads loops keeps looping, and one it plays once still plays once. */
    @Test public void offLeavesThreadsAnswerEitherWay() {
        Settings.DISABLE_VIDEO_LOOPING.save(false);
        assertTrue(VideoLooping.loop(true));
        assertFalse("a video Threads plays once was set to loop", VideoLooping.loop(false));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(VideoLooping.LEFT_TO_THREADS + "switch off 1"));
    }

    /** Paused or in safe mode, the saved switch stays on and Threads' answer goes back unchanged. */
    @Test public void pauseAndSafeModeLeaveLoopingToThreads() {
        PauseForTests.pause(HushThreadsPause.Reason.SWITCH);
        assertTrue(VideoLooping.loop(true));
        assertFalse(VideoLooping.loop(false));
        assertTrue(Settings.DISABLE_VIDEO_LOOPING.savedValue());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(VideoLooping.LEFT_TO_THREADS + "HushThreads paused 1"));
        PauseForTests.resume();

        // Safe mode is the pause a crash loop starts.
        PauseForTests.pause(HushThreadsPause.Reason.CRASH_LOOP);
        assertTrue(VideoLooping.loop(true));
        assertTrue(Settings.DISABLE_VIDEO_LOOPING.savedValue());
    }

    /** A video Threads already plays once is never a question: it stays that way and counts nothing. */
    @Test public void aVideoThreadsPlaysOnceIsNotCounted() {
        assertFalse(VideoLooping.loop(false));
        assertEquals(Collections.emptyList(), HookStatus.missing(FamilyNames.VIDEO_LOOPING));
        String report = String.join("\n", HookStatus.report());
        assertFalse(report, report.contains(VideoLooping.STOPPED));
        assertFalse(report, report.contains(VideoLooping.LEFT_TO_THREADS));
    }
}
