package io.github.slyakotdev.extension.logicgames;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ToggleButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Keep the original adapter and its swipe-to-reset behavior intact. */
final class Library extends BaseAdapter {
    private final Activity activity;
    private final ListView source;
    private final ArrayList<Integer> matches = new ArrayList<>();
    private final SharedPreferences prefs;
    private final Set<String> favorites;
    private final String[] titles;
    private final EditText query;
    private final ToggleButton starred;
    private final TextView empty;

    static void install(Activity a, View root) {
        View found = Play.find(root, "PuzzleListView");
        if (!(found instanceof ListView) || !(found.getParent() instanceof LinearLayout)) return;
        ListView original = (ListView) found;
        LinearLayout bar = Play.toolbar(a, original);
        TextView search = Play.action(a, "Search puzzles");
        TextView favorites = Play.action(a, "★ Favorites");
        Play.add(bar, search);
        Play.add(bar, favorites);
        search.setOnClickListener(v -> new Library(a, original, false));
        favorites.setOnClickListener(v -> new Library(a, original, true));
    }

    private Library(Activity a, ListView original, boolean favoritesOnly) {
        activity = a;
        source = original;
        prefs = Play.prefs(a);
        favorites = new HashSet<>(prefs.getStringSet("FavoritePuzzles", new HashSet<>()));
        ListAdapter adapter = source.getAdapter();
        titles = new String[adapter.getCount()];
        // Xamarin keeps the title on the bound row, not the Java adapter item.
        // Reuse one detached puzzle row and stop at the links to the developer's other
        // apps, which are listed last when QoL tweaks has not removed them.
        View row = null, header = null;
        for (int i = 0; i < titles.length; i++) {
            if (adapter.getItemViewType(i) == 0) {
                header = adapter.getView(i, header, source);
                String name = Play.text(header).toLowerCase(Locale.ROOT);
                if (name.contains("free games") || name.contains("free apps")) break;
                continue;
            }
            row = adapter.getView(i, row, source);
            TextView title = (TextView) Play.find(row, "CustomTextView");
            if (title != null) titles[i] = title.getText().toString();
        }
        AlertDialog.Builder builder = Play.dialog(a);
        LinearLayout panel = new LinearLayout(builder.getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = Play.dp(a, 12);
        panel.setPadding(pad, pad, pad, 0);
        LinearLayout controls = new LinearLayout(panel.getContext());
        query = new EditText(panel.getContext());
        query.setHint("Search puzzles");
        query.setSingleLine();
        controls.addView(query, new LinearLayout.LayoutParams(0, -2, 1f));
        starred = new ToggleButton(panel.getContext());
        starred.setTextOn("★ Saved");
        starred.setTextOff("☆ All");
        starred.setChecked(favoritesOnly);
        controls.addView(starred);
        panel.addView(controls);
        ListView list = new ListView(panel.getContext());
        empty = new TextView(panel.getContext());
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(pad, pad, pad, pad);
        panel.addView(empty);
        panel.addView(list, new LinearLayout.LayoutParams(-1, 0, 1f));
        list.setEmptyView(empty);
        list.setAdapter(this);
        starred.setOnCheckedChangeListener((v, checked) -> filter());
        query.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filter(); }
        });
        filter();
        AlertDialog dialog = builder.setView(panel).setNegativeButton("Close", null).create();
        list.setOnItemClickListener((parent, v, position, id) -> {
            int originalIndex = matches.get(position);
            dialog.dismiss();
            source.setSelection(originalIndex);
            source.performItemClick(v, originalIndex, adapter.getItemId(originalIndex));
        });
        dialog.show();
        dialog.getWindow().setLayout(-1, -2);
        dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (favoritesOnly) list.requestFocus();
    }

    private void filter() {
        String term = query.getText().toString().trim().toLowerCase(Locale.ROOT);
        matches.clear();
        for (int i = 0; i < titles.length; i++) {
            if (titles[i] != null && (!starred.isChecked() || favorites.contains(titles[i]))
                    && titles[i].toLowerCase(Locale.ROOT).contains(term)) matches.add(i);
        }
        empty.setText(starred.isChecked() && favorites.isEmpty()
                ? "Switch to All and tap a star to save a puzzle." : "No matching puzzles");
        notifyDataSetChanged();
    }

    @Override public int getCount() { return matches.size(); }
    @Override public String getItem(int i) { return titles[matches.get(i)]; }
    @Override public long getItemId(int i) { return matches.get(i); }

    @Override public View getView(int i, View recycled, ViewGroup parent) {
        LinearLayout row = (LinearLayout) recycled;
        int size = Play.dp(activity, 52);
        if (row == null) {
            row = new LinearLayout(parent.getContext());
            TextView name = new TextView(row.getContext());
            name.setTextSize(17);
            name.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(name, new LinearLayout.LayoutParams(0, size, 1f));
            TextView star = new TextView(row.getContext());
            star.setTextSize(25);
            star.setGravity(Gravity.CENTER);
            row.addView(star, size, size);
        }
        String title = getItem(i);
        ((TextView) row.getChildAt(0)).setText(title);
        TextView star = (TextView) row.getChildAt(1);
        boolean saved = favorites.contains(title);
        star.setText(saved ? "★" : "☆");
        star.setTextColor(saved ? 0xffde9817 : Color.GRAY);
        star.setContentDescription((saved ? "Remove from favorites " : "Add to favorites ") + title);
        star.setOnClickListener(v -> {
            if (!favorites.remove(title)) favorites.add(title);
            prefs.edit().putStringSet("FavoritePuzzles", new HashSet<>(favorites)).apply();
            filter();
        });
        return row;
    }
}
