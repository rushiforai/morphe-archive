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
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushtumblr.extension.tumblr.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import android.os.Build;

import app.hushtumblr.extension.shared.settings.BaseSettings;
import app.hushtumblr.extension.shared.settings.BooleanSetting;

/**
 * The switches behind the hooks that ask before they act.
 *
 * <p>A switch's default is the second argument of its {@link BooleanSetting}. Hide ads, Disable
 * analytics, Hide advertising ID and Fix push notifications keep their switches on: they're what
 * most people patch for, and a patched build gets no push notifications without the last one. A
 * patch added later joins the default selection with its switches off, so a build patched with
 * the defaults acts like Tumblr until one is turned on. While HushTumblr is paused, safe mode included
 * ({@link app.hushtumblr.extension.shared.settings.HushTumblrPause}), a switch answers off unless
 * {@link app.hushtumblr.extension.shared.settings.Setting#keepWhenPaused} marks it, and the hook behind
 * it takes Tumblr's own path.
 *
 * <p>A switch that only answers Tumblr's feature flags passes {@code true} as its third argument:
 * Tumblr keeps each flag's first answer until it restarts, so changing one owes a restart, and
 * the settings screen says so with its shared restart line and toast.
 */
@SuppressWarnings("unused")
public class Settings extends BaseSettings {
    public static final BooleanSetting SHOW_MUTUAL_MARKERS = new BooleanSetting("hushtumblr_show_mutual_markers", FALSE);
    public static final BooleanSetting REVEAL_ALLOWED_MATURE_CONTENT =
            new BooleanSetting("hushtumblr_reveal_allowed_mature_content", FALSE);
    public static final BooleanSetting MUTE_ROOT_POSTS = new BooleanSetting("hushtumblr_mute_root_posts", FALSE);
    public static final BooleanSetting SHOW_IMAGE_DESCRIPTIONS = new BooleanSetting("hushtumblr_show_image_descriptions", FALSE);
    public static final BooleanSetting SHARE_VIDEO_LINKS = new BooleanSetting("hushtumblr_share_video_links", FALSE);

    /**
     * Long-pressing a photo in a post with more than one offers to save them all ({@link
     * app.hushtumblr.extension.tumblr.ui.PhotoPress}). Read with each long press. Off to start.
     */
    public static final BooleanSetting SAVE_ALL_PHOTOS =
            new BooleanSetting("hushtumblr_save_all_photos", FALSE);

    /**
     * Photos saved together are named after their blog, their post and their place in it instead of
     * Tumblr's own file names. Off to start.
     */
    public static final BooleanSetting SAVE_NAMES_BY_POST =
            new BooleanSetting("hushtumblr_save_names_by_post", FALSE);

