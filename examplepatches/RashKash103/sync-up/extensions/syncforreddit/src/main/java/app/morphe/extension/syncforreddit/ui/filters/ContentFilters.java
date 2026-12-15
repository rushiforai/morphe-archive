package app.morphe.extension.syncforreddit.ui.filters;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Filters for comments, and two more kinds of rule for Sync's own post filters.
 *
 * <p><b>Built on Sync's own filters.</b> Sync keeps five lists (keywords, domains, subreddits,
 * users, and flair) in one store, {@code t7.m}, and edits each on one screen,
 * {@code FilterActivity}, opened with the list's number. The store and the screen go through two
 * questions for everything: which list a number is, and which setting it is kept under. Both are
 * answered here for two lists of ours, so the comment filters are edited on Sync's own screen,
 * with its add box, its remove on tap, and its clear all, and kept in its own settings file, so
 * a backup carries them.
 *
 * <p><b>Filtered the way Sync already filters a comment.</b> Sync's user filters mark a
 * comment by someone on the list as filtered as the thread is read, and draw it that way. A
 * comment matching a rule here is marked the same way, or collapsed instead where the reader
 * chose that. Either is settled as the thread is read, so a change applies the next time a
 * thread is opened, as Sync's own filters do.
 *
 * <p><b>A rule</b> is a word or phrase matched anywhere, ignoring case, as Sync's keywords are.
 * {@code regex:} in front makes it a regular expression, also ignoring case. {@code r/name:} in
 * front of either limits it to one subreddit. Both work in Sync's own keyword list too.
 *
 * @noinspection unused
 */
public final class ContentFilters {
    private ContentFilters() {}

    /** The list of words a comment is filtered by, numbered after Sync's five. */
    public static final int COMMENT_WORDS = 5;

    /** The list of people whose comments are filtered. */
    public static final int COMMENT_USERS = 6;

    private static final String WORDS_KEY = "sync_up_filter_comment_words";

    private static final String USERS_KEY = "sync_up_filter_comment_users";

    /** The rows that open the two lists. */
    private static final String WORDS_ROW = "sync_up_filter_comment_words_row";

    private static final String USERS_ROW = "sync_up_filter_comment_users_row";

    /** The lowest and highest score a comment may have and still be shown, or none. */
    static final String LOWEST_KEY = "sync_up_filter_comment_lowest";

    static final String HIGHEST_KEY = "sync_up_filter_comment_highest";

    /** The entry in each score list that asks for a number of the reader's own. */
    private static final String CUSTOM = "custom";

    /** The numbers the lists offer, so any other number reads as one of the reader's own. */
    private static final java.util.Set<String> OFFERED = new java.util.HashSet<>(
            java.util.Arrays.asList("-50", "-20", "-10", "-5", "0", "1",
                    "5000", "1000", "500", "100", "50"));

    private static final String NO_LIMIT = "none";

    /** Whether a filtered comment is shown as Sync's [filtered] stub or left out. */
    private static final String MODE_KEY = "sync_up_filter_comment_mode";

    /** Drawn as Sync draws a comment its own user filter caught: the author, and [filtered]. */
    private static final String STUB = "stub";

    /** Taken out of the thread, replies and all. */
    private static final String LEAVE_OUT = "leave_out";

