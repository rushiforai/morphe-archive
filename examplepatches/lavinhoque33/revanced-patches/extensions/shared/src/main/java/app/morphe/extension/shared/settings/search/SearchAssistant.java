/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.shared.settings.search;

import android.view.View;

import androidx.annotation.Nullable;

/**
 * Adds results of a smarter search, such as one that finds settings by meaning, above the
 * results of the settings search. All methods are called on the main thread.
 *
 * @see BaseSearchViewController#setSearchAssistant(SearchAssistant)
 */
public interface SearchAssistant {

    /**
     * A row of assistant results: a setting, or a view such as a heading or a message.
     */
    final class Row {
        @Nullable
        final BaseSearchResultItem item;
        @Nullable
        final View view;
        @Nullable
        final View explanation;

        private Row(@Nullable BaseSearchResultItem item, @Nullable View view, @Nullable View explanation) {
            this.item = item;
            this.view = view;
            this.explanation = explanation;
        }

        public static Row setting(BaseSearchResultItem item) {
            return setting(item, null);
        }

        /** The explanation follows the setting only if the setting is displayed as an assistant result. */
        public static Row setting(BaseSearchResultItem item, @Nullable View explanation) {
            return new Row(item, null, explanation);
        }

        public static Row view(View view) {
            return new Row(null, view, null);
        }
    }

    /**
     * @return If AI search is on, so the search icon shows the AI badge.
     */
    boolean isEnabled();

    /**
     * @return If the user closed the guide of the assistant. Then the search icon does not
     *         animate when the settings open, and the search bar glows briefly when tapped instead.
     */
    boolean isGuideDismissed();

    /**
     * Called each time the search opens.
     *
     * @return A view shown under the search bar above the recent searches, or null for none.
     */
    @Nullable
    View getHistoryHeaderView();

    /**
     * @param query     The trimmed query, empty if the search field was cleared.
     * @param submitted If the query was submitted, such as with the keyboard search button.
     */
    void onQueryChanged(String query, boolean submitted);

    void onSearchClosed();

    /** Releases this instance when its settings page is detached. */
    default void onControllerDetached() {
    }
}
