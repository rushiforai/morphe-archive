/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/preference/categories/DownloadsPreferenceCategory.java
 */

package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.czyeru.extension.tiktok.download.SoundFormat;
import app.czyeru.extension.tiktok.download.GridPicker;
import app.czyeru.extension.tiktok.download.SavedVideoArchive;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.DownloadPathPreference;
import app.czyeru.extension.tiktok.settings.preference.DownloadQualityPreference;
import app.czyeru.extension.tiktok.settings.preference.InputTextPreference;
import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;
import app.czyeru.extension.tiktok.download.DownloadDestination;
import app.czyeru.extension.tiktok.offline.CustomOfflineVideosLimitPatch;

@SuppressWarnings("deprecation")
public class DownloadsPreferenceCategory extends ConditionalPreferenceCategory {
    public DownloadsPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Downloads");
    }

    @Override
    public boolean getSettingsStatus() {
        return SettingsStatus.downloadEnabled;
    }

    @Override
    public void addPreferences(Context context) {
        addPreference(group(context, "Video downloads"));
        addPreference(new DownloadQualityPreference(
                context,
                Settings.DOWNLOAD_VIDEO_QUALITY
        ));
        addPreference(new TogglePreference(
                context,
                "Remove watermark",
                "Apply to video downloads and image downloads.",
                Settings.DOWNLOAD_WATERMARK
        ));

        addPreference(group(context, "Save locations"));
        addPreference(new DownloadPathPreference(
                context,
                "Video destination",
                Settings.DOWNLOAD_VIDEO_PATH,
                DownloadDestination.Kind.VIDEO
        ));
        addPreference(new DownloadPathPreference(
                context,
                "Photo destination",
                Settings.DOWNLOAD_PHOTO_PATH,
                DownloadDestination.Kind.PHOTO
        ));
        addPreference(new DownloadPathPreference(
                context,
                "Sticker destination",
                Settings.DOWNLOAD_STICKER_PATH,
                DownloadDestination.Kind.STICKER
        ));

        addPreference(group(context, "File names"));
        addPreference(new InputTextPreference(
                context,
                "Video filename",
                "Tokens: {creator}, {date}, {video_id}, {story_id}. Story ID is an alias for the current item's video ID. The file extension is kept automatically.",
                Settings.DOWNLOAD_VIDEO_FILENAME_TEMPLATE
        ));
        addPreference(new InputTextPreference(
                context,
                "Photo filename",
                "Tokens: {creator}, {date}, {video_id}, {story_id}, {index}. Story ID is an alias for the current item's video ID. The file extension is kept automatically.",
                Settings.DOWNLOAD_PHOTO_FILENAME_TEMPLATE
        ));
        addPreference(new InputTextPreference(
                context,
                "Comment media filename",
                "Tokens: {date}, {media_id}. Works for image and video stickers.",
                Settings.DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE
        ));

        addPreference(group(context, "Offline viewing"));
        addPreference(new TogglePreference(
                context,
                "Custom offline videos",
                "Adds a custom option to TikTok's offline videos menu after restart.",
                Settings.CUSTOM_OFFLINE_VIDEOS
        ));
        addPreference(new NumberInputPreference(
                context,
                "Offline videos limit",
                "Choose 1-1000 videos. Values outside this range use the nearest valid limit. Restart TikTok after saving.",
                Settings.CUSTOM_OFFLINE_VIDEO_LIMIT,
                CustomOfflineVideosLimitPatch.MIN_LIMIT,
                CustomOfflineVideosLimitPatch.MAX_LIMIT
        ));

        if (SettingsStatus.advancedDownloadsEnabled || SettingsStatus.subtitleToolsEnabled) {
            addPreference(group(context, "Advanced downloads"));
        }
        if (SettingsStatus.advancedDownloadsEnabled) {
            addPreference(new ChoicePreference(context, "Advanced download quality", Settings.ADVANCED_DOWNLOAD_QUALITY,
                    new String[]{"Automatic", "Highest", "Lowest", "1080p", "720p", "540p", "480p", "360p"},
                    new String[]{"auto", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            addPreference(new ChoicePreference(context, "Video download codec", Settings.DOWNLOAD_VIDEO_CODEC,
                    new String[]{"Automatic", "HEVC first", "H.264 only"},
                    new String[]{"auto", "hevc", "h264"}));
            addPreference(new TogglePreference(context, "Ask for the quality on each save",
                    "Download lists the qualities this video comes in, with the size TikTok gives for each, and saves the one you pick. The quality above stays as it is for the next save.",
                    Settings.DOWNLOAD_ASK_QUALITY));
            addPreference(new TogglePreference(context, "Fall back to the watermarked copy",
                    "When the video without the watermark can't be fetched, save TikTok's own watermarked copy instead and say so. It's the size TikTok's own save uses, so it may be smaller than the quality you picked.",
                    Settings.DOWNLOAD_WATERMARK_FALLBACK));
            addPreference(new TogglePreference(context, "Save videos without sound",
                    "Leave the sound out of the saved video. Save the sound as well still writes "
                            + "the sound file beside it if you want both.", Settings.DOWNLOAD_WITHOUT_SOUND));
            addPreference(new TogglePreference(context, "Save the sound as well",
                    "Write the video's sound beside it, in the format picked under Sound format. Android 10 and later file audio separately, so it lands in Music under the same folder name as your videos.", Settings.DOWNLOAD_AUDIO_TRACK));
            addPreference(new ChoicePreference(context, "Sound format", Settings.DOWNLOAD_SOUND_FORMAT,
                    new String[]{"As TikTok sent it (M4A or MP3)", "Opus (.ogg), a smaller file"},
                    new String[]{SoundFormat.ORIGINAL, SoundFormat.OPUS}));
            addPreference(new TogglePreference(context, "Save the cover as well",
                    "Save the video's cover picture at the largest size TikTok has, each time you tap Download. It goes to your photo folder, named after the video.",
                    Settings.DOWNLOAD_COVER));
            addPreference(new TogglePreference(context, "Save cover button in the share sheet",
                    "Adds Save cover next to Download when you share a video, so you save the cover only when you want it. While this is on, Download saves just the video, even with Save the cover as well on.",
                    Settings.SAVE_COVER_BUTTON));
            addPreference(new TogglePreference(context, "Save episodes button in the share sheet",
                    "Adds Save episodes when you share an episode of a mini drama. It lists the drama's episodes so you can pick several and save them in one go. An episode you haven't unlocked saves only its preview.",
                    Settings.SAVE_EPISODES_BUTTON));
            addPreference(new TogglePreference(context, "Show download progress",
                    "Show a progress bar while a video saves.", Settings.DOWNLOAD_PROGRESS));
            addPreference(new TogglePreference(context, "Share the video after a save",
                    "Opens Android's share sheet with the file as soon as a video is saved, video stories included, "
                            + "so you can send it straight to WhatsApp, Telegram or any other app. "
                            + "Picked videos saved together get the usual notice.",
                    Settings.SHARE_AFTER_SAVE));
            addPreference(new TogglePreference(context, "Pick videos to save from profile grids",
                    L10n.f(context, "Puts a circle on each video in a profile, Liked or Favorites "
                            + "grid. Pick up to %1$s, then tap Save to save them one after another, "
                            + "with a count and Cancel.", String.valueOf(GridPicker.MAX_PICKED)),
                    Settings.PICK_GRID_VIDEOS));
            // The button sits in the share sheet's row of copy buttons, which Copy bio and IDs adds.
            if (SettingsStatus.copyIdsEnabled) {
                addPreference(new TogglePreference(context, "Save whole profile in the share sheet",
                        "Adds Save whole profile when you share someone's profile. It scrolls their grid at a "
                                + "person's pace to load posts, then saves the profile picture, the cover, a "
                                + "details file and the posts in one folder named for the account, in Download. "
                                + "Anything that opens over the profile, like a CAPTCHA, stops it.",
                        Settings.SAVE_WHOLE_PROFILE));
                addPreference(new NumberInputPreference(context, "Posts in a whole profile save",
                        L10n.f(context, "How many posts to save, counted from the top of the profile grid, up to "
                                        + "%1$s. With 0 it saves only the picture, the cover and the details file.",
                                "500"),
                        Settings.WHOLE_PROFILE_POSTS, 0, 500));
                addPreference(new ChoicePreference(context, "Whole profile video quality", Settings.WHOLE_PROFILE_QUALITY,
                        new String[]{"Same as Advanced download quality", "Automatic", "Highest", "Lowest", "1080p",
                                "720p", "540p", "480p", "360p"},
                        new String[]{"same", "auto", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            }
            addPreference(new TogglePreference(context, "Export button on Followers and Following",
                    "Adds an Export button to anyone's Followers and Following lists. It scrolls the list at a "
                            + "person's pace to load more accounts, then saves each one's username, name, user ID "
                            + "and follow status in Download. A private list stays private, and anything "
                            + "that opens over the list, like a CAPTCHA, stops it.",
                    Settings.FOLLOW_LIST_EXPORT_BUTTON));
            addPreference(new NumberInputPreference(context, "Accounts in a list export",
                    L10n.f(context, "How many accounts to save, counted from the top of the list, up to %1$s. "
                                    + "With 0 it saves only the accounts already loaded.",
                            "2000"),
                    Settings.FOLLOW_LIST_EXPORT_COUNT, 0, 2000));
            addPreference(new ChoicePreference(context, "List export file type", Settings.FOLLOW_LIST_EXPORT_FORMAT,
                    new String[]{"CSV", "JSON"}, new String[]{"csv", "json"}));
            addPreference(new TogglePreference(context, "Save details beside the video",
                    "Saves the caption, creator, link and post date in a text file next to the "
                            + "video, or one file for a photo post's original photos. On Android 10 "
                            + "and later, they go in Download or Documents under the same folder "
                            + "name. Applies to saves made by this patch.",
                    Settings.DOWNLOAD_DETAILS));
            addPreference(new TogglePreference(context, "Save details as JSON",
                    "Saves the details file in JSON format instead of plain text. Useful if "
                            + "another tool will read it.",
                    Settings.DOWNLOAD_DETAILS_JSON));
            addPreference(new TogglePreference(context, "Tag saved videos with their details",
                    "Stores the caption, creator, post date and link inside the video file, "
                            + "where media players can read them. Applies to saves made by "
                            + "Hushfeed.",
                    Settings.DOWNLOAD_TAGS));
            addPreference(new TogglePreference(context, "Write the username and caption on the video",
                    "Saved videos show the @username and the first line of the caption in the "
                            + "bottom left corner. The phone encodes the whole video again to do "
                            + "it, so saving takes longer. Applies to saves made by this patch.",
                    Settings.DOWNLOAD_BURN_CAPTION));
            addPreference(new TogglePreference(context, "Check for already-saved videos",
                    L10n.f(context, "Remembers up to %1$s videos and sounds you saved here. If the file is "
                            + "still there, you get Open or Save again instead of a second "
                            + "copy.",
                            java.text.NumberFormat.getIntegerInstance().format(SavedVideoArchive.LIMIT)),
                    Settings.CHECK_SAVED_VIDEOS));
            addPreference(new TogglePreference(context, "Mark saved videos",
                    "Puts a ✓ by videos and photo posts you saved here, on profile "
                            + "grids and next to the time in the feed. Works only while Check "
                            + "for already-saved videos is on.",
                    Settings.MARK_SAVED_VIDEOS));
        }
        if (SettingsStatus.subtitleToolsEnabled) {
            addPreference(new TogglePreference(context, "Save subtitles beside videos",
                    "Saves subtitle (SRT) files with the video. They go to Movies on Android 11 "
                            + "and newer, Download on Android 10, and your video folder on "
                            + "older versions. On Android 11 and newer with Save details on, "
                            + "the video moves to Download or Documents and the subtitles stay "
                            + "in Movies.", Settings.DOWNLOAD_SUBTITLES));
            addPreference(new ChoicePreference(context, "Subtitle language", Settings.SUBTITLE_LANGUAGE,
                    new String[]{"Original language", "Device language, then original", "All available languages"},
                    new String[]{"original", "device", "all"}));
        }
        if (SettingsStatus.captionsAvailableEnabled || SettingsStatus.promoSkipEnabled) {
            addPreference(group(context, "Captions"));
        }
        if (SettingsStatus.captionsAvailableEnabled) {
            addPreference(new TogglePreference(context, "Keep captions available",
                    "Bring back TikTok's captions switch in its accessibility settings, and the caption controls on videos, "
                            + "when TikTok leaves them out. Captions only show on videos that have them.",
                    Settings.KEEP_CAPTIONS_AVAILABLE));
        }
        if (SettingsStatus.promoSkipEnabled) {
            // Skip promo lines (#493): the same list editor, matched against each caption line.
            addPreference(new TogglePreference(context, "Skip promo lines",
                    "Skips the part of a video where a caption line has a word from Promo words, "
                            + "like a casino or promo code plug, and shows Undo. It reads the "
                            + "video's own captions, so a video without any plays as usual.",
                    Settings.SKIP_PROMO_LINES));
            addPreference(new InputTextPreference(context, "Promo words",
                    "Separate words or phrases with commas, like casino, promo code. Capital "
                            + "letters don't matter.",
                    Settings.SKIP_PROMO_WORDS));
        }
    }
}
