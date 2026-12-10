package app.morphe.extension.syncforreddit.http.instagram;

import android.content.Context;

import androidx.annotation.Nullable;

import com.laurencedawson.reddit_sync.ui.activities.CasualActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import okhttp3.HttpUrl;

/**
 * Turns a link to an Instagram post into a link to a thread, so that Sync opens it itself.
 *
 * <p>There is no new screen and no new activity in any of this. Sync already opens any address
 * carrying {@code /comments/} as a thread — it is how every Reddit link in a body is followed —
 * so a mirrored post only has to be named like one. {@link InstagramPatch} then answers the
 * request that follows.
 *
 * <p>The subreddit written into the address is a placeholder: what a reader actually sees under
 * the post is the {@code subreddit} field of the answer, which carries the author's handle. Only
 * the id in the path matters here, and the shortcode is encoded into it rather than remembered.
 *
 * @noinspection unused
 */
public final class InstagramLinks {
    private static final String A_THREAD = "https://www.reddit.com/r/instagram/comments/";

    /** Where an account is opened, which is a feed of ours and so is answered by the instance. */
    private static final String A_FEED = "https://www.reddit.com/r/@";

    /** Instagram's own address for a post, which is what anybody else can actually open. */
    private static final String INSTAGRAM = "https://www.instagram.com/p/";

    /** Cheap to ask before the pattern, since almost nothing handed out carries it. */
    private static final String OUR_PATH = "/comments/ig";

    /** Cheap to ask before the pattern below. */
    private static final String PROXIED = "/mediaproxy?url=";

    /**
     * A picture served by the reader's own instance, which carries the post it belongs to. The
     * whole address is matched, since what follows is a long encoded one of Instagram's own and
     * handing any part of it over would still name the instance.
     */
    private static final Pattern PROXY = Pattern.compile(
            "https?://[^\\s]*?/mediaproxy\\?url=[^\\s]*?[?&]sync-up-p=([A-Za-z0-9_-]+)[^\\s]*");

    /**
     * An address of ours, wherever it sits in whatever is being handed out.
     *
     * <p>Sync builds several shapes from the same post — the thread, the thread with a comment,
     * each with its own trailing parts — so the whole address is matched and replaced rather
     * than any one of them being written down. The id itself is the anchor, since nothing but
     * this bundle mints one.
     */
    private static final Pattern OURS = Pattern.compile(
            "https?://[\\w.-]*reddit\\.com/r/[^/\\s]+/comments/(ig[0-9a-f]+)(?:z\\d+)?[^\\s]*");

    /** The hosts Instagram serves a post from. */
    private static final String[] HOSTS = {"instagram.com", "instagr.am", "ddinstagram.com"};

    /** The segments a post's address can sit behind. A reel is a post with a player. */
    private static final String[] KINDS = {"p", "reel", "reels", "tv"};

    private InstagramLinks() {}

