package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.syncforreddit.http.instagram.Instagram;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;

/**
 * What may be done with something that is not on Reddit at all.
 *
 * <p>A mirrored post is drawn by Sync exactly as a Reddit one is, which is the whole point — and
 * it means every control the app offers is offered for it too. Most of them cannot work: a vote,
 * a save or a report would be sent to Reddit about a post it has never heard of, and tagging or
 * painting an author would store a note against a Reddit account that does not exist.
 *
 * <p>Rather than answer that one control at a time, this is the one place that knows. A patch
 * asks whether something may be done and is told; where the answer is no, the reader is either
 * not offered it or is told why, depending on which of Sync's two kinds of menu it sits in.
 *
 * <p><b>Stateless, from the id alone.</b> A mirrored thing is recognised by the name it was
 * given, which carries where it came from — so this is right after the process has been away,
 * and needs nothing remembered and nothing passed around.
 *
 * @noinspection unused
 */
public final class Mirrored {
    /** Where something came from, so that an answer can say which service it means. */
    public enum Source {
        INSTAGRAM("Instagram", "likes", "like, comment, or follow", "sync_up_brand_instagram",
                "sync_up_instagram", "https://www.instagram.com/%s/"),
        X("X", "likes", "like, repost, or follow", "sync_up_brand_x",
                "sync_up_x", "https://x.com/%s");

        public final String named;

        /** What the service calls a vote, in the plural: `likes`. */
        public final String likes;

        /** What the service calls joining in, for the strip above a mirrored post. */
        public final String takingPart;

        /**
         * The name of the service's own mark in the app's drawables, written in by the patch.
         *
         * <p>A name rather than a number, because the drawing is added to the app at patch
         * time and there is no id to compile against. A build carrying one of the two patches
         * finds one of the two marks, which is exactly right.
         */
        public final String mark;

        /** Where this service's own settings are kept, which is also how a handle names it. */
        public final String keyPrefix;

        /** Where an account of this service lives, for anybody at all to open. */
        private final String account;

        Source(String named, String likes, String takingPart, String mark, String keyPrefix,
               String account) {
            this.named = named;
            this.likes = likes;
            this.takingPart = takingPart;
            this.mark = mark;
            this.keyPrefix = keyPrefix;
            this.account = account;
        }

        /** @return That account's own page on this service. */
        public String accountAt(String handle) {
            return String.format(account, handle);
        }
    }

    /**
     * The things Sync offers that have to be asked about.
     *
     * <p>Each is something the app can do to a post or a comment. What is <em>not</em> here is
     * everything that reads rather than writes — opening a picture, copying text, translating —
     * since those work on a mirror exactly as they do on anything else.
     */
    public enum Ability {
        /** Voting, which would be sent to Reddit about a post it does not have. */
        VOTE,
        /** Replying, likewise, and there is nowhere for the reply to go. */
        REPLY,
        /** Saving, which Reddit stores against the account and so cannot hold this. */
        SAVE,
        /** Hiding, the same. */
        HIDE,
        /** Reporting, which would report a Reddit post that does not exist. */
        REPORT,
        /** Changing how the comments are ordered, which the mirror answers in one order. */
        SORT,
        /**
         * Putting the feed into one of Reddit's own collections, which would send Reddit a
         * subreddit name it has never had.
         */
        COLLECT_THE_FEED,
        /**
         * Looking through Reddit for more like this, or keeping it out of what is shown.
         *
         * <p>Both are asked of Reddit about a subreddit, a domain or an author it has never
         * had — <i>Explore domain</i> searches Reddit for the post's host, and <i>Filter</i>
         * writes a rule against the feed's own name. Neither can mean anything here.
         */
        SEARCH_REDDIT,
    }

    private Mirrored() {}

    /** @return Where this came from, or null where it is Reddit's own. */
    @Nullable
    public static Source sourceOf(@Nullable String id) {
        if (Instagram.isOurs(id)) {
            return Source.INSTAGRAM;
        }
        if (app.morphe.extension.syncforreddit.http.x.X.isOurs(id)) {
            return Source.X;
        }
        return null;
    }

