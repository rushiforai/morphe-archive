package app.dabrogost.extension.twitch.proxy;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Pure JSON classifier, batch splitter, and response splicer/scrubber for Twitch Android GraphQL
 * requests.
 */
public final class GqlPlaybackProcessor {
    public static final String MARKER_STRIP_AUTH = "X-Morphe-Strip-Auth";

    private GqlPlaybackProcessor() {
    }

    public enum OpKind {
        PURE_PLAYBACK,
        HYBRID_THEATRE_PRELOAD,
        HYBRID_FEED_VAR,
        HYBRID_DISCOVERY_PRELOAD,
        NORMAL
    }

    public enum PlanMode {
        PASS_THROUGH,
        STRIP_AUTH_ONLY,
        REWRITE_AUTH_ONLY,
        SCRUB_DISCOVERY_RESPONSE,
        DUAL_FETCH_SINGLE_THEATRE,
        SPLIT_BATCH
    }

    public static final class Plan {
        public final PlanMode mode;
        public final byte[] rewrittenAuthBody;
        public final byte[] anonBatchBody;
        public final int totalBatchSize;
        public final int[] authOrigIndices;
        public final int[] anonOrigIndices;
        public final boolean[] anonIsTheatreCompanion;
        public final boolean[] scrubDiscoveryOrigIndices;

        Plan(
                PlanMode mode,
                byte[] rewrittenAuthBody,
                byte[] anonBatchBody,
                int totalBatchSize,
                int[] authOrigIndices,
                int[] anonOrigIndices,
                boolean[] anonIsTheatreCompanion,
                boolean[] scrubDiscoveryOrigIndices
        ) {
            this.mode = mode;
            this.rewrittenAuthBody = rewrittenAuthBody;
            this.anonBatchBody = anonBatchBody;
            this.totalBatchSize = totalBatchSize;
            this.authOrigIndices = authOrigIndices;
            this.anonOrigIndices = anonOrigIndices;
            this.anonIsTheatreCompanion = anonIsTheatreCompanion;
            this.scrubDiscoveryOrigIndices = scrubDiscoveryOrigIndices;
        }

        static Plan passThrough() {
            return new Plan(PlanMode.PASS_THROUGH, null, null, 0, null, null, null, null);
        }

        static Plan stripAuthOnly() {
            return new Plan(PlanMode.STRIP_AUTH_ONLY, null, null, 0, null, null, null, null);
        }

        static Plan dualFetchSingleTheatre() {
            return new Plan(PlanMode.DUAL_FETCH_SINGLE_THEATRE, null, null, 0, null, null, null, null);
        }

        static Plan scrubSingleDiscovery() {
            return new Plan(PlanMode.SCRUB_DISCOVERY_RESPONSE, null, null, 0, null, null, null, null);
        }
    }

