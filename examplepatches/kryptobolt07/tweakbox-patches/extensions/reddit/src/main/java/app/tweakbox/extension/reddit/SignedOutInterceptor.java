package app.tweakbox.extension.reddit;

import android.util.Log;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;

/**
 * Replaces Reddit's reply for a withheld mature post with the signed-out one, before Reddit reads it.
 * Post Detail then loads the post normally, so its error never appears. Later reads of that post go
 * out with the anonymous token, and writes to it stop here. Calls without a route pass unchanged.
 */
final class SignedOutInterceptor implements Interceptor {
    static final String ROUTE_HEADER = "x-tweakbox-signed-out";

    private static final String LOG_TAG = "TweakboxSignedOut";
    private static final String OPERATION_HEADER = "X-APOLLO-OPERATION-NAME";
    private static final String OPERATION_ID_HEADER = "X-APOLLO-OPERATION-ID";
    /** A post's parallel requests settle one at a time, so its community is asked about once. */
    private static final Object MISSING_POST = new Object();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request routed = chain.request();
        String route = routed.header(ROUTE_HEADER);
        if (route == null) return chain.proceed(routed);

        Request request = routed.newBuilder().removeHeader(ROUTE_HEADER).build();
        int colon = route.indexOf(':');
        if (colon <= 0) return chain.proceed(request);
        String postId = route.substring(colon + 1);
        switch (route.substring(0, colon)) {
            case ProfileRoute.INFO:
            case ProfileRoute.READ:
                ProfileRoute profile = SignedOutProfile.lookup(postId);
                if (profile == null) return chain.proceed(request);
                if (ProfileRoute.INFO.equals(route.substring(0, colon))) {
                    synchronized (profile) {
                        return header(chain, request, null, profile);
                    }
                }
                if (profile.publicId == null || NsfwPolicy.hidden() || !ProfileRoute.feed(operation(request)))
                    return chain.proceed(request);
                return publicRead(chain, request);
            case CommunityRoute.SEARCH:
                if (!"DynamicSearch".equals(operation(request))
                        || SignedOutCommunity.searchScope(null, postId) == null) return chain.proceed(request);
                return publicRead(chain, request);
            case SignedOutSearch.ANY:
                // Lookups made while filling a search copy its headers. Only the search itself goes signed out.
                return SignedOutSearch.isSearch(operation(request)) ? publicRead(chain, request)
                        : chain.proceed(request);
            case CommunityRoute.INFO:
            case CommunityRoute.READ:
                CommunityRoute scope = SignedOutCommunity.lookup(postId);
                if (scope == null) return chain.proceed(request);
                if (CommunityRoute.INFO.equals(route.substring(0, colon))) return header(chain, request, scope, null);
                if (scope.publicId == null) return chain.proceed(request);
                return publicRead(chain, request);
            case SignedOutScope.CHECK:
                return checked(chain, request, postId);
            case SignedOutScope.TRACK:
                return json(request, 200, "{\"data\":null}");
            case SignedOutScope.WRITE:
                if (Diagnostics.RECORDING) Diagnostics.event("Blocked signed-out write");
                SignedOutSession.notifyReadOnlyBlocked();
                return json(request, 403, "{\"errors\":[{\"message\":\"Signed-out view is read-only\"}]}");
            case SignedOutScope.READ:
                return publicRead(chain, request);
            default:
                return chain.proceed(request);
        }
    }

    /** Only the expected top-level object can authorize a second, public read. */
    private static Response header(Chain chain, Request request, CommunityRoute community,
                                   ProfileRoute profile) throws IOException {
        Response live = chain.proceed(request);
        String op = profile == null ? "SubredditInfoByName" : "UserProfileDetails";
        String field = profile == null ? "subredditInfoByName" : "redditorInfoByName";
        if (live.code() != 200 || !op.equals(operation(request))) return live;
        org.json.JSONObject header = SignedOutReply.header(live.peekBody(SignedOutReply.PEEK_BYTES).string(), field);
        if (profile == null ? !CommunityRoute.eligible(header) : !profile.eligible(header) || NsfwPolicy.hidden()) {
            if (profile == null) SignedOutCommunity.revoke(community);
            else SignedOutProfile.update(profile, null);
            return live;
        }
        if (profile == null ? SignedOutCommunity.lookup(community.generation) != community
                : SignedOutProfile.lookup(profile.generation) != profile) return live;
        byte[] key = profile == null ? null : profileKey(request);
        if (profile != null) {
            String cached = profile.reuse(key, header.optString("id"), android.os.SystemClock.elapsedRealtime());
            if (cached != null && SignedOutProfile.lookup(profile.generation) == profile) {
                live.close();
                return json(request, 200, cached);
            }
        }
        Response saved = buffered(live);
        Response fallback = null;
        try {
            fallback = anonymous(chain, request);
            String body = fallback != null && fallback.code() == 200
                    ? fallback.peekBody(SignedOutReply.PEEK_BYTES).string() : null;
            org.json.JSONObject result = body == null ? null : SignedOutReply.header(body, field);
            boolean usable = profile == null
                    ? community.readable(result) && SignedOutCommunity.activate(community, result.optString("id"))
                    : profile.readable(header, result) && !NsfwPolicy.hidden()
                    && SignedOutProfile.update(profile, result.optString("id"), key, body);
            if (usable) {
                saved.close();
                return fallback;
            }
        } catch (IOException | RuntimeException failure) {
            Log.w(LOG_TAG, "Public header unavailable");
        }
        if (fallback != null) fallback.close();
        if (profile == null) SignedOutCommunity.revoke(community);
        else SignedOutProfile.update(profile, null);
        return saved;
    }

    private static byte[] profileKey(Request request) {
        okhttp3.RequestBody body = request.body();
        try {
            if (body == null || body.isOneShot() || body.isDuplex()
                    || body.contentLength() <= 0 || body.contentLength() > 8192) return null;
            return java.security.MessageDigest.getInstance("SHA-256").digest(TweakboxNetwork.requestBytes(body));
        } catch (IOException | java.security.NoSuchAlgorithmException | RuntimeException failure) {
            return null;
        }
    }

    private static Response publicRead(Chain chain, Request request) throws IOException {
        Response response = anonymous(chain, request);
        return response != null ? response
                    : json(request, 503, "{\"errors\":[{\"message\":\"Anonymous token unavailable\"}]}");
    }

    /** Keeps the signed-in reply unless Reddit withheld the post and the public view has it. */
    private static Response checked(Chain chain, Request request, String postId) throws IOException {
        Response live = chain.proceed(request);
        SignedOutReply reply = read(live);
        if (reply == SignedOutReply.OPEN) return live;
        // The chain refuses a second request while this reply is still open.
        Response signedIn = buffered(live);

        if (Diagnostics.RECORDING) Diagnostics.event("Withheld post reply=" + reply);
        if (reply == SignedOutReply.MISSING) return missing(chain, request, postId, signedIn);
        if (reply == SignedOutReply.REFUSED
                || (reply == SignedOutReply.UNEXPLAINED && !SignedOutSession.awaitSignedOut(postId))) {
            if (reply == SignedOutReply.REFUSED) SignedOutSession.markRefused(postId);
            return signedIn;
        }

        Response signedOut = null;
        try {
            signedOut = anonymous(chain, request);
        } catch (IOException offline) {
            Log.w(LOG_TAG, "Signed-out request failed (" + offline.getClass().getSimpleName() + ")");
        }
        boolean usable = signedOut != null && signedOut.code() == 200 && read(signedOut) == SignedOutReply.OPEN;
        if (usable && SignedOutSession.markSignedOut(postId)) {
            return signedOut;
        }
        if (signedOut != null) signedOut.close();
        SignedOutSession.markRefused(postId);
        return signedIn;
    }

    /**
     * A bare null also stands for a deleted or private post. The public reply is used only when it has the post and
     * Reddit gives this account an eligible age reason for the post's community.
     */
    private static Response missing(Chain chain, Request request, String postId, Response signedIn) throws IOException {
        Response signedOut = null;
        try {
            signedOut = anonymous(chain, request);
            if (signedOut != null && signedOut.code() == 200) {
                signedOut = buffered(signedOut);
                org.json.JSONObject post = PostCommunity.post(
                        signedOut.peekBody(Long.MAX_VALUE).string(), postId);
                if (post != null) {
                    PostCommunity community = PostCommunity.of(post);
                    // A reply that does not name the community waits for one that does.
                    if (community == null ? SignedOutSession.awaitSignedOut(postId)
                            : settle(chain, request, postId, community)) return signedOut;
                }
            }
        } catch (IOException | org.json.JSONException | RuntimeException failure) {
            Log.w(LOG_TAG, "Signed-out post unavailable (" + failure.getClass().getSimpleName() + ")");
        }
        if (signedOut != null) signedOut.close();
        SignedOutSession.markRefused(postId);
        return signedIn;
    }

    private static boolean settle(Chain chain, Request request, String postId, PostCommunity community)
            throws IOException, org.json.JSONException {
        synchronized (MISSING_POST) {
            if (SignedOutSession.isSignedOut(postId)) return true;
            return (SignedOutCommunity.isPublic(community.id) || withheldForAge(chain, request, community))
                    && SignedOutSession.markSignedOut(postId);
        }
    }

    /** Asks with the account, since the reason is Reddit's decision about it. */
    private static boolean withheldForAge(Chain chain, Request request, PostCommunity community)
            throws IOException, org.json.JSONException {
        String queryId = reasonQueryId();
        Request reason = request.newBuilder()
            .header(OPERATION_HEADER, PostCommunity.OPERATION)
            .header(OPERATION_ID_HEADER, queryId)
            .post(okhttp3.RequestBody.create(community.request(queryId), JSON))
            .build();
        try (Response live = chain.proceed(reason)) {
            boolean eligible = live.code() == 200
                    && community.eligible(live.peekBody(SignedOutReply.PEEK_BYTES).string());
            if (Diagnostics.RECORDING) Diagnostics.event("Post community withheld for age=" + eligible);
            return eligible;
        }
    }

    private static SignedOutReply read(Response response) throws IOException {
        if (response.code() != 200) return SignedOutReply.OPEN;
        return SignedOutReply.of(response.peekBody(SignedOutReply.PEEK_BYTES).string());
    }

    private static Response buffered(Response response) throws IOException {
        ResponseBody body = response.body();
        MediaType type = body.contentType();
        return response.newBuilder().body(ResponseBody.create(body.string(), type)).build();
    }

    /** Returns null without a token. The signed-in credentials are never sent in its place. */
    static Response anonymous(Chain chain, Request request) throws IOException {
        String token = SignedOutToken.get(SignedOutSession.appContext(), false);
        if (token == null) return null;
        Response response = chain.proceed(withToken(request, token));
        if (response.code() == 401) {
            response.close();
            token = SignedOutToken.get(SignedOutSession.appContext(), true);
            if (token == null) return null;
            response = chain.proceed(withToken(request, token));
        }
        if (Diagnostics.RECORDING) Diagnostics.event("Signed-out API HTTP " + response.code());
        return response;
    }

    /** Replaced by the patch with the id of the app's own {@link PostCommunity#OPERATION} query. */
    private static String reasonQueryId() { throw new IllegalStateException(); }

    static String operation(Request request) {
        return request.header(OPERATION_HEADER);
    }

    private static Request withToken(Request request, String token) {
        return request.newBuilder()
            .header("Authorization", "Bearer " + token)
            .header("Cache-Control", "no-cache")
            .removeHeader("Cookie")
            .removeHeader("x-reddit-loid")
            .removeHeader("x-reddit-session")
            .removeHeader("x-reddit-user-id")
            .build();
    }

    private static Response json(Request request, int code, String body) {
        String message = code == 200 ? "OK" : code == 403 ? "Forbidden" : "Service Unavailable";
        return new Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .body(ResponseBody.create(body, JSON))
            .build();
    }
}
