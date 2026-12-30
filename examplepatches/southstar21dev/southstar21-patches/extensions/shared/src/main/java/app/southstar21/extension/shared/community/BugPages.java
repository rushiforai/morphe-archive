package app.southstar21.extension.shared.community;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Bug reports and suggestions in the settings menu (row K of the boards): your reports with what's open,
 * the form with its Review sheet, and one report as it stands on GitHub. Pages are built again when
 * you come back to them, so what they show, the form's typed words included, is kept here.
 * Nothing here may take the app down: every call into the data layer is guarded.
 */
final class BugPages {
    private static final String TAG = CommunityApp.get().logTag();
    private static final String NOT_SURE = Diagnostics.NOT_SURE, SETTINGS_MENU = Diagnostics.SETTINGS_MENU;
    /** The picker's last choice for a suggestion. */
    private static final String NO_PATCH = "Something else";
    /** The quiet pills and dots: being checked, closed, the patch's name. */
    private static final int GREY = 0xFF6E6E78;
    private static final int CLASH_INK = 0xFF8A4B00;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Ui ui;
    private final Host host;
    private final Sheets sheets;

    // Your reports.
    private List<Bugs.Report> reports;
    private boolean reportsLoading;
    /** When the list was last asked for, and last came back. */
    private long reportsAskedAt, reportsFreshAt;
    /** The list's card on the page built last: answers go there, not to a page since rebuilt. */
    private LinearLayout reportsCard;
    /** Not asked again sooner than this, however often the page is rebuilt. */
    private static final long ASK_GAP = 2000;
    /** While a page is on screen, it asks again this often: replies and closes show up by themselves. */
    private static final long POLL = 20_000;
    /** An answer this recent is shown at once, without waiting on the server first. */
    private static final long KNOWN_FRESH = 60_000;
    /**
     * How long a page waits for the server before showing what it knew from before: a report
     * that just went on GitHub shouldn't flash as still being checked.
     */
    private static final long FRESH_WAIT = 5000;
    private String reportsError;
    /** Sent from here, shown first until the list from the server has it. */
    private Bugs.Report justSent;
    // Open issues on GitHub.
    private Bugs.OpenList openList;
    private boolean openLoading;
    private long openAskedAt;
    /** The open issues' card on the page built last, and whether it's the three-row preview. */
    private LinearLayout openCard;
    private boolean openCardPreview;
    private String openError;
    /** The Open issues page's filter: a {@link Kind}, a patch's label, or null for all. */
    private Object openFilter;
    /** How many the Open issues page shows: a page at a time, more on "Show more". */
    private static final int OPEN_PAGE = 20;
    private int openShown = OPEN_PAGE;

    // One report, as last fetched, and when.
    private final Map<String, Bugs.Report> fetched = new HashMap<>();
    private final Map<String, Long> fetchedAt = new HashMap<>();
    private final Map<String, String> fetchErrors = new HashMap<>();
    private final Set<String> fetching = new HashSet<>();
    private final Map<String, Long> askedAt = new HashMap<>();
    /** Each report's page as built last: its body, its big title, and the report it was opened with. */
    private final Map<String, LinearLayout> bodies = new HashMap<>();
    private final Map<String, TextView> bigTitles = new HashMap<>();
    private final Map<String, Bugs.Report> opened = new HashMap<>();

    /** The page of your reports, as the menu names it, and the line under its name. */
    private final String hubTitle, hubLine;

    /** The bug report and the suggestion being written; each kept until it's sent. */
    private final Map<Kind, Form> forms = new EnumMap<>(Kind.class);
    /** Why the server couldn't be asked whether it takes a kind. */
    private final Map<Kind, String> takenErrors = new EnumMap<>(Kind.class);
    private boolean takenAsking;

    /** What the form holds: typed words, switches, picked screenshots. */
    private static final class Form {
        final Kind kind;
        /** The patch it's about: null until chosen. A suggestion can go without one. */
        String patch;
        String title = "", what = "", steps = "";
        String patchError, titleError, whatError, othersError;
        boolean phoneOn = true, settingsOn = true, patchesOn = true, stoppedOn = true, mention;
        /** Are you using other patches: null until answered, then send their settings or not. */
        Boolean sendOthers;
        Diagnostics.Phone phone;
        List<Diagnostics.OtherSet> others = new ArrayList<>();
        /** What stopped working, as it's read when the form is shown. */
        List<Diagnostics.Stopped> stopped = new ArrayList<>();
        final List<Attachments.Shot> shots = new ArrayList<>();
        /** Opened from Report a bug (rather than a patch's page): sending goes back to it. */
        boolean fromReports;
        boolean sending;
        /** The send under way, to call back if its Review sheet goes before the server has it all. */
        Api.Sending going;

        Form(Kind kind) {
            this.kind = kind;
        }
    }

    /** The form's views in the page built last: to show errors and scroll to them in place. */
    private EditText titleField, whatField;
    private TextView titleErrorView, whatErrorView;
    private View patchField, othersBlock;

    BugPages(Ui ui, Host host, Sheets sheets, String hubTitle, String hubLine) {
        this.ui = ui;
        this.host = host;
        this.sheets = sheets;
        this.hubTitle = hubTitle;
        this.hubLine = hubLine;
    }

    /** After Stop using: nothing of the old install is shown again. */
    void reset() {
        reports = null;
        reportsAskedAt = reportsFreshAt = 0;
        reportsCard = null;
        reportsError = null;
        justSent = null;
        openList = null;
        openAskedAt = 0;
        openCard = null;
        openError = null;
        openFilter = null;
        fetched.clear();
        fetchedAt.clear();
        fetchErrors.clear();
        askedAt.clear();
        bodies.clear();
        bigTitles.clear();
        opened.clear();
        for (Form form : forms.values()) forgetShots(form.shots);
        forms.clear();
        takenErrors.clear();
    }

    /** Screenshots that won't be sent: their copies on the phone go. */
    private static void forgetShots(List<Attachments.Shot> shots) {
        try {
            if (!shots.isEmpty()) Attachments.forget(new ArrayList<>(shots));
        } catch (Throwable t) {
            Log.e(TAG, "Forgetting screenshots failed", t);
        }
    }

    // region Your reports (board K5)

    void openReports() {
        host.push(() -> guarded(this::reportsPage, hubTitle));
    }

    private View reportsPage() {
        LinearLayout list = ui.list();
        View header = safe(() -> CommunityApp.get().header(ui.activity, hubTitle, hubLine), null);
        list.addView(header != null ? header : ui.title(hubTitle, hubLine));

        View newReport = ui.iconButton("New report", ui.icon(Ui.PLUS_SMALL, ui.onAccent), Ui.PRIMARY,
                () -> openForm(Kind.BUG, null, true));
        list.addView(newReport, sized(ViewGroup.LayoutParams.MATCH_PARENT, 52, 14));
        View suggestion = ui.iconButton("Suggest a feature", CommunityIcons.line("bulb", ui.text1, ui.density, 20),
                Ui.SECONDARY, () -> openForm(Kind.SUGGESTION, null, true));
        list.addView(suggestion, sized(ViewGroup.LayoutParams.MATCH_PARENT, 52, 10));

        // What's already open, so it isn't reported twice.
        list.addView(ui.heading("Open issues", "See all", this::openIssues));
        LinearLayout open = ui.card();
        list.addView(open);
        loadOpen(open, true);
        list.addView(ui.footer("Look here first: if it's already listed, add to it on GitHub instead."));

        list.addView(ui.heading("Your reports", null, null));
        LinearLayout mine = ui.card();
        list.addView(mine);
        fillReports(mine);
        keepFresh(list, () -> {
            askReports(true);
            askOpen(true);
        });
        list.addView(ui.footer(Api.account() != null
                ? "It lists the reports from this install and from your account. The issues stay on GitHub."
                : CommunityApp.named("Without an account, this list belongs to this install. Clearing Instagram's data empties it "
                + "here; the issues stay on GitHub.", "Without an account, this list belongs to this install. Clearing the data "
                + "of the %s app empties it here; the issues stay on GitHub.")));

        // The app's crashes, where they're kept, each with its log: what a report about a crash is made from.
        String crashesKept = host.crashLogsStatus();
        if (crashesKept != null) {
            list.addView(ui.heading("Crash logs", null, null));
            LinearLayout crashes = ui.card();
            LinearLayout crashRow = ui.iconRow("warning", ui.text1, "Crash logs", ui.text1, crashesKept,
                    ui.chevron());
            crashRow.setOnClickListener(v -> host.crashLogs());
            crashes.addView(crashRow);
            list.addView(crashes);
            list.addView(ui.footer("When Instagram closes unexpectedly, where it crashed is kept on this phone. Open a "
                    + "crash to read its log or report it."));
        }

        list.addView(ui.heading("Privacy", null, null));
        LinearLayout privacy = ui.card();
        String since = Sheets.since();
        LinearLayout policy = ui.iconRow(Ui.SHIELD, ui.text1, "Privacy policy", ui.text1,
                (since.isEmpty() ? Tr.t("Agreed. What a report sends and keeps.") : Tr.f("Agreed on %s. What a report sends and keeps.", since)),
                pillAndChevron(ui.pill("Agreed", Ui.GREEN)));
        policy.setOnClickListener(v -> sheets.policy(null));
        privacy.addView(policy);
        // Here too, for anyone who only uses bug reports and never opens Community.
        privacy.addView(ui.hairline(Ui.indent(true)));
        privacy.addView(ui.infoRow("stop", Ui.RED, "Stop using Community", Ui.RED, "Turns off bug reports, "
                + "suggestions and Community: takes back your agreement. Nothing more is sent until you agree again.",
                () -> sheets.stopUsing(() -> {
                    reset();
                    host.back();
                })));
        list.addView(privacy);
        return ui.page(hubTitle, list, host::back);
    }

    // region Open issues

    /** The open issues: shown from what's known, asked for again; {@code preview}: the newest three. */
    private void loadOpen(LinearLayout card, boolean preview) {
        openCard = card;
        openCardPreview = preview;
        askOpen(false);
        fillOpen(card, preview);
    }

    private void askOpen(boolean force) {
        long now = System.currentTimeMillis();
        if (openLoading || (!force && now - openAskedAt < ASK_GAP)) return;
        openLoading = true;
        openAskedAt = now;
        try {
            Bugs.open((list, error) -> later(() -> {
                openLoading = false;
                if (list != null) openList = list;
                openError = list == null ? (error != null ? error : "The open issues couldn't be loaded.") : null;
                if (openCard != null && openCard.isAttachedToWindow()) fillOpen(openCard, openCardPreview);
            }));
        } catch (Throwable t) {
            Log.e(TAG, "Open issues failed", t);
            openLoading = false;
            openError = "The open issues couldn't be loaded.";
        }
    }

    private void fillOpen(LinearLayout card, boolean preview) {
        card.removeAllViews();
        if (openList == null) {
            if (openLoading) {
                card.addView(ui.loading("Loading the open issues"));
            } else {
                card.addView(ui.problem(openError != null ? openError : "The open issues couldn't be loaded.",
                        "Load again", !Bugs.offline(openError) ? null : () -> {
                            askOpen(true);
                            fillOpen(card, preview);
                        }));
            }
            return;
        }
        List<Bugs.OpenIssue> items = new ArrayList<>();
        for (Bugs.OpenIssue i : openList.items) {
            if (i != null && (preview || openFilter == null || openFilter == i.kind || i.labels.contains(openFilter))) items.add(i);
        }
        if (items.isEmpty()) {
            TextView none = ui.text(openFilter instanceof String && !preview ? Tr.f("No open issues for %s.", openFilter)
                    : "No open issues right now.", 14, ui.text2, false);
            none.setGravity(Gravity.CENTER);
            none.setPadding(ui.dp(24), ui.dp(22), ui.dp(24), ui.dp(22));
            card.addView(none);
            return;
        }
        boolean mixed = false;
        for (Bugs.OpenIssue i : items) mixed |= i.kind == Kind.SUGGESTION;
        int shown = Math.min(preview ? 3 : openShown, items.size());
        for (int n = 0; n < shown; n++) {
            Bugs.OpenIssue issue = items.get(n);
            if (n > 0) card.addView(ui.hairline(Ui.indent(mixed)));
            card.addView(issueRow(issue, mixed));
        }
        if (!preview && items.size() > shown) {
            int next = Math.min(OPEN_PAGE, items.size() - shown);
            card.addView(ui.hairline(Ui.indent(false)));
            LinearLayout more = ui.iconRow(null, 0, Tr.f("Show %s more", next), ui.ink,
                    Tr.f("%s more of these", items.size() - shown), null);
            more.setOnClickListener(v -> {
                openShown += OPEN_PAGE;
                fillOpen(card, false);
            });
            card.addView(more);
        }
        if (preview && items.size() > shown) {
            card.addView(ui.hairline(Ui.indent(false)));
            int all = Math.max(openList.total, items.size());
            LinearLayout more = ui.iconRow(null, 0, Tr.f("See all %s open issues", all), ui.ink, null,
                    ui.chevron());
            more.setOnClickListener(v -> openIssues());
            card.addView(more);
        }
    }

