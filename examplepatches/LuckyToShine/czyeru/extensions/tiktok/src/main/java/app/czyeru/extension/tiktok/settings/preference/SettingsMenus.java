package app.czyeru.extension.tiktok.settings.preference;

import android.app.Activity;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.shared.settings.Setting;
import app.czyeru.extension.tiktok.featuregatelab.FeatureGateLabRuntime;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.preference.SettingsMenuPreference.Icon;
import app.czyeru.extension.tiktok.settings.preference.categories.CommentsPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.DebugPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.DownloadsPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.EruditePreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.ExtensionPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.FeedFilterPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.FeedNavigationPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.HushfeedPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.InboxPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.InterfacePreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.PlaybackPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.PrivacyPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.ShareSheetPreferenceCategory;
import app.czyeru.extension.tiktok.settings.preference.categories.SimSpoofPreferenceCategory;

/**
 * The one definition of the settings menus: which menu and submenu every option lives in.
 * The screens, the "N on" badges and the search index are all built from {@link #build}.
 * An option without a route here lands in its category's default submenu, so it still shows.
 */
@SuppressWarnings("deprecation")
public final class SettingsMenus {
    public enum Menu {
        FEED("Feed", Icon.FEED),
        CONTENT("Content", Icon.ARTICLE),
        SAVE_SHARE("Save & share", Icon.IOS_SHARE),
        APPEARANCE("Appearance", Icon.PALETTE),
        PRIVACY("Privacy", Icon.SHIELD),
        ADVANCED("Advanced", Icon.TUNE);

        public final String title;
        public final Icon icon;

        Menu(String title, Icon icon) {
            this.title = title;
            this.icon = icon;
        }
    }

    public enum Submenu {
        FILTERS(Menu.FEED, "Filters", Icon.FILTER),
        TABS(Menu.FEED, "Tabs & navigation", Icon.TABS),
        PLAYBACK(Menu.FEED, "Playback", Icon.PLAY),
        GESTURES(Menu.FEED, "Gestures", Icon.SWIPE),
        COMMENTS(Menu.CONTENT, "Comments", Icon.COMMENTS),
        TRANSLATION(Menu.CONTENT, "Translation", Icon.TRANSLATE),
        COLLECTIONS(Menu.CONTENT, "Collections & playlists", Icon.BOOKMARKS),
        SEARCH(Menu.CONTENT, "Search", Icon.SEARCH),
        DOWNLOADS(Menu.SAVE_SHARE, "Downloads", Icon.DOWNLOADS),
        SHARE_SHEET(Menu.SAVE_SHARE, "Share sheet", Icon.SHARE),
        THEME(Menu.APPEARANCE, "Theme & colors", Icon.CONTRAST),
        INTERFACE(Menu.APPEARANCE, "Interface & popups", Icon.WEB_ASSET_OFF),
        PRIVACY(Menu.PRIVACY, "Privacy & tracking", Icon.SHIELD),
        INBOX(Menu.PRIVACY, "Inbox & notifications", Icon.NOTIFICATIONS),
        REGION(Menu.PRIVACY, "Region", Icon.REGION),
        FEATURE_GATE_LAB(Menu.ADVANCED, "Feature Gate Lab", Icon.LAB),
        DIAGNOSTICS(Menu.ADVANCED, "Diagnostics", Icon.BUG);

        public final Menu menu;
        public final String title;
        public final Icon icon;

        Submenu(Menu menu, String title, Icon icon) {
            this.menu = menu;
            this.title = title;
            this.icon = icon;
        }

        public String path() {
            return menu.title + " › " + title;
        }
    }

    /** One option: the preference a category built, where it goes, and the group it came under. */
    public static final class Entry {
        public final Submenu submenu;
        /** The group heading it had in its category, or null when it is placed by key. */
        public final String group;
        public final Preference preference;

        Entry(Submenu submenu, String group, Preference preference) {
            this.submenu = submenu;
            this.group = group;
            this.preference = preference;
        }

        /** What a search result points at: the key, or the title for an action row without one. */
        public String id() {
            return preference.hasKey() ? preference.getKey() : String.valueOf(preference.getTitle());
        }
    }

    /** Submenus with this many options or fewer show their options in the menu itself. */
    public static final int INLINE_MAX = 2;

    /** Options that go elsewhere than their group, by what they do. */
    private static final Map<String, Submenu> KEY_ROUTES = new HashMap<>();

