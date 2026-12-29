/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40e (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * The main page and category pages follow HushGram's settings screen
 * (https://github.com/SysAdminDoc/HushGram, HushgramPreferenceFragment.java and SettingsDialog.java).
 */
package app.morphe.extension.hushthreads.settings;

import android.content.Context;
import android.database.DataSetObserver;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.HushThreadsPause;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.ReopenSettingsAfterRestart;

/**
 * A view of the complete preference model. The main page shows the categories as rows on cards in
 * groups, or as a grid of tiles, then Report a problem, the long list and the grid on one small
 * card, Export and Import, what to do if your account gets suspended and Support HushThreads. A
 * tap on a category opens its page, with chips for the other categories under the search.
 * Filtering never removes preferences from their screen, so imports, dependencies, persistence and
 * restart notices still reach every page.
 */
@SuppressWarnings("deprecation")
final class SettingsNavigation extends BaseAdapter {
    private static final String STATE = "hushthreads_navigation";
    /** What a restart from the screen keeps of it: the page, the search and the list's place. */
    private static final String RESTART_STATE = "hushsettings://accordion";
    /** Marks the Pause, Resume or Undo button placed under a status row's title, so a rebind replaces it. */
    private static final String STATUS_ACTION = "hushthreads_status_action";
    /** On the main page: a new GitHub bug report with this install's versions filled in ({@link ReportProblemForm}). */
    static final String REPORT = "action_report_problem";
    /** On the main page: every setting on one long list, under its category's name. */
    static final String LIST_TOGGLE = "action_show_as_list";
    /** On the main page, under the long list's row: the categories as tiles ({@link CategoryGrid}), or as rows again. */
    static final String GRID_TOGGLE = "action_show_as_grid";
    /** On a category page, under its rows: its switches back the way they started, with Undo. */
    static final String RESET = "action_reset_page";
    /** If your account gets suspended, on the main page, and the help link that opens under it. */
    static final String SUSPENDED = "action_if_suspended";
    static final String SUSPENDED_HELP = "action_if_suspended_help";
    /** Where the list, grid or category choice is kept: a way of looking, so no backup carries it. */
    static final String VIEW_STORE = "hushthreads_settings_view";
    static final String LIST_VIEW = "list";
    static final String GRID_VIEW = "grid";
    private final HushThreadsPreferenceFragment page;
    private final SettingsDialog host;
    private final ListView list;
    private final PreferenceScreen screen;
    private final ListAdapter source;
    private final List<Section> sections = new ArrayList<>();
    private final List<Preference> visible = new ArrayList<>();
    /** Every section's rows on the one page under their headings, instead of the categories. */
    private boolean listMode;
    /** The main page's categories as tiles, in place of their rows and group names. */
    private boolean gridMode;
    /** The names over the main page's groups of categories. */
    private final Preference[] groupLabels = new Preference[CategoryTiles.GROUPS];
    /** One per group, so a group's categories share one card. */
    private final Object[] groupCards = new Object[CategoryTiles.GROUPS];
    private final Preference report;
    private final HushThreadsPreferenceFragment.Row listToggle;
    private final HushThreadsPreferenceFragment.Row gridToggle;
    /** The one row that holds every category's tile while the grid shows. */
    private final CategoryGrid grid;
    /** The category whose tile takes a screen reader's focus when Back brings the grid back. */
    @Nullable private String focusTile;
    private final HushThreadsPreferenceFragment.Row suspended;
    /** What to do when the account is suspended, open in place under its row. */
    private final List<Preference> suspendedSteps = new ArrayList<>();
    private final Preference suspendedHelp;
    private boolean suspendedOpen;
    /** The last row of the main page: HushThreads' Ko-fi page, in a browser. */
    private final Preference supportProject;
    private final HushThreadsPreferenceFragment.Row reset;
    /** The build this is, in small type under everything else. */
    private final Preference buildDetails;
    private final Preference empty;
    /** The line search results start with while a pause applies to them. */
    private final Preference pageStatus;
    /** Whether that line is showing, with its Resume or Undo. */
    private boolean pageAction;
    /** Keeps the shared fragment's restart toast off this screen, which shows Tap to apply changes instead. */
    private final AbstractPreferenceFragment.RestartFeedbackPresenter restartFeedback;
    /** The navigation state at the last rebuild, so live row updates keep the list's place. */
    private String rebuiltPage;
    /** The open category's id, or "" for the main page. */
    private String route = "";
    private String query = "";
    /**
     * The row that takes accessibility focus once it's back on screen: a page's own name after it
     * opens, or the category's row after Back. On the S22 TalkBack otherwise held the whole
     * screen, and the person's place in the list was lost.
     */
    private Preference refocus;
    /** Where the page was before a search, for when the search is cleared. */
    private int homePosition;
    private int homeOffset;
    private String homeAnchor = "";
    /** Where the main page was before a category opened, for Back. */
    private int backPosition;
    private int backOffset;
    private String backAnchor = "";
    private Preference pendingAnchor;
    private int pendingOffset;

    /**
     * Row changes rebuild once, on the next main-thread turn. An import flips every changed switch
     * in one message, and a rebuild per switch re-ran search over every row each time.
     */
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean rebuildPosted;
    private final Runnable postedRebuild = this::rebuild;
    /** True once a restart change has rebuilt the list in this main-thread turn. */
    private boolean restartShownThisTurn;
    private final Runnable endOfRestartTurn = () -> restartShownThisTurn = false;
    private final DataSetObserver changes = new DataSetObserver() {
        @Override public void onChanged() { rebuildSoon(); }
        @Override public void onInvalidated() { rebuildSoon(); }
    };

    SettingsNavigation(HushThreadsPreferenceFragment page, SettingsDialog host, Bundle saved) {
        this.page = page;
        this.host = host;
        screen = page.getPreferenceScreen();
        list = page.getView().findViewById(android.R.id.list);
        source = screen.getRootAdapter();
        Context context = screen.getContext();
        android.content.SharedPreferences looks = context.getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE);
        listMode = looks.getBoolean(LIST_VIEW, false);
        gridMode = looks.getBoolean(GRID_VIEW, false);
        // Stable English route IDs survive a locale change; the displayed names are localized.
        // What Threads users change most comes first within each group.
        section("Feed", L10n.t("Feed"), feedDetail());
        section("Privacy", L10n.t("Privacy"), L10n.t("Tracking in links and analytics uploads"));
        section("Comments", L10n.t("Comments"), commentsDetail());
        section("Downloads", L10n.t("Downloads"), L10n.t("Photos and videos you save from posts"));
        section("Posts", L10n.t("Posts"), postsDetail());
        section("Appearance", L10n.t("Appearance"), null);
        section("Links", L10n.t("Links"), null);
        section("Updates", L10n.t("Updates"), null);
        section("Set when you patched", L10n.t("Set when you patched"), null);
        section("Pause, backup and diagnostics", L10n.t("Pause, backup and diagnostics"), null);
        section("About", L10n.t("About"), null);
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
        report.setOnPreferenceClickListener(row -> { ReportProblemForm.open(row.getContext(), screen); return true; });
        listToggle = (HushThreadsPreferenceFragment.Row) link(context, L10n.t("Show all settings as a list"), null,
                SettingsIcons.MENU, CategoryTiles.GREY);
        listToggle.setKey(LIST_TOGGLE);
        // A tap changes the page at once, so the row goes without a chevron.
        listToggle.actsAtOnce = true;
        listToggle.setOnPreferenceClickListener(ignored -> { showAsList(true); return true; });
        gridToggle = (HushThreadsPreferenceFragment.Row) link(context, L10n.t("Show categories as a grid"), null,
                SettingsIcons.LAYOUT, CategoryTiles.GREY);
        gridToggle.setKey(GRID_TOGGLE);
        // It changes the page at once too, and says what the next tap shows.
        gridToggle.actsAtOnce = true;
        gridToggle.setOnPreferenceClickListener(ignored -> { showAsGrid(!gridMode); return true; });
        labelGridToggle();
        grid = new CategoryGrid(context, this::navigate);
        suspended = (HushThreadsPreferenceFragment.Row) link(context, L10n.t("If your account gets suspended"),
                L10n.t("What to do and how to appeal"), SettingsIcons.ABOUT, CategoryTiles.RED);
        suspended.setKey(SUSPENDED);
        // It opens in place, which its state says, rather than going anywhere.
        suspended.actsAtOnce = true;
        suspended.setOnPreferenceClickListener(ignored -> { setSuspendedOpen(!suspendedOpen); return true; });
        String[][] steps = {
                {SettingsIcons.OPENING, L10n.t("Open Threads or threads.com, sign in and follow the steps on the "
                        + "suspension screen. It says how long you have to appeal.")},
                {SettingsIcons.PERSON, L10n.t("It may ask for a video selfie or a photo of your ID. That's Meta's normal check.")},
                {SettingsIcons.BLOCK, L10n.t("Don't make a new account while you wait, and ignore anyone who offers to get "
                        + "your account back for money.")},
                {SettingsIcons.SETTINGS, L10n.t("When you're back in, turn off the switches marked with a red ! if you'd "
                        + "rather not risk it again.")},
        };
        for (String[] step : steps) {
            HushThreadsPreferenceFragment.Row row = new HushThreadsPreferenceFragment.Row(context);
            row.setSummary(step[1]);
            row.setSelectable(false);
            row.setPersistent(false);
            row.setIcon(SettingsIcons.icon(context, step[0], palette().heading));
            suspendedSteps.add(row);
        }
        suspendedHelp = link(context, L10n.t("Open Threads' help page"), HushThreadsPreferenceFragment.SUSPENDED_HELP_ADDRESS,
                SettingsIcons.OPENING, 0);
        suspendedHelp.setKey(SUSPENDED_HELP);
        suspendedHelp.setOnPreferenceClickListener(row -> {
            HushThreadsPreferenceFragment.openSuspendedHelp(row.getContext());
            return true;
        });
        supportProject = link(context, L10n.t("Support HushThreads"), null, SettingsIcons.HEART, CategoryTiles.PINK);
        supportProject.setKey(HushThreadsPreferenceFragment.SUPPORT);
        supportProject.setOnPreferenceClickListener(row -> { HushThreadsPreferenceFragment.openSupport(row.getContext()); return true; });
        reset = new HushThreadsPreferenceFragment.Row(context);
        reset.setKey(RESET);
        reset.setPersistent(false);
        // It acts at once, with Undo after, so it goes without a chevron. Its name alone, in the
        // heading blue, says it's the page's action (2026-12-28).
        reset.actsAtOnce = true;
        reset.setTitle(L10n.t("Reset to defaults"));
        reset.setOnPreferenceClickListener(ignored -> { resetPage(); return true; });
        buildDetails = new HushThreadsPreferenceFragment.Row(context);
        buildDetails.setSummary(HushThreadsPreferenceFragment.overviewBuildDetails());
        buildDetails.setSelectable(false);
        buildDetails.setPersistent(false);
        empty = new HushThreadsPreferenceFragment.Row(context);
        empty.setTitle(L10n.t("No matching settings"));
        empty.setSummary(L10n.t("Try a different word or clear the search."));
        empty.setIcon(SettingsIcons.icon(context, SettingsIcons.SEARCH, palette().heading));
        empty.setSelectable(false);
        empty.setPersistent(false);
        pageStatus = new HushThreadsPreferenceFragment.Row(context);
        pageStatus.setSelectable(false);
        pageStatus.setPersistent(false);
        // Tap to apply changes comes as the switch flips, and the screen's live status reads its
        // count to a screen reader. This only keeps the shared fragment's toast off the screen.
        restartFeedback = (shown, message) -> { };
        AbstractPreferenceFragment.setRestartFeedbackPresenter(restartFeedback);
        Bundle state = saved == null ? null : saved.getBundle(STATE);
        if (state == null) state = restartState(host.startPage());
        if (state != null) {
            route = state.getString("route", "");
            query = state.getString("query", "");
            homePosition = state.getInt("homePosition");
            homeOffset = state.getInt("homeOffset");
            homeAnchor = state.getString("homeAnchor", "");
            backPosition = state.getInt("backPosition");
            backOffset = state.getInt("backOffset");
            backAnchor = state.getString("backAnchor", "");
            suspendedOpen = state.getBoolean("suspended");
            // A marker from the screen before category pages named the section last opened or
            // closed, and listed the open ones: a closed one goes back to the main page.
            ArrayList<String> opened = state.getStringArrayList("expanded");
            if (opened != null && !opened.isEmpty() && !opened.contains(route)) route = "";
            if (section(route) == null) route = "";
        } else {
            // Nothing saved: the category the screen was asked to open on.
            route = section(host.startPage()) == null ? "" : host.startPage();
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
        // A row with a press and hold of its own runs it; any other row leaves it alone.
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Runnable longPress = HushThreadsPreferenceFragment.RowSemantics.longPressOf(getItem(position));
            if (longPress == null) return false;
            longPress.run();
            return true;
        });
        // That listener makes the list itself long-clickable, and a screen reader then stops on the
        // whole list to offer a long press. The list keeps it for touch, and RowSemantics offers it
        // on the one row that has one.
        list.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setLongClickable(false);
                info.removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_LONG_CLICK);
            }
        });
        rebuild();
        showPage();
        if (state != null) restoreAnchor(state.getString("anchor", ""), state.getInt("position"), state.getInt("offset"));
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
        HeaderColumn column = column();
        if (column != null) column.expand();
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

    /**
     * Feed's line on the main page, naming a switch this build carries. A build without Hide ads
     * never promises sponsored posts; a build with no feed switch has no Feed page, so no line.
     */
    @Nullable
    static String feedDetail() {
        boolean ads = PatchFamily.HIDE_ADS.inBuild();
        if (PatchFamily.HIDE_SUGGESTED_USERS.inBuild()) {
            return ads ? L10n.t("Ads and suggested accounts in your feed") : L10n.t("Suggested accounts in your feed");
        }
        if (ads) return L10n.t("Sponsored posts in For you and Following");
        if (PatchFamily.RETURN_REFRESH.inBuild()) return L10n.t("Where you left off in your feed");
        if (PatchFamily.VIDEO_AUTOPLAY.inBuild() || PatchFamily.VIDEO_LOOPING.inBuild()) {
            return L10n.t("Videos in your feed");
        }
        if (PatchFamily.HIDE_INTEREST_PROMPTS.inBuild()) return L10n.t("Interest prompts in your feed");
        if (PatchFamily.HIDE_LIVE_CHATS.inBuild()) return L10n.t("Live Chats cards in your feed");
        if (PatchFamily.HIDE_REPOSTS.inBuild()) return L10n.t("Reposts in your feed");
        if (PatchFamily.HIDE_AI_LABELED_POSTS.inBuild()) return L10n.t("AI-labeled posts in your feed");
        if (PatchFamily.HIDE_META_AI.inBuild()) return L10n.t("Ask Meta AI in search and on posts");
        if (PatchFamily.HIDE_TRENDS.inBuild()) return L10n.t("Trends and promo cards in your feed");
        if (PatchFamily.HIDE_ACTIVITY_SUGGESTIONS.inBuild()) return L10n.t("Suggestions in your Activity list");
        if (PatchFamily.MAX_IMAGE_QUALITY.inBuild()) return L10n.t("Full size photos in your feed");
        if (PatchFamily.SWIPE_TO_SEARCH.inBuild()) return L10n.t("Swiping from your feed into Search");
        return null;
    }

    /** Posts' line on the main page. Copy text is in every build; the rest only when patched in. */
    static String postsDetail() {
        boolean times = PatchFamily.EXACT_POST_TIMES.inBuild();
        boolean buttons = PatchFamily.HIDE_POST_BUTTONS.inBuild() || PatchFamily.HOLD_TO_REPOST.inBuild();
        if (times && buttons) return L10n.t("Copy text, post times and post buttons");
        if (times) return L10n.t("Copy text and exact post times");
        if (buttons) return L10n.t("Copy text and the buttons on posts");
        return L10n.t("Copy text when you hold a post");
    }

    /**
     * Comments' line on the main page. The page holds Filter comments, Filter feed posts or both, and
     * a build with only Filter feed posts filters no replies, so it never promises spam replies. A
     * build with neither has no Comments page, so no line.
     */
    @Nullable
    static String commentsDetail() {
        if (PatchFamily.FILTER_COMMENTS.inBuild()) return L10n.t("Spam replies by words or links");
        if (PatchFamily.FILTER_FEED_POSTS.inBuild()) return L10n.t("Feed posts by words or domains");
        return null;
    }

    /** A section, found by the title its category was given, so a renamed category needs its title changed here too. */
    private void section(String id, String title, @Nullable String detail) {
        for (Preference candidate : page.sections()) {
            if (!title.contentEquals(candidate.getTitle())) continue;
            Preference link = link(screen.getContext(), title, detail, CategoryTiles.glyphOf(id), CategoryTiles.colorOf(id));
            link.setKey("section_" + id);
            link.setOnPreferenceClickListener(ignored -> { navigate(id); return true; });
            Hero hero = new Hero(screen.getContext(), id);
            hero.setTitle(title);
            sections.add(new Section(id, (PreferenceCategory) candidate, link, hero));
            return;
        }
    }

    private static Preference link(Context context, String title, @Nullable String summary, String icon, int tile) {
        Preference row = new HushThreadsPreferenceFragment.Row(context);
        row.setTitle(title);
        row.setSummary(summary);
        row.setIcon(SettingsIcons.icon(context, icon, tile != 0 ? android.graphics.Color.WHITE : palette().heading));
        CategoryTiles.wear(row, tile);
        row.setPersistent(false);
        return row;
    }

    private void showPage() {
        Section open = section(route);
        host.showPage(open == null ? "HushThreads" : open.category.getTitle(), open == null, query);
        host.showViewToggle(listMode);
    }

    /** Opens category [destination]'s page at its top, or the main page for "". */
    void navigate(String destination) {
        Section target = section(destination);
        String from = route;
        if (route.isEmpty() && query.isEmpty()) {
            // Back from the category comes back to this place on the main page.
            View first = list.getChildAt(0);
            backPosition = list.getFirstVisiblePosition();
            backOffset = first == null ? 0 : first.getTop();
            backAnchor = backPosition < getCount() ? rowToken(getItem(backPosition)) : "";
        }
        query = "";
        route = target == null ? "" : destination;
        Section came = section(from);
        // Back to the grid puts focus on the tile of the page it came from, as it does on its row.
        boolean tiles = gridMode && !listMode;
        refocus = target != null ? target.hero : came == null ? null : tiles ? grid : came.link;
        focusTile = target == null && came != null && tiles ? came.id : null;
        host.hideUndo();
        rebuild();
        showPage();
        HeaderColumn column = column();
        if (target != null) {
            if (column != null) column.expand();
            showAt(0, 0);
        } else {
            restoreAnchor(backAnchor, backPosition, backOffset);
        }
    }

    /** The column the list sits in, whose top scrolls away over it, or null outside the settings screen. */
    @Nullable
    private HeaderColumn column() {
        for (android.view.ViewParent parent = list.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof HeaderColumn) return (HeaderColumn) parent;
        }
        return null;
    }

    @Nullable
    private Section section(@Nullable String id) {
        if (id == null || id.isEmpty()) return null;
        for (Section section : sections) if (section.id.equals(id)) return section;
        return null;
    }

    @Nullable
    private String linkId(Preference item) {
        for (Section section : sections) if (section.link == item) return section.id;
        return null;
    }

    /** The route id of [category]'s section, which stays the same when its title is renamed. */
    @Nullable
    String sectionId(Preference category) {
        for (Section section : sections) if (section.category == category) return section.id;
        return null;
    }

    /** The open category's id, or "" for the main page. */
    String route() {
        return route;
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

    /** Opens the category [preference] belongs to, or is, and lands on its row. */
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
        if (query.isEmpty()) rememberIndex();
        query = text;
        rebuild();
        if (query.isEmpty()) restoreAnchor(homeAnchor, homePosition, homeOffset);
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
        if (!route.isEmpty()) {
            navigate("");
            return true;
        }
        return false;
    }

    /** Restarts Threads, which opens this screen again as it is now ({@link ReopenSettingsAfterRestart}). */
    void restartNow() {
        ReopenSettingsAfterRestart.restartInto(screen.getContext(), restartTarget());
    }

    /**
     * Reset to defaults: the open page's switches back the way they started, through their rows as
     * a tap would go, so each is saved and a restart is noted where one is needed. Undo under the
     * page puts them back. Pause, Debug logging and the ways into these settings stay as they are.
     */
    void resetPage() {
        Section open = section(route);
        if (open == null) return;
        Map<TwoStatePreference, Boolean> before = new LinkedHashMap<>();
        collectChanged(open.category, before);
        if (before.isEmpty()) {
            Utils.showToastLong(L10n.t("This page is already at its defaults."));
            return;
        }
        for (Map.Entry<TwoStatePreference, Boolean> row : before.entrySet()) {
            row.getKey().setChecked(page.defaultOf(row.getKey()));
        }
        host.showUndo(L10n.t("This page is back to its defaults."), () -> {
            for (Map.Entry<TwoStatePreference, Boolean> row : before.entrySet()) row.getKey().setChecked(row.getValue());
            Utils.showToastLong(L10n.t("Settings restored."));
        });
    }

    /** Whether the open page has a switch Reset to defaults can reach. */
    private boolean resettable(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup && resettable((PreferenceGroup) row)) return true;
            if (row instanceof TwoStatePreference && page.resettable(row)) return true;
        }
        return false;
    }

    private void collectChanged(PreferenceGroup group, Map<TwoStatePreference, Boolean> before) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) {
                collectChanged((PreferenceGroup) row, before);
            } else if (row instanceof TwoStatePreference && page.resettable(row)) {
                TwoStatePreference toggle = (TwoStatePreference) row;
                if (toggle.isChecked() != page.defaultOf(toggle)) before.put(toggle, toggle.isChecked());
            }
        }
    }

    private void showAt(int position, int offset) {
        if (getCount() == 0) return;
        position = Math.max(0, Math.min(position, getCount() - 1));
        pendingAnchor = getItem(position);
        pendingOffset = offset;
        // A header resize otherwise syncs the old visible children back over this selection in
        // touch mode. Normal preference updates still keep their current views and scroll position
        // through notifyDataSetChanged.
        list.setAdapter(this);
        // Outside touch mode, selection skips read-only status rows and headings. Offset the next
        // selectable row by their full heights so the requested row still starts the page.
        int selectable = position;
        int top = offset;
        if (!list.isInTouchMode()) {
            int width = list.getWidth();
            if (width == 0) width = list.getResources().getDisplayMetrics().widthPixels;
            int widthSpec = View.MeasureSpec.makeMeasureSpec(
                    width - list.getPaddingLeft() - list.getPaddingRight(), View.MeasureSpec.EXACTLY);
            while (selectable >= 0 && selectable < getCount() && !isEnabled(selectable)) {
                View row = getView(selectable++, null, list);
                row.measure(widthSpec, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                top += row.getMeasuredHeight() + list.getDividerHeight();
            }
        }
        list.setSelectionFromTop(selectable < getCount() ? selectable : position,
                selectable < getCount() ? top : offset);
    }

    private void rememberIndex() {
        View first = list.getChildAt(0);
        int offset = first == null ? 0 : first.getTop();
        if (query.isEmpty()) {
            homePosition = list.getFirstVisiblePosition();
            homeOffset = offset;
            homeAnchor = homePosition < getCount() ? rowToken(getItem(homePosition)) : "";
        }
    }

    void save(Bundle out) {
        out.putBundle(STATE, currentState());
    }

    private Bundle currentState() {
        rememberIndex();
        Bundle state = new Bundle();
        state.putString("route", route);
        state.putString("query", query);
        state.putInt("homePosition", homePosition);
        state.putInt("homeOffset", homeOffset);
        state.putString("homeAnchor", homeAnchor);
        state.putInt("backPosition", backPosition);
        state.putInt("backOffset", backOffset);
        state.putString("backAnchor", backAnchor);
        state.putBoolean("suspended", suspendedOpen);
        state.putInt("position", list.getFirstVisiblePosition());
        state.putString("anchor", list.getFirstVisiblePosition() < getCount()
                ? rowToken(getItem(list.getFirstVisiblePosition())) : "");
        View first = list.getChildAt(0);
        state.putInt("offset", first == null ? 0 : first.getTop());
        return state;
    }

    /** A name for [item] that finds it again after a restart, when every row is a new object. */
    private String rowToken(Preference item) {
        String id = linkId(item);
        if (id != null) return "section:" + id;
        for (Section section : sections) {
            if (item == section.category) return "heading:" + section.id;
            if (item == section.hero) return "page:" + section.id;
        }
        for (int group = 0; group < groupLabels.length; group++) if (item == groupLabels[group]) return "group:" + group;
        if (item == buildDetails) return "build";
        if (item == screen.getPreference(0)) return "status";
        return item.hasKey() ? "key:" + item.getKey() : "";
    }

    private void restoreAnchor(String anchor, int fallback, int offset) {
        if (anchor != null && !anchor.isEmpty()) {
            for (int i = 0; i < getCount(); i++) if (anchor.equals(rowToken(getItem(i)))) {
                showAt(i, offset);
                return;
            }
        }
        showAt(fallback, offset);
    }

    /** The screen as it is, in the expiring, one-shot restart marker, which holds nothing but where to look. */
    private String restartTarget() {
        Bundle state = currentState();
        Uri.Builder uri = Uri.parse(RESTART_STATE).buildUpon();
        for (String key : new String[]{"route", "query", "anchor", "homeAnchor", "backAnchor"})
            uri.appendQueryParameter(key, state.getString(key, ""));
        for (String key : new String[]{"position", "offset", "homePosition", "homeOffset", "backPosition", "backOffset"})
            uri.appendQueryParameter(key, Integer.toString(state.getInt(key)));
        if (suspendedOpen) uri.appendQueryParameter("suspended", "1");
        return uri.build().toString();
    }

    @Nullable
    private static Bundle restartState(String value) {
        if (value == null || !value.startsWith(RESTART_STATE + "?")) return null;
        Bundle state = new Bundle();
        if (value.length() > 32768) return state;
        Uri uri = Uri.parse(value);
        if (!"hushsettings".equals(uri.getScheme()) || !"accordion".equals(uri.getAuthority())) return state;
        state.putStringArrayList("expanded", new ArrayList<>(uri.getQueryParameters("open")));
        state.putBoolean("suspended", "1".equals(uri.getQueryParameter("suspended")));
        for (String key : new String[]{"route", "query", "anchor", "homeAnchor", "backAnchor"}) {
            String text = uri.getQueryParameter(key);
            state.putString(key, text == null ? "" : text);
        }
        for (String key : new String[]{"position", "offset", "homePosition", "homeOffset", "backPosition", "backOffset"}) {
            try {
                int number = Integer.parseInt(uri.getQueryParameter(key));
                state.putInt(key, Math.max(-10000, Math.min(10000, number)));
            } catch (NumberFormatException malformed) {
                // A malformed marker opens at the top; it holds no settings, only where to look.
                state.putInt(key, 0);
            }
        }
        return state;
    }

    void close() {
        source.unregisterDataSetObserver(changes);
        main.removeCallbacks(postedRebuild);
        rebuildPosted = false;
        main.removeCallbacks(endOfRestartTurn);
        restartShownThisTurn = false;
        AbstractPreferenceFragment.clearRestartFeedbackPresenter(restartFeedback);
    }

    /**
     * A change that waits for a restart was made or taken back: Tap to apply changes comes or
     * goes, and the live status counts again. The first change in a main-thread turn shows at once;
     * an import's other changes in that turn share one rebuild on the next.
     */
    void restartChanged() {
        if (restartShownThisTurn) {
            rebuildSoon();
            return;
        }
        restartShownThisTurn = true;
        main.post(endOfRestartTurn);
        rebuild();
    }

    private void rebuildSoon() {
        if (rebuildPosted) return;
        rebuildPosted = true;
        main.post(postedRebuild);
    }

    private void rebuild() {
        if (rebuildPosted) {
            main.removeCallbacks(postedRebuild);
            rebuildPosted = false;
        }
        View first = list.getChildAt(0);
        Preference anchor = first != null && first.getTag() instanceof Preference
                ? (Preference) first.getTag() : pendingAnchor;
        int position = visible.indexOf(anchor);
        int offset = first == null ? pendingOffset : first.getTop();
        visible.clear();
        String terms = normalized(query).trim();
        Section open = section(route);
        // Export and Import wear green tiles among the main page's bottom rows, and their line
        // icons in their own category.
        boolean bottomCard = terms.isEmpty() && open == null && !listMode;
        for (Preference backup : page.backupRows()) CategoryTiles.wear(backup, bottomCard ? CategoryTiles.GREEN : 0);
        if (!terms.isEmpty()) {
            for (Section section : sections) {
                boolean headingAdded = false;
                for (int i = 0; i < section.category.getPreferenceCount(); i++) {
                    Preference row = section.category.getPreference(i);
                    if ("hushthreads_saves_heading".equals(row.getKey())) continue;
                    // A red ! switch is found by its red line too, which is how the notice's See them lists them.
                    if (!matches(terms, section.category.getTitle(), row.getTitle(), row.getSummary(), patchName(row),
                            MetaSees.marked(row) ? MetaSees.line() : null)) continue;
                    if (!headingAdded) visible.add(section.category);
                    headingAdded = true;
                    visible.add(row);
                }
            }
            if (matches(terms, report.getTitle(), report.getSummary())) visible.add(report);
            boolean suspendedMatches = matches(terms, suspended.getTitle(), suspended.getSummary());
            List<Preference> steps = new ArrayList<>();
            for (Preference step : suspendedRows()) {
                if (suspendedMatches || matches(terms, step.getTitle(), step.getSummary())) steps.add(step);
            }
            if (suspendedMatches || !steps.isEmpty()) {
                visible.add(suspended);
                visible.addAll(steps);
            }
            if (matches(terms, supportProject.getTitle())) visible.add(supportProject);
            host.showResults(visible.size() - headings());
            if (visible.isEmpty()) visible.add(empty);
            else addPageStatus(0);
        } else if (open != null) {
            visible.add(open.hero);
            for (int i = 0; i < open.category.getPreferenceCount(); i++) visible.add(open.category.getPreference(i));
            if (resettable(open.category)) visible.add(reset);
            // Under the page's name, as the main page's card would say it.
            addPageStatus(1);
        } else {
            // The card says why HushThreads is paused, or that a pause waits for a restart, and
            // shows a newer release the release check found. Otherwise the header says it all.
            if (HushThreadsPause.isPaused() || HushThreadsPause.pausesNextStart(screen.getContext())
                    || ReleaseCheck.statusLine() != null) visible.add(screen.getPreference(0));
            // Only in a build that lacks a default patch: its own line under the card.
            Preference missing = screen.findPreference(HushThreadsPreferenceFragment.MISSING_DEFAULTS);
            if (missing != null) visible.add(missing);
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
                        tiles.add(new CategoryGrid.Tile(section.id, section.link.getTitle(), section.link.getSummary()));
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
            visible.add(supportProject);
            visible.add(buildDetails);
        }
        host.showChips(open != null && terms.isEmpty() ? chips() : null, route, this::navigate);
        showRestart();
        bindAction(host.pauseAction, HushThreadsPause.isPaused(), HushThreadsPause.pausesNextStart(screen.getContext()));
        host.pauseAction.setVisibility(query.isEmpty() && open == null ? View.VISIBLE : View.GONE);
        if (terms.isEmpty()) host.showResults(-1);
        notifyDataSetChanged();
        keepPlace(anchor, position, offset);
    }

    /** The steps and the help link under If your account gets suspended. */
    private List<Preference> suspendedRows() {
        List<Preference> rows = new ArrayList<>(suspendedSteps);
        rows.add(suspendedHelp);
        return rows;
    }

    /** A tab per category, for the strip at the top of a category page. */
    private List<CategoryStrip.Chip> chips() {
        List<CategoryStrip.Chip> chips = new ArrayList<>();
        for (Section section : sections) chips.add(new CategoryStrip.Chip(section.id, section.category.getTitle()));
        return chips;
    }

    /** Whether every one of [terms] is in one of [texts], accents and case aside. */
    private static boolean matches(String terms, CharSequence... texts) {
        StringBuilder all = new StringBuilder();
        for (CharSequence text : texts) if (text != null) all.append(text).append(' ');
        String haystack = normalized(all.toString());
        for (String term : terms.split("\\s+")) if (!haystack.contains(term)) return false;
        return true;
    }

    /** The extra a row several switches share carries their patches' names in, for search. */
    private static final String PATCH_NAMES = "hushthreads_patch_names";

    /**
     * Files [row], which serves the switches of each of [families] and hangs off none of them, under
     * every one of their names in Morphe Manager, so search finds it by any.
     */
    static void sharedBy(Preference row, PatchFamily... families) {
        StringBuilder names = new StringBuilder();
        for (PatchFamily family : families) names.append(family.patchName).append(' ');
        row.getExtras().putString(PATCH_NAMES, names.toString().trim());
    }

    /**
     * The name in Morphe Manager of the patch [row] belongs to, so search finds a switch by the name
     * it was picked by: its own switch's patch, for a row that hangs off a switch that switch's, and
     * for a row several switches share ({@link #sharedBy}) all of theirs. Null for a row no patch owns.
     */
    @Nullable
    private static String patchName(Preference row) {
        String own = patchNameOf(row.getKey());
        if (own == null) own = patchNameOf(row.getDependency());
        if (own != null) return own;
        Bundle extras = row.peekExtras();
        return extras == null ? null : extras.getString(PATCH_NAMES);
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
     * Tap to apply changes under the page while a change waits for a restart, and the screen's
     * live status with the count in words: every rebuild comes through here, and only a new count
     * is a change to read.
     */
    private void showRestart() {
        Context context = screen.getContext();
        int count = ReopenSettingsAfterRestart.changesWaiting(context);
        host.showRestart(count > 0);
        host.showRestartStatus(count <= 0 ? null : L10n.quantity(context, count,
                "Restart Threads to apply this change", "Restart Threads to apply %1$d changes", count));
    }

    /** Keeps the same row in view when notices or live rows change above it. */
    private void keepPlace(Preference anchor, int position, int offset) {
        String pageWas = rebuiltPage;
        rebuiltPage = route + '\n' + query + '\n' + listMode + '\n' + gridMode + '\n' + suspendedOpen;
        if (!rebuiltPage.equals(pageWas) || anchor == null || position < 0) return;
        int next = visible.indexOf(anchor);
        // At the very top, a new notice is allowed to appear. A scrolled list keeps its row and offset.
        if (next >= 0 && next != position && (position > 0 || offset < 0)) showAt(next, offset);
    }

    private int headings() {
        int count = 0;
        for (Preference item : visible) if (item instanceof PreferenceCategory) count++;
        return count;
    }

    /**
     * Puts a short line at [at] in search results or a category page while HushThreads is paused
     * or a pause or its end waits for a restart, when they show a switch Pause reaches. On a paused
     * start the switches keep showing what was saved, which read as active without it. Nothing here
     * changes a saved choice.
     */
    private void addPageStatus(int at) {
        Context context = screen.getContext();
        boolean paused = HushThreadsPause.isPaused();
        boolean nextPaused = HushThreadsPause.pausesNextStart(context);
        pageAction = (paused || nextPaused) && showsPausable();
        if (!pageAction) return;
        pageStatus.setTitle(paused ? L10n.t("HushThreads is paused") : L10n.t("HushThreads is on"));
        // Worded like the Pause switch: Debug logging and what was set when patching stay in.
        pageStatus.setSummary(paused == nextPaused
                ? L10n.t("Until you resume, every switch but Debug logging acts as if it were off. "
                + "Changes made when you patched stay in.")
                : paused ? L10n.t("HushThreads turns back on when Threads restarts.")
                : L10n.t("HushThreads pauses when Threads restarts."));
        pageStatus.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette().summary : palette().heading));
        visible.add(at, pageStatus);
    }

    /** Whether the list shows a setting Pause answers for, or the Pause switch itself. */
    private boolean showsPausable() {
        for (Preference row : visible) {
            Setting<?> setting = row.hasKey() ? Setting.getSettingFromPath(row.getKey()) : null;
            if (setting != null && (!setting.isKeptWhenPaused() || setting == BaseSettings.PAUSED)) return true;
        }
        return false;
    }

    private static String normalized(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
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
        View row = item.getView(null, parent);
        row.setTag(item);
        if (item == buildDetails) {
            row.setBackgroundColor(palette().background);
            row.setPaddingRelative(dp(16), dp(10), dp(16), dp(10));
            row.setMinimumHeight(0);
            TextView detail = row.findViewById(android.R.id.summary);
            detail.setTag(SettingsDialog.BUILD_DETAILS);
            detail.setTextSize(11);
            return row;
        }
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
        // The grid's tiles are cards of their own, on the page between the cards above and below.
        if (item instanceof Hero || item instanceof GroupLabel || item == grid) return row;
        // A heading is drawn on the page itself, over the cards it names.
        if (!(item instanceof HushThreadsPreferenceFragment.Subheading) && !(item instanceof PreferenceCategory)) {
            Object group = group(item);
            boolean first = position == 0 || group(getItem(position - 1)) != group;
            boolean last = position + 1 == getCount() || group(getItem(position + 1)) != group;
            palette().paintSurface(row, item, first, last, overview(item));
        }
        // A category's row goes by its name alone, as its page does; the grid's tile still says
        // what the page holds.
        if (linkId(item) != null) {
            TextView detail = row.findViewById(android.R.id.summary);
            if (detail != null) detail.setVisibility(View.GONE);
        }
        if (item == suspended) bindSuspended(row);
        if (item == screen.getPreference(0)) {
            TextView title = row.findViewById(android.R.id.title);
            if (title != null) title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
            bindStatus(row);
        }
        if (item == pageStatus && pageAction) {
            bindAction(row, HushThreadsPause.isPaused(), HushThreadsPause.pausesNextStart(screen.getContext()));
        }
        return row;
    }

    /** If your account gets suspended says whether it's open, and a screen reader can open or fold it. */
    private void bindSuspended(View row) {
        boolean open = suspendedOpen;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) row.setStateDescription(L10n.t(open ? "Expanded" : "Collapsed"));
        row.setAccessibilityDelegate(new HushThreadsPreferenceFragment.RowSemantics(suspended, Button.class) {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                boolean shown = suspendedOpen;
                // Android 9 and 10 have no state description; the expand or collapse action says it there.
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
        boolean nextPaused = HushThreadsPause.pausesNextStart(screen.getContext());
        boolean paused = HushThreadsPause.isPaused();
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null && paused && nextPaused && HushThreadsPause.reason() == HushThreadsPause.Reason.SWITCH
                && !markerLeft()) {
            // A marker Resume couldn't remove keeps the card's own line, which says what to do.
            summary.setText(L10n.t("Your choices are saved. Tap Resume, then restart Threads."));
        }
        bindAction(row, paused, nextPaused);
    }

    /**
     * Pause, Resume or Undo, whichever changes the next start: in the toolbar's [row] button, or
     * in [row]'s widget frame. The list keeps its place, so the row the button is on stays where
     * it was.
     */
    private void bindAction(View row, boolean paused, boolean nextPaused) {
        ViewGroup frame = row.findViewById(android.R.id.widget_frame);
        if (frame != null) {
            frame.removeAllViews();
            // A frame that matches the row's height never adds to it, so the row was as tall as its
            // two lines of text and the button inside was held under its 48dp floor (39.5dp on a
            // Galaxy S22).
            ViewGroup.LayoutParams frameSize = frame.getLayoutParams();
            if (frameSize != null && frameSize.height == ViewGroup.LayoutParams.MATCH_PARENT) {
                frameSize.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                frame.setLayoutParams(frameSize);
            }
        }
        Button action = row instanceof Button ? (Button) row : new Button(screen.getContext());
        action.setText(paused != nextPaused ? L10n.t("Undo") : nextPaused ? L10n.t("Resume") : L10n.t("Pause"));
        action.setAllCaps(false);
        action.setTextSize(14);
        action.setTextColor(palette().heading);
        palette().outlineAction(action);
        action.setMinWidth(dp(48));
        action.setMinHeight(dp(48));
        action.setMinimumWidth(dp(48));
        action.setMinimumHeight(dp(48));
        action.setOnClickListener(ignored -> {
            if (nextPaused) {
                page.resumeFromOverview();
            } else {
                Preference pause = page.findPreference(BaseSettings.PAUSED.key);
                if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(true);
            }
            rebuild();
        });
        if (row == action || frame == null) return;
        // From one and a half times the text size, a button beside the text leaves the name too
        // little room and it breaks inside the word. Keep the action above the summary, which can
        // hold a long recovery line, so it stays in view before scrolling.
        TextView summary = row.findViewById(android.R.id.summary);
        if (screen.getContext().getResources().getConfiguration().fontScale >= 1.5f
                && summary != null && summary.getParent() instanceof android.widget.RelativeLayout) {
            android.widget.RelativeLayout.LayoutParams place = new android.widget.RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            place.addRule(android.widget.RelativeLayout.BELOW, android.R.id.title);
            place.addRule(android.widget.RelativeLayout.ALIGN_PARENT_START);
            ViewGroup column = (ViewGroup) summary.getParent();
            View earlier = column.findViewWithTag(STATUS_ACTION);
            if (earlier != null) column.removeView(earlier);
            action.setTag(STATUS_ACTION);
            action.setId(View.generateViewId());
            column.addView(action, place);
            android.widget.RelativeLayout.LayoutParams detail = (android.widget.RelativeLayout.LayoutParams) summary.getLayoutParams();
            detail.addRule(android.widget.RelativeLayout.BELOW, action.getId());
            summary.setLayoutParams(detail);
            frame.setVisibility(View.GONE);
            return;
        }
        frame.addView(action, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.setVisibility(View.VISIBLE);
    }

    private boolean markerLeft() {
        java.io.File marker = HushThreadsPause.markerFile(screen.getContext());
        return marker != null && marker.exists();
    }

    private int dp(int value) { return Math.round(value * screen.getContext().getResources().getDisplayMetrics().density); }

    /**
     * The rows that share one card: a group's categories, a section's rows, the list and grid
     * switches, Export with Import, and If your account gets suspended with what opens under it.
     * Anything else stands alone.
     */
    Object group(Preference item) {
        String id = linkId(item);
        if (id != null) return groupCards[CategoryTiles.groupOf(id)];
        if (item == suspended || suspendedSteps.contains(item) || item == suspendedHelp) return suspended;
        if (item == listToggle || item == gridToggle) return listToggle;
        if (item == screen.getPreference(0) || item == buildDetails || item == reset) return item;
        if (item instanceof HushThreadsPreferenceFragment.Subheading || item instanceof GroupLabel) return item;
        if (item == report || item == supportProject || item == grid) return item;
        if (item.getParent() != null) return item.getParent();
        return sections;
    }

    /**
     * Whether [item] is one of the main page's own rows (a category, a bottom row, the status card)
     * rather than a setting on a category's card. Export and Import count as the main page's while
     * they sit at its bottom.
     */
    private boolean overview(Preference item) {
        return !(item.getParent() instanceof PreferenceCategory) || CategoryTiles.color(item) != 0;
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
            HushThreadsPreferenceFragment.showAllText(view);
            View icon = view.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) ((View) icon.getParent()).setVisibility(View.GONE);
            ScreenColors.DEFAULT.paintGroupLabel(view);
        }
    }
}
