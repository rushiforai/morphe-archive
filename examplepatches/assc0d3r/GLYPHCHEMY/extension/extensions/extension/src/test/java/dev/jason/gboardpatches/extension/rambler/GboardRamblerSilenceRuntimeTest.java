package dev.jason.gboardpatches.extension.rambler;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

public final class GboardRamblerSilenceRuntimeTest {
    private final AtomicLong now = new AtomicLong(1_000L);

    @Before
    public void setUp() {
        GboardRamblerSilenceRuntime.resetForTests();
        GboardRamblerSilenceRuntime.setClockForTests(now::get);
    }

    @After
    public void tearDown() {
        GboardRamblerSilenceRuntime.resetForTests();
    }

    @Test
    public void lowLevelSpeechAboveQuietRoomNoiseRestartsTheTimeout() {
        Assert.assertEquals(5L, GboardRamblerSilenceRuntime.onSessionStart(true, "5"));
        for (int index = 0; index < GboardRamblerSilenceRuntime.LEVEL_WINDOW_SIZE; index++) {
            now.addAndGet(60L);
            GboardRamblerSilenceRuntime.onSpeechLevel(true, 24 + index % 2);
        }
        now.addAndGet(300L);
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(true, 31));
        now.addAndGet(300L);
        Assert.assertTrue(GboardRamblerSilenceRuntime.onSpeechLevel(true, 33));
    }

    @Test
    public void detectedMicrophoneSpeechKeepsTheTimerAliveAndQuietDoesNot() {
        GboardRamblerSilenceRuntime.onSessionStart(true, "3");
        GboardRamblerSilenceRuntime.onAudioRead(now.get(), true);
        Assert.assertTrue(GboardRamblerSilenceRuntime.onSpeechLevel(true, 0));

        now.addAndGet(GboardRamblerSilenceRuntime.RESTART_INTERVAL_MS);
        GboardRamblerSilenceRuntime.onAudioRead(now.get(), false);
        Assert.assertTrue(GboardRamblerSilenceRuntime.onSpeechLevel(true, 0));

        now.addAndGet(600L);
        GboardRamblerSilenceRuntime.onAudioRead(now.get(), false);
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(true, 100));
    }

    @Test
    public void steadyBackgroundNoiseDoesNotKeepRestartingTheTimeout() {
        GboardRamblerSilenceRuntime.onSessionStart(true, "3");
        for (int index = 0; index < GboardRamblerSilenceRuntime.LEVEL_WINDOW_SIZE; index++) {
            now.addAndGet(60L);
            GboardRamblerSilenceRuntime.onSpeechLevel(true, 28);
        }
        now.addAndGet(300L);
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(true, 28));
    }

    @Test
    public void onlyOneStopIsAllowedUntilTheNextSession() {
        GboardRamblerSilenceRuntime.onSessionStart(true, "3");
        Assert.assertTrue(GboardRamblerSilenceRuntime.shouldAllowStop(null));
        Assert.assertFalse(GboardRamblerSilenceRuntime.shouldAllowStop(null));
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(true, 100));

        GboardRamblerSilenceRuntime.onSessionStart(true, "3");
        Assert.assertTrue(GboardRamblerSilenceRuntime.shouldAllowStop(null));
    }

    @Test
    public void nonRamblerAndOffSettingsDoNotRestartTheTimeout() {
        Assert.assertEquals(0L, GboardRamblerSilenceRuntime.onSessionStart(false, "5"));
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(false, 100));
        Assert.assertEquals(0L, GboardRamblerSilenceRuntime.onSessionStart(true, "0"));
        Assert.assertFalse(GboardRamblerSilenceRuntime.onSpeechLevel(true, 100));
    }
}