    /**
     * The tag screen gets a row of the sets in {@link TextSettings#TAG_SETS} ({@link
     * app.hushtumblr.extension.tumblr.ui.QuickTags}). Read as that screen opens and at each tap. Off
     * to start.
     */
    public static final BooleanSetting QUICK_TAGS =
            new BooleanSetting("hushtumblr_quick_tags", FALSE);
    /**
     * Answering an ask from a named blog, the Quick tags row also offers that blog's name as a tag.
     * An option of {@link #QUICK_TAGS}, read as the tag screen gets its post. Off to start.
     */
    public static final BooleanSetting QUICK_TAGS_ASKER =
            new BooleanSetting("hushtumblr_tag_the_asker", FALSE);
    public static final BooleanSetting FIT_FULL_SCREEN_VIDEOS = new BooleanSetting("hushtumblr_fit_full_screen_videos", FALSE);
    /** Full screen stays on the blog (#28). Read as each post opens full screen, so it needs no restart. */
    public static final BooleanSetting FULL_SCREEN_STAYS_ON_BLOG = new BooleanSetting("hushtumblr_full_screen_stays_on_blog", FALSE);
    public static final BooleanSetting TAP_TO_PLAY_FEED_VIDEOS = new BooleanSetting("hushtumblr_tap_to_play_feed_videos", FALSE);
    public static final BooleanSetting SHARPER_IMAGES = new BooleanSetting("hushtumblr_sharper_images", FALSE);
    /**
     * Loads a still poster frame for animated GIFs in feeds when Tumblr supplies one, while
     * full-screen view still animates ({@link app.hushtumblr.extension.tumblr.ui.SharperImages}).
     * Read with each image size pick, so it needs no restart.
     */
    public static final BooleanSetting PAUSE_FEED_GIFS = new BooleanSetting("hushtumblr_pause_feed_gifs", FALSE);
    public static final BooleanSetting COLLAPSE_LONG_POSTS = new BooleanSetting("hushtumblr_collapse_long_posts", FALSE);
    /**
     * An option of {@link #COLLAPSE_LONG_POSTS} (#28): photos stop counting toward the length, so a
     * post is cut for its text alone ({@link app.hushtumblr.extension.tumblr.timeline.LongPosts}).
     * Read with each post, so it needs no restart.
     */
    public static final BooleanSetting LONG_POSTS_SKIP_PHOTOS =
            new BooleanSetting("hushtumblr_long_posts_skip_photos", FALSE);
    /**
     * A post's replies open without the keyboard (#28): the reply box takes the focus only when it's
     * tapped ({@link app.hushtumblr.extension.tumblr.ui.ReplyKeyboard}). Read as each notes screen
     * opens, so it needs no restart.
     */
    public static final BooleanSetting NO_REPLY_KEYBOARD = new BooleanSetting("hushtumblr_no_reply_keyboard", FALSE);
    /**
     * A post's replies open on the sort picked last, the way Tumblr kept it before Best first came
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting REMEMBER_COMMENT_SORT =
            new BooleanSetting("hushtumblr_remember_comment_sort", FALSE, true);
    /**
     * Tapping the name a post was reblogged from, in its header, opens that reblog on its blog
     * ({@link app.hushtumblr.extension.tumblr.timeline.OpenExactReblog}). Off to start.
     */
    public static final BooleanSetting OPEN_EXACT_REBLOG = new BooleanSetting("hushtumblr_open_exact_reblog", FALSE);
    /**
     * Following opens at the post that was at its top when Tumblr was ended
     * ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPlace}). Off to start.
     */
    public static final BooleanSetting RESTORE_DASHBOARD_PLACE = new BooleanSetting("hushtumblr_restore_dashboard_place", FALSE);
    /** Unfold long text (#24). Read as each post, description and caption is bound, so it needs no restart. */
    public static final BooleanSetting UNFOLD_LONG_TEXT = new BooleanSetting("hushtumblr_unfold_long_text", FALSE);
    /**
     * Touching and holding a word in a post selects it with Android's handles and toolbar
     * ({@link app.hushtumblr.extension.tumblr.ui.SelectableText}). Read on each long press, so it
     * needs no restart.
     */
    public static final BooleanSetting SELECT_POST_TEXT = new BooleanSetting("hushtumblr_select_post_text", FALSE);
    public static final BooleanSetting SHOW_POST_TIMESTAMPS = new BooleanSetting("hushtumblr_show_post_timestamps", FALSE);
    public static final BooleanSetting WORDS_CURRENT_TEXT = new BooleanSetting("hushtumblr_words_current_text", TRUE);
    public static final BooleanSetting WORDS_REBLOG_TRAIL = new BooleanSetting("hushtumblr_words_reblog_trail", TRUE);
    public static final BooleanSetting WORDS_TAGS = new BooleanSetting("hushtumblr_words_tags", TRUE);
    public static final BooleanSetting WORDS_SUMMARY = new BooleanSetting("hushtumblr_words_summary", TRUE);
    /** Touch and hold a tag to add it to the hidden words ({@link app.hushtumblr.extension.tumblr.ui.TagPress}). Off to start. */
    public static final BooleanSetting TAG_PRESS_TO_HIDE = new BooleanSetting("hushtumblr_tag_press_to_hide", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_LIKES = new BooleanSetting("hushtumblr_hide_notification_likes", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_REBLOGS = new BooleanSetting("hushtumblr_hide_notification_reblogs", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_REPLIES = new BooleanSetting("hushtumblr_hide_notification_replies", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_FOLLOWS = new BooleanSetting("hushtumblr_hide_notification_follows", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_MENTIONS = new BooleanSetting("hushtumblr_hide_notification_mentions", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_ASKS = new BooleanSetting("hushtumblr_hide_notification_asks", FALSE);
    public static final BooleanSetting HIDE_NOTIFICATION_BOOPS = new BooleanSetting("hushtumblr_hide_notification_boops", FALSE);

    /**
     * The activity list keeps only what mutuals did, by the flag Tumblr's server puts on each item
     * ({@link app.hushtumblr.extension.tumblr.notifications.ActivityNotifications}). Read as the
     * list loads. Off to start.
     */
    public static final BooleanSetting ACTIVITY_FROM_MUTUALS =
            new BooleanSetting("hushtumblr_activity_from_mutuals", FALSE);
    /**
     * Likes, reblogs, replies and reactions leave the activity list when they're on a post the
     * account muted, with Tumblr's own Mute notifications or on HushTumblr's list
     * ({@link app.hushtumblr.extension.tumblr.notifications.ActivityNotifications}). Read as the
     * list loads. Off to start.
     */
    public static final BooleanSetting HIDE_MUTED_ACTIVITY =
            new BooleanSetting("hushtumblr_hide_muted_activity", FALSE);
    /**
     * Ads and paid Blaze posts leave each page of posts Tumblr loads, and Tumblr's own requests to
     * its ad networks are turned off ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter},
     * {@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). On to start, like the patch.
     * Restart-gated: the feed filter reads it per page, but the ad network switches are only read
     * when Tumblr starts, which is what the row's summary promises.
     */
    public static final BooleanSetting HIDE_ADS =
            new BooleanSetting("hushtumblr_hide_ads", TRUE, true);

    /**
     * Keep the posts people paid to promote with Blaze while Hide ads takes the rest, leaving the
     * other post rules in force ({@code TimelineFilter.isPaidBlaze}).
     * The feed filter reads it per page, so it needs no restart.
     */
    public static final BooleanSetting KEEP_BLAZE_POSTS =
            new BooleanSetting("hushtumblr_keep_blaze_posts", FALSE);

    /**
     * Google's advertising ID getters answer an empty ID with ad tracking limited
     * ({@link app.hushtumblr.extension.tumblr.privacy.AdvertisingId}).
     */
    public static final BooleanSetting HIDE_ADVERTISING_ID =
            new BooleanSetting("hushtumblr_hide_ad_id", TRUE);

    /**
     * Shared and copied links leave out the {@code source=share} tag Tumblr adds
     * ({@link app.hushtumblr.extension.tumblr.privacy.ShareLinks}).
     */
    public static final BooleanSetting SANITIZE_SHARING_LINKS =
            new BooleanSetting("hushtumblr_sanitize_sharing_links", TRUE);

    /**
     * JPEG photos a post uploads go without their location, serial numbers, owner's name and maker
     * note ({@link app.hushtumblr.extension.tumblr.privacy.PhotoMetadata}).
     */
    public static final BooleanSetting STRIP_PHOTO_LOCATION =
            new BooleanSetting("hushtumblr_strip_photo_location", FALSE);

    /**
     * Firebase gets Tumblr's own certificate fingerprint when it signs this install up for push
     * notifications ({@link app.hushtumblr.extension.tumblr.notifications.PushNotifications}). On to
     * start: a patched build can get no push notifications at all without it.
     */
    public static final BooleanSetting FIX_PUSH_NOTIFICATIONS =
            new BooleanSetting("hushtumblr_fix_push_notifications", TRUE, true);

    /**
     * Tumblr's own tracking and ad measurement flags answer off
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). The manifest half of Disable
     * analytics was set when patching and stays whatever this says. On to start, like the patch.
     */
    public static final BooleanSetting DISABLE_ANALYTICS =
            new BooleanSetting("hushtumblr_disable_analytics", TRUE, true);

    /**
     * The dashboard's banner selling Ad-Free Browsing stays hidden
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting HIDE_AD_FREE_BANNER =
            new BooleanSetting("hushtumblr_hide_ad_free_banner", FALSE, true);

    /**
     * The Tumblr TV tab leaves the bottom bar, and sign-up no longer ends in Tumblr TV
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting HIDE_TUMBLR_TV =
            new BooleanSetting("hushtumblr_hide_tumblr_tv", FALSE, true);

    /**
     * The bottom bar doesn't show the Communities tab's button; the tab itself stays in Tumblr's
     * list ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs}). The post editor stops
     * showing Communities tips ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}).
     * Off to start.
     */
    public static final BooleanSetting HIDE_COMMUNITIES_TAB =
            new BooleanSetting("hushtumblr_hide_communities_tab", FALSE, true);

    /**
     * Tumblr's buttons, banners and nudges selling Blaze stay hidden
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting HIDE_BLAZE_PROMPTS =
            new BooleanSetting("hushtumblr_hide_blaze_prompts", FALSE, true);

    /**
     * Tumblr's pop-up asking you to rate it doesn't open
     * ({@link app.hushtumblr.extension.tumblr.ui.ReviewPrompts}). Off to start.
     */
    public static final BooleanSetting SKIP_REVIEW_PROMPTS =
            new BooleanSetting("hushtumblr_skip_review_prompts", FALSE);

    /** Only optional reminders are hidden. Blog subscriptions and push preferences stay intact. */
    public static final BooleanSetting HIDE_BLOG_NOTIFICATION_REMINDERS =
            new BooleanSetting("hushtumblr_hide_blog_notification_reminders", FALSE);

    /** Only the unsolicited gift popup is hidden. Deliberate gifting and crab tips stay intact. */
    public static final BooleanSetting HIDE_GIFT_MESSAGE_POPUPS =
            new BooleanSetting("hushtumblr_hide_gift_message_popups", FALSE);
    /** Draws a line in the gap above each timeline post. Read at every draw, so it needs no restart. */
    public static final BooleanSetting LINE_BETWEEN_POSTS =
            new BooleanSetting("hushtumblr_line_between_posts", FALSE);

    /**
     * Blogs with a moving avatar show the still picture Tumblr keeps for them ({@link
     * app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting PAUSE_ANIMATED_AVATARS =
            new BooleanSetting("hushtumblr_pause_animated_avatars", FALSE, true);
    /**
     * Avatars Tumblr draws as circles are drawn as its rounded squares instead ({@link
     * app.hushtumblr.extension.tumblr.ui.SquareAvatars}). Avatars already on screen keep their
     * shape until they're drawn again, so it restarts. Off to start.
     */
    public static final BooleanSetting SQUARE_AVATARS =
            new BooleanSetting("hushtumblr_square_avatars", FALSE, true);
    /**
     * The badge icons Tumblr draws after a blog's name in post headers, replies and messages are
     * left out ({@link app.hushtumblr.extension.tumblr.ui.NameBadges}). Read each time a name is
     * drawn, so it needs no restart. Off to start.
     */
    public static final BooleanSetting HIDE_NAME_BADGES = new BooleanSetting("hushtumblr_hide_name_badges", FALSE);
    /** Swaps Tumblr's own font as fonts load. Tumblr keeps what it loaded for as long as it runs. */
    public static final BooleanSetting APP_FONT = new BooleanSetting("hushtumblr_app_font", FALSE, true);
    /** Text size (#23): the size itself is {@link TextSettings#TEXT_SIZE_PERCENT}. Read as each screen opens. */
    public static final BooleanSetting TEXT_SIZE = new BooleanSetting("hushtumblr_text_size", FALSE, true);
    /** More images per post (#21): Tumblr builds the editor's image limit once a process. */
    public static final BooleanSetting MORE_IMAGES_PER_POST = new BooleanSetting("hushtumblr_more_images_per_post", FALSE, true);
    /** Fix hard-to-read text (#24): on to start. Read as each tag row and each blog search screen is built. */
    public static final BooleanSetting FIX_HARD_TO_READ_TEXT = new BooleanSetting("hushtumblr_fix_hard_to_read_text", TRUE);

    /**
     * Post text is drawn without the fonts and colors its author picked ({@link
     * app.hushtumblr.extension.tumblr.ui.PlainPostText}). Read as each paragraph is drawn. Off to
     * start.
     */
    public static final BooleanSetting PLAIN_POST_TEXT =
            new BooleanSetting("hushtumblr_plain_post_text", FALSE);
    /**
     * Y/N in post text shows as {@link TextSettings#READER_NAME} ({@link
     * app.hushtumblr.extension.tumblr.ui.ReaderName}). Read as each paragraph is drawn, and does
     * nothing while no name is set. Off to start.
     */
    public static final BooleanSetting FILL_READER_NAME =
            new BooleanSetting("hushtumblr_fill_reader_name", FALSE);
    /** Dark search bar and Follow button (#24). Explore finds its bar once and keeps the screen, so both bar switches wait for a restart. */
    public static final BooleanSetting DARK_SEARCH_BAR = new BooleanSetting("hushtumblr_dark_search_bar", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_BAR_LABEL = new BooleanSetting("hushtumblr_hide_search_bar_label", FALSE, true);
    /** Read each time a blog builds its top bar, so the next blog opened has it. */
    public static final BooleanSetting DARK_BLOG_FOLLOW_BUTTON = new BooleanSetting("hushtumblr_dark_blog_follow_button", FALSE);

    /**
     * Tumblr stops watching for screenshots and offering to save the post as an image
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting TURN_OFF_SCREENSHOT_SHARING =
            new BooleanSetting("hushtumblr_turn_off_screenshot_sharing", FALSE, true);

    /**
     * Tumblr doesn't ask Google Play for a newer version or show Play's update prompt
     * ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Off to start.
     */
    public static final BooleanSetting DISABLE_UPDATE_PROMPTS =
            new BooleanSetting("hushtumblr_disable_update_prompts", FALSE, true);

    /**
     * The "Check out these blogs" cards and carousels, and their headings, come out of each page
     * ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_SUGGESTED_BLOGS =
            new BooleanSetting("hushtumblr_hide_suggested_blogs", FALSE);

    /**
     * The "Check out these communities" cards and carousels, and their headings, come out of each
     * page ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_SUGGESTED_COMMUNITIES =
            new BooleanSetting("hushtumblr_hide_suggested_communities", FALSE);

    /**
     * Posts shared to a community leave each page of the dashboard; a community's own page and the
     * Communities tab keep them ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}).
     * Off to start.
     */
    public static final BooleanSetting HIDE_COMMUNITY_POSTS =
            new BooleanSetting("hushtumblr_hide_community_posts", FALSE);

    /**
     * Posts shared to a community the account isn't a member of leave each page of the dashboard,
     * and posts from communities it joined stay. Nothing more while {@link #HIDE_COMMUNITY_POSTS}
     * is on. Off to start.
     */
    public static final BooleanSetting HIDE_UNJOINED_COMMUNITY_POSTS =
            new BooleanSetting("hushtumblr_hide_unjoined_community_posts", FALSE);

    /**
     * The carousels and rows of tags Tumblr suggests you follow, and their headings, and the prompts
     * to share a tag between its posts, come out of each page
     * ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_SUGGESTED_TAGS =
            new BooleanSetting("hushtumblr_hide_suggested_tags", FALSE);

    /**
     * The row of tag cards (Changes on Tumblr, Staff Picks, Trending) a feed shows under a heading the
     * server words several ways ("Have you seen these lately?", "Need more? Try these" and more), and
     * its heading, come out of each page (#31,
     * {@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_FOLLOWED_TAGS_ROW =
            new BooleanSetting("hushtumblr_hide_followed_tags_row", FALSE);

    /**
     * Tumblr TV's "Watch it" rows and video hub cards, and their headings, come out of each page
     * ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_WATCH_IT_ROWS =
            new BooleanSetting("hushtumblr_hide_watch_it_rows", FALSE);
    public static final BooleanSetting HIDE_MORE_POSTS_LIKE_THIS =
            new BooleanSetting("hushtumblr_hide_more_posts_like_this", FALSE);

    /**
     * The posts Tumblr's staff put in your feeds under a "Featured" header come out of each page
     * ({@link app.hushtumblr.extension.tumblr.timeline.TimelineFilter}). Off to start.
     */
    public static final BooleanSetting HIDE_FEATURED_POSTS =
            new BooleanSetting("hushtumblr_hide_featured_posts", FALSE);

    /**
     * Posts in your feeds don't show their tags
     * ({@link app.hushtumblr.extension.tumblr.ui.PostParts}). Off to start.
     */
    public static final BooleanSetting HIDE_HASHTAGS =
            new BooleanSetting("hushtumblr_hide_hashtags", FALSE);

    /**
     * Post headers don't show the Follow button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostParts}). Off to start.
     */
    public static final BooleanSetting HIDE_FOLLOW_BUTTON =
            new BooleanSetting("hushtumblr_hide_follow_button", FALSE);

    /**
     * Headers of community posts in feeds don't show the Join button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostParts#communityJoined}). Works without Hide the
     * Follow button. Off to start.
     */
    public static final BooleanSetting HIDE_JOIN_BUTTONS =
            new BooleanSetting("hushtumblr_hide_join_buttons", FALSE);

    /**
     * A tag tapped on a post opens the posting blog's own search for that tag, the screen
     * blog.tumblr.com/tagged/tag shows, in place of Tumblr's search of every blog
     * ({@link app.hushtumblr.extension.tumblr.ui.BlogTags}). Off to start.
     */
    public static final BooleanSetting TAG_BLOG_SEARCH =
            new BooleanSetting("hushtumblr_tag_blog_search", FALSE);

    /**
     * The Premium diamond and the TumblrMart button stay out of Tumblr's top bars
     * ({@link app.hushtumblr.extension.tumblr.ui.StoreButtons}). Off to start.
     */
    public static final BooleanSetting HIDE_TUMBLRMART =
            new BooleanSetting("hushtumblr_hide_tumblrmart", FALSE, true);

    /**
     * The footer under posts doesn't show the like, reblog and comment counts
     * ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_NOTE_COUNTS =
            new BooleanSetting("hushtumblr_hide_note_counts", FALSE);

    /**
     * The footer under posts shows the post's notes as one count beside the comment button, in
     * place of the separate reply, reblog and like counts (#34,
     * {@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Hide note counts wins when both are
     * on. Read as each footer is built, so it needs no restart. Off to start.
     */
    public static final BooleanSetting ONE_NOTES_COUNT =
            new BooleanSetting("hushtumblr_one_notes_count", FALSE);

    /**
     * The footer under posts doesn't show the like button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_LIKE_BUTTON =
            new BooleanSetting("hushtumblr_hide_like_button", FALSE, true);

    /**
     * The footer under posts doesn't show the reblog button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_REBLOG_BUTTON =
            new BooleanSetting("hushtumblr_hide_reblog_button", FALSE, true);

    /**
     * The footer under posts doesn't show the comment button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_COMMENT_BUTTON =
            new BooleanSetting("hushtumblr_hide_comment_button", FALSE, true);

    /**
     * The footer under posts doesn't show the share button
     * ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_SHARE_BUTTON =
            new BooleanSetting("hushtumblr_hide_share_button", FALSE, true);

    /**
     * The footer under posts doesn't show the Save button, which Tumblr draws only while its
     * POST_STASH flag is on ({@link app.hushtumblr.extension.tumblr.ui.PostFooter}). Off to start.
     */
    public static final BooleanSetting HIDE_SAVE_BUTTON =
            new BooleanSetting("hushtumblr_hide_save_button", FALSE, true);

    /**
     * The footer under posts packs its buttons together at its right edge instead of spreading
     * reply, reblog and like across it ({@link app.hushtumblr.extension.tumblr.ui.FooterButtons}).
     * Off to start.
     */
    public static final BooleanSetting FOOTER_BUTTONS_RIGHT =
            new BooleanSetting("hushtumblr_footer_buttons_right", FALSE, true);

    /**
     * The bottom bar's Dashboard tab doesn't show its unread count
     * ({@link app.hushtumblr.extension.tumblr.ui.BottomBar}). Off to start.
     */
    public static final BooleanSetting HIDE_DASHBOARD_COUNT =
            new BooleanSetting("hushtumblr_hide_dashboard_count", FALSE);

    /**
     * The bottom bar's Communities tab doesn't show its unread count
     * ({@link app.hushtumblr.extension.tumblr.ui.BottomBar}). Off to start.
     */
    public static final BooleanSetting HIDE_COMMUNITIES_COUNT =
            new BooleanSetting("hushtumblr_hide_communities_count", FALSE);

    /**
     * The bottom bar's Notifications tab doesn't show its unread count
     * ({@link app.hushtumblr.extension.tumblr.ui.BottomBar}). Off to start.
     */
    public static final BooleanSetting HIDE_NOTIFICATIONS_COUNT =
            new BooleanSetting("hushtumblr_hide_notifications_count", FALSE);

    /**
     * Reblogs leave each page of posts Tumblr loads: a post that names the post it reblogs or
     * carries a reblog trail ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_REBLOGS =
            new BooleanSetting("hushtumblr_hide_reblogs", FALSE);

    /** Keep tagged reblogs, while leaving the other enabled post rules in force. */
    public static final BooleanSetting KEEP_TAGGED_REBLOGS =
            new BooleanSetting("hushtumblr_keep_tagged_reblogs", FALSE);

    /** Keep reblogs whose own content isn't empty, while leaving the other enabled post rules in force. */
    public static final BooleanSetting KEEP_REBLOGS_WITH_CONTENT =
            new BooleanSetting("hushtumblr_keep_reblogs_with_content", FALSE);

    /** Keep reblogs shared to a community, while leaving the other enabled post rules in force. */
    public static final BooleanSetting KEEP_COMMUNITY_REBLOGS =
            new BooleanSetting("hushtumblr_keep_community_reblogs", FALSE);

    /**
     * Reblogs made on a blog of yours, the ones Tumblr says you can edit, leave each page of the
     * dashboard and the feeds that load like it. A blog's own page keeps them
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_OWN_REBLOGS =
            new BooleanSetting("hushtumblr_hide_own_reblogs", FALSE);

    /**
     * Any post made on a blog of yours (originals and reblogs alike), the ones Tumblr says you can
     * edit, leaves each page of the dashboard. Your blog, Drafts, Queue and single-post views keep
     * them ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}).
     */
    public static final BooleanSetting HIDE_OWN_POSTS =
            new BooleanSetting("hushtumblr_hide_own_posts", FALSE);

    /**
     * Someone else's reblog of a post from one of your blogs, reblogged straight from it or first
     * made there, leaves each page of the dashboard. A blog's own page and a post opened by itself
     * keep it ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}).
     */
    public static final BooleanSetting HIDE_REBLOGS_OF_YOURS =
            new BooleanSetting("hushtumblr_hide_reblogs_of_yours", FALSE);

    /**
     * A post several blogs reblogged shows once on a dashboard tab, and further reblogs of it leave
     * the pages that load after ({@link app.hushtumblr.extension.tumblr.timeline.RepeatedReblogs}).
     * Off to start.
     */
    public static final BooleanSetting HIDE_REPEATED_REBLOGS =
            new BooleanSetting("hushtumblr_hide_repeated_reblogs", FALSE);

    /**
     * With Hide repeated reblogs on, a repeat whose blogger added something of their own leaves too.
     * Off to start.
     */
    public static final BooleanSetting HIDE_REPEATS_WITH_COMMENTS =
            new BooleanSetting("hushtumblr_hide_repeats_with_comments", FALSE);

    /**
     * A dashboard post you scrolled past on an earlier load comes back dimmed ({@link
     * app.hushtumblr.extension.tumblr.timeline.SeenPosts}). The posts it remembers are kept on the
     * phone, 30 days at most. Off to start.
     */
    public static final BooleanSetting DIM_SEEN_POSTS =
            new BooleanSetting("hushtumblr_dim_seen_posts", FALSE);

    /**
     * With Dim seen posts on, a refresh takes the seen posts out. A page Tumblr kept from your last
     * visit still shows them dimmed. Off to start.
     */
    public static final BooleanSetting HIDE_SEEN_POSTS =
            new BooleanSetting("hushtumblr_hide_seen_posts", FALSE);

    /**
     * A post you reblogged from this phone, and any other reblog of the same post, shows its reblog
     * button lit and reads to TalkBack as reblogged before ({@link
     * app.hushtumblr.extension.tumblr.timeline.RebloggedPosts}). The posts it remembers are kept on
     * the phone, 5,000 at most. Off to start.
     */
    public static final BooleanSetting MARK_REBLOGGED_POSTS =
            new BooleanSetting("hushtumblr_mark_reblogged_posts", FALSE);

    /** With Mark posts you already reblogged on, the dashboard leaves those posts out. Off to start. */
    public static final BooleanSetting HIDE_REBLOGGED_POSTS =
            new BooleanSetting("hushtumblr_hide_reblogged_posts", FALSE);

    /**
     * Posts the signed-in account had liked when Tumblr sent them leave each page of the dashboard
     * and the feeds that load like it. Likes and blog pages keep them
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_LIKED_POSTS =
            new BooleanSetting("hushtumblr_hide_liked_posts", FALSE);

    /**
     * Posts from blogs the signed-in account follows leave each page of the dashboard's For you
     * tab. Following and every other tab keep them
     * ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}).
     */
    public static final BooleanSetting HIDE_FOLLOWED_IN_FOR_YOU =
            new BooleanSetting("hushtumblr_hide_followed_in_for_you", FALSE);

    /**
     * Posts with a video anywhere in them, the reblog trail included, leave each page of posts
     * Tumblr loads ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_VIDEO_POSTS =
            new BooleanSetting("hushtumblr_hide_video_posts", FALSE);

    /**
     * Posts with pictures and no video, the reblog trail included, leave each page of posts Tumblr
     * loads ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_PHOTO_POSTS =
            new BooleanSetting("hushtumblr_hide_photo_posts", FALSE);

    /**
     * Posts with neither pictures nor video, the reblog trail included, leave each page of posts
     * Tumblr loads ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_TEXT_POSTS =
            new BooleanSetting("hushtumblr_hide_text_posts", FALSE);

    /**
     * Answered asks, a reblog of one included, leave each page of the dashboard
     * ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}). Off to start.
     */
    public static final BooleanSetting HIDE_ASKS =
            new BooleanSetting("hushtumblr_hide_asks", FALSE);

    /**
     * Text posts leave each page of the dashboard unless they're from a blog the account follows,
     * from one of its own blogs, or shared to a community it joined
     * ({@link app.hushtumblr.extension.tumblr.timeline.DashboardPosts}). Off to start.
     */
    public static final BooleanSetting TEXT_POSTS_ONLY_FOLLOWED =
            new BooleanSetting("hushtumblr_text_posts_only_followed", FALSE);

    /**
     * Text posts shared to a community leave each page of the dashboard, and community posts with
     * pictures or video stay. Off to start.
     */
    public static final BooleanSetting HIDE_COMMUNITY_TEXT_POSTS =
            new BooleanSetting("hushtumblr_hide_community_text_posts", FALSE);

    /**
     * Posts holding a word or phrase from {@link TextSettings#HIDDEN_WORDS} in their text, reblog
     * trail, tags or summary leave each page of posts Tumblr loads
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_POSTS_WITH_WORDS =
            new BooleanSetting("hushtumblr_hide_posts_with_words", FALSE);

    /**
     * Posts Tumblr covers with "This post contains filtered content", because of a tag or word in
     * your own filters, leave each page of posts Tumblr loads
     * ({@link app.hushtumblr.extension.tumblr.timeline.PostRules}).
     */
    public static final BooleanSetting HIDE_FILTERED_POSTS =
            new BooleanSetting("hushtumblr_hide_filtered_posts", FALSE);

    /**
     * The cover Tumblr puts over a post for your filters lists that post's tags under its own line,
     * the matched ones first ({@link app.hushtumblr.extension.tumblr.ui.FilteredCoverTags}). Only
     * while {@link #HIDE_FILTERED_POSTS} is off, since that takes the covered posts out. Off to start.
     */
    public static final BooleanSetting SHOW_FILTERED_POST_TAGS =
            new BooleanSetting("hushtumblr_filtered_post_tags", FALSE);

    /**
     * Tumblr's Dark palette paints its backgrounds in the color picked when patching, black unless
     * another was picked ({@link app.hushtumblr.extension.tumblr.ui.DarkBackground}). Off to start.
     */
    public static final BooleanSetting DARK_BACKGROUND =
            new BooleanSetting("hushtumblr_dark_background", FALSE, true);
    /** Takes that background from the wallpaper's colors. Android 11 and older don't make any, so the row greys out there. */
    public static final BooleanSetting DARK_BACKGROUND_WALLPAPER =
            new BooleanSetting("hushtumblr_dark_background_wallpaper", FALSE, true,
                    () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
    /**
     * A blog's page leaves out the picture at its top, the way Tumblr lays out a blog whose owner
     * turned it off ({@link app.hushtumblr.extension.tumblr.ui.BlogHeaderImages}). Off to start.
     */
    public static final BooleanSetting HIDE_BLOG_HEADER_IMAGES =
            new BooleanSetting("hushtumblr_hide_blog_header_images", FALSE);

    /**
     * The dashboard's row of tabs leaves out For you (#30), the way it leaves out a tab hidden in
     * Tumblr's own tab settings ({@link app.hushtumblr.extension.tumblr.ui.DashboardTabs}). The row
     * is built from Tumblr's saved tabs as the dashboard starts, so a change shows after a restart.
     */
    public static final BooleanSetting HIDE_FOR_YOU_TAB =
            new BooleanSetting("hushtumblr_hide_for_you_tab", FALSE, true);

    /**
     * The dashboard's row of tabs is hidden, whatever tabs it holds, and its button to change them
     * with it (#32, {@link app.hushtumblr.extension.tumblr.ui.DashboardTabRow}). The pages still
     * swipe. The row is hidden as the dashboard's view is made, so a change shows after a restart.
     */
    public static final BooleanSetting HIDE_DASHBOARD_TAB_ROW =
            new BooleanSetting("hushtumblr_hide_dashboard_tab_row", FALSE, true);

    /**
     * The bottom bar doesn't show the Explore tab's button; the tab itself stays in Tumblr's list
     * ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs}). Off to start.
     */
    public static final BooleanSetting HIDE_EXPLORE_TAB =
            new BooleanSetting("hushtumblr_hide_explore_tab", FALSE, true);

    /**
     * The bottom bar doesn't show the Notifications tab's button; the tab itself stays in Tumblr's
     * list ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs}). Off to start.
     */
    public static final BooleanSetting HIDE_NOTIFICATIONS_TAB =
            new BooleanSetting("hushtumblr_hide_notifications_tab", FALSE, true);

    /**
     * Tumblr's new header with the side menu button stays off, so the dashboard keeps its classic
     * header ({@link app.hushtumblr.extension.tumblr.flags.FeatureSwitches}). Tumblr reads the flag
     * once a run, so it needs a restart. Off to start. The key says drawer, not side: the
     * diagnostics redactor hides the value of any name holding "sid", so a report would hide this one.
     */
    public static final BooleanSetting HIDE_SIDE_MENU =
            new BooleanSetting("hushtumblr_hide_menu_drawer", FALSE, true);

    /**
     * Tumblr's tab list, and so the bottom bar, goes in the order saved in
     * {@link TextSettings#TAB_ORDER} ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs}).
     * Off to start.
     */
    public static final BooleanSetting REORDER_TABS =
            new BooleanSetting("hushtumblr_reorder_tabs", FALSE, true);

    /**
     * Opens Tumblr on {@link TextSettings#START_TAB_CHOICE} instead of the dashboard when its icon
     * starts it ({@link app.hushtumblr.extension.tumblr.ui.BottomBarTabs#startTab}). Off to start.
     */
    public static final BooleanSetting START_TAB =
            new BooleanSetting("hushtumblr_start_tab", FALSE);

    /**
     * Once a day, when Tumblr starts, ask api.github.com whether a newer HushTumblr release is
     * out, and say so on the settings screen ({@link ReleaseCheck}). It's the settings entry's own
     * switch rather than a patch's, so every build has it ({@link PatchFamily#ENTRY_SWITCHES}). Off
     * by default, and a settings file never carries it: a file shouldn't be able to put a phone
     * online.
     */
    public static final BooleanSetting CHECK_FOR_RELEASES =
            new BooleanSetting("hushtumblr_check_releases", FALSE);

    /**
     * The menu a long press on Tumblr's launcher icon opens leaves out the HushTumblr shortcut
     * (#28). The logo, the Home tab and the row in Tumblr's settings still open the screen. The
     * settings entry's own, like the release check. Paused it answers off, so a paused Tumblr
     * gets the shortcut back ({@link SettingsEntry}).
     */
    public static final BooleanSetting HIDE_LAUNCHER_SHORTCUT =
            new BooleanSetting("hushtumblr_hide_launcher_shortcut", FALSE);

    /**
     * The same menu leaves out the people Tumblr adds from your messages (#28), which are also the
     * people Android's share sheet suggests for Tumblr. The settings entry's own
     * ({@link SettingsEntry}).
     */
    public static final BooleanSetting HIDE_PEOPLE_SHORTCUTS =
            new BooleanSetting("hushtumblr_hide_people_shortcuts", FALSE);
}
