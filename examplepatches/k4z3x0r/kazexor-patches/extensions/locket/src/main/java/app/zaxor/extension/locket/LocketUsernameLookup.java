/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketUsernameLookup.java
// Java / Android API 26+ / Clean-room KazeXor TTL-cached username resolver & JSON-tree profile parser

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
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
import java.util.LinkedHashMap;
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
 * Clean-room KazeXor fallback resolver for {@code getUserByUsername} callables when Play Integrity
 * cannot mint an App Check token on non-root re-signed builds.
 *
 * <p>Features a bounded in-memory LRU TTL cache ({@code @handle -> uid}), structured JSON tree
 * extraction from {@code __NEXT_DATA__} with static-path fallback, strict HTTPS host allowlisting,
 * zero redirect-following on Bearer POSTs, and bounded streaming I/O.
 */
@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String PUBLIC_PROFILE_BASE = "https://locket.cam/";
    private static final String[] UID_JSON_KEYS = {"user_uid", "userUid", "userId", "uid"};
    private static final int MAX_CACHE_ENTRIES = 64;
    private static final long UID_CACHE_TTL_MS = 10L * 60L * 1000L;
    private static final int MAX_BODY_CHARS = 512_000;
    private static final int MAX_JSON_WALK_DEPTH = 14;

    private static final Pattern NEXT_DATA_SCRIPT = Pattern.compile(
            "<script[^>]*id=[\"']__NEXT_DATA__[\"'][^>]*>(.*?)</script>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern UID_TOKEN_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{10,128}$");
    private static final Pattern STORAGE_PATH_UID = Pattern.compile(
            "users(?:%2F|/)([A-Za-z0-9_-]{10,128})",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern INLINE_UID_FIELD = Pattern.compile(
            "\"(?:user_uid|userUid|userId|uid)\"\\s*:\\s*\"([A-Za-z0-9_-]{10,128})\""
    );
    private static final Pattern HANDLE_PATTERN = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private static final class CachedUid {
        final String uid;
        final long expiresAtMs;

        CachedUid(String uid, long expiresAtMs) {
            this.uid = uid;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private static final LinkedHashMap<String, CachedUid> UID_LRU_CACHE =
            new LinkedHashMap<String, CachedUid>(MAX_CACHE_ENTRIES, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedUid> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            };

    private static final ExecutorService WORKER_POOL = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "KazeXor-UsernameLookup");
        t.setDaemon(true);
        return t;
    });

    private static volatile String callableResultClassName;

    private LocketUsernameLookup() {
    }

    /** Configured dynamically from Kotlin DEX binder during {@code MainApplication.onCreate}. */
    public static void configureResultClass(String className) {
        if (className != null && !className.trim().isEmpty()) {
            callableResultClassName = className.trim();
        }
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.USERNAME_LOOKUP_BYPASS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.USERNAME_LOOKUP_BYPASS);
    }

    /**
     * Intercepts FirebaseFunctions callable dispatch when App Check is unavailable.
     * Returns a reflected {@code com.google.android.gms.tasks.Task} or {@code null} to let stock run.
     */
    public static Object lookup(URL url, Object data, String authToken) {
        if (!isFeatureActive() || url == null || TextUtils.isEmpty(authToken)) {
            return null;
        }
        String path = url.getPath();
        if (path == null || !path.endsWith("/getUserByUsername")) {
            return null;
        }
        String username = extractUsername(data);
        if (username == null || !HANDLE_PATTERN.matcher(username).matches()) {
            return null;
        }
        LocketPatchesLogger.info("UsernameLookup", "Resolving @" + username + " via cached KazeXor fallback");
        try {
            Class<?> tasksCls = AuroraReflectCache.findClass("com.google.android.gms.tasks.Tasks");
            Method callMethod = tasksCls != null
                    ? AuroraReflectCache.findPublicMethod(tasksCls, "call", Executor.class, Callable.class)
                    : null;
            if (callMethod == null) {
                return null;
            }
            Callable<Object> job = () -> {
                Map<String, Object> result;
                try {
                    result = resolveBlocking(url, username, authToken);
                } catch (Exception ex) {
                    LocketPatchesLogger.warn("UsernameLookup", "Fallback error for @" + username + ": " + ex.getMessage());
                    result = buildError(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName(), 502);
                }
                return wrapCallableResult(result);
            };
            return callMethod.invoke(null, WORKER_POOL, job);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("UsernameLookup", "Tasks.call reflection failed: " + t.getMessage());
            return null;
        }
    }

    static String extractUsername(Object data) {
        Object raw = null;
        if (data instanceof Map) {
            raw = ((Map<?, ?>) data).get("username");
        } else if (data instanceof JSONObject) {
            raw = ((JSONObject) data).opt("username");
        }
        if (raw == null || raw == JSONObject.NULL) {
            return null;
        }
        String cleaned = String.valueOf(raw).trim();
        while (cleaned.startsWith("@")) {
            cleaned = cleaned.substring(1);
        }
        return cleaned.isEmpty() ? null : cleaned;
    }

    /**
     * Extracts the Locket UID by parsing {@code __NEXT_DATA__} into a structured JSON tree first,
     * falling back to public profile storage URLs and inline JSON keys when SSR markup differs.
     */
    static String extractUidFromHtml(String html) {
        if (html == null || html.isEmpty()) {
            return null;
        }
        Matcher nextData = NEXT_DATA_SCRIPT.matcher(html);
        if (nextData.find()) {
            String rawJson = nextData.group(1);
            if (rawJson != null && !rawJson.trim().isEmpty()) {
                try {
                    String found = findUidInJsonTree(new JSONObject(rawJson), 0);
                    if (found != null) {
                        return found;
                    }
                } catch (Throwable ignored) {
                    Matcher inlineInScript = INLINE_UID_FIELD.matcher(rawJson);
                    if (inlineInScript.find()) {
                        return inlineInScript.group(1);
                    }
                }
            }
        }
        Matcher pathMatch = STORAGE_PATH_UID.matcher(html);
        if (pathMatch.find()) {
            return pathMatch.group(1);
        }
        Matcher inline = INLINE_UID_FIELD.matcher(html);
        return inline.find() ? inline.group(1) : null;
    }

    private static String findUidInJsonTree(Object node, int depth) {
        if (node == null || depth > MAX_JSON_WALK_DEPTH) {
            return null;
        }
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            for (String key : UID_JSON_KEYS) {
                Object val = obj.opt(key);
                if (val instanceof String) {
                    String candidate = ((String) val).trim();
                    if (UID_TOKEN_PATTERN.matcher(candidate).matches()) {
                        return candidate;
                    }
                }
            }
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                Object child = obj.opt(k);
                if (child instanceof JSONObject || child instanceof JSONArray) {
                    String nested = findUidInJsonTree(child, depth + 1);
                    if (nested != null) {
                        return nested;
                    }
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                String nested = findUidInJsonTree(arr.opt(i), depth + 1);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    static JSONObject extractFetchUserPayload(JSONObject response) {
        if (response == null) {
            return null;
        }
        JSONObject envelope = response.optJSONObject("result");
        return envelope != null ? envelope : response.optJSONObject("data");
    }

    static void cachePutUid(String username, String uid, long nowMs) {
        if (username == null || uid == null || uid.isEmpty()) return;
        String key = username.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) return;
        synchronized (UID_LRU_CACHE) {
            UID_LRU_CACHE.put(key, new CachedUid(uid, nowMs + UID_CACHE_TTL_MS));
        }
    }

    static String cacheGetUid(String username, long nowMs) {
        if (username == null) return null;
        String key = username.trim().toLowerCase(Locale.ROOT);
        synchronized (UID_LRU_CACHE) {
            CachedUid entry = UID_LRU_CACHE.get(key);
            if (entry == null) return null;
            if (nowMs >= entry.expiresAtMs) {
                UID_LRU_CACHE.remove(key);
                return null;
            }
            return entry.uid;
        }
    }

    static void clearUidCacheForTest() {
        synchronized (UID_LRU_CACHE) {
            UID_LRU_CACHE.clear();
        }
    }

    static boolean isAllowedLocketApiHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return h.equals("locketcamera.com") || h.endsWith(".locketcamera.com")
                || h.equals("locket.cam") || h.endsWith(".locket.cam")
                || h.equals("locket.camera") || h.endsWith(".locket.camera")
                || h.endsWith(".googleapis.com")
                || h.endsWith(".cloudfunctions.net")
                || h.endsWith(".firebaseio.com");
    }

    private static Map<String, Object> resolveBlocking(URL callUrl, String username, String authToken) throws Exception {
        long now = System.currentTimeMillis();
        String uid = cacheGetUid(username, now);
        if (uid == null) {
            uid = fetchPublicUid(username);
            if (uid != null) {
                cachePutUid(username, uid, now);
            }
        }
        if (uid == null) {
            return buildError(LocketI18n.tr(
                    "Không tìm thấy người dùng Locket @" + username + ".",
                    "No Locket user named @" + username + "."
            ), 404);
        }
        URL fetchUrl = new URL(callUrl, "fetchUserV2");
        JSONObject reqBody = new JSONObject().put("data", new JSONObject().put("user_uid", uid));
        JSONObject response = postJson(fetchUrl, authToken, reqBody.toString());
        JSONObject result = extractFetchUserPayload(response);
        if (result == null) {
            return buildError(LocketI18n.tr(
                    "Phản hồi máy chủ fetchUserV2 không hợp lệ.",
                    "Invalid fetchUserV2 response."
            ), 502);
        }
        int status = result.optInt("status", 0);
        JSONObject user = result.optJSONObject("data");
        if (user == null && status == 0 && (result.has("uid") || result.has("username"))) {
            user = result;
            status = 200;
        }
        if (status != 200 || user == null) {
            return buildError(extractErrorText(result, LocketI18n.tr(
                            "Không thể tải hồ sơ @" + username + ".",
                            "Could not load @" + username + "."
                    )),
                    status == 0 ? 502 : status);
        }
        Map<String, Object> out = new HashMap<>();
        out.put("data", jsonToMap(user));
        out.put("status", 200);
        LocketPatchesLogger.info("UsernameLookup", "Resolved @" + username + " -> uid=" + uid);
        return out;
    }

    private static String fetchPublicUid(String username) throws Exception {
        String encoded = URLEncoder.encode(username, "UTF-8").replace("+", "%20");
        HttpURLConnection conn = LocketVipStore.openSafeHttpsGet(
                PUBLIC_PROFILE_BASE + encoded,
                "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36",
                "text/html,application/xhtml+xml",
                12000,
                12000,
                3
        );
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            return extractUidFromHtml(readBounded(conn.getInputStream()));
        } finally {
            conn.disconnect();
        }
    }

    private static JSONObject postJson(URL url, String authToken, String body) throws Exception {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())
                || !isAllowedLocketApiHost(url.getHost())) {
            throw new IOException("Refusing Bearer POST to non-allowlisted host");
        }
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(12000);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setFixedLengthStreamingMode(payload.length);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Authorization", "Bearer " + authToken);
        try {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String raw = stream == null ? "{}" : readBounded(stream);
            return new JSONObject(raw);
        } finally {
            conn.disconnect();
        }
    }

    private static String readBounded(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder(4096);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
            int n;
            while ((n = reader.read(buf)) >= 0 && sb.length() < MAX_BODY_CHARS) {
                int take = Math.min(n, MAX_BODY_CHARS - sb.length());
                sb.append(buf, 0, take);
            }
        }
        return sb.toString();
    }

    private static Object wrapCallableResult(Map<String, Object> result) throws Exception {
        String clsName = callableResultClassName;
        if (clsName == null || clsName.isEmpty()) {
            throw new IllegalStateException("HttpsCallableResult wrapper class not configured.");
        }
        Class<?> wrapper = AuroraReflectCache.findClass(clsName);
        if (wrapper == null) {
            throw new ClassNotFoundException("Wrapper class unavailable: " + clsName);
        }
        Constructor<?> ctor = AuroraReflectCache.findConstructor(wrapper, Object.class);
        if (ctor == null) {
            throw new NoSuchMethodException("Constructor(Object) missing on " + clsName);
        }
        return ctor.newInstance(result);
    }

    private static Map<String, Object> buildError(String msg, int status) {
        Map<String, Object> out = new HashMap<>();
        out.put("errors", Collections.singletonList(msg));
        out.put("status", status);
        return out;
    }

    private static String extractErrorText(JSONObject result, String fallback) {
        JSONArray errs = result.optJSONArray("errors");
        if (errs == null || errs.length() == 0) {
            return fallback;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < errs.length(); i++) {
            String s = errs.optString(i, "").trim();
            if (!s.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(s);
            }
        }
        return sb.length() == 0 ? fallback : sb.toString();
    }

    private static Map<String, Object> jsonToMap(JSONObject json) throws Exception {
        Map<String, Object> map = new HashMap<>();
        Iterator<String> it = json.keys();
        while (it.hasNext()) {
            String key = it.next();
            Object val = json.get(key);
            if (val == JSONObject.NULL) {
                val = null;
            } else if (val instanceof JSONObject) {
                val = jsonToMap((JSONObject) val);
            } else if (val instanceof JSONArray) {
                val = jsonToList((JSONArray) val);
            }
            map.put(key, val);
        }
        return map;
    }

    private static List<Object> jsonToList(JSONArray arr) throws Exception {
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            Object val = arr.get(i);
            if (val == JSONObject.NULL) {
                val = null;
            } else if (val instanceof JSONObject) {
                val = jsonToMap((JSONObject) val);
            } else if (val instanceof JSONArray) {
                val = jsonToList((JSONArray) val);
            }
            list.add(val);
        }
        return list;
    }
}
