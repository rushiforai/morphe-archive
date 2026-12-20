package app.tweakbox.extension.reddit;

import android.view.View;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The feature areas listed on the first "Extra features" page. An area appears only when its patch is installed,
 * and each opens a page with that area's switches.
 */
final class SettingsCategories {
    private static final String CHAT = ChatSearchUi.PREFIX + "settings_section";
    private static final String RECOVERY = "tweakbox_reddit_recovery_settings_section";
    private static final String SIGNED_OUT = "tweakbox_reddit_signed_out_settings_section";
    private static final String BLOCKED = "tweakbox_reddit_blocked_settings_section";
    private static final String DOCK = "tweakbox_reddit_dock_settings_section";
    private static final String UPDATES = "tweakbox_reddit_updates_settings_section";

    private static final String DIAGNOSTICS = "tweakbox_reddit_settings_diagnostics";

    private SettingsCategories() {}

    /** One switch on a feature page: its string name and the stored key, shown when its patch is installed. */
    private static final class Toggle {
        final String marker, name, key;

        Toggle(String marker, String name, String key) {
            this.marker = marker;
            this.name = name;
            this.key = key;
        }
    }

    /** Every plain switch, in page order, so search can find it from the first page. */
    private static final Toggle[] TOGGLES = {
            new Toggle(ChatSpeedSettings.MARKER, ChatSpeed.JOIN, ChatSpeed.JOIN),
            new Toggle(ChatSpeedSettings.MARKER, ChatSpeed.CREATE, ChatSpeed.CREATE),
            new Toggle(ChatSpeedSettings.MARKER, ChatSpeed.PAGE, ChatSpeed.PAGE),
            new Toggle(ChatSpeedSettings.MARKER, ChatSpeed.PINS, ChatSpeed.PINS),
            new Toggle(CHAT, "chat_search", ExtraFeatures.SEARCH),
            new Toggle(CHAT, "slide_chats", ExtraFeatures.SLIDE_CHATS),
            new Toggle(RECOVERY, "recover_profiles", ExtraFeatures.RECOVER_PROFILES),
            new Toggle(RECOVERY, "feed_filters", ExtraFeatures.FEED_FILTERS),
            new Toggle(RECOVERY, "comment_filters", ExtraFeatures.COMMENT_FILTERS),
            new Toggle(RECOVERY, "recover_threads", ExtraFeatures.RECOVER_THREADS),
            new Toggle(RECOVERY, "archive", ExtraFeatures.ARCHIVE),
            new Toggle(RECOVERY, "discover_replies", ExtraFeatures.DISCOVER),
            new Toggle(RECOVERY, "recover_communities", ExtraFeatures.COMMUNITIES),
            new Toggle(BLOCKED, "open_blocked", ExtraFeatures.OPEN_BLOCKED),
            new Toggle(UPDATES, "hide_update_prompt", ExtraFeatures.HIDE_UPDATE_PROMPT),
    };

    static void fillMain(SettingsPage page, LinearLayout list) {
        LinearLayout areas = new LinearLayout(page.activity);
        areas.setOrientation(LinearLayout.VERTICAL);
        LinearLayout results = new LinearLayout(page.activity);
        results.setOrientation(LinearLayout.VERTICAL);
        results.setVisibility(View.GONE);
        list.addView(SettingsSearch.bar(page.activity, query -> search(page, areas, results, query)),
                SettingsSearch.params(page.activity));
        list.addView(areas, new LinearLayout.LayoutParams(-1, -2));
        list.addView(results, new LinearLayout.LayoutParams(-1, -2));
        fillAreas(page, areas);
    }

    /** Shows the switches and areas whose names or descriptions contain every word typed, or the areas again. */
    private static void search(SettingsPage page, LinearLayout areas, LinearLayout results, String query) {
        String[] words = query.trim().toLowerCase(Locale.getDefault()).split("\\s+");
        boolean searching = !query.trim().isEmpty();
        areas.setVisibility(searching ? View.GONE : View.VISIBLE);
        results.setVisibility(searching ? View.VISIBLE : View.GONE);
        results.removeAllViews();
        if (!searching) return;
        android.content.Context context = page.activity;
        List<View> found = new ArrayList<>();
        for (Area area : areas()) {
            if (!installed(page, area.marker)) continue;
            String title = context.getString(SettingsPage.string(context, area.name));
            if (matches(words, title)) found.add(page.navigation(title, area.icon, area.content));
        }
        for (Toggle toggle : TOGGLES) {
            if (!SettingsPage.installed(context, toggle.marker)) continue;
            String title = context.getString(SettingsPage.string(context, toggle.name));
            String summary = context.getString(SettingsPage.string(context, toggle.name + "_summary"));
            if (matches(words, title + " " + summary)) found.add(page.toggle(toggle.name, toggle.key));
        }
        for (View view : found) results.addView(view, new LinearLayout.LayoutParams(-1, -2));
        if (found.isEmpty()) results.addView(SettingsSearch.empty(context), new LinearLayout.LayoutParams(-1, -2));
    }

