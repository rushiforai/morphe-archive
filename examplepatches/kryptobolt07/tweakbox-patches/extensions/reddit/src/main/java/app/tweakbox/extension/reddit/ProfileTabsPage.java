package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.widget.LinearLayout;

/** Extra features › Profile and Search tabs: search behavior plus per-audience tab order and visibility. */
final class ProfileTabsPage {
    private ProfileTabsPage() {}

    static void fill(SettingsPage page, LinearLayout column) {
        final Activity activity = page.activity;
        if (InstalledPatches.detailedComments()) {
            page.section(column, SettingsPage.string(activity, "tabs_comments_section"));
            String[] layouts = new String[]{
                    activity.getString(SettingsPage.string(activity, "comment_layout_reddit")),
                    activity.getString(SettingsPage.string(activity, "comment_layout_detailed"))
            };
            column.addView(page.choice(
                    activity.getString(SettingsPage.string(activity, "comment_layout")),
                    "icon_comment",
                    layouts,
                    () -> ExtraFeatures.read(ExtraFeatures.DETAILED_COMMENTS) ? 1 : 0,
                    which -> ExtraFeatures.set(activity, ExtraFeatures.DETAILED_COMMENTS, which == 1)));
        }

        if (!InstalledPatches.profileTabs()) return;
        page.section(column, SettingsPage.string(activity, "tabs_search_section"));
        column.addView(page.toggle("keep_search_tab", ExtraFeatures.KEEP_SEARCH_TAB));
        column.addView(page.toggle("empty_search", ExtraFeatures.EMPTY_SEARCH));

        final String owner = PersonalLists.owner();
        if (owner == null) {
            page.section(column, SettingsPage.string(activity, "list_unavailable"));
            return;
        }
        page.section(column, SettingsPage.string(activity, "tabs_self_section"));
        new ProfileOrderEditor(page, column, activity, owner, true);
        page.section(column, SettingsPage.string(activity, "tabs_others_section"));
        new ProfileOrderEditor(page, column, activity, owner, false);
    }
}