    /** One open issue: its title, then "#12, Liquid Glass, 2 comments, yesterday". Yours open here. */
    private View issueRow(Bugs.OpenIssue issue, boolean mixed) {
        Bugs.Report mine = myReportFor(issue.number);
        View end = mine != null ? pillAndChevron(ui.pill("Yours", ui.accent)) : endIcon("external");
        LinearLayout row = ui.iconRow(mixed ? icon(issue.kind) : null, ui.text1, nonEmpty(issue.title, "Untitled"), ui.text1, issueMeta(issue), end);
        row.setContentDescription(Tr.f(mine != null ? "Issue %1$s: %2$s, yours" : "Issue %1$s: %2$s", issue.number, issue.title));
        row.setOnClickListener(v -> {
            if (mine != null) openReport(mine);
            else if (!TextUtils.isEmpty(issue.url)) sheets.openUrl(issue.url);
        });
        return row;
    }

    private Bugs.Report myReportFor(int number) {
        if (number <= 0) return null;
        for (Bugs.Report r : shownReports()) if (r != null && r.issue == number) return r;
        return null;
    }

    /** In a list with both kinds, each row says which it is. */
    private static String icon(Kind kind) {
        return kind == Kind.BUG ? "bug" : "bulb";
    }

    private static String issueMeta(Bugs.OpenIssue issue) {
        StringBuilder s = new StringBuilder("#").append(issue.number);
        if (issue.kind == Kind.SUGGESTION) s.append(", ").append(Tr.t("Suggestion"));
        for (String l : issue.labels) {
            if (!l.startsWith("with ")) {
                s.append(", ").append(l);
                break;
            }
        }
        if (issue.comments > 0) s.append(", ").append(issue.comments == 1 ? "1 comment" : issue.comments + " comments");
        String when = day(issue.created);
        if (!when.isEmpty()) s.append(", ").append(when);
        return s.toString();
    }

    private void openIssues() {
        openFilter = null;
        openShown = OPEN_PAGE;
        host.push(() -> guarded(this::openIssuesPage, "Open issues"));
    }

