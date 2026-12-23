package app.morphe.extension.syncforreddit.ui.profile;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.Nullable;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.ui.feedback.Problems;

/**
 * The chip that asks the archive for what a profile is not showing.
 *
 * <p>Reddit lets an author keep a post off their own profile while leaving it readable at its
 * link, so a profile can be missing its most recent post with nothing to say so. Project Arctic
 * Shift recorded it, and {@code ArchivedProfilePatch} will merge it back in — but only when
 * asked. Nothing here reaches the network: this marks the author, and the request that follows
 * is what the interceptor acts on.
 *
 * <p><b>Asked rather than always.</b> The archive is a free service, and a profile that is
 * perfectly complete is the ordinary case, so fetching on every profile opened would be a
 * request per reader per profile for nothing. The chip is the whole of the opting in.
 *
 * @noinspection unused
 */
public final class HiddenPosts {
    /** What the chip says before it has been tapped. */
    private static final String OFFER = "Show hidden posts";

    /** And once the archive is being merged in. */
    private static final String SHOWING = "Hidden posts shown";

    /**
     * Said once, where the reader moves off New having asked. The archive can only be read
     * newest first, so there is nothing to merge into a listing ordered any other way.
     */
    private static final String ONLY_NEW = "Hidden posts are only shown when sorted by New";

    /**
     * Said where the archive would not answer. These are free services and being briefly down
     * is ordinary rather than exceptional, so the asking is undone as well: the chip must not
     * go on claiming that something is shown when nothing was put back, and tapping it again
     * is then a retry.
     */
    private static final String UNREACHABLE = "The archive could not be reached";

    /**
     * Said where a profile Reddit will not list at all is asked for in an order the archive
     * cannot be read in. The sort is left as it was: changing it would empty the screen.
     */
    private static final String ARCHIVE_IS_NEWEST_FIRST =
            "This profile is only in the archive, which can only be read newest first";

    /** What the sort sheet calls the one order that works. Compared against, never written. */
    private static final String SAYS_NEW = "New";

    /** Sync's own name for the only sort this works with. An unset sort is this one. */
    private static final String NEW = "new";

    /** Bounded: a reader works through a handful of profiles, not thousands. */
    private static final int ASKED_HELD = 64;

    private static final Set<String> asked =
            Collections.synchronizedSet(new LinkedHashSet<String>());

    /**
     * What each chip group on the screen is about, so that a sort changing later can be matched
     * to the profile it belongs to. Held weakly and keyed by the group, because two windows can
     * be showing two profiles at once — a subreddit opened over a feed leaves the one underneath
     * drawing.
     */
    private static final Map<View, String> aboutWhom = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Said at most once a profile, so a reader changing sort repeatedly is not nagged. */
    private static final Set<String> told =
            Collections.synchronizedSet(new LinkedHashSet<String>());

    /**
     * Which window is showing which profile, so a sheet put up over one can be matched to it.
     *
     * <p>A sheet knows nothing about the feed it was opened from, and the arguments it is built
     * with are keyed by names the minifier chose. The window is the thing both ends can see.
     */
    private static final Map<Object, String> aboutWhomInWindow = new WeakHashMap<>();

    /**
     * Profiles Reddit will not list at all, which the interceptor reports as it stands in for
     * one. Everything such a profile shows came out of the archive, and the archive can only be
     * read newest first — so there is no listing underneath to fall back on, and a sort it
     * cannot be read in has to be refused rather than answered with a lie.
     */
    private static final Set<String> archiveOnly =
            Collections.synchronizedSet(new LinkedHashSet<String>());

    private HiddenPosts() {}

    /** Overridden by the patch, as the interceptor's own flag is. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * @return Whether the reader has asked for this author's hidden posts, which is what the
     *         interceptor reads before it merges anything in.
     */
    public static boolean askedAbout(@Nullable String author) {
        String named = normalise(author);
        return named != null && asked.contains(named);
    }

