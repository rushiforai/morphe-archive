/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.Arrays;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** How far a double tap skips a playing video (#160). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class VideoSeekTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.VIDEO_SEEK_SECONDS);
        Settings.VIDEO_SEEK_SECONDS.resetToDefault();
        HookStatus.clear();
    }

    private static String report() { return String.join("\n", HookStatus.report()); }

    /** Every number the patched players hand over, as Telegram loads it. */
    private static void assertStock() {
        assertEquals(10_000L, VideoSeek.seekMillis(10_000L));
        assertEquals(10_000, VideoSeek.seekStep(10_000));
        assertEquals(-10_000, VideoSeek.seekStep(-10_000));
        assertEquals(-9_000L, VideoSeek.seekFloor(-9_000L));
    }

    @Test public void byDefaultEverySkipIsTelegramsTenSeconds() {
        assertEquals(10, (int) Settings.VIDEO_SEEK_SECONDS.get());
        assertEquals(Arrays.asList(3, 5, 10, 30), VideoSeek.CHOICES);
        assertStock();
        assertTrue(report(), report().contains(FamilyNames.KEEP_VIDEOS_MUTED));
        assertFalse(report(), report().contains("double tap skip changed"));
    }

    @Test public void aChosenLengthChangesTheSkipItsHintAndTheRoomItNeeds() {
        Settings.VIDEO_SEEK_SECONDS.save(5);
        assertEquals(5_000L, VideoSeek.seekMillis(10_000L));
        assertEquals(5_000, VideoSeek.seekStep(10_000));
        assertEquals(-5_000, VideoSeek.seekStep(-10_000));
        // A skip back is dropped only from under a second in, as Telegram drops it.
        assertEquals(-4_000L, VideoSeek.seekFloor(-9_000L));

        Settings.VIDEO_SEEK_SECONDS.save(30);
        assertEquals(30_000L, VideoSeek.seekMillis(10_000L));
        assertEquals(30_000, VideoSeek.seekStep(10_000));
        assertEquals(-30_000, VideoSeek.seekStep(-10_000));
        assertEquals(-29_000L, VideoSeek.seekFloor(-9_000L));

        Settings.VIDEO_SEEK_SECONDS.save(3);
        assertEquals(3_000L, VideoSeek.seekMillis(10_000L));
        assertEquals(-2_000L, VideoSeek.seekFloor(-9_000L));
        assertTrue(report(), report().contains("double tap skip changed"));
    }

    @Test public void anyOtherNumberGoesThroughUntouched() {
        Settings.VIDEO_SEEK_SECONDS.save(30);
        for (long other : new long[]{0, 1, 9_999, 10_001, 15_000, -10_000, Long.MIN_VALUE + 1}) {
            assertEquals(other, VideoSeek.seekMillis(other));
        }
        for (long other : new long[]{0, 9_000, -8_999, -10_000}) {
            assertEquals(other, VideoSeek.seekFloor(other));
        }
        for (int other : new int[]{0, 1, 3_000, 9_999, -9_999, 20_000}) {
            assertEquals(other, VideoSeek.seekStep(other));
        }
    }

    @Test public void aLengthThatIsntAChoiceReadsAsTelegrams() {
        assertEquals(10, VideoSeek.choice(4));
        assertEquals(10, VideoSeek.choice(0));
        assertEquals(10, VideoSeek.choice(-5));
        assertEquals(5, VideoSeek.choice(5));
        Settings.VIDEO_SEEK_SECONDS.save(20);
        assertStock();
    }

    @Test public void pausingOrAnEarlyStartKeepsTelegramsSkip() {
        Settings.VIDEO_SEEK_SECONDS.save(3);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 10_000L, VideoSeek.seekMillis(10_000L));
            assertEquals(reason.name(), -10_000, VideoSeek.seekStep(-10_000));
            PauseForTests.resume();
            assertEquals(reason.name(), 3_000L, VideoSeek.seekMillis(10_000L));
        }
        SettingsContextRule.withoutContext(VideoSeekTest::assertStock);
    }

    @Test public void anUnreadableChoiceKeepsTelegramsSkipAndReportsIt() {
        Settings.VIDEO_SEEK_SECONDS.save(30);
        SettingReadsForTests.breakReads(Settings.VIDEO_SEEK_SECONDS);
        assertStock();
        assertFalse(HookStatus.missing(FamilyNames.KEEP_VIDEOS_MUTED).isEmpty());
    }
}
