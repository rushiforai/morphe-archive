/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * The main page's groups, its bottom rows and the long list and grid follow HushGram's settings
 * screen, as HushThreads carries it at b23e5e6 (SettingsNavigation.java); NOTICE names both.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.database.DataSetObserver;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.preference.SwitchPreference;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.BaseSettings;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.Setting;
import app.hushpinterest.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushpinterest.extension.shared.settings.preference.ReopenSettingsAfterRestart;
import app.hushpinterest.extension.shared.settings.preference.SettingsSearch;

/**
 * A view of the complete preference model. The main page shows the categories as rows on cards in
 * five groups, or as a grid of tiles, then Report a problem, the long list and the grid on one
 * small card, Export and Import, what to do if your account gets suspended and Support
 * HushPinterest. A tap on a category opens its page: the category's tile and name, its rows, and
 * Reset to defaults at the end, with chips for the other categories under the search. Filtering
 * never removes preferences from their screen, so imports, dependencies, persistence and restart
 * notices still reach every page.
 */
@SuppressWarnings("deprecation")
final class SettingsNavigation extends BaseAdapter {
    private static final String STATE = "hushpinterest_navigation";
    /** Marks the Pause, Resume or Undo button placed under a status row's text, so a rebind replaces it. */
    private static final String STATUS_ACTION = "hushpinterest_status_action";
    /** On the main page: a new GitHub bug report with this install's versions filled in ({@link ReportProblemForm}). */
    static final String REPORT = "action_report_problem";
    /** On the main page: every setting on one long list, under its category's name. */
    static final String LIST_TOGGLE = "action_show_as_list";
    /** On the main page, under the long list's row: the categories as tiles ({@link CategoryGrid}), or as rows again. */
    static final String GRID_TOGGLE = "action_show_as_grid";
    /** If your account gets suspended, on the main page, and the help link that opens under it. */
    static final String SUSPENDED = "action_if_suspended";
    static final String SUSPENDED_HELP = "action_if_suspended_help";
    /** At the end of a category's page: its switches and picks back the way they started, with Undo under the page. */
    static final String RESET = "action_reset_page";
    /** Where the list, grid or category choice is kept: a way of looking, so no backup carries it. */
    static final String VIEW_STORE = "hushpinterest_settings_view";
    static final String LIST_VIEW = "list";
    static final String GRID_VIEW = "grid";
    private final HushPinterestPreferenceFragment page;
    private final SettingsDialog host;
    private final ListView list;
    private final int normalBottomPadding;
    private final PreferenceScreen screen;
    private final ListAdapter source;
    private final List<Section> sections = new ArrayList<>();
    private final List<Preference> visible = new ArrayList<>();
    private final Map<String, String> searchAliases;
    /** Every section's rows on the one page under their headings, instead of the categories. */
    private boolean listMode;
    /** The main page's categories as tiles, in place of their rows and group names. */
    private boolean gridMode;
    /** The names over the main page's groups of categories. */
    private final Preference[] groupLabels = new Preference[CategoryTiles.GROUPS];
    /** One per group, so a group's categories share one card. */
    private final Object[] groupCards = new Object[CategoryTiles.GROUPS];
    /** Report a problem, first of the main page's bottom rows. */
    private final Preference report;
    private final SettingsRows.Row listToggle;
    private final SettingsRows.Row gridToggle;
    /** The one row that holds every category's tile while the grid shows. */
    private final CategoryGrid grid;
    /** The category whose tile takes a screen reader's focus when Back brings the grid back. */
    @Nullable private String focusTile;
    private final SettingsRows.Row suspended;
    /** What to do when the account is suspended, open in place under its row. */
    private final List<Preference> suspendedSteps = new ArrayList<>();
    private final Preference suspendedHelp;
    private boolean suspendedOpen;
    /** The main page's last row, which opens HushPinterest's Ko-fi page in a browser. */
    private final Preference support;
    private final SettingsRows.Row reset;
    /** Keeps the shared fragment's restart toast off this screen, which shows Tap to apply changes instead. */
    private final AbstractPreferenceFragment.RestartFeedbackPresenter restartFeedback;
    private final Preference empty;
    /** The line a category or search page starts with while a pause applies to it. */
    private final Preference pageStatus;
    /** Whether that line is about Pause, and so carries Resume or Undo. */
    private boolean pageAction;
    /** Keep a status action from shortening this page and clamping its current scroll offset. */
    private int pageStatusHeight;
    private String route = "";
    private String query = "";
    /**
     * The row Back returns to. With a screen reader on it takes accessibility focus once it's back
     * on screen: on the S22 TalkBack otherwise held the whole screen, and the person's place in
     * the list was lost.
     */
    private Preference refocus;
    private int homePosition;
    private int homeOffset;
    /**
     * The page a search started on and where its list was. The search box is on every page and
     * searches all of them, and clearing it or Back goes back to that page at that place.
     */
    private String searchFrom = "";
    private int searchPosition;
    private int searchOffset;

    private final DataSetObserver changes = new DataSetObserver() {
        @Override public void onChanged() { rebuild(); }
        @Override public void onInvalidated() { rebuild(); }
    };

