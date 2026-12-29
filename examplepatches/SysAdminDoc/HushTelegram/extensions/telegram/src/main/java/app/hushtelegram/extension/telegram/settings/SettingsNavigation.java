/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. Category pages from HushThreads at b23e5e6, which
 * carries HushGram's settings look (https://github.com/SysAdminDoc/HushGram).
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.database.DataSetObserver;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.preference.TwoStatePreference;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtelegram.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.hushtelegram.extension.shared.settings.preference.ReopenSettingsAfterRestart;
import app.hushtelegram.extension.telegram.misc.UltraLite;

/**
 * A view of the complete preference model. The main page lists the sections on group cards, and a
 * tap opens a section's own page, one level deep, with chips to the others. Filtering never removes
 * preferences from their screen, so imports, dependencies, persistence and restart notices still
 * reach every page.
 */
@SuppressWarnings("deprecation")
final class SettingsNavigation extends BaseAdapter {
    private static final String STATE = "hushtelegram_navigation";
    /** The restart marker that carries the open page, the search and the list's place. */
    static final String RESTART_STATE = "hushsettings://accordion";
    /** The page of switches that aren't the way they started. */
    static final String CHANGED_PAGE = "changed";
    /** The main page row that opens it. Like the other rows only this view draws, it stores nothing. */
    static final String CHANGED = "action_changed_switches";
    /** Marks the Pause, Resume or Undo button placed under a status row's text, so a rebind replaces it. */
    private static final String STATUS_ACTION = "hushtelegram_status_action";
    /** The settings lock's row, on the Pause page. The lock keeps its own state ({@link SettingsLock}). */
    static final String LOCK = "action_settings_lock";
    /** The row that switches these pages between cards and plain rows. Like the other rows only this view draws, it stores nothing. */
    static final String SETTINGS_LOOK = "action_settings_look";
    /**
     * Whether these pages draw plain rows with a thin line between them instead of cards (#18). The
     * screen's own choice: settings files leave it out, and a pause leaves it alone.
     */
    static final BooleanSetting PLAIN_ROWS =
            new BooleanSetting("hushtelegram_plain_rows", Boolean.FALSE, false, false);

    /**
     * Whether Got it has taken the main page's notice about your account away for good. Like the
     * look it's the screen's own: settings files leave it out, and a pause leaves it alone.
     */
    static final BooleanSetting RISK_NOTICE_DISMISSED =
            new BooleanSetting("hushtelegram_risk_notice_dismissed", Boolean.FALSE, false, false);

    static {
        Setting.keepWhenPaused(PLAIN_ROWS);
        Setting.keepWhenPaused(RISK_NOTICE_DISMISSED);
    }

    /** On the main page: a new GitHub bug report with this install's versions filled in ({@link ReportProblemForm}). */
    static final String REPORT = "action_report_problem";
    /** The key of a page's top row, its tile and name: this plus the page's route. */
    static final String PAGE_PREFIX = "page_";
    /** On the main page: every setting on one long list, under its section's name. */
    static final String LIST_TOGGLE = "action_show_as_list";
    /** On the main page, under the long list's row: the sections as tiles ({@link CategoryGrid}), or as rows again. */
    static final String GRID_TOGGLE = "action_show_as_grid";
    /** On a section's page, under its rows: its switches back the way they started, with Undo. */
    static final String RESET = "action_reset_page";
    /** If your account gets suspended, on the main page, and the help link that opens under it. */
    static final String SUSPENDED = "action_if_suspended";
    static final String SUSPENDED_HELP = "action_if_suspended_help";
    /** Where the list, grid or category choice is kept: a way of looking, so no backup carries it. */
    static final String VIEW_STORE = "hushtelegram_settings_view";
    static final String LIST_VIEW = "list";
    static final String GRID_VIEW = "grid";
    /** Section ids whose page has no Reset to defaults: Pause, the logs and the ways in stay as they are. */
    private static final Set<String> NO_RESET = new java.util.HashSet<>(java.util.Arrays.asList(
            "Pause", "Diagnostics", "Ways in", "Settings backup", "About"));
    /** Words a search for Support also finds it by, in English whatever the phone's language. */
    private static final String SUPPORT_ALIASES = "Ko-fi coffee donate tip";

    private final HushTelegramPreferenceFragment page;
    private final SettingsDialog host;
    private final ListView list;
    private final int normalBottomPadding;
    private final PreferenceScreen screen;
    private final ListAdapter source;
    private final List<Section> sections = new ArrayList<>();
    private final List<Preference> visible = new ArrayList<>();
    /** Every section's rows on the one page under their headings, instead of the sections. */
    private boolean listMode;
    /** The main page's sections as tiles, in place of their rows and group names. */
    private boolean gridMode;
    /** The names over the main page's groups of sections, and one card per group. */
    private final Preference[] groupLabels = new Preference[CategoryTiles.GROUPS];
    private final Object[] groupCards = new Object[CategoryTiles.GROUPS];
    /** In the App group: every switch that isn't the way it started, on one page. */
    private final Preference changed;
    private final Hero changedHero;
    /** What that page shows when every switch is the way it started. */
    private final Preference noneChanged;
    private final Preference report;
    private final HushTelegramPreferenceFragment.Row listToggle;
    private final HushTelegramPreferenceFragment.Row gridToggle;
    /** The one row that holds every section's tile while the grid shows. */
    private final CategoryGrid grid;
    /** The section whose tile takes a screen reader's focus when Back brings the grid back. */
    @Nullable private String focusTile;
    private final HushTelegramPreferenceFragment.Row suspended;
    /** What to do when the account is limited or banned, open in place under its row. */
    private final List<Preference> suspendedSteps = new ArrayList<>();
    private final Preference suspendedHelp;
    private boolean suspendedOpen;
    /** The main page's last row, which opens HushTelegram's Ko-fi page in a browser. */
    private final Preference support;
    private final HushTelegramPreferenceFragment.Row reset;
    /** Keeps the shared fragment's restart toast off this screen, which shows Tap to apply changes instead. */
    private final AbstractPreferenceFragment.RestartFeedbackPresenter restartFeedback;
    /** The page the last rebuild drew, so a row coming or going on that same page keeps the list's place. */
    private String rebuiltPage;
    private final Preference empty;
    /** The line a search or a page starts with while a pause applies to it. */
    private final Preference pageStatus;
    /** Whether that line is about Pause, and so carries Resume or Undo. */
    private boolean pageAction;
    /** Keep a status action from shortening this page and clamping its current scroll offset. */
    private int pageStatusHeight;
    /** "" for the main page, a section's id, or {@link #CHANGED_PAGE}. */
    private String route = "";
    private String query = "";
    /**
     * The row that takes accessibility focus once it's drawn again: a page's own name after it
     * opens, or the section's row after Back. On the S22 TalkBack otherwise held the whole screen,
     * and the person's place in the list was lost.
     */
    private Preference refocus;
    /** Where the page was before a search, for when the search is cleared. */
    private int homePosition;
    private int homeOffset;
    private String homeAnchor = "";
    /** Where the main page was before a page opened, for Back. */
    private int backPosition;
    private int backOffset;
    private String backAnchor = "";
    /** The headings inside a long page, made once so each keeps its place and id between rebuilds. */
    private final Map<PatchFamily.Group, Preference> groupHeadings = new EnumMap<>(PatchFamily.Group.class);
    /** The card each row of a split section is drawn in, and each of its headings. Empty elsewhere. */
    private final Map<Preference, Object> cards = new IdentityHashMap<>();
    /** The dots on new switches and on the rows, tiles and chips of their sections, or null (#96, #167). */
    @Nullable private final NewRowDots dots;

