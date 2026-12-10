package app.morphe.extension.syncforreddit.ui.feedback;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.text.InputFilter;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.http.instagram.Instagram;

/**
 * Reporting a problem with Sync, or with the patches, from where it happened.
 *
 * <p>A reader who meets a bug has the one thing a maintainer cannot get afterwards: what they
 * were doing. This offers them a short list of the things that go wrong where they are standing,
 * and opens a GitHub issue with the answer, the link, and what build it was, already filled in.
 *
 * <p><b>The wording stays away from the word <i>report</i> on its own.</b> Sync already has
 * reporting, which sends a post to the subreddit's moderators, and this bundle has just made it
 * better. A row saying "Report" in the same menu would be genuinely ambiguous, so ours always
 * names what it is about.
 *
 * <p>Each list is kept to a handful. It is there to make the common case one tap, not to
 * enumerate every bug that has ever existed, and a list nobody reads to the end is worse than a
 * short one with a way to type instead.
 *
 * <p><b>Adding a patch means revisiting the list it belongs to.</b> A new feature that can go
 * wrong and has nothing in its area's list cannot be reported in a way anyone can triage, so it
 * either takes a free slot or replaces the weakest line there.
 *
 * @noinspection unused
 */
public final class Problems {
    /** Where the reports go. A fork wanting its own should change this one line. */
    private static final String REPOSITORY = "RashKash103/sync-up";

    private static final String TEMPLATE = "in_app_report.yml";

    /** The last row of every list, and deliberately not Sync's own "Something else…". */
    private static final String MY_OWN_WORDS = "Describe it myself…";

    /** How often to look whether a sheet being closed has gone, and for how long. */
    private static final long SHEET_GOING_MS = 50;

    private static final int SHEET_GOING_TRIES = 40;

    /** Above it: record the problem happening rather than describe it. */
    private static final String RECORD_IT = "Record it happening…";

    /** Long enough for anyone to say what happened, short enough to keep the url sane. */
    private static final int AT_MOST = 300;

    private Problems() {}

    /** Where the reader was when they asked, which decides what is offered and what is sent. */
    public enum Area {
        PICTURES("Pictures", new String[]{
                "The picture will not load",
                "It loads in a browser but not in Sync",
                "The wrong picture is shown",
                "It loads but looks wrong",
                "An Imgur link does not work",
                "Saving the picture failed",
        }),
        VIDEO("Video", new String[]{
                "The video will not play",
                "It plays in a browser but not in Sync",
                "There is no sound, or it is out of step",
                "The position bar sticks or jumps",
                "A RedGifs or Gfycat link does not work",
                "A YouTube video will not play",
                "Downloading the video failed",
        }),
        POSTS("Posts", new String[]{
                "The post's text is drawn wrongly",
                "A link in the post is not tappable",
                "The text shows escape codes instead of symbols",
                "A poll is missing or wrong",
                "The thumbnail is missing",
                "A gallery or album will not open",
                "Removed content was not restored",
        }),
        COMMENTS("Comments", new String[]{
                "The comment is drawn wrongly",
                "Media in the comment is missing or misplaced",
                "Loading more comments fails",
                "A removed comment was not restored",
                "The translation is wrong or failed",
                "Comments are sorted wrongly",
        }),
        FEED("Feed", new String[]{
                "The feed lost my place",
                "The subreddit banner is missing or wrong",
                "Posts are laid out wrongly",
                "A random subreddit will not open",
                "Swiping a post away shows the wrong thing",
                "A link typed into search did not open",
        }),
        APP("The app itself", new String[]{
                "The app crashes",
                "The app closes when I open a menu",
                "I cannot sign in",
                "Sending a message or comment failed",
                "Uploading a picture failed",
                "A settings screen is wrong",
                "The bottom bar or floating button is wrong",
                "Sync Ultra features are not unlocked",
        });

        /** What the issue's Area field is set to, and what the sheet is about. */
        public final String named;

        private final String[] offers;

        Area(String named, String[] offers) {
            this.named = named;
            this.offers = offers;
        }
    }

    /** What the sheet now on the screen is about, or null where it is one of Sync's own. */
    @Nullable
    private static volatile Area asking;

    @Nullable
    private static volatile String about;

    // Weakly, and cleared as soon as the sheet has been answered. A static field holding an
    // activity keeps the whole screen alive after it has gone.
    @Nullable
    private static volatile WeakReference<Activity> on;