    SettingsNavigation(HushPinterestPreferenceFragment page, SettingsDialog host, Bundle saved) {
        this.page = page;
        this.host = host;
        screen = page.getPreferenceScreen();
        list = page.getView().findViewById(android.R.id.list);
        normalBottomPadding = list.getPaddingBottom();
        source = screen.getRootAdapter();
        Context context = screen.getContext();
        android.content.SharedPreferences looks = context.getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE);
        listMode = looks.getBoolean(LIST_VIEW, false);
        gridMode = looks.getBoolean(GRID_VIEW, false);
        searchAliases = localizedSearchAliases();
        // Stable English route IDs survive a locale change; the displayed names are localized.
        Set<PatchFamily> build = PatchFamily.inThisBuild();
        section("Feed", L10n.t("Feed"));
        section("Privacy", L10n.t("Privacy"));
        section("Pin actions", L10n.t("Pin actions"));
        section("Interface", L10n.t("Interface"));
        section("Links", L10n.t("Links"));
        section("Notifications", L10n.t("Notifications"));
        section("Pinterest's own settings", L10n.t("Pinterest's own settings"));
        section("Updates", L10n.t("Updates"));
        section("Pause, backup and diagnostics", L10n.t("Pause, backup and diagnostics"));
        section("About", L10n.t("About"));
        for (int group = 0; group < CategoryTiles.GROUPS; group++) {
            GroupLabel label = new GroupLabel(context);
            label.setTitle(CategoryTiles.groupTitle(group));
            groupLabels[group] = label;
            groupCards[group] = new Object();
        }
        report = link(context, L10n.t("Report a problem"),
                L10n.t("Opens a GitHub report with your versions and settings filled in. Add what happened."),
                SettingsIcons.BUG, CategoryTiles.ORANGE);
        report.setKey(REPORT);
        // What it does goes behind its "?", so the main page's bottom rows read as their names.
        ((SettingsRows.Row) report).explained = report.getSummary();
        report.setOnPreferenceClickListener(row -> { ReportProblemForm.open(row.getContext(), screen); return true; });
        listToggle = (SettingsRows.Row) link(context, L10n.t("Show all settings as a list"), null,
                SettingsIcons.MENU, CategoryTiles.GREY);
        listToggle.setKey(LIST_TOGGLE);
        // A tap changes the page at once, so the row goes without a chevron.
        listToggle.actsAtOnce = true;
        listToggle.setOnPreferenceClickListener(ignored -> { showAsList(true); return true; });
        gridToggle = (SettingsRows.Row) link(context, L10n.t("Show categories as a grid"), null,
                SettingsIcons.LAYOUT, CategoryTiles.GREY);
        gridToggle.setKey(GRID_TOGGLE);
        // It changes the page at once too, and says what the next tap shows.
        gridToggle.actsAtOnce = true;
        gridToggle.setOnPreferenceClickListener(ignored -> { showAsGrid(!gridMode); return true; });
        labelGridToggle();
        grid = new CategoryGrid(context, this::navigate);
        suspended = (SettingsRows.Row) link(context, L10n.t("If your account gets suspended"),
                L10n.t("What to do and how to appeal"), SettingsIcons.ABOUT, CategoryTiles.RED);
        suspended.setKey(SUSPENDED);
        // It opens in place, which its state and its chevron say, rather than going anywhere.
        suspended.actsAtOnce = true;
        suspended.unfolds = true;
        suspended.setOnPreferenceClickListener(ignored -> { setSuspendedOpen(!suspendedOpen); return true; });
        String[][] steps = {
                {SettingsIcons.BELL, L10n.t("Try to log in. Pinterest shows a notice that says why it turned your account off.")},
                {SettingsIcons.OPENING, L10n.t("Appeal from Pinterest's help page below, using the email on your account. "
                        + "Pinterest looks at it and gets back to you.")},
                {SettingsIcons.BLOCK, L10n.t("Don't make a new account while you wait, and ignore anyone who offers to get "
                        + "your account back for money.")},
                {SettingsIcons.SETTINGS, L10n.t("When you're back in, turn off the switches marked with a red ! if you'd "
                        + "rather not risk it again.")},
        };
        for (String[] step : steps) {
            SettingsRows.Row row = new SettingsRows.Row(context);
            row.setSummary(step[1]);
            row.setSelectable(false);
            row.setPersistent(false);
            row.setIcon(SettingsIcons.icon(context, step[0], palette().heading));
            suspendedSteps.add(row);
        }
        suspendedHelp = link(context, L10n.t("Open Pinterest's help page"),
                HushPinterestPreferenceFragment.SUSPENDED_HELP_ADDRESS, SettingsIcons.OPENING, 0);
        suspendedHelp.setKey(SUSPENDED_HELP);
        suspendedHelp.setOnPreferenceClickListener(row -> {
            HushPinterestPreferenceFragment.openSuspendedHelp(row.getContext());
            return true;
        });
        support = link(context, L10n.t("Support HushPinterest"), null, SettingsIcons.HEART, CategoryTiles.PINK);
        support.setKey(HushPinterestPreferenceFragment.SUPPORT);
        support.setOnPreferenceClickListener(row -> { HushPinterestPreferenceFragment.openSupport(row.getContext()); return true; });
        reset = new SettingsRows.Row(context);
        reset.setKey(RESET);
        reset.setPersistent(false);
        // A tap resets at once, with Undo under the page, so the row goes without a chevron.
        reset.actsAtOnce = true;
        reset.setTitle(L10n.t("Reset to defaults"));
        reset.setOnPreferenceClickListener(ignored -> { resetPage(); return true; });
        // Tap to apply changes comes as the switch flips, and the screen's live status reads its
        // count to a screen reader. This only keeps the shared fragment's toast off the screen.
        restartFeedback = (shown, message) -> { };
        AbstractPreferenceFragment.setRestartFeedbackPresenter(restartFeedback);
        empty = new SettingsRows.Row(context);
        empty.setTitle(L10n.t("No matching settings"));
        empty.setSummary(L10n.t("Try a different word or clear the search."));
        empty.setSelectable(false);
        empty.setPersistent(false);
        pageStatus = new SettingsRows.Row(context);
        pageStatus.setSelectable(false);
        pageStatus.setPersistent(false);
        Bundle state = saved == null ? null : saved.getBundle(STATE);
        if (state != null) {
            route = state.getString("route", "");
            query = state.getString("query", "");
            homePosition = state.getInt("homePosition");
            homeOffset = state.getInt("homeOffset");
            searchFrom = state.getString("searchFrom", "");
            searchPosition = state.getInt("searchPosition");
            searchOffset = state.getInt("searchOffset");
            suspendedOpen = state.getBoolean("suspended");
            // A route that names no page, such as "more" saved before More settings joined the
            // home page, opens home.
            if (selected() == null) route = "";
            if (sectionFor(searchFrom) == null) searchFrom = "";
        } else {
            // Nothing saved: the page the screen was asked to open on, such as the one a restart
            // from Tap to apply changes left.
            route = host.startPage();
            if (selected() == null) route = "";
        }
        source.registerDataSetObserver(changes);
        list.setAdapter(this);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Preference item = getItem(position);
            int original = originalPosition(item);
            if (original >= 0) {
                // PreferenceScreen indexes its OWN adapter, not the adapter on the ListView.
                screen.onItemClick(parent, view, original, source.getItemId(original));
            } else if (item.getOnPreferenceClickListener() != null) {
                item.getOnPreferenceClickListener().onPreferenceClick(item);
            }
        });
        rebuild();
        showPage();
        if (state != null) showAt(state.getInt("position"), state.getInt("offset"));
    }

    private void section(String id, String title) {
        for (Preference candidate : page.sections()) {
            if (!title.contentEquals(candidate.getTitle())) continue;
            Preference link = link(screen.getContext(), title, null, CategoryTiles.glyphOf(id), CategoryTiles.colorOf(id));
            link.setKey("section_" + id);
            link.setOnPreferenceClickListener(ignored -> { navigate(id); return true; });
            Hero hero = new Hero(screen.getContext(), id);
            hero.setTitle(title);
            sections.add(new Section(id, (PreferenceCategory) candidate, link, hero));
            return;
        }
    }

    /** Reviewed alternate words for actual setting keys, in this screen's current language. */
    static Map<String, String> localizedSearchAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put(Settings.DOWNLOAD_PINS.key, L10n.t("Save media"));
        aliases.put(Settings.HIDE_SEARCH_HISTORY.key, L10n.t("Recent searches autocomplete"));
        aliases.put(Settings.HIDE_NAV_NOTIFICATIONS.key, L10n.t("Activity alerts"));
        aliases.put(Settings.HIDE_HEADER_BUTTONS.key, L10n.t("Toolbar icons"));
        // Every black surface answers to the same words, so a build without one still finds the others.
        aliases.put(Settings.BLACK_BOTTOM_BAR.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_GESTURE_STRIP.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_COMMENTS.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_PIN_MENU.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_SAVE_SHEET.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_SHEETS.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_BOARDS.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_TOASTS.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.BLACK_BUTTONS.key, L10n.t("AMOLED dark theme"));
        aliases.put(Settings.HIDE_PIN_MENU_VISUAL_SEARCH.key, L10n.t("Reverse image search"));
        aliases.put(Settings.HIDE_PIN_MENU_PIN_BOOST.key, L10n.t("Boost pin"));
        return Collections.unmodifiableMap(aliases);
    }

    /**
     * A row this view adds: a main page row on a colored [tile] with its glyph in white, or with
     * [tile] 0 a line icon in the heading blue.
     */
    private static Preference link(Context context, String title, @Nullable String summary, String icon, int tile) {
        Preference row = new SettingsRows.Row(context);
        row.setTitle(title);
        row.setSummary(summary);
        row.setIcon(SettingsIcons.icon(context, icon, tile != 0 ? android.graphics.Color.WHITE : palette().heading));
        CategoryTiles.wear(row, tile);
        row.setPersistent(false);
        return row;
    }

    private Section selected() {
        return sectionFor(route);
    }

    private Section sectionFor(String id) {
        for (Section section : sections) if (section.id.equals(id)) return section;
        return null;
    }

    private CharSequence title() {
        Section section = selected();
        return section == null ? "HushPinterest" : section.category.getTitle();
    }

    /** Tells the dialog which page shows: the main page has its name and the notice, a category its own name. */
    private void showPage() {
        host.showPage(title(), selected() == null, query);
        host.showViewToggle(listMode);
    }

    boolean listMode() {
        return listMode;
    }

    /**
     * Shows every section's rows on the one page under their headings ([list]), or the categories,
     * and keeps the choice for the next time the screen opens. The list goes back to its top.
     */
    void showAsList(boolean list) {
        if (listMode == list) return;
        listMode = list;
        screen.getContext().getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE).edit().putBoolean(LIST_VIEW, list).apply();
        refocus = null;
        route = "";
        rebuild();
        showPage();
        host.expandHeader();
        showAt(0, 0);
    }

    boolean gridMode() {
        return gridMode;
    }

    /**
     * Shows the main page's categories as tiles ([grid]) or as rows on their group cards, and keeps
     * the choice for the next time the screen opens, as the list view is kept. The switch's own row
     * stays where it was on the screen, so the person sees what changed above it.
     */
    void showAsGrid(boolean grid) {
        if (gridMode == grid) return;
        int at = visible.indexOf(gridToggle);
        View bound = at < 0 ? null : list.getChildAt(at - list.getFirstVisiblePosition());
        int top = bound == null ? 0 : bound.getTop();
        gridMode = grid;
        screen.getContext().getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE).edit().putBoolean(GRID_VIEW, grid).apply();
        labelGridToggle();
        refocus = gridToggle;
        rebuild();
        if (bound != null) showAt(visible.indexOf(gridToggle), top);
    }

    /** The grid's switch names what a tap shows: the tiles, or the rows back. */
    private void labelGridToggle() {
        gridToggle.setTitle(gridMode ? L10n.t("Show categories as rows") : L10n.t("Show categories as a grid"));
        gridToggle.setIcon(SettingsIcons.icon(screen.getContext(), gridMode ? SettingsIcons.MENU : SettingsIcons.LAYOUT,
                android.graphics.Color.WHITE));
    }

    /** Whether If your account gets suspended is open on the main page. */
    boolean suspendedOpen() {
        return suspendedOpen;
    }

    /** Opens or folds If your account gets suspended, its row staying where it was. */
    void setSuspendedOpen(boolean open) {
        if (suspendedOpen == open) return;
        int at = visible.indexOf(suspended);
        View bound = at < 0 ? null : list.getChildAt(at - list.getFirstVisiblePosition());
        int top = bound == null ? 0 : bound.getTop();
        suspendedOpen = open;
        refocus = suspended;
        rebuild();
        if (bound != null) showAt(visible.indexOf(suspended), top);
    }

    /** The open category's id, or "" for the main page. */
    String route() {
        return route;
    }

    void navigate(String destination) {
        String from = route;
        refocus = null;
        rememberIndex();
        pageStatusHeight = 0;
        query = "";
        route = destination;
        if (selected() == null) route = "";
        Section came = sectionFor(from);
        // Back to the grid puts focus on the tile of the page it came from.
        focusTile = route.isEmpty() && came != null && gridMode && !listMode ? came.id : null;
        if (focusTile != null) refocus = grid;
        // A page opens with a screen reader on its name.
        Section target = selected();
        if (target != null) refocus = target.hero;
        // Undo belongs to the page it was for.
        host.hideUndo();
        rebuild();
        showPage();
        if (route.isEmpty() && came != null) {
            showAt(homePosition, homeOffset);
        } else {
            host.expandHeader();
            showAt(0, 0);
        }
        list.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);
    }

    boolean open(Preference preference) {
        for (Section section : sections) {
            if (preference != section.category && preference.getParent() != section.category) continue;
            navigate(section.id);
            // A link to one setting lands on its row rather than the top of a long page.
            int row = visible.indexOf(preference);
            if (row > 0) showAt(row, 0);
            return true;
        }
        return false;
    }

    void search(String text) {
        if (query.equals(text)) return;
        refocus = null;
        boolean starting = query.isEmpty();
        if (starting) {
            rememberIndex();
            searchFrom = route;
            View first = list.getChildAt(0);
            searchPosition = list.getFirstVisiblePosition();
            searchOffset = first == null ? 0 : first.getTop();
        }
        pageStatusHeight = 0;
        query = text;
        route = query.isEmpty() ? searchFrom : "";
        rebuild();
        // The page under the search follows; the field keeps its focus and keyboard.
        if (starting || query.isEmpty()) host.showTitle(title(), selected() == null);
        if (query.isEmpty()) showAt(searchPosition, searchOffset);
        else showAt(0, 0);
    }

    /**
     * Back ends a search and folds its field, back to where the page was; an open field with
     * nothing typed folds; then a category page goes back to the main page; with none of these the
     * screen closes. So one Back ends a search and the next leaves the page.
     */
    boolean back() {
        if (!query.isEmpty()) {
            search("");
            showPage();
            host.foldSearch();
            return true;
        }
        if (host.foldSearch()) return true;
        if (route.isEmpty()) return false;
        Section section = selected();
        pageStatusHeight = 0;
        host.hideUndo();
        // Every page opens from the main page, so Back goes there, to the place the list was left.
        route = "";
        boolean tiles = gridMode && !listMode;
        focusTile = tiles && section != null ? section.id : null;
        rebuild();
        showPage();
        showAt(homePosition, homeOffset);
        refocus = section == null ? null : tiles ? grid : section.link;
        return true;
    }

    /** Restarts Pinterest, which opens this screen again on the page showing, or the one a search started on. */
    void restartNow() {
        ReopenSettingsAfterRestart.restartInto(screen.getContext(), query.isEmpty() ? route : searchFrom);
    }

    /**
     * Reset to defaults: the open page's switches and picks back the way they started, through their
     * rows as a tap would go, so each is saved and a restart is noted where one is needed. Undo
     * under the page puts them back. Pause and Debug logging stay as they are, and so do typed
     * colors and words, picked files and backups, which aren't switches or picks.
     */
    void resetPage() {
        Section open = selected();
        if (open == null) return;
        Map<Preference, Object> before = new LinkedHashMap<>();
        collectChanged(open.category, before);
        if (before.isEmpty()) {
            Utils.showToastLong(L10n.t("This page is already at its defaults."));
            return;
        }
        for (Preference row : before.keySet()) page.putBack(row, page.defaultOf(row));
        host.showUndo(L10n.t("This page is back to its defaults."), () -> {
            for (Map.Entry<Preference, Object> row : before.entrySet()) page.putBack(row.getKey(), row.getValue());
            Utils.showToastLong(L10n.t("Settings restored."));
            // Undo goes with the press on it, so a screen reader goes back to Reset to defaults.
            list.post(() -> {
                View row = list.getChildAt(visible.indexOf(reset) - list.getFirstVisiblePosition());
                if (row != null) row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
            });
        });
    }

    /**
     * Shows [message] with the Undo Reset to defaults leaves under the page; a tap on Undo runs
     * [undo]. Switches Pinterest can see's Turn them all off leaves it.
     */
    void offerUndo(CharSequence message, Runnable undo) {
        host.showUndo(message, undo);
    }

    /** Whether [group] has a switch or pick Reset to defaults can reach. */
    private boolean resettable(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup && resettable((PreferenceGroup) row)) return true;
            if (page.resettable(row)) return true;
        }
        return false;
    }

    private void collectChanged(PreferenceGroup group, Map<Preference, Object> before) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) {
                collectChanged((PreferenceGroup) row, before);
            } else if (page.resettable(row) && !page.atDefault(row)) {
                before.put(row, page.valueOf(row));
            }
        }
    }

    private void showAt(int position, int offset) {
        host.placeList(list);
        // A header resize otherwise syncs the old page's visible children back over this
        // selection in touch mode. Rebind when changing pages; normal preference updates
        // still keep their current views and scroll position through notifyDataSetChanged.
        list.setAdapter(this);
        // A list bound afresh starts at its top. Asked for row 0 outside touch mode (a keyboard, a
        // screen reader) it goes to the first row that can be selected instead, and a page's name
        // or the status card, which can't be, ends up above the screen.
        if (position == 0 && offset >= 0) return;
        list.setSelectionFromTop(position, offset);
    }

    private void rememberIndex() {
        View first = list.getChildAt(0);
        int offset = first == null ? 0 : first.getTop();
        if (route.isEmpty() && query.isEmpty()) {
            homePosition = list.getFirstVisiblePosition();
            homeOffset = offset;
        }
    }

    void save(Bundle out) {
        Bundle state = new Bundle();
        state.putString("route", route);
        state.putString("query", query);
        state.putInt("homePosition", homePosition);
        state.putInt("homeOffset", homeOffset);
        state.putString("searchFrom", searchFrom);
        state.putInt("searchPosition", searchPosition);
        state.putInt("searchOffset", searchOffset);
        state.putBoolean("suspended", suspendedOpen);
        state.putInt("position", list.getFirstVisiblePosition());
        View first = list.getChildAt(0);
        state.putInt("offset", first == null ? 0 : first.getTop());
        out.putBundle(STATE, state);
    }

    void close() {
        source.unregisterDataSetObserver(changes);
        AbstractPreferenceFragment.clearRestartFeedbackPresenter(restartFeedback);
    }

    /**
     * A change that waits for a restart was made or taken back: Tap to apply changes comes or goes,
     * and the live status counts again.
     */
    void restartChanged() { rebuild(); }

    /** The words search looks through, kept for as long as the page is. */
    private final SettingsSearch.Texts searched = new SettingsSearch.Texts();

    private void rebuild() {
        int at = host.readPosition();
        Preference read = at < 0 || at >= visible.size() ? null : visible.get(at);
        visible.clear();
        List<String> terms = SettingsSearch.terms(query);
        Section selected = selected();
        // Export and Import wear green tiles among the main page's bottom rows, and their line
        // icons in their own category.
        boolean bottomCard = terms.isEmpty() && selected == null && !listMode;
        for (Preference backup : page.backupRows()) CategoryTiles.wear(backup, bottomCard ? CategoryTiles.GREEN : 0);
        if (!terms.isEmpty()) {
            for (Section section : sections) {
                boolean headingAdded = false;
                for (int i = 0; i < section.category.getPreferenceCount(); i++) {
                    Preference row = section.category.getPreference(i);
                    // Search only rows this build shows. An alias never creates an unavailable row.
                    // Text a row doesn't have adds nothing: a row with no summary used to carry the
                    // word "null" and come up for it.
                    if (!searched.match(terms, section.category.getTitle(), row.getTitle(),
                            row.getSummary(), searchAliases.get(row.getKey()), patchName(row))) continue;
                    if (!headingAdded) visible.add(section.category);
                    headingAdded = true;
                    visible.add(row);
                }
            }
            if (searched.match(terms, report.getTitle(), report.getSummary())) visible.add(report);
            boolean suspendedMatches = searched.match(terms, suspended.getTitle(), suspended.getSummary());
            List<Preference> steps = new ArrayList<>();
            for (Preference step : suspendedRows()) {
                if (suspendedMatches || searched.match(terms, step.getTitle(), step.getSummary())) steps.add(step);
            }
            if (suspendedMatches || !steps.isEmpty()) {
                visible.add(suspended);
                visible.addAll(steps);
            }
            // Ko-fi is a name, the same in every language.
            if (searched.match(terms, support.getTitle(), "Ko-fi")) visible.add(support);
            host.showResults(visible.size() - headings());
            if (visible.isEmpty()) visible.add(empty);
            else addPageStatus(0);
        } else if (selected != null) {
            visible.add(selected.hero);
            for (int i = 0; i < selected.category.getPreferenceCount(); i++) visible.add(selected.category.getPreference(i));
            if (resettable(selected.category)) visible.add(reset);
            // Under the page's name, as the main page's card would say it.
            addPageStatus(1);
        } else {
            // The card says why HushPinterest is paused, or that a pause waits for a restart, and
            // shows a newer release the release check found. Otherwise the header says it all.
            if (HushPinterestPause.isPaused() || HushPinterestPause.pausesNextStart(screen.getContext())
                    || ReleaseCheck.statusLine() != null) visible.add(screen.getPreference(0));
            if (listMode) {
                // The long list names each section over its rows, as search does.
                for (Section section : sections) {
                    if (section.category.getPreferenceCount() == 0) continue;
                    visible.add(section.category);
                    for (int i = 0; i < section.category.getPreferenceCount(); i++) visible.add(section.category.getPreference(i));
                }
            } else if (gridMode) {
                // One tile per category, in the order the group cards list them, standing in for
                // both the rows and the groups' names.
                List<CategoryGrid.Tile> tiles = new ArrayList<>();
                for (int group = 0; group < CategoryTiles.GROUPS; group++) {
                    for (Section section : sections) {
                        if (CategoryTiles.groupOf(section.id) != group) continue;
                        tiles.add(new CategoryGrid.Tile(section.id, section.link.getTitle()));
                    }
                }
                grid.show(tiles);
                visible.add(grid);
            } else {
                for (int group = 0; group < CategoryTiles.GROUPS; group++) {
                    boolean labelled = false;
                    for (Section section : sections) {
                        if (CategoryTiles.groupOf(section.id) != group) continue;
                        if (!labelled) visible.add(groupLabels[group]);
                        labelled = true;
                        visible.add(section.link);
                    }
                }
            }
            visible.add(report);
            if (!listMode) {
                visible.add(listToggle);
                visible.add(gridToggle);
                visible.addAll(page.backupRows());
            }
            visible.add(suspended);
            if (suspendedOpen) visible.addAll(suspendedRows());
            // Support stays last.
            visible.add(support);
        }
        showRestart();
        host.showChips(selected != null && terms.isEmpty() ? chips() : null, route, this::navigate);
        if (terms.isEmpty()) host.showResults(-1);
        // Undo can remove the entire status card. Reserve its former scroll range at the
        // bottom until navigation, without retaining a stale status row or changing choices.
        int bottom = normalBottomPadding + (visible.contains(pageStatus) ? 0 : pageStatusHeight);
        if (list.getPaddingBottom() != bottom) {
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), bottom);
        }
        // The list gives a screen reader's focus back by position. Once a card has come or gone
        // above, that's another row, so the reader is put back on its own.
        if (read != null && refocus == null && visible.indexOf(read) >= 0 && visible.indexOf(read) != at) {
            host.leaveRow();
            refocus = read;
        }
        notifyDataSetChanged();
    }

    /** The steps and the help link under If your account gets suspended. */
    private List<Preference> suspendedRows() {
        List<Preference> rows = new ArrayList<>(suspendedSteps);
        rows.add(suspendedHelp);
        return rows;
    }

    /**
     * A tab per category, for the strip at the top of a category page, group by group in the order
     * the main page's cards list them.
     */
    private List<CategoryStrip.Chip> chips() {
        List<CategoryStrip.Chip> chips = new ArrayList<>();
        for (int group = 0; group < CategoryTiles.GROUPS; group++) {
            for (Section section : sections) {
                if (CategoryTiles.groupOf(section.id) != group) continue;
                chips.add(new CategoryStrip.Chip(section.id, section.category.getTitle()));
            }
        }
        return chips;
    }

    /**
     * The name in Morphe Manager of the patch [row] belongs to, so search finds a switch by the name
     * it was picked by: its own switch's patch, or for a row that hangs off a switch, that switch's.
     * Null for a row no patch owns.
     */
    @Nullable
    static String patchName(Preference row) {
        String own = patchNameOf(row.getKey());
        return own != null ? own : patchNameOf(row.getDependency());
    }

    @Nullable
    private static String patchNameOf(@Nullable String key) {
        if (key == null) return null;
        for (PatchFamily family : PatchFamily.values()) {
            for (BooleanSetting setting : family.switches) if (setting.key.equals(key)) return family.patchName;
        }
        return null;
    }

    /**
     * Tap to apply changes under the page while a change waits for a restart, on whatever page is
     * showing, and the screen's live status with the count in words: every rebuild comes through
     * here, and only a new count is a change to read. The rows stay where they are as it comes
     * and goes.
     */
    private void showRestart() {
        Context context = screen.getContext();
        int count = ReopenSettingsAfterRestart.changesWaiting(context);
        host.showRestart(count > 0);
        host.showRestartStatus(count <= 0 ? null : L10n.quantity(context, count,
                "Restart Pinterest to apply this change", "Restart Pinterest to apply %1$d changes", count));
    }

    private int headings() {
        int count = 0;
        for (Preference item : visible) if (item instanceof PreferenceCategory) count++;
        return count;
    }

    /**
     * Puts a short line at [at] in search results or a category page while HushPinterest is paused
     * or a pause or its end waits for a restart, when the page shows a switch Pause reaches. On a
     * paused start the switches keep showing what was saved, which read as active without it.
     * Nothing here changes a saved choice. A restart owed for anything else is Tap to apply changes' to say.
     */
    private void addPageStatus(int at) {
        Context context = screen.getContext();
        boolean paused = HushPinterestPause.isPaused();
        boolean nextPaused = HushPinterestPause.pausesNextStart(context);
        pageAction = (paused || nextPaused) && showsPausable();
        if (!pageAction) return;
        pageStatus.setTitle(paused ? L10n.t("HushPinterest is paused") : L10n.t("HushPinterest is on"));
        // Worded like the Pause switch: Debug logging and what was set when patching stay in.
        pageStatus.setSummary(paused == nextPaused
                ? L10n.t("Until you resume, every switch but Debug logging acts as if it were off. "
                + "Changes made when you patched stay in.")
                : paused ? L10n.t("HushPinterest turns back on when Pinterest restarts.")
                : L10n.t("HushPinterest pauses when Pinterest restarts."));
        pageStatus.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette().summary : palette().heading));
        visible.add(at, pageStatus);
    }

    /** Whether the page shows a setting Pause answers for, or the Pause switch itself. */
    private boolean showsPausable() {
        for (Preference row : visible) {
            Setting<?> setting = row.hasKey() ? Setting.getSettingFromPath(row.getKey()) : null;
            if (setting != null && (!setting.isKeptWhenPaused() || setting == BaseSettings.PAUSED)) return true;
        }
        return false;
    }

    private int originalPosition(Preference item) {
        for (int i = 0; i < source.getCount(); i++) if (source.getItem(i) == item) return i;
        return -1;
    }

    @Override public int getCount() { return visible.size(); }
    @Override public Preference getItem(int position) { return visible.get(position); }
    @Override public long getItemId(int position) { return System.identityHashCode(getItem(position)); }
    @Override public boolean hasStableIds() { return true; }
    @Override public boolean areAllItemsEnabled() { return false; }
    @Override public boolean isEnabled(int position) { return getItem(position).isEnabled() && getItem(position).isSelectable(); }
    // Preference creates several incompatible layouts. Never recycle one kind into another.
    @Override public int getItemViewType(int position) { return IGNORE_ITEM_VIEW_TYPE; }

    @Override public View getView(int position, View recycled, ViewGroup parent) {
        Preference item = getItem(position);
        suspended.unfolded = suspendedOpen;
        View row = item.getView(null, parent);
        row.setTag(item);
        if (item == refocus) {
            // The column measures the list's first row with no height limit, and that row is never
            // put in the window, so the focus goes to the row that is. A page opens on its name,
            // which sits in the bar beside Back.
            row.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View attached) {
                    attached.removeOnAttachStateChangeListener(this);
                    if (refocus != item) return;
                    refocus = null;
                    View focus = item instanceof Hero ? host.barName()
                            : item == grid ? CategoryGrid.tileOf(attached, focusTile) : attached;
                    View target = focus == null ? attached : focus;
                    // Posted, it runs after this layout has finished placing the row.
                    attached.post(() -> target.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null));
                }

                @Override public void onViewDetachedFromWindow(View detached) {}
            });
        }
        // The grid's tiles are cards of their own, a group's name sits on the page over its card,
        // and a page's name over its rows.
        if (item instanceof Hero || item instanceof GroupLabel || item == grid) return row;
        if (!(item instanceof PreferenceCategory)) {
            Object group = group(item);
            boolean first = position == 0 || group(getItem(position - 1)) != group;
            boolean last = position + 1 == getCount() || group(getItem(position + 1)) != group;
            // A plain line its card would hold alone is a note on the page instead.
            if (ScreenColors.note(item, first, last)) palette().paintNote(row);
            else palette().paintSurface(row, item, first, last, ScreenColors.onMainPage(item));
        }
        if (item == suspended) bindSuspended(row);
        if (item == screen.getPreference(0)) {
            TextView title = row.findViewById(android.R.id.title);
            if (title != null) {
                title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18);
                title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            }
            palette().paintStatusSurface(row);
            bindStatus(row);
        }
        if (item == pageStatus) {
            palette().paintStatusSurface(row);
            row.setMinimumHeight(Math.max(row.getMinimumHeight(), pageStatusHeight));
            if (pageAction) bindAction(row, HushPinterestPause.isPaused(), HushPinterestPause.pausesNextStart(screen.getContext()), true);
        }
        return row;
    }

    /** If your account gets suspended says whether it's open, and a screen reader can open or fold it. */
    private void bindSuspended(View row) {
        boolean open = suspendedOpen;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) row.setStateDescription(L10n.t(open ? "Expanded" : "Collapsed"));
        row.setAccessibilityDelegate(new SettingsRows.RowSemantics(suspended, Button.class) {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                boolean shown = suspendedOpen;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) info.setStateDescription(L10n.t(shown ? "Expanded" : "Collapsed"));
                info.addAction(shown ? AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE
                        : AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND);
            }

            @Override public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
                if (action == AccessibilityNodeInfo.ACTION_EXPAND || action == AccessibilityNodeInfo.ACTION_COLLAPSE) {
                    setSuspendedOpen(action == AccessibilityNodeInfo.ACTION_EXPAND);
                    return true;
                }
                return super.performAccessibilityAction(host, action, arguments);
            }
        });
    }

    private void bindStatus(View row) {
        boolean nextPaused = HushPinterestPause.pausesNextStart(screen.getContext());
        boolean paused = HushPinterestPause.isPaused();
        TextView summary = row.findViewById(android.R.id.summary);
        if (!paused && !nextPaused && ReleaseCheck.statusLine() == null) {
            summary.setText(L10n.t("Your switches are working."));
        } else if (paused && nextPaused && HushPinterestPause.reason() == HushPinterestPause.Reason.SWITCH
                && !markerLeft()) {
            // A marker Resume couldn't remove keeps the card's own line, which says what to do.
            summary.setText(L10n.t("Your choices are saved. Tap Resume, then restart Pinterest."));
        }
        bindAction(row, paused, nextPaused, false);
    }

    /**
     * Pause, Resume or Undo in [row], whichever changes the next start. The list keeps its place,
     * so the page the button is on stays where it was.
     */
    private void bindAction(View row, boolean paused, boolean nextPaused, boolean pageStatusAction) {
        ViewGroup frame = row.findViewById(android.R.id.widget_frame);
        frame.removeAllViews();
        Button action = new Button(screen.getContext());
        action.setText(paused != nextPaused ? L10n.t("Undo") : nextPaused ? L10n.t("Resume") : L10n.t("Pause"));
        action.setAllCaps(false);
        action.setTextSize(14);
        action.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        action.setTextColor(palette().heading);
        android.graphics.drawable.GradientDrawable outline = new android.graphics.drawable.GradientDrawable();
        outline.setColor(android.graphics.Color.TRANSPARENT);
        outline.setStroke(dp(1), palette().heading);
        outline.setCornerRadius(dp(8));
        action.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(ScreenColors.half(palette().accent)), outline, null));
        action.setStateListAnimator(null);
        action.setElevation(0);
        action.setMinWidth(dp(48));
        action.setMinHeight(dp(48));
        action.setMinimumWidth(dp(48));
        action.setMinimumHeight(dp(48));
        action.setPadding(dp(12), 0, dp(12), 0);
        action.setOnClickListener(ignored -> {
            if (pageStatusAction) pageStatusHeight = Math.max(pageStatusHeight, row.getHeight());
            if (nextPaused) {
                page.resumeFromOverview();
            } else {
                Preference pause = page.findPreference(BaseSettings.PAUSED.key);
                if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(!nextPaused);
            }
            rebuild();
        });
        // The overview gives its status action a full line. At larger text sizes and on a narrow
        // screen, category notices do the same so the button never squeezes their explanation.
        TextView summary = row.findViewById(android.R.id.summary);
        if ((!pageStatusAction || ScreenColors.crowded(screen.getContext()))
                && summary != null && summary.getParent() instanceof android.widget.RelativeLayout) {
            android.widget.RelativeLayout.LayoutParams place = new android.widget.RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            place.addRule(android.widget.RelativeLayout.BELOW, android.R.id.summary);
            place.addRule(android.widget.RelativeLayout.ALIGN_PARENT_START);
            place.topMargin = dp(10);
            ViewGroup column = (ViewGroup) summary.getParent();
            View earlier = column.findViewWithTag(STATUS_ACTION);
            if (earlier != null) column.removeView(earlier);
            action.setTag(STATUS_ACTION);
            column.addView(action, place);
            frame.setVisibility(View.GONE);
            return;
        }
        frame.addView(action, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.setVisibility(View.VISIBLE);
    }

    private boolean markerLeft() {
        java.io.File marker = HushPinterestPause.markerFile(screen.getContext());
        return marker != null && marker.exists();
    }

    private int dp(int value) { return Math.round(value * screen.getContext().getResources().getDisplayMetrics().density); }

    /**
     * The rows that share one card: a group's categories, a section's rows, the list and grid
     * switches, Export with Import, and If your account gets suspended with what opens under it.
     * Anything else stands alone.
     */
    Object group(Preference item) {
        for (Section section : sections) if (section.link == item) return groupCards[CategoryTiles.groupOf(section.id)];
        if (item == suspended || suspendedSteps.contains(item) || item == suspendedHelp) return suspended;
        if (item == listToggle || item == gridToggle) return listToggle;
        if (item == screen.getPreference(0) || item == report || item == support
                || item == reset || item == grid || item instanceof GroupLabel) return item;
        if (item.getParent() != null) return item.getParent();
        return sections;
    }

    private static ScreenColors palette() { return ScreenColors.DEFAULT; }

    private static final class Section {
        final String id;
        final PreferenceCategory category;
        final Preference link;
        final Hero hero;
        Section(String id, PreferenceCategory category, Preference link, Hero hero) {
            this.id = id;
            this.category = category;
            this.link = link;
            this.hero = hero;
        }
    }

    /** The top of a category's page, named for it: a little room under the tabs ({@link PageHero}). */
    static final class Hero extends Preference {
        final String id;

        Hero(Context context, String id) {
            super(context);
            this.id = id;
            setSelectable(false);
            setPersistent(false);
        }

        @Override
        protected View onCreateView(ViewGroup parent) {
            return PageHero.build(getContext());
        }

        @Override
        protected void onBindView(View view) {
            // It has none of a row's parts to fill in.
        }
    }

    /** A group's name over its categories' card on the main page. */
    static final class GroupLabel extends Preference {
        GroupLabel(Context context) {
            super(context);
            setSelectable(false);
            setPersistent(false);
        }

        @Override
        protected void onBindView(View view) {
            super.onBindView(view);
            view.setAccessibilityHeading(true);
            SettingsRows.showAllText(view);
            View icon = view.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) ((View) icon.getParent()).setVisibility(View.GONE);
            ScreenColors.DEFAULT.paintGroupLabel(view);
        }
    }
}
