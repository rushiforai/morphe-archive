package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Fills Reddit's own replies with content Reddit hides or no longer serves (ADR 0019), so Reddit's own screens draw it:
 * thread comments, profiles and archived community feeds. Replies it cannot read pass unchanged.
 */
final class RecoveryInterceptor implements Interceptor {
    private static final String LOG_TAG = "TweakboxRecover";
    /** Replies whose structure is logged once, to build the next recovery surfaces. */
    private static final Set<String> SHAPES = new HashSet<>(Arrays.asList(
            "UserProfileDetails", "SubredditInfoByName", "SubredditFeedSdui", "SubmittedPostsFeedSdui", "PostsByIds",
            "GetSubredditSettings", "SubmittedComments"));
    /** How long a thread waits for the archive before Reddit's own placeholders are shown. */
    private static final long THREAD_WAIT_MS = 2500;
    /** Reading a whole archived thread takes longer; it is read once per post and session. */
    private static final long DISCOVER_WAIT_MS = 5000;
    private static final long PROFILE_WAIT_MS = 12000;
    /** Extra source pages read when a replayed search page holds none of the author's rows. */
    private static final int MAX_EMPTY_SEARCH_PAGES = 2;
    private static final long MAX_REPLY_BYTES = 8L * 1024 * 1024;
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final ExecutorService WORK = workers();

