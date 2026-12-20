package app.variablenine.archive.gql;

import org.json.JSONObject;

import java.util.Locale;

import app.variablenine.archive.shift.Thing;

/**
 * What became of a post or comment that the archive has and the profile does not show,
 * as the words that are put in front of its row.
 *
 * <p>Nobody outside Reddit knows this for certain. What can be had: what Reddit says
 * about the thing today when asked for it by its id, and what the archive saw on the
 * two occasions it looked, when the thing was new and a day or two later. Reddit's
 * answer of today counts for more. Where the two do not settle it, the words say less
 * instead of guessing.</p>
 */
public final class Fate {

    /** The words in front of the row's own text, with the space that follows them. */
    public final String label;
    /** Taken down by someone other than its author, at some point. */
    public final boolean removed;
    /** Reddit says that it is up today. */
    public final boolean live;
    /**
     * The same as the words, as one small sign: for the line of a post's row where the app
     * draws its own signs of what became of a post. The words stay the ones to go by.
     */
    public final String mark;

    private Fate(String words, boolean removed, What sign) {
        this(words, removed, false, sign);
    }

    private Fate(String words, boolean removed, boolean live, What sign) {
        this.label = "[" + words + "] ";
        this.removed = removed;
        this.live = live;
        this.mark = sign.mark;
    }

    /** What happened, as far as it can be told. */
    private enum What {
        /**
         * Reddit still has it and shows it by its link, and does not list it on the
         * profile. Mostly that is its author's doing: the whole profile hidden, one
         * community hidden, or everything for adults hidden. It can also be Reddit
         * following the settings of the person who is looking.
         */
        NOT_LISTED("Not shown on profile", false, "\uD83D\uDE48"),
        DELETED("Deleted by author", false, "\uD83D\uDDD1\uFE0F"),
        /** A moderator of the community. A bot with a moderator's rights counts as one. */
        MODERATOR("Removed by moderators", true, "\uD83D\uDEE1\uFE0F"),
        /** Held back by the community's AutoModerator for its moderators to look at. */
        AUTOMOD("Filtered by AutoModerator", true, "\uD83E\uDD16"),
        /** Reddit's own spam filters, by all that is known. Reddit explains none of its words. */
        FILTERS("Removed by Reddit's filters", true, "\uD83E\uDDF9"),
        /** Reddit's staff: safety, legal, copyright. */
        REDDIT("Removed by Reddit", true, "\u26D4"),
        /**
         * Removed, and not by its author. For a comment, Reddit does not say whether it
         * was a moderator, AutoModerator or the spam filter.
         */
        UNATTRIBUTED("Removed by moderators or a filter", true, "\u274C"),
        /** Removed for a reason this version of the patch does not know. */
        REMOVED("Removed", true, "\u274C"),
        /** Reddit no longer returns it, and nobody recorded why. */
        GONE("Removed or deleted", false, "\u2754"),
        /** Reddit did not say, and the archive saw nothing happen to it. */
        UNCHECKED("From the archive", false, "\uD83D\uDCE6");

        final String words;
        final boolean removed;
        /**
         * One sign for it: see-no-evil, a bin, a shield, a robot, a broom, a no-entry sign,
         * a cross, a question mark, a box.
         */
        final String mark;

        What(String words, boolean removed, String mark) {
            this.words = words;
            this.removed = removed;
            this.mark = mark;
        }
    }

    /** What Reddit says today about a thing it was asked about. */
    private enum Now {
        LIVE, DELETED, MODERATOR, AUTOMOD, FILTERS, REDDIT,
        /** Removed, by a moderator or a filter. Reddit does not say which. */
        UNATTRIBUTED,
        /** Removed, in a word this version of the patch does not know. */
        REMOVED,
        /** Reddit was asked, and returned nothing for it or an empty shell. */
        GONE,
        /** Reddit was not asked, did not answer, or answered in a way that is not understood. */
        UNASKED
    }

    /** What the archive saw happen. */
    private static final class Seen {
        static final Seen NOTHING = new Seen(null, false, false);