    static {
        route(Submenu.PLAYBACK, Settings.FORCE_SHOW_AUTO_SCROLL);
        route(Submenu.FILTERS, Settings.HIDE_SUGGESTED_ACCOUNTS, Settings.HIDE_SEEN_VIDEOS,
                Settings.SEEN_VIDEO_RETENTION_DAYS, Settings.SEEN_VIDEO_MARK_PERCENT,
                Settings.SOUND_PAGE_BLOCK_BUTTON);
        route(Submenu.COMMENTS, Settings.LIFT_LENGTH_LIMITS, Settings.SHOW_COMMENTER_HANDLE,
                Settings.SHOW_COMMENTER_REGION, Settings.COLOR_COMMENTER_NAMES);
        route(Submenu.SEARCH, Settings.STOP_SEARCH_AUTOPLAY);
        route(Submenu.SHARE_SHEET, Settings.ALLOW_DUET_AND_STITCH, Settings.ALLOW_ADD_TO_STORY);
        route(Submenu.INTERFACE, Settings.SMALLER_TEXT_SIZES);
        route(Submenu.PRIVACY, Settings.OPEN_EXTERNAL_LINKS, Settings.SKIP_PASSKEY_SIGN_IN);
        route(Submenu.REGION, Settings.KEEP_APP_LANGUAGE);
        route(Submenu.FEATURE_GATE_LAB, Settings.FREEZE_REMOTE_CONFIG);
        route(Submenu.THEME, Settings.DARK_QUICK_FAVORITES, Settings.FEED_TEXT_COLOR,
                Settings.FEED_TEXT_BACKDROP, Settings.GLASS_STORIES_PILL, Settings.FLOATING_BOTTOM_BAR,
                Settings.GLASS_BAR_HEIGHT, Settings.GLASS_CORNERS, Settings.LIQUID_GLASS_BOTTOM_BAR,
                Settings.GLASS_OPACITY, Settings.GLASS_TAB_LENS, Settings.GLASS_TAB_SLIDE,
                Settings.GLASS_LIQUID_HOLD, Settings.GLASS_HAPTICS, Settings.GLASS_HAPTIC_STYLE,
                Settings.GLASS_VIDEO_BLUR, Settings.GLASS_BLUR_STRENGTH, Settings.GLASS_REFRACTION,
                Settings.GLASS_SHEETS, Settings.BURN_IN_GUARD, Settings.BURN_IN_GUARD_LEVEL,
                Settings.SYSTEM_FONT, Settings.SYSTEM_EMOJI, Settings.PROFILE_BACKGROUND,
                Settings.DARK_LIVE_PANELS, Settings.LIVE_CARD_BACKGROUND, Settings.LIVE_CARD_TEXT);
        KEY_ROUTES.put(FollowListExportPreference.KEY, Submenu.DOWNLOADS);
    }

    private static void route(Submenu submenu, Setting<?>... settings) {
        for (Setting<?> setting : settings) {
            KEY_ROUTES.put(setting.key, submenu);
        }
    }

    private SettingsMenus() {
    }

    /**
     * Builds every option the included patches offer, in a scratch screen of the given manager.
     * The preferences can then be moved to the screen that shows them.
     */
    public static List<Entry> build(Activity activity, PreferenceManager manager) {
        final long start = SystemClock.elapsedRealtime();
        PreferenceScreen scratch = manager.createPreferenceScreen(activity);
        List<Entry> entries = new ArrayList<>();

        if (FeatureGateLabRuntime.isInstalled()) {
            entries.add(new Entry(Submenu.FEATURE_GATE_LAB, null, new FeatureGateLabPreference(activity)));
        }
        take(entries, scratch, new FeedFilterPreferenceCategory(activity, scratch), Submenu.FILTERS);
        take(entries, scratch, new FeedNavigationPreferenceCategory(activity, scratch), Submenu.TABS);
        take(entries, scratch, new ExtensionPreferenceCategory(activity, scratch), Submenu.PLAYBACK,
                "Links and sharing", Submenu.SHARE_SHEET,
                "Gestures", Submenu.GESTURES,
                "Discovery and search", Submenu.SEARCH);
        take(entries, scratch, new PlaybackPreferenceCategory(activity, scratch), Submenu.PLAYBACK);
        take(entries, scratch, new CommentsPreferenceCategory(activity, scratch), Submenu.COMMENTS,
                "Translation", Submenu.TRANSLATION);
        take(entries, scratch, new HushfeedPreferenceCategory(activity, scratch), Submenu.INTERFACE,
                "Favorites", Submenu.COLLECTIONS,
                "Double tap", Submenu.GESTURES,
                "Pausing", Submenu.PLAYBACK,
                "Comments", Submenu.COMMENTS,
                "Inbox", Submenu.INBOX,
                "More comments", Submenu.COMMENTS,
                "Search and text", Submenu.SEARCH,
                "Gestures and more", Submenu.GESTURES);
        take(entries, scratch, new EruditePreferenceCategory(activity, scratch), Submenu.COLLECTIONS,
                "Inbox", Submenu.INBOX);
        take(entries, scratch, new DownloadsPreferenceCategory(activity, scratch), Submenu.DOWNLOADS,
                "Captions", Submenu.PLAYBACK);
        take(entries, scratch, new ShareSheetPreferenceCategory(activity, scratch), Submenu.SHARE_SHEET);
        take(entries, scratch, new InterfacePreferenceCategory(activity, scratch), Submenu.INTERFACE);
        take(entries, scratch, new PrivacyPreferenceCategory(activity, scratch), Submenu.PRIVACY);
        take(entries, scratch, new InboxPreferenceCategory(activity, scratch), Submenu.INBOX);
        take(entries, scratch, new SimSpoofPreferenceCategory(activity, scratch), Submenu.REGION);
        take(entries, scratch, new DebugPreferenceCategory(activity, scratch), Submenu.DIAGNOSTICS);

        final int count = entries.size();
        Logger.printDebug(() -> "Settings catalog: " + count + " options in "
                + (SystemClock.elapsedRealtime() - start) + " ms");
        return entries;
    }

