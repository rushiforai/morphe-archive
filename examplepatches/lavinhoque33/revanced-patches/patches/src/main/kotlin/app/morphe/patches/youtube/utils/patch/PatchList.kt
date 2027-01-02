// Modified by lavin33, 2026-12-04.
package app.morphe.patches.youtube.utils.patch

import app.morphe.patches.shared.misc.assistant.SETTINGS_ASSISTANT_DESCRIPTION
import app.morphe.patches.shared.misc.assistant.SETTINGS_ASSISTANT_TITLE
import app.morphe.patches.shared.misc.audio.focus.IGNORE_FOCUS_SUMMARY
import app.morphe.patches.shared.misc.audio.focus.IGNORE_FOCUS_TITLE

internal enum class PatchList(
    val title: String,
    val summary: String,
    var included: Boolean? = false
) {
    SETTINGS_ASSISTANT(
        SETTINGS_ASSISTANT_TITLE,
        SETTINGS_ASSISTANT_DESCRIPTION
    ),
    PATCHES_UPDATE_NOTICE(
        "Patches update notice",
        "Notifies about newer fork patches and opens Manager to re-patch. Does not download APKs."
    ),
    ADD_TO_QUEUE(
        "Add to queue",
        "Overrides the feed flyout 'Play next in queue' with the RVX video queue."
    ),
    APP_REFRESH_RATE(
        "App refresh rate",
        "Adds an option to change the app refresh rate."
    ),
    AMBIENT_MODE_CONTROL(
        "Ambient mode control",
        "Adds Enhanced Ambient mode and interface ambient colors. Choose plain backgrounds for the You tab " +
                "and channel pages, and control stock Ambient mode in power saving and fullscreen."
    ),
    BYPASS_IMAGE_REGION_RESTRICTIONS(
        "Bypass image region restrictions",
        "Adds an option to use a different host for static images, so that images blocked in some countries can be received."
    ),
    BYPASS_URL_REDIRECTS(
        "Bypass URL redirects",
        "Adds an option to bypass URL redirects and open the original URL directly."
    ),
    CAPTIONS(
        "Captions",
        "Adds stable caption blocks, caption size, and synchronized bilingual captions."
    ),
    CASTING(
        "Casting",
        "Adds options to keep the Cast session connected when selecting a different video " +
                "or, on YouTube 21.28 and newer, when closing the player. " +
                "Casting without ads requires YouTube 21.23 or newer."
    ),
    CHANGE_FORM_FACTOR(
        "Change form factor",
        "Adds an option to change the UI appearance to a phone, tablet, or automotive device."
    ),
    CHANGE_PLAYER_FLYOUT_MENU_TOGGLES(
        "Change player flyout menu toggles",
        "Adds an option to use text toggles instead of switch toggles within the additional settings menu."
    ),
    CHANGE_SHARE_SHEET(
        "Change share sheet",
        "Adds an option to change the in-app share sheet to the system share sheet."
    ),
    CHANGE_START_PAGE(
        "Change start page",
        "Adds an option to set which page the app opens in instead of the homepage."
    ),
    CLASSIC_CHANNEL_HEADER(
        "Classic channel header",
        "Adds an option to show subscribers and videos below the channel handle, with a smaller, bold channel name."
    ),
    CHANNEL_SEARCH(
        "Channel search",
        "Adds an option to search inside the channel that is currently open instead of searching all of YouTube."
    ),
    COPY_TEXT(
        "Copy text",
        "Adds options to copy the video title and comments, and to select text of video descriptions and posts, by tapping and holding them."
    ),
    CUSTOM_BRANDING_FOR_YOUTUBE(
        "Custom branding for YouTube",
        "Adds in-app app-name, launcher-icon, header, splash, and settings-icon selection."
    ),
    CUSTOM_DOUBLE_TAP_LENGTH(
        "Custom double tap length",
        "Adds custom seek lengths to YouTube settings and separate backward and forward choices to RVX settings."
    ),
    CUSTOM_DPI(
        "Custom DPI",
        "Forces a higher display density for this app only, so the whole UI scales up without changing system density."
    ),
    DEARROW(
        "DeArrow",
        "Adds options to replace video thumbnails and titles using the DeArrow API, or replace video thumbnails with image captures from the video."
    ),
    DESCRIPTION_COMPONENTS(
        "Description components",
        "Adds options to hide and disable description components."
    ),
    DISABLE_AUTO_FEED_REFRESH(
        "Disable auto feed refresh",
        "Adds an option to stop feeds from refreshing automatically after they become outdated."
    ),
    // modified by lavinhoque33, 2026-10-17: disable continue watching prompt patch ported from Morphe.
    DISABLE_CONTINUE_WATCHING_PROMPT(
        "Disable continue watching prompt",
        "Adds an option to keep autoplay going instead of pausing with a \"Continue watching\" prompt after a period of inactivity."
    ),
    DISABLE_QUIC_PROTOCOL(
        "Disable QUIC protocol",
        "Adds an option to disable CronetEngine's QUIC protocol."
    ),
    DISABLE_FORCED_AUTO_CAPTIONS(
        "Disable forced auto captions",
        "Adds an option to disable captions from being automatically enabled."
    ),
    DISABLE_HAPTIC_FEEDBACK(
        "Disable haptic feedback",
        "Adds options to disable haptic feedback when swiping in the video player."
    ),
    DISABLE_LAYOUT_UPDATES(
        "Disable layout updates",
        "Adds an option to disable layout updates by server."
    ),
    DISABLE_PLAYLIST_AUTOPLAY(
        "Disable playlist autoplay",
        "Adds an option to stop a playlist from automatically advancing to the next video."
    ),
    DISABLE_RESUMING_MINIPLAYER_ON_STARTUP(
        "Disable resuming Miniplayer on startup",
        "Adds an option to disable the Miniplayer 'Continue watching' from resuming on app startup."
    ),
    DISABLE_RESUMING_SHORTS_ON_STARTUP(
        "Disable resuming Shorts on startup",
        "Adds an option to disable the Shorts player from resuming on app startup when Shorts were last being watched."
    ),
    DISABLE_SCROLLING_SPEED_LIMIT(
        "Disable scrolling speed limit",
        "Adds an option to remove limits of how fast the home and subscription feed can be scrolled."
    ),
    DISABLE_SIGN_IN_TO_TV_POPUP(
        "Disable sign in to TV popup",
        "Adds an option to disable the popup asking to sign into a TV on the same local network."
    ),
    DOWNLOAD_POST_IMAGES(
        "Download post images",
        "Adds a button and a menu item to download the images and GIFs of posts."
    ),
    ENABLE_DEBUG_LOGGING(
        "Enable debug logging",
        "Adds debugging, log export and a Feature flags manager with Binary search."
    ),
    ENABLE_GRADIENT_LOADING_SCREEN(
        "Enable gradient loading screen",
        "Adds an option to enable the gradient loading screen."
    ),
    ENABLE_SHORTS_INCOGNITO_SCROLLING(
        "Enable Shorts scrolling in incognito",
        "Adds an option to scroll through Shorts while in incognito mode."
    ),
    FEED_CARD_LAYOUT(
        "Feed card layout",
        "Adds an option to show or hide the card layout of feed videos, which YouTube sends as an A/B test."
    ),
    FEED_VIDEO_ACTIONS(
        "Feed video actions",
        "Adds a Watch later button to video thumbnails in feeds, " +
                "and opens the video menu by tapping and holding anywhere on a video."
    ),
    HOME_FEED_CHANNEL_NAMES(
        "Home feed channel names",
        "Adds an option to show channel display names instead of handles below video titles in the Home feed."
    ),
    FEED_VIEW_COUNT(
        "Feed view count",
        "Adds options to hide view counts or upload dates below feed videos and show view counts on thumbnails."
    ),
    SHORTS_DURATION(
        "Shorts duration",
        "Adds an option to show the duration of Shorts on their thumbnails in feeds."
    ),
    GLASS_REFRESH_INDICATOR(
        "Glass refresh indicator",
        "Adds an option to blur the feed behind the pull-to-refresh circle. Requires Android 12 or later."
    ),
    GLASS_TOP_BAR(
        "Glass top bar",
        "Adds options to blur the Home feed behind the top bar. Requires YouTube 21.49 and Android 12 or later."
    ),
    GLASS_THUMBNAIL_BADGES(
        "Glass thumbnail badges",
        "Adds an option to draw the badges on the thumbnails of feed videos as frosted glass."
    ),
    GHOST_PLAY(
        "Ghost mode",
        "Adds session and per-video controls to suppress supported YouTube watch-history signals."
    ),
    FORCE_ANIMATIONS(
        "Force animations",
        "Adds an option to always turn on or off the app animations that YouTube can turn off, " +
            "such as the player transitions, and to animate floating menus and the search bar cursor."
    ),
    FORCE_ORIGINAL_AUDIO(
        "Force original audio",
        "Adds an option to disable audio tracks from being automatically enabled."
    ),
    FORCE_SYSTEM_FONT(
        "Force system font",
        "Adds an option to show the app with the device system font or a custom TTF or OTF font file " +
                "instead of YouTube Sans."
    ),
    FULLSCREEN_COMPONENTS(
        "Fullscreen components",
        "Adds options to hide or change components related to fullscreen."
    ),
    FULLSCREEN_VIDEO_SCALE(
        "Fullscreen video scale",
        "Adds options to stretch or zoom videos to fill the screen in fullscreen mode."
    ),
    GEMINI(
        "Gemini",
        "Adds options to use Gemini for video summaries, transcription, and settings search."
    ),
    GMSCORE_SUPPORT(
        "GmsCore support",
        "Allows patched Google apps to run without root and under a different package name by using GmsCore instead of Google Play Services."
    ),
    HIDE_ACCESSIBILITY_CONTROLS_DIALOG(
        "Hide accessibility controls dialog",
        "Adds an option to hide the prompt to turn on accessibility controls for the video player on YouTube 20.05."
    ),
    HIDE_SHORTS_DIMMING(
        "Hide Shorts dimming",
        "Adds settings to hide the stock Shorts dimming, adjust the overlay opacity, hide the status bar in Shorts, and fill the empty areas around wide Shorts with an ambient glow."
    ),
    HIDE_ACTION_BUTTONS(
        "Hide action buttons",
        "Adds options to hide action buttons under videos."
    ),
    HIDE_ADS(
        "Hide ads",
        "Adds options to hide ads."
    ),
    HIDE_COMMENTS_COMPONENTS(
        "Hide comments components",
        "Adds options to hide components related to comments."
    ),
    HIDE_FEED_COMPONENTS(
        "Hide feed components",
        "Adds options to hide components related to feeds."
    ),
    HIDE_FEED_FLYOUT_MENU(
        "Hide feed flyout menu",
        "Adds the ability to hide feed flyout menu components using a custom filter."
    ),
    HIDE_LAYOUT_COMPONENTS(
        "Hide layout components",
        "Adds options to hide general layout components."
    ),
    HIDE_PLAYER_BUTTONS(
        "Hide player buttons",
        "Adds options to hide buttons in the video player, and to hide or change the opacity of the player control buttons background."
    ),
    HIDE_PLAYER_FLYOUT_MENU(
        "Hide player flyout menu",
        "Adds options to hide player flyout menu components."
    ),
    HIDE_SHORTCUTS(
        "Hide shortcuts",
        "Adds patch options to remove app icon shortcuts or the Shorts button in the Quick Actions widget."
    ),
    // modified by lavinhoque33, 2026-10-16: Hide status bar patch entry.
    HIDE_STATUS_BAR(
        "Hide status bar",
        "Adds an option to hide the system status bar. Swipe down from the top edge to show it for a moment."
    ),
    HOLD_GESTURE(
        "Hold gesture",
        "Adds options to change the playback speed, to keep it and to run actions by dragging after tapping and holding the video player."
    ),
    HOOK_DOWNLOAD_ACTIONS(
        "Hook download actions",
        "Adds support to download videos with the built-in downloader or an external downloader app, and an offline library for downloaded videos."
    ),
    IGNORE_AUDIO_FOCUS(IGNORE_FOCUS_TITLE, IGNORE_FOCUS_SUMMARY),
    // modified by lavinhoque33, 2026-10-24: Media notification controls patch entry.
    MEDIA_NOTIFICATION_CONTROLS(
        "Media notification controls",
        "Adds options to disable the seekbar, hide the previous/next buttons, or make them seek in the " +
                "media notification and headphone controls."
    ),
    MINIPLAYER(
        "Miniplayer",
        "Adds options to change the in-app minimized player, and if patching target 19.16+ adds options to use modern miniplayers."
    ),
    NAVIGATION_BAR_COMPONENTS(
        "Navigation bar components",
        "Adds options to hide or change components related to the navigation bar."
    ),
    INSTALLER_PACKAGE_NAME_OPTION(
        "Installer package name option",
        "Adds a switch to report Google Play as the installer to YouTube only. Off by default. " +
                "Replaces the generic 'Change installer package name' patch for YouTube."
    ),
    NETWORK_PROXY(
        "Network proxy",
        "Adds options to route supported network requests through an HTTP or HTTPS proxy. " +
                "Including this patch may cause connectivity problems on certain devices."
    ),
    OPEN_CHANNEL_OF_LIVE_AVATAR(
        "Open channel of live avatar",
        "Adds an option to prevent a channel's current live video from opening when tapping its avatar."
    ),
    OPEN_LINKS_EXTERNALLY(
        "Open links externally",
        "Adds an option to always open links in your browser instead of the in-app browser."
    ),
    OVERLAY_BUTTONS(
        "Overlay buttons",
        "Adds options to display useful overlay buttons in the video player, and to change their icons and spacing."
    ),
    OVERRIDE_YOUTUBE_MUSIC_BUTTONS(
        "Override YouTube Music buttons",
        "Overrides YouTube Music buttons to open RVX Music or any compatible third-party client."
    ),
    PAUSE_ON_AUDIO_INTERRUPT(
        "Pause on audio interruptions",
        "Adds an option to pause YouTube instead of lowering the volume during short audio interruptions."
    ),
    PICTURE_IN_PICTURE_BUTTON(
        "Picture-in-picture button",
        "Adds an option to display a picture-in-picture button in the video player."
    ),
    PLAYBACK_BUFFER(
        "Playback buffer",
        "Adds an option to change the video playback buffer size."
    ),
    PLAYBACK_IN_FEEDS(
        "Playback in feeds",
        "Adds the 'Playback in feeds' setting of YouTube to the RVX settings, where it is always available even if YouTube hides it."
    ),
    PLAYER_COMPONENTS(
        "Player components",
        "Adds options to hide or change components related to the video player."
    ),
    PLAYER_ICON_STYLE(
        "Player icon style",
        "Adds an option to change the style of the player button icons."
    ),
    POTOKEN_PROVIDER(
        "PoToken provider",
        "Adds option to get PoToken using the built-in PoToken provider."
    ),
    PREFERRED_CAPTION_LANGUAGE(
        "Preferred caption language",
        "Adds an option to automatically select captions in your preferred language."
    ),
    RELOAD_VIDEO(
        "Reload video",
        "Adds an option to display a button in the video player to reload the current video."
    ),
    REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS(
        "Remove background playback restrictions",
        "Removes restrictions on background playback, including for music and kids videos."
    ),
    REMEMBER_LIVESTREAM_POSITION(
        "Remember livestream playback position",
        "Adds an option to remember the playback position of ongoing livestreams and resume from there when reopening a livestream."
    ),
    REMOVE_VIEWER_DISCRETION_DIALOG(
        "Remove viewer discretion dialog",
        "Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction."
    ),
    RESTORE_CAST_PLAY_QUEUE(
        "Restore Cast Play/Queue",
        "Adds an option to restore the Play/Queue prompt when selecting another video during an active Cast session."
    ),
    RESTORE_HOME_FEED(
        "Restore home feed",
        "Adds an option to show an undo button after the Home feed is refreshed, " +
                "which brings back the feed the refresh replaced."
    ),
    RESTORE_PLAYBACK_SESSION(
        "Continue watching on startup",
        "Adds an option to reopen the last watched video, paused, in the miniplayer when the app starts."
    ),
    RESTORE_ORIGINAL_TITLES(
        "Restore original titles",
        "Adds an option to show the original video titles, video descriptions and channel descriptions instead of the auto-translated ones."
    ),
    RETURN_YOUTUBE_DISLIKE(
        "Return YouTube Dislike",
        "Adds an option to show the dislike count of videos using the Return YouTube Dislike API."
    ),
    RETURN_YOUTUBE_USERNAME(
        "Return YouTube Username",
        "Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3."
    ),
    SANITIZE_SHARING_LINKS(
        "Sanitize sharing links",
        "Adds an option to sanitize sharing links by removing tracking query parameters."
    ),
    PLAYLIST_IMPROVEMENTS(
        "Playlist improvements",
        "Adds options to widen playlist drag handles, reorder videos by long press, " +
                "hide removal confirmations, and restore the old button that opens the playlist below the player."
    ),
    PLAYLIST_SEARCH(
        "Playlist search",
        "Adds options to search the videos of a playlist from its page, " +
                "and to find a playlist by its name in the Save to playlist menu."
    ),
    SAVE_TO_WATCH_LATER(
        "Save to Watch later",
        "Adds options to save videos to Watch later from the video player or feed flyout menu."
    ),
    SEARCH_COMMENTS(
        "Search comments",
        "Adds a button to the comments to show only the loaded comments that contain the searched words."
    ),
    SEEKBAR_COMPONENTS(
        "Seekbar components",
        "Adds options to hide or change components related to the seekbar."
    ),
    SET_TRANSCRIPT_COOKIES(
        "Set transcript cookies",
        "Adds an option to set Cookies in YouTube Transcript API requests."
    ),
    SETTINGS_FOR_YOUTUBE(
        "Settings for YouTube",
        "Applies mandatory patches to implement ReVanced Extended settings into the application."
    ),
    SETTINGS_MENU_FILTER(
        "Settings menu filter",
        "Adds an option to hide items on the standard YouTube settings screen by their visible name."
    ),
    SHORTS_COMPONENTS(
        "Shorts components",
        "Adds options to hide or change components related to YouTube Shorts."
    ),
    SHORTS_SEEKBAR_POSITION(
        "Shorts seekbar position",
        "Adds options to move the Shorts seekbar up and change its side margins."
    ),
    SHORTS_ICON_STYLE(
        "Shorts icon style",
        "Adds an option to change the style of the Shorts action button icons."
    ),
    SKIP_LIVE_SHORTS(
        "Skip live Shorts",
        "Adds an option to automatically skip live streams that appear in the Shorts feed."
    ),
    SKIP_SILENCE(
        "Skip silence",
        "Adds an option to automatically skip silent pauses in audio playback."
    ),
    SNACK_BAR_COMPONENTS(
        "Snack bar components",
        "Adds options to hide or change components related to the snack bar."
    ),
    SPONSORBLOCK(
        "SponsorBlock",
        "Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as sponsored content."
    ),
    SPOOF_APP_VERSION(
        "Spoof app version",
        "Adds options to spoof the YouTube client version. This can be used to restore old UI elements and features."
    ),
    SPOOF_VIDEO_STREAMS(
        "Spoof video streams",
        "Adds options to spoof the client video streams to fix playback."
    ),
    SWIPE_CONTROLS(
        "Swipe controls",
        "Adds options for controlling volume and brightness with swiping, and whether to enter fullscreen when swiping down below the player."
    ),
    THEME(
        "Theme",
        "Adds options to change the app's themes and splash screen style."
    ),
    TOOLBAR_COMPONENTS(
        "Toolbar components",
        "Adds options to hide or change components located on the toolbar, such as the search bar, header, and toolbar buttons."
    ),
    TRANSCRIPT_TOOLS(
        "Transcript tools",
        "Adds options to search the transcript of a video, and to copy it or save it to a file."
    ),
    TRANSLATE_COMMENTS(
        "Translate comments",
        "Adds an option to automatically translate comments."
    ),
    TRANSLATE_LIVE_CHAT(
        "Translate live chat",
        "Adds an option to translate live chat and live chat replay messages."
    ),
    TRANSLATIONS_FOR_YOUTUBE(
        "Translations for YouTube",
        "Add translations or remove string resources."
    ),
    UNGROUP_NOTIFICATIONS(
        "Ungroup notifications",
        "Adds an option to show each video in grouped uploads as a separate entry in YouTube's Notifications tab."
    ),
    UNLOCK_QUEUE(
        "Unlock queue",
        "Adds an option to unlock YouTube’s video queue."
    ),
    VIDEO_CODEC(
        "Video codec menu",
        "Adds a player menu option to change the video codec (AV1, VP9 or AVC) of the video that plays."
    ),
    VIDEO_DELAY(
        "Video delay",
        "Adds an option to delay the video, to keep it in sync with laggy Bluetooth audio."
    ),
    VIDEO_EFFECTS(
        "Video effects",
        "Adds an option to change the colors of videos or add visual effects, such as black and white. " +
                "This patch works with YouTube 20.51 and newer."
    ),
    VIDEO_PLAYBACK(
        "Video playback",
        "Adds options to customize settings related to video playback, such as default video quality and playback speed."
    ),
    VOICE_OVER_TRANSLATION(
        "Voice Over Translation",
        "Adds an option to enable Yandex voice-over translation of video audio tracks."
    ),
    VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE(
        "Visual preferences icons for YouTube",
        "Adds icons to the preferences in the settings, with the icon style and the RVX menu icon in the app."
    ),
    WATCH_HISTORY(
        "Spoof watch history",
        "Adds an option to change the domain of the watch history or check its status."
    ),
    WIFI_SPOOFING_OPTION(
        "Wi-Fi spoofing option",
        "Adds a switch to treat the current connection as Wi-Fi. Off by default. " +
                "Replaces the generic 'Spoof Wi-Fi connection' patch for YouTube."
    ),
    WIDE_SEARCH_BAR(
        "Wide search bar",
        "Adds a wide search bar to the top of the home and subscription feed."
    )
}
