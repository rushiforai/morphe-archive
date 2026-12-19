package app.dabrogost.extension.twitch.chat;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Dual-layer automatic Channel Points bonus chest claimer:
 * <ol>
 *   <li><b>UI layer (portrait / open chat):</b> watches React Native
 *       {@code channel-points-claimable-chest} and triggers Twitch's native {@code claimBonus()}
 *       press handler so Apollo cache updates and the native {@code +50} animation play normally.</li>
 *   <li><b>Background GQL layer (fullscreen / mini-player / audio-only):</b> observes PubSub
 *       {@code claim-available} frames and GraphQL {@code availableClaim} responses and invokes
 *       {@code ClaimCommunityPoints} after a short grace period if the UI layer hasn't already
 *       claimed that {@code claimID}.</li>
 * </ol>
 */
public final class ChannelPointsAutoClaimer {
    private static final String GQL_ENDPOINT = "https://gql.twitch.tv/gql";
    private static final String CLAIM_MUTATION =
            "mutation ClaimCommunityPoints($input: ClaimCommunityPointsInput!) {"
                    + " claimCommunityPoints(input: $input) {"
                    + "   claim { id pointsEarnedBaseline pointsEarnedTotal }"
                    + "   currentPoints"
                    + "   error { code }"
                    + " }"
                    + "}";

