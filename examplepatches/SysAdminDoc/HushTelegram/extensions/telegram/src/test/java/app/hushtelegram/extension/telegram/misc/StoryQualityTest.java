/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class StoryQualityTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final ArrayList<Object> copies = new ArrayList<>(Arrays.asList("720p", "480p"));

    @Before public void setUp() {
        reset();
    }

    @After public void tearDown() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.BEST_QUALITY_STORIES);
        SettingReadsForTests.mend(Settings.BEST_QUALITY_STORY_POSTS);
        reset();
    }

    private static void reset() {
        Settings.BEST_QUALITY_STORIES.resetToDefault();
        Settings.BEST_QUALITY_STORY_POSTS.resetToDefault();
        HookStatus.clear();
    }

    private void assertStock(String when) {
        assertSame(when, copies, StoryQuality.smallerCopies(copies));
        assertEquals(when, 640_000, StoryQuality.videoBitrate(640_000));
        assertEquals(when, 640, StoryQuality.photoWidth(640));
    }

    @Test public void bothStartOffSoTelegramKeepsItsOwnChoices() {
        assertFalse(Settings.BEST_QUALITY_STORIES.get());
        assertFalse(Settings.BEST_QUALITY_STORY_POSTS.get());
        assertStock("off");
    }

    @Test public void watchingHidesTheSmallerCopiesAndLeavesPostingAlone() {
        Settings.BEST_QUALITY_STORIES.save(true);
        assertNull(StoryQuality.smallerCopies(copies));
        // The story itself still lists them.
        assertEquals(2, copies.size());
        assertNull(StoryQuality.smallerCopies(null));
        assertEquals(640_000, StoryQuality.videoBitrate(640_000));
        assertEquals(640, StoryQuality.photoWidth(640));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("story kept at its best copy 1"));
    }

    @Test public void postingTakesTelegramsTopBitrateAndCanvasAndLeavesWatchingAlone() {
        Settings.BEST_QUALITY_STORY_POSTS.save(true);
        for (int measured : new int[]{-1, 0, 400_000, 999_999, 2_999_999}) {
            assertEquals(3_000_000, StoryQuality.videoBitrate(measured));
        }
        assertEquals(1080, StoryQuality.photoWidth(0));
        assertEquals(1080, StoryQuality.photoWidth(900));
        assertSame(copies, StoryQuality.smallerCopies(copies));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("story video posted at the top bitrate 5"));
        assertTrue(report, report.contains("story photo posted on the large canvas 2"));
    }

    @Test public void aBetterOriginalGoesToTelegramsOwnLimitsUnchanged() {
        Settings.BEST_QUALITY_STORY_POSTS.save(true);
        assertEquals(12_000_000, StoryQuality.videoBitrate(12_000_000));
        assertEquals(3024, StoryQuality.photoWidth(3024));
    }

    @Test public void everyPauseReasonKeepsTelegramsChoices() {
        Settings.BEST_QUALITY_STORIES.save(true);
        Settings.BEST_QUALITY_STORY_POSTS.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStock(reason.name());
            PauseForTests.resume();
        }
        assertNull(StoryQuality.smallerCopies(copies));
    }

    @Test public void unavailableSettingsKeepTelegramsChoices() {
        Settings.BEST_QUALITY_STORIES.save(true);
        Settings.BEST_QUALITY_STORY_POSTS.save(true);
        SettingsContextRule.withoutContext(() -> assertStock("no context"));
    }

    @Test public void anUnreadableSwitchKeepsTelegramsChoicesAndSaysSo() {
        SettingReadsForTests.breakReads(Settings.BEST_QUALITY_STORIES);
        SettingReadsForTests.breakReads(Settings.BEST_QUALITY_STORY_POSTS);
        assertStock("unreadable");
        assertEquals(Arrays.asList("a working 'story quality switch' hook (it threw java.lang.NullPointerException)"),
                HookStatus.missing(FamilyNames.FASTER_DOWNLOADS));
    }
}