    /** Absorb one short burst of overlapping detail and comment reads without unbounded work. */
    private static ExecutorService workers() {
        final int concurrency = 6;
        java.util.concurrent.ThreadPoolExecutor pool = new java.util.concurrent.ThreadPoolExecutor(
                concurrency, concurrency, 30, TimeUnit.SECONDS,
                new java.util.concurrent.ArrayBlockingQueue<>(concurrency), runnable -> {
                    Thread thread = new Thread(runnable, "tweakbox-recover");
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }
    private static final Set<String> SHAPED = Collections.synchronizedSet(new HashSet<>());

    static boolean isolatedRead(String op) {
        if (ThreadRecovery.OPERATIONS.contains(op))
            return archiveOn(ExtraFeatures.RECOVER_THREADS) || archiveOn(ExtraFeatures.DISCOVER);
        return ActivityRecovery.enabled(op);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        String op = SignedOutInterceptor.operation(request);
        String host = request.url().host();
        if (op == null || !request.url().isHttps()
                || (!"gql-fed.reddit.com".equals(host) && !"cf.gql-fed.reddit.com".equals(host))) {
            return chain.proceed(request);
        }
        if (PersonalListCapture.enabled(op)) {
            String owner = PersonalLists.owner();
            if (owner == null) return route(chain, request, op);
            long revision = PersonalLists.historyRevision();
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            Response response = route(chain, request, op);
            PersonalListCapture.observe(owner, op, (JSONObject) read[1], response, revision);
            return response;
        }
        return route(chain, request, op);
    }

    private Response route(Chain chain, Request request, String op) throws IOException {
        if ("SearchComments".equals(op) && ArchivePages.enabled()) {
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            JSONObject vars = (JSONObject) read[1];
            String scope = ArchivedCommentSearch.scope(vars);
            Archive owner = Archive.session();
            ArchiveComments.Held held = scope == null ? null : ArchiveComments.cached(scope);
            if (held != null && owner.active()) {
                try {
                    final Request searchRequest = request;
                    final JSONObject searchVars = vars;
                    final Archive searchOwner = owner;
                    final ArchiveComments.Held searchHeld = held;
                    AuthorIcons icons = AuthorIcons.forRequest(chain, searchRequest);
                    JSONObject result = icons.run(() -> ArchivedCommentSearch.reply(searchHeld, searchVars,
                            (post, from) -> searchOwner.active()
                                    ? searchOwner.threadFrom(post, from, ArchiveComments.CHUNK_PAGES) : null, icons));
                    if (result != null && owner.active()) {
                        return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1)
                                .code(200).message("OK").header("Cache-Control", "no-store")
                                .body(ResponseBody.create(result.toString(), JSON)).build();
                    }
                } catch (Exception failure) {
                    if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
                    Log.w(LOG_TAG, "Archived comment search unavailable");
                }
            }
        }
        if ("DynamicSearch".equals(op)) {
            return search(chain, request);
        }
        if (ArchivePages.COMMENTS.equals(op) || ArchivePages.THREAD.equals(op)) {
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            if (ArchivePages.local(op, (JSONObject) read[1])) return localComments(chain, request, op, (JSONObject) read[1]);
        }
        if (NsfwPolicy.OPERATION.equals(op) && (ExtraFeatures.archive() || PersonalListOptions.enabled(PersonalLists.HISTORY)
                || PersonalListOptions.enabled(PersonalLists.SAVED))) {
            Archive owner = Archive.session();
            Response response = chain.proceed(request);
            try {
                JSONObject preferences = readJson(response);
                if (owner == Archive.session()) NsfwPolicy.read(preferences);
            } catch (Exception unreadable) {
                // Keep Reddit's default of blurring NSFW media.
            }
            return response;
        }
        if (ArchivePages.OPERATIONS.contains(op)) {
            return ArchivePages.enabled() ? archivePage(chain, request, op)
                    : chain.proceed(request);
        }
        if (CommunityPages.OPERATIONS.contains(op)) {
            return CommunityPages.enabled() && Archive.session().active() ? communityPage(chain, request, op)
                    : chain.proceed(request);
        }
        boolean activity = ActivityRecovery.handles(op);
        boolean diagnose = SHAPES.contains(op) && on(ExtraFeatures.SHAPES);
        boolean recover = isolatedRead(op);
        JSONObject variables = null;
        JSONObject payload = null;
        if (!recover && !diagnose && !ActivityRecovery.feed(op)) return chain.proceed(request);
        Archive archive = Archive.session();
        if (activity) {
            RequestBody body = request.body();
            if (body != null && !body.isOneShot() && !body.isDuplex() && body.contentLength() <= 256 * 1024) {
                try {
                    byte[] raw = TweakboxNetwork.requestBytes(body);
                    request = request.newBuilder()
                            .method(request.method(), RequestBody.create(raw, body.contentType()))
                            .build();
                    payload = parseJsonBytes(raw);
                    variables = payload == null ? null : payload.optJSONObject("variables");
                } catch (Exception unreadable) {
                    Log.w(LOG_TAG, "Request body unreadable for " + op + " (" + unreadable.getClass().getSimpleName() + ")");
                }
            }
            String resume = FeedPacing.resume(op, variables);
            if (resume != null) {
                // Try again after a scan that found nothing: carry on where it stopped.
                try {
                    variables.put("after", resume);
                } catch (org.json.JSONException invalid) {
                    throw new IOException("Feed cursor unreadable", invalid);
                }
                request = jsonRequest(request, payload.toString());
            }
            if (ActivityRecovery.feed(op) && variables != null && variables.optString("after", "").startsWith(ProfileRecovery.CURSOR)) {
                // Never send a local cursor to Reddit, even after disabling the archive or changing accounts.
                return continuation(chain, request, archive, op, variables, recover);
            }
        }
        boolean useAnonymous = false;
        if (activity && recover && (ActivityRecovery.POSTS.equals(op) || ProfileRecovery.COMMENTS.equals(op))) {
            String target = ActivityRecovery.name(op, variables);
            useAnonymous = target != null && archive.activity.isViewerBlocked(target);
        }
        Response original;
        if (useAnonymous) {
            Response anon = SignedOutInterceptor.anonymous(chain, request);
            original = anon != null ? anon : chain.proceed(request);
        } else {
            original = chain.proceed(request);
        }
        if (!recover && !diagnose) return original;
        try {
            JSONObject reply = readJson(original);
            if (reply == null) return original;
            if (recover && ActivityRecovery.USER.equals(op) && !reply.has("errors")
                    && ActivityHeaders.viewerBlocked(reply.optJSONObject("data"))) {
                String blockedName = ActivityRecovery.name(op, variables);
                if (blockedName != null) {
                    archive.activity.markViewerBlocked(blockedName);
                    // Close the live stream before issuing a second call on the same OkHttp chain.
                    original = withBody(original, reply.toString());
                    Response anon = SignedOutInterceptor.anonymous(chain, request);
                    if (anon != null && anon.code() == 200) {
                        JSONObject anonReply = readJson(anon);
                        if (anonReply != null && !anonReply.has("errors") && anonReply.has("data")) {
                            original.close();
                            original = anon;
                            reply = anonReply;
                        } else {
                            anon.close();
                        }
                    } else if (anon != null) {
                        anon.close();
                    }
                }
            }
            if (diagnose) {
                String shape = ReplyShape.of(reply.optJSONObject("data"));
                synchronized (SHAPED) {
                    if (SHAPED.size() < 32 && SHAPED.add(op + shape)) Log.i(LOG_TAG, "Shape " + op + " " + shape);
                }
            }
            if (!recover || !reply.has("data") || Archive.session() != archive) return original;
            if (reply.has("errors")) {
                // Only replace a failed elements field for an already confirmed archived community or account. Reddit
                // refuses a suspended account's Posts feed with FORBIDDEN, which the archive page replaces.
                String target = variables == null ? null : ActivityRecovery.name(op, variables);
                boolean community = ActivityRecovery.FEED.equals(op)
                        && archive.activity.archivedCommunity(target) != null && missingElements(reply, "subredditV3");
                boolean account = ActivityRecovery.POSTS.equals(op)
                        && archive.activity.archivedAccount(target) != null && missingElements(reply, "profileFeed");
                if (!archive.active() || !(community || account)) return original;
                reply.remove("errors");
            }
            if (activity) {
                final JSONObject vars = variables;
                final JSONObject data = reply.optJSONObject("data");
                if (diagnose && vars != null && ActivityRecovery.feed(op)) {
                    JSONObject context = vars.optJSONObject("feedContextInput");
                    Log.i(LOG_TAG, "Feed " + op + " sort=" + vars.optString("sort") + " time="
                            + vars.optString("time") + " layout=" + (context == null ? "" : context.optString("layout"))
                            + " after=" + !vars.isNull("after"));
                }
                AuthorIcons icons = AuthorIcons.forRequest(chain, request);
                Future<Boolean> work = WORK.submit(() -> icons.run(() -> archive == Archive.session()
                        && ActivityRecovery.enabled(op) && archive.activity.apply(archive, op, vars, data)));
                boolean changed = work.get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
                if (archive == Archive.session() && ActivityRecovery.enabled(op) && payload != null
                        && FeedPacing.emptyWithMore(op, data)) {
                    final JSONObject sent = payload;
                    final boolean anonymous = useAnonymous;
                    final Request base = request;
                    FeedPacing.fill(op, vars, data,
                            cursor -> nextFeedPage(chain, base, archive, op, sent, cursor, icons, anonymous));
                    changed = true;
                }
                if (!changed || archive != Archive.session() || !ActivityRecovery.enabled(op)) return original;
                return withBody(original, reply.toString());
            } else if (!archive.active() || !threads(archive, AuthorIcons.forRequest(chain, request),
                    reply.optJSONObject("data"), op)) {
                return original;
            }
            return archive.active() ? withBody(original, reply.toString()) : original;
        } catch (FeedPacing.Paused paused) {
            original.close();
            throw paused;
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Recovery skipped for " + op + " (" + failed.getClass().getSimpleName() + ")");
            return original;
        }
    }

    /** Whether every error is Reddit refusing {@code parent.elements} for a reason other than age or legal limits. */
    static boolean missingElements(JSONObject reply, String parent) {
        JSONObject data = reply.optJSONObject("data");
        JSONObject scope = data == null ? null : data.optJSONObject(parent);
        if (scope == null || !scope.has("elements") || !scope.isNull("elements")) return false;
        org.json.JSONArray errors = reply.optJSONArray("errors");
        if (errors == null || errors.length() == 0) return false;
        for (int i = 0; i < errors.length(); i++) {
            JSONObject error = errors.optJSONObject(i);
            org.json.JSONArray path = error == null ? null : error.optJSONArray("path");
            if (path == null || !parent.equals(path.optString(0))
                    || !"elements".equals(path.optString(1))) return false;
            String reason = error.toString().toLowerCase(java.util.Locale.ROOT);
            if (reason.contains("legal") || reason.contains("age_restricted") || reason.contains("quarantin")
                    || reason.contains("age_verification") || reason.contains("mature")) return false;
        }
        return true;
    }

    private static Response search(Chain chain, Request request) throws IOException {
        Archive owner = Archive.session();
        boolean profilesOn = ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
        boolean communitiesOn = CommunityPages.enabled();
        Object[] read = readPayload(request, "DynamicSearch");
        request = (Request) read[0];
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest((JSONObject) read[1]);
        String mergedCursor = searchCursor((JSONObject) read[1]);
        if (SearchStreams.isCursor(mergedCursor)) {
            return mergedPage(chain, request, owner, (JSONObject) read[1], spec, mergedCursor);
        }
        if (spec != null && spec.isReplayCursor()) {
            return searchContinuation(chain, request, owner, spec, profilesOn);
        }
        if (!profilesOn && !communitiesOn) return chain.proceed(request);
        Response original = chain.proceed(request);
        if (owner != Archive.session() || (spec == null && !owner.activity.hasSearchData())) return original;
        try {
            JSONObject reply = readJson(original);
            NativeSearch search = NativeSearch.parse(reply);
            if (on(ExtraFeatures.SHAPES)) Log.i(LOG_TAG, "DynamicSearch HTTP " + original.code()
                    + (search == null ? " unchanged" : search.comments ? " comments" : search.media ? " media" : " posts")
                    + " spec=" + (spec != null) + (spec == null && read[1] != null
                    ? " keys=" + NativeSearchReplay.filterKeys((JSONObject) read[1]) : ""));
            if (search == null || !search.enabled()) return original;
            if (spec != null && (spec.hasOtherScope || search.community
                    || !search.name.equalsIgnoreCase(spec.author))) return original;
            boolean replayed = false;
            if (profilesOn && spec != null && !spec.hasOtherScope && (spec.supportedPane() || spec.unknownPane())
                    && spec.querySupported() && (spec.after == null || spec.after.isEmpty()) && !search.community) {
                NativeSearchReplay.RequestSpec resolved = spec.unknownPane()
                        ? spec.withPane(search.comments ? "comments" : search.media ? "media" : "posts") : spec;
                ActivityIndex index = owner.activity.index(resolved.author);
                boolean blocked = owner.activity.searchesSignedOut(resolved.author);
                boolean hiddenProfile = index.filtered || blocked;
                if (!index.unavailable && (NativeSearchReplay.shouldReplay(resolved, hiddenProfile)
                        || !search.hasResults())) {
                    original = withBody(original, reply.toString());
                    Request unscopedReq = jsonRequest(request,
                            NativeSearchReplay.buildUnscopedPayload(resolved, null).toString());
                    Response unscopedResp = blocked ? SignedOutInterceptor.anonymous(chain, unscopedReq)
                            : chain.proceed(unscopedReq);
                    if (unscopedResp != null) {
                        try {
                            JSONObject unscopedReply = readJson(unscopedResp);
                            Set<String> seen = new HashSet<>();
                            Set<String> hidden = new HashSet<>();
                            // A profile that hides nothing keeps Reddit's empty state and never gets hidden badges.
                            if (unscopedReply != null && NativeSearchReplay.spliceIntoScoped(reply, unscopedReply,
                                    resolved, seen, hiddenProfile ? hidden : null, !hiddenProfile)) {
                                NativeSearchReplay.saveShell(owner, resolved, reply);
                                for (String id : hidden) ActivityBadges.mark(id, ActivityBadges.Kind.HIDDEN);
                                replayed = true;
                                if (on(ExtraFeatures.SHAPES)) {
                                    Log.i(LOG_TAG, "DynamicSearch replay " + resolved.pane + " count=" + seen.size()
                                            + " next=" + NativeSearchReplay.hasNextPage(reply));
                                }
                            } else if (on(ExtraFeatures.SHAPES)) {
                                Log.i(LOG_TAG, "DynamicSearch replay-miss HTTP=" + unscopedResp.code()
                                        + " diag=" + NativeSearchReplay.diagnose(unscopedReply, resolved));
                            }
                        } finally {
                            unscopedResp.close();
                        }
                    }
                }
            }
            final boolean liveHandled = replayed;
            NativeSearch target = liveHandled ? NativeSearch.parse(reply) : search;
            AuthorIcons icons = AuthorIcons.forRequest(chain, request);
            ActivityIndex scoped = target == null ? null : owner.activity.existing(target.name, target.community);
            boolean publicLookup = target != null && !target.community && !liveHandled && scoped != null
                    && !scoped.unavailable && (scoped.filtered || owner.activity.searchesSignedOut(target.name));
            SearchStreams.Live live = liveSource(chain, request, owner, (JSONObject) read[1], spec);
            boolean firstPage = mergedCursor == null || mergedCursor.isEmpty();
            boolean supplemented = target != null && target.enabled() && read[1] != null && firstPage
                    && icons.run(() -> SearchStreams.first(reply, target, owner, live, liveHandled, publicLookup,
                    target.nsfwAllowed()));
            if ((replayed || supplemented) && owner == Archive.session() && search.enabled()) {
                if (on(ExtraFeatures.SHAPES) && supplemented) Log.i(LOG_TAG, "DynamicSearch supplemented");
                return withBody(original, reply.toString());
            } else if (on(ExtraFeatures.SHAPES) && search.media) {
                Log.i(LOG_TAG, "DynamicSearch media unchanged " + ReplyShape.of(reply.optJSONObject("data")));
            }
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Search supplement skipped (" + failed.getClass().getSimpleName() + ")");
        }
        return original;
    }

    /** The {@code after} option of a DynamicSearch payload, or null. */
    private static String searchCursor(JSONObject payload) {
        JSONObject vars = payload == null ? null : payload.optJSONObject("variables");
        JSONArray options = vars == null ? null : vars.optJSONArray("options");
        for (int i = 0; options != null && i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option != null && "after".equalsIgnoreCase(option.optString("key")) && !option.isNull("value")) {
                return option.optString("value");
            }
        }
        return null;
    }

