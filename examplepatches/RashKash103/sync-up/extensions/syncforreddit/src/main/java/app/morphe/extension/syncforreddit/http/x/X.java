package app.morphe.extension.syncforreddit.http.x;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.nio.charset.Charset;

import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirrored.MirroredHandles;

/**
 * What an X post is called inside Sync, and where to ask the reader's instance for one.
 *
 * <p>The same trick as the Instagram mirror: a post is given a name Sync will accept as a
 * Reddit thread's, with the real id written into it rather than remembered, so that a thread
 * survives the process going away — which it does on an account switch, and which a note held
 * in memory would not.
 */
public final class X {
    private X() {}

    /** What a thread of ours is named. Not `ig`, so the two mirrors can never be confused. */
    private static final String ID_PREFIX = "xt";

    /** Separates a comment's index from the thread it belongs to. Not a hex digit. */
    private static final char COMMENT_MARK = 'z';

    private static final Charset UTF_8 = Charset.forName("UTF-8");

    /** What a mirrored post says it came from. The reader's own instance is nobody's business. */
    static final String DOMAIN = "x.com";

    /** @return Whether the patch was applied at all. Overridden by the patch. */
    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** @return Whether an X link should be read in Sync. */
    public static boolean isOn() {
        return MirrorAddress.isOn(XSite.IT);
    }

    @Nullable
    public static String instance() {
        return MirrorAddress.instance(XSite.IT);
    }

    /**
     * @return Where to ask that instance for a post, with what it said under it.
     *
     *         <p><b>`proxyVideos` is asked for on every request.</b> Shitter only rewrites a
     *         picture or a video to its own `/pic/` and `/video/` addresses when that preference
     *         is on, and its default is off — so without this the page hands back
     *         `pbs.twimg.com` addresses and the reader's device fetches them straight from X,
     *         which is the whole of what a front end exists to avoid. The preference can be set
     *         per request because Shitter reads them from the query as well as from a cookie.
     */
    public static String postAt(String instance, String handle, String id) {
        return instance + "/" + Uri.encode(handle.isEmpty() ? "i" : handle)
                + "/status/" + Uri.encode(id) + "?proxyVideos=on";
    }

    /**
     * @return Where to ask that instance for an account's own posts.
     *
     *         <p>Asked with media proxying on for the same reason a post is: a page answered
     *         without it writes X's own hosts into the markup, and a video written that way
     *         cannot be turned back into a proxied path at all, since the instance signs those.
     */
    public static String timelineAt(String instance, String handle, @Nullable String cursor) {
        // **Asked in one case, because Sync asks in two.** The heading's `about` carries the
        // handle as the post wrote it and the listing carries it lowercased, so the same page
        // was fetched twice for one screen under two spellings — measured as `asking who
        // KhalidKhaleal is` beside `asking for what khalidkhaleal has posted`. X is not case
        // sensitive about a handle and neither is the instance, so one spelling is asked for
        // and what is drawn still comes from the page rather than from the request.
        String where = instance + "/" + Uri.encode(handle.toLowerCase(java.util.Locale.ROOT))
                + "?proxyVideos=on";
        return cursor == null || cursor.isEmpty()
                ? where
                : where + "&cursor=" + Uri.encode(cursor);
    }

    /**
     * What makes Sync read an address as a video.
     *
     * <p>Its classification is by host and never by what the file is — `Ly7/c;->u` is
     * `url.contains("v.redd.it")` — so the words are carried as the <i>name</i> of a parameter
     * the instance ignores, and the video itself is still fetched from the reader's own server.
     */
    private static final String READS_AS_VIDEO = "v.redd.it";

    /** Names the ending, which Sync reads with an `endsWith` and so must come last. */
    private static final String ENDS_IN = "sync-up";

    /** Names the post a proxied address belongs to. Ignored by the instance. */
    public static final String FROM = "sync-up-s";

    /**
     * @return A media address of the instance's own, carrying the post it belongs to.
     *
     *         <p><b>Everything Sync hands out has to be turnable back.</b> *Copy link* gives out
     *         the media address, which is the reader's own server -- and worse, Sync rebuilds an
     *         address it reads as a Reddit video, so what came out was
     *         `https://v.redd.it/0sP_…mp4%3Ftag=29/HLSPlaylist.m3u8`: neither theirs nor X's nor
     *         anything that resolves. The post's own id rides along as a parameter the instance
     *         ignores, so the whole thing can be turned back into the post on X with nothing
     *         remembered. The Instagram mirror carries its shortcode the same way and for the
     *         same reason.
     */
    public static String mediaAt(String instance, @Nullable String path, String id) {
        return mediaAt(instance, path, id, false);
    }

