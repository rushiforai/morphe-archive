package app.morphe.extension.syncforreddit.mirrored;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.morphe.extension.shared.Logger;

/**
 * Taking away what a mirrored post cannot do, in both of the shapes Sync's menus come in.
 *
 * <p>Sync has two, and they need different handling. The post's overflow is a <b>layout</b> of
 * rows, so a row that cannot work is found by what it says and hidden — nothing is offered that
 * does nothing. Everything else is a <b>selection sheet</b>, where an entry is an object rather
 * than a view: those are answered as they are tapped and the reader is told why, which is the
 * pattern this bundle already uses for the sort of a profile that only exists in an archive.
 *
 * <p>Hiding is the better experience and declining is the safer mechanism, which is exactly why
 * each is used where it fits: a row in a layout can be hidden with no reach into anything Sync
 * owns, while removing an entry from a sheet means reaching into the list it built.
 *
 * @noinspection unused
 */
public final class MirroredMenus {
    /**
     * What each row or entry of Sync's is asking to do, by what it says.
     *
     * <p><b>Tagging and painting an author are not here, and were.</b> They read like things
     * stored against a Reddit account and are not: both are kept in the per-account settings
     * under the name as written, so they work on any name at all. Measured on a device — a
     * mirrored author painted from the profile's own chip is drawn painted on the post — which
     * is also why they could not stay hidden here while that chip offered them.
     */
    private static final String[][] MEANS = {
            {"Save", Mirrored.Ability.SAVE.name()},
            {"Unsave", Mirrored.Ability.SAVE.name()},
            {"Hide", Mirrored.Ability.HIDE.name()},
            {"Unhide", Mirrored.Ability.HIDE.name()},
            {"Report", Mirrored.Ability.REPORT.name()},
            {"Reply", Mirrored.Ability.REPLY.name()},
            {"Add to multi", Mirrored.Ability.COLLECT_THE_FEED.name()},
            {"Watch", Mirrored.Ability.REPLY.name()},
            {"Unwatch", Mirrored.Ability.REPLY.name()},
            // Both ask Reddit about a domain or a name it has never had. Their words carry
            // what they are about, so they are read after that has been taken off: the row
            // says `Explore domain (x)` and `Filter…`.
            {"Explore domain", Mirrored.Ability.SEARCH_REDDIT.name()},
            {"Filter", Mirrored.Ability.SEARCH_REDDIT.name()},
    };

    /**
     * The field the post menu keeps its feed row in.
     *
     * <p>That row is the one whose words are written in code — `"/r/" + post.V0()` — so it has
     * none to read at the moment this runs, where every other row's come from the layout.
     * ButterKnife's field names survive the minifier, so the row is named instead.
     */
    private static final String A_FEED_FIELD = "mSubreddit";

    /**
     * The rows whose words are written in code, so there is nothing to read at the moment the
     * sheet is bound — which is the only moment a row can be taken out without the sheet
     * having to be corrected afterwards.
     *
     * <p>Measured: `mSubreddit`, `mProfile` and `mExplore` all answer `null` when the rows are
     * bound, while every other row already carries its words from the layout. The feed and
     * *Explore domain* are hidden on a mirror, so they are named here; the author's row stays
     * and is only reworded, which costs no height and can wait for the frame after.
     */
    private static final String[] WRITTEN_IN_CODE_AND_HIDDEN = {"mSubreddit", "mExplore"};

    /** The one entry of the profile's own sheet a mirrored account cannot answer. */
    private static final String THE_COMMENTS = "Comments";

    /** A row naming the feed, which on a mirror is the account and so says nothing new. */
    private static final String A_FEED_ROW = "/r/@";

    /** A row naming the account, which keeps its place and loses Reddit's prefix. */
    private static final String AN_ACCOUNT_ROW = "/u/";

    /** Material's own id for the sheet inside the dialog, which it declares itself. */
    private static final String THE_SHEET = "design_bottom_sheet";