    /** A copy of the payload asking Reddit for the page after {@code after}. */
    private static JSONObject withCursor(JSONObject payload, String after) throws org.json.JSONException {
        JSONObject copy = new JSONObject(payload.toString());
        JSONObject vars = copy.getJSONObject("variables");
        JSONArray options = vars.optJSONArray("options");
        if (options == null) vars.put("options", options = new JSONArray());
        boolean set = false;
        for (int i = 0; i < options.length(); i++) {
            JSONObject option = options.optJSONObject(i);
            if (option != null && "after".equalsIgnoreCase(option.optString("key"))) {
                option.put("value", after);
                set = true;
            }
        }
        if (!set) options.put(new JSONObject().put("key", "after").put("value", after));
        return copy;
    }

    /** Reddit's next page for a merged search: the replayed unscoped stream, or the scoped search itself. */
    private static SearchStreams.Live liveSource(Chain chain, Request request, Archive owner, JSONObject payload,
                                                 NativeSearchReplay.RequestSpec spec) {
        return after -> {
            if (after.startsWith(NativeSearchReplay.CURSOR_PREFIX)) {
                if (spec == null) throw new IOException("Replay cursor without a profile scope");
                NativeSearchReplay.RequestSpec cursor = spec.withAfter(after);
                String pane = cursor.cursorPane();
                return replayPage(chain, request, owner, !pane.isEmpty() && cursor.unknownPane() ? cursor.withPane(pane)
                        : cursor);
            }
            if (payload == null) throw new IOException("Search request unreadable");
            try (Response response = chain.proceed(jsonRequest(request, withCursor(payload, after).toString()))) {
                JSONObject reply = readJson(response);
                if (reply == null) throw new IOException("Search page HTTP " + response.code());
                return reply;
            } catch (org.json.JSONException invalid) {
                throw new IOException("Search request unreadable", invalid);
            }
        };
    }

