package app.morphe.extension.syncforreddit.http.instagram;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.HashMap;
import java.net.HttpURLConnection;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.http.ArchiveRequests;
import app.morphe.extension.syncforreddit.mirror.MirrorServer;
import app.morphe.extension.syncforreddit.http.comments.FixMoreCommentsPatch;
import app.morphe.extension.syncforreddit.mirrored.MirroredHandles;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers Sync's own requests for a post that is really on Instagram.
 *
 * <p>Sync draws whatever Reddit-shaped JSON reaches it, so a mirrored post is not a view of ours
 * at all: a link is rewritten into a thread address, Sync asks Reddit for that thread, and this
 * answers instead, out of the reader's own Kittygram. A tap on the name under such a post asks
 * for that author's feed, and this answers that too, so reading through works rather than
 * stopping at the post it started from.
 *
 * <p><b>Reddit is never asked.</b> A thread of ours names a post that does not exist there, so
 * the request is answered without being passed on: proceeding would spend a round trip to be
 * told 404, and on a listing it would hand back somebody else's subreddit.
 *
 * <p><b>Nothing may be written.</b> A vote, a save or a reply carrying one of our ids would be
 * sent to Reddit about a post it has never heard of. Every write naming one is refused here and
 * the reader is pointed at Instagram's own app, which is the only place the thing they are
 * looking at can actually be acted on.
 *
 * @noinspection unused
 */
public class InstagramPatch extends PatchedditInterceptor {
    static {
        // **Registered here as well as in the site's own class.** A site registers itself as
        // that class is first loaded, and nothing touches one until a request of its own is
        // answered — so anything asking the register earlier, such as a client being built at
        // startup, found nothing at all. Building this interceptor is the earliest moment the
        // site is certainly wanted.
        app.morphe.extension.syncforreddit.mirror.MirrorSites.register(InstagramSite.IT);
    }

    /** What Sync's own thread requests look like, which is how one of ours is recognised. */
    private static final String COMMENTS = "comments";

    /** Where Sync asks for what is below the comments it already has. */
    private static final String MORE_COMMENTS = "/api/morechildren";

    /** Where Sync asks Reddit about a post it already has. */
    private static final String ABOUT_A_POST = "/api/info";

    /**
     * How long to wait on the instance.
     *
     * <p>Longer than the archives are given, and deliberately: a mirrored post has nothing to
     * show until this answers, so giving up early shows a failure where waiting shows the post.
     * The instance has to ask Instagram in turn, which is not always quick.
     */
    private static final int LONG_ENOUGH = 15_000;

    /** The write endpoints Sync has, each of which takes a thing's full name. */
    private static final String[] WRITES = {
            "/api/vote", "/api/comment", "/api/editusertext", "/api/del", "/api/save",
            "/api/unsave", "/api/hide", "/api/unhide", "/api/report", "/api/sendreplies",
            "/api/follow_post", "/api/lock", "/api/unlock", "/api/marknsfw", "/api/unmarknsfw",
            "/api/spoiler", "/api/unspoiler", "/api/set_subreddit_sticky", "/api/subscribe",
    };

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

        String instance = Instagram.instance();
        if (instance == null || !Instagram.isOn()) {
            // Turned off, or no address, so the whole feature is off: a reader in either
            // position is in exactly the position of a reader without the patch.
            return chain.proceed(request);
        }

        try {
            Refusal refused = writeOf(request);
            if (refused != null) {
                Logger.printInfo(() -> "instagram: refused " + refused.endpoint
                        + " on a mirrored post");
                InstagramActions.cannotBeActedOn(refused.shortcode);
                return refusedWrite(request);
            }

            String shortcode = threadAsked(url);
            if (shortcode != null) {
                return thread(request, instance, shortcode);
            }

            String about = infoAsked(url);
            if (about != null) {
                return oneListing(request, instance, about);
            }

            String[] page = moreAsked(request);
            if (page != null) {
                return more(request, instance, page[0], page[1]);
            }

            String who = aboutAsked(url);
            if (who != null) {
                return about(request, instance, who);
            }

            String handle = timelineAsked(url);
            if (handle == null) {
                handle = profileAsked(url);
            }
            if (handle != null) {
                return timeline(request, instance, handle);
            }
        } catch (Throwable ex) {
            // A throw here is a throw inside whatever the reader just tapped, so anything
            // unexpected leaves the request to Reddit rather than taking the app down.
            Logger.printInfo(() -> "instagram: could not answer " + url.encodedPath() + ": " + ex);
            return chain.proceed(request);
        }

