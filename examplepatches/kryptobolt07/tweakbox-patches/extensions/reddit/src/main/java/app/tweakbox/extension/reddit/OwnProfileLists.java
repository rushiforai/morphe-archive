package app.tweakbox.extension.reddit;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Adds native own-profile tabs for Hidden, Upvoted, and Downvoted, each backed by Reddit's
 * {@code HistoryFeedScreen} pinned to a fixed sort without mutating shared preferences.
 */
public final class OwnProfileLists {
    public static final String KEY_HIDDEN = "hidden_index";
    public static final String KEY_UPVOTED = "upvoted_index";
    public static final String KEY_DOWNVOTED = "downvoted_index";

    public static final String PANE_HIDDEN = "profile_hidden";
    public static final String PANE_UPVOTED = "profile_upvoted";
    public static final String PANE_DOWNVOTED = "profile_downvoted";

    public static final String ARG_SORT = "tweakbox_history_sort";

    private static final String TAG = "Tweakbox";
    private static final String LABEL_PREFIX = "tweakbox_reddit_settings_";

    private static final Map<Object, String> SORT_PROVIDERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, String> DATA_SOURCES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private OwnProfileLists() {}

    private static String paneName(Object tab) { return null; }
    public static void arrangeTabs(List<Object> list, boolean own) {
        try {
            final String owner = PersonalLists.owner();
            if (list == null || owner == null || SignedOutEntry.isLoggedOut()) return;
            final boolean custom = PersonalListOptions.custom(owner, own);
            if (!own && !custom) return;
            final List<String> order = PersonalListOptions.tabs(owner, own);
            if (own) for (String key : profileTabKeys(order)) {
                if (KEY_HIDDEN.equals(key)) {
                    addIfEnabled(list, KEY_HIDDEN, "search_hidden", "Hidden", PANE_HIDDEN);
                } else if (KEY_UPVOTED.equals(key)) {
                    addIfEnabled(list, KEY_UPVOTED, "search_upvoted", "Upvoted", PANE_UPVOTED);
                } else if (KEY_DOWNVOTED.equals(key)) {
                    addIfEnabled(list, KEY_DOWNVOTED, "search_downvoted", "Downvoted", PANE_DOWNVOTED);
                }
            }
            if (custom) ProfileTabOrder.arrange(list, order, tab -> ProfileTabOrder.profileKey(paneName(tab)));
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Failed to arrange profile tabs", failure);
        }
    }

    static List<String> profileTabKeys(List<String> order) {
        if (order == null || order.isEmpty()) return Collections.emptyList();
        final List<String> result = new ArrayList<>(3);
        for (String key : order) {
            if ((KEY_HIDDEN.equals(key) || KEY_UPVOTED.equals(key) || KEY_DOWNVOTED.equals(key))
                    && !result.contains(key)) {
                result.add(key);
            }
        }
        return result;
    }

    private static void addIfEnabled(
            List<Object> list,
            String optionKey,
            String labelSuffix,
            String fallbackLabel,
            String paneName
    ) {
        if (!PersonalListOptions.enabled(optionKey)) return;
        final Object tab = newTab(label(labelSuffix, fallbackLabel), paneName);
        if (tab != null) list.add(Math.max(0, list.size() - 1), tab);
    }

    public static String sortForPane(String paneName) {
        if (PANE_HIDDEN.equals(paneName)) return "HIDDEN";
        if (PANE_UPVOTED.equals(paneName)) return "UPVOTED";
        if (PANE_DOWNVOTED.equals(paneName)) return "DOWNVOTED";
        return null;
    }

    /** Creates a pinned HistoryFeedScreen for a custom own-profile pane, or returns null for native tabs. */
    public static Object createPinnedScreen(String paneName) {
        try {
            final String sortName = sortForPane(paneName);
            if (sortName == null) return null;
            final Bundle args = new Bundle();
            args.putString(ARG_SORT, sortName);
            return newHistoryScreen(args);
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Failed to create pinned profile tab screen", failure);
            return null;
        }
    }

    public static String pinnedSortOfScreen(Object screen) {
        if (screen == null) return null;
        try {
            final Bundle args = screenArgs(screen);
            return args == null ? null : args.getString(ARG_SORT);
        } catch (RuntimeException | LinkageError failure) {
            return null;
        }
    }

    public static boolean isPinnedScreen(Object screen) {
        return pinnedSortOfScreen(screen) != null;
    }

    public static void bindSortProvider(Object screen, Object sortProvider) {
        try {
            bindSortProviderWithSort(sortProvider, pinnedSortOfScreen(screen));
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Failed to bind pinned sort provider", failure);
        }
    }

    public static Object overrideSortState(Object sortProvider) {
        final String sortName = sortOfProvider(sortProvider);
        if (sortName == null) return null;
        try {
            return makeSortState(sortName);
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Failed to build pinned sort state", failure);
            return null;
        }
    }

    public static void bindDataSource(Object screen, Object dataSource) {
        try {
            bindDataSourceWithSort(dataSource, pinnedSortOfScreen(screen));
        } catch (RuntimeException | LinkageError failure) {
            Log.w(TAG, "Failed to bind pinned data source", failure);
        }
    }

    public static boolean isPinnedDataSource(Object dataSource) {
        return dataSource != null && DATA_SOURCES.containsKey(dataSource);
    }

    static void bindSortProviderWithSort(Object sortProvider, String sortName) {
        if (sortProvider != null && sortName != null) {
            SORT_PROVIDERS.put(sortProvider, sortName);
        }
    }

    static String sortOfProvider(Object sortProvider) {
        return sortProvider == null ? null : SORT_PROVIDERS.get(sortProvider);
    }

    static void bindDataSourceWithSort(Object dataSource, String sortName) {
        if (dataSource != null && sortName != null) {
            DATA_SOURCES.put(dataSource, sortName);
        }
    }

    static void clearBindingsForTest() {
        SORT_PROVIDERS.clear();
        DATA_SOURCES.clear();
    }

    private static String label(String suffix, String fallback) {
        final Context context = AppContext.get();
        if (context == null) return fallback;
        final int id = context.getResources().getIdentifier(
                LABEL_PREFIX + suffix, "string", context.getPackageName());
        return id == 0 ? fallback : context.getString(id);
    }

    private static Object newTab(String label, String paneName) {
        return null;
    }

    private static Object newHistoryScreen(Bundle args) {
        return null;
    }

    private static Bundle screenArgs(Object screen) {
        return null;
    }

    private static Object makeSortState(String sortName) {
        return null;
    }
}