    /**
     * Called with every address Sync is about to open, before it decides what to do with it.
     *
     * @return The address to open instead, or the one given where this is not an Instagram post
     *         or the reader has set no instance of their own. Never null and never throwing:
     *         this sits in front of every link the app opens, so a mistake here would be a
     *         mistake on all of them.
     */
    public static String rewrite(@Nullable String address) {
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
            String shortcode = postIn(address);
            if (shortcode == null) {
                // **An account is not rewritten, it is opened.** There is no address that
                // reaches a mirrored feed: `LinkHelper` does not recognise an `@` in a
                // subreddit address, and `reddit.com/user/@name` opens Sync's own browser
                // showing reddit.com — measured both ways. So a tapped account is handed to
                // Sync's own way in instead, which takes a name rather than an address.
                // `opensAccount` does that, from the hook that answers the tap.
                return address;
            }
            // Asked only once a post is recognised, so a reader who has not turned this on
            // pays nothing for having the patch and their links behave exactly as before.
            if (!Instagram.isOn()) {
                return address;
            }

            String opened = A_THREAD + Instagram.idFor(shortcode) + "/_/";
            Logger.printInfo(() -> "instagram: opening " + shortcode + " as a thread");
            return opened;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not read " + address + ": " + ex);
            return address;
        }
    }

    /**
     * @return Whether this address is a thread of ours.
     *
     *         <p>Asked of whatever an activity was started with, so that a screen can know it
     *         is showing a mirror before the post has arrived — the address carries the id and
     *         the post does not exist yet.
     */
    public static boolean isOurThread(@Nullable String address) {
        return address != null && address.contains(OUR_PATH);
    }

    /**
     * Called as a link is tapped, before Sync decides what to do with it.
     *
     * @return Whether this bundle has opened it, in which case Sync must do nothing more.
     *
     *         <p><b>An account cannot be reached by address at all.</b> Sync opens a profile
     *         by name, and the two addresses that look as though they ought to work do not:
     *         `reddit.com/r/@name` is not recognised as a subreddit and `reddit.com/user/@name`
     *         opens Sync's own browser showing reddit.com, both measured on a device. So a
     *         mention is answered here rather than rewritten, by handing the handle to the
     *         same entry point the author row uses.
     *
     *         <p>Everything that is not an Instagram account, and everything at all where no
     *         instance is set, is left to Sync — so a reader without the feature keeps the
     *         behaviour they had, which is that the address goes to Instagram's own app.
     */
    public static boolean opensAccount(@Nullable Context context, @Nullable String address) {
        if (context == null || address == null || address.isEmpty()) {
            return false;
        }
        try {
            String handle = profileIn(address);
            if (handle == null || !Instagram.isOn()) {
                return false;
            }
            Logger.printInfo(() -> "instagram: opening @" + handle + " in the app");
            CasualActivity.e1(context, Instagram.feedFor(handle));
            return true;
        } catch (Throwable ex) {
            // Leaving the tap to Sync hands the address to Instagram, which is a worse outcome
            // than opening the mirror and a far better one than a link that does nothing.
            Logger.printInfo(() -> "instagram: could not open " + address + ": " + ex);
            return false;
        }
    }

    /**
     * Called with anything Sync is about to hand out — to the clipboard, or to another app.
     *
     * <p>A mirrored post is named like a Reddit thread so that Sync will open it, and that name
     * is useless to anybody else: it points at a post Reddit has never had. Whatever is being
     * shared or copied therefore has ours swapped back for Instagram's own address, which is
     * the thing the reader means when they share what they are looking at.
     *
     * <p>Sync offers several of them — the permalink, the comments, the link itself — and they
     * are built in different places, but all of them end up in one of five methods on its own
     * helper, so this is asked once on each rather than guessed at per menu entry.
     *
     * @return The same text with any address of ours replaced. Anything else is returned
     *         untouched, which is almost always: an id of ours cannot occur by accident.
     */
    public static String outwards(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        // A picture's address points at the reader's own instance, and Sync's Copy link hands
        // that out. Replaced first, since it is the one that would say where their server is.
        String withoutServer = withoutTheInstance(text);
        if (!withoutServer.contains(OUR_PATH)) {
            return withoutServer;
        }
        text = withoutServer;
        try {
            Matcher found = OURS.matcher(text);
            StringBuffer rewritten = new StringBuffer(text.length());
            boolean any = false;
            while (found.find()) {
                String shortcode = Instagram.shortcodeIn(found.group(1));
                if (shortcode == null) {
                    continue;
                }
                any = true;
                found.appendReplacement(rewritten,
                        Matcher.quoteReplacement(INSTAGRAM + shortcode + "/"));
            }
            if (!any) {
                return text;
            }
            found.appendTail(rewritten);
            Logger.printDebug(() -> "instagram: handed out Instagram's own address instead");
            return rewritten.toString();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not rewrite what was shared: " + ex);
            return text;
        }
    }

    /**
     * @return The same text with any address pointing at the reader's own instance replaced by
     *         Instagram's own.
     *
     *         <p>This is the one that matters for privacy rather than for tidiness. Sync's
     *         <i>Copy link</i> hands out a post's address, and for a mirrored post that is the
     *         picture as served by the instance — so copying it would tell whoever it reached
     *         that the reader runs a server, and where. The post it belongs to is written into
     *         the address itself when it is built, so this needs nothing remembered.
     */
    private static String withoutTheInstance(String text) {
        if (!text.contains(PROXIED)) {
            return text;
        }
        try {
            Matcher found = PROXY.matcher(text);
            StringBuffer rewritten = new StringBuffer(text.length());
            boolean any = false;
            while (found.find()) {
                String shortcode = found.group(1);
                if (shortcode == null || shortcode.isEmpty()) {
                    continue;
                }
                any = true;
                found.appendReplacement(rewritten,
                        Matcher.quoteReplacement(INSTAGRAM + shortcode + "/"));
            }
            if (!any) {
                return text;
            }
            found.appendTail(rewritten);
            Logger.printDebug(() -> "instagram: kept the instance out of what was handed over");
            return rewritten.toString();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not take the instance out: " + ex);
            return text;
        }
    }

    /**
     * Called where Sync is about to let an address out of the app, which is what *Open in
     * browser* reaches.
     *
     * <p><b>Not the same answer as sharing.</b> Sharing is for somebody else, so it hands over
     * Instagram's own address — the only one they can open. Opening in a browser is for the
     * reader themselves, and sending them to Instagram would undo the point of having an
     * instance: the post is shown by their own server instead, which is also the one place the
     * comments they were just reading came from.
     *
     * <p>Falls back to Instagram's address where no instance is set, since by then there is
     * nothing of the reader's own to send them to.
     */
    public static String outwardsToTheInstance(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return address;
        }
        try {
            String shortcode = oursIn(address);
            if (shortcode == null) {
                return address;
            }
            String instance = Instagram.instance();
            if (instance == null) {
                return outwards(address);
            }
            String opened = instance + "/p/" + shortcode + "/";
            Logger.printDebug(() -> "instagram: opening " + shortcode + " on the instance");
            return opened;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "instagram: could not send that to the instance: " + ex);
            return address;
        }
    }

    /**
     * @return The post an address of ours is about, whether it names a thread of ours or a
     *         picture served by the instance, or null where it is somebody else's address.
     */
    @Nullable
    private static String oursIn(String address) {
        Matcher thread = OURS.matcher(address);
        if (thread.find()) {
            String shortcode = Instagram.shortcodeIn(thread.group(1));
            if (shortcode != null) {
                return shortcode;
            }
        }
        Matcher picture = PROXY.matcher(address);
        return picture.find() ? picture.group(1) : null;
    }

    /** The same for the methods Sync declares in terms of a {@link CharSequence}. */
    public static CharSequence outwards(@Nullable CharSequence text) {
        if (text == null) {
            return text;
        }
        String rewritten = outwards(text.toString());
        return rewritten == null ? text : rewritten;
    }

    /**
     * @return The post this address names, or null where it names none. Instagram writes a post
     *         as {@code /p/<shortcode>} and also as {@code /<username>/p/<shortcode>}, with
     *         reels and the retired {@code /tv/} alongside.
     */
    @Nullable
    static String postIn(String address) {
        HttpUrl url = HttpUrl.parse(address.startsWith("http") ? address : "https://" + address);
        if (url == null || !isInstagram(url.host())) {
            return null;
        }

        for (int each = 0; each + 1 < url.pathSegments().size(); each++) {
            if (!isKind(url.pathSegments().get(each))) {
                continue;
            }
            String shortcode = url.pathSegments().get(each + 1);
            return isShortcode(shortcode) ? shortcode : null;
        }
        return null;
    }

    /**
     * @return The account an address names, or null where it names none.
     *
     *         <p>Instagram writes an account as the whole of the path, so anything with more
     *         than one segment is something else — a post, a reel, the explore page. The few
     *         names Instagram keeps for itself are not accounts either.
     */
    @Nullable
    static String profileIn(String address) {
        HttpUrl url = HttpUrl.parse(address.startsWith("http") ? address : "https://" + address);
        if (url == null || !isInstagram(url.host())) {
            return null;
        }
        // **A trailing slash leaves an empty last segment**, so `/nasa/` is two of them and
        // not one. Counting without allowing for that is why a mention opened a browser.
        List<String> named = new ArrayList<>();
        for (String each : url.pathSegments()) {
            if (!each.isEmpty()) {
                named.add(each);
            }
        }
        if (named.size() != 1) {
            return null;
        }
        String handle = named.get(0);
        // A username, not a shortcode: the two alphabets differ in both directions, and asking
        // the wrong one left every handle with a period in it to open in a browser.
        if (!InstagramCaptions.isHandle(handle) || isReserved(handle)) {
            return null;
        }
        return handle;
    }

    /** Paths of Instagram's own that are not somebody's account. */
    private static boolean isReserved(String segment) {
        for (String each : new String[]{
                "p", "reel", "reels", "tv", "explore", "accounts", "direct", "stories",
                "about", "developer", "legal", "privacy", "terms", "web", "challenge",
        }) {
            if (each.equalsIgnoreCase(segment)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInstagram(String host) {
        String named = host.toLowerCase(Locale.ROOT);
        for (String each : HOSTS) {
            if (named.equals(each) || named.endsWith("." + each)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isKind(String segment) {
        for (String each : KINDS) {
            if (each.equals(segment)) {
                return true;
            }
        }
        return false;
    }

    /** Instagram's own alphabet for the part of an address that names a post. */
    private static boolean isShortcode(String segment) {
        if (segment.isEmpty() || segment.length() > 64) {
            return false;
        }
        for (int each = 0; each < segment.length(); each++) {
            char letter = segment.charAt(each);
            boolean allowed = (letter >= 'a' && letter <= 'z')
                    || (letter >= 'A' && letter <= 'Z')
                    || (letter >= '0' && letter <= '9')
                    || letter == '-' || letter == '_';
            if (!allowed) {
                return false;
            }
        }
        return true;
    }
}
