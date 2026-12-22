/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Utils;

/**
 * A page to choose from a list: one entry (a tap chooses it and closes the page) or several (a tap marks an entry and
 * Done returns the marked ones). A long list gets a search field.
 */
final class MixPicker {
    private static final int SEARCH_FROM = 9;
    private static final int ROW_HEIGHT_DP = 60;
    private static final int MARKED = 0x334CAF50;

    record Entry(String id, String title, String subtitle) {}

    private MixPicker() {}

    static void choose(Activity activity, String title, List<Entry> entries, Consumer<Entry> onChosen) {
        show(activity, title, entries, null, onChosen, null);
    }

    static void chooseMany(Activity activity, String title, List<Entry> entries, Set<String> marked,
                           Consumer<Set<String>> onDone) {
        show(activity, title, entries, new HashSet<>(marked), null, onDone);
    }

    private static void show(Activity activity, String title, List<Entry> entries, @Nullable Set<String> marked,
                             @Nullable Consumer<Entry> onChosen, @Nullable Consumer<Set<String>> onDone) {
        Dialog dialog = MixViews.dialog(activity);
        LinearLayout page = MixViews.page(activity);
        EntriesAdapter adapter = new EntriesAdapter(activity, entries, marked);

        Button done = null;
        if (marked != null && onDone != null) {
            done = CustomDialog.createButton(activity, null, activity.getString(android.R.string.ok), () -> {
                dialog.dismiss();
                onDone.accept(marked);
            }, true, false);
        }
        page.addView(MixViews.header(activity, title, null, dialog, done));
        if (entries.size() >= SEARCH_FROM) {
            View search = CustomDialog.createSearchBar(activity, str("morphe_music_mixes_search"), adapter::search);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(Utils.dipToPixels(16), 0, Utils.dipToPixels(16), Utils.dipToPixels(8));
            page.addView(search, params);
        }

        ListView list = new ListView(activity);
        list.setDivider(null);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Entry entry = adapter.shown.get(position);
            if (marked != null) {
                if (!marked.add(entry.id())) marked.remove(entry.id());
                adapter.notifyDataSetChanged();
            } else if (onChosen != null) {
                dialog.dismiss();
                onChosen.accept(entry);
            }
        });
        page.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        MixViews.show(dialog, page);
    }

    private static final class EntriesAdapter extends BaseAdapter {
        private final Context context;
        private final List<Entry> all;
        @Nullable private final Set<String> marked;
        private List<Entry> shown;

        EntriesAdapter(Context context, List<Entry> entries, @Nullable Set<String> marked) {
            this.context = context;
            this.all = entries;
            this.shown = entries;
            this.marked = marked;
        }

        void search(String query) {
            String term = query.trim().toLowerCase(Locale.ROOT);
            if (term.isEmpty()) {
                shown = all;
            } else {
                List<Entry> matches = new ArrayList<>();
                for (Entry entry : all) {
                    if (entry.title().toLowerCase(Locale.ROOT).contains(term)
                            || entry.subtitle().toLowerCase(Locale.ROOT).contains(term)) matches.add(entry);
                }
                shown = matches;
            }
            notifyDataSetChanged();
        }

        @Override public int getCount() {
            return shown.size();
        }

        @Override public Object getItem(int position) {
            return shown.get(position);
        }

        @Override public long getItemId(int position) {
            return position;
        }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            Entry entry = shown.get(position);
            LinearLayout row = recycled instanceof LinearLayout view ? view : newRow();
            LinearLayout texts = (LinearLayout) row.getChildAt(0);
            ((TextView) texts.getChildAt(0)).setText(entry.title());
            TextView subtitle = (TextView) texts.getChildAt(1);
            subtitle.setText(entry.subtitle());
            subtitle.setVisibility(entry.subtitle().isEmpty() ? View.GONE : View.VISIBLE);

            boolean isMarked = marked != null && marked.contains(entry.id());
            row.setBackgroundColor(isMarked ? MARKED : 0);
            row.getChildAt(1).setVisibility(isMarked ? View.VISIBLE : View.INVISIBLE);
            return row;
        }

        private LinearLayout newRow() {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Utils.dipToPixels(20), 0, Utils.dipToPixels(16), 0);
            row.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Utils.dipToPixels(ROW_HEIGHT_DP)));

            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(MixViews.text(context, 16, true, MixViews.foreground()));
            texts.addView(MixViews.text(context, 13, false, MixViews.muted()));
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            // The mark of a chosen entry sits at the right end of the row.
            TextView mark = MixViews.text(context, 18, true, MixViews.foreground());
            mark.setText("\u2713");
            row.addView(mark);
            return row;
        }
    }
}
