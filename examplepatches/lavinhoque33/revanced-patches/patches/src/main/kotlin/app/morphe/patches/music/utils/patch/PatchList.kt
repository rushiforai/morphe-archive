// Modified by lavin33, 2026-12-04.
package app.morphe.patches.music.utils.patch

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
    APP_REFRESH_RATE(
        "App refresh rate",
        "Adds an option to change the app refresh rate."
    ),
    BITRATE_DEFAULT_VALUE(
        "Bitrate default value",
        "Sets the audio quality to 'Always High' when you first install the app."
    ),
    BYPASS_IMAGE_REGION_RESTRICTIONS(
        "Bypass image region restrictions",
        "Adds an option to use a different host for static images, so that images blocked in some countries can be received."
    ),
    CASTING(
        "Casting",
        "Adds an option to cast without ads to Google Cast devices and stream to Sonos or other UPnP speakers."
    ),
    CERTIFICATE_SPOOF(
        "Certificate spoof",
        "Enables YouTube Music to work with Android Auto by spoofing the YouTube Music certificate."
    ),
    CHANGE_SHARE_SHEET(
        "Change share sheet",
        "Adds an option to change the in-app share sheet to the system share sheet."
    ),
    CHANGE_START_PAGE(
        "Change start page",
        "Adds an option to set which page the app opens in instead of the homepage."
    ),
    CUSTOM_BRANDING_FOR_YOUTUBE_MUSIC(
        "Custom branding for YouTube Music",
        "Adds in-app app-name, launcher-icon, header, splash, and settings-icon selection."
    ),
    CUSTOM_FONT(
        "Custom font",
        "Adds an option to show the app with a custom TTF or OTF font file instead of YouTube Sans."
    ),
    // modified by lavinhoque33, 2026-10-16: force portrait orientation ported from Morphe.
    FORCE_PORTRAIT_ORIENTATION(
        "Force portrait orientation",
        "Adds an option to keep the app in portrait orientation when the device is rotated."
    ),
    // modified by lavinhoque33, 2026-10-16: media notification controls ported from Morphe.
    MEDIA_NOTIFICATION_CONTROLS(
        "Media notification controls",
        "Adds options to disable the seekbar and previous/next buttons in the media notification and headphone controls."
    ),
    NETWORK_PROXY(
        "Network proxy",
        "Adds options to route supported network requests through an HTTP or HTTPS proxy. " +
                "Including this patch may cause connectivity problems on certain devices."
    ),
    WIFI_SPOOFING_OPTION(
        "Wi-Fi spoofing option",
        "Adds a switch to treat the current connection as Wi-Fi. Off by default. " +
                "Replaces the generic 'Spoof Wi-Fi connection' patch for YouTube Music."
    ),
    INSTALLER_PACKAGE_NAME_OPTION(
        "Installer package name option",
        "Adds a switch to report Google Play as the installer to YouTube Music only. Off by default. " +
                "Replaces the generic 'Change installer package name' patch for YouTube Music."
    ),
    DARK_THEME(
        "Theme",
        "Adds an in-app appearance selector with light and dark presets. Includes dark splash color options."
    ),
    DISABLE_CAIRO_SPLASH_ANIMATION(
        "Disable Cairo splash animation",
        "Adds an option to disable Cairo splash animation."
    ),
    DISABLE_FORCED_AUTO_CAPTIONS(
        "Disable forced auto captions",
        "Adds an option to disable captions from being automatically enabled."
    ),
    DISABLE_DISLIKE_REDIRECTION(
        "Disable dislike redirection",
        "Adds an option to disable redirection to the next track when clicking the Dislike button."
    ),
    DISABLE_MUSIC_VIDEO_IN_ALBUM(
        "Disable music video in album",
        "Adds option to redirect music videos from albums for non-premium users."
    ),
    DISABLE_QUIC_PROTOCOL(
        "Disable QUIC protocol",
        "Adds an option to disable CronetEngine's QUIC protocol."
    ),
    DOWNLOADS(
        "Downloads",
        "Adds support to download songs and playlists for offline playback in YouTube Music's own device files library and player."
    ),
    ENABLE_DEBUG_LOGGING(
        "Enable debug logging",
        "Adds an option for debugging."
    ),
    ENABLE_LANDSCAPE_MODE(
        "Enable landscape mode",
        "Adds an option to enable landscape mode when rotating the screen on phones."
    ),
    FLYOUT_MENU_COMPONENTS(
        "Flyout menu components",
        "Adds options to hide or change flyout menu components."
    ),
    FORCE_ORIGINAL_AUDIO(
        "Force original audio",
        "Adds an option to disable audio tracks from being automatically enabled."
    ),
    GMSCORE_SUPPORT(
        "GmsCore support",
        "Allows patched Google apps to run without root and under a different package name by using GmsCore instead of Google Play Services."
    ),
    HIDE_ACCOUNT_COMPONENTS(
        "Hide account components",
        "Adds options to hide components related to the account menu."
    ),
    HIDE_ACTION_BAR_COMPONENTS(
        "Hide action bar components",
        "Adds options to hide action bar components and replace the offline download button with an external download button."
    ),
    HIDE_ADS(
        "Hide ads",
        "Adds options to hide ads."
    ),
    HIDE_LAYOUT_COMPONENTS(
        "Hide layout components",
        "Adds options to hide general layout components."
    ),
    HIDE_OVERLAY_FILTER(
        "Hide overlay filter",
        "Adds an option to hide the dark overlay behind player flyout menus."
    ),
    HIDE_PLAYER_OVERLAY_FILTER(
        "Hide player overlay filter",
        "Adds an option to hide the dark overlay behind the player controls."
    ),
    IGNORE_AUDIO_FOCUS(IGNORE_FOCUS_TITLE, IGNORE_FOCUS_SUMMARY),
    NAVIGATION_BAR_COMPONENTS(
        "Navigation bar components",
        "Adds options to hide or change components related to the navigation bar."
    ),
    PLAYER_COMPONENTS(
        "Player components",
        "Adds options to hide or change components related to the player."
    ),
    POTOKEN_PROVIDER(
        "PoToken provider",
        "Adds option to get PoToken using the built-in PoToken provider."
    ),
    REMOVE_BACKGROUND_PLAYBACK_RESTRICTIONS(
        "Remove background playback restrictions",
        "Removes restrictions on background playback, including for kids videos."
    ),
    REMOVE_VIEWER_DISCRETION_DIALOG(
        "Remove viewer discretion dialog",
        "Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction."
    ),
    RESTORE_OLD_STYLE_LIBRARY_SHELF(
        "Restore old style library shelf",
        "Adds an option to return the Library tab to the old style."
    ),
    RETURN_YOUTUBE_DISLIKE(
        "Return YouTube Dislike",
        "Adds an option to show the dislike count of songs using the Return YouTube Dislike API."
    ),
    RETURN_YOUTUBE_USERNAME(
        "Return YouTube Username",
        "Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3."
    ),
    SANITIZE_SHARING_LINKS(
        "Sanitize sharing links",
        "Adds an option to sanitize sharing links by removing tracking query parameters."
    ),
    SETTINGS_FOR_YOUTUBE_MUSIC(
        "Settings for YouTube Music",
        "Applies mandatory patches to implement ReVanced Extended settings into the application."
    ),
    SETTINGS_MENU_FILTER(
        "Settings menu filter",
        "Adds an option to hide items on the standard YouTube Music settings screen by their visible name."
    ),
    SETTINGS_SHORTCUT(
        "Settings shortcut",
        "Adds an optional toolbar settings button. Tap for YouTube Music settings; hold for RVX settings."
    ),
    SKIP_SILENCE(
        "Skip silence",
        "Adds an option to automatically skip silent pauses in audio playback."
    ),
    SPONSORBLOCK(
        "SponsorBlock",
        "Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as non-music sections."
    ),
    SPOOF_APP_VERSION(
        "Spoof app version",
        "Adds options to spoof the YouTube Music client version. This can be used to restore old UI elements and features."
    ),
    SPOOF_APP_VERSION_FOR_LYRICS(
        "Spoof app version for lyrics",
        "Adds options to spoof the YouTube Music client version. This can be used to restore old lyrics UI."
    ),
    THIRD_PARTY_LYRICS(
        "Third-party lyrics",
        "Adds an option to show synced lyrics from LRCLIB or KuGou in the lyrics panel."
    ),
    TRANSLATE_COMMENTS(
        "Translate comments",
        "Adds an option to automatically translate comments."
    ),
    TRANSLATIONS_FOR_YOUTUBE_MUSIC(
        "Translations for YouTube Music",
        "Add translations or remove string resources."
    ),
    VIDEO_EFFECTS(
        "Video effects",
        "Adds an option to change the colors of videos or add visual effects, such as black and white. " +
                "This patch works with YouTube Music 9.15 and newer."
    ),
    VIDEO_PLAYBACK(
        "Video playback",
        "Adds options to customize settings related to video playback, such as default video quality and playback speed."
    ),
    VISUAL_PREFERENCES_ICONS_FOR_YOUTUBE_MUSIC(
        "Visual preferences icons for YouTube Music",
        "Adds icons to specific preferences in the settings."
    ),
    WATCH_HISTORY(
        "Watch history",
        "Adds an option to change the domain of the watch history or check its status."
    )
}
