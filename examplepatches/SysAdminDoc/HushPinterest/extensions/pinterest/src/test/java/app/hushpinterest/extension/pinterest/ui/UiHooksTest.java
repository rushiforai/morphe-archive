/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowMediaPlayer;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.shadows.util.DataSource;

import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UiHooksTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private enum Tab { HOME, SEARCH, CREATE, NOTIFICATIONS, PROFILE, UNKNOWN }

    // SettingsContextRule must install the context before the registry is first read.
    private static BooleanSetting[] switches() { return new BooleanSetting[] {
            Settings.HIDE_SCREENSHOT_SHARE, Settings.HIDE_ASSISTANT, Settings.HIDE_SEARCH_HISTORY,
            Settings.BLANK_SEARCH_PAGE, Settings.HIDE_SEARCH_SUGGESTIONS,
            Settings.HIDE_NAV_CREATE, Settings.HIDE_NAV_NOTIFICATIONS, Settings.HIDE_NAV_SEARCH, Settings.HIDE_HEADER_BUTTONS,
            Settings.HIDE_CREATOR_HUB, Settings.HIDE_HOME_TABS, Settings.SEARCH_TAB_KEYBOARD,
            Settings.BLACK_BOTTOM_BAR, Settings.BLACK_GESTURE_STRIP, Settings.BLACK_COMMENTS, Settings.BLACK_PIN_MENU,
            Settings.BLACK_SAVE_SHEET, Settings.BLACK_SHEETS, Settings.BLACK_BOARDS, Settings.BLACK_TOASTS, Settings.BLACK_BUTTONS, Settings.TRANSPARENT_GESTURE_BAR,
            Settings.TRANSPARENT_STATUS_BAR,
            Settings.HIDE_CLOSEUP_BACK, Settings.HIDE_CLOSEUP_LENS, Settings.HIDE_CLOSEUP_SEARCH_LABEL,
            Settings.HIDE_CLOSEUP_LIKE, Settings.HIDE_CLOSEUP_COMMENTS, Settings.HIDE_CLOSEUP_SHARE,
            Settings.HIDE_CLOSEUP_MORE, Settings.HIDE_CLOSEUP_REMIX, Settings.HIDE_CLOSEUP_SHUFFLES, Settings.HIDE_CLOSEUP_REMIXED_FROM,
            Settings.HIDE_CLOSEUP_VISIT_SITE,
            Settings.HIDE_GRID_TITLES, Settings.HIDE_GRID_MENU_BUTTON,
            Settings.SMALLER_SAVE_BUTTON, Settings.SAVE_COLOR_ON_RED_BUTTONS,
            Settings.HIDE_PIN_MENU_COLLAGE, Settings.HIDE_PIN_MENU_VISUAL_SEARCH, Settings.HIDE_PIN_MENU_PIN_BOOST,
            Settings.HIDE_PIN_MENU_ROWS,
            Settings.HIDE_COMMENTS, Settings.HIDE_SUGGESTED_REPLIES, Settings.HIDE_COMMENT_PREVIEWS,
            Settings.HIDE_TOPIC_SUGGESTIONS, Settings.HIDE_INBOX_UPDATES, Settings.QUIET_EMAIL_REMINDER,
            Settings.HIDE_SURVEY_PROMPTS, Settings.HIDE_POPUP_BANNERS, Settings.HIDE_OFFLINE_BANNER, Settings.HIDE_RELATED_PINS, Settings.HIDE_CREATOR_NAME, Settings.HIDE_HIGHLIGHT_RING, Settings.LET_SCREEN_SLEEP, Settings.HIDE_VISUAL_SEARCH_THUMBNAILS, Settings.CUSTOM_SAVE_SOUND, Settings.SILENT_SAVE_TAPS, Settings.HIDE_BOARD_TAB_BUTTON, Settings.HIDE_BOARD_TAB_SUBTITLE, Settings.BOARD_TAB_COVERS, Settings.HIDE_SAVE_TOASTS, Settings.HIDE_DOWNLOAD_TOASTS, Settings.ORIGINAL_IMAGES, Settings.SHOW_POSTED_DATE,
            Settings.HIDE_SUGGESTED_BOARDS, Settings.EXPAND_BOARD_LIST, Settings.SAVE_RIGHT_AWAY,
            Settings.SWIPE_TO_CLOSE_PINS, Settings.PIN_PAGE_ARROWS, Settings.PLAIN_ARROWS, Settings.VOLUME_KEYS_CHANGE_PINS, Settings.FULL_SIZE_PROFILE_PHOTOS,
            Settings.BEST_VIDEO_QUALITY, Settings.BOARD_ORDER_WHEN_SAVING, Settings.ALWAYS_ASK_FOR_BOARD,
            Settings.NO_PIN_VIDEO_AUTOPLAY, Settings.START_PIN_VIDEOS_MUTED,
            Settings.DISABLE_UPDATE_NAG, Settings.HIDE_SHOPPING,
            Settings.HIDE_NAV_BADGE, Settings.MESSAGES_TAB, Settings.HIDE_BAR_NAMES, Settings.HIDE_TIPS, Settings.HIDE_SAVE_BUTTON_HINT
    }; }

    @Before public void forgetLookups() {
        UiHooks.forgetBannerDismissIdForTests();
    }

    @After public void restore() {
        UiHooks.forgetBannerDismissIdForTests();
        PauseForTests.resume();
        for (BooleanSetting setting : switches()) setting.resetToDefault();
        SaveSound.PICKED.resetToDefault();
        SaveSound.NAME.resetToDefault();
        SaveSound.BOARD.file.resetToDefault();
        SaveSound.BOARD.name.resetToDefault();
        SaveSound.VOLUME.resetToDefault();
        SaveSound.STREAM.resetToDefault();
        SaveSound.stopForTests();
        SilentSaves.tapSoundForTests(-1);
        PatchFamilyForTests.capabilities(null);
        BoardSheet.SIZE.resetToDefault();
        HookStatus.clear();
    }

    @Test public void everyOptionalControlStartsOffAndLeavesHostValuesAlone() {
        for (BooleanSetting setting : switches()) assertFalse(setting.key, setting.defaultValue);
        assertFalse(UiHooks.hideScreenshotShare());
        assertFalse(UiHooks.hideAssistant());
        assertFalse(UiHooks.quietEmailReminder());
        assertFalse(UiHooks.hideInboxUpdates());
        assertFalse(UiHooks.hideSurveyPrompts());
        assertFalse(UiHooks.hideSponsoredPolls());
        assertFalse(UiHooks.disableUpdateNag());
        assertFalse(UiHooks.originalImages());
        assertFalse(UiHooks.hideTopicSuggestions());
        View topics = new LinearLayout(RuntimeEnvironment.getApplication());
        UiHooks.topicSuggestions(topics);
        assertEquals(View.VISIBLE, topics.getVisibility());
        assertEquals(312, UiHooks.topicSuggestionsMeasureSpec(topics, 312));
        assertEquals(View.INVISIBLE, UiHooks.searchHistoryVisibility(View.INVISIBLE));
        assertEquals(312, UiHooks.searchHistoryMeasureSpec(312));
        View recent = new LinearLayout(RuntimeEnvironment.getApplication());
        UiHooks.recentSearchRow(recent, true);
        assertEquals(View.VISIBLE, recent.getVisibility());
        assertEquals(312, UiHooks.recentSearchRowMeasureSpec(recent, 312));
        assertEquals(View.VISIBLE, UiHooks.commentsVisibility(View.VISIBLE));
        assertTrue(UiHooks.commentsVisible(true));
        assertEquals(View.INVISIBLE, UiHooks.suggestedRepliesVisibility(View.INVISIBLE));
        assertEquals(312, UiHooks.suggestedRepliesMeasureSpec(312));
        assertEquals(View.INVISIBLE, UiHooks.commentPreviewsVisibility(View.INVISIBLE));
        assertEquals(312, UiHooks.commentPreviewsMeasureSpec(312));
        assertEquals(View.INVISIBLE, UiHooks.boardSuggestionsVisibility(View.INVISIBLE));
        assertEquals(312, UiHooks.boardSuggestionsMeasureSpec(312));
    }

    @Test public void assistantStaysUntilItsSwitchIsOnAndComesBackWhenPaused() {
        assertFalse(UiHooks.hideAssistant());
        Settings.HIDE_ASSISTANT.save(true);
        assertTrue(UiHooks.hideAssistant());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(UiHooks.hideAssistant());
        assertTrue(Settings.HIDE_ASSISTANT.savedValue());
        PauseForTests.resume();
        assertTrue(UiHooks.hideAssistant());
    }

    @Test public void screenshotAndOptionalRemindersRestoreWhenPaused() {
        Settings.HIDE_SCREENSHOT_SHARE.save(true);
        Settings.QUIET_EMAIL_REMINDER.save(true);
        Settings.HIDE_INBOX_UPDATES.save(true);
        Settings.DISABLE_UPDATE_NAG.save(true);
        Settings.ORIGINAL_IMAGES.save(true);
        assertTrue(UiHooks.hideScreenshotShare());
        assertTrue(UiHooks.quietEmailReminder());
        assertTrue(UiHooks.hideInboxUpdates());
        assertTrue(UiHooks.disableUpdateNag());
        assertTrue(UiHooks.originalImages());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(UiHooks.hideScreenshotShare());
        assertFalse(UiHooks.quietEmailReminder());
        assertFalse(UiHooks.hideInboxUpdates());
        assertFalse(UiHooks.disableUpdateNag());
        assertFalse(UiHooks.originalImages());
        assertTrue(Settings.HIDE_SCREENSHOT_SHARE.savedValue());
    }

    @Test public void theSuggestedBoardGoesInUnlessItsSwitchIsOnAndIsCounted() {
        List<Object> cells = new ArrayList<>(Collections.singletonList("your board"));
        UiHooks.suggestedBoard(cells, "suggested");
        assertEquals("off by default, the sheet keeps it", Arrays.asList("your board", "suggested"), cells);
        Settings.HIDE_SUGGESTED_BOARDS.save(true);
        cells.remove("suggested");
        UiHooks.suggestedBoard(cells, "suggested");
        assertEquals(Collections.singletonList("your board"), cells);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("suggested board hidden"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.suggestedBoard(cells, "suggested");
        assertEquals("paused, the sheet keeps it", Arrays.asList("your board", "suggested"), cells);
    }

    @Test public void theListSheetsSuggestedNamesGoOnlyWhileItsSwitchIsOn() {
        List<Object> names = new ArrayList<>(Arrays.asList("Recipes", "Travel"));
        UiHooks.suggestedBoardNames(names);
        assertEquals("off by default, the names stay", 2, names.size());
        assertEquals(2, UiHooks.suggestedBoardNameCount(2));
        Settings.HIDE_SUGGESTED_BOARDS.save(true);
        UiHooks.suggestedBoardNames(names);
        assertTrue(names.isEmpty());
        assertEquals("no row is laid out as a suggestion", 0, UiHooks.suggestedBoardNameCount(2));
        assertEquals(0, UiHooks.suggestedBoardNameCount(0));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("suggested board names hidden"));
        UiHooks.suggestedBoardNames(Collections.unmodifiableList(new ArrayList<Object>(Collections.singletonList("Recipes"))));
        assertEquals("names that can't be taken out keep their count", 1, UiHooks.suggestedBoardNameCount(1));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        names = new ArrayList<>(Collections.singletonList("Recipes"));
        UiHooks.suggestedBoardNames(names);
        assertEquals("paused, the names stay", 1, names.size());
        assertEquals(1, UiHooks.suggestedBoardNameCount(1));
    }

    /** #62: the Creator Hub button and the board suggestions card stay until their own switch is on. */
    @Test public void creatorHubAndBoardSuggestionsStayUntilTheirSwitchIsOnAndComeBackWhenPaused() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        List<Object> buttons = new ArrayList<>(Collections.singletonList("Edit profile"));
        Settings.HIDE_HEADER_BUTTONS.save(true);
        UiHooks.creatorHubButton(buttons, "Creator Hub");
        assertEquals("Hide header buttons alone keeps it", Arrays.asList("Edit profile", "Creator Hub"), buttons);
        assertEquals(View.VISIBLE, UiHooks.boardSuggestionsVisibility(View.VISIBLE));
        assertEquals(spec, UiHooks.boardSuggestionsMeasureSpec(spec));

        Settings.HIDE_CREATOR_HUB.save(true);
        buttons.remove("Creator Hub");
        UiHooks.creatorHubButton(buttons, "Creator Hub");
        assertEquals(Collections.singletonList("Edit profile"), buttons);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("Creator Hub button hidden"));
        assertEquals(View.GONE, UiHooks.boardSuggestionsVisibility(View.VISIBLE));
        int folded = UiHooks.boardSuggestionsMeasureSpec(spec);
        assertEquals(0, View.MeasureSpec.getSize(folded));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(folded));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.creatorHubButton(buttons, "Creator Hub");
        assertEquals("paused, your profile keeps it", Arrays.asList("Edit profile", "Creator Hub"), buttons);
        assertEquals(View.VISIBLE, UiHooks.boardSuggestionsVisibility(View.VISIBLE));
        assertEquals(spec, UiHooks.boardSuggestionsMeasureSpec(spec));
    }

    @Test public void theSaveSheetOpensAllTheWayOnlyWhileItsSwitchIsOn() {
        assertEquals("off by default, Pinterest's height", 73, UiHooks.saveSheetHeight(73));
        Settings.EXPAND_BOARD_LIST.save(true);
        assertEquals(100, UiHooks.saveSheetHeight(73));
        assertEquals("all the way already stays as it is", 100, UiHooks.saveSheetHeight(100));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("sheet opened all the way"));
        BoardSheet.SIZE.save(BoardSheet.FIT);
        assertEquals("Fit your boards keeps the grid's own height", 73, UiHooks.saveSheetHeight(73));
        BoardSheet.SIZE.save(BoardSheet.OWN);
        assertEquals("so does Pinterest's own height", 73, UiHooks.saveSheetHeight(73));
        BoardSheet.SIZE.save(BoardSheet.FULL);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("paused, Pinterest's height", 73, UiHooks.saveSheetHeight(73));
    }

    @Test public void theSaveSheetListsBoardsInTheProfilesOrderOnlyWhileItsSwitchIsOn() {
        try {
            UiHooks.profileBoardSort("custom");
            assertEquals("off by default, Pinterest's A to Z", "alphabetical", UiHooks.boardPickerSort("alphabetical"));
            Settings.BOARD_ORDER_WHEN_SAVING.save(true);
            assertEquals("a read while the switch was off isn't noted", "alphabetical", UiHooks.boardPickerSort("alphabetical"));
            UiHooks.profileBoardSort("custom");
            assertEquals("custom", UiHooks.boardPickerSort("alphabetical"));
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("boards listed in the profile's order"));
            UiHooks.profileBoardSort("newest");
            assertEquals("the profile's order changed since", "newest", UiHooks.boardPickerSort("alphabetical"));
            UiHooks.profileBoardSort(null);
            assertEquals("never picked, the profile's own default", "last_pinned_to", UiHooks.boardPickerSort("alphabetical"));
            UiHooks.profileBoardSort("a_sort_pinterest_added_later");
            assertEquals("a key this build doesn't know, the profile's default", "last_pinned_to", UiHooks.boardPickerSort("alphabetical"));
            UiHooks.profileBoardSort("alphabetical");
            assertEquals("A to Z on the profile too", "alphabetical", UiHooks.boardPickerSort("alphabetical"));
            UiHooks.profileBoardSort("custom");
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            UiHooks.profileBoardSort("newest");
            assertEquals("paused, Pinterest's A to Z", "alphabetical", UiHooks.boardPickerSort("alphabetical"));
            PauseForTests.resume();
            assertEquals("a read while paused isn't noted", "custom", UiHooks.boardPickerSort("alphabetical"));
        } finally {
            UiHooks.forgetProfileSort();
        }
    }

    @Test public void beforePinterestReadsWhoYouAreTheSaveSheetKeepsItsOwnSort() {
        UiHooks.forgetProfileSort();
        Settings.BOARD_ORDER_WHEN_SAVING.save(true);
        assertEquals("alphabetical", UiHooks.boardPickerSort("alphabetical"));
        assertNull(UiHooks.boardPickerSort(null));
    }

    @Test public void pinVideosWaitForPlayOnlyWhileTheirSwitchIsOn() {
        assertEquals("off by default, Pinterest starts them", 0, UiHooks.pinVideoWaits());
        Settings.NO_PIN_VIDEO_AUTOPLAY.save(true);
        assertEquals(1, UiHooks.pinVideoWaits());
        assertEquals("the sound has its own switch", 0, UiHooks.pinVideoStartsMuted());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("video waits for play"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("paused, Pinterest starts them", 0, UiHooks.pinVideoWaits());
    }

    @Test public void pinVideosStartMutedOnlyWhileTheirSwitchIsOn() {
        assertEquals("off by default, Pinterest's own sound", 0, UiHooks.pinVideoStartsMuted());
        Settings.START_PIN_VIDEOS_MUTED.save(true);
        assertEquals(1, UiHooks.pinVideoStartsMuted());
        assertEquals("autoplay has its own switch", 0, UiHooks.pinVideoWaits());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("video started muted"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("paused, Pinterest's own sound", 0, UiHooks.pinVideoStartsMuted());
    }

    @Test public void surveyInvitesAndSponsoredPollsAreSkippedOnlyWhileTheSwitchIsOnAndCounted() {
        assertFalse("off by default, Pinterest shows its invite", UiHooks.hideSurveyPrompts());
        assertFalse("off by default, Pinterest opens its poll", UiHooks.hideSponsoredPolls());
        Settings.HIDE_SURVEY_PROMPTS.save(true);
        assertTrue(UiHooks.hideSurveyPrompts());
        assertTrue(UiHooks.hideSponsoredPolls());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("survey invite declined"));
        assertTrue(report, report.contains("sponsored poll skipped"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, Pinterest shows its invite", UiHooks.hideSurveyPrompts());
        assertFalse("paused, Pinterest opens its poll", UiHooks.hideSponsoredPolls());
        assertTrue(Settings.HIDE_SURVEY_PROMPTS.savedValue());
        PauseForTests.resume();
        Settings.HIDE_SURVEY_PROMPTS.save(false);
        assertFalse(UiHooks.hideSurveyPrompts());
        assertFalse(UiHooks.hideSponsoredPolls());
    }

    @Test public void aPopUpBannerIsClosedThroughItsOwnXOnlyWhileTheSwitchIsOnAndCounted() {
        int[] taps = {0};
        android.widget.FrameLayout banner = popupBanner(true, taps);
        UiHooks.popupBanner(banner);
        assertEquals("off by default, nobody taps the X", 0, taps[0]);
        assertEquals(View.VISIBLE, banner.getVisibility());
        Settings.HIDE_POPUP_BANNERS.save(true);
        UiHooks.popupBanner(banner);
        assertEquals("on, the X is tapped once", 1, taps[0]);
        assertEquals("Pinterest's own dismissal hid it", View.GONE, banner.getVisibility());
        UiHooks.popupBanner(banner);
        assertEquals("a banner already closed isn't tapped again", 1, taps[0]);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("pop-up banner dismissed"));
        android.widget.FrameLayout next = popupBanner(true, taps);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.popupBanner(next);
        assertEquals("paused, the banner stays", View.VISIBLE, next.getVisibility());
        assertEquals(1, taps[0]);
        assertTrue(Settings.HIDE_POPUP_BANNERS.savedValue());
        PauseForTests.resume();
        UiHooks.popupBanner(null);
    }

    /** #48: the offline bar is skipped only while its switch is on, and back online always goes through. */
    @Test public void theOfflineBarIsSkippedOnlyWhileItsSwitchIsOnAndOnlineAlwaysGoesThrough() {
        assertFalse("off by default, the offline bar shows", UiHooks.hideOfflineBanner(0));
        Settings.HIDE_POPUP_BANNERS.save(true);
        assertFalse("the banner switch alone leaves it", UiHooks.hideOfflineBanner(0));
        Settings.HIDE_OFFLINE_BANNER.save(true);
        assertTrue(UiHooks.hideOfflineBanner(0));
        assertFalse("back online clears a bar that was already up", UiHooks.hideOfflineBanner(1));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("offline banner skipped"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, the bar shows", UiHooks.hideOfflineBanner(0));
    }

    @Test public void relatedPinsAreLeftOutOnlyWhileTheSwitchIsOnAndCounted() {
        assertFalse("off by default, the grid is added", UiHooks.hideRelatedPins());
        Settings.HIDE_RELATED_PINS.save(true);
        assertTrue(UiHooks.hideRelatedPins());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("related pins left out"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, the grid is added", UiHooks.hideRelatedPins());
        PauseForTests.resume();
    }

    @Test public void theHighlightRingStaysAwayOnlyWhileItsSwitchIsOn() {
        assertFalse(UiHooks.hideHighlightRing());
        Settings.HIDE_HIGHLIGHT_RING.save(true);
        assertTrue(UiHooks.hideHighlightRing());
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("highlight ring skipped"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(UiHooks.hideHighlightRing());
        PauseForTests.resume();
    }

    /** #57: a grid pin's title and its menu button each follow their own switch. */
    @Test public void gridTitlesAndMenuButtonsLeaveOnlyWhileTheirSwitchIsOn() {
        assertFalse(UiHooks.hideGridTitles());
        assertEquals(1, UiHooks.gridMenuButton(1));
        assertEquals("Pinterest's own hidden button stays hidden", 0, UiHooks.gridMenuButton(0));

        Settings.HIDE_GRID_TITLES.save(true);
        assertTrue(UiHooks.hideGridTitles());
        assertEquals("the menu button has its own switch", 1, UiHooks.gridMenuButton(1));

        Settings.HIDE_GRID_TITLES.save(false);
        Settings.HIDE_GRID_MENU_BUTTON.save(true);
        assertFalse("the title has its own switch", UiHooks.hideGridTitles());
        assertEquals(0, UiHooks.gridMenuButton(1));
        assertEquals(0, UiHooks.gridMenuButton(0));
        assertFalse("the pin page's own switch stays off", Settings.HIDE_PIN_DESCRIPTION.savedValue());

        Settings.HIDE_GRID_TITLES.save(true);
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("grid menu button left off"));
        UiHooks.hideGridTitles();
        report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("grid title left off"));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, titles show again", UiHooks.hideGridTitles());
        assertEquals("paused, the button shows again", 1, UiHooks.gridMenuButton(1));
        PauseForTests.resume();
    }

    @Test public void aVideoHoldsTheScreenOnUnlessTheScreenMaySleep() {
        View video = new View(RuntimeEnvironment.getApplication());
        UiHooks.keepScreenOn(video, true);
        assertTrue("off by default, Pinterest's hold goes through", video.getKeepScreenOn());
        Settings.LET_SCREEN_SLEEP.save(true);
        UiHooks.keepScreenOn(video, true);
        assertFalse("the screen may sleep", video.getKeepScreenOn());
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("screen hold skipped"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.keepScreenOn(video, true);
        assertTrue("paused, Pinterest's hold goes through", video.getKeepScreenOn());
        PauseForTests.resume();
        UiHooks.keepScreenOn(video, false);
        assertFalse("Pinterest letting go always goes through", video.getKeepScreenOn());
        UiHooks.keepScreenOn(null, true);
    }

    @Test public void aPinPageHoldsItsWindowOnUnlessTheScreenMaySleep() {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        Window window = controller.get().getWindow();
        int keep = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        int dim = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        UiHooks.addWindowFlags(window, keep);
        assertTrue("off by default, Pinterest's hold goes through", (window.getAttributes().flags & keep) != 0);
        window.clearFlags(keep);
        Settings.LET_SCREEN_SLEEP.save(true);
        UiHooks.addWindowFlags(window, keep | dim);
        assertEquals("the hold stays off and the other flag goes through", dim, window.getAttributes().flags & (keep | dim));
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("screen hold skipped"));
        UiHooks.setWindowFlags(window, keep, keep | dim);
        assertEquals("under a mask the hold stays off and the mask still clears", 0, window.getAttributes().flags & (keep | dim));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.addWindowFlags(window, keep);
        assertTrue("paused, Pinterest's hold goes through", (window.getAttributes().flags & keep) != 0);
        UiHooks.setWindowFlags(window, 0, keep);
        assertEquals("Pinterest letting go always goes through", 0, window.getAttributes().flags & keep);
        UiHooks.setWindowFlags(window, keep, keep);
        assertTrue("paused, a masked hold goes through too", (window.getAttributes().flags & keep) != 0);
        PauseForTests.resume();
        UiHooks.addWindowFlags(null, keep);
        UiHooks.setWindowFlags(null, keep, keep);
        controller.pause().stop().destroy();
    }

    @Test public void visualSearchCropsAreWithheldOnlyWhileTheirSwitchIsOn() {
        ArrayList<Object> crops = new ArrayList<>();
        crops.add("crop");
        assertSame(crops, UiHooks.visualSearchThumbnails(crops));
        Settings.HIDE_VISUAL_SEARCH_THUMBNAILS.save(true);
        assertNull(UiHooks.visualSearchThumbnails(crops));
        assertNull("no crops stays no crops", UiHooks.visualSearchThumbnails(null));
        String report = String.join(" ", HookStatus.report());
        assertTrue(report, report.contains("visual search thumbnails hidden"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(crops, UiHooks.visualSearchThumbnails(crops));
        PauseForTests.resume();
    }

    @Test public void theRelatedPinsLoadingWaitEndsOnlyWhileTheGridIsLeftOut() {
        assertFalse("off by default, the page waits for the grid", UiHooks.relatedPinsLoading());
        Settings.HIDE_RELATED_PINS.save(true);
        assertTrue(UiHooks.relatedPinsLoading());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("related pins loading skipped"));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, the grid is added and loads", UiHooks.relatedPinsLoading());
        PauseForTests.resume();
    }

    /** A sound file the picker could hand over, which plays for {@code length} milliseconds. */
    private static Uri soundFile(Context app, int id, int length) {
        Uri sound = Uri.parse("content://com.android.providers.media.documents/document/audio%3A" + id);
        ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(app, sound), new ShadowMediaPlayer.MediaInfo(length, 0));
        return sound;
    }

    /** Pinterest's own chime, as MediaPlayer.create would open it from Pinterest's resources. */
    private static final int CHIME = 0x7f130001;

    private static void pinterestsChimeOpens(Context app) {
        ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource("android.resource://" + app.getPackageName() + "/" + CHIME),
                new ShadowMediaPlayer.MediaInfo(300, 0));
    }

    /** The file the picked sound's own player is playing, or null when none is. */
    private static DataSource playingFile() {
        MediaPlayer playing = SaveSound.playingForTests();
        return playing == null ? null : shadowOf(playing).getDataSource();
    }

    @Test public void aPickedSaveSoundPlaysOnItsOwnPlayerOnlyWhileTheSwitchIsOnAndTheFileOpens() {
        Context app = RuntimeEnvironment.getApplication();
        pinterestsChimeOpens(app);
        Uri sound = soundFile(app, 41, 800);
        SaveSound.PICKED.save(sound.toString());
        MediaPlayer chime = UiHooks.saveSound(app, CHIME);
        assertNotNull("off by default, Pinterest gets its chime", chime);
        chime.release();
        assertNull(SaveSound.playingForTests());

        Settings.CUSTOM_SAVE_SOUND.save(true);
        assertNull("Pinterest gets no player of its own to free when its sheet closes", UiHooks.saveSound(app, 0x7f130001));
        MediaPlayer playing = SaveSound.playingForTests();
        assertNotNull(playing);
        assertEquals("the picked file plays in place of the chime", DataSource.toDataSource(app, sound), playingFile());
        assertTrue("it's started, not left for Pinterest to start", playing.isPlaying());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("picked sound played"));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse("paused, Pinterest's chime plays", UiHooks.playPickedSaveSound(app, false));
        PauseForTests.resume();
        assertFalse("no context, nothing to open the file with", UiHooks.playPickedSaveSound(null, false));

        SaveSound.PICKED.save("");
        assertFalse("nothing picked, Pinterest's chime plays", UiHooks.playPickedSaveSound(app, false));

        Uri gone = Uri.parse("content://com.android.providers.media.documents/document/audio%3A42");
        ShadowMediaPlayer.addException(DataSource.toDataSource(app, gone), new IOException("deleted"));
        SaveSound.PICKED.save(gone.toString());
        assertFalse("a file that won't open leaves Pinterest's chime", UiHooks.playPickedSaveSound(app, false));
        MediaPlayer fallback = UiHooks.saveSound(app, 0x7f130001);
        assertNotNull("and Pinterest gets its own player for it", fallback);
        fallback.release();
        report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("picked sound didn't open, Pinterest's played"));
    }

    @Test public void aPickedSoundPlaysToItsEndAndOnlyTheNextSaveStopsIt() {
        Context app = RuntimeEnvironment.getApplication();
        Uri first = soundFile(app, 51, 3000);
        Uri second = soundFile(app, 52, 3000);
        Settings.CUSTOM_SAVE_SOUND.save(true);
        SaveSound.PICKED.save(first.toString());
        assertNull(UiHooks.saveSound(app, 0x7f130001));
        MediaPlayer playing = SaveSound.playingForTests();
        // What cut it short before: Pinterest freeing the player it was handed as its sheet stops.
        // It holds none now, so nothing it frees reaches this one.
        ShadowLooper.idleMainLooper(1000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertSame(playing, SaveSound.playingForTests());
        assertTrue("still playing a second in", playing.isPlaying());

        SaveSound.PICKED.save(second.toString());
        assertNull(UiHooks.saveSound(app, 0x7f130001));
        assertEquals("the next save plays its sound", DataSource.toDataSource(app, second), playingFile());
        assertEquals("and the last one stopped", "END", shadowOf(playing).getState().name());

        MediaPlayer last = SaveSound.playingForTests();
        ShadowLooper.idleMainLooper(4000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertNull("a sound that played out lets its player go", SaveSound.playingForTests());
        assertEquals("END", shadowOf(last).getState().name());
    }

    @Test public void aPickedSoundPlaysAtThePickedVolume() {
        Context app = RuntimeEnvironment.getApplication();
        Settings.CUSTOM_SAVE_SOUND.save(true);
        SaveSound.PICKED.save(soundFile(app, 61, 800).toString());
        assertEquals("full to start", 100, SaveSound.volume());
        UiHooks.saveSound(app, 0x7f130001);
        assertEquals(1f, shadowOf(SaveSound.playingForTests()).getLeftVolume(), 0f);
        SaveSound.VOLUME.save("25");
        UiHooks.saveSound(app, 0x7f130001);
        assertEquals(0.25f, shadowOf(SaveSound.playingForTests()).getLeftVolume(), 0f);
        assertEquals(0.25f, shadowOf(SaveSound.playingForTests()).getRightVolume(), 0f);
        SaveSound.VOLUME.save("loud");
        assertEquals("anything else is full", 100, SaveSound.volume());
    }

    @Test public void aSaveIntoABoardPlaysTheBoardSoundOrTheSaveSoundInPlaceOfPinterestsChime() {
        Context app = RuntimeEnvironment.getApplication();
        Uri main = soundFile(app, 71, 800);
        Uri board = soundFile(app, 72, 800);
        SaveSound.PICKED.save(main.toString());
        assertEquals("off by default, Pinterest's chime plays", 1, UiHooks.boardSaveSound(1, app));
        assertNull(SaveSound.playingForTests());

        Settings.CUSTOM_SAVE_SOUND.save(true);
        assertEquals("Pinterest said no sound: nothing plays", 0, UiHooks.boardSaveSound(0, app));
        assertNull(SaveSound.playingForTests());
        assertEquals("no board sound: the save sound plays and the chime doesn't", 0, UiHooks.boardSaveSound(1, app));
        assertEquals(DataSource.toDataSource(app, main), playingFile());

        SaveSound.BOARD.file.save(board.toString());
        assertEquals(0, UiHooks.boardSaveSound(1, app));
        assertEquals("the board sound plays for a board", DataSource.toDataSource(app, board), playingFile());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("board sound played"));
        assertNull("a quick save still plays the save sound", UiHooks.saveSound(app, 0x7f130001));
        assertEquals(DataSource.toDataSource(app, main), playingFile());

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("paused, Pinterest's chime", 1, UiHooks.boardSaveSound(1, app));
        PauseForTests.resume();
        SaveSound.PICKED.save("");
        SaveSound.BOARD.file.save("");
        assertEquals("nothing picked, Pinterest's chime", 1, UiHooks.boardSaveSound(1, app));
        assertEquals("no context, Pinterest's chime", 1, UiHooks.boardSaveSound(1, null));
    }

    /** Lets a tapped save's held sound wait out its time with no Save to sheet and no landing. */
    private static void tapWaitPasses() {
        ShadowLooper.idleMainLooper(SaveSound.TAP_WAIT_MS + 50, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /** #48: a pin saved with one tap on its Save button, as on a board tab, where Pinterest plays nothing. */
    @Test public void aOneTapSavePlaysTheBoardSoundOnlyWhenPinterestWouldPlayASound() {
        Context app = RuntimeEnvironment.getApplication();
        AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0);
        Uri main = soundFile(app, 81, 800);
        Uri board = soundFile(app, 82, 800);
        SaveSound.PICKED.save(main.toString());
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNull("off by default, a one-tap save stays quiet like Pinterest's", SaveSound.playingForTests());

        Settings.CUSTOM_SAVE_SOUND.save(true);
        UiHooks.quickSaveSound(0);
        tapWaitPasses();
        assertNull("Pinterest's sound setting is off: nothing plays", SaveSound.playingForTests());
        UiHooks.quickSaveSound(1);
        assertNull("#63: nothing plays at the tap, before the save has gone anywhere", SaveSound.playingForTests());
        tapWaitPasses();
        assertEquals("no board sound: the save sound plays", DataSource.toDataSource(app, main), playingFile());
        SaveSound.stopForTests();
        SaveSound.BOARD.file.save(board.toString());
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertEquals("the board sound plays for a pin saved into a board tab's board", DataSource.toDataSource(app, board), playingFile());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("one-tap save sound held"));
        assertTrue(report, report.contains("board sound played"));
        SaveSound.stopForTests();

        audio.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNotNull("on vibrate Pinterest still plays its sounds, so this one plays", SaveSound.playingForTests());
        SaveSound.stopForTests();
        audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNull("silent: nothing plays", SaveSound.playingForTests());
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNull("media volume down: nothing plays", SaveSound.playingForTests());
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0);

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNull("paused: nothing plays", SaveSound.playingForTests());
        PauseForTests.resume();
        SettingsContextRule.withContext(null, () -> UiHooks.quickSaveSound(1));
        tapWaitPasses();
        assertNull("no context: nothing plays and nothing throws", SaveSound.playingForTests());
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertNotNull("and it plays again once all of that is back", SaveSound.playingForTests());
    }

    /** Pinterest's tap sound, as MediaPlayer.create would open it; the test stands in the chime's resource. */
    private static final int TAP = CHIME;

    /** How many picked sounds started for the saves a test made. */
    private static int plays() {
        return SaveSound.playsForTests();
    }

    /** Custom save sound on, with a save sound and a board sound picked and Pinterest's own sounds openable. */
    private static Context soundsReady() {
        Context app = RuntimeEnvironment.getApplication();
        AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0);
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 5, 0);
        pinterestsChimeOpens(app);
        SaveSound.PICKED.save(soundFile(app, 91, 800).toString());
        SaveSound.BOARD.file.save(soundFile(app, 92, 800).toString());
        Settings.CUSTOM_SAVE_SOUND.save(true);
        return app;
    }

    /**
     * A save ends: long after it, still only {@code played} sounds have played for it. The next
     * save starts fresh, with nothing held over from this one.
     */
    private static void nextSave(int played) {
        ShadowLooper.idleMainLooper(SaveSound.LANDING_MS + 1000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("nothing more plays for that save", played, plays());
        SaveSound.stopForTests();
    }

    /** #63: the red Save button on a pin, where Pinterest chimes at the tap and again once the save lands. */
    @Test public void aPinPagesQuickSaveSoundsOnceWhetherItLandsFastOrSlow() {
        Context app = soundsReady();
        assertNull("Pinterest's chime at the tap gets no player", UiHooks.saveTapSound(app, CHIME));
        assertEquals("nothing plays before the save lands", 0, plays());
        assertNull("the save lands: Pinterest's chime there gets no player either", UiHooks.saveSound(app, CHIME));
        assertEquals("the sound plays once, as it lands", 1, plays());
        nextSave(1);

        UiHooks.saveTapSound(app, CHIME);
        tapWaitPasses();
        assertEquals("a slow network: the sound plays a moment after the tap", 1, plays());
        ShadowLooper.idleMainLooper(3000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals("and the late landing stays quiet", 1, plays());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("a save's second sound stayed quiet"));
    }

    /** #63: a long press slid onto Save, or the Save under a pin on the grid, opening the Save to sheet. */
    @Test public void aSaveThatOpensTheSaveToSheetSoundsOnceAtTheBoardPick() {
        Context app = soundsReady();
        Uri board = Uri.parse(SaveSound.BOARD.file.get());
        UiHooks.quickSaveSound(1);
        assertNull("the long press's tap sound gets no player", UiHooks.saveTapSound(app, TAP));
        UiHooks.savePickerOpening();
        ShadowLooper.idleMainLooper(5000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("#63: nothing plays early, while you pick a board", 0, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals("Pinterest chimes only for a pin page's own Save, so it said no here", 0, UiHooks.boardSaveSound(0, app));
        assertEquals("the board sound plays once, at the pick", 1, plays());
        assertEquals(DataSource.toDataSource(app, board), playingFile());
        nextSave(1);

        // The tap sound Pinterest posts can run after the sheet has started opening.
        UiHooks.quickSaveSound(1);
        UiHooks.savePickerOpening();
        UiHooks.saveTapSound(app, TAP);
        tapWaitPasses();
        assertEquals("a tap just after the sheet opened belongs to its save", 0, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals(0, UiHooks.boardSaveSound(0, app));
        assertEquals(1, plays());
        nextSave(1);

        // A sheet slower than the wait: the sound already played, so the pick stays quiet.
        UiHooks.quickSaveSound(1);
        tapWaitPasses();
        assertEquals(1, plays());
        UiHooks.savePickerOpening();
        ShadowLooper.idleMainLooper(SaveSound.LANDING_MS * 2, java.util.concurrent.TimeUnit.MILLISECONDS);
        UiHooks.boardPickSound(1, app);
        assertEquals("Pinterest's chime stays quiet too", 0, UiHooks.boardSaveSound(1, app));
        assertEquals("one sound for the save", 1, plays());
    }

    /** #48 item 5: a pin page's own Save opening the sheet, where Pinterest taps at the tap and chimes at the pick. */
    @Test public void aPinPagesSaveToASheetSoundsOnceAtThePickInPlaceOfBothOfPinterestsSounds() {
        Context app = soundsReady();
        assertNull("the tap sound gets no player", UiHooks.saveTapSound(app, TAP));
        UiHooks.savePickerOpening();
        tapWaitPasses();
        assertEquals(0, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals("Pinterest's chime at the pick stays quiet", 0, UiHooks.boardSaveSound(1, app));
        assertEquals(1, plays());
        nextSave(1);

        // A sheet opened by a save with no tap the patch sees: Pinterest's chime decides, as before.
        UiHooks.savePickerOpening();
        UiHooks.boardPickSound(1, app);
        assertEquals("Pinterest wouldn't chime, so nothing plays", 0, UiHooks.boardSaveSound(0, app));
        assertEquals(0, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals("Pinterest would chime: the board sound plays in its place", 0, UiHooks.boardSaveSound(1, app));
        assertEquals(1, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals("and the next pick plays again", 0, UiHooks.boardSaveSound(1, app));
        assertEquals(2, plays());
    }

    /** #67, #48: a pin saved straight into a board tab's board, which Pinterest plays nothing for. */
    @Test public void aSaveOnABoardTabPlaysThePickedSoundOnceAtTheTap() {
        Context app = soundsReady();
        Uri board = Uri.parse(SaveSound.BOARD.file.get());
        UiHooks.boardTabSaveSound(0);
        assertEquals("Pinterest's sound setting is off", 0, plays());
        UiHooks.boardTabSaveSound(1);
        assertEquals("no sheet opens and no chime follows, so it plays right away", 1, plays());
        assertEquals("a board tab saves into a board", DataSource.toDataSource(app, board), playingFile());
        nextSave(1);
        UiHooks.boardTabSaveSound(1);
        UiHooks.boardTabSaveSound(1);
        assertEquals("two pins saved one after the other each sound", 2, plays());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("board tab save sounded"));
        nextSave(2);

        // A sound held for a one-tap save of another pin goes, so the two don't overlap.
        UiHooks.quickSaveSound(1);
        UiHooks.boardTabSaveSound(1);
        nextSave(1);

        Settings.CUSTOM_SAVE_SOUND.save(false);
        UiHooks.boardTabSaveSound(1);
        Settings.CUSTOM_SAVE_SOUND.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.boardTabSaveSound(1);
        PauseForTests.resume();
        SettingsContextRule.withContext(null, () -> UiHooks.boardTabSaveSound(1));
        SaveSound.PICKED.save("");
        SaveSound.BOARD.file.save("");
        UiHooks.boardTabSaveSound(1);
        assertEquals("off, paused, without a context or with nothing picked, nothing plays", 0, plays());
    }

    /** #67: the tap sound gets no player with the switch on, and Pinterest's chime keeps its own. */
    @Test public void withNoTapSoundWhenSavingOnlyPinterestsTapSoundGoes() {
        Context app = soundsReady();
        Settings.CUSTOM_SAVE_SOUND.save(false);
        int tap = CHIME + 1;
        ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource("android.resource://" + app.getPackageName() + "/" + tap),
                new ShadowMediaPlayer.MediaInfo(300, 0));
        SilentSaves.tapSoundForTests(tap);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.SILENT_SAVE_TAPS));
        MediaPlayer player = UiHooks.saveTapSound(app, tap);
        assertNotNull("off by default", player);
        player.release();
        Settings.SILENT_SAVE_TAPS.save(true);
        assertNull(UiHooks.saveTapSound(app, tap));
        MediaPlayer chime = UiHooks.saveTapSound(app, CHIME);
        assertNotNull("the chime some builds play at the tap stays", chime);
        chime.release();
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("save tap sound silenced"));

        Settings.CUSTOM_SAVE_SOUND.save(true);
        assertNull(UiHooks.saveTapSound(app, tap));
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals("the picked sound still plays as the save lands", 1, plays());
        nextSave(1);

        // A picked file that won't open: Pinterest's tap sound doesn't come back in its place.
        Uri gone = Uri.parse("content://com.android.providers.media.documents/document/audio%3A94");
        ShadowMediaPlayer.addException(DataSource.toDataSource(app, gone), new IOException("deleted"));
        SaveSound.PICKED.save(gone.toString());
        List<ShadowMediaPlayer> made = new ArrayList<>();
        ShadowMediaPlayer.setCreateListener((created, shadow) -> made.add(shadow));
        try {
            assertNull(UiHooks.saveTapSound(app, tap));
            tapWaitPasses();
        } finally {
            ShadowMediaPlayer.setCreateListener(null);
        }
        assertEquals("only the picked file was tried", 1, made.size());
        assertEquals(0, plays());

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        MediaPlayer paused = UiHooks.saveTapSound(app, tap);
        assertNotNull("paused, Pinterest's tap sound is back", paused);
        paused.release();
    }

    /** #63: one save after another on the grid each get their sound. */
    @Test public void savesOneAfterAnotherEachSoundOnce() {
        Context app = soundsReady();
        for (int save = 1; save <= 3; save++) {
            UiHooks.quickSaveSound(1);
            tapWaitPasses();
            assertEquals("save " + save, save, plays());
        }
        UiHooks.saveTapSound(app, CHIME);
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals("a quick save right after still sounds", 4, plays());
        UiHooks.boardPickSound(1, app);
        assertEquals(0, UiHooks.boardSaveSound(1, app));
        assertEquals("and a board picked right after that", 5, plays());
    }

    /** #63: off, paused or with nothing picked, every one of Pinterest's save sounds is its own, made the way it makes it. */
    @Test public void offEveryOneOfPinterestsSaveSoundsStaysAndNothingIsHeld() {
        Context app = soundsReady();
        Settings.CUSTOM_SAVE_SOUND.save(false);
        SaveSound.STREAM.save(SaveSound.NOTIFICATION);
        for (int round = 0; round < 3; round++) {
            MediaPlayer tap = UiHooks.saveTapSound(app, TAP);
            assertNotNull("round " + round + ": Pinterest's tap sound", tap);
            tap.release();
            UiHooks.quickSaveSound(1);
            UiHooks.savePickerOpening();
            UiHooks.boardPickSound(1, app);
            assertEquals("Pinterest's chime at the pick", 1, UiHooks.boardSaveSound(1, app));
            MediaPlayer chime = UiHooks.saveSound(app, CHIME);
            assertNotNull("Pinterest's chime as a save lands", chime);
            chime.release();
            tapWaitPasses();
            assertEquals(0, plays());
            assertNull(SaveSound.playingForTests());
            if (round == 0) {
                Settings.CUSTOM_SAVE_SOUND.save(true);
                PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            } else {
                PauseForTests.resume();
                SaveSound.PICKED.save("");
                SaveSound.BOARD.file.save("");
            }
        }
        String report = String.join("\n", HookStatus.report());
        assertFalse(report, report.contains("held"));
    }

    /** A held sound whose file stopped opening gives the save Pinterest's own sound back. */
    @Test public void aHeldSoundThatWontOpenPlaysPinterestsOwn() {
        Context app = soundsReady();
        Uri gone = Uri.parse("content://com.android.providers.media.documents/document/audio%3A93");
        ShadowMediaPlayer.addException(DataSource.toDataSource(app, gone), new IOException("deleted"));
        SaveSound.PICKED.save(gone.toString());
        assertNull(UiHooks.saveTapSound(app, TAP));
        tapWaitPasses();
        assertEquals(0, plays());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("picked sound didn't open, Pinterest's played"));
    }

    /** #48 item 8: the picked sound follows media volume, or notification volume, and never changes either. */
    @Test public void aPickedSoundFollowsTheVolumePickedForIt() {
        Context app = soundsReady();
        AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        assertEquals("media to start, as before", SaveSound.MEDIA, SaveSound.stream());
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals(AudioAttributes.USAGE_MEDIA, SaveSound.lastUsageForTests());

        SaveSound.STREAM.save(SaveSound.NOTIFICATION);
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals("it plays as a notification", AudioAttributes.USAGE_NOTIFICATION, SaveSound.lastUsageForTests());
        assertEquals(2, plays());

        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0);
        assertNull("notification volume down: Pinterest's chime stays quiet too", UiHooks.saveSound(app, CHIME));
        assertEquals("and nothing plays, though media volume is up", 2, plays());
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 5, 0);
        audio.setRingerMode(AudioManager.RINGER_MODE_VIBRATE);
        UiHooks.saveSound(app, CHIME);
        assertEquals("on vibrate notifications stay quiet", 2, plays());
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        UiHooks.saveSound(app, CHIME);
        assertEquals(3, plays());

        SaveSound.STREAM.save(SaveSound.MEDIA);
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0);
        UiHooks.saveSound(app, CHIME);
        assertEquals("media ignores notification volume", 4, plays());
        assertEquals(AudioAttributes.USAGE_MEDIA, SaveSound.lastUsageForTests());
        audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
        assertNull(UiHooks.saveSound(app, CHIME));
        assertEquals("on media the picked sound plays wherever Pinterest's chime would", 5, plays());
        audio.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
        assertEquals("no volume was changed", 5, audio.getStreamVolume(AudioManager.STREAM_MUSIC));
        assertEquals(0, audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION));
    }

    @Test public void aBoardTapSavesWithoutPinterestsPauseOnlyWhileSaveRightAwayIsOn() {
        assertEquals("off by default, Pinterest's pause", 800L, UiHooks.boardSavePause(800L));
        Settings.EXPAND_BOARD_LIST.save(true);
        assertEquals("Expand board list alone keeps the pause", 800L, UiHooks.boardSavePause(800L));
        Settings.SAVE_RIGHT_AWAY.save(true);
        assertEquals(0L, UiHooks.boardSavePause(800L));
        assertEquals("no pause stays none", 0L, UiHooks.boardSavePause(0L));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("save sent without the pause"));
        Settings.EXPAND_BOARD_LIST.save(false);
        assertEquals("its own switch, apart from Expand board list", 0L, UiHooks.boardSavePause(800L));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("paused, Pinterest's pause", 800L, UiHooks.boardSavePause(800L));
    }

    @Test public void theCreatorNameGoesAndTheAvatarAndItsRowStayOnlyWhileTheSwitchIsOn() {
        Context app = RuntimeEnvironment.getApplication();
        LinearLayout outer = new LinearLayout(app);
        LinearLayout row = new LinearLayout(app);
        View avatar = new View(app);
        TextView name = new TextView(app);
        View badge = new View(app);
        TextView below = new TextView(app);
        row.addView(avatar);
        row.addView(name);
        row.addView(badge);
        outer.addView(row);
        outer.addView(below);
        int[] opened = {0};
        row.setOnClickListener(clicked -> opened[0]++);

        UiHooks.creatorName(avatar);
        assertEquals("off by default, the name stays", View.VISIBLE, name.getVisibility());

        Settings.HIDE_CREATOR_NAME.save(true);
        UiHooks.creatorName(avatar);
        assertEquals(View.VISIBLE, avatar.getVisibility());
        assertEquals(View.GONE, name.getVisibility());
        assertEquals(View.GONE, badge.getVisibility());
        assertEquals("only the avatar's own row changes", View.VISIBLE, below.getVisibility());
        assertEquals(View.VISIBLE, row.getVisibility());
        assertTrue("the row still opens the profile", row.performClick());
        assertEquals(1, opened[0]);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("creator name hidden"));

        name.setVisibility(View.VISIBLE);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.creatorName(avatar);
        assertEquals("paused, the name stays", View.VISIBLE, name.getVisibility());
        PauseForTests.resume();
        UiHooks.creatorName(null);
        UiHooks.creatorName(new View(app));
    }

    @Test public void thePopUpBannersXIsLookedUpByNameOnceFoundOrNot() {
        Settings.HIDE_POPUP_BANNERS.save(true);
        int[] taps = {0};
        int[] lookups = {0};
        for (int i = 0; i < 3; i++) UiHooks.popupBanner(popupBanner(true, taps, lookups, 7));
        assertEquals("every banner's X is tapped", 3, taps[0]);
        assertEquals("the id is looked up for the first banner only", 1, lookups[0]);

        UiHooks.forgetBannerDismissIdForTests();
        lookups[0] = 0;
        for (int i = 0; i < 3; i++) {
            android.widget.FrameLayout banner = popupBanner(true, taps, lookups, 0);
            UiHooks.popupBanner(banner);
            assertEquals("a build without the X hides the banner", View.GONE, banner.getVisibility());
        }
        assertEquals(3, taps[0]);
        assertEquals("a build without the X is asked once, too", 1, lookups[0]);
    }

    @Test public void aPopUpBannerWhoseXDoesNothingIsHiddenInstead() {
        Settings.HIDE_POPUP_BANNERS.save(true);
        android.widget.FrameLayout banner = popupBanner(false, new int[1]);
        UiHooks.popupBanner(banner);
        assertEquals(View.GONE, banner.getVisibility());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("pop-up banner hidden without its X"));
    }

    /**
     * A banner like the one Pinterest's education container shows: its resources know the X's id,
     * and with [listening] the X closes the banner the way Pinterest's dismissal does, counted in [taps].
     */
    private static android.widget.FrameLayout popupBanner(boolean listening, int[] taps) {
        return popupBanner(listening, taps, new int[1], 7);
    }

    /** The same, with the X's id the resources report as [found] (0 for none), each lookup counted in [lookups]. */
    private static android.widget.FrameLayout popupBanner(boolean listening, int[] taps, int[] lookups, int found) {
        Context base = RuntimeEnvironment.getApplication();
        Resources original = base.getResources();
        Resources resources = new Resources(base.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) {
                lookups[0]++;
                return UiHooks.BANNER_DISMISS.equals(name) && "id".equals(type) ? found : 0;
            }
        };
        android.widget.FrameLayout banner = new android.widget.FrameLayout(base) {
            @Override public Resources getResources() { return resources; }
        };
        View dismiss = new View(base);
        dismiss.setId(7);
        if (listening) dismiss.setOnClickListener(clicked -> {
            taps[0]++;
            banner.setVisibility(View.GONE);
        });
        banner.addView(dismiss);
        return banner;
    }

    @Test public void saveToastsDropOnlyTheNamedModelsWhileTheSwitchIsOn() {
        StringBuilder saved = new StringBuilder();
        UiHooks.saveToastForTests = StringBuilder.class;
        try {
            assertFalse(UiHooks.hideSaveToast(saved));
            Settings.HIDE_SAVE_TOASTS.save(true);
            assertTrue(UiHooks.hideSaveToast(saved));
            assertFalse(UiHooks.hideSaveToast("another toast"));
            assertFalse(UiHooks.hideSaveToast(null));
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            assertFalse(UiHooks.hideSaveToast(saved));
            PauseForTests.resume();
        } finally {
            UiHooks.saveToastForTests = null;
        }
        assertFalse("the unpatched stub names no toast", UiHooks.hideSaveToast(saved));
    }

    @Test public void debugLoggingNamesEachToastAndWhatBecameOfIt() {
        UiHooks.saveToastForTests = StringBuilder.class;
        try {
            Settings.HIDE_SAVE_TOASTS.save(true);
            UiHooks.hideSaveToast(new StringBuilder());
            assertTrue("nothing is logged while Debug logging is off", toastLines().isEmpty());
            BaseSettings.DEBUG.save(true);
            UiHooks.hideSaveToast(new StringBuilder());
            UiHooks.hideSaveToast("a toast patching didn't name");
            Settings.HIDE_SAVE_TOASTS.save(false);
            UiHooks.hideSaveToast(new StringBuilder());
            String lines = toastLines();
            assertTrue(lines, lines.contains("Toast java.lang.StringBuilder hidden\n"));
            assertTrue(lines, lines.contains("Toast java.lang.String shown\n"));
            assertTrue(lines, lines.contains("Toast java.lang.StringBuilder shown, switch off or paused\n"));
        } finally {
            UiHooks.saveToastForTests = null;
            BaseSettings.DEBUG.resetToDefault();
        }
    }

    private static String toastLines() {
        return logged("Toast ");
    }

    private static String logged(String start) {
        StringBuilder lines = new StringBuilder();
        for (ShadowLog.LogItem item : ShadowLog.getLogs()) {
            if (item.msg != null && item.msg.startsWith(start)) lines.append(item.msg).append('\n');
        }
        return lines.toString();
    }

    /** Stands in for a Pinterest toast that shows whatever text it was handed. */
    private static final class HandedText {
        final CharSequence text;

        HandedText(CharSequence text) {
            this.text = text;
        }
    }

    /** The same kind of toast, built by a screen that has nothing to do with saving a pin. */
    private static final class OtherText {
        final CharSequence text;

        OtherText(CharSequence text) {
            this.text = text;
        }
    }

    /** A Pinterest screen that reads the strings a test hands it once it's up. */
    public static class SaveScreen extends Activity {
        static volatile Resources strings;

        @Override public Resources getResources() {
            Resources handed = strings;
            return handed != null ? handed : super.getResources();
        }
    }

    @Test public void aToastHandedItsTextIsDroppedOnlyWhenASaveScreenBuiltItAndItReadsAsASave() {
        ActivityController<SaveScreen> screen = Robolectric.buildActivity(SaveScreen.class).setup();
        UiHooks.messageToastForTests = HandedText.class;
        try {
            SaveScreen.strings = SaveStrings.resources(Locale.ENGLISH, SaveStrings.english());
            Utils.setActivity(screen.get());
            HandedText saved = new HandedText("Saved to <b>Recipes</b> section!");
            assertFalse("off, Pinterest shows it", UiHooks.hideSaveToast(saved));
            Settings.HIDE_SAVE_TOASTS.save(true);
            assertTrue(UiHooks.hideSaveToast(saved));
            assertTrue(UiHooks.hideSaveToast(new HandedText("Saved 3 Pins to <b>Recipes</b> section!")));
            assertTrue(UiHooks.hideSaveToast(new HandedText("Saved to Recipes")));
            assertFalse(UiHooks.hideSaveToast(new HandedText("Moved Pin to <b>Recipes</b> section!")));
            assertFalse(UiHooks.hideSaveToast(new HandedText("Section <b>Recipes</b> created!")));
            assertFalse(UiHooks.hideSaveToast(new HandedText("Couldn't save this Pin. Try again.")));
            assertFalse(UiHooks.hideSaveToast(new HandedText(null)));
            // The words alone aren't enough. A photo saved to the phone and a collage draft say
            // "Saved to" as well, through toasts no save screen builds, and those must show.
            assertFalse(UiHooks.hideSaveToast(new OtherText("Saved to your camera roll")));
            assertFalse(UiHooks.hideSaveToast("Saved to Recipes"));
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            assertFalse("paused, Pinterest shows it", UiHooks.hideSaveToast(saved));
            PauseForTests.resume();
            assertTrue(UiHooks.hideSaveToast(saved));
            UiHooks.messageToastForTests = null;
            assertFalse("the unpatched stub names no toast", UiHooks.hideSaveToast(saved));
        } finally {
            UiHooks.messageToastForTests = null;
            SaveScreen.strings = null;
            Utils.setActivity(null);
            screen.pause().stop().destroy();
        }
    }

    @Test public void anAndroidToastFromASaveScreenNeverShowsForASaveWhileTheSwitchIsOn() {
        Map<String, String[]> texts = SaveStrings.english();
        texts.put("pin_unsaved", new String[] {"Pin unsaved"});
        Context screen = SaveStrings.context(Locale.ENGLISH, texts);
        int saved = screen.getResources().getIdentifier("pin_saved", "string", screen.getPackageName());
        int unsaved = screen.getResources().getIdentifier("pin_unsaved", "string", screen.getPackageName());
        ShadowToast.reset();

        UiHooks.androidToast(screen, "Saved to Recipes", Toast.LENGTH_LONG).show();
        UiHooks.androidToast(screen, saved, Toast.LENGTH_SHORT).show();
        assertEquals("off, Android shows both", 2, ShadowToast.shownToastCount());
        assertEquals("Pin saved", ShadowToast.getTextOfLatestToast());

        Settings.HIDE_SAVE_TOASTS.save(true);
        UiHooks.androidToast(screen, "Saved to Recipes", Toast.LENGTH_LONG).show();
        UiHooks.androidToast(screen, "Saved!", Toast.LENGTH_LONG).show();
        UiHooks.androidToast(screen, saved, Toast.LENGTH_SHORT).show();
        assertEquals("a save confirmation never shows", 2, ShadowToast.shownToastCount());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("save toast hidden"));

        UiHooks.androidToast(screen, "Couldn't save this Pin. Try again.", Toast.LENGTH_LONG).show();
        assertEquals(3, ShadowToast.shownToastCount());
        assertEquals("Couldn't save this Pin. Try again.", ShadowToast.getTextOfLatestToast());
        UiHooks.androidToast(screen, unsaved, Toast.LENGTH_SHORT).show();
        assertEquals(4, ShadowToast.shownToastCount());
        assertEquals("Pin unsaved", ShadowToast.getTextOfLatestToast());

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        UiHooks.androidToast(screen, "Saved to Recipes", Toast.LENGTH_LONG).show();
        assertEquals("paused, Android shows it", 5, ShadowToast.shownToastCount());
        PauseForTests.resume();

        Context bare = SaveStrings.context(Locale.ENGLISH, new LinkedHashMap<>());
        UiHooks.androidToast(bare, "Saved to Recipes", Toast.LENGTH_LONG).show();
        assertEquals("an app without Pinterest's wording has nothing hidden", 6, ShadowToast.shownToastCount());
    }

    @Test public void debugLoggingSaysWhatBecameOfAnAndroidToastAndLeavesItsTextOut() {
        Context screen = SaveStrings.context(Locale.ENGLISH, SaveStrings.english());
        try {
            Settings.HIDE_SAVE_TOASTS.save(true);
            UiHooks.androidToast(screen, "Saved to Sunday dinners", Toast.LENGTH_LONG);
            assertTrue("nothing is logged while Debug logging is off", logged("Android toast ").isEmpty());
            BaseSettings.DEBUG.save(true);
            UiHooks.androidToast(screen, "Saved to Sunday dinners", Toast.LENGTH_LONG);
            UiHooks.androidToast(screen, "Couldn't save to Sunday dinners", Toast.LENGTH_LONG);
            Settings.HIDE_SAVE_TOASTS.save(false);
            UiHooks.androidToast(screen, "Saved to Sunday dinners", Toast.LENGTH_LONG);
            String lines = logged("Android toast ");
            assertTrue(lines, lines.contains("Android toast from a save screen hidden\n"));
            assertTrue(lines, lines.contains("Android toast from a save screen shown\n"));
            assertTrue(lines, lines.contains("Android toast from a save screen shown, switch off or paused\n"));
            for (ShadowLog.LogItem item : ShadowLog.getLogs()) {
                assertFalse("a board's name reached the log: " + item.msg, item.msg != null && item.msg.contains("Sunday dinners"));
            }
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }

    @Test public void topicRowsFoldToZeroAndComeBackWhenBoundWithTheSwitchOff() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        View other = new LinearLayout(RuntimeEnvironment.getApplication());
        Settings.HIDE_TOPIC_SUGGESTIONS.save(true);
        UiHooks.topicSuggestions(row);
        assertEquals(View.GONE, row.getVisibility());
        int folded = UiHooks.topicSuggestionsMeasureSpec(row, spec);
        assertEquals(0, View.MeasureSpec.getSize(folded));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(folded));
        assertEquals("a row the hook never hid measures as asked", spec, UiHooks.topicSuggestionsMeasureSpec(other, spec));
        assertEquals(spec, UiHooks.topicSuggestionsMeasureSpec(null, spec));
        UiHooks.topicSuggestions(row);
        assertEquals("binding a hidden row again keeps it hidden", 0, View.MeasureSpec.getSize(UiHooks.topicSuggestionsMeasureSpec(row, spec)));
        Settings.HIDE_TOPIC_SUGGESTIONS.save(false);
        UiHooks.topicSuggestions(row);
        assertEquals(View.VISIBLE, row.getVisibility());
        assertEquals(spec, UiHooks.topicSuggestionsMeasureSpec(row, spec));
        UiHooks.topicSuggestions("not a view");
        UiHooks.topicSuggestions(null);
    }

    @Test public void aTopicRowPinterestHidItselfIsLeftAlone() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        row.setVisibility(View.GONE);
        Settings.HIDE_TOPIC_SUGGESTIONS.save(true);
        UiHooks.topicSuggestions(row);
        assertEquals(spec, UiHooks.topicSuggestionsMeasureSpec(row, spec));
        Settings.HIDE_TOPIC_SUGGESTIONS.save(false);
        UiHooks.topicSuggestions(row);
        assertEquals("only rows the hook hid come back", View.GONE, row.getVisibility());
    }

    @Test public void aHiddenTopicRowComesBackAfterItsNextMeasureWhilePaused() {
        int width = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY);
        int height = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        Settings.HIDE_TOPIC_SUGGESTIONS.save(true);
        UiHooks.topicSuggestions(row);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(width, UiHooks.topicSuggestionsMeasureSpec(row, width));
        assertEquals(height, UiHooks.topicSuggestionsMeasureSpec(row, height));
        assertEquals("shown after the layout pass, not during it", View.GONE, row.getVisibility());
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, row.getVisibility());
        PauseForTests.resume();
        assertEquals("a row given back measures as asked until it's bound again", width, UiHooks.topicSuggestionsMeasureSpec(row, width));
        UiHooks.topicSuggestions(row);
        assertEquals(View.GONE, row.getVisibility());
    }

    @Test public void aTopicRowStaysHiddenWhenTheSwitchIsBackOnBeforeTheLayoutPassEnds() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        Settings.HIDE_TOPIC_SUGGESTIONS.save(true);
        UiHooks.topicSuggestions(row);
        Settings.HIDE_TOPIC_SUGGESTIONS.save(false);
        assertEquals(spec, UiHooks.topicSuggestionsMeasureSpec(row, spec));
        Settings.HIDE_TOPIC_SUGGESTIONS.save(true);
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, row.getVisibility());
        assertEquals(0, View.MeasureSpec.getSize(UiHooks.topicSuggestionsMeasureSpec(row, spec)));
    }

    @Test public void recentSearchRowsFoldWhileTypedSuggestionsInTheSameRowStay() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        View suggestion = new LinearLayout(RuntimeEnvironment.getApplication());
        Settings.HIDE_SEARCH_HISTORY.save(true);
        UiHooks.recentSearchRow(suggestion, false);
        assertEquals("a row with no clear button is a typed suggestion", View.VISIBLE, suggestion.getVisibility());
        assertEquals(spec, UiHooks.recentSearchRowMeasureSpec(suggestion, spec));
        UiHooks.recentSearchRow(row, true);
        assertEquals(View.GONE, row.getVisibility());
        int folded = UiHooks.recentSearchRowMeasureSpec(row, spec);
        assertEquals(0, View.MeasureSpec.getSize(folded));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(folded));
        assertEquals(spec, UiHooks.recentSearchRowMeasureSpec(null, spec));
        UiHooks.recentSearchRow(row, false);
        assertEquals("the same row bound again as a suggestion comes back", View.VISIBLE, row.getVisibility());
        assertEquals(spec, UiHooks.recentSearchRowMeasureSpec(row, spec));
        UiHooks.recentSearchRow(row, true);
        Settings.HIDE_SEARCH_HISTORY.save(false);
        UiHooks.recentSearchRow(row, true);
        assertEquals("a recent search bound with the switch off comes back", View.VISIBLE, row.getVisibility());
        UiHooks.recentSearchRow(null, true);
    }

    @Test public void aHiddenRecentSearchRowComesBackAfterItsNextMeasureWhilePaused() {
        int spec = View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.AT_MOST);
        View row = new LinearLayout(RuntimeEnvironment.getApplication());
        View own = new LinearLayout(RuntimeEnvironment.getApplication());
        own.setVisibility(View.GONE);
        Settings.HIDE_SEARCH_HISTORY.save(true);
        UiHooks.recentSearchRow(row, true);
        UiHooks.recentSearchRow(own, true);
        assertEquals("a row Pinterest hid itself isn't folded", spec, UiHooks.recentSearchRowMeasureSpec(own, spec));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(spec, UiHooks.recentSearchRowMeasureSpec(row, spec));
        assertEquals("shown after the layout pass, not during it", View.GONE, row.getVisibility());
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, row.getVisibility());
        UiHooks.recentSearchRow(own, false);
        assertEquals("only rows the hook hid come back", View.GONE, own.getVisibility());
    }

    @Test public void searchHistoryAndCommentsFoldToZeroAndRestoreTheirRequestedSize() {
        int spec = View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST);
        Settings.HIDE_SEARCH_HISTORY.save(true);
        Settings.HIDE_COMMENTS.save(true);
        assertEquals(View.GONE, UiHooks.searchHistoryVisibility(View.VISIBLE));
        assertEquals(0, View.MeasureSpec.getSize(UiHooks.searchHistoryMeasureSpec(spec)));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(UiHooks.searchHistoryMeasureSpec(spec)));
        assertEquals(View.GONE, UiHooks.commentsVisibility(View.VISIBLE));
        assertEquals(0, View.MeasureSpec.getSize(UiHooks.commentsMeasureSpec(spec)));
        assertFalse(UiHooks.commentsVisible(true));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(View.INVISIBLE, UiHooks.searchHistoryVisibility(View.INVISIBLE));
        assertEquals(spec, UiHooks.searchHistoryMeasureSpec(spec));
        assertEquals(spec, UiHooks.commentsMeasureSpec(spec));
        assertTrue(UiHooks.commentsVisible(true));
    }

    /** The Shop the look section under a pin (#6) folds with Hide shopping and comes back when it's off or paused. */
    @Test public void shopTheLookFoldsWithHideShopping() {
        int spec = View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST);
        assertEquals("off by default", View.VISIBLE, UiHooks.closeupShoppingVisibility(View.VISIBLE));
        assertEquals("off by default", spec, UiHooks.closeupShoppingMeasureSpec(spec));
        Settings.HIDE_SHOPPING.save(true);
        assertEquals(View.GONE, UiHooks.closeupShoppingVisibility(View.VISIBLE));
        assertEquals(0, View.MeasureSpec.getSize(UiHooks.closeupShoppingMeasureSpec(spec)));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(UiHooks.closeupShoppingMeasureSpec(spec)));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(View.INVISIBLE, UiHooks.closeupShoppingVisibility(View.INVISIBLE));
        assertEquals(spec, UiHooks.closeupShoppingMeasureSpec(spec));
        PauseForTests.resume();
        Settings.HIDE_SHOPPING.save(false);
        assertEquals(View.VISIBLE, UiHooks.closeupShoppingVisibility(View.VISIBLE));
        assertEquals(spec, UiHooks.closeupShoppingMeasureSpec(spec));
    }

    /** The suggested replies over the comment box fold on their own switch, and Hide comments never folds them. */
    @Test public void suggestedRepliesFoldOnlyOnTheirOwnSwitch() {
        int spec = View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST);
        Settings.HIDE_COMMENTS.save(true);
        assertEquals("Hide comments alone leaves the suggestions", View.VISIBLE, UiHooks.suggestedRepliesVisibility(View.VISIBLE));
        assertEquals("Hide comments alone leaves the suggestions", spec, UiHooks.suggestedRepliesMeasureSpec(spec));
        Settings.HIDE_COMMENTS.save(false);
        Settings.HIDE_SUGGESTED_REPLIES.save(true);
        assertEquals(View.GONE, UiHooks.suggestedRepliesVisibility(View.VISIBLE));
        assertEquals(0, View.MeasureSpec.getSize(UiHooks.suggestedRepliesMeasureSpec(spec)));
        assertEquals(View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(UiHooks.suggestedRepliesMeasureSpec(spec)));
        assertEquals("the suggestions switch alone leaves comments", View.VISIBLE, UiHooks.commentsVisibility(View.VISIBLE));
        assertEquals("the suggestions switch alone leaves comments", spec, UiHooks.commentsMeasureSpec(spec));
        assertTrue("the suggestions switch alone leaves comments", UiHooks.commentsVisible(true));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(View.INVISIBLE, UiHooks.suggestedRepliesVisibility(View.INVISIBLE));
        assertEquals(spec, UiHooks.suggestedRepliesMeasureSpec(spec));
        PauseForTests.resume();
        Settings.HIDE_SUGGESTED_REPLIES.save(false);
        assertEquals(View.VISIBLE, UiHooks.suggestedRepliesVisibility(View.VISIBLE));
        assertEquals(spec, UiHooks.suggestedRepliesMeasureSpec(spec));
    }

    /**
     * Every pairing of Hide comments, Hide comment previews and Hide suggested replies. The
     * previews fold under either of the first two, the module only under Hide comments, the
     * suggestions only under their own switch, and Pause hands Pinterest's values back in all of them.
     */
    @Test public void commentPreviewsFoldUnderEitherSwitchAndLeaveTheModuleToHideComments() {
        int spec = View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST);
        for (int combination = 0; combination < 8; combination++) {
            boolean comments = (combination & 1) != 0, previews = (combination & 2) != 0, replies = (combination & 4) != 0;
            Settings.HIDE_COMMENTS.save(comments);
            Settings.HIDE_COMMENT_PREVIEWS.save(previews);
            Settings.HIDE_SUGGESTED_REPLIES.save(replies);
            String label = "comments " + comments + ", previews " + previews + ", replies " + replies;
            boolean previewsGone = comments || previews;
            assertEquals(label, previewsGone ? View.GONE : View.VISIBLE, UiHooks.commentPreviewsVisibility(View.VISIBLE));
            if (previewsGone) {
                int folded = UiHooks.commentPreviewsMeasureSpec(spec);
                assertEquals(label, 0, View.MeasureSpec.getSize(folded));
                assertEquals(label, View.MeasureSpec.EXACTLY, View.MeasureSpec.getMode(folded));
            } else {
                assertEquals(label, spec, UiHooks.commentPreviewsMeasureSpec(spec));
            }
            assertEquals(label, comments ? View.GONE : View.VISIBLE, UiHooks.commentsVisibility(View.VISIBLE));
            assertEquals(label, comments ? 0 : 200, View.MeasureSpec.getSize(UiHooks.commentsMeasureSpec(spec)));
            assertEquals(label, !comments, UiHooks.commentsVisible(true));
            assertEquals(label, replies ? View.GONE : View.VISIBLE, UiHooks.suggestedRepliesVisibility(View.VISIBLE));

            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            try {
                assertEquals("paused, " + label, View.INVISIBLE, UiHooks.commentPreviewsVisibility(View.INVISIBLE));
                assertEquals("paused, " + label, spec, UiHooks.commentPreviewsMeasureSpec(spec));
                assertEquals("paused, " + label, View.VISIBLE, UiHooks.commentsVisibility(View.VISIBLE));
                assertEquals("paused, " + label, View.VISIBLE, UiHooks.suggestedRepliesVisibility(View.VISIBLE));
            } finally {
                PauseForTests.resume();
            }
        }
    }

    @Test public void navigationSwitchesHideOnlyTheirNamedTabsAndRestoreTheHostVisibility() {
        Settings.HIDE_NAV_CREATE.save(true);
        Settings.HIDE_NAV_NOTIFICATIONS.save(false);
        assertTrue(InterfaceControls.hideNavigation("CREATE"));
        assertFalse(InterfaceControls.hideNavigation("NOTIFICATIONS"));
        assertFalse(InterfaceControls.hideNavigation("HOME"));
        assertFalse(InterfaceControls.hideNavigation("PROFILE"));
        assertFalse(InterfaceControls.hideNavigation("SEARCH"));
        assertFalse(InterfaceControls.hideNavigation("UNKNOWN"));
        Settings.HIDE_NAV_SEARCH.save(true);
        assertTrue(InterfaceControls.hideNavigation("SEARCH"));
        assertFalse(InterfaceControls.hideNavigation("HOME"));
        assertFalse(InterfaceControls.hideNavigation("PROFILE"));
        Settings.HIDE_NAV_SEARCH.save(false);
        LinearLayout root = new LinearLayout(RuntimeEnvironment.getApplication());
        LinearLayout nested = new LinearLayout(RuntimeEnvironment.getApplication());
        View create = new View(RuntimeEnvironment.getApplication());
        View profile = new View(RuntimeEnvironment.getApplication());
        create.setVisibility(View.INVISIBLE);
        nested.addView(create);
        nested.addView(profile);
        root.addView(nested);
        InterfaceControls.bindNavigation(create, Tab.CREATE);
        InterfaceControls.bindNavigation(profile, Tab.PROFILE);
        assertEquals(View.GONE, create.getVisibility());
        assertEquals(View.VISIBLE, profile.getVisibility());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        InterfaceControls.refreshNavigation(root);
        assertEquals(View.INVISIBLE, create.getVisibility());
        assertEquals(View.VISIBLE, profile.getVisibility());
        assertEquals(2, nested.getChildCount());
    }

    @Test public void greetingHeaderFoldsCreateAndNotificationsByNameAndReappliesOnWindowFocus() throws Exception {
        Settings.HIDE_NAV_CREATE.save(true);
        Settings.HIDE_NAV_NOTIFICATIONS.save(false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        LinearLayout row = new LinearLayout(activity);
        View tuner = greetingButton(activity, "home_feed_greeting_header_tuner_icon");
        View create = greetingButton(activity, "home_feed_greeting_header_create_icon");
        View bell = greetingButton(activity, "home_feed_greeting_header_newshub_icon");
        row.addView(tuner);
        row.addView(create);
        row.addView(bell);
        InterfaceControls.greetingHeader(row);
        assertEquals(View.GONE, create.getVisibility());
        assertEquals(View.VISIBLE, bell.getVisibility());
        assertEquals("the tuner has no switch", View.VISIBLE, tuner.getVisibility());

        // Hush settings is a screen of its own, so coming back to Home is a window focus change.
        activity.setContentView(row);
        Settings.HIDE_NAV_CREATE.save(false);
        Settings.HIDE_NAV_NOTIFICATIONS.save(true);
        focus(row.getViewTreeObserver());
        assertEquals(View.VISIBLE, create.getVisibility());
        assertEquals(View.GONE, bell.getVisibility());
        assertEquals(View.VISIBLE, tuner.getVisibility());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        focus(row.getViewTreeObserver());
        assertEquals("Pause brings the bell back", View.VISIBLE, bell.getVisibility());
        PauseForTests.resume();

        // A row that left its window stops listening to it.
        android.view.ViewTreeObserver window = row.getViewTreeObserver();
        activity.setContentView(new View(activity));
        focus(window);
        assertEquals(View.VISIBLE, bell.getVisibility());
        assertEquals(3, row.getChildCount());
    }

    private static View greetingButton(Context context, String name) {
        Resources original = context.getResources();
        Resources named = new Resources(context.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public String getResourceEntryName(int id) { return name; }
        };
        View button = new View(context) {
            @Override public Resources getResources() { return named; }
        };
        button.setId(View.generateViewId());
        return button;
    }

    private static void focus(android.view.ViewTreeObserver observer) throws Exception {
        java.lang.reflect.Method dispatch = android.view.ViewTreeObserver.class
                .getDeclaredMethod("dispatchOnWindowFocusChange", boolean.class);
        dispatch.setAccessible(true);
        dispatch.invoke(observer, true);
    }

    @Test public void unknownNavigationModelsLeaveTheViewAlone() {
        Settings.HIDE_NAV_CREATE.save(true);
        View view = new View(RuntimeEnvironment.getApplication());
        view.setVisibility(View.INVISIBLE);
        InterfaceControls.bindNavigation(view, new Object());
        assertEquals(View.INVISIBLE, view.getVisibility());
    }

    @Test public void headerControlNamesExcludeLeadingActionsTextAndAvatar() {
        assertTrue(InterfaceControls.headerAction("end_container_icon_bt"));
        assertTrue(InterfaceControls.headerAction("end_container_icon_buttons"));
        assertFalse(InterfaceControls.headerAction("start_container_icon_bt"));
        assertFalse(InterfaceControls.headerAction("start_container_icon_buttons"));
        assertFalse(InterfaceControls.headerAction("end_container_text_button"));
        assertFalse(InterfaceControls.headerAction("end_container_avatar"));
        assertFalse(InterfaceControls.headerAction("header_static_search_bar"));
    }

    @Test public void nativeSettingsSurvivesNestedHeaderFilteringInItsOwnLanguage() {
        for (String title : new String[] {"Settings", "Ayarlar", "Einstellungen", "設定"}) {
            Context application = RuntimeEnvironment.getApplication();
            Resources original = application.getResources();
            Resources nativeResources = new Resources(application.getAssets(), original.getDisplayMetrics(),
                    original.getConfiguration()) {
                @Override public int getIdentifier(String name, String type, String pkg) {
                    return "settings".equals(name) && "string".equals(type) ? 100 : 0;
                }
                @Override public CharSequence getText(int id) {
                    return id == 100 ? title : original.getText(id);
                }
                @Override public String getResourceEntryName(int id) {
                    if (id == 1) return "end_container_icon_buttons";
                    if (id == 2 || id == 3) return "end_container_icon_bt";
                    if (id == 4) return "start_container_icon_bt";
                    return original.getResourceEntryName(id);
                }
            };
            Context nativeContext = new ContextWrapper(application) {
                @Override public Resources getResources() { return nativeResources; }
            };
            LinearLayout root = new LinearLayout(nativeContext);
            LinearLayout trailing = new LinearLayout(nativeContext);
            trailing.setId(1);
            View gear = new View(nativeContext);
            gear.setId(2);
            gear.setContentDescription(title);
            View optional = new View(nativeContext);
            optional.setId(3);
            optional.setContentDescription("Create");
            View back = new View(nativeContext);
            back.setId(4);
            trailing.addView(gear);
            trailing.addView(optional);
            root.addView(trailing);
            root.addView(back);
            Settings.HIDE_HEADER_BUTTONS.save(true);
            InterfaceControls.headerButtons(root);
            assertEquals(title, View.VISIBLE, trailing.getVisibility());
            assertEquals(title, View.VISIBLE, gear.getVisibility());
            assertEquals(View.GONE, optional.getVisibility());
            assertEquals(View.VISIBLE, back.getVisibility());
            // A native bind can reuse a formerly optional icon for Settings.
            optional.setContentDescription(title);
            InterfaceControls.headerButtons(root);
            assertEquals(View.VISIBLE, optional.getVisibility());
            optional.setContentDescription("Create");
            InterfaceControls.headerButtons(root);
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            InterfaceControls.headerButtons(root);
            assertEquals(View.VISIBLE, optional.getVisibility());
            PauseForTests.resume();
            Settings.HIDE_HEADER_BUTTONS.save(false);
            InterfaceControls.headerButtons(root);
            assertEquals(View.VISIBLE, optional.getVisibility());
        }
    }

    /** Issue #59: a profile whose top bar has Options and Share but no gear lost its way to Settings. */
    @Test public void profileOptionsSurvivesHeaderFilteringAndShareStillFolds() {
        for (String[] titles : new String[][] {{"Options", "Settings"}, {"Optionen", "Einstellungen"}}) {
            Context application = RuntimeEnvironment.getApplication();
            Resources original = application.getResources();
            Resources nativeResources = new Resources(application.getAssets(), original.getDisplayMetrics(),
                    original.getConfiguration()) {
                @Override public int getIdentifier(String name, String type, String pkg) {
                    if (!"string".equals(type)) return 0;
                    return "options".equals(name) ? 101 : "settings".equals(name) ? 100 : 0;
                }
                @Override public CharSequence getText(int id) {
                    return id == 101 ? titles[0] : id == 100 ? titles[1] : original.getText(id);
                }
                @Override public String getResourceEntryName(int id) {
                    if (id == 1) return "end_container_icon_buttons";
                    if (id == 5) return "profile_actions_header_bar";
                    if (id == 6) return "board_header_bar";
                    return original.getResourceEntryName(id);
                }
            };
            Context nativeContext = new ContextWrapper(application) {
                @Override public Resources getResources() { return nativeResources; }
            };
            LinearLayout profile = new LinearLayout(nativeContext);
            profile.setId(5);
            LinearLayout trailing = new LinearLayout(nativeContext);
            trailing.setId(1);
            View options = new View(nativeContext);
            options.setContentDescription(titles[0]);
            View share = new View(nativeContext);
            share.setContentDescription("Share");
            trailing.addView(options);
            trailing.addView(share);
            profile.addView(trailing);
            // Another screen's top bar with the same buttons: Options there is no way to Settings.
            LinearLayout board = new LinearLayout(nativeContext);
            board.setId(6);
            LinearLayout boardTrailing = new LinearLayout(nativeContext);
            boardTrailing.setId(1);
            View boardOptions = new View(nativeContext);
            boardOptions.setContentDescription(titles[0]);
            boardTrailing.addView(boardOptions);
            board.addView(boardTrailing);

            Settings.HIDE_HEADER_BUTTONS.save(true);
            InterfaceControls.headerButtons(profile);
            InterfaceControls.headerButtons(board);
            assertEquals(titles[0], View.VISIBLE, trailing.getVisibility());
            assertEquals(titles[0], View.VISIBLE, options.getVisibility());
            assertEquals(titles[0], View.GONE, share.getVisibility());
            assertEquals(titles[0], View.GONE, boardTrailing.getVisibility());
            // A second pass, as the next measure makes, changes nothing.
            InterfaceControls.headerButtons(profile);
            assertEquals(View.VISIBLE, options.getVisibility());
            assertEquals(View.GONE, share.getVisibility());
            String report = String.join("\n", HookStatus.report());
            assertTrue(report, report.contains("profile Options kept"));

            Settings.HIDE_HEADER_BUTTONS.save(false);
            InterfaceControls.headerButtons(profile);
            InterfaceControls.headerButtons(board);
            assertEquals(View.VISIBLE, trailing.getVisibility());
            assertEquals(View.VISIBLE, share.getVisibility());
            assertEquals(View.VISIBLE, boardTrailing.getVisibility());
            HookStatus.clear();
        }
    }

    /** Resource ids for the header bars below: entry names as the 14.46.0 layouts give them. */
    private static final int HEADER_GROUP = 1, HEADER_BUTTON = 2, PROFILE_ACTIONS = 5, BOARD_BAR = 6, PROFILE_TABS = 7;

    /** A context whose host strings and view id names are those of 14.46.0, in English. */
    private static Context headerContext() {
        Context application = RuntimeEnvironment.getApplication();
        Resources original = application.getResources();
        Resources nativeResources = new Resources(application.getAssets(), original.getDisplayMetrics(),
                original.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String pkg) {
                if (!"string".equals(type)) return 0;
                switch (name) {
                    case "settings": return 100;
                    case "options": return 101;
                    case "profile_options": return 102;
                    default: return 0;
                }
            }
            @Override public CharSequence getText(int id) {
                if (id == 100) return "Settings";
                if (id == 101) return "Options";
                if (id == 102) return "Profile options";
                return original.getText(id);
            }
            @Override public String getResourceEntryName(int id) {
                switch (id) {
                    case HEADER_GROUP: return "end_container_icon_buttons";
                    case HEADER_BUTTON: return "end_container_icon_bt";
                    case PROFILE_ACTIONS: return "profile_actions_header_bar";
                    case BOARD_BAR: return "board_header_bar";
                    case PROFILE_TABS: return "tabs_header_bar";
                    default: return original.getResourceEntryName(id);
                }
            }
        };
        return new ContextWrapper(application) {
            @Override public Resources getResources() { return nativeResources; }
        };
    }

    /** A top bar with id [bar] whose trailing [container] holds icon buttons labeled [labels]. */
    private static LinearLayout headerBar(Context context, int bar, int container, String... labels) {
        LinearLayout root = new LinearLayout(context);
        root.setId(bar);
        if (container == HEADER_GROUP) {
            LinearLayout group = new LinearLayout(context);
            group.setId(HEADER_GROUP);
            for (String label : labels) {
                View button = new View(context);
                button.setContentDescription(label);
                group.addView(button);
            }
            root.addView(group);
        } else {
            for (String label : labels) {
                View button = new View(context);
                button.setId(HEADER_BUTTON);
                button.setContentDescription(label);
                root.addView(button);
            }
        }
        return root;
    }

    private static View labeledButton(View root, String label) {
        List<View> found = new ArrayList<>();
        collectLabeled(root, label, found);
        assertEquals(label, 1, found.size());
        return found.get(0);
    }

    private static void collectLabeled(View view, String label, List<View> found) {
        if (label.contentEquals(String.valueOf(view.getContentDescription()))) found.add(view);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) collectLabeled(group.getChildAt(index), label, found);
    }

    /** Shown when it and every parent up to [root] are visible. */
    private static boolean shown(View root, View view) {
        for (View at = view; ; at = (View) at.getParent()) {
            if (at.getVisibility() != View.VISIBLE) return false;
            if (at == root) return true;
        }
    }

    /**
     * Issue #59: every profile top bar 14.46.0 builds keeps a button into Settings. The profile's own
     * actions bar labels its three-dot menu "Profile options" (twe0.p4), which 0.0.16 didn't know,
     * and the tabs bar puts its "Options" menu beside Share (twe0.z4), which 0.0.16 only kept on the
     * actions bar. Share and the analytics button still fold.
     */
    @Test public void everyProfileTopBarOf14460KeepsItsWayToSettings() {
        Context context = headerContext();
        Object[][] variants = {
                // bar, container, the buttons that stay, the buttons that fold
                {PROFILE_ACTIONS, HEADER_GROUP, new String[] {"Profile options"}, new String[] {"Share"}},
                {PROFILE_ACTIONS, HEADER_GROUP, new String[] {"Profile options"}, new String[] {"Analytics", "Share"}},
                {PROFILE_ACTIONS, HEADER_BUTTON, new String[] {"Profile options"}, new String[] {"Share"}},
                {PROFILE_ACTIONS, HEADER_BUTTON, new String[] {"Settings"}, new String[] {"Share"}},
                {PROFILE_TABS, HEADER_GROUP, new String[] {"Options"}, new String[] {"Share"}},
                {PROFILE_TABS, HEADER_BUTTON, new String[] {"Options"}, new String[] {"Share"}},
                {PROFILE_TABS, HEADER_BUTTON, new String[] {"Settings"}, new String[] {"Share"}},
                {PROFILE_TABS, HEADER_GROUP, new String[] {"Settings", "Options"}, new String[] {"Share"}},
        };
        for (Object[] variant : variants) {
            int bar = (Integer) variant[0];
            int container = (Integer) variant[1];
            String[] kept = (String[]) variant[2];
            String[] folded = (String[]) variant[3];
            List<String> all = new ArrayList<>(Arrays.asList(folded));
            all.addAll(Arrays.asList(kept));
            String[] labels = all.toArray(new String[0]);
            LinearLayout root = headerBar(context, bar, container, labels);
            String name = bar + "/" + container + " " + all;

            Settings.HIDE_HEADER_BUTTONS.save(true);
            InterfaceControls.headerButtons(root);
            for (String label : kept) assertTrue(name + " " + label, shown(root, labeledButton(root, label)));
            for (String label : folded) assertFalse(name + " " + label, shown(root, labeledButton(root, label)));
            // The next measure runs it again and changes nothing.
            InterfaceControls.headerButtons(root);
            for (String label : kept) assertTrue(name + " " + label, shown(root, labeledButton(root, label)));
            for (String label : folded) assertFalse(name + " " + label, shown(root, labeledButton(root, label)));

            Settings.HIDE_HEADER_BUTTONS.save(false);
            InterfaceControls.headerButtons(root);
            for (String label : labels) assertTrue(name + " " + label, shown(root, labeledButton(root, label)));
        }
        // Other screens' bars still lose their menus: only a profile's is a way to Settings.
        for (String label : new String[] {"Options", "Profile options"}) {
            LinearLayout board = headerBar(context, BOARD_BAR, HEADER_GROUP, label, "Share");
            Settings.HIDE_HEADER_BUTTONS.save(true);
            InterfaceControls.headerButtons(board);
            assertFalse(label, shown(board, labeledButton(board, label)));
            assertFalse(label, shown(board, labeledButton(board, "Share")));
        }
    }

    /**
     * Issue #59 fail safe: a profile top bar whose buttons carry no label we know as the way to
     * Settings (a renamed string, a new menu) keeps Pinterest's own buttons rather than hide the only
     * way in. A bar that isn't a profile's still folds them.
     */
    @Test public void aProfileTopBarWithNoKnownWayToSettingsKeepsPinterestsButtons() {
        Context context = headerContext();
        for (int bar : new int[] {PROFILE_ACTIONS, PROFILE_TABS}) {
            for (int container : new int[] {HEADER_GROUP, HEADER_BUTTON}) {
                LinearLayout root = headerBar(context, bar, container, "Share", "More");
                String name = bar + "/" + container;
                Settings.HIDE_HEADER_BUTTONS.save(true);
                InterfaceControls.headerButtons(root);
                assertTrue(name, shown(root, labeledButton(root, "More")));
                assertTrue(name, shown(root, labeledButton(root, "Share")));
                // Once Pinterest binds its menu with a label we know, the rest folds again.
                labeledButton(root, "More").setContentDescription(bar == PROFILE_TABS ? "Options" : "Profile options");
                InterfaceControls.headerButtons(root);
                assertTrue(name, shown(root, labeledButton(root, bar == PROFILE_TABS ? "Options" : "Profile options")));
                assertFalse(name, shown(root, labeledButton(root, "Share")));
            }
        }
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("profile header kept whole, no way to Settings found"));
        HookStatus.clear();

        LinearLayout board = headerBar(context, BOARD_BAR, HEADER_GROUP, "Share", "More");
        InterfaceControls.headerButtons(board);
        assertFalse(shown(board, labeledButton(board, "More")));
        assertFalse(shown(board, labeledButton(board, "Share")));
    }

    @Test public void menuChoicesAreIndependentAndKeepDownloadShareCopyReportAndSave() {
        Settings.HIDE_PIN_MENU_COLLAGE.save(true);
        assertTrue(InterfaceControls.hidePinMenuItem("overflow_menu_add_to_collage"));
        assertTrue(InterfaceControls.hidePinMenuItem("overflow_menu_remix_collage"));
        assertFalse(InterfaceControls.hidePinMenuItem("contextmenu_visual_search_image"));
        assertFalse(InterfaceControls.hidePinMenuItem("overflow_menu_pin_boost"));
        Settings.HIDE_PIN_MENU_VISUAL_SEARCH.save(true);
        Settings.HIDE_PIN_MENU_PIN_BOOST.save(true);
        assertTrue(InterfaceControls.hidePinMenuItem("contextmenu_visual_search_image"));
        assertTrue(InterfaceControls.hidePinMenuItem("overflow_menu_pin_boost"));
        for (String key : new String[] {"save_to_device", "overflow_menu_share", "copy_link",
                "grid_actions_report_pin", "save_pin", "overflow_menu_edit", "unknown"}) {
            assertFalse(key, InterfaceControls.hidePinMenuItem(key));
        }
        View row = new View(RuntimeEnvironment.getApplication());
        InterfaceControls.pinMenuItem(row, "overflow_menu_add_to_collage");
        assertEquals(View.GONE, row.getVisibility());
        Settings.HIDE_PIN_MENU_COLLAGE.save(false);
        InterfaceControls.pinMenuItem(row, "overflow_menu_add_to_collage");
        assertEquals(View.VISIBLE, row.getVisibility());
    }

    @Test public void menuCensusRecordsConstructionTimeStateAndPauseWithoutReadingText() {
        String[] keys = {"overflow_menu_add_to_collage", "overflow_menu_remix_collage",
                "contextmenu_visual_search_image", "overflow_menu_pin_boost"};
        for (String key : keys) {
            TextView row = new TextView(RuntimeEnvironment.getApplication());
            row.setText("private-person pin_id=987654321 https://private.example/token");
            assertFalse("a constructor row isn't displayed yet", row.isShown());
            InterfaceControls.pinMenuItem(row, key);
            assertEquals(View.VISIBLE, row.getVisibility());
            row.setVisibility(View.GONE);
        }
        Settings.HIDE_PIN_MENU_COLLAGE.save(true);
        Settings.HIDE_PIN_MENU_VISUAL_SEARCH.save(true);
        Settings.HIDE_PIN_MENU_PIN_BOOST.save(true);
        for (String key : keys) {
            View row = new View(RuntimeEnvironment.getApplication());
            InterfaceControls.pinMenuItem(row, key);
            assertEquals(View.GONE, row.getVisibility());
            PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            InterfaceControls.pinMenuItem(row, key);
            assertEquals(View.VISIBLE, row.getVisibility());
            PauseForTests.resume();
        }
        String report = LogBufferManager.buildExportText();
        for (String key : keys) {
            assertTrue(report, report.contains(key + " visible at construction 2"));
            assertTrue(report, report.contains(key + " hidden by fixed switch at construction 1"));
            assertFalse(report, report.contains(key + " not visible at construction"));
        }
        assertFalse(report, report.contains("private-person"));
        assertFalse(report, report.contains("987654321"));
        assertFalse(report, report.contains("private.example"));
    }

    @Test public void menuCensusIgnoresEssentialAndUnknownRowsEvenWhenAllFiltersAreOn() {
        Settings.HIDE_PIN_MENU_COLLAGE.save(true);
        Settings.HIDE_PIN_MENU_VISUAL_SEARCH.save(true);
        Settings.HIDE_PIN_MENU_PIN_BOOST.save(true);
        String[] essential = {"save_to_device", "overflow_menu_share", "copy_link",
                "grid_actions_report_pin", "save_pin"};
        View row = new View(RuntimeEnvironment.getApplication());
        for (String key : essential) {
            InterfaceControls.pinMenuItem(row, key);
            assertEquals(View.VISIBLE, row.getVisibility());
        }
        for (int i = 0; i < 1000; i++) InterfaceControls.pinMenuItem(row, "private_unknown_" + i);
        InterfaceControls.pinMenuItem(row, null);
        InterfaceControls.pinMenuItem(null, "overflow_menu_add_to_collage");
        String report = LogBufferManager.buildExportText();
        for (String key : essential) assertFalse(report, report.contains(key));
        assertFalse(report, report.contains("private_unknown"));
        assertFalse(report, report.contains("Counted:"));
        assertEquals(View.VISIBLE, row.getVisibility());
    }

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD)
    public @interface Json { String value(); String[] alternate() default {}; }

    public static final class Pin {
        @Json("images") Map<String, Object> images = new HashMap<>();
    }

    public static final class Image {
        @Json("url") String url;
        @Json("width") Double width;
        @Json("height") Double height;

        Image(String url, Double width, Double height) {
            this.url = url; this.width = width; this.height = height;
        }
    }

    public static final class OtherImage {
        @Json("url") String url = "https://i.pinimg.com/originals/aa/bb/cc/other.jpg";
        @Json("width") Double width = 3000d;
        @Json("height") Double height = 4000d;
    }

    @Test public void theOriginalJoinsRequestedSizesAndShowsInTheCloseupOnlyWhileOn() {
        Pin pin = new Pin();
        Image large = new Image("https://i.pinimg.com/736x/aa/bb/cc/large.jpg", 736d, 1104d);
        Image original = new Image("https://i.pinimg.com/originals/aa/bb/cc/large.png", 2400d, 3600d);
        pin.images.put("736x", large);
        pin.images.put("orig", original);
        Set<String> sizes = new HashSet<>(Arrays.asList("236x", "736x"));
        UiHooks.imageSizes(sizes);
        assertEquals(new HashSet<>(Arrays.asList("236x", "736x")), sizes);
        assertSame(large, UiHooks.closeupImage(pin, large));

        Settings.ORIGINAL_IMAGES.save(true);
        UiHooks.imageSizes(sizes);
        // Pinterest's API fails a pin request that names originals, and the home feed doesn't load.
        assertEquals(new HashSet<>(Arrays.asList("236x", "736x", "orig")), sizes);
        UiHooks.imageSizes(null);
        assertSame(original, UiHooks.closeupImage(pin, large));
        assertNull(UiHooks.closeupImage(pin, null));
        assertSame(large, UiHooks.closeupImage(null, large));
        assertSame("a pin without images", large, UiHooks.closeupImage(new Object(), large));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        Set<String> paused = new HashSet<>(Collections.singletonList("736x"));
        UiHooks.imageSizes(paused);
        assertEquals(Collections.singleton("736x"), paused);
        assertSame(large, UiHooks.closeupImage(pin, large));
    }

    @Test public void theCloseupKeepsItsLargeImageUnlessTheOriginalIsOneItCanShow() {
        Settings.ORIGINAL_IMAGES.save(true);
        Image large = new Image("https://i.pinimg.com/736x/aa/bb/cc/large.jpg", 736d, 1104d);
        Map<String, Object> unusable = new LinkedHashMap<>();
        unusable.put("no original", null);
        unusable.put("another image model", new OtherImage());
        unusable.put("no height", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 2400d, null));
        unusable.put("zero width", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 0d, 3600d));
        unusable.put("past the texture limit", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 6000d, 9000d));
        unusable.put("no address", new Image(null, 2400d, 3600d));
        unusable.put("plain http", new Image("http://i.pinimg.com/originals/aa/bb/cc/a.jpg", 2400d, 3600d));
        unusable.put("another host", new Image("https://pinimg.com.example.net/originals/a.jpg", 2400d, 3600d));
        unusable.put("a user in the address", new Image("https://someone@i.pinimg.com/originals/a.jpg", 2400d, 3600d));
        unusable.put("malformed address", new Image("https://i.pinimg.com/originals/a b.jpg", 2400d, 3600d));
        for (Map.Entry<String, Object> entry : unusable.entrySet()) {
            Pin pin = new Pin();
            pin.images.put("736x", large);
            pin.images.put("orig", entry.getValue());
            assertSame(entry.getKey(), large, UiHooks.closeupImage(pin, large));
        }
        Pin bare = new Pin();
        bare.images = null;
        assertSame("no images at all", large, UiHooks.closeupImage(bare, large));
        Pin apex = new Pin();
        Image onApex = new Image("https://pinimg.com/originals/aa/bb/cc/a.webp", 8192d, 900d);
        apex.images.put("originals", onApex);
        assertSame("an originals entry still counts", onApex, UiHooks.closeupImage(apex, large));
        Image orig = new Image("https://i.pinimg.com/originals/aa/bb/cc/b.jpg", 1600d, 1200d);
        apex.images.put("orig", orig);
        assertSame("orig comes first", orig, UiHooks.closeupImage(apex, large));
    }

    @Test public void anIdeaPinPageGetsItsOriginalForLargeSizesOnlyWhileOn() {
        String address = "https://i.pinimg.com/originals/aa/bb/cc/page.png";
        Map<String, Object> images = new LinkedHashMap<>();
        images.put("736x", new Image("https://i.pinimg.com/736x/aa/bb/cc/page.jpg", 736d, 736d));
        images.put("orig", new Image(address, 1440d, 1440d));
        assertNull("the switch starts off", UiHooks.pageImage(images, "736x"));

        Settings.ORIGINAL_IMAGES.save(true);
        assertEquals(address, UiHooks.pageImage(images, "736x"));
        assertEquals(address, UiHooks.pageImage(images, "1200x"));
        // Pinterest asks for these as the picture shown while the large one loads.
        for (String small : Arrays.asList("236x", "474x", "564x")) assertNull(small, UiHooks.pageImage(images, small));
        for (String odd : Arrays.asList("orig", "x", "736", "", null)) assertNull(odd, UiHooks.pageImage(images, odd));
        assertNull("a page with no image list", UiHooks.pageImage(null, "736x"));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused", UiHooks.pageImage(images, "736x"));
    }

    @Test public void anIdeaPinPageKeepsPinterestsPictureUnlessItsOriginalCanBeShown() {
        Settings.ORIGINAL_IMAGES.save(true);
        Map<String, Object> unusable = new LinkedHashMap<>();
        unusable.put("no original", null);
        unusable.put("no height", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 2400d, null));
        unusable.put("zero width", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 0d, 3600d));
        unusable.put("past the texture limit", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 9000d, 900d));
        unusable.put("too many pixels to draw", new Image("https://i.pinimg.com/originals/aa/bb/cc/a.jpg", 6000d, 6000d));
        unusable.put("no address", new Image(null, 2400d, 3600d));
        unusable.put("plain http", new Image("http://i.pinimg.com/originals/aa/bb/cc/a.jpg", 2400d, 3600d));
        unusable.put("another host", new Image("https://pinimg.com.example.net/originals/a.jpg", 2400d, 3600d));
        for (Map.Entry<String, Object> entry : unusable.entrySet()) {
            Map<String, Object> images = new LinkedHashMap<>();
            images.put("orig", entry.getValue());
            assertNull(entry.getKey(), UiHooks.pageImage(images, "736x"));
        }
        Map<String, Object> images = new LinkedHashMap<>();
        images.put("originals", new Image("https://i.pinimg.com/originals/aa/bb/cc/b.webp", 8192d, 900d));
        assertEquals("an originals entry still counts", "https://i.pinimg.com/originals/aa/bb/cc/b.webp", UiHooks.pageImage(images, "736x"));
        images.put("orig", new Image("https://i.pinimg.com/originals/aa/bb/cc/c.jpg", 1600d, 1200d));
        assertEquals("orig comes first", "https://i.pinimg.com/originals/aa/bb/cc/c.jpg", UiHooks.pageImage(images, "736x"));
    }

    @Test public void aRefusedOriginalWalksThroughTheOtherFileTypesToALargeCopy() {
        String stem = "https://i.pinimg.com/originals/6b/e1/fc/6be1fc9c";
        String large = "https://i.pinimg.com/736x/6b/e1/fc/6be1fc9c.jpg";
        assertNull("the switch starts off", UiHooks.originalRetry(403, stem + ".jpg"));

        Settings.ORIGINAL_IMAGES.save(true);
        assertEquals(stem + ".png", UiHooks.originalRetry(403, stem + ".jpg"));
        assertEquals(stem + ".png", UiHooks.originalRetry(404, stem + ".jpeg"));
        assertEquals(stem + ".webp", UiHooks.originalRetry(403, stem + ".png"));
        assertEquals(large, UiHooks.originalRetry(403, stem + ".webp"));
        assertEquals("a type with no sibling goes straight to the copy", large, UiHooks.originalRetry(403, stem + ".gif"));
        assertNull("the copy is the last stop", UiHooks.originalRetry(403, large));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertNull("paused", UiHooks.originalRetry(403, stem + ".jpg"));
    }

    @Test public void onlyARefusalOfAnImageHostOriginalIsRetried() {
        Settings.ORIGINAL_IMAGES.save(true);
        String original = "https://i.pinimg.com/originals/aa/bb/cc/a.jpg";
        for (int status : new int[]{200, 206, 301, 401, 410, 429, 500, 503}) assertNull("status " + status, UiHooks.originalRetry(status, original));
        for (String other : Arrays.asList(
                "http://i.pinimg.com/originals/aa/bb/cc/a.jpg",
                "https://v.pinimg.com/originals/aa/bb/cc/a.jpg",
                "https://i.pinimg.com.example.net/originals/aa/bb/cc/a.jpg",
                "https://i.pinimg.com:8443/originals/aa/bb/cc/a.jpg",
                "https://user@i.pinimg.com/originals/aa/bb/cc/a.jpg",
                "https://i.pinimg.com/1200x/aa/bb/cc/a.jpg",
                "https://api.pinterest.com/v3/pins/1/",
                "https://i.pinimg.com/originals/aa/bb/cc/noextension",
                "not an address at all")) {
            assertNull(other, UiHooks.originalRetry(403, other));
        }
        assertNull("no address", UiHooks.originalRetry(403, null));
    }

    @Test public void everyRefusedOriginalWalkEnds() {
        Settings.ORIGINAL_IMAGES.save(true);
        for (String type : Arrays.asList("jpg", "jpeg", "JPG", "png", "webp", "gif", "heic")) {
            String address = "https://i.pinimg.com/originals/aa/bb/cc/a." + type;
            int steps = 0;
            for (String next = UiHooks.originalRetry(403, address); next != null; next = UiHooks.originalRetry(403, next)) steps++;
            assertTrue(type + " took " + steps + " steps", steps >= 1 && steps <= 3);
        }
    }

    /** Stand-ins for Pinterest's field list types, named as its enum names them. */
    enum FieldType { BOARD_SECTION_PIN_JOIN, IDEA_PIN_CREATE_FIELDS, SCHEDULED_PIN_FEED, PIN_EDIT_ADD, DID_IT_EDIT_ADD, DEFAULT_PIN_FEED, PIN_CLOSEUP, BOARD_PIN_FEED }

    @Test public void aPinWriteNeverAsksForTheOriginalButReadsStillDo() {
        Settings.ORIGINAL_IMAGES.save(true);
        Set<String> sizes = new LinkedHashSet<>(Arrays.asList("236x", "736x", "564x"));
        UiHooks.imageSizes(sizes);
        // The text Pinterest's field builder makes from that set for a pin.
        String built = "pin.id,pin.images[" + String.join(",", sizes) + "],pin.title,board.name";
        assertTrue(built, built.contains("orig"));
        for (FieldType write : Arrays.asList(FieldType.BOARD_SECTION_PIN_JOIN, FieldType.IDEA_PIN_CREATE_FIELDS,
                FieldType.SCHEDULED_PIN_FEED, FieldType.PIN_EDIT_ADD, FieldType.DID_IT_EDIT_ADD)) {
            assertEquals(write.name(), "pin.id,pin.images[236x,736x,564x],pin.title,board.name", UiHooks.requestFields(write, built));
        }
        for (FieldType read : Arrays.asList(FieldType.DEFAULT_PIN_FEED, FieldType.PIN_CLOSEUP, FieldType.BOARD_PIN_FEED)) {
            assertSame(read.name(), built, UiHooks.requestFields(read, built));
        }
        assertSame("not a field type", built, UiHooks.requestFields("BOARD_SECTION_PIN_JOIN", built));
        assertSame("no type", built, UiHooks.requestFields(null, built));
        assertNull(UiHooks.requestFields(FieldType.BOARD_SECTION_PIN_JOIN, null));
    }

    @Test public void offOrPausedAPinWriteKeepsTheTextPinterestBuilt() {
        String built = "pin.id,pin.images[236x,orig],pin.title";
        Settings.ORIGINAL_IMAGES.save(false);
        assertSame("off, Pinterest's text", built, UiHooks.requestFields(FieldType.BOARD_SECTION_PIN_JOIN, built));
        Settings.ORIGINAL_IMAGES.save(true);
        assertEquals("on, the write loses orig", "pin.id,pin.images[236x],pin.title",
                UiHooks.requestFields(FieldType.BOARD_SECTION_PIN_JOIN, built));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame("paused, Pinterest's text", built, UiHooks.requestFields(FieldType.BOARD_SECTION_PIN_JOIN, built));
    }

    @Test public void theOriginalSizeComesOutOfEverySizeListAndNothingElseMoves() {
        String plain = "pin.id,pin.images[236x,736x],pin.rich_summary(),board.images[150x150]";
        assertSame("no orig, same text", plain, UiHooks.withoutOriginalSize(plain));
        assertEquals("pin.images[236x,736x],storypinpage.image[736x],x",
                UiHooks.withoutOriginalSize("pin.images[orig,236x,736x],storypinpage.image[736x,orig],x"));
        assertEquals("a list of only orig goes with its comma", "pin.id,pin.title",
                UiHooks.withoutOriginalSize("pin.id,pin.images[orig],pin.title"));
        assertEquals("pin.id", UiHooks.withoutOriginalSize("pin.images[orig],pin.id"));
        assertEquals("", UiHooks.withoutOriginalSize("pin.images[orig]"));
        assertSame("originals and names holding orig stay", "pin.images[originals],pin.orig,origin[236x]",
                UiHooks.withoutOriginalSize("pin.images[originals],pin.orig,origin[236x]"));
        assertEquals("pin.images[236x],", UiHooks.withoutOriginalSize("pin.images[236x,orig],"));
        assertSame("unclosed", "pin.images[236x,orig", UiHooks.withoutOriginalSize("pin.images[236x,orig"));
        assertSame("empty", "", UiHooks.withoutOriginalSize(""));
    }

    @Test public void menuCensusDistinguishesConstructionTimeHiddenRowsFromFilterDecisions() {
        View row = new View(RuntimeEnvironment.getApplication());
        row.setVisibility(View.INVISIBLE);
        InterfaceControls.pinMenuItem(row, "overflow_menu_add_to_collage");
        String report = LogBufferManager.buildExportText();
        assertTrue(report, report.contains("overflow_menu_add_to_collage not visible at construction 1"));
        assertFalse(report, report.contains("overflow_menu_add_to_collage visible at construction"));
        assertFalse(report, report.contains("hidden by fixed switch"));
        assertEquals(View.INVISIBLE, row.getVisibility());
    }
}