    /** A later page of a merged search. Its cursor names a stored stream and never reaches Reddit. */
    private static Response mergedPage(Chain chain, Request request, Archive owner, JSONObject payload,
                                       NativeSearchReplay.RequestSpec spec, String cursor) throws IOException {
        JSONObject page;
        try {
            AuthorIcons icons = AuthorIcons.forRequest(chain, request);
            SearchStreams.Live live = liveSource(chain, request, owner, payload, spec);
            page = icons.run(() -> SearchStreams.next(cursor, owner, live));
        } catch (IOException failed) {
            Log.w(LOG_TAG, "Search page failed (" + failed.getClass().getSimpleName() + ")");
            throw failed;
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IOException("Search page failed", failed);
        }
        if (page == null) {
            if (spec == null) throw new IOException("Search stream expired");
            try {
                page = NativeSearchReplay.emptyTerminal(null, spec);
            } catch (org.json.JSONException invalid) {
                throw new IOException("Cannot build empty search page", invalid);
            }
        }
        return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                .header("Cache-Control", "no-store").body(ResponseBody.create(page.toString(), JSON)).build();
    }

    /**
     * One page of the replayed unscoped stream for a {@code tbx_ds:} cursor, filtered to the author and rewritten
     * into the profile's scoped shell. Throws so Reddit keeps the cursor and offers its own retry.
     */
    private static JSONObject replayPage(Chain chain, Request request, Archive owner,
                                         NativeSearchReplay.RequestSpec resolved) throws IOException {
        JSONObject shell = NativeSearchReplay.loadShell(owner, resolved);
        String after = resolved.realAfter();
        for (int attempt = 0; ; attempt++) {
            boolean blocked = owner.activity.searchesSignedOut(resolved.author);
            Request unscopedReq;
            try {
                unscopedReq = jsonRequest(request, NativeSearchReplay.buildUnscopedPayload(resolved, after).toString());
            } catch (org.json.JSONException invalid) {
                throw new IOException("Search request unreadable", invalid);
            }
            Response unscopedResp = blocked ? SignedOutInterceptor.anonymous(chain, unscopedReq) : chain.proceed(unscopedReq);
            if (unscopedResp == null) throw new IOException("Signed-out session unavailable");
            try {
                JSONObject reply = readJson(unscopedResp);
                if (reply == null) throw new IOException("Search page HTTP " + unscopedResp.code());
                String sourceNext = NativeSearchReplay.sourceNextCursor(reply);
                Set<String> seen = new HashSet<>();
                if (!NativeSearchReplay.rewriteContinuation(reply, shell, resolved, seen)) {
                    throw new IOException("Unexpected search page");
                }
                if (seen.isEmpty() && sourceNext != null && attempt < MAX_EMPTY_SEARCH_PAGES) {
                    // A page without the author's rows is not the end of the author's results.
                    after = sourceNext;
                    continue;
                }
                if (on(ExtraFeatures.SHAPES)) {
                    Log.i(LOG_TAG, "DynamicSearch replay-next " + resolved.pane + " count=" + seen.size()
                            + " next=" + NativeSearchReplay.hasNextPage(reply) + " skipped=" + attempt);
                }
                return reply;
            } catch (org.json.JSONException invalid) {
                throw new IOException("Unexpected search page", invalid);
            } finally {
                unscopedResp.close();
            }
        }
    }