        /** Null: the archive never saw the thing gone, or saw it come back. */
        final What what;
        /** It was still gone when the archive last looked. */
        final boolean lasting;
        /** A post that moderators had removed within a minute of its being posted. No person is that quick. */
        final boolean quick;

        Seen(What what, boolean lasting, boolean quick) {
            this.what = what;
            this.lasting = lasting;
            this.quick = quick;
        }
    }

    /** Seconds within which a removal is taken to be a program's doing. */
    private static final long QUICK_S = 60;

    /** Said where Reddit did not answer, and the archive saw the thing gone when it last looked. */
    private static final String PER_ARCHIVE = ", per the archive";
    /** Said where Reddit did not answer, and the archive saw the thing gone the one time it looked. */
    private static final String PER_FIRST_LOOK = ", per the archive's first look";

    static Fate of(Thing thing, Notes notes) {
        Now now = Now.UNASKED;
        if (notes.asked.contains(thing.id)) {
            JSONObject answer = notes.now.get(thing.id);
            now = answer == null ? Now.GONE : thing.post ? ofPost(answer) : ofComment(answer);
        }
        Seen seen = seen(thing);
        // Reddit marks what it took down on a legal demand. Its other answers do not say so.
        boolean legal = "legal".equals(thing.removalReason);

        switch (now) {
            case LIVE:
                return new Fate(What.NOT_LISTED.words, false, true, What.NOT_LISTED);
            case DELETED:
                // Both are known only if the archive happened to look in between.
                if (seen.what != null && seen.what.removed) {
                    return new Fate(seen.what.words + ", then deleted by author", true, What.DELETED);
                }
                return fate(What.DELETED);
            case MODERATOR:
                return seen.quick ? quick() : fate(What.MODERATOR);
            case AUTOMOD:
                return fate(What.AUTOMOD);
            case FILTERS:
                return fate(What.FILTERS);
            case REDDIT:
                return fate(What.REDDIT);
            case UNATTRIBUTED:
            case REMOVED:
                if (legal) return fate(What.REDDIT);
                if (seen.what == What.MODERATOR || seen.what == What.AUTOMOD || seen.what == What.FILTERS
                        || seen.what == What.REDDIT) {
                    return seen.quick ? quick() : fate(seen.what);
                }
                return fate(now == Now.UNATTRIBUTED ? What.UNATTRIBUTED : What.REMOVED);
            case GONE:
                if (legal) return fate(What.REDDIT);
                if (seen.what != null) return seen.quick ? quick() : fate(seen.what);
                return fate(What.GONE);
            default:
                // Reddit did not say. All that follows is the archive's word alone, and says so.
                if (legal) return new Fate(What.REDDIT.words + PER_ARCHIVE, true, What.REDDIT);
                if (seen.what == null) return fate(What.UNCHECKED);
                // A thing that is deleted stays deleted, whenever it was seen.
                if (seen.lasting || seen.what == What.DELETED) {
                    return new Fate(seen.what.words + PER_ARCHIVE, seen.what.removed, seen.what);
                }
                // Seen gone at the archive's one look, when the thing was new. A removal
                // that early can have been undone since, and nothing says whether this one was.
                return new Fate(seen.what.words + PER_FIRST_LOOK, false, seen.what);
        }
    }

    private static Fate fate(What what) {
        return new Fate(what.words, what.removed, what);
    }

    private static Fate quick() {
        // A program with a moderator's rights: the sign of the one that is known by name.
        return new Fate(What.MODERATOR.words + ", probably automatically", true, What.AUTOMOD);
    }

