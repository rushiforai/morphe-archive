/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.LongPressMenuSetting;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * #48: Pinterest's experiment lookup asks the hook first. Each HushPinterest switch answers
 * "enabled" for its own experiment only while it's on, and every other experiment gets nothing.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ExperimentsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        PauseForTests.resume();
        Settings.SWIPE_TO_CLOSE_PINS.resetToDefault();
        Settings.FULL_SIZE_PROFILE_PHOTOS.resetToDefault();
        Settings.BEST_VIDEO_QUALITY.resetToDefault();
        Settings.TRANSPARENT_GESTURE_BAR.resetToDefault();
        Settings.LONG_PRESS_HIDE_SEE_MORE.resetToDefault();
        LongPressMenuSetting.PICKED.resetToDefault();
        Settings.LONG_PRESS_STAYS.resetToDefault();
        Settings.BOARD_SEARCH.resetToDefault();
        Settings.HIDE_AI_TIPS.resetToDefault();
        Settings.SEARCH_BAR_TOP.resetToDefault();
        PatchFamilyForTests.capabilities(null);
        HookStatus.clear();
    }

    private static String line(String family) {
        for (String line : HookStatus.report()) {
            if (line.startsWith(family + ":")) return line;
        }
        return "";
    }

    @Test public void offToStartPinterestKeepsEveryAnswer() {
        assertNull(Experiments.group("android_closeup_pull_to_dismiss"));
        assertNull(Experiments.group("ce_android_enlarge_other_user_profile_pic"));
    }

    @Test public void eachSwitchAnswersOnlyForItsOwnExperiment() {
        Settings.SWIPE_TO_CLOSE_PINS.save(true);
        assertEquals("enabled", Experiments.group("android_closeup_pull_to_dismiss"));
        assertNull(Experiments.group("ce_android_enlarge_other_user_profile_pic"));
        assertTrue(line(FamilyNames.SWIPE_TO_CLOSE_PINS), line(FamilyNames.SWIPE_TO_CLOSE_PINS).contains("experiment answered"));

        Settings.SWIPE_TO_CLOSE_PINS.save(false);
        Settings.FULL_SIZE_PROFILE_PHOTOS.save(true);
        assertNull(Experiments.group("android_closeup_pull_to_dismiss"));
        assertEquals("enabled", Experiments.group("ce_android_enlarge_other_user_profile_pic"));
    }

    @Test public void everyOtherExperimentIsLeftToPinterest() {
        Settings.SWIPE_TO_CLOSE_PINS.save(true);
        Settings.FULL_SIZE_PROFILE_PHOTOS.save(true);
        assertNull(Experiments.group(null));
        assertNull(Experiments.group(""));
        assertNull(Experiments.group("android_closeup_pull_to_dismiss_v2"));
        assertNull(Experiments.group("android_video_remove_track_selector_max_video_size"));
    }

    @Test public void bestVideoQualityAnswersOnlyForTheVideoSizeExperiment() {
        Settings.BEST_VIDEO_QUALITY.save(true);
        assertEquals("enabled", Experiments.group("android_video_remove_track_selector_max_video_size"));
        assertNull(Experiments.group("android_closeup_pull_to_dismiss"));
        assertNull(Experiments.group("ce_android_enlarge_other_user_profile_pic"));
        assertTrue(line(FamilyNames.BEST_VIDEO_QUALITY), line(FamilyNames.BEST_VIDEO_QUALITY).contains("experiment answered"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group("android_video_remove_track_selector_max_video_size"));
    }

    @Test public void transparentGestureBarAnswersOnlyForTheSeeThroughNavigationExperiment() {
        assertNull("off to start", Experiments.group("hfp_global_nav_transparent_navbar_android"));
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        assertEquals("enabled", Experiments.group("hfp_global_nav_transparent_navbar_android"));
        assertNull(Experiments.group("android_closeup_pull_to_dismiss"));
        assertNull(Experiments.group("android_video_remove_track_selector_max_video_size"));
        assertNull(Experiments.group("hfp_global_nav_transparent_navbar_android_v2"));
        assertTrue(line(FamilyNames.AMOLED_BLACK), line(FamilyNames.AMOLED_BLACK).contains("experiment answered"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group("hfp_global_nav_transparent_navbar_android"));
    }

    /** #69: the switch hides both buttons by answering the group of accounts outside the test. */
    @Test public void hideSeeMoreAnswersControlForItsExperimentOnly() {
        String experiment = "android_see_more_see_less_long_press";
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_SEE_MORE));
        assertNull("off to start", Experiments.group(experiment));
        Settings.LONG_PRESS_HIDE_SEE_MORE.save(true);
        String group = Experiments.group(experiment);
        assertEquals("control", group);
        assertFalse("no check Pinterest makes for this experiment passes", group.startsWith("enabled") || group.startsWith("employee"));
        assertNull(Experiments.group("android_longpress_menu_v2"));
        assertNull(Experiments.group("android_see_more_see_less_long_press_v2"));
        assertTrue(line(FamilyNames.LONG_PRESS_DOWNLOAD), line(FamilyNames.LONG_PRESS_DOWNLOAD).contains("experiment answered"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group(experiment));
    }

    /** #69: the list answers "enabled", the round menu "control", and Pinterest's choice nothing. */
    @Test public void theLongPressMenuChoiceAnswersItsOwnExperimentOnly() {
        String experiment = "android_longpress_menu_v2";
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_LIST));
        assertNull("Pinterest's choice to start", Experiments.group(experiment));
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.LIST);
        assertEquals("enabled", Experiments.group(experiment));
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.ROUND);
        assertEquals("control", Experiments.group(experiment));
        assertNull(Experiments.group("android_see_more_see_less_long_press"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group(experiment));
    }

    /** Keep the long-press menu open picks Pinterest's list that a lift doesn't close, and only for the list. */
    @Test public void keepOpenAsksForTheListThatStaysOpen() {
        String experiment = "android_longpress_menu_v2";
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_LIST,
                PatchFamily.Capability.LONG_PRESS_STAYS));
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.LIST);
        assertEquals("switch off", "enabled", Experiments.group(experiment));
        Settings.LONG_PRESS_STAYS.save(true);
        assertEquals("enabled_persisting", Experiments.group(experiment));
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.ROUND);
        assertEquals("the round menu stays its own", "control", Experiments.group(experiment));
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.LIST);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_LIST));
        assertEquals("a build without the switch's row", "enabled", Experiments.group(experiment));
    }

    /** A build without the long-press hooks leaves both experiments to Pinterest, whatever a settings file left on. */
    @Test public void theLongPressSwitchesNeedTheirOwnHooks() {
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        Settings.LONG_PRESS_HIDE_SEE_MORE.save(true);
        LongPressMenuSetting.PICKED.save(LongPressMenuSetting.LIST);
        assertNull(Experiments.group("android_see_more_see_less_long_press"));
        assertNull(Experiments.group("android_longpress_menu_v2"));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.LONG_PRESS_LIST));
        assertNull("one capability doesn't answer for the other", Experiments.group("android_see_more_see_less_long_press"));
        assertEquals("enabled", Experiments.group("android_longpress_menu_v2"));
    }

    /** Any one of five tests moves the search bar down, so the switch says no to all five. */
    @Test public void searchBarAtTheTopSaysNoToEveryTestThatMovesItDown() {
        List<String> tests = Arrays.asList("android_search_fos_parity_prefetching", "android_search_fos_parity_v3",
                "android_fos_global_i18n", "android_search_fos2", "ads_l13d_main");
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SEARCH_BAR_TOP));
        for (String test : tests) assertNull(test + " is off to start", Experiments.group(test));
        Settings.SEARCH_BAR_TOP.save(true);
        for (String test : tests) assertEquals(test, "control", Experiments.group(test));
        assertNull("the logging test stays Pinterest's", Experiments.group("android_search_onebar_obstruction_fix"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        for (String test : tests) assertNull(test + " while paused", Experiments.group(test));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SEARCH_KEYBOARD));
        for (String test : tests) assertNull(test + " in a build without its hook", Experiments.group(test));
    }

    /** The AI tip is answered with a group nothing checks for, since "control" still loads it. */
    @Test public void hideAiTipsAnswersAGroupPinterestHasNothingFor() {
        String experiment = "android_closeup_genai_insights";
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.AI_TIPS));
        assertNull("off to start", Experiments.group(experiment));
        Settings.HIDE_AI_TIPS.save(true);
        assertEquals("none", Experiments.group(experiment));
        assertNull(Experiments.group("android_longpress_menu_v2"));
        assertTrue(line(FamilyNames.HIDE_ASSISTANT), line(FamilyNames.HIDE_ASSISTANT).contains("experiment answered"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group(experiment));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.ASSISTANT_ENTRIES));
        assertNull("a build without its hook", Experiments.group(experiment));
    }

    /** The search field in the Save to sheet, on its own switch and only where the patch found its experiment. */
    @Test public void boardSearchAnswersEnabledForTheSaveSheetExperimentOnly() {
        String experiment = "hfp_android_board_picker_searchbar";
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.BOARD_SEARCH));
        assertNull("off to start", Experiments.group(experiment));
        Settings.BOARD_SEARCH.save(true);
        assertEquals("enabled", Experiments.group(experiment));
        assertNull(Experiments.group("android_longpress_menu_v2"));
        assertTrue(line(FamilyNames.EXPAND_BOARD_LIST), line(FamilyNames.EXPAND_BOARD_LIST).contains("experiment answered"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused, Pinterest's own answer", Experiments.group(experiment));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.BOARD_LIST_HEIGHT));
        assertNull("a build without its hook", Experiments.group(experiment));
    }

    @Test public void pausedPinterestKeepsEveryAnswer() {
        Settings.SWIPE_TO_CLOSE_PINS.save(true);
        Settings.FULL_SIZE_PROFILE_PHOTOS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull(Experiments.group("android_closeup_pull_to_dismiss"));
        assertNull(Experiments.group("ce_android_enlarge_other_user_profile_pic"));
    }
}
