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

    private LocketUsernameLookup() {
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

    /**
     * Resolves a username to a uid through the public profile page. This page
     * is the documented no-App-Check path for username lookup.
     */
    private static String resolveUid(String username) throws Exception {
        URL url = new URL(PUBLIC_PROFILE + URLEncoder.encode(username, "UTF-8")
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
                return null;
            }
            String page = read(connection.getInputStream());
            Matcher matcher = PUBLIC_UID.matcher(page);
            return matcher.find() ? matcher.group(1) : null;
        } finally {
            connection.disconnect();
        }
    }

    private static JSONObject postJson(URL url, String authToken, String body) throws Exception {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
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
