package app.morphe.extension.syncforreddit.http.x;

import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;

/**
 * Catching a link to an X post on its way out of the app.
 *
 * <p>Hooked at `Ly7/b;->b(Context, String)`, which is reached from `IntentActivity.onCreate`
 * for a link arriving from outside and from `Ly7/a;->y` for one tapped inside — so one hook
 * covers both doors. The method that <i>decides</i> what to do with an address cannot carry an
 * injected call at all, because it takes an array.
 */
public final class XLinks {
    private XLinks() {}

    /**
     * Every host X has used, and the two it still redirects from.
     *
     * <p>`fxtwitter` and the rest are the embed fixers people paste instead of the real thing;
     * they point at the same post and a reader tapping one means the post.
     */
    /** Where a mirrored post is opened as. A plain name: see the note in {@link #insteadOf}. */
    private static final String A_THREAD = "https://www.reddit.com/r/x/comments/";

    private static final Pattern A_POST = Pattern.compile(
            "^https?://(?:www\\.|mobile\\.|m\\.)?"
                    + "(?:twitter\\.com|x\\.com|fxtwitter\\.com|vxtwitter\\.com|fixupx\\.com)"
                    + "/([A-Za-z0-9_]{1,15}|i/web|i)/status(?:es)?/(\\d{1,25})",
            Pattern.CASE_INSENSITIVE);

    /**
     * @return Where the tap should go instead, or the address unchanged.
     *
     *         <p>Rewritten into a Reddit thread address carrying the post's id, so that Sync
     *         opens it as a thread and the interceptor answers the request that follows.
     */
    public static String insteadOf(@Nullable String address) {
        if (address != null
                && address.contains(app.morphe.extension.syncforreddit.mirror.MirrorAddress.LEAVES_THE_APP)) {
            // The one link offered as a way out of a mirror. Catching it here is what sent a
            // reader who tapped it straight back into the app they were trying to leave.
            return address;
        }
        if (address == null || address.isEmpty()) {
            return address;
        }
        try {
            Matcher post = A_POST.matcher(address);
            if (!post.find()) {
                return address;
            }
            // Asked only once a post is recognised, so a reader who has not turned this on pays
            // nothing for having the patch and their links behave exactly as before.
            if (!X.isOn()) {
                return address;
            }
            String id = post.group(2);
            String named = X.idFor(id);
            Logger.printInfo(() -> "x: opening " + id + " as a thread");
            // **A plain name, never the handle.** `LinkHelper`'s matching rejects an `@` in a
            // subreddit address, so `reddit.com/r/@jack/comments/...` is not recognised as a
            // thread at all and opens Sync's own browser showing reddit.com — measured. The
            // handle goes in what is answered, where Sync draws it, rather than in the address.
            return A_THREAD + named + "/_/";
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not read " + address + ": " + ex);
            return address;
        }
    }

    /** The hosts an account of X's can be written on. */
    private static final Pattern AN_ACCOUNT = Pattern.compile(
            "^https?://(?:www\\.|mobile\\.|m\\.)?(?:twitter\\.com|x\\.com)"
                    + "/@?([A-Za-z0-9_]{1,15})/?(?:\\?.*)?$",
            Pattern.CASE_INSENSITIVE);

    /**
     * Paths of X's own that are not somebody's account.
     *
     * <p>Every one of them is a legal handle as far as the alphabet goes, so nothing but a list
     * tells them apart — and opening `x.com/home` as a mirrored account would ask the instance
     * for a timeline nobody has.
     */
    private static final String[] NOT_AN_ACCOUNT = {
            "i", "home", "explore", "notifications", "messages", "search", "settings",
            "compose", "hashtag", "intent", "share", "login", "logout", "signup", "account",
            "tos", "privacy", "about", "download", "help", "jobs", "status", "statuses",
    };

