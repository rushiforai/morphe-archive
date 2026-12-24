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
    static final String LOG_TAG = "TweakboxRecover";
    /** How long a thread waits for the archive before Reddit's own placeholders are shown. */
    private static final long THREAD_WAIT_MS = 2500;
    /** Reading a whole archived thread takes longer; it is read once per post and session. */
    private static final long DISCOVER_WAIT_MS = 5000;
    private static final long PROFILE_WAIT_MS = 12000;
    private static final long MAX_REPLY_BYTES = 8L * 1024 * 1024;
    static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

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

    /** How often a Comments page that failed on Reddit's side is asked for again. */
    static final int FEED_RETRIES = 2;

    static boolean isolatedRead(String op) {
        if ("DynamicSearch".equals(op) && (SearchFilters.enabled() || PersonalSearch.enabled() || PersonalSearch.ordering())) return true;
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
        AuthorIcons.learn(request);
        if (PersonalListCapture.enabled(op)) {
            String owner = PersonalLists.owner();
            if (owner == null) return route(chain, request, op);
            long revision = PersonalLists.historyRevision();
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            Response response = route(chain, request, op);
            PersonalListCapture.observe(owner, op, (JSONObject) read[1], response, revision);
            String narrowed = ListFilters.narrow(chain, request, owner, op, (JSONObject) read[1], response);
            return savedCards(chain, request, op, narrowed == null ? response : withBody(response, narrowed));
        }
        if (ListFilters.wants(op)) {
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            Response response = route(chain, request, op);
            String narrowed = ListFilters.narrow(chain, request, PersonalLists.owner(), op, (JSONObject) read[1], response);
            return savedCards(chain, request, op, narrowed == null ? response : withBody(response, narrowed));
        }
        return savedCards(chain, request, op, route(chain, request, op));
    }

    /** Reads what the comment cards need for the Saved comments that are left after filtering. */
    private static Response savedCards(Chain chain, Request request, String op, Response response) {
        if (ListFilters.SAVED_COMMENTS.equals(op) && DetailedComments.enabled()) {
            enrichDetailedComments(chain, request, new JSONObject(), response, Archive.session());
        }
        return response;
    }

    private Response route(Chain chain, Request request, String op) throws IOException {
        if ("SearchComments".equals(op)) {
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            JSONObject vars = (JSONObject) read[1];
            String scope = ArchivedCommentSearch.scope(vars);
            Archive owner = Archive.session();
            ArchiveComments.Held held = scope == null || !ArchivePages.enabled() ? null : ArchiveComments.cached(scope);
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
            if (ArchivedCommentSearch.continues(vars)) throw new IOException("Archived comments unavailable");
        }
        if ("DynamicSearch".equals(op)) {
            return SearchFilters.search(chain, request, RecoverySearch::search);
        }
        if (ArchivePages.COMMENTS.equals(op) || ArchivePages.THREAD.equals(op)) {
            Object[] read = readVariables(request, op);
            request = (Request) read[0];
            if (ArchivePages.local(op, (JSONObject) read[1])) return localComments(chain, request, op, (JSONObject) read[1]);
        }
        if (NsfwPolicy.OPERATION.equals(op) && (ExtraFeatures.archive()
                || PersonalListOptions.active(PersonalLists.HISTORY)
                || PersonalListOptions.active(PersonalLists.SAVED)
                || PersonalListOptions.active(PersonalLists.HIDDEN)
                || PersonalListOptions.active(PersonalLists.UPVOTED)
                || PersonalListOptions.active(PersonalLists.DOWNVOTED))) {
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
        boolean recover = isolatedRead(op);
        boolean detailedComments = ProfileRecovery.COMMENTS.equals(op) && DetailedComments.enabled();
        JSONObject variables = null;
        JSONObject payload = null;
        String pacing = null;
        boolean rowsShown = false;
        if (!recover && !ActivityRecovery.feed(op) && !detailedComments) return chain.proceed(request);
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
            if (variables != null && ProfileSort.applySort(op, variables)) {
                request = jsonRequest(request, payload.toString());
            }
            pacing = FeedPacing.key(op, variables);
            // Reddit asks for a later page only below rows it already shows.
            rowsShown = variables != null && !variables.optString("after", "").isEmpty() && !variables.isNull("after");
            String resume = FeedPacing.resume(pacing);
            // One of our own cursors ends with the session that made it.
            if (resume != null && (!resume.startsWith(ProfileRecovery.CURSOR) || archive.activity.remembers(resume))) {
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
                return continuation(chain, request, archive, op, variables, recover, pacing, rowsShown);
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
        JSONObject answer = readJson(original);
        for (int retry = 0; (ProfileRecovery.COMMENTS.equals(op) || ActivityRecovery.POSTS.equals(op))
                && retry < FEED_RETRIES && archive == Archive.session() && missingList(op, answer)
                && archive.activity.archivedAccount(ActivityRecovery.name(op, variables)) == null; retry++) {
            original.close();
            original = useAnonymous ? SignedOutInterceptor.anonymous(chain, request) : null;
            if (original == null) original = chain.proceed(request);
            answer = readJson(original);
        }
        if (!recover) {
            if (detailedComments) enrichDetailedComments(chain, request, variables, original, archive);
            return original;
        }
        try {
            JSONObject reply = answer;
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
                if (Diagnostics.RECORDING) Diagnostics.event("Feed " + op + " after=" + (vars != null && !vars.isNull("after")));
                if (!ActivityRecovery.feed(op) && archive.activity.handleLiveHeaderInline(op, vars, data)) {
                    return original;
                }
                AuthorIcons icons = AuthorIcons.forRequest(chain, request);
                Future<Boolean> work = WORK.submit(() -> icons.run(() -> archive == Archive.session()
                        && ActivityRecovery.enabled(op) && archive.activity.apply(archive, op, vars, data)));
                boolean changed = finish(work);
                if (archive == Archive.session() && ActivityRecovery.enabled(op) && payload != null
                        && FeedPacing.emptyWithMore(op, data)) {
                    final JSONObject sent = payload;
                    final boolean anonymous = useAnonymous;
                    final Request base = request;
                    FeedPacing.fill(op, pacing, data, rowsShown,
                            cursor -> nextFeedPage(chain, base, archive, op, sent, cursor, icons, anonymous));
                    changed = true;
                }
                if (detailedComments && archive == Archive.session()) {
                    enrichDetailedData(chain, request, vars, data, archive);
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
            return ActivityRecovery.feed(op) ? filtered(op, variables, original, archive, failed) : original;
        }
    }

    /** Reddit's own page under the chosen filters, when the recovered one did not finish. Never the unfiltered page. */
    private static Response filtered(String op, JSONObject variables, Response original, Archive archive,
                                     Exception cause) throws IOException {
        JSONObject reply = readJson(original);
        JSONObject data = reply == null ? null : reply.optJSONObject("data");
        try {
            if (data == null || archive != Archive.session()
                    || !archive.activity.filterOnly(op, variables, data)) return original;
        } catch (org.json.JSONException unreadable) {
            return original;
        }
        if (FeedPacing.emptyWithMore(op, data)) {
            original.close();
            throw new FeedPacing.Paused(cause);
        }
        return withBody(original, reply.toString());
    }

    private static void enrichDetailedComments(Chain chain, Request request, JSONObject vars,
                                               Response original, Archive archive) {
        try {
            JSONObject reply = readJson(original);
            JSONObject data = reply == null ? null : reply.optJSONObject("data");
            if (data != null && Archive.session() == archive) {
                enrichDetailedData(chain, request, vars, data, archive);
            }
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Comment enrichment skipped (" + failed.getClass().getSimpleName() + ")");
        }
    }

    private static void enrichDetailedData(Chain chain, Request request, JSONObject vars,
                                           JSONObject data, Archive archive) {
        if (data == null || !DetailedComments.enabled() || Archive.session() != archive) return;
        try {
            Future<?> work = WORK.submit(() -> {
                if (Archive.session() == archive && DetailedComments.enabled()) {
                    DetailedComments.enrich(chain, request, vars, data);
                }
            });
            work.get(DetailedComments.ENRICH_TIMEOUT_MS + 250L, TimeUnit.MILLISECONDS);
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Comment enrichment timed out (" + failed.getClass().getSimpleName() + ")");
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

    static Request jsonRequest(Request base, String json) {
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
        boolean find = archiveOn(ExtraFeatures.DISCOVER) && plan.template != null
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
        // Reddit sends the avatars of its own comments. Only added ones need a lookup.
        if (find && discovered != null) for (JSONObject record : discovered) {
            if (!plan.present.contains(Archive.bare(record.optString("id", null), "t1_"))) addLookupAuthor(authors, record);
        }
        if (!authors.isEmpty()) icons.prefetch(authors);
        if (fill) changed += ThreadRecovery.apply(plan, known, nearby != null ? nearby : discovered, label, icons);
        if (find) changed += ThreadRecovery.discover(plan, discovered, label, wholePost, icons);
        return changed > 0 && archive.active();
    }

    private static void addLookupAuthor(java.util.Set<String> authors, JSONObject record) {
        String author = record == null ? "" : record.optString("author", "");
        if (!ArchiveModel.deletedName(author)) authors.add(author);
    }

    /** The answer within {@link #PROFILE_WAIT_MS}. Work nobody waits for any more must not keep its place in the queue. */
    private static <T> T finish(Future<T> work) throws Exception {
        try {
            return work.get(PROFILE_WAIT_MS, TimeUnit.MILLISECONDS);
        } finally {
            work.cancel(false);
        }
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
            // Drops it when it is still waiting for a thread. Running work goes on and caches.
            work.cancel(false);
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
            if (!finish(work) || !archive.active()) {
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
            data = finish(work);
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Comment page unavailable for " + op + " (" + failed.getClass().getSimpleName() + ")");
        }
        try {
            if (data == null) {
                JSONObject post = new JSONObject().put("id", variables.optString("id", "t3_0").replaceFirst("^t3_", ""));
                String after = variables.optString("after");
                data = new JSONObject().put("postInfoById", ArchiveModel.commentsPage(post, null,
                        after.startsWith(ArchiveComments.CURSOR) ? ArchiveComments.retry(after)
                                : ArchiveModel.forestOf(new org.json.JSONArray(), 0, false)));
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
    static Object[] readPayload(Request request, String op) {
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
                                         JSONObject variables, boolean recover, String pacing, boolean rowsShown)
            throws IOException {
        try {
            JSONObject data = null;
            if (recover) {
                try {
                    AuthorIcons icons = AuthorIcons.forRequest(chain, request);
                    Future<JSONObject> work = WORK.submit(() -> icons.run(() -> archive.activity.continuation(
                            archive, op, variables, archive == Archive.session() && ActivityRecovery.enabled(op))));
                    data = finish(work);
                } catch (Exception failed) {
                    if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
                    Log.w(LOG_TAG, "Activity page unavailable (" + failed.getClass().getSimpleName() + ")");
                    // A slow or rate-limited page keeps its cursor so Reddit can retry it; an empty page here
                    // would end the profile feed for good.
                    if (archive == Archive.session() && ActivityRecovery.enabled(op)
                            && !(rowsShown && ActivityRecovery.Unavailable.complete(failed))) {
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
                FeedPacing.fill(op, pacing, data, rowsShown, cursor -> !cursor.startsWith(ProfileRecovery.CURSOR) ? null
                        : finish(WORK.submit(() -> icons.run(() -> archive.activity.continuation(archive, op,
                                new JSONObject(variables.toString()).put("after", cursor), true)))));
            }
            JSONObject reply = new JSONObject().put("data", data);
            return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Cache-Control", "no-store").body(ResponseBody.create(reply.toString(), JSON)).build();
        } catch (org.json.JSONException invalid) {
            throw new IOException("Cannot build activity page", invalid);
        }
    }

    /**
     * Whether Reddit answered a profile's Posts or Comments with an error and no list. Its app shows that as an empty
     * profile, and asking again usually works: long sorts such as Top of all time fail now and then. A refusal, as
     * for a suspended account, stays an answer.
     */
    static boolean missingList(String op, JSONObject reply) {
        if (reply == null || !reply.has("errors")
                || reply.opt("errors").toString().toUpperCase(java.util.Locale.ROOT).contains("FORBIDDEN")) return false;
        JSONObject data = reply.optJSONObject("data");
        return data == null || ActivityRows.connection(op, data) == null;
    }

    /** The recovered data of a feed's page after {@code cursor}, read the way Reddit would have asked for it. */
    private static JSONObject nextFeedPage(Chain chain, Request request, Archive archive, String op, JSONObject payload,
                                           String cursor, AuthorIcons icons, boolean anonymous) throws Exception {
        JSONObject copy = new JSONObject(payload.toString());
        JSONObject vars = copy.getJSONObject("variables").put("after", cursor);
        if (cursor.startsWith(ProfileRecovery.CURSOR)) {
            return finish(WORK.submit(() -> icons.run(() -> archive.activity.continuation(archive, op, vars, true))));
        }
        Request next = jsonRequest(request, copy.toString());
        Response response = anonymous ? SignedOutInterceptor.anonymous(chain, next) : null;
        if (response == null) response = chain.proceed(next);
        try (Response page = response) {
            JSONObject reply = readJson(page);
            JSONObject data = reply == null || reply.has("errors") ? null : reply.optJSONObject("data");
            if (data == null) return null;
            finish(WORK.submit(() -> icons.run(() -> archive.activity.apply(archive, op, vars, data))));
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

    static Response withBody(Response response, String json) {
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
        Context context = AppContext.get();
        if (context != null) {
            int id = context.getResources().getIdentifier(
                    "tweakbox_reddit_" + suffix, "string", context.getPackageName());
            if (id != 0) return context.getString(id);
        }
        return suffix.replace('_', ' ');
    }
}
