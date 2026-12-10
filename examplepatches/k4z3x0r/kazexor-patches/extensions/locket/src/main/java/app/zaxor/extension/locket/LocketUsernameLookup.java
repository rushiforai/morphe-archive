/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketUsernameLookup.java
// Java / Android API 26+ / Non-root Play Integrity username search fallback via public locket.cam + fetchUserV2
// Clean-room implementation inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.locket;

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
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fallback resolver for Locket's {@code getUserByUsername} Firebase callable when Play Integrity
 * cannot issue an App Check token on non-root re-signed builds.
 *
 * <p>Resolves {@code @username -> uid} via the public {@code https://locket.cam/<username>} profile
 * page and queries {@code fetchUserV2} (which requires only the user's Firebase Auth bearer token),
 * returning the exact response map expected by Locket's JS layer.
 */
@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String PUBLIC_PROFILE_BASE = "https://locket.cam/";
    private static final Pattern NEXT_DATA_PATTERN = Pattern.compile(
            "<script[^>]*id=[\"']__NEXT_DATA__[\"'][^>]*>(.*?)</script>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern JSON_UID_PATTERN = Pattern.compile(
            "\"(?:user_uid|userUid|userId|uid)\"\\s*:\\s*\"([A-Za-z0-9_-]{10,128})\""
    );
    private static final Pattern UID_PATTERN = Pattern.compile(
            "users(?:%2F|/)([A-Za-z0-9_-]{10,128})",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern HANDLE_PATTERN = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "LocketUsernameLookup");
        t.setDaemon(true);
        return t;
    });
    private static volatile String resultWrapperClassName;

    private LocketUsernameLookup() {
    }

    /** Configured dynamically from Kotlin fingerprint during {@code MainApplication.onCreate}. */
    public static void configureResultClass(String className) {
        if (className != null && !className.trim().isEmpty()) {
            resultWrapperClassName = className.trim();
        }
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.USERNAME_LOOKUP_BYPASS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.USERNAME_LOOKUP_BYPASS);
    }

    /**
     * Intercepts FirebaseFunctions callable dispatch when App Check is missing.
     * Returns a {@code com.google.android.gms.tasks.Task} (via reflection to keep zero GMS compile deps)
     * or {@code null} to let stock code run unchanged for non-username calls or when disabled.
     */
    public static Object lookup(URL url, Object data, String authToken) {
        if (!isFeatureActive()) {
            return null;
        }
        if (url == null || TextUtils.isEmpty(authToken)) {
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
        LocketPatchesLogger.info("UsernameLookup", "App Check missing -> resolving @" + username + " via locket.cam + fetchUserV2");
        try {
            Class<?> tasksCls = Class.forName("com.google.android.gms.tasks.Tasks");
            Method callMethod = tasksCls.getMethod("call", Executor.class, Callable.class);
            Callable<Object> work = () -> {
                Map<String, Object> result;
                try {
                    result = resolveBlocking(url, username, authToken);
                } catch (Exception ex) {
                    LocketPatchesLogger.warn("UsernameLookup", "Fallback failed for @" + username + ": " + ex.getMessage());
                    result = buildError(ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName(), 502);
                }
                return wrapCallableResult(result);
            };
            return callMethod.invoke(null, EXECUTOR, work);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("UsernameLookup", "Tasks.call reflection failed: " + t.getMessage());
            return null;
        }
    }

    /** Pure-JVM helper parsing a handle from callable request payload (Map or JSONObject). */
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

    /** Pure-JVM helper extracting the Locket user UID from public profile HTML (`__NEXT_DATA__` first, then URL fallback). */
    static String extractUidFromHtml(String html) {
        if (html == null || html.isEmpty()) {
            return null;
        }
        Matcher nextData = NEXT_DATA_PATTERN.matcher(html);
        if (nextData.find()) {
            String json = nextData.group(1);
            if (json != null && !json.isEmpty()) {
                Matcher uidInJson = JSON_UID_PATTERN.matcher(json);
                if (uidInJson.find()) {
                    return uidInJson.group(1);
                }
            }
        }
        Matcher m = UID_PATTERN.matcher(html);
        if (m.find()) {
            return m.group(1);
        }
        Matcher looseJson = JSON_UID_PATTERN.matcher(html);
        return looseJson.find() ? looseJson.group(1) : null;
    }

    /** Pure-JVM helper extracting the user object from Firebase callable `fetchUserV2` JSON (`result` or `data` wrapper). */
    static JSONObject extractFetchUserPayload(JSONObject response) {
        if (response == null) {
            return null;
        }
        JSONObject envelope = response.optJSONObject("result");
        if (envelope == null) {
            envelope = response.optJSONObject("data");
        }
        return envelope;
    }

    private static Map<String, Object> resolveBlocking(URL callUrl, String username, String authToken) throws Exception {
        String uid = fetchPublicUid(username);
        if (uid == null) {
            return buildError(LocketI18n.tr(
                    "Không tìm thấy người dùng Locket @" + username + ".",
                    "No Locket user named @" + username + "."
            ), 404);
        }
        URL fetchUrl = new URL(callUrl, "fetchUserV2");
        String payload = "{\"data\":{\"user_uid\":\"" + uid + "\"}}";
        JSONObject response = postJson(fetchUrl, authToken, payload);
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
        String targetUrl = PUBLIC_PROFILE_BASE + URLEncoder.encode(username, "UTF-8").replace("+", "%20");
        HttpURLConnection conn = LocketVipStore.openSafeHttpsGet(
                targetUrl,
                "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36",
                "text/html,application/xhtml+xml",
                12000,
                12000,
                3);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            String html = readStream(conn.getInputStream());
            return extractUidFromHtml(html);
        } finally {
            conn.disconnect();
        }
    }

    private static boolean isAllowedLocketApiHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(java.util.Locale.ROOT);
        return h.equals("locketcamera.com") || h.endsWith(".locketcamera.com")
                || h.equals("locket.cam") || h.endsWith(".locket.cam")
                || h.equals("locket.camera") || h.endsWith(".locket.camera")
                || h.endsWith(".googleapis.com")
                || h.endsWith(".cloudfunctions.net")
                || h.endsWith(".firebaseio.com");
    }

    private static JSONObject postJson(URL url, String authToken, String body) throws Exception {
        if (url == null || !"https".equalsIgnoreCase(url.getProtocol())
                || !isAllowedLocketApiHost(url.getHost())) {
            throw new java.io.IOException("Refusing Bearer POST to non-allowlisted host");
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(12000);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setFixedLengthStreamingMode(bytes.length);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + authToken);
        try {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }
            int code = conn.getResponseCode();
            InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String txt = is == null ? "{}" : readStream(is);
            return new JSONObject(txt);
        } finally {
            conn.disconnect();
        }
    }

    private static String readStream(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
            int n;
            while ((n = br.read(buf)) >= 0 && sb.length() < 1_000_000) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static Object wrapCallableResult(Map<String, Object> result) throws Exception {
        String clsName = resultWrapperClassName;
        if (clsName == null || clsName.isEmpty()) {
            throw new IllegalStateException("HttpsCallableResult wrapper class not configured.");
        }
        Class<?> wrapper = Class.forName(clsName);
        Constructor<?> ctor = wrapper.getDeclaredConstructor(Object.class);
        ctor.setAccessible(true);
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
