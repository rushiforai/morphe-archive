/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtumblr.extension.tumblr.settings;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.preference.LogBufferManager;

/**
 * Every patch in this source, and what Pause does to it.
 *
 * <p>Pause and safe mode work through the switches: while either is on, every feature switch
 * answers off and the hook behind it takes Tumblr's own path. The hook's code is still there,
 * only its answer changes, and Debug logging keeps its saved value. An edit made when you patched
 * has no switch to ask: a removed manifest permission or a rewritten signer check stays in until
 * you patch again, so each such patch says what of it stays.
 *
 * <p>The settings screen and the diagnostic report read this list, so they can't disagree about
 * it. A family is found in this build by the name of its {@link SettingsStatus} method, the same
 * name the patch uses to switch that method on.
 */
public enum PatchFamily {
    HIDE_ADS(FamilyNames.HIDE_ADS, "hideAds", null, Settings.HIDE_ADS, Settings.KEEP_BLAZE_POSTS),
    /**
     * Tumblr's tracking flags behind a switch, and analytics switches written into the manifest when
     * patching, which Pause can't reach.
     */
    DISABLE_ANALYTICS(FamilyNames.DISABLE_ANALYTICS, "disableAnalytics",
            "Firebase and Google Analytics collection is turned off", Settings.DISABLE_ANALYTICS),
    HIDE_ADVERTISING_ID(FamilyNames.HIDE_ADVERTISING_ID, "hideAdvertisingId", null, Settings.HIDE_ADVERTISING_ID),
    SANITIZE_SHARING_LINKS(FamilyNames.SANITIZE_SHARING_LINKS, "sanitizeSharingLinks", null,
            Settings.SANITIZE_SHARING_LINKS),
    STRIP_PHOTO_LOCATION(FamilyNames.STRIP_PHOTO_LOCATION, "stripPhotoLocation", null, Settings.STRIP_PHOTO_LOCATION),
    /** Manifest permissions removed when patching: no switch, so Pause can't reach it. */
    REMOVE_AD_TRACKING_PERMISSIONS(FamilyNames.REMOVE_AD_TRACKING_PERMISSIONS, "removeAdTrackingPermissions",
            "Tumblr's access to the ad ID and Android's ad services is removed"),
    /** Signature spoofing metadata added to the manifest when patching: no switch either. */
    SPOOF_SIGNATURE(FamilyNames.SPOOF_SIGNATURE, "spoofSignature",
            "Tumblr's original signature is added to the app"),
    HIDE_AD_FREE_BANNER(FamilyNames.HIDE_AD_FREE_BANNER, "hideAdFreeBanner", null, Settings.HIDE_AD_FREE_BANNER),
    HIDE_TUMBLR_TV(FamilyNames.HIDE_TUMBLR_TV, "hideTumblrTv", null, Settings.HIDE_TUMBLR_TV),
    HIDE_COMMUNITIES_TAB(FamilyNames.HIDE_COMMUNITIES_TAB, "hideCommunitiesTab", null, Settings.HIDE_COMMUNITIES_TAB),
    HIDE_BLAZE_PROMPTS(FamilyNames.HIDE_BLAZE_PROMPTS, "hideBlazePrompts", null, Settings.HIDE_BLAZE_PROMPTS),
    SKIP_REVIEW_PROMPTS(FamilyNames.SKIP_REVIEW_PROMPTS, "skipReviewPrompts", null, Settings.SKIP_REVIEW_PROMPTS),
    HIDE_BLOG_NOTIFICATION_REMINDERS(FamilyNames.HIDE_BLOG_NOTIFICATION_REMINDERS, "hideBlogNotificationReminders", null,
            Settings.HIDE_BLOG_NOTIFICATION_REMINDERS),
    HIDE_GIFT_MESSAGE_POPUPS(FamilyNames.HIDE_GIFT_MESSAGE_POPUPS, "hideGiftMessagePopups", null, Settings.HIDE_GIFT_MESSAGE_POPUPS),
    LINE_BETWEEN_POSTS(FamilyNames.LINE_BETWEEN_POSTS, "lineBetweenPosts", null, Settings.LINE_BETWEEN_POSTS),
    PAUSE_ANIMATED_AVATARS(FamilyNames.PAUSE_ANIMATED_AVATARS, "pauseAnimatedAvatars", null,
            Settings.PAUSE_ANIMATED_AVATARS),
    SQUARE_AVATARS(FamilyNames.SQUARE_AVATARS, "squareAvatars", null, Settings.SQUARE_AVATARS),
    HIDE_NAME_BADGES(FamilyNames.HIDE_NAME_BADGES, "hideNameBadges", null, Settings.HIDE_NAME_BADGES),
    APP_FONT(FamilyNames.APP_FONT, "appFont", null, Settings.APP_FONT),
    TEXT_SIZE(FamilyNames.TEXT_SIZE, "textSize", null, Settings.TEXT_SIZE),
    MORE_IMAGES_PER_POST(FamilyNames.MORE_IMAGES_PER_POST, "moreImagesPerPost", null, Settings.MORE_IMAGES_PER_POST),
    FIX_HARD_TO_READ_TEXT(FamilyNames.FIX_HARD_TO_READ_TEXT, "fixHardToReadText", null, Settings.FIX_HARD_TO_READ_TEXT),
    PLAIN_POST_TEXT(FamilyNames.PLAIN_POST_TEXT, "plainPostText", null, Settings.PLAIN_POST_TEXT),
    FILL_READER_NAME(FamilyNames.FILL_READER_NAME, "fillReaderName", null, Settings.FILL_READER_NAME),
    DARK_SEARCH_BAR_AND_FOLLOW(FamilyNames.DARK_SEARCH_BAR_AND_FOLLOW, "darkSearchBarAndFollow", null,
            Settings.DARK_SEARCH_BAR, Settings.HIDE_SEARCH_BAR_LABEL, Settings.DARK_BLOG_FOLLOW_BUTTON),
    TURN_OFF_SCREENSHOT_SHARING(FamilyNames.TURN_OFF_SCREENSHOT_SHARING, "turnOffScreenshotSharing", null,
            Settings.TURN_OFF_SCREENSHOT_SHARING),
    DISABLE_UPDATE_PROMPTS(FamilyNames.DISABLE_UPDATE_PROMPTS, "disableUpdatePrompts", null, Settings.DISABLE_UPDATE_PROMPTS),
    HIDE_SUGGESTED_BLOGS(FamilyNames.HIDE_SUGGESTED_BLOGS, "hideSuggestedBlogs", null, Settings.HIDE_SUGGESTED_BLOGS),
    HIDE_SUGGESTED_COMMUNITIES(FamilyNames.HIDE_SUGGESTED_COMMUNITIES, "hideSuggestedCommunities", null,
            Settings.HIDE_SUGGESTED_COMMUNITIES, Settings.HIDE_COMMUNITY_POSTS, Settings.HIDE_UNJOINED_COMMUNITY_POSTS),
    HIDE_SUGGESTED_TAGS(FamilyNames.HIDE_SUGGESTED_TAGS, "hideSuggestedTags", null, Settings.HIDE_SUGGESTED_TAGS),
    HIDE_FOLLOWED_TAGS_ROW(FamilyNames.HIDE_FOLLOWED_TAGS_ROW, "hideFollowedTagsRow", null, Settings.HIDE_FOLLOWED_TAGS_ROW),
    HIDE_WATCH_IT_ROWS(FamilyNames.HIDE_WATCH_IT_ROWS, "hideWatchItRows", null, Settings.HIDE_WATCH_IT_ROWS),
    HIDE_MORE_POSTS_LIKE_THIS(FamilyNames.HIDE_MORE_POSTS_LIKE_THIS, "hideMorePostsLikeThis", null,
            Settings.HIDE_MORE_POSTS_LIKE_THIS),
    HIDE_FEATURED_POSTS(FamilyNames.HIDE_FEATURED_POSTS, "hideFeaturedPosts", null, Settings.HIDE_FEATURED_POSTS),
    HIDE_HASHTAGS(FamilyNames.HIDE_HASHTAGS, "hideHashtags", null, Settings.HIDE_HASHTAGS),
    HIDE_FOLLOW_BUTTON(FamilyNames.HIDE_FOLLOW_BUTTON, "hideFollowButton", null, Settings.HIDE_FOLLOW_BUTTON,
            Settings.HIDE_JOIN_BUTTONS),
    TAG_BLOG_SEARCH(FamilyNames.TAG_BLOG_SEARCH, "tagBlogSearch", null, Settings.TAG_BLOG_SEARCH),
    HIDE_TUMBLRMART(FamilyNames.HIDE_TUMBLRMART, "hideTumblrMart", null, Settings.HIDE_TUMBLRMART),
    HIDE_NOTE_COUNTS(FamilyNames.HIDE_NOTE_COUNTS, "hideNoteCounts", null, Settings.HIDE_NOTE_COUNTS,
            Settings.ONE_NOTES_COUNT),
    HIDE_LIKE_BUTTON(FamilyNames.HIDE_LIKE_BUTTON, "hideLikeButton", null, Settings.HIDE_LIKE_BUTTON),
    HIDE_REBLOG_BUTTON(FamilyNames.HIDE_REBLOG_BUTTON, "hideReblogButton", null, Settings.HIDE_REBLOG_BUTTON),
    HIDE_COMMENT_BUTTON(FamilyNames.HIDE_COMMENT_BUTTON, "hideCommentButton", null, Settings.HIDE_COMMENT_BUTTON),
    HIDE_SHARE_BUTTON(FamilyNames.HIDE_SHARE_BUTTON, "hideShareButton", null, Settings.HIDE_SHARE_BUTTON),
    HIDE_SAVE_BUTTON(FamilyNames.HIDE_SAVE_BUTTON, "hideSaveButton", null, Settings.HIDE_SAVE_BUTTON),
    FOOTER_BUTTONS_RIGHT(FamilyNames.FOOTER_BUTTONS_RIGHT, "footerButtonsRight", null, Settings.FOOTER_BUTTONS_RIGHT),
    /** One hook, with a switch for each tab's badge. */
    HIDE_UNREAD_DOTS(FamilyNames.HIDE_UNREAD_DOTS, "hideUnreadDots", null, Settings.HIDE_DASHBOARD_COUNT,
            Settings.HIDE_COMMUNITIES_COUNT, Settings.HIDE_NOTIFICATIONS_COUNT),
    HIDE_REBLOGS(FamilyNames.HIDE_REBLOGS, "hideReblogs", null, Settings.HIDE_REBLOGS, Settings.KEEP_TAGGED_REBLOGS,
            Settings.KEEP_REBLOGS_WITH_CONTENT, Settings.KEEP_COMMUNITY_REBLOGS),
    HIDE_OWN_REBLOGS(FamilyNames.HIDE_OWN_REBLOGS, "hideOwnReblogs", null, Settings.HIDE_OWN_REBLOGS,
            Settings.HIDE_OWN_POSTS),
    HIDE_REBLOGS_OF_YOURS(FamilyNames.HIDE_REBLOGS_OF_YOURS, "hideReblogsOfYours", null, Settings.HIDE_REBLOGS_OF_YOURS),
    HIDE_REPEATED_REBLOGS(FamilyNames.HIDE_REPEATED_REBLOGS, "hideRepeatedReblogs", null,
            Settings.HIDE_REPEATED_REBLOGS, Settings.HIDE_REPEATS_WITH_COMMENTS),
    DIM_SEEN_POSTS(FamilyNames.DIM_SEEN_POSTS, "dimSeenPosts", null, Settings.DIM_SEEN_POSTS, Settings.HIDE_SEEN_POSTS),
    MARK_REBLOGGED_POSTS(FamilyNames.MARK_REBLOGGED_POSTS, "markRebloggedPosts", null, Settings.MARK_REBLOGGED_POSTS,
            Settings.HIDE_REBLOGGED_POSTS),
    HIDE_LIKED_POSTS(FamilyNames.HIDE_LIKED_POSTS, "hideLikedPosts", null, Settings.HIDE_LIKED_POSTS),
    HIDE_FOLLOWED_IN_FOR_YOU(FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU, "hideFollowedInForYou", null,
            Settings.HIDE_FOLLOWED_IN_FOR_YOU),
    HIDE_VIDEO_POSTS(FamilyNames.HIDE_VIDEO_POSTS, "hideVideoPosts", null, Settings.HIDE_VIDEO_POSTS),
    HIDE_PHOTO_POSTS(FamilyNames.HIDE_PHOTO_POSTS, "hidePhotoPosts", null, Settings.HIDE_PHOTO_POSTS),
    HIDE_TEXT_POSTS(FamilyNames.HIDE_TEXT_POSTS, "hideTextPosts", null, Settings.HIDE_TEXT_POSTS,
            Settings.TEXT_POSTS_ONLY_FOLLOWED, Settings.HIDE_COMMUNITY_TEXT_POSTS),
    HIDE_ASKS(FamilyNames.HIDE_ASKS, "hideAsks", null, Settings.HIDE_ASKS),
    HIDE_POSTS_WITH_WORDS(FamilyNames.HIDE_POSTS_WITH_WORDS, "hidePostsWithWords", null, Settings.HIDE_POSTS_WITH_WORDS,
            Settings.WORDS_CURRENT_TEXT, Settings.WORDS_REBLOG_TRAIL, Settings.WORDS_TAGS, Settings.WORDS_SUMMARY,
            Settings.TAG_PRESS_TO_HIDE),
    HIDE_FILTERED_POSTS(FamilyNames.HIDE_FILTERED_POSTS, "hideFilteredPosts", null, Settings.HIDE_FILTERED_POSTS),
    SHOW_FILTERED_POST_TAGS(FamilyNames.SHOW_FILTERED_POST_TAGS, "showFilteredPostTags", null, Settings.SHOW_FILTERED_POST_TAGS),
    DARK_BACKGROUND(FamilyNames.DARK_BACKGROUND, "darkBackground", null, Settings.DARK_BACKGROUND, Settings.DARK_BACKGROUND_WALLPAPER,
            Settings.HIDE_BLOG_HEADER_IMAGES),
    HIDE_EXPLORE_TAB(FamilyNames.HIDE_EXPLORE_TAB, "hideExploreTab", null, Settings.HIDE_EXPLORE_TAB),
    HIDE_NOTIFICATIONS_TAB(FamilyNames.HIDE_NOTIFICATIONS_TAB, "hideNotificationsTab", null, Settings.HIDE_NOTIFICATIONS_TAB),
    HIDE_FOR_YOU_TAB(FamilyNames.HIDE_FOR_YOU_TAB, "hideForYouTab", null, Settings.HIDE_FOR_YOU_TAB),
    HIDE_DASHBOARD_TAB_ROW(FamilyNames.HIDE_DASHBOARD_TAB_ROW, "hideDashboardTabRow", null, Settings.HIDE_DASHBOARD_TAB_ROW),
    HIDE_SIDE_MENU(FamilyNames.HIDE_SIDE_MENU, "hideSideMenu", null, Settings.HIDE_SIDE_MENU),
    REORDER_TABS(FamilyNames.REORDER_TABS, "reorderTabs", null, Settings.REORDER_TABS),
    START_TAB(FamilyNames.START_TAB, "startTab", null, Settings.START_TAB),
    FIX_PUSH_NOTIFICATIONS(FamilyNames.FIX_PUSH_NOTIFICATIONS, "fixPushNotifications", null, Settings.FIX_PUSH_NOTIFICATIONS),
    FILTER_ACTIVITY_NOTIFICATIONS(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "filterActivityNotifications", null,
            Settings.HIDE_NOTIFICATION_LIKES, Settings.HIDE_NOTIFICATION_REBLOGS, Settings.HIDE_NOTIFICATION_REPLIES,
            Settings.HIDE_NOTIFICATION_FOLLOWS, Settings.HIDE_NOTIFICATION_MENTIONS, Settings.HIDE_NOTIFICATION_ASKS,
            Settings.HIDE_NOTIFICATION_BOOPS, Settings.ACTIVITY_FROM_MUTUALS, Settings.HIDE_MUTED_ACTIVITY),
    SHOW_POST_TIMESTAMPS(FamilyNames.SHOW_POST_TIMESTAMPS, "showPostTimestamps", null, Settings.SHOW_POST_TIMESTAMPS),
    VISIBLE_ALT_TEXT(FamilyNames.VISIBLE_ALT_TEXT, "visibleAltText", null, Settings.SHOW_IMAGE_DESCRIPTIONS),
    SHARE_VIDEO_LINKS(FamilyNames.SHARE_VIDEO_LINKS, "shareVideoLinks", null, Settings.SHARE_VIDEO_LINKS),
    SAVE_ALL_PHOTOS(FamilyNames.SAVE_ALL_PHOTOS, "saveAllPhotos", null,
            Settings.SAVE_ALL_PHOTOS, Settings.SAVE_NAMES_BY_POST),
    QUICK_TAGS(FamilyNames.QUICK_TAGS, "quickTags", null, Settings.QUICK_TAGS, Settings.QUICK_TAGS_ASKER),
    FIT_FULL_SCREEN_VIDEOS(FamilyNames.FIT_FULL_SCREEN_VIDEOS, "fitFullScreenVideos", null, Settings.FIT_FULL_SCREEN_VIDEOS),
    FULL_SCREEN_STAYS_ON_BLOG(FamilyNames.FULL_SCREEN_STAYS_ON_BLOG, "fullScreenStaysOnBlog", null,
            Settings.FULL_SCREEN_STAYS_ON_BLOG),
    TAP_TO_PLAY_FEED_VIDEOS(FamilyNames.TAP_TO_PLAY_FEED_VIDEOS, "tapToPlayFeedVideos", null, Settings.TAP_TO_PLAY_FEED_VIDEOS),
    SHARPER_IMAGES(FamilyNames.SHARPER_IMAGES, "sharperImages", null, Settings.SHARPER_IMAGES, Settings.PAUSE_FEED_GIFS),
    COLLAPSE_LONG_POSTS(FamilyNames.COLLAPSE_LONG_POSTS, "collapseLongPosts", null, Settings.COLLAPSE_LONG_POSTS,
            Settings.LONG_POSTS_SKIP_PHOTOS),
    UNFOLD_LONG_TEXT(FamilyNames.UNFOLD_LONG_TEXT, "unfoldLongText", null, Settings.UNFOLD_LONG_TEXT),
    SELECT_POST_TEXT(FamilyNames.SELECT_POST_TEXT, "selectPostText", null, Settings.SELECT_POST_TEXT),
    NO_REPLY_KEYBOARD(FamilyNames.NO_REPLY_KEYBOARD, "noReplyKeyboard", null, Settings.NO_REPLY_KEYBOARD),
    REMEMBER_COMMENT_SORT(FamilyNames.REMEMBER_COMMENT_SORT, "rememberCommentSort", null, Settings.REMEMBER_COMMENT_SORT),
    OPEN_EXACT_REBLOG(FamilyNames.OPEN_EXACT_REBLOG, "openExactReblog", null, Settings.OPEN_EXACT_REBLOG),
    RESTORE_DASHBOARD_PLACE(FamilyNames.RESTORE_DASHBOARD_PLACE, "restoreDashboardPlace", null, Settings.RESTORE_DASHBOARD_PLACE),
    MUTE_ROOT_POSTS(FamilyNames.MUTE_ROOT_POSTS, "muteRootPosts", null, Settings.MUTE_ROOT_POSTS),
    SHOW_MUTUAL_MARKERS(FamilyNames.SHOW_MUTUAL_MARKERS, "showMutualMarkers", null, Settings.SHOW_MUTUAL_MARKERS),
    REVEAL_ALLOWED_MATURE_CONTENT(FamilyNames.REVEAL_ALLOWED_MATURE_CONTENT, "revealAllowedMatureContent", null,
            Settings.REVEAL_ALLOWED_MATURE_CONTENT);

