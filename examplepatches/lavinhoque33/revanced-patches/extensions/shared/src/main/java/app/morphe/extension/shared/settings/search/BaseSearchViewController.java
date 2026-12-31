/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

/*
 * Copyright (C) 2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 *
 * Back-ported from ReVanced (originally based on anddea/revanced-patches):
 * https://github.com/ReVanced/revanced-patches
 *
 * This file is the product of multiple backports between ReVanced and RVX.
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-02.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.shared.settings.search;

import app.morphe.extension.shared.settings.preference.NewIndicatorSpan;

import app.morphe.extension.shared.settings.BaseActivityHook;

import static app.morphe.extension.shared.utils.ResourceUtils.getDrawableIdentifier;
import static app.morphe.extension.shared.utils.ResourceUtils.getIdIdentifier;
import static app.morphe.extension.shared.utils.ResourceUtils.getLayoutIdentifier;
import static app.morphe.extension.shared.utils.ResourceUtils.getStringIdentifier;
import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toolbar;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import app.morphe.extension.shared.patches.SettingsNamePatch;
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.ColorPickerPreference;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.preference.NoTitlePreferenceCategory;
import app.morphe.extension.shared.settings.preference.RvxSectionPreferenceCategory;
import app.morphe.extension.shared.settings.preference.ToolbarPreferenceFragment;
import app.morphe.extension.shared.ui.ShimmerTextView;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Abstract controller for managing the overlay search view in ReVanced settings.
 * Subclasses must implement app-specific preference handling.
 */
@SuppressWarnings("deprecation")
public abstract class BaseSearchViewController {
    protected final SearchView searchView;
    protected final EditText searchEditText;
    private final Runnable showKeyboard = this::showKeyboardIfActive;
    protected final FrameLayout searchContainer;
    protected FrameLayout overlayContainer;
    protected final Toolbar toolbar;
    protected final Activity activity;
    protected final ToolbarPreferenceFragment fragment;
    private final Window window;
    private final List<PreferenceScreen> pagePath;
    @Nullable
    private final Dialog pageDialog;
    private int originalSoftInputMode;
    @Nullable
    private Object nativeBackCallback;
    protected BaseSearchResultsAdapter searchResultsAdapter;
    private ListView searchResultsListView;
    private ShimmerTextView searchStatusView;
    protected final List<BaseSearchResultItem> allSearchItems;
    protected final List<BaseSearchResultItem> filteredSearchItems;
    protected final Map<String, BaseSearchResultItem> keyToSearchItem;
    protected final InputMethodManager inputMethodManager;
    protected SearchHistoryManager searchHistoryManager;
    protected boolean isSearchActive;
    protected boolean isShowingSearchHistory;
    private final SearchQueryPrivacy queryPrivacy = new SearchQueryPrivacy();
    private final RvxSettingsSearchToolbar searchToolbar;
    @Nullable
    private final Drawable searchIcon;
    private final AssistantQuerySession assistantQuery = new AssistantQuerySession();
    @Nullable
    private SearchAssistant searchAssistant;
    @Nullable
    private AiSearchIconDrawable assistantIcon;
    private List<SearchAssistant.Row> assistantRows = List.of();

    protected static final int MAX_SEARCH_RESULTS = 50; // Maximum number of search results displayed.
    private static final String GENERAL_SETTINGS_KEY = "revanced_preference_screen_general";
    private static final String MISC_SETTINGS_KEY = "revanced_preference_screen_misc";

    protected static final int ID_REVANCED_SEARCH_VIEW = getIdIdentifier("revanced_search_view");
    protected static final int ID_REVANCED_SEARCH_VIEW_CONTAINER = getIdIdentifier("revanced_search_view_container");
    protected static final int ID_REVANCED_SETTINGS_FRAGMENTS = getIdIdentifier("revanced_settings_fragments");
    public static final int DRAWABLE_REVANCED_SETTINGS_SEARCH_ICON =
            getDrawableIdentifier("revanced_settings_search_icon");
    private static final int LAYOUT_REVANCED_SETTINGS_SEARCH_BAR = getLayoutIdentifier("revanced_settings_search_bar");

    public static Drawable getSearchIconDrawable() {
        Drawable icon = ResourceUtils.getDrawable("revanced_settings_search_icon");
        if (icon == null) return null;
        Drawable mutated = icon.mutate();
        mutated.setTint(BaseThemeUtils.getAppForegroundColor());
        return mutated;
    }

