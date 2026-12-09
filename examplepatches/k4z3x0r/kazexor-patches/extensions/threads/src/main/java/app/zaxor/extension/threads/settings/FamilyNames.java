/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
package app.zaxor.extension.threads.settings;

/**
 * Compile-time patch family constants matching each patch's name in Morphe Manager and Hook status.
 */
public final class FamilyNames {
    // Core 34 patches
    public static final String HIDE_ADS = "Hide ads";
    public static final String HIDE_SUGGESTED_USERS = "Hide suggested users";
    public static final String HIDE_INTEREST_PROMPTS = "Hide interest prompts";
    public static final String RETURN_REFRESH = "Block background-return feed refresh";
    public static final String VIDEO_AUTOPLAY = "Disable video autoplay";
    public static final String MAX_IMAGE_QUALITY = "Max image quality";
    public static final String SWIPE_TO_SEARCH = "Disable swipe to Search";
    public static final String SANITIZE_SHARING_LINKS = "Sanitize sharing links";
    public static final String EXTERNAL_BROWSER = "Open links in browser";
    public static final String DISABLE_ANALYTICS = "Disable analytics";
    public static final String SCREENSHOT_DETECTION = "Disable screenshot detection";
    public static final String SPOOF_SIM_REGION = "Spoof SIM region";
    public static final String PURE_BLACK = "Pure black dark mode";
    public static final String HEADER_LOGO = "Threads X0R header logo";
    public static final String CUSTOM_FONT = "Custom font";
    public static final String HIDE_INSTAGRAM_BUTTON = "Hide the Instagram button";
    public static final String HIDE_CREATE_GROUP_BUTTON = "Hide the Create group button";
    public static final String HIDE_ACTIVITY_BADGE = "Hide the Activity badge";
    public static final String FLOATING_TAB_BAR = "Floating tab bar";
    public static final String HIDE_GHOST_POST_BUBBLES = "Hide ghost post bubbles";
    public static final String HIDE_POST_BUTTONS = "Hide post buttons";
    public static final String FULL_SIZE_PROFILE_PICTURES = "Full size profile pictures";
    public static final String EXACT_POST_TIMES = "Show exact post times";
    public static final String SAVE_MEDIA = "Save photos and videos";
    public static final String REMOVE_AD_ID = "Remove the advertising ID";
    public static final String RESTORE_TRUST = "Restore screens on re-signed builds";
    public static final String VERSION_CODE = "Change version code";
    public static final String REMOVE_SHARE_TARGETS = "Remove share targets";
    public static final String TRUST_USER_CERTIFICATES = "Trust user-added certificates";
    public static final String FILTER_COMMENTS = "Filter comments";
    public static final String CHANGE_PACKAGE_NAME = "Change package name";
    public static final String CHANGE_APP_NAME = "Change app name";
    public static final String CUSTOM_LAUNCHER_ICON = "Custom launcher icon";

    // Threads X0R Original & Enhanced 24 patches
    public static final String HIDE_FEED_TRENDS_PROMO = "Hide feed trends & promo cards";
    public static final String FILTER_FEED_POSTS = "Filter feed posts";
    public static final String HIDE_META_AI_PROMPTS = "Hide Meta AI prompts";
    public static final String AUTO_REVEAL_SPOILERS = "Auto-reveal spoiler text";
    public static final String DISABLE_VIDEO_LOOPING = "Disable video looping";
    public static final String CUSTOM_SHARE_DOMAIN = "Custom share domain";
    public static final String DM_HIDE_TYPING = "DM ghost mode — Hide typing indicator";
    public static final String DM_HIDE_READ_RECEIPTS = "DM ghost mode — Hide read receipts";
    public static final String HIDE_VERIFIED_BADGES = "Hide verified badges";
    public static final String DARK_THEME_PALETTES = "Dark theme palettes";
    public static final String CUSTOM_ACCENT_COLOR = "Custom accent color";
    public static final String APP_LOCK = "App lock (Biometric & PIN)";
    public static final String RECENTS_PRIVACY_SHIELD = "Recents & screenshot privacy shield";
    public static final String ALLOW_SCREENSHOTS = "Allow screenshots everywhere";
    public static final String PER_APP_PROXY = "Per-app HTTP proxy";
    public static final String HIGH_REFRESH_RATE = "High refresh rate (120Hz / 90Hz)";
    public static final String DISABLE_HDR_BOOST = "Disable HDR brightness boost";
    public static final String OLED_NIGHT_DIMMER = "OLED night dimmer & warm filter";
    public static final String CUSTOM_UI_FONT_SCALE = "Custom UI font scale";
    public static final String KEEP_SCREEN_AWAKE = "Keep screen awake";
    public static final String DISABLE_HAPTIC_FEEDBACK = "Disable haptic feedback";
    public static final String ALLOW_LANDSCAPE_SPLIT_SCREEN = "Allow landscape & split-screen";
    public static final String DOUBLE_BACK_TO_EXIT = "Double-back to exit";
    public static final String REMOVE_INVASIVE_PERMISSIONS = "Remove invasive permissions";

    // Threads X0R Wave 4 (9 patches)
    public static final String VIDEO_PLAYBACK_SPEED = "Video playback speed";
    public static final String DEFAULT_VIDEO_AUDIO = "Default video audio mode";
    public static final String DEFAULT_HOME_FEED = "Default home feed";
    public static final String HIGH_QUALITY_UPLOADS = "High-quality photo uploads";
    public static final String STRIP_UPLOAD_EXIF_GPS = "Strip photo EXIF & GPS on upload";
    public static final String HIDE_NAVIGATION_TABS = "Hide navigation tabs";
    public static final String HIDE_ENGAGEMENT_COUNTS = "Hide engagement counts (Zen mode)";
    public static final String CONFIRM_POST_ACTIONS = "Confirm before Like & Repost";
    public static final String CONSCIOUS_USAGE_GATE = "Conscious usage gate & daily timer";

    // Threads X0R Wave J (2 patches)
    public static final String GRAYSCALE_READING_MODE = "Grayscale monochrome reading mode";
    public static final String LOCAL_NOTES_VAULT = "Local draft & thread notes vault";

    // Threads X0R Wave V (5 patches)
    public static final String THREADS_ANTI_DOOMSCROLL_TIMER = "Anti-doomscroll session budget & break reminder";
    public static final String THREADS_OFFLINE_POST_VAULT = "Offline private post bookmark vault (JSON)";
    public static final String THREADS_HIGH_CONTRAST_TIMESTAMPS = "High-contrast post timestamps & replies (WCAG AA)";
    public static final String THREADS_METERED_MEDIA_GUARD = "Metered cellular auto-mute & video preload guard";
    public static final String THREADS_PRE_UPLOAD_EXIF_STRIP = "Pre-upload photo EXIF & GPS metadata stripper";

    private FamilyNames() {
    }
}