    /**
     * @param asVideo Whether Sync is to read this as a video rather than as a link to a site.
     */
    public static String mediaAt(String instance, @Nullable String path, String id,
                                 boolean asVideo) {
        String where = mediaAt(instance, path, asVideo);
        if (where.isEmpty() || id == null || id.isEmpty()) {
            return where;
        }
        // **In front of the ending, which has to stay last.** Sync reads the kind of file with
        // an `endsWith`, so a post id appended after the ending stops the address being media
        // at all -- measured in the harness as `?sync-up=.jpg&sync-up-s=…`, which is a picture
        // Sync would have drawn as a link to a website. The ending is opened with a `?` where
        // nothing else was written, so both spellings are looked for.
        int ending = where.lastIndexOf("&" + ENDS_IN + "=");
        if (ending < 0) {
            ending = where.lastIndexOf("?" + ENDS_IN + "=");
            if (ending >= 0) {
                // The `?` stays where it is and what follows becomes the second parameter.
                return where.substring(0, ending + 1) + FROM + "=" + Uri.encode(id)
                        + "&" + where.substring(ending + 1);
            }
            return where + (where.indexOf('?') < 0 ? "?" : "&") + FROM + "=" + Uri.encode(id);
        }
        return where.substring(0, ending) + "&" + FROM + "=" + Uri.encode(id)
                + where.substring(ending);
    }

    /** @return A media address of the instance's own, made absolute. */
    public static String mediaAt(String instance, @Nullable String path) {
        return mediaAt(instance, path, false);
    }

