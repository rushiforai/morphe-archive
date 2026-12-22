package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Metadata and native launch paths for navigation bar tabs, including shortcut tabs that push Reddit screens or open
 * global Search without switching the active bottom bar tab.
 */
public final class DockShortcuts {
    private static final String TAG = "Tweakbox";

    private static final Map<String, TabMeta> TABS = buildTabs();
    private DockShortcuts() {}

    /** Display metadata shared by the settings page and tab model builder. */
    static final class TabMeta {
        final String nativeLabel;
        final String fallbackLabel;
        final String drawable;
        final Shortcut shortcut;

        TabMeta(String nativeLabel, String fallbackLabel, String drawable, Shortcut shortcut) {
            this.nativeLabel = nativeLabel;
            this.fallbackLabel = fallbackLabel;
            this.drawable = drawable;
            this.shortcut = shortcut;
        }
    }

    /** Definition for a custom shortcut tab backed by an IconEnum icon and native screen/search action. */
    static final class Shortcut {
        final String iconEnum;
        final ScreenSpec screen;
        final boolean search;

        Shortcut(String iconEnum, ScreenSpec screen, boolean search) {
            this.iconEnum = iconEnum;
            this.screen = screen;
            this.search = search;
        }
    }

    /** Constructor candidates for a native Reddit BaseScreen shortcut destination. */
    static final class ScreenSpec {
        final String className;
        final Candidate[] candidates;

        ScreenSpec(String className, Candidate... candidates) {
            this.className = className;
            this.candidates = candidates;
        }

        int candidateCount() {
            return candidates.length;
        }
    }

    private enum Candidate {
        NO_ARG,
        BUNDLE,
        POPULAR_ARGS,
        LATEST_ARGS,
        NEWS_BUNDLE,
        EXPLORE_ARGS,
        EXPLORE_BUNDLE
    }

    private static Map<String, TabMeta> buildTabs() {
        Map<String, TabMeta> map = new LinkedHashMap<>();
        // Existing native bottom bar tabs (Chat is built via BottomNavTab.Chat).
        map.put("Home", nativeTab("label_home", "icon_home"));
        map.put("Communities", nativeTab("communities_label", "icon_communities"));
        map.put("Answers", nativeTab("answers_label", "icon_answers"));
        map.put("Games", nativeTab("label_games", "icon_game_controller"));
        map.put("Post", nativeTab("label_post", "icon_add"));
        map.put("Chat", new TabMeta(null, "tweakbox_reddit_dock_chat_label", "icon_chat", null));
        map.put("UnifiedInbox", nativeTab("label_inbox", "icon_notifications"));
        map.put("Profile", nativeTab("label_you", "icon_user"));

        // Expanded shortcut tabs (off by default until turned on by the user).
        map.put("Settings", screenTab("label_settings", "tweakbox_reddit_dock_settings_label",
                "icon_settings", "Settings",
                new ScreenSpec("com.reddit.screen.settings.usersettings.UserSettingsScreen", Candidate.NO_ARG)));
        map.put("Search", new TabMeta("action_search", "tweakbox_reddit_dock_search_label",
                "icon_search", new Shortcut("Search", null, true)));
        map.put("Popular", screenTab("popular_tab", "tweakbox_reddit_dock_popular_label",
                "icon_popular", "Popular",
                new ScreenSpec("com.reddit.feeds.popular.impl.ui.PopularFeedScreen",
                        Candidate.POPULAR_ARGS, Candidate.NO_ARG)));
        map.put("Latest", screenTab("latest_app_bar_title", "tweakbox_reddit_dock_latest_label",
                "icon_new", "New",
                new ScreenSpec("com.reddit.feeds.latest.impl.ui.LatestFeedScreen",
                        Candidate.LATEST_ARGS, Candidate.NO_ARG)));
        map.put("News", screenTab("news_tab", "tweakbox_reddit_dock_news_label",
                "icon_news", "News",
                new ScreenSpec("com.reddit.feeds.news.impl.NewsFeedScreen",
                        Candidate.NEWS_BUNDLE, Candidate.NO_ARG)));
        map.put("Explore", screenTab("explore", "tweakbox_reddit_dock_explore_label",
                "icon_discover", "Discover",
                new ScreenSpec("com.reddit.communitiestab.explore.ExploreFeedScreen",
                        Candidate.EXPLORE_ARGS, Candidate.EXPLORE_BUNDLE, Candidate.NO_ARG)));
        map.put("Saved", screenTab("profile_details_page_saved_tab", "tweakbox_reddit_dock_saved_label",
                "icon_save", "Save",
                new ScreenSpec("com.reddit.profile.savedcontent.impl.ui.screen.SavedContentFeedScreen",
                        Candidate.NO_ARG)));
        map.put("History", screenTab("history_app_bar_title", "tweakbox_reddit_dock_history_label",
                "icon_clock", "Clock",
                new ScreenSpec("com.reddit.feeds.history.impl.screen.HistoryFeedScreen", Candidate.NO_ARG)));
        map.put("Hidden", screenTab("label_hidden", "tweakbox_reddit_dock_hidden_label",
                "icon_hide", "Hide",
                new ScreenSpec("com.reddit.feeds.history.impl.screen.HistoryFeedScreen", Candidate.NO_ARG)));
        map.put("Upvoted", screenTab("label_sort_upvoted_corestack", "tweakbox_reddit_dock_upvoted_label",
                "icon_upvote", "Upvote",
                new ScreenSpec("com.reddit.feeds.history.impl.screen.HistoryFeedScreen", Candidate.NO_ARG)));
        map.put("Downvoted", screenTab("label_sort_downvoted_corestack", "tweakbox_reddit_dock_downvoted_label",
                "icon_downvote", "Downvote",
                new ScreenSpec("com.reddit.feeds.history.impl.screen.HistoryFeedScreen", Candidate.NO_ARG)));
        map.put("CustomFeeds", screenTab(null, "tweakbox_reddit_dock_feeds_label",
                "icon_custom_feed", "CustomFeed",
                new ScreenSpec("com.reddit.screen.customfeed.host.MyCustomFeedsHostScreen", Candidate.NO_ARG)));
        map.put("Drafts", screenTab("drafts_toolbar_title", "tweakbox_reddit_dock_drafts_label",
                "icon_edit_box", "EditBox",
                new ScreenSpec("com.reddit.drafts.screen.DraftsScreen", Candidate.BUNDLE, Candidate.NO_ARG)));
        return Collections.unmodifiableMap(map);
    }