    private static final long UI_INITIAL_CLICK_DELAY_MS = 600L;
    private static final long UI_FALLBACK_CLICK_DELAY_MS = 1_200L;
    private static final long UI_COOLDOWN_MS = 8_000L;
    private static final long BG_CLAIM_GRACE_DELAY_MS = 2_500L;
    private static final int MAX_TRACKED_CLAIMS = 256;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "morphe-cp-autoclaim");
        t.setDaemon(true);
        return t;
    });

    private static final WeakHashMap<View, Long> LAST_UI_ATTEMPT_MS = new WeakHashMap<>();
    private static final Set<String> SCHEDULED_CLAIM_IDS = ConcurrentHashMap.newKeySet();
    private static final Set<String> CLAIMED_CLAIM_IDS = ConcurrentHashMap.newKeySet();

    // Live in-memory GQL auth headers captured from Twitch's own gql.twitch.tv requests (never persisted).
    private static volatile String lastAuthorization;
    private static volatile String lastClientId;
    private static volatile String lastClientIntegrity;
    private static volatile String lastDeviceId;
    private static volatile String lastUserAgent;

    private ChannelPointsAutoClaimer() {
    }

    public static final class ClaimTarget {
        public final String channelId;
        public final String claimId;
        public final boolean alreadyClaimed;

        public ClaimTarget(String channelId, String claimId, boolean alreadyClaimed) {
            this.channelId = channelId;
            this.claimId = claimId;
            this.alreadyClaimed = alreadyClaimed;
        }
    }

    public static void clearForTests() {
        SCHEDULED_CLAIM_IDS.clear();
        CLAIMED_CLAIM_IDS.clear();
        lastAuthorization = null;
        lastClientId = null;
        lastClientIntegrity = null;
        lastDeviceId = null;
        lastUserAgent = null;
    }

    // -------------------------------------------------------------------------
    // Layer 1: Native React Native chest button auto-click
    // -------------------------------------------------------------------------

    public static void onRnViewTestId(View view, String testId) {
        if (view == null || !"channel-points-claimable-chest".equals(testId)
                || !ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        synchronized (LAST_UI_ATTEMPT_MS) {
            Long prev = LAST_UI_ATTEMPT_MS.get(view);
            if (prev != null && now - prev < UI_COOLDOWN_MS) {
                return;
            }
            LAST_UI_ATTEMPT_MS.put(view, now);
        }

        MAIN_HANDLER.postDelayed(() -> attemptUiClaim(view), UI_INITIAL_CLICK_DELAY_MS);
    }

    private static void attemptUiClaim(View view) {
        if (!ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()
                || !view.isAttachedToWindow() || !view.isShown() || !view.isEnabled()) {
            return;
        }
        try {
            view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null);
            Log.i(ChatFeaturesConfig.TAG, "Triggered Channel Points auto-claim via chest button");
        } catch (Throwable t) {
            Log.w(ChatFeaturesConfig.TAG, "Accessibility click on Channel Points chest failed", t);
        }

        // If the claimable chest is still mounted and visible after a brief wait, dispatch a
        // scoped synthetic tap directly to the chest view as a fallback.
        MAIN_HANDLER.postDelayed(() -> {
            if (!ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()
                    || !view.isAttachedToWindow() || !view.isShown() || !view.isEnabled()
                    || view.getWidth() <= 0 || view.getHeight() <= 0) {
                return;
            }
            try {
                if (!view.performClick()) {
                    dispatchSyntheticTap(view);
                }
            } catch (Throwable t) {
                Log.w(ChatFeaturesConfig.TAG, "Fallback click on Channel Points chest failed", t);
            }
        }, UI_FALLBACK_CLICK_DELAY_MS);
    }

    private static void dispatchSyntheticTap(View view) {
        float cx = view.getWidth() * 0.5f;
        float cy = view.getHeight() * 0.5f;
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, cx, cy, 0);
        MotionEvent up = MotionEvent.obtain(downTime, downTime + 45L, MotionEvent.ACTION_UP, cx, cy, 0);
        try {
            view.dispatchTouchEvent(down);
            view.dispatchTouchEvent(up);
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    // -------------------------------------------------------------------------
    // Layer 2: Background PubSub + GraphQL claim observation & fallback execution
    // -------------------------------------------------------------------------

    public static void captureAuthHeaders(
            String authorization,
            String clientId,
            String clientIntegrity,
            String deviceId,
            String userAgent
    ) {
        if (authorization != null && !authorization.isEmpty()) {
            lastAuthorization = authorization;
        }
        if (clientId != null && !clientId.isEmpty()) {
            lastClientId = clientId;
        }
        if (clientIntegrity != null && !clientIntegrity.isEmpty()) {
            lastClientIntegrity = clientIntegrity;
        }
        if (deviceId != null && !deviceId.isEmpty()) {
            lastDeviceId = deviceId;
        }
        if (userAgent != null && !userAgent.isEmpty()) {
            lastUserAgent = userAgent;
        }
    }

    /** Notes when Twitch's own ApolloClient initiates a ClaimCommunityPoints mutation. */
    public static void observeGqlRequestBody(String requestJson) {
        if (requestJson == null || !requestJson.contains("ClaimCommunityPoints")) {
            return;
        }
        try {
            Object parsed = new JSONTokener(requestJson.trim()).nextValue();
            if (parsed instanceof JSONObject) {
                markClaimFromMutationOp((JSONObject) parsed);
            } else if (parsed instanceof JSONArray) {
                JSONArray arr = (JSONArray) parsed;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject op = arr.optJSONObject(i);
                    if (op != null) {
                        markClaimFromMutationOp(op);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void markClaimFromMutationOp(JSONObject op) {
        if (!"ClaimCommunityPoints".equals(op.optString("operationName", ""))) {
            return;
        }
        JSONObject vars = op.optJSONObject("variables");
        JSONObject input = vars != null ? vars.optJSONObject("input") : null;
        String claimId = input != null ? input.optString("claimID", "") : "";
        if (!claimId.isEmpty()) {
            markClaimed(claimId);
        }
    }

    public static void observeWebSocketMessage(String frame) {
        if (frame == null || frame.isEmpty() || frame.charAt(0) != '{'
                || !ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()) {
            return;
        }
        if (!frame.contains("claim-available") && !frame.contains("claim-claimed")) {
            return;
        }
        ClaimTarget target = extractPubSubClaim(frame);
        if (target == null) {
            return;
        }
        if (target.alreadyClaimed) {
            markClaimed(target.claimId);
        } else {
            scheduleBackgroundClaim(target.channelId, target.claimId);
        }
    }

    public static void observeGqlResponse(String responseJson) {
        if (responseJson == null || responseJson.isEmpty()
                || !responseJson.contains("availableClaim")
                || !ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()) {
            return;
        }
        List<ClaimTarget> targets = extractGqlAvailableClaims(responseJson);
        for (ClaimTarget t : targets) {
            scheduleBackgroundClaim(t.channelId, t.claimId);
        }
    }

    private static void markClaimed(String claimId) {
        if (claimId == null || claimId.isEmpty()) return;
        if (CLAIMED_CLAIM_IDS.size() >= MAX_TRACKED_CLAIMS) {
            CLAIMED_CLAIM_IDS.clear();
        }
        CLAIMED_CLAIM_IDS.add(claimId);
    }

    private static void scheduleBackgroundClaim(String channelId, String claimId) {
        if (channelId == null || channelId.isEmpty() || claimId == null || claimId.isEmpty()) {
            return;
        }
        if (CLAIMED_CLAIM_IDS.contains(claimId)) {
            return;
        }
        if (SCHEDULED_CLAIM_IDS.size() >= MAX_TRACKED_CLAIMS) {
            SCHEDULED_CLAIM_IDS.clear();
        }
        if (!SCHEDULED_CLAIM_IDS.add(claimId)) {
            return;
        }
        SCHEDULER.schedule(() -> executeBackgroundGqlClaim(channelId, claimId),
                BG_CLAIM_GRACE_DELAY_MS, TimeUnit.MILLISECONDS);
    }

    private static void executeBackgroundGqlClaim(String channelId, String claimId) {
        if (!ChatFeaturesConfig.isEffectiveAutoClaimPointsEnabled()
                || CLAIMED_CLAIM_IDS.contains(claimId)) {
            return;
        }
        String auth = lastAuthorization;
        String clientId = lastClientId;
        if (auth == null || auth.isEmpty() || clientId == null || clientId.isEmpty()) {
            return;
        }
        markClaimed(claimId);

        HttpURLConnection conn = null;
        try {
            byte[] payload = buildClaimMutationPayload(channelId, claimId)
                    .getBytes(StandardCharsets.UTF_8);
            conn = (HttpURLConnection) new URL(GQL_ENDPOINT).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(8_000);
            conn.setReadTimeout(8_000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", auth);
            conn.setRequestProperty("Client-ID", clientId);
            String integrity = lastClientIntegrity;
            if (integrity != null && !integrity.isEmpty()) {
                conn.setRequestProperty("Client-Integrity", integrity);
            }
            String deviceId = lastDeviceId;
            if (deviceId != null && !deviceId.isEmpty()) {
                conn.setRequestProperty("X-Device-Id", deviceId);
            }
            String ua = lastUserAgent;
            if (ua != null && !ua.isEmpty()) {
                conn.setRequestProperty("User-Agent", ua);
            }

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            String respText = "";
            if (is != null) {
                try (InputStream in = is; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[1024];
                    int n;
                    while ((n = in.read(buf)) > 0 && out.size() < 32_768) {
                        out.write(buf, 0, n);
                    }
                    respText = new String(out.toByteArray(), StandardCharsets.UTF_8);
                }
            }
            if (code >= 200 && code < 300 && respText.contains("claimCommunityPoints")) {
                Log.i(ChatFeaturesConfig.TAG,
                        "Auto-claimed Channel Points bonus via GQL (channel=" + channelId + ")");
            } else {
                Log.w(ChatFeaturesConfig.TAG,
                        "Background Channel Points claim HTTP " + code + " for channel " + channelId);
            }
        } catch (Throwable t) {
            Log.w(ChatFeaturesConfig.TAG, "Failed background Channel Points claim for channel " + channelId, t);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Pure JSON parsers & builders (unit-tested directly)
    // -------------------------------------------------------------------------

    /**
     * Parses a Twitch PubSub WebSocket frame (Hermes {@code notification.pubsub}, legacy PubSub
     * {@code data.message}, or direct JSON) for {@code claim-available} or {@code claim-claimed}.
     */
    public static ClaimTarget extractPubSubClaim(String wsFrame) {
        if (wsFrame == null || wsFrame.isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(wsFrame);
            // 1. Direct payload
            ClaimTarget direct = parseInnerPubSubClaim(root);
            if (direct != null) {
                return direct;
            }
            // 2. Hermes PubSub envelope: { "notification": { "pubsub": "<json string>" } }
            JSONObject notification = root.optJSONObject("notification");
            if (notification != null) {
                String pubsubStr = notification.optString("pubsub", "");
                if (!pubsubStr.isEmpty()) {
                    ClaimTarget fromHermes = parseInnerPubSubClaim(new JSONObject(pubsubStr));
                    if (fromHermes != null) {
                        return fromHermes;
                    }
                }
            }
            // 3. Legacy PubSub envelope: { "type": "MESSAGE", "data": { "message": "<json string>" } }
            JSONObject data = root.optJSONObject("data");
            if (data != null) {
                String msgStr = data.optString("message", "");
                if (!msgStr.isEmpty()) {
                    return parseInnerPubSubClaim(new JSONObject(msgStr));
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static ClaimTarget parseInnerPubSubClaim(JSONObject obj) {
        if (obj == null) return null;
        String type = obj.optString("type", "");
        boolean isAvailable = "claim-available".equals(type);
        boolean isClaimed = "claim-claimed".equals(type);
        if (!isAvailable && !isClaimed) {
            return null;
        }
        JSONObject data = obj.optJSONObject("data");
        JSONObject claim = data != null ? data.optJSONObject("claim") : null;
        if (claim == null) {
            return null;
        }
        String claimId = claim.optString("id", "");
        if (claimId.isEmpty()) {
            return null;
        }
        String channelId = "";
        JSONObject pointGain = claim.optJSONObject("point_gain");
        if (pointGain != null) {
            channelId = pointGain.optString("channel_id", "");
        }
        if (channelId.isEmpty()) {
            channelId = claim.optString("channel_id", "");
        }
        if (channelId.isEmpty() && isAvailable) {
            return null;
        }
        return new ClaimTarget(channelId, claimId, isClaimed);
    }

    /**
     * Extracts any non-null {@code channel.self.communityPoints.availableClaim.id} entries from a
     * single or batched GraphQL response JSON string.
     */
    public static List<ClaimTarget> extractGqlAvailableClaims(String responseJson) {
        if (responseJson == null || responseJson.isEmpty() || !responseJson.contains("availableClaim")) {
            return Collections.emptyList();
        }
        List<ClaimTarget> out = new ArrayList<>();
        try {
            Object parsed = new JSONTokener(responseJson.trim()).nextValue();
            if (parsed instanceof JSONObject) {
                collectClaimFromGqlEnvelope((JSONObject) parsed, out);
            } else if (parsed instanceof JSONArray) {
                JSONArray arr = (JSONArray) parsed;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject env = arr.optJSONObject(i);
                    if (env != null) {
                        collectClaimFromGqlEnvelope(env, out);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void collectClaimFromGqlEnvelope(JSONObject env, List<ClaimTarget> out) {
        JSONObject data = env.optJSONObject("data");
        JSONObject channel = data != null ? data.optJSONObject("channel") : null;
        if (channel == null) return;
        String channelId = channel.optString("id", "");
        JSONObject self = channel.optJSONObject("self");
        JSONObject cp = self != null ? self.optJSONObject("communityPoints") : null;
        JSONObject claim = cp != null ? cp.optJSONObject("availableClaim") : null;
        String claimId = claim != null ? claim.optString("id", "") : "";
        if (!channelId.isEmpty() && !claimId.isEmpty()) {
            out.add(new ClaimTarget(channelId, claimId, false));
        }
    }

    public static String buildClaimMutationPayload(String channelId, String claimId) throws JSONException {
        JSONObject input = new JSONObject();
        input.put("channelID", channelId);
        input.put("claimID", claimId);

        JSONObject variables = new JSONObject();
        variables.put("input", input);

        JSONObject body = new JSONObject();
        body.put("operationName", "ClaimCommunityPoints");
        body.put("variables", variables);
        body.put("query", CLAIM_MUTATION);
        return body.toString();
    }
}
