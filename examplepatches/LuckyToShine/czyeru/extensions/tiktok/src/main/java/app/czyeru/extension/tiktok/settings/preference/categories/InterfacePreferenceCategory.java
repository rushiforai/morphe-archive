/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import android.preference.PreferenceScreen;

import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.feed.FeedTextSize;
import app.czyeru.extension.tiktok.font.UiScale;
import app.czyeru.extension.tiktok.settings.preference.SwitchListPreference;
import app.czyeru.extension.tiktok.settings.preference.PopupLabelChecklistPreference;
import app.czyeru.extension.tiktok.feed.BurnInGuard;
import app.czyeru.extension.tiktok.settings.preference.LocalProfileCountsPreference;
import app.czyeru.extension.tiktok.settings.preference.FollowListExportPreference;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public final class InterfacePreferenceCategory extends ConditionalPreferenceCategory {
    public InterfacePreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Interface");
    }

    @Override
    public boolean getSettingsStatus() {
        return SettingsStatus.captchaPopupSuppressionEnabled
                || SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.hideFeedLiveButtonEnabled
                || SettingsStatus.hideFeedSearchButtonEnabled
                || SettingsStatus.alwaysShowPublishDateEnabled
                || SettingsStatus.feedTextSizeEnabled
                || SettingsStatus.uiScaleEnabled
                || SettingsStatus.videoOverlaysEnabled
                || SettingsStatus.avatarRingsEnabled
                || SettingsStatus.musicDiscSpinEnabled
                || SettingsStatus.popupLabelsEnabled
                || SettingsStatus.storyOverLiveEnabled
                || SettingsStatus.systemFontEnabled
                || SettingsStatus.profileBackgroundEnabled
                || SettingsStatus.followStatusEnabled;
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.hideFeedLiveButtonEnabled
                || SettingsStatus.hideFeedSearchButtonEnabled) {
            addPreference(group(context, "Feed controls"));
        }
        if (SettingsStatus.hideFeedFollowButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed follow button",
                    "Hide the + follow button below creator avatars in video feeds. Requires restart.",
                    Settings.HIDE_FEED_FOLLOW_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedSaveButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed save button",
                    "Hide the save/favourites button from the video feed interaction rail. Requires restart.",
                    Settings.HIDE_FEED_SAVE_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedLiveButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed LIVE button",
                    "Hide the LIVE button at the top left of video feeds. Requires restart.",
                    Settings.HIDE_FEED_LIVE_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedSearchButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed search button",
                    "Hide the search button at the top right of video feeds. Requires restart.",
                    Settings.HIDE_FEED_SEARCH_BUTTON
            ));
        }

        if (SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.captchaPopupSuppressionEnabled) {
            addPreference(group(context, "Promotions and dialogs"));
        }
        if (SettingsStatus.promotionalBannersEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide floating promotions",
                    "Hide floating promotion badges, coins, and timer banners on the homepage.",
                    Settings.HIDE_HOMEPAGE_COIN
            ));
        }
        if (SettingsStatus.captchaPopupSuppressionEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide CAPTCHA popups",
                    "Hide browsing and LIVE puzzle dialogs. Login and account verification remain available.",
                    Settings.HIDE_CAPTCHA_POPUPS
            ));
        }

        if (SettingsStatus.alwaysShowPublishDateEnabled) {
            addPreference(group(context, "Video information"));
            addPreference(new TogglePreference(
                    context,
                    "Always show publish date",
                    "Always show the publish date in video author information. Requires restart.",
                    Settings.ALWAYS_SHOW_PUBLISH_DATE
            ));
        }
        if (SettingsStatus.feedTextSizeEnabled || SettingsStatus.uiScaleEnabled) {
            addPreference(group(context, "Text and interface size"));
        }
        if (SettingsStatus.feedTextSizeEnabled) {
            addPreference(new NumberInputPreference(context, "Description text size",
                    L10n.f(context, "Use 0 for TikTok's size, or %1$d to %2$d. Sizes the description below the author's name and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_DESCRIPTION_TEXT_SIZE, 0, FeedTextSize.MAX_TEXT_SIZE));
            addPreference(new NumberInputPreference(context, "Author text size",
                    L10n.f(context, "Use 0 for TikTok's size, or %1$d to %2$d. Sizes the author's name and the post date next to it, and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_AUTHOR_TEXT_SIZE, 0, FeedTextSize.MAX_TEXT_SIZE));
            addPreference(new ChoicePreference(context, "Video text color", Settings.FEED_TEXT_COLOR,
                    new String[]{"TikTok's color", "White", "Light gray", "Gray", "Black", "Yellow"},
                    new String[]{"off", "white", "light_gray", "gray", "black", "yellow"}));
            addPreference(new ChoicePreference(context, "Backdrop behind video text", Settings.FEED_TEXT_BACKDROP,
                    new String[]{"None", "Black", "Dark gray", "Gray", "White"},
                    new String[]{"off", "black", "dark_gray", "gray", "white"}));
        }
        if (SettingsStatus.uiScaleEnabled) {
            addPreference(new NumberInputPreference(context,
                    "UI size",
                    "Makes TikTok's whole interface smaller, text and buttons alike, so more fits "
                            + "on screen. 100 leaves it as it is, 50 is the smallest. Restart TikTok to see the change.",
                    Settings.UI_SCALE_PERCENT, UiScale.MIN_PERCENT, 100));
        }
        if (SettingsStatus.videoOverlaysEnabled || SettingsStatus.avatarRingsEnabled || SettingsStatus.musicDiscSpinEnabled || SettingsStatus.popupLabelsEnabled || SettingsStatus.storyOverLiveEnabled || SettingsStatus.systemFontEnabled) {
            addPreference(group(context, "Video overlays and fonts"));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            // One row over the six hides and the counts. Six rows that each said "Hide the ...
            // button" read the same choice seven times over; the row's second line says what
            // is hidden at a glance.
            List<SwitchListPreference.Item> hides = new ArrayList<>();
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Avatar and follow button"), Settings.HIDE_RAIL_FOLLOW));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Like"), Settings.HIDE_RAIL_LIKE));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Comments"), Settings.HIDE_RAIL_COMMENTS));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Save"), Settings.HIDE_RAIL_FAVOURITE));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Share"), Settings.HIDE_RAIL_SHARE));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Music disc"), Settings.HIDE_RAIL_MUSIC));
            hides.add(new SwitchListPreference.Item(L10n.t(context, "Counts under the buttons"), Settings.HIDE_RAIL_COUNTS));
            addPreference(new SwitchListPreference(context, "feed_right_column_hides",
                    "Hide buttons in the right column",
                    "Pick the buttons to take off the column. The rest stay where they are.",
                    hides));
            addPreference(new TogglePreference(
                    context,
                    "Hide the right column",
                    "Hide the whole column on the right, from the avatar down to the music disc.",
                    Settings.HIDE_FEED_ACTION_BAR
            ));
            // Two choices, not four. The right column has no room between its slots, so a
            // glyph grown by more than a quarter lands on the count under it or the button
            // above it (S22, 2026-09-17); 1.5x and 2x were offered before that was measured.
            addPreference(new ChoicePreference(context, "Feed button size", Settings.TOUCH_TARGET_SCALE,
                    new String[]{"Normal", "Larger (1.25x)"},
                    new String[]{"1", "1.25"}));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the caption",
                    "Hide the description under the creator's name on the feed.",
                    Settings.HIDE_FEED_CAPTION
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the music line",
                    "Hide the track name beside the caption.",
                    Settings.HIDE_FEED_MUSIC
            ));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Also on opened videos",
                    "Hide the search bar at the top of videos you open from search, a profile or your watch history. The Back button stays.",
                    Settings.HIDE_OPENED_VIDEO_SEARCH
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the Back button there too",
                    "Hide the Back button beside that search bar as well. Your phone's back gesture or button still takes you back.",
                    Settings.HIDE_OPENED_VIDEO_BACK
            ));
        }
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
                    "Hide the flag button TikTok puts above the creator's picture in some regions. You can still report a video from the share menu.",
                    Settings.HIDE_FEED_REPORT_BUTTON
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide location labels",
                    "Hide place badges on videos, including cards with multiple places. Videos and your location permissions stay unchanged.",
                    Settings.HIDE_LOCATION_LABELS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide effect and template tags",
                    "Hide the tags above a video's description that invite you to try an effect, a template, CapCut or an AI style. Location labels and the music line have their own switches.",
                    Settings.HIDE_CREATION_TAGS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide surveys",
                    "Hide the question cards TikTok slides over a video near its end, and the buttons that ask if you're interested in it.",
                    Settings.HIDE_FEED_SURVEYS
            ));
            if (SettingsStatus.mayKnowTagEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide the people you may know tag",
                        "Hide the small tag next to the creator's name that says you may know them. The video stays.",
                        Settings.HIDE_MAY_KNOW_TAG
                ));
            }
            if (SettingsStatus.pauseIconEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide the pause icon",
                        "A tap still pauses and plays the video, but the big play icon doesn't show over it.",
                        Settings.HIDE_PAUSE_ICON
                ));
            }
            if (SettingsStatus.footnotesEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide Footnotes",
                        "Hide the Footnotes banner TikTok shows on a video that has a note attached. The video and its comments stay as they are.",
                        Settings.HIDE_FOOTNOTES
                ));
            }
            if (SettingsStatus.followingSkylightEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide the LIVE row on Following",
                        "Hide the row of LIVE and story circles across the top of the Following feed, and the pill that counts them. For You is left as it is.",
                        Settings.HIDE_FOLLOWING_LIVE_ROW
                ));
            }
            addPreference(new TogglePreference(
                    context,
                    "Glass Stories button on Following",
                    "The Stories button at the top of the Following feed turns to glass with round ends. On Android 12 and up, the video behind it is blurred too.",
                    Settings.GLASS_STORIES_PILL
            ));
            if (SettingsStatus.storyRowButtonsEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide the All button on Following",
                        "Hide the All button at the end of the story row on the Following feed. The row and its stories stay.",
                        Settings.HIDE_FOLLOWING_ALL_BUTTON
                ));
                addPreference(new TogglePreference(
                        context,
                        "Hide the Create circle in story rows",
                        "Hide the Create circle at the start of the story row on the Following feed and in the Inbox. Your own Story still shows there once you post one.",
                        Settings.HIDE_STORY_CREATE
                ));
            }
            if (SettingsStatus.repostChipEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide the repost chip",
                        "Takes out the small bar above the progress bar that says a friend reposted the video, or asks you to repost it.",
                        Settings.HIDE_REPOST_CHIP
                ));
            }
            addPreference(new TogglePreference(
                    context,
                    "Hide Search this image prompts",
                    "Hide the \"Search this image\" prompt shown over videos. The feed search button and suggestions above comments are separate settings.",
                    Settings.HIDE_VISUAL_SEARCH
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the comment bar on opened videos",
                    "Take the Add comment bar off videos you open from a profile, a hashtag, a sound or search, so the video fills the screen down to the bottom. The comment button on the right still opens comments.",
                    Settings.HIDE_DETAIL_COMMENT_BAR
            ));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the Clear display controls",
                    "While Clear display is on, also hide the progress bar, the close button and the pause and speed buttons at the bottom. You can still drag along the bottom edge to move through the video. To leave Clear display, press and hold the video and tap Restore display, or pinch the screen.",
                    Settings.HIDE_CLEAR_DISPLAY_CONTROLS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep the progress bar",
                    "Hide the Clear display controls leaves the progress bar in sight, so you can still see and drag it.",
                    Settings.KEEP_CLEAR_DISPLAY_SEEK_BAR
            ));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new NumberInputPreference(
                    context,
                    "Fade the video controls",
                    "Fade the buttons, caption and tabs over the video to this level instead of hiding them. 100 leaves them as TikTok draws them. Faded controls still take taps. At 0 the buttons and caption are hidden, and the tabs stay at 10.",
                    Settings.FADE_CONTROLS_OPACITY, 0, 100
            ));
            addPreference(new NumberInputPreference(
                    context,
                    "Fade the name, date and caption",
                    "Draws the creator's name, the date, the caption and the music line over the video at this level, and they still take taps. At 100 they follow Fade the video controls. At 0 they're hidden.",
                    Settings.FADE_CAPTION_OPACITY, 0, 100
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep faded controls in Clear display",
                    "With the fade below 100, the buttons and caption stay on screen at that level in Clear display, and taps go through them to the video. Off, Clear display hides them the way it does at 100.",
                    Settings.FADE_IN_CLEAR_DISPLAY
            ));
            // #374: the fade at 0 on a tap, with every control still where it was.
            addPreference(new TogglePreference(
                    context,
                    "Invisible controls button",
                    "A small eye button at the top left of the main feed. Tap it and the buttons, caption and tabs go invisible but still take taps, which helps against burn-in on OLED screens. Tap it again to bring them back. They stay the way you left them across videos and restarts. Videos you open from a profile or search keep their controls.",
                    Settings.INVISIBLE_CONTROLS_BUTTON
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep the caption in sight",
                    "While the controls are invisible on the main feed, the creator's name, the caption and the music line stay in sight.",
                    Settings.INVISIBLE_CONTROLS_KEEP_CAPTION
            ));
            addPreference(new TogglePreference(
                    context,
                    "See-through bottom bar",
                    "Let the video reach the bottom of the screen on the main feed and show the tabs over it with no bar behind them.",
                    Settings.SEE_THROUGH_BOTTOM_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Stop the blink under the bar",
                    "If the feed's video blinks as you swipe with See-through bottom bar on, this draws it inside TikTok instead of on a layer of its own. It can use a little more battery. Needs See-through bottom bar.",
                    Settings.SEE_THROUGH_VIDEO_IN_WINDOW
            ));
            // #436: Community and the other pages that stop at the bar, under it.
            addPreference(new TogglePreference(
                    context,
                    "Pages under the bar",
                    "Lets Home's Community grid and other pages that stop above the tabs run on under the see-through bar, so they show through it in place of the black or white band. Their last row still scrolls up clear of the tabs. Needs See-through bottom bar.",
                    Settings.PAGES_UNDER_BOTTOM_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Floating bottom bar",
                    "Show the main feed's tabs on a rounded, see-through dark pill that floats over the video. Needs See-through bottom bar.",
                    Settings.FLOATING_BOTTOM_BAR
            ));
            addPreference(new ChoicePreference(context, "Pill height", Settings.GLASS_BAR_HEIGHT,
                    new String[]{"Compact", "Standard"},
                    new String[]{"compact", "standard"}));
            addPreference(new ChoicePreference(context, "Pill corners", Settings.GLASS_CORNERS,
                    new String[]{"Standard", "Rounder", "Fully round"},
                    new String[]{"standard", "rounder", "round"}));
            addPreference(new TogglePreference(
                    context,
                    "Liquid glass look",
                    "Draw the main feed's floating pill as glass, lighter and more see-through, with a bright rim along its top edge. Needs Floating bottom bar.",
                    Settings.LIQUID_GLASS_BOTTOM_BAR
            ));
            addPreference(new ChoicePreference(context, "Glass opacity", Settings.GLASS_OPACITY,
                    new String[]{"Most see-through", "More see-through", "Standard", "Frosted"},
                    new String[]{"clear", "light", "standard", "frosted"}));
            addPreference(new TogglePreference(
                    context,
                    "Glass lens on the current tab",
                    "On the main feed, a raised bubble of glass sits behind the tab you're on and slides to the next tab you pick. Works on any bottom bar, with or without Liquid glass look.",
                    Settings.GLASS_TAB_LENS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Slide across the tabs",
                    "On the main feed, slide a finger along the tabs and the lens follows it. Let go and that tab opens. Taps and long presses work as before. Needs Glass lens on the current tab.",
                    Settings.GLASS_TAB_SLIDE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Liquid glass when held",
                    "On the main feed, hold a finger on the tabs and the glass lens slides under it and swells, the tab beneath it grows, and they wobble back when you let go. On Android 13 and up the tabs bend at the lens's edge and split into color, and with Blur the video behind the bar so does the video. Needs Glass lens on the current tab.",
                    Settings.GLASS_LIQUID_HOLD
            ));
            addPreference(new TogglePreference(
                    context,
                    "Haptics on the tabs",
                    "On the main feed, a light tick each time the glass lens passes a tab, as it slides after a tap or under your finger. Needs Glass lens on the current tab.",
                    Settings.GLASS_HAPTICS
            ));
            addPreference(new ChoicePreference(context, "Haptic style", Settings.GLASS_HAPTIC_STYLE,
                    new String[]{"Short pulse", "Phone's click", "Soft tick", "Full tick"},
                    new String[]{"short", "system", "soft", "full"}));
            addPreference(new TogglePreference(
                    context,
                    "Blur the video behind the bar",
                    "Blur the part of the video that sits behind the glass pill on the main feed, so it looks like frosted glass. Needs Liquid glass look and Android 12 and up.",
                    Settings.GLASS_VIDEO_BLUR
            ));
            addPreference(new ChoicePreference(context, "Blur strength", Settings.GLASS_BLUR_STRENGTH,
                    new String[]{"Soft blur", "Standard", "Strong blur"},
                    new String[]{"light", "standard", "strong"}));
            addPreference(new TogglePreference(
                    context,
                    "Bend the video at the edges",
                    "The glass pill's edges bend the blurred feed video behind them, like the rim of real glass, and its colors come through a little richer. Needs Blur the video behind the bar and Android 13 and up.",
                    Settings.GLASS_REFRACTION
            ));
            addPreference(new TogglePreference(
                    context,
                    "Glass sheets and menus",
                    "Draws the comment sheet, the share sheet, a video's long-press menu, the profile's side menu and the settings windows as glass in their own color, with a thin bright edge. On Android 12 and up what's behind them is blurred. Glass opacity and Pill corners set how solid and how round they are. A LIVE room's own panels stay as they are.",
                    Settings.GLASS_SHEETS
            ));
            addPreference(new TogglePreference(
                    context,
                    "See-through status bar",
                    "Let the video reach the top of the screen, with the clock and status icons over it. Works on the main feed and on videos you open from search, a profile or your Liked and Favorites. The tabs at the top stay where they are.",
                    Settings.SEE_THROUGH_STATUS_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Shade behind the status bar",
                    "A soft dark fade behind the clock and status icons, so they stay easy to read over a bright video. Needs See-through status bar.",
                    Settings.STATUS_BAR_SHADE
            ));
            addPreference(new ChoicePreference(context, "Burn-in guard", Settings.BURN_IN_GUARD,
                    new String[]{"Off", "Dim when idle", "Dim when idle and shift"},
                    new String[]{BurnInGuard.OFF, BurnInGuard.DIM, BurnInGuard.DIM_AND_SHIFT}));
            addPreference(new NumberInputPreference(context, "Burn-in guard dim level",
                    L10n.f(context, "How solid the buttons, caption and tabs are while dimmed, from %1$d to %2$d. Lower dims them more.",
                            BurnInGuard.MIN_IDLE_LEVEL, BurnInGuard.MAX_IDLE_LEVEL),
                    Settings.BURN_IN_GUARD_LEVEL, BurnInGuard.MIN_IDLE_LEVEL, BurnInGuard.MAX_IDLE_LEVEL));
        }
        if (SettingsStatus.videoOverlaysEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide the status bar",
                    "Keep the clock and status icons off the screen while TikTok is open. "
                            + "Swipe down from the top to peek at them.",
                    Settings.HIDE_STATUS_BAR
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the status bar in LIVE rooms",
                    "Let a LIVE fill the screen up to the top edge. The status bar comes back when "
                            + "you leave the LIVE. Swipe down from the top to peek at it.",
                    Settings.HIDE_STATUS_BAR_IN_LIVE
            ));
            addPreference(new TogglePreference(
                    context,
                    "Show a LIVE under the status bar",
                    "Let a LIVE reach the top edge with the clock and status icons over it, instead "
                            + "of a black strip. Hide the status bar in LIVE rooms takes them away instead.",
                    Settings.LIVE_UNDER_STATUS_BAR
            ));
        }
        if (SettingsStatus.avatarRingsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Remove story rings",
                    "Take the story ring off profile pictures on the feed, in comments and on profiles. Tapping a picture opens the profile instead of the story.",
                    Settings.HIDE_STORY_RINGS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Remove the LIVE ring",
                    "Take the pulsing LIVE ring off profile pictures on the feed, in comments and on profiles. Tapping the picture of a creator who's live opens their profile instead of the LIVE.",
                    Settings.HIDE_LIVE_RING
            ));
            // #351: where the two switches above reach, one screen each. The Inbox, chats and
            // search follow the two switches alone.
            addPreference(new TogglePreference(
                    context,
                    "Remove rings on the feed",
                    "Take the rings off the creator's picture in the feed's right column. Needs Remove story rings or Remove the LIVE ring.",
                    Settings.HIDE_RINGS_FEED
            ));
            addPreference(new TogglePreference(
                    context,
                    "Remove rings in comments",
                    "Take the rings off profile pictures in comments. Needs Remove story rings or Remove the LIVE ring.",
                    Settings.HIDE_RINGS_COMMENTS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Remove rings on profiles",
                    "Take the rings off the big picture at the top of a profile. Needs Remove story rings or Remove the LIVE ring.",
                    Settings.HIDE_RINGS_PROFILES
            ));
        }
        if (SettingsStatus.musicDiscSpinEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Spin the music disc",
                    "Turn the music disc at the bottom of the right column while a video plays, the way TikTok used to.",
                    Settings.SPIN_MUSIC_DISC
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep the music disc still",
                    "Hold the music disc at the bottom of the right column still, even where TikTok turns it. This overrides Spin the music disc.",
                    Settings.STOP_MUSIC_DISC_SPIN
            ));
        }
        if (SettingsStatus.popupLabelsEnabled) {
            addPreference(new PopupLabelChecklistPreference(context));
            addPreference(new TogglePreference(
                    context,
                    "Hide the LIVE bubble",
                    "Stop the bubble TikTok floats at the top of the feed to point you to a LIVE.",
                    Settings.HIDE_LIVE_BUBBLE
            ));
            // Left out with its hook on a build where the triggers' check wasn't found.
            if (SettingsStatus.windDownScreensEnabled) {
                addPreference(new TogglePreference(
                        context,
                        "Hide TikTok's wind-down screens",
                        "Stops the bedtime wind-down, the breathing exercise and the daily "
                                + "limit screen TikTok puts over the feed. Works only on "
                                + "accounts TikTok knows belong to adults. Teen accounts, and "
                                + "ones a parent links with Family Pairing, keep them. With "
                                + "Leave when TikTok says time is up on, the daily limit screen "
                                + "still shows so that switch can work.",
                        Settings.HIDE_WIND_DOWN_SCREENS
                ));
            }
        }
        if (SettingsStatus.storyOverLiveEnabled) {
            // #233. TikTok's profile picture and Inbox chat picture open the LIVE over a Story.
            // With this on the Story comes first, and the next tap on the same picture still
            // joins the LIVE.
            addPreference(new TogglePreference(
                    context,
                    "Open the Story when a creator is LIVE",
                    "When a creator who's LIVE also has a Story, tapping their picture on their profile or on your chat with them in the Inbox opens the Story. Tap the picture again to join the LIVE.",
                    Settings.OPEN_STORY_OVER_LIVE
            ));
        }
        if (SettingsStatus.systemFontEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Use system font",
                    "Shows TikTok's text in your phone's font instead of TikTok Sans. Icons and "
                            + "gift animations keep their own fonts. Restart TikTok to see the "
                            + "change.",
                    Settings.SYSTEM_FONT
            ));
            // Its own hook, in androidx EmojiCompat rather than the font engine, but the same
            // patch: picking Use system font brings both switches.
            addPreference(new TogglePreference(
                    context,
                    "Use system emoji",
                    "Shows every emoji in your phone's own emoji font. The newest emoji your "
                            + "phone doesn't have yet may show as a box or in pieces.",
                    Settings.SYSTEM_EMOJI
            ));
        }
        if (SettingsStatus.profileBackgroundEnabled || SettingsStatus.followStatusEnabled) {
            addPreference(group(context, "Profiles"));
        }
        if (SettingsStatus.profileBackgroundEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Profile background",
                    "Opens TikTok's own profile background editor in Edit profile, and shows the "
                            + "backgrounds other profiles have set. TikTok's servers may still refuse "
                            + "to save one for an account TikTok hasn't offered it to yet.",
                    Settings.PROFILE_BACKGROUND
            ));
        }
        if (SettingsStatus.followStatusEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show follow status",
                    "Under the @username on a profile, say whether it follows you or doesn't follow "
                            + "you back. Follower and following lists mark the accounts you follow "
                            + "that don't follow you back.",
                    Settings.SHOW_FOLLOW_STATUS
            ));
            addPreference(new TogglePreference(context, "Show when an account was made",
                    "Under the @username on someone else's profile, show the month and year the "
                            + "account was made. It's read from the account's ID, so very old "
                            + "accounts show nothing.",
                    Settings.SHOW_JOIN_DATE));
            addPreference(new TogglePreference(context, "Show how many videos a profile has",
                    "Under the @username on a profile, yours included, show how many videos it "
                            + "has, as TikTok counts them.",
                    Settings.SHOW_PROFILE_VIDEO_COUNT));
            addPreference(new TogglePreference(context, "Show what changed since your last visit",
                    "Under the @username on a profile, show how its followers, following, likes "
                            + "and videos changed since you last opened it. The counts are kept on "
                            + "this phone only.",
                    Settings.SHOW_PROFILE_CHANGES));
            addPreference(new TogglePreference(context, "Yellow counts for private lists",
                    "On a profile that keeps its followers or following list private, that count "
                            + "shows in yellow, so you can tell it's private before you tap it. Yours too.",
                    Settings.YELLOW_PRIVATE_LISTS));
            addPreference(new TogglePreference(context, "Local profile counts",
                    "Show chosen counts on your own profile on this phone. Other people see the real counts.",
                    Settings.LOCAL_PROFILE_COUNTS));
            addPreference(new LocalProfileCountsPreference(context));
            addPreference(new TogglePreference(context, "Local edits on other profiles",
                    "Adds an Edit on this phone button under the @username on someone else's profile. "
                            + "Set their follower, following and likes counts, and pick a profile "
                            + "picture and a cover for them. A cover shows only where TikTok shows a "
                            + "picture background. It's all kept on this phone, nothing is sent to "
                            + "TikTok, and Use TikTok's in the editor puts a profile back.",
                    Settings.LOCAL_OTHER_PROFILES));
            addPreference(new TogglePreference(context, "Local verified badge",
                    "Show a verified badge on your own profile on this phone. Other people see your real status.",
                    Settings.LOCAL_PROFILE_VERIFIED_BADGE));
            // Hushfeed's custom badge picture rows need its settings screen's file picker; not ported.
            addPreference(new TogglePreference(context, "Hide your account warning",
                    "Hide the restriction notice on your own profile on this phone. TikTok's restrictions and appeals still apply.",
                    Settings.HIDE_OWN_PROFILE_RESTRICTION_NOTICE));
            addPreference(new FollowListExportPreference(context));
        }
    }
}