    /**
     * The words for a comment that Reddit does not list under its post, after Reddit was
     * asked about it by its id.
     *
     * @param said what Reddit returned for it. Null: nothing, in an answer that is all there.
     * @return null if Reddit shows the comment to whoever asks, or if what it says is not understood
     */
    static String unlisted(JSONObject said) {
        switch (said == null ? Now.GONE : ofComment(said)) {
            case DELETED:
                return What.DELETED.words;
            case MODERATOR:
                return What.MODERATOR.words;
            case REDDIT:
                return What.REDDIT.words;
            case UNATTRIBUTED:
                return What.UNATTRIBUTED.words;
            case REMOVED:
                return What.REMOVED.words;
            case GONE:
                return What.GONE.words;
            default:
                return null;
        }
    }

    private static Now ofComment(JSONObject now) {
        String type = text(now, "__typename");
        if (type == null) return Now.UNASKED;
        // The shell Reddit leaves in place of a comment that is gone. It is the same for
        // a deleted one and a removed one.
        if (type.startsWith("Deleted")) return Now.GONE;
        if (!"Comment".equals(type)) return Now.UNASKED;
        String by = text(now, "removedByCategory");
        if ("DELETED".equals(by)) return Now.DELETED;
        if ("MODERATOR".equals(by)) return Now.MODERATOR;
        if ("REDDIT".equals(by)) return Now.REDDIT;
        if (now.optBoolean("isAdminTakedown", false)) return Now.REDDIT;
        if (now.optBoolean("isRemoved", false)) return Now.UNATTRIBUTED;
        if (by != null) return Now.REMOVED;
        // No text and no word about why.
        if (now.isNull("content")) return Now.GONE;
        return Now.LIVE;
    }

    /**
     * The words for a comment that Reddit shows in its place among the other comments of
     * a post, without its text: what Reddit itself says of it there, and nothing more.
     * Nobody is asked anything for these.
     *
     * @param category Reddit's word for who took it down. Null: it says none.
     * @param removed  Reddit marks it as removed
     * @param takedown Reddit marks it as taken down by its own staff
     * @param left     what Reddit left where the text was. Null: nothing.
     */
    static String inPlace(String category, boolean removed, boolean takedown, String left) {
        if ("DELETED".equals(category)) return What.DELETED.words;
        if ("MODERATOR".equals(category)) return What.MODERATOR.words;
        if ("REDDIT".equals(category) || takedown) return What.REDDIT.words;
        if (category != null) return What.REMOVED.words;
        if (removed) return What.UNATTRIBUTED.words;
        String plain = left == null ? "" : left.replace("\\", "").trim();
        if (plain.equals("[deleted]")) return What.DELETED.words;
        if (plain.equals("[removed]")) return What.UNATTRIBUTED.words;
        if (plain.startsWith("[ Removed by Reddit")) return What.REDDIT.words;
        return What.GONE.words;
    }

    /** What Reddit puts where a text was, or nothing at all. */
    static boolean isPlaceholder(String text) {
        if (text == null) return true;
        String plain = text.replace("\\", "").trim();
        return plain.isEmpty() || plain.equals("[removed]") || plain.equals("[deleted]")
                || plain.startsWith("[ Removed by Reddit");
    }

    private static Now ofPost(JSONObject now) {
        String type = text(now, "__typename");
        if (type == null) return Now.UNASKED;
        if (type.startsWith("Deleted")) return Now.DELETED;
        if (!returned(now)) return Now.UNASKED;
        String by = text(now, "removedByCategory");
        if (by == null) return Now.LIVE;
        switch (ofCategory(by)) {
            case DELETED:
                return Now.DELETED;
            case MODERATOR:
                return Now.MODERATOR;
            case AUTOMOD:
                return Now.AUTOMOD;
            case FILTERS:
                return Now.FILTERS;
            case REDDIT:
                return Now.REDDIT;
            default:
                return Now.REMOVED;
        }
    }

    /** Whether Reddit's answer about a post is the post itself, and not a note that it is gone or kept back. */
    static boolean returned(JSONObject now) {
        String type = now == null ? null : text(now, "__typename");
        return "SubredditPost".equals(type) || "ProfilePost".equals(type);
    }