    /**
     * Moves a category's preferences into entries. Rows before the first group heading take the
     * category's title as their group.
     *
     * @param groupRoutes pairs of group heading and the submenu its rows go to.
     */
    private static void take(List<Entry> entries, PreferenceScreen scratch, PreferenceCategory category,
                             Submenu fallback, Object... groupRoutes) {
        String group = category.getTitle() == null ? null : category.getTitle().toString();
        Submenu groupSubmenu = fallback;
        int count = category.getPreferenceCount();
        Preference[] children = new Preference[count];
        for (int index = 0; index < count; index++) {
            children[index] = category.getPreference(index);
        }
        for (Preference child : children) {
            category.removePreference(child);
            if (child instanceof SettingsGroupPreference) {
                group = String.valueOf(child.getTitle());
                groupSubmenu = fallback;
                for (int index = 0; index < groupRoutes.length; index += 2) {
                    if (group.equals(groupRoutes[index])) {
                        groupSubmenu = (Submenu) groupRoutes[index + 1];
                    }
                }
                continue;
            }
            Submenu byKey = child.hasKey() ? KEY_ROUTES.get(child.getKey()) : null;
            entries.add(byKey != null
                    ? new Entry(byKey, null, child)
                    : new Entry(groupSubmenu, group, child));
        }
        scratch.removePreference(category);
    }

    /** The options of one submenu, grouped by heading: placed-by-key rows first, then each group. */
    public static Map<String, List<Entry>> grouped(List<Entry> entries, Submenu submenu) {
        Map<String, List<Entry>> groups = new LinkedHashMap<>();
        groups.put(null, new ArrayList<>());
        for (Entry entry : entries) {
            if (entry.submenu != submenu) continue;
            List<Entry> list = groups.get(entry.group);
            if (list == null) {
                list = new ArrayList<>();
                groups.put(entry.group, list);
            }
            list.add(entry);
        }
        return groups;
    }

    public static List<Entry> of(List<Entry> entries, Submenu submenu) {
        List<Entry> result = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.submenu == submenu) result.add(entry);
        }
        return Collections.unmodifiableList(result);
    }

    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    /** Lower case without accents, so "Cafe" finds "Café". */
    static String fold(CharSequence text) {
        if (text == null) return "";
        return MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("")
                .toLowerCase(Locale.ROOT);
    }

    /** Options whose title or description has the query, in menu order. */
    public static List<Entry> search(List<Entry> entries, String query) {
        String needle = fold(query).trim();
        List<Entry> matches = new ArrayList<>();
        if (needle.isEmpty()) return matches;
        for (Submenu submenu : Submenu.values()) {
            for (Entry entry : entries) {
                if (entry.submenu != submenu) continue;
                if (fold(entry.preference.getTitle()).contains(needle)
                        || fold(entry.preference.getSummary()).contains(needle)) {
                    matches.add(entry);
                }
            }
        }
        return matches;
    }

    /** How many switches in the given options are on, for the "N on" badge. */
    public static int countOn(List<Entry> entries, Menu menu, Submenu submenu) {
        int on = 0;
        for (Entry entry : entries) {
            if (submenu != null ? entry.submenu != submenu : entry.submenu.menu != menu) continue;
            if (!entry.preference.hasKey()) continue;
            Setting<?> setting = Setting.getSettingFromPath(entry.preference.getKey());
            if (setting instanceof BooleanSetting && ((BooleanSetting) setting).get()) on++;
        }
        return on;
    }
}