    /**
     * The comments left out lately, by full name, so that their replies go with them. A thread
     * is parsed parent first, so a reply is always read after the comment it answers.
     */
    private static final java.util.Set<String> leftOut = java.util.Collections.newSetFromMap(
            new java.util.LinkedHashMap<String, Boolean>() {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, Boolean> eldest) {
                    return size() > 4000;
                }
            });

    private static final String REGEX = "regex:";

    private static final Map<Integer, ArrayList<String>> lists = new HashMap<>();

    private static final Map<String, Pattern> patterns = new HashMap<>();

    private static final Set<String> refused = Collections.synchronizedSet(new HashSet<>());

    // ---- Sync's filter store and screen, answered for the two lists of ours ----

    /** @return The setting a list of ours is kept under, or null where the list is Sync's. */
    @Nullable
    public static String keyFor(int mode) {
        if (mode == COMMENT_WORDS) return WORDS_KEY;
        if (mode == COMMENT_USERS) return USERS_KEY;
        return null;
    }

    /**
     * @return A list of ours, as Sync's store hands its own out: one list kept for as long as
     *         the store is, which it adds to and takes from in place. Null where the list is
     *         Sync's.
     */
    @Nullable
    public static synchronized ArrayList<String> listFor(int mode) {
        String key = keyFor(mode);
        if (key == null) {
            return null;
        }
        ArrayList<String> held = lists.get(mode);
        if (held == null) {
            held = new ArrayList<>();
            try {
                SharedPreferences settings = t7.z.g("Filter");
                held.addAll(settings.getStringSet(key, new HashSet<>()));
                Collections.sort(held);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "filters: could not read " + key + ": " + ex);
            }
            lists.put(mode, held);
        }
        return held;
    }

    /** Called where Sync's store is made again, which it is when the account changes. */
    public static synchronized void forget() {
        lists.clear();
    }

    /** @return What Sync's filter screen calls a list of ours, or null where it is Sync's. */
    @Nullable
    public static String titleFor(int mode) {
        if (mode == COMMENT_WORDS) return "Comment keyword filters";
        if (mode == COMMENT_USERS) return "Comment user filters";
        return null;
    }

    /**
     * @return Which of Sync's lists one of ours is written in like: Sync takes the spaces out of
     *         what is typed for every list but keywords and flair, so words are written like
     *         keywords, keeping their spaces, and people like Sync's users.
     */
    public static int writtenLike(int mode) {
        if (mode == COMMENT_WORDS) return 0;
        if (mode == COMMENT_USERS) return 3;
        return mode;
    }

    // ---- Matching ----

    /**
     * Stands in for Sync's test of a title against one of its keywords: whether the title
     * contains the keyword, ignoring case. A keyword written as before is tested exactly that
     * way.
     */
    public static boolean titleMatches(@Nullable ContentValues post, @Nullable String title,
                                       @Nullable String rule) {
        String subreddit = post == null ? null : post.getAsString("subreddit");
        return matches(title, rule, subreddit);
    }

    /**
     * @return Whether a rule matches some text, where the text is in the given subreddit.
     */
    static boolean matches(@Nullable String text, @Nullable String rule, @Nullable String subreddit) {
        if (text == null || rule == null) {
            return false;
        }
        String said = rule.trim();
        if (said.regionMatches(true, 0, "r/", 0, 2)) {
            int colon = said.indexOf(':');
            if (colon > 2) {
                String only = said.substring(2, colon).trim();
                if (subreddit == null || !only.equalsIgnoreCase(subreddit.trim())) {
                    return false;
                }
                said = said.substring(colon + 1).trim();
            }
        }
        if (said.isEmpty()) {
            return false;
        }
        if (said.regionMatches(true, 0, REGEX, 0, REGEX.length())) {
            Pattern pattern = patternOf(said.substring(REGEX.length()).trim());
            return pattern != null && pattern.matcher(text).find();
        }
        return text.toLowerCase(Locale.ENGLISH).contains(said.toLowerCase(Locale.ENGLISH));
    }

    @Nullable
    private static Pattern patternOf(String written) {
        if (written.isEmpty()) {
            return null;
        }
        synchronized (patterns) {
            Pattern held = patterns.get(written);
            if (held != null) {
                return held;
            }
            try {
                held = Pattern.compile(written, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                patterns.put(written, held);
                return held;
            } catch (PatternSyntaxException ex) {
                if (refused.add(written)) {
                    Logger.printInfo(() -> "filters: not a regular expression: " + written);
                }
                return null;
            }
        }
    }

    /**
     * Called as Sync reads a comment into a thread, beside where it applies its own user
     * filters. Marks the comment filtered, or collapses it, where a rule says to.
     */
    public static void filterComment(@Nullable ContentValues comment) {
        if (comment == null) {
            return;
        }
        try {
            boolean leaving = LEAVE_OUT.equals(SyncUpSettings.word(MODE_KEY, STUB));
            String id = comment.getAsString("_id");
            String parent = comment.getAsString("parent_id");
            if (leaving && parent != null) {
                boolean underOne;
                synchronized (leftOut) {
                    underOne = leftOut.contains(parent);
                }
                if (underOne) {
                    leaveOut(comment, id);
                    return;
                }
            }
            String why = why(comment);
            if (why == null) {
                return;
            }
            if (leaving) {
                leaveOut(comment, id);
            } else {
                comment.put("comment_filtered", "1");
            }
            Logger.printDebug(() -> "filters: filtered a comment by " + why);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "filters: could not filter a comment: " + ex);
        }
    }

    private static void leaveOut(ContentValues comment, @Nullable String id) {
        comment.put("collapsed", 1);
        if (id != null) {
            synchronized (leftOut) {
                leftOut.add("t1_" + id);
            }
        }
    }

    /** @return Which rule a comment is filtered by, or null where none applies. */
    @Nullable
    private static String why(ContentValues comment) {
        // A "load more" row is stored beside the comments with no author, no words, and a
        // score of nought, and filtering it would take away the way to the replies it stands
        // for.
        String author = comment.getAsString("author");
        if (author == null || isTheReader(author)) {
            return null;
        }
        String subreddit = comment.getAsString("subreddit");

        ArrayList<String> users = listFor(COMMENT_USERS);
        if (author != null && users != null) {
            for (String user : snapshot(users)) {
                String name = user.trim();
                if (name.regionMatches(true, 0, "u/", 0, 2)) {
                    name = name.substring(2);
                } else if (name.regionMatches(true, 0, "/u/", 0, 3)) {
                    name = name.substring(3);
                }
                if (name.equalsIgnoreCase(author)) {
                    return "its author";
                }
            }
        }

        String body = comment.getAsString("body_raw");
        ArrayList<String> words = listFor(COMMENT_WORDS);
        if (body != null && words != null) {
            for (String rule : snapshot(words)) {
                if (matches(body, rule, subreddit)) {
                    return "a keyword";
                }
            }
        }

        Integer hidden = asInteger(comment.get("score_hidden"));
        Integer score = asInteger(comment.get("score"));
        if (score != null && (hidden == null || hidden == 0)) {
            Integer lowest = limit(LOWEST_KEY);
            Integer highest = limit(HIGHEST_KEY);
            if (lowest != null && score < lowest) {
                return "its score";
            }
            if (highest != null && score > highest) {
                return "its score";
            }
        }
        return null;
    }

    private static ArrayList<String> snapshot(ArrayList<String> list) {
        synchronized (ContentFilters.class) {
            return new ArrayList<>(list);
        }
    }

    @Nullable
    static Integer limitOf(String key) {
        return limit(key);
    }

    /** Writes a limit the reader typed in, as the list would have written one of its own. */
    static void setLimit(String key, int number) {
        android.content.SharedPreferences settings = SyncUpSettings.store();
        if (settings != null) {
            settings.edit().putString(key, Integer.toString(number)).apply();
        }
    }

    /** What a score row says beneath its title, for a number the list does not offer. */
    private static String summaryFor(String key, int number) {
        return (LOWEST_KEY.equals(key) ? "Below " : "Above ")
                + java.text.NumberFormat.getIntegerInstance(Locale.US).format(number);
    }

    @Nullable
    private static Integer limit(String key) {
        String said = SyncUpSettings.word(key, NO_LIMIT);
        if (NO_LIMIT.equals(said)) {
            return null;
        }
        try {
            return Integer.parseInt(said.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Nullable
    private static Integer asInteger(@Nullable Object value) {
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Long) return ((Long) value).intValue();
        if (value instanceof Boolean) return ((Boolean) value) ? 1 : 0;
        if (value instanceof String) {
            try {
                return Integer.parseInt(((String) value).trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    /** A reader's own comments are never filtered, whatever the rules say. */
    private static boolean isTheReader(String author) {
        try {
            String reader = t7.z.a();
            return reader != null && reader.equalsIgnoreCase(author);
        } catch (Throwable ex) {
            return false;
        }
    }

    /** The row opening the help page. */
    private static final String HELP_ROW = "sync_up_filter_comment_help";

    // ---- The rows that open the two lists ----

    /** Called as a settings screen finishes loading its rows, whichever screen that is. */
    public static void settle(pa.d screen) {
        try {
            ready(screen.y(WORDS_ROW), COMMENT_WORDS);
            ready(screen.y(USERS_ROW), COMMENT_USERS);
            readyLimit(screen, LOWEST_KEY);
            readyLimit(screen, HIGHEST_KEY);
            Preference help = screen.y(HELP_ROW);
            if (help != null) {
                help.A0(tapped -> {
                    app.morphe.extension.syncforreddit.help.Help.show(tapped.k(), "filtering");
                    return true;
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "filters: could not ready the rows: " + ex);
        }
    }

    /**
     * A score list's own entry for another number opens a sheet to type it in, and the row says
     * that number beneath its title. A list only names the values it offers, so a number of the
     * reader's own would otherwise read as nothing at all.
     */
    private static void readyLimit(pa.d screen, String key) {
        Preference row = screen.y(key);
        if (row == null) {
            return;
        }
        saySummary(row, key);
        row.z0((changed, value) -> {
            if (!CUSTOM.equals(value)) {
                changed.D0("%s");
                return true;
            }
            Activity where = activityOf(changed.k());
            androidx.fragment.app.FragmentManager manager = where == null ? null
                    : app.morphe.extension.syncforreddit.mirror.MirrorAlerts.managerOf(where);
            if (manager == null) {
                Logger.printInfo(() -> "filters: nothing to show the number sheet on");
                return false;
            }
            ScoreLimitInput.show(manager, key, () -> saySummary(changed, key));
            // The number is written by the sheet, so the list keeps what it had until then.
            return false;
        });
    }

    private static void saySummary(Preference row, String key) {
        String said = SyncUpSettings.word(key, NO_LIMIT);
        Integer number = limit(key);
        if (number == null || OFFERED.contains(said)) {
            row.D0("%s");
        } else {
            row.D0(summaryFor(key, number));
        }
    }

    private static void ready(@Nullable Preference row, int mode) {
        if (row == null) {
            return;
        }
        row.A0(tapped -> {
            Context context = tapped.k();
            try {
                android.content.Intent opening =
                        com.laurencedawson.reddit_sync.ui.activities.FilterActivity.z0(context, mode);
                if (!(activityOf(context) instanceof Activity)) {
                    opening.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(opening);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "filters: could not open the list: " + ex);
            }
            return true;
        });
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
