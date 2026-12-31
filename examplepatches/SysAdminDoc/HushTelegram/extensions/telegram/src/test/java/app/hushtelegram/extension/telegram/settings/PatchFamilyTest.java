/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.IntegerSetting;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.LogBufferManager;

/**
 * The one list the settings screen and the diagnostic report read to say what Pause turns off
 * and what it can't reach. It has to cover every switch, every patch and every status flag, or
 * one of them goes unmentioned.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PatchFamilyTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        PatchFamily.inBuildForTests = null;
        PatchFamily.staysWhilePausedForTests = null;
        PatchFamily.capabilitiesForTests = null;
        PauseForTests.resume();
        Settings.HIDE_ADS.resetToDefault();
        Settings.DISABLE_ANALYTICS.resetToDefault();
        Settings.GHOST_MODE.resetToDefault();
        Settings.GHOST_READS.resetToDefault();
        Settings.GHOST_STORIES.resetToDefault();
        Settings.GHOST_TYPING.resetToDefault();
        Settings.RECEIVE_ONLY.resetToDefault();
        Settings.POWER_OFF_ACCOUNTS.resetToDefault();
        Settings.INSTANT_LOCK.resetToDefault();
        Settings.QUIET_SIGN_UP.resetToDefault();
        Settings.DURESS_WIPE.resetToDefault();
        Settings.CLEAN_SENT_PHOTOS.resetToDefault();
        Settings.DECOY_ACCOUNTS.resetToDefault();
        Settings.GHOST_ONLINE.resetToDefault();
        Settings.GHOST_BUTTON.resetToDefault();
        Settings.DISABLE_UPDATE_CHECKS.resetToDefault();
        Settings.NORMAL_PASTE.resetToDefault();
        Settings.MENTION_BY_ID.resetToDefault();
        Settings.TEXT_REPLACEMENTS.resetToDefault();
        Settings.LENGTH_COUNTER.resetToDefault();
        Settings.MESSAGE_UNDO.resetToDefault();
        Settings.SHOW_LOCAL_IDS.resetToDefault();
        Settings.PROFILE_DATA_CENTER.resetToDefault();
        Settings.REGISTRATION_DATE.resetToDefault();
        Settings.MEMBER_JOIN_DATES.resetToDefault();
        Settings.FORWARD_DATES.resetToDefault();
        Settings.FORWARD_COUNTS.resetToDefault();
        Settings.MEDIA_SIZES.resetToDefault();
        Settings.STICKER_SIZES.resetToDefault();
        Settings.SPECIAL_CONTACTS.resetToDefault();
        Settings.LOCAL_NAMES.resetToDefault();
        Settings.HIDE_PROFILE_PICTURES.resetToDefault();
        Settings.COPY_PROFILE_NAME.resetToDefault();
        Settings.ADMIN_LIST.resetToDefault();
        Settings.SHOW_PACK_CREATOR.resetToDefault();
        Settings.DISABLE_DOUBLE_TAP_REACTIONS.resetToDefault();
        Settings.HIDE_REACTION_ROWS.resetToDefault();
        Settings.HIDE_REACTION_PICKER.resetToDefault();
        Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
        Settings.HIDE_EMOJI_PACK_NOTE.resetToDefault();
        Settings.HIDE_CONTACTS_BLOCK.resetToDefault();
        Settings.HIDE_GREETING_STICKERS.resetToDefault();
        Settings.USE_SYSTEM_FONT.resetToDefault();
        Settings.AMOLED_BLACK.resetToDefault();
        Settings.LIST_BACKGROUND.resetToDefault();
        Settings.LIST_BACKGROUND_DIM.resetToDefault();
        Settings.IGNORE_CHAT_WALLPAPERS.resetToDefault();
        Settings.PLAIN_REPLIES.resetToDefault();
        Settings.HIDE_TRANSLATE_BAR.resetToDefault();
        Settings.HIDE_PINNED_BAR.resetToDefault();
        Settings.ALWAYS_SHOW_TRANSLATE_BAR.resetToDefault();
        Settings.EXACT_NUMBERS.resetToDefault();
        Settings.REVEAL_SPOILERS.resetToDefault();
        Settings.REVEAL_MENU.resetToDefault();
        Settings.SEARCH_OPENS_QUOTES.resetToDefault();
        Settings.REVEAL_TIMED_MEDIA.resetToDefault();
        Settings.FILTER_ZALGO.resetToDefault();
        Settings.HIDE_KEYBOARD_ON_SCROLL.resetToDefault();
        Settings.KEEP_VIDEOS_MUTED.resetToDefault();
        Settings.VIDEO_EITHER_LANDSCAPE.resetToDefault();
        Settings.VIDEO_ONLY_FROM_BUTTON.resetToDefault();
        Settings.VIDEO_STARTS_SILENT.resetToDefault();
        Settings.VIDEO_TRACKS.resetToDefault();
        Settings.VIDEO_MUTE_BUTTON.resetToDefault();
        Settings.EXTERNAL_PLAYER.resetToDefault();
        Settings.VIDEO_FILES.resetToDefault();
        Settings.SWIPE_BACK_ON_PROFILES.resetToDefault();
        Settings.HIDE_PHONE_NUMBER.resetToDefault();
        Settings.MESSAGE_SECONDS.resetToDefault();
        Settings.ALLOW_CHAT_BLUR.resetToDefault();
        Settings.SLOWER_PHONE.resetToDefault();
        Settings.LIMIT_60_HZ.resetToDefault();
        Settings.PHONE_LAYOUT.resetToDefault();
        Settings.VOICE_ONE_AT_A_TIME.resetToDefault();
        Settings.PROFILE_MUSIC_KEEPS_PLAYING.resetToDefault();
        Settings.NO_HAPTICS.resetToDefault();
        Settings.REACTION_EFFECTS_OFF.resetToDefault();
        Settings.HIDE_FOLDER_COUNTERS.resetToDefault();
        Settings.LAUNCH_FOLDER.resetToDefault();
        Settings.HIDDEN_CHATS.resetToDefault();
        Settings.SORT_BY_DATE.resetToDefault();
        Settings.SORT_OLDEST_FIRST.resetToDefault();
        Settings.HIDDEN_CHATS_PASSCODE.resetToDefault();
        Settings.ADMIN_CHATS.resetToDefault();
        Settings.FORWARD_HIDE_SENDER.resetToDefault();
        Settings.VOICE_MUSIC_PLAYER.resetToDefault();
        Settings.PLAYBACK_POSITION.resetToDefault();
        Settings.VOICE_SKIP.resetToDefault();
        Settings.SILENCE_NON_CONTACTS.resetToDefault();
        Settings.READ_NOTICES.resetToDefault();
        Settings.READ_NOTICES_GROUPS.resetToDefault();
        Settings.READ_NOTICES_PICKED.resetToDefault();
        Settings.DISABLE_ARCHIVE_PULL.resetToDefault();
        Settings.REAR_CAMERA_FIRST.resetToDefault();
        Settings.MUTE_CAMERA_SHUTTER.resetToDefault();
        Settings.HIDE_GALLERY_CAMERA_TILE.resetToDefault();
        Settings.HIDE_STICKER_TIME.resetToDefault();
        Settings.CHANGE_STICKER_SIZE.resetToDefault();
        Settings.KEEP_STICKER_CACHE.resetToDefault();
        Settings.STICKER_SIZE.resetToDefault();
        Settings.STICKER_PANEL_SIZE.resetToDefault();
        Settings.RECENT_STICKERS.resetToDefault();
        Settings.CACHE_SIZE_LIMIT.resetToDefault();
        Settings.DOWNLOAD_LIMIT_WIFI.resetToDefault();
        Settings.DOWNLOAD_LIMIT_MOBILE.resetToDefault();
        Settings.IGNORE_MUTED_MENTIONS.resetToDefault();
        Settings.HIDE_BLOCKED_IN_GROUPS.resetToDefault();
        Settings.IGNORE_LIST.resetToDefault();
        Settings.HIDE_BLOCKED_REPLIES.resetToDefault();
        Settings.UNBLOCK_ALL.resetToDefault();
        Settings.IGNORED_USERS.resetToDefault();
        Settings.IGNORED_IN_GROUPS.resetToDefault();
        Settings.HIDDEN_VOICES.resetToDefault();
        Settings.HIDE_BY_KEYWORD.resetToDefault();
        Settings.HIDE_FEATURES_AND_INVITE.resetToDefault();
        Settings.MESSAGE_MENU_REPEAT.resetToDefault();
        Settings.KEEP_DELETED_MESSAGES.resetToDefault();
        Settings.RED_DELETED_LABEL.resetToDefault();
        Settings.FADE_DELETED.resetToDefault();
        Settings.DELETED_MARK.resetToDefault();
        Settings.EDITED_MARK.resetToDefault();
        Settings.KEEP_DELETED_SKIP_BOTS.resetToDefault();
        Settings.KEEP_OWN_DELETED.resetToDefault();
        Settings.KEEP_SECRET_TIMED.resetToDefault();
        Settings.KEEP_REMOVED_CHATS.resetToDefault();
        Settings.ASK_BEFORE_STICKER.resetToDefault();
        Settings.OUTSIDE_TRANSLATE.resetToDefault();
        Settings.TRANSLATE_MARK.resetToDefault();
        Settings.TRANSLATE_TYPED.resetToDefault();
        Settings.HIDE_CHANNEL_BUTTONS.resetToDefault();
        Settings.HIDE_CHANNEL_MUTE.resetToDefault();
        Settings.HIDE_CHANNEL_SHARE.resetToDefault();
        Settings.CLASSIC_CHANNEL_BAR.resetToDefault();
        Settings.HIDE_EMOJI_STATUS.resetToDefault();
        Settings.MOVING_EMOJI_STATUS.resetToDefault();
        Settings.HIDE_KEYBOARD_FEATURED.resetToDefault();
        Settings.HIDE_SEND_AS.resetToDefault();
        Settings.HIDE_GIFT_BUTTON.resetToDefault();
        Settings.HIDE_COMMANDS_BUTTON.resetToDefault();
        Settings.HIDE_SILENT_BELL.resetToDefault();
        Settings.HIDE_AI_BUTTONS.resetToDefault();
        Settings.HIDE_CONTACTS_TAB.resetToDefault();
        Settings.FASTER_DOWNLOADS.resetToDefault();
        Settings.DATA_SAVER_DOWNLOADS.resetToDefault();
        Settings.DOWNLOAD_MANAGER.resetToDefault();
        Settings.SAVE_DOWNLOADS.resetToDefault();
        Settings.SAVE_RESTRICTED_DOWNLOADS.resetToDefault();
        Settings.SAVE_TIMED_MEDIA.resetToDefault();
        Settings.SAVE_SECRET_CHATS.resetToDefault();
        Settings.CHAT_TYPE_FOLDERS.resetToDefault();
        Settings.UNIFIED_PUSH.resetToDefault();
        Settings.REACTION_ALERTS.resetToDefault();
        Settings.REACTION_SOUND.resetToDefault();
        Settings.CROP_GUARD.resetToDefault();
        Settings.CAPTION_ORDER.resetToDefault();
        Settings.PROXY_MENU.resetToDefault();
        Settings.DND_MENU.resetToDefault();
        Settings.FREE_PROXIES.resetToDefault();
        Settings.SIGN_IN_PROXY.resetToDefault();
        Settings.MY_MESSAGES.resetToDefault();
        Settings.DELETE_MY_MESSAGES.resetToDefault();
        Settings.TEXT_DIRECTION.resetToDefault();
        Settings.LYRICS.resetToDefault();
        Settings.CHAT_PREVIEW_BUTTONS.resetToDefault();
        Settings.SONG_DATES.resetToDefault();
        Settings.SLEEP_TIMER.resetToDefault();
        Settings.TEST_SERVER_SIGN_IN.resetToDefault();
        Settings.BOT_TOKEN_SIGN_IN.resetToDefault();
        Settings.ASK_BEFORE_GIF.resetToDefault();
        Settings.ASK_BEFORE_VOICE_VIDEO.resetToDefault();
        Settings.ASK_BEFORE_ROUND_VIDEO.resetToDefault();
        Settings.ASK_BEFORE_MESSAGE.resetToDefault();
        Settings.ASK_BEFORE_CALL.resetToDefault();
        Settings.ASK_BEFORE_JOIN.resetToDefault();
        Settings.HIDE_RECORD_BUTTON.resetToDefault();
        Settings.RECORD_VOICE_ONLY.resetToDefault();
        Settings.RECORD_ROUND_ONLY.resetToDefault();
        Settings.SEND_SILENTLY.resetToDefault();
        Settings.ASK_BEFORE_COMMAND.resetToDefault();
        Settings.MESSAGE_MENU_COPY_PHOTO.resetToDefault();
        Settings.MESSAGE_MENU_DETAILS.resetToDefault();
        Settings.MESSAGE_MENU_QUICK_FORWARD.resetToDefault();
        Settings.MESSAGE_MENU_COPY_PROTECTED.resetToDefault();
        Settings.MESSAGE_MENU_SAVE_PROTECTED.resetToDefault();
        Settings.MESSAGE_MENU_FORWARD_COPY.resetToDefault();
        Settings.MESSAGE_MENU_GROUP.resetToDefault();
        Settings.ALLOW_SCREENSHOTS.resetToDefault();
        Settings.SECRET_CHAT_SCREENSHOTS.resetToDefault();
        Settings.TIMED_MEDIA_SCREENSHOTS.resetToDefault();
        Settings.MESSAGE_MENU_FAST_FORWARD.resetToDefault();
        Settings.MESSAGE_MENU_FORWARD_SAVED.resetToDefault();
        Settings.MESSAGE_MENU_SAVE_COVER.resetToDefault();
        Settings.MESSAGE_MENU_SAVE_ART.resetToDefault();
        Settings.MESSAGE_MENU_CLEAR_CACHE.resetToDefault();
        Settings.MESSAGE_MENU_HIDE.resetToDefault();
        Settings.MESSAGE_MENU_PLAIN_FORWARD.resetToDefault();
        Settings.MESSAGE_MENU_DELETE_FOR_THEM.resetToDefault();
        Settings.MESSAGE_MENU_BOOKMARKS.resetToDefault();
        Settings.MESSAGE_MENU_REMIND.resetToDefault();
        Settings.MESSAGE_MENU_HISTORY.resetToDefault();
        Settings.MESSAGE_MENU_EDIT_COPY.resetToDefault();
        Settings.MESSAGE_MENU_READ_AS_TEXT.resetToDefault();
        Settings.READ_AS_TEXT_SERVICE.resetToDefault();
        Settings.LINK_PREVIEW_PHOTO.resetToDefault();
        Settings.VIEW_JSON.resetToDefault();
        Settings.MESSAGE_MENU_ASSISTANT.resetToDefault();
        Settings.MESSAGE_MENU_ASSISTANT_FILES.resetToDefault();
        Settings.MESSAGE_MENU_ASSISTANT_UNREAD.resetToDefault();
        Settings.MESSAGE_COMBINE.resetToDefault();
        Settings.HIDE_PICKED.resetToDefault();
        Settings.MESSAGE_MENU_ADD_FILTER.resetToDefault();
        Settings.MESSAGE_MENU_RELOAD.resetToDefault();
        Settings.PICKED_FILTERS.resetToDefault();
        Settings.SELECT_BETWEEN.resetToDefault();
        Settings.SELECTION_SCREENSHOT.resetToDefault();
        Settings.SELECTION_REDACTION.resetToDefault();
        Settings.SELECT_ALL.resetToDefault();
        Settings.SELECTION_HIDE.resetToDefault();
        Settings.ALSO_DELETE_CHECKED.resetToDefault();
        HookStatus.clear();
    }

    /**
     * A switch is a family's, or the settings entry's own (the release check), and never both: a
     * switch in neither list goes unmentioned by the screen and the tests that hold Pause to it.
     */
    @Test
    public void outsideTranslateHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.OUTSIDE_TRANSLATE;
        assertEquals("Translate with an outside service", family.patchName);
        assertEquals(Arrays.asList(Settings.OUTSIDE_TRANSLATE, Settings.TRANSLATE_MARK, Settings.TRANSLATE_TYPED), family.switches);
        assertTrue("a translation says it's one unless the note is switched off", Settings.TRANSLATE_MARK.defaultValue);
        assertFalse(Settings.TRANSLATE_MARK.rebootApp);
        assertFalse(Settings.OUTSIDE_TRANSLATE.defaultValue);
        assertFalse(Settings.OUTSIDE_TRANSLATE.rebootApp);
        assertFalse(Settings.TRANSLATE_TYPED.defaultValue);
        assertFalse(Settings.TRANSLATE_TYPED.rebootApp);
        assertEquals("", Settings.TRANSLATE_TYPED_TARGET.defaultValue);
        assertEquals(EnumSet.of(PatchFamily.Capability.TRANSLATE_TYPED), family.expectedCapabilities());
        assertOnItsPage(family);
    }

    @Test
    public void hideChannelBarButtonsAndSendAsHaveTheirOwnOffByDefaultSwitches() {
        PatchFamily bar = PatchFamily.HIDE_CHANNEL_BUTTONS;
        assertEquals("Hide channel bar buttons", bar.patchName);
        assertEquals("hideChannelButtons", bar.statusMethod);
        assertEquals(Arrays.asList(Settings.HIDE_CHANNEL_BUTTONS, Settings.HIDE_CHANNEL_MUTE, Settings.HIDE_CHANNEL_SHARE,
                Settings.CLASSIC_CHANNEL_BAR), bar.switches);
        assertEquals(EnumSet.of(PatchFamily.Capability.HIDE_CHANNEL_MUTE, PatchFamily.Capability.HIDE_CHANNEL_SHARE,
                PatchFamily.Capability.CLASSIC_CHANNEL_BAR), bar.expectedCapabilities());
        assertEquals("hideChannelMute", PatchFamily.Capability.HIDE_CHANNEL_MUTE.statusMethod);
        assertEquals("hideChannelShare", PatchFamily.Capability.HIDE_CHANNEL_SHARE.statusMethod);
        assertEquals("classicChannelBar", PatchFamily.Capability.CLASSIC_CHANNEL_BAR.statusMethod);
        PatchFamily sendAs = PatchFamily.HIDE_SEND_AS;
        assertEquals("Hide Send as button", sendAs.patchName);
        assertEquals("hideSendAs", sendAs.statusMethod);
        assertEquals(Arrays.asList(Settings.HIDE_SEND_AS, Settings.HIDE_GIFT_BUTTON, Settings.HIDE_COMMANDS_BUTTON,
                Settings.HIDE_SILENT_BELL, Settings.HIDE_AI_BUTTONS), sendAs.switches);
        for (app.hushtelegram.extension.shared.settings.BooleanSetting button : sendAs.switches) {
            assertFalse(button.key, button.defaultValue);
            assertFalse(button.key, button.rebootApp);
        }
        for (PatchFamily family : Arrays.asList(bar, sendAs)) {
            assertFalse(family.switches.get(0).defaultValue);
            // Both take effect the next time a chat updates its bar or message box, without a restart.
            assertFalse(family.switches.get(0).rebootApp);
            assertOnItsPage(family);
            assertEquals(PatchFamily.Page.LOOK, PatchFamily.Page.of(family));
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.MESSAGE_BAR_BUTTONS, PatchFamily.Capability.AI_BUTTONS), sendAs.expectedCapabilities());
        assertEquals("aiButtons", PatchFamily.Capability.AI_BUTTONS.statusMethod);
        assertTrue(PatchFamily.Capability.AI_BUTTONS.rowOnly);
        assertEquals("messageBarButtons", PatchFamily.Capability.MESSAGE_BAR_BUTTONS.statusMethod);
        assertTrue(PatchFamily.Capability.MESSAGE_BAR_BUTTONS.rowOnly);
        // The Mute switch is off by default too and applies the next time a channel is opened.
        assertFalse(Settings.HIDE_CHANNEL_MUTE.defaultValue);
        assertFalse(Settings.HIDE_CHANNEL_MUTE.rebootApp);
        // So is the share button switch, which a chat applies the next time it's opened.
        assertFalse(Settings.HIDE_CHANNEL_SHARE.defaultValue);
        assertFalse(Settings.HIDE_CHANNEL_SHARE.rebootApp);
        // So is Classic channel bottom bar, which a channel applies the next time it's opened.
        assertFalse(Settings.CLASSIC_CHANNEL_BAR.defaultValue);
        assertFalse(Settings.CLASSIC_CHANNEL_BAR.rebootApp);
    }

    @Test
    public void hidePremiumHasAnOffByDefaultEmojiStatusSwitchThatAChatAppliesWhenOpened() {
        PatchFamily family = PatchFamily.HIDE_COMMERCE;
        assertEquals("hideCommerce", family.statusMethod);
        assertEquals(Arrays.asList(Settings.HIDE_COMMERCE, Settings.HIDE_EMOJI_STATUS,
                Settings.MOVING_EMOJI_STATUS), family.switches);
        assertTrue(family.expectedCapabilities().contains(PatchFamily.Capability.COMMERCE_EMOJI_STATUS));
        assertEquals("commerceEmojiStatus", PatchFamily.Capability.COMMERCE_EMOJI_STATUS.statusMethod);
        // Off by default, so the patch's own description stays true, and no restart: names redraw.
        assertFalse(Settings.HIDE_EMOJI_STATUS.defaultValue);
        assertFalse(Settings.HIDE_EMOJI_STATUS.rebootApp);
        assertOnItsPage(family);
    }

    @Test
    public void hidePremiumHasAnOffByDefaultMovingEmojiStatusSwitchThatWaitsForARestart() {
        PatchFamily family = PatchFamily.HIDE_COMMERCE;
        assertEquals(family.switches.indexOf(Settings.HIDE_EMOJI_STATUS) + 1, family.switches.indexOf(Settings.MOVING_EMOJI_STATUS));
        assertTrue(family.expectedCapabilities().contains(PatchFamily.Capability.COMMERCE_MOVING_EMOJI_STATUS));
        assertEquals("commerceMovingEmojiStatus", PatchFamily.Capability.COMMERCE_MOVING_EMOJI_STATUS.statusMethod);
        // Off by default, since it costs battery. Telegram keeps each status's drawable for the
        // whole run and sets its play count once, so a change shows after a restart.
        assertFalse(Settings.MOVING_EMOJI_STATUS.defaultValue);
        assertTrue(Settings.MOVING_EMOJI_STATUS.rebootApp);
    }

    @Test
    public void ghostModeIsAnOffByDefaultPartOfDisableAnalyticsWithBothItsPartsReadyForWhenItIsOn() {
        PatchFamily family = PatchFamily.DISABLE_ANALYTICS;
        assertEquals(Arrays.asList(Settings.DISABLE_ANALYTICS, Settings.GHOST_MODE, Settings.GHOST_READS,
                Settings.GHOST_STORIES, Settings.GHOST_TYPING, Settings.GHOST_ONLINE, Settings.GHOST_BUTTON,
                Settings.GHOST_READ_AFTER_SEND, Settings.GHOST_READS_BUTTON, Settings.GHOST_CHATS, Settings.FAKE_TYPING,
                Settings.RECEIVE_ONLY, Settings.POWER_OFF_ACCOUNTS, Settings.INSTANT_LOCK, Settings.QUIET_SIGN_UP,
                Settings.DURESS_WIPE, Settings.CLEAN_SENT_PHOTOS, Settings.DECOY_ACCOUNTS), family.switches);
        assertFalse(Settings.GHOST_MODE.defaultValue);
        // Each part does nothing until Ghost mode is on, so turning that on alone covers both.
        assertTrue(Settings.GHOST_READS.defaultValue);
        assertTrue(Settings.GHOST_STORIES.defaultValue);
        // Typing and online status change what people see of you, so they start off even under Ghost mode.
        assertFalse(Settings.GHOST_TYPING.defaultValue);
        assertFalse(Settings.GHOST_ONLINE.defaultValue);
        // Every request asks the switches as it goes out, so none needs a restart.
        assertFalse(Settings.GHOST_MODE.rebootApp);
        assertFalse(Settings.GHOST_READS.rebootApp);
        assertFalse(Settings.GHOST_STORIES.rebootApp);
        assertFalse(Settings.GHOST_TYPING.rebootApp);
        assertFalse(Settings.GHOST_ONLINE.rebootApp);
        assertEquals("hushtelegram_ghost_mode", Settings.GHOST_MODE.key);
        assertEquals("hushtelegram_ghost_read_receipts", Settings.GHOST_READS.key);
        assertEquals("hushtelegram_ghost_stories", Settings.GHOST_STORIES.key);
        assertEquals("hushtelegram_ghost_typing", Settings.GHOST_TYPING.key);
        assertEquals("hushtelegram_ghost_online", Settings.GHOST_ONLINE.key);
        // The chat list's ghost button starts off and follows its switch without a restart.
        assertFalse(Settings.GHOST_BUTTON.defaultValue);
        assertFalse(Settings.GHOST_BUTTON.rebootApp);
        assertEquals("hushtelegram_ghost_button", Settings.GHOST_BUTTON.key);
        // Letting held reads out is the person's call, so both ways start off and need no restart.
        assertFalse(Settings.GHOST_READ_AFTER_SEND.defaultValue);
        assertFalse(Settings.GHOST_READ_AFTER_SEND.rebootApp);
        assertEquals("hushtelegram_ghost_read_after_send", Settings.GHOST_READ_AFTER_SEND.key);
        assertFalse(Settings.GHOST_READS_BUTTON.defaultValue);
        assertFalse(Settings.GHOST_READS_BUTTON.rebootApp);
        assertEquals("hushtelegram_ghost_reads_button", Settings.GHOST_READS_BUTTON.key);
        // Exceptions do nothing until chats are picked, and each request reads the list as it goes.
        assertFalse(Settings.GHOST_CHATS.defaultValue);
        assertFalse(Settings.GHOST_CHATS.rebootApp);
        assertEquals("hushtelegram_ghost_chats", Settings.GHOST_CHATS.key);
        // Fake typing only adds a menu item, which follows the switch on the next selection.
        assertFalse(Settings.FAKE_TYPING.defaultValue);
        assertFalse(Settings.FAKE_TYPING.rebootApp);
        assertEquals("hushtelegram_fake_typing", Settings.FAKE_TYPING.key);
        assertTrue(family.expectedCapabilities().contains(PatchFamily.Capability.GHOST_MODE));
        assertEquals("ghostMode", PatchFamily.Capability.GHOST_MODE.statusMethod);
        assertEquals("read receipts and story views", PatchFamily.Capability.GHOST_MODE.label);
        // Usage reports stay stopped without it, so a build that can't take it keeps the usual description.
        assertTrue(PatchFamily.Capability.GHOST_MODE.rowOnly);
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.PRIVACY, PatchFamily.Page.of(family));
    }

    @Test
    public void hideRecommendationsHasAnOffByDefaultTrendingPacksSwitchThatAChatAppliesWhenOpened() {
        PatchFamily family = PatchFamily.HIDE_RECOMMENDATIONS;
        assertEquals("hideRecommendations", family.statusMethod);
        assertEquals(Arrays.asList(Settings.HIDE_RECOMMENDATIONS, Settings.HIDE_KEYBOARD_FEATURED), family.switches);
        assertTrue(family.expectedCapabilities().contains(PatchFamily.Capability.KEYBOARD_FEATURED));
        assertEquals("keyboardFeatured", PatchFamily.Capability.KEYBOARD_FEATURED.statusMethod);
        // Off by default, so the keyboards stay stock, and no restart: a keyboard copies the list when a chat opens.
        assertFalse(Settings.HIDE_KEYBOARD_FEATURED.defaultValue);
        assertFalse(Settings.HIDE_KEYBOARD_FEATURED.rebootApp);
        assertOnItsPage(family);
    }

    @Test
    public void hideContactsTabHasItsOwnOffByDefaultSwitchThatAppliesAfterARestart() {
        PatchFamily family = PatchFamily.HIDE_CONTACTS_TAB;
        assertEquals("Hide Contacts tab", family.patchName);
        assertEquals("hideContactsTab", family.statusMethod);
        // The compact bar and the side menu start off too and work with or without the first.
        assertEquals(Arrays.asList(Settings.HIDE_CONTACTS_TAB, Settings.HIDE_NEWS_TAB, Settings.COMPACT_TAB_BAR, Settings.SIDE_MENU,
                Settings.HIDE_NEW_MESSAGE, Settings.BAR_OUTLINE, Settings.HIDE_DOWNLOADS_BUTTON,
                Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON, Settings.KEEP_SEARCH_FIELD), family.switches);
        for (BooleanSetting setting : family.switches) assertFalse(setting.key, setting.defaultValue);
        // Telegram builds the bar with the main screen, so a change to it shows after a restart.
        assertTrue(Settings.HIDE_CONTACTS_TAB.rebootApp);
        assertTrue(Settings.HIDE_NEWS_TAB.rebootApp);
        assertTrue(Settings.COMPACT_TAB_BAR.rebootApp);
        // Each swipe reads the side menu's switch, so it needs none.
        assertFalse(Settings.SIDE_MENU.rebootApp);
        // The pencil button is set up when the chat list is built, so hiding it needs one too.
        assertTrue(Settings.HIDE_NEW_MESSAGE.rebootApp);
        // The bar's glass reads its outline when the main screen is built, so it needs one as well.
        assertTrue(Settings.BAR_OUTLINE.rebootApp);
        // The chat list works out the Downloads button again each time it comes back, so no restart.
        assertFalse(Settings.HIDE_DOWNLOADS_BUTTON.rebootApp);
        assertFalse(Settings.ALWAYS_SHOW_DOWNLOADS_BUTTON.rebootApp);
        // The settings closing has the chat list move its top bar again, so the search field needs none either.
        assertFalse(Settings.KEEP_SEARCH_FIELD.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.HIDE_NEWS_TAB, PatchFamily.Capability.COMPACT_TAB_BAR,
                PatchFamily.Capability.SIDE_MENU, PatchFamily.Capability.HIDE_NEW_MESSAGE,
                PatchFamily.Capability.BAR_OUTLINE, PatchFamily.Capability.HIDE_DOWNLOADS_BUTTON,
                PatchFamily.Capability.ALWAYS_SHOW_DOWNLOADS_BUTTON, PatchFamily.Capability.KEEP_SEARCH_FIELD),
                family.expectedCapabilities());
        assertOnItsPage(family);
        // The bar sits under the chat list, beside its folder switches.
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
    }

    @Test
    public void holidayLookCarriesTheTitleEmojiAndTheOwnTitleBesideItsSwitches() {
        PatchFamily family = PatchFamily.HOLIDAY_LOOK;
        assertEquals("Holiday look all year", family.patchName);
        assertEquals("holidayLook", family.statusMethod);
        // The emoji and the title's text are text, not switches: Pause reaches them through their own
        // empty paused values. The own title and Centered titles have switches of their own, off by default.
        assertEquals(Arrays.asList(Settings.HOLIDAY_LOOK, Settings.CHAT_LIST_TITLE, Settings.CENTERED_TITLES), family.switches);
        assertEquals(EnumSet.of(PatchFamily.Capability.TITLE_EMOJI, PatchFamily.Capability.CHAT_LIST_TITLE,
                        PatchFamily.Capability.CHAT_LIST_BANNER, PatchFamily.Capability.CENTERED_TITLES),
                family.expectedCapabilities());
        assertEquals("centeredTitles", PatchFamily.Capability.CENTERED_TITLES.statusMethod);
        assertEquals(Boolean.FALSE, Settings.CENTERED_TITLES.defaultValue);
        // The top bar lays its title out when a screen opens, so the switch shows after a restart.
        assertTrue(Settings.CENTERED_TITLES.rebootApp);
        assertEquals("titleEmoji", PatchFamily.Capability.TITLE_EMOJI.statusMethod);
        assertEquals("chatListTitle", PatchFamily.Capability.CHAT_LIST_TITLE.statusMethod);
        // The chat list banner (#86) is a choice, not a switch: empty is Telegram's own bar, and it shows at once.
        assertEquals("chatListBanner", PatchFamily.Capability.CHAT_LIST_BANNER.statusMethod);
        assertEquals("", Settings.CHAT_LIST_BANNER.defaultValue);
        assertFalse(Settings.CHAT_LIST_BANNER.rebootApp);
        assertEquals("", Settings.TITLE_EMOJI.defaultValue);
        assertEquals(Boolean.FALSE, Settings.CHAT_LIST_TITLE.defaultValue);
        assertEquals("", Settings.CHAT_LIST_TITLE_TEXT.defaultValue);
        // The chat list builds its title once, so new text shows after a restart.
        assertTrue(Settings.TITLE_EMOJI.rebootApp);
        assertTrue(Settings.CHAT_LIST_TITLE.rebootApp);
        assertTrue(Settings.CHAT_LIST_TITLE_TEXT.rebootApp);
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.LOOK, PatchFamily.Page.of(family));
    }

    @Test
    public void askBeforeSendingHasTwelveOwnOffByDefaultSwitchesThatApplyAtOnce() {
        PatchFamily family = PatchFamily.ASK_BEFORE_STICKER;
        assertEquals("Ask before sending a sticker", family.patchName);
        assertEquals(Arrays.asList(Settings.ASK_BEFORE_STICKER, Settings.ASK_BEFORE_GIF, Settings.ASK_BEFORE_VOICE_VIDEO,
                Settings.ASK_BEFORE_ROUND_VIDEO, Settings.ASK_BEFORE_MESSAGE, Settings.ASK_BEFORE_CALL, Settings.ASK_BEFORE_JOIN,
                Settings.HIDE_RECORD_BUTTON, Settings.RECORD_VOICE_ONLY, Settings.RECORD_ROUND_ONLY, Settings.SEND_SILENTLY,
                Settings.ASK_BEFORE_COMMAND), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        // The typed message's, the tapped command's and the join's questions, the record button switches and the silent send each back only their own row.
        assertEquals(EnumSet.of(PatchFamily.Capability.ASK_TEXT, PatchFamily.Capability.ASK_JOIN, PatchFamily.Capability.HIDE_RECORD,
                PatchFamily.Capability.VOICE_ONLY, PatchFamily.Capability.ROUND_ONLY, PatchFamily.Capability.SEND_SILENTLY,
                PatchFamily.Capability.ASK_COMMAND), family.expectedCapabilities());
        assertEquals("askBeforeText", PatchFamily.Capability.ASK_TEXT.statusMethod);
        assertEquals("askBeforeJoin", PatchFamily.Capability.ASK_JOIN.statusMethod);
        assertEquals("hideRecordButton", PatchFamily.Capability.HIDE_RECORD.statusMethod);
        assertEquals("recordVoiceOnly", PatchFamily.Capability.VOICE_ONLY.statusMethod);
        assertEquals("recordRoundOnly", PatchFamily.Capability.ROUND_ONLY.statusMethod);
        assertEquals("sendSilently", PatchFamily.Capability.SEND_SILENTLY.statusMethod);
        assertEquals("askBeforeCommand", PatchFamily.Capability.ASK_COMMAND.statusMethod);
        assertTrue(PatchFamily.Capability.ASK_TEXT.rowOnly);
        assertTrue(PatchFamily.Capability.ASK_JOIN.rowOnly);
        assertTrue(PatchFamily.Capability.HIDE_RECORD.rowOnly);
        assertTrue(PatchFamily.Capability.VOICE_ONLY.rowOnly);
        assertTrue(PatchFamily.Capability.ROUND_ONLY.rowOnly);
        assertTrue(PatchFamily.Capability.SEND_SILENTLY.rowOnly);
        assertTrue(PatchFamily.Capability.ASK_COMMAND.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void aVoiceMessageQuestionTurnedOnBeforeTheSplitAsksAboutRoundVideosTooOnce() {
        try {
            Setting.preferences.removeKey(Settings.ROUND_VIDEO_CARRIED);
            Settings.ASK_BEFORE_VOICE_VIDEO.save(true);
            Settings.carryRoundVideo();
            assertTrue("the one switch used to ask about both", Settings.ASK_BEFORE_ROUND_VIDEO.get());
            assertTrue(Setting.preferences.getBoolean(Settings.ROUND_VIDEO_CARRIED, false));
            // Turned off afterwards, it stays off: the carry runs once.
            Settings.ASK_BEFORE_ROUND_VIDEO.save(false);
            Settings.carryRoundVideo();
            assertFalse(Settings.ASK_BEFORE_ROUND_VIDEO.get());

            // With the voice question off nothing turns on, and the carry is done all the same.
            Setting.preferences.removeKey(Settings.ROUND_VIDEO_CARRIED);
            Settings.ASK_BEFORE_VOICE_VIDEO.save(false);
            Settings.carryRoundVideo();
            assertFalse(Settings.ASK_BEFORE_ROUND_VIDEO.get());
            assertTrue(Setting.preferences.getBoolean(Settings.ROUND_VIDEO_CARRIED, false));
            Settings.ASK_BEFORE_VOICE_VIDEO.save(true);
            Settings.carryRoundVideo();
            assertFalse("turned on later, the voice question stays its own", Settings.ASK_BEFORE_ROUND_VIDEO.get());
        } finally {
            Setting.preferences.removeKey(Settings.ROUND_VIDEO_CARRIED);
            Settings.ASK_BEFORE_VOICE_VIDEO.resetToDefault();
            Settings.ASK_BEFORE_ROUND_VIDEO.resetToDefault();
        }
    }

    @Test
    public void keepDeletedMessagesHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.KEEP_DELETED_MESSAGES;
        assertEquals("Keep deleted messages", family.patchName);
        // The second switch, the red label, starts off too and shows at the next measuring. The third, the
        // fade, starts off and shows at the next layout. Your own messages and leaving bots out start off and
        // count from the next deletion on. The edit history starts off and keeps
        // from the next edit on. Timed media starts off and holds the next timed media you open. Secret chat
        // timers start off and keep what's due from the next timer on. Chats you're removed from start off and
        // are kept from the next removal on.
        assertEquals(Arrays.asList(Settings.KEEP_DELETED_MESSAGES, Settings.RED_DELETED_LABEL, Settings.FADE_DELETED, Settings.KEEP_OWN_DELETED,
                Settings.KEEP_DELETED_SKIP_BOTS, Settings.KEEP_EDIT_HISTORY, Settings.KEEP_TIMED_MEDIA, Settings.KEEP_TIMED_OPENED, Settings.KEEP_SECRET_TIMED, Settings.KEEP_REMOVED_CHATS), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.RED_DELETED_LABEL, PatchFamily.Capability.FADE_DELETED,
                PatchFamily.Capability.EDITED_MARK, PatchFamily.Capability.SKIP_BOTS, PatchFamily.Capability.EDIT_HISTORY,
                PatchFamily.Capability.EDIT_BAR, PatchFamily.Capability.TIMED_MEDIA, PatchFamily.Capability.SECRET_TIMED, PatchFamily.Capability.SECRET_DELETES,
                PatchFamily.Capability.SECRET_HISTORY, PatchFamily.Capability.SECRET_CLEARED, PatchFamily.Capability.REMOVED_CHATS),
                family.expectedCapabilities());
        assertEquals("redDeletedLabel", PatchFamily.Capability.RED_DELETED_LABEL.statusMethod);
        assertEquals("fadeKept", PatchFamily.Capability.FADE_DELETED.statusMethod);
        assertEquals("editedMark", PatchFamily.Capability.EDITED_MARK.statusMethod);
        assertEquals("keepDeletedSkipBots", PatchFamily.Capability.SKIP_BOTS.statusMethod);
        assertEquals("keepEditHistory", PatchFamily.Capability.EDIT_HISTORY.statusMethod);
        assertEquals("editHistoryBar", PatchFamily.Capability.EDIT_BAR.statusMethod);
        assertEquals("keepTimedMedia", PatchFamily.Capability.TIMED_MEDIA.statusMethod);
        assertEquals("keepSecretTimed", PatchFamily.Capability.SECRET_TIMED.statusMethod);
        assertEquals("keepSecretDeletes", PatchFamily.Capability.SECRET_DELETES.statusMethod);
        assertEquals("keepSecretHistory", PatchFamily.Capability.SECRET_HISTORY.statusMethod);
        assertEquals("keepSecretCleared", PatchFamily.Capability.SECRET_CLEARED.statusMethod);
        assertEquals("keepRemovedChats", PatchFamily.Capability.REMOVED_CHATS.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void messageMenuHasFourOwnOffByDefaultSwitchesThatApplyAtOnce() {
        PatchFamily family = PatchFamily.MESSAGE_MENU_REPEAT;
        assertEquals("Add Repeat to the message menu", family.patchName);
        assertEquals(Arrays.asList(Settings.MESSAGE_MENU_REPEAT, Settings.MESSAGE_MENU_COPY_PHOTO, Settings.MESSAGE_MENU_DETAILS,
                Settings.MESSAGE_MENU_QUICK_FORWARD, Settings.MESSAGE_MENU_COPY_PROTECTED, Settings.MESSAGE_MENU_SAVE_PROTECTED, Settings.MESSAGE_MENU_FORWARD_COPY, Settings.MESSAGE_MENU_FAST_FORWARD, Settings.MESSAGE_MENU_FORWARD_SAVED, Settings.MESSAGE_MENU_SAVE_COVER, Settings.MESSAGE_MENU_SAVE_ART, Settings.MESSAGE_MENU_CLEAR_CACHE, Settings.MESSAGE_MENU_HIDE, Settings.MESSAGE_MENU_PLAIN_FORWARD, Settings.MESSAGE_MENU_DELETE_FOR_THEM, Settings.MESSAGE_MENU_BOOKMARKS, Settings.MESSAGE_MENU_REMIND, Settings.MESSAGE_MENU_HISTORY, Settings.MESSAGE_MENU_EDIT_COPY, Settings.MESSAGE_MENU_READ_AS_TEXT, Settings.READ_AS_TEXT_SERVICE, Settings.ALLOW_SCREENSHOTS, Settings.SECRET_CHAT_SCREENSHOTS, Settings.TIMED_MEDIA_SCREENSHOTS, Settings.SELECT_BETWEEN, Settings.SELECTION_SCREENSHOT, Settings.SELECTION_REDACTION, Settings.SELECT_ALL, Settings.SELECTION_HIDE, Settings.ALSO_DELETE_CHECKED, Settings.LINK_PREVIEW_PHOTO, Settings.VIEW_JSON, Settings.MESSAGE_MENU_ASSISTANT, Settings.MESSAGE_MENU_ASSISTANT_FILES, Settings.MESSAGE_MENU_ASSISTANT_UNREAD, Settings.MESSAGE_COMBINE, Settings.HIDE_PICKED, Settings.MESSAGE_MENU_ADD_FILTER, Settings.MESSAGE_MENU_RELOAD, Settings.MESSAGE_MENU_VIEW_THREAD, Settings.CHAT_SEARCH_BUTTON, Settings.CHAT_MEDIA_BUTTON, Settings.MESSAGE_MENU_GROUP), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.COPY_SELECTION,
                PatchFamily.Capability.SCREENSHOTS, PatchFamily.Capability.TIMED_SCREENSHOTS, PatchFamily.Capability.SELECT_BETWEEN, PatchFamily.Capability.SELECTION_SCREENSHOT, PatchFamily.Capability.SELECTION_REDACTION, PatchFamily.Capability.SELECT_ALL,
                PatchFamily.Capability.SHARED_MEDIA_SELECT_ALL,
                PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.SELECTION_HIDE, PatchFamily.Capability.ALSO_DELETE_CHECKED, PatchFamily.Capability.BOOKMARKS, PatchFamily.Capability.REMIND_ME, PatchFamily.Capability.MESSAGE_HISTORY,
                PatchFamily.Capability.PHOTO_EDIT, PatchFamily.Capability.READ_AS_TEXT, PatchFamily.Capability.LINK_PREVIEW_PHOTO, PatchFamily.Capability.VIEW_JSON, PatchFamily.Capability.RELOAD_MESSAGE, PatchFamily.Capability.ASSISTANT, PatchFamily.Capability.ASSISTANT_UNREAD, PatchFamily.Capability.MESSAGE_COMBINE,
                PatchFamily.Capability.VIEW_THREAD, PatchFamily.Capability.CHAT_BUTTONS, PatchFamily.Capability.MENU_GROUP),
                family.expectedCapabilities());
        assertEquals("viewThread", PatchFamily.Capability.VIEW_THREAD.statusMethod);
        assertEquals("chatButtons", PatchFamily.Capability.CHAT_BUTTONS.statusMethod);
        assertEquals("messageMenuGroup", PatchFamily.Capability.MENU_GROUP.statusMethod);
        assertEquals("timedScreenshots", PatchFamily.Capability.TIMED_SCREENSHOTS.statusMethod);
        assertEquals("hideForMe", PatchFamily.Capability.HIDE_FOR_ME.statusMethod);
        assertEquals("bookmarks", PatchFamily.Capability.BOOKMARKS.statusMethod);
        assertEquals("remindMe", PatchFamily.Capability.REMIND_ME.statusMethod);
        assertEquals("messageHistory", PatchFamily.Capability.MESSAGE_HISTORY.statusMethod);
        assertEquals("photoEdit", PatchFamily.Capability.PHOTO_EDIT.statusMethod);
        assertEquals("readAsText", PatchFamily.Capability.READ_AS_TEXT.statusMethod);
        assertEquals("linkPreviewPhoto", PatchFamily.Capability.LINK_PREVIEW_PHOTO.statusMethod);
        assertEquals("viewJson", PatchFamily.Capability.VIEW_JSON.statusMethod);
        assertEquals("reloadMessage", PatchFamily.Capability.RELOAD_MESSAGE.statusMethod);
        assertEquals("assistant", PatchFamily.Capability.ASSISTANT.statusMethod);
        assertEquals("assistantUnread", PatchFamily.Capability.ASSISTANT_UNREAD.statusMethod);
        assertEquals("messageCombine", PatchFamily.Capability.MESSAGE_COMBINE.statusMethod);
        assertEquals("alsoDeleteChecked", PatchFamily.Capability.ALSO_DELETE_CHECKED.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void hideFeaturesAndInviteHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_FEATURES_AND_INVITE;
        assertEquals("Hide Telegram Features and Invite Friends", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_FEATURES_AND_INVITE), family.switches);
        assertFalse(Settings.HIDE_FEATURES_AND_INVITE.defaultValue);
        assertFalse(Settings.HIDE_FEATURES_AND_INVITE.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void hideBlockedInGroupsHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_BLOCKED_IN_GROUPS;
        assertEquals("Hide blocked users in groups", family.patchName);
        assertEquals(Arrays.asList(Settings.HIDE_BLOCKED_IN_GROUPS, Settings.IGNORE_LIST, Settings.HIDE_BLOCKED_REPLIES,
                Settings.UNBLOCK_ALL), family.switches);
        assertFalse(Settings.UNBLOCK_ALL.defaultValue);
        assertFalse(Settings.UNBLOCK_ALL.rebootApp);
        assertFalse(Settings.HIDE_BLOCKED_REPLIES.defaultValue);
        assertFalse(Settings.HIDE_BLOCKED_REPLIES.rebootApp);
        assertFalse(Settings.IGNORE_LIST.defaultValue);
        assertFalse(Settings.IGNORE_LIST.rebootApp);
        assertFalse(Settings.HIDE_BLOCKED_IN_GROUPS.defaultValue);
        assertFalse(Settings.HIDE_BLOCKED_IN_GROUPS.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.HIDDEN_REPLIES, PatchFamily.Capability.UNBLOCK_ALL), family.expectedCapabilities());
        assertEquals("unblockAll", PatchFamily.Capability.UNBLOCK_ALL.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void hideByKeywordHasItsOwnOffByDefaultSwitchAndTwoEmptyLists() {
        PatchFamily family = PatchFamily.HIDE_BY_KEYWORD;
        assertEquals("Hide messages by keyword", family.patchName);
        assertEquals("hideByKeyword", family.statusMethod);
        // The lists aren't switches: Pause turns the switch off and leaves what was written.
        assertEquals(Collections.singletonList(Settings.HIDE_BY_KEYWORD), family.switches);
        assertFalse(Settings.HIDE_BY_KEYWORD.defaultValue);
        assertFalse(Settings.HIDE_BY_KEYWORD.rebootApp);
        assertEquals("", Settings.MESSAGE_FILTERS_GROUPS.defaultValue);
        assertEquals("", Settings.MESSAGE_FILTERS_CHANNELS.defaultValue);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.CONVERSATIONS, PatchFamily.Page.of(family));
    }

    @Test
    public void ignoreMutedMentionsHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.IGNORE_MUTED_MENTIONS;
        assertEquals("Ignore mentions in muted chats", family.patchName);
        assertEquals(Collections.singletonList(Settings.IGNORE_MUTED_MENTIONS), family.switches);
        assertFalse(Settings.IGNORE_MUTED_MENTIONS.defaultValue);
        assertFalse(Settings.IGNORE_MUTED_MENTIONS.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void hideStickerTimeHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_STICKER_TIME;
        assertEquals("Hide time on stickers", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_STICKER_TIME), family.switches);
        assertFalse(Settings.HIDE_STICKER_TIME.defaultValue);
        assertFalse(Settings.HIDE_STICKER_TIME.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void changeStickerSizeHasItsOwnOffByDefaultSwitchAndASizeOfThreeQuarters() {
        PatchFamily family = PatchFamily.CHANGE_STICKER_SIZE;
        assertEquals("Change sticker size", family.patchName);
        assertEquals(Arrays.asList(Settings.CHANGE_STICKER_SIZE, Settings.KEEP_STICKER_CACHE), family.switches);
        assertFalse(Settings.CHANGE_STICKER_SIZE.defaultValue);
        assertFalse(Settings.CHANGE_STICKER_SIZE.rebootApp);
        assertFalse(Settings.KEEP_STICKER_CACHE.defaultValue);
        assertFalse(Settings.KEEP_STICKER_CACHE.rebootApp);
        assertEquals(75, (int) Settings.STICKER_SIZE.defaultValue);
        assertEquals(50, Settings.STICKER_SIZE.minimum());
        assertEquals(150, Settings.STICKER_SIZE.maximum());
        assertEquals(72, (int) Settings.STICKER_PANEL_SIZE.defaultValue);
        assertEquals(72, Settings.STICKER_PANEL_SIZE.minimum());
        assertEquals(120, Settings.STICKER_PANEL_SIZE.maximum());
        // Recent stickers to keep starts at Telegram's 20 (#141).
        assertEquals(20, (int) Settings.RECENT_STICKERS.defaultValue);
        assertEquals(20, Settings.RECENT_STICKERS.minimum());
        assertEquals(200, Settings.RECENT_STICKERS.maximum());
        // Cache size limit starts with Telegram's own slider in charge (#166).
        assertEquals(0, (int) Settings.CACHE_SIZE_LIMIT.defaultValue);
        assertEquals(0, Settings.CACHE_SIZE_LIMIT.minimum());
        assertEquals(Integer.MAX_VALUE, Settings.CACHE_SIZE_LIMIT.maximum());
        assertEquals(EnumSet.of(PatchFamily.Capability.KEEP_STICKER_CACHE, PatchFamily.Capability.STICKER_PANEL_SIZE,
                        PatchFamily.Capability.RECENT_STICKERS, PatchFamily.Capability.CACHE_SIZE_LIMIT),
                family.expectedCapabilities());
        assertEquals("cacheSizeLimit", PatchFamily.Capability.CACHE_SIZE_LIMIT.statusMethod);
        assertTrue(PatchFamily.Capability.CACHE_SIZE_LIMIT.rowOnly);
        assertEquals("stickerPanelSize", PatchFamily.Capability.STICKER_PANEL_SIZE.statusMethod);
        assertTrue(PatchFamily.Capability.STICKER_PANEL_SIZE.rowOnly);
        assertEquals("recentStickers", PatchFamily.Capability.RECENT_STICKERS.statusMethod);
        assertTrue(PatchFamily.Capability.RECENT_STICKERS.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void hideGalleryCameraTileHasItsOwnOffByDefaultSwitch() {
        PatchFamily family = PatchFamily.HIDE_GALLERY_CAMERA_TILE;
        assertEquals("Hide gallery camera tile", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_GALLERY_CAMERA_TILE), family.switches);
        assertFalse(Settings.HIDE_GALLERY_CAMERA_TILE.defaultValue);
        assertFalse(Settings.HIDE_GALLERY_CAMERA_TILE.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void cropGuardHasItsOwnOnByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.CROP_GUARD;
        assertEquals("Never send an uncropped photo", family.patchName);
        assertEquals("cropGuard", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.CROP_GUARD), family.switches);
        assertTrue(Settings.CROP_GUARD.defaultValue);
        assertFalse(Settings.CROP_GUARD.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void captionOrderHasItsOwnOnByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.CAPTION_ORDER;
        assertEquals("Keep captions with their photos", family.patchName);
        assertEquals("captionOrder", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.CAPTION_ORDER), family.switches);
        assertTrue(Settings.CAPTION_ORDER.defaultValue);
        assertFalse(Settings.CAPTION_ORDER.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void proxyMenuHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.PROXY_MENU;
        assertEquals("Proxy in the chat list menu", family.patchName);
        assertEquals("proxyMenu", family.statusMethod);
        assertEquals(Arrays.asList(Settings.PROXY_MENU, Settings.DND_MENU), family.switches);
        assertFalse(Settings.PROXY_MENU.defaultValue);
        assertFalse(Settings.PROXY_MENU.rebootApp);
        // Do Not Disturb's switch starts off and applies at once; the item comes from its own capability.
        assertFalse(Settings.DND_MENU.defaultValue);
        assertFalse(Settings.DND_MENU.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.DO_NOT_DISTURB), family.expectedCapabilities());
        assertEquals("doNotDisturb", PatchFamily.Capability.DO_NOT_DISTURB.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void freeProxiesStartsOffButTheSignInButtonStartsOnAndBothApplyAtOnce() {
        PatchFamily family = PatchFamily.FREE_PROXIES;
        assertEquals("Free proxies", family.patchName);
        assertEquals("freeProxies", family.statusMethod);
        assertEquals(Arrays.asList(Settings.FREE_PROXIES, Settings.SIGN_IN_PROXY, Settings.V2RAY_PROXIES, Settings.VPN_PROXY_OFF,
                Settings.PROXY_CHECK_ALL), family.switches);
        // Turning the proxy off for a VPN and the Check all now button are new behavior, so both start off.
        assertFalse(Settings.VPN_PROXY_OFF.defaultValue);
        assertFalse(Settings.PROXY_CHECK_ALL.defaultValue);
        assertFalse(Settings.VPN_PROXY_OFF.rebootApp);
        assertFalse(Settings.PROXY_CHECK_ALL.rebootApp);
        // Going online through strangers' proxies is the person's choice; the button only offers it.
        assertFalse(Settings.FREE_PROXIES.defaultValue);
        assertTrue(Settings.SIGN_IN_PROXY.defaultValue);
        // Running a proxy inside Telegram and going through servers from links is the person's choice too.
        assertFalse(Settings.V2RAY_PROXIES.defaultValue);
        assertFalse(Settings.FREE_PROXIES.rebootApp);
        assertFalse(Settings.SIGN_IN_PROXY.rebootApp);
        assertFalse(Settings.V2RAY_PROXIES.rebootApp);
        assertFalse("the switch stays on this phone", Settings.V2RAY_PROXIES.includeWithImportExport);
        // The proxy order has no switch of its own: the order saved is the setting.
        assertEquals(EnumSet.of(PatchFamily.Capability.PROXY_ORDER, PatchFamily.Capability.V2RAY_PROXIES,
                PatchFamily.Capability.PROXY_CHECK_ALL, PatchFamily.Capability.IP_FIRST), family.expectedCapabilities());
        assertEquals("ipFirst", PatchFamily.Capability.IP_FIRST.statusMethod);
        assertTrue(PatchFamily.Capability.IP_FIRST.rowOnly);
        assertEquals("Telegram picks IPv4 or IPv6 itself until one is chosen", "", Settings.IP_FIRST.defaultValue);
        assertFalse(Settings.IP_FIRST.rebootApp);
        assertEquals("proxyOrder", PatchFamily.Capability.PROXY_ORDER.statusMethod);
        assertEquals("proxyCheckAll", PatchFamily.Capability.PROXY_CHECK_ALL.statusMethod);
        assertEquals("v2rayProxies", PatchFamily.Capability.V2RAY_PROXIES.statusMethod);
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void myMessagesHasItsOwnOffByDefaultSwitchInAChat() {
        PatchFamily family = PatchFamily.MY_MESSAGES;
        assertEquals("My messages", family.patchName);
        assertEquals("myMessages", family.statusMethod);
        assertEquals(Arrays.asList(Settings.MY_MESSAGES, Settings.ADMIN_TOOLS, Settings.BOT_TOPICS, Settings.FIRST_MESSAGE, Settings.DELETE_MY_MESSAGES), family.switches);
        assertFalse(Settings.DELETE_MY_MESSAGES.defaultValue);
        assertFalse(Settings.DELETE_MY_MESSAGES.rebootApp);
        assertFalse(Settings.MY_MESSAGES.defaultValue);
        assertFalse(Settings.MY_MESSAGES.rebootApp);
        assertFalse(Settings.ADMIN_TOOLS.defaultValue);
        assertFalse(Settings.ADMIN_TOOLS.rebootApp);
        assertFalse(Settings.BOT_TOPICS.defaultValue);
        assertFalse(Settings.BOT_TOPICS.rebootApp);
        assertFalse(Settings.FIRST_MESSAGE.defaultValue);
        assertFalse(Settings.FIRST_MESSAGE.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.ADMIN_TOOLS, PatchFamily.Capability.BOT_TOPICS, PatchFamily.Capability.FIRST_MESSAGE, PatchFamily.Capability.DELETE_MINE),
                family.expectedCapabilities());
        assertEquals("deleteMine", PatchFamily.Capability.DELETE_MINE.statusMethod);
        assertEquals(PatchFamily.Page.CONVERSATIONS, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void textDirectionHasItsOwnOffByDefaultSwitchInAChat() {
        PatchFamily family = PatchFamily.TEXT_DIRECTION;
        assertEquals("Text direction", family.patchName);
        assertEquals("textDirection", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.TEXT_DIRECTION), family.switches);
        assertFalse(Settings.TEXT_DIRECTION.defaultValue);
        assertFalse(Settings.TEXT_DIRECTION.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertEquals(PatchFamily.Page.CONVERSATIONS, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void rearCameraFirstHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.REAR_CAMERA_FIRST;
        assertEquals("Start the camera on the rear lens", family.patchName);
        // Mute the camera shutter rides on the same patch, off by default too (#165).
        assertEquals(Arrays.asList(Settings.REAR_CAMERA_FIRST, Settings.MUTE_CAMERA_SHUTTER), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            // Each photo asks again, so both apply at once.
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.CAMERA_SHUTTER), family.expectedCapabilities());
        assertEquals("cameraShutter", PatchFamily.Capability.CAMERA_SHUTTER.statusMethod);
        assertTrue(PatchFamily.Capability.CAMERA_SHUTTER.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void disableArchivePullHasItsOwnOffByDefaultSwitchThatRestartsTheApp() {
        PatchFamily family = PatchFamily.DISABLE_ARCHIVE_PULL;
        assertEquals("Disable pull to archive", family.patchName);
        assertEquals(Collections.singletonList(Settings.DISABLE_ARCHIVE_PULL), family.switches);
        assertFalse(Settings.DISABLE_ARCHIVE_PULL.defaultValue);
        assertTrue(Settings.DISABLE_ARCHIVE_PULL.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void silenceNonContactsHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.SILENCE_NON_CONTACTS;
        assertEquals("Silence people outside your contacts", family.patchName);
        assertEquals(Arrays.asList(Settings.SILENCE_NON_CONTACTS, Settings.READ_NOTICES, Settings.READ_NOTICES_GROUPS,
                Settings.READ_NOTICES_PICKED), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        // The read notices only add rows, so the family still works in a build without them (#168).
        assertEquals(EnumSet.of(PatchFamily.Capability.READ_NOTICES), family.expectedCapabilities());
        assertEquals("readNotices", PatchFamily.Capability.READ_NOTICES.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void voiceMusicPlayerHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.VOICE_MUSIC_PLAYER;
        assertEquals("Voice messages in the music player", family.patchName);
        assertEquals(Arrays.asList(Settings.VOICE_MUSIC_PLAYER, Settings.PLAYBACK_POSITION, Settings.VOICE_SKIP), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.PLAYBACK_POSITION, PatchFamily.Capability.VOICE_SKIP),
                family.expectedCapabilities());
        assertEquals("playbackPosition", PatchFamily.Capability.PLAYBACK_POSITION.statusMethod);
        assertEquals("voiceSkip", PatchFamily.Capability.VOICE_SKIP.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void chatPreviewButtonsStartOffOnChatListAndApplyAtOnce() {
        PatchFamily family = PatchFamily.CHAT_PREVIEW_BUTTONS;
        assertEquals("Chat preview buttons", family.patchName);
        assertEquals("chatPreviewButtons", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.CHAT_PREVIEW_BUTTONS), family.switches);
        assertFalse(Settings.CHAT_PREVIEW_BUTTONS.defaultValue);
        // Each preview asks the switch as it opens, so it needs no restart.
        assertFalse(Settings.CHAT_PREVIEW_BUTTONS.rebootApp);
        assertEquals(EnumSet.noneOf(PatchFamily.Capability.class), family.expectedCapabilities());
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void lyricsSongDatesAndTheSleepTimerStartOffOnPlaybackAndApplyAtOnce() {
        PatchFamily family = PatchFamily.LYRICS;
        assertEquals("Lyrics and song dates", family.patchName);
        assertEquals("lyrics", family.statusMethod);
        assertEquals(Arrays.asList(Settings.LYRICS, Settings.SONG_DATES, Settings.SLEEP_TIMER), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.SONG_DATES, PatchFamily.Capability.SLEEP_TIMER), family.expectedCapabilities());
        assertEquals("songDates", PatchFamily.Capability.SONG_DATES.statusMethod);
        assertEquals("sleepTimer", PatchFamily.Capability.SLEEP_TIMER.statusMethod);
        assertEquals(PatchFamily.Page.PLAYBACK, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void fasterDownloadsSwitchesStartOffOnPlaybackAndApplyAtOnce() {
        PatchFamily family = PatchFamily.FASTER_DOWNLOADS;
        assertEquals("Faster downloads", family.patchName);
        assertEquals("fasterDownloads", family.statusMethod);
        // The second switch, the Data Saver hold, starts off too and works with or without the first.
        assertEquals(Arrays.asList(Settings.FASTER_DOWNLOADS, Settings.DATA_SAVER_DOWNLOADS, Settings.DOWNLOAD_MANAGER, Settings.FASTER_UPLOADS,
                Settings.BEST_QUALITY_MEDIA, Settings.BEST_QUALITY_STORIES, Settings.BEST_QUALITY_STORY_POSTS,
                Settings.ULTRA_LITE, Settings.ULTRA_LITE_BUTTON), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            // Telegram picks the piece size each time a download starts and asks again before each
            // automatic download, so no restart is needed.
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.DATA_SAVER_DOWNLOADS, PatchFamily.Capability.FASTER_UPLOADS, PatchFamily.Capability.DOWNLOAD_MANAGER,
                PatchFamily.Capability.BEST_QUALITY_MEDIA, PatchFamily.Capability.BEST_QUALITY_STORIES,
                PatchFamily.Capability.BEST_QUALITY_STORY_POSTS, PatchFamily.Capability.ULTRA_LITE, PatchFamily.Capability.SPEED_LIMIT),
                family.expectedCapabilities());
        assertEquals("speedLimit", PatchFamily.Capability.SPEED_LIMIT.statusMethod);
        assertTrue(PatchFamily.Capability.SPEED_LIMIT.rowOnly);
        // Downloads go as fast as they can until a speed is picked, on both kinds of network.
        for (IntegerSetting limit : Arrays.asList(Settings.DOWNLOAD_LIMIT_WIFI, Settings.DOWNLOAD_LIMIT_MOBILE)) {
            assertEquals(limit.key, 0, (int) limit.defaultValue);
            assertEquals(limit.key, 0, limit.minimum());
            assertEquals(limit.key, 10240, limit.maximum());
            assertFalse(limit.key, limit.rebootApp);
        }
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.PLAYBACK, PatchFamily.Page.of(family));
    }

    @Test
    public void saveDownloadsHasItsOwnOffByDefaultSwitchOnPlaybackThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.SAVE_DOWNLOADS;
        assertEquals("Save downloaded files", family.patchName);
        assertEquals("saveDownloads", family.statusMethod);
        // The second switch lets chats that don't allow saving through and the third view-once and timed media (#9),
        // and the fourth secret chats on top of the second (#82), so they start off like the first.
        // The storage folder switch (#7) moves Telegram's own folder at startup, so it starts off and needs a restart.
        // File icons and thumbnails (#79) only changes how files look, so it starts off and applies at once,
        // and so does Recognize files you already have (#79), read each time Telegram looks up a file's path.
        // Keep files with the same name apart is read as each download starts.
        // Sort files by type (#103) is read when a chat's shared media opens.
        assertEquals(Arrays.asList(Settings.SAVE_DOWNLOADS, Settings.SAVE_RESTRICTED_DOWNLOADS, Settings.SAVE_TIMED_MEDIA,
                Settings.SAVE_SECRET_CHATS, Settings.STORAGE_FOLDER, Settings.FILE_ICONS, Settings.FILE_TYPES, Settings.KNOWN_FILES,
                Settings.SAME_NAME_FILES, Settings.PLUS_STORAGE_ROWS), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            // Each finished download reads the first four switches, so they need no restart.
            assertEquals(setting.key, setting == Settings.STORAGE_FOLDER, setting.rebootApp);
        }
        // The gallery folder choice (#30) and the storage folder (#7) ride on this patch as its tracked targets,
        // and both start on Telegram's folders.
        // Plus Messenger's own storage rows (#125) ride on it too, only in a Plus build.
        // Folders to keep in shared storage (#164) rides on the storage folder's own hook.
        assertEquals(EnumSet.of(PatchFamily.Capability.GALLERY_FOLDER, PatchFamily.Capability.GALLERY_SCAN, PatchFamily.Capability.STORAGE_FOLDER,
                PatchFamily.Capability.STORAGE_KINDS, PatchFamily.Capability.PLUS_STORAGE_ROWS, PatchFamily.Capability.FILE_ICONS_CHAT,
                PatchFamily.Capability.FILE_ICONS_SHARED, PatchFamily.Capability.FILE_TYPES, PatchFamily.Capability.KNOWN_FILES,
                PatchFamily.Capability.SAME_NAME_FILES),
                family.expectedCapabilities());
        assertEquals("storageFolder", PatchFamily.Capability.STORAGE_FOLDER.statusMethod);
        assertEquals("storageKinds", PatchFamily.Capability.STORAGE_KINDS.statusMethod);
        assertTrue(PatchFamily.Capability.STORAGE_KINDS.rowOnly);
        assertEquals("plusStorageRows", PatchFamily.Capability.PLUS_STORAGE_ROWS.statusMethod);
        assertTrue(PatchFamily.Capability.PLUS_STORAGE_ROWS.rowOnly);
        assertEquals("knownFiles", PatchFamily.Capability.KNOWN_FILES.statusMethod);
        assertEquals("sameNameFiles", PatchFamily.Capability.SAME_NAME_FILES.statusMethod);
        assertEquals("fileIconsChat", PatchFamily.Capability.FILE_ICONS_CHAT.statusMethod);
        assertEquals("fileIconsShared", PatchFamily.Capability.FILE_ICONS_SHARED.statusMethod);
        assertEquals("fileTypes", PatchFamily.Capability.FILE_TYPES.statusMethod);
        assertEquals("galleryFolder", PatchFamily.Capability.GALLERY_FOLDER.statusMethod);
        assertEquals("galleryScan", PatchFamily.Capability.GALLERY_SCAN.statusMethod);
        assertEquals("", Settings.GALLERY_FOLDER.defaultValue);
        assertFalse(Settings.GALLERY_FOLDER.rebootApp);
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.PLAYBACK, PatchFamily.Page.of(family));
    }

    @Test
    public void chatTypeFoldersHasItsOwnOffByDefaultSwitchOnChatListThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.CHAT_TYPE_FOLDERS;
        assertEquals("Folders by chat type", family.patchName);
        assertEquals("chatTypeFolders", family.statusMethod);
        assertEquals(Arrays.asList(Settings.CHAT_TYPE_FOLDERS, Settings.ADMIN_FOLDER), family.switches);
        assertFalse(Settings.CHAT_TYPE_FOLDERS.defaultValue);
        assertFalse(Settings.ADMIN_FOLDER.defaultValue);
        assertFalse(Settings.ADMIN_FOLDER.rebootApp);
        // Flipping the switch makes or removes the folders then and there, so no restart is needed.
        assertFalse(Settings.CHAT_TYPE_FOLDERS.rebootApp);
        assertNull(family.staysWhilePaused);
        assertEquals(EnumSet.of(PatchFamily.Capability.ADMIN_FOLDER), family.expectedCapabilities());
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
    }

    @Test
    public void unifiedPushHasItsOwnOffByDefaultSwitchOnNotificationsThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.UNIFIED_PUSH;
        assertEquals("UnifiedPush notifications", family.patchName);
        assertEquals("unifiedPush", family.statusMethod);
        // The second switch, reaction notifications without push, starts on and works with or without UnifiedPush.
        // The third, a sound for reaction notifications (#41), starts off and is read each time one shows.
        assertEquals(Arrays.asList(Settings.UNIFIED_PUSH, Settings.REACTION_ALERTS, Settings.REACTION_SOUND), family.switches);
        assertFalse(Settings.UNIFIED_PUSH.defaultValue);
        assertTrue(Settings.REACTION_ALERTS.defaultValue);
        assertFalse(Settings.REACTION_SOUND.defaultValue);
        // The switch signs up or ends the sign-up when it changes, so no restart is needed.
        assertFalse(Settings.UNIFIED_PUSH.rebootApp);
        assertFalse(Settings.REACTION_ALERTS.rebootApp);
        assertFalse(Settings.REACTION_SOUND.rebootApp);
        assertNull(family.staysWhilePaused);
        assertEquals(EnumSet.of(PatchFamily.Capability.REACTION_ALERTS, PatchFamily.Capability.REACTION_SOUND),
                family.expectedCapabilities());
        assertEquals("reactionAlerts", PatchFamily.Capability.REACTION_ALERTS.statusMethod);
        assertEquals("reactionSound", PatchFamily.Capability.REACTION_SOUND.statusMethod);
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.NOTIFICATIONS, PatchFamily.Page.of(family));
    }

    @Test
    public void callDiagnosticsCarryAnOffByDefaultCallRecordingSwitchOfItsOwn() {
        PatchFamily family = PatchFamily.DISABLE_CALL_DEBUG;
        assertEquals("Disable call debug upload", family.patchName);
        assertEquals("disableCallDebug", family.statusMethod);
        // Record calls (#39) starts off and is read on every block of call audio, so no restart is needed.
        assertEquals(Arrays.asList(Settings.DISABLE_CALL_DEBUG, Settings.RECORD_CALLS, Settings.RECORD_CALL_BUTTON,
                Settings.RECORD_CALLS_NOTIFY, Settings.CALL_VOICE_CHANGER, Settings.RECORD_CALLS_OPUS,
                Settings.RECORD_CALLS_VIDEO), family.switches);
        assertTrue(Settings.DISABLE_CALL_DEBUG.defaultValue);
        assertFalse(Settings.RECORD_CALLS.defaultValue);
        assertFalse(Settings.RECORD_CALLS.rebootApp);
        assertFalse(Settings.RECORD_CALL_BUTTON.defaultValue);
        assertFalse(Settings.RECORD_CALL_BUTTON.rebootApp);
        assertFalse(Settings.RECORD_CALLS_NOTIFY.defaultValue);
        assertFalse(Settings.RECORD_CALLS_NOTIFY.rebootApp);
        assertFalse(Settings.RECORD_CALLS_OPUS.defaultValue);
        assertFalse(Settings.RECORD_CALLS_OPUS.rebootApp);
        assertFalse(Settings.RECORD_CALLS_VIDEO.defaultValue);
        assertFalse(Settings.RECORD_CALLS_VIDEO.rebootApp);
        // Change my voice in calls (#132) starts off too, and is read on every block.
        assertFalse(Settings.CALL_VOICE_CHANGER.defaultValue);
        assertFalse(Settings.CALL_VOICE_CHANGER.rebootApp);
        assertEquals("man", Settings.CALL_VOICE.defaultValue);
        assertEquals(0, (int) Settings.CALL_VOICE_PITCH.defaultValue);
        assertEquals(EnumSet.of(PatchFamily.Capability.CALL_DEBUG_UPLOAD, PatchFamily.Capability.CALL_LOG_FILE_UPLOAD,
                        PatchFamily.Capability.CALL_LOG_UPLOAD, PatchFamily.Capability.CALL_RECORDING,
                        PatchFamily.Capability.CALL_RECORD_BUTTON, PatchFamily.Capability.CALL_VOICE_CHANGER,
                        PatchFamily.Capability.CALL_VIDEO_RECORDING),
                family.expectedCapabilities());
        assertEquals("callRecording", PatchFamily.Capability.CALL_RECORDING.statusMethod);
        // A build without the recording taps keeps the diagnostics switch's description, it only loses the row.
        assertTrue(PatchFamily.Capability.CALL_RECORDING.rowOnly);
        assertEquals("callRecordButton", PatchFamily.Capability.CALL_RECORD_BUTTON.statusMethod);
        assertTrue(PatchFamily.Capability.CALL_RECORD_BUTTON.rowOnly);
        assertEquals("callVoiceChanger", PatchFamily.Capability.CALL_VOICE_CHANGER.statusMethod);
        assertTrue(PatchFamily.Capability.CALL_VOICE_CHANGER.rowOnly);
        assertEquals("callVideoRecording", PatchFamily.Capability.CALL_VIDEO_RECORDING.statusMethod);
        assertTrue(PatchFamily.Capability.CALL_VIDEO_RECORDING.rowOnly);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CALL_DEBUG_UPLOAD,
                PatchFamily.Capability.CALL_LOG_FILE_UPLOAD, PatchFamily.Capability.CALL_LOG_UPLOAD);
        assertEquals("complete", family.coverageSummary("complete"));
        assertOnItsPage(family);
        assertEquals(PatchFamily.Page.PRIVACY, PatchFamily.Page.of(family));
    }

    @Test
    public void forwardHideSenderHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.FORWARD_HIDE_SENDER;
        assertEquals("Hide sender names when forwarding", family.patchName);
        assertEquals(Collections.singletonList(Settings.FORWARD_HIDE_SENDER), family.switches);
        assertFalse(Settings.FORWARD_HIDE_SENDER.defaultValue);
        assertFalse(Settings.FORWARD_HIDE_SENDER.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void hideFolderCountersHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_FOLDER_COUNTERS;
        assertEquals("Hide folder tab counters", family.patchName);
        // The folder the chat list opens on and the hidden chats start off too, and each works with or without the others.
        assertEquals(Arrays.asList(Settings.HIDE_FOLDER_COUNTERS, Settings.LAUNCH_FOLDER, Settings.HIDE_ALL_CHATS,
                Settings.HIDDEN_CHATS, Settings.SORT_BY_DATE, Settings.SORT_OLDEST_FIRST, Settings.HIDDEN_CHATS_PASSCODE, Settings.CHAT_LOCK, Settings.ADMIN_CHATS, Settings.HIDE_ACCOUNTS, Settings.HIDDEN_ACCOUNTS_LOCK, Settings.FIT_ALL_TABS, Settings.FOLDER_TABS_BOTTOM, Settings.FOLDER_TAB_ICONS, Settings.CHAT_LIST_AVATAR, Settings.SAVED_MEDIA_FIRST), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            // The counters change at once, the folder pick is for the next chat list, and the hidden
            // chats sort again when the switch flips, so none needs a restart. Hiding All Chats does,
            // since each chat list reads it once, at its first tab build. The tab icons do, since a tab
            // takes its title once, when the strip makes it.
            assertEquals(setting.key, setting == Settings.HIDE_ALL_CHATS || setting == Settings.FOLDER_TAB_ICONS, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.LAUNCH_FOLDER, PatchFamily.Capability.HIDE_ALL_CHATS,
                PatchFamily.Capability.HIDDEN_CHATS, PatchFamily.Capability.SORT_BY_DATE, PatchFamily.Capability.ADMIN_CHATS, PatchFamily.Capability.FIT_TABS, PatchFamily.Capability.BOTTOM_TABS, PatchFamily.Capability.TAB_ICONS, PatchFamily.Capability.HIDDEN_ACCOUNTS, PatchFamily.Capability.HIDDEN_PASSCODE, PatchFamily.Capability.CHAT_LOCK, PatchFamily.Capability.HIDDEN_UNREAD, PatchFamily.Capability.CHAT_LIST_MENU, PatchFamily.Capability.CHAT_LIST_AVATAR, PatchFamily.Capability.SAVED_MEDIA_FIRST), family.expectedCapabilities());
        assertEquals("launchFolder", PatchFamily.Capability.LAUNCH_FOLDER.statusMethod);
        assertEquals("hideAllChats", PatchFamily.Capability.HIDE_ALL_CHATS.statusMethod);
        assertEquals("hiddenChats", PatchFamily.Capability.HIDDEN_CHATS.statusMethod);
        assertEquals("sortByDate", PatchFamily.Capability.SORT_BY_DATE.statusMethod);
        assertEquals("adminChats", PatchFamily.Capability.ADMIN_CHATS.statusMethod);
        assertEquals("hiddenAccounts", PatchFamily.Capability.HIDDEN_ACCOUNTS.statusMethod);
        assertEquals("hiddenPasscode", PatchFamily.Capability.HIDDEN_PASSCODE.statusMethod);
        assertEquals("chatLock", PatchFamily.Capability.CHAT_LOCK.statusMethod);
        assertEquals("hiddenUnread", PatchFamily.Capability.HIDDEN_UNREAD.statusMethod);
        assertEquals("chatListMenu", PatchFamily.Capability.CHAT_LIST_MENU.statusMethod);
        assertEquals("chatListAvatar", PatchFamily.Capability.CHAT_LIST_AVATAR.statusMethod);
        assertEquals("savedMediaFirst", PatchFamily.Capability.SAVED_MEDIA_FIRST.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void reactionEffectsOffHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.REACTION_EFFECTS_OFF;
        assertEquals("Turn off reaction effects", family.patchName);
        assertEquals(Collections.singletonList(Settings.REACTION_EFFECTS_OFF), family.switches);
        assertFalse(Settings.REACTION_EFFECTS_OFF.defaultValue);
        assertFalse(Settings.REACTION_EFFECTS_OFF.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void noHapticsHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.NO_HAPTICS;
        assertEquals("Turn off haptic feedback", family.patchName);
        assertEquals(Collections.singletonList(Settings.NO_HAPTICS), family.switches);
        assertFalse(Settings.NO_HAPTICS.defaultValue);
        assertFalse(Settings.NO_HAPTICS.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void voiceOneAtATimeHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.VOICE_ONE_AT_A_TIME;
        assertEquals("Play voice messages one at a time", family.patchName);
        // The locked phone guard and the profile music tap start off too and work with or without the first.
        assertEquals(Arrays.asList(Settings.VOICE_ONE_AT_A_TIME, Settings.LOCKED_VOICE_GUARD, Settings.PROFILE_MUSIC_KEEPS_PLAYING),
                family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            // Each play asks again, so both apply at once.
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.LOCKED_VOICE, PatchFamily.Capability.VOICE_CHANGER,
                PatchFamily.Capability.PROFILE_MUSIC), family.expectedCapabilities());
        assertEquals("profileMusic", PatchFamily.Capability.PROFILE_MUSIC.statusMethod);
        // The voice is a choice, not a switch, and each recording reads it as it starts.
        assertEquals("", Settings.VOICE_CHANGER.defaultValue);
        assertFalse(Settings.VOICE_CHANGER.rebootApp);
        assertOnItsPage(family);
    }

    @Test
    public void allowChatBlurAndItsSpeedSwitchesStartOff() {
        PatchFamily family = PatchFamily.ALLOW_CHAT_BLUR;
        assertEquals("Allow chat blur on slower phones", family.patchName);
        // The slower-phone and 60 Hz switches ride on the same patch, off by default too (#166).
        assertEquals(Arrays.asList(Settings.ALLOW_CHAT_BLUR, Settings.SLOWER_PHONE, Settings.LIMIT_60_HZ, Settings.PHONE_LAYOUT),
                family.switches);
        for (BooleanSetting setting : family.switches) assertFalse(setting.key, setting.defaultValue);
        assertFalse(Settings.ALLOW_CHAT_BLUR.rebootApp);
        // Telegram rates the phone once and sets its screens' rate as they open.
        assertTrue(Settings.SLOWER_PHONE.rebootApp);
        assertTrue(Settings.LIMIT_60_HZ.rebootApp);
        // Telegram lays itself out as a tablet or a phone as it starts (#181).
        assertTrue(Settings.PHONE_LAYOUT.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.SLOWER_PHONE, PatchFamily.Capability.LIMIT_60_HZ, PatchFamily.Capability.PHONE_LAYOUT),
                family.expectedCapabilities());
        assertEquals("slowerPhone", PatchFamily.Capability.SLOWER_PHONE.statusMethod);
        assertEquals("limit60Hz", PatchFamily.Capability.LIMIT_60_HZ.statusMethod);
        assertEquals("phoneLayout", PatchFamily.Capability.PHONE_LAYOUT.statusMethod);
        assertTrue(PatchFamily.Capability.SLOWER_PHONE.rowOnly);
        assertTrue(PatchFamily.Capability.LIMIT_60_HZ.rowOnly);
        assertTrue(PatchFamily.Capability.PHONE_LAYOUT.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void testServerSignInHasItsOwnOffByDefaultSwitchOnChatListThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.TEST_SERVER_SIGN_IN;
        assertEquals("Test server sign-in", family.patchName);
        assertEquals("testServerSignIn", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.TEST_SERVER_SIGN_IN), family.switches);
        assertFalse(Settings.TEST_SERVER_SIGN_IN.defaultValue);
        // The sign-in screen asks each time it's built.
        assertFalse(Settings.TEST_SERVER_SIGN_IN.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void botTokenSignInHasItsOwnOffByDefaultSwitchOnChatListThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.BOT_TOKEN_SIGN_IN;
        assertEquals("Bot token sign-in", family.patchName);
        assertEquals("botTokenSignIn", family.statusMethod);
        assertEquals(Collections.singletonList(Settings.BOT_TOKEN_SIGN_IN), family.switches);
        assertFalse(Settings.BOT_TOKEN_SIGN_IN.defaultValue);
        // The phone number screen asks each time it's built.
        assertFalse(Settings.BOT_TOKEN_SIGN_IN.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertEquals(PatchFamily.Page.CHAT_LIST, PatchFamily.Page.of(family));
        assertOnItsPage(family);
    }

    @Test
    public void messageSecondsHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.MESSAGE_SECONDS;
        assertEquals("Message times with seconds", family.patchName);
        assertEquals(Collections.singletonList(Settings.MESSAGE_SECONDS), family.switches);
        assertFalse(Settings.MESSAGE_SECONDS.defaultValue);
        assertFalse(Settings.MESSAGE_SECONDS.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void hidePhoneNumberHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_PHONE_NUMBER;
        assertEquals("Hide phone number", family.patchName);
        // The second switch, for the add contact screen's share box, starts off too.
        assertEquals(Arrays.asList(Settings.HIDE_PHONE_NUMBER, Settings.SHARE_NUMBER_UNTICKED), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.SHARE_NUMBER_UNTICKED), family.expectedCapabilities());
        assertOnItsPage(family);
    }

    @Test
    public void hidingFromScreenshotsSitsWithTheScreenshotNoticeAndWaitsForARestart() {
        PatchFamily family = PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION;
        assertEquals("Suppress screenshot notification", family.patchName);
        assertEquals(Arrays.asList(Settings.SUPPRESS_SCREENSHOT_NOTIFICATION, Settings.HIDE_FROM_SCREENSHOTS), family.switches);
        assertFalse(Settings.HIDE_FROM_SCREENSHOTS.defaultValue);
        assertTrue(Settings.HIDE_FROM_SCREENSHOTS.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.SECURE_WINDOWS), family.expectedCapabilities());
        assertTrue(PatchFamily.Capability.SECURE_WINDOWS.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void hidePopularAppsCarriesItsSearchSwitchesOffByDefault() {
        PatchFamily family = PatchFamily.HIDE_POPULAR_APPS;
        assertEquals("Hide popular apps", family.patchName);
        // Popular apps stay hidden as shipped; search keeps its public parts, and matches names as Telegram
        // does, until someone turns the other switches on. New channels and groups open and join as
        // Telegram's do until a parent turns the block on.
        assertEquals(Arrays.asList(Settings.HIDE_POPULAR_APPS, Settings.SEARCH_ONLY_MY_CHATS, Settings.SEARCH_STYLED_NAMES,
                        Settings.BLOCK_NEW_CHATS, Settings.DISABLE_SECRET_CHATS),
                family.switches);
        assertTrue(Settings.HIDE_POPULAR_APPS.defaultValue);
        assertFalse(Settings.SEARCH_ONLY_MY_CHATS.defaultValue);
        assertFalse(Settings.SEARCH_STYLED_NAMES.defaultValue);
        assertFalse(Settings.BLOCK_NEW_CHATS.defaultValue);
        assertFalse(Settings.DISABLE_SECRET_CHATS.defaultValue);
        assertEquals("hushtelegram_disable_encrypted_chats", Settings.DISABLE_SECRET_CHATS.key);
        assertEquals("hushtelegram_block_new_chats", Settings.BLOCK_NEW_CHATS.key);
        for (BooleanSetting setting : family.switches) assertFalse(setting.key, setting.rebootApp);
        assertEquals(EnumSet.of(PatchFamily.Capability.MY_CHATS_SEARCH, PatchFamily.Capability.NAME_FOLD,
                        PatchFamily.Capability.BLOCK_NEW_CHATS, PatchFamily.Capability.DISABLE_SECRET_CHATS),
                family.expectedCapabilities());
        assertEquals("myChatsSearch", PatchFamily.Capability.MY_CHATS_SEARCH.statusMethod);
        assertEquals("nameFold", PatchFamily.Capability.NAME_FOLD.statusMethod);
        assertEquals("blockNewChats", PatchFamily.Capability.BLOCK_NEW_CHATS.statusMethod);
        // Its hook backs only its own row, so Hide popular apps reads the same on a build without it.
        assertTrue(PatchFamily.Capability.BLOCK_NEW_CHATS.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void swipeBackOnProfilesHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.SWIPE_BACK_ON_PROFILES;
        assertEquals("Swipe back on profiles", family.patchName);
        assertEquals(Collections.singletonList(Settings.SWIPE_BACK_ON_PROFILES), family.switches);
        assertFalse(Settings.SWIPE_BACK_ON_PROFILES.defaultValue);
        assertFalse(Settings.SWIPE_BACK_ON_PROFILES.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void keepVideosMutedHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.KEEP_VIDEOS_MUTED;
        assertEquals("Keep videos muted on volume keys", family.patchName);
        assertEquals(Arrays.asList(Settings.KEEP_VIDEOS_MUTED, Settings.VIDEO_EITHER_LANDSCAPE, Settings.VIDEO_ONLY_FROM_BUTTON, Settings.VIDEO_STARTS_SILENT, Settings.VIDEO_TRACKS, Settings.VIDEO_MUTE_BUTTON, Settings.EXTERNAL_PLAYER, Settings.VIDEO_FILES, Settings.PAUSE_BACKGROUND_VIDEO, Settings.STOP_VIDEO_DOWNLOADS), family.switches);
        for (BooleanSetting setting : Arrays.asList(Settings.KEEP_VIDEOS_MUTED, Settings.VIDEO_EITHER_LANDSCAPE, Settings.VIDEO_ONLY_FROM_BUTTON, Settings.VIDEO_STARTS_SILENT, Settings.VIDEO_TRACKS, Settings.VIDEO_MUTE_BUTTON, Settings.EXTERNAL_PLAYER, Settings.VIDEO_FILES, Settings.PAUSE_BACKGROUND_VIDEO, Settings.STOP_VIDEO_DOWNLOADS)) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.VIDEO_EITHER_LANDSCAPE, PatchFamily.Capability.VIDEO_ONLY_FROM_BUTTON,
                PatchFamily.Capability.VIDEO_STARTS_SILENT, PatchFamily.Capability.VIDEO_TRACKS, PatchFamily.Capability.VIDEO_MUTE_BUTTON,
                PatchFamily.Capability.EXTERNAL_PLAYER,
                PatchFamily.Capability.VIDEO_SEEK, PatchFamily.Capability.VIDEO_FILES, PatchFamily.Capability.BACKGROUND_VIDEO,
                PatchFamily.Capability.STOP_VIDEO_DOWNLOADS), family.expectedCapabilities());
        assertEquals("stopVideoDownloads", PatchFamily.Capability.STOP_VIDEO_DOWNLOADS.statusMethod);
        assertEquals("backgroundVideo", PatchFamily.Capability.BACKGROUND_VIDEO.statusMethod);
        assertEquals("videoFiles", PatchFamily.Capability.VIDEO_FILES.statusMethod);
        assertEquals("videoSeek", PatchFamily.Capability.VIDEO_SEEK.statusMethod);
        assertEquals("videoOnlyFromButton", PatchFamily.Capability.VIDEO_ONLY_FROM_BUTTON.statusMethod);
        assertEquals("videoStartsSilent", PatchFamily.Capability.VIDEO_STARTS_SILENT.statusMethod);
        assertEquals("videoTracks", PatchFamily.Capability.VIDEO_TRACKS.statusMethod);
        assertEquals("videoMuteButton", PatchFamily.Capability.VIDEO_MUTE_BUTTON.statusMethod);
        assertEquals("externalPlayer", PatchFamily.Capability.EXTERNAL_PLAYER.statusMethod);
        assertEquals("videoEitherLandscape", PatchFamily.Capability.VIDEO_EITHER_LANDSCAPE.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void keyboardOnScrollHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_KEYBOARD_ON_SCROLL;
        assertEquals("Hide keyboard on scroll", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_KEYBOARD_ON_SCROLL), family.switches);
        assertFalse(Settings.HIDE_KEYBOARD_ON_SCROLL.defaultValue);
        assertFalse(Settings.HIDE_KEYBOARD_ON_SCROLL.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void revealSpoilersHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.REVEAL_SPOILERS;
        assertEquals("Reveal spoilers", family.patchName);
        assertEquals(Arrays.asList(Settings.REVEAL_SPOILERS, Settings.REVEAL_MENU, Settings.SEARCH_OPENS_QUOTES, Settings.REVEAL_TIMED_MEDIA,
                Settings.FILTER_ZALGO), family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.CHAT_REVEAL_MENU, PatchFamily.Capability.SEARCH_HIT_QUOTES, PatchFamily.Capability.REVEAL_TIMED_MEDIA,
                PatchFamily.Capability.FILTER_ZALGO),
                family.expectedCapabilities());
        assertEquals("chatRevealMenu", PatchFamily.Capability.CHAT_REVEAL_MENU.statusMethod);
        assertEquals("searchHitQuotes", PatchFamily.Capability.SEARCH_HIT_QUOTES.statusMethod);
        assertEquals("revealTimedMedia", PatchFamily.Capability.REVEAL_TIMED_MEDIA.statusMethod);
        assertEquals("filterZalgo", PatchFamily.Capability.FILTER_ZALGO.statusMethod);
        assertTrue(PatchFamily.Capability.FILTER_ZALGO.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void exactNumbersHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.EXACT_NUMBERS;
        assertEquals("Exact numbers", family.patchName);
        assertEquals(Collections.singletonList(Settings.EXACT_NUMBERS), family.switches);
        assertFalse(Settings.EXACT_NUMBERS.defaultValue);
        assertFalse(Settings.EXACT_NUMBERS.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void everySwitchBelongsToExactlyOneFamily() {
        Map<BooleanSetting, String> owners = new HashMap<>();
        for (PatchFamily family : PatchFamily.values()) {
            for (BooleanSetting setting : family.switches) {
                String earlier = owners.put(setting, family.name());
                assertNull(setting.key + " belongs to " + earlier + " and to " + family, earlier);
            }
        }
        for (BooleanSetting setting : PatchFamily.ENTRY_SWITCHES) {
            String earlier = owners.put(setting, "the settings entry");
            assertNull(setting.key + " belongs to " + earlier + " and to the settings entry", earlier);
        }
        assertEquals(new HashSet<>(PausedHooksTest.settingsSwitches()), owners.keySet());
        assertTrue("the release check is the settings entry's own",
                PatchFamily.ENTRY_SWITCHES.contains(Settings.CHECK_FOR_RELEASES));
    }

    @Test
    public void everyStatusFlagBelongsToExactlyOneFamily() {
        Set<String> flags = new TreeSet<>();
        for (Method method : SettingsStatus.class.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers)
                    && method.getReturnType() == boolean.class && method.getParameterCount() == 0) {
                flags.add(method.getName());
            }
        }
        Set<String> named = new TreeSet<>();
        for (PatchFamily family : PatchFamily.values()) {
            assertTrue("two families share " + family.statusMethod, named.add(family.statusMethod));
            for (PatchFamily.Capability capability : family.expectedCapabilities()) {
                assertEquals("a target belongs to the wrong family", family, capability.family);
                assertTrue("two targets share " + capability.statusMethod, named.add(capability.statusMethod));
            }
        }
        assertEquals(flags, named);
    }

    @Test
    public void capabilityListsAreImmutableBuildFactsIndependentOfSavedSwitchesAndPause() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS,
                PatchFamily.Capability.SEARCH_ADS, PatchFamily.Capability.READ_METRICS);
        Set<PatchFamily.Capability> expectedAds = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS,
                PatchFamily.Capability.VIDEO_ADS, PatchFamily.Capability.SEARCH_ADS);
        Set<PatchFamily.Capability> installedAds = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS,
                PatchFamily.Capability.SEARCH_ADS);
        assertEquals(expectedAds, PatchFamily.HIDE_ADS.expectedCapabilities());
        assertEquals(installedAds, PatchFamily.HIDE_ADS.installedCapabilities());
        assertEquals(EnumSet.of(PatchFamily.Capability.READ_METRICS,
                        PatchFamily.Capability.PREMIUM_PROMO_SHOW, PatchFamily.Capability.PREMIUM_PROMO_TAP,
                        PatchFamily.Capability.PREMIUM_PROMO_ACCEPT, PatchFamily.Capability.PREMIUM_PROMO_FAIL, PatchFamily.Capability.DUAL_CAMERA_REPORTS,
                        PatchFamily.Capability.GHOST_MODE, PatchFamily.Capability.RECEIVE_ONLY, PatchFamily.Capability.POWER_OFF_ACCOUNTS,
                        PatchFamily.Capability.INSTANT_LOCK, PatchFamily.Capability.QUIET_SIGN_UP,
                        PatchFamily.Capability.SESSION_DEVICE, PatchFamily.Capability.DELETE_ACCOUNT,
                        PatchFamily.Capability.DURESS_WIPE, PatchFamily.Capability.SENT_PHOTO_DETAILS, PatchFamily.Capability.DECOY_ACCOUNTS),
                PatchFamily.DISABLE_ANALYTICS.expectedCapabilities());
        assertEquals(EnumSet.of(PatchFamily.Capability.READ_METRICS),
                PatchFamily.DISABLE_ANALYTICS.installedCapabilities());
        assertTrue(PatchFamily.DISABLE_UPDATE_CHECKS.expectedCapabilities().isEmpty());
        assertEquals(EnumSet.of(PatchFamily.Capability.FIREBASE_CERTIFICATE_HEADER, PatchFamily.Capability.FIREBASE_LOCAL_STATUS,
                        PatchFamily.Capability.KEEP_ALIVE_RUNNING),
                PatchFamily.REPAIR_FIREBASE_PUSH.expectedCapabilities());
        assertThrows(UnsupportedOperationException.class, () -> PatchFamily.HIDE_ADS.expectedCapabilities().clear());
        assertThrows(UnsupportedOperationException.class, () -> PatchFamily.HIDE_ADS.installedCapabilities().clear());

        Settings.HIDE_ADS.save(false);
        Settings.DISABLE_ANALYTICS.save(false);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(installedAds, PatchFamily.HIDE_ADS.installedCapabilities());
        assertEquals(EnumSet.of(PatchFamily.Capability.READ_METRICS),
                PatchFamily.DISABLE_ANALYTICS.installedCapabilities());
        assertEquals("capabilities must never become saved settings", 0, SettingsStatus.class.getDeclaredFields().length);
    }

    @Test
    public void eachFamilysTargetsAreGroupedOnceInDeclarationOrder() {
        for (PatchFamily family : PatchFamily.values()) {
            List<PatchFamily.Capability> declared = new java.util.ArrayList<>();
            for (PatchFamily.Capability capability : PatchFamily.Capability.values()) {
                if (capability.family == family) declared.add(capability);
            }
            Set<PatchFamily.Capability> grouped = family.expectedCapabilities();
            assertEquals(family + " lists its own targets in order", declared, new java.util.ArrayList<>(grouped));
            assertSame(family + " is grouped once, not on every ask", grouped, family.expectedCapabilities());
            assertThrows(UnsupportedOperationException.class, () -> grouped.add(PatchFamily.Capability.CHANNEL_ADS));
        }
    }

    @Test
    public void buildFactsAnswerWhatSettingsStatusSaysAndTheTestOverridesStillWin() throws Exception {
        for (int pass = 0; pass < 2; pass++) {
            for (PatchFamily family : PatchFamily.values()) {
                assertEquals(family.name(), SettingsStatus.class.getMethod(family.statusMethod).invoke(null), family.inBuild());
            }
            for (PatchFamily.Capability capability : PatchFamily.Capability.values()) {
                assertEquals(capability.name(), SettingsStatus.class.getMethod(capability.statusMethod).invoke(null),
                        capability.installed());
            }
        }
        assertEquals(EnumSet.noneOf(PatchFamily.class), PatchFamily.inThisBuild());

        PatchFamily.inBuildForTests = EnumSet.of(PatchFamily.HIDE_ADS);
        assertTrue(PatchFamily.HIDE_ADS.inBuild());
        assertFalse(PatchFamily.HIDE_STORIES.inBuild());
        assertTrue("a whole-family test build carries every target", PatchFamily.Capability.VIDEO_ADS.installed());
        assertFalse(PatchFamily.Capability.STORY_BAR.installed());
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS);
        assertTrue(PatchFamily.Capability.CHANNEL_ADS.installed());
        assertFalse(PatchFamily.Capability.VIDEO_ADS.installed());
        assertEquals(EnumSet.of(PatchFamily.Capability.CHANNEL_ADS), PatchFamily.HIDE_ADS.installedCapabilities());

        PatchFamily.inBuildForTests = null;
        PatchFamily.capabilitiesForTests = null;
        assertFalse("the answer kept from before is the build's own", PatchFamily.HIDE_ADS.inBuild());
        assertFalse(PatchFamily.Capability.CHANNEL_ADS.installed());
    }

    @Test
    public void everyFamilySwitchKeyLeadsBackToTheFirstFamilyCarryingIt() {
        for (PatchFamily family : PatchFamily.values()) {
            for (BooleanSetting setting : family.switches) {
                PatchFamily first = null;
                for (PatchFamily candidate : PatchFamily.values()) {
                    for (BooleanSetting other : candidate.switches) {
                        if (first == null && other.key.equals(setting.key)) first = candidate;
                    }
                }
                assertSame(setting.key, first, PatchFamily.Group.owner(setting.key));
            }
        }
        assertNull(PatchFamily.Group.owner("hushtelegram_not_a_switch"));
    }

    @Test
    public void contactsBlockHasItsOwnOffByDefaultSwitchApartFromTheContactsPrompt() {
        PatchFamily family = PatchFamily.HIDE_CONTACTS_BLOCK;
        assertEquals("Hide contacts on Telegram", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_CONTACTS_BLOCK), family.switches);
        assertFalse(Settings.HIDE_CONTACTS_BLOCK.defaultValue);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertFalse(PatchFamily.QUIET_CONTACTS_NAG.switches.contains(Settings.HIDE_CONTACTS_BLOCK));
        assertOnItsPage(family);
    }

    @Test
    public void storiesFromChatsYouAreInIsAnOffByDefaultRowUnderHideStoriesThatWaitsForARestart() {
        PatchFamily family = PatchFamily.HIDE_STORIES;
        assertEquals(Arrays.asList(Settings.HIDE_STORIES, Settings.STORIES_JOINED_ONLY), family.switches);
        assertFalse(Settings.STORIES_JOINED_ONLY.defaultValue);
        // The story bar is filled as the list loads, so a change shows after a restart.
        assertTrue(Settings.STORIES_JOINED_ONLY.rebootApp);
        assertTrue(family.expectedCapabilities().contains(PatchFamily.Capability.STORY_ROW_MEMBERS));
        assertEquals("storyRowMembers", PatchFamily.Capability.STORY_ROW_MEMBERS.statusMethod);
        // Hide Stories works the same in a build whose story bar can't take the check.
        assertTrue(PatchFamily.Capability.STORY_ROW_MEMBERS.rowOnly);
        assertOnItsPage(family);
    }

    @Test
    public void translateBarHasItsOwnOffByDefaultSwitchThatAppliesAtOnce() {
        PatchFamily family = PatchFamily.HIDE_TRANSLATE_BAR;
        assertEquals("Hide translate bar", family.patchName);
        // The pinned message bar and the always-on translate bar sit in the same chat screen and
        // have their own switches.
        assertEquals(Arrays.asList(Settings.HIDE_TRANSLATE_BAR, Settings.HIDE_PINNED_BAR, Settings.ALWAYS_SHOW_TRANSLATE_BAR),
                family.switches);
        for (BooleanSetting setting : family.switches) {
            assertFalse(setting.key, setting.defaultValue);
            assertFalse(setting.key, setting.rebootApp);
        }
        assertEquals(EnumSet.of(PatchFamily.Capability.HIDE_PINNED_BAR, PatchFamily.Capability.ALWAYS_TRANSLATE_BAR),
                family.expectedCapabilities());
        assertEquals("hidePinnedBar", PatchFamily.Capability.HIDE_PINNED_BAR.statusMethod);
        assertEquals("alwaysTranslateBar", PatchFamily.Capability.ALWAYS_TRANSLATE_BAR.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void amoledBlackHasItsOwnOffByDefaultSwitchThatWaitsForARestart() {
        PatchFamily family = PatchFamily.AMOLED_BLACK;
        assertEquals("AMOLED black", family.patchName);
        // The picture behind the lists (#88), other people's wallpapers and the colors on replies ride along under the same patch and need no restart.
        assertEquals(Arrays.asList(Settings.AMOLED_BLACK, Settings.LIST_BACKGROUND, Settings.IGNORE_CHAT_WALLPAPERS, Settings.PLAIN_REPLIES), family.switches);
        assertFalse(Settings.IGNORE_CHAT_WALLPAPERS.defaultValue);
        assertFalse(Settings.IGNORE_CHAT_WALLPAPERS.rebootApp);
        assertFalse(Settings.PLAIN_REPLIES.defaultValue);
        assertFalse(Settings.PLAIN_REPLIES.rebootApp);
        assertFalse(Settings.AMOLED_BLACK.defaultValue);
        assertTrue(Settings.AMOLED_BLACK.rebootApp);
        assertFalse(Settings.LIST_BACKGROUND.defaultValue);
        assertFalse(Settings.LIST_BACKGROUND.rebootApp);
        assertEquals(40, (int) Settings.LIST_BACKGROUND_DIM.defaultValue);
        assertEquals(EnumSet.of(PatchFamily.Capability.LIST_BACKGROUND, PatchFamily.Capability.CHAT_WALLPAPERS, PatchFamily.Capability.PLAIN_REPLIES), family.expectedCapabilities());
        assertEquals("ignoreChatWallpapers", PatchFamily.Capability.CHAT_WALLPAPERS.statusMethod);
        assertTrue(PatchFamily.Capability.CHAT_WALLPAPERS.rowOnly);
        assertEquals("plainReplies", PatchFamily.Capability.PLAIN_REPLIES.statusMethod);
        assertTrue(PatchFamily.Capability.PLAIN_REPLIES.rowOnly);
        assertEquals("listBackground", PatchFamily.Capability.LIST_BACKGROUND.statusMethod);
        assertOnItsPage(family);
    }

    @Test
    public void dynamicColorsHasItsOwnOffByDefaultSwitchThatWaitsForARestart() {
        PatchFamily family = PatchFamily.DYNAMIC_COLORS;
        assertEquals("Dynamic colors", family.patchName);
        assertEquals(Collections.singletonList(Settings.DYNAMIC_COLORS), family.switches);
        assertFalse(Settings.DYNAMIC_COLORS.defaultValue);
        assertTrue(Settings.DYNAMIC_COLORS.rebootApp);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void systemFontHasItsOwnOffByDefaultSwitchThatWaitsForARestart() {
        PatchFamily family = PatchFamily.USE_SYSTEM_FONT;
        assertEquals("Use system font", family.patchName);
        // Use system emoji (#80) has a switch of its own, off by default.
        assertEquals(Arrays.asList(Settings.USE_SYSTEM_FONT, Settings.USE_SYSTEM_EMOJI), family.switches);
        assertFalse(Settings.USE_SYSTEM_FONT.defaultValue);
        assertTrue(Settings.USE_SYSTEM_FONT.rebootApp);
        // A font file of your own is the part a build can miss when Telegram builds its text another way (#79).
        assertEquals(EnumSet.of(PatchFamily.Capability.CUSTOM_FONT, PatchFamily.Capability.CODE_FONT,
                PatchFamily.Capability.SYSTEM_EMOJI), family.expectedCapabilities());
        assertEquals("customFont", PatchFamily.Capability.CUSTOM_FONT.statusMethod);
        assertEquals("systemEmoji", PatchFamily.Capability.SYSTEM_EMOJI.statusMethod);
        assertEquals(Boolean.FALSE, Settings.USE_SYSTEM_EMOJI.defaultValue);
        // Telegram keeps each emoji picture it unpacked for the rest of the process.
        assertTrue(Settings.USE_SYSTEM_EMOJI.rebootApp);
        assertEquals("", Settings.CUSTOM_FONT.defaultValue);
        assertTrue("the font is handed out once per start", Settings.CUSTOM_FONT.rebootApp);
        assertOnItsPage(family);
    }

    @Test
    public void greetingStickersHaveTheirOwnOffByDefaultSwitch() {
        PatchFamily family = PatchFamily.HIDE_GREETING_STICKERS;
        assertEquals("Hide greeting stickers", family.patchName);
        assertEquals(Collections.singletonList(Settings.HIDE_GREETING_STICKERS), family.switches);
        assertFalse(Settings.HIDE_GREETING_STICKERS.defaultValue);
        assertTrue(family.expectedCapabilities().isEmpty());
        assertOnItsPage(family);
    }

    @Test
    public void localControlsHaveIndependentOffByDefaultSwitchesAndExactCoverageWhilePaused() {
        Map<PatchFamily, Set<PatchFamily.Capability>> expected = new LinkedHashMap<>();
        expected.put(PatchFamily.NORMAL_PASTE, EnumSet.of(PatchFamily.Capability.COMPOSE_PLAIN_PASTE, PatchFamily.Capability.CAPTION_PLAIN_PASTE, PatchFamily.Capability.MENTION_BY_ID, PatchFamily.Capability.TEXT_REPLACEMENTS, PatchFamily.Capability.LENGTH_COUNTER, PatchFamily.Capability.MESSAGE_UNDO));
        expected.put(PatchFamily.SHOW_LOCAL_IDS, EnumSet.of(PatchFamily.Capability.PROFILE_LOCAL_IDS, PatchFamily.Capability.SPECIAL_CONTACTS,
                PatchFamily.Capability.REGISTRATION_DATE, PatchFamily.Capability.MEMBER_JOIN_DATES, PatchFamily.Capability.FORWARD_DATES,
                PatchFamily.Capability.FORWARD_COUNTS, PatchFamily.Capability.MEDIA_SIZES,
                PatchFamily.Capability.LOCAL_NAMES, PatchFamily.Capability.PROFILE_NAME_PRESS, PatchFamily.Capability.ADMIN_LIST,
                PatchFamily.Capability.PACK_CREATOR, PatchFamily.Capability.HIDDEN_PHOTOS));
        expected.put(PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS, EnumSet.of(PatchFamily.Capability.CHAT_DOUBLE_TAP_REACTION, PatchFamily.Capability.PREVIEW_DOUBLE_TAP_REACTION, PatchFamily.Capability.REACTION_ROWS, PatchFamily.Capability.REACTION_PICKER, PatchFamily.Capability.REACTION_SELECTION, PatchFamily.Capability.REACTION_CHATS, PatchFamily.Capability.EMOJI_PACK_NOTE));
        PatchFamily.inBuildForTests = expected.keySet();
        for (Map.Entry<PatchFamily, Set<PatchFamily.Capability>> entry : expected.entrySet()) {
            PatchFamily family = entry.getKey();
            assertEquals(entry.getValue(), family.expectedCapabilities());
            // Show user and chat IDs carries switches for the profile's data center, registration month, member join dates, forward dates, forward counts, file sizes on media and on stickers, Special contacts, Rename on this phone, Hide a person's profile picture, Copy profile names, the administrators list and Pack creator, and Use normal paste ones for mentions, text replacements, the length counter and undo.
            assertEquals(family == PatchFamily.SHOW_LOCAL_IDS ? 14 : family == PatchFamily.NORMAL_PASTE ? 5 : family == PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS ? 4 : 1, family.switches.size());
            // Double-tap reactions also carries the reaction row and picker switches.
            for (BooleanSetting setting : family.switches) assertFalse(setting.key, setting.defaultValue);
            for (PatchFamily.Capability only : entry.getValue()) {
                PatchFamily.capabilitiesForTests = EnumSet.of(only);
                assertEquals(EnumSet.of(only), family.installedCapabilities());
                family.switches.get(0).save(true);
                PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
                assertEquals(EnumSet.of(only), family.installedCapabilities());
                assertTrue(family.switches.get(0).savedValue());
                assertTrue(PatchFamily.reportLines(expected.keySet(), true).stream().anyMatch(line -> line.startsWith(family.patchName + " coverage: " + only.label)));
                PauseForTests.resume();
                family.switches.get(0).save(false);
            }
        }
    }

    /** The names are Morphe Manager's, so a report and the patch list say the same thing. */
    @Test
    public void everyRuntimePatchButTheSettingsEntryIsAFamily() throws Exception {
        JSONArray patches = new JSONObject(new String(Files.readAllBytes(patchesList().toPath()),
                StandardCharsets.UTF_8)).getJSONArray("patches");
        Set<String> listed = new TreeSet<>();
        for (int i = 0; i < patches.length(); i++) {
            JSONObject patch = patches.getJSONObject(i);
            String name = patch.getString("name");
            if ("Use registered Telegram API credentials".equals(name) || "Use registered Maps API key".equals(name)
                    || "HushTelegram icon and name".equals(name)) {
                assertFalse("patch-time choices must be optional", patch.getBoolean("use"));
                JSONArray options = patch.getJSONArray("options");
                Set<String> keys = new TreeSet<>();
                for (int option = 0; option < options.length(); option++) {
                    JSONObject input = options.getJSONObject(option);
                    String key = input.getString("key");
                    assertTrue("one option per key", keys.add(key));
                    if ("iconStyle".equals(key)) {
                        // A pick list whose default is the badge, so leaving it alone changes nothing.
                        assertTrue(input.getBoolean("required"));
                        assertEquals("hushtelegram", input.getString("default"));
                    } else {
                        assertFalse(input.getBoolean("required"));
                        assertTrue(input.isNull("default"));
                    }
                }
                // The checked-in list gains iconStyle when it's regenerated at release.
                if ("HushTelegram icon and name".equals(name)) keys.remove("iconStyle");
                Set<String> expected = "Use registered Telegram API credentials".equals(name)
                        ? new TreeSet<>(Arrays.asList("apiId", "apiHash"))
                        : Collections.singleton("Use registered Maps API key".equals(name) ? "apiKey" : "appName");
                assertEquals(expected, keys);
            } else if ("More app icons".equals(name)) {
                // More choices in Telegram's own App Icon picker, which is the switch for them.
                assertFalse("a patch that rebuilds resources must be optional", patch.getBoolean("use"));
                assertEquals(0, patch.getJSONArray("options").length());
            } else if ("Install as a separate app".equals(name)) {
                // A second app beside the first, which only patching can make and no switch can undo.
                assertFalse("a copy must be asked for", patch.getBoolean("use"));
                JSONArray options = patch.getJSONArray("options");
                assertEquals(2, options.length());
                assertEquals("packageName", options.getJSONObject(0).getString("key"));
                assertEquals("Default", options.getJSONObject(0).getString("default"));
                assertEquals("cloneAppName", options.getJSONObject(1).getString("key"));
                assertTrue(options.getJSONObject(1).isNull("default"));
            } else if ("Black and white launch logo".equals(name)) {
                // A resource the launch screen shows behind AMOLED black's switch, with no switch of its own.
                assertFalse("a patch that rebuilds resources must be optional", patch.getBoolean("use"));
                assertEquals(0, patch.getJSONArray("options").length());
                assertTrue(patch.getJSONArray("dependencies").toString().contains("\"AMOLED black\""));
            } else listed.add(patch.getString("name"));
        }
        assertTrue("the settings entry left the patch list", listed.remove("HushTelegram settings"));

        Set<String> families = new TreeSet<>();
        for (PatchFamily family : PatchFamily.values()) families.add(family.patchName);
        assertEquals(listed, families);
    }

    @Test
    public void aPatchWithNoSwitchSaysWhatOfItStaysIn() {
        for (PatchFamily family : PatchFamily.values()) {
            if (family.switches.isEmpty()) {
                assertNotNull(family.patchName + " has no switch, so Pause can't reach it", family.staysWhilePaused);
            }
        }
    }

    /**
     * Every family in this build has a switch, so none has a {@link PatchFamily#staysWhilePaused}
     * of its own, and a real build's summary is always null (asserted first, below). The rest of
     * this test substitutes one through {@link PatchFamily#staysWhilePausedForTests} to keep the
     * sentence-building logic, including its pluralization, covered.
     */
    @Test
    public void theStaysRowNamesWhatPauseCantReach() {
        assertNull("a build of switches alone has nothing that stays in",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS,
                        PatchFamily.DISABLE_ANALYTICS, PatchFamily.DISABLE_UPDATE_CHECKS)));

        // Each item names the patch Morphe Manager lists it under, so the reader knows which one
        // to leave out.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored message cache cleared when you patched");
        assertEquals("The sponsored message cache cleared when you patched (" + L10n.isolate("Hide ads")
                        + "). It was set when you patched, so Pause can't turn it off. To get rid of it, patch again "
                        + "without that patch.",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS)));

        Map<PatchFamily, String> two = new LinkedHashMap<>();
        two.put(PatchFamily.HIDE_ADS, "the sponsored message cache cleared when you patched");
        two.put(PatchFamily.DISABLE_ANALYTICS, "the device stats endpoint rewritten when you patched");
        PatchFamily.staysWhilePausedForTests = two;
        assertEquals("The sponsored message cache cleared when you patched (" + L10n.isolate("Hide ads")
                        + ") and the device stats endpoint rewritten when you patched ("
                        + L10n.isolate("Disable analytics")
                        + "). They were set when you patched, so Pause can't turn them off. To get rid of one, patch "
                        + "again without the patch named in brackets after it.",
                PatchFamily.staysWhilePausedSummary(EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.DISABLE_ANALYTICS)));

        String everything = PatchFamily.staysWhilePausedSummary(EnumSet.allOf(PatchFamily.class));
        for (Map.Entry<PatchFamily, String> entry : two.entrySet()) {
            assertTrue(entry.getKey().patchName + " is missing from: " + everything,
                    everything.toLowerCase().contains(entry.getValue().toLowerCase()));
            assertTrue(entry.getKey().patchName + " isn't named in: " + everything,
                    everything.contains("(" + L10n.isolate(entry.getKey().patchName) + ")"));
        }
        // DISABLE_UPDATE_CHECKS has no override here, so it contributes nothing of its own.
        assertFalse(everything, everything.contains(L10n.isolate(PatchFamily.DISABLE_UPDATE_CHECKS.patchName)));
    }

    @Test
    public void theReportSaysWhatASwitchRunsAndWhatStaysIn() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.DISABLE_ANALYTICS);
        PatchFamily.inBuildForTests = build;
        Settings.DISABLE_ANALYTICS.save(false);

        List<String> running = PatchFamily.reportLines(build, false);
        assertEquals(Arrays.asList(
                "Hide ads: on (hushtelegram_hide_ads=on)",
                "Disable analytics: on (hushtelegram_disable_analytics=off, hushtelegram_ghost_mode=off, "
                        + "hushtelegram_ghost_read_receipts=on, hushtelegram_ghost_stories=on, hushtelegram_ghost_typing=off, hushtelegram_ghost_online=off, hushtelegram_ghost_button=off, hushtelegram_ghost_read_after_send=off, hushtelegram_ghost_reads_button=off, hushtelegram_ghost_chats=off, hushtelegram_fake_typing=off, hushtelegram_receive_only=off, hushtelegram_power_off_accounts=off, hushtelegram_instant_lock=off, hushtelegram_quiet_sign_up=off, hushtelegram_duress_wipe=off, hushtelegram_clean_sent_photos=off, hushtelegram_decoy_accounts=off)",
                "not in this build: Hide Stories, Hide recommendations, Hide Premium, gifts and Stars, Hide promotional banners, Hide sponsored proxy channel, Hide popular apps, Hide contacts on Telegram, Hide greeting stickers, Disable chat swipe actions, Disable pull to next channel, Use normal paste, Show user and chat IDs, Disable double-tap reactions, Quiet contacts nag, Holiday look all year, Use system font, AMOLED black, Dynamic colors, Hide translate bar, Exact numbers, Reveal spoilers, Hide keyboard on scroll, Keep videos muted on volume keys, Swipe back on profiles, Hide phone number, Message times with seconds, Allow chat blur on slower phones, Play voice messages one at a time, Turn off haptic feedback, Turn off reaction effects, Hide folder tab counters, Hide sender names when forwarding, Voice messages in the music player, Silence people outside your contacts, Disable pull to archive, Start the camera on the rear lens, Hide gallery camera tile, Hide time on stickers, Change sticker size, Ignore mentions in muted chats, Hide blocked users in groups, Hide messages by keyword, Hide Telegram Features and Invite Friends, Add Repeat to the message menu, Keep deleted messages, Ask before sending a sticker, Translate with an outside service, Hide channel bar buttons, Hide Send as button, Hide Contacts tab, Faster downloads, Save downloaded files, Folders by chat type, Disable call debug upload, Disable draft link previews, Gallery camera on tap, Open links externally, Strip link tracking, Disable update checks, Repair Firebase push registration, UnifiedPush notifications, Test server sign-in, Bot token sign-in, "
                        + "Suppress screenshot notification, Bypass channel restrictions, "
                        + "Bypass integrity check, Auto-forwarding rules, Never send an uncropped photo, Keep captions with their photos, Proxy in the chat list menu, Free proxies, My messages, Text direction, Lyrics and song dates, Chat preview buttons",
                "Hide ads coverage: channel ads, video ads, search ads",
                "Disable analytics coverage: channel read metrics, Premium promo views, Premium promo taps, Premium promo accepts, Premium promo failures, dual camera reports, read receipts and story views, receive only mode, powering off accounts, instant lock, quiet sign-up, the device in Active sessions, account deletion, duress passcode, photos sent as files, decoy accounts"),
                running);

        // Every family in this build has a switch, but the line still has room, after the switch's
        // own state, for something a patch set that Pause can't reach. staysWhilePausedForTests
        // substitutes one, since no family here needs it for real.
        PatchFamily.staysWhilePausedForTests = Collections.singletonMap(PatchFamily.HIDE_ADS,
                "the sponsored message cache cleared when you patched");
        assertEquals("Hide ads: on (hushtelegram_hide_ads=on); stays in while paused: "
                        + "the sponsored message cache cleared when you patched",
                PatchFamily.reportLines(build, false).get(0));

        List<String> paused = PatchFamily.reportLines(build, true);
        assertEquals("Hide ads: disabled while paused (saved hushtelegram_hide_ads=on); stays in while paused: "
                + "the sponsored message cache cleared when you patched", paused.get(0));
        assertEquals("Disable analytics: disabled while paused (saved hushtelegram_disable_analytics=off, "
                        + "hushtelegram_ghost_mode=off, hushtelegram_ghost_read_receipts=on, hushtelegram_ghost_stories=on, hushtelegram_ghost_typing=off, hushtelegram_ghost_online=off, hushtelegram_ghost_button=off, hushtelegram_ghost_read_after_send=off, hushtelegram_ghost_reads_button=off, hushtelegram_ghost_chats=off, hushtelegram_fake_typing=off, hushtelegram_receive_only=off, hushtelegram_power_off_accounts=off, hushtelegram_instant_lock=off, hushtelegram_quiet_sign_up=off, hushtelegram_duress_wipe=off, hushtelegram_clean_sent_photos=off, hushtelegram_decoy_accounts=off)",
                paused.get(1));
        assertEquals(running.get(2), paused.get(2));
        assertEquals("Pause must keep patch-time coverage facts", running.subList(3, 5), paused.subList(3, 5));
    }

    @Test
    public void partialCoverageNamesEveryMissingTargetInTheReportWhileOffAndPaused() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.HIDE_ADS, PatchFamily.DISABLE_ANALYTICS);
        PatchFamily.inBuildForTests = build;
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.CHANNEL_ADS,
                PatchFamily.Capability.READ_METRICS);
        List<String> running = PatchFamily.reportLines(build, false);
        assertTrue(running.toString(), running.contains("Hide ads coverage: channel ads; missing: video ads, search ads"));
        assertTrue(running.toString(), running.contains("Disable analytics coverage: channel read metrics; missing: Premium promo views, Premium promo taps, Premium promo accepts, Premium promo failures, dual camera reports, read receipts and story views, receive only mode, powering off accounts, instant lock, quiet sign-up, the device in Active sessions, account deletion, duress passcode, photos sent as files, decoy accounts"));
        Settings.HIDE_ADS.save(false);
        Settings.DISABLE_ANALYTICS.save(false);
        List<String> disabled = PatchFamily.reportLines(build, false);
        assertEquals(running.subList(3, 5), disabled.subList(3, 5));
        assertEquals(running.subList(3, 5), PatchFamily.reportLines(build, true).subList(3, 5));

        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        List<String> none = PatchFamily.reportLines(build, false);
        assertTrue(none.toString(), none.contains("Hide ads coverage: none; missing: channel ads, video ads, search ads"));
        assertTrue(none.toString(), none.contains("Disable analytics coverage: none; missing: channel read metrics, Premium promo views, Premium promo taps, Premium promo accepts, Premium promo failures, dual camera reports, read receipts and story views, receive only mode, powering off accounts, instant lock, quiet sign-up, the device in Active sessions, account deletion, duress passcode, photos sent as files, decoy accounts"));
    }

    /** A target that only adds its own row leaves the switch working, so its description and report say so. */
    @Test
    public void aMissingRowOnlyTargetKeepsTheSwitchDescriptionAndIsNamedMissingInTheReport() {
        Set<PatchFamily> build = EnumSet.of(PatchFamily.SAVE_DOWNLOADS, PatchFamily.FASTER_DOWNLOADS, PatchFamily.HIDE_ADS);
        PatchFamily.inBuildForTests = build;
        PatchFamily.capabilitiesForTests = EnumSet.noneOf(PatchFamily.Capability.class);
        assertEquals("usual", PatchFamily.SAVE_DOWNLOADS.coverageSummary("usual"));
        assertEquals("usual", PatchFamily.FASTER_DOWNLOADS.coverageSummary("usual"));
        assertEquals("This patched app doesn't change " + L10n.join(Arrays.asList("channel ads", "video ads", "search ads")) + ".",
                PatchFamily.HIDE_ADS.coverageSummary("usual"));
        List<String> report = PatchFamily.reportLines(build, false);
        assertTrue(report.toString(), report.contains(
                "Save downloaded files coverage: switch only; missing: gallery folder for saved photos and videos, camera photos and automatic saves in the gallery folder, "
                        + "Telegram's own files in internal storage, the choice of folders in shared storage, file icons and thumbnails in chats, "
                        + "file icons and thumbnails in Shared media, file types and search in Shared media, how files you already have show up, files that share a name"));
        assertTrue(report.toString(), report.contains(
                "Faster downloads coverage: switch only; missing: automatic downloads on Data Saver, uploads, download manager, "
                        + "photos and videos in their best quality, stories in their best quality, posting stories in the best quality, ultra lite mode, the download speed limit"));
        assertTrue(report.toString(), report.contains("Hide ads coverage: none; missing: channel ads, video ads, search ads"));

        // Plus Messenger's own storage rows (#125) are only in a Plus build: named when there, never missing.
        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.PLUS_STORAGE_ROWS);
        report = PatchFamily.reportLines(build, false);
        assertTrue(report.toString(), report.contains(
                "Save downloaded files coverage: Plus Messenger's own storage folder settings; missing: gallery folder for saved photos and videos, camera photos and automatic saves in the gallery folder, "
                        + "Telegram's own files in internal storage, the choice of folders in shared storage, file icons and thumbnails in chats, "
                        + "file icons and thumbnails in Shared media, file types and search in Shared media, how files you already have show up, files that share a name"));

        PatchFamily.capabilitiesForTests = EnumSet.of(PatchFamily.Capability.GALLERY_FOLDER,
                PatchFamily.Capability.DATA_SAVER_DOWNLOADS);
        report = PatchFamily.reportLines(build, false);
        assertTrue(report.toString(), report.contains("Save downloaded files coverage: gallery folder for saved photos and videos; "
                + "missing: camera photos and automatic saves in the gallery folder, Telegram's own files in internal storage, the choice of folders in shared storage, file icons and thumbnails in chats, "
                + "file icons and thumbnails in Shared media, file types and search in Shared media, how files you already have show up, files that share a name"));
        assertTrue(report.toString(), report.contains("Faster downloads coverage: automatic downloads on Data Saver; missing: uploads, download manager, "
                + "photos and videos in their best quality, stories in their best quality, posting stories in the best quality, ultra lite mode, the download speed limit"));
    }

    /**
     * A paused export marks the Hook status lines of the families a switch runs. Every family in
     * this build has one, so registerDiagnostics() exempts none of them: each invoked family's line
     * gets the mark. The exemption itself, for a family with no switch, is HookStatus's own and is
     * covered directly in HookStatusTest, since no family here can drive it.
     */
    @Test
    public void aPausedExportMarksEveryFamilyASwitchRuns() {
        HookStatus.clear();
        PatchFamily.registerDiagnostics();
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        HookStatus.invoked(FamilyNames.DISABLE_ANALYTICS);

        List<String> lines = HookStatus.report(" (paused)");
        assertTrue(String.join("\n", lines),
                lines.contains("Hide ads: invoked 1, 0 found, 0 missing (paused)"));
        assertTrue(String.join("\n", lines),
                lines.contains("Disable analytics: invoked 1, 0 found, 0 missing (paused)"));
    }

    /** The section goes through the redactor like every other one, and has to come out whole. */
    @Test
    public void theExportCarriesTheSectionWhole() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        LogBufferManager.registerReportSection(PatchFamily.REPORT);
        // A paused process always makes a report, so nothing else has to go wrong first.
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);

        String report = LogBufferManager.buildExportText();
        assertTrue(report, report.contains("\n[PATCHES]\n"));
        assertTrue(report, report.contains("what was set when patching stays in"));
        for (String line : PatchFamily.reportLines(EnumSet.allOf(PatchFamily.class), true)) {
            assertTrue("the export changed or lost \"" + line + "\":\n" + report, report.contains("\n" + line + "\n"));
        }
    }

    /**
     * Every switch sits on the page named for its Morphe Manager category, so a patch is found
     * under the same name in both, and the description Manager shows sends the reader there.
     */
    @Test
    public void everySwitchIsOnThePageItsManagerCategoryNamesAndTheDescriptionSaysSo() throws Exception {
        Map<String, String> descriptions = ManagerCategories.descriptions();
        List<String> wrong = new java.util.ArrayList<>();
        for (PatchFamily family : PatchFamily.values()) {
            String expected = ManagerCategories.pageOf(family);
            PatchFamily.Page page = PatchFamily.Page.of(family);
            String actual = page != null ? page.title : family == PatchFamily.OPEN_EXTERNAL_LINKS
                    || family == PatchFamily.STRIP_LINK_TRACKING ? "Links" : family == PatchFamily.DISABLE_UPDATE_CHECKS
                    ? "Updates" : null;
            if (!expected.equals(actual)) wrong.add(family + " is on " + actual + ", not " + expected);
            // Every page, Links and Updates too, opens from the list on the home page.
            String path = "HushTelegram settings > " + expected;
            String description = descriptions.get(family.patchName);
            if (description.contains("HushTelegram settings >") && !description.contains(path + ".")
                    && !description.contains(path + ",")) {
                wrong.add(family.patchName + "'s description doesn't send the reader to " + path);
            }
        }
        assertEquals(Collections.emptyList(), wrong);
        // Each page in the order the screen draws them, and every page holds something.
        List<String> order = new java.util.ArrayList<>();
        for (PatchFamily.Page page : PatchFamily.Page.values()) {
            order.add(page.title);
            assertFalse(page.title, page.families.isEmpty());
        }
        assertEquals(ManagerCategories.PAGE_ORDER, order);
    }

    /**
     * The two long pages are split into groups, and every family on them is in exactly one group of
     * its own page, so no switch drops out of a page or shows twice. The short pages aren't split.
     */
    @Test
    public void everyFamilyOnTheLongPagesSitsInExactlyOneGroupOfItsPage() {
        Map<PatchFamily, PatchFamily.Group> placed = new java.util.EnumMap<>(PatchFamily.class);
        for (PatchFamily.Group group : PatchFamily.Group.values()) {
            assertFalse(group.title, group.families.isEmpty());
            assertTrue(group + " is on " + group.page, group.page == PatchFamily.Page.CONVERSATIONS
                    || group.page == PatchFamily.Page.LOOK);
            for (PatchFamily family : group.families) {
                assertEquals(family + " is in " + group + " on another page", group.page, PatchFamily.Page.of(family));
                assertNull(family + " is in two groups", placed.put(family, group));
                assertSame(group, PatchFamily.Group.of(family));
                for (BooleanSetting setting : family.switches) assertSame(family, PatchFamily.Group.owner(setting.key));
            }
        }
        for (PatchFamily.Page page : new PatchFamily.Page[]{PatchFamily.Page.CONVERSATIONS, PatchFamily.Page.LOOK}) {
            for (PatchFamily family : page.families) assertNotNull(family + " is in no group", placed.get(family));
        }
        assertNull(PatchFamily.Group.of(PatchFamily.HIDE_ADS));
        assertNull(PatchFamily.Group.owner(Settings.MESSAGE_FILTERS_GROUPS.key));
        // Each heading is looked up by its English text, and no two headings read alike.
        Set<String> titles = new HashSet<>();
        for (PatchFamily.Group group : PatchFamily.Group.values()) {
            assertEquals(group.title, group.label());
            assertTrue(group.title + " twice", titles.add(group.title));
        }
    }

    private static void assertOnItsPage(PatchFamily family) {
        try {
            assertEquals(ManagerCategories.pageOf(family), PatchFamily.Page.of(family).title);
        } catch (Exception unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    /** patches-list.json at the repository root, found from wherever Gradle runs the test. */
    private static File patchesList() {
        return ManagerCategories.patchesList();
    }
}
