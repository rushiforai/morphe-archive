/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Adds on-device suggestions without changing regular match ranking or holding stale preference rows. */
final class AssistantResultRows {
    private AssistantResultRows() {
    }

    static void prepend(List<BaseSearchResultItem> displayed, List<BaseSearchResultItem> index,
                        List<SearchAssistant.Row> rows, Pattern queryPattern) {
        if (rows.isEmpty()) return;

        List<BaseSearchResultItem> suggestions = new ArrayList<>(rows.size());
        BaseSearchResultItem previous = null;
        for (SearchAssistant.Row row : rows) {
            if (row.view != null) {
                suggestions.add(new BaseSearchResultItem.ViewItem(row.view));
                previous = null;
                continue;
            }
            BaseSearchResultItem item = resolve(index, row.item);
            if (item == null || displayed.contains(item) || suggestions.contains(item)) continue;

            if (!item.navigationPath.isEmpty() && (previous == null
                    || !item.navigationPath.equals(previous.navigationPath)
                    || !item.screenPath.equals(previous.screenPath))) {
                suggestions.add(new BaseSearchResultItem.GroupHeaderItem(item.navigationPath, item.screenPath));
            }
            item.applyHighlighting(queryPattern);
            suggestions.add(item);
            if (row.explanation != null) {
                suggestions.add(new BaseSearchResultItem.ViewItem(row.explanation));
            }
            previous = item;
        }
        displayed.addAll(0, suggestions);
    }

    @Nullable
    private static BaseSearchResultItem resolve(List<BaseSearchResultItem> index, @Nullable BaseSearchResultItem row) {
        if (!(row instanceof BaseSearchResultItem.PreferenceSearchItem previous)) return null;

        // A rebuilt index can contain a new result row for the same live Preference.
        for (BaseSearchResultItem item : index) {
            if (item instanceof BaseSearchResultItem.PreferenceSearchItem current
                    && current.preference == previous.preference) {
                return current;
            }
        }
        return null;
    }
}