    /**
     * The last fragment manager Sync showed a sheet with.
     *
     * <p>There is no asking for one: the app is minified and androidx's own accessors are
     * renamed with everything else, so {@code getSupportFragmentManager} cannot be called by
     * name. What can be done is to watch Sync hand one over — every sheet in the app is opened
     * through the same helper — and keep the last. A row of ours is always tapped inside a sheet
     * that was just opened that way, so the one remembered is the one that opened it.
     */
    @Nullable
    private static volatile WeakReference<FragmentManager> lastManager;

    /** Called wherever Sync opens one of its own sheets. */
    public static void noticeManager(@Nullable FragmentManager manager) {
        if (manager != null) {
            lastManager = new WeakReference<>(manager);
        }
    }

    /** @return The manager to show our sheet with, or null where none has been seen. */
    @Nullable
    private static FragmentManager manager() {
        WeakReference<FragmentManager> held = lastManager;
        return held == null ? null : held.get();
    }

    /**
     * Opens the list for where the reader is, finding the manager for itself.
     *
     * @return Whether there was anything to open it with.
     */
    public static boolean offerHere(Activity where, Area area, @Nullable String link) {
        // The screen being looked at first, and only then the last one Sync happened to show a
        // sheet from. **Tapping the settings row looked as though it did nothing**: a manager
        // is remembered from whatever sheet was opened before Settings was entered, that one
        // belongs to an activity which is still alive but behind this one, and a sheet shown on
        // it is a sheet nobody can see — until Settings is left, when it is suddenly there.
        FragmentManager manager = managerOf(where);
        if (manager == null) {
            manager = manager();
        }
        if (manager != null) {
            offer(where, manager, area, link);
            return true;
        }
        // Nowhere to show a sheet at all, which is an activity that is not androidx's. The
        // same list is offered as a plain dialog rather than refusing: a reader wanting to
        // report something should never meet a row that does nothing.
        asList(where, area, link);
        return true;
    }