    /**
     * @return A media address of the instance's own, made absolute, <b>ending in the kind of
     *         file it is</b>.
     *
     *         <p><b>Sync decides what to draw by the ending, and the instance's own paths have
     *         none.</b> A photo is served from `/pic/orig/<escaped address>` and a video from a
     *         signed `/video/<hmac>/…`, so neither ends in anything Sync recognises — and what
     *         it does with an address it cannot read is draw a <i>website preview card</i> with
     *         the whole address written across it. Measured on a real thread: a reply carrying
     *         a gif read `GIF¹` over a grey card saying
     *         `(1) https://<the reader's own server>/pic/video.twimg.com%2F…`, which is both
     *         not a gif and a plain statement of where the reader's server is.
     *
     *         <p>So the ending is carried as a parameter the instance ignores, exactly as the
     *         Instagram mirror has always done — and <b>it stays last</b>, because the test is
     *         an `endsWith`: anything appended after it stops the address being media at all.
     *
     * @param asVideo Whether Sync is to read this as a video rather than as a picture. Its
     *                classification is by host rather than by what the file is, so the marker
     *                is a parameter named for the host Sync looks for.
     */
    public static String mediaAt(String instance, @Nullable String path, boolean asVideo) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        String where = whereItIs(instance, path);
        if (where.isEmpty()) {
            return "";
        }
        StringBuilder said = new StringBuilder(where);
        if (asVideo) {
            said.append(said.indexOf("?") < 0 ? '?' : '&').append(READS_AS_VIDEO).append("=1");
        }
        said.append(said.indexOf("?") < 0 ? '?' : '&')
                .append(ENDS_IN).append('=').append(endingOf(path, asVideo));
        return said.toString();
    }

    /**
     * @return What Sync is to read the file as, which is the ending of the path where it has
     *         one and the kind the page said otherwise.
     *
     *         <p>Only the endings Sync knows how to draw, so an unexpected one cannot talk it
     *         into treating a picture as something it is not. X serves its photos as jpeg and
     *         its videos and gifs as mp4, so those are what the two fallbacks are.
     */
    private static String endingOf(String path, boolean asVideo) {
        // **The query may be escaped rather than written**, because a signed media path of the
        // instance's carries the original address inside it: `/video/<hmac>/https%3A%2F%2F…
        // %2Fx.mp4%3Ftag=29` ends in `.mp4%3Ftag=29`, so reading only to a literal `?` found
        // no ending at all and called a video a picture.
        String bare = path;
        for (String query : new String[]{"?", "%3F", "%3f"}) {
            int at = bare.indexOf(query);
            if (at >= 0) {
                bare = bare.substring(0, at);
            }
        }
        int dot = bare.lastIndexOf('.');
        int slash = bare.lastIndexOf('/');
        if (dot > slash && dot < bare.length() - 1) {
            String ending = bare.substring(dot).toLowerCase(java.util.Locale.ROOT);
            for (String each : new String[]{".jpg", ".jpeg", ".png", ".webp", ".gif", ".mp4"}) {
                if (ending.equals(each)) {
                    return ending;
                }
            }
        }
        return asVideo ? ".mp4" : ".jpg";
    }

    /** @return The address on the instance, before anything of ours is written onto it. */
    private static String whereItIs(String instance, String path) {
        if (!path.startsWith("http")) {
            return instance + path;
        }
        // **Never hand Sync an address on X's own media hosts.** Glide would fetch it straight
        // from X with the reader's own connection, which is the whole of what a front end
        // exists to avoid -- and an account's own page writes its picture that way rather than
        // as a proxied path, unlike the pictures on a post. Turned back into the instance's own
        // `/pic/` form, which takes the path after the host with its slashes escaped.
        for (String host : THEIR_MEDIA) {
            int at = path.indexOf(host);
            if (at >= 0) {
                String rest = path.substring(at + host.length());
                while (rest.startsWith("/")) {
                    rest = rest.substring(1);
                }
                return instance + "/pic/" + Uri.encode(rest, "");
            }
        }
        return path;
    }

    /**
     * The hosts X serves pictures from, which nothing of ours may point the app at.
     *
     * <p>`video.twimg.com` is here for completeness and is not reachable this way: the
     * instance signs a video path rather than taking it verbatim, so a video that is not
     * already written as a proxied path cannot be recovered.
     */
    private static final String[] THEIR_MEDIA = {
            "pbs.twimg.com", "abs.twimg.com", "video.twimg.com",
    };

    // region Names Sync will accept

    /** @return What this bundle calls a post with this id, which is what Sync is handed. */
    public static String idFor(String id) {
        StringBuilder written = new StringBuilder(ID_PREFIX);
        for (byte each : id.getBytes(UTF_8)) {
            written.append(Character.forDigit((each >> 4) & 0xF, 16));
            written.append(Character.forDigit(each & 0xF, 16));
        }
        return written.toString();
    }

    /** @return The post id inside one of our names, or null where it is not one of ours. */
    @Nullable
    public static String idIn(@Nullable String named) {
        if (named == null || !named.startsWith(ID_PREFIX)) {
            return null;
        }
        String hex = named.substring(ID_PREFIX.length());
        int mark = hex.indexOf(COMMENT_MARK);
        if (mark >= 0) {
            hex = hex.substring(0, mark);
        }
        if (hex.isEmpty() || hex.length() % 2 != 0) {
            return null;
        }
        StringBuilder read = new StringBuilder(hex.length() / 2);
        for (int at = 0; at < hex.length(); at += 2) {
            int high = Character.digit(hex.charAt(at), 16);
            int low = Character.digit(hex.charAt(at + 1), 16);
            if (high < 0 || low < 0) {
                return null;
            }
            read.append((char) ((high << 4) + low));
        }
        return read.toString();
    }

    /** @return A name for the nth thing said under a post, which Sync reads as a comment. */
    public static String commentIdFor(String id, int nth) {
        return idFor(id) + COMMENT_MARK + nth;
    }

    /** @return Whether this is a name of ours. */
    public static boolean isOurs(@Nullable String named) {
        return named != null && named.startsWith(ID_PREFIX) && idIn(named) != null;
    }

    /**
     * @return What stands in for the subreddit, which is the account's own handle.
     *
     *         <p>Noting it as the service's is the whole of what lets a profile be opened
     *         later: a handle is a handle on either service, so with both mirrors installed
     *         each claimed every `@name` and whichever interceptor came first answered. This is
     *         the one place a mirrored feed name is minted, so it is the one place to say whose
     *         it is.
     */
    public static String feedFor(String handle) {
        MirroredHandles.note(XSite.IT.keyPrefix(), handle);
        return "@" + handle;
    }

    // endregion
}