    /**
     * Called as the interceptor stands in for a profile Reddit will not list, so that a sort
     * the archive cannot be read in can be refused rather than answered with an empty screen.
     *
     * <p>Says so as well where the listing being served is not the order that was asked for.
     * The sheet refuses what it can, but it can only refuse a profile this process has already
     * seen served — and Sync shows a cached profile without asking for it again, so after a
     * restart the first thing to know is this answer itself. Saying it here covers exactly the
     * moment the mislabelling would otherwise happen.
     *
     * @param sort What the listing was asked for, which the archive can only answer for one of.
     */
    public static void onlyInTheArchive(@Nullable String author, @Nullable String sort) {
        String named = normalise(author);
        if (named == null) {
            return;
        }
        archiveOnly.add(named);

        if (!isNewest(sort) && told.add(named + "/" + sort)) {
            Utils.runOnMainThread(() -> gb.p.d(ARCHIVE_IS_NEWEST_FIRST));
        }
    }

    /**
     * Called as one of Sync's sort sheets answers a tap, before Sync acts on it.
     *
     * @param sheet  The sheet, which is a fragment and so knows its own window.
     * @param chosen What the tapped row reads, which is what the sheet has to go on.
     * @return Whether this bundle has answered it, in which case Sync must do nothing more.
     *         True only for a profile that exists nowhere but the archive, and only for an
     *         order the archive cannot be read in. Reddit's own Top over a profile it is
     *         listing perfectly well is left alone: the chip says what happened instead.
     */
    public static boolean refuse(Object sheet, @Nullable String chosen) {
        try {
            if (!isPatchIncluded() || chosen == null || chosen.equalsIgnoreCase(SAYS_NEW)) {
                return false;
            }

            // The sheet carries what it is about in its own arguments, under a key the
            // minifier left alone, which is better than anything inferred: it is right even
            // where the chip row was never dressed. The window is the fallback.
            String access = accessIn(sheet);
            if (access == null) {
                Activity where = Problems.activityOf(sheet);
                if (where == null) {
                    return false;
                }
                synchronized (aboutWhomInWindow) {
                    access = aboutWhomInWindow.get(where);
                }
            }

            String author = authorOf(access);
            if (author == null || !archiveOnly.contains(normalise(author))) {
                return false;
            }

            Logger.printInfo(() -> "hidden: refused " + chosen + " on " + author
                    + ", whose profile is only in the archive");
            gb.p.d(ARCHIVE_IS_NEWEST_FIRST);
            return true;
        } catch (Throwable ex) {
            // Leaving the sort to Sync is a far better outcome than a sheet that throws.
            Logger.printInfo(() -> "hidden: could not answer the sort: " + ex);
            return false;
        }
    }

    /**
     * @return What the sheet was shown about, read off its own arguments.
     *
     *         <p>The sheet is built with a bundle holding {@code subreddit}, {@code access} and
     *         {@code sort} — keys the minifier left alone, being strings rather than names.
     *         <b>Sync's own names for them are scrambled, and believing them cost a round.</b>
     *         Read off {@code o2.C4} rather than inferred: the feed goes in under
     *         {@code subreddit}, the sort under {@code access}, and the span the sort covers
     *         under {@code sort}. Asking for {@code access} answered {@code New}.
     *
     *         <p>Reaching the bundle is the renamed part: a fragment's accessor for it is
     *         shrunk with everything else, so what is asked for is a public method taking
     *         nothing and answering a {@link Bundle}.
     */
    @Nullable
    private static String accessIn(Object sheet) {
        for (Method each : sheet.getClass().getMethods()) {
            if (each.getParameterTypes().length != 0
                    || !Bundle.class.isAssignableFrom(each.getReturnType())) {
                continue;
            }
            try {
                Bundle arguments = (Bundle) each.invoke(sheet);
                String feed = arguments == null ? null : arguments.getString("subreddit");
                // Only a profile's, since the same sheet serves subreddits and search.
                if (feed != null && authorOf(feed) != null) {
                    return feed;
                }
            } catch (Throwable ignored) {
                // Not that one, or not attached. Try the next.
            }
        }
        return null;
    }