    /** The same choice, where Sync's own sheet cannot be reached. */
    private static void asList(Activity where, Area area, @Nullable String link) {
        offered.clear();
        for (String offer : area.offers) {
            offered.add(offer);
        }
        if (recording() == null) {
            offered.add(RECORD_IT);
        }
        offered.add(MY_OWN_WORDS);
        final String[] words = offered.toArray(new String[0]);

        asking = area;
        choosing = null;
        choosingTitle = null;
        about = link;
        on = new WeakReference<>(where);

        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(where)
                .setTitle("Report a Sync problem")
                .setItems(words, (dialog, which) -> chose(words[which]))
                );
    }

    /** Everything offered by the sheet now up, so a tap can be told from Sync's own rows. */
    private static final Set<String> offered = new LinkedHashSet<>();

    /**
     * Opens the list for where the reader is.
     *
     * @param link What they were looking at, or null where there is nothing to point at.
     */
    public static void offer(Activity where, FragmentManager manager, Area area,
                             @Nullable String link) {
        if (where == null || manager == null || area == null) {
            return;
        }
        offered.clear();
        for (String offer : area.offers) {
            offered.add(offer);
        }
        if (recording() == null) {
            offered.add(RECORD_IT);
        }
        offered.add(MY_OWN_WORDS);

        asking = area;
        choosing = null;
        choosingTitle = null;
        about = link;
        on = new WeakReference<>(where);
        Logger.printDebug(() -> "problem: offering " + area.named + " about " + link);

        s9.g.e(t9.z1.class, manager, t9.z1.C4(offered.toArray(new String[0])));
    }

    /** @return The sheet's own title while ours is up, or null where it is Sync's. */
    @Nullable
    public static String titleWhileOurs() {
        String choosingNow = choosingTitle;
        if (choosing != null && choosingNow != null) {
            return choosingNow;
        }
        return asking == null ? null : "Report a Sync problem";
    }

    // region Any other choice of ours, in the same sheet.

    /** What is done with the row a reader chose. */
    public interface Chosen {
        void on(@Nullable Activity where, String words);
    }

    @Nullable
    private static volatile Chosen choosing;

    @Nullable
    private static volatile String choosingTitle;

    /**
     * Offers a list of our own in Sync's own sheet, the same one the report list is drawn in.
     *
     * <p>Sync's list menus are lists of entries rather than layouts, and the report reasons
     * sheet takes any list of words it is handed, so a choice of ours is drawn by the app exactly
     * as its own are. The heading is answered while ours is up.
     */
    public static void choose(Activity where, String title, String[] words, Chosen then) {
        if (where == null || words == null || words.length == 0 || then == null) {
            return;
        }
        offered.clear();
        for (String word : words) {
            offered.add(word);
        }
        asking = null;
        choosing = then;
        choosingTitle = title;
        on = new WeakReference<>(where);

        FragmentManager manager = managerOf(where);
        if (manager == null) {
            manager = manager();
        }
        if (manager != null) {
            s9.g.e(t9.z1.class, manager, t9.z1.C4(words));
            return;
        }
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(where)
                .setTitle(title)
                .setItems(words, (dialog, which) -> chose(words[which]))
                );
    }

    // endregion

    /** Runs this once the report sheet is no longer in the screen's fragment manager. */
    private static void whenTheSheetHasGone(@Nullable Activity where, Runnable then, int tried) {
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            FragmentManager manager = managerOf(where);
            boolean stillThere = false;
            try {
                stillThere = manager != null
                        && manager.j0(t9.z1.class.getSimpleName()) != null;
            } catch (Throwable ignored) {
                // Cannot tell, so go ahead.
            }
            if (stillThere && tried < SHEET_GOING_TRIES) {
                whenTheSheetHasGone(where, then, tried + 1);
                return;
            }
            then.run();
        }, SHEET_GOING_MS);
    }

    // region What a recording adds to a report.

    /** Said in the report's recording field, then forgotten once the report has opened. */
    @Nullable
    private static volatile String recording;

    private static volatile long recordingAt;

    /** How long a recording waits for its report, so a report abandoned now does not carry it. */
    private static final long RECORDING_WAITS_MS = 10 * 60 * 1000;

    /** The next report opened carries this in its recording field. */
    public static void withRecording(@Nullable String said) {
        recording = said;
        recordingAt = System.currentTimeMillis();
    }

    @Nullable
    private static String recording() {
        if (recording != null
                && System.currentTimeMillis() - recordingAt > RECORDING_WAITS_MS) {
            recording = null;
        }
        return recording;
    }

    // endregion

    /**
     * Called when a row of the sheet is tapped, before Sync handles it.
     *
     * @return Whether this was one of ours, in which case Sync must not go on to treat it as a
     *         reason it is about to send to a subreddit's moderators.
     */
    public static boolean chose(String words) {
        Chosen then = choosing;
        if (then != null && words != null && offered.contains(words)) {
            WeakReference<Activity> heldBy = on;
            choosing = null;
            choosingTitle = null;
            on = null;
            Activity chosenFrom = heldBy == null ? null : heldBy.get();
            // After the sheet has gone rather than while it is going: what is chosen may open
            // another of the same sheet, and Sync's helper silently declines to show one while
            // a sheet under the same tag is still in the manager — which it is for as long as
            // its closing animation runs.
            whenTheSheetHasGone(chosenFrom, () -> then.on(chosenFrom, words), 0);
            return true;
        }
        Area area = asking;
        WeakReference<Activity> held = on;
        Activity where = held == null ? null : held.get();
        if (area == null || words == null || !offered.contains(words)) {
            return false;
        }
        asking = null;
        on = null;
        if (where == null) {
            return true;
        }
        if (MY_OWN_WORDS.equals(words)) {
            inTheirOwnWords(where, area);
        } else if (RECORD_IT.equals(words)) {
            app.morphe.extension.syncforreddit.ui.feedback.record.RecordScreen.open(where);
        } else {
            confirm(where, area, words);
        }
        return true;
    }

    /**
     * A box for anything the list does not cover.
     *
     * <p>Sync's own sheet where there is one to show it with, which is the same panel its
     * <i>Report</i> box uses, so what a reader meets is the app's own and not ours. A plain
     * dialog is kept for the one place there is no sheet to be had: a settings screen, which
     * Sync has never shown a sheet from.
     */
    private static void inTheirOwnWords(Activity where, Area area) {
        // The screen being looked at, not the last one Sync happened to show a sheet from: a
        // remembered manager may belong to an activity that is still alive but behind this one,
        // and a sheet shown on that is a sheet nobody can see.
        FragmentManager manager = managerOf(where);
        if (manager == null) {
            manager = manager();
        }
        if (manager != null) {
            ProblemInput.show(manager, area, about);
            return;
        }
        final EditText typing = new EditText(where);
        typing.setHint("What went wrong?");
        typing.setFilters(new InputFilter[]{new InputFilter.LengthFilter(AT_MOST)});
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(where)
                .setTitle("Report a Sync problem")
                .setView(typing)
                .setPositiveButton("Next", (dialog, which) -> {
                    String said = typing.getText().toString().trim();
                    if (!said.isEmpty()) {
                        confirm(where, area, said);
                    }
                })
                .setNegativeButton("Cancel", null)
                );
    }

    /**
     * What the sheet above answers with, once the reader has typed it.
     *
     * <p>The link is carried back in rather than read from a field, because the sheet may well
     * have outlived the statics: it travels in the sheet's own arguments.
     */
    static void inTheirOwnWords(Activity where, Area area, @Nullable String link, String typed) {
        if (where == null || area == null || typed == null) {
            return;
        }
        String said = typed.trim();
        if (said.isEmpty()) {
            return;
        }
        // Cut to the same length the dialog's own field is limited to, so that neither way in
        // can build a url the other could not.
        if (said.length() > AT_MOST) {
            said = said.substring(0, AT_MOST);
        }
        about = link;
        confirm(where, area, said);
    }

    /**
     * @return The fragment manager of the activity being looked at, or null where it has none.
     *
     *         <p>Found by shape for the same reason as the activity above: the accessor is
     *         androidx's and is renamed with everything else. A public method taking nothing and
     *         answering a {@link FragmentManager} is the support one — the framework's own
     *         accessor answers {@code android.app.FragmentManager}, a different type, so it
     *         cannot be mistaken for it.
     */
    @Nullable
    private static FragmentManager managerOf(@Nullable Activity where) {
        if (where == null) {
            return null;
        }
        for (java.lang.reflect.Method each : where.getClass().getMethods()) {
            if (each.getParameterTypes().length == 0
                    && FragmentManager.class.isAssignableFrom(each.getReturnType())) {
                try {
                    FragmentManager found = (FragmentManager) each.invoke(where);
                    if (found != null) {
                        return found;
                    }
                } catch (Throwable ignored) {
                    // Not that one. Try the next.
                }
            }
        }
        return null;
    }

    /**
     * @return The activity a fragment belongs to, found by shape.
     *
     *         <p>androidx's own accessors are renamed with everything else in the app, so
     *         {@code getActivity} cannot be called by name. What is asked for instead is a
     *         public method taking nothing and answering an {@link Activity} subclass, tried in
     *         turn because some of them throw where the fragment is not attached.
     *
     *         <p>Public because more than one patch now needs it: anything answering a tap on
     *         one of Sync's sheets has to find the window that sheet belongs to, and there is
     *         nothing patch-specific about how.
     */
    @Nullable
    public static Activity activityOf(Object fragment) {
        if (fragment == null) {
            return null;
        }
        for (java.lang.reflect.Method each : fragment.getClass().getMethods()) {
            if (each.getParameterTypes().length == 0
                    && Activity.class.isAssignableFrom(each.getReturnType())) {
                try {
                    Activity found = (Activity) each.invoke(fragment);
                    if (found != null) {
                        return found;
                    }
                } catch (Throwable ignored) {
                    // Not that one, or not attached. Try the next.
                }
            }
        }
        return null;
    }

    /**
     * Says where this is about to go before it goes there.
     *
     * <p>Two reasons this is not skipped. A reader who has never seen GitHub should not meet a
     * sign-in page with no warning, because an issue cannot be posted without an account. And
     * everything that will be sent is named here, so handing over the build is something they
     * agree to rather than something that happens to them.
     */
    private static void confirm(Activity where, Area area, String what) {
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(where)
                .setTitle("Open GitHub?")
                .setMessage(recording() != null
                        ? "This opens a new issue on GitHub, in your browser, with your answer, "
                        + "which build you are on, and the last errors from your recording. "
                        + "Attach the files from Downloads/Sync Up there. Nothing about your "
                        + "account is included.\n\nYou will need a GitHub account to post it."
                        : "This opens a new issue on GitHub, in your browser, with your "
                        + "answer, the link, and which build you are on. Nothing about your "
                        + "account is included.\n\n"
                        + "You will need a GitHub account to post it.")
                .setPositiveButton("Open", (dialog, which) -> open(where, area, what))
                .setNegativeButton("Cancel", null)
                );
    }

    private static void open(Activity where, Area area, String what) {
        try {
            StringBuilder url = new StringBuilder("https://github.com/")
                    .append(REPOSITORY).append("/issues/new?template=").append(TEMPLATE);
            add(url, "title", "bug: " + what.toLowerCase(java.util.Locale.ROOT));
            add(url, "area", area.named);
            add(url, "what", what);
            add(url, "diagnostics", Diagnostics.of(where));
            String recorded = recording();
            recording = null;
            if (recorded != null && !recorded.isEmpty()) {
                add(url, "recording", recorded);
            }
            String link = about;
            if (link != null && !link.isEmpty()) {
                add(url, "link", link);
            }
            final String opening = url.toString();
            Logger.printDebug(() -> "problem: opening an issue, " + opening.length() + " chars");
            inABrowser(where, opening);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not open an issue: " + ex);
        }
    }

    /**
     * Hands the address to a browser rather than to whatever claims the host.
     *
     * <p><b>GitHub's own app must not get this.</b> A template with a {@code body:} is an issue
     * <i>form</i>, and a form is filled in by naming each field in the address — which is a
     * feature of the website. Android hands a {@code github.com} address to the GitHub app where
     * it is installed, and that app's own composer understands the title and nothing else, so
     * every answer, the link, and the build are silently dropped and the reader is left to write
     * the report they had just been saved from writing.
     *
     * <p>Falls back to Sync's own opening, which is where this used to go: a reader with no
     * browser at all is better off with the app and a title than with nothing.
     */
    private static void inABrowser(Context where, String url) {
        String browser = aBrowser(where);
        if (browser != null) {
            try {
                Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                view.addCategory(Intent.CATEGORY_BROWSABLE);
                view.setPackage(browser);
                where.startActivity(view);
                Logger.printDebug(() -> "problem: opened the issue in " + browser);
                return;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "problem: " + browser + " would not take it: " + ex);
            }
        }
        Logger.printInfo(() -> "problem: no browser took the issue, leaving it to the app");
        y7.a.X(where, url);
    }

    /**
     * @return A package that opens an ordinary web address, or null where nothing does.
     *
     *         <p>Asked of a host that <b>can never exist</b>, so nothing has verified an app
     *         link for it and only a browser can answer. {@code .invalid} is reserved precisely
     *         for this and is never resolved, so the question costs no request.
     *
     *         <p>The reader's own choice is preferred, except where that is the system's own
     *         chooser — which is what answers when there are several browsers and no default,
     *         and which would put the GitHub app back on the list.
     */
    @Nullable
    private static String aBrowser(Context where) {
        try {
            Intent anywhere = new Intent(Intent.ACTION_VIEW, Uri.parse("https://sync-up.invalid/"));
            anywhere.addCategory(Intent.CATEGORY_BROWSABLE);

            PackageManager packages = where.getPackageManager();
            ResolveInfo preferred = packages.resolveActivity(anywhere, 0);
            if (preferred != null && preferred.activityInfo != null
                    && !"android".equals(preferred.activityInfo.packageName)) {
                return preferred.activityInfo.packageName;
            }

            for (ResolveInfo each : packages.queryIntentActivities(anywhere, 0)) {
                if (each.activityInfo != null
                        && !"android".equals(each.activityInfo.packageName)) {
                    return each.activityInfo.packageName;
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "problem: could not find a browser: " + ex);
        }
        return null;
    }

    private static void add(StringBuilder url, String field, String value)
            throws UnsupportedEncodingException {
        url.append('&').append(field).append('=').append(URLEncoder.encode(value, "UTF-8"));
    }

    /** @return Every area, so a caller can offer one without knowing the list. */
    public static List<Area> areas() {
        return new ArrayList<>(java.util.Arrays.asList(Area.values()));
    }

    /**
     * @return Whether this address is worth pointing an issue at.
     *
     *         <p><b>Never one on the reader's own server.</b> An issue opened here is public
     *         and permanent, and a mirrored post's address is on an instance the reader runs:
     *         it says what they self-host and, on a home address, where they are. It would also
     *         tell whoever read the issue nothing, since nobody else can open it.
     */
    public static boolean worthLinking(@Nullable String link) {
        return link != null && (link.startsWith("http://") || link.startsWith("https://"))
                && Uri.parse(link).getHost() != null && !Instagram.isOurAddress(link);
    }
}