    /** The patch's name in Morphe Manager. */
    public final String patchName;

    /** The {@link SettingsStatus} method the patch switches on. */
    final String statusMethod;

    /**
     * What of this patch stays in while HushTumblr is paused, or null when nothing does. One
     * thing, never a plural: alone on the screen it's followed by its patch's name in brackets and
     * "It was set when you patched".
     * It says what stays in, not what the patch is called. The name follows it in brackets, so an
     * item that was the name would read it twice.
     * The English is also a key of {@link L10n}: the screen shows it translated, and the report
     * keeps it in English.
     */
    @Nullable
    public final String staysWhilePaused;

    /** The switches Pause turns off for this patch. Empty when it has none. */
    public final List<BooleanSetting> switches;

    /** What the build answered the first time {@link #inBuild} asked, or null until then. */
    @Nullable
    volatile Boolean selectedInBuild;

    /**
     * The switches that can each turn this patch on: every one of {@link #switches}, except for a
     * patch whose later switches are options of its first, such as Keep Blaze posts under Hide ads.
     */
    public List<BooleanSetting> enablers() {
        return this == HIDE_ADS || this == HIDE_REBLOGS || this == HIDE_REPEATED_REBLOGS || this == DIM_SEEN_POSTS || this == MARK_REBLOGGED_POSTS
                || this == HIDE_POSTS_WITH_WORDS || this == COLLAPSE_LONG_POSTS || this == SAVE_ALL_PHOTOS ? switches.subList(0, 1) : switches;
    }

