/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.content.Context;
import android.os.Bundle;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.SearchMatch;
import app.morphe.extension.pinedrama.settings.SearchText;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsSearchHistory;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.ImmediateAction;

/**
 * Indexing, alias lookup, scroll-position tracking, and row rendering helpers for HushPine's
 * in-settings search.
 */
@SuppressWarnings("deprecation")
final class SettingsSearchController {
    private static final String SEARCH_QUERY_STATE = "morphe_search_query";
    private static final String SEARCH_POSITION_STATE = "morphe_search_position";
    private static final String SEARCH_OFFSET_STATE = "morphe_search_offset";
    private static final String SEARCH_POSITION_QUERY_STATE = "morphe_search_position_query";

    /**
     * Bug report templates ask for "debug logs", and "debug" found nothing: Log diagnostics never
     * says the word. English stays searchable beside the translation, since that's the word the
     * templates and guides use.
     */
    static final String LOG_DIAGNOSTICS_KEYWORDS = "debug debugging logs logging";

    /**
     * Words people use for a feature that its row never says, by setting key. Title hits still
     * rank first, so an alias can't push an exact title down. Each alias needs a row in every
     * l10n table. The last four are words from the patch's name in Morphe that its row leaves out.
     */
    static final Map<String, String> SEARCH_ALIASES = Map.ofEntries(
            Map.entry(BaseSettings.DEBUG.key, LOG_DIAGNOSTICS_KEYWORDS),
            Map.entry(Settings.STOP_SEARCH_AUTOPLAY.key, "autoplay auto play"),
            Map.entry(Settings.PICTURE_IN_PICTURE.key, "picture in picture PiP"),
            Map.entry(Settings.HIDE_SEARCH_SUGGESTIONS.key, "search suggestions"),
            Map.entry(Settings.HIDE_INBOX_TAKO.key, "AI chat"),
            Map.entry(Settings.HIDE_CHAT_AI_REPLIES.key, "AI Tako"),
            Map.entry(Settings.DOWNLOAD_ORIGINAL_PHOTOS.key, "save photos"),
            Map.entry(Settings.DISABLE_ANALYTICS.key, "telemetry statistics"),
            Map.entry(Settings.HIDE_STORY_RINGS.key, "avatar rings"),
            Map.entry(Settings.HIDE_LIVE_RING.key, "avatar rings"),
            Map.entry(BaseSettings.SANITIZE_SHARING_LINKS.key, "sanitize sharing links"));

    private int searchPosition = -1;
    private int searchOffset;
    private String searchPositionQuery;

    static final class SearchResult implements SearchMatch.Row {
        final PineDramaPreferenceFragment.Section section;
        final String key;
        final String title;
        final String summary;
        final String category;
        /** Folded once when the index is built so per-keystroke filtering stays fast. */
        private final String normalized;
        /** The title alone, folded the same way, so a hit there ranks above a description hit. */
        private final String normalizedTitle;
        /** A plain switch, which the results flip where it stands instead of opening its page. */
        boolean flipsInPlace;
        /** The row's text without its choice labels, folded, to tell a hit on one of those apart. */
        private final String normalizedShown;
        /**
         * The names the row answers to without showing them (the English title behind a translated
         * one, the patches that own its setting), folded, one per line, or "" when there's none.
         */
        private String normalizedOther = "";

        SearchResult(PineDramaPreferenceFragment.Section section, String key, String title,
                String summary, String category) {
            this(section, key, title, summary, category, "");
        }

        SearchResult(PineDramaPreferenceFragment.Section section, String key, String title,
                String summary, String category, String keywords) {
            this(section, key, title, summary, category, keywords, "");
        }

        SearchResult(PineDramaPreferenceFragment.Section section, String key, String title,
                String summary, String category, String keywords, String choices) {
            this.section = section;
            this.key = key;
            this.title = title;
            this.summary = summary;
            this.category = category;
            String searched = title + " " + summary + " " + category + " " + keywords;
            this.normalizedShown = normalizeSearchText(searched);
            this.normalized = choices.isEmpty() ? normalizedShown : normalizeSearchText(searched + " " + choices);
            this.normalizedTitle = normalizeSearchText(title);
        }

