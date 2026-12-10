package app.morphe.extension.syncforreddit.http.x;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.http.ArchiveRequests;
import app.morphe.extension.syncforreddit.mirror.MirrorServer;
import app.morphe.extension.syncforreddit.mirrored.MirroredHandles;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers Sync's own request for a mirrored X post out of the reader's Shitter.
 *
 * <p>A link to a post is rewritten on the way in so that Sync asks Reddit about a thread whose
 * id carries the real one; this catches that request before it leaves and answers it with the
 * post, read off the instance and written in Reddit's shape.
 *
 * @noinspection unused
 */
public final class XPatch extends PatchedditInterceptor {
    static {
        // **Registered here as well as in the site's own class.** A site registers itself as
        // that class is first loaded, and nothing touches one until a request of its own is
        // answered — so anything asking the register earlier, such as a client being built at
        // startup, found nothing at all. Building this interceptor is the earliest moment the
        // site is certainly wanted.
        app.morphe.extension.syncforreddit.mirror.MirrorSites.register(XSite.IT);
    }

    /**
     * Long enough for an instance that is waking up. A mirrored post has nothing to show until
     * the instance answers, so giving up early shows a failure where waiting would have shown
     * the post.
     */
    private static final int LONG_ENOUGH = 20000;

    /** The path segment that says a request is about a thread rather than a feed. */
    private static final String COMMENTS = "comments";

    /** Where Sync asks Reddit about a post it already has, which opening a gallery does. */
    private static final String ABOUT_A_POST = "/api/info";

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();

        if (!url.host().endsWith("reddit.com")) {
            return chain.proceed(request);
        }

        String instance = X.instance();
        if (instance == null || !X.isOn()) {
            // Turned off, or no address: a reader in either position is in exactly the position
            // of a reader without the patch.
            return chain.proceed(request);
        }

