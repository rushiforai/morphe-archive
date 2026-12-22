/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

/**
 * Helper for surfacing and routing to true r/all in Reddit's Home feed pager tab bar.
 *
 * <p>Navigation model:
 * <ul>
 *   <li>Selecting the r/all tab opens {@link RAllActivity}; the tab you came from is remembered.</li>
 *   <li>Opening a post from r/all marks a pending return. When Reddit's Home pager re-attaches after the post
 *       is closed, r/all is reopened (if "Return to r/all after posts" is enabled, the default).</li>
 *   <li>Leaving r/all explicitly switches the Home pager back to the remembered tab, so Popular is never left
 *       showing under an "r/all" label.</li>
 * </ul>
 */
public final class RAllFeedHelper {
    public static final String R_ALL_LABEL = "r/all";
    private static final String POPULAR_TAB_CLASS =
        "com.reddit.feedslegacy.switcher.homepager.model.HomePagerScreenTab$PopularTab";
    private static final String POPULAR_TAB_ID = "popular";
    private static final String DEFAULT_TAB_ID = "home";

    static final String PREFS_NAME = "redditpatch_rall_nav";
    static final String KEY_RETURN_TO_RALL = "return_to_rall_after_posts";
    static final String KEY_SEPARATE_TAB = "separate_rall_tab";
    static final String KEY_OPEN_POSTS_INSIDE = "open_posts_inside_rall";
    static final String KEY_INLINE_MEDIA = "rall_inline_media";
    static final String KEY_GIF_AUTOPLAY = "rall_gif_autoplay";
    static final String KEY_MEDIA_REDDIT = "rall_media_reddit";
    static final String KEY_MEDIA_OTHER = "rall_media_other";
    static final String KEY_MEDIA_YOUTUBE = "rall_media_youtube";
    static final String KEY_MEDIA_INSTAGRAM = "rall_media_instagram";
    static final String KEY_HIDE_FORWARD_ON_SCROLL = "rall_hide_forward_on_scroll";
    static final String KEY_FORWARD_BAR = "rall_forward_bar";
    static final String KEY_PROFILES_INSIDE = "rall_profiles_inside";
    static final String KEY_FORWARD_HIDE_SCROLL_DP = "rall_forward_hide_scroll_dp";
    static final String KEY_SUBREDDIT_FILTER_ENABLED = "rall_subreddit_filter_enabled";
    static final String KEY_SUBREDDIT_FILTER_LIST = "rall_subreddit_filter_list";
    static final String KEY_KEYWORD_FILTER_ENABLED = "rall_keyword_filter_enabled";
    static final String KEY_KEYWORD_FILTER_LIST = "rall_keyword_filter_list";
    static final String KEY_USE_MORPHE_FILTERS = "rall_use_morphe_filters";
    static final String KEY_RALL_THEME = "rall_theme";
    static final String KEY_USE_MORPHE_THEME = "rall_use_morphe_theme";
    static final String KEY_RANDOM_SOURCE = "rall_random_source";
    static final String KEY_RANDOM_NSFW = "rall_random_nsfw";
    static final String KEY_SIDEBAR_RANDOM = "rall_sidebar_random";
    static final String KEY_SHARE_RECENT = "rall_share_recent_visits";
    static final String KEY_RECENT_PATHS = "rall_recent_paths";
    static final String KEY_DIM_READ = "rall_dim_read_posts";
    static final String KEY_SHOW_NSFW_MEDIA = "rall_show_nsfw_media";
    static final String KEY_HIDE_READ = "rall_hide_read_posts";
    static final String KEY_READ_IDS = "rall_read_post_ids";
    static final String KEY_COMMENT_NAV = "rall_comment_nav_button";
    /** Choices for how far you scroll before the forward buttons go away (dp ≈ ½, 1 and 2 screens). */
    public static final int[] FORWARD_HIDE_SCROLL_CHOICES_DP = {400, 800, 1600};
    public static final String[] FORWARD_HIDE_SCROLL_LABELS = {"Short (about half a screen)",
        "Medium (about a screen)", "Long (about two screens)"};
    /** Tab id used for the separate r/all tab inserted next to Popular. */
    static final String RALL_TAB_ID = "rall";
    private static final long RETURN_WINDOW_MS = 60L * 60L * 1000L;

    /**
     * HomePagerScreen's select-tab-by-id method. Its obfuscated name differs per Reddit build (Z5 in 2649050,
     * Q5 in 2649001); the Restore r/all patch replaces this body with the name it found in the APK.
     */
    static String selectTabMethodName() {
        return "Z5";
    }