    /** How long to go on correcting where the sheet sits before giving up on it. */
    private static final long A_MOMENT = 2000L;

    private MirroredMenus() {}

    /**
     * Called as one of Sync's selection sheets answers a tap, before Sync acts on it.
     *
     * @param sheet  The sheet, which holds the thing it is about.
     * @param chosen What the tapped entry reads.
     * @return Whether this bundle has answered it, in which case Sync must do nothing more.
     */
    public static boolean declines(Object sheet, @Nullable String chosen) {
        try {
            Mirrored.Ability ability = meant(chosen);
            if (ability == null) {
                return false;
            }
            String id = idIn(sheet);
            String why = Mirrored.whyNot(id, ability);
            if (why == null) {
                return false;
            }
            Logger.printInfo(() -> "mirrored: declined " + chosen + " on " + id);
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(why));
            return true;
        } catch (Throwable ex) {
            // Leaving the tap to Sync is a far better outcome than a sheet that throws.
            Logger.printInfo(() -> "mirrored: could not answer a menu: " + ex);
            return false;
        }
    }

    /**
     * Called where the sheet that chooses which part of a profile to show answers a tap.
     *
     * <p><b>A mirrored account has no comments of its own.</b> Sync offers Overview, Comments
     * and Submitted; the instance answers the first two of those with the account's posts and
     * knows nothing about comments it has left elsewhere, so <i>Comments</i> was answered with
     * `Error loading page: 404` and a <i>Retry</i> that could never work. Measured on a device,
     * along with <i>Submitted</i>, which draws the posts and is left alone.
     *
     * <p>Declined rather than taken out of the sheet, because that is what a sheet allows:
     * removing an entry means reaching into the list Sync built, where answering a tap does
     * not.
     *
     * @return Whether this bundle has answered it, in which case Sync must do nothing more.
     */
    public static boolean declinesSection(Object sheet, @Nullable String chosen) {
        try {
            if (chosen == null || !THE_COMMENTS.equalsIgnoreCase(chosen.trim())) {
                return false;
            }
            if (!aboutAMirror(sheet)) {
                return false;
            }
            Logger.printInfo(() -> "mirrored: refused the comments of a mirrored account");
            gb.p.d("A mirrored account has no comments of its own to show");
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not answer the section: " + ex);
            return false;
        }
    }

    /**
     * @return Whether the profile a sheet was shown about is a mirrored account.
     *
     *         <p>Read off the sheet itself. Every one of Sync's sheets is shown with a string
     *         and keeps it in a field of its own, reachable through `Y3()` — which for a
     *         profile's sheet is the feed, as `user###Overview###&lt;name&gt;###null`. Steadier
     *         than asking which profile was drawn last, since that is a note about the screen
     *         rather than about this sheet, and steadier than reading the arguments, which this
     *         sheet does not keep the feed in.
     */
    private static boolean aboutAMirror(Object sheet) {
        try {
            if (sheet instanceof s9.f) {
                String[] parts = String.valueOf(((s9.f) sheet).Y3()).split("###");
                if (parts.length >= 3 && Mirrored.handleIn(parts[2]) != null) {
                    return true;
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read what the sheet is about: " + ex);
        }
        return MirroredProfiles.isMirrored();
    }

    /**
     * Called where a sheet that changes the order of the comments answers a tap.
     *
     * <p>Every entry is refused rather than matched against anything: the order is not a choice
     * on a mirror. Instagram answers with one order and the instance has no parameter to ask it
     * for another, so a reader who picks Top would be shown exactly what they were already
     * looking at — which reads as the app ignoring them.
     *
     * @return Whether this bundle has answered it, in which case Sync must do nothing more.
     */
    public static boolean declinesSort(Object sheet, @Nullable String chosen) {
        try {
            String id = idIn(sheet);
            String why = Mirrored.whyNot(id, Mirrored.Ability.SORT);
            if (why == null) {
                return false;
            }
            Logger.printInfo(() -> "mirrored: refused the order " + chosen + " on " + id);
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(why));
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not answer the order: " + ex);
            return false;
        }
    }

    /**
     * Called as the post's overflow menu binds its rows, before anything has been measured.
     *
     * <p><b>A row hidden after the sheet has been measured leaves it floating and then
     * snapping.</b> Material settles the sheet to the height it had when the slide-in began, so
     * taking five rows out a frame later opened the menu tall and corrected it a moment after —
     * which is what a reader sees as a jump. Doing it here instead means the first measure is
     * already right and there is nothing to correct.
     *
     * <p>It can be done here because <b>every word this matches on is in the layout</b>:
     * `rowTitle` carries Save, Hide, Report, Watch, Add to multi and the rest, so they are
     * there from the moment the view is inflated. The two rows written in code — the feed and
     * the author — have no words yet, and the feed row is reached by its field name instead.
     *
     * <p>The rows are read off the fragment's own fields rather than by walking the view,
     * because the view handed to the method is reused as a scratch local two instructions in.
     */
    public static void settleRows(Object sheet) {
        try {
            String id = idIn(sheet);
            if (!Mirrored.is(id)) {
                return;
            }
            int taken = 0;
            View first = null;
            for (Field each : sheet.getClass().getDeclaredFields()) {
                if (!View.class.isAssignableFrom(each.getType())) {
                    continue;
                }
                each.setAccessible(true);
                Object held = each.get(sheet);
                if (!(held instanceof View)) {
                    continue;
                }
                View row = (View) held;

                // The feed, which on a mirror is the account and so says nothing the row above
                // it has not said already, and *Explore domain*, which asks Reddit about a
                // host it has never had. Both are named rather than read, because neither has
                // its words yet.
                boolean written = false;
                for (String named : WRITTEN_IN_CODE_AND_HIDDEN) {
                    if (named.equals(each.getName())) {
                        written = true;
                        break;
                    }
                }
                if (written) {
                    row.setVisibility(View.GONE);
                    taken++;
                    continue;
                }
                if (first == null) {
                    first = row;
                }
                Mirrored.Ability ability = meant(saidBy(row));
                if (ability != null && !Mirrored.may(id, ability)) {
                    row.setVisibility(View.GONE);
                    taken++;
                }
            }
            // **And the rows that are not fields.** *Filter…* is one, and it was being taken
            // out by the pass a frame later — which is after Material has measured the sheet
            // and settled where it will slide to, so the menu opened tall and corrected itself
            // a moment after. That correction is what a reader sees as a jump. Walking here
            // costs nothing and leaves the first measure already right.
            if (first != null && first.getParent() instanceof ViewGroup) {
                taken += hide((ViewGroup) first.getParent(), id);
            }
            int hidden = taken;
            Logger.printDebug(() -> "mirrored: took " + hidden + " rows out before it was drawn");
        } catch (Throwable ex) {
            // A menu missing nothing is far better than a menu that will not open.
            Logger.printInfo(() -> "mirrored: could not settle the rows: " + ex);
        }
    }

    /**
     * Called where the post's overflow menu has finished building its rows.
     *
     * <p>A layout, so the rows are views: each is found by what it says and hidden where it
     * cannot work. Hidden rather than declined because it can be — there is nothing of Sync's
     * to reach into, only a view to stop drawing.
     */
    public static void settle(Object sheet, View root) {
        try {
            String id = idIn(sheet);
            if (!Mirrored.is(id) || !(root instanceof ViewGroup)) {
                return;
            }
            // **Deferred by a frame.** The call sits at the top of the method, where `p1` is
            // still the view that was handed in — it is reused as a scratch local two
            // instructions later — but the rows have not been given their words yet at that
            // point, so a walk looking at what they say finds nothing to say anything about.
            root.post(() -> {
                try {
                    int taken = hide((ViewGroup) root, id);
                    Logger.printDebug(() ->
                            "mirrored: took " + taken + " rows out of the post menu");
                    if (taken > 0) {
                        resettle(root);
                    }
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "mirrored: could not tidy the rows: " + ex);
                }
            });
        } catch (Throwable ex) {
            // A menu missing nothing is far better than a menu that will not open.
            Logger.printInfo(() -> "mirrored: could not tidy the post menu: " + ex);
        }
    }

    /**
     * @return How many rows were hidden. Walks the tree looking at what each row says, since
     *         the ids of Sync's own rows are not what they read like — the one saying
     *         <i>Report</i> is called `more_profile`.
     */
    private static int hide(ViewGroup within, String id) {
        int taken = 0;
        for (int each = 0; each < within.getChildCount(); each++) {
            View child = within.getChildAt(each);

            // **A container holding more than one row is not itself a row.** `saidBy` answers
            // with the first words found anywhere inside, so a container is read as whatever
            // its first row says: the thread's own sheet is a grid of twelve actions whose
            // first cell says `Reply`, and the whole grid was hidden on a mirror because of
            // it, leaving a sheet with a heading and nothing underneath. Counting the words
            // inside says which it is, and a row carrying one title is unaffected.
            if (child instanceof ViewGroup && textsIn(child) > 1) {
                taken += hide((ViewGroup) child, id);
                continue;
            }

            String says = saidBy(child);

            // **Nothing of Reddit's own naming may show.** A mirrored account is named with an
            // `@` so that it can never be mistaken for a subreddit, which is right underneath
            // and wrong on the screen: a row reading `/r/@natgeo` says plainly that this is a
            // mirror wearing Reddit's clothes. The feed and the account are the same thing on
            // Instagram, so the feed's row goes and the account's keeps its own name.
            if (says != null && says.startsWith(A_FEED_ROW)) {
                taken += takeOut(child);
                continue;
            }
            if (says != null && says.startsWith(AN_ACCOUNT_ROW)) {
                rename(child, says.substring(AN_ACCOUNT_ROW.length()));
                continue;
            }

            Mirrored.Ability ability = meant(says);
            if (ability != null && !Mirrored.may(id, ability)) {
                taken += takeOut(child);
                continue;
            }
        }
        return taken;
    }

    /**
     * @return 1 where this row was still showing, and nought where it was already out.
     *
     *         <p>What the count is <b>for</b> is deciding whether the sheet has to be settled
     *         again, so counting a row that was already hidden asks for a correction that
     *         nothing needs — and that correction is the jump this is trying to avoid.
     */
    private static int takeOut(View row) {
        if (row.getVisibility() == View.GONE || row.getParent() == null) {
            return 0;
        }
        // **A cell of a grid leaves a hole where a row leaves nothing.** The thread's own
        // *Comment actions* is a grid of twelve, and hiding the first of them — the reply,
        // which a mirror cannot carry — left the grid starting with a gap: reported as an
        // action missing from the beginning. A row in a list closes up behind itself, so only
        // a cell is taken out of the tree instead, and the grid reflows. These sheets are
        // built afresh each time they are opened, so nothing has to be put back.
        if (isACell(row)) {
            ((ViewGroup) row.getParent()).removeView(row);
            return 1;
        }
        row.setVisibility(View.GONE);
        return 1;
    }

    /**
     * @return Whether this is one cell of a grid rather than one row of a list, read from the
     *         shape of its parent: a grid lays its children out side by side, a list does not.
     */
    private static boolean isACell(View row) {
        try {
            ViewGroup within = (ViewGroup) row.getParent();
            if (within == null || within.getChildCount() < 2) {
                return false;
            }
            if (within instanceof android.widget.GridLayout) {
                return true;
            }
            // A list's rows are each as wide as the list; a grid's are not.
            int wide = within.getWidth();
            return wide > 0 && row.getWidth() > 0 && row.getWidth() * 2 < wide;
        } catch (Throwable ex) {
            return false;
        }
    }

    /** @return How many views inside this one have words of their own, counting no further. */
    private static int textsIn(View view) {
        if (view instanceof TextView) {
            CharSequence said = ((TextView) view).getText();
            return said == null || said.toString().trim().isEmpty() ? 0 : 1;
        }
        if (!(view instanceof ViewGroup)) {
            return 0;
        }
        ViewGroup group = (ViewGroup) view;
        int found = 0;
        for (int each = 0; each < group.getChildCount(); each++) {
            found += textsIn(group.getChildAt(each));
            if (found > 1) {
                return found;
            }
        }
        return found;
    }

    /**
     * Puts the sheet back against the edge it belongs to, once rows have been taken out of it.
     *
     * <p><b>Hiding a row after the sheet has been measured leaves it floating.</b> Material
     * offsets the sheet to `parentHeight - childHeight`, and the slide-in animates towards the
     * figure worked out when it began, so a row hidden a frame later shortens the content from
     * the bottom while that top offset stays: measured as a `Post options` sheet ending 630px
     * short of the bottom of the screen, with the comments showing through underneath. Asking
     * for a layout at that moment does not help, because the sheet is still settling and
     * Material keeps the position it is animating towards.
     *
     * <p>So the correction is asked for on each frame until the sheet is against an edge again,
     * or until a couple of seconds have gone by. Asking while it is still sliding in costs
     * nothing, and the frame it arrives on is the first where the figure is wrong and a layout
     * is listened to.
     */
    private static void resettle(View root) {
        final View sheet = sheetOf(root);
        if (sheet == null || !(sheet.getParent() instanceof ViewGroup)) {
            return;
        }
        final ViewGroup within = (ViewGroup) sheet.getParent();
        final long until = System.currentTimeMillis() + A_MOMENT;
        final ViewTreeObserver.OnPreDrawListener[] watching =
                new ViewTreeObserver.OnPreDrawListener[1];
        watching[0] = () -> {
            try {
                // Against the top is what a menu opened from the toolbar becomes, and against
                // the bottom is every other one. While it is still sliding in, its bottom is
                // past the bottom of the screen, which is neither.
                boolean settled = sheet.getTop() <= 0
                        || sheet.getBottom() == within.getHeight();
                if (settled || System.currentTimeMillis() > until) {
                    stopWatching(sheet, watching[0]);
                    return true;
                }
                sheet.requestLayout();
            } catch (Throwable ex) {
                stopWatching(sheet, watching[0]);
                Logger.printInfo(() -> "mirrored: could not settle the sheet: " + ex);
            }
            return true;
        };
        sheet.getViewTreeObserver().addOnPreDrawListener(watching[0]);
    }

    private static void stopWatching(View sheet, ViewTreeObserver.OnPreDrawListener watching) {
        try {
            ViewTreeObserver watcher = sheet.getViewTreeObserver();
            if (watcher.isAlive()) {
                watcher.removeOnPreDrawListener(watching);
            }
        } catch (Throwable ignored) {
            // Gone already, which is the outcome either way.
        }
    }

    /**
     * @return The sheet itself, which is the view Material offsets rather than the one the rows
     *         were handed in. Found by Material's own id, which the app declares because it
     *         inflates Material's layout, and by walking up to the coordinator's own child
     *         where that id is not there to be found.
     */
    @Nullable
    private static View sheetOf(View root) {
        try {
            int id = root.getResources().getIdentifier(
                    THE_SHEET, "id", root.getContext().getPackageName());
            if (id != 0) {
                View found = root.getRootView().findViewById(id);
                if (found != null) {
                    return found;
                }
            }
        } catch (Throwable ignored) {
            // Walk for it instead.
        }
        View below = root;
        ViewParent above = root.getParent();
        while (above instanceof ViewGroup) {
            if (above.getClass().getName().endsWith("CoordinatorLayout")) {
                return below;
            }
            below = (View) above;
            above = above.getParent();
        }
        return null;
    }

    /** Writes a row's words again, where what it said gave away how this is put together. */
    private static void rename(View row, String said) {
        if (row instanceof TextView) {
            ((TextView) row).setText(said);
            return;
        }
        if (!(row instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) row;
        for (int each = 0; each < group.getChildCount(); each++) {
            View child = group.getChildAt(each);
            if (child instanceof TextView) {
                CharSequence words = ((TextView) child).getText();
                if (words != null && words.length() > 0) {
                    ((TextView) child).setText(said);
                    return;
                }
            }
            rename(child, said);
        }
    }

    /** @return What a row reads, taken from the first words inside it. */
    @Nullable
    private static String saidBy(View row) {
        if (row instanceof TextView) {
            CharSequence said = ((TextView) row).getText();
            return said == null ? null : said.toString().trim();
        }
        if (!(row instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) row;
        for (int each = 0; each < group.getChildCount(); each++) {
            String said = saidBy(group.getChildAt(each));
            if (said != null && !said.isEmpty()) {
                return said;
            }
        }
        return null;
    }

    @Nullable
    private static Mirrored.Ability meant(@Nullable String said) {
        if (said == null || said.isEmpty()) {
            return null;
        }
        String words = plainly(said);
        for (String[] each : MEANS) {
            if (words.equalsIgnoreCase(each[0])) {
                return Mirrored.Ability.valueOf(each[1]);
            }
        }
        return null;
    }

    /**
     * @return A row's words with what varies taken off, so that one entry in the table above
     *         answers for every shape of it.
     *
     *         <p>Only a trailing `…` and a trailing parenthesis go, both of which Sync uses for
     *         exactly this: `Filter…` is the row and `(x)` is the domain the post came from. A
     *         loose match would be the alternative and would be worse — `Filter` is a word that
     *         could begin a row this knows nothing about, and hiding one of those would take
     *         away something that works.
     */
    private static String plainly(String said) {
        String words = said.trim();
        int bracket = words.indexOf('(');
        if (bracket > 0) {
            words = words.substring(0, bracket).trim();
        }
        while (words.endsWith("…") || words.endsWith(".")) {
            words = words.substring(0, words.length() - 1).trim();
        }
        return words;
    }

    /**
     * @return The id of the thing a sheet is about, read off the model it holds by that model's
     *         type. The field's name is the minifier's and changes with every build of the app,
     *         while its type does not.
     */
    @Nullable
    private static String idIn(Object sheet) throws Exception {
        for (Field each : sheet.getClass().getDeclaredFields()) {
            if (!xa.d.class.isAssignableFrom(each.getType())) {
                continue;
            }
            each.setAccessible(true);
            xa.d about = (xa.d) each.get(sheet);
            if (about != null) {
                return about.U();
            }
        }
        // **Not every sheet holds one.** The sheet that orders a thread's comments is built
        // from a post rather than keeping it: `C4` puts it into the arguments as a
        // `Serializable` under `Post` and keeps no field at all, so a scan of the fields finds
        // nothing and a tap went through unanswered.
        return inArguments(sheet);
    }

    /**
     * @return The id of the post a sheet was shown about, read out of its own arguments.
     *
     *         <p>The bundle is reached by shape — a public method taking nothing and answering
     *         one — since androidx's accessor for it is renamed with everything else. What is
     *         looked for inside is anything that is a post, rather than the key by name, so a
     *         sheet that stores it under some other word is still answered.
     */
    @Nullable
    private static String inArguments(Object sheet) {
        for (Method each : sheet.getClass().getMethods()) {
            if (each.getParameterTypes().length != 0
                    || !Bundle.class.isAssignableFrom(each.getReturnType())) {
                continue;
            }
            try {
                Bundle arguments = (Bundle) each.invoke(sheet);
                if (arguments == null) {
                    continue;
                }
                for (String key : arguments.keySet()) {
                    Object held = arguments.get(key);
                    if (held instanceof xa.d) {
                        return ((xa.d) held).U();
                    }
                }
            } catch (Throwable ignored) {
                // Not that one, or not attached. Try the next.
            }
        }
        return null;
    }
}