    /**
     * Called where the archive would not answer, so that nothing goes on claiming otherwise.
     *
     * <p>The asking is forgotten rather than merely reported: the chip reads its state off the
     * same answer {@link #askedAbout} gives, so leaving it set would leave the row saying
     * hidden posts are shown over a listing holding none of them.
     */
    public static void couldNotReach(@Nullable String author) {
        String named = normalise(author);
        if (named == null) {
            return;
        }
        asked.remove(named);
        Utils.runOnMainThread(() -> gb.p.d(UNREACHABLE));
    }

    /**
     * Called as a profile's chip row is dressed, which happens when the profile is opened and
     * again whenever what it is showing changes.
     *
     * @param group  The chip row itself, which holds the chip the patch added to its layout.
     * @param access Sync's own description of the feed, as {@code user###Overview###name###…}.
     * @param sort   What the listing is ordered by, or nothing where it is the default.
     */
    public static void wire(View group, String access, @Nullable String sort) {
        // A profile that draws without the chip is a far better outcome than one that does not
        // draw at all.
        try {
            if (!isPatchIncluded() || !(group instanceof ViewGroup)) {
                return;
            }

            String author = authorOf(access);
            if (author == null) {
                return;
            }

            synchronized (aboutWhom) {
                aboutWhom.put(group, access);
            }
            Activity window = activityOf(group);
            if (window != null) {
                synchronized (aboutWhomInWindow) {
                    aboutWhomInWindow.put(window, access);
                }
            }

            CheckBox chip = chipIn((ViewGroup) group);
            if (chip == null) {
                return;
            }

            // **Not on a profile that is not Reddit's.** A mirrored account is named with an
            // `@`, and there is no hidden half of it to fetch: the archive knows nothing about
            // Instagram. Offering it there is offering something that cannot answer.
            if (author.startsWith("@")) {
                chip.setVisibility(View.GONE);
                return;
            }

            chip.setOnClickListener(tapped -> ask(tapped, author));
            say(chip, author, sort);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "hidden: could not offer the chip: " + ex);
        }
    }

    /**
     * Called wherever a chip row writes its sort, which is every change of sort on every feed.
     * A row this has never been told about is not a profile's and is left alone.
     */
    public static void sorted(View group, @Nullable String sort) {
        try {
            if (!isPatchIncluded() || !(group instanceof ViewGroup)) {
                return;
            }

            String access;
            synchronized (aboutWhom) {
                access = aboutWhom.get(group);
            }
            if (access == null) {
                return;
            }

            String author = authorOf(access);
            CheckBox chip = chipIn((ViewGroup) group);
            if (author == null || chip == null) {
                return;
            }

            say(chip, author, sort);

            // Rather than quietly dropping what the archive gave, the chip goes back to
            // offering and the reason is said once. Reddit's own Top and Hot are perfectly
            // good listings, so the sort itself is left alone.
            if (asked.contains(normalise(author)) && !isNewest(sort) && told.add(author)) {
                Utils.runOnMainThread(() -> gb.p.d(ONLY_NEW));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "hidden: could not follow the sort: " + ex);
        }
    }

    /** What the chip reads, which is the whole of the indication that anything is merged in. */
    private static void say(CheckBox chip, String author, @Nullable String sort) {
        boolean showing = asked.contains(normalise(author)) && isNewest(sort);
        chip.setText(showing ? SHOWING : OFFER);
    }

    private static void ask(View chip, String author) {
        try {
            String named = normalise(author);
            if (named == null) {
                return;
            }

            synchronized (asked) {
                asked.add(named);
                while (asked.size() > ASKED_HELD) {
                    asked.remove(asked.iterator().next());
                }
            }
            Logger.printInfo(() -> "hidden: asked for what " + author + " is not showing");

            if (chip instanceof CheckBox) {
                ((CheckBox) chip).setText(SHOWING);
            }
            refresh(chip);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "hidden: could not ask: " + ex);
        }
    }

    /**
     * Fetches the listing again, so that the interceptor sees a fresh request and merges.
     *
     * <p>The feed is wrapped in a {@code SwipeRefreshLayout}, and what a pull does is call the
     * listener it holds. That listener is the posts fragment itself, whose accessors are all
     * renamed, so it is found by the field's <em>type</em> rather than by any name. Refreshing
     * takes the list back to the top, which for a deliberate tap is the right way round.
     */
    private static void refresh(View from) {
        View root = rootOf(from);
        if (root == null) {
            Logger.printInfo(() -> "hidden: nothing on the screen to refresh");
            return;
        }

        SwipeRefreshLayout.j listener = refreshListenerIn(root);
        if (listener == null) {
            Logger.printInfo(() -> "hidden: the feed has nothing to refresh it with, under "
                    + root.getClass().getName());
            return;
        }

        Logger.printDebug(() -> "hidden: refreshing the feed");
        listener.i0();
    }

    @Nullable
    private static SwipeRefreshLayout.j refreshListenerIn(View view) {
        if (view instanceof SwipeRefreshLayout) {
            // Up the hierarchy, not merely the class in hand: Sync wraps its feed in a subclass
            // of its own, and a subclass declares none of what it inherits. Looking only at the
            // exact class found the layout and then nothing on it.
            for (Class<?> level = view.getClass();
                 level != null && View.class.isAssignableFrom(level);
                 level = level.getSuperclass()) {
                for (Field each : level.getDeclaredFields()) {
                    if (!SwipeRefreshLayout.j.class.isAssignableFrom(each.getType())) {
                        continue;
                    }
                    try {
                        each.setAccessible(true);
                        Object held = each.get(view);
                        if (held instanceof SwipeRefreshLayout.j) {
                            return (SwipeRefreshLayout.j) held;
                        }
                    } catch (Throwable ex) {
                        Logger.printInfo(() -> "hidden: could not read the listener: " + ex);
                    }
                }
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int each = 0; each < group.getChildCount(); each++) {
                SwipeRefreshLayout.j found = refreshListenerIn(group.getChildAt(each));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private static CheckBox chipIn(ViewGroup group) {
        int id = ResourceUtils.getIdentifier(ResourceType.ID, "sync_up_pull_hidden");
        if (id == 0) {
            Logger.printInfo(() -> "hidden: the chip is not in this build");
            return null;
        }
        View chip = group.findViewById(id);
        return chip instanceof CheckBox ? (CheckBox) chip : null;
    }

    /**
     * @return The window's own content, so the feed is looked for beside the toolbar the chip
     *         sits in rather than inside it. Taken from the view's activity, since a subreddit
     *         opened over a feed leaves two windows drawing at once and only this one is meant.
     */
    @Nullable
    private static View rootOf(View view) {
        Activity window = activityOf(view);
        return window == null ? null : window.findViewById(android.R.id.content);
    }

    /**
     * @return The activity a view belongs to. A view is given the activity to build itself
     *         from, sometimes wrapped in a theme, so it is unwrapped rather than cast.
     */
    @Nullable
    private static Activity activityOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * @return The author a profile is about, or null where this is not a profile at all. Sync
     *         writes the feed as parts joined by {@code ###}, the third of which is the name.
     */
    @Nullable
    private static String authorOf(@Nullable String access) {
        if (access == null) {
            return null;
        }
        String[] parts = access.split("###");
        if (parts.length < 3 || !parts[0].equalsIgnoreCase("user")) {
            return null;
        }
        return parts[2].isEmpty() ? null : parts[2];
    }

    /** An unset sort is the newest, which is what a profile opens on. */
    private static boolean isNewest(@Nullable String sort) {
        return sort == null || sort.isEmpty() || sort.equalsIgnoreCase(NEW);
    }

    @Nullable
    private static String normalise(@Nullable String author) {
        if (author == null) {
            return null;
        }
        String named = author.trim().toLowerCase(Locale.ROOT);
        return named.isEmpty() ? null : named;
    }
}
