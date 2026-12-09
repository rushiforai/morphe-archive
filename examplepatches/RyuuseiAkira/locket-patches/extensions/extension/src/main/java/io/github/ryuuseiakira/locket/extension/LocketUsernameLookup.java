// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketUsernameLookup.java
// Java / Android API 26+ / Play Integrity username-search fallback via locket.cam & fetchUserV2
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (locket.cam public profile -> fetchUserV2 fallback protocol)

package io.github.ryuuseiakira.locket.extension;

import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fallback resolver for {@code /getUserByUsername} on non-root re-signed APKs where Play Integrity
 * cannot produce a Firebase App Check token.
 *
 * <p>Uses {@code https://locket.cam/<username>} (public profile page) followed by Locket's
 * {@code fetchUserV2} callable, wrapping the response in the dynamically discovered
 * {@code HttpsCallableResult} class and dispatching via reflective {@code Tasks.call(Executor, Callable)}
 * so the extension remains 100% independent of R8 class names and Play Services compile dependencies.
 */
@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String PUBLIC_PROFILE_BASE = "https://locket.cam/";
    private static final Pattern PUBLIC_UID_PATTERN = Pattern.compile(
            "users(?:%2F|/)([A-Za-z0-9]{10,})",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern HANDLE_PATTERN = Pattern.compile("[A-Za-z0-9_.]{1,40}");
    private static final int TIMEOUT_MS = 12_000;
    private static final int MAX_RESPONSE_CHARS = 1_000_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_JSON_DEPTH = 32;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketUsernameLookup");
        t.setDaemon(true);
        return t;
    });

    private static volatile String resultWrapperClassName;
    private static volatile Constructor<?> cachedResultCtor;
    private static volatile Method cachedTasksCallMethod;

    private LocketUsernameLookup() {
    }

    /** Called once from {@code MainApplication.onCreate} with the dynamically discovered wrapper class. */
    public static void configureResultClass(String className) {
        if (className != null && !className.trim().isEmpty()) {
            resultWrapperClassName = className.trim();
            cachedResultCtor = null;
        }
    }

    /**
     * Hooked at entry of FirebaseFunctions' callable dispatcher when App Check token is empty.
     *
     * @return a {@code com.google.android.gms.tasks.Task} resolving to {@code HttpsCallableResult},
     * or {@code null} to fall through to the stock callable path.
     */
    public static Object lookup(URL url, Object data, String authToken) {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.USERNAME_LOOKUP_BYPASS)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.USERNAME_LOOKUP_BYPASS)) {
            return null;
        }
        if (url == null || TextUtils.isEmpty(authToken)) {
            return null;
        }
        if (!"https".equalsIgnoreCase(url.getProtocol())) {
            LocketPatchesLogger.warn("UsernameLookup", "Rejected non-HTTPS callable URL");
            return null;
        }
        String path = url.getPath();
        if (path == null || !path.endsWith("/getUserByUsername")) {
            return null;
        }
        String username = extractUsername(data);
        if (TextUtils.isEmpty(username)
                || ".".equals(username)
                || "..".equals(username)
                || !HANDLE_PATTERN.matcher(username).matches()) {
            return null;
        }

        Method tasksCall = resolveTasksCallMethod();
        if (tasksCall == null) {
            LocketPatchesLogger.warn("UsernameLookup", "Tasks.call(Executor, Callable) unavailable; falling back to stock.");
            return null;
        }

        final URL callUrl = url;
        final String handle = username;
        final String token = authToken;
        Callable<Object> task = new Callable<Object>() {
            @Override
            public Object call() throws Exception {
                Map<String, Object> result;
                try {
                    result = lookupBlocking(callUrl, handle, token);
                } catch (Exception error) {
                    LocketPatchesLogger.warn("UsernameLookup", "Fallback failed for @" + handle + ": " + errorMessage(error));
                    result = errorMap(errorMessage(error), 502);
                }
                return wrapResult(result);
            }
        };

        try {
            LocketPatchesLogger.debug("UsernameLookup", "Intercepted /getUserByUsername for @" + handle);
            return tasksCall.invoke(null, EXECUTOR, task);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("UsernameLookup", "Failed to schedule fallback Task: " + t.getMessage());
            return null;
        }
    }

    static String extractUsername(Object data) {
        Object value = null;
        if (data instanceof Map) {
            value = ((Map<?, ?>) data).get("username");
        } else if (data instanceof JSONObject) {
            value = ((JSONObject) data).opt("username");
        }
        if (value == null || value == JSONObject.NULL) {
            return null;
        }
        String cleaned = String.valueOf(value).trim();
        while (cleaned.startsWith("@")) {
            cleaned = cleaned.substring(1).trim();
        }
        return cleaned;
    }

    private static Map<String, Object> lookupBlocking(URL callUrl, String username, String authToken) throws Exception {
        String uid = resolveUidFromPublicProfile(username);
        if (uid == null) {
            return errorMap("No Locket user named @" + username + ".", 404);
        }

        URL fetchUrl = new URL(callUrl, "fetchUserV2");
        JSONObject payloadData = new JSONObject();
        payloadData.put("user_uid", uid);
        JSONObject wrapper = new JSONObject();
        wrapper.put("data", payloadData);

        JSONObject response = postJson(fetchUrl, authToken, wrapper.toString());
        JSONObject result = response.optJSONObject("result");
        if (result == null) {
            return errorMap("Locket returned an invalid user response.", 502);
        }

        int status = result.optInt("status", 0);
        JSONObject user = result.optJSONObject("data");
        if (status != 200 || user == null) {
            return errorMap(
                    extractErrors(result, "Locket could not load @" + username + "."),
                    status == 0 ? 502 : status
            );
        }

        Map<String, Object> out = new HashMap<>();
        out.put("data", jsonToMap(user));
        out.put("status", Integer.valueOf(200));
        return out;
    }

    static boolean isAllowedPublicProfileUrl(URL url) {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())) {
            return false;
        }
        if (url.getUserInfo() != null) {
            return false;
        }
        int port = url.getPort();
        if (port != -1 && port != 443) {
            return false;
        }
        String host = url.getHost();
        if (host == null || host.isEmpty()) {
            return false;
        }
        String lower = host.toLowerCase(Locale.US);
        while (lower.endsWith(".")) {
            lower = lower.substring(0, lower.length() - 1);
        }
        return "locket.cam".equals(lower) || lower.endsWith(".locket.cam");
    }

    private static String resolveUidFromPublicProfile(String username) throws Exception {
        String encoded = URLEncoder.encode(username, "UTF-8").replace("+", "%20");
        URL currentUrl = new URL(PUBLIC_PROFILE_BASE + encoded);
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!isAllowedPublicProfileUrl(currentUrl)) {
                LocketPatchesLogger.warn("UsernameLookup", "Rejected disallowed public profile host");
                return null;
            }
            HttpURLConnection conn = (HttpURLConnection) currentUrl.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36");
            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml");
            try {
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    if (hop >= MAX_REDIRECTS) {
                        LocketPatchesLogger.warn("UsernameLookup", "Too many redirects on locket.cam/@" + username);
                        return null;
                    }
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.trim().isEmpty()) {
                        return null;
                    }
                    currentUrl = new URL(currentUrl, location.trim());
                    continue;
                }
                if (code < 200 || code >= 300) {
                    LocketPatchesLogger.debug("UsernameLookup", "locket.cam/@" + username + " HTTP " + code);
                    return null;
                }
                String body = readStream(conn.getInputStream());
                Matcher matcher = PUBLIC_UID_PATTERN.matcher(body);
                return matcher.find() ? matcher.group(1) : null;
            } finally {
                conn.disconnect();
            }
        }
        return null;
    }

    private static JSONObject postJson(URL url, String authToken, String body) throws Exception {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())) {
            throw new IllegalArgumentException("Refusing to send Bearer token over non-HTTPS URL");
        }
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setFixedLengthStreamingMode(payload.length);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + authToken);
        try {
            try (OutputStream out = conn.getOutputStream()) {
                out.write(payload);
            }
            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String text = stream == null ? "" : readStream(stream);
            return new JSONObject(text);
        } finally {
            conn.disconnect();
        }
    }

    private static String readStream(InputStream input) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
            int n;
            while ((n = reader.read(buf)) >= 0 && sb.length() < MAX_RESPONSE_CHARS) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static Object wrapResult(Map<String, Object> result) throws Exception {
        Constructor<?> ctor = cachedResultCtor;
        if (ctor == null) {
            String clsName = resultWrapperClassName;
            if (clsName == null || clsName.isEmpty()) {
                throw new IllegalStateException("HttpsCallableResult class name was not configured.");
            }
            Class<?> cls = Class.forName(clsName);
            ctor = cls.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            cachedResultCtor = ctor;
        }
        return ctor.newInstance(result);
    }

    private static Method resolveTasksCallMethod() {
        Method cached = cachedTasksCallMethod;
        if (cached != null) {
            return cached;
        }
        try {
            Class<?> tasksCls = Class.forName("com.google.android.gms.tasks.Tasks");
            Method m = tasksCls.getMethod("call", Executor.class, Callable.class);
            cachedTasksCallMethod = m;
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Map<String, Object> errorMap(String message, int status) {
        Map<String, Object> out = new HashMap<>();
        out.put("errors", Collections.singletonList(message));
        out.put("status", Integer.valueOf(status));
        return out;
    }

    private static String extractErrors(JSONObject result, String fallback) {
        JSONArray errors = result.optJSONArray("errors");
        if (errors == null || errors.length() == 0) {
            return fallback;
        }
        List<String> list = new ArrayList<>();
        for (int i = 0; i < errors.length(); i++) {
            String item = errors.optString(i, "").trim();
            if (!item.isEmpty()) {
                list.add(item);
            }
        }
        return list.isEmpty() ? fallback : TextUtils.join(", ", list);
    }

    private static String errorMessage(Exception error) {
        String msg = error.getMessage();
        return TextUtils.isEmpty(msg) ? error.getClass().getSimpleName() : msg;
    }

    static Map<String, Object> jsonToMap(JSONObject json) throws Exception {
        return jsonToMap(json, 0);
    }

    private static Map<String, Object> jsonToMap(JSONObject json, int depth) throws Exception {
        if (depth > MAX_JSON_DEPTH) {
            throw new IllegalArgumentException("JSON nesting depth exceeded (" + MAX_JSON_DEPTH + ")");
        }
        Map<String, Object> map = new HashMap<>();
        Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = json.get(key);
            if (value == JSONObject.NULL) {
                value = null;
            } else if (value instanceof JSONObject) {
                value = jsonToMap((JSONObject) value, depth + 1);
            } else if (value instanceof JSONArray) {
                value = jsonToList((JSONArray) value, depth + 1);
            }
            map.put(key, value);
        }
        return map;
    }

    private static List<Object> jsonToList(JSONArray array, int depth) throws Exception {
        if (depth > MAX_JSON_DEPTH) {
            throw new IllegalArgumentException("JSON nesting depth exceeded (" + MAX_JSON_DEPTH + ")");
        }
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object value = array.get(i);
            if (value == JSONObject.NULL) {
                value = null;
            } else if (value instanceof JSONObject) {
                value = jsonToMap((JSONObject) value, depth + 1);
            } else if (value instanceof JSONArray) {
                value = jsonToList((JSONArray) value, depth + 1);
            }
            list.add(value);
        }
        return list;
    }
}