    /**
     * Called as a link is tapped, before Sync decides what to do with it.
     *
     * @return Whether this bundle has opened it, in which case Sync must do nothing more.
     *
     *         <p><b>An account cannot be reached by address at all.</b> Sync opens a profile by
     *         name, and the two addresses that look as though they ought to work do not:
     *         `reddit.com/r/@name` is not recognised as a subreddit and `reddit.com/user/@name`
     *         opens Sync's own browser showing reddit.com, both measured on a device. So a
     *         mention is answered here rather than rewritten, by handing the handle to the same
     *         entry point the author row uses.
     *
     *         <p>The same shape the Instagram mirror already had. It is kept on each service
     *         rather than shared, because what counts as an account differs on each: X allows
     *         fifteen characters of letters, digits and underscores and keeps a list of paths
     *         for itself, where Instagram allows thirty and periods and keeps a different list.
     *
     *         <p>Everything that is not an account of X's, and everything at all where no
     *         instance is set, is left to Sync — so a reader without the feature keeps exactly
     *         the behaviour they had.
     */
    public static boolean opensAccount(@Nullable android.content.Context context,
                                       @Nullable String address) {
        if (context == null || address == null || address.isEmpty()) {
            return false;
        }
        try {
            if (address.contains(MirrorAddress.LEAVES_THE_APP)) {
                // The one link offered as the way out of a mirror.
                return false;
            }
            Matcher account = AN_ACCOUNT.matcher(address.trim());
            if (!account.matches()) {
                return false;
            }
            String handle = account.group(1);
            for (String each : NOT_AN_ACCOUNT) {
                if (each.equalsIgnoreCase(handle)) {
                    return false;
                }
            }
            if (!X.isOn()) {
                return false;
            }
            Logger.printInfo(() -> "x: opening @" + handle + " in the app");
            com.laurencedawson.reddit_sync.ui.activities.CasualActivity
                    .e1(context, X.feedFor(handle));
            return true;
        } catch (Throwable ex) {
            // Leaving the tap to Sync opens X in a browser, which is a worse outcome than
            // opening the mirror and a far better one than a link that does nothing.
            Logger.printInfo(() -> "x: could not open " + address + ": " + ex);
            return false;
        }
    }

    /** Where a mirrored post really is, which is what anybody else can open. */
    private static final String ON_X = "https://x.com/i/status/";

    /**
     * A thread of ours, as an address rather than as a fragment of one.
     *
     * <p><b>Matching only `/comments/<id>` replaced only that much of it.</b> Copying a
     * permalink handed back
     * `https://www.reddit.com/r/@Andieldufrensehttps://x.com/i/status/21058…` — the post's real
     * address pasted into the middle of ours, because everything in front of the fragment was
     * left exactly where it was. The whole thing is matched now, as the Instagram mirror
     * already did.
     *
     * <p>Sync builds several shapes out of one post -- the thread, the thread with a comment,
     * each with its own trailing parts -- so the id is the anchor and whatever follows it goes
     * with the match. A comment's own id carries the post's with a `z` after it, which is cut
     * off when the id is read back.
     */
    /** The post an address of ours came from, which it carries so that it can be read back. */
    private static final Pattern FROM_A_POST =
            Pattern.compile("[?&]" + X.FROM + "=(\\d+)");

    private static final Pattern OURS = Pattern.compile(
            "https?://[\\w.-]*reddit\\.com/r/[^/\\s]+/comments/(xt[0-9a-z]+)[^\\s]*");

    /**
     * @return The same text with any thread of ours replaced by the post's own address on X.
     *
     *         <p>A name of ours points at a post Reddit has never had, so handing one to
     *         somebody else gives them nothing. The handle is not in the name — only the id is —
     *         and X answers `/i/status/<id>` for any post whoever wrote it, so that is what is
     *         handed out.
     */
    public static String outwards(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String withoutServer = outwardsToTheInstance(text);
        try {
            Matcher found = OURS.matcher(withoutServer);
            StringBuffer rewritten = new StringBuffer(withoutServer.length());
            boolean any = false;
            while (found.find()) {
                String id = X.idIn(found.group(1));
                if (id == null) {
                    continue;
                }
                any = true;
                found.appendReplacement(rewritten, Matcher.quoteReplacement(ON_X + id));
            }
            if (!any) {
                return withoutServer;
            }
            found.appendTail(rewritten);
            Logger.printDebug(() -> "x: handed out X's own address instead");
            return rewritten.toString();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not rewrite what was shared: " + ex);
            return withoutServer;
        }
    }

    /**
     * @return The address with the reader's own instance taken out of it.
     *
     *         <p>A mirrored post's pictures and video are served by a server the reader runs,
     *         and Sync's <i>Copy link</i> hands that address out — which tells whoever receives
     *         it that they self-host and where. There is no address on X for a proxied picture,
     *         so what is handed out is the post it belongs to.
     */
    public static String outwardsToTheInstance(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return address;
        }
        try {
            String instance = X.instance();
            if (instance == null || instance.isEmpty() || !address.contains(instance)) {
                return address;
            }
            // Where the address says which post it came from, the post is what is handed out:
            // an address on the instance is the reader's own server, and the same address with
            // its host swapped is not anything at all.
            Matcher from = FROM_A_POST.matcher(address);
            if (from.find()) {
                Logger.printDebug(() -> "x: handed out the post rather than the media");
                return ON_X + from.group(1);
            }
            Logger.printDebug(() -> "x: kept the reader's own server out of what was shared");
            return address.replace(instance, "https://x.com");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not take the instance out: " + ex);
            return address;
        }
    }

    /** @return Whether this address names a post this bundle would mirror. */
    public static boolean isAPost(@Nullable String address) {
        return address != null && A_POST.matcher(address).find();
    }
}
