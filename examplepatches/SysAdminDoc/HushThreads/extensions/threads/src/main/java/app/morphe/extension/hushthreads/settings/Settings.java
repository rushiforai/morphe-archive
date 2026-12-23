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

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * The switches behind the hooks that ask before they act.
 *
 * <p>A switch's default is the second argument of its {@link BooleanSetting}. The patches that were
 * in Morphe Manager's default selection from the start keep their switches on. The ones that joined
 * it later (Block background-return feed refresh, Disable video autoplay, Max image quality, Disable
 * screenshot detection and Pure black dark mode) start off, so a build patched with the defaults acts
 * like Threads until a switch is turned on. While HushThreads is paused, safe mode included
 * ({@link app.morphe.extension.shared.settings.HushThreadsPause}), a switch answers off unless
 * {@link app.morphe.extension.shared.settings.Setting#keepWhenPaused} marks it, and the hook behind
 * it takes Threads' own path.
 */
@SuppressWarnings("unused")
public class Settings extends BaseSettings {
    /**
     * Posts Threads marks as ads, taken out of each page of the feed before it's cached or drawn:
     * a post whose media carries Threads' own ad data ("injected"), alone or as a post of a thread.
     */
    public static final BooleanSetting HIDE_ADS =
            new BooleanSetting("hushthreads_hide_ads", TRUE);

    /** Verified server cards suggesting accounts to follow, leaving ordinary posts visible. */
    public static final BooleanSetting HIDE_SUGGESTED_USERS =
            new BooleanSetting("hushthreads_hide_suggested_users", TRUE);

    /**
     * Search's Follow suggestions carousel isn't added to its screen
     * ({@link app.morphe.extension.hushthreads.search.SearchSuggestions}). The second switch of
     * Hide suggested users, so it starts on like the first.
     */
    public static final BooleanSetting HIDE_SEARCH_SUGGESTIONS =
            new BooleanSetting("hushthreads_hide_search_suggestions", TRUE);

    /**
     * The suggested threads under an opened post's replies are kept off it
     * ({@link app.morphe.extension.hushthreads.comments.SuggestedThreads}). The third switch of
     * Hide suggested users, so it starts on like the others.
     */
    public static final BooleanSetting HIDE_SUGGESTED_THREADS =
            new BooleanSetting("hushthreads_hide_suggested_threads", TRUE);

    /**
     * The "Interested in this post?" card under posts, and "Is this relevant to your search?" in
     * search, aren't drawn ({@link app.morphe.extension.hushthreads.feed.InterestPrompts}). Read
     * each time Threads draws a post, so no restart is needed. Starts on, like the other feed filters.
     */
    public static final BooleanSetting HIDE_INTEREST_PROMPTS =
            new BooleanSetting("hushthreads_hide_interest_prompts", TRUE);

    /**
     * Live Chats cards in the feed are taken out before the feed cache merges them
     * ({@link app.morphe.extension.hushthreads.ads.FeedAds}). Starts off, so a default build
     * keeps Threads' own feed until turned on.
     */
    public static final BooleanSetting HIDE_LIVE_CHATS =
            new BooleanSetting("hushthreads_hide_live_chats", FALSE);

    /**
     * Reposts are taken out of each page of the feed: posts that hold a reposted post, every one or
     * only those by the accounts in {@link app.morphe.extension.hushthreads.ads.RepostSettings#ACCOUNTS}
     * ({@link app.morphe.extension.hushthreads.ads.FeedAds}). Off by default: a build patched with the
     * defaults shows every repost until the switch is turned on.
     */
    public static final BooleanSetting HIDE_REPOSTS =
            new BooleanSetting("hushthreads_hide_reposts", FALSE);

    /**
     * Posts marked as made with AI, and reposts of them, are taken out of each page of the feed by the
     * label and the detection Threads sends with a post
     * ({@link app.morphe.extension.hushthreads.ads.FeedAds}). Off by default: a build patched with the
     * defaults shows them until the switch is turned on.
     */
    public static final BooleanSetting HIDE_AI_LABELED_POSTS =
            new BooleanSetting("hushthreads_hide_ai_labeled_posts", FALSE);

    /**
     * The ways into Meta AI that Threads' own controls leave aren't shown: Ask Meta AI on search
     * results, in search suggestions and in an empty inbox, the offer and tip on a post's page, and
     * the post menu's Ask Meta AI row ({@link app.morphe.extension.hushthreads.metaai.MetaAi}). Read
     * each time Threads draws or builds one, so no restart is needed. Off by default: a build patched
     * with the defaults shows them until the switch is turned on.
     */
    public static final BooleanSetting HIDE_META_AI =
            new BooleanSetting("hushthreads_hide_meta_ai", FALSE);

    /**
     * The trends ticker and the welcome card at the top of For you aren't fetched
     * ({@link app.morphe.extension.hushthreads.ads.FeedTrends}), and the trending topic cards
     * between posts come out of each page by their feed unit type
     * ({@link app.morphe.extension.hushthreads.ads.FeedAds}). The ticker and the card are fetched
     * as the feed starts, so a change shows after a restart. A later addition to the feed filters,
     * so it starts off.
     */
    public static final BooleanSetting HIDE_TRENDS =
            new BooleanSetting("hushthreads_hide_trends", FALSE, true);

    /**
     * Accounts to follow and suggested threads come out of Activity's lists before Threads builds
     * its sections ({@link app.morphe.extension.hushthreads.notifications.ActivitySuggestions}).
     * Read each time Activity loads. It takes things out of a list people check for replies, so it
     * starts off.
     */
    public static final BooleanSetting HIDE_ACTIVITY_SUGGESTIONS =
            new BooleanSetting("hushthreads_hide_activity_suggestions", FALSE);

    /** Keep the current feed when returning to Threads within ten minutes. */
    public static final BooleanSetting BLOCK_RETURN_REFRESH =
            new BooleanSetting("hushthreads_block_return_refresh", FALSE);

    /** With the switch above, keep the feed however long Threads stayed in the background. */
    public static final BooleanSetting RETURN_REFRESH_NO_LIMIT =
            new BooleanSetting("hushthreads_return_refresh_no_limit", FALSE);

    /**
     * Feed videos wait for a tap: the video a feed post would start as you scroll stays on its
     * cover frame, and a tap opens it full screen, where it plays.
     */
    public static final BooleanSetting DISABLE_VIDEO_AUTOPLAY =
            new BooleanSetting("hushthreads_disable_video_autoplay", FALSE);

    /**
     * Videos play once: a video that reaches its end stops there instead of starting over
     * ({@link app.morphe.extension.hushthreads.feed.VideoLooping}).
     */
    public static final BooleanSetting DISABLE_VIDEO_LOOPING =
            new BooleanSetting("hushthreads_disable_video_looping", FALSE);

    /**
     * Photos load at the largest size the server sent instead of the one closest to the screen's
     * width ({@link app.morphe.extension.hushthreads.feed.ImageQuality}).
     */
    public static final BooleanSetting MAX_IMAGE_QUALITY =
            new BooleanSetting("hushthreads_max_image_quality", FALSE);

    /**
     * A sideways swipe on the feed doesn't slide into Search
     * ({@link app.morphe.extension.hushthreads.feed.SwipeToSearch}). Threads settles the swipe
     * when it builds the home screen, so a change waits for a restart.
     */
    public static final BooleanSetting DISABLE_SWIPE_TO_SEARCH =
            new BooleanSetting("hushthreads_disable_swipe_to_search", FALSE, true);

    /**
     * The tracking keys come off the post links Threads hands out when you copy or share one
     * (xmt, slof, igsh and the rest), with the rest of the link left as the server wrote it.
     */
    public static final BooleanSetting SANITIZE_SHARING_LINKS =
            new BooleanSetting("hushthreads_sanitize_sharing_links", TRUE);

    /**
     * A web link you tap opens in the phone's browser, or the app Android picks for it, instead of
     * Threads' own browser, and without Threads' click tracker. Meta's own sites stay in Threads.
     */
    public static final BooleanSetting OPEN_LINKS_EXTERNALLY =
            new BooleanSetting("hushthreads_open_links_externally", TRUE);

    /**
     * Threads' analytics uploads go to an address that answers nothing: the Pigeon event logger,
     * the graph.facebook.com event endpoint and the MQTT client's analytics endpoint.
     */
    public static final BooleanSetting DISABLE_ANALYTICS =
            new BooleanSetting("hushthreads_disable_analytics", TRUE);

    /**
     * Threads isn't told when you take a screenshot: its photo library and screenshot folder
     * watchers skip the new picture, and on Android 14 and newer it doesn't ask Android to report
     * screenshots of the feed ({@link app.morphe.extension.hushthreads.misc.ScreenshotDetection}).
     */
    public static final BooleanSetting DISABLE_SCREENSHOT_DETECTION =
            new BooleanSetting("hushthreads_disable_screenshot_detection", FALSE);

    /**
     * Photos you post reach Meta without the location and camera details saved in them: a JPEG is
     * uploaded as a copy without its Exif, XMP and the rest, orientation kept, and the camera
     * details and GPS position Threads reads when a photo is added to a post are left out
     * ({@link app.morphe.extension.hushthreads.misc.PhotoMetadata}).
     */
    public static final BooleanSetting STRIP_PHOTO_METADATA =
            new BooleanSetting("hushthreads_strip_photo_metadata", FALSE);

    /**
     * Threads' reads of the SIM's and the network's country, network code and carrier answer the
     * region picked in {@link app.morphe.extension.hushthreads.misc.SimRegions#REGION}
     * ({@link app.morphe.extension.hushthreads.misc.SimRegion}). Threads keeps what it read for the
     * rest of a start, so a change waits for a restart.
     */
    public static final BooleanSetting SPOOF_SIM_REGION =
            new BooleanSetting("hushthreads_spoof_sim_region", FALSE, true);

    /**
     * A search result you open or a word you search for isn't added to Search's Recent list, in
     * Search or in messages, and Meta's servers aren't told about it
     * ({@link app.morphe.extension.hushthreads.search.RecentSearches}). Searches already there stay:
     * the job that would swap the phone's list for the servers' waits while it's on.
     * Each search reads it, so no restart is needed.
     */
    public static final BooleanSetting DONT_SAVE_RECENT_SEARCHES =
            new BooleanSetting("hushthreads_dont_save_recent_searches", FALSE);

    /**
     * The people you're chatting with aren't told when you're typing
     * ({@link app.morphe.extension.hushthreads.misc.TypingStatus}). You still see when they type.
     * Each time you start typing reads it, so no restart is needed.
     */
    public static final BooleanSetting HIDE_TYPING =
            new BooleanSetting("hushthreads_hide_typing", FALSE);

    /**
     * The people you're chatting with aren't told you've seen their messages
     * ({@link app.morphe.extension.hushthreads.misc.SeenReceipts}). You still see when they've seen
     * yours. Each receipt reads it, so no restart is needed. A chat's read state on Threads' servers
     * comes from the same receipt, so it starts off.
     */
    public static final BooleanSetting HIDE_SEEN =
            new BooleanSetting("hushthreads_hide_seen_receipts", FALSE);

    /**
     * Dark mode's background is pure black instead of Threads' dark gray. Threads builds its colors
     * once a start, so a change waits for a restart.
     */
    public static final BooleanSetting PURE_BLACK =
            new BooleanSetting("hushthreads_pure_black", FALSE, true);

    /**
     * The HushThreads logo is drawn at the top of the feed in place of the Threads logo
     * ({@link app.morphe.extension.hushthreads.theme.HeaderLogo}). Threads draws that logo again
     * only when it changes, so a change waits for a restart.
     */
    public static final BooleanSetting HEADER_LOGO =
            new BooleanSetting("hushthreads_header_logo", FALSE, true);

    /**
     * Threads' text is shown in a font file the person picks
     * ({@link app.morphe.extension.hushthreads.theme.CustomFont}). Threads keeps the fonts it loaded,
     * so a change waits for a restart.
     */
    public static final BooleanSetting CUSTOM_FONT =
            new BooleanSetting("hushthreads_custom_font", FALSE, true);

    /**
     * The Instagram button at the top of a profile isn't drawn, on your own profile or anyone
     * else's ({@link app.morphe.extension.hushthreads.profile.InstagramButton}). Threads keeps a
     * header it has drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_INSTAGRAM_BUTTON =
            new BooleanSetting("hushthreads_hide_instagram_button", FALSE, true);

    /**
     * The share sheet's Create group button isn't drawn when two people or more are picked, so
     * only Send separately is left ({@link app.morphe.extension.hushthreads.share.CreateGroupButton}).
     * Threads draws the bar again each time the sheet changes, so no restart is needed.
     */
    public static final BooleanSetting HIDE_CREATE_GROUP_BUTTON =
            new BooleanSetting("hushthreads_hide_create_group_button", FALSE);

    /**
     * The share sheet's list before anything is typed holds only chats, without the people Threads
     * suggests ({@link app.morphe.extension.hushthreads.share.ShareSuggestions}). Each list reads it,
     * so no restart is needed.
     */
    public static final BooleanSetting HIDE_SHARE_SUGGESTIONS =
            new BooleanSetting("hushthreads_hide_share_suggestions", FALSE);

    /**
     * The red dot or count on the bottom bar's Activity tab isn't drawn, while Messages and the
     * other tabs keep theirs ({@link app.morphe.extension.hushthreads.tabs.ActivityBadge}). The
     * bar keeps what it drew until something on it changes, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_ACTIVITY_BADGE =
            new BooleanSetting("hushthreads_hide_activity_badge", FALSE, true);

    /**
     * Threads' "Turn on notifications" prompts stay away, in Activity and the promotions Meta sends
     * in chat and as sheets, without touching the notification permission or push registration
     * ({@link app.morphe.extension.hushthreads.notifications.NotificationPrompts}). Threads asks each
     * time it decides on one, so a change applies to the next prompt.
     */
    public static final BooleanSetting HIDE_NOTIFICATION_PROMPTS =
            new BooleanSetting("hushthreads_hide_notification_prompts", FALSE);

    /**
     * The bottom tab bar floats over the feed as a rounded, see-through pill, with the tab you're
     * on highlighted, and slides away while you scroll down
     * ({@link app.morphe.extension.hushthreads.tabs.FloatingTabBar}). The tabs screen keeps the
     * layout it started with, so a change waits for a restart.
     */
    public static final BooleanSetting FLOATING_TAB_BAR =
            new BooleanSetting("hushthreads_floating_tab_bar", FALSE, true);

    /**
     * The ghost post bubbles on profile pictures aren't drawn, the one on a profile's header and
     * the row of them at the top of the feed
     * ({@link app.morphe.extension.hushthreads.profile.GhostPostBubbles}). Threads keeps what it
     * has drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_GHOST_POST_BUBBLES =
            new BooleanSetting("hushthreads_hide_ghost_post_bubbles", FALSE, true);

    /**
     * A profile picture opened on a profile shows full size in a viewer that zooms and saves,
     * instead of Threads' bigger circle ({@link app.morphe.extension.hushthreads.profile.ProfilePicture}).
     * Read each time a picture opens, so a change needs no restart.
     */
    public static final BooleanSetting FULL_SIZE_PROFILE_PICTURES =
            new BooleanSetting("hushthreads_full_size_profile_pictures", FALSE);

    /**
     * A post's menu gets a row that saves its photos and videos to the phone, every page of a
     * post with several in order, from the addresses Threads already holds
     * ({@link app.morphe.extension.hushthreads.download.PostSave}).
     */
    public static final BooleanSetting SAVE_MEDIA =
            new BooleanSetting("hushthreads_save_media", TRUE);

    /**
     * Video saves keep to what other apps open: H.264 video with AAC-LC or HE-AAC sound, within the
     * quality a save asks for
     * ({@link app.morphe.extension.hushthreads.download.SaveSettings#DOWNLOAD_QUALITY}), or the
     * app's single MP4 file when the manifest has no such pair. The sharpest version Meta streams
     * is often AV1 with xHE-AAC sound, which Gallery and VLC play and WhatsApp turns down. Off by
     * default, so a save keeps the sharpest.
     */
    public static final BooleanSetting DOWNLOAD_COMPATIBLE =
            new BooleanSetting("hushthreads_download_compatible", FALSE);

    /**
     * A saved video gets a text file with the poster's username, in Documents under the save
     * folder's name and the video's own name ({@code download.PostTextFile}). Off by default, so
     * an update writes no file nobody asked for.
     */
    public static final BooleanSetting SAVE_POST_AUTHOR =
            new BooleanSetting("hushthreads_save_post_poster", FALSE);

    /** The same text file holds the post's own text and its caption. Off by default. */
    public static final BooleanSetting SAVE_POST_TEXT =
            new BooleanSetting("hushthreads_save_post_text", FALSE);

    /**
     * The same text file holds when each reply was posted and the like, repost and forward counts
     * Threads had loaded, as they were then. Read as replies load, never fetched. Off by default.
     */
    public static final BooleanSetting SAVE_POST_LIKES =
            new BooleanSetting("hushthreads_save_post_likes", FALSE);

    /**
     * The same text file lists the replies Threads already loaded for the post, kept by Filter
     * comments' hook ({@link app.morphe.extension.hushthreads.comments.LoadedReplies}) only while
     * this is on. Off by default. A build without Filter comments greys it out.
     */
    public static final BooleanSetting SAVE_POST_REPLIES =
            new BooleanSetting("hushthreads_save_post_replies", FALSE);

    /**
     * The like button under posts and replies isn't drawn
     * ({@link app.morphe.extension.hushthreads.feed.PostButtons}). Threads keeps a row it has
     * drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_LIKE_BUTTON =
            new BooleanSetting("hushthreads_hide_like_button", FALSE, true);

    /**
     * The reply button under posts and replies isn't drawn
     * ({@link app.morphe.extension.hushthreads.feed.PostButtons}). Threads keeps a row it has
     * drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_REPLY_BUTTON =
            new BooleanSetting("hushthreads_hide_reply_button", FALSE, true);

    /**
     * The repost button under posts and replies isn't drawn
     * ({@link app.morphe.extension.hushthreads.feed.PostButtons}). Threads keeps a row it has
     * drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_REPOST_BUTTON =
            new BooleanSetting("hushthreads_hide_repost_button", FALSE, true);

    /**
     * The share button under posts and replies isn't drawn
     * ({@link app.morphe.extension.hushthreads.feed.PostButtons}). Threads keeps a row it has
     * drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_SHARE_BUTTON =
            new BooleanSetting("hushthreads_hide_share_button", FALSE, true);

    /**
     * The save button under posts and replies isn't drawn
     * ({@link app.morphe.extension.hushthreads.feed.PostButtons}). Threads keeps a row it has
     * drawn, so a change waits for a restart.
     */
    public static final BooleanSetting HIDE_SAVE_BUTTON =
            new BooleanSetting("hushthreads_hide_save_button", FALSE, true);

    /**
     * Holding the repost button under a post reposts it the way the repost menu's Repost row does,
     * instead of starting a quote ({@link app.morphe.extension.hushthreads.feed.HoldToRepost}). The
     * hold reads it each time, so a change applies to the next hold.
     */
    public static final BooleanSetting HOLD_TO_REPOST =
            new BooleanSetting("hushthreads_hold_to_repost", FALSE);

    /**
     * Holding a post's text opens Threads' Copy text sheet, on an opened post too, in place of a
     * press that does nothing or Threads' word selection
     * ({@link app.morphe.extension.hushthreads.feed.CopyText}). The settings patch carries its
     * hooks, so it's the settings entry's own switch ({@link PatchFamily#ENTRY_SWITCHES}). On by
     * default: an opened post's long press does nothing without it.
     */
    public static final BooleanSetting COPY_TEXT =
            new BooleanSetting("hushthreads_copy_text", TRUE);

    /**
     * A post's header shows the date and time it went up instead of "3h" or "2d", in the feed, an
     * opened post and its replies ({@link app.morphe.extension.hushthreads.feed.PostTime}). A header
     * already drawn keeps its text until it's drawn again, so no restart is needed.
     */
    public static final BooleanSetting EXACT_POST_TIMES =
            new BooleanSetting("hushthreads_exact_post_times", FALSE);

    /**
     * With {@link #EXACT_POST_TIMES} on, a post from the past week keeps Threads' "3h" or "2d" in
     * front of the date and time, and an older one shows the date and time alone
     * ({@link app.morphe.extension.hushthreads.feed.PostTime#recent}). Read each time a header is
     * drawn, so no restart is needed.
     */
    public static final BooleanSetting EXACT_POST_TIMES_KEEP_SHORT =
            new BooleanSetting("hushthreads_exact_post_times_keep_short", FALSE);

    /**
     * Once a day, when Threads starts, ask api.github.com whether a newer HushThreads release is
     * out, and say so on the settings screen ({@link ReleaseCheck}). It's the settings entry's own
     * switch rather than a patch's, so every build has it ({@link PatchFamily#ENTRY_SWITCHES}). Off
     * by default, and a settings file never carries it: a file shouldn't be able to put a phone
     * online.
     */
    public static final BooleanSetting CHECK_FOR_RELEASES =
            new BooleanSetting("hushthreads_check_releases", FALSE);

    /**
     * Replies matching one of
     * {@link app.morphe.extension.hushthreads.comments.CommentSettings#FILTER_COMMENT_PATTERNS}'s lines are taken out of a post's
     * replies before Threads builds its rows from them
     * ({@link app.morphe.extension.hushthreads.comments.CommentFilter}). Off by default: a build
     * patched with the defaults shows every reply until the switch is turned on.
     */
    public static final BooleanSetting FILTER_COMMENTS =
            new BooleanSetting("hushthreads_filter_comments", FALSE);

    /**
     * A reply carrying a web link (a scheme, a www. host or a domain with a path) is taken out,
     * whatever the patterns say; a bare domain such as shopee.vn needs a pattern
     * ({@link app.morphe.extension.hushthreads.comments.CommentFilter}). The second switch of
     * Filter comments.
     */
    public static final BooleanSetting HIDE_COMMENT_LINKS =
            new BooleanSetting("hushthreads_hide_comment_links", FALSE);

    /**
     * Feed posts matching one of the lines Filter comments saves
     * ({@link app.morphe.extension.hushthreads.comments.CommentSettings#FILTER_COMMENT_PATTERNS}) are
     * taken out of For you and Following before the feed cache merges them
     * ({@link app.morphe.extension.hushthreads.ads.FeedAds}). Off by default, and its own switch:
     * Filter comments' switches don't reach the feed.
     */
    public static final BooleanSetting FILTER_FEED_POSTS =
            new BooleanSetting("hushthreads_filter_feed_posts", FALSE);

    static {
        // Every switch above has loaded. One left at an earlier build's default gets that default
        // back here, before anything reads it. See SettingsUpgrade.
        SettingsUpgrade.onSwitchesLoaded(Settings.class);
    }
}