        return chain.proceed(request);
    }

    // region What is being asked for

    /**
     * @return The post a thread request names, or null where it is an ordinary Reddit thread.
     *
     *         <p>Sync asks for {@code /r/<sub>/comments/<id>/_/…}, so the id follows the
     *         "comments" segment. The shortcode is read back out of the id itself rather than
     *         looked up, so this works after the process has been away.
     */
    @Nullable
    private static String threadAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        for (int each = 0; each + 1 < segments.size(); each++) {
            if (COMMENTS.equals(segments.get(each))) {
                return Instagram.shortcodeIn(withoutSuffix(segments.get(each + 1)));
            }
        }
        return null;
    }

    /**
     * @return The author a feed request names, or null where it is an ordinary subreddit.
     *
     *         <p>Only a handle a thread has already been built for. Sync reads `subreddit` and
     *         has nothing beside it, so what is drawn under a mirrored post is also what is
     *         asked for, and an Instagram handle cannot be told from a subreddit sharing its
     *         name. Claiming only what this process minted keeps that to the session in which
     *         the reader opened such a post.
     */
    @Nullable
    private static String timelineAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 2 || !"r".equals(segments.get(0))) {
            return null;
        }
        for (String each : segments) {
            // A thread under the same name is the other branch's to answer.
            if (COMMENTS.equals(each)) {
                return null;
            }
        }
        return oursIn(segments.get(1));
    }

    /**
     * @return The post an `/api/info` request names, or null where it is a Reddit one.
     *
     *         <p>Sync asks Reddit about a post by id in a few places rather than using what it
     *         already has — opening a gallery is one, which is how this was found: tapping a
     *         mirrored carousel asked `api/info.json?id=t3_…` and was answered 404, so nothing
     *         opened. Answered with the post itself, in the listing shape that endpoint uses.
     */
    @Nullable
    private static String infoAsked(HttpUrl url) {
        if (!url.encodedPath().contains(ABOUT_A_POST)) {
            return null;
        }
        return Instagram.shortcodeIn(withoutKind(url.queryParameter("id")));
    }

    /**
     * @return The post and the cursor a "load more comments" names, or null where it is an
     *         ordinary Reddit one.
     *
     *         <p>Sync draws its own <i>Loading…</i> at the foot of a thread and asks
     *         `/api/morechildren` for what is below it, which is how the rest of a mirrored
     *         post's comments arrive. Both the post and the cursor travel in what it sends, so
     *         nothing is remembered between the two requests.
     */
    @Nullable
    private static String[] moreAsked(Request request) {
        if (!request.url().encodedPath().endsWith(MORE_COMMENTS)) {
            return null;
        }
        String shortcode = Instagram.shortcodeIn(
                withoutKind(FixMoreCommentsPatch.asked(request, "link_id")));
        if (shortcode == null) {
            return null;
        }
        String children = FixMoreCommentsPatch.asked(request, "children");
        if (children == null) {
            return null;
        }
        for (String each : children.split(",")) {
            String cursor = Instagram.cursorIn(each.trim());
            if (cursor != null) {
                return new String[]{shortcode, cursor};
            }
        }
        return null;
    }

    /**
     * @return The account a profile request names, or null where it is a Reddit user's.
     *
     *         <p>A mirrored post's author is written with an `@` in front, which Reddit cannot
     *         have in a username, so tapping one asks for a profile that could never exist.
     *         Answered with that account's own posts instead, which is what the reader meant —
     *         and what a tap on the name under the post already reaches.
     */
    @Nullable
    private static String profileAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 2) {
            return null;
        }
        String root = segments.get(0);
        if (!"user".equals(root) && !"u".equals(root)) {
            return null;
        }
        // The about has its own answer; a profile's comments have none, since Instagram keeps
        // no such listing and filling it with the wrong thing is worse than leaving it.
        for (String each : segments) {
            String named = withoutSuffix(each);
            if ("about".equals(named) || "comments".equals(named)) {
                return null;
            }
        }
        return oursIn(segments.get(1));
    }

    /**
     * @return The handle inside a feed name, where a post carrying it was read from <i>this</i>
     *         service, and null otherwise.
     *
     *         <p><b>The `@` says a mirror, and nothing says which mirror.</b> With both
     *         installed, each claimed every handle and whichever interceptor came first
     *         answered — so tapping the author of an <b>X</b> post asked Kittygram for an
     *         account it has never had, and the screen said *There doesn't seem to be anything
     *         here*. Measured as `instagram: asking who <handle> is` against an X profile.
     *
     *         <p>{@link MirroredHandles} is written as a thread or a timeline is built, which
     *         is the same moment the reader is given a name to tap, so the ordinary way in is
     *         always noted. A handle nobody has is left to Reddit, as it was before any of this
     *         existed.
     */
    @Nullable
    private static String oursIn(String named) {
        String handle = Instagram.handleIn(named);
        if (handle == null
                || !MirroredHandles.mayBeClaimedBy(InstagramSite.IT.keyPrefix(), handle)) {
            return null;
        }
        return handle;
    }

    /**
     * @return The account a profile's `about` names, or null where it is a Reddit user's. This
     *         is what the profile screen asks first, and leaving it unanswered is what made a
     *         mirrored account's screen say it could not load.
     */
    @Nullable
    private static String aboutAsked(HttpUrl url) {
        List<String> segments = url.pathSegments();
        if (segments.size() < 3) {
            return null;
        }
        String root = segments.get(0);
        if (!"user".equals(root) && !"u".equals(root)) {
            return null;
        }
        if (!"about".equals(withoutSuffix(segments.get(2)))) {
            return null;
        }
        String handle = oursIn(segments.get(1));
        // Watched for either answer: the header that follows is told by this which word to use,
        // and a Reddit profile opened after a mirrored one must not inherit it.
        Instagram.noticeProfile(handle != null);
        return handle;
    }

    /** @return What this request would write and about what, or null where it writes nothing. */
    @Nullable
    private static Refusal writeOf(Request request) {
        if (!"POST".equalsIgnoreCase(request.method())) {
            return null;
        }
        String path = request.url().encodedPath();
        String endpoint = null;
        for (String each : WRITES) {
            if (path.endsWith(each) || path.contains(each + "/")) {
                endpoint = each;
                break;
            }
        }
        if (endpoint == null) {
            return null;
        }

        // What is being acted on travels in the body as a full name, and the body can only be
        // read through a library the app keeps under another name — so it is asked of the url
        // instead, where Sync also carries it, and of the thread this request belongs to.
        for (String named : new String[]{
                request.url().queryParameter("id"),
                request.url().queryParameter("thing_id"),
                request.url().queryParameter("parent"),
                request.url().queryParameter("sr_name"),
        }) {
            String shortcode = Instagram.shortcodeIn(withoutKind(named));
            if (shortcode != null) {
                return new Refusal(endpoint, shortcode);
            }
        }
        return null;
    }

    // endregion

    // region Answering

    /** What the profile screen is told about a mirrored account. */
    private static Response about(Request request, String instance, String handle)
            throws IOException, JSONException {
        String asked = Instagram.timelineAt(instance, handle, null);
        Logger.printDebug(() -> "instagram: asking who " + handle + " is");

        ArchiveRequests.Said said =
                ArchiveRequests.getEvenIfRefused(asked, "application/json", LONG_ENOUGH, asTheReader());
        if (!said.answered()) {
            Logger.printInfo(() -> "instagram: nothing known about " + handle);
            return served(request, InstagramThreads.nothingToShow());
        }

        String body = InstagramThreads.about(instance, handle, new JSONObject(said.body));
        Logger.printInfo(() -> "instagram: answered who " + handle + " is");
        return served(request, body);
    }

    /**
     * @return The headers the instance is asked with, which is a password where it asks for one
     *         and nothing at all where it does not.
     *
     *         <p>An instance a reader runs is very often behind something asking for one, since
     *         publishing an Instagram front end with nothing in front of it invites everybody
     *         else's traffic and the rate limit that comes with it.
     */
    @Nullable
    private static Map<String, String> asTheReader() {
        String authorization = MirrorServer.authorization(InstagramSite.IT);
        if (authorization == null) {
            return null;
        }
        Map<String, String> headers = new HashMap<>(1);
        headers.put("Authorization", authorization);
        return headers;
    }

    /** The post alone, in the single-listing shape `/api/info` answers in. */
    private static Response oneListing(Request request, String instance, String shortcode)
            throws IOException, JSONException {
        String asked = Instagram.postAt(instance, shortcode, null);
        ArchiveRequests.Said said = ArchiveRequests.getEvenIfRefused(asked, "application/json", LONG_ENOUGH, asTheReader());
        if (!said.answered()) {
            return served(request, InstagramThreads.nothingToShow());
        }
        String body = InstagramThreads.thread(instance, shortcode, new JSONArray(said.body), true);
        Logger.printInfo(() -> "instagram: answered what Sync asked about " + shortcode);
        return served(request, body);
    }

    private static Response thread(Request request, String instance, String shortcode)
            throws IOException, JSONException {
        String cursor = request.url().queryParameter("after");
        String asked = Instagram.postAt(instance, shortcode, cursor);

        Logger.printDebug(() -> "instagram: asking for " + shortcode);

        // Asked in a way that keeps a refusal's own words. An instance explains itself — not
        // found, rate-limited, blocked — and letting the request fall through to Reddit instead
        // would have Sync draw `Error loading page: 404`, which says nothing whatever.
        ArchiveRequests.Said said;
        try {
            said = ArchiveRequests.getEvenIfRefused(asked, "application/json", LONG_ENOUGH, asTheReader());
        } catch (IOException ex) {
            Logger.printInfo(() -> "instagram: " + instance + " would not answer: " + ex);
            return served(request,
                    InstagramThreads.couldNotBeShown(shortcode, InstagramReasons.UNREACHABLE));
        }

        if (!said.answered()) {
            String why = InstagramReasons.from(said.code, said.body);
            Logger.printInfo(() -> "instagram: " + shortcode + " could not be shown: "
                    + why.replace('\n', ' '));
            return served(request, InstagramThreads.couldNotBeShown(shortcode, why));
        }

        String body = InstagramThreads.thread(instance, shortcode, new JSONArray(said.body));

        Logger.printInfo(() -> "instagram: answered a thread for " + shortcode + " with "
                + body.length() + " characters");
        return served(request, body);
    }

    /** The next page of a mirrored post's comments, in the shape the old endpoint answered. */
    private static Response more(Request request, String instance, String shortcode,
                                 String cursor) throws IOException, JSONException {
        String asked = Instagram.postAt(instance, shortcode, cursor);
        Logger.printDebug(() -> "instagram: asking for more comments on " + shortcode);

        ArchiveRequests.Said said = ArchiveRequests.getEvenIfRefused(asked, "application/json", LONG_ENOUGH, asTheReader());
        if (!said.answered()) {
            // Nothing more rather than an error: the reader has the comments they already had,
            // and a thread that stops loading reads better than one that says it failed.
            Logger.printInfo(() -> "instagram: no more comments on " + shortcode + ": "
                    + said.code);
            return served(request, InstagramThreads.noMore());
        }

        String body = InstagramThreads.moreComments(instance, shortcode,
                new JSONArray(said.body));
        Logger.printInfo(() -> "instagram: answered more comments on " + shortcode + " with "
                + body.length() + " characters");
        return served(request, body);
    }

    private static Response timeline(Request request, String instance, String handle)
            throws IOException, JSONException {
        String cursor = request.url().queryParameter("after");
        String asked = Instagram.timelineAt(instance, handle, cursor);

        Logger.printDebug(() -> "instagram: asking for what " + handle + " has posted");
        ArchiveRequests.Said said = ArchiveRequests.getEvenIfRefused(asked, "application/json", LONG_ENOUGH, asTheReader());
        if (!said.answered()) {
            // An empty feed rather than Reddit's subreddit of the same name, which is what
            // proceeding would hand back and is not what the reader asked for.
            String why = InstagramReasons.from(said.code, said.body);
            Logger.printInfo(() -> "instagram: " + handle + "'s posts could not be shown: "
                    + why.replace('\n', ' '));
            return served(request, InstagramThreads.nothingToShow());
        }
        String body = InstagramThreads.timeline(instance, handle, new JSONObject(said.body));

        Logger.printInfo(() -> "instagram: answered " + handle + "'s own posts with "
                + body.length() + " characters");
        return served(request, body);
    }

    /**
     * Answers a write without sending it anywhere.
     *
     * <p>Shaped as Sync's own success, because the alternative is worse: an error here is drawn
     * as the app having failed, when what has actually happened is that the reader asked for
     * something that cannot exist. What they are told instead is said by
     * {@link InstagramActions}, which offers to open the post where it can be acted on.
     */
    private static Response refusedWrite(Request request) {
        return served(request, "{\"json\": {\"errors\": [], \"data\": {}}}");
    }

    private static Response served(Request request, String body) {
        return new Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(HttpURLConnection.HTTP_OK)
                .message("OK")
                .header("Content-Type", "application/json")
                .body(ResponseBody.create(body, MediaType.get("application/json")))
                .build();
    }

    // endregion

    private static String withoutSuffix(String segment) {
        int dot = segment.indexOf('.');
        return dot < 0 ? segment : segment.substring(0, dot);
    }

    @Nullable
    private static String withoutKind(@Nullable String fullName) {
        if (fullName == null) {
            return null;
        }
        int underscore = fullName.indexOf('_');
        return underscore < 0 ? fullName : fullName.substring(underscore + 1);
    }

    /** What was refused, and about which post, so the reader can be told where to go instead. */
    private static final class Refusal {
        final String endpoint;
        final String shortcode;

        Refusal(String endpoint, String shortcode) {
            this.endpoint = endpoint;
            this.shortcode = shortcode;
        }
    }
}
