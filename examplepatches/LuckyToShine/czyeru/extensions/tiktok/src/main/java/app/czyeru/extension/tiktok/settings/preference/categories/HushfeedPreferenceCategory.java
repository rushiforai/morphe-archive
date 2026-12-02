package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.preference.InputTextPreference;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.interaction.TapConfirmation;
import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;

/** Settings of the patches ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed). */
@SuppressWarnings("deprecation")
public final class HushfeedPreferenceCategory extends ConditionalPreferenceCategory {
    public HushfeedPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Hushfeed features");
    }

    /** Whether any ported patch is in this build. */
    public static boolean anyIncluded() {
        return SettingsStatus.keepFavoritesTabEnabled
                || SettingsStatus.exactCountsEnabled
                || SettingsStatus.expandActivityListEnabled
                || SettingsStatus.copyIdsEnabled
                || SettingsStatus.blockAuthorEnabled
                || SettingsStatus.commentToolsEnabled
                || SettingsStatus.doubleTapEnabled
                || SettingsStatus.turnOffHapticsEnabled
                || SettingsStatus.screenTransitionsEnabled
                || SettingsStatus.cameraBrightnessEnabled
                || SettingsStatus.duetStitchEnabled
                || SettingsStatus.hdUploadEnabled
                || SettingsStatus.launcherShortcutsEnabled
                || SettingsStatus.lengthLimitsEnabled
                || SettingsStatus.searchAutoplayEnabled
                || SettingsStatus.appLanguageEnabled
                || SettingsStatus.passkeySignInEnabled
                || SettingsStatus.remoteConfigFreezeEnabled
                || SettingsStatus.skipSplashAdEnabled
                || SettingsStatus.sensitiveWarningsEnabled
                || SettingsStatus.checkYourSourcesEnabled
                || SettingsStatus.unverifiedNoticesEnabled
                || SettingsStatus.authorRegionEnabled
                || SettingsStatus.engagementRateEnabled
                || SettingsStatus.hideSoundPageButtonsEnabled
                || SettingsStatus.profileShortcutsEnabled
                || SettingsStatus.profileTabsEnabled
                || SettingsStatus.profileMenuCellsEnabled
                || SettingsStatus.profileThoughtsEnabled
                || SettingsStatus.thoughtsSwitchEnabled
                || SettingsStatus.addBioEnabled
                || SettingsStatus.profileTipsEnabled
                || SettingsStatus.hideCommentEggsEnabled
                || SettingsStatus.commentsFullHeightEnabled
                || SettingsStatus.hideSearchSuggestionsEnabled
                || SettingsStatus.smallerTextSizesEnabled
                || SettingsStatus.confirmInteractionsEnabled
                || SettingsStatus.longPressEnabled
                || SettingsStatus.swipeLeftEnabled
                || SettingsStatus.seenVideoFilterEnabled
                || SettingsStatus.soundPageBlockEnabled
                || SettingsStatus.commenterDetailsEnabled;
    }

    /** How many of the ported switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.keepFavoritesTabEnabled && Settings.KEEP_FAVORITES_TAB.get()) on++;
        if (SettingsStatus.keepFavoritesTabEnabled && Settings.DARK_QUICK_FAVORITES.get()) on++;
        if (SettingsStatus.exactCountsEnabled && Settings.SHOW_EXACT_COUNTS.get()) on++;
        if (SettingsStatus.expandActivityListEnabled && Settings.EXPAND_ACTIVITY_LIST.get()) on++;
        if (SettingsStatus.copyIdsEnabled && Settings.COPY_IDS.get()) on++;
        if (SettingsStatus.blockAuthorEnabled) {
            for (BooleanSetting setting : new BooleanSetting[]{Settings.BLOCK_AUTHOR_BUTTON,
                    Settings.NO_RESUME_ON_FOREGROUND, Settings.PAUSE_FIRST_VIDEO, Settings.KEEP_PAUSED_ON_RETURN}) {
                if (setting.get()) on++;
            }
        }
        if (SettingsStatus.notInterestedEnabled && Settings.NOT_INTERESTED_BUTTON.get()) on++;
        if (SettingsStatus.commentToolsEnabled) {
            for (BooleanSetting setting : new BooleanSetting[]{Settings.PAUSE_ON_COMMENTS, Settings.COMMENT_KEYWORD_FILTER, Settings.HIDE_COMMENT_MEDIA, Settings.HIDE_SPAM_COMMENTS, Settings.HIDE_COMMENT_POLLS, Settings.SHOW_POLL_RESULTS, Settings.HIDE_COMMENT_REPLY_PREVIEWS, Settings.HIDE_COMMENT_SURVEYS, Settings.HIDE_COMMENT_BOX_BUTTONS, Settings.HIDE_COMMENT_LIKE_COUNT, Settings.HIDE_COMMENT_DISLIKE, Settings.LARGER_COMMENT_LIKE_TARGET, Settings.BLOCK_FROM_COMMENT, Settings.BLOCK_FROM_COMMENT_MENU, Settings.COMMENT_SEARCH, Settings.COMMENT_SEARCH_FOLDED, Settings.COMMENT_LINKS, Settings.CAPTION_OPENS_COMMENTS, Settings.CAPTION_ABOVE_COMMENTS, Settings.HIDE_COMMENT_SEARCH_SUGGESTIONS, Settings.COMPACT_COMMENT_HEADER}) {
                if (setting.get()) on++;
            }
        }
        if (SettingsStatus.doubleTapEnabled && Settings.DOUBLE_TAP_SPLIT_ZONES.get()) on++;
        if (SettingsStatus.turnOffHapticsEnabled && Settings.TURN_OFF_HAPTICS.get()) on++;
        if (SettingsStatus.screenTransitionsEnabled && Settings.TURN_OFF_SCREEN_TRANSITIONS.get()) on++;
        if (SettingsStatus.cameraBrightnessEnabled && Settings.KEEP_CAMERA_BRIGHTNESS.get()) on++;
        if (SettingsStatus.duetStitchEnabled && Settings.ALLOW_DUET_AND_STITCH.get()) on++;
        if (SettingsStatus.duetStitchEnabled && Settings.ALLOW_ADD_TO_STORY.get()) on++;
        if (SettingsStatus.hdUploadEnabled && Settings.ALWAYS_UPLOAD_HD.get()) on++;
        if (SettingsStatus.launcherShortcutsEnabled && Settings.HIDE_LAUNCHER_SHORTCUTS.get()) on++;
        if (SettingsStatus.lengthLimitsEnabled && Settings.LIFT_LENGTH_LIMITS.get()) on++;
        if (SettingsStatus.searchAutoplayEnabled && Settings.STOP_SEARCH_AUTOPLAY.get()) on++;
        if (SettingsStatus.appLanguageEnabled && Settings.KEEP_APP_LANGUAGE.get()) on++;
        if (SettingsStatus.passkeySignInEnabled && Settings.SKIP_PASSKEY_SIGN_IN.get()) on++;
        if (SettingsStatus.remoteConfigFreezeEnabled && Settings.FREEZE_REMOTE_CONFIG.get()) on++;
        if (SettingsStatus.skipSplashAdEnabled && Settings.SKIP_SPLASH_AD.get()) on++;
        if ((SettingsStatus.sensitiveWarningsEnabled) && Settings.HIDE_SENSITIVE_WARNINGS.get()) on++;
        if ((SettingsStatus.checkYourSourcesEnabled) && Settings.HIDE_CHECK_YOUR_SOURCES.get()) on++;
        if ((SettingsStatus.unverifiedNoticesEnabled) && Settings.HIDE_UNVERIFIED_NOTICES.get()) on++;
        if ((SettingsStatus.authorRegionEnabled) && Settings.SHOW_AUTHOR_REGION.get()) on++;
        if ((SettingsStatus.authorRegionEnabled) && Settings.REGION_AS_FLAG.get()) on++;
        if ((SettingsStatus.authorRegionEnabled) && Settings.REGION_FLAG_WITH_CODE.get()) on++;
        if ((SettingsStatus.engagementRateEnabled) && Settings.SHOW_ENGAGEMENT_RATE.get()) on++;
        if ((SettingsStatus.hideSoundPageButtonsEnabled) && Settings.HIDE_SOUND_PAGE_BUTTONS.get()) on++;
        if ((SettingsStatus.profileMenuCellsEnabled) && Settings.HIDE_PROFILE_MENU_BALANCE.get()) on++;
        if ((SettingsStatus.profileMenuCellsEnabled) && Settings.HIDE_PROFILE_MENU_MINIS_ICONS.get()) on++;
        if ((SettingsStatus.profileThoughtsEnabled) && Settings.HIDE_PROFILE_THOUGHTS.get()) on++;
        if ((SettingsStatus.thoughtsSwitchEnabled) && Settings.ENABLE_THOUGHTS.get()) on++;
        if ((SettingsStatus.addBioEnabled || SettingsStatus.profileTipsEnabled) && Settings.HIDE_ADD_BIO.get()) on++;
        if ((SettingsStatus.hideCommentEggsEnabled) && Settings.HIDE_COMMENT_EGGS.get()) on++;
        if ((SettingsStatus.commentsFullHeightEnabled) && Settings.COMMENTS_FULL_HEIGHT.get()) on++;
        if ((SettingsStatus.hideSearchSuggestionsEnabled) && Settings.HIDE_SEARCH_SUGGESTIONS.get()) on++;
        if ((SettingsStatus.hideSearchSuggestionsEnabled) && Settings.HIDE_SEARCH_REWARDS.get()) on++;
        if ((SettingsStatus.hideSearchSuggestionsEnabled) && Settings.DISCOVER_SEARCH_BAR_ONLY.get()) on++;
        if ((SettingsStatus.smallerTextSizesEnabled) && Settings.SMALLER_TEXT_SIZES.get()) on++;
        if ((SettingsStatus.confirmInteractionsEnabled) && Settings.CONFIRM_FOLLOW.get()) on++;
        if ((SettingsStatus.confirmInteractionsEnabled) && Settings.CONFIRM_LIKE.get()) on++;
        if ((SettingsStatus.confirmInteractionsEnabled) && Settings.CONFIRM_COMMENT_LIKE.get()) on++;
        if ((SettingsStatus.confirmInteractionsEnabled) && Settings.CONFIRM_STORY_LIKE.get()) on++;
        if ((SettingsStatus.confirmInteractionsEnabled) && Settings.CONFIRM_QUICK_REPOST.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.LONG_PRESS_SIDES_ONLY.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.LONG_PRESS_FULL_MENU_ON_PROFILES.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.LONG_PRESS_FULL_MENU_IN_SEARCH.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.LONG_PRESS_COMPACT_MENU.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.EDGE_SEEK.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.RAIL_HOLD_COMMENT.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.RAIL_HOLD_SHARE.get()) on++;
        if ((SettingsStatus.longPressEnabled) && Settings.RAIL_HOLD_FAVORITES.get()) on++;
        if ((SettingsStatus.seenVideoFilterEnabled) && Settings.HIDE_SEEN_VIDEOS.get()) on++;
        if ((SettingsStatus.soundPageBlockEnabled && SettingsStatus.feedFilterEnabled) && Settings.SOUND_PAGE_BLOCK_BUTTON.get()) on++;
        if ((SettingsStatus.commenterDetailsEnabled) && Settings.SHOW_COMMENTER_HANDLE.get()) on++;
        if ((SettingsStatus.commenterDetailsEnabled) && Settings.SHOW_COMMENTER_REGION.get()) on++;
        if ((SettingsStatus.commenterDetailsEnabled) && Settings.COLOR_COMMENTER_NAMES.get()) on++;
        return on;
    }

    @Override
    public boolean getSettingsStatus() {
        return anyIncluded();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.keepFavoritesTabEnabled) {
            addPreference(group(context, "Favorites"));
            addPreference(new TogglePreference(
                    context,
                    "Keep the Favorites tab",
                    "Keep the Favorites tab and your saved videos on your profile when TikTok tries "
                            + "out a version of the app that hides them. Requires restart.",
                    Settings.KEEP_FAVORITES_TAB
            ));
            addPreference(new TogglePreference(
                    context,
                    "Dark collections popup",
                    "Draw the collections popup you get by holding the Favorites button dark when "
                            + "TikTok is in dark mode.",
                    Settings.DARK_QUICK_FAVORITES
            ));
        }
        if (SettingsStatus.exactCountsEnabled || SettingsStatus.copyIdsEnabled) {
            addPreference(group(context, "Feed and profiles"));
        }
        if (SettingsStatus.exactCountsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show exact counts",
                    "Show likes, comments and other counts as full numbers, like 1,234,567 instead of 1.2M.",
                    Settings.SHOW_EXACT_COUNTS
            ));
        }
        if (SettingsStatus.copyIdsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Copy bio and IDs",
                    "Long-press a bio to copy it, and get share sheet buttons that copy a display name, username, user ID or video ID.",
                    Settings.COPY_IDS
            ));
        }
        if (SettingsStatus.blockAuthorEnabled || SettingsStatus.notInterestedEnabled) {
            addPreference(group(context, "Buttons on videos"));
        }
        if (SettingsStatus.blockAuthorEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show the block button on videos",
                    "Block the creator in one tap. Once TikTok confirms, skip to the next video. "
                            + "A small Unblock button appears at the top left for two seconds. "
                            + "You can also unblock later in TikTok's Privacy > Blocked accounts. "
                            + "Long-press a button to move it.",
                    Settings.BLOCK_AUTHOR_BUTTON
            ));
        }
        if (SettingsStatus.notInterestedEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show the Not interested button",
                    "Add a button beside the block control that tells TikTok you're not interested "
                            + "in the current video.",
                    Settings.NOT_INTERESTED_BUTTON
            ));
        }
        if (SettingsStatus.doubleTapEnabled) {
            addPreference(group(context, "Double tap"));
            String[] labels = {"TikTok default (like)", "Do nothing", "Like or unlike the video", "Open comments",
                    "Copy the video link", "Copy the sound link", "Find the sound on YouTube Music",
                    "Open the search page"};
            String[] values = {"default", "nothing", "like_toggle", "comments",
                    "copy_link", "copy_sound_link", "youtube_music", "open_search"};
            addPreference(new ChoicePreference(context, "Double tap", Settings.DOUBLE_TAP_ACTION, labels, values));
            addPreference(new TogglePreference(
                    context,
                    "Double tap by corner",
                    "Give each quarter of the video its own double tap choice. The Double tap row above "
                            + "is used while this is off.",
                    Settings.DOUBLE_TAP_SPLIT_ZONES
            ));
            addPreference(new ChoicePreference(context, "Top left double tap",
                    Settings.DOUBLE_TAP_TOP_LEFT_ACTION, labels, values));
            addPreference(new ChoicePreference(context, "Top right double tap",
                    Settings.DOUBLE_TAP_TOP_RIGHT_ACTION, labels, values));
            addPreference(new ChoicePreference(context, "Bottom left double tap",
                    Settings.DOUBLE_TAP_BOTTOM_LEFT_ACTION, labels, values));
            addPreference(new ChoicePreference(context, "Bottom right double tap",
                    Settings.DOUBLE_TAP_BOTTOM_RIGHT_ACTION, labels, values));
        }
        if (SettingsStatus.blockAuthorEnabled || SettingsStatus.commentToolsEnabled) {
            addPreference(group(context, "Pausing"));
        }
        if (SettingsStatus.commentToolsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Pause the video while comments are open",
                    "Pauses the video behind the comment sheet while you read. "
                            + "It plays on from the same spot when the sheet closes.",
                    Settings.PAUSE_ON_COMMENTS
            ));
        }
        if (SettingsStatus.blockAuthorEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Don't start the feed on returning",
                    "The feed waits for one tap before it starts playing again when you come back "
                            + "to the app. Messages, profiles and search are still one tap away.",
                    Settings.NO_RESUME_ON_FOREGROUND
            ));
            addPreference(new TogglePreference(
                    context,
                    "Don't start the first video",
                    "When you open TikTok from its icon, the first video in the feed waits for one tap "
                            + "before it plays. A link, a notification or a shortcut opens as usual.",
                    Settings.PAUSE_FIRST_VIDEO
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep a paused video paused",
                    "A video you paused stays paused when you come back to the app instead of "
                            + "starting again. One you left playing starts as usual. "
                            + "It works on Android 10 and newer.",
                    Settings.KEEP_PAUSED_ON_RETURN
            ));
        }
        if (SettingsStatus.commentToolsEnabled) {
            addPreference(group(context, "Comments"));
            addPreference(new TogglePreference(context, "Filter comments by keyword",
                    "Hide comments that contain any of the words below, or that come from the accounts below.",
                    Settings.COMMENT_KEYWORD_FILTER));
            addPreference(new InputTextPreference(context, "Blocked comment words",
                    "Separate words with commas. A comment is hidden if it contains any of them. Capital letters don't matter. Write \"a\" & \"b\" to need both phrases, or \"a\" !& \"b\" to need the first without the second.",
                    Settings.COMMENT_BLOCKED_KEYWORDS));
            addPreference(new InputTextPreference(context, "Hidden commenters",
                    "Separate usernames or display names with commas. Their comments are hidden.",
                    Settings.COMMENT_BLOCKED_USERS));
            addPreference(new TogglePreference(context, "Hide picture comments",
                    "Hide comments made of an image or a sticker instead of words.",
                    Settings.HIDE_COMMENT_MEDIA));
            addPreference(new TogglePreference(context, "Hide spam comments",
                    "Hide comments that send you to a profile, a bio link, a website or a messenger, or offer free followers. Your own comments stay, and so do the creator's and the ones they pinned or liked.",
                    Settings.HIDE_SPAM_COMMENTS));
            addPreference(new TogglePreference(context, "Hide comment polls",
                    "Hide voting cards and poll results above the comments, including polls that have ended.",
                    Settings.HIDE_COMMENT_POLLS));
            addPreference(new TogglePreference(context, "Show poll results before voting",
                    "A comment poll shows how many picked each answer before you vote. Tapping an answer still votes.",
                    Settings.SHOW_POLL_RESULTS));
            addPreference(new TogglePreference(context, "Hide reply previews",
                    "Don't open a reply under each comment. View replies still shows all of them.",
                    Settings.HIDE_COMMENT_REPLY_PREVIEWS));
            addPreference(new TogglePreference(context, "Hide comment surveys",
                    "Hide the question cards TikTok sometimes puts in a comment list to ask what you think.",
                    Settings.HIDE_COMMENT_SURVEYS));
            addPreference(new TogglePreference(context, "Hide comment box buttons",
                    "Hide the photo, @ and gift buttons in the box where you write a comment. Emoji and sending work as before.",
                    Settings.HIDE_COMMENT_BOX_BUTTONS));
            addPreference(new TogglePreference(context, "Hide like counts on comments",
                    "Hide the number beside the heart on each comment. The heart still works. Requires restart.",
                    Settings.HIDE_COMMENT_LIKE_COUNT));
            addPreference(new TogglePreference(context, "Hide the thumbs down on comments",
                    "Hide the thumbs down beside the heart on each comment. It stays while Thumbs down blocks the commenter is on. Requires restart.",
                    Settings.HIDE_COMMENT_DISLIKE));
            addPreference(new TogglePreference(context, "Easier comment likes",
                    "Makes the heart easier to tap by using the empty space around it. Requires restart.",
                    Settings.LARGER_COMMENT_LIKE_TARGET));
            addPreference(new TogglePreference(context, "Thumbs down blocks the commenter",
                    "The thumbs down on each comment blocks the commenter instead of disliking. Their comments leave the list right away and an undo banner follows.",
                    Settings.BLOCK_FROM_COMMENT));
            addPreference(new TogglePreference(context, "Block from a comment's menu",
                    "Press and hold a comment to find Block this commenter in its menu. Their comments leave the list right away and an undo banner follows.",
                    Settings.BLOCK_FROM_COMMENT_MENU));
            addPreference(new TogglePreference(context, "Search within comments",
                    "Adds a search box that finds comments already loaded on this video, by words or username. It doesn't search all of TikTok.",
                    Settings.COMMENT_SEARCH));
            addPreference(new TogglePreference(context, "Fold the search into a button",
                    "Shows a search button at the top left of the comments instead of the box. Tap it to search, and again to put the box away. Search within comments must be on.",
                    Settings.COMMENT_SEARCH_FOLDED));
            addPreference(new TogglePreference(context, "Links in comments open",
                    "A web address someone left in a comment can be tapped instead of copied out by hand.",
                    Settings.COMMENT_LINKS));
            addPreference(new TogglePreference(context, "More opens the comments",
                    "Tapping more under a video opens its comments with the whole caption at the top. Photo posts keep TikTok's own page for this.",
                    Settings.CAPTION_OPENS_COMMENTS));
            addPreference(new TogglePreference(context, "Caption above comments",
                    "The comment button also opens a video's comments with its caption at the top.",
                    Settings.CAPTION_ABOVE_COMMENTS));
            addPreference(new TogglePreference(context, "Hide search suggestions above comments",
                    "Hide TikTok's \"Search: ...\" banner above the comment count. Requires restart.",
                    Settings.HIDE_COMMENT_SEARCH_SUGGESTIONS));
            addPreference(new TogglePreference(context, "Compact comment header",
                    "Hides the comment count, the sort and close buttons and the suggestions above them. Use Back or swipe down to close comments. Requires restart.",
                    Settings.COMPACT_COMMENT_HEADER));
        }
        if (SettingsStatus.expandActivityListEnabled) {
            addPreference(group(context, "Inbox"));
            addPreference(new TogglePreference(
                    context,
                    "Expand activity list",
                    "Show the whole Activity and New followers lists in the Inbox, without tapping View all.",
                    Settings.EXPAND_ACTIVITY_LIST
            ));
        }
        if (SettingsStatus.turnOffHapticsEnabled || SettingsStatus.screenTransitionsEnabled || SettingsStatus.cameraBrightnessEnabled || SettingsStatus.duetStitchEnabled || SettingsStatus.hdUploadEnabled || SettingsStatus.launcherShortcutsEnabled || SettingsStatus.lengthLimitsEnabled || SettingsStatus.searchAutoplayEnabled || SettingsStatus.appLanguageEnabled || SettingsStatus.passkeySignInEnabled || SettingsStatus.remoteConfigFreezeEnabled || SettingsStatus.skipSplashAdEnabled) {
            addPreference(group(context, "App"));
        }
        if (SettingsStatus.turnOffHapticsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Turn off haptics",
                    "Stop the short vibrations TikTok plays on its own taps and gestures. Your "
                            + "keyboard and your phone's own haptics stay as they are.",
                    Settings.TURN_OFF_HAPTICS
            ));
        }
        if (SettingsStatus.screenTransitionsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Turn off screen transitions",
                    "Open and close TikTok's screens without their slide. Swipes inside a screen "
                            + "still follow your finger.",
                    Settings.TURN_OFF_SCREEN_TRANSITIONS
            ));
        }
        if (SettingsStatus.cameraBrightnessEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the screen's brightness in the camera",
                    "Stops TikTok from turning your screen brighter while you film, edit or post a video. "
                            + "The front flash still turns the screen white, but at your own brightness.",
                    Settings.KEEP_CAMERA_BRIGHTNESS
            ));
        }
        if (SettingsStatus.duetStitchEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Allow Duet and Stitch anyway",
                    "Shows the Duet and Stitch options even when the creator turned them off. "
                            + "TikTok may still refuse to accept the result.",
                    Settings.ALLOW_DUET_AND_STITCH
            ));
            addPreference(new TogglePreference(
                    context,
                    "Allow Add to Story anyway",
                    "Shows Add to Story in the share sheet and on stories even when the creator "
                            + "turned off content reuse. TikTok may still refuse to post it.",
                    Settings.ALLOW_ADD_TO_STORY
            ));
        }
        if (SettingsStatus.hdUploadEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Always upload in HD",
                    "Post every video as if you'd turned on TikTok's own HD upload on the post page. "
                            + "A clip TikTok doesn't count as high quality posts as before.",
                    Settings.ALWAYS_UPLOAD_HD
            ));
        }
        if (SettingsStatus.launcherShortcutsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the launcher shortcuts",
                    "Empty the menu that opens when you press and hold TikTok's icon on the home "
                            + "screen. Turning this off asks TikTok to build them again. Tapping "
                            + "the icon still opens the app, and a shortcut you pinned yourself "
                            + "stays where you put it.",
                    Settings.HIDE_LAUNCHER_SHORTCUTS
            ));
        }
        if (SettingsStatus.lengthLimitsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Lift text length limits",
                    "Let comments, repost notes and your bio run past the length TikTok's app stops at. "
                            + "TikTok's servers can still turn down a long one.",
                    Settings.LIFT_LENGTH_LIMITS
            ));
        }
        if (SettingsStatus.searchAutoplayEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Stop search results playing on their own",
                    "Videos in search results show their cover and play when you open them. The feed and the videos you open play as usual.",
                    Settings.STOP_SEARCH_AUTOPLAY
            ));
        }
        if (SettingsStatus.appLanguageEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the language picked in TikTok",
                    "When TikTok starts and decides the phone's language changed, it forgets the "
                            + "language you picked in its settings and follows the phone. With this "
                            + "on, your pick stays. Counts from TikTok's next start.",
                    Settings.KEEP_APP_LANGUAGE
            ));
        }
        if (SettingsStatus.passkeySignInEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Sign in without a passkey",
                    "TikTok treats your phone as one without passkeys, so signing in asks for your "
                            + "password or a code by email or text instead. Password managers won't "
                            + "hand a passkey to a patched app. If TikTok's 2-step check still wants "
                            + "only a passkey, add email or text as a way to verify on tiktok.com or "
                            + "another phone first.",
                    Settings.SKIP_PASSKEY_SIGN_IN
            ));
        }
        if (SettingsStatus.remoteConfigFreezeEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Freeze TikTok's experiments",
                    "TikTok's servers keep sending it new settings, which is how it tests new "
                            + "layouts and features on people. With this on, TikTok keeps the ones "
                            + "it has now and ignores new ones. If something in TikTok stops "
                            + "working, turn this off so it can get fixes.",
                    Settings.FREEZE_REMOTE_CONFIG
            ));
        }
        if (SettingsStatus.skipSplashAdEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Skip the splash ad",
                    "Stop the full-screen ad TikTok can show while it starts up.",
                    Settings.SKIP_SPLASH_AD
            ));
        }
        if (SettingsStatus.sensitiveWarningsEnabled || SettingsStatus.checkYourSourcesEnabled || SettingsStatus.unverifiedNoticesEnabled || SettingsStatus.authorRegionEnabled || SettingsStatus.engagementRateEnabled || SettingsStatus.hideSoundPageButtonsEnabled) {
            addPreference(group(context, "Feed screen"));
        }
        if (SettingsStatus.sensitiveWarningsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Skip content warnings",
                    "Plays videos that TikTok covers with a content warning without asking you "
                            + "to tap through first.",
                    Settings.HIDE_SENSITIVE_WARNINGS
            ));
        }
        if (SettingsStatus.checkYourSourcesEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide Check your sources warnings",
                    "Hide the Check your sources banner TikTok puts across the top of some videos, "
                            + "and the prompt it shows when you share one.",
                    Settings.HIDE_CHECK_YOUR_SOURCES
            ));
        }
        if (SettingsStatus.unverifiedNoticesEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide unverified content notices",
                    "Hide the Check sources banner TikTok puts on videos it marks as unverified, "
                            + "and the warnings it shows when you share one.",
                    Settings.HIDE_UNVERIFIED_NOTICES
            ));
        }
        if (SettingsStatus.authorRegionEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show where a video was posted",
                    "Show the country a video was posted from next to the creator's name.",
                    Settings.SHOW_AUTHOR_REGION
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show the country as a flag",
                    "Shows the country's flag in place of its two letters, by the creator's name and by a commenter's time.",
                    Settings.REGION_AS_FLAG
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep the letters after the flag",
                    "Shows the country's two letters next to its flag, so a flag you don't recognize still tells you where it is.",
                    Settings.REGION_FLAG_WITH_CODE
            ));
        }
        if (SettingsStatus.engagementRateEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show engagement rate",
                    "Show likes, comments, shares and saves as a percentage of views, next to the creator's name and after the view count on profile grids.",
                    Settings.SHOW_ENGAGEMENT_RATE
            ));
        }
        if (SettingsStatus.hideSoundPageButtonsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide sound page buttons",
                    "Hide Jam Sound and Use sound at the bottom of a sound's page, the one the spinning record on a video opens.",
                    Settings.HIDE_SOUND_PAGE_BUTTONS
            ));
        }
        if (SettingsStatus.profileShortcutsEnabled || SettingsStatus.profileTabsEnabled || SettingsStatus.profileMenuCellsEnabled || SettingsStatus.profileThoughtsEnabled || SettingsStatus.thoughtsSwitchEnabled || SettingsStatus.addBioEnabled || SettingsStatus.profileTipsEnabled) {
            addPreference(group(context, "Profiles"));
        }
        if (SettingsStatus.profileShortcutsEnabled) {
            // shortcut: Hushfeed's checklist dialogs need its own dialog kit; czyeru offers two
            // switches and the by-name field instead.
            addPreference(new TogglePreference(context, "Hide the profile views button",
                    "Hide the profile views button at the top of your Profile tab.",
                    Settings.HIDE_PROFILE_VIEWS_BUTTON));
            addPreference(new TogglePreference(context, "Hide Add friends",
                    "Hide Add friends at the top of your Profile tab.",
                    Settings.HIDE_PROFILE_ADD_FRIENDS));
            addPreference(new InputTextPreference(
                    context,
                    "Hide profile shortcuts by name",
                    "Comma separated names exactly as the row under a profile's bio shows them, "
                            + "such as TikTok Studio or Your orders. Restart TikTok to apply this.",
                    Settings.HIDDEN_PROFILE_SHORTCUTS
            ));
        }
        if (SettingsStatus.profileTabsEnabled) {
            addPreference(new InputTextPreference(context, "Hide profile tabs",
                    "Comma separated tabs to hide on profiles: videos, sticker, cast, private, "
                            + "repost, favorite, like, shop, music, effect, series. Restart TikTok to apply this.",
                    Settings.PROFILE_TAB_PICKS));
        }
        if (SettingsStatus.profileMenuCellsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide Balance in the profile menu",
                    "Hide Balance from the menu your profile's top right button opens. Your coins "
                            + "and gifts stay as they are.",
                    Settings.HIDE_PROFILE_MENU_BALANCE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the TikTok Minis icons in the profile menu",
                    "Keep the TikTok Minis entry in the menu your profile's top right button opens, "
                            + "and hide the row of app icons under it so the menu is shorter.",
                    Settings.HIDE_PROFILE_MENU_MINIS_ICONS
            ));
        }
        if (SettingsStatus.profileThoughtsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide Thoughts on profiles",
                    "Hide the Thoughts bubble TikTok shows above a profile picture, and the "
                            + "prompt to share one on your own profile. Restart TikTok to apply this.",
                    Settings.HIDE_PROFILE_THOUGHTS
            ));
        }
        if (SettingsStatus.thoughtsSwitchEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Turn on Thoughts",
                    "Show Thoughts on profiles and in your inbox, and the prompt to share one, "
                            + "for accounts TikTok hasn't turned them on for. TikTok's servers may "
                            + "still refuse to post one. Restart TikTok to apply this.",
                    Settings.ENABLE_THOUGHTS
            ));
        }
        if (SettingsStatus.addBioEnabled || SettingsStatus.profileTipsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide tips on your profile",
                    "Hide the Add bio prompt and the tip bubbles TikTok points at things on your own profile. "
                            + "You can still add a bio from Edit profile.",
                    Settings.HIDE_ADD_BIO
            ));
        }
        if (SettingsStatus.hideCommentEggsEnabled || SettingsStatus.commentsFullHeightEnabled) {
            addPreference(group(context, "More comments"));
        }
        if (SettingsStatus.hideCommentEggsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide comment popup ads",
                    "Stop the brand animation that plays over the comments when what someone typed matches an advertiser's trigger.",
                    Settings.HIDE_COMMENT_EGGS
            ));
        }
        if (SettingsStatus.commentsFullHeightEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Open the comments at full height",
                    "Opens the comment sheet at the full height of the screen instead of part "
                            + "way up. Drag it down to close it, as before.",
                    Settings.COMMENTS_FULL_HEIGHT
            ));
        }
        if (SettingsStatus.hideSearchSuggestionsEnabled || SettingsStatus.smallerTextSizesEnabled) {
            addPreference(group(context, "Search and text"));
        }
        if (SettingsStatus.hideSearchSuggestionsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide suggestions on the search page",
                    "Hide recommended searches before you type on TikTok's search page. Your search history stays. This doesn't hide suggestions above comments.",
                    Settings.HIDE_SEARCH_SUGGESTIONS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide search rewards",
                    "Hide the points banner under the search box and the coin counter floating over search results, which TikTok shows in some regions. Searching works as before.",
                    Settings.HIDE_SEARCH_REWARDS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show only the search bar on Discover",
                    "On the Discover tab, which TikTok shows in some regions, hide the trending hashtags, "
                            + "the banners and the tabs under the search box. The search box stays and "
                            + "works as before.",
                    Settings.DISCOVER_SEARCH_BAR_ONLY
            ));
        }
        if (SettingsStatus.smallerTextSizesEnabled) {
            // #476: the stops are on TikTok's own page, so this row only says where they are.
            addPreference(new TogglePreference(
                    context,
                    "Smaller text sizes",
                    "Adds three stops below the smallest size on TikTok's own Text size slider, in "
                            + "Settings and privacy > Accessibility. Pick one there, then restart "
                            + "TikTok.",
                    Settings.SMALLER_TEXT_SIZES
            ));
        }
        if (SettingsStatus.confirmInteractionsEnabled || SettingsStatus.longPressEnabled || SettingsStatus.swipeLeftEnabled || SettingsStatus.seenVideoFilterEnabled || SettingsStatus.soundPageBlockEnabled || SettingsStatus.commenterDetailsEnabled) {
            addPreference(group(context, "Gestures and more"));
        }

        if (SettingsStatus.confirmInteractionsEnabled) {
            addPreference(new TogglePreference(context, "Confirm before following",
                    L10n.f(context, "Tap the feed Follow button twice within %1$d seconds.",
                            TapConfirmation.CONFIRM_WINDOW_SECONDS),
                    Settings.CONFIRM_FOLLOW));
            addPreference(new TogglePreference(context, "Confirm before liking",
                    L10n.f(context, "Tap the like heart twice within %1$d seconds. Removing a like stays immediate.",
                            TapConfirmation.CONFIRM_WINDOW_SECONDS),
                    Settings.CONFIRM_LIKE));
            addPreference(new TogglePreference(context, "Confirm before liking a comment",
                    L10n.f(context, "Tap a comment's heart twice within %1$d seconds. A double tap on the comment needs a second one too. Removing a like stays immediate.",
                            TapConfirmation.CONFIRM_WINDOW_SECONDS),
                    Settings.CONFIRM_COMMENT_LIKE));
            addPreference(new TogglePreference(context, "Confirm before liking a story",
                    L10n.f(context, "Tap a story's heart twice within %1$d seconds. Removing a like stays immediate.",
                            TapConfirmation.CONFIRM_WINDOW_SECONDS),
                    Settings.CONFIRM_STORY_LIKE));
            addPreference(new TogglePreference(context, "Confirm before a quick repost",
                    L10n.f(context, "Tap Repost on the bar under a video twice within %1$d seconds. A repost with a note is left alone.",
                            TapConfirmation.CONFIRM_WINDOW_SECONDS),
                    Settings.CONFIRM_QUICK_REPOST));
        }
        if (SettingsStatus.longPressEnabled) {
            // Double tap's actions and a like, which TikTok's own double tap already does.
            List<String> pressLabels = new ArrayList<>(Arrays.asList("TikTok default (hold to speed up, quick share)",
                    "Do nothing", "Like the video", "Open comments",
                    "Copy the video link", "Copy the sound link", "Find the sound on YouTube Music",
                    "Open the search page"));
            List<String> pressValues = new ArrayList<>(Arrays.asList("default", "nothing", "like", "comments",
                    "copy_link", "copy_sound_link", "youtube_music", "open_search"));
            // shortcut: Hushfeed also offers saving the sound, frame, cover or video, Shazam, a sleep
            // timer and Clear display here; those need features czyeru hasn't ported.
            if (SettingsStatus.notInterestedEnabled) {
                pressLabels.add("Not interested in this video");
                pressValues.add("not_interested");
            }
            addPreference(new ChoicePreference(context, "Long press", Settings.LONG_PRESS_ACTION,
                    pressLabels.toArray(new String[0]), pressValues.toArray(new String[0])));
            addPreference(new TogglePreference(context, "Only on the sides of the video",
                    "Your Long press choice runs only on the left and right thirds of the video. "
                            + "A press in the middle still opens TikTok's own menu. "
                            + "It needs a Long press choice other than TikTok default.",
                    Settings.LONG_PRESS_SIDES_ONLY));
            addPreference(new TogglePreference(context, "Full long-press menu on a creator's videos",
                    "A long press on a video you opened from someone's profile opens the same menu as on For You, "
                            + "not the small share sheet. It needs Long press on TikTok default.",
                    Settings.LONG_PRESS_FULL_MENU_ON_PROFILES));
            addPreference(new TogglePreference(context, "Full long-press menu in search results",
                    "A long press on a video you opened from search opens the same menu as on For You. "
                            + "It needs Long press on TikTok default.",
                    Settings.LONG_PRESS_FULL_MENU_IN_SEARCH));
            addPreference(new TogglePreference(context, "Compact long-press menu everywhere",
                    "A long press on a video opens TikTok's small share sheet on For You too, the same one a "
                            + "creator's videos get. It wins over the two full-menu switches above. It needs "
                            + "Long press on TikTok default.",
                    Settings.LONG_PRESS_COMPACT_MENU));
            addPreference(new TogglePreference(context, "Seek from the edges",
                    "Press and hold the left or right third of the screen to jump back or forward. "
                            + "The middle third keeps the Long press action.", Settings.EDGE_SEEK));
            addPreference(new NumberInputPreference(context, "Seek by",
                    "How far each edge press moves the video, in seconds.", Settings.EDGE_SEEK_SECONDS, 1, 60));
            addPreference(new TogglePreference(context, "Hold speed on Comment",
                    "A long press on Comment plays the video at the hold speed instead of opening the emoji row. "
                            + "It needs Long press on TikTok default and Seek from the edges off.",
                    Settings.RAIL_HOLD_COMMENT));
            addPreference(new TogglePreference(context, "Hold speed on Share",
                    "A long press on Share plays the video at the hold speed instead of opening the quick share row. "
                            + "It needs Long press on TikTok default and Seek from the edges off.",
                    Settings.RAIL_HOLD_SHARE));
            addPreference(new TogglePreference(context, "Hold speed on Favorites",
                    "A long press on Favorites plays the video at the hold speed instead of offering a new collection. "
                            + "It needs Long press on TikTok default and Seek from the edges off.",
                    Settings.RAIL_HOLD_FAVORITES));
        }
        if (SettingsStatus.swipeLeftEnabled) {
            addPreference(new ChoicePreference(context, "Swipe left", Settings.SWIPE_LEFT_ACTION,
                    new String[]{"TikTok default (open the creator's profile)", "Do nothing", "Open comments", "Save to a collection"},
                    new String[]{"default", "nothing", "comments", "collection"}));
        }
        if (SettingsStatus.seenVideoFilterEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide videos you have already seen",
                    "Keep a local record of what you have watched and hide those videos when "
                            + "the feed sends them again.",
                    Settings.HIDE_SEEN_VIDEOS
            ));
            addPreference(new NumberInputPreference(context, "Forget seen videos after",
                    "Days to remember a video. Zero removes the age limit.",
                    Settings.SEEN_VIDEO_RETENTION_DAYS, 0, 3650));
            addPreference(new NumberInputPreference(context, "Count a video as seen after",
                    "How much of a video you watch, in percent, before it's hidden next time. Zero counts it after a few seconds.",
                    Settings.SEEN_VIDEO_MARK_PERCENT, 0, 100));
            // shortcut: Hushfeed's history import, file save and restore, clear and own watch history rows
            // aren't ported; the history still fills and ages out as above.
        }
        if (SettingsStatus.soundPageBlockEnabled && SettingsStatus.feedFilterEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show Block sound on sound pages",
                    "Add a Block sound button under Save on a sound's page, the one the spinning record on a video opens. It skips every video that uses that sound.",
                    Settings.SOUND_PAGE_BLOCK_BUTTON
            ));
        }
        if (SettingsStatus.commenterDetailsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show commenters' handles",
                    "Show each commenter's @username instead of the display name they chose. A reply "
                            + "to a reply names the person it answers the same way once their own "
                            + "comment has loaded.",
                    Settings.SHOW_COMMENTER_HANDLE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show where commenters are from",
                    "Show the country a commenter's account is set to after the comment's time. "
                            + "Comments from accounts TikTok sends no country for stay as they are.",
                    Settings.SHOW_COMMENTER_REGION
            ));
            addPreference(new TogglePreference(
                    context,
                    "Color commenter names",
                    "Give each commenter's name a color of its own, the same one every time you see "
                            + "that account, so a long thread is easier to follow.",
                    Settings.COLOR_COMMENTER_NAMES
            ));
        }
    }
}
