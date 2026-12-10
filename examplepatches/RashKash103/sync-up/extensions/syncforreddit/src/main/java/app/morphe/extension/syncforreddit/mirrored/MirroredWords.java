package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * What the strip above a mirrored post says.
 *
 * <p>A mirrored post is marked archived, which is how Sync is made to withhold voting and
 * replying without anything of ours touching its views. The side effect is that it also draws
 * its own words about it — <i>This is an archived post. You will not be able to vote or
 * comment</i> — which is true about the consequence and wrong about the cause. Nothing archived
 * it; it is not on Reddit at all.
 *
 * <p>So the words are answered instead, and only for a post of ours: every genuinely archived
 * Reddit post still says what it always said.
 *
 * @noinspection unused
 */
public final class MirroredWords {
    /** What a mirrored post says instead, in the words of wherever it came from. */
    private static String mirrored(Mirrored.Source source) {
        return "This post is mirrored from " + source.named + ".\nOpen it there to "
                + source.takingPart;
    }

    /** What Sync calls a comment's score, which a mirrored comment does not have. */
    private static final String POINTS = " point";

    /** What Sync writes where a score is not to be shown, which reads oddly on a mirror. */
    private static final String HIDDEN = "[score hidden]";

    /** What Sync writes in front of a score where it has been asked to delimit them. */
    private static final String DELIMITER = "\u2022 ";

    /** What Sync writes in front of a feed's name. */
    private static final String A_SUBREDDIT = "r/";

    /** What Sync calls the number under a profile's name. */
    private static final String KARMA = " karma";

    /** What a mirrored account has instead. */
    private static final String FOLLOWERS = " followers";

    private MirroredWords() {}

    /**
     * Called where a profile's header is about to write the number under the name.
     *
     * @return The word to write it with. The view is handed nothing but the number, so which
     *         profile this is comes from the request that always precedes it.
     */
    public static String karmaWord() {
        try {
            if (MirroredProfiles.isMirrored()) {
                return FOLLOWERS;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not word the header: " + ex);
        }
        return KARMA;
    }

    /**
     * Called where Sync is about to write the number in front of that word.
     *
     * @return The count, shortened where this is a mirrored profile.
     *
     *         <p><b>Sync writes this one out in full</b> — `LargeToolbarDescription` appends
     *         the raw int — which is right for karma and unreadable for followers: an account
     *         with 267,157,224 of them read `267157224 followers`. It is shortened with Sync's
     *         own formatter rather than one of ours, so the result is in Sync's own style and
     *         matches what it already writes beside a post: `267.2M`, as `27.4k` is written on
     *         a chip. Anything under ten thousand comes back written out, so a small account
     *         reads exactly as it did.
     *
     *         <p>A Reddit profile is untouched, and keeps the number in full however large it
     *         is, because that is what Sync does there.
     */
    public static String followerCount(int count) {
        try {
            if (MirroredProfiles.isMirrored()) {
                return t7.e0.d(count);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not shorten the count: " + ex);
        }
        return Integer.toString(count);
    }

    /**
     * Called where Sync is about to write `r/` in front of a feed's name.
     *
     * @return Nothing for a mirrored post, whose feed is somebody's account and is named with
     *         an `@` so it can never be taken for a subreddit. `r/@natgeo` says plainly that
     *         this is a mirror wearing Reddit's clothes; `@natgeo` is simply what the account
     *         is called. Everything of Reddit's keeps its prefix.
     */
    public static String feedPrefix(@Nullable xa.d post) {
        try {
            if (post != null && Mirrored.is(post.U())) {
                return "";
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not word the feed: " + ex);
        }
        return A_SUBREDDIT;
    }

    /**
     * Called where Sync is about to say that a score is hidden.
     *
     * @return Nothing at all for a mirrored comment, where the likes simply are not known and
     *         saying so in Reddit's words invites the reader to wonder who hid them. Anything
     *         of Reddit's keeps `[score hidden]`, which there means what it says.
     */
    public static String hiddenWord(@Nullable xa.d comment) {
        try {
            if (comment != null && Mirrored.is(comment.U())) {
                return "";
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not word the hidden score: " + ex);
        }
        return HIDDEN;
    }

    /**
     * Called where Sync is about to write the delimiter in front of a comment's score.
     *
     * @return Nothing where the score itself is about to be left out, and Sync's own bullet
     *         otherwise.
     *
     *         <p><b>A bullet with nothing after it is worse than no bullet.</b> Sync writes
     *         one in front of the score when <i>Delimit comment scores</i> is on, and a
     *         mirrored comment whose likes are not known has its score answered as nothing —
     *         so the line read <code>@name •  • 1h</code>, with a bullet standing on its own.
     *         The two go together, so the delimiter is left out wherever the score is.
     */
    public static String delimiterWord(@Nullable xa.d comment) {
        try {
            if (comment != null && Mirrored.is(comment.U()) && comment.M0()) {
                return "";
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not word the delimiter: " + ex);
        }
        return DELIMITER;
    }

    /**
     * Called where Sync is about to write a comment's score.
     *
     * @return The word to write it with. A mirrored comment carries likes, not points, and
     *         keeping the app's own language for somebody else's is how a reader is left
     *         wondering what they are reading. Everything of Reddit's keeps "points".
     */
    public static String scoreWord(@Nullable xa.d comment) {
        try {
            Mirrored.Source source = comment == null ? null : Mirrored.sourceOf(comment.U());
            if (source != null) {
                // Singular: Sync pluralises whatever this is by appending an "s".
                return " " + source.likes.substring(0, source.likes.length() - 1);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not word the score: " + ex);
        }
        return POINTS;
    }

    /**
     * Called where Sync is about to say that a post is archived.
     *
     * @param thread The thread being drawn, which knows the post it is about.
     * @param said   Sync's own words, returned untouched for anything that really is archived.
     */
    public static String wording(@Nullable ya.c thread, String said) {
        try {
            xa.d post = thread == null ? null : thread.e0();
            Mirrored.Source source = post == null ? null : Mirrored.sourceOf(post.U());
            if (source != null) {
                return mirrored(source);
            }
        } catch (Throwable ex) {
            // Saying the ordinary thing is a far better outcome than a thread that will not draw.
            Logger.printInfo(() -> "mirrored: could not word the notice: " + ex);
        }
        return said;
    }
}
