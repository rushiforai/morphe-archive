package app.variablenine.archive.net;

import app.variablenine.archive.shift.ArcticShift;

/**
 * What a person is told about a list that is not the whole story.
 *
 * <p>Android shows two lines of such a message and cuts the rest off: see
 * {@link app.variablenine.archive.core.Notice}. Its own layout leaves the text of a
 * message 234 dp or a little more, which is 35 to 40 letters a line at the size it
 * uses. So a message is one or two short sentences, the first saying what happened
 * and the second what to do or what follows, and there is no room for the patch's
 * name in front of them: with it, most of these took three lines. {@code MessagesTest}
 * measures every one of them. A new message belongs there too.</p>
 */
final class Messages {

    /** Where in a list a page is that stays without the archive's rows. */
    enum Place {
        /** At the top: the whole list stays Reddit's own. */
        TOP,
        /** After the end of Reddit's list: the list ends here. */
        END,
        /** In between: Reddit's rows go on. */
        BETWEEN
    }

    /** The page was put together without the archive, and the search goes on. */
    static final String FOLLOWS = "Arctic Shift has not answered yet. A message follows.";

    private Messages() {
    }

    /** The search that a page could not wait for has an answer, which the next look takes. */
    static String answered(String user) {
        return answered(user, false);
    }

    /** @param community the search was for a community's posts, and not for a person's things */
    static String answered(String name, boolean community) {
        return "Arctic Shift answered. Refresh " + (community ? "r/" : "u/") + name + ".";
    }

    /** That search has an answer, and it holds nothing. */
    static String nothingMore(String user) {
        return nothingMore(user, false);
    }

    static String nothingMore(String name, boolean community) {
        return "Arctic Shift has nothing more " + (community ? "for r/" : "by u/") + name + ".";
    }

    /** A community's list is read with nothing but what is gone. Said because the app's own sort bar says "New". */
    static String goneOnly(String community) {
        return "Only removed posts of r/" + community + ".";
    }

    /** Such a list, and nothing that is gone was found for it. */
    static String noneGone(String community) {
        return "No removed posts found for r/" + community + ".";
    }

    /** That search ended without an answer. */
    static String later(ArcticShift.Trouble trouble) {
        return reason(trouble) + " Try again in a while.";
    }

    /** The archive is not asked now, for about this long. */
    static String notNow(ArcticShift.Trouble trouble, long ms) {
        return reason(trouble) + " Try again in " + soon(ms) + ".";
    }

    /** A search ended without an answer while a page waited for it. */
    static String noAnswer(ArcticShift.Trouble trouble, Place place) {
        switch (place) {
            case TOP:
                return reason(trouble) + " This is Reddit's list only.";
            case END:
                return reason(trouble) + " Pull down to try again.";
            default:
                return reason(trouble) + " Archived items may be missing.";
        }
    }

    /** The archive had rows for a page, and Reddit keeps every one of them from this person. */
    static String keptBack(String what) {
        return "Reddit keeps some archived " + what + " from your account.";
    }

    /** Some of the archive's rows for a page are left out for want of Reddit's word about them. */
    static String someLeftOut(String what) {
        return "Some archived " + what + " are left out: Reddit did not answer.";
    }

    /** All of them are. */
    static String allLeftOut(String what) {
        return "The archived " + what + " are left out: Reddit did not answer.";
    }

    /**
     * The comments of a post were handed on without the archive's, which has not
     * answered in the time they could wait. What it answers is kept for the next look.
     */
    static final String COMMENTS_LATE = "Arctic Shift has not answered yet. Reload the comments soon.";

    /** The archive gave no answer about the comments of a post. */
    static String noComments(ArcticShift.Trouble trouble) {
        return reason(trouble) + " Removed comments stay hidden.";
    }

    /**
     * A post was handed on without the archive's text, which has not come in the time
     * the post could wait. What the archive answers is kept for the next look.
     */
    static final String POST_LATE = "Arctic Shift has not answered yet. Reload the post soon.";

    /** The archive gave no answer about a post whose text is gone. */
    static String noPost(ArcticShift.Trouble trouble) {
        return reason(trouble) + " The post's text stays hidden.";
    }

    /**
     * Comments were found that Reddit no longer lists under a post. They are not put
     * into a list the app has already: the next one it loads has them.
     */
    static String unlisted(int count) {
        return count == 1 ? "1 more removed comment found. Reload to see it."
                : count + " more removed comments found. Reload to see them.";
    }

    /**
     * The archive answered, and has nothing of what is gone on this page. Said so that an
     * empty place is not taken for a patch that does nothing, and with the reason where
     * there is one: the archive has stopped taking in what is new, and how long ago.
     *
     * @param comments about the comments of a post, and not about the post's own text
     * @param behind   how old the archive's newest comment is, in seconds. Below an hour, or unknown: not said.
     */
    static String nothingThere(boolean comments, long behind) {
        if (behind >= 3600) {
            long hours = Math.round(behind / 3600.0);
            String span = hours < 48 ? hours + " hours" : Math.round(behind / 86400.0) + " days";
            return (comments ? "Arctic Shift has none of these." : "Arctic Shift lacks this post.")
                    + " It is " + span + " behind.";
        }
        return comments ? "Arctic Shift has none of the removed comments here."
                : "Arctic Shift has no text for this post.";
    }

    /** Why the archive gave no answer. */
    static String reason(ArcticShift.Trouble trouble) {
        String what = "could not be asked";
        if (trouble != null) {
            switch (trouble) {
                case BUSY:
                    what = "is too busy";
                    break;
                case DOWN:
                    what = "has a problem";
                    break;
                case UNREACHABLE:
                    what = "cannot be reached";
                    break;
                case REFUSED:
                    what = "refused the request";
                    break;
                case UNREADABLE:
                    what = "sent a bad answer";
                    break;
                case RESTING:
                    what = "asked for a break";
                    break;
                case PAUSED:
                    what = "keeps failing";
                    break;
                default:
                    break;
            }
        }
        return "Arctic Shift " + what + ".";
    }

    /**
     * About how long, in words that stay the same for a while. A message that named the
     * seconds would be a new one each time, and would be shown each time.
     */
    static String soon(long ms) {
        long minutes = (ms + 59_999) / 60_000;
        return minutes <= 1 ? "under a minute" : "about " + minutes + " minutes";
    }
}