        /** Another name for the row, which finds it after the rows that show what was typed. */
        void alsoFoundBy(String name) {
            String folded = normalizeSearchText(name == null ? "" : name);
            if (folded.isEmpty() || SearchMatch.isOneOf(normalizedOther, folded)) return;
            normalizedOther = normalizedOther.isEmpty() ? folded : normalizedOther + "\n" + folded;
        }

        /** Found by an option other than the chosen one, which only the row's dialog shows. */
        boolean foundByChoiceOnly(String query) {
            String folded = normalizeSearchText(query == null ? "" : query);
            return !folded.isEmpty() && normalized.contains(folded)
                    && !normalizedShown.contains(folded) && !normalizedOther.contains(folded);
        }

        String displaySummary() {
            if (summary.isEmpty()) {
                return category;
            }
            return category + " · " + summary;
        }

        @Override public String searchedText() {
            return normalized;
        }

        @Override public String titleText() {
            return normalizedTitle;
        }

        @Override public String otherNameText() {
            return normalizedOther;
        }
    }

    /** Forgets the recent searches where it stands, so it goes without the chevron. */
    private static final class ClearSearchHistoryRow extends Preference implements ImmediateAction {
        ClearSearchHistoryRow(Context context) {
            super(context);
        }

        @Override public boolean actsOnTap() {
            return true;
        }
    }

    void rememberPosition(ListView list, SettingsSearchInputPreference searchInput) {
        if (searchInput == null || list == null || list.getChildCount() == 0) return;
        searchPosition = list.getFirstVisiblePosition();
        searchOffset = list.getChildAt(0).getTop() - list.getPaddingTop();
        searchPositionQuery = searchInput.getQuery();
    }

    interface ListViewProvider { ListView get(); }
    interface InputProvider { SettingsSearchInputPreference get(); }
    interface QueryPicker { void onPick(String query); }

    void restorePosition(ListView list, ListViewProvider currentList, InputProvider currentInput) {
        int position = searchPosition;
        int offset = searchOffset;
        String query = searchPositionQuery;
        if (position < 0 || query == null) return;
        searchPosition = -1;
        list.post(() -> {
            SettingsSearchInputPreference input = currentInput.get();
            if (currentList.get() == list && input != null
                    && query.equals(input.getQuery()) && list.getCount() > 0) {
                list.setSelectionFromTop(Math.min(position, list.getCount() - 1), offset);
            }
        });
    }

    void saveState(Bundle outState, SettingsSearchInputPreference searchInput) {
        outState.putInt(SEARCH_POSITION_STATE, searchPosition);
        outState.putInt(SEARCH_OFFSET_STATE, searchOffset);
        outState.putString(SEARCH_POSITION_QUERY_STATE, searchPositionQuery);
        if (searchInput != null) {
            String query = searchInput.getQuery();
            if (!query.isEmpty()) outState.putString(SEARCH_QUERY_STATE, query);
        }
    }

    String restoreState(Bundle state) {
        if (state == null) return null;
        searchPosition = state.getInt(SEARCH_POSITION_STATE, -1);
        searchOffset = state.getInt(SEARCH_OFFSET_STATE);
        searchPositionQuery = state.getString(SEARCH_POSITION_QUERY_STATE);
        return state.getString(SEARCH_QUERY_STATE);
    }

