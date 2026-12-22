/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;

import java.lang.reflect.Method;

/**
 * Puts every redditpatch toggle on a "redditpatch" page inside the Morphe settings screen
 * (Reddit Settings → Morphe), so all patch settings live in one place.
 *
 * Morphe shows its settings as a dialog (RedditActivityHook.MorpheSettingsDialog) whose child
 * RedditPreferenceFragment builds the list; older builds used WebBrowserActivity with
 * initial_url "Morphe". Fragment lifecycle callbacks catch that fragment however the screen is opened
 * and add the page at runtime, so it works whichever patch bundle is applied first. Without the Morphe
 * bundle, {@link #openSettings} falls back to redditpatch's standalone {@link MorpheSettingsActivity}.
 */
public final class MorpheSettingsBridge {
    static final String PAGE_KEY = "redditpatch_settings_page";
    static final String EXTRA_OPEN_PAGE = "redditpatch_open_settings_page";
    private static final String WEB_BROWSER_ACTIVITY = "com.reddit.webembed.browser.WebBrowserActivity";
    private static final String EXTRA_INITIAL_URL = "com.reddit.extra.initial_url";
    private static final String MORPHE_SETTINGS_URL = "Morphe";
    private static final String MORPHE_HOOK_CLASS = "app.morphe.extension.reddit.settings.RedditActivityHook";
    private static final String MORPHE_FRAGMENT_CLASS =
        "app.morphe.extension.reddit.settings.preference.RedditPreferenceFragment";
    private static final String MORPHE_STYLE_CLASS =
        "app.morphe.extension.reddit.settings.preference.RedditSettingsStyle";

    private static volatile boolean registered;
    /** Set by {@link #openSettings}: jump straight to the redditpatch page once Morphe's list is shown. */
    private static volatile boolean openPageRequested;
    private static Handler handler;

    private MorpheSettingsBridge() {}

