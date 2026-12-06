/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.filters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.mix.extension.syncforreddit.Fragments;

/** Sync's filter list screen: a switch on each keyword, and copying or removing several filters at once. */
@SuppressWarnings("unused")
public final class FilterList {
    /** Sync's mode number of the keyword list. */
    static final int KEYWORDS = 0;
    private static final String TOGGLE_TAG = "mix_filter_toggle";
    private static final String SELECT_ID = "mix_filter_select";

    private FilterList() {
    }

    /** Called as Sync shows a row of the list. */
    public static void bindRow(int mode, View row) {
        CheckBox toggle = row.findViewWithTag(TOGGLE_TAG);
        if (toggle == null) return;
        if (mode != KEYWORDS) {
            toggle.setVisibility(View.GONE);
            return;
        }
        TextView title = row.findViewById(row.getResources().getIdentifier(
                "fragment_filter_row_title", "id", row.getContext().getPackageName()));
        String keyword = title.getText().toString();
        toggle.setVisibility(View.VISIBLE);
        toggle.setOnCheckedChangeListener(null);
        toggle.setChecked(!KeywordFilters.off().contains(keyword));
        title.setAlpha(toggle.isChecked() ? 1f : 0.5f);
        toggle.setOnCheckedChangeListener((button, on) -> {
            KeywordFilters.setOn(keyword, on);
            title.setAlpha(on ? 1f : 0.5f);
        });
        // A tap anywhere on the row switches the keyword, and Sync's remove moves to a long press.
        row.setOnClickListener(view -> toggle.toggle());
        row.setOnLongClickListener(view -> {
            ListView list = (ListView) view.getParent();
            list.getOnItemClickListener().onItemClick(list, view, list.getPositionForView(view), 0);
            return true;
        });
    }

    /** Called first when a toolbar item is tapped. True when the tap was ours. */
    public static boolean onMenu(Object fragment, MenuItem item) {
        Activity activity = Fragments.activity(fragment);
        if (item.getItemId() != activity.getResources().getIdentifier(SELECT_ID, "id", activity.getPackageName())) {
            return false;
        }
        List<String> filters = new ArrayList<>(itemsNative(fragment));
        if (filters.isEmpty()) return true;
        String[] names = filters.toArray(new String[0]);
        Set<String> selected = new HashSet<>();
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Select filters")
                .setMultiChoiceItems(names, new boolean[names.length], (d, which, on) -> {
                    if (on) selected.add(names[which]);
                    else selected.remove(names[which]);
                    ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!selected.isEmpty());
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Copy", (d, which) -> copy(activity, selected.isEmpty() ? filters : picked(filters, selected)))
                .setPositiveButton("Remove", (d, which) -> {
                    for (String filter : selected) removeNative(fragment, filter);
                })
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false));
        dialog.show();
        return true;
    }

    /** The [filters] in [selected], in the list's order. */
    private static List<String> picked(List<String> filters, Set<String> selected) {
        List<String> picked = new ArrayList<>();
        for (String filter : filters) if (selected.contains(filter)) picked.add(filter);
        return picked;
    }

    /** Copies [filters] one per line, which the add dialog takes back in one go. */
    private static void copy(Activity activity, List<String> filters) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Activity.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Filters", String.join("\n", filters)));
        Toast.makeText(activity, filters.size() == 1 ? "Copied 1 filter" : "Copied " + filters.size() + " filters",
                Toast.LENGTH_SHORT).show();
    }

    // Bridges to Sync's filter screen, written during patching.

    /** Adds [filter] through Sync, which saves the list and refreshes the screen. */
    public static void addNative(Object fragment, String filter) {
        throw new UnsupportedOperationException();
    }

    public static ArrayList<String> itemsNative(Object fragment) {
        throw new UnsupportedOperationException();
    }

    /** Removes [filter] through Sync, which saves the list and refreshes the screen. */
    public static void removeNative(Object fragment, String filter) {
        throw new UnsupportedOperationException();
    }}