    /**
     * The switches of the settings entry itself, which no family owns: every build with this screen
     * carries them. That's the release check and the two for the menu on Tumblr's launcher icon.
     * Pause turns them off like a family's switches, so the screen draws them above the Pause row
     * with the rest.
     */
    static final List<BooleanSetting> ENTRY_SWITCHES = Collections.unmodifiableList(Arrays.asList(
            Settings.CHECK_FOR_RELEASES, Settings.HIDE_LAUNCHER_SHORTCUT, Settings.HIDE_PEOPLE_SHORTCUTS));


    /** The families a test says this build carries, instead of asking {@link SettingsStatus}. */
    @Nullable
    static volatile Set<PatchFamily> inBuildForTests;

    /**
     * Lets a test substitute patch-time facts for this build. Cleared by setting it back to null.
     */
    @Nullable
    static volatile Map<PatchFamily, String> staysWhilePausedForTests;

    /** Overrides target facts for partial-build tests. Null uses the flags injected when patching. */
    @Nullable
    static volatile Set<Capability> capabilitiesForTests;

    /** The families the Feed page holds. The page and its home row both read this. */
    static final Set<PatchFamily> FEED_PAGE = Collections.unmodifiableSet(EnumSet.of(HIDE_FILTERED_POSTS,
            SHOW_FILTERED_POST_TAGS, HIDE_POSTS_WITH_WORDS, HIDE_TEXT_POSTS, HIDE_ASKS, HIDE_PHOTO_POSTS, HIDE_VIDEO_POSTS, HIDE_LIKED_POSTS, HIDE_OWN_REBLOGS,
            HIDE_REBLOGS_OF_YOURS, HIDE_REPEATED_REBLOGS, DIM_SEEN_POSTS, MARK_REBLOGGED_POSTS, HIDE_FOLLOWED_IN_FOR_YOU,
            HIDE_REBLOGS, HIDE_WATCH_IT_ROWS, HIDE_FEATURED_POSTS,
            HIDE_FOLLOWED_TAGS_ROW, HIDE_SUGGESTED_TAGS, HIDE_SUGGESTED_COMMUNITIES, HIDE_SUGGESTED_BLOGS, HIDE_AD_FREE_BANNER, HIDE_ADS,
            MUTE_ROOT_POSTS));