    /** HomePagerScreenPresenter field holding its view (the HomePagerScreen). */
    private static final String PRESENTER_VIEW_FIELD = "b";
    /** HomePagerScreenTabUiModel field holding the tab id ("home", "popular", ...). */
    private static final String TAB_ID_FIELD = "a";

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> homePagerScreenRef = new WeakReference<>(null);
    private static volatile boolean callbacksRegistered = false;
    private static volatile long lastLaunchMs = 0L;
    private static volatile String lastNonRAllTabId = DEFAULT_TAB_ID;
    private static volatile long pendingReturnSinceMs = 0L;
    /** Set when Incognito is toggled from r/all: reopen r/all after Reddit rebuilds Home for the new session. */
    private static volatile long reopenSinceMs = 0L;
    private static final long REOPEN_WINDOW_MS = 10_000L;
    /** Set when the user leaves r/all; drives the "Forward to r/all" bar on Reddit's main screen. */
    private static volatile long forwardSinceMs = 0L;
    private static final long FORWARD_WINDOW_MS = 30L * 60L * 1000L;
    private static final String FORWARD_DESTINATION = "rall";
    private static final String FORWARD_BAR_TAG = "redditpatch_rall_forward_bar";
    private static final String MAIN_ACTIVITY = "com.reddit.launch.main.MainActivity";
    private static volatile Handler mainHandler;