    private static Handler main() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        return handler;
    }

    public static void init(Context context) {
        if (registered || context == null) return;
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        registered = true;
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (isMorpheSettingsActivity(activity)) inject(activity, 0);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
                try {
                    a.getFragmentManager().registerFragmentLifecycleCallbacks(FRAGMENT_CALLBACKS, true);
                } catch (Throwable t) {
                    CrashLogHelper.logException("MorpheSettingsBridge", t);
                }
            }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    @SuppressWarnings("deprecation")
    private static final android.app.FragmentManager.FragmentLifecycleCallbacks FRAGMENT_CALLBACKS =
        new android.app.FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentStarted(android.app.FragmentManager fm, Fragment f) {
                if (f instanceof PreferenceFragment && MORPHE_FRAGMENT_CLASS.equals(f.getClass().getName())) {
                    injectInto(f.getActivity(), (PreferenceFragment) f, 0);
                }
            }
        };

    static boolean isMorpheBundlePresent(Context context) {
        try {
            Class.forName(MORPHE_HOOK_CLASS, false, context.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Opens the redditpatch settings page: inside Morphe settings when available, else the standalone screen. */
    public static void openSettings(Activity from) {
        try {
            if (isMorpheBundlePresent(from)) {
                openPageRequested = true;
                Class<?> hook = Class.forName(MORPHE_HOOK_CLASS, true, from.getClassLoader());
                hook.getMethod("openSettings", Activity.class).invoke(null, from);
                return;
            }
        } catch (Throwable t) {
            openPageRequested = false;
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
        from.startActivity(new Intent(from, MorpheSettingsActivity.class));
    }

    private static boolean isMorpheSettingsActivity(Activity activity) {
        try {
            Intent intent = activity.getIntent();
            return WEB_BROWSER_ACTIVITY.equals(activity.getClass().getName()) && intent != null
                && MORPHE_SETTINGS_URL.equals(intent.getStringExtra(EXTRA_INITIAL_URL));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Legacy route: Morphe settings hosted by WebBrowserActivity. */
    private static void inject(Activity activity, int attempt) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            for (Fragment f : activity.getFragmentManager().getFragments()) {
                if (f instanceof PreferenceFragment) {
                    Intent intent = activity.getIntent();
                    if (intent.getBooleanExtra(EXTRA_OPEN_PAGE, false)) {
                        intent.removeExtra(EXTRA_OPEN_PAGE);
                        openPageRequested = true;
                    }
                    injectInto(activity, (PreferenceFragment) f, 0);
                    return;
                }
            }
            if (attempt < 10) main().postDelayed(() -> inject(activity, attempt + 1), 100L);
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static void injectInto(Activity activity, PreferenceFragment fragment, int attempt) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !fragment.isAdded()) return;
        try {
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) {
                if (attempt < 10) main().postDelayed(() -> injectInto(activity, fragment, attempt + 1), 100L);
                return;
            }
            PreferenceScreen page = (PreferenceScreen) root.findPreference(PAGE_KEY);
            if (page == null) {
                page = buildPage(activity, fragment, root);
            } else {
                refreshPage(page);
            }
            if (openPageRequested) {
                openPageRequested = false;
                final PreferenceScreen target = page;
                main().postDelayed(() -> openPage(fragment, target, 0), 200L);
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static PreferenceScreen buildPage(Activity ctx, PreferenceFragment fragment, PreferenceScreen root) {
        PreferenceScreen page = fragment.getPreferenceManager().createPreferenceScreen(ctx);
        page.setKey(PAGE_KEY);
        page.setTitle("redditpatch");
        page.setSummary("Home tabs, r/all, Incognito, RIF toolbar, feed & crash logs");
        root.addPreference(page);

        if (MorpheDefaults.isMorpheInstalled()) {
            PreferenceCategory home = category(ctx, page, "Home");
            sw(ctx, home, "morphe_home_feed_tabs", "Home feed tabs",
                "Show the Home feed tabs. The same switch as Morphe settings → Feed → Home tabs. "
                    + "Has no effect while Disable modern home UI is on. Restart Reddit to apply",
                MorpheDefaults.isHomeFeedTabsEnabled(ctx),
                enabled -> MorpheDefaults.setHomeFeedTabsEnabled(ctx, enabled));
            Preference apply = new Preference(ctx);
            apply.setKey("redditpatch_morphe_apply_recommended");
            apply.setPersistent(false);
            apply.setTitle("Apply recommended Morphe settings");
            apply.setSummary("Home feed tabs, RIF bottom toolbar, bar of Home, Refresh, Incognito, Profile kept visible "
                + "while scrolling, no auto-refresh or refresh on back, Reddit Pro, Games and Resources hidden from the "
                + "sidebar and Recently visited shown. Overrides your changes, then offers to restart Reddit");
            apply.setOnPreferenceClickListener(p -> {
                MorpheDefaults.applyRecommended(ctx);
                refreshPage(page);
                new AlertDialog.Builder(ctx)
                    .setTitle("Recommended settings applied")
                    .setMessage("Restart Reddit now so they take effect?")
                    .setPositiveButton("Restart", (d, w) -> MorpheDefaults.restartApp(ctx))
                    .setNegativeButton("Later", null)
                    .show();
                return true;
            });
            home.addPreference(apply);
        }

        PreferenceCategory rall = category(ctx, page, "r/all");
        sw(ctx, rall, "rall_separate_tab", "Bring back Popular",
            "Keep the Popular tab and add r/all as its own tab (experimental). Restart Reddit to apply.",
            RAllFeedHelper.isSeparateTabEnabled(), RAllFeedHelper::setSeparateTabEnabled);
        sw(ctx, rall, "rall_sidebar_row", "r/all in the sidebar",
            "An r/all row at the top of Reddit's sidebar. Reopen the sidebar to apply",
            RAllFeedHelper.isSidebarRowEnabled(), RAllFeedHelper::setSidebarRowEnabled);
        sw(ctx, rall, "rall_sidebar_random", "r/random in the sidebar",
            "An r/random row under r/all in Reddit's sidebar that opens a random subreddit, and an r/randnsfw "
                + "row when Allow Random NSFW is on. Reopen the sidebar to apply",
            RAllFeedHelper.isSidebarRandomEnabled(), RAllFeedHelper::setSidebarRandomEnabled);
        sw(ctx, rall, "rall_share_recent_visits", "Add r/all visits to Recently visited",
            "Subreddits you open in r/all join the Recently visited list in Reddit's sidebar. Never in Incognito",
            RAllFeedHelper.isShareRecentEnabled(), RAllFeedHelper::setShareRecentEnabled);
        ListPreference randomSource = new ListPreference(ctx);
        randomSource.setKey("redditpatch_rall_random_source");
        randomSource.setPersistent(false);
        randomSource.setTitle("Random subreddit source");
        randomSource.setDialogTitle("Random subreddit source");
        String[] sourceLabels = {RANDOM_SOURCE_REDDIT_RAND, RANDOM_SOURCE_REDDIT_SEARCH};
        String[] sourceKeys = {RAllRandom.SOURCE_REDDIT_RAND, RAllRandom.SOURCE_REDDIT_SEARCH};
        randomSource.setEntries(sourceLabels);
        randomSource.setEntryValues(sourceKeys);
        rall.addPreference(randomSource);
        randomSource.setValue(RAllFeedHelper.getRandomSource());
        randomSource.setSummary(randomSourceLabel(RAllFeedHelper.getRandomSource()));
        randomSource.setOnPreferenceChangeListener((p, value) -> {
            RAllFeedHelper.setRandomSource(String.valueOf(value));
            p.setSummary(randomSourceLabel(RAllFeedHelper.getRandomSource()));
            return true;
        });
        sw(ctx, rall, "rall_random_nsfw", "Allow Random NSFW",
            "Show Random NSFW in r/all's Go to box and the sidebar, and follow r/randnsfw links. NSFW picks open "
                + "in Reddit; Back returns to r/all",
            RAllFeedHelper.isRandomNsfwEnabled(), RAllFeedHelper::setRandomNsfwEnabled);
        sw(ctx, rall, "rall_open_inside", "Open posts inside r/all",
            "Comments, videos, images and voting without leaving r/all",
            RAllFeedHelper.isOpenPostsInsideEnabled(), RAllFeedHelper::setOpenPostsInsideEnabled);
        sw(ctx, rall, "rall_return", "Return to r/all after posts",
            "After closing a post opened in Reddit, go back to r/all",
            RAllFeedHelper.isReturnToRAllEnabled(), RAllFeedHelper::setReturnToRAllEnabled);
        sw(ctx, rall, "rall_profiles_inside", "Open user profiles inside r/all",
            "Tap u/name to see their posts without leaving r/all",
            RAllFeedHelper.isProfilesInsideEnabled(), RAllFeedHelper::setProfilesInsideEnabled);
        Preference media = new Preference(ctx);
        media.setKey("redditpatch_rall_media_sources");
        media.setPersistent(false);
        media.setTitle(MediaSourcesEditor.TITLE);
        media.setSummary(MediaSourcesEditor.summary());
        media.setOnPreferenceClickListener(p -> {
            MediaSourcesEditor.show(ctx, () -> p.setSummary(MediaSourcesEditor.summary()));
            return true;
        });
        rall.addPreference(media);
        sw(ctx, rall, "rall_gif_autoplay", "Autoplay GIFs in r/all",
            "Off: GIFs show a still frame until tapped",
            RAllFeedHelper.isGifAutoplayEnabled(), RAllFeedHelper::setGifAutoplayEnabled);
        sw(ctx, rall, "rall_video_sound", "Video sound in r/all",
            "How videos start. Off by default",
            RAllFeedHelper.isVideoSoundEnabled(), RAllFeedHelper::setVideoSoundEnabled);
        sw(ctx, rall, "rall_video_sound_sticky", "Speaker button applies to all videos",
            "On: turning sound on or off in one video keeps it that way for every video, and updates the "
                + "setting above. Off: it only changes the video you're watching",
            RAllFeedHelper.isVideoSoundStickyEnabled(), RAllFeedHelper::setVideoSoundStickyEnabled);
        ListPreference theme = new ListPreference(ctx);
        theme.setKey("redditpatch_rall_theme");
        theme.setPersistent(false);
        theme.setTitle("r/all theme");
        theme.setDialogTitle("r/all theme");
        RAllTheme.Mode[] modes = RAllTheme.Mode.values();
        String[] modeLabels = new String[modes.length];
        String[] modeKeys = new String[modes.length];
        for (int i = 0; i < modes.length; i++) {
            modeLabels[i] = modes[i].label;
            modeKeys[i] = modes[i].key;
        }
        theme.setEntries(modeLabels);
        theme.setEntryValues(modeKeys);
        rall.addPreference(theme);
        theme.setValue(RAllFeedHelper.getRAllThemeMode().key);
        theme.setSummary(RAllFeedHelper.getRAllThemeMode().label);
        theme.setOnPreferenceChangeListener((p, value) -> {
            RAllTheme.Mode mode = RAllTheme.Mode.fromKey(String.valueOf(value));
            RAllFeedHelper.setRAllThemeMode(mode);
            p.setSummary(mode.label);
            return true;
        });
        if (RAllTheme.MorpheTheme.isAvailable()) {
            sw(ctx, rall, "rall_use_morphe_theme", "Use Morphe's theme colors in r/all",
                "Use the background, secondary and accent colors picked in Morphe's Theme settings",
                RAllFeedHelper.isUseMorpheThemeEnabled(), RAllFeedHelper::setUseMorpheThemeEnabled);
        }
        sw(ctx, rall, "rall_forward_bar", "\"Forward to r/all\" bar",
            "After leaving r/all, offer a bar on Reddit's home screen to jump back",
            RAllFeedHelper.isForwardBarEnabled(), RAllFeedHelper::setForwardBarEnabled);
        sw(ctx, rall, "rall_hide_forward_on_scroll", "Hide forward buttons when scrolling",
            "\"Back to where you were\" and \"Forward to r/all\" go away once you scroll",
            RAllFeedHelper.isHideForwardOnScrollEnabled(), RAllFeedHelper::setHideForwardOnScrollEnabled);
        ListPreference distance = new ListPreference(ctx);
        distance.setKey("redditpatch_rall_forward_hide_distance");
        distance.setPersistent(false);
        distance.setTitle("Scroll distance before they hide");
        distance.setDialogTitle("Hide forward buttons after scrolling");
        String[] values = new String[RAllFeedHelper.FORWARD_HIDE_SCROLL_CHOICES_DP.length];
        for (int i = 0; i < values.length; i++) values[i] = String.valueOf(RAllFeedHelper.FORWARD_HIDE_SCROLL_CHOICES_DP[i]);
        distance.setEntries(RAllFeedHelper.FORWARD_HIDE_SCROLL_LABELS);
        distance.setEntryValues(values);
        rall.addPreference(distance);
        distance.setValue(String.valueOf(RAllFeedHelper.getForwardHideScrollDp()));
        distance.setSummary(RAllFeedHelper.forwardHideScrollLabel(RAllFeedHelper.getForwardHideScrollDp()));
        distance.setOnPreferenceChangeListener((p, value) -> {
            int dp = Integer.parseInt(String.valueOf(value));
            RAllFeedHelper.setForwardHideScrollDp(dp);
            p.setSummary(RAllFeedHelper.forwardHideScrollLabel(dp));
            return true;
        });

        sw(ctx, rall, "rall_subreddit_filter", "Filter subreddits in r/all",
            "Hide posts from the subreddits below in r/all and multi-subreddit feeds opened from it",
            RAllFeedHelper.isSubredditFilterEnabled(), RAllFeedHelper::setSubredditFilterEnabled);
        sw(ctx, rall, "main_feed_subreddit_filter", "Filter subreddits in Home and Popular",
            "Hide posts from the subreddits below in Reddit's own feeds too",
            RAllFeedHelper.isMainFeedSubredditFilterEnabled(), RAllFeedHelper::setMainFeedSubredditFilterEnabled);
        Preference filterList = new Preference(ctx);
        filterList.setKey("redditpatch_rall_subreddit_filter_list");
        filterList.setPersistent(false);
        filterList.setTitle("Filtered subreddits");
        filterList.setSummary(SubredditFilterEditor.summary());
        filterList.setOnPreferenceClickListener(p -> {
            SubredditFilterEditor.show(ctx, () -> p.setSummary(SubredditFilterEditor.summary()));
            return true;
        });
        rall.addPreference(filterList);
        sw(ctx, rall, "rall_keyword_filter", "Filter keywords in r/all",
            "Hide r/all posts with the words below in the title or text",
            RAllFeedHelper.isKeywordFilterEnabled(), RAllFeedHelper::setKeywordFilterEnabled);
        Preference keywordList = new Preference(ctx);
        keywordList.setKey("redditpatch_rall_keyword_filter_list");
        keywordList.setPersistent(false);
        keywordList.setTitle("Filtered keywords");
        keywordList.setSummary(KeywordFilterEditor.summary());
        keywordList.setOnPreferenceClickListener(p -> {
            KeywordFilterEditor.show(ctx, () -> p.setSummary(KeywordFilterEditor.summary()));
            return true;
        });
        rall.addPreference(keywordList);
        if (MorpheDefaults.isMorpheInstalled()) {
            sw(ctx, rall, "rall_use_morphe_filters", "Use Morphe's filters in r/all",
                "Also hide r/all posts that match Morphe's Keyword, Subreddit and Flair filters ("
                    + RAllFeedHelper.morpheFilterCount() + " rules now)",
                RAllFeedHelper.isUseMorpheFiltersEnabled(), RAllFeedHelper::setUseMorpheFiltersEnabled);
        }
        sw(ctx, rall, "rall_show_nsfw_media", "Show NSFW media uncovered",
            "Show NSFW images and videos in r/all without the tap-to-view cover. Posts keep their NSFW tag and "
                + "spoilers stay covered. Reddit still decides whether NSFW posts appear in r/all at all",
            RAllFeedHelper.isShowNsfwMediaEnabled(), RAllFeedHelper::setShowNsfwMediaEnabled);
        sw(ctx, rall, "rall_dim_read", "Dim read posts",
            "Grey out titles of posts you've already opened in r/all",
            RAllFeedHelper.isDimReadEnabled(), RAllFeedHelper::setDimReadEnabled);
        sw(ctx, rall, "rall_hide_read", "Hide read posts",
            "Leave posts you've already opened out of r/all when it loads",
            RAllFeedHelper.isHideReadEnabled(), RAllFeedHelper::setHideReadEnabled);
        sw(ctx, rall, "rall_mark_read_on_media", "Mark read when opening media",
            "Opening a post's image, GIF, gallery or video counts as reading it",
            RAllFeedHelper.isMarkReadOnMediaEnabled(), RAllFeedHelper::setMarkReadOnMediaEnabled);
        sw(ctx, rall, "rall_comment_nav", "Next-comment button",
            "Button in r/all comments: tap for the next top-level comment, long-press for the previous",
            RAllFeedHelper.isCommentNavEnabled(), RAllFeedHelper::setCommentNavEnabled);
        Preference clearRead = new Preference(ctx);
        clearRead.setKey("redditpatch_rall_clear_read");
        clearRead.setPersistent(false);
        clearRead.setTitle("Clear read history");
        clearRead.setSummary("Forget which r/all posts you've opened (kept only on this device)");
        clearRead.setOnPreferenceClickListener(p -> {
            RAllFeedHelper.clearReadPosts();
            android.widget.Toast.makeText(ctx, "Read history cleared", android.widget.Toast.LENGTH_SHORT).show();
            return true;
        });
        rall.addPreference(clearRead);

        PreferenceCategory privacy = category(ctx, page, "Privacy");
        sw(ctx, privacy, "persistent_incognito", "Persistent Anonymous (Incognito) browsing",
            "Stay in Incognito until you turn it off yourself",
            RedditPatchSettings.isPersistentIncognitoEnabled(), RedditPatchSettings::setPersistentIncognitoEnabled);
        sw(ctx, privacy, "sanitize_share_links", "Sanitize share links",
            "Strip tracking parameters from shared links",
            RedditPatchSettings.isSanitizeShareLinksEnabled(), RedditPatchSettings::setSanitizeShareLinksEnabled);

        PreferenceCategory layout = category(ctx, page, "Layout");
        sw(ctx, layout, "rif_bottom_toolbar", "RIF bottom toolbar",
            "Refresh & Incognito tabs in the bottom bar",
            RedditPatchSettings.isRifBottomToolbarEnabled(), RedditPatchSettings::setRifBottomToolbarEnabled);
        sw(ctx, layout, "hide_drawer_clutter", "Hide drawer clutter",
            "Hide Games and Recently Visited in the side drawer",
            RedditPatchSettings.isHideDrawerClutterEnabled(), RedditPatchSettings::setHideDrawerClutterEnabled);
        sw(ctx, layout, "compact_feed", "Classic/Compact feed density", null,
            RedditPatchSettings.isCompactFeedEnabled(), RedditPatchSettings::setCompactFeedEnabled);
        sw(ctx, layout, "disable_autoplay", "Disable video & GIF autoplay", null,
            RedditPatchSettings.isDisableAutoplayEnabled(), RedditPatchSettings::setDisableAutoplayEnabled);

        PreferenceCategory diag = category(ctx, page, "Diagnostics");
        Preference logs = new Preference(ctx);
        logs.setKey("redditpatch_crash_logs");
        logs.setTitle("Crash & exception logs");
        logs.setSummary("View, copy or clear redditpatch logs");
        logs.setOnPreferenceClickListener(p -> {
            CrashLogDialog.show(ctx);
            return true;
        });
        diag.addPreference(logs);

        decorate(fragment, root);
        return page;
    }

    private interface Setter {
        void set(boolean value);
    }

    private static PreferenceCategory category(Context ctx, PreferenceGroup parent, String title) {
        PreferenceCategory c = new PreferenceCategory(ctx);
        c.setTitle(title);
        parent.addPreference(c);
        return c;
    }

    private static void sw(Context ctx, PreferenceGroup parent, String key, String title, String summary,
                           boolean checked, Setter setter) {
        SwitchPreference s = new SwitchPreference(ctx);
        s.setKey("redditpatch_" + key);
        s.setPersistent(false);
        s.setTitle(title);
        if (summary != null) s.setSummary(summary);
        parent.addPreference(s);
        s.setChecked(checked);
        s.setOnPreferenceChangeListener((p, value) -> {
            setter.set(Boolean.TRUE.equals(value));
            return true;
        });
    }

    static final String RANDOM_SOURCE_REDDIT_RAND = "RedditRand (third-party list of all subreddits)";
    static final String RANDOM_SOURCE_REDDIT_SEARCH = "Reddit search (smaller subreddits, Reddit only)";

    static String randomSourceLabel(String source) {
        return RAllRandom.SOURCE_REDDIT_SEARCH.equals(source) ? RANDOM_SOURCE_REDDIT_SEARCH : RANDOM_SOURCE_REDDIT_RAND;
    }

    /** Re-reads values that may have been changed elsewhere (e.g. from the r/all ⋮ menu). */
    private static void refreshPage(PreferenceScreen page) {
        setChecked(page, "morphe_home_feed_tabs", MorpheDefaults.isHomeFeedTabsEnabled(RAllFeedHelper.appContext()));
        setChecked(page, "rall_separate_tab", RAllFeedHelper.isSeparateTabEnabled());
        setChecked(page, "rall_sidebar_row", RAllFeedHelper.isSidebarRowEnabled());
        setChecked(page, "rall_sidebar_random", RAllFeedHelper.isSidebarRandomEnabled());
        setChecked(page, "rall_share_recent_visits", RAllFeedHelper.isShareRecentEnabled());
        setChecked(page, "rall_random_nsfw", RAllFeedHelper.isRandomNsfwEnabled());
        setChecked(page, "rall_open_inside", RAllFeedHelper.isOpenPostsInsideEnabled());
        setChecked(page, "rall_return", RAllFeedHelper.isReturnToRAllEnabled());
        setChecked(page, "rall_profiles_inside", RAllFeedHelper.isProfilesInsideEnabled());
        Preference media = page.findPreference("redditpatch_rall_media_sources");
        if (media != null) media.setSummary(MediaSourcesEditor.summary());
        setChecked(page, "rall_gif_autoplay", RAllFeedHelper.isGifAutoplayEnabled());
        setChecked(page, "rall_video_sound", RAllFeedHelper.isVideoSoundEnabled());
        setChecked(page, "rall_video_sound_sticky", RAllFeedHelper.isVideoSoundStickyEnabled());
        setChecked(page, "rall_mark_read_on_media", RAllFeedHelper.isMarkReadOnMediaEnabled());
        setChecked(page, "rall_forward_bar", RAllFeedHelper.isForwardBarEnabled());
        setChecked(page, "rall_hide_forward_on_scroll", RAllFeedHelper.isHideForwardOnScrollEnabled());
        setChecked(page, "rall_subreddit_filter", RAllFeedHelper.isSubredditFilterEnabled());
        setChecked(page, "main_feed_subreddit_filter", RAllFeedHelper.isMainFeedSubredditFilterEnabled());
        setChecked(page, "rall_show_nsfw_media", RAllFeedHelper.isShowNsfwMediaEnabled());
        setChecked(page, "rall_dim_read", RAllFeedHelper.isDimReadEnabled());
        setChecked(page, "rall_use_morphe_theme", RAllFeedHelper.isUseMorpheThemeEnabled());
        Preference theme = page.findPreference("redditpatch_rall_theme");
        if (theme instanceof ListPreference) {
            ((ListPreference) theme).setValue(RAllFeedHelper.getRAllThemeMode().key);
            theme.setSummary(RAllFeedHelper.getRAllThemeMode().label);
        }
        setChecked(page, "rall_hide_read", RAllFeedHelper.isHideReadEnabled());
        setChecked(page, "rall_comment_nav", RAllFeedHelper.isCommentNavEnabled());
        Preference filterList = page.findPreference("redditpatch_rall_subreddit_filter_list");
        if (filterList != null) filterList.setSummary(SubredditFilterEditor.summary());
        setChecked(page, "rall_keyword_filter", RAllFeedHelper.isKeywordFilterEnabled());
        setChecked(page, "rall_use_morphe_filters", RAllFeedHelper.isUseMorpheFiltersEnabled());
        Preference keywordList = page.findPreference("redditpatch_rall_keyword_filter_list");
        if (keywordList != null) keywordList.setSummary(KeywordFilterEditor.summary());
        setChecked(page, "persistent_incognito", RedditPatchSettings.isPersistentIncognitoEnabled());
        setChecked(page, "rif_bottom_toolbar", RedditPatchSettings.isRifBottomToolbarEnabled());
        setChecked(page, "hide_drawer_clutter", RedditPatchSettings.isHideDrawerClutterEnabled());
    }

    private static void setChecked(PreferenceScreen page, String key, boolean value) {
        Preference p = page.findPreference("redditpatch_" + key);
        if (p instanceof TwoStatePreference) ((TwoStatePreference) p).setChecked(value);
    }

    /** Gives the new sub-page Morphe's toolbar/styling, the same way Morphe decorates its own pages. */
    private static void decorate(PreferenceFragment fragment, PreferenceScreen root) {
        try {
            Class<?> style = Class.forName(MORPHE_STYLE_CLASS, true, fragment.getClass().getClassLoader());
            Object modern = style.getMethod("isModernStyle").invoke(null);
            if (!Boolean.TRUE.equals(modern)) return;
            for (Class<?> c = fragment.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Method m = c.getDeclaredMethod("addSubPageToolbars", PreferenceGroup.class);
                    m.setAccessible(true);
                    m.invoke(fragment, root);
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    /**
     * The page was opened straight from r/all, so Back from it should return to r/all, not to Morphe's settings
     * list. A nested PreferenceScreen shows as a dialog; closing that dialog also closes the settings screen.
     */
    private static void closeWithPage(PreferenceFragment fragment, PreferenceScreen page, int attempt) {
        try {
            android.app.Dialog dialog = page.getDialog();
            if (dialog == null) {
                if (attempt < 10) main().postDelayed(() -> closeWithPage(fragment, page, attempt + 1), 100L);
                return;
            }
            dialog.setOnDismissListener(d -> {
                page.onDismiss(d);
                main().post(() -> closeSettingsHost(fragment));
            });
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    /**
     * Closes the screen that hosts Morphe's settings list: the MorpheSettingsDialog fragment (through its own
     * closeSettings, which also offers a restart when needed), or the legacy WebBrowserActivity.
     */
    private static void closeSettingsHost(PreferenceFragment fragment) {
        try {
            Fragment parent = fragment.getParentFragment();
            if (parent instanceof android.app.DialogFragment) {
                try {
                    java.lang.reflect.Method close = parent.getClass().getDeclaredMethod("closeSettings");
                    close.setAccessible(true);
                    close.invoke(parent);
                } catch (NoSuchMethodException e) {
                    ((android.app.DialogFragment) parent).dismiss();
                }
                return;
            }
            Activity activity = fragment.getActivity();
            if (activity != null && !activity.isFinishing() && isMorpheSettingsActivity(activity)) activity.finish();
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static void openPage(PreferenceFragment fragment, PreferenceScreen page, int attempt) {
        try {
            View view = fragment.getView();
            ListView list = view == null ? null : view.findViewById(android.R.id.list);
            ListAdapter adapter = list == null ? null : list.getAdapter();
            if (adapter == null || adapter.getCount() == 0) {
                if (attempt < 10) main().postDelayed(() -> openPage(fragment, page, attempt + 1), 100L);
                return;
            }
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i) == page) {
                    list.setSelection(i);
                    View child = list.getChildAt(i - list.getFirstVisiblePosition());
                    list.performItemClick(child, i, adapter.getItemId(i));
                    main().postDelayed(() -> closeWithPage(fragment, page, 0), 150L);
                    return;
                }
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }
}