    /** The families the Interface page holds. The page and its home row both read this. */
    static final Set<PatchFamily> INTERFACE_PAGE = Collections.unmodifiableSet(EnumSet.of(REORDER_TABS, START_TAB,
            RESTORE_DASHBOARD_PLACE,
            HIDE_NOTIFICATIONS_TAB, HIDE_EXPLORE_TAB, HIDE_FOR_YOU_TAB, HIDE_DASHBOARD_TAB_ROW, HIDE_SIDE_MENU, DARK_BACKGROUND,
            HIDE_UNREAD_DOTS, HIDE_TUMBLRMART,
            TURN_OFF_SCREENSHOT_SHARING, SKIP_REVIEW_PROMPTS, HIDE_BLOG_NOTIFICATION_REMINDERS,
            HIDE_GIFT_MESSAGE_POPUPS, HIDE_BLAZE_PROMPTS, HIDE_COMMUNITIES_TAB, HIDE_TUMBLR_TV, LINE_BETWEEN_POSTS, APP_FONT, PAUSE_ANIMATED_AVATARS,
            SQUARE_AVATARS, HIDE_NAME_BADGES, FIT_FULL_SCREEN_VIDEOS, FULL_SCREEN_STAYS_ON_BLOG, TAP_TO_PLAY_FEED_VIDEOS, HIDE_MORE_POSTS_LIKE_THIS, TEXT_SIZE,
            MORE_IMAGES_PER_POST,
            FIX_HARD_TO_READ_TEXT, PLAIN_POST_TEXT, FILL_READER_NAME, DARK_SEARCH_BAR_AND_FOLLOW));

