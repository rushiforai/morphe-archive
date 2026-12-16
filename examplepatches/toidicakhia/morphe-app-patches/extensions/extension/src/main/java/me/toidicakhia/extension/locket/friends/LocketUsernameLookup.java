/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles username lookup for Locket.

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
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String TAG = "LocketUsernameLookup";
    private static final String PUBLIC_PROFILE = "https://locket.cam/";
    private static final Pattern PUBLIC_UID = Pattern.compile(
            "users(?:%2F|/)([A-Za-z0-9]{10,})", Pattern.CASE_INSENSITIVE);
    private static final Pattern HANDLE = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private static final AtomicInteger EXECUTOR_THREAD_ID = new AtomicInteger(1);

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(
                runnable, "LocketUsernameLookup-" + EXECUTOR_THREAD_ID.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    });

    private static final ExecutorService WARMUP_EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final ExecutorService APPCHECK_PROBE_EXECUTOR =
            Executors.newSingleThreadExecutor();
    private static final AtomicBoolean APPCHECK_PROBE_STARTED = new AtomicBoolean(false);

    private static volatile int appCheckState;

    private LocketUsernameLookup() {
    }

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
            JSONObject data = new JSONObject();
            data.put("user_uid", userId);
            JSONObject body = new JSONObject();
            body.put("data", data);
            JSONObject response = fetchUserV2(body.toString());
            if (response == null) {
                return null;
            }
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
            if (TextUtils.isEmpty(authToken())) {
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
                JSONObject response = fetchUserV2("{\"data\":{\"user_uid\":\"" + uid + "\"}}");
                if (response == null) {
                    return null;
                }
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

    /**
     * Friend-info lookup for the Extra dialog: accepts a username
     * (@name or bare) or a uid, fetches the public user document, and
     * formats the interesting fields (including Gold badge state).
     */
    public static String describeUserBlocking(String input) {
        try {
            String query = input == null ? "" : input.trim().replaceFirst("^@", "");
            if (query.isEmpty()) {
                return "Enter a username or user id first.";
            }
            java.util.List<String> candidates = new java.util.ArrayList<>();
            if (query.matches("[A-Za-z0-9_-]{20,}")) {
                candidates.add(query);
            } else {
                if (!HANDLE.matcher(query).matches()) {
                    return "That does not look like a username or user id.";
                }
                candidates.addAll(resolveUidCandidates(query));
            }
            if (candidates.isEmpty()) {
                return "No Locket user named @" + query + ".";
            }
            if (TextUtils.isEmpty(authToken())) {
                return "Sign in to Locket first, then try again.";
            }
            for (String uid : candidates) {
                JSONObject response = fetchUserV2("{\"data\":{\"user_uid\":\"" + uid + "\"}}");
                if (response == null) {
                    return "Sign in to Locket first, then try again.";
                }
                JSONObject result = response.optJSONObject("result");
                JSONObject user = result == null ? null : result.optJSONObject("data");
                if (user == null) {
                    continue;
                }
                StringBuilder out = new StringBuilder();
                String name = (user.optString("first_name", "") + " "
                        + user.optString("last_name", "")).trim();
                out.append(name.isEmpty() ? "(no display name)" : name).append('\n');
                String username = user.optString("username", "");
                if (!username.isEmpty()) {
                    out.append('@').append(username).append('\n');
                }
                out.append("UID: ").append(uid).append('\n');
                String badge = user.optString("badge", "");
                out.append("Locket Gold: ")
                        .append("locket_gold".equals(badge) ? "Yes (badge: locket_gold)"
                                : badge.isEmpty() ? "No" : "Unknown (badge: " + badge + ")")
                        .append('\n');
                if (user.has("temp")) {
                    out.append("Temporary account: ").append(user.optBoolean("temp"))
                            .append('\n');
                }
                String friendship = user.optString("friendship_status", "");
                if (!friendship.isEmpty()) {
                    out.append("Friendship: ").append(friendship).append('\n');
                }
                out.append("Profile picture: ")
                        .append(user.optString("profile_picture_url", "").isEmpty()
                                ? "none" : "set");
                return out.toString();
            }
            return "Locket returned no user data for " + query + ".";
        } catch (Exception error) {
            LocketLogger.w(TAG, "Friend info lookup failed", error);
            return "Lookup failed: " + error.getMessage();
        }
    }

    private static String functionsHost() throws Exception {
        try {
            Class<?> appClass = Class.forName("com.google.firebase.FirebaseApp");
            Object app = appClass.getMethod("getInstance").invoke(null);
            Object options = appClass.getMethod("getOptions").invoke(app);
            Object projectId = options.getClass().getMethod("getProjectId").invoke(options);
            return "us-central1-" + projectId + ".cloudfunctions.net";
        } catch (Throwable ignored) {

            return "us-central1-locket-4252a.cloudfunctions.net";
        }
    }

    private static boolean hasAppCheckToken() {
        if (appCheckState == 2) {
            return false;
        }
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

    private static volatile AuthTokenEntry cachedAuth;
    private static final long AUTH_TOKEN_TTL_MS = 45 * 60 * 1000L;

    private static final AtomicBoolean WARMUP_IN_FLIGHT = new AtomicBoolean(false);

    private static final class AuthTokenEntry {
        final String cachedAuthUid;
        final String cachedAuthToken;
        final long cachedAtMs;

        AuthTokenEntry(String uid, String token, long cachedAtMs) {
            this.cachedAuthUid = uid;
            this.cachedAuthToken = token;
            this.cachedAtMs = cachedAtMs;
        }
    }

    private static final class HttpJsonResponse {
        final int httpStatus;
        final JSONObject body;

        HttpJsonResponse(int httpStatus, JSONObject body) {
            this.httpStatus = httpStatus;
            this.body = body;
        }
    }

    private static void clearAuthTokenCache() {
        cachedAuth = null;
    }

    public static void warmUp() {
        if (cachedAuth != null) {
            return;
        }

        if (!WARMUP_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }
        WARMUP_EXECUTOR.submit(() -> {
            try {

                for (int attempt = 0; attempt < 15 && cachedAuth == null; attempt++) {
                    AuthTokenEntry entry = fetchAuthTokenBlocking(false);
                    if (entry != null) {
                        cachedAuth = entry;
                        LocketLogger.d(TAG, "Warmed Firebase ID token cache");
                        return;
                    }
                    // 🐉 username-lookup-df2ef3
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
        return authToken(false);
    }

    private static String authToken(boolean forceRefresh) {
        String currentUid = currentFirebaseUid();
        if (currentUid == null) {
            clearAuthTokenCache();
            return null;
        }
        if (forceRefresh) {
            clearAuthTokenCache();
        } else {
            AuthTokenEntry entry = cachedAuth;
            if (entry != null) {
                if (currentUid.equals(entry.cachedAuthUid)
                        && !entry.cachedAuthToken.isEmpty()
                        && System.currentTimeMillis() - entry.cachedAtMs < AUTH_TOKEN_TTL_MS) {
                    return entry.cachedAuthToken;
                }
                if (!currentUid.equals(entry.cachedAuthUid)) {
                    clearAuthTokenCache();
                }
            }
        }
        AuthTokenEntry fresh = fetchAuthTokenBlocking(forceRefresh);
        if (fresh != null && fresh.cachedAuthToken != null && !fresh.cachedAuthToken.isEmpty()) {
            String uid = fresh.cachedAuthUid != null ? fresh.cachedAuthUid : currentUid;
            cachedAuth = new AuthTokenEntry(uid, fresh.cachedAuthToken, fresh.cachedAtMs);
            return fresh.cachedAuthToken;
        }
        return null;
    }

    private static String currentFirebaseUid() {
        try {
            Class<?> auth = Class.forName("com.google.firebase.auth.FirebaseAuth");
            Object instance = auth.getMethod("getInstance").invoke(null);
            if (instance == null) {
                return null;
            }
            java.lang.reflect.Field userField = auth.getDeclaredField("f");
            userField.setAccessible(true);
            Object user = userField.get(instance);
            return extractUserUid(user);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractUserUid(Object user) {
        if (user == null) {
            return null;
        }
        try {
            Object uid = user.getClass().getMethod("getUid").invoke(user);
            if (uid != null) {
                String value = String.valueOf(uid);
                if (!value.isEmpty()) {
                    return value;
                }
            }
        } catch (Throwable ignored) {
        }
        return "@" + System.identityHashCode(user);
    }

    private static AuthTokenEntry fetchAuthTokenBlocking(boolean forceRefresh) {
        try {
            Class<?> auth = Class.forName("com.google.firebase.auth.FirebaseAuth");
            Object instance = auth.getMethod("getInstance").invoke(null);

            java.lang.reflect.Field userField = auth.getDeclaredField("f");
            userField.setAccessible(true);
            Object user = userField.get(instance);
            if (user == null) {
                LocketLogger.d(TAG, "No current Firebase user for fetchUserV2");
                return null;
            }

            String uid = extractUserUid(user);
            Object task = getAccessTokenTask(auth, instance, user, forceRefresh);
            Object result = Tasks.await((Task<?>) task, 20, java.util.concurrent.TimeUnit.SECONDS);
            if (result == null) {
                return null;
            }
            String token;
            if (result instanceof String) {
                token = (String) result;
            } else {
                LocketLogger.d(TAG, "ID token result class: " + result.getClass().getName());
                try {
                    Object value = result.getClass().getMethod("getToken").invoke(result);
                    token = value == null ? null : String.valueOf(value);
                } catch (NoSuchMethodException ignored) {

                    java.lang.reflect.Field tokenField = result.getClass().getDeclaredField("a");
                    tokenField.setAccessible(true);
                    Object value = tokenField.get(result);
                    token = value == null ? null : String.valueOf(value);
                }
            }
            return token == null || token.isEmpty()
                    ? null : new AuthTokenEntry(uid, token, System.currentTimeMillis());
        } catch (IllegalStateException notReady) {

            LocketLogger.d(TAG, "Firebase not ready yet: " + notReady.getMessage());
            return null;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Failed to obtain Firebase auth token", error);
            return null;
        }
    }

    private static Object getAccessTokenTask(
            Class<?> authClass, Object auth, Object user, boolean forceRefresh)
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
            return method.invoke(auth, user, forceRefresh);
        }
        throw new NoSuchMethodException("FirebaseAuth getAccessToken");
    }

    private static JSONObject fetchUserV2(String body) throws Exception {
        String token = authToken(false);
        if (TextUtils.isEmpty(token)) {
            return null;
        }
        URL url = new URL("https://" + functionsHost() + "/fetchUserV2");
        HttpJsonResponse response = postJsonWithStatus(url, token, body);
        if (response.httpStatus == HttpURLConnection.HTTP_UNAUTHORIZED
                || response.httpStatus == HttpURLConnection.HTTP_FORBIDDEN) {
            LocketLogger.d(TAG, "fetchUserV2 returned HTTP " + response.httpStatus
                    + ", refreshing Firebase auth token and retrying once");
            clearAuthTokenCache();
            String refreshed = authToken(true);
            if (!TextUtils.isEmpty(refreshed)) {
                response = postJsonWithStatus(url, refreshed, body);
            }
        }
        return response.body;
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

    private static final Pattern INVITE_TOKEN = Pattern.compile(
            "invites(?:%2F|/)([A-Za-z0-9]{16,64})");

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

    private static HttpJsonResponse postJsonWithStatus(URL url, String authToken, String body)
            throws Exception {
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
            JSONObject json;
            if (text.isEmpty() && (status == HttpURLConnection.HTTP_UNAUTHORIZED
                    || status == HttpURLConnection.HTTP_FORBIDDEN)) {
                json = new JSONObject();
            } else {
                try {
                    json = new JSONObject(text);
                } catch (Exception parseError) {
                    if (status == HttpURLConnection.HTTP_UNAUTHORIZED
                            || status == HttpURLConnection.HTTP_FORBIDDEN) {
                        json = new JSONObject();
                    } else {
                        throw parseError;
                    }
                }
            }
            return new HttpJsonResponse(status, json);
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
}
