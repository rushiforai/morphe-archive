package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.LinearLayout;

import static app.tweakbox.extension.reddit.PersonalLists.ADULT;
import static app.tweakbox.extension.reddit.PersonalLists.ARCHIVED;
import static app.tweakbox.extension.reddit.PersonalLists.AUTO_SAVE;
import static app.tweakbox.extension.reddit.PersonalLists.HISTORY;
import static app.tweakbox.extension.reddit.PersonalLists.SAVED;

/** Settings and picker actions stay bound to the account that opened this page. */
final class PersonalListSettings {
    private final SettingsPage page;
    private final Activity activity;
    private final String owner = PersonalLists.owner();
    private final LinearLayout column;
    private View savedRows, historyRows, archived, automatic, adult;
    private AlertDialog picker;

    static void fill(SettingsPage page, LinearLayout column) {
        new PersonalListSettings(page, column);
    }

    private PersonalListSettings(SettingsPage page, LinearLayout column) {
        this.page = page;
        this.activity = page.activity;
        this.column = column;
        if (owner == null) {
            page.section(column, SettingsPage.string(activity, "list_unavailable"));
            return;
        }
        page.section(column, SettingsPage.string(activity, "list_account"));
        savedRows = addList(SAVED, "saved_limit", "search_saved", "icon_save");
        historyRows = addList(HISTORY, "history_limit", "search_visits", "icon_clock");
        adult = toggle(ADULT);
        archived = toggle(ARCHIVED);
        automatic = toggle(AUTO_SAVE);
        View guide = SettingsToggle.label(activity, text("list_storage"), text("list_guide"));
        int inset = ChatSearchUi.dp(activity, 16);
        guide.setPaddingRelative(inset, inset, inset, inset);
        column.addView(guide);
        page.onFinish(() -> { if (picker != null) picker.dismiss(); });
        refresh();
    }

    private String text(String name) {
        return activity.getString(SettingsPage.string(activity, name));
    }

    private View toggle(String key) {
        View row = SettingsToggle.create(activity, c -> SettingsToggle.label(c, text(key), text(key + "_summary")),
                c -> PersonalListOptions.enabled(owner, key), (c, value) -> {
                    PersonalListOptions.set(owner, key, value);
                    refresh();
                });
        column.addView(row);
        return row;
    }

    private void refresh() {
        boolean current = owner.equals(PersonalLists.owner());
        boolean saved = current && PersonalListOptions.enabled(owner, SAVED);
        boolean history = current && PersonalListOptions.enabled(owner, HISTORY);
        savedRows.setVisibility(saved ? View.VISIBLE : View.GONE);
        historyRows.setVisibility(history ? View.VISIBLE : View.GONE);
        adult.setVisibility(history ? View.VISIBLE : View.GONE);
        archived.setVisibility(saved || history ? View.VISIBLE : View.GONE);
        automatic.setVisibility(saved && PersonalListOptions.enabled(owner, ARCHIVED) ? View.VISIBLE : View.GONE);
    }

    private View addList(String key, String limit, String search, String icon) {
        toggle(key);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        View row = RedditCompose.create(activity);
        if (Diagnostics.RECORDING) Diagnostics.delegated(row, "lists.limit");
        bindLimit(row, key, text(limit));
        rows.addView(row);
        rows.addView(page.navigation(text(search), icon, (child, list) -> {
            if (owner.equals(PersonalLists.owner())) new PersonalListPage(child, list, key);
        }));
        column.addView(rows);
        return rows;
    }

    private String label(int value) {
        return value == 0 ? text("unlimited") : activity.getString(SettingsPage.string(activity, "list_limit_count"), value);
    }

    private void bindLimit(View row, String key, String title) {
        String value = label(PersonalListOptions.limit(owner, key));
        RedditCompose.content(row, (composer, flags) -> {
            RedditCompose.renderEntry(title, value, null, () -> {
                if (row.isShown() && owner.equals(PersonalLists.owner()) && PersonalListOptions.enabled(owner, key))
                    choose(row, key, title);
                return RedditCompose.unit();
            }, composer);
            return RedditCompose.unit();
        });
    }

    private void choose(View row, String key, String title) {
        if (picker != null && picker.isShowing()) return;
        int[] limits = PersonalListOptions.LIMITS;
        String[] labels = new String[limits.length];
        int current = PersonalListOptions.limit(owner, key);
        int selected = -1;
        for (int i = 0; i < limits.length; i++) {
            labels[i] = label(limits[i]);
            if (current == limits[i]) selected = i;
        }
        picker = new AlertDialog.Builder(activity).setTitle(title)
                .setSingleChoiceItems(labels, selected, (dialog, index) -> {
                    dialog.dismiss();
                    if (!row.isShown() || !owner.equals(PersonalLists.owner())) return;
                    PersonalListOptions.setLimit(owner, key, limits[index]);
                    bindLimit(row, key, title);
                }).setNegativeButton(android.R.string.cancel, null).show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(picker);
    }
}