    /**
     * @return Which service this account belongs to, or null where nothing says.
     *
     *         <p><b>The handle alone cannot say</b>, so this is answered from what was read —
     *         see {@link MirroredHandles}. It is what a profile's own way out of the app is
     *         built from: before this the chip opened `instagram.com/<handle>` whatever service
     *         the account was on, so a reader looking at an X account was handed Instagram's
     *         site for a name that very often has nobody behind it there.
     */
    @Nullable
    public static Source sourceOfHandle(@Nullable String handle) {
        for (Source each : Source.values()) {
            if (MirroredHandles.isKnownTo(each.keyPrefix, handle)) {
                return each;
            }
        }
        return null;
    }

    /**
     * @return Whether this names an account of a service rather than a subreddit.
     *
     *         <p>A mirrored feed is named with a leading `@`, which is exactly why the `@` is
     *         there: no subreddit can be named that way, so the mark is unambiguous and needs
     *         nothing fetched to read.
     */
    public static boolean isAHandle(@Nullable String feed) {
        return feed != null && feed.length() > 1 && feed.charAt(0) == '@';
    }

    /**
     * @return The account inside a feed name of ours, or null where it is an ordinary
     *         subreddit's.
     *
     *         <p>Here rather than on either service, because shared code asking Instagram's
     *         copy of this reads as though the answer were Instagram's — it is not; the `@` is
     *         how every mirror names a feed.
     */
    @Nullable
    public static String handleIn(@Nullable String feed) {
        if (!isAHandle(feed)) {
            return null;
        }
        String handle = feed.substring(1).trim();
        return handle.isEmpty() ? null : handle;
    }

