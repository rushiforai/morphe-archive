/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.extension.pinedrama.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;


import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.pinedrama.captions.CaptionStyle;
import app.morphe.extension.pinedrama.feed.FeedTextSize;
import app.morphe.extension.pinedrama.interaction.TapConfirmation;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.ChoicePreference;
import app.morphe.extension.pinedrama.settings.preference.NumberInputPreference;
import app.morphe.extension.pinedrama.settings.preference.PopupLabelChecklistPreference;
import app.morphe.extension.pinedrama.settings.preference.SectionHeadingPreference;
import app.morphe.extension.pinedrama.settings.preference.TogglePreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Everything drawn on the feed itself, grouped by where it sits: the right column, the buttons
 * HushPine adds, the text beside the video, what is around it, what pops over it, then
 * captions, clear display and gestures. The status bar and screenshot switches cover the whole
 * app, so they're on App. The page used to be one 27-row "Feed controls" card after the
 * captions, in the order the patches were written.
 */
@SuppressWarnings("deprecation")
public final class InterfacePreferenceCategory extends ConditionalPreferenceCategory {
    public InterfacePreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Feed screen");
    }

    /** Whether this page has anything on it. The row into it asks the same question. */
    public static boolean isAvailable() {
        return SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.avatarRingsEnabled
                || SettingsStatus.storyOverLiveEnabled
                || SettingsStatus.exactCountsEnabled
                || SettingsStatus.alwaysShowPublishDateEnabled
                || SettingsStatus.authorRegionEnabled
                || SettingsStatus.engagementRateEnabled
                || SettingsStatus.feedTextSizeEnabled
                || SettingsStatus.hideCaptionExtrasEnabled
                || SettingsStatus.blockAuthorEnabled
                || SettingsStatus.pausedVideoButtonsEnabled
                || SettingsStatus.hideFeedSearchButtonEnabled
                || SettingsStatus.keepSearchButtonEnabled
                || SettingsStatus.videoOverlaysEnabled
                || SettingsStatus.feedFilterEnabled
                || SettingsStatus.hideHashtagButtonEnabled
                || SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.captchaPopupSuppressionEnabled
                || SettingsStatus.sensitiveWarningsEnabled
                || SettingsStatus.popupLabelsEnabled
                || SettingsStatus.subtitleToolsEnabled
                || SettingsStatus.automaticClearDisplayEnabled
                || SettingsStatus.doubleTapEnabled
                || SettingsStatus.swipeLeftEnabled
                || SettingsStatus.longPressEnabled
                || SettingsStatus.longPressSpeedLockEnabled
                || SettingsStatus.disableLongPressQuickShareEnabled
                || SettingsStatus.disableLongPressRepostEnabled
                || SettingsStatus.confirmInteractionsEnabled;
    }

    @Override
    public boolean getSettingsStatus() {
        return isAvailable();
    }

    @Override
    public void addPreferences(Context context) {
        addRightColumn(context);
        addButtonsOnVideos(context);
        addVideoInfo(context);
        addAroundTheVideo(context);
        addPopups(context);
        addCaptions(context);
        addClearDisplay(context);
        addGestures(context);
    }

    private void addRightColumn(Context context) {
        boolean any = SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.avatarRingsEnabled
                || SettingsStatus.storyOverLiveEnabled
                || SettingsStatus.exactCountsEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Right column"));
        if (SettingsStatus.hideFeedFollowButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the follow button on the feed",
                    "Hide the plus button under the creator's picture in the right column.",
                    Settings.HIDE_FEED_FOLLOW_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedSaveButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the save button on the feed",
                    "Hide the save button in the right column.",
                    Settings.HIDE_FEED_SAVE_BUTTON
            ));
        }
        if (SettingsStatus.avatarRingsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Remove story rings",
                    "Take the story ring off the creator's picture in the feed's right column. Tapping the picture opens the profile instead of the story.",
                    Settings.HIDE_STORY_RINGS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Remove the LIVE ring",
                    "Take the pulsing LIVE ring off the creator's picture in the feed's right column. Tapping the picture of a creator who's live opens their profile instead of the LIVE.",
                    Settings.HIDE_LIVE_RING
            ));
        }
        // Only with the profile picture tap's hook behind it.
        if (SettingsStatus.storyOverLiveEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Open the Story when a creator is LIVE",
                    "When a creator who's LIVE also has a Story, tapping the picture at the top of their profile opens the Story. Tap the picture again to join the LIVE.",
                    Settings.OPEN_STORY_OVER_LIVE
            ));
        }
        if (SettingsStatus.exactCountsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show exact counts",
                    "Show counts as full numbers, like 1,234,567 instead of 1.2M.",
                    Settings.SHOW_EXACT_COUNTS
            ));
        }
    }

    /**
     * Every control HushPine draws on the video, in one card. They were split between Feed filter
     * and Playback, so nobody could see in one place which of them would show up. Each starts off.
     */
    private void addButtonsOnVideos(Context context) {
        boolean any = SettingsStatus.blockAuthorEnabled || SettingsStatus.pausedVideoButtonsEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Buttons on videos"));
        addPreference(new TogglePreference(
                context,
                "Show the block button on videos",
                "Block the creator in one tap. Once PineDrama confirms, skip to the next video. "
                        + "A small Unblock button appears at the top left for two seconds. "
                        + "You can also unblock them later from their profile.",
                Settings.BLOCK_AUTHOR_BUTTON
        ));
        // These two act through the feed filter's lists, and without it they would draw nothing.
        if (SettingsStatus.feedFilterEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show the hide button on videos",
                    "Add a button that hides the current creator on this phone without blocking them.",
                    Settings.LOCAL_HIDE_BUTTON
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show the block sound button",
                    "Add a separate button that skips videos using the current sound.",
                    Settings.BLOCK_SOUND_BUTTON
            ));
        }
        if (SettingsStatus.notInterestedEnabled) {
            addPreference(new TogglePreference(context, "Show the Not interested button",
                    "Add a button beside the block control to send feedback about the current video.",
                    Settings.NOT_INTERESTED_BUTTON));
        }
        if (SettingsStatus.feedMuteEnabled) {
            addPreference(new TogglePreference(context, "Show the mute button on videos",
                    "Add a button beside the block control that turns the feed's sound off and on.",
                    Settings.FEED_MUTE_BUTTON));
        }
        // Only shows while a video is paused, beside the play icon.
        if (SettingsStatus.pausedVideoButtonsEnabled) {
            addPreference(new TogglePreference(context, "Show Translate on paused videos",
                    "Add a Translate button beside the play icon while a video is paused. "
                            + "The picture opens in Google Translate or Google Lens, so it goes to Google.",
                    Settings.PAUSED_TRANSLATE));
        }
    }

    private void addVideoInfo(Context context) {
        boolean any = SettingsStatus.alwaysShowPublishDateEnabled
                || SettingsStatus.authorRegionEnabled
                || SettingsStatus.engagementRateEnabled
                || SettingsStatus.feedTextSizeEnabled
                || SettingsStatus.hideCaptionExtrasEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Video info"));
        if (SettingsStatus.feedTextSizeEnabled) {
            NumberInputPreference descriptionSize = new NumberInputPreference(context, "Description text size",
                    L10n.f(context, "Use 0 for PineDrama's size, or %1$d to %2$d. Sizes the description below the author's name and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_DESCRIPTION_TEXT_SIZE, "%1$s point", "%1$s points") {
                @Override protected int clamp(int value) { return FeedTextSize.clampSize(value); }
            };
            descriptionSize.zeroMeans("PineDrama's size");
            addPreference(descriptionSize);
            NumberInputPreference authorSize = new NumberInputPreference(context, "Author text size",
                    L10n.f(context, "Use 0 for PineDrama's size, or %1$d to %2$d. Sizes the author's name and the post date next to it, and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_AUTHOR_TEXT_SIZE, "%1$s point", "%1$s points") {
                @Override protected int clamp(int value) { return FeedTextSize.clampSize(value); }
            };
            authorSize.zeroMeans("PineDrama's size");
            addPreference(authorSize);
        }
        if (SettingsStatus.hideCaptionExtrasEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide search words in captions",
                    "PineDrama puts a dotted line under some words in a caption, and tapping one opens a search. With this on they're plain text, and a tap on them does what it does on the rest of the caption.",
                    Settings.HIDE_CAPTION_SEARCH_WORDS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide hashtags in captions",
                    "Leave the hashtags out of captions, on videos and photo posts. The rest of the text stays, and a caption with nothing but hashtags takes no room.",
                    Settings.HIDE_CAPTION_HASHTAGS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide See translation under captions",
                    "Hide the See translation link under captions, on videos and photo posts, and the Translating and See original texts that take its place. A caption PineDrama translates by itself still shows translated.",
                    Settings.HIDE_CAPTION_TRANSLATE_LINK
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
                    "Show the handle instead of the name",
                    "Show @username beside a video instead of the display name the creator chose.",
                    Settings.SHOW_AUTHOR_HANDLE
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
        if (SettingsStatus.alwaysShowPublishDateEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Always show publish date",
                    "Always show the publish date in video author information. Restart PineDrama to apply this.",
                    Settings.ALWAYS_SHOW_PUBLISH_DATE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show the time to the second",
                    "Show when a video was posted down to the second, with your time zone, in place of PineDrama's short date by the creator's name.",
                    Settings.PUBLISH_DATE_EXACT_TIME
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show the time zone",
                    "Puts your time zone after the time to the second, like EDT.",
                    Settings.PUBLISH_DATE_TIME_ZONE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Short date",
                    "Writes the date before the time to the second the short way your language does, like 10/7/25.",
                    Settings.PUBLISH_DATE_SHORT_DATE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show dates on profile grids",
                    "Show the day each video was posted under its view count on profile grids.",
                    Settings.PUBLISH_DATE_ON_GRID
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show video length on profile grids",
                    "Show how long each video runs under its view count on profile grids. Photo posts and videos PineDrama sent no length for show none.",
                    Settings.VIDEO_LENGTH_ON_GRID
            ));
            if (SettingsStatus.gridSortEnabled) {
                addPreference(new ChoicePreference(context, "Sort loaded videos on profile grids",
                        Settings.PROFILE_GRID_SORT,
                        new String[]{"Original order", "Newest first", "Oldest first", "Longest first",
                                "Shortest first", "Most viewed first", "Least viewed first",
                                "Most liked first", "Least liked first"},
                        new String[]{"off", "newest", "oldest", "longest", "shortest", "most_viewed",
                                "least_viewed", "most_liked", "least_liked"})
                        .withNote("Sorts a profile or Liked grid with pinned videos first. While an order is on, the grid keeps loading by itself up to 300 videos, so the order covers more than the first screen. A button in the grid's top corner changes the order right there."));
                if (SettingsStatus.likedGridSortEnabled) {
                    addPreference(new ChoicePreference(context, "Sort loaded videos on Liked grids",
                            Settings.LIKED_GRID_SORT,
                            new String[]{"Same as profile grids", "Original order", "Newest first", "Oldest first",
                                    "Longest first", "Shortest first", "Most viewed first", "Least viewed first",
                                    "Most liked first", "Least liked first"},
                            new String[]{"profile", "off", "newest", "oldest", "longest", "shortest", "most_viewed",
                                    "least_viewed", "most_liked", "least_liked"}));
                }
            }
        }
    }

    private void addAroundTheVideo(Context context) {
        boolean any = SettingsStatus.hideFeedSearchButtonEnabled
                || SettingsStatus.keepSearchButtonEnabled
                || SettingsStatus.videoOverlaysEnabled
                || SettingsStatus.feedFilterEnabled
                || SettingsStatus.hideHashtagButtonEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Around the video"));
        if (SettingsStatus.hideFeedSearchButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the search button on the feed",
                    "Hide the magnifying glass at the top right of the feed. Search in Inbox and suggestions above comments stay unchanged.",
                    Settings.HIDE_FEED_SEARCH_BUTTON
            ));
        }
        if (SettingsStatus.keepSearchButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the search button",
                    "PineDrama can take search off the feed and Discover for some accounts. Turn this on to put it back. PineDrama may still turn down the searches themselves.",
                    Settings.KEEP_SEARCH_BUTTON
            ));
        }
        // Hide video overlays brings the controls PineDrama 48.3.4 has a native hook for.
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the Full screen button",
                    "Hide the Full screen button over videos. Playback and automatic rotation keep working as before.",
                    Settings.HIDE_FULLSCREEN_BUTTON
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the Report button on videos",
                    "Hide the flag button PineDrama puts above the creator's picture in some regions. You can still report a video from the share menu.",
                    Settings.HIDE_FEED_REPORT_BUTTON
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide location labels",
                    "Hide place badges on videos. Videos and your location permissions stay unchanged.",
                    Settings.HIDE_LOCATION_LABELS
            ));
        }
        // Feed filter rows that hide things drawn around a video rather than videos.
        // They were the tail of the Feed filter page under "Feed elements", a page about
        // which videos arrive.
        if (SettingsStatus.feedFilterEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the search bar below videos",
                    "Hide the suggested-search strip above the bottom tabs and let video details and side controls use its space. The top search button and comments stay unchanged.",
                    Settings.HIDE_BOTTOM_SEARCH_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the playlist bar",
                    "Hide the playlist bar along the bottom of videos that belong to a series.",
                    Settings.HIDE_PLAYLIST_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the event badge",
                    "Hide the floating promotional badge over the feed.",
                    Settings.HIDE_EVENT_BADGE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide inserted cards",
                    "Hide the friend recommendation card and the other cards PineDrama slots between videos.",
                    Settings.HIDE_INSERTED_CARDS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the share prompt after a like",
                    "Stop the bubble that asks you to share a video with friends after you like it.",
                    Settings.HIDE_SHARE_GUIDE
            ));
        }
        if (SettingsStatus.hideHashtagButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the hashtag page button",
                    "Hide the button at the bottom of a hashtag page that opens the camera to post a video with that hashtag.",
                    Settings.HIDE_HASHTAG_BUTTON
            ));
        }
    }

    private void addPopups(Context context) {
        boolean any = SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.captchaPopupSuppressionEnabled
                || SettingsStatus.sensitiveWarningsEnabled
                || SettingsStatus.popupLabelsEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Popups"));
        if (SettingsStatus.promotionalBannersEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide floating promotions",
                    "Hide floating promotion badges, coins, and timer banners on the feed.",
                    Settings.HIDE_HOMEPAGE_COIN
            ));
        }
        if (SettingsStatus.captchaPopupSuppressionEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide CAPTCHA popups",
                    "Skip the puzzle PineDrama shows while you're just browsing. A puzzle right after "
                            + "you like, follow or comment still shows, and so do sign-in, SMS and "
                            + "two-step checks. If something stops working, turn this off.",
                    Settings.HIDE_CAPTCHA_POPUPS
            ));
        }
        if (SettingsStatus.popupLabelsEnabled) {
            addPreference(new PopupLabelChecklistPreference(context));
            // Only with the wind-down triggers' hook behind it.
            if (SettingsStatus.windDownScreensEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide PineDrama's wind-down screens",
                        "Stops the bedtime wind-down, the breathing exercise and the daily "
                                + "limit screen PineDrama puts over the feed. Works only on "
                                + "accounts PineDrama knows belong to adults. Teen accounts, and "
                                + "ones a parent links with Family Pairing, keep them. With "
                                + "Leave when PineDrama says time is up on, the daily limit screen "
                                + "still shows so that switch can work.",
                        Settings.HIDE_WIND_DOWN_SCREENS
                ));
            }
        }
        if (SettingsStatus.sensitiveWarningsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Skip content warnings",
                    "Plays videos that PineDrama covers with a content warning without asking you "
                            + "to tap through first.",
                    Settings.HIDE_SENSITIVE_WARNINGS
            ));
            // Left out with its hook on a build where the risk model getter wasn't found.
            if (SettingsStatus.unverifiedNoticesEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide unverified content notices",
                        "Hide the Check sources banner PineDrama puts on videos it marks as unverified, "
                                + "and the warnings it shows when you share one.",
                        Settings.HIDE_UNVERIFIED_NOTICES
                ));
            }
            // Left out with its hooks on a build where the Know the facts gate or prompt wasn't found.
            if (SettingsStatus.checkYourSourcesEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide Check your sources warnings",
                        "Hide the Check your sources banner PineDrama puts across the top of some videos, "
                                + "and the prompt it shows when you share one.",
                        Settings.HIDE_CHECK_YOUR_SOURCES
                ));
            }
        }
    }

    private void addCaptions(Context context) {
        // Subtitle tools: how captions look, and whether the line stays in Clear display.
        if (SettingsStatus.subtitleToolsEnabled) {
            addPreference(new SectionHeadingPreference(context, "Captions"));
            NumberInputPreference captionSize = new NumberInputPreference(context, "Caption text size",
                    L10n.f(context, "Use 0 for PineDrama's size, or %1$d to %2$d. Applies to the next caption.",
                            CaptionStyle.MIN_TEXT_SIZE, CaptionStyle.MAX_TEXT_SIZE),
                    Settings.CAPTION_TEXT_SIZE, "%1$s point", "%1$s points") {
                @Override protected int clamp(int value) { return CaptionStyle.clampSize(value); }
            };
            captionSize.zeroMeans("PineDrama's size");
            addPreference(captionSize);
            addPreference(captionHeight(context, "Caption height",
                    "Moves spoken captions up from PineDrama's spot while the phone is upright, or down with a minus number. Use 0 for PineDrama's spot, or -%1$d to %1$d.",
                    Settings.CAPTION_BOTTOM_OFFSET));
            addPreference(captionHeight(context, "Caption height in landscape",
                    "Moves spoken captions up from PineDrama's spot while the phone is sideways, or down with a minus number. Use 0 for PineDrama's spot, or -%1$d to %1$d.",
                    Settings.CAPTION_LANDSCAPE_OFFSET));
            addPreference(new ChoicePreference(context, "Caption boldness", Settings.CAPTION_FONT_WEIGHT,
                    new String[]{"PineDrama default", "Light", "Normal", "Medium", "Semi-bold", "Bold", "Extra bold"},
                    new String[]{"default", "300", "400", "500", "600", "700", "800"}));
            addPreference(new ChoicePreference(context, "Caption background", Settings.CAPTION_BACKGROUND,
                    new String[]{"PineDrama default", "Transparent", "Dark", "Black"},
                    new String[]{"default", "transparent", "dark", "black"}));
            addPreference(new ChoicePreference(context, "Caption color", Settings.CAPTION_TEXT_COLOR,
                    new String[]{"PineDrama default", "White", "Yellow", "Cyan", "Green", "Pink", "Orange"},
                    new String[]{"default", "white", "yellow", "cyan", "green", "pink", "orange"}));
            NumberInputPreference outline = new NumberInputPreference(context, "Caption outline",
                    L10n.f(context, "Draws a black edge around each letter. Use 0 for none, or 1 to %1$d for a thicker edge. Applies to the next caption.",
                            CaptionStyle.MAX_OUTLINE),
                    Settings.CAPTION_OUTLINE, "%1$s step", "%1$s steps") {
                @Override protected int clamp(int value) { return CaptionStyle.clampOutline(value); }
            };
            outline.zeroMeansOff();
            addPreference(outline);
            addPreference(new TogglePreference(context, "Keep captions in Clear display",
                    "Show the current spoken caption while the other controls are hidden.",
                    Settings.KEEP_CAPTIONS_CLEAR_DISPLAY));
            addPreference(captionHeight(context, "Caption height in Clear display",
                    "Moves the kept caption up from its usual spot in Clear display, or down with a minus number. Use 0 for the usual spot, or -%1$d to %1$d.",
                    Settings.CAPTION_CLEAR_DISPLAY_OFFSET));
        }
    }

    private static NumberInputPreference captionHeight(Context context, String title, String summary, IntegerSetting setting) {
        NumberInputPreference height = new NumberInputPreference(context, title,
                L10n.f(context, summary, CaptionStyle.MAX_HEIGHT_DP), setting, "%1$s dp", "%1$s dp") {
            @Override protected int clamp(int value) { return CaptionStyle.clampHeight(value); }
            // A minus sign lowers the caption.
            @Override protected int inputType() {
                return android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED;
            }
        };
        height.zeroMeans("Default");
        return height;
    }

    private void addClearDisplay(Context context) {
        if (SettingsStatus.automaticClearDisplayEnabled) {
            addPreference(new SectionHeadingPreference(context, "Clear display"));
        }
        if (SettingsStatus.automaticClearDisplayEnabled) {
            addPreference(new TogglePreference(context, "Automatic Clear display",
                    "Hide controls after each video starts. Tap to restore them.", Settings.AUTOMATIC_CLEAR_DISPLAY));
            NumberInputPreference delay = new NumberInputPreference(context, "Clear display delay",
                    "Wait before hiding the controls.", Settings.AUTOMATIC_CLEAR_DISPLAY_DELAY,
                    "%1$s millisecond", "%1$s milliseconds");
            delay.zeroMeans("No delay");
            addPreference(delay);
        }
        // #232: below the controls row, which stays right under the automatic switch for #84.
        if (SettingsStatus.automaticClearDisplayEnabled) {
            addPreference(new TogglePreference(context, "Keep Clear display across videos",
                    "Clear display you turn on stays on as you swipe to the next video. Off, each new video starts with its controls showing.",
                    Settings.REMEMBER_CLEAR_DISPLAY_ON_SCROLL));
        }
    }

    private void addGestures(Context context) {
        boolean any = SettingsStatus.doubleTapEnabled
                || SettingsStatus.swipeLeftEnabled
                || SettingsStatus.longPressEnabled
                || SettingsStatus.longPressSpeedLockEnabled
                || SettingsStatus.disableLongPressQuickShareEnabled
                || SettingsStatus.disableLongPressRepostEnabled
                || SettingsStatus.confirmInteractionsEnabled;
        if (!any) return;
        addPreference(new SectionHeadingPreference(context, "Gestures"));
        if (SettingsStatus.doubleTapEnabled) {
            // Long press's actions, which GestureActions runs the same way for both gestures. The
            // speed toggle changes the playing video's speed, so it needs the Playback speed patch's
            // player bridge, and Clear display goes through Remember clear display's bridge (#136).
            // Like or unlike is the double tap's own: PineDrama's default already likes, and only
            // ever likes (#248).
            List<String> tapLabels = new ArrayList<>(Arrays.asList("PineDrama default", "Do nothing",
                    "Like or unlike the video", "Open comments",
                    "Save the original sound", "Copy the video link", "Copy the sound link",
                    "Find the sound on YouTube Music", "Set a sleep timer that closes PineDrama",
                    "Save the frame on screen as a photo", "Save the video's cover", "Open the search page"));
            List<String> tapValues = new ArrayList<>(Arrays.asList("default", "nothing", "like_toggle", "comments",
                    "original_sound", "copy_link", "copy_sound_link", "youtube_music", "sleep_timer", "save_frame",
                    "save_cover", "open_search"));
            if (SettingsStatus.liveSpeedEnabled) {
                tapLabels.add("Speed up this video, double tap again to undo");
                tapValues.add("speed_toggle");
            }
            if (SettingsStatus.automaticClearDisplayEnabled) {
                tapLabels.add("Turn Clear display on or off");
                tapValues.add("clear_display");
            }
            String[] tapLabelArray = tapLabels.toArray(new String[0]);
            String[] tapValueArray = tapValues.toArray(new String[0]);
            addPreference(new ChoicePreference(context, "Double tap", Settings.DOUBLE_TAP_ACTION,
                    tapLabelArray, tapValueArray));
            // Four corners with the same choices, after OmerKurdi79's version (#232).
            addPreference(new TogglePreference(context, "Double tap by corner",
                    "Give each quarter of the video its own double tap choice. The Double tap row above is used while this is off.",
                    Settings.DOUBLE_TAP_SPLIT_ZONES));
            addPreference(new ChoicePreference(context, "Top left double tap",
                    Settings.DOUBLE_TAP_TOP_LEFT_ACTION, tapLabelArray, tapValueArray));
            addPreference(new ChoicePreference(context, "Top right double tap",
                    Settings.DOUBLE_TAP_TOP_RIGHT_ACTION, tapLabelArray, tapValueArray));
            addPreference(new ChoicePreference(context, "Bottom left double tap",
                    Settings.DOUBLE_TAP_BOTTOM_LEFT_ACTION, tapLabelArray, tapValueArray));
            addPreference(new ChoicePreference(context, "Bottom right double tap",
                    Settings.DOUBLE_TAP_BOTTOM_RIGHT_ACTION, tapLabelArray, tapValueArray));
        }
        if (SettingsStatus.swipeLeftEnabled) {
            addPreference(new ChoicePreference(context, "Swipe left", Settings.SWIPE_LEFT_ACTION,
                    new String[]{"PineDrama default (open the creator's profile)", "Do nothing", "Open comments"},
                    new String[]{"default", "nothing", "comments"}));
        }
        if (SettingsStatus.longPressEnabled) {
            // Double tap's actions and a like, which PineDrama's own double tap already does.
            List<String> pressLabels = new ArrayList<>(Arrays.asList("PineDrama default",
                    "Do nothing", "Like the video", "Open comments", "Save the original sound",
                    "Copy the video link", "Copy the sound link", "Find the sound on YouTube Music",
                    "Set a sleep timer that closes PineDrama", "Save the frame on screen as a photo",
                    "Save the video's cover", "Open the search page"));
            List<String> pressValues = new ArrayList<>(Arrays.asList("default", "nothing", "like", "comments",
                    "original_sound", "copy_link", "copy_sound_link", "youtube_music", "sleep_timer", "save_frame",
                    "save_cover", "open_search"));
            if (SettingsStatus.automaticClearDisplayEnabled) {
                pressLabels.add("Turn Clear display on or off");
                pressValues.add("clear_display");
            }
            addPreference(new ChoicePreference(context, "Long press", Settings.LONG_PRESS_ACTION,
                    pressLabels.toArray(new String[0]), pressValues.toArray(new String[0])));
            addPreference(new TogglePreference(context, "Only on the sides of the video",
                    "Your Long press choice runs only on the left and right thirds of the video. "
                            + "A press in the middle still does what PineDrama does. "
                            + "It needs a Long press choice other than PineDrama default.",
                    Settings.LONG_PRESS_SIDES_ONLY));
            addPreference(new TogglePreference(context, "Seek from the edges",
                    "Press and hold the left or right third of the screen to jump back or forward. "
                            + "The middle third keeps the Long press action.", Settings.EDGE_SEEK));
            addPreference(new NumberInputPreference(context, "Seek by",
                    "How far each edge press moves the video.", Settings.EDGE_SEEK_SECONDS, "%1$s s"));
        }
        // Three more long presses, each its own patch. They sat under Player on the App page,
        // two pages away from the Long press row they belong beside.
        if (SettingsStatus.longPressSpeedLockEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Lock the hold speed with a pull down",
                    "Use PineDrama's own hold, pull down and release gesture to keep playing at the hold speed, "
                            + "2x unless Playback sets another.",
                    Settings.ENABLE_LONG_PRESS_SPEED_LOCK
            ));
        }
        if (SettingsStatus.disableLongPressQuickShareEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep long press from quick sharing",
                    "Stop a long press on Share from opening PineDrama's quick share action.",
                    Settings.DISABLE_LONG_PRESS_QUICK_SHARE
            ));
        }
        if (SettingsStatus.disableLongPressRepostEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep long press from reposting",
                    "Stop a long press on Like from opening PineDrama's repost action.",
                    Settings.DISABLE_LONG_PRESS_REPOST
            ));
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
        }
    }
}