    /** The families the Posts page holds. The page and its home row both read this. */
    static final Set<PatchFamily> POSTS_PAGE = Collections.unmodifiableSet(EnumSet.of(HIDE_SAVE_BUTTON,
            FOOTER_BUTTONS_RIGHT, HIDE_SHARE_BUTTON, HIDE_COMMENT_BUTTON, HIDE_REBLOG_BUTTON, HIDE_LIKE_BUTTON, HIDE_NOTE_COUNTS, HIDE_FOLLOW_BUTTON,
            HIDE_HASHTAGS, TAG_BLOG_SEARCH, SHOW_POST_TIMESTAMPS, VISIBLE_ALT_TEXT, SHARE_VIDEO_LINKS, SAVE_ALL_PHOTOS, QUICK_TAGS, SHARPER_IMAGES,
            COLLAPSE_LONG_POSTS, UNFOLD_LONG_TEXT, SELECT_POST_TEXT, NO_REPLY_KEYBOARD, REMEMBER_COMMENT_SORT, OPEN_EXACT_REBLOG,
            REVEAL_ALLOWED_MATURE_CONTENT, SHOW_MUTUAL_MARKERS));

    /** The families the Privacy page holds. The page and its home row both read this. */
    static final Set<PatchFamily> PRIVACY_PAGE = Collections.unmodifiableSet(EnumSet.of(DISABLE_ANALYTICS,
            HIDE_ADVERTISING_ID, SANITIZE_SHARING_LINKS, STRIP_PHOTO_LOCATION, REMOVE_AD_TRACKING_PERMISSIONS, SPOOF_SIGNATURE));

