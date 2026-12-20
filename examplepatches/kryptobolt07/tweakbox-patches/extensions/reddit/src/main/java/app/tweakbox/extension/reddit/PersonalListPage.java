package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.function.Consumer;

/** Searchable, paged local lists. Opening a hit uses Reddit's own deep-link route. */
final class PersonalListPage {
    private final Activity activity;
    private final String key;
    private final String owner = PersonalLists.owner();
    private final LinearLayout results;
    private final List<String> subs = new ArrayList<>(), types = new ArrayList<>();
    private String query = "", community, type;
    private DateSheet.Choice date;
    private int revision;
    private boolean closed;
    private static final int PAGE = 25;

    PersonalListPage(SettingsPage page, LinearLayout list, String key) {
        activity = page.activity;
        this.key = key;
        results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        if (!PersonalListOptions.enabled(owner, key) || owner == null) {
            list.addView(label(activity, string(activity, "list_disabled")));
            return;
        }
        page.onFinish(() -> { closed = true; revision++; });
        FeedCalendar.bind(list);
        View field = SettingsSearch.bar(activity, value -> { query = value.trim(); search(PAGE); });
        ((TextView) ((LinearLayout) field).getChildAt(1)).setHint(string(activity,
                PersonalLists.SAVED.equals(key) ? "search_saved" : "search_visits"));
        list.addView(field, SettingsSearch.params(activity));
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        LinearLayout controls = new LinearLayout(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.addView(controls);
        list.addView(scroll);
        TextView dates = label(activity, string(activity, "list_date"));
        if (Diagnostics.RECORDING) Diagnostics.watch(dates, "lists.date");
        dates.setOnClickListener(v -> FeedCalendar.show(string(activity, "list_date"), date, value -> {
            date = value;
            dates.setText(date == null ? string(activity, "list_date") : FeedCalendar.label(date));
            search(PAGE);
        }));
        controls.addView(dates);
        TextView sub = label(activity, string(activity, "list_sub"));
        if (Diagnostics.RECORDING) Diagnostics.watch(sub, "lists.community");
        sub.setOnClickListener(v -> SubredditPicker.show(subs, community, value -> {
            community = value;
            sub.setText(value == null ? string(activity, "list_sub") : "r/" + value);
            search(PAGE);
        }));
        controls.addView(sub);
        TextView kind = label(activity, string(activity, "list_type"));
        if (Diagnostics.RECORDING) Diagnostics.watch(kind, "lists.type");
        kind.setOnClickListener(v -> choose(types, type, value -> {
            type = value;
            kind.setText(value == null ? string(activity, "list_type") : value);
            search(PAGE);
        }));
        controls.addView(kind);
        list.addView(results);
        search(PAGE);
    }

    private void choose(List<String> choices, String selected, Consumer<String> pick) {
        List<String> names = new ArrayList<>(choices);
        names.add(0, string(activity, "list_all"));
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(string(activity, "list_type"))
                .setSingleChoiceItems(names.toArray(new String[0]), Math.max(0, names.indexOf(selected)), (d, n) -> {
                    pick.accept(n == 0 ? null : names.get(n));
                    d.dismiss();
                }).show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }

    private void search(int limit) {
        int request = ++revision;
        String[] words = query.isEmpty() ? new String[0] : query.toLowerCase(Locale.getDefault()).split("\\s+");
        String sub = community, kind = type;
        DateSheet.Choice selected = date;
        results.postDelayed(() -> {
            if (closed || request != revision) return;
            PersonalLists.execute(() -> {
                TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER), kinds = new TreeSet<>();
                List<ListRecord> hits = new ArrayList<>();
                PersonalLists.scan(owner, key, row -> {
                    if (!row.community.isEmpty()) names.add(row.community);
                    kinds.add(row.type);
                    if (hits.size() <= limit && row.matches(words, sub, kind, selected)) hits.add(row);
                });
                activity.runOnUiThread(() -> {
                    if (closed || request != revision || !owner.equals(PersonalLists.owner())) return;
                    subs.clear();
                    subs.addAll(names);
                    types.clear();
                    types.addAll(kinds);
                    results.removeAllViews();
                    if (hits.isEmpty()) results.addView(kinds.isEmpty() ? label(activity, string(activity, "list_missing"))
                            : SettingsSearch.empty(activity));
                    for (int i = 0; i < Math.min(limit, hits.size()); i++) addRow(hits.get(i));
                    if (hits.size() > limit) {
                        TextView next = label(activity, string(activity, "list_more"));
                        if (Diagnostics.RECORDING) Diagnostics.watch(next, "lists.more");
                        next.setOnClickListener(v -> search(limit + PAGE));
                        results.addView(next);
                    }
                });
            });
        }, query.isEmpty() ? 0 : 140);
    }

    private void addRow(ListRecord row) {
        String title = "COMMENT".equals(row.type) && !row.preview.isEmpty() ? row.preview : row.title;
        TextView item = label(activity, (row.community.isEmpty() ? "" : "r/" + row.community + " · ")
                + row.type + (row.adult ? " · NSFW" : "") + "\n" + title);
        item.setMaxLines(4);
        item.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (Diagnostics.RECORDING) Diagnostics.watch(item, "lists.item");
        item.setOnClickListener(v -> {
            if (!owner.equals(PersonalLists.owner())) return;
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(row.route())).setPackage(activity.getPackageName()));
                SettingsPage.dismiss();
            } catch (RuntimeException error) { android.util.Log.w("Tweakbox", "List link unavailable"); }
        });
        results.addView(item);
        if (PersonalLists.HISTORY.equals(key) && PersonalListOptions.enabled(PersonalLists.ARCHIVED)
                && PersonalListOptions.enabled(PersonalLists.SAVED)) {
            TextView save = label(activity, string(activity, "save_local"));
            if (Diagnostics.RECORDING) Diagnostics.watch(save, "lists.save");
            save.setOnClickListener(v -> {
                if (!owner.equals(PersonalLists.owner())) return;
                PersonalLists.store(owner, PersonalLists.SAVED, java.util.Collections.singletonList(row), false);
                save.setText(string(activity, "save_requested"));
                save.setEnabled(false);
            });
            results.addView(save);
        }
    }

    private static TextView label(Activity a, String text) {
        TextView view = ChatSearchUi.text(a, "Body");
        view.setText(text);
        view.setTextColor(ChatSearchUi.color(a, "rdt_ds_color_tone1"));
        int pad = ChatSearchUi.dp(a, 16);
        view.setPaddingRelative(pad, pad, pad, pad);
        view.setBackgroundResource(ChatSearchUi.attribute(a, android.R.attr.selectableItemBackground));
        return view;
    }

    private static String string(Activity a, String key) { return a.getString(SettingsPage.string(a, key)); }
}