    /** Page-2+ continuation for a replayed unscoped DynamicSearch stream. Never sends tbx_ds: to scoped search. */
    private static Response searchContinuation(Chain chain, Request request, Archive owner,
                                               NativeSearchReplay.RequestSpec spec, boolean profilesOn)
            throws IOException {
        String cursorPane = spec.cursorPane();
        NativeSearchReplay.RequestSpec resolved = !cursorPane.isEmpty() && spec.unknownPane()
                ? spec.withPane(cursorPane) : spec;
        JSONObject shell = NativeSearchReplay.loadShell(owner, resolved);
        if (profilesOn && !resolved.hasOtherScope && resolved.supportedPane() && resolved.querySupported()
                && owner == Archive.session()) {
            // A failed page throws so Reddit keeps the cursor and offers its own retry; an empty terminal
            // page here would end the list for good after one rate limit or timeout.
            try {
                JSONObject reply = replayPage(chain, request, owner, resolved);
                return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200)
                        .message("OK").header("Cache-Control", "no-store")
                        .body(ResponseBody.create(reply.toString(), JSON)).build();
            } catch (IOException failed) {
                Log.w(LOG_TAG, "Search continuation failed (" + failed.getClass().getSimpleName() + ")");
                throw failed;
            }
        }
        try {
            JSONObject terminal = NativeSearchReplay.emptyTerminal(shell, resolved);
            return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Cache-Control", "no-store").body(ResponseBody.create(terminal.toString(), JSON)).build();
        } catch (org.json.JSONException invalid) {
            throw new IOException("Cannot build empty search page", invalid);
        }
    }

    private static Request jsonRequest(Request base, String json) {
        return base.newBuilder()
                .removeHeader("Content-Encoding")
                .removeHeader("Content-Length")
                .method(base.method(), RequestBody.create(json, JSON))
                .build();
    }

    /** Fills deleted and removed comments of a live thread from the archive. Returns whether any changed. */
    private static boolean threads(Archive archive, AuthorIcons icons, JSONObject data, String op) throws Exception {
        if (data == null || !(archiveOn(ExtraFeatures.RECOVER_THREADS) || archiveOn(ExtraFeatures.DISCOVER))) return false;
        ThreadRecovery.Plan plan = ThreadRecovery.plan(data);
        if (plan.postId == null) return false;
        boolean find = archiveOn(ExtraFeatures.DISCOVER)
                && plan.commentCount >= 0 && plan.commentCount <= Archive.DISCOVER_MAX_COMMENTS;
        boolean fill = archiveOn(ExtraFeatures.RECOVER_THREADS) && !plan.gaps.isEmpty();
        if (!fill && !find) return false;
        String label = label("recovered_marker");
        boolean wholePost = !ArchivePages.THREAD.equals(op);
        // Each archive question runs on its own, so a slow or refused one never discards the others' answers.
        java.util.List<String> keys = plan.ids();
        boolean missing = false;
        for (String key : keys) if (!archive.answered(Archive.Kind.COMMENT, key)) { missing = true; break; }
        Future<Map<String, JSONObject>> ids = fill && missing
                ? submit(() -> archive.byIds(Archive.Kind.COMMENT, keys)) : null;
        long[] range = fill && plan.template != null ? plan.window() : null;
        Future<List<JSONObject>> window = range == null ? null
                : submit(() -> archive.threadWindow(plan.postId, range[0], range[1], 3));
        Future<List<JSONObject>> thread = find ? submit(() -> archive.discoveryThread(plan.postId)) : null;
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(find ? DISCOVER_WAIT_MS : THREAD_WAIT_MS);
        int changed = 0;
        Map<String, JSONObject> fetched = within(ids, deadline);
        List<JSONObject> nearby = within(window, deadline);
        List<JSONObject> discovered = within(thread, deadline);
        archive.rememberThread(plan.postId, nearby);
        archive.rememberThread(plan.postId, discovered);
        Map<String, JSONObject> known = null;
        if (fill) {
            // Re-read after waiting, including answers from other requests or a saturated executor.
            known = archive.knownComments(keys);
            if (fetched != null) fetched.forEach(known::putIfAbsent);
        }
        java.util.Set<String> authors = new java.util.LinkedHashSet<>();
        if (known != null) for (JSONObject record : known.values()) addLookupAuthor(authors, record);
        if (find && discovered != null) for (JSONObject record : discovered) addLookupAuthor(authors, record);
        if (!authors.isEmpty()) icons.prefetch(authors);
        if (fill) changed += ThreadRecovery.apply(plan, known, nearby != null ? nearby : discovered, label, icons);
        if (find) changed += ThreadRecovery.discover(plan, discovered, label, wholePost, icons);
        return changed > 0 && archive.active();
    }

    private static void addLookupAuthor(java.util.Set<String> authors, JSONObject record) {
        String author = record == null ? "" : record.optString("author", "");
        if (!ArchiveModel.deletedName(author)) authors.add(author);
    }

    private static <T> Future<T> submit(java.util.concurrent.Callable<T> work) {
        try {
            return WORK.submit(work);
        } catch (java.util.concurrent.RejectedExecutionException busy) {
            return null;
        }
    }

    /** The answer if it arrives before {@code deadline} (System.nanoTime), else null; the work goes on and caches. */
    private static <T> T within(Future<T> work, long deadline) throws InterruptedException {
        if (work == null) return null;
        try {
            return work.get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
        } catch (java.util.concurrent.TimeoutException | java.util.concurrent.ExecutionException late) {
            return null;
        }
    }

    /** Posts Reddit no longer serves: its post lookups, page header and comments, filled from the archive. */
    private static Response archivePage(Chain chain, Request request, String op) throws IOException {
        Object[] read = readVariables(request, op);
        request = (Request) read[0];
        JSONObject variables = (JSONObject) read[1];
        Response original = chain.proceed(request);
        if (variables == null) return original;
        try {
            JSONObject reply = readJson(original);
            JSONObject data = reply == null ? null : reply.optJSONObject("data");
            if (data == null) return original;
            Archive archive = Archive.session();
            AuthorIcons icons = AuthorIcons.forRequest(chain, request);
            Future<Boolean> work = WORK.submit(() -> icons.run(() -> ArchivePages.apply(archive, op, variables,
                    data, icons)));
            if (!work.get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS) || !archive.active()) {
                // A live post: Reddit's own thread, with its deleted and removed comments filled.
                if (!ThreadRecovery.OPERATIONS.contains(op) || !threads(archive, icons, data, op)) return original;
                return withBody(original, reply.toString());
            }
            reply.remove("errors");
            return withBody(original, reply.toString());
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Recovery skipped for " + op + " (" + failed.getClass().getSimpleName() + ")");
            return original;
        }
    }

    /**
     * Comment paging of an archived post: a cursor of ours (or a comment of an archived thread) never reaches Reddit.
     * Answered even when the archive is off or fails, then with an empty forest.
     */
    private static Response localComments(Chain chain, Request request, String op, JSONObject variables)
            throws IOException {
        JSONObject data = null;
        try {
            Archive archive = Archive.session();
            AuthorIcons icons = AuthorIcons.forRequest(chain, request);
            Future<JSONObject> work = WORK.submit(() -> icons.run(() -> ArchivePages.answer(archive, op, variables,
                    icons)));
            data = work.get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Comment page unavailable for " + op + " (" + failed.getClass().getSimpleName() + ")");
        }
        try {
            if (data == null) {
                JSONObject post = new JSONObject().put("id", variables.optString("id", "t3_0").replaceFirst("^t3_", ""));
                data = new JSONObject().put("postInfoById", ArchiveModel.commentsPage(post, null,
                        ArchiveModel.forestOf(new org.json.JSONArray(), 0, false)));
                if (ArchivePages.THREAD.equals(op)) data = new JSONObject().put("commentById", JSONObject.NULL);
            }
            JSONObject reply = new JSONObject().put("data", data);
            return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Cache-Control", "no-store").body(ResponseBody.create(reply.toString(), JSON)).build();
        } catch (org.json.JSONException invalid) {
            throw new IOException("Cannot build comment page", invalid);
        }
    }

    /** A closed community's side reads (styles, post channels), answered for the community the archive shows. */
    private static Response communityPage(Chain chain, Request request, String op) throws IOException {
        Object[] read = readVariables(request, op);
        request = (Request) read[0];
        JSONObject variables = (JSONObject) read[1];
        Response original = chain.proceed(request);
        if (variables == null) return original;
        try {
            JSONObject reply = readJson(original);
            if (reply == null) return original;
            JSONObject existingData = reply.optJSONObject("data");
            JSONObject data = existingData != null ? existingData : new JSONObject();
            Archive archive = Archive.session();
            AuthorIcons icons = AuthorIcons.forRequest(chain, request);
            if (on(ExtraFeatures.SHAPES) && SHAPED.add(op)) {
                Log.i(LOG_TAG, "Shape " + op + " " + ReplyShape.of(variables) + " -> "
                        + (existingData == null ? "null-data" : ReplyShape.of(existingData)));
            }
            Future<Boolean> work = WORK.submit(() -> icons.run(() -> CommunityPages.apply(archive, op, variables, data)));
            if (!work.get(THREAD_WAIT_MS * 2, TimeUnit.MILLISECONDS) || !archive.active()) return original;
            if (existingData == null) reply.put("data", data);
            reply.remove("errors");
            return withBody(original, reply.toString());
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Recovery skipped for " + op + " (" + failed.getClass().getSimpleName() + ")");
            return original;
        }
    }

    /** The request, rebuilt so its body can be sent after reading it, and its GraphQL variables (or null). */
    private static Object[] readVariables(Request request, String op) {
        Object[] read = readPayload(request, op);
        JSONObject payload = (JSONObject) read[1];
        return new Object[]{read[0], payload == null ? null : payload.optJSONObject("variables")};
    }

    /** The request, rebuilt so its body can be sent after reading it, and its full GraphQL JSON payload (or null). */
    private static Object[] readPayload(Request request, String op) {
        RequestBody body = request.body();
        if (body == null || body.isOneShot() || body.isDuplex()) return new Object[]{request, null};
        try {
            if (body.contentLength() > 256 * 1024) return new Object[]{request, null};
            byte[] raw = TweakboxNetwork.requestBytes(body);
            Request copy = request.newBuilder()
                    .method(request.method(), RequestBody.create(raw, body.contentType()))
                    .build();
            return new Object[]{copy, parseJsonBytes(raw)};
        } catch (Exception unreadable) {
            Log.w(LOG_TAG, "Request body unreadable for " + op + " (" + unreadable.getClass().getSimpleName() + ")");
            return new Object[]{request, null};
        }
    }

    private static Response continuation(Chain chain, Request request, Archive archive, String op,
                                         JSONObject variables, boolean recover) throws IOException {
        try {
            JSONObject data = null;
            if (recover) {
                try {
                    AuthorIcons icons = AuthorIcons.forRequest(chain, request);
                    Future<JSONObject> work = WORK.submit(() -> icons.run(() -> archive.activity.continuation(
                            archive, op, variables, archive == Archive.session() && ActivityRecovery.enabled(op))));
                    data = work.get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
                } catch (Exception failed) {
                    if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
                    Log.w(LOG_TAG, "Activity page unavailable (" + failed.getClass().getSimpleName() + ")");
                    // A slow or rate-limited page keeps its cursor so Reddit can retry it; an empty page here
                    // would end the profile feed for good.
                    if (archive == Archive.session() && ActivityRecovery.enabled(op)) {
                        throw new IOException("Activity page unavailable", failed);
                    }
                }
            }
            if (data == null || archive != Archive.session() || !ActivityRecovery.enabled(op)) {
                data = ActivityRows.page(op, "", new JSONObject().put("edges", new org.json.JSONArray())
                        .put("dist", 0).put("pageInfo", ActivityRows.pageInfo(null)));
            }
            if (recover && archive == Archive.session() && ActivityRecovery.enabled(op)
                    && FeedPacing.emptyWithMore(op, data)) {
                AuthorIcons icons = AuthorIcons.forRequest(chain, request);
                FeedPacing.fill(op, variables, data, cursor -> !cursor.startsWith(ProfileRecovery.CURSOR) ? null
                        : WORK.submit(() -> icons.run(() -> archive.activity.continuation(archive, op,
                                new JSONObject(variables.toString()).put("after", cursor), true)))
                        .get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS));
            }
            JSONObject reply = new JSONObject().put("data", data);
            return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Cache-Control", "no-store").body(ResponseBody.create(reply.toString(), JSON)).build();
        } catch (org.json.JSONException invalid) {
            throw new IOException("Cannot build activity page", invalid);
        }
    }

    /** The recovered data of a feed's page after {@code cursor}, read the way Reddit would have asked for it. */
    private static JSONObject nextFeedPage(Chain chain, Request request, Archive archive, String op, JSONObject payload,
                                           String cursor, AuthorIcons icons, boolean anonymous) throws Exception {
        JSONObject copy = new JSONObject(payload.toString());
        JSONObject vars = copy.getJSONObject("variables").put("after", cursor);
        if (cursor.startsWith(ProfileRecovery.CURSOR)) {
            return WORK.submit(() -> icons.run(() -> archive.activity.continuation(archive, op, vars, true)))
                    .get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
        }
        Request next = jsonRequest(request, copy.toString());
        Response response = anonymous ? SignedOutInterceptor.anonymous(chain, next) : null;
        if (response == null) response = chain.proceed(next);
        try (Response page = response) {
            JSONObject reply = readJson(page);
            JSONObject data = reply == null || reply.has("errors") ? null : reply.optJSONObject("data");
            if (data == null) return null;
            WORK.submit(() -> icons.run(() -> archive.activity.apply(archive, op, vars, data)))
                    .get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
            return data;
        }
    }

    // ---- Helpers ----------------------------------------------------------------------------------------------------

    private static boolean on(String key) {
        return ExtraFeatures.read(key);
    }

    private static boolean archiveOn(String key) {
        return ExtraFeatures.archive() && ExtraFeatures.read(key) && !Archive.coolingDown();
    }

    /** Peek only. Any failed recovery returns the original, still readable response. */
    static JSONObject readJson(Response response) throws IOException {
        if (response.code() != 200) return null;
        ResponseBody body = response.body();
        if (body == null || body.contentLength() > MAX_REPLY_BYTES) return null;
        MediaType type = body.contentType();
        if (type != null && !"json".equals(type.subtype()) && !type.subtype().endsWith("+json")) return null;
        String head = response.peekBody(1).string();
        if (!head.startsWith("{")) return null;
        try {
            ResponseBody peek = response.peekBody(MAX_REPLY_BYTES + 1);
            return peek.contentLength() > MAX_REPLY_BYTES ? null : new JSONObject(peek.string());
        } catch (org.json.JSONException notJson) {
            return null;
        }
    }

    private static Response withBody(Response response, String json) {
        ResponseBody old = response.body();
        MediaType type = old != null && old.contentType() != null ? old.contentType() : JSON;
        Response replacement = response.newBuilder().header("Cache-Control", "no-store")
                .removeHeader("Content-Length")
                .removeHeader("Content-Encoding")
                .body(ResponseBody.create(json, type)).build();
        if (old != null) old.close();
        return replacement;
    }

    private static JSONObject parseJsonBytes(byte[] raw) {
        if (raw == null || raw.length == 0) return null;
        try {
            byte[] decoded = raw;
            if (raw.length >= 2 && (raw[0] & 0xff) == 0x1f && (raw[1] & 0xff) == 0x8b) {
                try (java.util.zip.GZIPInputStream gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(raw));
                     java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
                    byte[] chunk = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = gzip.read(chunk)) >= 0) {
                        total += n;
                        if (total > 512 * 1024) return null;
                        out.write(chunk, 0, n);
                    }
                    decoded = out.toByteArray();
                }
            }
            return new JSONObject(new String(decoded, java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception unreadable) {
            return null;
        }
    }

    static String label(String suffix) {
        Context context = SignedOutSession.appContext();
        if (context != null) {
            int id = context.getResources().getIdentifier(
                    "tweakbox_reddit_" + suffix, "string", context.getPackageName());
            if (id != 0) return context.getString(id);
        }
        return suffix.replace('_', ' ');
    }
}