    /** Each independent hook, its owning family and the flag set only after it was inserted. */
    public enum Capability {
        PRIMARY_BLOG_MUTUALS(SHOW_MUTUAL_MARKERS, "primaryBlogMutuals", "Show mutual markers"),
        TIMELINE_ADS(HIDE_ADS, "timelineAds", "Hide ads"),
        ROOT_POST_MUTES(MUTE_ROOT_POSTS, "rootPostMutes", "Mute posts locally"),
        ACCOUNT_SAFE_MATURE_REVEAL(REVEAL_ALLOWED_MATURE_CONTENT, "accountSafeMatureReveal", "Reveal allowed mature content"),
        PHOTO_ALT_TEXT_CAPTIONS(VISIBLE_ALT_TEXT, "photoAltTextCaptions", "photo image descriptions"),
        GALLERY_ALT_TEXT_CAPTIONS(VISIBLE_ALT_TEXT, "galleryAltTextCaptions", "gallery image descriptions"),
        VIDEO_LINK_PRESS(SHARE_VIDEO_LINKS, "videoLinkPress", "Share video links"),
        PHOTO_MENU(SAVE_ALL_PHOTOS, "photoMenu", "Download all photos"),
        QUICK_TAG_ROW(QUICK_TAGS, "quickTagRow", "Quick tags"),
        FULL_SCREEN_VIDEO_FIT(FIT_FULL_SCREEN_VIDEOS, "fullScreenVideoFit", "Fit full-screen videos"),
        BLOG_VIEWER(FULL_SCREEN_STAYS_ON_BLOG, "blogViewer", "Full screen stays on the blog"),
        FEED_VIDEO_TAP(TAP_TO_PLAY_FEED_VIDEOS, "feedVideoTap", "Tap to play feed videos"),
        IMAGE_SIZES(SHARPER_IMAGES, "imageSizes", "Sharper images"),
        LONG_POST_ROWS(COLLAPSE_LONG_POSTS, "longPostRows", "Collapse long posts"),
        LONG_TRAIL_ROWS(COLLAPSE_LONG_POSTS, "longTrailRows", "long reblog trail entries"),
        LONG_POST_EXPAND(COLLAPSE_LONG_POSTS, "longPostExpand", "opening a cut post in place"),
        LONG_TEXT(UNFOLD_LONG_TEXT, "longText", "Unfold long text"),
        POST_TEXT_SELECTION(SELECT_POST_TEXT, "postTextSelection", "Select post text"),
        REPLY_KEYBOARD(NO_REPLY_KEYBOARD, "replyKeyboard", "Open replies without the keyboard"),
        COMMENT_SORT_FLAGS(REMEMBER_COMMENT_SORT, "commentSortFlags", "Remember the comment sort"),
        EXACT_REBLOG(OPEN_EXACT_REBLOG, "exactReblog", "Open the exact reblog"),
        DASHBOARD_PLACE(RESTORE_DASHBOARD_PLACE, "dashboardPlace", "Restore the dashboard position"),
        NATIVE_POST_TIMESTAMPS(SHOW_POST_TIMESTAMPS, "nativePostTimestamps", "Show post timestamps"),
        ACTIVITY_NOTIFICATION_LIST(FILTER_ACTIVITY_NOTIFICATIONS, "activityNotificationList", "Filter activity notifications"),
        MUTUAL_ACTIVITY(FILTER_ACTIVITY_NOTIFICATIONS, "mutualActivity", "Activity only from mutuals"),
        MUTED_ACTIVITY(FILTER_ACTIVITY_NOTIFICATIONS, "mutedActivity", "Hide activity on muted posts"),
        PAID_POST_HEADER(HIDE_ADS, "paidPostHeader", "Hide ads"),
        AD_SDK_STARTUP(HIDE_ADS, "adSdkStartup", "ad networks at launch"),
        EXPLORE_HEADER_AD(HIDE_ADS, "exploreHeaderAd", "Explore's sponsored header"),
        ADVERTISING_ID(HIDE_ADVERTISING_ID, "advertisingId", "Hide advertising ID"),
        SHARE_LINK_TAG(SANITIZE_SHARING_LINKS, "shareLinkTag", "Sanitize sharing links"),
        PHOTO_UPLOADS(STRIP_PHOTO_LOCATION, "photoUploads", "Strip photo location"),
        ANALYTICS_FLAGS(DISABLE_ANALYTICS, "analyticsFlags", "Disable analytics"),
        LIVERAMP_STARTUP(DISABLE_ANALYTICS, "liveRampStartup", "LiveRamp at launch"),
        CRASH_REPORTS(DISABLE_ANALYTICS, "crashReports", "Crashlytics at launch"),
        KRAKEN_EVENTS(DISABLE_ANALYTICS, "krakenEvents", "Tumblr's own event log"),
        AD_FREE_BANNER_FLAGS(HIDE_AD_FREE_BANNER, "adFreeBannerFlags", "Hide the ad-free banner"),
        TUMBLR_TV_FLAGS(HIDE_TUMBLR_TV, "tumblrTvFlags", "Hide Tumblr TV"),
        COMMUNITIES_TAB_FLAGS(HIDE_COMMUNITIES_TAB, "communitiesTabFlags", "Hide the Communities tab"),
        COMMUNITIES_TAB_BUTTON(HIDE_COMMUNITIES_TAB, "communitiesTabButton", "Hide the Communities tab"),
        BLAZE_PROMPT_FLAGS(HIDE_BLAZE_PROMPTS, "blazePromptFlags", "Hide Blaze prompts"),
        BLAZE_BUTTONS(HIDE_BLAZE_PROMPTS, "blazeButtons", "Blaze buttons on posts"),
        REVIEW_PROMPT(SKIP_REVIEW_PROMPTS, "reviewPrompt", "Skip review prompts"),
        BLOG_NOTIFICATION_REMINDER(HIDE_BLOG_NOTIFICATION_REMINDERS, "blogNotificationReminder", "Blog notification reminder"),
        GIFT_MESSAGE_POPUP(HIDE_GIFT_MESSAGE_POPUPS, "giftMessagePopup", "Gift purchase popup"),
        POST_LINE(LINE_BETWEEN_POSTS, "postLine", "Line between posts"),
        ANIMATED_AVATAR_FLAGS(PAUSE_ANIMATED_AVATARS, "animatedAvatarFlags", "Pause animated avatars"),
        AVATAR_SHAPES(SQUARE_AVATARS, "avatarShapes", "Square avatars"),
        NAME_BADGES(HIDE_NAME_BADGES, "nameBadges", "Hide badges beside names"),
        FONT_CHOICE(APP_FONT, "fontChoice", "App font"),
        FONT_SCALE(TEXT_SIZE, "fontScale", "Text size"),
        IMAGE_LIMIT(MORE_IMAGES_PER_POST, "imageLimit", "More images per post"),
        READABLE_TEXT(FIX_HARD_TO_READ_TEXT, "readableText", "Fix hard-to-read text"),
        READABLE_COUNTS(FIX_HARD_TO_READ_TEXT, "readableCounts", "counts under a post"),
        READABLE_TABS(FIX_HARD_TO_READ_TEXT, "readableTabs", "tabs across the top"),
        POST_TEXT_STYLE(PLAIN_POST_TEXT, "postTextStyle", "Plain post text"),
        READER_NAME_TEXT(FILL_READER_NAME, "readerNameText", "Fill in Y/N"),
        DARK_CONTROLS(DARK_SEARCH_BAR_AND_FOLLOW, "darkControls", "Dark search bar and Follow button"),
        SCREENSHOT_SHARING_FLAGS(TURN_OFF_SCREENSHOT_SHARING, "screenshotSharingFlags", "Turn off screenshot sharing"),
        UPDATE_PROMPT_FLAGS(DISABLE_UPDATE_PROMPTS, "updatePromptFlags", "Disable update prompts"),
        SUGGESTED_BLOG_CARDS(HIDE_SUGGESTED_BLOGS, "suggestedBlogCards", "Hide suggested blogs"),
        SUGGESTED_COMMUNITY_CARDS(HIDE_SUGGESTED_COMMUNITIES, "suggestedCommunityCards",
                "Hide suggested communities"),
        SUGGESTED_TAG_CARDS(HIDE_SUGGESTED_TAGS, "suggestedTagCards", "Hide suggested tags"),
        FOLLOWED_TAGS_ROW(HIDE_FOLLOWED_TAGS_ROW, "followedTagsRow", "Hide the followed tags row"),
        WATCH_IT_ROWS(HIDE_WATCH_IT_ROWS, "watchItRows", "Hide Watch it rows"),
        MORE_POSTS_LIKE_THIS(HIDE_MORE_POSTS_LIKE_THIS, "morePostsLikeThis", "Hide More posts like this"),
        FEATURED_POSTS(HIDE_FEATURED_POSTS, "featuredPosts", "Hide Featured posts"),
        POST_TAGS(HIDE_HASHTAGS, "postTags", "Hide hashtags"),
        FOLLOW_BUTTON(HIDE_FOLLOW_BUTTON, "followButton", "Hide the Follow button"),
        TAG_BLOG_LINKS(TAG_BLOG_SEARCH, "tagBlogLinks", "Tags open the blog's tag search"),
        // Two hooks, so the coverage line names each part rather than the patch.
        PREMIUM_DIAMOND(HIDE_TUMBLRMART, "premiumDiamond", "the Premium diamond"),
        TUMBLRMART_BUTTONS(HIDE_TUMBLRMART, "tumblrMartButtons", "TumblrMart buttons"),
        NOTE_COUNTS(HIDE_NOTE_COUNTS, "noteCounts", "Hide note counts"),
        // The second switch of Hide note counts: the footer's counts shown as one.
        NOTES_TOTAL(HIDE_NOTE_COUNTS, "notesTotal", "One notes count"),
        LIKE_BUTTON(HIDE_LIKE_BUTTON, "likeButton", "Hide the like button"),
        REBLOG_BUTTON(HIDE_REBLOG_BUTTON, "reblogButton", "Hide the reblog button"),
        COMMENT_BUTTON(HIDE_COMMENT_BUTTON, "commentButton", "Hide the comment button"),
        SHARE_BUTTON(HIDE_SHARE_BUTTON, "shareButton", "Hide the share button"),
        SAVE_BUTTON(HIDE_SAVE_BUTTON, "saveButton", "Hide the Save button"),
        FOOTER_LAYOUT(FOOTER_BUTTONS_RIGHT, "footerLayout", "Footer buttons on the right"),
        UNREAD_DOTS(HIDE_UNREAD_DOTS, "unreadDots", "Hide unread dots"),
        REBLOG_POSTS(HIDE_REBLOGS, "reblogPosts", "Hide reblogs"),
        OWN_REBLOG_POSTS(HIDE_OWN_REBLOGS, "ownReblogPosts", "Hide your own reblogs"),
        REBLOGS_OF_YOURS(HIDE_REBLOGS_OF_YOURS, "reblogsOfYours", "Hide reblogs of your posts"),
        REPEATED_REBLOGS(HIDE_REPEATED_REBLOGS, "repeatedReblogs", "Hide repeated reblogs"),
        SEEN_POSTS(DIM_SEEN_POSTS, "seenPosts", "Dim seen posts"),
        REBLOGGED_POSTS(MARK_REBLOGGED_POSTS, "rebloggedPosts", "Mark posts you already reblogged"),
        LIKED_POSTS(HIDE_LIKED_POSTS, "likedPosts", "Hide liked posts"),
        FOLLOWED_IN_FOR_YOU(HIDE_FOLLOWED_IN_FOR_YOU, "followedInForYou", "Hide followed blogs in For you"),
        VIDEO_POSTS(HIDE_VIDEO_POSTS, "videoPosts", "Hide video posts"),
        PHOTO_POSTS(HIDE_PHOTO_POSTS, "photoPosts", "Hide photo posts"),
        TEXT_POSTS(HIDE_TEXT_POSTS, "textPosts", "Hide text posts"),
        ASK_POSTS(HIDE_ASKS, "askPosts", "Hide asks"),
        POST_WORDS(HIDE_POSTS_WITH_WORDS, "postWords", "Hide posts with these words"),
        TAG_PRESS(HIDE_POSTS_WITH_WORDS, "tagPress", "Touch and hold a tag to hide it"),
        FILTERED_POSTS(HIDE_FILTERED_POSTS, "filteredPosts", "Hide filtered posts"),
        FILTERED_COVER_TAGS(SHOW_FILTERED_POST_TAGS, "filteredCoverTags", "Show tags on filtered posts"),
        THEME_BACKGROUND(DARK_BACKGROUND, "themeBackground", "Dark background color"),
        BLOG_HEADER_IMAGES(DARK_BACKGROUND, "blogHeaderImages", "Hide blog header images"),
        EXPLORE_TAB(HIDE_EXPLORE_TAB, "exploreTab", "Hide the Explore tab"),
        NOTIFICATIONS_TAB(HIDE_NOTIFICATIONS_TAB, "notificationsTab", "Hide the Notifications tab"),
        FOR_YOU_TAB(HIDE_FOR_YOU_TAB, "forYouTab", "Hide the For you tab"),
        DASHBOARD_TAB_ROW(HIDE_DASHBOARD_TAB_ROW, "dashboardTabRow", "Hide the dashboard tab row"),
        // Two parts: the flag that brings the new header, and the menu's rows while it's kept.
        SIDE_MENU_FLAGS(HIDE_SIDE_MENU, "sideMenuFlags", "Hide the side menu"),
        SIDE_MENU_ROWS(HIDE_SIDE_MENU, "sideMenuRows", "the side menu's rows"),
        TAB_ORDER(REORDER_TABS, "tabOrder", "Reorder the bottom bar"),
        LAUNCH_TAB(START_TAB, "launchTab", "Start on another tab"),
        FIREBASE_CERTIFICATE(FIX_PUSH_NOTIFICATIONS, "firebaseCertificate", "Fix push notifications");