    /** Everything open on GitHub, newest first, with a filter per kind and per patch. */
    private View openIssuesPage() {
        LinearLayout list = ui.list();
        list.addView(ui.title("Open issues", "Bugs and suggestions I haven't got to yet. Tap one to read it on "
                + "GitHub; yours open here."));

        // A filter per patch that has open issues.
        List<Object> filters = new ArrayList<>();
        List<String> patches = new ArrayList<>();
        filters.add(null);
        if (openList != null) {
            boolean bugs = false, suggestions = false;
            for (Bugs.OpenIssue i : openList.items) {
                if (i.kind == Kind.BUG) bugs = true;
                else suggestions = true;
                for (String l : i.labels) if (!l.startsWith("with ") && !patches.contains(l)) patches.add(l);
            }
            if (bugs && suggestions) {
                filters.add(Kind.BUG);
                filters.add(Kind.SUGGESTION);
            }
        }
        filters.addAll(patches);
        LinearLayout card = ui.card();
        if (filters.size() > 1) {
            HorizontalScrollView strip = new HorizontalScrollView(ui.activity);
            strip.setHorizontalScrollBarEnabled(false);
            strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
            LinearLayout chips = new LinearLayout(ui.activity);
            chips.setPadding(ui.dp(4), 0, ui.dp(4), 0);
            strip.addView(chips);
            for (Object filter : filters) {
                boolean on = filter == null ? openFilter == null : filter.equals(openFilter);
                String label = filter == null ? "All" : filter == Kind.BUG ? "Bugs"
                        : filter == Kind.SUGGESTION ? "Suggestions" : (String) filter;
                TextView c = filterChip(label, on, () -> {
                    openFilter = filter;
                    openShown = OPEN_PAGE;
                    host.refresh();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ui.dp(34));
                if (chips.getChildCount() > 0) lp.setMarginStart(ui.dp(8));
                chips.addView(c, lp);
            }
            list.addView(strip, topMargin(14));
        }
        list.addView(card, topMargin(12));
        loadOpen(card, false);

        LinearLayout github = ui.card();
        LinearLayout search = ui.iconRow(Ui.SEARCH, ui.text1, "Search them on GitHub", ui.text1,
                openList != null && openList.total > openList.items.size()
                        ? Tr.f("Here are the newest %1$s of %2$s.", openList.items.size(), openList.total)
                        : "With GitHub's own search and filters.", endIcon("external"));
        search.setOnClickListener(v -> sheets.openUrl(openList != null && !TextUtils.isEmpty(openList.url)
                ? openList.url : Bugs.openUrl()));
        github.addView(search);
        list.addView(github, topMargin(12));
        return ui.page("Open issues", list, host::back);
    }

    private TextView filterChip(String label, boolean on, Runnable onClick) {
        TextView t = ui.text(label, 14, on ? ui.onAccent : ui.text1, true);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(ui.dp(14), 0, ui.dp(14), 0);
        t.setBackground(Fluid.pill(on ? ui.accent : ui.field));
        t.setClickable(true);
        t.setContentDescription(Tr.t(label) + (on ? Tr.t(", shown") : ""));
        t.setOnClickListener(v -> {
            if (!on) onClick.run();
        });
        Fluid.press(t, 0.96f, 0.96f);
        return t;
    }

    // endregion

    /** Your reports, newest first: what's known, asked for again each time the page is built. */
    private void fillReports(LinearLayout card) {
        reportsCard = card;
        askReports(false);
        renderReports(card);
    }

    private void askReports(boolean force) {
        long now = System.currentTimeMillis();
        if (reportsLoading || (!force && now - reportsAskedAt < ASK_GAP)) return;
        reportsLoading = true;
        reportsAskedAt = now;
        try {
            Bugs.mine((items, error) -> later(() -> {
                reportsLoading = false;
                if (items != null) {
                    reports = new ArrayList<>(items);
                    reportsFreshAt = System.currentTimeMillis();
                    // The list is newer than the reports' own pages fetched before it.
                    for (Bugs.Report r : items) {
                        if (r == null) continue;
                        if (justSent != null && TextUtils.equals(r.id, justSent.id)) justSent = null;
                        fetched.remove(r.id);
                    }
                }
                reportsError = items == null ? (error != null ? error : "Your reports couldn't be loaded.") : null;
                if (reportsCard != null && reportsCard.isAttachedToWindow()) renderReports(reportsCard);
                // "Yours" on the open issues follows the list.
                if (openCard != null && openCard.isAttachedToWindow()) fillOpen(openCard, openCardPreview);
            }));
        } catch (Throwable t) {
            Log.e(TAG, "Your reports failed", t);
            reportsLoading = false;
            reportsError = "Your reports couldn't be loaded.";
        }
    }

    private void renderReports(LinearLayout card) {
        card.removeAllViews();
        long now = System.currentTimeMillis(), waited = now - reportsAskedAt;
        if (reportsLoading && waited < FRESH_WAIT && now - reportsFreshAt > KNOWN_FRESH) {
            // What's known from before may be out of date: wait for the server a moment first.
            card.addView(ui.loading("Checking your reports"));
            MAIN.postDelayed(() -> {
                if (reportsLoading && reportsCard != null && reportsCard.isAttachedToWindow()) {
                    renderReports(reportsCard);
                }
            }, FRESH_WAIT - waited);
            return;
        }
        List<Bugs.Report> items = shownReports();
        if (items.isEmpty()) {
            if (reportsLoading) {
                card.addView(ui.loading("Loading your reports"));
            } else if (reportsError != null) {
                // Loading again only helps when the connection was the problem.
                card.addView(ui.problem(reportsError, "Load again", !Bugs.offline(reportsError) ? null : () -> {
                    askReports(true);
                    renderReports(card);
                }));
            } else {
                TextView none = ui.text("No reports yet. The ones you send show here, with their replies.", 14,
                        ui.text2, false);
                none.setGravity(Gravity.CENTER);
                none.setPadding(ui.dp(24), ui.dp(22), ui.dp(24), ui.dp(22));
                card.addView(none);
            }
            return;
        }
        boolean mixed = false;
        for (Bugs.Report r : items) mixed |= r.kind == Kind.SUGGESTION;
        for (int i = 0; i < items.size(); i++) {
            Bugs.Report r = items.get(i);
            if (i > 0) card.addView(ui.hairline(Ui.indent(mixed)));
            LinearLayout row = ui.iconRow(mixed ? icon(r.kind) : null, ui.text1, nonEmpty(r.title, "Untitled"), ui.text1, meta(r),
                    pillAndChevron(statePill(r)));
            row.setOnClickListener(v -> openReport(r));
            card.addView(row);
        }
        if (reportsError != null && !reportsLoading) {
            TextView note = ui.text(reportsError, 13, ui.text2, false);
            note.setPadding(ui.dp(20), ui.dp(4), ui.dp(20), ui.dp(12));
            card.addView(note);
        }
    }

    private List<Bugs.Report> shownReports() {
        List<Bugs.Report> base = reports;
        if (base == null) base = safe(Bugs::cached, new ArrayList<>());
        List<Bugs.Report> out = new ArrayList<>();
        for (Bugs.Report r : base) if (r != null) out.add(fetched.containsKey(r.id) ? fetched.get(r.id) : r);
        if (justSent != null) {
            boolean listed = false;
            for (Bugs.Report r : out) listed |= TextUtils.equals(r.id, justSent.id);
            if (!listed) out.add(0, justSent);
        }
        return out;
    }

    /** "#57, Navigation bar, 6 Dec", or without the number until it's on GitHub. */
    private static String meta(Bugs.Report r) {
        StringBuilder s = new StringBuilder();
        if (r.issue > 0) s.append('#').append(r.issue).append(", ");
        if (r.kind == Kind.SUGGESTION) s.append(Tr.t("Suggestion")).append(", ");
        if (!TextUtils.isEmpty(r.patch)) s.append(r.patch).append(", ");
        s.append(day(r.created));
        return s.toString();
    }

    /** "Fixed in 1.7.0", or "Added in 1.7.0" for a suggestion; without the version while there is none. */
    private static String done(Bugs.Report r, String version) {
        boolean bug = r.kind == Kind.BUG;
        if (TextUtils.isEmpty(version)) return bug ? "Fixed" : "Added";
        return Tr.f(bug ? "Fixed in %s" : "Added in %s", version);
    }

    /** Where a report is: Being checked, Open, Fixed in 1.7.0, Closed or Not published. */
    private TextView statePill(Bugs.Report r) {
        Bugs.State state = r.state != null ? r.state : Bugs.State.CHECKING;
        switch (state) {
            case OPEN:
                return ui.pill("Open", ui.accent);
            case FIXED:
                return ui.pill(done(r, bare(r.fixedIn)), Ui.GREEN);
            case CLOSED:
                return ui.pill("Closed", GREY);
            case REJECTED:
                return ui.pill("Not published", GREY);
            default:
                return ui.pill("Being checked", GREY);
        }
    }

    // endregion

    // region One report (board K7)

    private void openReport(Bugs.Report r) {
        if (r == null || TextUtils.isEmpty(r.id)) return;
        host.push(() -> guarded(() -> reportPage(r), "Report"));
    }

    private View reportPage(Bugs.Report given) {
        String id = given.id;
        Bugs.Report r = fetched.containsKey(id) ? fetched.get(id) : given;
        LinearLayout list = ui.list();
        View title = ui.title(nonEmpty(r.title, "Untitled"), null);
        list.addView(title);
        LinearLayout body = new LinearLayout(ui.activity);
        body.setOrientation(LinearLayout.VERTICAL);
        list.addView(body, topMargin(0));

        View open = TextUtils.isEmpty(r.url) ? null
                : ui.roundButton(ui.topIcon("external"), "Open on GitHub", () -> sheets.openUrl(r.url));
        View page = ui.page(r.issue > 0 ? "#" + r.issue : nonEmpty(r.patch, r.kind == Kind.BUG ? "Report" : "Suggestion"), list, host::back, open);

        bodies.put(id, body);
        opened.put(id, given);
        View big = title.findViewWithTag("bar_anchor");
        if (big instanceof TextView) bigTitles.put(id, (TextView) big);

        // Fresh from the server each time it's built, and every little while it's on screen.
        askReport(id, false);
        Long at = fetchedAt.get(id);
        boolean recent = at != null && System.currentTimeMillis() - at < KNOWN_FRESH;
        if (fetching.contains(id) && !recent) {
            // As in the list: a moment for the server before showing what may be out of date.
            body.addView(ui.loading("Checking for updates"));
            MAIN.postDelayed(() -> {
                if (fetching.contains(id) && bodies.get(id) == body && body.isAttachedToWindow()) {
                    fillReport(body, current(id));
                }
            }, FRESH_WAIT);
        } else {
            fillReport(body, r);
        }
        keepFresh(list, () -> askReport(id, true));
        return page;
    }

    /** The newest copy of a report: fetched, or as it was opened. */
    private Bugs.Report current(String id) {
        Bugs.Report r = fetched.get(id);
        return r != null ? r : opened.get(id);
    }

    private void askReport(String id, boolean force) {
        if (fetching.contains(id)) return;
        long now = System.currentTimeMillis();
        Long at = askedAt.get(id);
        if (!force && at != null && now - at < ASK_GAP) return;
        askedAt.put(id, now);
        fetching.add(id);
        try {
            Bugs.get(id, (report, error) -> later(() -> {
                fetching.remove(id);
                if (report != null) {
                    fetched.put(id, report);
                    fetchedAt.put(id, System.currentTimeMillis());
                    fetchErrors.remove(id);
                } else {
                    fetchErrors.put(id, error != null ? error : "It didn't load.");
                }
                LinearLayout body = bodies.get(id);
                Bugs.Report now2 = current(id);
                if (body == null || now2 == null || !body.isAttachedToWindow()) return;
                TextView big = bigTitles.get(id);
                if (big != null) big.setText(Tr.t(nonEmpty(now2.title, "Untitled")));
                fillReport(body, now2);
            }));
        } catch (Throwable t) {
            fetching.remove(id);
            Log.e(TAG, "Report failed to load", t);
        }
    }

    /** Runs {@code ask} every {@link #POLL} while {@code view} is on screen. */
    private void keepFresh(View view, Runnable ask) {
        Runnable[] tick = new Runnable[1];
        tick[0] = () -> {
            if (!view.isAttachedToWindow()) return;
            // A page under another one stays attached, hidden: it waits until it shows again.
            if (view.isShown()) {
                try {
                    ask.run();
                } catch (Throwable t) {
                    Log.e(TAG, "Refreshing failed", t);
                }
            }
            view.postDelayed(tick[0], POLL);
        };
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.removeCallbacks(tick[0]);
                v.postDelayed(tick[0], POLL);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeCallbacks(tick[0]);
            }
        });
    }

    private void fillReport(LinearLayout body, Bugs.Report r) {
        body.removeAllViews();
        Bugs.State state = r.state != null ? r.state : Bugs.State.CHECKING;

        LinearLayout pills = new LinearLayout(ui.activity);
        pills.setGravity(Gravity.CENTER_VERTICAL);
        pills.setPadding(ui.dp(8), ui.dp(6), ui.dp(8), ui.dp(4));
        pills.addView(statePill(r));
        if (r.kind == Kind.SUGGESTION) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(ui.dp(6));
            pills.addView(ui.pill("Suggestion", Ui.ORANGE), lp);
        }
        if (!TextUtils.isEmpty(r.patch)) {
            TextView patch = ui.pill(r.patch, GREY);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(ui.dp(6));
            pills.addView(patch, lp);
        }
        body.addView(pills);

        if (state == Bugs.State.FIXED) body.addView(fixedBanner(r), topMargin(14));

        // How far it got.
        LinearLayout steps = ui.card();
        steps.setPadding(0, ui.dp(8), 0, ui.dp(8));
        steps.addView(step(true, Ui.GREEN, "Sent", dayTime(r.created), false));
        if (state == Bugs.State.CHECKING) {
            steps.addView(step(false, Ui.GREEN, "On GitHub", "After a quick check, usually within a day.", false));
        } else if (state == Bugs.State.REJECTED) {
            steps.addView(step(false, Ui.GREEN, "Not published",
                    "It wasn't put on GitHub, so it stays private. Only you see it, here.", true));
        } else {
            String when = r.published > 0 ? dayTime(r.published) : "";
            if (r.published > 0 && r.published - r.created > 120_000) when = Tr.f("%s, after a quick check", when);
            steps.addView(step(true, Ui.GREEN, r.issue > 0 ? Tr.f("On GitHub as #%s", r.issue) : "On GitHub", when, false));
        }
        if (state == Bugs.State.FIXED) {
            steps.addView(step(true, Ui.GREEN, done(r, vName(r.fixedIn)),
                    r.closed > 0 ? Tr.f("%s, issue closed", day(r.closed)) : "Issue closed", true));
        } else if (state == Bugs.State.CLOSED) {
            steps.addView(step(true, GREY, "Closed", r.kind == Kind.SUGGESTION ? day(r.closed)
                    : r.closed > 0 ? Tr.f("%s, without a fix in a release", day(r.closed))
                    : "Without a fix in a release", true));
        } else if (state != Bugs.State.REJECTED) {
            steps.addView(step(false, Ui.GREEN, done(r, null), "You'll see it here when it's in a release", true));
        }
        body.addView(steps, topMargin(14));

        // Replies, read only: answering happens on GitHub.
        body.addView(ui.heading("Replies", null, null));
        List<Bugs.Reply> replies = r.replies != null ? r.replies : new ArrayList<>();
        if (replies.isEmpty()) {
            TextView none = ui.text(state == Bugs.State.CHECKING || state == Bugs.State.REJECTED
                    ? "Replies show here once it's on GitHub."
                    : "No replies yet. When someone answers on GitHub, it shows here.", 14, ui.text2, false);
            none.setPadding(ui.dp(16), 0, ui.dp(16), 0);
            body.addView(none);
        } else {
            for (Bugs.Reply reply : replies) if (reply != null) body.addView(bubble(reply));
        }

        body.addView(ui.heading(r.kind == Kind.BUG ? "This report" : "This suggestion", null, null));
        LinearLayout actions = ui.card();
        if (!TextUtils.isEmpty(r.url)) {
            actions.addView(infoLink("octocat", ui.text1, "Reply or add a screen recording", ui.text1,
                    "In a comment on the issue, on GitHub. You'll need a GitHub account for this.", endIcon("external"),
                    () -> sheets.openUrl(r.url)));
            actions.addView(ui.hairline(Ui.indent(true)));
        }
        String id = r.id;
        String error = fetchErrors.get(id);
        String updated;
        if (fetching.contains(id)) updated = "Updating";
        else if (error != null) updated = "Couldn't update";
        else if (fetchedAt.get(id) == null) updated = "Update now";
        else updated = "Updated " + ago(fetchedAt.get(id));
        actions.addView(infoLink("restart", ui.text1, updated, ui.text1,
                error != null ? error : "From GitHub, every 20 seconds while this page is open.", null, () -> {
                    if (fetching.contains(id)) return;
                    fetchedAt.remove(id);
                    host.refresh();
                }));
        actions.addView(ui.hairline(Ui.indent(true)));
        actions.addView(infoLink(Ui.TRASH, Ui.RED, r.kind == Kind.BUG ? "Delete this report" : "Delete this suggestion", Ui.RED,
                "Leaves the server at once. Its text on GitHub becomes “Removed by the reporter”; screenshots may stay.",
                null,
                () -> deleteReport(r)));
        body.addView(actions);
    }

    private View fixedBanner(Bugs.Report r) {
        int ink = ui.dark ? 0xFF7EE29A : 0xFF1F5A2C;
        LinearLayout banner = new LinearLayout(ui.activity);
        banner.setPadding(ui.dp(18), ui.dp(14), ui.dp(18), ui.dp(14));
        banner.setBackground(ui.round((Ui.GREEN & 0x00FFFFFF) | (ui.dark ? 0x33000000 : 0x29000000), ui.dp(22)));
        ImageView tick = ui.iconView("tick", ink, 22);
        banner.addView(tick);
        LinearLayout words = new LinearLayout(ui.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(ui.dp(12), 0, 0, 0);
        words.addView(ui.text(done(r, vName(r.fixedIn)), 15, ink, true));
        TextView how = ui.text(CommunityApp.named("Update the patches in Morphe Manager, then patch Instagram again.",
                "Update the patches in Morphe Manager, then patch the %s app again."), 13, ink, false);
        how.setPadding(0, ui.dp(3), 0, 0);
        words.addView(how);
        banner.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return banner;
    }

    /** A step of the report's way: a dot (ticked when done), what and when, a line down to the next. */
    private View step(boolean done, int color, String title, String sub, boolean last) {
        LinearLayout row = new LinearLayout(ui.activity);
        row.setPadding(ui.dp(20), ui.dp(10), ui.dp(20), last ? ui.dp(10) : 0);
        LinearLayout rail = new LinearLayout(ui.activity);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout dot = new FrameLayout(ui.activity);
        int idle = ui.dark ? SystemColors.OFF_DARK : SystemColors.TRACK_LIGHT;
        dot.setBackground(ui.round(done ? color : idle, ui.dp(11)));
        if (done) dot.addView(ui.iconView("tick", Color.WHITE, 14), new FrameLayout.LayoutParams(ui.dp(14), ui.dp(14),
                Gravity.CENTER));
        rail.addView(dot, new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22)));
        if (!last) {
            View line = new View(ui.activity);
            line.setBackgroundColor(idle);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(ui.dp(2), 0, 1f);
            lineLp.topMargin = ui.dp(4);
            rail.addView(line, lineLp);
        }
        row.addView(rail, new LinearLayout.LayoutParams(ui.dp(22), ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout words = new LinearLayout(ui.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPaddingRelative(ui.dp(14), ui.dp(1), 0, last ? 0 : ui.dp(10));
        words.addView(ui.text(title, 15, done ? ui.text1 : ui.text3, true));
        if (!TextUtils.isEmpty(sub)) {
            TextView s = ui.text(sub, 13, ui.text2, false);
            s.setPadding(0, ui.dp(2), 0, 0);
            words.addView(s);
        }
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /** A reply from GitHub: who, the developer marked, and what they wrote. */
    private View bubble(Bugs.Reply reply) {
        LinearLayout box = new LinearLayout(ui.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, ui.dp(6), 0, ui.dp(6));
        SpannableStringBuilder who = new SpannableStringBuilder(nonEmpty(reply.author, Tr.t("Someone on GitHub")));
        if (reply.owner) {
            int at = who.length();
            who.append(" ").append(Tr.t("developer"));
            who.setSpan(new android.text.style.ForegroundColorSpan(ui.text3), at, who.length(), 0);
        }
        TextView name = ui.text("", 12, ui.text2, true);
        name.setText(who);
        name.setPadding(ui.dp(8), 0, ui.dp(8), ui.dp(4));
        box.addView(name);
        TextView text = ui.text(nonEmpty(reply.body, ""), 15, ui.text1, false);
        text.setLineSpacing(0, 1.25f);
        text.setPadding(ui.dp(14), ui.dp(11), ui.dp(14), ui.dp(11));
        text.setBackground(Fluid.card(ui.activity, ui.p, 20));
        text.setMaxWidth(ui.dp(300));
        text.setTextIsSelectable(true);
        try {
            android.text.util.Linkify.addLinks(text, android.text.util.Linkify.WEB_URLS);
        } catch (Throwable ignored) {
        }
        box.addView(text, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    private void deleteReport(Bugs.Report r) {
        sheets.confirm(r.kind == Kind.BUG ? "Delete this report?" : "Delete this suggestion?", "It leaves the server at once. On GitHub its issue is closed and its "
                + "text becomes “Removed by the reporter”. Screenshots already on GitHub may stay there.", "Delete",
                () -> {
                    try {
                        Bugs.delete(r.id, (ok, error) -> later(() -> {
                            if (error != null || !Boolean.TRUE.equals(ok)) {
                                sheets.toast(error != null ? error : "It wasn't deleted. Try again.");
                                return;
                            }
                            forget(r.id);
                            sheets.toast(r.kind == Kind.BUG ? "Report deleted" : "Suggestion deleted");
                            host.back();
                        }));
                    } catch (Throwable t) {
                        Log.e(TAG, "Delete failed", t);
                        sheets.toast("It wasn't deleted. Try again.");
                    }
                });
    }

    private void forget(String id) {
        fetched.remove(id);
        fetchedAt.remove(id);
        if (reports != null) {
            for (int i = reports.size() - 1; i >= 0; i--) {
                if (reports.get(i) != null && TextUtils.equals(reports.get(i).id, id)) reports.remove(i);
            }
        }
        if (justSent != null && TextUtils.equals(justSent.id, id)) justSent = null;
        // Asked again when the list shows next.
        reportsAskedAt = 0;
        openAskedAt = 0;
    }

    // endregion

    // region The form (board K6)

    private Form form(Kind kind) {
        Form form = forms.get(kind);
        if (form == null) forms.put(kind, form = newForm(kind));
        return form;
    }

    private void pushForm(Kind kind) {
        host.push(() -> guarded(() -> formPage(kind), formTitle(kind)));
    }

    private static String formTitle(Kind kind) {
        return kind == Kind.BUG ? "New report" : "Suggest a feature";
    }

    /** The form about {@code patch} (or the one being written); from your reports if {@code fromReports}. */
    void openForm(Kind kind, String patch, boolean fromReports) {
        Form form = form(kind);
        if (patch != null && !patch.equals(form.patch)) {
            form.patch = patch;
            form.patchError = null;
            form.settingsOn = true;
        }
        form.fromReports = fromReports;
        // Its errors show again on Review, not before anything is done.
        form.patchError = form.titleError = form.whatError = form.othersError = null;
        pushForm(kind);
    }

    /** The title a report from a crash starts with, after the app's name. */
    private static final String CRASH_TITLE = " closed unexpectedly"; // i18n: skip

    /**
     * A new report about a crash, from the crash banner or Health: the patch it points at ("Unknown
     * patch" when nothing does) and a title already in, the crash sent with it.
     */
    void openCrashForm(String patch) {
        Form form = form(Kind.BUG);
        form.patch = patch != null ? patch : NOT_SURE;
        form.patchError = null;
        if (form.title == null || form.title.trim().isEmpty()) {
            // As it goes to GitHub: in English, whatever the menu speaks.
            form.title = CommunityApp.get().name() + CRASH_TITLE;
        }
        form.stoppedOn = true;
        form.fromReports = false;
        form.patchError = form.titleError = form.whatError = form.othersError = null;
        pushForm(Kind.BUG);
    }

    private Form newForm(Kind kind) {
        // The screenshots of a form that was left behind (the menu closed) go now, not the other form's.
        if (forms.isEmpty()) Attachments.forgetLeftOver(ui.activity.getApplicationContext());
        Form f = new Form(kind);
        f.phone = safe(() -> Diagnostics.phone(ui.activity), null);
        f.others = safe(() -> CommunityApp.get().otherSets(ui.activity), new ArrayList<>());
        for (Diagnostics.OtherSet set : f.others) if (set != null) set.sent = false;
        return f;
    }

    /**
     * The other patch sets as their settings are now, keeping what was picked for each: they can
     * change while the form waits, after a clash was turned off, say.
     */
    private void freshOthers(Form f) {
        List<Diagnostics.OtherSet> now = safe(() -> CommunityApp.get().otherSets(ui.activity), null);
        if (now == null) return;
        for (Diagnostics.OtherSet set : now) {
            if (set == null) continue;
            set.sent = Boolean.TRUE.equals(f.sendOthers);
            for (Diagnostics.OtherSet old : f.others) {
                if (old != null && TextUtils.equals(old.name, set.name)) set.sent = old.sent;
            }
        }
        f.others = now;
    }

    /**
     * Instead of the form while the server hasn't said that it takes {@code kind} from this app (null once
     * it has): one from before would file it as something else.
     */
    private View untilTaken(Kind kind) {
        Boolean taken = Bugs.taken(kind);
        if (Boolean.TRUE.equals(taken)) return null;
        LinearLayout list = ui.list();
        list.addView(ui.title(formTitle(kind), null));
        LinearLayout card = ui.card();
        list.addView(card, topMargin(12));
        String error = takenErrors.get(kind);
        if (taken != null) {
            card.addView(ui.problem(Bugs.notYet(kind), "Open on GitHub", () -> sheets.openUrl(Bugs.newIssueUrl(kind))));
        } else if (error != null) {
            card.addView(ui.problem(error, () -> {
                takenErrors.remove(kind);
                host.refresh();
            }));
        } else {
            card.addView(ui.loading("Asking the server"));
            askTaken(kind, card);
        }
        return ui.page(formTitle(kind), list, host::back);
    }

    private void askTaken(Kind kind, View card) {
        if (takenAsking) return;
        takenAsking = true;
        Bugs.check(kind, (taken, error) -> later(() -> {
            takenAsking = false;
            if (taken == null) takenErrors.put(kind, error != null ? error : "The server didn't answer. Try again.");
            showTaken(card, 10);
        }));
    }

    /** Builds the page with {@code card} on it again. The menu doesn't while a page slides in, so it's asked again after. */
    private void showTaken(View card, int tries) {
        if (tries == 0 || !card.isAttachedToWindow()) return;
        host.refresh();
        if (card.isAttachedToWindow()) MAIN.postDelayed(() -> showTaken(card, tries - 1), 100);
    }

    private View formPage(Kind kind) {
        View waiting = untilTaken(kind);
        if (waiting != null) return waiting;
        boolean bug = kind == Kind.BUG;
        Form f = form(kind);
        LinearLayout list = ui.list();
        list.addView(ui.title(formTitle(kind), null));
        if (bug) {
            freshOthers(f);
            f.stopped = safe(() -> CommunityApp.get().stopped(), new ArrayList<>());
            // A crash going with it: said up front, as it's what the report is often about.
            String[] crash = safe(() -> CommunityApp.get().crashNote(ui.activity), null);
            if (crash != null) {
                LinearLayout card = ui.card();
                card.addView(ui.infoRow("warning", ui.text1, crash[0], ui.text1, crash[1], null));
                list.addView(card, topMargin(12));
            }
        }

        // The patch it's about, then what happened, then the other patch sets, if any.
        LinearLayout fields = ui.card();
        fields.setPadding(0, ui.dp(6), 0, ui.dp(6));
        fields.addView(patchChooser(f));
        View[] title = field("Title", bug ? "What goes wrong, and where" : "What you'd like, in a few words", f.title, false, 120, f.titleError, null,
                s -> f.title = s, () -> f.titleError = null);
        titleField = (EditText) title[1];
        titleErrorView = (TextView) title[2];
        fields.addView(title[0]);
        View[] what = field(bug ? "What happened" : "What should it do?", bug ? "What you saw, and what you expected instead"
                : "How it would work, and where in the app", f.what, true, 4000,
                f.whatError, null, s -> f.what = s, () -> f.whatError = null);
        whatField = (EditText) what[1];
        whatErrorView = (TextView) what[2];
        fields.addView(what[0]);
        View[] steps = field(bug ? "Steps to make it happen" : "Why?", !bug ? "What it would make easier"
                        : ThemeCodes.INSTAGRAM.equals(CommunityApp.get().id()) ? "1. Open the home feed\n2. Tap Reels"
                        : "1. Open the home feed\n2. Switch tabs", f.steps, true, 4000,
                null, bug ? "Optional, but it helps me see it on my phone." : "Optional", s -> f.steps = s, null);
        fields.addView(steps[0]);
        othersBlock = null;
        if (bug) {
            // Always shown, so it's clear other patch sets were looked for.
            LinearLayout others = new LinearLayout(ui.activity);
            others.setOrientation(LinearLayout.VERTICAL);
            fillOthers(others, f);
            fields.addView(others);
            othersBlock = others;
        }
        list.addView(fields, topMargin(12));

        // Screenshots, and where a recording goes instead.
        list.addView(ui.heading("Screenshots", null, null));
        LinearLayout shots = ui.card();
        shots.setPadding(ui.dp(16), ui.dp(16), ui.dp(16), ui.dp(14));
        fillShots(shots, f);
        list.addView(shots);
        LinearLayout recording = ui.card();
        recording.addView(ui.infoRow("octocat", ui.text1, "Want to add a screen recording?", ui.text1,
                "Please add it on GitHub, in a comment on your issue. Upload limits make it impossible here. You'll "
                        + "need a GitHub account for this.", null));
        list.addView(recording, topMargin(12));

        if (bug) addSentWithIt(list, f);
        else list.addView(ui.footer("With it go the app's version and the patches', nothing else. Review shows the whole issue before it's sent."));

        // Who it's from, on GitHub.
        list.addView(ui.heading("On GitHub", null, null));
        list.addView(githubCard(f));

        View built = ui.page(formTitle(kind), list, host::back);
        if (built instanceof FrameLayout) addReviewBar((FrameLayout) built, () -> review(f));
        return built;
    }

    /** What goes with a bug report, each part switchable. */
    private void addSentWithIt(LinearLayout list, Form f) {
        list.addView(ui.heading("Sent with it", null, null));
        LinearLayout sent = ui.card();
        sent.addView(switchRow("phone", "Phone details", f.phone != null ? safe(f.phone::line, null) : null,
                f.phoneOn, on -> f.phoneOn = on));
        CommunityApp.Subject patch = Diagnostics.subject(f.patch);
        if (patch != null) {
            String summary = safe(() -> Diagnostics.settingsSummary(patch.settings()), "");
            sent.addView(ui.hairline(Ui.indent(true)));
            sent.addView(switchRow("tune", f.patch + " settings", summary.isEmpty() ? "As they're set now" : summary,
                    f.settingsOn, on -> f.settingsOn = on));
        }
        List<String> mine = safe(() -> Diagnostics.otherPatches(patch), new ArrayList<>());
        if (!mine.isEmpty()) {
            sent.addView(ui.hairline(Ui.indent(true)));
            sent.addView(switchRow("list", "My other patches you use", TextUtils.join(", ", mine), f.patchesOn,
                    on -> f.patchesOn = on));
        }
        if (!f.stopped.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (Diagnostics.Stopped st : f.stopped) if (!names.contains(st.feature)) names.add(st.feature);
            sent.addView(ui.hairline(Ui.indent(true)));
            sent.addView(switchRow("warning", "What stopped working", TextUtils.join(", ", names), f.stoppedOn,
                    on -> f.stoppedOn = on));
        }
        list.addView(sent);
        list.addView(ui.footer("Nothing else on the phone is read. Review shows the whole issue before it's sent."));
    }

    /**
     * "Which patch is it about?": a field like the text fields under it, that opens the list.
     * Required for a bug: Review asks for it, and "I can't tell" is a choice of its own, asked twice.
     */
    private View patchChooser(Form f) {
        LinearLayout block = new LinearLayout(ui.activity);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(14));
        TextView name = ui.text("Which patch is it about?", 13, ui.text2, true);
        name.setPadding(ui.dp(2), 0, ui.dp(2), ui.dp(7));
        block.addView(name);

        LinearLayout box = new LinearLayout(ui.activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setMinimumHeight(ui.dp(52));
        // Its words start where the text fields' below do.
        box.setPaddingRelative(ui.dp(14), ui.dp(8), ui.dp(12), ui.dp(8));
        GradientDrawable bg = ui.round(ui.field, ui.dp(16));
        if (f.patchError != null) bg.setStroke(Math.max(1, ui.dp(1.5f)), Ui.RED);
        box.setBackground(bg);
        boolean chosen = f.patch != null;
        if (chosen) {
            ImageView tile = new ImageView(ui.activity);
            tile.setImageDrawable(patchTile(f.patch, 28));
            LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(ui.dp(28), ui.dp(28));
            tileLp.setMarginEnd(ui.dp(12));
            box.addView(tile, tileLp);
        }
        TextView value = ui.line(chosen ? patchLabel(f.patch) : f.kind == Kind.BUG ? "Choose a patch" : "Optional", 15,
                chosen ? ui.text1 : ui.text3, chosen);
        box.addView(value, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView action = ui.text(chosen ? "Change" : "Choose", 14, ui.ink, true);
        action.setPaddingRelative(ui.dp(10), 0, ui.dp(2), 0);
        box.addView(action);
        box.addView(ui.iconView(Ui.CHEVRON, ui.ink, 14));
        box.setContentDescription(chosen ? Tr.f("The patch it's about: %s. Change it.", patchLabel(f.patch))
                : Tr.t(f.kind == Kind.BUG ? "Choose the patch it's about. Required." : "Choose the patch it's about. Optional."));
        box.setOnClickListener(v -> pickPatch(f));
        Fluid.press(box, 0.98f, 0.98f);
        block.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView err = ui.text(f.patchError != null ? f.patchError : "", 12, Ui.RED, false);
        err.setPadding(ui.dp(4), ui.dp(6), ui.dp(4), 0);
        err.setVisibility(f.patchError != null ? View.VISIBLE : View.GONE);
        block.addView(err);
        patchField = block;
        return block;
    }

    /** How a picker choice reads: the unknown patch in the person's words. */
    private static String patchLabel(String patch) {
        return NOT_SURE.equals(patch) ? "I can't tell which patch" : patch;
    }

    /** Signed in with GitHub: Mention me. With Google, or not signed in: posted without a name. */
    private View githubCard(Form f) {
        LinearLayout card = ui.card();
        Api.Account me = Api.account();
        if (me != null && "github".equals(me.provider)) {
            card.addView(switchRow("at", "Mention me", "Your GitHub name goes on the issue and GitHub tells you "
                    + "about replies. Off: posted without a name.", f.mention, on -> f.mention = on));
        } else if (me != null) {
            f.mention = false;
            card.addView(withEnd(ui.infoRow("nouser", ui.text1, "Posted without a name", ui.text1, "You're signed in "
                    + "with Google, which has no GitHub name to mention. You follow it here.", null),
                    chip("Use GitHub", () -> sheets.signInWithGitHub(null))));
        } else {
            f.mention = false;
            card.addView(withEnd(ui.infoRow("nouser", ui.text1, "Posted without a name", ui.text1, "You follow it "
                    + "here in Your reports. Sign in with GitHub to be mentioned and get its notifications.", null),
                    chip("Sign in", () -> sheets.signIn("Sign in to be mentioned", null))));
        }
        return card;
    }

    /**
     * A labelled text field on the card, its words kept in the form as they're typed.
     *
     * @return the field's block, the field, and its error line
     */
    private View[] field(String label, String hint, String value, boolean multiline, int max, String error,
                         String note, Typed typed, Runnable clearError) {
        LinearLayout block = new LinearLayout(ui.activity);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(14));
        TextView name = ui.text(label, 13, ui.text2, true);
        name.setPadding(ui.dp(2), 0, ui.dp(2), ui.dp(7));
        block.addView(name);

        EditText e = new EditText(ui.activity);
        e.setHint(Tr.t(hint));
        e.setTextColor(ui.text1);
        e.setHintTextColor(ui.text3);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        e.setLineSpacing(0, 1.15f);
        e.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        if (multiline) {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            e.setSingleLine(false);
            e.setMinHeight(ui.dp(76));
        } else {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            e.setSingleLine(true);
            e.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        }
        GradientDrawable idle = ui.round(ui.field, ui.dp(16));
        GradientDrawable focused = ui.round(ui.field, ui.dp(16));
        focused.setStroke(Math.max(1, ui.dp(1.5f)), ui.accent);
        e.setBackground(idle);
        e.setOnFocusChangeListener((v, has) -> e.setBackground(has ? focused : idle));
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = ui.round(ui.accent, ui.dp(1));
            cursor.setSize(ui.dp(2), ui.dp(20));
            e.setTextCursorDrawable(cursor);
        }
        e.setText(value);
        e.setContentDescription(Tr.t(label));
        block.addView(e, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView err = ui.text(error != null ? error : "", 12, Ui.RED, false);
        err.setPadding(ui.dp(4), ui.dp(6), ui.dp(4), 0);
        err.setVisibility(error != null ? View.VISIBLE : View.GONE);
        block.addView(err);
        if (note != null) {
            TextView n = ui.text(note, 12, ui.text2, false);
            n.setPadding(ui.dp(4), ui.dp(6), ui.dp(4), 0);
            block.addView(n);
        }
        e.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                typed.set(s.toString());
                if (err.getVisibility() == View.VISIBLE) {
                    err.setVisibility(View.GONE);
                    if (clearError != null) clearError.run();
                }
            }
        });
        return new View[]{block, e, err};
    }

    private interface Typed {
        void set(String value);
    }

    private interface Switched {
        void set(boolean on);
    }

    // region Other patch sets

    /** "Are you using other patches?": what was found, and whether their settings go with it. */
    private void fillOthers(LinearLayout block, Form f) {
        block.removeAllViews();
        block.setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(14));
        TextView name = ui.text("Are you using other patches?", 13, ui.text2, true);
        name.setPadding(ui.dp(2), 0, ui.dp(2), ui.dp(7));
        block.addView(name);

        LinearLayout box = new LinearLayout(ui.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(ui.round(ui.field, ui.dp(16)));
        box.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        TextView found = ui.text("", 15, ui.text1, false);
        found.setLineSpacing(0, 1.2f);
        box.addView(found);
        if (f.others.isEmpty()) {
            found.setText(Tr.t("No other patch sets found."));
            TextView sub = ui.text(CommunityApp.get().noOtherSets(), 13, ui.text2,
                    false);
            sub.setPadding(0, ui.dp(4), 0, 0);
            box.addView(sub);
            block.addView(box);
            return;
        }
        found.setText(Tr.t(foundLine(f.others)));

        if (f.sendOthers == null) {
            TextView ask = ui.text(f.others.size() == 1 ? "Send the settings you changed in it?"
                    : "Send the settings you changed in them?", 15, ui.text1, false);
            ask.setPadding(0, ui.dp(6), 0, 0);
            box.addView(ask);
            LinearLayout buttons = new LinearLayout(ui.activity);
            TextView no = ui.button("Don't send", Ui.CARD, () -> answerOthers(block, f, false));
            no.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            buttons.addView(no, new LinearLayout.LayoutParams(0, ui.dp(40), 1f));
            buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(8), 1));
            TextView yes = ui.button(f.others.size() == 1 ? "Send its settings" : "Send their settings", Ui.PRIMARY,
                    () -> answerOthers(block, f, true));
            yes.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            buttons.addView(yes, new LinearLayout.LayoutParams(0, ui.dp(40), 1.5f));
            LinearLayout.LayoutParams lp = topMargin(12);
            box.addView(buttons, lp);
        } else if (f.sendOthers) {
            for (Diagnostics.OtherSet set : f.others) {
                View line = new View(ui.activity);
                line.setBackgroundColor(ui.divider);
                LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        Math.max(1, ui.dp(1)));
                lineLp.topMargin = ui.dp(8);
                box.addView(line, lineLp);
                box.addView(setRow(set));
            }
        } else {
            LinearLayout row = new LinearLayout(ui.activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, ui.dp(10), 0, 0);
            TextView t = ui.text(f.others.size() == 1 ? "Its settings aren't sent. The issue only says it's installed."
                    : "Their settings aren't sent. The issue only says they're installed.", 13, ui.text2, false);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ui.dp(32));
            chipLp.setMarginStart(ui.dp(10));
            row.addView(chip("Change", () -> {
                f.sendOthers = null;
                fillOthers(block, f);
            }), chipLp);
            box.addView(row);
        }
        block.addView(box);
        if (f.sendOthers == null && f.othersError != null) {
            box.setBackground(redOutline(ui.round(ui.field, ui.dp(16))));
            TextView err = ui.text(f.othersError, 12, Ui.RED, false);
            err.setPadding(ui.dp(4), ui.dp(6), ui.dp(4), 0);
            block.addView(err);
        }

        if (Boolean.TRUE.equals(f.sendOthers)) {
            CharSequence clash = clashLine(f.others);
            if (clash != null) {
                LinearLayout note = new LinearLayout(ui.activity);
                note.setBackground(ui.round(ui.dark ? 0x33E8590C : 0xFFFFF1DC, ui.dp(14)));
                note.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
                int ink = ui.dark ? 0xFFFFB27A : CLASH_INK;
                ImageView i = ui.iconView("tune", ink, 18);
                note.addView(i);
                TextView t = ui.text("", 13, ink, false);
                t.setLineSpacing(0, 1.2f);
                t.setText(Tr.t(clash));
                t.setPaddingRelative(ui.dp(10), 0, 0, 0);
                note.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                block.addView(note, topMargin(10));
            }
            TextView hint = ui.text("Only settings you changed, as on or off and the choices you picked. Text you "
                    + "typed into them, like folder names, is left out.", 12, ui.text2, false);
            hint.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), 0);
            block.addView(hint);
        }
    }

    private GradientDrawable redOutline(GradientDrawable d) {
        d.setStroke(Math.max(1, ui.dp(1.5f)), Ui.RED);
        return d;
    }

    private void answerOthers(LinearLayout block, Form f, boolean send) {
        f.sendOthers = send;
        f.othersError = null;
        for (Diagnostics.OtherSet set : f.others) set.sent = send;
        fillOthers(block, f);
    }

    /** "2 found in this Instagram: Piko and HushGram. They can cause bugs that look like mine." */
    private CharSequence foundLine(List<Diagnostics.OtherSet> sets) {
        List<String> names = new ArrayList<>();
        for (Diagnostics.OtherSet set : sets) names.add(nonEmpty(set.name, Tr.t("another patch set")));
        return Tr.bold(sets.size() == 1
                ? CommunityApp.named("Found in this Instagram: %s. It can cause bugs that look like mine.",
                "Found in the %2$s app: %1$s. It can cause bugs that look like mine.", Tr.list(names))
                : CommunityApp.named("%1$s found in this Instagram: %2$s. They can cause bugs that look like mine.",
                "%1$s found in the %3$s app: %2$s. They can cause bugs that look like mine.", sets.size(), Tr.list(names)), names);
    }

    /** The settings known to clash, in bold, and what to try: null when none does. */
    private CharSequence clashLine(List<Diagnostics.OtherSet> sets) {
        List<String> names = new ArrayList<>();
        for (Diagnostics.OtherSet set : sets) {
            if (set.settings == null) continue;
            for (String[] s : set.settings) {
                if (s != null && s.length > 2 && "clash".equals(s[2])) names.add(Tr.f("%1$s's %2$s", set.name, Tr.t(s[0])));
            }
        }
        if (names.isEmpty()) return null;
        String what = names.size() <= 2 ? Tr.list(names)
                : Tr.list(java.util.Arrays.asList(names.get(0), names.get(1), Tr.f("%s more", names.size() - 2)));
        boolean one = names.size() == 1;
        String bold = Tr.f(one ? "%s is known to clash with these patches." : "%s are known to clash with these patches.", what);
        SpannableStringBuilder s = new SpannableStringBuilder(bold);
        s.setSpan(new StyleSpan(Typeface.BOLD), 0, s.length(), 0);
        s.append(" ").append(Tr.t(one ? "Turn it off and check again before sending; it may be the whole bug."
                : "Turn them off and check again before sending; they may be the whole bug."));
        return s;
    }

    /** A patch set's row: its name, how many settings changed, See, and whether they're sent. */
    private View setRow(Diagnostics.OtherSet set) {
        LinearLayout row = new LinearLayout(ui.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, ui.dp(10), 0, ui.dp(2));
        LinearLayout words = new LinearLayout(ui.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(ui.line(nonEmpty(set.name, "Patch set"), 15, ui.text1, true));
        int changed = set.settings != null ? set.settings.size() : 0;
        int clashes = safeInt(set::clashes);
        String sub = clashes > 0
                ? Tr.f("%1$s changed, %2$s known to clash", changed, clashes)
                : Tr.n(changed, "1 changed setting", "%s changed settings");
        TextView s = ui.line(sub, 13, ui.text2, false);
        s.setPadding(0, ui.dp(2), 0, 0);
        words.addView(s);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams seeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ui.dp(32));
        seeLp.setMarginStart(ui.dp(10));
        row.addView(chip("See", () -> seeSet(set)), seeLp);
        SpringSwitch toggle = new SpringSwitch(ui.activity, ui.dark, ui.p.accent);
        toggle.setChecked(set.sent, false);
        toggle.setContentDescription(Tr.f("Send %s's settings", set.name));
        toggle.setListener(on -> set.sent = on);
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.setMarginStart(ui.dp(10));
        row.addView(toggle, toggleLp);
        return row;
    }

    /** What's sent of a patch set: its changed settings, the ones known to clash marked. */
    private void seeSet(Diagnostics.OtherSet set) {
        LinearLayout card = sheets.sheetCard(Tr.f("%s: what's sent", set.name));
        card.addView(sheets.centeredNote(CommunityApp.named("Read from %s's settings in this Instagram. Settings left as "
                + "they came aren't listed.", "Read from %1$s's settings in the %2$s app. Settings left as they came aren't "
                + "listed.", set.name), 14, 6));
        LinearLayout panel = ui.panel();
        panel.setPadding(0, ui.dp(4), 0, ui.dp(4));
        List<String[]> rows = set.settings != null ? set.settings : new ArrayList<>();
        if (rows.isEmpty()) {
            TextView none = ui.text("Nothing changed: it's as it came.", 14, ui.text2, false);
            none.setPadding(ui.dp(20), ui.dp(14), ui.dp(20), ui.dp(14));
            panel.addView(none);
        }
        for (int i = 0; i < rows.size(); i++) {
            String[] s = rows.get(i);
            if (s == null || s.length < 2) continue;
            if (panel.getChildCount() > 0) panel.addView(ui.hairline(20));
            panel.addView(settingLine(s[0], s[1], s.length > 2 && "clash".equals(s[2])));
        }
        card.addView(sheets.capped(panel, 0.5f), sheets.below(14));
        Runnable[] close = new Runnable[1];
        card.addView(ui.button("Done", Ui.SECONDARY, () -> close[0].run()), sheets.buttonBelow(16));
        close[0] = sheets.present(card, false, null);
    }

    private View settingLine(String name, String value, boolean clash) {
        LinearLayout row = new LinearLayout(ui.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(ui.dp(46));
        row.setPadding(ui.dp(20), ui.dp(6), ui.dp(20), ui.dp(6));
        LinearLayout left = new LinearLayout(ui.activity);
        left.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = ui.text(nonEmpty(name, ""), 15, ui.text1, true);
        left.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (clash) {
            TextView tag = ui.pill("Known clash", ui.dark ? 0xFFFFB27A : CLASH_INK);
            LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            tagLp.setMarginStart(ui.dp(6));
            left.addView(tag, tagLp);
        }
        row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = ui.text(nonEmpty(value, ""), 14, ui.text2, true);
        v.setGravity(Gravity.END);
        v.setMaxWidth(ui.dp(150));
        v.setPaddingRelative(ui.dp(10), 0, 0, 0);
        row.addView(v);
        return row;
    }

    // endregion

    // region Screenshots

    private void fillShots(LinearLayout card, Form f) {
        card.removeAllViews();
        HorizontalScrollView strip = new HorizontalScrollView(ui.activity);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout tiles = new LinearLayout(ui.activity);
        strip.addView(tiles);
        for (Attachments.Shot shot : f.shots) {
            tiles.addView(shotTile(card, f, shot), tileLp(tiles));
        }
        int room = Bugs.MAX_SHOTS - f.shots.size();
        if (room > 0) tiles.addView(addTile(card, f, room), tileLp(tiles));
        card.addView(strip);

        LinearLayout buttons = new LinearLayout(ui.activity);
        View gallery = pickButton("From gallery", "image", () -> pick(card, f, true));
        View files = pickButton("From files", "list", () -> pick(card, f, false));
        for (View b : new View[]{gallery, files}) {
            b.setEnabled(room > 0);
            b.setAlpha(room > 0 ? 1f : 0.45f);
        }
        buttons.addView(gallery, new LinearLayout.LayoutParams(0, ui.dp(44), 1f));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(8), 1));
        buttons.addView(files, new LinearLayout.LayoutParams(0, ui.dp(44), 1f));
        card.addView(buttons, topMargin(14));

        TextView limits = ui.text(Tr.f("Up to %1$s, %2$s MB each. They're posted on the issue, so they're public: crop out names and faces.",
                Bugs.MAX_SHOTS, Bugs.MAX_SHOT_BYTES / (1024 * 1024)), 12, ui.text2,
                false);
        limits.setLineSpacing(0, 1.2f);
        limits.setPadding(0, ui.dp(12), 0, 0);
        card.addView(limits);
    }

    private LinearLayout.LayoutParams tileLp(LinearLayout tiles) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(66), ViewGroup.LayoutParams.WRAP_CONTENT);
        if (tiles.getChildCount() > 0) lp.setMarginStart(ui.dp(10));
        return lp;
    }

    private View shotTile(LinearLayout card, Form f, Attachments.Shot shot) {
        LinearLayout column = new LinearLayout(ui.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout frame = new FrameLayout(ui.activity);
        frame.setBackground(ui.round(ui.field, ui.dp(12)));
        frame.setClipToOutline(true);
        ImageView picture = new ImageView(ui.activity);
        picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        FrameLayout.LayoutParams pictureLp;
        if (shot.thumb != null) {
            picture.setImageBitmap(shot.thumb);
            pictureLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            // No thumbnail: a plain tile with a picture's outline.
            picture.setImageDrawable(CommunityIcons.line("image", ui.text3, ui.density, 24));
            pictureLp = new FrameLayout.LayoutParams(ui.dp(24), ui.dp(24), Gravity.CENTER);
        }
        frame.addView(picture, pictureLp);
        FrameLayout remove = new FrameLayout(ui.activity);
        remove.setBackground(ui.round(0x8C14141E, ui.dp(11)));
        remove.addView(ui.iconView(Ui.CLOSE, Color.WHITE, 12), new FrameLayout.LayoutParams(ui.dp(12), ui.dp(12),
                Gravity.CENTER));
        remove.setContentDescription(Tr.f("Remove %s", nonEmpty(shot.name, Tr.t("screenshot"))));
        remove.setOnClickListener(v -> {
            f.shots.remove(shot);
            List<Attachments.Shot> gone = new ArrayList<>();
            gone.add(shot);
            forgetShots(gone);
            fillShots(card, f);
        });
        FrameLayout.LayoutParams removeLp = new FrameLayout.LayoutParams(ui.dp(22), ui.dp(22), Gravity.TOP | Gravity.END);
        removeLp.topMargin = removeLp.rightMargin = ui.dp(4);
        frame.addView(remove, removeLp);
        column.addView(frame, new LinearLayout.LayoutParams(ui.dp(66), ui.dp(116)));
        TextView size = ui.line(bytes(shot.bytes), 12, ui.text2, true);
        size.setPadding(0, ui.dp(5), 0, 0);
        column.addView(size);
        return column;
    }

    private View addTile(LinearLayout card, Form f, int room) {
        LinearLayout column = new LinearLayout(ui.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout frame = new FrameLayout(ui.activity);
        GradientDrawable dashed = new GradientDrawable();
        dashed.setCornerRadius(ui.dp(12));
        dashed.setColor(Color.TRANSPARENT);
        dashed.setStroke(ui.dp(2), ui.dark ? 0xFF4A4A54 : 0xFFC4C4CC, ui.dp(6), ui.dp(4));
        frame.setBackground(dashed);
        frame.addView(ui.iconView(Ui.PLUS_SMALL, ui.text3, 24), new FrameLayout.LayoutParams(ui.dp(24), ui.dp(24),
                Gravity.CENTER));
        frame.setContentDescription(Tr.t("Add a screenshot"));
        frame.setOnClickListener(v -> pick(card, f, true));
        Fluid.press(frame, 0.97f, 0.97f);
        column.addView(frame, new LinearLayout.LayoutParams(ui.dp(66), ui.dp(116)));
        TextView more = ui.line(room + " more", 12, ui.text3, true);
        more.setPadding(0, ui.dp(5), 0, 0);
        column.addView(more);
        return column;
    }

    private View pickButton(String label, String icon, Runnable onClick) {
        View b = ui.iconButton(label, CommunityIcons.line(icon, ui.text1, ui.density, 18, 1.9f), Ui.SECONDARY, onClick);
        if (b instanceof LinearLayout && ((LinearLayout) b).getChildCount() > 1
                && ((LinearLayout) b).getChildAt(1) instanceof TextView) {
            ((TextView) ((LinearLayout) b).getChildAt(1)).setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            ((LinearLayout) b).getChildAt(0).setLayoutParams(new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));
        }
        return b;
    }

    private void pick(LinearLayout card, Form f, boolean gallery) {
        int room = Bugs.MAX_SHOTS - f.shots.size();
        if (room <= 0) return;
        try {
            Attachments.pick(ui.activity, gallery, room, (shots, error) -> later(() -> {
                if (error != null) sheets.toast(error);
                if (shots == null) return;
                for (Attachments.Shot s : shots) {
                    if (s != null && f.shots.size() < Bugs.MAX_SHOTS) f.shots.add(s);
                }
                if (card.isAttachedToWindow()) fillShots(card, f);
            }));
        } catch (Throwable t) {
            Log.e(TAG, "Picking screenshots failed", t);
            sheets.toast("The picker didn't open.");
        }
    }

    // endregion

    // region Review and Send

    /**
     * The floating Review button over the bottom of the page, on the menu's glass. It steps
     * aside while the keyboard is up, so it never rides on top of it.
     */
    private void addReviewBar(FrameLayout page, Runnable review) {
        View scroll = page.getChildCount() > 0 ? page.getChildAt(0) : null;
        Fluid.Glass glass = new Fluid.Glass(ui.activity, ui.p, Fluid.Glass.BAR);
        if (scroll != null) glass.setSource(scroll);
        glass.setPadding(ui.dp(7), ui.dp(7), ui.dp(7), ui.dp(7));
        glass.setClickable(true);
        TextView button = ui.button("Review", Ui.PRIMARY, review);
        glass.addView(button, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(50)));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(ui.dp(16), 0, ui.dp(16), ui.dp(16));
        page.addView(glass, lp);

        // Gone the moment typing starts (a field takes focus, or the keyboard begins to rise),
        // before the page shrinks for the keyboard, so it's never seen riding up and back down.
        // Back once the keyboard is down.
        boolean[] shown = {true};
        // Hidden on focus, it stays hidden a moment for the keyboard to start coming up.
        long[] holdUntil = {0};
        Runnable[] check = new Runnable[1];
        Runnable hide = () -> {
            holdUntil[0] = android.os.SystemClock.uptimeMillis() + 700;
            page.removeCallbacks(check[0]);
            page.postDelayed(check[0], 750);
            if (!shown[0]) return;
            shown[0] = false;
            glass.animate().cancel();
            glass.setAlpha(0f);
            glass.setTranslationY(ui.dp(24));
            glass.setVisibility(View.INVISIBLE);
        };
        ViewTreeObserver.OnGlobalLayoutListener watch = () -> {
            boolean typing = keyboardUp(page);
            if (typing) {
                if (shown[0]) hide.run();
            } else if (!shown[0] && android.os.SystemClock.uptimeMillis() >= holdUntil[0]) {
                shown[0] = true;
                glass.setVisibility(View.VISIBLE);
                glass.animate().alpha(1f).translationY(0f).setDuration(Motion.STANDARD).start();
            }
        };
        // No keyboard came (a hardware one, say): the button comes back.
        check[0] = () -> watch.onGlobalLayout();
        ViewTreeObserver.OnGlobalFocusChangeListener focus = (was, now) -> {
            if (now instanceof EditText) hide.run();
        };
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            page.setWindowInsetsAnimationCallback(new android.view.WindowInsetsAnimation.Callback(
                    android.view.WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
                @Override
                public void onPrepare(android.view.WindowInsetsAnimation animation) {
                    if ((animation.getTypeMask() & android.view.WindowInsets.Type.ime()) != 0
                            && !keyboardUp(page)) {
                        hide.run();
                    }
                }

                @Override
                public android.view.WindowInsets onProgress(android.view.WindowInsets insets,
                                                            List<android.view.WindowInsetsAnimation> running) {
                    return insets;
                }
            });
        }
        page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnGlobalLayoutListener(watch);
                v.getViewTreeObserver().addOnGlobalFocusChangeListener(focus);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnGlobalLayoutListener(watch);
                v.getViewTreeObserver().removeOnGlobalFocusChangeListener(focus);
            }
        });
    }

    private static boolean keyboardUp(View view) {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsets insets = view.getRootWindowInsets();
            return insets != null && insets.isVisible(android.view.WindowInsets.Type.ime());
        }
        return view.findFocus() instanceof EditText;
    }

    /** Checks the form first: a title and what happened are needed, said next to their fields. */
    private void review(Form f) {
        String title = f.title.trim(), what = f.what.trim();
        boolean bug = f.kind == Kind.BUG;
        f.titleError = Bugs.titleSaysEnough(f.kind, title) ? null
                : !bug ? Bugs.SUGGESTION_TOO_VAGUE
                : title.isEmpty() ? "Give it a title: what goes wrong, and where." : Bugs.TITLE_TOO_VAGUE;
        f.whatError = what.length() >= 10 ? null
                : what.isEmpty() ? bug ? "Say what happened, and what you expected instead." : "Say what it should do."
                : "A little more, please: at least 10 characters.";
        f.patchError = !bug || f.patch != null ? null : "Choose the patch it's about. Not sure? It's the last one on the list.";
        f.othersError = !bug || f.others.isEmpty() || f.sendOthers != null ? null
                : "Choose one: send their settings or not.";
        View first = f.patchError != null ? patchField : f.titleError != null ? titleField
                : f.whatError != null ? whatField : f.othersError != null ? othersBlock : null;
        if (f.patchError != null || f.othersError != null) {
            // These two draw their errors as they're built.
            host.refresh();
            final boolean patchFirst = f.patchError != null;
            MAIN.post(() -> {
                View at = patchFirst ? patchField : f.titleError != null ? titleField
                        : f.whatError != null ? whatField : othersBlock;
                if (at != null) {
                    at.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    scrollTo(at);
                }
            });
            return;
        }
        showError(titleErrorView, f.titleError);
        showError(whatErrorView, f.whatError);
        if (first != null) {
            first.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            scrollTo(first);
            return;
        }
        sheets.hideKeyboard(titleField != null ? titleField : ui.activity.getWindow().getDecorView());
        if (bug && f.steps.trim().isEmpty()) {
            sheets.ask("Send it without steps?", "Steps tell me how to make the bug happen on my phone. Without "
                    + "them it can take a lot longer to find.", "Add steps", "Yes, without steps",
                    () -> reviewSheet(f));
            return;
        }
        reviewSheet(f);
    }

    private static void showError(TextView view, String error) {
        if (view == null) return;
        view.setText(Tr.t(error != null ? error : ""));
        view.setVisibility(error != null ? View.VISIBLE : View.GONE);
    }

    private void scrollTo(View field) {
        View at = field;
        int y = 0;
        ScrollView scroll = null;
        while (at != null) {
            if (at.getParent() instanceof ScrollView) {
                scroll = (ScrollView) at.getParent();
                break;
            }
            y += at.getTop();
            at = at.getParent() instanceof View ? (View) at.getParent() : null;
        }
        if (scroll != null) scroll.smoothScrollTo(0, Math.max(0, y - ui.dp(140)));
    }

    /** "This goes public": the issue exactly as it'll be on GitHub, then Edit or Send report. */
    private void reviewSheet(Form f) {
        Bugs.Draft draft = draft(f);
        LinearLayout card = sheets.sheetCard(null);
        LinearLayout head = new LinearLayout(ui.activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setGravity(Gravity.CENTER_HORIZONTAL);
        head.addView(sheets.badge("globe", ui.accent, 52, 26));
        TextView title = ui.text("This goes public", 21, ui.text1, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, ui.dp(10), 0, 0);
        head.addView(title);
        head.addView(sheets.centeredNote("As an issue on GitHub, exactly like this.", 14, 5));
        card.addView(head, sheets.fill());

        LinearLayout issue = ui.panel();
        issue.setPadding(ui.dp(18), ui.dp(14), ui.dp(18), ui.dp(14));
        // The issue's title starts "bug: " or "feat: " on GitHub, as its own issue forms' do.
        SpannableStringBuilder issueTitle = new SpannableStringBuilder(draft.kind.prefix);
        issueTitle.setSpan(new android.text.style.ForegroundColorSpan(ui.text3), 0, issueTitle.length(), 0);
        issueTitle.append(draft.title);
        TextView titleView = ui.text("", 17, ui.text1, true);
        titleView.setText(Tr.t(issueTitle));
        issue.addView(titleView);
        Flow labels = new Flow(ui.activity, ui.dp(6));
        CommunityApp app = CommunityApp.get();
        boolean bug = draft.kind == Kind.BUG;
        labels.addView(ui.pill(draft.kind.label, bug ? Ui.RED : Ui.ORANGE));
        labels.addView(ui.pill("from the app", ui.accent));
        labels.addView(ui.pill(app.name(), GREY));
        if (!TextUtils.isEmpty(draft.patch)) labels.addView(ui.pill(draft.patch, GREY));
        for (Diagnostics.OtherSet set : draft.others) if (set.labelled()) labels.addView(ui.pill("with " + set.name, GREY));
        LinearLayout.LayoutParams labelsLp = sheets.fill();
        labelsLp.topMargin = ui.dp(8);
        issue.addView(labels, labelsLp);

        section(issue, bug ? "What happened" : "What should it do?", draft.what);
        if (!TextUtils.isEmpty(draft.steps)) section(issue, bug ? "Steps" : "Why?", draft.steps);
        if (!draft.shots.isEmpty()) {
            section(issue, "Screenshots", draft.shots.size() == 1 ? "1 screenshot" : draft.shots.size() + " screenshots");
            LinearLayout thumbs = new LinearLayout(ui.activity);
            thumbs.setPadding(0, ui.dp(6), 0, 0);
            for (Attachments.Shot shot : draft.shots) {
                ImageView t = new ImageView(ui.activity);
                t.setScaleType(ImageView.ScaleType.CENTER_CROP);
                t.setBackground(ui.round(ui.field, ui.dp(7)));
                t.setClipToOutline(true);
                if (shot.thumb != null) t.setImageBitmap(shot.thumb);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(34), ui.dp(60));
                if (thumbs.getChildCount() > 0) lp.setMarginStart(ui.dp(6));
                thumbs.addView(t, lp);
            }
            issue.addView(thumbs);
        }
        if (draft.phone != null) section(issue, "Phone", bug ? phoneLines(draft.phone)
                : draft.phone.app + "\nPatches " + draft.phone.patches);
        if (draft.settings != null && !draft.settings.isEmpty()) {
            section(issue, draft.patch + " settings", settingsLine(draft.settings));
        }
        if (draft.patches != null && !draft.patches.isEmpty()) {
            section(issue, "Other patches", TextUtils.join(", ", draft.patches));
        }
        if (!draft.others.isEmpty()) section(issue, "Other patch sets", othersLines(draft.others));
        if (draft.stopped != null && !draft.stopped.isEmpty()) {
            section(issue, "What stopped working", stoppedLines(draft.stopped));
        }
        View rule = new View(ui.activity);
        rule.setBackgroundColor(ui.divider);
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, ui.dp(1)));
        ruleLp.topMargin = ui.dp(14);
        issue.addView(rule, ruleLp);
        // Instagram's issues don't name it there, as they never did.
        boolean named = !"instagram".equals(app.id());
        TextView by = ui.text(named ? Tr.f("Reported in the %s app", app.name()) : "Reported in the app", 13, ui.text2, false);
        if (draft.mention) {
            // GitHub's name for you is looked up by the server, so it stands in here.
            SpannableStringBuilder byline = new SpannableStringBuilder(named
                    ? Tr.f("Reported in the %s app by @", app.name()) : Tr.t("Reported in the app by @"));
            int at = byline.length();
            byline.append(Tr.t("your GitHub name"));
            byline.setSpan(new StyleSpan(Typeface.ITALIC), at, byline.length(), 0);
            byline.setSpan(new android.text.style.ForegroundColorSpan(ui.text3), at, byline.length(), 0);
            by.setText(byline);
        }
        by.setPadding(0, ui.dp(12), 0, 0);
        issue.addView(by);
        card.addView(sheets.capped(issue, 0.5f), sheets.below(14));

        TextView error = ui.text("", 13, Ui.RED, false);
        error.setGravity(Gravity.CENTER);
        error.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), 0);
        error.setVisibility(View.GONE);
        card.addView(error, sheets.fill());

        Runnable[] close = new Runnable[1];
        boolean[] gone = {false};
        LinearLayout buttons = new LinearLayout(ui.activity);
        buttons.addView(ui.button("Edit", Ui.SECONDARY, () -> close[0].run()), ui.buttonLp(1));
        buttons.addView(new View(ui.activity), new LinearLayout.LayoutParams(ui.dp(10), 1));
        LinearLayout send = sendButton(sendLabel(f.kind));
        send.setOnClickListener(v -> send(f, draft, send, error, close, gone));
        buttons.addView(send, ui.buttonLp(1.6f));
        card.addView(buttons, sheets.below(16));
        // Edit, or the sheet dragged away, while it's sending: it stops, if the server doesn't have it all yet.
        close[0] = sheets.present(card, false, () -> {
            gone[0] = true;
            Api.Sending going = f.going;
            if (f.sending && going != null) going.cancel();
        });
    }

    /** Send report: the paper plane and its label, a small spinner in their place while it goes. */
    private LinearLayout sendButton(String name) {
        LinearLayout b = new LinearLayout(ui.activity);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Fluid.pill(ui.accent));
        ImageView plane = new ImageView(ui.activity);
        Drawable d = CommunityIcons.line("send", ui.onAccent, ui.density, 18, 2f);
        plane.setImageDrawable(d != null ? d : ui.icon(Ui.SEND, ui.onAccent));
        b.addView(plane, new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));
        ProgressBar spinner = new ProgressBar(ui.activity);
        spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(ui.onAccent));
        spinner.setVisibility(View.GONE);
        b.addView(spinner, new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));
        TextView label = ui.text(name, 16, ui.onAccent, true);
        label.setSingleLine(true);
        label.setPaddingRelative(ui.dp(8), 0, 0, 0);
        b.addView(label);
        b.setClickable(true);
        b.setContentDescription(Tr.t(name));
        Fluid.press(b, 0.96f, 0.96f);
        return b;
    }

    private static String sendLabel(Kind kind) {
        return kind == Kind.BUG ? "Send report" : "Send suggestion";
    }

    private void sending(LinearLayout button, Kind kind, boolean on) {
        button.getChildAt(0).setVisibility(on ? View.GONE : View.VISIBLE);
        button.getChildAt(1).setVisibility(on ? View.VISIBLE : View.GONE);
        ((TextView) button.getChildAt(2)).setText(Tr.t(on ? "Sending" : sendLabel(kind)));
        button.setEnabled(!on);
        button.setAlpha(on ? 0.85f : 1f);
    }

    private void send(Form f, Bugs.Draft draft, LinearLayout button, TextView error, Runnable[] close,
                      boolean[] gone) {
        if (f.sending) {
            // The one from a Review closed too late to stop it: the server has it, the answer is on its way.
            error.setText(Tr.t("Still sending the last one. Wait a moment."));
            error.setVisibility(View.VISIBLE);
            return;
        }
        f.sending = true;
        sending(button, f.kind, true);
        error.setVisibility(View.GONE);
        try {
            Api.Sending going = Bugs.send(draft, (report, problem) -> later(() -> {
                f.sending = false;
                Api.Sending was = f.going;
                f.going = null;
                if (report == null) {
                    if (gone[0]) {
                        // The sheet that would show it is gone.
                        sheets.toast(was != null && was.cancelled() ? "Not sent. Your report is still here."
                                : problem != null ? problem : "It didn't go through. Try again.");
                        return;
                    }
                    sending(button, f.kind, false);
                    error.setText(Tr.t(problem != null ? problem : "It didn't go through. Try again."));
                    error.setVisibility(View.VISIBLE);
                    return;
                }
                justSent = report;
                // The list shows it at once, and asks the server again when it opens.
                reportsAskedAt = 0;
                boolean fromReports = f.fromReports;
                forms.remove(f.kind, f);
                sheets.toast("Sent. Follow it in Your reports.");
                // Its sheet closed while the answer came: whatever is on top now stays.
                if (!gone[0]) sheets.after(close[0], () -> land(fromReports));
            }));
            f.going = going;
        } catch (Throwable t) {
            Log.e(TAG, "Sending a report failed", t);
            f.sending = false;
            f.going = null;
            sending(button, f.kind, false);
            error.setText(Tr.t("It didn't go through. Try again."));
            error.setVisibility(View.VISIBLE);
        }
    }

    /** After sending: back on Your reports, the new one first. */
    private void land(boolean fromReports) {
        host.back();
        if (!fromReports) {
            ui.activity.getWindow().getDecorView().postDelayed(() -> openReports(), 420);
        }
    }

    /** What the form holds, as it's sent: switched-off parts left out. */
    private Bugs.Draft draft(Form f) {
        Bugs.Draft d = new Bugs.Draft();
        d.kind = f.kind;
        d.patch = f.patch;
        d.title = Bugs.plainTitle(f.kind, f.title);
        d.what = f.what.trim();
        d.steps = f.steps.trim();
        d.shots = new ArrayList<>(f.shots);
        d.others = new ArrayList<>();
        Api.Account me = Api.account();
        d.mention = f.mention && me != null && "github".equals(me.provider);
        if (f.kind == Kind.SUGGESTION) {
            d.phone = f.phone;
            return d;
        }
        d.phone = f.phoneOn ? f.phone : null;
        CommunityApp.Subject patch = Diagnostics.subject(f.patch);
        d.settings = f.settingsOn && patch != null ? safe(patch::settings, null) : null;
        List<String> mine = safe(() -> Diagnostics.otherPatches(patch), new ArrayList<>());
        d.patches = f.patchesOn && !mine.isEmpty() ? mine : null;
        // As they're set now, and copies: the form keeps what was picked for each.
        freshOthers(f);
        boolean others = Boolean.TRUE.equals(f.sendOthers);
        for (Diagnostics.OtherSet set : f.others) {
            if (set == null) continue;
            Diagnostics.OtherSet copy = new Diagnostics.OtherSet(set.name, set.settings);
            copy.sent = others && set.sent;
            d.others.add(copy);
        }
        // As it was when the form was shown: what Sent with it named.
        d.stopped = f.stoppedOn && !f.stopped.isEmpty() ? new ArrayList<>(f.stopped) : null;
        return d;
    }

    private void section(LinearLayout issue, String title, String body) {
        TextView t = ui.text(title, 14, ui.text1, true);
        t.setPadding(0, ui.dp(12), 0, ui.dp(4));
        issue.addView(t);
        TextView b = ui.text(nonEmpty(body, ""), 14, ui.text1, false);
        b.setLineSpacing(0, 1.25f);
        issue.addView(b);
    }

    private static String phoneLines(Diagnostics.Phone phone) {
        if (phone.app == null || phone.patches == null || phone.model == null || phone.android == null) {
            try {
                return phone.line();
            } catch (Throwable t) {
                return "";
            }
        }
        String patches = phone.patches.startsWith("v") ? phone.patches : "v" + phone.patches;
        return phone.app + "\nPatches " + patches + "\n" + phone.model + ", " + phone.android;
    }

    /** "Style: Liquid Glass; Frost: 62; ...": all of them, as they all go. The issue folds the list away. */
    private static String settingsLine(List<String[]> rows) {
        List<String> parts = new ArrayList<>();
        for (String[] r : rows) if (r != null && r.length > 1) parts.add(r[0] + ": " + r[1]);
        return TextUtils.join("; ", parts);
    }

    /** Each feature, its error, and where in the patches' code it was, as the issue shows them. */
    private static String stoppedLines(List<Diagnostics.Stopped> stopped) {
        List<String> blocks = new ArrayList<>();
        for (Diagnostics.Stopped st : stopped) {
            StringBuilder b = new StringBuilder(st.title()).append('\n').append(st.error);
            for (String frame : st.frames) b.append("\n  at ").append(frame);
            blocks.add(b.toString());
        }
        return TextUtils.join("\n\n", blocks);
    }

    private static String othersLines(List<Diagnostics.OtherSet> sets) {
        List<String> sent = new ArrayList<>(), kept = new ArrayList<>();
        StringBuilder out = new StringBuilder();
        for (Diagnostics.OtherSet set : sets) {
            if (!set.sent) {
                kept.add(set.name);
                continue;
            }
            List<String> parts = new ArrayList<>();
            if (set.settings != null) {
                for (String[] s : set.settings) {
                    if (s == null || s.length < 2) continue;
                    parts.add(s[0] + " " + s[1] + (s.length > 2 && "clash".equals(s[2]) ? " (known clash)" : ""));
                }
            }
            sent.add(set.name + ": " + (parts.isEmpty() ? "nothing changed" : TextUtils.join("; ", parts)));
        }
        out.append(TextUtils.join("\n", sent));
        if (!kept.isEmpty()) {
            if (out.length() > 0) out.append('\n');
            out.append(TextUtils.join(" and ", kept)).append(kept.size() == 1 ? " is" : " are")
                    .append(" installed (settings not sent)");
        }
        return out.toString();
    }

    // endregion

    // region The patch picker

    private void pickPatch(Form f) {
        boolean bug = f.kind == Kind.BUG;
        List<String> titles = Diagnostics.patchTitles();
        // A suggestion says nothing instead of an unknown patch.
        if (!bug) titles.set(titles.indexOf(NOT_SURE), NO_PATCH);
        if (f.patch != null && !titles.contains(f.patch)) titles.add(0, f.patch);
        LinearLayout card = sheets.sheetCard("Which patch is it about?");
        card.addView(sheets.centeredNote(bug ? "The one that isn't working right. Its settings can go with the report."
                        : "The one it belongs to, if there is one.",
                14, 6));
        LinearLayout panel = ui.panel();
        Runnable[] close = new Runnable[1];
        for (int i = 0; i < titles.size(); i++) {
            String name = titles.get(i);
            if (i > 0) panel.addView(ui.hairline(20 + 28 + 14));
            LinearLayout row = ui.row(52);
            ImageView tile = new ImageView(ui.activity);
            tile.setImageDrawable(patchTile(name, 28));
            boolean current = name.equals(f.patch != null ? f.patch : NO_PATCH);
            row.addView(tile, new LinearLayout.LayoutParams(ui.dp(28), ui.dp(28)));
            TextView t = ui.line(patchLabel(name), 16, ui.text1, true);
            t.setPaddingRelative(ui.dp(14), 0, ui.dp(8), 0);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (current) row.addView(ui.iconView(Ui.CHECK, ui.ink, 20));
            Runnable choose = () -> {
                f.patchError = null;
                if (!current) {
                    f.patch = NO_PATCH.equals(name) ? null : name;
                    f.settingsOn = true;
                }
                host.refresh();
            };
            row.setOnClickListener(v -> sheets.after(close[0], !NOT_SURE.equals(name) || current ? choose
                    : () -> sheets.ask("Are you sure?", "With the patch, I know where to look and its settings go "
                    + "with the report. Only choose this if none of them fit.", "Choose a patch",
                    "Yes, I'm sure", choose)));
            panel.addView(row);
        }
        card.addView(sheets.capped(panel, 0.55f), sheets.below(14));
        close[0] = sheets.present(card, false, null);
    }

    private Drawable patchTile(String title, int sizeDp) {
        CommunityApp.Subject patch = Diagnostics.subject(title);
        Drawable own = patch != null ? safe(() -> patch.tile(ui.density, sizeDp), null) : null;
        if (own != null) return own;
        if (SETTINGS_MENU.equals(title)) return CommunityIcons.tile(Icons.Glyph.PATCH, 0xFF8E8E93, ui.density, sizeDp);
        if (Diagnostics.COMMUNITY.equals(title)) return CommunityIcons.tile(Icons.Glyph.COMMUNITY, Ui.PURPLE, ui.density, sizeDp);
        if (patch != null || NO_PATCH.equals(title)) return CommunityIcons.tile(Icons.Glyph.PATCH, ui.accent, ui.density, sizeDp);
        return CommunityIcons.tile(Icons.Glyph.BUG, Ui.RED, ui.density, sizeDp);
    }

    // endregion

    // endregion

    // region Small parts

    /** A row with a switch at its end; the whole row flips it, and holds its knob while pressed. */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    private View switchRow(String icon, String title, String sub, boolean on, Switched changed) {
        LinearLayout row = ui.infoRow(icon, ui.text1, title, ui.text1, sub, null);
        SpringSwitch toggle = new SpringSwitch(ui.activity, ui.dark, ui.p.accent);
        toggle.setChecked(on, false);
        toggle.setContentDescription(Tr.t(title));
        toggle.setListener(changed::set);
        withEnd(row, toggle);
        row.setBackground(ui.highlight());
        row.setClickable(true);
        row.setOnClickListener(v -> toggle.toggle());
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) toggle.hold(true);
            else if (action == android.view.MotionEvent.ACTION_UP
                    || action == android.view.MotionEvent.ACTION_CANCEL) toggle.hold(false);
            return false;
        });
        return row;
    }

    /** {@code end} at the row's end, centered on it. */
    private LinearLayout withEnd(LinearLayout row, View end) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                end instanceof TextView ? ui.dp(32) : ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_VERTICAL;
        lp.setMarginStart(ui.dp(12));
        row.addView(end, lp);
        return row;
    }

    /** A row that explains in full and opens something: {@link Ui#infoRow} with {@code end} if given. */
    private LinearLayout infoLink(String icon, int iconColor, String title, int titleColor, String body, View end,
                                  Runnable onClick) {
        LinearLayout row = ui.infoRow(icon, iconColor, title, titleColor, body, onClick);
        if (end != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
            lp.gravity = Gravity.CENTER_VERTICAL;
            lp.setMarginStart(ui.dp(8));
            row.addView(end, lp);
        }
        return row;
    }

    /** A small button in the accent inside a row: See, Change, Use GitHub, Sign in. */
    private TextView chip(String label, Runnable onClick) {
        TextView t = ui.text(label, 14, ui.ink, true);
        t.setLineSpacing(0, 1f);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER);
        t.setMinHeight(ui.dp(32));
        t.setPadding(ui.dp(12), 0, ui.dp(12), 0);
        t.setBackground(Fluid.pill((ui.accent & 0x00FFFFFF) | (ui.dark ? 0x33000000 : 0x1F000000)));
        t.setClickable(true);
        t.setOnClickListener(v -> onClick.run());
        Fluid.press(t, 0.96f, 0.96f);
        return t;
    }

    private View endIcon(String kind) {
        ImageView i = ui.iconView(kind, ui.text3, 18);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
        lp.setMarginStart(ui.dp(8));
        i.setLayoutParams(lp);
        return i;
    }

    private LinearLayout pillAndChevron(TextView pill) {
        LinearLayout end = new LinearLayout(ui.activity);
        end.setGravity(Gravity.CENTER_VERTICAL);
        end.addView(pill);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        lp.setMarginStart(ui.dp(8));
        end.addView(ui.chevron(), lp);
        return end;
    }

    private LinearLayout.LayoutParams topMargin(int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(dp);
        return lp;
    }

    private LinearLayout.LayoutParams sized(int width, int heightDp, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, ui.dp(heightDp));
        lp.topMargin = ui.dp(topDp);
        return lp;
    }

    /** Builds a page; if that fails, a page that says so, never a crash. */
    private View guarded(Host.PageBuilder build, String title) {
        try {
            return build.build();
        } catch (Throwable t) {
            Log.e(TAG, "Bug report page failed", t);
            LinearLayout list = ui.list();
            list.addView(ui.title(title, null));
            list.addView(ui.problem("This page didn't open. Try again in a moment.", null));
            return ui.page(title, list, host::back);
        }
    }

    /** Runs {@code r} on the main thread after what's running now, guarded. */
    private static void later(Runnable r) {
        MAIN.post(() -> {
            try {
                r.run();
            } catch (Throwable t) {
                Log.e(TAG, "Bug reports", t);
            }
        });
    }

    private static <T> T safe(Callable<T> call, T fallback) {
        try {
            T value = call.call();
            return value != null ? value : fallback;
        } catch (Throwable t) {
            Log.e(TAG, "Bug reports", t);
            return fallback;
        }
    }

    private static int safeInt(Callable<Integer> call) {
        Integer n = safe(call, 0);
        return n != null ? n : 0;
    }

    private static String nonEmpty(String s, String fallback) {
        return TextUtils.isEmpty(s) ? fallback : s;
    }

    /** "v1.7.1" without its v, for a pill: "1.7.1". */
    private static String bare(String version) {
        return !TextUtils.isEmpty(version) && version.startsWith("v") ? version.substring(1) : version;
    }

    private static String vName(String version) {
        return TextUtils.isEmpty(version) || version.startsWith("v") ? version : "v" + version;
    }

    private static String bytes(long n) {
        if (n <= 0) return "";
        if (n < 1024 * 1024) return Math.max(1, Math.round(n / 1024f)) + " KB";
        return String.format(Locale.ROOT, "%.1f MB", n / (1024f * 1024f));
    }

    /** "today", "yesterday" or "6 Dec". */
    private static String day(long at) {
        if (at <= 0) return "";
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(at);
        Calendar now = Calendar.getInstance();
        // Today and yesterday by the calendar, across a new year too.
        Calendar yesterday = (Calendar) now.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (sameDay(then, now)) return Tr.t("today");
        if (sameDay(then, yesterday)) return Tr.t("yesterday");
        // Month names in English, like the rest of the page.
        if (then.get(Calendar.YEAR) == now.get(Calendar.YEAR)) {
            return new SimpleDateFormat("d MMM", Locale.ENGLISH).format(new Date(at));
        }
        return new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(new Date(at));
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    /** "6 Dec, 14:02". */
    private static String dayTime(long at) {
        if (at <= 0) return "";
        android.content.Context c = CommunityApp.get().context();
        boolean clock24 = c == null || android.text.format.DateFormat.is24HourFormat(c);
        return new SimpleDateFormat(clock24 ? "d MMM, HH:mm" : "d MMM, h:mm a", Tr.locale()).format(new Date(at));
    }

    /** "just now", "4 min ago", "2 h ago". */
    private static String ago(Long at) {
        if (at == null) return Tr.t("just now");
        long s = (System.currentTimeMillis() - at) / 1000;
        if (s < 60) return Tr.t("just now");
        if (s < 3600) return Tr.f("%s min ago", s / 60);
        return Tr.f("%s h ago", s / 3600);
    }

    /** Lays its children out in lines, wrapping when a line is full: the issue's labels. */
    private static final class Flow extends ViewGroup {
        private final int gap;

        Flow(android.content.Context context, int gap) {
            super(context);
            this.gap = gap;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int max = MeasureSpec.getMode(widthSpec) == MeasureSpec.UNSPECIFIED ? Integer.MAX_VALUE
                    : MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
            int x = 0, y = 0, line = 0, widest = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                measureChild(child, widthSpec, heightSpec);
                int w = child.getMeasuredWidth(), h = child.getMeasuredHeight();
                if (x > 0 && x + w > max) {
                    x = 0;
                    y += line + gap;
                    line = 0;
                }
                x += w + gap;
                line = Math.max(line, h);
                widest = Math.max(widest, x - gap);
            }
            setMeasuredDimension(resolveSize(widest + getPaddingLeft() + getPaddingRight(), widthSpec),
                    y + line + getPaddingTop() + getPaddingBottom());
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int max = r - l - getPaddingLeft() - getPaddingRight();
            int x = 0, y = 0, line = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                int w = child.getMeasuredWidth(), h = child.getMeasuredHeight();
                if (x > 0 && x + w > max) {
                    x = 0;
                    y += line + gap;
                    line = 0;
                }
                child.layout(getPaddingLeft() + x, getPaddingTop() + y, getPaddingLeft() + x + w, getPaddingTop() + y + h);
                x += w + gap;
                line = Math.max(line, h);
            }
        }
    }

    // endregion
}
