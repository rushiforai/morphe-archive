package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.os.Build;
import android.preference.PreferenceScreen;

import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;
import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.playback.PlaybackQuality;
import app.czyeru.extension.tiktok.settings.preference.SwitchListPreference;
import app.czyeru.extension.tiktok.settings.preference.InputTextPreference;
import java.util.List;
import java.util.ArrayList;

/**
 * Playback settings of the patches ported from Hushfeed
 * (https://github.com/SysAdminDoc/hushfeed) at b05529fe9. Row texts are Hushfeed's.
 */
@SuppressWarnings("deprecation")
public final class PlaybackPreferenceCategory extends ConditionalPreferenceCategory {
    public PlaybackPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Playback");
    }

    /** Whether any of these patches is in this build. */
    public static boolean anyIncluded() {
        return SettingsStatus.sdrPlaybackEnabled
                || SettingsStatus.h264PlaybackEnabled
                || SettingsStatus.keepPulledSoundsEnabled
                || SettingsStatus.originalAudioEnabled
                || SettingsStatus.refreshRateEnabled
                || SettingsStatus.videoFitEnabled
                || SettingsStatus.feedMuteEnabled
                || SettingsStatus.autoAdvanceEnabled
                || SettingsStatus.backgroundPlayEnabled
                || SettingsStatus.fullScreenHoldEnabled
                || SettingsStatus.fullScreenNextVideosEnabled
                || SettingsStatus.playbackQualityEnabled
                || SettingsStatus.storyControlsEnabled
                || SettingsStatus.liveControlsEnabled
                || SettingsStatus.pictureInPictureEnabled;
    }

    /** How many of these switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.sdrPlaybackEnabled && Settings.PLAY_SDR.get()) on++;
        if (SettingsStatus.h264PlaybackEnabled && Settings.PREFER_H264.get()) on++;
        if (SettingsStatus.keepPulledSoundsEnabled && Settings.KEEP_PULLED_SOUNDS.get()) on++;
        if (SettingsStatus.originalAudioEnabled && Settings.ORIGINAL_AUDIO.get()) on++;
        if (SettingsStatus.refreshRateEnabled && Settings.UNCAP_REFRESH_RATE.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.FIT_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.FILL_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.STRETCH_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.BLEND_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN.get()) on++;
        if ((SettingsStatus.feedMuteEnabled) && Settings.FEED_MUTE_BUTTON.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE_HIDE_PANEL_ACTION.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE_SEARCH.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_PLAY.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_REPLAY.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_PLAY_MENU.get()) on++;
        if ((SettingsStatus.fullScreenHoldEnabled) && Settings.FULL_SCREEN_HOLD.get()) on++;
        if ((SettingsStatus.fullScreenNextVideosEnabled) && Settings.FULL_SCREEN_NEXT_VIDEOS.get()) on++;
        if ((SettingsStatus.storyControlsEnabled) && Settings.STORY_LOOP.get()) on++;
        if ((SettingsStatus.storyControlsEnabled) && Settings.STORY_PHOTO_HOLD.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.STOP_LIVE_AUTO_ENTER.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.HIDE_LIVE_SERVICE_PLUS.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.HIDE_LIVE_AI_SUMMARY.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.SHOW_EXACT_LIVE_VIEWERS.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.SHOW_EXACT_BATTLE_SCORES.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_ROOM_INFO.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_RUNNING_TIME.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_FOLLOWING_ROW_ORDER.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.OFFER_LIVE_QUALITY.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.REMEMBER_LIVE_QUALITY.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_AUDIO_ONLY.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.OFFER_LIVE_CLEAR_SCREEN.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.KEEP_LIVE_CLEAR_SCREEN.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.HIDE_LIVE_CHAT.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.OFFER_LIVE_FULL_SCREEN.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.DARK_LIVE_PANELS.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.RECORD_LIVE.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.AUTO_RECORD_LIVE.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_AUTO_TAP.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_BUTTONS_IN_MENU.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_NAME_ALERTS.get()) on++;
        if ((SettingsStatus.liveControlsEnabled) && Settings.LIVE_NAME_ALERTS_LISTEN.get()) on++;
        if ((SettingsStatus.pictureInPictureEnabled) && Settings.PICTURE_IN_PICTURE.get()) on++;
        return on;
    }

    @Override
    public boolean getSettingsStatus() {
        return anyIncluded();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.sdrPlaybackEnabled) {
            addPreference(new TogglePreference(context, "Play SDR instead of HDR",
                    "HDR videos light the screen extra bright. This plays the standard (SDR) "
                            + "version instead, so the screen doesn't jump to full brightness. "
                            + "Videos with no standard version still play in HDR.",
                    Settings.PLAY_SDR));
        }
        if (SettingsStatus.h264PlaybackEnabled) {
            addPreference(new TogglePreference(context, "Prefer H.264 video",
                    "Picks the older H.264 video format when TikTok also offers a newer one "
                            + "(HEVC or ByteVC2). It helps phones that stutter or run hot. "
                            + "Videos without an H.264 version still play.",
                    Settings.PREFER_H264));
        }
        if (SettingsStatus.keepPulledSoundsEnabled) {
            addPreference(new TogglePreference(context, "Play sounds TikTok pulled",
                    "Play the audio on videos TikTok silenced because their sound was pulled for "
                            + "copyright or in your region. TikTok may still say the sound isn't "
                            + "available.",
                    Settings.KEEP_PULLED_SOUNDS));
        }
        if (SettingsStatus.originalAudioEnabled) {
            addPreference(new TogglePreference(context, "Play original audio",
                    "Play videos and mini dramas in their own language instead of TikTok's AI dub "
                            + "in your app language. Captions and translations stay as they are.",
                    Settings.ORIGINAL_AUDIO));
        }
        if (SettingsStatus.refreshRateEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the screen's refresh rate",
                    "Stops TikTok from slowing your screen to match each video's frame rate. On "
                            + "a 90 or 120 Hz phone, that request makes the whole app, "
                            + "scrolling too, run slower.",
                    Settings.UNCAP_REFRESH_RATE
            ));
        }
        if (SettingsStatus.videoFitEnabled) {
            TogglePreference fit = new TogglePreference(context, "Fit the video to the screen",
                    "Show the whole video instead of cropping it to the window. Nothing changes "
                            + "on a tall phone, where it already fits. On a folding phone opened "
                            + "up, a squarer screen or a split view the sides or the ends stop "
                            + "being cut off. Photo slideshows get the same treatment on a squarer screen.",
                    Settings.FIT_VIDEO_TO_SCREEN);
            TogglePreference fill = new TogglePreference(context, "Fill the screen with the video",
                    "Crop the video until it covers the whole window. On a tall phone the black "
                            + "strip TikTok leaves under a video goes and so does a little of each side.",
                    Settings.FILL_VIDEO_TO_SCREEN);
            TogglePreference stretch = new TogglePreference(context, "Stretch the video to the screen",
                    "Cover the whole window without cropping anything. The video gets a little "
                            + "taller or wider to do it. A video far from the screen's shape keeps "
                            + "TikTok's size.",
                    Settings.STRETCH_VIDEO_TO_SCREEN);
            TogglePreference blend = new TogglePreference(context, "Crop and stretch to fill the screen",
                    "Cover the whole window with half the crop of Fill and half the stretch of "
                            + "Stretch, so neither is easy to spot. A video far from the screen's "
                            + "shape keeps TikTok's size.",
                    Settings.BLEND_VIDEO_TO_SCREEN);
            // Drawn with a shader Android 13 brought in (#421). Below that it would only crop
            // and stretch like the row above, so it isn't offered.
            TogglePreference middle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? new TogglePreference(context, "Keep the middle unstretched",
                    "Cover the whole window and keep the middle of the video at its own shape. "
                            + "A little comes off the sides, and only the top and bottom are "
                            + "stretched. A video far from the screen's shape keeps TikTok's size.",
                    Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN)
                    : null;
            // One at a time: each sizes the video its own way, so turning one on turns the rest off.
            TogglePreference[] rows = middle == null
                    ? new TogglePreference[]{fit, fill, stretch, blend}
                    : new TogglePreference[]{fit, fill, stretch, blend, middle};
            BooleanSetting[] switches = {Settings.FIT_VIDEO_TO_SCREEN, Settings.FILL_VIDEO_TO_SCREEN,
                    Settings.STRETCH_VIDEO_TO_SCREEN, Settings.BLEND_VIDEO_TO_SCREEN,
                    Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN};
            for (int index = 0; index < rows.length; index++) {
                int chosen = index;
                rows[index].setOnPreferenceChangeListener((preference, value) -> {
                    if (Boolean.TRUE.equals(value)) {
                        // Every other switch, the one not offered below Android 13 included, so
                        // a backup that carried it can't take over once this goes off again.
                        for (int other = 0; other < switches.length; other++) {
                            if (other == chosen) continue;
                            switches[other].save(false);
                            if (other < rows.length) rows[other].setChecked(false);
                        }
                    }
                    return true;
                });
            }
            addPreference(fit);
            // #345: Fit for a folding phone's opened screen, Fill for its tall front one.
            addPreference(new TogglePreference(context, "Fill a tall screen instead",
                    "With the switch above on, the video is cropped to fill a tall screen like a "
                            + "folding phone's front screen. A squarer one, like the big screen "
                            + "opened up, still shows the whole video.",
                    Settings.FIT_FILLS_TALL_SCREEN));
            addPreference(fill);
            // #505: Fill leaves wide and square videos whole (#394); this crops them too.
            addPreference(new TogglePreference(context, "Fill wide videos too",
                    "With the switch above on, landscape and square videos are cropped to cover "
                            + "the screen too, so only their middle shows. Off, they stay whole.",
                    Settings.FILL_WIDE_VIDEOS));
            addPreference(stretch);
            addPreference(blend);
            if (middle != null) addPreference(middle);
        }

        if (SettingsStatus.feedMuteEnabled) {
            addPreference(new TogglePreference(context, "Show the mute button on videos",
                    "Add a button beside the block control that turns the feed's sound off and on.",
                    Settings.FEED_MUTE_BUTTON));
        }
        if (SettingsStatus.autoAdvanceEnabled || SettingsStatus.backgroundPlayEnabled || SettingsStatus.fullScreenHoldEnabled || SettingsStatus.fullScreenNextVideosEnabled || SettingsStatus.playbackQualityEnabled || SettingsStatus.storyControlsEnabled) {
            addPreference(group(context, "Playing and advancing"));
        }

        if (SettingsStatus.autoAdvanceEnabled) {
            addPreference(new TogglePreference(context, "Auto-advance videos",
                    "Move to the next video when the current one ends. Pauses, open dialogs and "
                            + "screen-time holds stop it. Restart TikTok to apply this.",
                    Settings.AUTO_ADVANCE));
            addPreference(new NumberInputPreference(context, "Auto-advance session limit",
                    "Zero means no limit. Counts the videos it advanced past for you, "
                            + "not the ones you swiped yourself, and starts again when the feed "
                            + "is rebuilt or you change this number.",
                    Settings.AUTO_ADVANCE_LIMIT, 0, 1000));
            addPreference(new TogglePreference(context, "Hide TikTok's Auto scroll button",
                    "Takes TikTok's own Auto scroll action out of the video panel and the Auto "
                            + "scroll label off the top of videos. Tablets and unfolded foldables "
                            + "also lose the Auto scroll switch beside videos. Works with "
                            + "Auto-advance off too.",
                    Settings.AUTO_ADVANCE_HIDE_PANEL_ACTION));
            addPreference(new TogglePreference(context, "Auto-advance in search results",
                    "Also turns on TikTok's own Auto scroll for videos opened from search. "
                            + "Restart TikTok to apply this.",
                    Settings.AUTO_ADVANCE_SEARCH));
        }
        if (SettingsStatus.backgroundPlayEnabled) {
            addPreference(new TogglePreference(context, "Keep playing in the background",
                    "The video you're watching keeps playing to its end after you leave "
                            + "TikTok or turn the screen off, with TikTok's own media notification "
                            + "to pause it. TikTok's background play switch stays on while this is "
                            + "on. Restart TikTok to apply this.",
                    Settings.BACKGROUND_PLAY));
            addPreference(new TogglePreference(context, "Replay in the background",
                    "When a video ends while TikTok plays in the background, it starts over "
                            + "instead of waiting for you to press Play in the notification. A "
                            + "call or another app's sound still pauses it.",
                    Settings.BACKGROUND_REPLAY));
            addPreference(new TogglePreference(context, "Background play in the long-press menu",
                    "Adds TikTok's own background play row to the long-press menu, so you pick it "
                            + "for one video and other videos stop as usual. Has no effect while "
                            + "Keep playing in the background is on. Restart TikTok to apply this.",
                    Settings.BACKGROUND_PLAY_MENU));
        }
        if (SettingsStatus.fullScreenHoldEnabled) {
            addPreference(new TogglePreference(context, "Stay on the video in full screen",
                    "When a video ends in full screen, stay on it instead of moving to the next "
                            + "one. Swiping still moves on.",
                    Settings.FULL_SCREEN_HOLD));
        }
        if (SettingsStatus.fullScreenNextVideosEnabled) {
            addPreference(new TogglePreference(context, "Keep the next videos in full screen",
                    "Full screen opens with just your video on most pages, so there's nothing to "
                            + "swipe to. This brings the videos after it along.",
                    Settings.FULL_SCREEN_NEXT_VIDEOS));
        }
        if (SettingsStatus.playbackQualityEnabled) {
            addPreference(new ChoicePreference(context, "Video playback quality", Settings.PLAYBACK_QUALITY,
                    new String[]{"Automatic", "Highest", "Lowest", "1080p", "720p", "540p", "480p", "360p"},
                    new String[]{"auto", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            addPreference(new ChoicePreference(context, "On mobile data", Settings.PLAYBACK_QUALITY_METERED,
                    new String[]{"No limit", "Highest", "Lowest", "1080p", "720p", "540p", "480p", "360p"},
                    new String[]{"off", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            String[] limits = PlaybackQuality.BITRATE_LIMITS;
            String[] limitLabels = new String[limits.length];
            limitLabels[0] = "No limit";
            // 1.5 Mb/s (#533) reads with the decimal mark of the language the settings show.
            java.text.NumberFormat rate = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault());
            for (int i = 1; i < limits.length; i++) {
                limitLabels[i] = L10n.f(context, "%1$s Mb/s", rate.format(new java.math.BigDecimal(limits[i])));
            }
            addPreference(new ChoicePreference(context, "Video bitrate limit (a heavier video plays a lighter version)",
                    Settings.PLAYBACK_BITRATE_LIMIT, limitLabels, limits));
        }
        if (SettingsStatus.storyControlsEnabled) {
            addPreference(new TogglePreference(context, "Loop a story",
                    "Replay a story from the start when it ends instead of moving to the next one. "
                            + "Tap or swipe to move on.",
                    Settings.STORY_LOOP));
            addPreference(new TogglePreference(context, "Hold a photo story",
                    "Keep a photo story on screen until you tap or swipe, instead of moving on "
                            + "after a few seconds.",
                    Settings.STORY_PHOTO_HOLD));
        }
        if (SettingsStatus.liveControlsEnabled || SettingsStatus.pictureInPictureEnabled) {
            addPreference(group(context, "LIVE and small window"));
        }

        if (SettingsStatus.liveControlsEnabled) {
            addPreference(new TogglePreference(context, "Stop LIVE previews opening by themselves",
                    "A LIVE in the feed can count down and take you into the room on its own. "
                            + "This keeps you in the feed until you tap it.",
                    Settings.STOP_LIVE_AUTO_ENTER));
            addPreference(new TogglePreference(context, "Hide the Service+ row under LIVE previews",
                    "A LIVE in the feed can show a Service+ line under the creator's name, such as "
                            + "Ask me anything. This keeps it hidden.",
                    Settings.HIDE_LIVE_SERVICE_PLUS));
            addPreference(new TogglePreference(context, "Hide the summary on LIVE previews",
                    "A LIVE in the feed can show a Summary card that sums up the stream. This keeps "
                            + "it hidden.",
                    Settings.HIDE_LIVE_AI_SUMMARY));
            addPreference(new TogglePreference(context, "Show exact LIVE viewer counts",
                    "A LIVE room shows how many people are watching as a rounded number like 1.2K. "
                            + "This shows the exact count instead.",
                    Settings.SHOW_EXACT_LIVE_VIEWERS));
            addPreference(new TogglePreference(context, "Show exact LIVE battle scores",
                    "In a LIVE battle, TikTok caps the big scores viewers see while the host sees the "
                            + "whole number. This shows the whole score in the battle bar and the co-host windows.",
                    Settings.SHOW_EXACT_BATTLE_SCORES));
            addPreference(new TogglePreference(context, "Show the room ID and your connection",
                    "Adds a small line to LIVE rooms with the room's ID and how your own connection "
                            + "to the stream is doing, as TikTok's player measures it: ping, latency and "
                            + "download speed. Tap the line to shrink it to a dot, and tap the dot to bring it "
                            + "back. Hold the line to copy the room ID.",
                    Settings.LIVE_ROOM_INFO));
            List<SwitchListPreference.Item> roomLineParts = new ArrayList<>();
            roomLineParts.add(new SwitchListPreference.Item(L10n.t(context, "Room ID"), Settings.HIDE_LIVE_ROOM_ID));
            roomLineParts.add(new SwitchListPreference.Item(L10n.t(context, "Ping"), Settings.HIDE_LIVE_PING));
            roomLineParts.add(new SwitchListPreference.Item(L10n.t(context, "Latency"), Settings.HIDE_LIVE_LATENCY));
            roomLineParts.add(new SwitchListPreference.Item(L10n.t(context, "Download speed"),
                    Settings.HIDE_LIVE_DOWNLOAD_SPEED));
            addPreference(new SwitchListPreference(context, "live_room_info_hidden_parts",
                    "Hide parts of the room line",
                    "Pick what to leave off the small line with the room ID and your connection. The rest stays on it.",
                    roomLineParts));
            addPreference(new TogglePreference(context, "Show how long a LIVE has been on",
                    "Adds a small line to LIVE rooms with how long the host has been live, counted from "
                            + "when the room started. With the room ID on too, it goes under that. Tap the "
                            + "line to shrink it to a dot.",
                    Settings.LIVE_RUNNING_TIME));
            addPreference(new TogglePreference(context, "Swipe LIVEs in your Following row's order",
                    "After a LIVE you open from the row at the top of Following, swiping takes you "
                            + "through the row's other LIVEs in the order they sit there, starting with the "
                            + "next one. TikTok's own picks come after them.",
                    Settings.LIVE_FOLLOWING_ROW_ORDER));
            addPreference(new TogglePreference(context, "Offer LIVE quality in more rooms",
                    "TikTok lets you pick a LIVE's quality only in some rooms. This adds Video "
                            + "quality to the menu in most of the others, and the next room opens at the quality "
                            + "you picked last.",
                    Settings.OFFER_LIVE_QUALITY));
            addPreference(new TogglePreference(context, "Keep the LIVE quality after TikTok restarts",
                    "TikTok forgets the LIVE quality you picked when it closes. This starts rooms at "
                            + "that quality again after a restart. A room whose stream doesn't have it "
                            + "opens at TikTok's choice.",
                    Settings.REMEMBER_LIVE_QUALITY));
            addPreference(new ChoicePreference(context, "Start LIVEs at", Settings.LIVE_START_QUALITY,
                    app.czyeru.extension.tiktok.live.LiveControls.START_QUALITY_LABELS,
                    app.czyeru.extension.tiktok.live.LiveControls.START_QUALITY_VALUES));
            addPreference(new TogglePreference(context, "Offer Audio only in LIVE quality",
                    "Adds Audio only to a LIVE's Video quality list. The room plays its sound without "
                            + "the picture, which uses much less data, until you pick another quality or "
                            + "leave. Recording from the stream still saves the video.",
                    Settings.LIVE_AUDIO_ONLY));
            addPreference(new TogglePreference(context, "Offer clear screen in every LIVE room",
                    "Clear screen hides a LIVE's chat, gifts and buttons so only the stream shows. "
                            + "TikTok puts it in the menu of only some rooms. This adds it to the others.",
                    Settings.OFFER_LIVE_CLEAR_SCREEN));
            addPreference(new TogglePreference(context, "Keep clear screen in the next LIVE",
                    "A LIVE you swipe to comes back with its chat, gifts and buttons showing. This "
                            + "keeps clear screen on from room to room until you turn it off.",
                    Settings.KEEP_LIVE_CLEAR_SCREEN));
            addPreference(new TogglePreference(context, "Hide LIVE chat",
                    "Hides the chat messages that scroll over a LIVE's video. The comment box and "
                            + "the room's buttons stay.",
                    Settings.HIDE_LIVE_CHAT));
            addPreference(new TogglePreference(context, "Offer full screen in more LIVEs",
                    "TikTok shows its full screen button only in LIVEs streamed from a computer or "
                            + "a shared screen. This shows it in every other LIVE with a wide video.",
                    Settings.OFFER_LIVE_FULL_SCREEN));
            addPreference(new TogglePreference(context, "Dark LIVE panels in dark mode",
                    "With TikTok in dark mode, a LIVE room still opens its share menu, fan club "
                            + "and other panels in light colors. This opens them dark.",
                    Settings.DARK_LIVE_PANELS));
            // The card a tap on a name opens in a room (#487).
            addPreference(new ChoicePreference(context, "LIVE profile card background", Settings.LIVE_CARD_BACKGROUND,
                    new String[]{"TikTok's color", "Black", "Dark gray", "Light gray", "White"},
                    new String[]{"off", "black", "dark_gray", "light_gray", "white"}));
            addPreference(new ChoicePreference(context, "LIVE profile card text", Settings.LIVE_CARD_TEXT,
                    new String[]{"Automatic", "White", "Light gray", "Black", "Yellow"},
                    new String[]{"off", "white", "light_gray", "black", "yellow"}));
            List<SwitchListPreference.Item> cardRows = new ArrayList<>();
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Upcoming LIVE events"), Settings.HIDE_LIVE_CARD_EVENTS));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Products in the LIVE"), Settings.HIDE_LIVE_CARD_PRODUCTS));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Shop"), Settings.HIDE_LIVE_CARD_SHOP));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Shop rating"), Settings.HIDE_LIVE_CARD_SHOP_RATING));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Group chat"), Settings.HIDE_LIVE_CARD_GROUP_CHAT));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Bulletin board"), Settings.HIDE_LIVE_CARD_BULLETIN_BOARD));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Gift gallery"), Settings.HIDE_LIVE_CARD_GIFT_GALLERY));
            cardRows.add(new SwitchListPreference.Item(L10n.t(context, "Festival honors"), Settings.HIDE_LIVE_CARD_FEST_HONORS));
            addPreference(new SwitchListPreference(context, "live_card_hidden_rows",
                    "Hide rows on LIVE profile cards",
                    "Pick the rows to take off the card a tap on a name opens in a LIVE room. The rest stay where they are.",
                    cardRows));
            addPreference(new TogglePreference(context, "Record LIVEs you watch",
                    "Adds a Record button to LIVE rooms. Tap it to start or stop recording. Leaving the room also stops a recording.",
                    Settings.RECORD_LIVE));
            addPreference(new TogglePreference(context, "Automatically record LIVEs you enter",
                    "Start recording a LIVE's stream when you enter the room. Stop won't restart it "
                            + "until you leave and enter again. Screen recordings still need a tap "
                            + "and Android's permission.",
                    Settings.AUTO_RECORD_LIVE));
            addPreference(new ChoicePreference(context, "LIVE recording quality", Settings.LIVE_RECORD_QUALITY,
                    app.czyeru.extension.tiktok.live.LiveRecordQuality.LABELS,
                    app.czyeru.extension.tiktok.live.LiveRecordQuality.VALUES));
            addPreference(new ChoicePreference(context, "LIVE recording source", Settings.LIVE_RECORD_SOURCE,
                    app.czyeru.extension.tiktok.live.LiveRecordSource.LABELS,
                    app.czyeru.extension.tiktok.live.LiveRecordSource.VALUES));
            addPreference(new TogglePreference(context, "Auto tap in LIVE rooms",
                    "Adds an Auto tap button to LIVE rooms. Tap it to send taps to the stream at a steady "
                            + "pace, and tap it again to stop. It also stops when you leave or swipe to "
                            + "another room, leave TikTok or lock the screen.",
                    Settings.LIVE_AUTO_TAP));
            addPreference(new ChoicePreference(context, "Auto tap speed", Settings.LIVE_AUTO_TAP_RATE,
                    app.czyeru.extension.tiktok.live.LiveAutoTap.RATE_LABELS,
                    app.czyeru.extension.tiktok.live.LiveAutoTap.RATE_VALUES));
            // #359: Record, Auto tap, Block and the eye can cover the room's own buttons on small screens.
            addPreference(new ChoicePreference(context, "Size of the LIVE buttons", Settings.LIVE_BUTTON_SIZE,
                    new String[]{"Smallest", "Small", "Normal"},
                    new String[]{"32", "40", "48"}));
            addPreference(new TogglePreference(context, "LIVE buttons in the long-press menu",
                    "Takes the Record and Auto tap buttons and Ghost mode's eye off the video and puts "
                            + "them in the menu you get by holding the middle of a LIVE.",
                    Settings.LIVE_BUTTONS_IN_MENU));
            addPreference(new TogglePreference(context, "LIVE name alerts",
                    "Tells you when your name comes up in a LIVE, in the chat or said out loud in a room "
                            + "with captions on. You get a notification when TikTok's notifications are on, "
                            + "and a banner in the room when they're off.",
                    Settings.LIVE_NAME_ALERTS));
            InputTextPreference alertNames = new InputTextPreference(context, "Names to listen for",
                    "Your handle and TikTok name are on the list already. Add other names people call "
                            + "you, separated by commas.",
                    Settings.LIVE_NAME_ALERT_NAMES);
            addPreference(alertNames);
            TogglePreference listen = new TogglePreference(context, "Listen for your name",
                    "Also listens to the LIVE's sound, so your name counts when it's said out loud in "
                            + "rooms without captions. Your phone's own speech recognition does the "
                            + "listening, with TikTok's microphone permission. It hears only the LIVE, "
                            + "though Android shows its microphone dot, and it uses a little more data.",
                    Settings.LIVE_NAME_ALERTS_LISTEN);
            listen.setOnPreferenceChangeListener((preference, value) -> {
                boolean on = Boolean.TRUE.equals(value);
                app.czyeru.extension.shared.Utils.runOnMainThread(() -> app.czyeru.extension.tiktok.live.LiveListen.settingChanged(context, on));
                return true;
            });
            addPreference(listen);
        }
        if (SettingsStatus.pictureInPictureEnabled) {
            addPreference(new TogglePreference(context, "Keep watching in a small window",
                    "When you leave TikTok while a video plays, it keeps playing in a small window "
                            + "over your other apps, with buttons to pause it and to go to the previous "
                            + "or next video. Works in the feed, in LIVEs and "
                            + "on videos you open from a profile, search or a sound. Needs Android 8 "
                            + "or later.",
                    Settings.PICTURE_IN_PICTURE));
        }
    }
}
