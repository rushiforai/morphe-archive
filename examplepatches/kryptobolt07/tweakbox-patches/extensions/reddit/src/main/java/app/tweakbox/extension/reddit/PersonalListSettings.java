package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.tweakbox.extension.reddit.PersonalLists.ADULT;
import static app.tweakbox.extension.reddit.PersonalLists.ARCHIVED;
import static app.tweakbox.extension.reddit.PersonalLists.AUTO_SAVE;
import static app.tweakbox.extension.reddit.PersonalLists.DOWNVOTED;
import static app.tweakbox.extension.reddit.PersonalLists.HIDDEN;
import static app.tweakbox.extension.reddit.PersonalLists.HISTORY;
import static app.tweakbox.extension.reddit.PersonalLists.SAVED;
import static app.tweakbox.extension.reddit.PersonalLists.UPVOTED;

/** Settings and picker actions stay bound to the account that opened this page. */
final class PersonalListSettings {
    private static final int INSET_DP = 16;

    private final SettingsPage page;
    private final Activity activity;
    private final String owner = PersonalLists.owner();
    private LinearLayout optionsGroup;
    private LinearLayout limitRows;
    private final Map<String, View> limitByKey = new HashMap<>();
    private View adult, archived, automatic;
    private ChoiceSheet picker;

    static void fill(SettingsPage page, LinearLayout column) {
        new PersonalListSettings(page, column);
    }

    private PersonalListSettings(SettingsPage page, LinearLayout column) {
        this.page = page;
        this.activity = page.activity;
        if (owner == null) {
            page.section(column, SettingsPage.string(activity, "list_unavailable"));
            return;
        }
        page.section(column, SettingsPage.string(activity, "list_order"));
        new ProfileOrderEditor(column, activity, owner, true, this::refresh);
        new ProfileOrderEditor(column, activity, owner, false, this::refresh);
        page.section(column, SettingsPage.string(activity, "list_account"));
        for (String key : PersonalListOptions.DEFAULT_ORDER) toggle(column, key);

        optionsGroup = new LinearLayout(activity);
        optionsGroup.setOrientation(LinearLayout.VERTICAL);
        page.section(optionsGroup, SettingsPage.string(activity, "list_options"));
        limitRows = new LinearLayout(activity);
        limitRows.setOrientation(LinearLayout.VERTICAL);
        optionsGroup.addView(limitRows);
        limitByKey.put(SAVED, buildLimitRow(SAVED, "saved_limit"));
        limitByKey.put(HISTORY, buildLimitRow(HISTORY, "history_limit"));
        limitByKey.put(HIDDEN, buildLimitRow(HIDDEN, "hidden_limit"));
        limitByKey.put(UPVOTED, buildLimitRow(UPVOTED, "upvoted_limit"));
        limitByKey.put(DOWNVOTED, buildLimitRow(DOWNVOTED, "downvoted_limit"));
        adult = toggle(optionsGroup, ADULT);
        archived = toggle(optionsGroup, ARCHIVED);
        automatic = toggle(optionsGroup, AUTO_SAVE);
        column.addView(optionsGroup);

        final View guide = SettingsToggle.label(activity, text("list_storage"), text("list_guide"));
        final int inset = ChatSearchUi.dp(activity, INSET_DP);
        guide.setPaddingRelative(inset, inset, inset, inset);
        column.addView(guide);
        page.onFinish(() -> { if (picker != null) picker.dismiss(); });
        refresh();
    }

    private String text(String name) {
        return activity.getString(SettingsPage.string(activity, name));
    }

    private View toggle(LinearLayout parent, String key) {
        final View row = SettingsToggle.create(activity, c -> SettingsToggle.label(c, text(key), text(key + "_summary")),
                c -> PersonalListOptions.enabled(owner, key), (c, value) -> {
                    PersonalListOptions.set(owner, key, value);
                    refresh();
                });
        parent.addView(row);
        return row;
    }

    private void syncLimitOrder(List<String> order) {
        boolean same = limitRows.getChildCount() == order.size();
        for (int i = 0; same && i < order.size(); i++) {
            if (limitRows.getChildAt(i) != limitByKey.get(order.get(i))) same = false;
        }
        if (same) return;
        limitRows.removeAllViews();
        for (String key : order) {
            final View limitView = limitByKey.get(key);
            if (limitView != null) limitRows.addView(limitView);
        }
    }

    private void refresh() {
        final boolean current = owner.equals(PersonalLists.owner());
        final List<String> order = PersonalListOptions.order(owner);
        syncLimitOrder(order);
        final boolean saved = current && PersonalListOptions.enabled(owner, SAVED);
        final boolean history = current && PersonalListOptions.enabled(owner, HISTORY);
        final boolean hidden = current && PersonalListOptions.enabled(owner, HIDDEN);
        final boolean upvoted = current && PersonalListOptions.enabled(owner, UPVOTED);
        final boolean downvoted = current && PersonalListOptions.enabled(owner, DOWNVOTED);
        final boolean any = saved || history || hidden || upvoted || downvoted;
        optionsGroup.setVisibility(any ? View.VISIBLE : View.GONE);
        limitByKey.get(SAVED).setVisibility(saved ? View.VISIBLE : View.GONE);
        limitByKey.get(HISTORY).setVisibility(history ? View.VISIBLE : View.GONE);
        limitByKey.get(HIDDEN).setVisibility(hidden ? View.VISIBLE : View.GONE);
        limitByKey.get(UPVOTED).setVisibility(upvoted ? View.VISIBLE : View.GONE);
        limitByKey.get(DOWNVOTED).setVisibility(downvoted ? View.VISIBLE : View.GONE);
        adult.setVisibility(history ? View.VISIBLE : View.GONE);
        archived.setVisibility(saved || history ? View.VISIBLE : View.GONE);
        automatic.setVisibility(saved && PersonalListOptions.enabled(owner, ARCHIVED) ? View.VISIBLE : View.GONE);
    }

    private View buildLimitRow(String key, String limit) {
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        final View row = RedditCompose.create(activity);
        if (Diagnostics.RECORDING) Diagnostics.delegated(row, "lists.limit");
        bindLimit(row, key, text(limit));
        container.addView(row);
        return container;
    }

    private String label(int value) {
        return value == 0 ? text("unlimited") : activity.getString(SettingsPage.string(activity, "list_limit_count"), value);
    }

    private void bindLimit(View row, String key, String title) {
        final String value = label(PersonalListOptions.limit(owner, key));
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
        if (picker != null && picker.isOpen()) return;
        final int[] limits = PersonalListOptions.LIMITS;
        final String[] labels = new String[limits.length];
        final int current = PersonalListOptions.limit(owner, key);
        int selected = -1;
        for (int i = 0; i < limits.length; i++) {
            labels[i] = label(limits[i]);
            if (current == limits[i]) selected = i;
        }
        picker = ChoiceSheet.show(activity, title, labels, selected, index -> {
            if (!row.isShown() || !owner.equals(PersonalLists.owner())
                    || !PersonalListOptions.enabled(owner, key)) return;
            PersonalListOptions.setLimit(owner, key, limits[index]);
            bindLimit(row, key, title);
        });
    }
}
