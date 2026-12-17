/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import android.preference.PreferenceScreen;

import androidx.annotation.Nullable;

import java.util.Comparator;
import java.util.List;

@SuppressWarnings("deprecation")
final class SettingsSearchRanking {
    private SettingsSearchRanking() {
    }

    /** The root keeps ordinary search order. In a sub-page, show its own matches, then its subtree, then others. */
    static int pagePriority(BaseSearchResultItem item, @Nullable PreferenceScreen currentSubPage) {
        if (currentSubPage == null || item.containingSubPage() == currentSubPage) return 0;

        for (PreferenceScreen ancestor : item.screenPath) {
            if (ancestor == currentSubPage) return 1;
        }
        return 2;
    }

    static void currentPageFirst(List<BaseSearchResultItem> rows, @Nullable PreferenceScreen currentSubPage) {
        if (currentSubPage != null) {
            rows.sort(Comparator.comparingInt(item -> pagePriority(item, currentSubPage)));
        }
    }
}
