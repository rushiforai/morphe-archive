/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.morphe.extension.hushthreads.settings;

/**
 * The name each patch goes by in Morphe Manager, which is also the family its hooks report
 * under in Hook status.
 *
 * <p>Compile-time constants, so a hook that names its family inlines the text and loads no
 * class. That matters for the hooks that can run before HushThreads has a context, such as the
 * signature check Threads makes while its content providers start: touching {@link PatchFamily}
 * there would load the settings with no context to read them from.
 */
public final class FamilyNames {
    public static final String HIDE_ADS = "Hide ads";
    public static final String HIDE_SUGGESTED_USERS = "Hide suggested users";
    public static final String HIDE_INTEREST_PROMPTS = "Hide interest prompts";
    public static final String HIDE_LIVE_CHATS = "Hide live chats";
    public static final String HIDE_REPOSTS = "Hide reposts";
    public static final String HIDE_AI_LABELED_POSTS = "Hide AI-labeled posts";
    public static final String HIDE_META_AI = "Hide Meta AI";
    public static final String HIDE_TRENDS = "Hide trends and promo cards";
    public static final String HIDE_ACTIVITY_SUGGESTIONS = "Hide Activity suggestions";
    public static final String RETURN_REFRESH = "Block background-return feed refresh";
    public static final String VIDEO_AUTOPLAY = "Disable video autoplay";
    public static final String VIDEO_LOOPING = "Disable video looping";
    public static final String MAX_IMAGE_QUALITY = "Max image quality";
    public static final String SWIPE_TO_SEARCH = "Disable swipe to Search";
    public static final String SANITIZE_SHARING_LINKS = "Sanitize sharing links";
    public static final String EXTERNAL_BROWSER = "Open links in browser";
    public static final String SKIP_BATCH_ALARM = "Skip analytics batch alarm";
    public static final String DISABLE_ANALYTICS = "Disable analytics";
    public static final String SCREENSHOT_DETECTION = "Disable screenshot detection";
    public static final String STRIP_PHOTO_METADATA = "Strip photo location and camera data";
    public static final String SPOOF_SIM_REGION = "Spoof SIM region";
    public static final String DONT_SAVE_RECENT_SEARCHES = "Don't save recent searches";
    public static final String HIDE_TYPING = "Hide that you're typing";
    public static final String HIDE_SEEN = "Hide that you've seen messages";
    public static final String PURE_BLACK = "Pure black dark mode";
    public static final String HEADER_LOGO = "HushThreads header logo";
    public static final String CUSTOM_FONT = "Custom font";
    public static final String HIDE_INSTAGRAM_BUTTON = "Hide the Instagram button";
    public static final String HIDE_CREATE_GROUP_BUTTON = "Hide the Create group button";
    public static final String HIDE_SHARE_SUGGESTIONS = "Hide suggested people when sharing";
    public static final String HIDE_ACTIVITY_BADGE = "Hide the Activity badge";
    public static final String HIDE_NOTIFICATION_PROMPTS = "Hide notification prompts";
    public static final String FLOATING_TAB_BAR = "Floating tab bar";
    public static final String HIDE_GHOST_POST_BUBBLES = "Hide ghost post bubbles";
    public static final String HIDE_POST_BUTTONS = "Hide post buttons";
    public static final String HOLD_TO_REPOST = "Hold to repost";
    public static final String FULL_SIZE_PROFILE_PICTURES = "Full size profile pictures";
    public static final String EXACT_POST_TIMES = "Show exact post times";
    public static final String SAVE_MEDIA = "Save photos and videos";
    public static final String REMOVE_AD_ID = "Remove the advertising ID";
    public static final String RESTORE_TRUST = "Restore screens on re-signed builds";
    public static final String PUSH_REGISTRATION = "Fix notification setup crash";
    public static final String VERSION_CODE = "Change version code";
    public static final String REMOVE_SHARE_TARGETS = "Remove share targets";
    public static final String TRUST_USER_CERTIFICATES = "Trust user-added certificates";
    public static final String FILTER_COMMENTS = "Filter comments";
    public static final String FILTER_FEED_POSTS = "Filter feed posts";
    public static final String CHANGE_PACKAGE_NAME = "Change package name";
    public static final String CHANGE_APP_NAME = "Change app name";
    public static final String CUSTOM_LAUNCHER_ICON = "Custom launcher icon";

    private FamilyNames() {
    }
}