        public final PatchFamily family;
        final String statusMethod;
        public final String label;
        /** What the build answered the first time {@link #installed} asked, or null until then. */
        @Nullable
        volatile Boolean installedInBuild;

        Capability(PatchFamily family, String statusMethod, String label) {
            this.family = family;
            this.statusMethod = statusMethod;
            this.label = label;
        }

        /**
         * A patch-time fact, independent of whether its switch is on or the app is paused. The build
         * is asked once, since a patched flag never changes while the app runs.
         */
        public boolean installed() {
            Set<Capability> forced = capabilitiesForTests;
            if (forced != null) return forced.contains(this);
            Set<PatchFamily> forcedBuild = inBuildForTests;
            // Existing whole-family tests represent complete builds unless they specify targets.
            if (forcedBuild != null) return forcedBuild.contains(family);
            Boolean known = installedInBuild;
            if (known != null) return known;
            boolean found;
            try {
                found = Boolean.TRUE.equals(SettingsStatus.class.getMethod(statusMethod).invoke(null));
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Logger.printException(() -> "Could not ask whether " + label + " is covered in this build", failure);
                found = false;
            }
            installedInBuild = found;
            return found;
        }
    }

    /** All independently tracked targets this family is expected to cover, in declaration order. */
    public Set<Capability> expectedCapabilities() {
        Set<Capability> expected = EnumSet.noneOf(Capability.class);
        for (Capability capability : Capability.values()) {
            if (capability.family == this) expected.add(capability);
        }
        return Collections.unmodifiableSet(expected);
    }

    /** An immutable snapshot of the targets whose hooks were inserted into this build. */
    public Set<Capability> installedCapabilities() {
        Set<Capability> installed = EnumSet.noneOf(Capability.class);
        for (Capability capability : expectedCapabilities()) {
            if (capability.installed()) installed.add(capability);
        }
        return Collections.unmodifiableSet(installed);
    }

