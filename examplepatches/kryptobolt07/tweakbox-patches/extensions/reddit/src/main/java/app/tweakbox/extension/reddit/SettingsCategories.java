package app.tweakbox.extension.reddit;

import android.view.View;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * The feature areas listed on the first "Extra features" page. An area appears only when its patch is installed,
 * and each opens a page with that area's switches.
 */
final class SettingsCategories {
    private static final String SIGNED_OUT = "tweakbox_reddit_signed_out_settings_section";
    private static final String POSTS = "tweakbox_reddit_posts_settings_section";
    private static final String BLOCKED = "tweakbox_reddit_blocked_settings_section";
    private static final String DOCK = "tweakbox_reddit_dock_settings_section";
    private static final String UPDATES = "tweakbox_reddit_updates_settings_section";

    private static final String DIAGNOSTICS = "tweakbox_reddit_settings_diagnostics";

    private SettingsCategories() {}

    /** The switches on the recovery page, in page order. */
    private static final String[][] RECOVERY_TOGGLES = {
            {"feed_filters", ExtraFeatures.FEED_FILTERS},
            {"comment_filters", ExtraFeatures.COMMENT_FILTERS},
            {"search_filters", ExtraFeatures.SEARCH_FILTERS},
            {"recover_profiles", ExtraFeatures.RECOVER_PROFILES},
            {"recover_threads", ExtraFeatures.RECOVER_THREADS},
            {"archive", ExtraFeatures.ARCHIVE},
            {"discover_replies", ExtraFeatures.DISCOVER},
            {"recover_communities", ExtraFeatures.COMMUNITIES},
    };

    static void fillMain(SettingsPage page, LinearLayout list) {
        LinearLayout areas = new LinearLayout(page.activity);
        areas.setOrientation(LinearLayout.VERTICAL);
        LinearLayout results = new LinearLayout(page.activity);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setVisibility(View.GONE);
        SettingsFinder finder = new SettingsFinder(page, areas, results, sources(page));
        list.addView(SettingsSearch.bar(page.activity, finder::prepare, finder::type), SettingsSearch.params(page.activity));
        list.addView(areas, new LinearLayout.LayoutParams(-1, -2));
        list.addView(results, new LinearLayout.LayoutParams(-1, -2));
        fillAreas(page, areas);
    }

    /** The pages search looks through. */
    private static List<SettingsFinder.Source> sources(SettingsPage page) {
        List<SettingsFinder.Source> sources = new ArrayList<>();
        for (Area area : areas()) {
            if (!areaInstalled(page, area)) continue;
            sources.add(new SettingsFinder.Source(
                    page.activity.getString(SettingsPage.string(page.activity, area.name)), area.content));
        }
        return sources;
    }

    /** A feature area: the patch that adds it, its title, icon and page. */
    private static final class Area {
        final String marker, name, icon;
        final SettingsPage.Content content;

        Area(String marker, String name, String icon, SettingsPage.Content content) {
            this.marker = marker;
            this.name = name;
            this.icon = icon;
            this.content = content;
        }
    }

    private static Area[] areas() {
        return new Area[]{
                new Area(DIAGNOSTICS, "diagnostics", "icon_bug", Diagnostics::fill),
                new Area(null, "page_chats", "icon_chat", SettingsCategories::chats),
                new Area(null, "page_lists", "icon_save", PersonalListSettings::fill),
                new Area(null, "page_profile_tabs", "icon_user", ProfileTabsPage::fill),
                new Area(null, "page_recovery", "icon_hide", SettingsCategories::recovery),
                new Area(POSTS, "page_posts", "icon_text_post", SettingsCategories::posts),
                new Area(SIGNED_OUT, "page_signed_out", "icon_incognito", SettingsCategories::signedOut),
                new Area(BLOCKED, "page_blocked", "icon_block", SettingsCategories::blocked),
                new Area(DOCK, "page_dock", "icon_menu", DockPage::fill),
                new Area(UPDATES, "page_updates", "icon_download", SettingsCategories::updates),
        };
    }