    /**
     * Whether Reddit, asked about a post, said something that is understood here: the
     * post itself, or the shell it leaves in place of one that is deleted, or nothing at
     * all in an answer that is complete.
     *
     * <p>The shell of a post that was deleted from a community comes with the post's id.
     * The one of a post that was deleted from somebody's profile comes without, the way
     * the app asks: nothing in the question asks for it. So that one cannot be told from
     * its neighbours and never gets here. Such a post counts as one that nothing was
     * returned for.</p>
     *
     * @param asked whether Reddit was asked about the post and answered the question
     * @param now   what it returned for the post. Null: nothing.
     */
    static boolean understood(boolean asked, JSONObject now) {
        if (!asked) return false;
        if (now == null) return true;
        String type = text(now, "__typename");
        return returned(now) || (type != null && type.startsWith("Deleted"));
    }

    /**
     * Whether Reddit's answer about a post says that the post is marked as mature, or
     * that the place it is in is one for adults: its community, or for a post on
     * somebody's profile, that profile. Reddit names the community with a post it
     * returns, where that is asked for, and with the shell of a deleted post, and the
     * profile with a post that is on one.
     */
    static boolean saysMature(JSONObject now) {
        if (now == null) return false;
        if (Boolean.TRUE.equals(now.opt("isNsfw"))) return true;
        return forAdults(now.optJSONObject("subreddit")) || forAdults(now.optJSONObject("profile"));
    }

    private static boolean forAdults(JSONObject place) {
        return place != null && Boolean.TRUE.equals(place.opt("isNsfw"));
    }

    /** Whether Reddit's answer about a post says that it is kept from the person who asks. */
    static boolean keptBack(JSONObject now) {
        return now != null && "UnavailablePost".equals(text(now, "__typename"));
    }

    private static Seen seen(Thing thing) {
        if (thing.deletedLater) {
            String type = thing.archiveRemovalType;
            What what = type == null ? What.GONE : thing.post ? ofCategory(type) : ofCommentRemoval(type);
            return new Seen(what, true, false);
        }
        // Gone at first and back later: what the first look saw is no longer true.
        if (thing.deletedInitially) return Seen.NOTHING;

        What what = null;
        if (thing.post && thing.removedByCategory != null) {
            what = ofCategory(thing.removedByCategory);
        } else {
            String text = thing.post ? thing.selftext : thing.body;
            if (text != null) {
                String plain = text.replace("\\", "").trim();
                if (plain.equals("[deleted]")) what = What.DELETED;
                else if (plain.equals("[removed]")) what = What.UNATTRIBUTED;
                else if (plain.startsWith("[ Removed by Reddit")) what = What.REDDIT;
            }
        }
        if (what == null) return Seen.NOTHING;
        boolean quick = thing.post && what == What.MODERATOR && thing.retrieved > 0
                && thing.retrieved - thing.created <= QUICK_S;
        return new Seen(what, thing.lookedAgain, quick);
    }

    /** One of Reddit's words for who removed a post, in either spelling: moderator, MODERATOR. */
    private static What ofCategory(String category) {
        String word = category.toLowerCase(Locale.ROOT);
        switch (word) {
            case "deleted":
            case "author":
                return What.DELETED;
            case "moderator":
                return What.MODERATOR;
            case "automod_filtered":
                return What.AUTOMOD;
            case "reddit":
                return What.FILTERS;
            default:
                // anti_evil_ops, community_ops, content_takedown, copyright_takedown, and their like.
                if (word.endsWith("_ops") || word.contains("takedown") || word.contains("legal")) return What.REDDIT;
                return What.REMOVED;
        }
    }

    /** The archive's word for what happened to a comment. */
    private static What ofCommentRemoval(String type) {
        switch (type.toLowerCase(Locale.ROOT)) {
            case "deleted":
                return What.DELETED;
            case "removed":
                return What.UNATTRIBUTED;
            case "removed by reddit":
                return What.REDDIT;
            default:
                return What.REMOVED;
        }
    }

    private static String text(JSONObject o, String name) {
        Object value = o.opt(name);
        return value instanceof String ? (String) value : null;
    }
}