    /** Keeps the usual description for complete builds and names precise coverage for partial ones. */
    String coverageSummary(String completeSummary) {
        List<String> covered = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Capability capability : expectedCapabilities()) {
            (capability.installed() ? covered : missing).add(L10n.t(capability.label));
        }
        if (missing.isEmpty()) return completeSummary;
        if (covered.isEmpty()) return L10n.f("This build doesn't include the parts that handle %1$s.", L10n.join(missing));
        return L10n.f("This build handles %1$s. It's missing the parts for %2$s.", L10n.join(covered), L10n.join(missing));
    }

    private String coverageReportLine() {
        List<String> covered = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Capability capability : expectedCapabilities()) {
            (capability.installed() ? covered : missing).add(capability.label);
        }
        String line = patchName + " coverage: " + (covered.isEmpty() ? "none" : String.join(", ", covered));
        return missing.isEmpty() ? line : line + "; missing: " + String.join(", ", missing);
    }

    @Nullable
    private String effectiveStaysWhilePaused() {
        Map<PatchFamily, String> forced = staysWhilePausedForTests;
        if (forced != null && forced.containsKey(this)) return forced.get(this);
        return staysWhilePaused;
    }

    PatchFamily(String patchName, String statusMethod, @Nullable String staysWhilePaused,
                BooleanSetting... switches) {
        this.patchName = patchName;
        this.statusMethod = statusMethod;
        this.staysWhilePaused = staysWhilePaused;
        this.switches = Collections.unmodifiableList(Arrays.asList(switches));
    }

    /** Whether this patch was selected for this build, asked of the build once. */
    public boolean inBuild() {
        Set<PatchFamily> forced = inBuildForTests;
        if (forced != null) return forced.contains(this);
        Boolean known = selectedInBuild;
        if (known != null) return known;
        boolean found;
        try {
            found = Boolean.TRUE.equals(SettingsStatus.class.getMethod(statusMethod).invoke(null));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Logger.printException(() -> "Could not ask whether " + patchName + " is in this build", failure);
            found = false;
        }
        selectedInBuild = found;
        return found;
    }

    /** The families this build carries, in declaration order. */
    public static Set<PatchFamily> inThisBuild() {
        Set<PatchFamily> found = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : values()) {
            if (family.inBuild()) found.add(family);
        }
        return found;
    }

    /**
     * What of these families stays in while HushTumblr is paused, as a sentence in the phone's
     * language, or null when a pause turns every one of them off. The list leads the sentence, so
     * its first letter is raised the way that language does it.
     *
     * <p>Each item is followed by its patch's name in brackets, the name Morphe Manager lists it
     * under, which stays English there, since nothing in the item's own words says which patch in
     * Manager it came from.
     */
    @Nullable
    static String staysWhilePausedSummary(Set<PatchFamily> inBuild) {
        List<String> parts = new ArrayList<>();
        for (PatchFamily family : values()) {
            String stays = family.effectiveStaysWhilePaused();
            if (inBuild.contains(family) && stays != null) {
                parts.add(L10n.t(stays) + " (" + L10n.isolate(family.patchName) + ")");
            }
        }
        if (parts.isEmpty()) return null;
        return L10n.capitalize(L10n.quantity(parts.size(),
                "%1$s. It was set when you patched, so Pause can't turn it off. To rule it out, patch again "
                        + "and leave out that patch.",
                "%1$s. They were set when you patched, so Pause can't turn them off. To rule one out, patch "
                        + "again and leave out the patch in brackets after it.",
                L10n.join(parts)));
    }

    /**
     * One line per family in this build, saying whether a switch runs it, what the switch is set
     * to and what stays in while paused, then the families this build doesn't carry.
     */
    static List<String> reportLines(Set<PatchFamily> inBuild, boolean paused) {
        List<String> lines = new ArrayList<>();
        List<String> absent = new ArrayList<>();
        for (PatchFamily family : values()) {
            if (inBuild.contains(family)) lines.add(family.reportLine(paused));
            else absent.add(family.patchName);
        }
        if (!absent.isEmpty()) lines.add("not in this build: " + String.join(", ", absent));
        for (PatchFamily family : values()) {
            if (inBuild.contains(family) && !family.expectedCapabilities().isEmpty()) {
                lines.add(family.coverageReportLine());
            }
        }
        return lines;
    }


    /**
     * "on", "disabled by its switch" or "disabled while paused", then the saved switches. A
     * Independent switches can each enable their family. Dependent options keep their saved
     * values in the report but cannot enable a family whose master switch is off.
     */
    private String reportLine(boolean paused) {
        StringBuilder line = new StringBuilder(patchName).append(": ");
        if (switches.isEmpty()) {
            return line.append("no switch, stays in while paused: ").append(effectiveStaysWhilePaused()).toString();
        }
        boolean anyOn = false;
        for (BooleanSetting setting : enablers()) anyOn |= setting.savedValue();
        line.append(paused ? "disabled while paused (saved " : anyOn ? "on (" : "disabled by its switch (");
        for (int i = 0; i < switches.size(); i++) {
            if (i > 0) line.append(", ");
            BooleanSetting setting = switches.get(i);
            line.append(setting.key).append(setting.savedValue() ? "=on" : "=off");
        }
        line.append(')');
        String stays = effectiveStaysWhilePaused();
        if (stays != null) line.append("; stays in while paused: ").append(stays);
        return line.toString();
    }

    /**
     * Registers the [PATCHES] report section, and tells Hook status which families no pause
     * reaches, so a paused export marks only the ones a switch runs. Registering twice keeps one.
     */
    public static void registerDiagnostics() {
        LogBufferManager.registerReportSection(REPORT);
        LogBufferManager.registerReportSection(PushReadiness.REPORT);
        for (PatchFamily family : values()) {
            if (family.switches.isEmpty()) HookStatus.runsWhilePaused(family.patchName);
        }
    }

    /** The [PATCHES] section of the diagnostic report. */
    static final LogBufferManager.ReportSection REPORT = new LogBufferManager.ReportSection() {
        @Override
        public String title() {
            return "PATCHES";
        }

        @Override
        public List<String> lines() {
            return reportLines(inThisBuild(), HushTumblrPause.isPaused());
        }
    };
}
