package app.tweakbox.extension.reddit;
import static app.tweakbox.extension.reddit.RecoveryInterceptor.*;
import android.util.Log;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import okhttp3.Interceptor.Chain;

final class RecoverySearch {
    private RecoverySearch() {}

    /** Extra source pages read when a replayed search page holds none of the author's rows. */
    private static final int MAX_EMPTY_SEARCH_PAGES = 2;

    static Response search(Chain chain, Request request) throws IOException {
        Archive owner = Archive.session();
        boolean profilesOn = ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
        boolean communitiesOn = CommunityPages.enabled();
        Object[] read = readPayload(request, "DynamicSearch");
        request = (Request) read[0];
        NativeSearchReplay.RequestSpec spec = NativeSearchReplay.parseRequest((JSONObject) read[1]);
        boolean left = false;
        if (spec == null || spec.hasOtherScope) {
            try {
                left = PersonalSearch.leave((JSONObject) read[1]);
            } catch (org.json.JSONException unreadable) {
                Log.w(LOG_TAG, "Search tab unreadable");
            }
            if (left) spec = NativeSearchReplay.parseRequest((JSONObject) read[1]);
        }
        if (!PersonalSearch.local(spec) && (PersonalFilters.strip((JSONObject) read[1]) || left))
            request = jsonRequest(request, read[1].toString());
        String mergedCursor = searchCursor((JSONObject) read[1]);
        if (SearchStreams.isCursor(mergedCursor)) {
            return mergedPage(chain, request, owner, (JSONObject) read[1], spec, mergedCursor);
        }
        if (spec != null && spec.isReplayCursor()) {
            return searchContinuation(chain, request, owner, spec, profilesOn);
        }
        if (PersonalSearch.local(spec)) {
            try {
                JSONObject page = PersonalSearch.page(chain, request, spec);
                return new Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(200).message("OK")
                        .header("Cache-Control", "no-store").body(ResponseBody.create(page.toString(), JSON)).build();
            } catch (Exception failure) {
                if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
                throw new IOException("Personal search unavailable", failure);
            }
        }
        boolean profileTabs = PersonalSearch.eligible(spec) || PersonalSearch.orderEligible(spec);
        if (!profilesOn && !communitiesOn && !profileTabs) return chain.proceed(request);
        if (mergedCursor == null || mergedCursor.isEmpty()) {
            String pending = SearchStreams.pending((JSONObject) read[1], owner, profilesOn, communitiesOn);
            if (pending != null) return mergedPage(chain, request, owner, (JSONObject) read[1], spec, pending);
        }
        Response original = chain.proceed(request);
        if (owner != Archive.session() || (spec == null && !owner.activity.hasSearchData())) return original;
        try {
            JSONObject reply = readJson(original);
            NativeSearch search = NativeSearch.parse(reply);
            if (Diagnostics.RECORDING) Diagnostics.event("DynamicSearch HTTP " + original.code()
                    + (search == null ? " unchanged" : search.comments ? " comments" : search.media ? " media" : " posts")
                    + " spec=" + (spec != null));
            boolean firstPage = mergedCursor == null || mergedCursor.isEmpty();
            boolean ribbon = profileTabs && search != null && !search.community && search.name.equalsIgnoreCase(spec.author)
                    && PersonalSearch.ribbon(reply, spec);
            if (search == null || !search.enabled()) {
                boolean emptyFixed = search != null && firstPage && NativeSearchReplay.ensureEmptyState(reply);
                return (ribbon || emptyFixed) ? withBody(original, reply.toString()) : original;
            }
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
                                if (Diagnostics.RECORDING) {
                                    Diagnostics.event("DynamicSearch replay " + resolved.pane + " count=" + seen.size()
                                            + " next=" + NativeSearchReplay.hasNextPage(reply));
                                }
                            } else if (Diagnostics.RECORDING) {
                                Diagnostics.event("DynamicSearch replay-miss HTTP=" + unscopedResp.code());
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
            boolean supplemented = target != null && target.enabled() && read[1] != null && firstPage
                    && icons.run(() -> SearchStreams.first(reply, target, owner, live, liveHandled, publicLookup,
                    target.nsfwAllowed(), (JSONObject) read[1]));
            boolean emptyFixed = NativeSearchReplay.ensureEmptyState(reply, firstPage);
            if ((ribbon || replayed || supplemented || emptyFixed) && owner == Archive.session() && search.enabled()) {
                if (Diagnostics.RECORDING && supplemented) Diagnostics.event("DynamicSearch supplemented");
                return withBody(original, reply.toString());
            } else if (Diagnostics.RECORDING && search.media) {
                Diagnostics.event("DynamicSearch media unchanged");
            }
        } catch (Exception failed) {
            if (failed instanceof InterruptedException) Thread.currentThread().interrupt();
            Log.w(LOG_TAG, "Search supplement skipped (" + failed.getClass().getSimpleName() + ")");
        }
        return original;
    }

    /** The {@code after} option of a DynamicSearch payload, or null. */
    static String searchCursor(JSONObject payload) {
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
    static JSONObject withCursor(JSONObject payload, String after) throws org.json.JSONException {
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
                if (Diagnostics.RECORDING) {
                    Diagnostics.event("DynamicSearch replay-next " + resolved.pane + " count=" + seen.size()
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
}