    private final DataSetObserver changes = new DataSetObserver() {
        @Override public void onChanged() { rebuild(); }
        @Override public void onInvalidated() { rebuild(); }
    };

    SettingsNavigation(HushTelegramPreferenceFragment page, SettingsDialog host, Bundle saved) {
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
        // Stable English route IDs survive a locale change; the displayed names are localized.
        Set<PatchFamily> build = PatchFamily.inThisBuild();
        // The switch sections lead, in the order they're drawn; a section this build put nothing on
        // has no category, so section() leaves it out.
        for (PatchFamily.Page switches : PatchFamily.Page.values()) {
            section(switches.title, switches.label(), summary(switches, build));
        }
        section("Links", L10n.t("Links"), null);
        section("Updates", L10n.t("Updates"), null);
        section("Ways in", L10n.t("Ways in"), null);
        section("Pause", L10n.t("Pause"), null);
        section("Settings backup", L10n.t("Settings backup"), null);
        section("Diagnostics", L10n.t("Diagnostics"), null);
        section("About", L10n.t("About"), null);
        for (int group = 0; group < CategoryTiles.GROUPS; group++) {
            GroupLabel label = new GroupLabel(context);
            label.setTitle(CategoryTiles.groupTitle(group));
            groupLabels[group] = label;
            groupCards[group] = new Object();
        }
        Map<PreferenceCategory, List<Preference>> pages = new IdentityHashMap<>();
        for (Section section : sections) {
            List<Preference> rows = new ArrayList<>();
            for (int i = 0; i < section.category.getPreferenceCount(); i++) rows.add(section.category.getPreference(i));
            pages.put(section.category, rows);
        }
        dots = NewRowDots.start(context, pages);
        if (dots != null) for (Section section : sections) dots.opens(section.link, section.category);
        changed = link(context, L10n.t("Changed switches"), null, CategoryTiles.glyphOf(CHANGED_PAGE),
                CategoryTiles.colorOf(CHANGED_PAGE));
        changed.setKey(CHANGED);
        changed.setOnPreferenceClickListener(ignored -> { navigate(CHANGED_PAGE); return true; });
        changedHero = new Hero(context, CHANGED_PAGE);
        changedHero.setKey(PAGE_PREFIX + CHANGED_PAGE);
        changedHero.setTitle(changed.getTitle());
        noneChanged = new HushTelegramPreferenceFragment.Row(context);
        noneChanged.setTitle(L10n.t("No changed switches"));
        noneChanged.setSummary(L10n.t("A switch you turn on or off shows up here until you put it back."));
        noneChanged.setSelectable(false);
        noneChanged.setPersistent(false);
        report = link(context, L10n.t("Report a problem"),
                L10n.t("Opens a GitHub report with your versions and settings filled in. Add what happened."),
                SettingsIcons.BUG, CategoryTiles.ORANGE);
        report.setKey(REPORT);
        // What it does goes behind its "?", so the main page's bottom rows read as their names.
        ((HushTelegramPreferenceFragment.Row) report).explained = report.getSummary();
        report.setOnPreferenceClickListener(row -> { ReportProblemForm.open(row.getContext(), screen); return true; });
        listToggle = (HushTelegramPreferenceFragment.Row) link(context, L10n.t("Show all settings as a list"), null,
                SettingsIcons.MENU, CategoryTiles.GREY);
        listToggle.setKey(LIST_TOGGLE);
        // A tap changes the page at once, so the row goes without a chevron.
        listToggle.actsAtOnce = true;
        listToggle.setOnPreferenceClickListener(ignored -> { showAsList(true); return true; });
        gridToggle = (HushTelegramPreferenceFragment.Row) link(context, L10n.t("Show categories as a grid"), null,
                SettingsIcons.LAYOUT, CategoryTiles.GREY);
        gridToggle.setKey(GRID_TOGGLE);
        // It changes the page at once too, and says what the next tap shows.
        gridToggle.actsAtOnce = true;
        gridToggle.setOnPreferenceClickListener(ignored -> { showAsGrid(!gridMode); return true; });
        labelGridToggle();
        grid = new CategoryGrid(context, this::navigate);
        suspended = (HushTelegramPreferenceFragment.Row) link(context, L10n.t("If your account gets suspended"),
                L10n.t("What to do and how to appeal"), SettingsIcons.ABOUT, CategoryTiles.RED);
        suspended.setKey(SUSPENDED);
        // It opens in place, which its state says, rather than going anywhere.
        suspended.actsAtOnce = true;
        suspended.setOnPreferenceClickListener(ignored -> { setSuspendedOpen(!suspendedOpen); return true; });
        String[][] steps = {
                {SettingsIcons.FORUM, L10n.t("If you can't message people who aren't your contacts, open @SpamBot in "
                        + "Telegram. It says what's limited and lets you appeal.")},
                {SettingsIcons.PERSON, L10n.t("If you can't sign in, follow the steps on Telegram's sign-in screen and "
                        + "write to Telegram's support from there.")},
                {SettingsIcons.BLOCK, L10n.t("Don't make a new account while you wait, and ignore anyone who offers to get "
                        + "your account back for money.")},
                {SettingsIcons.SETTINGS, L10n.t("When you're back in, you can turn off the switches marked with a "
                        + "red ! to play it safe.")},
        };
        for (String[] step : steps) {
            HushTelegramPreferenceFragment.Row row = new HushTelegramPreferenceFragment.Row(context);
            row.setSummary(step[1]);
            row.setSelectable(false);
            row.setPersistent(false);
            row.setIcon(SettingsIcons.icon(context, step[0], palette().heading));
            suspendedSteps.add(row);
        }
        suspendedHelp = link(context, L10n.t("Open Telegram's help page"),
                HushTelegramPreferenceFragment.SUSPENDED_HELP_ADDRESS, SettingsIcons.OPENING, 0);
        suspendedHelp.setKey(SUSPENDED_HELP);
        suspendedHelp.setOnPreferenceClickListener(row -> {
            HushTelegramPreferenceFragment.openSuspendedHelp(row.getContext());
            return true;
        });
        support = link(context, L10n.t("Support HushTelegram"), null, SettingsIcons.HEART, CategoryTiles.PINK);
        support.setKey(HushTelegramPreferenceFragment.SUPPORT);
        support.setOnPreferenceClickListener(row -> { HushTelegramPreferenceFragment.openSupport(row.getContext()); return true; });
        reset = new HushTelegramPreferenceFragment.Row(context);
        reset.setKey(RESET);
        reset.setPersistent(false);
        // It acts at once, with Undo after, so it goes without a chevron. Its title wears the heading
        // blue with no icon (the 2026-12-28 redesign), so it reads as an action and not a setting.
        reset.actsAtOnce = true;
        reset.setTitle(L10n.t("Reset to defaults"));
        reset.setOnPreferenceClickListener(ignored -> { resetPage(); return true; });
        // Tap to apply changes comes as the switch flips, and the screen's live status reads its
        // count to a screen reader. This only keeps the shared fragment's toast off the screen.
        restartFeedback = (shown, message) -> { };
        AbstractPreferenceFragment.setRestartFeedbackPresenter(restartFeedback);
        empty = new HushTelegramPreferenceFragment.Row(context);
        empty.setTitle(L10n.t("No matching settings"));
        empty.setSummary(L10n.t("Try a different word or clear the search."));
        empty.setSelectable(false);
        empty.setPersistent(false);
        // A screen reader's double tap on the line presses the button it shows, as Enter does, and
        // the line acts at once, so it goes without a chevron.
        HushTelegramPreferenceFragment.Row line = new HushTelegramPreferenceFragment.Row(context);
        line.setPersistent(false);
        line.actsAtOnce = true;
        line.setOnPreferenceClickListener(ignored -> { pressPageAction(); return true; });
        pageStatus = line;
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
            // A marker from the screen before section pages listed the sections open in place: the
            // one opened last becomes the page.
            ArrayList<String> opened = state.getStringArrayList("expanded");
            if (route.isEmpty() && opened != null) {
                for (String id : opened) if (section(id) != null) route = id;
            }
            if (!CHANGED_PAGE.equals(route) && section(route) == null) route = "";
        } else {
            // Nothing saved: the page the screen was asked to open on, such as the one a restart
            // from an older build's restart row left.
            String start = host.startPage();
            route = CHANGED_PAGE.equals(start) || section(start) != null ? start : "";
        }
        source.registerDataSetObserver(changes);
        list.setAdapter(this);
        host.followList(list);
        // The list ignores Enter on a row holding a focusable view, so a status row's Enter
        // presses the button it shows, whose label says what that does.
        list.setOnKeyListener((view, key, event) -> {
            if (key != KeyEvent.KEYCODE_DPAD_CENTER && key != KeyEvent.KEYCODE_ENTER
                    && key != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
            int position = list.getSelectedItemPosition();
            if (position < 0 || position >= getCount() || !carriesAction(getItem(position))) return false;
            View row = list.getSelectedView();
            View action = row == null ? null : row.findViewWithTag(STATUS_ACTION);
            if (action == null) return false;
            if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()) action.performClick();
            return true;
        });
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
        if (state != null) restoreAnchor(state.getString("anchor", ""), state.getInt("position"), state.getInt("offset"));
    }

    /** A section, found by the title its category was given, so a renamed category needs its title changed here too. */
    private void section(String id, String title, @Nullable String detail) {
        for (Preference candidate : page.sections()) {
            if (!title.contentEquals(candidate.getTitle())) continue;
            Preference link = link(screen.getContext(), title, detail, CategoryTiles.glyphOf(id), CategoryTiles.colorOf(id));
            link.setKey("section_" + id);
            link.setOnPreferenceClickListener(ignored -> { navigate(id); return true; });
            Hero hero = new Hero(screen.getContext(), id);
            hero.setKey(PAGE_PREFIX + id);
            hero.setTitle(title);
            sections.add(new Section(id, (PreferenceCategory) candidate, link, hero));
            return;
        }
    }

    /** A switch section's line. Only Ads and Privacy have one; it's searched, and read on the grid. */
    @Nullable
    static String summary(PatchFamily.Page page, Set<PatchFamily> build) {
        switch (page) {
            case ADS: return adsSummary(build);
            case PRIVACY: return privacySummary(build);
            default: return null;
        }
    }

    /**
     * The Ads row's line, from what this build hides: the ads its hooks cover, and "and more"
     * only when another Ads switch is there too. Null when Hide ads covers nothing, since the
     * page then holds only switches the line would leave unnamed.
     */
    @Nullable
    static String adsSummary(Set<PatchFamily> build) {
        if (!build.contains(PatchFamily.HIDE_ADS)) return null;
        Set<PatchFamily.Capability> installed = PatchFamily.HIDE_ADS.installedCapabilities();
        boolean channels = installed.contains(PatchFamily.Capability.CHANNEL_ADS)
                || installed.contains(PatchFamily.Capability.VIDEO_ADS);
        boolean search = installed.contains(PatchFamily.Capability.SEARCH_ADS);
        if (!channels && !search) return null;
        String ads = channels && search ? L10n.t("Ads in channels and search")
                : channels ? L10n.t("Ads in channels") : L10n.t("Ads in search");
        for (PatchFamily family : PatchFamily.Page.ADS.families) {
            if (family != PatchFamily.HIDE_ADS && build.contains(family)) return L10n.f("%1$s, and more", ads);
        }
        return ads;
    }

    /**
     * The Privacy row's line, naming only the switches this build put on that page. The draft
     * preview, gallery camera and phone number switches are off as shipped, so they add "and more"
     * rather than names of their own. A page holding only the draft or camera switch still names
     * it; one holding only the phone number switch has no line.
     */
    @Nullable
    static String privacySummary(Set<PatchFamily> build) {
        boolean reports = build.contains(PatchFamily.DISABLE_ANALYTICS);
        boolean calls = build.contains(PatchFamily.DISABLE_CALL_DEBUG);
        boolean drafts = build.contains(PatchFamily.DISABLE_DRAFT_PREVIEWS);
        boolean camera = build.contains(PatchFamily.GALLERY_CAMERA_ON_TAP);
        boolean others = build.contains(PatchFamily.HIDE_PHONE_NUMBER);
        String named = reports && calls ? L10n.t("Usage reports and call diagnostics")
                : reports ? L10n.t("Usage reports") : calls ? L10n.t("Call diagnostics") : null;
        if (named == null) {
            if (drafts) return camera || others ? L10n.f("%1$s, and more", L10n.t("Draft link previews")) : L10n.t("Draft link previews");
            if (camera) return others ? L10n.f("%1$s, and more", L10n.t("Gallery camera")) : L10n.t("Gallery camera");
            return null;
        }
        return drafts || camera || others ? L10n.f("%1$s, and more", named) : named;
    }

    /** A row only this view draws: a glyph, white on a [tile] in that color, or in the heading color with no tile. */
    private static Preference link(Context context, String title, @Nullable String summary, String icon, int tile) {
        Preference row = new HushTelegramPreferenceFragment.Row(context);
        row.setTitle(title);
        row.setSummary(summary);
        row.setIcon(SettingsIcons.icon(context, icon, tile != 0 ? android.graphics.Color.WHITE : palette().heading));
        CategoryTiles.wear(row, tile);
        row.setPersistent(false);
        return row;
    }

    boolean listMode() {
        return listMode;
    }

    boolean gridMode() {
        return gridMode;
    }

    /** "" for the main page, a section's id, or {@link #CHANGED_PAGE}. */
    String route() {
        return route;
    }

    /** Whether [id]'s page is the one showing, with no search over it. */
    boolean showing(String id) {
        return query.isEmpty() && id.equals(route);
    }

    /**
     * Shows every section's rows on the one page under their headings ([list]), or the sections,
     * and keeps the choice for the next time the screen opens. The list goes back to its top.
     */
    void showAsList(boolean show) {
        if (listMode == show) return;
        listMode = show;
        screen.getContext().getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE).edit().putBoolean(LIST_VIEW, show).apply();
        refocus = null;
        leave();
        route = "";
        rebuild();
        showPage();
        HeaderColumn column = column();
        if (column != null) column.expand();
        showAt(0, 0);
    }

    /**
     * Shows the main page's sections as tiles ([show]) or as rows on their group cards, and keeps
     * the choice for the next time the screen opens. The switch's own row stays where it was on
     * the screen, so the person sees what changed above it.
     */
    void showAsGrid(boolean show) {
        if (gridMode == show) return;
        int at = visible.indexOf(gridToggle);
        View bound = at < 0 ? null : list.getChildAt(at - list.getFirstVisiblePosition());
        int top = bound == null ? 0 : bound.getTop();
        gridMode = show;
        screen.getContext().getSharedPreferences(VIEW_STORE, Context.MODE_PRIVATE).edit().putBoolean(GRID_VIEW, show).apply();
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

    private boolean home() {
        return route.isEmpty();
    }

    private void showPage() {
        Section open = section(route);
        CharSequence title = open != null ? open.category.getTitle()
                : CHANGED_PAGE.equals(route) ? changed.getTitle() : "HushTelegram";
        host.showPage(title, home(), query);
        host.showViewToggle(listMode);
    }

    @Nullable
    private Section section(@Nullable String id) {
        if (id == null || id.isEmpty()) return null;
        for (Section section : sections) if (section.id.equals(id)) return section;
        return null;
    }

    @Nullable
    private Section sectionOf(Preference item) {
        for (Section section : sections) if (section.link == item) return section;
        return null;
    }

    /** The column the list sits in, whose top scrolls away over it, or null outside the settings screen. */
    @Nullable
    private HeaderColumn column() {
        for (android.view.ViewParent parent = list.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof HeaderColumn) return (HeaderColumn) parent;
        }
        return null;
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

    /**
     * Goes to [destination]: a section's page or {@link #CHANGED_PAGE} at its top, or the main page,
     * where it was left, for anything else.
     */
    void navigate(String destination) {
        Section target = section(destination);
        boolean changes = CHANGED_PAGE.equals(destination);
        String from = route;
        if (home() && query.isEmpty()) {
            // Back from the page comes back to this place on the main page.
            View first = list.getChildAt(0);
            backPosition = list.getFirstVisiblePosition();
            backOffset = first == null ? 0 : first.getTop();
            backAnchor = backPosition < getCount() ? rowToken(getItem(backPosition)) : "";
        }
        leave();
        pageStatusHeight = 0;
        query = "";
        route = target != null || changes ? destination : "";
        Section came = section(from);
        // Back to the grid puts focus on the tile of the page it came from, as it does on its row.
        boolean tiles = gridMode && !listMode;
        refocus = target != null ? target.hero : changes ? changedHero
                : CHANGED_PAGE.equals(from) ? (tiles ? grid : changed)
                : came == null ? null : tiles ? grid : came.link;
        focusTile = route.isEmpty() && tiles ? (came != null ? came.id : CHANGED_PAGE.equals(from) ? CHANGED_PAGE : null) : null;
        host.hideUndo();
        rebuild();
        showPage();
        HeaderColumn column = column();
        if (!route.isEmpty()) {
            if (column != null) column.expand();
            showAt(0, 0);
        } else {
            restoreAnchor(backAnchor, backPosition, backOffset);
        }
        list.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);
    }

    /** The section open now has been seen: its rows are no longer new. */
    private void leave() {
        Section open = section(route);
        if (dots != null && open != null) dots.left(open.category);
    }

    /** Opens the section [preference] belongs to, or is, and lands on its row. */
    boolean open(Preference preference) {
        for (Section section : sections) {
            if (preference != section.category && preference.getParent() != section.category) continue;
            navigate(section.id);
            // A link to one setting lands on its row rather than the page's top, with the row's
            // heading above it in a split section.
            int row = visible.indexOf(preference);
            if (row > 0 && groupHeadings.containsValue(visible.get(row - 1))) row--;
            if (row > 0) showAt(row, 0);
            return true;
        }
        return false;
    }

    void search(String text) {
        if (query.equals(text)) return;
        refocus = null;
        if (query.isEmpty()) rememberIndex();
        pageStatusHeight = 0;
        query = text;
        rebuild();
        if (query.isEmpty()) restoreAnchor(homeAnchor, homePosition, homeOffset);
        else showAt(0, 0);
    }

    /**
     * Back ends a search and folds its field, back to where the page was; an open field with
     * nothing typed folds; then a page goes back to the main page; with none of these the screen
     * closes. So one Back ends a search and the next leaves the page.
     */
    boolean back() {
        if (!query.isEmpty()) {
            search("");
            showPage();
            host.foldSearch();
            return true;
        }
        if (host.foldSearch()) return true;
        if (!home()) {
            navigate("");
            return true;
        }
        return false;
    }

    /** Restarts Telegram, which opens this screen again as it is now ({@link ReopenSettingsAfterRestart}). */
    void restartNow() {
        ReopenSettingsAfterRestart.restartInto(screen.getContext(), restartTarget());
    }

    /**
     * Reset to defaults: the open page's switches back the way they started, through their rows as
     * a tap would go, so each is saved and a restart is noted where one is needed, and its choices
     * with them. Undo under the page puts them back. Pause, Debug logging, the locks and what a
     * passcode guards, the ways into these settings and what was typed or picked from the phone's
     * files stay as they are.
     */
    void resetPage() {
        Section open = section(route);
        if (open == null || SettingsLock.refuses() || HushTelegramPreferenceFragment.heldForImport()) return;
        Map<TwoStatePreference, Boolean> before = new LinkedHashMap<>();
        collectChanged(open.category, before);
        Map<Setting<?>, Object> choices = new LinkedHashMap<>();
        collectChanged(open.category, HushTelegramPreferenceFragment.resettableChoices(), choices);
        if (before.isEmpty() && choices.isEmpty()) {
            Utils.showToastLong(L10n.t("This page is already at its defaults."));
            return;
        }
        for (Map.Entry<TwoStatePreference, Boolean> row : before.entrySet()) {
            change(row.getKey(), HushTelegramPreferenceFragment.defaultOf(row.getKey()));
        }
        Map<Setting<?>, Object> defaults = new LinkedHashMap<>();
        for (Setting<?> choice : choices.keySet()) defaults.put(choice, choice.defaultValue);
        page.saveChoices(defaults);
        host.showUndo(L10n.t("This page is back to its defaults."), () -> {
            if (SettingsLock.refuses() || HushTelegramPreferenceFragment.heldForImport()) return;
            for (Map.Entry<TwoStatePreference, Boolean> row : before.entrySet()) {
                change(row.getKey(), row.getValue());
            }
            page.saveChoices(choices);
            Utils.showToastLong(L10n.t("Settings restored."));
        });
    }

    /**
     * Turns [row] to [value] as a tap does: its change listener goes first, which does the work
     * that isn't only saving and may turn the change down.
     */
    private static void change(TwoStatePreference row, boolean value) {
        if (row.isChecked() == value) return;
        Preference.OnPreferenceChangeListener first = row.getOnPreferenceChangeListener();
        if (first == null || first.onPreferenceChange(row, value)) row.setChecked(value);
    }

    /** Whether [group] has a switch Reset to defaults can reach. */
    private static boolean resettable(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup && resettable((PreferenceGroup) row)) return true;
            if (HushTelegramPreferenceFragment.resettable(row)) return true;
        }
        return false;
    }

    private static void collectChanged(PreferenceGroup group, Map<TwoStatePreference, Boolean> before) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) {
                collectChanged((PreferenceGroup) row, before);
            } else if (HushTelegramPreferenceFragment.resettable(row) && row.isEnabled()) {
                TwoStatePreference toggle = (TwoStatePreference) row;
                if (toggle.isChecked() != HushTelegramPreferenceFragment.defaultOf(toggle)) before.put(toggle, toggle.isChecked());
            }
        }
    }

    /** Every choice of [known] shown in [group] that isn't at its default, with what it's saved as. */
    private static void collectChanged(PreferenceGroup group, Map<String, Setting<?>> known, Map<Setting<?>, Object> before) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference row = group.getPreference(i);
            if (row instanceof PreferenceGroup) {
                collectChanged((PreferenceGroup) row, known, before);
                continue;
            }
            Setting<?> choice = HushTelegramPreferenceFragment.resettableChoice(known, row);
            if (choice != null && !choice.savedValue().equals(choice.defaultValue)) before.put(choice, choice.savedValue());
        }
    }

    private void showAt(int position, int offset) {
        if (getCount() == 0) return;
        position = Math.max(0, Math.min(position, getCount() - 1));
        // A header resize otherwise syncs the old page's visible children back over this
        // selection in touch mode. Rebind when changing pages; normal preference updates
        // still keep their current views and scroll position through notifyDataSetChanged.
        list.setAdapter(this);
        // Outside touch mode, selection skips an informational row. Scroll to it without
        // turning the notice into an action: place the next selectable row below its height.
        int anchor = position;
        int top = offset;
        if (!list.isInTouchMode()) {
            int width = list.getWidth() > 0 ? list.getWidth()
                    : screen.getContext().getResources().getDisplayMetrics().widthPixels;
            width -= list.getPaddingLeft() + list.getPaddingRight();
            while (anchor >= 0 && anchor < getCount() && !isEnabled(anchor)) {
                View preceding = getView(anchor, null, list);
                preceding.measure(View.MeasureSpec.makeMeasureSpec(Math.max(0, width), View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                top += preceding.getMeasuredHeight();
                anchor++;
            }
        }
        list.setSelectionFromTop(anchor < getCount() ? anchor : position, anchor < getCount() ? top : offset);
    }

    private void rememberIndex() {
        View first = list.getChildAt(0);
        homePosition = list.getFirstVisiblePosition();
        homeOffset = first == null ? 0 : first.getTop();
        homeAnchor = homePosition < getCount() ? rowToken(getItem(homePosition)) : "";
    }

    void save(Bundle out) {
        out.putBundle(STATE, currentState());
    }

    private Bundle currentState() {
        if (query.isEmpty()) rememberIndex();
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
        int position = list.getFirstVisiblePosition();
        state.putInt("position", position);
        state.putString("anchor", position < getCount() ? rowToken(getItem(position)) : "");
        View first = list.getChildAt(0);
        state.putInt("offset", first == null ? 0 : first.getTop());
        return state;
    }

    /** A name for [item] that stays the same across a rebuild, rotation or restart. */
    private String rowToken(Preference item) {
        Section section = sectionOf(item);
        if (section != null) return "section:" + section.id;
        for (Map.Entry<PatchFamily.Group, Preference> heading : groupHeadings.entrySet())
            if (heading.getValue() == item) return "group:" + heading.getKey().name();
        for (Section owner : sections) {
            if (item == owner.category) return "heading:" + owner.id;
            if (item == owner.hero) return "page:" + owner.id;
        }
        for (int group = 0; group < groupLabels.length; group++) if (item == groupLabels[group]) return "label:" + group;
        if (item == changedHero) return "page:" + CHANGED_PAGE;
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

    /** The restart marker: the open page, the search and the list's place, as one link. */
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

    /** The state a restart marker carries, or null when [value] is an older plain page name. */
    @Nullable
    static Bundle restartState(String value) {
        if (value == null || !value.startsWith(RESTART_STATE + "?")) return null;
        Bundle state = new Bundle();
        // A marker that doesn't read as one opens the main page at the top. Settings are separate.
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
                state.putInt(key, 0);
            }
        }
        return state;
    }

    void close() {
        leave();
        source.unregisterDataSetObserver(changes);
        AbstractPreferenceFragment.clearRestartFeedbackPresenter(restartFeedback);
    }

    /** A change that waits for a restart was made or taken back: Tap to apply changes comes, goes or counts again. */
    void restartChanged() { rebuild(); }

    /**
     * The main page shows the status card only when something is off the usual: a pause, a pause
     * or resume waiting for a restart, Ultra lite mode, or a newer release. Otherwise it's in the
     * model, not drawn.
     */
    private static boolean statusWorthShowing(Context context) {
        return HushTelegramPause.isPaused() || HushTelegramPause.pausesNextStart(context)
                || UltraLite.statusLine() != null || ReleaseCheck.statusLine() != null;
    }

    /**
     * Whether [section] has a row on the main page. Settings backup holds only Export and Import,
     * which the main page shows at its bottom, unless this build put the look switch there too.
     */
    private boolean listed(Section section) {
        if (!"Settings backup".equals(section.id)) return true;
        for (int i = 0; i < section.category.getPreferenceCount(); i++) {
            if (!page.backupRows().contains(section.category.getPreference(i))) return true;
        }
        return false;
    }

    private void rebuild() {
        int firstShown = list.getChildCount() == 0 ? -1 : list.getFirstVisiblePosition();
        Preference anchor = firstShown >= 0 && firstShown < visible.size() ? visible.get(firstShown) : null;
        int anchorTop = list.getChildCount() == 0 ? 0 : list.getChildAt(0).getTop();
        visible.clear();
        cards.clear();
        if (dots != null) dots.searching(!query.isEmpty());
        String terms = normalized(query).trim();
        Section open = section(route);
        // Export and Import wear green tiles among the main page's bottom rows, and their line
        // icons on their own page.
        boolean bottom = terms.isEmpty() && home() && !listMode;
        for (Preference backup : page.backupRows()) CategoryTiles.wear(backup, bottom ? CategoryTiles.GREEN : 0);
        if (!terms.isEmpty()) {
            for (Section section : sections) {
                boolean headingAdded = false;
                for (int i = 0; i < section.category.getPreferenceCount(); i++) {
                    Preference row = section.category.getPreference(i);
                    // A red ! switch is found by its red line too, which is how the notice's See them lists them.
                    if (!matches(terms, section.category.getTitle(), row.getTitle(), ownSummary(row), patchName(row),
                            TelegramSees.marked(row) ? TelegramSees.line() : null)) continue;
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
            if (matches(terms, support.getTitle(), SUPPORT_ALIASES)) visible.add(support);
            host.showResults(visible.size() - headings());
            if (visible.isEmpty()) visible.add(empty);
            else addPageStatus(0);
        } else if (CHANGED_PAGE.equals(route)) {
            visible.add(changedHero);
            addChangedRows();
            if (visible.size() == 1) visible.add(noneChanged);
            else addPageStatus(1);
        } else if (open != null) {
            visible.add(open.hero);
            addPageRows(open);
            if (!NO_RESET.contains(open.id) && resettable(open.category)) visible.add(reset);
            // Under the page's name, as the main page's card would say it.
            addPageStatus(1);
        } else {
            if (statusWorthShowing(screen.getContext())) visible.add(screen.getPreference(0));
            if (listMode) {
                // The long list names each section over its rows, as search does.
                for (Section section : sections) {
                    if (section.category.getPreferenceCount() == 0) continue;
                    visible.add(section.category);
                    addPageRows(section);
                }
            } else if (gridMode) {
                // One tile per section, in the order the group cards list them, standing in for
                // both the rows and the groups' names.
                List<CategoryGrid.Tile> tiles = new ArrayList<>();
                for (int group = 0; group < CategoryTiles.GROUPS; group++) {
                    for (Section section : sections) {
                        if (CategoryTiles.groupOf(section.id) != group || !listed(section)) continue;
                        tiles.add(new CategoryGrid.Tile(section.id, section.link.getTitle(), section.link.getSummary(),
                                holdsNew(section)));
                    }
                    if (group == CategoryTiles.APP) {
                        changed.setSummary(changedSummary());
                        tiles.add(new CategoryGrid.Tile(CHANGED_PAGE, changed.getTitle(), changed.getSummary()));
                    }
                }
                grid.show(tiles);
                visible.add(grid);
            } else {
                for (int group = 0; group < CategoryTiles.GROUPS; group++) {
                    boolean labelled = false;
                    for (Section section : sections) {
                        if (CategoryTiles.groupOf(section.id) != group || !listed(section)) continue;
                        if (!labelled) visible.add(groupLabels[group]);
                        labelled = true;
                        visible.add(section.link);
                    }
                    if (group == CategoryTiles.APP) {
                        if (!labelled) visible.add(groupLabels[group]);
                        changed.setSummary(changedSummary());
                        visible.add(changed);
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
            visible.add(support);
        }
        host.showChips(open != null && terms.isEmpty() ? chips() : null, route, this::navigate);
        showRestart();
        if (terms.isEmpty()) host.showResults(-1);
        bindToolbar();
        // Undo can remove the entire status card. Reserve its former scroll range at the
        // bottom until navigation, without retaining a stale status row or changing choices.
        int bottomPadding = normalBottomPadding + (visible.contains(pageStatus) ? 0 : pageStatusHeight);
        if (list.getPaddingBottom() != bottomPadding) {
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), bottomPadding);
        }
        notifyDataSetChanged();
        keepPlace(anchor, firstShown, anchorTop);
    }

    /** The steps and the help link under If your account gets suspended. */
    private List<Preference> suspendedRows() {
        List<Preference> rows = new ArrayList<>(suspendedSteps);
        rows.add(suspendedHelp);
        return rows;
    }

    /** A chip per section with a row on the main page, in the main page's order, for the strip under a page's search. */
    private List<CategoryStrip.Chip> chips() {
        List<CategoryStrip.Chip> chips = new ArrayList<>();
        for (int group = 0; group < CategoryTiles.GROUPS; group++) {
            for (Section section : sections) {
                if (CategoryTiles.groupOf(section.id) != group || !listed(section) && !section.id.equals(route)) continue;
                // A tab goes by its name alone (the 2026-12-28 redesign): the rows on its page
                // carry their dots, and the main page's row and grid tile carry the page's.
                chips.add(new CategoryStrip.Chip(section.id, section.category.getTitle()));
            }
        }
        return chips;
    }

    /** Whether [section]'s page holds a switch that's new, for its tile and chip (#167). */
    private boolean holdsNew(Section section) {
        return dots != null && dots.holdsNew(section.category);
    }

    /**
     * Every switch whose saved value isn't the one it starts with, under its section's title the
     * way search shows rows. Each is the section's own row, so flipping it back goes through the
     * same save, refusal and restart as anywhere else, and the page drops it once the change is saved.
     */
    private void addChangedRows() {
        for (Section section : sections) {
            boolean headed = false;
            for (int i = 0; i < section.category.getPreferenceCount(); i++) {
                Preference row = section.category.getPreference(i);
                if (!isChanged(row)) continue;
                if (!headed) visible.add(section.category);
                headed = true;
                visible.add(row);
            }
        }
    }

    /** The Changed switches row's line: how many switches aren't the way they started. */
    private String changedSummary() {
        int count = 0;
        for (Section section : sections) {
            for (int i = 0; i < section.category.getPreferenceCount(); i++) {
                if (isChanged(section.category.getPreference(i))) count++;
            }
        }
        return count == 0 ? L10n.t("Every switch is the way it started.")
                : L10n.quantity(screen.getContext(), count, "%1$d switch differs from how it started. Open to flip it back.",
                        "%1$d switches differ from how they started. Open to flip any of them back.", count);
    }

    /** Whether a row is a switch whose saved value isn't the one it starts with. */
    private static boolean isChanged(Preference row) {
        if (!(row instanceof TwoStatePreference) || !row.hasKey()) return false;
        Setting<?> setting = Setting.getSettingFromPath(row.getKey());
        return setting instanceof BooleanSetting && !setting.isSetToDefault();
    }

    /**
     * Tap to apply changes under the page while a change waits for a restart, and the screen's live
     * status with the count in words: every rebuild comes through here, and only a new count is a
     * change to read.
     */
    private void showRestart() {
        Context context = screen.getContext();
        int count = ReopenSettingsAfterRestart.changesWaiting(context);
        host.showRestart(count > 0);
        host.showRestartStatus(count <= 0 ? null : L10n.quantity(context, count,
                "Restart Telegram to apply this change", "Restart Telegram to apply %1$d changes", count));
    }

    /**
     * Keeps the row at the top of the list where it was when rows come or go above it on the same
     * page: the status card, a pause line. At the very top a new row is left to push the list down,
     * so it's seen.
     */
    private void keepPlace(Preference anchor, int position, int offset) {
        String pageWas = rebuiltPage;
        rebuiltPage = route + '\n' + query + '\n' + listMode + '\n' + gridMode + '\n' + suspendedOpen;
        if (!rebuiltPage.equals(pageWas) || anchor == null || position < 0) return;
        int next = visible.indexOf(anchor);
        if (next >= 0 && next != position && (position > 0 || offset < 0)) list.setSelectionFromTop(next, offset);
    }

    /**
     * A section's rows. A long section is split into its groups, each under its heading in a card
     * of its own, and a row with no switch of its own, like Sticker size or Filters for groups,
     * stays with the switch above it. A row whose family no group lists leads the section rather
     * than going missing.
     */
    private void addPageRows(Section section) {
        PreferenceCategory category = section.category;
        int count = category.getPreferenceCount();
        Preference[] rows = new Preference[count];
        PatchFamily[] owners = new PatchFamily[count];
        PatchFamily owner = null;
        boolean split = false;
        for (int i = 0; i < count; i++) {
            rows[i] = category.getPreference(i);
            PatchFamily family = rows[i].hasKey() ? PatchFamily.Group.owner(rows[i].getKey()) : null;
            if (family != null) owner = family;
            owners[i] = owner;
            split |= owner != null && PatchFamily.Group.of(owner) != null;
        }
        if (!split) {
            for (Preference row : rows) {
                visible.add(row);
                cards.put(row, "local_notification_status".equals(row.getKey()) ? row : section);
            }
            return;
        }
        for (int i = 0; i < count; i++) {
            if (owners[i] == null || PatchFamily.Group.of(owners[i]) == null) {
                visible.add(rows[i]);
                cards.put(rows[i], section);
            }
        }
        for (PatchFamily.Group group : PatchFamily.Group.values()) {
            boolean headed = false;
            for (PatchFamily family : group.families) {
                for (int i = 0; i < count; i++) {
                    if (owners[i] != family) continue;
                    if (!headed) {
                        Preference heading = heading(group);
                        visible.add(heading);
                        cards.put(heading, heading);
                        headed = true;
                    }
                    visible.add(rows[i]);
                    cards.put(rows[i], group);
                }
            }
        }
    }

    private Preference heading(PatchFamily.Group group) {
        Preference heading = groupHeadings.get(group);
        if (heading == null) {
            heading = new HushTelegramPreferenceFragment.Heading(screen.getContext());
            heading.setTitle(group.label());
            groupHeadings.put(group, heading);
        }
        return heading;
    }

    private int headings() {
        int count = 0;
        for (Preference item : visible) if (item instanceof PreferenceCategory) count++;
        return count;
    }

    /**
     * Puts a short line at [at] in a search, a page or the changed page while HushTelegram is
     * paused or a pause or its end waits for a restart, when it shows a switch Pause reaches. On a
     * paused start the switches keep showing what was saved, which read as active without it.
     * Nothing here changes a saved choice. The main page has the status card for this.
     */
    private void addPageStatus(int at) {
        Context context = screen.getContext();
        boolean paused = HushTelegramPause.isPaused();
        boolean nextPaused = HushTelegramPause.pausesNextStart(context);
        pageAction = (paused || nextPaused) && showsPausable();
        if (!pageAction) return;
        pageStatus.setTitle(paused ? L10n.t("HushTelegram is paused") : L10n.t("HushTelegram is on"));
        // Worded like the Pause switch: Debug logging and what was set when patching stay in.
        pageStatus.setSummary(paused == nextPaused
                ? L10n.t("Until you resume, every switch except Debug logging acts as if it were off. Your "
                        + "choices stay saved. Edits made when you patched stay in.")
                : paused ? L10n.t("HushTelegram turns back on when Telegram restarts.")
                : L10n.t("HushTelegram pauses when Telegram restarts."));
        pageStatus.setIcon(SettingsIcons.icon(context, paused ? SettingsIcons.PAUSE : SettingsIcons.PATCHED,
                paused ? palette().summary : palette().heading));
        visible.add(Math.min(at, visible.size()), pageStatus);
    }

    /** Whether the page shows a setting Pause answers for, or the Pause switch itself. */
    private boolean showsPausable() {
        for (Preference row : visible) {
            Setting<?> setting = row.hasKey() ? Setting.getSettingFromPath(row.getKey()) : null;
            if (setting != null && (!setting.isKeptWhenPaused() || setting == BaseSettings.PAUSED)) return true;
        }
        return false;
    }

    /**
     * The summary a row is searched by. A backup or report row shows a running line and then a
     * result in its summary, and those would list it under the wrong search or lose it mid-run.
     */
    @Nullable
    private static CharSequence ownSummary(Preference row) {
        if (row instanceof SettingsBackupPreference) return ((SettingsBackupPreference) row).restingSummary();
        if (row instanceof ExportDiagnosticReportPreference) return ((ExportDiagnosticReportPreference) row).restingSummary();
        return row.getSummary();
    }

    /** Whether every one of [terms] is in one of [texts], accents and case aside. */
    private static boolean matches(String terms, CharSequence... texts) {
        StringBuilder all = new StringBuilder();
        for (CharSequence text : texts) if (text != null) all.append(text).append(' ');
        String haystack = normalized(all.toString());
        for (String term : terms.split("\\s+")) if (!haystack.contains(term)) return false;
        return true;
    }

    /**
     * The name in Morphe Manager of the patch [row] belongs to, so search finds a switch by the name
     * it was picked by: its own switch's patch, or for a row that hangs off a switch, that switch's.
     * Null for a row no patch owns.
     */
    @Nullable
    private static String patchName(Preference row) {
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
    /**
     * A row with a Pause, Resume or Undo button counts too, so a keyboard stops on it and Enter
     * presses the button (the key listener). A tap still isn't an item click: the list skips
     * those on rows holding a focusable view, and TalkBack reads that row as it did.
     */
    @Override public boolean isEnabled(int position) {
        Preference item = getItem(position);
        return (item.isEnabled() && item.isSelectable()) || carriesAction(item);
    }

    private boolean carriesAction(Preference item) {
        return item == screen.getPreference(0) || (item == pageStatus && pageAction);
    }
    // Preference creates several incompatible layouts. Never recycle one kind into another.
    @Override public int getItemViewType(int position) { return IGNORE_ITEM_VIEW_TYPE; }

    @Override public View getView(int position, View recycled, ViewGroup parent) {
        Preference item = getItem(position);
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
        // The grid's tiles are cards of their own, on the page between the cards above and below.
        if (item instanceof Hero || item instanceof GroupLabel || item == grid) return row;
        if (!(item instanceof PreferenceCategory)) {
            Object group = group(item);
            boolean first = position == 0 || group(getItem(position - 1)) != group;
            boolean last = position + 1 == getCount() || group(getItem(position + 1)) != group;
            palette().paintSurface(row, item, first, last, item == screen.getPreference(0), false);
            Section section = sectionOf(item);
            if (section != null || item == changed || item == support) {
                // A section's own line stays in the searchable model and on the grid, while this
                // list stays compact enough to scan every section at a glance.
                TextView summary = row.findViewById(android.R.id.summary);
                if (summary != null) summary.setVisibility(View.GONE);
                int side = palette().rowSide(row);
                boolean plain = ScreenColors.plainRows();
                // The card's own 6 dp edge above its first row and below its last.
                int above = first && !plain ? 6 : 0;
                int below = last && !plain ? 6 : 0;
                row.setMinimumHeight(dp(ScreenColors.ROW_MIN_DP + above + below));
                row.setPaddingRelative(side, dp(8 + above), side, dp(8 + below));
                ImageView icon = row.findViewById(android.R.id.icon);
                if (icon != null && icon.getParent() instanceof View) {
                    ViewGroup.LayoutParams size = ((View) icon.getParent()).getLayoutParams();
                    if (size instanceof LinearLayout.LayoutParams) {
                        ((LinearLayout.LayoutParams) size).gravity = android.view.Gravity.CENTER_VERTICAL;
                    }
                }
            }
            if (dots != null) dots.paint(row, item, false, palette().accent);
        }
        if (item == suspended) bindSuspended(row);
        if (item == screen.getPreference(0)) {
            // The status card stays a card in either look, as a panel apart from the rows.
            int side = dp(ScreenColors.CARD_INSET + ScreenColors.CARD_TEXT);
            row.setPaddingRelative(side, dp(14), side, dp(14));
            TextView title = row.findViewById(android.R.id.title);
            if (title != null) title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
            bindStatus(row);
        }
        if (item == pageStatus) {
            row.setMinimumHeight(Math.max(row.getMinimumHeight(), pageStatusHeight));
            if (pageAction) bindAction(row, HushTelegramPause.isPaused(), HushTelegramPause.pausesNextStart(screen.getContext()), true);
        }
        return row;
    }

    /**
     * If your account gets suspended says whether it's open, its chevron turned down while it is,
     * and a screen reader can open or fold it.
     */
    private void bindSuspended(View row) {
        boolean open = suspendedOpen;
        View arrow = row.findViewWithTag(ScreenColors.CHEVRON);
        if (arrow != null) {
            boolean rtl = row.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            arrow.setRotation(open ? 90 * (rtl ? -1 : 1) : 0);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) row.setStateDescription(L10n.t(open ? "Expanded" : "Collapsed"));
        row.setAccessibilityDelegate(new HushTelegramPreferenceFragment.RowSemantics(suspended, Button.class) {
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
        boolean nextPaused = HushTelegramPause.pausesNextStart(screen.getContext());
        boolean paused = HushTelegramPause.isPaused();
        TextView summary = row.findViewById(android.R.id.summary);
        if (!paused && !nextPaused && UltraLite.statusLine() == null && ReleaseCheck.statusLine() == null) {
            summary.setText(AbstractPreferenceFragment.restartPending.isEmpty()
                    ? L10n.t("Your switches are working.")
                    : L10n.t("A change here applies after Telegram restarts."));
        } else if (paused && nextPaused && HushTelegramPause.reason() == HushTelegramPause.Reason.SWITCH
                && !markerLeft()) {
            // A marker Resume couldn't remove keeps the card's own line, which says what to do.
            summary.setText(L10n.t("Your choices are saved. Tap Resume, then restart Telegram."));
        }
        bindAction(row, paused, nextPaused, false);
    }

    /**
     * The toolbar's Pause, Resume or Undo, on the main page while no search runs. It steps aside
     * while the status card is drawn, which carries the same button beside what it means, and when
     * this build has no Pause switch to turn on.
     */
    private void bindToolbar() {
        Button action = host.pauseAction;
        if (action == null) return;
        boolean paused = HushTelegramPause.isPaused();
        boolean nextPaused = HushTelegramPause.pausesNextStart(screen.getContext());
        boolean shown = home() && query.isEmpty() && !visible.contains(screen.getPreference(0))
                && page.findPreference(BaseSettings.PAUSED.key) instanceof SwitchPreference;
        action.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (!shown) return;
        action.setText(paused != nextPaused ? L10n.t("Undo") : nextPaused ? L10n.t("Resume") : L10n.t("Pause"));
        action.setOnClickListener(ignored -> act(nextPaused, null, false));
    }

    /**
     * Pause, Resume or Undo in [row], whichever changes the next start. The list keeps its place,
     * so the page the button is on stays where it was.
     */
    private void bindAction(View row, boolean paused, boolean nextPaused, boolean pageStatusAction) {
        ViewGroup frame = row.findViewById(android.R.id.widget_frame);
        frame.removeAllViews();
        // Some platform preference templates give this frame MATCH_PARENT height. That measures
        // the button against the shorter text column and clips its 48dp target on Android 13.
        ViewGroup.LayoutParams frameSize = frame.getLayoutParams();
        frameSize.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        frame.setLayoutParams(frameSize);
        Button action = new Button(screen.getContext());
        action.setText(paused != nextPaused ? L10n.t("Undo") : nextPaused ? L10n.t("Resume") : L10n.t("Pause"));
        action.setAllCaps(false);
        action.setTextSize(14);
        action.setTextColor(palette().onAccent);
        action.setBackground(new android.graphics.drawable.InsetDrawable(
                palette().control(action, palette().accent, ScreenColors.BUTTON_RADIUS, false),
                0, dp(6), 0, dp(6)));
        action.setMinWidth(dp(48));
        action.setMinHeight(dp(48));
        action.setMinimumWidth(dp(48));
        action.setMinimumHeight(dp(48));
        action.setPadding(dp(14), 0, dp(14), 0);
        action.setTag(STATUS_ACTION);
        action.setOnClickListener(ignored -> act(nextPaused, row, pageStatusAction));
        // From one and a half times the text size, a button beside the text leaves the name too
        // little room and it breaks inside the word, so the button goes under the text there.
        TextView summary = row.findViewById(android.R.id.summary);
        if (screen.getContext().getResources().getConfiguration().fontScale >= 1.5f
                && summary != null && summary.getParent() instanceof android.widget.RelativeLayout) {
            android.widget.RelativeLayout.LayoutParams place = new android.widget.RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            place.addRule(android.widget.RelativeLayout.BELOW, android.R.id.summary);
            place.addRule(android.widget.RelativeLayout.ALIGN_PARENT_START);
            ViewGroup column = (ViewGroup) summary.getParent();
            View earlier = column.findViewWithTag(STATUS_ACTION);
            if (earlier != null) column.removeView(earlier);
            column.addView(action, place);
            frame.setVisibility(View.GONE);
            return;
        }
        frame.addView(action, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.setVisibility(View.VISIBLE);
    }

    /** What a Pause, Resume or Undo button does. [row] is the status row it sits in, or null for the toolbar's. */
    private void act(boolean nextPaused, @Nullable View row, boolean pageStatusAction) {
        // Resume always goes through. Pause, or Undo on a resume, waits for the settings lock.
        if (!nextPaused && SettingsLock.refuses()) return;
        if (pageStatusAction && row != null) pageStatusHeight = Math.max(pageStatusHeight, row.getHeight());
        if (nextPaused) {
            page.resumeFromOverview();
        } else {
            Preference pause = page.findPreference(BaseSettings.PAUSED.key);
            if (pause instanceof SwitchPreference) ((SwitchPreference) pause).setChecked(!nextPaused);
        }
        rebuild();
        Preference card = screen.getPreference(0);
        if (row == null && visible.contains(card)) {
            // The toolbar's button steps aside for the card, which carries it from here. TalkBack's
            // focus went with the button and nothing said what the tap did (S22, 2026-10-30), so
            // the card comes into view and takes the focus.
            refocus = card;
            showAt(visible.indexOf(card), 0);
        }
    }

    /** Presses the Pause, Resume or Undo the page's line shows. */
    private void pressPageAction() {
        View row = list.findViewWithTag(pageStatus);
        View action = row == null ? null : row.findViewWithTag(STATUS_ACTION);
        if (action != null) action.performClick();
    }

    private boolean markerLeft() {
        java.io.File marker = HushTelegramPause.markerFile(screen.getContext());
        return marker != null && marker.exists();
    }

    private int dp(int value) { return Math.round(value * screen.getContext().getResources().getDisplayMetrics().density); }

    /**
     * The rows that share one card: a group's sections, a section's rows, the list and grid
     * switches, Export with Import, and If your account gets suspended with what opens under it.
     * Anything else stands alone.
     */
    Object group(Preference item) {
        Object card = cards.get(item);
        if (card != null) return card;
        Section section = sectionOf(item);
        if (section != null) return groupCards[CategoryTiles.groupOf(section.id)];
        if (item == changed) return groupCards[CategoryTiles.APP];
        if (item == suspended || suspendedSteps.contains(item) || item == suspendedHelp) return suspended;
        if (item == listToggle || item == gridToggle) return listToggle;
        if (item == screen.getPreference(0) || item == reset || item == report || item == support) return item;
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

    /** The top of a section's page, named for it: a little room under the tabs ({@link PageHero}). */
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

    /** A group's name over its sections' card on the main page. */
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
            HushTelegramPreferenceFragment.showAllText(view);
            View icon = view.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) ((View) icon.getParent()).setVisibility(View.GONE);
            ScreenColors.DEFAULT.paintGroupLabel(view);
        }
    }
}