    /** Matches each feature area to the patch(es) that provide its settings. */
    private static boolean areaInstalled(SettingsPage page, Area area) {
        if (DIAGNOSTICS.equals(area.marker)) return Diagnostics.available();
        if ("page_chats".equals(area.name)) {
            return SettingsPage.installed(page.activity, ChatSpeedSettings.MARKER)
                    || InstalledPatches.chatSearch()
                    || InstalledPatches.chatUnread()
                    || InstalledPatches.chatPrivacy();
        }
        if ("page_lists".equals(area.name)) return InstalledPatches.personalLists();
        if ("page_profile_tabs".equals(area.name)) {
            return InstalledPatches.profileTabs() || InstalledPatches.detailedComments();
        }
        if ("page_recovery".equals(area.name)) {
            return InstalledPatches.recovery() || InstalledPatches.profileFilters();
        }
        return SettingsPage.installed(page.activity, area.marker);
    }

    private static void fillAreas(SettingsPage page, LinearLayout list) {
        for (Area area : areas()) {
            if (!areaInstalled(page, area)) continue;
            String title = page.activity.getString(SettingsPage.string(page.activity, area.name));
            list.addView(page.navigation(title, area.icon, area.content), new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private static void chats(SettingsPage page, LinearLayout list) {
        if (SettingsPage.installed(page.activity, ChatSpeedSettings.MARKER)) ChatSpeedSettings.fill(page, list);
        if (InstalledPatches.chatSearch()) {
            page.section(list, SettingsPage.string(page.activity, "section_chat_search"));
            list.addView(page.toggle("chat_search", ExtraFeatures.SEARCH));
            list.addView(page.toggle("slide_chats", ExtraFeatures.SLIDE_CHATS));
            mediaChoices(page, list);
        }
        if (InstalledPatches.chatUnread()) {
            page.section(list, SettingsPage.string(page.activity, "section_chat_unread"));
            View[] look = ChatUnreadStyle.rows(page);
            boolean unread = ExtraFeatures.enabled(page.activity, ExtraFeatures.CHAT_UNREAD);
            list.addView(page.toggle("chat_mark_unread", ExtraFeatures.CHAT_UNREAD, on -> {
                for (View row : look) row.setVisibility(on ? View.VISIBLE : View.GONE);
            }));
            for (View row : look) {
                row.setVisibility(unread ? View.VISIBLE : View.GONE);
                list.addView(row);
            }
        }
        if (InstalledPatches.chatPrivacy()) {
            page.section(list, SettingsPage.string(page.activity, "section_chat_privacy"));
            list.addView(page.toggle("chat_block_typing", ExtraFeatures.CHAT_BLOCK_TYPING));
        }
        if (InstalledPatches.chatSearch()) {
            page.section(list, SettingsPage.string(page.activity, "history_section"));
            ChatSettings history = new ChatSettings(page.activity);
            page.onFinish(history::close);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMarginStart(ChatSearchUi.dp(page.activity, 16));
            params.setMarginEnd(ChatSearchUi.dp(page.activity, 16));
            list.addView(history.view, params);
        }
    }

    private static void mediaChoices(SettingsPage page, LinearLayout list) {
        View identity = mediaChoice(page, ChatPreferences.MEDIA_IDENTITY, "icon_user", null, "chat", "identity_sender");
        identity.setVisibility(ChatMediaRows.sender(ChatPreferences.media(page.activity, ChatPreferences.MEDIA_LABELS))
                ? View.VISIBLE : View.GONE);
        View place = mediaChoice(page, ChatPreferences.MEDIA_PLACE, "icon_text_post", null, "below", "split", "above");
        place.setVisibility(ChatPreferences.media(page.activity, ChatPreferences.MEDIA_LABELS) != ChatMediaRows.LABEL_NONE
                ? View.VISIBLE : View.GONE);
        list.addView(mediaChoice(page, ChatPreferences.MEDIA_LABELS, "icon_gallery", which -> {
            identity.setVisibility(ChatMediaRows.sender(which) ? View.VISIBLE : View.GONE);
            place.setVisibility(which != ChatMediaRows.LABEL_NONE ? View.VISIBLE : View.GONE);
        }, "none", "message", "sender", "both"));
        list.addView(place);
        list.addView(identity);
        list.addView(mediaChoice(page, ChatPreferences.MEDIA_QUALITY, "icon_image", null, "standard", "saver", "high"));
    }

    private static View mediaChoice(SettingsPage page, String key, String icon,
                                    java.util.function.IntConsumer onPick, String... names) {
        String title = page.activity.getString(SettingsPage.string(page.activity, key));
        String[] labels = new String[names.length];
        for (int i = 0; i < names.length; i++)
            labels[i] = page.activity.getString(SettingsPage.string(page.activity, "media_" + names[i]));
        return page.choice(title, icon, labels,
                java.util.Collections.singletonList(SettingsNeed.feature(page.activity, ExtraFeatures.SEARCH)),
                () -> ChatPreferences.media(page.activity, key), which -> {
            ChatPreferences.media(page.activity, key, which);
            if (onPick != null) onPick.accept(which);
        });
    }

    private static void recovery(SettingsPage page, LinearLayout list) {
        View style = filterStyle(page);
        java.util.function.Consumer<Boolean> follow = on -> style.setVisibility(
                ExtraFeatures.enabled(page.activity, ExtraFeatures.FEED_FILTERS)
                        || ExtraFeatures.enabled(page.activity, ExtraFeatures.COMMENT_FILTERS) ? View.VISIBLE : View.GONE);
        String section = null;
        for (String[] toggle : RECOVERY_TOGGLES) {
            boolean comments = ExtraFeatures.COMMENT_FILTERS.equals(toggle[1]);
            boolean isFilter = comments || ExtraFeatures.FEED_FILTERS.equals(toggle[1])
                    || ExtraFeatures.SEARCH_FILTERS.equals(toggle[1]);
            if (isFilter ? !InstalledPatches.profileFilters() : !InstalledPatches.recovery()) continue;
            String name = isFilter ? "section_filters" : "section_recovery";
            if (!name.equals(section)) page.section(list, SettingsPage.string(page.activity, section = name));
            list.addView(isFilter ? page.toggle(toggle[0], toggle[1], follow) : page.toggle(toggle[0], toggle[1]));
            if (!comments) continue;
            follow.accept(true);
            list.addView(style);
        }
    }

    /** How the profile tabs show their filters. Only there while one of the filter switches is on. */
    private static View filterStyle(SettingsPage page) {
        String[] labels = {page.activity.getString(SettingsPage.string(page.activity, "filter_style_buttons")),
                page.activity.getString(SettingsPage.string(page.activity, "filter_style_menu"))};
        return page.choice(page.activity.getString(SettingsPage.string(page.activity, "filter_style")), "icon_filter",
                labels, () -> ExtraFeatures.enabled(page.activity, ExtraFeatures.SINGLE_FILTER_MENU) ? 1 : 0, which -> {
                    ExtraFeatures.set(page.activity, ExtraFeatures.SINGLE_FILTER_MENU, which == 1);
                    FilterPills.changed();
                });
    }

    private static void signedOut(SettingsPage page, LinearLayout list) {
        list.addView(SignedOutCompose.settingsRow(page.activity), new LinearLayout.LayoutParams(-1, -2));
        list.addView(SignedOutCompose.searchRow(page.activity), new LinearLayout.LayoutParams(-1, -2));
    }

    private static void posts(SettingsPage page, LinearLayout list) {
        list.addView(page.toggle("copy_post_text", ExtraFeatures.COPY_POST_TEXT));
    }

    private static void blocked(SettingsPage page, LinearLayout list) {
        list.addView(page.toggle("open_blocked", ExtraFeatures.OPEN_BLOCKED));
    }

    private static void updates(SettingsPage page, LinearLayout list) {
        list.addView(page.toggle("hide_update_prompt", ExtraFeatures.HIDE_UPDATE_PROMPT));
    }
}