    private static Handler main() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private RAllFeedHelper() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app;
        if (!callbacksRegistered && app instanceof Application) {
            callbacksRegistered = true;
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    if (!(activity instanceof RAllActivity)) {
                        currentActivityRef = new WeakReference<>(activity);
                        if (MAIN_ACTIVITY.equals(activity.getClass().getName())) {
                            RAllTheme.recordRedditTheme(activity);
                            maybeReopenAfterSessionSwitch();
                            updateForwardBar(activity);
                        }
                    }
                }

                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
        }
    }

    /**
     * Replaces the Popular tab's display title with "r/all", leaving all other tabs unchanged.
     */
    public static String resolveTabTitle(String originalTitle, Object tab) {
        if (isSeparateTabEnabled()) return originalTitle;
        if (tab != null && POPULAR_TAB_CLASS.equals(tab.getClass().getName())) {
            return R_ALL_LABEL;
        }
        return originalTitle;
    }

    // region Settings

    private static SharedPreferences navPrefs() {
        Context ctx = appContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isReturnToRAllEnabled() {
        SharedPreferences sp = navPrefs();
        return sp == null || sp.getBoolean(KEY_RETURN_TO_RALL, true);
    }

    /** Experimental: keep Reddit's Popular tab and add r/all as its own tab next to it (needs app restart). */
    public static boolean isSeparateTabEnabled() {
        SharedPreferences sp = navPrefs();
        return sp != null && sp.getBoolean(KEY_SEPARATE_TAB, false);
    }

    public static void setSeparateTabEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_SEPARATE_TAB, enabled).commit();
    }

    /** Open posts in r/all's built-in viewer (comments, video, voting) instead of handing off to Reddit. */
    public static boolean isOpenPostsInsideEnabled() {
        SharedPreferences sp = navPrefs();
        return sp == null || sp.getBoolean(KEY_OPEN_POSTS_INSIDE, true);
    }

    public static void setOpenPostsInsideEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_OPEN_POSTS_INSIDE, enabled).apply();
    }

    /** Hide posts from filtered subreddits in r/all and other mixed feeds opened inside r/all. */
    public static boolean isSubredditFilterEnabled() { return flag(KEY_SUBREDDIT_FILTER_ENABLED, true); }
    public static void setSubredditFilterEnabled(boolean v) { setFlag(KEY_SUBREDDIT_FILTER_ENABLED, v); }

    /** Hide filtered subreddits in Reddit's own feeds (Home, Popular); independent of the r/all switch. */
    public static boolean isMainFeedSubredditFilterEnabled() {
        return flag(FeedSubredditFilter.KEY_MAIN_FEED_ENABLED, true);
    }
    public static void setMainFeedSubredditFilterEnabled(boolean v) {
        setFlag(FeedSubredditFilter.KEY_MAIN_FEED_ENABLED, v);
    }

    public static SubredditFilter getSubredditFilter() {
        SharedPreferences sp = navPrefs();
        return SubredditFilter.parse(sp == null ? null : sp.getString(KEY_SUBREDDIT_FILTER_LIST, ""));
    }

    public static void setSubredditFilter(SubredditFilter filter) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putString(KEY_SUBREDDIT_FILTER_LIST, filter.serialize()).apply();
    }

    /** The active filter for a listing path, or null when nothing should be filtered there. */
    public static SubredditFilter activeSubredditFilter(String path) {
        if (!isSubredditFilterEnabled() || !SubredditFilter.appliesToPath(path)) return null;
        SubredditFilter f = getSubredditFilter();
        return f.isEmpty() ? null : f;
    }

    /** Hide r/all posts whose title or text matches the keyword list. */
    public static boolean isKeywordFilterEnabled() { return flag(KEY_KEYWORD_FILTER_ENABLED, true); }
    public static void setKeywordFilterEnabled(boolean v) { setFlag(KEY_KEYWORD_FILTER_ENABLED, v); }

    public static KeywordFilter getKeywordFilter() {
        SharedPreferences sp = navPrefs();
        return KeywordFilter.parse(sp == null ? null : sp.getString(KEY_KEYWORD_FILTER_LIST, ""));
    }

    public static void setKeywordFilter(KeywordFilter filter) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putString(KEY_KEYWORD_FILTER_LIST, filter.serialize()).apply();
    }

    /** Also apply MorpheApp's keyword, subreddit and flair filters in r/all. */
    public static boolean isUseMorpheFiltersEnabled() { return flag(KEY_USE_MORPHE_FILTERS, true); }
    public static void setUseMorpheFiltersEnabled(boolean v) { setFlag(KEY_USE_MORPHE_FILTERS, v); }

    static final String MORPHE_KEYWORD_FILTERS = "morphe_keyword_filters";
    static final String MORPHE_SUBREDDIT_FILTERS = "morphe_subreddit_filters";
    static final String MORPHE_FLAIR_FILTERS = "morphe_flair_filters";

    /** Compiled MorpheApp lists, kept until the stored text changes. */
    private static final class MorpheLists {
        final String keywordsRaw, subredditsRaw, flairsRaw;
        final java.util.List<java.util.regex.Pattern> keywords, subreddits;
        final java.util.Set<String> flairs;

        MorpheLists(String k, String s, String f) {
            keywordsRaw = k; subredditsRaw = s; flairsRaw = f;
            keywords = KeywordFilter.compileRegexLines(k);
            subreddits = KeywordFilter.compileRegexLines(s);
            flairs = RAllPostFilter.parseFlairRules(f);
        }

        boolean same(String k, String s, String f) {
            return keywordsRaw.equals(k) && subredditsRaw.equals(s) && flairsRaw.equals(f);
        }

        int count() { return keywords.size() + subreddits.size() + flairs.size(); }
    }

    private static volatile MorpheLists morpheLists = new MorpheLists("", "", "");

    /** MorpheApp's filter lists. They are only read, never written: MorpheApp's own screen owns them. */
    private static MorpheLists morpheLists() {
        Context ctx = appContext;
        if (ctx == null) return morpheLists;
        SharedPreferences sp = ctx.getSharedPreferences(MorpheDefaults.MORPHE_PREFS, Context.MODE_PRIVATE);
        String k = readString(sp, MORPHE_KEYWORD_FILTERS);
        String s = readString(sp, MORPHE_SUBREDDIT_FILTERS);
        String f = readString(sp, MORPHE_FLAIR_FILTERS);
        MorpheLists current = morpheLists;
        if (!current.same(k, s, f)) morpheLists = current = new MorpheLists(k, s, f);
        return current;
    }

    private static String readString(SharedPreferences sp, String key) {
        try {
            String v = sp.getString(key, "");
            return v == null ? "" : v;
        } catch (ClassCastException e) {
            return "";
        }
    }

    /** Number of MorpheApp filter rules r/all can use, for the settings summary. */
    public static int morpheFilterCount() {
        return morpheLists().count();
    }

    /**
     * Everything that hides posts on a listing path, or null when nothing is hidden there. Subreddit lists apply to
     * mixed feeds only; keywords and flairs apply everywhere except user profiles.
     */
    public static RAllPostFilter activePostFilter(String path) {
        boolean mixed = SubredditFilter.appliesToPath(path);
        boolean content = KeywordFilter.appliesToPath(path);
        SubredditFilter subs = mixed ? activeSubredditFilter(path) : null;
        KeywordFilter kw = null;
        if (content && isKeywordFilterEnabled()) {
            KeywordFilter k = getKeywordFilter();
            if (!k.isEmpty()) kw = k;
        }
        java.util.List<java.util.regex.Pattern> mk = null, ms = null;
        java.util.Set<String> mf = null;
        if (isUseMorpheFiltersEnabled()) {
            MorpheLists m = morpheLists();
            if (content) { mk = m.keywords; mf = m.flairs; }
            if (mixed) ms = m.subreddits;
        }
        ReadPostStore read = isHideReadEnabled() ? readPosts() : null;
        RAllPostFilter f = new RAllPostFilter(subs, kw, mk, ms, mf, read);
        return f.isEmpty() ? null : f;
    }
    /** Theme of the r/all screens: follow Reddit (default), light, dark or pitch black. */
    public static RAllTheme.Mode getRAllThemeMode() {
        SharedPreferences sp = navPrefs();
        return RAllTheme.Mode.fromKey(sp == null ? null : sp.getString(KEY_RALL_THEME, RAllTheme.Mode.FOLLOW.key));
    }

    public static void setRAllThemeMode(RAllTheme.Mode mode) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putString(KEY_RALL_THEME, mode.key).apply();
    }

    /** Use MorpheApp's Theme colors in r/all when the user set them there. */
    public static boolean isUseMorpheThemeEnabled() { return flag(KEY_USE_MORPHE_THEME, true); }
    public static void setUseMorpheThemeEnabled(boolean v) { setFlag(KEY_USE_MORPHE_THEME, v); }

    /** Where Random looks: {@link RAllRandom#SOURCE_REDDIT_RAND} or {@link RAllRandom#SOURCE_REDDIT_SEARCH}. */
    public static String getRandomSource() {
        SharedPreferences sp = navPrefs();
        String v = sp == null ? null : sp.getString(KEY_RANDOM_SOURCE, RAllRandom.DEFAULT_SOURCE);
        return RAllRandom.SOURCE_REDDIT_SEARCH.equals(v) ? v : RAllRandom.SOURCE_REDDIT_RAND;
    }

    public static void setRandomSource(String source) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putString(KEY_RANDOM_SOURCE, source).apply();
    }

    /** Offer Random NSFW in r/all, and follow r/randnsfw links. Off by default. */
    public static boolean isRandomNsfwEnabled() { return flag(KEY_RANDOM_NSFW, false); }
    public static void setRandomNsfwEnabled(boolean v) { setFlag(KEY_RANDOM_NSFW, v); }

    /** An r/random row under the r/all row in Reddit's sidebar, and r/randnsfw when Random NSFW is allowed. */
    public static boolean isSidebarRandomEnabled() { return flag(KEY_SIDEBAR_RANDOM, true); }
    public static void setSidebarRandomEnabled(boolean v) { setFlag(KEY_SIDEBAR_RANDOM, v); }

    /** Add subreddits opened in r/all to Reddit's "Recently visited" list in the sidebar (never in Incognito). */
    public static boolean isShareRecentEnabled() { return flag(KEY_SHARE_RECENT, true); }
    public static void setShareRecentEnabled(boolean v) { setFlag(KEY_SHARE_RECENT, v); }

    /** The places last opened from r/all's "Go to" box, newest first. */
    public static List<String> getRecentPaths() {
        SharedPreferences sp = navPrefs();
        return RAllGoTo.parseRecent(sp == null ? null : sp.getString(KEY_RECENT_PATHS, null));
    }

    public static void setRecentPaths(List<String> paths) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putString(KEY_RECENT_PATHS, RAllGoTo.serializeRecent(paths)).apply();
    }

    /** Dim the titles of posts already opened in r/all. */
    public static boolean isDimReadEnabled() { return flag(KEY_DIM_READ, true); }
    public static void setDimReadEnabled(boolean v) { setFlag(KEY_DIM_READ, v); }

    /** Show NSFW images and videos in r/all without the tap-to-view cover. Off by default; spoilers stay covered. */
    public static boolean isShowNsfwMediaEnabled() { return flag(KEY_SHOW_NSFW_MEDIA, false); }
    public static void setShowNsfwMediaEnabled(boolean v) { setFlag(KEY_SHOW_NSFW_MEDIA, v); }

    /** Leave posts already opened out of r/all listings when they load. */
    public static boolean isHideReadEnabled() { return flag(KEY_HIDE_READ, false); }
    public static void setHideReadEnabled(boolean v) { setFlag(KEY_HIDE_READ, v); }

    /** Floating button in r/all comments that jumps between top-level comments. */
    public static boolean isCommentNavEnabled() { return flag(KEY_COMMENT_NAV, true); }
    public static void setCommentNavEnabled(boolean v) { setFlag(KEY_COMMENT_NAV, v); }

    /** Sound in r/all videos. Off by default; the player's speaker button changes it for every video. */
    static final String KEY_VIDEO_SOUND = "rall_video_sound";
    public static boolean isVideoSoundEnabled() { return flag(KEY_VIDEO_SOUND, false); }
    public static void setVideoSoundEnabled(boolean v) { setFlag(KEY_VIDEO_SOUND, v); }

    /** On: the speaker button changes sound for every video. Off: only for the video it's pressed in. */
    static final String KEY_VIDEO_SOUND_STICKY = "rall_video_sound_sticky";
    public static boolean isVideoSoundStickyEnabled() { return flag(KEY_VIDEO_SOUND_STICKY, true); }
    public static void setVideoSoundStickyEnabled(boolean v) { setFlag(KEY_VIDEO_SOUND_STICKY, v); }

    /** Opening a post's image, GIF, gallery or video from the feed marks the post read. */
    static final String KEY_MARK_READ_ON_MEDIA = "rall_mark_read_on_media";
    public static boolean isMarkReadOnMediaEnabled() { return flag(KEY_MARK_READ_ON_MEDIA, true); }
    public static void setMarkReadOnMediaEnabled(boolean v) { setFlag(KEY_MARK_READ_ON_MEDIA, v); }

    private static volatile ReadPostStore readPosts;

    public static ReadPostStore readPosts() {
        ReadPostStore s = readPosts;
        if (s == null) {
            synchronized (RAllFeedHelper.class) {
                if (readPosts == null) {
                    SharedPreferences sp = navPrefs();
                    readPosts = ReadPostStore.parse(sp == null ? null : sp.getString(KEY_READ_IDS, ""),
                        ReadPostStore.DEFAULT_LIMIT);
                }
                s = readPosts;
            }
        }
        return s;
    }

    public static void markRead(String postId) {
        ReadPostStore s = readPosts();
        if (s.add(postId)) {
            SharedPreferences sp = navPrefs();
            if (sp != null) sp.edit().putString(KEY_READ_IDS, s.serialize()).apply();
        }
    }

    public static void clearReadPosts() {
        readPosts().clear();
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().remove(KEY_READ_IDS).apply();
    }

    private static boolean flag(String key, boolean def) {
        SharedPreferences sp = navPrefs();
        return sp == null ? def : sp.getBoolean(key, def);
    }

    private static void setFlag(String key, boolean value) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(key, value).apply();
    }

    /** Show images / GIFs embedded in comments and text posts instead of bare links. */
    private static final String KEY_SIDEBAR_ROW = "rall_sidebar_row";
    public static boolean isSidebarRowEnabled() { return flag(KEY_SIDEBAR_ROW, true); }
    public static void setSidebarRowEnabled(boolean v) { setFlag(KEY_SIDEBAR_ROW, v); }

    public static boolean isInlineMediaEnabled() { return flag(KEY_INLINE_MEDIA, true); }
    public static void setInlineMediaEnabled(boolean v) { setFlag(KEY_INLINE_MEDIA, v); }

    /** Per-source checkboxes under "Show media in comments and text posts"; unchecked sources stay links. */
    public static boolean isMediaRedditEnabled() { return flag(KEY_MEDIA_REDDIT, true); }
    public static void setMediaRedditEnabled(boolean v) { setFlag(KEY_MEDIA_REDDIT, v); }
    public static boolean isMediaOtherEnabled() { return flag(KEY_MEDIA_OTHER, true); }
    public static void setMediaOtherEnabled(boolean v) { setFlag(KEY_MEDIA_OTHER, v); }
    public static boolean isMediaYoutubeEnabled() { return flag(KEY_MEDIA_YOUTUBE, true); }
    public static void setMediaYoutubeEnabled(boolean v) { setFlag(KEY_MEDIA_YOUTUBE, v); }
    public static boolean isMediaInstagramEnabled() { return flag(KEY_MEDIA_INSTAGRAM, true); }
    public static void setMediaInstagramEnabled(boolean v) { setFlag(KEY_MEDIA_INSTAGRAM, v); }

    /** The inline media to show for a comment or text post under the current settings (empty when off). */
    public static java.util.List<RAllMediaLinks.Media> visibleMedia(java.util.List<RAllMediaLinks.Media> media) {
        if (media == null || media.isEmpty() || !isInlineMediaEnabled()) return java.util.Collections.emptyList();
        java.util.Set<String> enabled = new java.util.HashSet<>();
        if (isMediaRedditEnabled()) enabled.add(RAllMediaLinks.SOURCE_REDDIT);
        if (isMediaOtherEnabled()) enabled.add(RAllMediaLinks.SOURCE_OTHER);
        if (isMediaYoutubeEnabled()) enabled.add(RAllMediaLinks.SOURCE_YOUTUBE);
        if (isMediaInstagramEnabled()) enabled.add(RAllMediaLinks.SOURCE_INSTAGRAM);
        return RAllMediaLinks.filterBySource(media, enabled);
    }

    /** Animate GIFs in r/all without a tap. Off by default (autoplay stays opt-in). */
    public static boolean isGifAutoplayEnabled() { return flag(KEY_GIF_AUTOPLAY, false); }
    public static void setGifAutoplayEnabled(boolean v) { setFlag(KEY_GIF_AUTOPLAY, v); }

    /** Dismiss "Back to where you were" / "Forward to r/all" once you start scrolling again. */
    public static boolean isHideForwardOnScrollEnabled() { return flag(KEY_HIDE_FORWARD_ON_SCROLL, true); }
    public static void setHideForwardOnScrollEnabled(boolean v) { setFlag(KEY_HIDE_FORWARD_ON_SCROLL, v); }

    public static int getForwardHideScrollDp() {
        SharedPreferences sp = navPrefs();
        return sp == null ? 800 : sp.getInt(KEY_FORWARD_HIDE_SCROLL_DP, 800);
    }

    public static void setForwardHideScrollDp(int dp) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putInt(KEY_FORWARD_HIDE_SCROLL_DP, dp).apply();
    }

    public static String forwardHideScrollLabel(int dp) {
        for (int i = 0; i < FORWARD_HIDE_SCROLL_CHOICES_DP.length; i++) {
            if (FORWARD_HIDE_SCROLL_CHOICES_DP[i] == dp) return FORWARD_HIDE_SCROLL_LABELS[i];
        }
        return dp + " dp";
    }

    /** Offer the "Forward to r/all" bar on Reddit's main screen after leaving r/all. */
    public static boolean isForwardBarEnabled() { return flag(KEY_FORWARD_BAR, true); }
    public static void setForwardBarEnabled(boolean v) { setFlag(KEY_FORWARD_BAR, v); }

    /** Open u/ profiles inside r/all (their posts) instead of handing off to Reddit. */
    public static boolean isProfilesInsideEnabled() { return flag(KEY_PROFILES_INSIDE, true); }
    public static void setProfilesInsideEnabled(boolean v) { setFlag(KEY_PROFILES_INSIDE, v); }

    /**
     * Hooked before HomePagerScreenPresenter.n(List) returns its tab UI models. In separate-tab mode, inserts an
     * "r/all" tab (a copy of the Popular tab model with id {@link #RALL_TAB_ID}) right after Popular.
     */
    @SuppressWarnings("unchecked")
    public static void augmentTabs(Object tabs) {
        if (!(tabs instanceof java.util.List) || !isSeparateTabEnabled()) return;
        try {
            java.util.List<Object> list = (java.util.List<Object>) tabs;
            int popularIndex = -1;
            for (int i = 0; i < list.size(); i++) {
                String id = tabId(list.get(i));
                if (RALL_TAB_ID.equals(id)) return;
                if (POPULAR_TAB_ID.equals(id)) popularIndex = i;
            }
            if (popularIndex < 0) return;
            Object popular = list.get(popularIndex);
            Class<?> cls = popular.getClass();
            java.lang.reflect.Constructor<?> ctor = null;
            for (java.lang.reflect.Constructor<?> c : cls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 5 && p[0] == String.class && p[1] == String.class && p[2] == boolean.class) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) return;
            ctor.setAccessible(true);
            Object rall = ctor.newInstance(RALL_TAB_ID, R_ALL_LABEL, false, readField(popular, "d"), readField(popular, "e"));
            list.add(popularIndex + 1, rall);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static Object readField(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    public static void setReturnToRAllEnabled(boolean enabled) {
        SharedPreferences sp = navPrefs();
        if (sp != null) sp.edit().putBoolean(KEY_RETURN_TO_RALL, enabled).apply();
        if (!enabled) pendingReturnSinceMs = 0L;
    }

    // endregion

    // region Hooks

    /** Backwards-compatible entry point (older patch builds pass only the selected tab). */
    public static boolean maybeOpenTrueRAll(Object selectedTabUiModel) {
        return maybeOpenTrueRAll(null, null, selectedTabUiModel);
    }

    /**
     * Hooked at the start of HomePagerScreenPresenter's tab-selected callback. When the user selects the
     * r/all tab, launches {@link RAllActivity} from the live foreground Activity and swallows the selection.
     *
     * @return true if the selected tab was r/all and handled.
     */
    public static boolean maybeOpenTrueRAll(Object presenter, Object previousTab, Object selectedTabUiModel) {
        captureHomePager(presenter);
        if (selectedTabUiModel == null) return false;
        if (!isRAllTab(selectedTabUiModel)) {
            String id = tabId(selectedTabUiModel);
            if (id != null) lastNonRAllTabId = id;
            return false;
        }
        String prev = tabId(previousTab);
        if (prev != null && !isRAllTab(previousTab)) lastNonRAllTabId = prev;
        launchRAll(false);
        return true;
    }

    /**
     * Hooked at the start of HomePagerScreen.onAttach. Fires whenever Reddit's Home pager becomes visible again,
     * e.g. after closing a post that was opened from r/all.
     */
    public static void onHomePagerAttached(Object homePagerScreen) {
        if (homePagerScreen != null) homePagerScreenRef = new WeakReference<>(homePagerScreen);
        maybeReopenAfterSessionSwitch();
        long since = pendingReturnSinceMs;
        if (since == 0L) return;
        pendingReturnSinceMs = 0L;
        boolean forced = pendingReturnForced;
        pendingReturnForced = false;
        if (!(forced || isReturnToRAllEnabled()) || System.currentTimeMillis() - since > RETURN_WINDOW_MS) return;
        // Let the pop transition finish before covering Home with r/all again.
        main().postDelayed(() -> launchRAll(true), 150L);
    }

    // endregion

    // region Called from RAllActivity

    /** Called right before RAllActivity opens a post/subreddit in Reddit. */
    static void markOpeningFromRAll() {
        markOpeningFromRAll(false);
    }

    /** @param alwaysReturn come back to r/all afterwards even if "Return to r/all after posts" is off. */
    static void markOpeningFromRAll(boolean alwaysReturn) {
        reopenSinceMs = 0L;
        pendingReturnForced = alwaysReturn;
        pendingReturnSinceMs = alwaysReturn || isReturnToRAllEnabled() ? System.currentTimeMillis() : 0L;
    }

    /** The pending return was asked for regardless of the "Return to r/all after posts" setting. */
    private static volatile boolean pendingReturnForced;

    /** Called when the user leaves r/all on purpose (back / ←): return Home's pager to the previous tab. */
    static void onExplicitExit() {
        reopenSinceMs = 0L;
        pendingReturnSinceMs = 0L;
        forwardSinceMs = System.currentTimeMillis();
        ForwardNavigationHelper.recordPoppedDestination(FORWARD_DESTINATION);
        final String target = lastNonRAllTabId == null ? DEFAULT_TAB_ID : lastNonRAllTabId;
        main().post(() -> selectHomeTab(target));
        main().postDelayed(() -> {
            Activity a = currentActivityRef.get();
            if (a != null && MAIN_ACTIVITY.equals(a.getClass().getName())) updateForwardBar(a);
        }, 300L);
        // Retry once after Home has resumed, in case the pager wasn't attached yet.
        main().postDelayed(() -> selectHomeTab(target), 400L);
    }

    static void markReopenAfterSessionSwitch() {
        reopenSinceMs = System.currentTimeMillis();
    }

    static void cancelReopenAfterSessionSwitch() {
        reopenSinceMs = 0L;
    }

    /**
     * Home came to the front while an Incognito/account switch started from r/all is in progress: bring r/all back.
     * Stays armed for the whole window because Reddit may rebuild Home more than once during the switch;
     * leaving r/all on purpose or opening a post disarms it.
     */
    private static void maybeReopenAfterSessionSwitch() {
        long since = reopenSinceMs;
        if (since == 0L) return;
        if (System.currentTimeMillis() - since > REOPEN_WINDOW_MS) {
            reopenSinceMs = 0L;
            return;
        }
        main().postDelayed(() -> {
            if (reopenSinceMs != 0L) launchRAll(true);
        }, 400L);
    }

    // endregion

    static Context appContext() {
        return appContext;
    }

    /** Opens r/all from the "r/all" row in Reddit's sidebar. */
    static void openFromSidebar() {
        launchRAll(false, 0);
    }

    /** Opens r/all on a random subreddit, from the "r/random" or "r/randnsfw" row in Reddit's sidebar. */
    static void openRandomFromSidebar(boolean nsfw) {
        launchRAll(false, nsfw ? RAllActivity.RANDOM_NSFW : RAllActivity.RANDOM_SAFE);
    }

    private static void launchRAll(boolean returning) {
        launchRAll(returning, 0);
    }

    /** @param random 0, {@link RAllActivity#RANDOM_SAFE} or {@link RAllActivity#RANDOM_NSFW}. */
    private static void launchRAll(boolean returning, int random) {
        long now = System.currentTimeMillis();
        if (now - lastLaunchMs < 600L) return;
        lastLaunchMs = now;
        clearForward();
        // Make sure opening r/all (which stops Reddit's own screens) can't auto-exit an Incognito session.
        IncognitoQuickToggleHelper.syncPersistenceWithLiveSession();
        try {
            Activity activity = currentActivityRef.get();
            Intent intent;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                intent = new Intent(activity, RAllActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(RAllActivity.EXTRA_RETURNING, returning);
                if (random != 0) intent.putExtra(RAllActivity.EXTRA_RANDOM, random);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                return;
            }
            Context ctx = appContext;
            if (ctx != null) {
                intent = new Intent(ctx, RAllActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(RAllActivity.EXTRA_RETURNING, returning);
                if (random != 0) intent.putExtra(RAllActivity.EXTRA_RANDOM, random);
                ctx.startActivity(intent);
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    // region Forward bar

    static boolean isForwardAvailable() {
        if (!isForwardBarEnabled()) return false;
        long since = forwardSinceMs;
        return since != 0L && System.currentTimeMillis() - since <= FORWARD_WINDOW_MS;
    }

    private static void clearForward() {
        forwardSinceMs = 0L;
        if (FORWARD_DESTINATION.equals(peekForward())) ForwardNavigationHelper.popForwardDestination();
        Activity a = currentActivityRef.get();
        if (a != null) main().post(() -> removeForwardBar(a));
    }

    private static String peekForward() {
        String top = ForwardNavigationHelper.popForwardDestination();
        if (top != null) ForwardNavigationHelper.recordPoppedDestination(top);
        return top;
    }

    /**
     * Called when a bottom bar tab is tapped. The bar only belongs on Home: other tabs, and the avatar tab's
     * account sheet, would be covered by it. It comes back when Home is tapped again, if it's still available.
     * Refresh and Incognito (Reddit's Answers and Games tabs) keep the user on Home, so they leave it alone.
     */
    static void onBottomTabClicked(String tabName) {
        Activity a = currentActivityRef.get();
        if (a == null || !MAIN_ACTIVITY.equals(a.getClass().getName())) return;
        if ("Home".equals(tabName)) {
            main().post(() -> updateForwardBar(a));
        } else if (!"Answers".equals(tabName) && !"Games".equals(tabName)) {
            removeForwardBar(a);
        }
    }

    /** Shows or hides the floating "Forward to r/all" bar on Reddit's main screen. */
    private static void updateForwardBar(Activity activity) {
        if (!isForwardAvailable()) {
            removeForwardBar(activity);
            return;
        }
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor.findViewWithTag(FORWARD_BAR_TAG) != null) return;
            View bar = buildForwardBar(activity);
            decor.addView(bar);
            if (isHideForwardOnScrollEnabled()) watchForScroll(activity, bar);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static void removeForwardBar(Activity activity) {
        unwatchScroll(activity);
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            View bar = decor.findViewWithTag(FORWARD_BAR_TAG);
            if (bar != null) decor.removeView(bar);
        } catch (Throwable ignored) {
        }
    }

    private static void dismissForward(Activity activity) {
        forwardSinceMs = 0L;
        if (FORWARD_DESTINATION.equals(peekForward())) ForwardNavigationHelper.popForwardDestination();
        removeForwardBar(activity);
    }

    private static Window.Callback scrollWatcher;
    private static Window.Callback watchedOriginal;

    /**
     * Wraps the main window's callback to notice the user scrolling Reddit's feed (drags that don't start on the
     * bar, added up across gestures) and dismiss the bar after the set distance. Taps pass through untouched; the original callback is
     * restored as soon as the bar goes away.
     */
    private static void watchForScroll(Activity activity, View bar) {
        try {
            Window w = activity.getWindow();
            Window.Callback original = w.getCallback();
            if (original == null || original == scrollWatcher) return;
            final float threshold = getForwardHideScrollDp() * activity.getResources().getDisplayMetrics().density;
            // [0] last x (NaN = not tracking), [1] last y, [2] distance dragged since the bar appeared.
            final float[] down = {Float.NaN, 0f, 0f};
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                (p, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && args != null
                        && args.length == 1 && args[0] instanceof MotionEvent) {
                        MotionEvent e = (MotionEvent) args[0];
                        int action = e.getActionMasked();
                        if (action == MotionEvent.ACTION_DOWN) {
                            if (isOnView(bar, e)) {
                                down[0] = Float.NaN;
                            } else {
                                down[0] = e.getRawX();
                                down[1] = e.getRawY();
                            }
                        } else if (action == MotionEvent.ACTION_MOVE && !Float.isNaN(down[0])) {
                            down[2] += (float) Math.hypot(e.getRawX() - down[0], e.getRawY() - down[1]);
                            down[0] = e.getRawX();
                            down[1] = e.getRawY();
                            if (down[2] >= threshold) {
                                down[0] = Float.NaN;
                                main().post(() -> dismissForward(activity));
                            }
                        }
                    }
                    try {
                        return method.invoke(original, args);
                    } catch (java.lang.reflect.InvocationTargetException ite) {
                        throw ite.getCause();
                    }
                });
            watchedOriginal = original;
            scrollWatcher = proxy;
            w.setCallback(proxy);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static void unwatchScroll(Activity activity) {
        try {
            Window w = activity.getWindow();
            if (scrollWatcher != null && w.getCallback() == scrollWatcher && watchedOriginal != null) {
                w.setCallback(watchedOriginal);
            }
        } catch (Throwable ignored) {
        }
        scrollWatcher = null;
        watchedOriginal = null;
    }

    private static boolean isOnView(View v, MotionEvent e) {
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        float x = e.getRawX();
        float y = e.getRawY();
        return x >= loc[0] && x <= loc[0] + v.getWidth() && y >= loc[1] && y <= loc[1] + v.getHeight();
    }

    private static View buildForwardBar(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        java.util.function.IntUnaryOperator dp = v -> Math.round(v * density);

        LinearLayout pill = new LinearLayout(activity);
        pill.setTag(FORWARD_BAR_TAG);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp.applyAsInt(16), dp.applyAsInt(6), dp.applyAsInt(6), dp.applyAsInt(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FF4500"));
        bg.setCornerRadius(dp.applyAsInt(24));
        pill.setBackground(bg);
        pill.setElevation(dp.applyAsInt(8));

        TextView label = new TextView(activity);
        label.setText("Forward to r/all  ›");
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        pill.addView(label);

        TextView close = new TextView(activity);
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        close.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp.applyAsInt(32), dp.applyAsInt(32));
        closeLp.leftMargin = dp.applyAsInt(6);
        pill.addView(close, closeLp);

        pill.setOnClickListener(v -> launchRAll(true));
        label.setOnClickListener(v -> launchRAll(true));
        close.setOnClickListener(v -> dismissForward(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = dp.applyAsInt(80);
        pill.setLayoutParams(lp);
        // Sit above the navigation bar and Reddit's bottom tabs.
        pill.setOnApplyWindowInsetsListener((v, insets) -> {
            int navBottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams();
            int want = navBottom + Math.round(72 * density);
            if (p.bottomMargin != want) {
                p.bottomMargin = want;
                v.setLayoutParams(p);
            }
            return insets;
        });
        return pill;
    }

    // endregion

    private static void captureHomePager(Object presenter) {
        if (presenter == null) return;
        try {
            Field f = presenter.getClass().getDeclaredField(PRESENTER_VIEW_FIELD);
            f.setAccessible(true);
            Object view = f.get(presenter);
            if (view != null) homePagerScreenRef = new WeakReference<>(view);
        } catch (Throwable ignored) {
        }
    }

    private static void selectHomeTab(String tabId) {
        Object screen = homePagerScreenRef.get();
        if (screen == null || tabId == null) return;
        try {
            Method m = findMethod(screen.getClass(), selectTabMethodName(), String.class);
            if (m != null) m.invoke(screen, tabId);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllFeedHelper", t);
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    static boolean isRAllTab(Object tabUiModel) {
        if (tabUiModel == null) return false;
        String id = tabId(tabUiModel);
        if (isSeparateTabEnabled()) return RALL_TAB_ID.equals(id);
        if (POPULAR_TAB_ID.equals(id)) return true;
        String repr = String.valueOf(tabUiModel);
        return repr.contains(R_ALL_LABEL) || repr.contains("PopularTab");
    }

    static String tabId(Object tabUiModel) {
        if (tabUiModel == null) return null;
        try {
            Field f = tabUiModel.getClass().getDeclaredField(TAB_ID_FIELD);
            f.setAccessible(true);
            Object v = f.get(tabUiModel);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