    private static TabMeta nativeTab(String label, String drawable) {
        return new TabMeta(label, label, drawable, null);
    }

    private static TabMeta screenTab(String nativeLabel, String fallbackLabel, String drawable,
                                     String iconEnum, ScreenSpec screen) {
        return new TabMeta(nativeLabel, fallbackLabel, drawable, new Shortcut(iconEnum, screen, false));
    }

    static TabMeta meta(String name) {
        return TABS.get(name);
    }

    static Shortcut shortcut(String name) {
        TabMeta meta = TABS.get(name);
        return meta != null ? meta.shortcut : null;
    }

    static String drawable(String name) {
        TabMeta meta = TABS.get(name);
        if (meta == null) throw new IllegalArgumentException("Unknown navigation tab: " + name);
        return meta.drawable;
    }

    static int labelRes(Context context, String name) {
        TabMeta meta = TABS.get(name);
        if (meta == null) throw new IllegalArgumentException("Unknown navigation tab: " + name);
        if (meta.nativeLabel != null) {
            int nativeId = context.getResources().getIdentifier(meta.nativeLabel, "string", context.getPackageName());
            if (nativeId != 0) return nativeId;
        }
        return ChatSearchUi.resource(context, "string", meta.fallbackLabel);
    }

    static String label(Context context, String name) {
        return context.getString(labelRes(context, name));
    }

    /** Opens the native destination screen or global Search for a registered shortcut tab. */
    static void open(Object bottomNavScreen, String name) throws ReflectiveOperationException {
        Shortcut shortcut = shortcut(name);
        if (shortcut == null) return;
        Activity activity = activityOf(bottomNavScreen);
        if (activity == null) {
            Log.w(TAG, "No activity available to open navigation shortcut " + name);
            return;
        }
        if (shortcut.search) {
            openGlobalSearch(bottomNavScreen, activity);
            return;
        }
        final String pane = pinnedPane(name);
        final Object screen;
        if (pane != null) screen = OwnProfileLists.createStandalone(pane);
        else if ("Saved".equals(name)) screen = savedScreen(shortcut.screen);
        else screen = createScreen(shortcut.screen);
        if (screen == null) {
            Log.w(TAG, "Could not open navigation shortcut " + name);
            return;
        }
        pushScreen(activity, screen);
    }