    public static boolean isTargetGqlRequest(String method, String urlString) {
        if (!"POST".equalsIgnoreCase(method) || urlString == null) {
            return false;
        }
        try {
            URI uri = URI.create(urlString);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.trim().toLowerCase(Locale.ROOT);
            while (lowerHost.endsWith(".")) {
                lowerHost = lowerHost.substring(0, lowerHost.length() - 1);
            }
            if (!"gql.twitch.tv".equals(lowerHost)
                    && !"gql-1up7d8v0zlno210x.twitch.tv".equals(lowerHost)) {
                return false;
            }
            String path = uri.getPath();
            return "/gql".equals(path) || "/gql/".equals(path);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static OpKind classifyOperation(JSONObject op) {
        if (op == null) {
            return OpKind.NORMAL;
        }
        String opName = op.optString("operationName", "");
        String query = op.optString("query", "");

        if (opName.endsWith("Mutation") || query.trim().startsWith("mutation")) {
            return OpKind.NORMAL;
        }

        if ("TheatrePortalPreloadQuery".equals(opName)
                || opName.contains("TheatrePortalPreload")) {
            return OpKind.HYBRID_THEATRE_PRELOAD;
        }

        if ("MwebDiscoveryFeedPreloadQuery".equals(opName)) {
            return OpKind.HYBRID_DISCOVERY_PRELOAD;
        }

        JSONObject variables = op.optJSONObject("variables");
        if (variables != null && (variables.optBoolean("includePlaybackAccessToken", false)
                || variables.optBoolean("withPreviewToken", false))) {
            return OpKind.HYBRID_FEED_VAR;
        }

        if (opName.contains("PlaybackAccessToken")
                || "StreamAccessTokenQuery".equals(opName)
                || "VodAccessTokenQuery".equals(opName)) {
            return OpKind.PURE_PLAYBACK;
        }

        if (!query.isEmpty()
                && (query.contains("streamPlaybackAccessToken")
                        || query.contains("videoPlaybackAccessToken"))
                && !query.contains("ClipModelFragment")
                && !query.contains("recentChatMessages")) {
            return OpKind.PURE_PLAYBACK;
        }

        if (isGeoRequestInfoOp(opName, query)) {
            return OpKind.PURE_PLAYBACK;
        }

        return OpKind.NORMAL;
    }

    private static boolean isGeoRequestInfoOp(String opName, String query) {
        if ("GetViewerGeoCountry".equals(opName)
                || "IpCountryCodeQuery".equals(opName)
                || "NetworkIpQuery".equals(opName)
                || "VaesAdTagRequestInfoQuery".equals(opName)) {
            return true;
        }
        if (query == null || query.isEmpty()) {
            return false;
        }
        return query.contains("requestInfo")
                && (query.contains("countryCodeAlpha2")
                        || query.contains("countryCode")
                        || query.contains("ipAddress"))
                && !query.contains("currentUser")
                && !query.contains("viewer")
                && !query.contains("user(");
    }

    public static Plan analyzeRequestBody(String jsonText) {
        if (jsonText == null) {
            return Plan.passThrough();
        }
        String trimmed = jsonText.trim();
        if (trimmed.isEmpty()) {
            return Plan.passThrough();
        }

        try {
            Object parsed = new JSONTokener(trimmed).nextValue();
            if (parsed instanceof JSONObject) {
                return analyzeSingleOp((JSONObject) parsed);
            }
            if (parsed instanceof JSONArray) {
                return analyzeBatchOps((JSONArray) parsed);
            }
        } catch (JSONException ignored) {
            return Plan.passThrough();
        }
        return Plan.passThrough();
    }

    private static Plan analyzeSingleOp(JSONObject op) throws JSONException {
        switch (classifyOperation(op)) {
            case PURE_PLAYBACK:
                return Plan.stripAuthOnly();
            case HYBRID_THEATRE_PRELOAD:
                return Plan.dualFetchSingleTheatre();
            case HYBRID_DISCOVERY_PRELOAD:
                return Plan.scrubSingleDiscovery();
            case HYBRID_FEED_VAR:
                JSONObject sanitized = sanitizeFeedVarsCopy(op);
                return new Plan(
                        PlanMode.REWRITE_AUTH_ONLY,
                        sanitized.toString().getBytes(StandardCharsets.UTF_8),
                        null,
                        0,
                        null,
                        null,
                        null,
                        null
                );
            case NORMAL:
            default:
                return Plan.passThrough();
        }
    }

    private static Plan analyzeBatchOps(JSONArray batch) throws JSONException {
        int n = batch.length();
        if (n == 0) {
            return Plan.passThrough();
        }

        OpKind[] kinds = new OpKind[n];
        int pureCount = 0;
        int theatreCount = 0;
        int feedVarCount = 0;
        int discoveryCount = 0;
        boolean[] scrubDiscovery = new boolean[n];

        for (int i = 0; i < n; i++) {
            JSONObject obj = batch.optJSONObject(i);
            OpKind kind = classifyOperation(obj);
            kinds[i] = kind;
            if (kind == OpKind.PURE_PLAYBACK) {
                pureCount++;
            } else if (kind == OpKind.HYBRID_THEATRE_PRELOAD) {
                theatreCount++;
            } else if (kind == OpKind.HYBRID_FEED_VAR) {
                feedVarCount++;
            } else if (kind == OpKind.HYBRID_DISCOVERY_PRELOAD) {
                discoveryCount++;
                scrubDiscovery[i] = true;
            }
        }

        if (pureCount == 0 && theatreCount == 0 && feedVarCount == 0 && discoveryCount == 0) {
            return Plan.passThrough();
        }
        if (pureCount == n) {
            return Plan.stripAuthOnly();
        }
        if (pureCount == 0 && theatreCount == 0) {
            byte[] rewrittenBytes = null;
            if (feedVarCount > 0) {
                JSONArray rewritten = new JSONArray();
                for (int i = 0; i < n; i++) {
                    JSONObject obj = batch.optJSONObject(i);
                    rewritten.put(kinds[i] == OpKind.HYBRID_FEED_VAR
                            ? sanitizeFeedVarsCopy(obj)
                            : (obj != null ? obj : batch.get(i)));
                }
                rewrittenBytes = rewritten.toString().getBytes(StandardCharsets.UTF_8);
            }
            return new Plan(
                    discoveryCount > 0
                            ? PlanMode.SCRUB_DISCOVERY_RESPONSE
                            : PlanMode.REWRITE_AUTH_ONLY,
                    rewrittenBytes,
                    null,
                    n,
                    null,
                    null,
                    null,
                    discoveryCount > 0 ? scrubDiscovery : null
            );
        }

        JSONArray authBatch = new JSONArray();
        JSONArray anonBatch = new JSONArray();
        int[] authOrig = new int[n];
        int[] anonOrig = new int[pureCount + theatreCount];
        boolean[] anonIsTheatre = new boolean[pureCount + theatreCount];
        int authIdx = 0;
        int anonIdx = 0;

        for (int i = 0; i < n; i++) {
            JSONObject obj = batch.optJSONObject(i);
            OpKind kind = kinds[i];
            if (kind == OpKind.PURE_PLAYBACK) {
                anonBatch.put(obj);
                anonOrig[anonIdx] = i;
                anonIsTheatre[anonIdx] = false;
                anonIdx++;
            } else if (kind == OpKind.HYBRID_THEATRE_PRELOAD) {
                authBatch.put(obj);
                authOrig[authIdx++] = i;

                anonBatch.put(obj);
                anonOrig[anonIdx] = i;
                anonIsTheatre[anonIdx] = true;
                anonIdx++;
            } else if (kind == OpKind.HYBRID_FEED_VAR) {
                authBatch.put(sanitizeFeedVarsCopy(obj));
                authOrig[authIdx++] = i;
            } else {
                authBatch.put(obj != null ? obj : batch.get(i));
                authOrig[authIdx++] = i;
            }
        }

        int[] finalAuthOrig = new int[authIdx];
        System.arraycopy(authOrig, 0, finalAuthOrig, 0, authIdx);

        return new Plan(
                PlanMode.SPLIT_BATCH,
                authBatch.toString().getBytes(StandardCharsets.UTF_8),
                anonBatch.toString().getBytes(StandardCharsets.UTF_8),
                n,
                finalAuthOrig,
                anonOrig,
                anonIsTheatre,
                discoveryCount > 0 ? scrubDiscovery : null
        );
    }

    private static JSONObject sanitizeFeedVarsCopy(JSONObject op) throws JSONException {
        JSONObject copy = new JSONObject(op.toString());
        JSONObject vars = copy.optJSONObject("variables");
        if (vars != null) {
            if (vars.has("includePlaybackAccessToken")) {
                vars.put("includePlaybackAccessToken", false);
            }
            if (vars.has("withPreviewToken")) {
                vars.put("withPreviewToken", false);
            }
        }
        return copy;
    }

    /**
     * Scrubs OAuth-bound {@code playbackAccessToken} fields from {@code FeedStream} entries in
     * {@code MwebDiscoveryFeedPreloadQuery} responses so the Discovery feed preloader falls back
     * to anonymous {@code StreamAccessTokenQuery} fetches through the proxy. Leaves
     * {@code FeedClip}, user state, and all other fields untouched. Returns {@code null} if nothing
     * was modified or on malformed input.
     */
    public static String scrubDiscoveryFeedResponse(String respJson, Plan plan) {
        if (respJson == null) {
            return null;
        }
        try {
            Object parsed = new JSONTokener(respJson).nextValue();
            if (parsed instanceof JSONObject) {
                return scrubDiscoveryObject((JSONObject) parsed) ? parsed.toString() : null;
            }
            if (parsed instanceof JSONArray && plan != null
                    && plan.scrubDiscoveryOrigIndices != null) {
                JSONArray arr = (JSONArray) parsed;
                boolean modified = false;
                int limit = Math.min(arr.length(), plan.scrubDiscoveryOrigIndices.length);
                for (int i = 0; i < limit; i++) {
                    if (plan.scrubDiscoveryOrigIndices[i]) {
                        JSONObject item = arr.optJSONObject(i);
                        if (item != null && scrubDiscoveryObject(item)) {
                            modified = true;
                        }
                    }
                }
                return modified ? arr.toString() : null;
            }
        } catch (JSONException ignored) {
        }
        return null;
    }

    private static boolean scrubDiscoveryObject(JSONObject respObj) throws JSONException {
        if (respObj == null) {
            return false;
        }
        JSONObject data = respObj.optJSONObject("data");
        if (data == null) {
            return false;
        }
        JSONObject feedItems = data.optJSONObject("feedItems");
        if (feedItems == null) {
            return false;
        }
        JSONArray edges = feedItems.optJSONArray("edges");
        if (edges == null) {
            return false;
        }
        boolean modified = false;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            if (edge == null) {
                continue;
            }
            JSONObject node = edge.optJSONObject("node");
            if (node == null) {
                continue;
            }
            if (scrubFeedStreamNode(node)) {
                modified = true;
            }
            // Also check FeedShelf.items[] which can contain FeedStream cards.
            JSONArray shelfItems = node.optJSONArray("items");
            if (shelfItems != null) {
                for (int j = 0; j < shelfItems.length(); j++) {
                    JSONObject shelfItem = shelfItems.optJSONObject(j);
                    if (shelfItem != null && scrubFeedStreamNode(shelfItem)) {
                        modified = true;
                    }
                }
            }
        }
        return modified;
    }

    private static boolean scrubFeedStreamNode(JSONObject node) throws JSONException {
        if (!"FeedStream".equals(node.optString("__typename", ""))) {
            return false;
        }
        JSONObject content = node.optJSONObject("content");
        if (content == null || content.optJSONObject("playbackAccessToken") == null) {
            return false;
        }
        content.put("playbackAccessToken", JSONObject.NULL);
        return true;
    }

    /**
     * Splices anonymous {@code streamPlaybackAccessToken} / {@code videoPlaybackAccessToken} from
     * {@code anonRespJson} into {@code authRespJson} while keeping authenticated {@code user.self}
     * and chat data intact. Returns {@code null} on malformed inputs so caller can fail open.
     */
    public static String spliceTheatrePreloadResponse(String authRespJson, String anonRespJson) {
        if (authRespJson == null || anonRespJson == null) {
            return null;
        }
        try {
            Object authParsed = new JSONTokener(authRespJson).nextValue();
            Object anonParsed = new JSONTokener(anonRespJson).nextValue();
            if (!(authParsed instanceof JSONObject) || !(anonParsed instanceof JSONObject)) {
                return null;
            }
            JSONObject authObj = (JSONObject) authParsed;
            JSONObject anonObj = (JSONObject) anonParsed;
            spliceTheatreObjects(authObj, anonObj);
            return authObj.toString();
        } catch (JSONException e) {
            return null;
        }
    }

    private static boolean spliceTheatreObjects(JSONObject authObj, JSONObject anonObj)
            throws JSONException {
        if (authObj == null || anonObj == null) {
            return false;
        }
        JSONObject authData = authObj.optJSONObject("data");
        JSONObject anonData = anonObj.optJSONObject("data");
        if (authData == null || anonData == null) {
            return false;
        }
        boolean spliced = false;
        for (String field : new String[]{"streamPlaybackAccessToken", "videoPlaybackAccessToken"}) {
            JSONObject anonToken = anonData.optJSONObject(field);
            if (anonToken != null
                    && !anonToken.optString("value", "").isEmpty()
                    && !anonToken.optString("signature", "").isEmpty()) {
                authData.put(field, anonToken);
                spliced = true;
            }
        }
        return spliced;
    }

    /**
     * Merges split batch response arrays back into the original batch order.
     * Returns {@code null} if either response cannot be aligned safely.
     */
    public static String mergeBatchResponses(
            String authRespJson,
            String anonRespJson,
            Plan plan
    ) {
        if (authRespJson == null || anonRespJson == null || plan == null
                || plan.mode != PlanMode.SPLIT_BATCH) {
            return null;
        }
        try {
            Object authParsed = new JSONTokener(authRespJson).nextValue();
            Object anonParsed = new JSONTokener(anonRespJson).nextValue();
            if (!(authParsed instanceof JSONArray) || !(anonParsed instanceof JSONArray)) {
                return null;
            }
            JSONArray authArr = (JSONArray) authParsed;
            JSONArray anonArr = (JSONArray) anonParsed;
            if (authArr.length() != plan.authOrigIndices.length
                    || anonArr.length() != plan.anonOrigIndices.length) {
                return null;
            }

            Object[] merged = new Object[plan.totalBatchSize];
            for (int i = 0; i < plan.authOrigIndices.length; i++) {
                int origIdx = plan.authOrigIndices[i];
                Object item = authArr.get(i);
                if (plan.scrubDiscoveryOrigIndices != null
                        && origIdx < plan.scrubDiscoveryOrigIndices.length
                        && plan.scrubDiscoveryOrigIndices[origIdx]
                        && item instanceof JSONObject) {
                    scrubDiscoveryObject((JSONObject) item);
                }
                merged[origIdx] = item;
            }
            for (int i = 0; i < plan.anonOrigIndices.length; i++) {
                int origIdx = plan.anonOrigIndices[i];
                if (plan.anonIsTheatreCompanion[i]) {
                    Object authItem = merged[origIdx];
                    if (authItem instanceof JSONObject && anonArr.opt(i) instanceof JSONObject) {
                        spliceTheatreObjects((JSONObject) authItem, anonArr.getJSONObject(i));
                    }
                } else {
                    merged[origIdx] = anonArr.get(i);
                }
            }

            JSONArray result = new JSONArray();
            for (int i = 0; i < merged.length; i++) {
                result.put(merged[i] != null ? merged[i] : JSONObject.NULL);
            }
            return result.toString();
        } catch (JSONException e) {
            return null;
        }
    }
}