    /** Puts the same search field over a dialog toolbar that is included in the activity layout. */
    public static FrameLayout wrapToolbarWithSearchBar(Toolbar toolbar) {
        FrameLayout frame = new FrameLayout(toolbar.getContext());
        ViewGroup.LayoutParams toolbarParams = toolbar.getLayoutParams();
        if (toolbarParams != null) frame.setLayoutParams(toolbarParams);

        frame.addView(toolbar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                toolbarParams == null ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT));
        LayoutInflater.from(toolbar.getContext()).inflate(LAYOUT_REVANCED_SETTINGS_SEARCH_BAR, frame);
        return frame;
    }

    @SuppressLint("DiscouragedApi")
    protected BaseSearchViewController(Activity activity, Toolbar toolbar, ToolbarPreferenceFragment fragment,
                                       List<PreferenceScreen> pagePath, @Nullable Dialog pageDialog,
                                       @Nullable BaseSearchViewController rootController) {
        this.activity = activity;
        this.toolbar = toolbar;
        this.fragment = fragment;
        this.pagePath = pagePath;
        this.pageDialog = pageDialog;
        this.window = pageDialog == null ? activity.getWindow() : pageDialog.getWindow();
        this.allSearchItems = rootController == null ? new ArrayList<>() : rootController.allSearchItems;
        this.keyToSearchItem = rootController == null ? new HashMap<>() : rootController.keyToSearchItem;
        this.filteredSearchItems = new ArrayList<>();
        this.inputMethodManager = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);

        View searchParent = pageDialog == null ? window.getDecorView() : (View) toolbar.getParent();
        searchContainer = searchParent.findViewById(ID_REVANCED_SEARCH_VIEW_CONTAINER);
        searchView = searchContainer.findViewById(ID_REVANCED_SEARCH_VIEW);
        searchEditText = searchView.findViewById(searchView.getResources().getIdentifier(
                "android:id/search_src_text", null, null));
        initializeSearchView();

        CharSequence title = toolbar.getTitle();
        if (TextUtils.isEmpty(title)) title = SettingsNamePatch.getSettingsName();
        searchIcon = createSearchIcon();
        searchToolbar = new RvxSettingsSearchToolbar(
                toolbar, title, formatSearchHint(title), BaseThemeUtils.getAppForegroundColor(),
                searchIcon, this::openSearch
        );
        searchToolbar.sizeSearchField(searchView);
        addToolbarShortcuts();
        if (pageDialog != null) searchContainer.setTag(this);
        setupListeners();
        if (toolbar.isAttachedToWindow()) {
            SettingsAssistantBridge.attach(activity, this);
        }
    }

    private String formatSearchHint(CharSequence title) {
        return String.format(getString("revanced_settings_search_title"), title);
    }

    private String getString(String name) {
        return toolbar.getResources().getString(getStringIdentifier(name));
    }

    /**
     * Initializes the search view with proper configurations, such as background, query hint, and RTL support.
     */
    private void initializeSearchView() {
        searchEditText.setImeOptions(searchEditText.getImeOptions() | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        searchView.setBackground(createBackgroundDrawable());
        searchView.setQueryHint(formatSearchHint(SettingsNamePatch.getSettingsName()));

        // Configure RTL support based on app language.
        AppLanguage appLanguage = BaseSettings.REVANCED_LANGUAGE.get();
        if (Utils.isRightToLeftLocale(appLanguage.getLocale())) {
            searchView.setTextDirection(View.TEXT_DIRECTION_RTL);
            searchView.setTextAlignment(View.TEXT_ALIGNMENT_INHERIT);
        }
    }

    /** Build the results and history only when this page first searches. */
    private void initializeOverlayContainer() {
        FrameLayout mainContainer = window.findViewById(
                pageDialog == null ? ID_REVANCED_SETTINGS_FRAGMENTS : android.R.id.content);
        // Use the current window's theme, especially for the Music settings dialog.
        Context context = mainContainer.getContext();
        overlayContainer = new FrameLayout(context);
        overlayContainer.setVisibility(View.GONE);
        overlayContainer.setClickable(true);
        overlayContainer.setBackgroundColor(BaseThemeUtils.getAppBackgroundColor());
        overlayContainer.setElevation(Utils.dipToPixels(8));

        // Container for search results.
        FrameLayout searchResultsContainer = new FrameLayout(context);
        searchResultsContainer.setVisibility(View.VISIBLE);

        // Create a ListView for the results.
        searchResultsListView = new ListView(context);
        searchResultsListView.setItemsCanFocus(true);
        searchResultsListView.setDivider(null);
        searchResultsListView.setDividerHeight(0);
        searchResultsAdapter = new BaseSearchResultsAdapter(context, filteredSearchItems, fragment, this);
        searchResultsListView.setAdapter(searchResultsAdapter);

        // Add results list into container.
        searchResultsContainer.addView(searchResultsListView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        searchStatusView = new ShimmerTextView(context);
        searchStatusView.setTextColor(BaseThemeUtils.getAppForegroundColor());
        searchStatusView.setTextSize(16);
        searchStatusView.setGravity(Gravity.CENTER);
        searchStatusView.setVisibility(View.GONE);
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        statusParams.topMargin = Utils.dipToPixels(16);
        searchResultsContainer.addView(searchStatusView, statusParams);

        // Add results container into overlay.
        overlayContainer.addView(searchResultsContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        mainContainer.addView(overlayContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
    }

    /**
     * Initializes the search history manager with the specified overlay container and listener.
     */
    private void initializeSearchHistoryManager() {
        searchHistoryManager = new SearchHistoryManager(overlayContainer.getContext(), overlayContainer, query -> {
            setSavedQuery(query, true);
            hideSearchHistory();
        });
    }

    protected boolean isSpecialPreferenceGroup(Preference preference) {
        return false;
    }

    // Abstract interface for preference fragments.
    public interface BasePreferenceFragment {
        PreferenceScreen getPreferenceScreenForSearch();

        android.view.View getView();

        Activity getActivity();
    }

    /**
     * Determines whether a preference should be included in the search index.
     *
     * @param preference   The preference to evaluate.
     * @param currentDepth The current depth in the preference hierarchy.
     * @param includeDepth The maximum depth to include in the search index.
     * @return True if the preference should be included, false otherwise.
     */
    protected boolean shouldIncludePreference(Preference preference, int currentDepth, int includeDepth) {
        return includeDepth <= currentDepth
                && !(preference instanceof PreferenceCategory)
                && !isSpecialPreferenceGroup(preference)
                && !(preference instanceof PreferenceScreen);
    }

    @Nullable
    public PreferenceScreen getSubPage() {
        return pagePath.isEmpty() ? null : pagePath.get(pagePath.size() - 1);
    }

    public boolean openSearchResultPage(List<PreferenceScreen> targetPath) {
        return fragment.openSearchResultPage(pagePath, targetPath);
    }

    /** Add shortcuts to the app's existing preference actions, not copies of the preferences. */
    protected void addToolbarShortcuts() {
    }

    protected final void addToolbarShortcut(String key, String title, String drawableName) {
        configureToolbarShortcut(toolbar.getMenu().add(""), title, drawableName,
                item -> fragment.activateSearchShortcut(pagePath, key));
    }

    protected final void configureToolbarShortcut(MenuItem item, String title, String drawableName,
                                                  MenuItem.OnMenuItemClickListener listener) {
        Drawable icon = ResourceUtils.getDrawable(drawableName).mutate();
        icon.setTint(BaseThemeUtils.getAppForegroundColor());

        item.setTitle(getString(title)).setIcon(icon);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        item.setOnMenuItemClickListener(listener);
    }

    /**
     * The icon of the search action of the toolbar, in the color of the toolbar.
     */
    protected Drawable createSearchIcon() {
        return getSearchIconDrawable();
    }

    /**
     * Configures listeners for the search view and toolbar navigation.
     */
    @SuppressLint("GestureBackNavigation") // Legacy dialogs also need a key listener.
    protected void setupListeners() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                try {
                    if (isSearchActive) {
                        submitSearchQuery(query, isOnDeviceSearchSelected(), queryPrivacy,
                                BaseSearchViewController.this::submitAssistantQuery);
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "onQueryTextSubmit failure", ex);
                }
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                try {
                    if (!isSearchActive) return true;

                    clearAssistantQuery();
                    String trimmedText = newText.trim();
                    queryPrivacy.onQueryChanged(trimmedText, isOnDeviceSearchSelected());
                    if (trimmedText.isEmpty()) {
                        // If empty query: show history.
                        hideSearchResults();
                        showSearchHistory();
                    } else {
                        // If has search text: hide history and show search results.
                        hideSearchHistory();
                        filterAndShowResults(newText);
                    }
                    if (searchAssistant != null) {
                        searchAssistant.onQueryChanged(trimmedText, false);
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "onQueryTextChange failure", ex);
                }
                return true;
            }
        });
        toolbar.setNavigationOnClickListener(view -> {
            if (isSearchActive) {
                closeSearch();
            } else if (pageDialog != null) {
                pageDialog.dismiss();
            } else {
                BaseActivityHook.closeSettings(activity);
            }
        });

        if (pageDialog != null) {
            pageDialog.setOnKeyListener((dialog, keyCode, event) -> {
                if (keyCode != KeyEvent.KEYCODE_BACK || !isSearchActive) return false;

                if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) {
                    handleBackPress();
                }
                return true;
            });
        }

        toolbar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                SettingsAssistantBridge.attach(activity, BaseSearchViewController.this);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (isSearchActive) closeSearch();
                if (searchAssistant != null) {
                    searchAssistant.onControllerDetached();
                    searchAssistant = null;
                    updateSearchIcon(false);
                }
            }
        });
    }

    /**
     * Initializes search data by collecting all searchable preferences from the fragment.
     * This method should be called after the preference fragment is fully loaded.
     * Runs on the UI thread to ensure proper access to preference components.
     */
    public void initializeSearchData() {
        PreferenceScreen screen = fragment.getPreferenceScreenForSearch();
        if (screen == null) return;

        allSearchItems.clear();
        keyToSearchItem.clear();
        collectSearchablePreferences(screen);
        for (BaseSearchResultItem item : allSearchItems) {
            if (item instanceof BaseSearchResultItem.PreferenceSearchItem prefItem) {
                String key = prefItem.preference.getKey();
                if (key != null) keyToSearchItem.put(key, item);
            }
        }
        setupPreferenceListeners();
    }

    /** Returns the searchable settings across all pages of the current app. Call on the UI thread. */
    public List<BaseSearchResultItem> getSearchItems() {
        return List.copyOf(allSearchItems);
    }

    public void setSearchAssistant(SearchAssistant assistant) {
        searchAssistant = assistant;
        updateSearchIcon(true);
    }

    /** Updates the toolbar and clears work belonging to a previously selected model. */
    public void updateSearchIcon(boolean animate) {
        clearAssistantQuery();

        if (isAssistantEnabled() && searchIcon != null) {
            if (assistantIcon == null) {
                assistantIcon = new AiSearchIconDrawable(searchIcon);
                searchToolbar.setIcon(assistantIcon);
            }
            if (animate && !isSearchActive && !searchAssistant.isGuideDismissed()) {
                assistantIcon.startPulse();
            }
        } else if (assistantIcon != null) {
            assistantIcon.cancelPulse();
            assistantIcon = null;
            searchToolbar.setIcon(searchIcon);
        }

        if (isSearchActive) {
            String query = getCurrentQuery();
            queryPrivacy.onQueryChanged(query, isOnDeviceSearchSelected());
            if (query.isEmpty()) {
                showSearchHistory();
            } else {
                onSearchDataChanged();
            }
        }
    }

    private boolean isAssistantEnabled() {
        return searchAssistant != null && searchAssistant.isEnabled();
    }

    /** Includes selected models that are not currently available or ready to run. */
    protected abstract boolean isOnDeviceSearchSelected();

    protected final boolean mayShareSearchQuery() {
        return queryPrivacy.mayShare();
    }

    static void submitSearchQuery(String query, boolean onDeviceSelected, SearchQueryPrivacy privacy,
                                  Consumer<String> submitAssistant) {
        String trimmedQuery = query.trim();
        if (trimmedQuery.isEmpty()) return;

        privacy.onQueryChanged(trimmedQuery, onDeviceSelected);
        SearchHistoryManager.saveSearchQuery(trimmedQuery);
        submitAssistant.accept(trimmedQuery);
    }

    private void submitAssistantQuery(String query) {
        if (!isAssistantEnabled()) return;

        if (!assistantRows.isEmpty()) {
            assistantRows = List.of();
            filterLocalResults(query);
        }
        assistantQuery.submit();
        searchAssistant.onQueryChanged(query, true);
    }

    private void clearAssistantQuery() {
        assistantQuery.invalidate();
        assistantRows = List.of();
    }

    /** Capture at submission and retain with asynchronous results; the query text alone can repeat. */
    public long getAssistantQueryToken() {
        return assistantQuery.token();
    }

    /** Updates the assistant section without invoking a semantic fallback or replacing ordinary matches. */
    public void setAssistantRows(long token, List<SearchAssistant.Row> rows) {
        if (!isSearchActive || !assistantQuery.accepts(token) || !isAssistantEnabled()) return;

        assistantRows = List.copyOf(rows);
        filterLocalResults(getCurrentQuery());
    }

    /** Refreshes the active page after a preference enters or leaves the shared index. */
    public void onSearchDataChanged() {
        if (!isSearchActive || isShowingSearchHistory) return;

        String query = getQuery();
        if (!query.trim().isEmpty()) filterLocalResults(query);
    }

    /**
     * Sets up listeners for preferences to keep search results in sync when preference values change.
     */
    protected void setupPreferenceListeners() {
        for (BaseSearchResultItem item : allSearchItems) {
            // Skip non-preference items.
            if (!(item instanceof BaseSearchResultItem.PreferenceSearchItem prefItem)) continue;
            Preference pref = prefItem.preference;

            if (pref instanceof ColorPickerPreference colorPref) {
                colorPref.setOnColorChangeListener((prefKey, newColor) -> {
                    BaseSearchResultItem.PreferenceSearchItem searchItem =
                            (BaseSearchResultItem.PreferenceSearchItem) keyToSearchItem.get(prefKey);
                    if (searchItem != null) {
                        searchItem.setColor(newColor);
                        fragment.refreshActiveSettingsSearch();
                    }
                });
            } else if (pref instanceof CustomDialogListPreference listPref) {
                ChainedPreferenceChangeListener.install(listPref, (preference, newValue) -> {
                    BaseSearchResultItem.PreferenceSearchItem searchItem =
                            (BaseSearchResultItem.PreferenceSearchItem) keyToSearchItem.get(preference.getKey());
                    if (searchItem == null) return true;

                    int index = listPref.findIndexOfValue(newValue.toString());
                    if (index >= 0) {
                        // Check if a static summary is set.
                        boolean isStaticSummary = listPref.getStaticSummary() != null;
                        if (!isStaticSummary) {
                            // Only update summary if it is not static.
                            CharSequence newSummary = listPref.getEntries()[index];
                            listPref.setSummary(newSummary);
                        }
                    }

                    searchItem.refreshHighlighting();
                    fragment.refreshActiveSettingsSearch();
                    return true;
                });
            }
        }
    }

    /**
     * Collects searchable preferences from a preference group.
     */
    protected void collectSearchablePreferences(PreferenceGroup group) {
        collectSearchablePreferences(group, "", List.of(), 0);
    }

    /**
     * Collects searchable preferences with separate display labels and actual screen identities.
     */
    private void collectSearchablePreferences(PreferenceGroup group, String parentPath,
                                              List<PreferenceScreen> parentScreens, int currentDepth) {
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference preference = group.getPreference(i);

            // Add to search results only if it is not a category, special group, or PreferenceScreen.
            if (shouldIncludePreference(preference, currentDepth, 1)) {
                allSearchItems.add(new BaseSearchResultItem.PreferenceSearchItem(
                        preference, parentPath, parentScreens));
            }

            if (preference instanceof RvxSectionPreferenceCategory section) {
                collectSearchablePreferences(section, parentPath, parentScreens, currentDepth);
                continue;
            }
            if (preference instanceof PreferenceGroup subGroup) {
                String newPath = parentPath;
                List<PreferenceScreen> newScreens = parentScreens;

                // Decorative groups affect the display label, never which dialog should open.
                if (!isSpecialPreferenceGroup(preference)
                        && !(preference instanceof NoTitlePreferenceCategory)) {
                    CharSequence title = NewIndicatorSpan.removeFrom(preference.getTitle());
                    if (!TextUtils.isEmpty(title)) {
                        newPath = TextUtils.isEmpty(parentPath)
                                ? title.toString()
                                : parentPath + " > " + title;
                    }
                }

                if (preference instanceof PreferenceScreen screen) {
                    newScreens = new ArrayList<>(parentScreens.size() + 1);
                    newScreens.addAll(parentScreens);
                    newScreens.add(screen);
                    newScreens = List.copyOf(newScreens);
                }

                collectSearchablePreferences(subGroup, newPath, newScreens, currentDepth + 1);
            }
        }
    }

    /**
     * Filters all search items based on the provided query and displays results in the overlay.
     * Applies highlighting to matching text and shows a "no results" message if nothing matches.
     */
    protected void filterAndShowResults(String query) {
        filterLocalResults(query);
    }

    /** Recomputes local matches without treating a rebuild or restored query as user input. */
    protected final boolean filterLocalResults(String query) {
        hideSearchHistory();
        String queryLower = Utils.normalizeTextToLowercase(query);

        List<BaseSearchResultItem> matched = new ArrayList<>();
        PreferenceScreen subPage = getSubPage();
        addMatches(matched, queryLower, subPage, 0);
        if (subPage != null) {
            addMatches(matched, queryLower, subPage, 1);
            addMatches(matched, queryLower, subPage, 2);
        }
        showMatchedResults(query, matched, null);
        return !matched.isEmpty();
    }

    private void addMatches(List<BaseSearchResultItem> matched, String queryLower,
                            @Nullable PreferenceScreen subPage, int priority) {
        for (BaseSearchResultItem item : allSearchItems) {
            if (matched.size() == MAX_SEARCH_RESULTS) break;
            if (SettingsSearchRanking.pagePriority(item, subPage) == priority && item.matchesQuery(queryLower)) {
                matched.add(item);
            }
        }
    }

    /**
     * Displays matches supplied by an app-specific fallback using the same preference rows,
     * dependency handling, grouping, and navigation behavior as the regular local search.
     *
     * @param query        The original user query used for text highlighting.
     * @param matched      The fallback-selected search items to display.
     * @param sectionTitle An optional heading inserted before the regular path groups.
     */
    protected final void showAlternativeSearchResults(String query, List<BaseSearchResultItem> matched,
                                                      CharSequence sectionTitle) {
        showMatchedResults(query, matched, sectionTitle);
    }

    /** Displays top-aligned, horizontally centered shimmering text during a search fallback. */
    protected final void showSearchStatus(CharSequence title) {
        for (BaseSearchResultItem item : filteredSearchItems) {
            item.clearHighlighting();
        }
        filteredSearchItems.clear();
        searchResultsAdapter.notifyDataSetChanged();
        searchResultsListView.setVisibility(View.GONE);
        searchStatusView.setText(title);
        searchStatusView.setVisibility(View.VISIBLE);
        searchStatusView.startShimmer();
        overlayContainer.setVisibility(View.VISIBLE);
    }

    /** Builds and displays search rows from an already selected list of settings. */
    private void showMatchedResults(String query, List<BaseSearchResultItem> matched,
                                    CharSequence sectionTitle) {
        hideSearchStatus();

        // Clear only previously visible items, not the entire settings catalog.
        for (BaseSearchResultItem item : filteredSearchItems) {
            item.clearHighlighting();
        }
        filteredSearchItems.clear();

        String queryLower = Utils.normalizeTextToLowercase(query);
        Pattern queryPattern = Pattern.compile(Pattern.quote(queryLower), Pattern.CASE_INSENSITIVE);

        for (BaseSearchResultItem item : matched) {
            item.applyHighlighting(queryPattern);
        }

        // Build filteredSearchItems, inserting parent enablers for disabled dependents.
        Set<String> addedParentKeys = new HashSet<>(2 * matched.size());
        for (BaseSearchResultItem item : matched) {
            if (item instanceof BaseSearchResultItem.PreferenceSearchItem prefItem) {
                String key = prefItem.preference.getKey();
                Setting<?> setting = (key != null) ? Setting.getSettingFromPath(key) : null;
                if (setting != null && !setting.isAvailable()) {
                    List<Setting<?>> parentSettings = setting.getParentSettings();
                    for (Setting<?> parentSetting : parentSettings) {
                        BaseSearchResultItem parentItem = keyToSearchItem.get(parentSetting.key);
                        if (parentItem != null && !addedParentKeys.contains(parentSetting.key)) {
                            if (!parentItem.matchesQuery(queryLower)) {
                                // Apply highlighting to parent items even if they don't match the query.
                                // This ensures they get their current effective summary calculated.
                                parentItem.applyHighlighting(queryPattern);
                                filteredSearchItems.add(parentItem);
                            }
                            addedParentKeys.add(parentSetting.key);
                        }
                    }
                }
                filteredSearchItems.add(item);
                if (key != null) {
                    addedParentKeys.add(key);
                }
            }
        }

        if (!filteredSearchItems.isEmpty()) {
            filteredSearchItems.sort(Comparator.comparingInt(BaseSearchViewController::getCategorySortOrder)
                    .thenComparing(item -> item.navigationPath));
            SettingsSearchRanking.currentPageFirst(filteredSearchItems, getSubPage());

            List<BaseSearchResultItem> displayItems = new ArrayList<>();
            if (!TextUtils.isEmpty(sectionTitle)) {
                displayItems.add(new BaseSearchResultItem.GroupHeaderItem(sectionTitle.toString()));
            }
            BaseSearchResultItem currentGroup = null;
            for (BaseSearchResultItem item : filteredSearchItems) {
                if (currentGroup == null || !item.navigationPath.equals(currentGroup.navigationPath)
                        || !item.screenPath.equals(currentGroup.screenPath)) {
                    displayItems.add(new BaseSearchResultItem.GroupHeaderItem(item.navigationPath, item.screenPath));
                    currentGroup = item;
                }
                displayItems.add(item);
            }
            filteredSearchItems.clear();
            filteredSearchItems.addAll(displayItems);
        }
        if (isAssistantEnabled()) {
            AssistantResultRows.prepend(filteredSearchItems, allSearchItems, assistantRows, queryPattern);
        }

        // Show "No results found" if search results are empty.
        if (filteredSearchItems.isEmpty()) {
            addNoResultsItem(
                    str("revanced_settings_search_no_results_title", query),
                    str("revanced_settings_search_no_results_summary")
            );
        }

        searchResultsAdapter.notifyDataSetChanged();
        overlayContainer.setVisibility(View.VISIBLE);
    }

    private void addNoResultsItem(CharSequence title, CharSequence summary) {
        Preference statusPreference = new Preference(activity);
        statusPreference.setKey("no_results_placeholder");
        statusPreference.setTitle(title);
        statusPreference.setSummary(summary);
        statusPreference.setSelectable(false);
        final int statusIcon = getStatusIconIdentifier();
        if (statusIcon != 0) {
            statusPreference.setIcon(statusIcon);
        }
        filteredSearchItems.add(new BaseSearchResultItem.PreferenceSearchItem(
                statusPreference, "", List.of()));
    }

    /**
     * The icon of the row that shows there are no results. It is a plain drawable, as the row does not tint it.
     *
     * @return The resource of the icon, or 0 for a row without one.
     */
    protected int getStatusIconIdentifier() {
        return DRAWABLE_REVANCED_SETTINGS_SEARCH_ICON;
    }

    /** Restores the results list and releases the loading animation when it is no longer visible. */
    private void hideSearchStatus() {
        searchStatusView.stopShimmer();
        searchStatusView.setVisibility(View.GONE);
        searchResultsListView.setVisibility(View.VISIBLE);
    }

    /**
     * Keeps General first and Miscellaneous last without depending on their localized titles.
     */
    private static int getCategorySortOrder(BaseSearchResultItem item) {
        if (item.hasScreenKey(GENERAL_SETTINGS_KEY)) return 0;
        if (item.hasScreenKey(MISC_SETTINGS_KEY)) return 2;
        return 1;
    }

    /**
     * Opens the search interface by showing the search view and hiding the menu item.
     * Configures the UI for search mode, shows the keyboard, and displays search suggestions.
     */
    protected void openSearch() {
        openSearch(true);
    }

    private void openSearch(boolean showIme) {
        if (isSearchActive) return;

        SettingsSearchNavigation.clearPendingEntryHighlight();
        if (overlayContainer == null) {
            initializeOverlayContainer();
            initializeSearchHistoryManager();
        }
        fragment.setActiveSettingsSearch(this);
        isSearchActive = true;
        if (assistantIcon != null) assistantIcon.cancelPulse();
        originalSoftInputMode = window.getAttributes().softInputMode;
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            nativeBackCallback = PredictiveBackHandler.register(window, this::handleBackPress);
        }

        searchToolbar.setSearching(true);
        searchContainer.setVisibility(View.VISIBLE);
        if (showIme) {
            searchEditText.requestFocus();
            searchEditText.post(showKeyboard);
        }
        showSearchHistory();
    }

    /**
     * Closes the search interface and restores the normal UI state.
     * Hides the overlay, clears search results, dismisses the keyboard, and removes highlighting.
     */
    public void closeSearch() {
        if (!isSearchActive) return;

        isSearchActive = false;
        fragment.clearActiveSettingsSearch(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && nativeBackCallback != null) {
            PredictiveBackHandler.unregister(window, nativeBackCallback);
            nativeBackCallback = null;
        }

        searchEditText.removeCallbacks(showKeyboard);
        hideKeyboard();
        searchView.setQuery("", false);
        searchView.clearFocus();
        searchContainer.setVisibility(View.GONE);
        searchToolbar.setSearching(false);
        // Window.setSoftInputMode(0) leaves the previously set mode when the native window
        // originally used the default, so restore the actual attributes.
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.softInputMode = originalSoftInputMode;
        window.setAttributes(attributes);

        hideAllOverlays();
        clearAssistantQuery();
        queryPrivacy.reset();
        if (searchAssistant != null) {
            searchAssistant.onSearchClosed();
        }
    }

    @Nullable
    public static BaseSearchViewController getDialogSearchController(Dialog dialog) {
        View searchContainer = dialog.findViewById(ID_REVANCED_SEARCH_VIEW_CONTAINER);
        return searchContainer == null ? null : (BaseSearchViewController) searchContainer.getTag();
    }

    public String getQuery() {
        return searchView.getQuery().toString();
    }

    public String getCurrentQuery() {
        return getQuery().trim();
    }

    /** Restores the visible overlay without automatically reopening the keyboard or calling Gemini. */
    public void restoreSearch(String query) {
        openSearch(false);
        setSavedQuery(query, false);
    }

    private void setSavedQuery(String query, boolean submit) {
        // Old history and saved Activity state contain text without model provenance.
        // Do not send it remotely even if the user now has on-device search turned off.
        if (!query.trim().isEmpty()) queryPrivacy.protect();
        searchView.setQuery(query, submit);
    }

    private void showKeyboardIfActive() {
        if (isSearchActive && searchEditText.hasFocus()) {
            inputMethodManager.showSoftInput(searchEditText, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void hideKeyboard() {
        IBinder token = searchEditText.getWindowToken();
        if (token != null) inputMethodManager.hideSoftInputFromWindow(token, 0);
    }

    /** The first system Back dismisses the IME; the next leaves search, not the settings page. */
    public boolean handleBackPress() {
        if (!isSearchActive) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsets insets = searchEditText.getRootWindowInsets();
            if (insets != null && insets.isVisible(WindowInsets.Type.ime())) {
                hideKeyboard();
                return true;
            }
        }
        closeSearch();
        return true;
    }

    /**
     * Shows the search history if enabled.
     */
    protected void showSearchHistory() {
        setAssistantHistoryHeader(isAssistantEnabled() ? searchAssistant.getHistoryHeaderView() : null);
    }

    /** Refreshes a guide while the empty search is open, independently of recent search history. */
    public void setAssistantHistoryHeader(@Nullable View header) {
        if (!isSearchActive || !getCurrentQuery().isEmpty()) return;

        if (searchHistoryManager.showSearchHistory(header)) {
            overlayContainer.setVisibility(View.VISIBLE);
            isShowingSearchHistory = true;
        } else {
            hideAllOverlays();
        }
    }

    /**
     * Hides the search history container.
     */
    protected void hideSearchHistory() {
        searchHistoryManager.hideSearchHistoryContainer();
        isShowingSearchHistory = false;
    }

    /**
     * Hides all overlay containers, including search results and history.
     */
    protected void hideAllOverlays() {
        hideSearchHistory();
        hideSearchResults();
    }

    /**
     * Hides the search results overlay and clears the filtered results.
     */
    protected void hideSearchResults() {
        hideSearchStatus();
        overlayContainer.setVisibility(View.GONE);
        for (BaseSearchResultItem item : filteredSearchItems) {
            item.clearHighlighting();
        }
        filteredSearchItems.clear();
        searchResultsAdapter.notifyDataSetChanged();
    }

    /**
     * Refreshes the search results display if the search is active and history is not shown.
     */
    public void refreshSearchResults() {
        if (isSearchActive && !isShowingSearchHistory) {
            searchResultsAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Gets the background color for search view components based on current theme.
     */
    @ColorInt
    public static int getSearchViewBackground() {
        return BaseThemeUtils.adjustColorBrightness(
                BaseThemeUtils.getDialogBackgroundColor(),
                BaseThemeUtils.isDarkModeEnabled() ? 1.11f : 0.95f
        );
    }

    /**
     * Creates a rounded background drawable for the main search view.
     */
    protected static GradientDrawable createBackgroundDrawable() {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(Utils.dipToPixels(28));
        background.setColor(getSearchViewBackground());
        return background;
    }

    /**
     * Return if a search is currently active.
     */
    public boolean isSearchActive() {
        return isSearchActive;
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class PredictiveBackHandler {
        static Object register(Window window, Runnable onBack) {
            OnBackInvokedCallback callback = onBack::run;
            window.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
            return callback;
        }

        static void unregister(Window window, Object callback) {
            window.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((OnBackInvokedCallback) callback);
        }
    }
}