    private static Object savedScreen(ScreenSpec fallback) throws ReflectiveOperationException {
        final String user = SignedOutEntry.currentUsername();
        if (user == null || user.isEmpty() || PersonalListOptions.isTabHidden(
                PersonalLists.owner(), true, PersonalLists.SAVED)) return createScreen(fallback);
        final Bundle args = new Bundle();
        args.putString("args_username", user);
        args.putString("args_profile_destination", "SAVED");
        args.putString("args_profile_correlation_id", UUID.randomUUID().toString());
        return newSavedProfile(args);
    }

    private static Object newSavedProfile(Bundle args) { throw new AssertionError(); }

    static String pinnedPane(String name) {
        if ("History".equals(name)) return OwnProfileLists.PANE_HISTORY;
        if ("Hidden".equals(name)) return OwnProfileLists.PANE_HIDDEN;
        if ("Upvoted".equals(name)) return OwnProfileLists.PANE_UPVOTED;
        if ("Downvoted".equals(name)) return OwnProfileLists.PANE_DOWNVOTED;
        return null;
    }

    private static Object createScreen(ScreenSpec spec) throws ReflectiveOperationException {
        Class<?> type = Class.forName(spec.className);
        ReflectiveOperationException lastFailure = null;
        for (Candidate candidate : spec.candidates) {
            try {
                return instantiate(type, candidate);
            } catch (NoSuchMethodException failure) {
                lastFailure = failure;
            }
        }
        if (lastFailure != null) throw lastFailure;
        throw new NoSuchMethodException("No supported constructor on " + spec.className);
    }

    private static Object instantiate(Class<?> type, Candidate candidate) throws ReflectiveOperationException {
        switch (candidate) {
            case POPULAR_ARGS: {
                Constructor<?> ctor = type.getDeclaredConstructor(String.class, boolean.class, boolean.class);
                ctor.setAccessible(true);
                return ctor.newInstance(null, false, true);
            }
            case LATEST_ARGS: {
                Constructor<?> ctor = type.getDeclaredConstructor(int.class);
                ctor.setAccessible(true);
                return ctor.newInstance(0);
            }
            case NEWS_BUNDLE: {
                Constructor<?> ctor = type.getDeclaredConstructor(Bundle.class);
                ctor.setAccessible(true);
                Bundle args = new Bundle();
                args.putBoolean("suppress_screen_view_events", false);
                args.putBoolean("is_standalone_screen", true);
                args.putString("entry_point", "COMMUNITY_DRAWER");
                return ctor.newInstance(args);
            }
            case EXPLORE_ARGS: {
                Constructor<?> ctor = type.getDeclaredConstructor(boolean.class);
                ctor.setAccessible(true);
                return ctor.newInstance(true);
            }
            case EXPLORE_BUNDLE: {
                Constructor<?> ctor = type.getDeclaredConstructor(Bundle.class);
                ctor.setAccessible(true);
                Bundle args = new Bundle();
                args.putBoolean("args_standalone", true);
                return ctor.newInstance(args);
            }
            case BUNDLE: {
                Constructor<?> ctor = type.getDeclaredConstructor(Bundle.class);
                ctor.setAccessible(true);
                return ctor.newInstance(new Bundle(0));
            }
            case NO_ARG:
            default: {
                Constructor<?> ctor = type.getDeclaredConstructor();
                ctor.setAccessible(true);
                return ctor.newInstance();
            }
        }
    }

    // Replaced at patch time by DockPatch.
    private static Activity activityOf(Object bottomNavScreen) {
        throw new AssertionError();
    }

    // Replaced at patch time by DockPatch.
    private static void pushScreen(Activity activity, Object screen) {
        throw new AssertionError();
    }

    // Replaced at patch time by DockPatch.
    private static void openGlobalSearch(Object bottomNavScreen, Activity activity) {
        throw new AssertionError();
    }
}