    static void indexRows(List<SearchResult> results, PreferenceGroup group,
            PineDramaPreferenceFragment.Section section, String categoryTitle) {
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            Preference preference = group.getPreference(index);
            if (!preference.hasKey() || !preference.isSelectable()) {
                continue;
            }
            CharSequence title = preference.getTitle();
            if (title == null || title.length() == 0) {
                continue;
            }
            CharSequence summary = preference.getSummary();
            StringBuilder choices = new StringBuilder();
            if (preference instanceof ListPreference
                    && ((ListPreference) preference).getEntries() != null) {
                for (CharSequence choice : ((ListPreference) preference).getEntries()) {
                    choices.append(choice).append(' ');
                }
            }
            SearchResult result = new SearchResult(
                    section,
                    preference.getKey(),
                    title.toString(),
                    summary == null ? "" : summary.toString(),
                    categoryTitle,
                    searchKeywords(preference.getContext(), preference.getKey()),
                    choices.toString().trim()
            );
            result.flipsInPlace = flipsInPlace(preference);
            // A red ! switch is found by its red line too, which is how the notice's See them lists them.
            if (RowMarks.marked(preference)) result.alsoFoundBy(RowMarks.line(preference.getContext(), preference));
            results.add(result);
        }
    }

    static boolean addRecentSearches(Context context, PreferenceScreen searchScreen,
            List<Preference> searchRows,
            QueryPicker onPick,
            Runnable onRefreshEmpty) {
        List<String> recent = SettingsSearchHistory.recent();
        if (recent.isEmpty()) return false;
        int order = -700;
        Preference heading = new SectionHeadingPreference(context, "Recent searches");
        heading.setOrder(order++);
        searchRows.add(heading);
        searchScreen.addPreference(heading);
        for (String item : recent) {
            RecentSearchPreference row = new RecentSearchPreference(context, item,
                    onPick::onPick,
                    forgotten -> {
                        SettingsSearchHistory.remove(forgotten);
                        onRefreshEmpty.run();
                    });
            row.setOrder(order++);
            mark(row, SettingsIcons.SEARCH);
            searchRows.add(row);
            searchScreen.addPreference(row);
        }
        Preference clear = new ClearSearchHistoryRow(context);
        clear.setTitle(L10n.t(context, "Clear search history"));
        clear.setOrder(order);
        mark(clear, SettingsIcons.DELETE);
        clear.setOnPreferenceClickListener(preference -> {
            SettingsSearchHistory.clear();
            onRefreshEmpty.run();
            return true;
        });
        searchRows.add(clear);
        searchScreen.addPreference(clear);
        return true;
    }

    static void addSearchState(Context context, PreferenceScreen searchScreen,
            List<Preference> searchRows, String title, String summary) {
        Preference state = new Preference(context);
        state.setTitle(L10n.t(context, title));
        state.setSummary(L10n.t(context, summary));
        state.setSelectable(false);
        state.setOrder(-700);
        mark(state, SettingsIcons.SEARCH);
        searchRows.add(state);
        searchScreen.addPreference(state);
    }

    static boolean flipsInPlace(Preference preference) {
        return preference.getClass() == TogglePreference.class
                && preference.getOnPreferenceChangeListener() == null
                && preference.getDependency() == null
                && Setting.getSettingFromPath(preference.getKey()) instanceof BooleanSetting;
    }

    static String resultIcon(SearchResult result) {
        return SettingsIcons.forKey(result.key, result.section == null
                ? SettingsIcons.SETTINGS : SettingsIcons.forMenu(result.section.icon));
    }

    /** Setting key to the names its patches have in Morphe, built on the first search. */
    private static volatile Map<String, List<String>> patchNames;

    /**
     * The names of the patches that own the setting behind {@code key}, as Morphe lists them, so
     * typing a patch's name finds its rows. English only, like the patch list it comes from.
     */
    static List<String> patchNamesFor(String key) {
        Map<String, List<String>> names = patchNames;
        if (names == null) {
            names = new HashMap<>();
            for (String[] patch : PatchOwners.PATCHES) {
                for (int index = 1; index < patch.length; index++) {
                    List<String> owners = names.get(patch[index]);
                    if (owners == null) names.put(patch[index], owners = new ArrayList<>(1));
                    owners.add(patch[0]);
                }
            }
            patchNames = names;
        }
        List<String> found = key == null ? null : names.get(key);
        return found == null ? Collections.emptyList() : found;
    }

    static String searchKeywords(Context context, String key) {
        String aliases = SEARCH_ALIASES.get(key);
        if (aliases == null) return "";
        return aliases + " " + L10n.t(context, aliases);
    }

    static String normalizeSearchText(String value) {
        return SearchText.normalize(value);
    }

    private static Preference mark(Preference row, String icon) {
        row.setIcon(SettingsIcons.icon(row.getContext(), icon, ScreenColors.current().heading));
        return row;
    }
}
