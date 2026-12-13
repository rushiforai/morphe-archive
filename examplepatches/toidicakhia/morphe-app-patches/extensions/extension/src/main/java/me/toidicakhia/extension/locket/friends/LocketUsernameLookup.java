package me.toidicakhia.extension.locket.friends;

import android.text.TextUtils;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Username-search fallback for modified builds where Play Integrity cannot
 * provide a Firebase App Check token.
 *
 * <p>Locket's {@code getUserByUsername} callable is App Check gated. The
 * public profile at {@code https://locket.cam/<username>} and the
 * {@code fetchUserV2} callable are not. When the Functions dispatcher runs
 * without an App Check token, this helper resolves the username through those
 * two public paths and returns the same callable result shape the stock
 * endpoint uses. A genuine build with a working App Check token never enters
 * this path.
 */
@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String TAG = "LocketUsernameLookup";
    private static final String PUBLIC_PROFILE = "https://locket.cam/";
    private static final Pattern PUBLIC_UID = Pattern.compile(
            "users(?:%2F|/)([A-Za-z0-9]{10,})", Pattern.CASE_INSENSITIVE);
    private static final Pattern HANDLE = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private static final ExecutorService WARMUP_EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final ExecutorService APPCHECK_PROBE_EXECUTOR =
            Executors.newSingleThreadExecutor();
    private static final AtomicBoolean APPCHECK_PROBE_STARTED = new AtomicBoolean(false);
    // 0 = unknown, 1 = usable token observed, 2 = no usable token observed.
    private static volatile int appCheckState;

    private LocketUsernameLookup() {
    }

    /**
     * Called from the flattened Firebase Functions token provider
     * ({@code Lw25;->W}) before it starts a Play Integrity exchange. The
     * first call only kicks off a one-time background probe and lets the
     * stock exchange run; once the probe has seen that no usable App Check
     * token can be issued, later calls return true so the caller answers
     * with the placeholder token immediately instead of paying a doomed
     * exchange (challenge request, integrity token, exchange POST) for
     * every callable. A build whose exchange works is never short-circuited.
     */
    public static boolean shouldShortCircuitAppCheck() {
        if (appCheckState == 2) {
            return true;
        }
        if (appCheckState == 0 && APPCHECK_PROBE_STARTED.compareAndSet(false, true)) {
            APPCHECK_PROBE_EXECUTOR.submit(() -> {
                boolean usable;
                try {
                    usable = hasAppCheckToken(15);
                } catch (Throwable error) {
                    usable = false;
                }
                appCheckState = usable ? 1 : 2;
                LocketLogger.d(TAG, "AppCheck probe usable=" + usable
                        + ", short-circuit=" + !usable);
            });
        }
        return false;
    }

    /**
     * Friendship-status fallback for modified builds where Play Integrity
     * cannot provide a Firebase App Check token. {@code fetchUserV2} is not
     * App Check gated and its user object carries {@code friendship_status}
     * (the same enum {@code getFriendshipStatus} returns), so this resolves
     * the status through it and returns the stock callable envelope.
     * Returns null when this is not a friendship-status lookup, App Check
     * works, or the fallback cannot answer, so the stock callable runs.
     */
    public static String lookupFriendshipJson(String callableName, String dataJson) {
        if (!"getFriendshipStatus".equals(callableName) || dataJson == null) {
            return null;
        }
        String userId;
        try {
            JSONObject data = new JSONObject(dataJson);
            userId = data.optString("user_id", "").trim();
        } catch (Exception ignored) {
            return null;
        }
        if (TextUtils.isEmpty(userId)) {
            return null;
        }
        try {
            return EXECUTOR.submit(() -> lookupFriendshipJsonBlocking(userId)).get(
                    30, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String lookupFriendshipJsonBlocking(String userId) {
        if (hasAppCheckToken()) {
            return null;
        }
        try {
            String authToken = authToken();
            if (TextUtils.isEmpty(authToken)) {
                return null;
            }
            JSONObject data = new JSONObject();
            data.put("user_uid", userId);
            JSONObject body = new JSONObject();
            body.put("data", data);
            JSONObject response = postJson(
                    new URL("https://" + functionsHost() + "/fetchUserV2"),
                    authToken,
                    body.toString());
            JSONObject result = response.optJSONObject("result");
            JSONObject user = result == null ? null : result.optJSONObject("data");
            if (user == null) {
                return null;
            }
            String status = user.optString("friendship_status", "NONE");
            if (!status.matches("[A-Z][A-Z_]{1,30}")) {
                status = "NONE";
            }
            JSONObject out = new JSONObject();
            out.put("data", status);
            out.put("status", 200);
            return out.toString();
        } catch (Exception error) {
            LocketLogger.w(TAG, "Friendship fallback failed", error);
            return null;
        }
    }

    /**
     * Called from {@code com.google.firebase.functions.b.j}. Returns null when
     * this is not a username lookup or the request already has an App Check
     * token, so the stock callable runs unchanged.
     */
    public static Task<Object> lookup(URL url, Object data, String authToken) {
        if (url == null || TextUtils.isEmpty(authToken)) {
            return null;
        }
        if (!"/getUserByUsername".equals(url.getPath())) {
            return null;
        }
        String username = username(data);
        if (TextUtils.isEmpty(username) || !HANDLE.matcher(username).matches()) {
            return null;
        }
        return Tasks.call(EXECUTOR, () -> {
            Map<String, Object> result;
            try {
                result = lookupBlocking(url, username, authToken);
            } catch (Exception error) {
                LocketLogger.w(TAG, "Username fallback failed for @" + username, error);
                result = error(message(error), 502);
            }
            return wrap(result);
        });
    }

    /**
     * Native (2.2.3) entry point called from the callable invoker with the
     * callable name and its serialized JSON payload. Returns the raw JSON
     * response string the stock invoker would produce, or null when the
     * stock callable should run (not a username lookup, App Check works, or
     * the fallback failed).
     */
    public static String lookupUsernameJson(String callableName, String dataJson) {
        if (!"getUserByUsername".equals(callableName) || dataJson == null) {
            return null;
        }
        String username;
        try {
            JSONObject data = new JSONObject(dataJson);
            username = data.optString("username", "").trim().replaceFirst("^@", "");
        } catch (Exception ignored) {
            return null;
        }
        if (TextUtils.isEmpty(username) || !HANDLE.matcher(username).matches()) {
            return null;
        }
        // The callable invoker runs on the main thread in 2.2.3; run the
        // blocking fallback on the background executor and wait briefly.
        try {
            return EXECUTOR.submit(() -> lookupUsernameJsonBlocking(username)).get(
                    45, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String lookupUsernameJsonBlocking(String username) {
        if (hasAppCheckToken()) {
            return null;
        }
        try {
            java.util.List<String> candidates = resolveUidCandidates(username);
            if (candidates.isEmpty()) {
                return errorJson("No Locket user named @" + username + ".", 404);
            }
            String authToken = authToken();
            if (TextUtils.isEmpty(authToken)) {
                return null;
            }
            JSONObject lastResult = null;
            long deadlineMs = System.currentTimeMillis() + 20000L;
            for (String uid : candidates) {
                if (System.currentTimeMillis() > deadlineMs) {
                    LocketLogger.w(TAG, "Username fallback deadline exceeded for @" + username);
                    return null;
                }
                LocketLogger.d(TAG, "fetchUserV2 try " + uid + " via " + functionsHost());
                JSONObject response = postJson(
                        new URL("https://" + functionsHost() + "/fetchUserV2"),
                        authToken,
                        "{\"data\":{\"user_uid\":\"" + uid + "\"}}");
                JSONObject result = response.optJSONObject("result");
                if (result == null) {
                    continue;
                }
                lastResult = result;
                int status = result.optInt("status", 0);
                LocketLogger.d(TAG, "fetchUserV2 candidate " + uid + " -> status " + status);
                JSONObject user = result.optJSONObject("data");
                if (status == 200 && user != null) {
                    JSONObject out = new JSONObject();
                    out.put("data", user);
                    out.put("status", 200);
                    return out.toString();
                }
            }
            if (lastResult != null) {
                int status = lastResult.optInt("status", 0);
                return errorJson(
                        errorText(lastResult, "Locket could not load @" + username + "."),
                        status == 0 ? 502 : status);
            }
            return errorJson("Locket returned an invalid user response.", 502);
        } catch (Exception error) {
            LocketLogger.w(TAG, "Username fallback failed for @" + username, error);
            return errorJson(message(error), 502);
        }
    }

    /** Functions host for the default region, from the Firebase project id. */
    private static String functionsHost() throws Exception {
        try {
            Class<?> appClass = Class.forName("com.google.firebase.FirebaseApp");
            Object app = appClass.getMethod("getInstance").invoke(null);
            Object options = appClass.getMethod("getOptions").invoke(app);
            Object projectId = options.getClass().getMethod("getProjectId").invoke(options);
            return "us-central1-" + projectId + ".cloudfunctions.net";
        } catch (Throwable ignored) {
            // In the flattened 2.2.3 build FirebaseApp/FirebaseOptions are
            // R8-renamed (no class under that name exists), so reflection
            // always fails. The production project id is pinned by the
            // patch compatibility target (Locket 2.2.3); fall back to it.
            return "us-central1-locket-4252a.cloudfunctions.net";
        }
    }

    /**
     * True only when Firebase App Check returns a real Play Integrity token
     * (a long three-segment JWT). Modified/emulator builds often receive a
     * short placeholder or debug token that the server rejects, which the
     * stock callable would send anyway and fail with 401.
     */
    private static boolean hasAppCheckToken() {
        return hasAppCheckToken(3);
    }

    private static boolean hasAppCheckToken(long timeoutSeconds) {
        try {
            Class<?> appCheck = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck");
            Object instance = appCheck.getMethod("getInstance").invoke(null);
            Object task = appCheck.getMethod("getToken", boolean.class).invoke(instance, false);
            Object result = Tasks.await((Task<?>) task, timeoutSeconds,
                    java.util.concurrent.TimeUnit.SECONDS);
            if (result == null) {
                LocketLogger.d(TAG, "AppCheck token unavailable (null result), using fallback");
                return false;
            }
            Object token = result.getClass().getMethod("getToken").invoke(result);
            String value = token == null ? "" : String.valueOf(token);
            boolean usable = value.length() > 100 && value.split("\\.").length == 3;
            LocketLogger.d(TAG, "AppCheck token usable=" + usable
                    + " (length=" + value.length() + "), fallback=" + !usable);
            return usable;
        } catch (Throwable error) {
            LocketLogger.d(TAG, "AppCheck token unavailable (" + error + "), using fallback");
            return false;
        }
    }

    private static volatile String cachedAuthToken;
    private static volatile long cachedAuthTokenAtMs;
    private static final long AUTH_TOKEN_TTL_MS = 45 * 60 * 1000L;

    /**
     * Warms the cached Firebase ID token on a background thread at process
     * start. The token task needs the main thread to complete, so fetching
     * it lazily inside the (main-thread) callable hook would deadlock.
     */
    private static final AtomicBoolean WARMUP_IN_FLIGHT = new AtomicBoolean(false);

    public static void warmUp() {
        if (cachedAuthToken != null) {
            return;
        }
        // install() calls this on every resume. Without the in-flight gate,
        // each resume queued another 30 s retry chain on the single-thread
        // executor while logged out, so token fetches ran back to back for
        // minutes. Only one chain may run at a time.
        if (!WARMUP_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }
        WARMUP_EXECUTOR.submit(() -> {
            try {
                // FirebaseApp initializes lazily in this build; retry until it
                // is ready or the process has had ample time to initialize it.
                for (int attempt = 0; attempt < 15 && cachedAuthToken == null; attempt++) {
                    String token = fetchAuthTokenBlocking();
                    if (token != null && !token.isEmpty()) {
                        cachedAuthToken = token;
                        cachedAuthTokenAtMs = System.currentTimeMillis();
                        LocketLogger.d(TAG, "Warmed Firebase ID token cache");
                        return;
                    }
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            } finally {
                WARMUP_IN_FLIGHT.set(false);
            }
        });
    }

    private static String authToken() {
        String cached = cachedAuthToken;
        // Firebase ID tokens expire after about an hour; never hand out a
        // stale cached token (the fallback would answer 401 forever until
        // the process restarts).
        if (cached != null && !cached.isEmpty()
                && System.currentTimeMillis() - cachedAuthTokenAtMs < AUTH_TOKEN_TTL_MS) {
            return cached;
        }
        String fresh = fetchAuthTokenBlocking();
        if (fresh != null && !fresh.isEmpty()) {
            cachedAuthToken = fresh;
            cachedAuthTokenAtMs = System.currentTimeMillis();
        }
        return fresh;
    }

    private static String fetchAuthTokenBlocking() {
        try {
            Class<?> auth = Class.forName("com.google.firebase.auth.FirebaseAuth");
            Object instance = auth.getMethod("getInstance").invoke(null);
            // Current user lives in field "f" in the flattened build.
            java.lang.reflect.Field userField = auth.getDeclaredField("f");
            userField.setAccessible(true);
            Object user = userField.get(instance);
            if (user == null) {
                LocketLogger.d(TAG, "No current Firebase user for fetchUserV2");
                return null;
            }
            // FirebaseAuth.d(FirebaseUser, boolean) is getAccessToken in the
            // flattened build. Do not call the user's no-arg "e": that is
            // sendEmailVerification, and the warm-up retry loop would mail a
            // verification link on every attempt.
            Object task = getAccessTokenTask(auth, instance, user);
            Object result = Tasks.await((Task<?>) task, 20, java.util.concurrent.TimeUnit.SECONDS);
            if (result == null) {
                return null;
            }
            if (result instanceof String) {
                return (String) result;
            }
            LocketLogger.d(TAG, "ID token result class: " + result.getClass().getName());
            try {
                Object token = result.getClass().getMethod("getToken").invoke(result);
                return token == null ? null : String.valueOf(token);
            } catch (NoSuchMethodException ignored) {
                // Flattened GetTokenResult keeps the string in field "a".
                java.lang.reflect.Field tokenField = result.getClass().getDeclaredField("a");
                tokenField.setAccessible(true);
                Object token = tokenField.get(result);
                return token == null ? null : String.valueOf(token);
            }
        } catch (IllegalStateException notReady) {
            // FirebaseApp initializes lazily; warm-up retries handle this.
            LocketLogger.d(TAG, "Firebase not ready yet: " + notReady.getMessage());
            return null;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Failed to obtain Firebase auth token", error);
            return null;
        }
    }

    /**
     * Invokes the flattened FirebaseAuth getAccessToken method, whose
     * parameter names and user type differ per Locket build.
     */
    private static Object getAccessTokenTask(Class<?> authClass, Object auth, Object user)
            throws Exception {
        for (java.lang.reflect.Method method : authClass.getDeclaredMethods()) {
            if (!"d".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters[1] != boolean.class
                    || !parameters[0].isAssignableFrom(user.getClass())) {
                continue;
            }
            method.setAccessible(true);
            return method.invoke(auth, user, false);
        }
        throw new NoSuchMethodException("FirebaseAuth getAccessToken");
    }

    private static String errorJson(String messageText, int status) {
        try {
            JSONObject out = new JSONObject();
            out.put("errors", new JSONArray().put(messageText));
            out.put("status", status);
            return out.toString();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String username(Object data) {
        Object value = null;
        if (data instanceof Map) {
            value = ((Map<?, ?>) data).get("username");
        } else if (data instanceof JSONObject) {
            value = ((JSONObject) data).opt("username");
        }
        if (value == null || value == JSONObject.NULL) {
            return null;
        }
        return String.valueOf(value).trim().replaceFirst("^@", "");
    }

    private static Map<String, Object> lookupBlocking(URL callUrl, String username,
                                                      String authToken) throws Exception {
        String uid = resolveUid(username);
        if (uid == null) {
            return error("No Locket user named @" + username + ".", 404);
        }

        URL userUrl = new URL(callUrl, "fetchUserV2");
        String body = "{\"data\":{\"user_uid\":\"" + uid + "\"}}";
        JSONObject response = postJson(userUrl, authToken, body);
        JSONObject result = response.optJSONObject("result");
        if (result == null) {
            return error("Locket returned an invalid user response.", 502);
        }

        int status = result.optInt("status", 0);
        JSONObject user = result.optJSONObject("data");
        if (status != 200 || user == null) {
            return error(errorText(result, "Locket could not load @" + username + "."),
                    status == 0 ? 502 : status);
        }

        Map<String, Object> out = new HashMap<>();
        out.put("data", toMap(user));
        out.put("status", 200);
        return out;
    }

    private static final Pattern INVITE_TOKEN = Pattern.compile(
            "invites(?:%2F|/)([A-Za-z0-9]{16,64})");

    /**
     * Collects uid candidates from the public profile page. Older pages
     * embedded `users/<uid>`; current pages redirect through an invite link
     * whose token starts with the uid, so several prefixes are tried in
     * order against `fetchUserV2`.
     */
    private static java.util.List<String> resolveUidCandidates(String username) throws Exception {
        java.util.List<String> candidates = new java.util.ArrayList<>();
        URL url = new URL(PUBLIC_PROFILE
                + URLEncoder.encode(username.toLowerCase(java.util.Locale.US), "UTF-8")
                        .replace("+", "%20"));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36");
        connection.setRequestProperty("Accept", "text/html,application/xhtml+xml");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                LocketLogger.d(TAG, "Public page for @" + username + " returned HTTP " + status);
                return candidates;
            }
            String page = read(connection.getInputStream());
            Matcher uidMatcher = PUBLIC_UID.matcher(page);
            while (uidMatcher.find()) {
                addCandidate(candidates, uidMatcher.group(1));
            }
            Matcher inviteMatcher = INVITE_TOKEN.matcher(page);
            while (inviteMatcher.find()) {
                String token = inviteMatcher.group(1);
                addCandidate(candidates, token);
                if (token.length() > 28) {
                    addCandidate(candidates, token.substring(0, 28));
                }
                if (token.length() > 26) {
                    addCandidate(candidates, token.substring(0, 26));
                }
            }
            LocketLogger.d(TAG, "Public page for @" + username + " yielded candidates " + candidates);
            return candidates;
        } finally {
            connection.disconnect();
        }
    }

    private static void addCandidate(java.util.List<String> candidates, String value) {
        if (value != null && !value.isEmpty() && !candidates.contains(value)) {
            candidates.add(value);
        }
    }

    /** First candidate only; kept for the legacy Task-based fallback. */
    private static String resolveUid(String username) throws Exception {
        java.util.List<String> candidates = resolveUidCandidates(username);
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    private static JSONObject postJson(URL url, String authToken, String body) throws Exception {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(6000);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setFixedLengthStreamingMode(bytes.length);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + authToken);
        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }
            int status = connection.getResponseCode();
            InputStream input = status >= 400 ? connection.getErrorStream()
                    : connection.getInputStream();
            String text = input == null ? "" : read(input);
            return new JSONObject(text);
        } finally {
            connection.disconnect();
        }
    }

    private static String read(InputStream input) throws Exception {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) >= 0 && text.length() < 1_000_000) {
                text.append(buffer, 0, count);
            }
        }
        return text.toString();
    }

    /**
     * Wraps the callable result in Firebase Functions' response holder.
     * Reflection keeps the extension independent of the app's obfuscated
     * class names at compile time.
     */
    private static Object wrap(Map<String, Object> result) throws Exception {
        Class<?> response = Class.forName("Cd.s");
        return response.getConstructor(Object.class).newInstance(result);
    }

    private static Map<String, Object> error(String message, int status) {
        Map<String, Object> result = new HashMap<>();
        result.put("errors", Collections.singletonList(message));
        result.put("status", status);
        return result;
    }

    private static String errorText(JSONObject result, String fallback) {
        JSONArray errors = result.optJSONArray("errors");
        if (errors == null || errors.length() == 0) {
            return fallback;
        }
        List<String> messages = new ArrayList<>();
        for (int i = 0; i < errors.length(); i++) {
            String message = errors.optString(i, "").trim();
            if (!message.isEmpty()) {
                messages.add(message);
            }
        }
        return messages.isEmpty() ? fallback : TextUtils.join(", ", messages);
    }

    private static String message(Exception error) {
        String message = error.getMessage();
        return TextUtils.isEmpty(message) ? error.getClass().getSimpleName() : message;
    }

    private static Map<String, Object> toMap(JSONObject json) throws Exception {
        Map<String, Object> map = new HashMap<>();
        Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = json.get(key);
            if (value == JSONObject.NULL) {
                value = null;
            } else if (value instanceof JSONObject) {
                value = toMap((JSONObject) value);
            } else if (value instanceof JSONArray) {
                value = toList((JSONArray) value);
            }
            map.put(key, value);
        }
        return map;
    }

    private static List<Object> toList(JSONArray array) throws Exception {
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object value = array.get(i);
            if (value == JSONObject.NULL) {
                value = null;
            } else if (value instanceof JSONObject) {
                value = toMap((JSONObject) value);
            } else if (value instanceof JSONArray) {
                value = toList((JSONArray) value);
            }
            list.add(value);
        }
        return list;
    }
}