        try {
            String id = threadAsked(url);
            if (id != null) {
                return thread(request, instance, id);
            }
            // A gallery is opened by asking Reddit about the post by id rather than using
            // what the app already holds, and a mirrored id is answered 404 -- so nothing
            // opens. Answered with the post itself, in the single-listing shape that endpoint
            // uses rather than the two a thread is read from.
            String about = infoAsked(url);
            if (about != null) {
                return oneListing(request, instance, about);
            }
            String who = aboutAsked(url);
            if (who != null) {
                return about(request, instance, who);
            }
            String feed = feedAboutAsked(url);
            if (feed != null) {
                return aboutFeed(request, instance, feed);
            }
            String whose = timelineAsked(url);
            if (whose != null) {
                return timeline(request, instance, whose);
            }
            if (isAWrite(url) && mentionsOurs(url)) {
                // An id of ours would otherwise be sent to Reddit about a post it has never
                // heard of. Sync is already told the post is archived, so this is the rest.
                Logger.printInfo(() -> "x: refused a write on a mirrored post");
                return refusedWrite(request);
            }
        } catch (Throwable ex) {
            // A throw here is a throw inside whatever the reader just tapped, so anything
            // unexpected leaves the request alone rather than taking the app down.
            Logger.printInfo(() -> "x: could not answer " + url + ": " + ex);
        }
        return chain.proceed(request);
    }

    /** @return The post id Sync is asking about, or null where it is asking about something else. */
    @Nullable
    private static String threadAsked(HttpUrl url) {
        String path = url.encodedPath();
        int at = path.indexOf("/comments/");
        if (at < 0) {
            return null;
        }
        String rest = path.substring(at + "/comments/".length());
        int slash = rest.indexOf('/');
        String named = slash < 0 ? rest : rest.substring(0, slash);
        if (named.endsWith(".json")) {
            named = named.substring(0, named.length() - ".json".length());
        }
        return X.isOurs(named) ? X.idIn(named) : null;
    }

    private static boolean isAWrite(HttpUrl url) {
        String path = url.encodedPath();
        for (String each : new String[]{
                "/api/vote", "/api/comment", "/api/editusertext", "/api/del", "/api/save",
                "/api/unsave", "/api/hide", "/api/unhide", "/api/report", "/api/sendreplies",
                "/api/follow_post", "/api/lock", "/api/unlock", "/api/subscribe",
        }) {
            if (path.contains(each)) {
                return true;
            }
        }
        return false;
    }

    private static boolean mentionsOurs(HttpUrl url) {
        String whole = url.toString();
        int at = whole.indexOf("xt");
        while (at >= 0) {
            int end = at;
            while (end < whole.length() && isNameLike(whole.charAt(end))) {
                end++;
            }
            if (X.isOurs(whole.substring(at, end))) {
                return true;
            }
            at = whole.indexOf("xt", at + 1);
        }
        return false;
    }

    private static boolean isNameLike(char letter) {
        return (letter >= '0' && letter <= '9') || (letter >= 'a' && letter <= 'z');
    }

    /** @return The post an `/api/info` request names, or null where it is a Reddit one. */
    @Nullable
    private static String infoAsked(HttpUrl url) {
        if (!url.encodedPath().contains(ABOUT_A_POST)) {
            return null;
        }
        String named = url.queryParameter("id");
        if (named == null) {
            return null;
        }
        int underscore = named.indexOf('_');
        String bare = underscore < 0 ? named : named.substring(underscore + 1);
        return X.isOurs(bare) ? X.idIn(bare) : null;
    }

    /** Answers one post on its own, which is the shape `/api/info` is read in. */
    private Response oneListing(Request request, String instance, String id)
            throws IOException, org.json.JSONException {
        String asked = X.postAt(instance, "i", id);
        ArchiveRequests.Said said;
        try {
            said = ArchiveRequests.getEvenIfRefused(asked, "text/html", LONG_ENOUGH, asTheReader());
        } catch (IOException ex) {
            Logger.printInfo(() -> "x: could not answer what Sync asked about " + id + ": " + ex);
            return served(request, XThreads.nothingToShow());
        }
        if (!said.answered()) {
            return served(request, XThreads.nothingToShow());
        }
        XStatus.Thread read = XStatus.read(said.body);
        if (read.post.isEmpty()) {
            return served(request, XThreads.nothingToShow());
        }
        Logger.printInfo(() -> "x: answered what Sync asked about " + id);
        return served(request, XThreads.onePost(instance, id, read));
    }

    /**
     * @return The account whose posts Sync is asking for, or null where it is a subreddit's.
     *
     *         <p>A mirrored feed is named with a leading `@`, which no subreddit can be, so the
     *         name itself says whose it is. A request naming a thread is the other branch's.
     */
    @Nullable
    private static String timelineAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 2) {
            return null;
        }
        String root = segments.get(0);

        // **A profile is asked for under `/user/`, not under `/r/`, and that is the whole of
        // why a mirrored account showed nothing.** Sync opens one by name rather than by
        // address — it builds `user###Overview###@handle###null` and asks Reddit for that
        // account's own listing — so a claim keyed on a feed path was never once reached, and
        // the screen fell through to Reddit, which answered that there was nothing there.
        if ("user".equals(root) || "u".equals(root)) {
            for (String each : segments) {
                String named = withoutSuffix(each);
                // The about has its own answer, and a profile's comments have none: a reply is
                // only ever read as part of the post it is under.
                if ("about".equals(named) || COMMENTS.equals(named)) {
                    return null;
                }
            }
            return handleIn(segments.get(1));
        }

        if (!"r".equals(root)) {
            return null;
        }
        for (String each : segments) {
            if (COMMENTS.equals(each)) {
                return null;
            }
        }
        return handleIn(segments.get(1));
    }

    /**
     * @return The account a <b>feed's</b> `about` names, or null where it is a subreddit's.
     *
     *         <p>`/r/@handle/about` is what Sync asks to find the picture a feed row draws
     *         beside each post, and it carries no `comments` — so without this it was read as a
     *         request for the feed itself and answered with a listing where Sync reads one
     *         subreddit.
     */
    @Nullable
    private static String feedAboutAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 3 || !"r".equals(segments.get(0))) {
            return null;
        }
        if (!"about".equals(withoutSuffix(segments.get(2)))) {
            return null;
        }
        return handleIn(segments.get(1));
    }

    /**
     * @return The account an `about` names, or null where it is a Reddit user's.
     *
     *         <p>Sync asks `/user/<name>/about` before it draws a profile, and answering it is
     *         what puts the picture, the name and the follower count on the screen. Without it
     *         the screen asks Reddit about an account it has never had.
     */
    @Nullable
    private static String aboutAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 3 || !"user".equals(segments.get(0))) {
            return null;
        }
        if (!"about".equals(withoutSuffix(segments.get(2)))) {
            return null;
        }
        String handle = handleIn(segments.get(1));
        // **Watched for either answer, and only here.** The header that follows is told by this
        // which word to write under the name, and the X mirror never said -- so a mirrored X
        // profile read `5596025 karma` where the Instagram mirror's read `997 followers`, for
        // the same kind of number in the same place. A Reddit profile opened after a mirrored
        // one must not inherit the wording either, which is why `false` is said as well.
        app.morphe.extension.syncforreddit.mirrored.MirroredProfiles.notice(handle != null);
        return handle;
    }

    /**
     * @return The handle inside a feed name of ours, or null where it is not one of this
     *         service's.
     *
     *         <p><b>The `@` says a mirror, and nothing says which mirror.</b> With both
     *         installed, each claimed every handle and whichever interceptor came first
     *         answered — so tapping the author of an X post asked Kittygram for an account it
     *         has never had, and the screen said *There doesn't seem to be anything here*.
     *         Measured as `instagram: asking who <handle> is` in the log of an X profile.
     *
     *         <p>So a handle is claimed only where a post carrying it was read from here.
     *         {@link MirroredHandles} is written as a thread or a timeline is built, which is
     *         the same moment the reader is given a name to tap. One nobody has is left to
     *         Reddit, exactly as before any of this existed.
     */
    @Nullable
    private static String handleIn(String named) {
        if (named == null || named.length() < 2 || named.charAt(0) != '@') {
            return null;
        }
        String handle = named.substring(1).trim();
        if (handle.isEmpty() || !MirroredHandles.mayBeClaimedBy(XSite.IT.keyPrefix(), handle)) {
            return null;
        }
        return handle;
    }

    /** @return The segment without the `.json` the app appends to some of what it asks. */
    private static String withoutSuffix(String segment) {
        int dot = segment.indexOf('.');
        return dot < 0 ? segment : segment.substring(0, dot);
    }

    private Response about(Request request, String instance, String handle)
            throws IOException, org.json.JSONException {
        String asked = X.timelineAt(instance, handle, null);
        Logger.printDebug(() -> "x: asking who " + handle + " is");

        XStatus.Timeline read = askFor(asked);
        if (read == null || read.who.handle.isEmpty()) {
            // **The handle and nothing else, rather than an empty listing.** A profile Sync
            // cannot read is a screen it stops building, so it never went on to ask for the
            // posts and the reader was shown a blank screen with nothing saying why. With a
            // profile it can read, the feed underneath explains itself.
            Logger.printInfo(() -> "x: nothing known about " + handle);
            return served(request, XThreads.nothingKnownAbout(handle));
        }
        Logger.printInfo(() -> "x: answered who " + handle + " is");
        return served(request, XThreads.about(instance, handle, read));
    }

    private Response aboutFeed(Request request, String instance, String handle)
            throws IOException, org.json.JSONException {
        String asked = X.timelineAt(instance, handle, null);
        Logger.printDebug(() -> "x: asking what the feed " + handle + " is");

        XStatus.Timeline read = askFor(asked);
        if (read == null || read.who.handle.isEmpty()) {
            // A feed's `about` is read as a subreddit, so it is answered as one — the handle
            // and nothing else, rather than the shape a profile's own `about` takes.
            Logger.printInfo(() -> "x: nothing known about the feed " + handle);
            XStatus.Timeline nothing = new XStatus.Timeline();
            nothing.who.handle = handle;
            return served(request, XThreads.aboutFeed(instance, handle, nothing));
        }
        Logger.printInfo(() -> "x: answered what the feed " + handle + " is");
        return served(request, XThreads.aboutFeed(instance, handle, read));
    }

    private Response timeline(Request request, String instance, String handle)
            throws IOException, org.json.JSONException {
        String cursor = request.url().queryParameter("after");
        String asked = X.timelineAt(instance, handle, cursor);
        Logger.printDebug(() -> "x: asking for what " + handle + " has posted"
                + (cursor == null ? "" : ", after " + cursor));

        String[] why = new String[1];
        XStatus.Timeline read = askFor(asked, why);
        if (read == null) {
            // **Said rather than left blank.** An empty feed is what Sync draws for an account
            // that has posted nothing, so a reader whose own server did not answer was shown
            // the same screen as a reader looking at an empty account — and as a reader whose
            // mirror is broken. A feed of Reddit's own by that name is not what was asked for
            // either, so proceeding is no answer.
            Logger.printInfo(() -> "x: " + handle + "\u2019s posts could not be shown");
            return served(request, XThreads.noPostsToShow(handle, reasonFor(why[0])));
        }
        return served(request, XThreads.timeline(instance, handle, read));
    }

    /** @return What that page says, or null where the instance would not give it. */
    @Nullable
    /**
     * How long a page an account's own screen is built from is worth keeping.
     *
     * <p><b>Opening one profile asks the instance for the same page three times.</b> Sync asks
     * `/user/<name>/about` before it draws the heading, `/r/<name>/about` for the picture a row
     * draws, and the listing itself for the posts — and all three are answered out of the one
     * page the instance serves for an account. Measured in the log as `asking who <handle> is`
     * followed by `asking for what <handle> has posted`, each a full fetch.
     *
     * <p>Long enough to cover the screen being built, and short enough that a reader who pulls
     * to refresh is answered afresh. The instance is somebody's own server, so asking it three
     * times for one screen is a cost it should not have to carry.
     */
    private static final long WORTH_KEEPING = 20_000L;

    private static final Map<String, Object[]> keptPages = new LinkedHashMap<String, Object[]>(
            8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object[]> eldest) {
            return size() > 4;
        }
    };

    private static synchronized XStatus.Timeline keptFor(String asked) {
        Object[] held = keptPages.get(asked);
        if (held == null) {
            return null;
        }
        if (System.currentTimeMillis() - (Long) held[1] > WORTH_KEEPING) {
            keptPages.remove(asked);
            return null;
        }
        return (XStatus.Timeline) held[0];
    }

    private static synchronized void keep(String asked, XStatus.Timeline read) {
        keptPages.put(asked, new Object[]{read, System.currentTimeMillis()});
    }

    private static XStatus.Timeline askFor(String asked) {
        return askFor(asked, new String[1]);
    }

    /**
     * @param why Filled in with what went wrong, so the screen can say it. An out parameter
     *            rather than a field, since an interceptor answers more than one request at a
     *            time and a field would hand one request's reason to another.
     */
    private static XStatus.Timeline askFor(String asked, String[] why) {
        XStatus.Timeline kept = keptFor(asked);
        if (kept != null) {
            Logger.printDebug(() -> "x: answered from the page already read");
            return kept;
        }
        try {
            ArchiveRequests.Said said =
                    ArchiveRequests.getEvenIfRefused(asked, "text/html", LONG_ENOUGH, asTheReader());
            if (!said.answered()) {
                Logger.printInfo(() -> "x: " + asked + " answered " + said.code);
                why[0] = "Your Shitter answered " + said.code + " for this account.";
                return null;
            }
            XStatus.Timeline read = XStatus.readTimeline(said.body);
            if (read != null) {
                keep(asked, read);
            }
            return read;
        } catch (IOException ex) {
            Logger.printInfo(() -> "x: could not reach the instance: " + ex);
            why[0] = "Your Shitter could not be reached.";
            return null;
        }
    }

    /** @return What to tell the reader, where nothing more exact was established. */
    private static String reasonFor(@Nullable String why) {
        return why == null ? "Your Shitter would not answer for this account." : why;
    }

    private Response thread(Request request, String instance, String id)
            throws IOException, org.json.JSONException {
        // The handle is not in what Sync asked, and Shitter does not need the right one: it
        // answers `/<anything>/status/<id>` for the post with that id.
        String asked = X.postAt(instance, "i", id);
        Logger.printDebug(() -> "x: asking for " + id);

        ArchiveRequests.Said said;
        try {
            said = ArchiveRequests.getEvenIfRefused(asked, "text/html", LONG_ENOUGH, asTheReader());
        } catch (IOException ex) {
            Logger.printInfo(() -> "x: " + instance + " would not answer: " + ex);
            return served(request, XThreads.couldNotBeShown(id,
                    "Your Shitter could not be reached. Check the address under "
                            + "Settings → Link handling, and that the device can reach it "
                            + "on this network."));
        }

        if (!said.answered()) {
            String why = XReasons.from(said.code, said.body);
            Logger.printInfo(() -> "x: " + id + " could not be shown: " + why.replace('\n', ' '));
            return served(request, XThreads.couldNotBeShown(id, why));
        }

        XStatus.Thread read = XStatus.read(said.body);
        if (read.post.isEmpty()) {
            // **What the instance said, where it said anything.** X refuses a post for reasons
            // worth passing on, and the page carries them in as many words -- *This post is
            // from a suspended account* among them. Telling a reader instead that there was no
            // post on the page is true and tells them nothing.
            String why = read.refusal.isEmpty()
                    ? "Your Shitter answered, but there was no post on the page. It may not "
                            + "have been able to fetch this one."
                    : read.refusal;
            Logger.printInfo(() -> "x: " + id + " was not given: " + why);
            return served(request, XThreads.couldNotBeShown(id, why));
        }

        String body = XThreads.thread(instance, id, read);
        // The pictures in the replies were started as the thread was parsed; waited for here,
        // where there is still time, so each is drawn in shape rather than standing as a card
        // naming the reader's own server. See MirroredMedia.
        app.morphe.extension.syncforreddit.mirrored.MirroredMedia.awaitShapes();
        Logger.printInfo(() -> "x: answered a thread for " + id + " with "
                + body.length() + " characters, " + read.replies.size() + " repl(ies)");
        return served(request, body);
    }

    /** @return The headers the instance is asked with, which is a password where it wants one. */
    @Nullable
    private static Map<String, String> asTheReader() {
        String authorization = MirrorServer.authorization(XSite.IT);
        if (authorization == null) {
            return null;
        }
        Map<String, String> headers = new HashMap<>(1);
        headers.put("Authorization", authorization);
        return headers;
    }

    private static Response served(Request request, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(ResponseBody.create(body, MediaType.parse("application/json")))
                .build();
    }

    private static Response refusedWrite(Request request) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(403)
                .message("Forbidden")
                .body(ResponseBody.create(
                        "{\"json\":{\"errors\":[[\"MIRRORED\",\"This post is mirrored from X. "
                                + "Open it there to reply or like.\",null]]}}",
                        MediaType.parse("application/json")))
                .build();
    }
}