    /**
     * @return The id of ours inside a thread address, or null where there is none.
     *
     *         <p>Both services' threads are asked for under an address of our own making, and
     *         the id sits in the same place in each: the one path segment after `comments`.
     */
    @Nullable
    public static String idInThread(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return null;
        }
        int at = address.indexOf("/comments/");
        if (at < 0) {
            return null;
        }
        String rest = address.substring(at + "/comments/".length());
        int end = rest.indexOf('/');
        String id = end < 0 ? rest : rest.substring(0, end);
        int query = id.indexOf('?');
        if (query >= 0) {
            id = id.substring(0, query);
        }
        return is(id) ? id : null;
    }

    /**
     * @return Where this post really lives, which is the one thing a reader cannot reach from
     *         a mirror, or null where the id is not one of ours.
     */
    @Nullable
    public static String onTheService(@Nullable String id) {
        return onTheService(id, null);
    }

    /**
     * @param handle The account the post is by, where the screen knows it — which makes the
     *               address the one the service itself would write. Without it X is given
     *               `/i/status/<id>`, which X answers with a redirect to exactly that.
     */
    @Nullable
    public static String onTheService(@Nullable String id, @Nullable String handle) {
        Source source = sourceOf(id);
        if (source == null) {
            return null;
        }
        if (source == Source.INSTAGRAM) {
            String shortcode = Instagram.shortcodeIn(id);
            return shortcode == null ? null
                    : "https://www.instagram.com/p/" + shortcode + "/";
        }
        String status = app.morphe.extension.syncforreddit.http.x.X.idIn(id);
        if (status == null) {
            return null;
        }
        // `/i/status/<id>` needs no handle, which is just as well: a comment's id carries the
        // post it belongs to and never the account that wrote it. Where the screen does know
        // the account, the address is written the way X writes it itself.
        String who = handle == null ? null : handle.replace("@", "").trim();
        return who == null || who.isEmpty()
                ? "https://x.com/i/status/" + status
                : "https://x.com/" + who + "/status/" + status;
    }

    /**
     * How a proxied address says what it holds.
     *
     * <p>A server the reader runs serves a picture and a video from the same path, with no
     * ending to tell them apart — so each address this bundle builds carries what it is as a
     * parameter the instance ignores. `.mp4` is the ending of a mirrored video; `v.redd.it` is
     * the marker a mirrored video also carries, because Sync decides what a post is by host
     * rather than by file.
     */
    private static final String[] SAYS_IT_IS_A_VIDEO = {"sync-up=.mp4", "sync-up=v.redd.it"};

    /**
     * @return Whether this address is served by an instance the reader runs, whichever service
     *         it mirrors. Asked wherever Sync is about to decide something from a host.
     */
    public static boolean isOurAddress(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return false;
        }
        for (MirrorSite site : MirrorSites.all()) {
            if (MirrorAddress.isOurAddress(site, address)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return Whether this address is a mirrored <b>video</b>, rather than merely something on
     *         the reader's own server.
     *
     *         <p><b>Asking only whether it is ours is not enough, and that was a bug.</b> The
     *         viewer asks this to decide whether to play an address as a file instead of
     *         hunting for the service it belongs to, and answering yes for every address on the
     *         instance meant every <i>picture</i> was handed to the player too. In a gallery
     *         that is the whole of it: measured on a four-picture Instagram carousel, every
     *         page drew <i>COULD NOT LOAD VIDEO</i> and the pager would not move, with
     *         `UnrecognizedInputFormatException` underneath — the player had been given a JPEG.
     */
    public static boolean isAVideoOfOurs(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return false;
        }
        if (!isOurAddress(address)) {
            return false;
        }
        for (String mark : SAYS_IT_IS_A_VIDEO) {
            if (address.contains(mark)) {
                return true;
            }
        }
        return false;
    }

    /** @return Whether this is a mirror of something kept somewhere else. */
    public static boolean is(@Nullable String id) {
        return sourceOf(id) != null;
    }

    /**
     * @return Whether this may be done to the thing with this id. Anything of Reddit's may
     *         always be done, so a question about an ordinary post is cheap and answers yes.
     */
    public static boolean may(@Nullable String id, Ability ability) {
        Source source = sourceOf(id);
        if (source == null) {
            return true;
        }
        switch (ability) {
            case VOTE:
            case REPLY:
            case SAVE:
            case HIDE:
            case REPORT:
            case SORT:
            case COLLECT_THE_FEED:
            case SEARCH_REDDIT:
                return false;
            default:
                return true;
        }
    }

    /**
     * @return What to tell a reader who asked for something that cannot be done, or null where
     *         it can. Written to say where the thing actually lives rather than that something
     *         failed, since nothing has.
     */
    @Nullable
    public static String whyNot(@Nullable String id, Ability ability) {
        Source source = sourceOf(id);
        if (source == null || may(id, ability)) {
            return null;
        }
        if (ability == Ability.COLLECT_THE_FEED) {
            return "An account mirrored from " + source.named
                    + " is not a subreddit, so it cannot go in a multireddit";
        }
        if (ability == Ability.SEARCH_REDDIT) {
            return "This is mirrored from " + source.named
                    + ", so Reddit has nothing to look through for it";
        }
        if (ability == Ability.SORT) {
            return "A post mirrored from " + source.named
                    + " comes in one order, which cannot be changed here";
        }
        return "This is mirrored from " + source.named + ". Open it there to take part";
    }

    /** How much of a long first paragraph is drawn above it, as a heading rather than a cut. */
    private static final int A_HEADING = 160;

    /**
     * @return The first sentence of a long paragraph, to stand above it as a heading.
     *
     *         <p><b>A title cut at three hundred characters reads as the post written twice.</b>
     *         Where the first paragraph is longer than a title can be, the words entire belong
     *         under it — so the reader was shown most of a caption, broken off with an ellipsis,
     *         and then the whole of it again directly underneath. Measured on a real post of
     *         each service, and it is what a mirrored post looks least native doing.
     *
     *         <p>One sentence reads as a heading instead, which is what Reddit's own title over
     *         a self post is. Cut at the first sentence that ends inside a heading's length, and
     *         at a word otherwise, so nothing is ever broken mid-word.
     */
    public static String headingOf(String words) {
        int best = -1;
        for (int at = 0; at < words.length() && at < A_HEADING; at++) {
            char each = words.charAt(at);
            if (each == '.' || each == '!' || each == '?' || each == '\u061F') {
                // Not a full stop inside an abbreviation or an address, which is why the next
                // character has to be a space or the end of the sentence.
                if (at + 1 >= words.length() || words.charAt(at + 1) == ' ') {
                    best = at;
                }
            }
        }
        if (best > 0) {
            return words.substring(0, best + 1).trim();
        }
        int word = words.lastIndexOf(' ', A_HEADING);
        if (word > A_HEADING / 3) {
            return words.substring(0, word).trim() + "\u2026";
        }
        return words.length() <= A_HEADING ? words : words.substring(0, A_HEADING) + "\u2026";
    }
}