    static boolean matches(String[] words, String text) {
        String haystack = text.toLowerCase(Locale.getDefault());
        for (String word : words) if (!haystack.contains(word)) return false;
        return true;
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
                new Area(CHAT, "page_chats", "icon_chat", SettingsCategories::chats),
                new Area(RECOVERY, "page_lists", "icon_save", PersonalListSettings::fill),
                new Area(RECOVERY, "page_recovery", "icon_hide", SettingsCategories::recovery),
                new Area(SIGNED_OUT, "page_signed_out", "icon_incognito", SettingsCategories::signedOut),
                new Area(BLOCKED, "page_blocked", "icon_block", SettingsCategories::blocked),
                new Area(DOCK, "page_dock", "icon_menu", DockPage::fill),
                new Area(UPDATES, "page_updates", "icon_download", SettingsCategories::updates),
        };
    }

    /** The chats area shows when either chat patch is installed. */
    private static boolean installed(SettingsPage page, String marker) {
        if (DIAGNOSTICS.equals(marker)) return Diagnostics.available();
        return SettingsPage.installed(page.activity, marker)
                || CHAT.equals(marker) && SettingsPage.installed(page.activity, ChatSpeedSettings.MARKER);
    }

    private static void fillAreas(SettingsPage page, LinearLayout list) {
        if (Diagnostics.available()) add(page, list, DIAGNOSTICS, "diagnostics", "icon_bug", Diagnostics::fill);
        add(page, list, SettingsPage.installed(page.activity, CHAT) ? CHAT : ChatSpeedSettings.MARKER, "page_chats", "icon_chat", SettingsCategories::chats);
        add(page, list, RECOVERY, "page_lists", "icon_save", PersonalListSettings::fill);
        add(page, list, RECOVERY, "page_recovery", "icon_hide", SettingsCategories::recovery);
        add(page, list, SIGNED_OUT, "page_signed_out", "icon_incognito", SettingsCategories::signedOut);
        add(page, list, BLOCKED, "page_blocked", "icon_block", SettingsCategories::blocked);
        add(page, list, DOCK, "page_dock", "icon_menu", DockPage::fill);
        add(page, list, UPDATES, "page_updates", "icon_download", SettingsCategories::updates);
    }

    private static void add(SettingsPage page, LinearLayout list, String marker, String name, String icon,
                            SettingsPage.Content content) {
        if (!SettingsPage.installed(page.activity, marker)) return;
        String title = page.activity.getString(SettingsPage.string(page.activity, name));
        list.addView(page.navigation(title, icon, content), new LinearLayout.LayoutParams(-1, -2));
    }

    private static void chats(SettingsPage page, LinearLayout list) {
        if (SettingsPage.installed(page.activity, ChatSpeedSettings.MARKER)) ChatSpeedSettings.fill(page, list);
        if (!SettingsPage.installed(page.activity, CHAT)) return;
        if (SettingsPage.installed(page.activity, ChatSpeedSettings.MARKER)) page.section(list, SettingsPage.string(page.activity, "chat_search"));
        list.addView(page.toggle("chat_search", ExtraFeatures.SEARCH));
        list.addView(page.toggle("slide_chats", ExtraFeatures.SLIDE_CHATS));
        page.section(list, SettingsPage.string(page.activity, "history_section"));
        ChatSettings history = new ChatSettings(page.activity);
        page.onFinish(history::close);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(ChatSearchUi.dp(page.activity, 16));
        params.setMarginEnd(ChatSearchUi.dp(page.activity, 16));
        list.addView(history.view, params);
    }

    private static void recovery(SettingsPage page, LinearLayout list) {
        for (Toggle toggle : TOGGLES) if (RECOVERY.equals(toggle.marker)) list.addView(page.toggle(toggle.name, toggle.key));
    }

    private static void signedOut(SettingsPage page, LinearLayout list) {
        View row = SignedOutCompose.settingsRow(page.activity);
        list.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private static void blocked(SettingsPage page, LinearLayout list) {
        list.addView(page.toggle("open_blocked", ExtraFeatures.OPEN_BLOCKED));
    }

    private static void updates(SettingsPage page, LinearLayout list) {
        list.addView(page.toggle("hide_update_prompt", ExtraFeatures.HIDE_UPDATE_PROMPT));
    }
}
