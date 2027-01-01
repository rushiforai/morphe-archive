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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import org.json.JSONArray;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class LocketUsernameLookup {

    private static final String TAG = "LocketUsernameLookup";
    /** Locket 2.6.2 no longer serves these on cloudfunctions.net. */
    private static final String FUNCTIONS_HOST = "api.locketcamera.com";
    private static final String PUBLIC_PROFILE = "https://locket.cam/";
    private static final Pattern PUBLIC_UID =
            Pattern.compile("users(?:%2F|/)([A-Za-z0-9]{10,})", Pattern.CASE_INSENSITIVE);
    private static final Pattern HANDLE = Pattern.compile("[A-Za-z0-9_.]{1,40}");
    private static final Pattern HTML_NUMERIC_ENTITY = Pattern.compile("&#(x?[0-9A-Fa-f]+);");
    public static final long FRIEND_INFO_DEADLINE_MS = 20_000L;

    private static final AtomicInteger EXECUTOR_THREAD_ID = new AtomicInteger(1);

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "LocketUsernameLookup-" + EXECUTOR_THREAD_ID.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    });

    private static final ExecutorService WARMUP_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LocketUsernameLookup-Warmup");
        thread.setDaemon(true);
        return thread;
    });

    private static final ExecutorService APPCHECK_PROBE_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LocketUsernameLookup-AppCheck");
        thread.setDaemon(true);
        return thread;
    });
    private static final AtomicBoolean APPCHECK_PROBE_STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean FIREBASE_NOT_READY_LOGGED = new AtomicBoolean(false);
    private static final AtomicBoolean FIREBASE_MISSING_LOGGED = new AtomicBoolean(false);
    private static final AtomicBoolean FIREBASE_NO_USER_LOGGED = new AtomicBoolean(false);

    private static volatile int appCheckState;

    private LocketUsernameLookup() {}

    public static boolean shouldShortCircuitAppCheck() {
        if (appCheckState == 2) {
            return true;
        }
        if (appCheckState == 0 && APPCHECK_PROBE_STARTED.compareAndSet(false, true)) {
            APPCHECK_PROBE_EXECUTOR.submit(() -> {
                try {
                    boolean usable;
                    try {
                        usable = hasAppCheckToken(15);
                    } catch (Throwable error) {
                        usable = false;
                    }
                    appCheckState = usable ? 1 : 2;
                    LocketLogger.d(TAG, "AppCheck probe usable=" + usable + ", short-circuit=" + !usable);
                } finally {
                    APPCHECK_PROBE_EXECUTOR.shutdown();
                }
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
        Future<String> future = EXECUTOR.submit(() -> lookupFriendshipJsonBlocking(userId));
        try {
            return future.get(30, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception ignored) {
            future.cancel(true);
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

        Future<String> future = EXECUTOR.submit(() -> lookupUsernameJsonBlocking(username));
        try {
            return future.get(45, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception ignored) {
            future.cancel(true);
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
            long deadlineNs = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(20_000L);
            int candidateIndex = 0;
            for (String uid : candidates) {
                candidateIndex++;
                if (System.nanoTime() - deadlineNs > 0L) {
                    LocketLogger.w(TAG,
                            "Username fallback deadline exceeded after " + (candidateIndex - 1) + " candidate(s)");
                    return null;
                }
                LocketLogger.d(
                        TAG,
                        "fetchUserV2 trying candidate " + candidateIndex + "/" + candidates.size() + " via "
                                + FUNCTIONS_HOST);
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
                LocketLogger.d(TAG,
                        "fetchUserV2 candidate " + candidateIndex + "/" + candidates.size() + " -> status " + status);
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
                return errorJson(errorText(lastResult, "Locket could not load @" + username + "."),
                        status == 0 ? 502 : status);
            }
            return errorJson("Locket returned an invalid user response.", 502);
        } catch (Exception error) {
            LocketLogger.w(TAG, "Username fallback failed", error);
            return errorJson(message(error), 502);
        }
    }

    /**
     * Structured result for the Friend info lookup dialog.
     */
    public static final class FriendProfile {
        public final boolean ok;
        public final String displayName;
        public final String username;
        public final String uid;
        public final String badge;
        public final String goldStatus;
        public final Boolean temporaryAccount;
        public final String friendshipStatus;
        public final String profilePictureUrl;
        public final String error;
        public final String errorId;
        public final String errorArg;

        private FriendProfile(boolean ok, String displayName, String username, String uid, String badge,
                String goldStatus, Boolean temporaryAccount, String friendshipStatus,
                String profilePictureUrl, String error, String errorId, String errorArg) {
            this.ok = ok;
            this.displayName = displayName != null ? displayName : "";
            this.username = username != null ? username : "";
            this.uid = uid != null ? uid : "";
            this.badge = badge != null ? badge : "";
            this.goldStatus = goldStatus != null ? goldStatus : "No";
            this.temporaryAccount = temporaryAccount;
            this.friendshipStatus = friendshipStatus != null ? friendshipStatus : "";
            this.profilePictureUrl = profilePictureUrl != null ? profilePictureUrl : "";
            this.error = error;
            this.errorId = errorId;
            this.errorArg = errorArg;
        }

        static FriendProfile error(String message, String errorId, String errorArg) {
            return new FriendProfile(false, "", "", "", "", "", null, "", "", message, errorId, errorArg);
        }

        public String localizedError() {
            if (errorId == null) {
                return error != null ? error : me.toidicakhia.extension.locket.LocketStrings.t("locket.couldn_t_look_up_this_user");
            }
            return me.toidicakhia.extension.locket.LocketStrings.t(errorId, errorArg == null ? "" : errorArg);
        }

        static FriendProfile fromUserJson(String uid, JSONObject user) {
            String firstName = unescapeHtmlEntities(user.optString("first_name", "")).trim();
            String lastName = unescapeHtmlEntities(user.optString("last_name", "")).trim();
            String displayName = (firstName + " " + lastName).trim();
            String username =
                    unescapeHtmlEntities(user.optString("username", "")).trim().replaceFirst("^@", "");
            String badge = unescapeHtmlEntities(user.optString("badge", "")).trim();
            String goldStatus = formatGoldStatus(badge);
            Boolean temp = user.has("temp") ? Boolean.valueOf(user.optBoolean("temp")) : null;
            String friendship = formatFriendshipStatus(user.optString("friendship_status", ""));
            String pictureUrl = unescapeHtmlEntities(user.optString("profile_picture_url", "")).trim();
            return new FriendProfile(true, displayName, username, uid, badge, goldStatus, temp, friendship,
                    pictureUrl, null, null, null);
        }

        public String formatSummary() {
            if (!ok) {
                return error != null ? error : "Lookup failed.";
            }
            StringBuilder out = new StringBuilder();
            out.append(displayName.isEmpty() ? "(No display name)" : displayName).append('\n');
            if (!username.isEmpty()) {
                out.append('@').append(username).append('\n');
            }
            out.append("UID: ").append(uid).append('\n');
            out.append("Locket Gold: ").append(goldStatus).append('\n');
            if (temporaryAccount != null) {
                out.append("Temporary account: ")
                        .append(temporaryAccount ? "Yes" : "No")
                        .append('\n');
            }
            if (!friendshipStatus.isEmpty()) {
                out.append("Friendship: ").append(friendshipStatus).append('\n');
            }
            out.append("Profile picture: ").append(profilePictureUrl.isEmpty() ? "None" : "Available");
            return out.toString();
        }
    }

    /**
     * Structured friend-info lookup with a bounded 20-second deadline and interruption support.
     */
    public static FriendProfile lookupUserBlocking(String input) {
        long deadlineNs = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(FRIEND_INFO_DEADLINE_MS);
        try {
            String query = input == null ? "" : input.trim().replaceFirst("^@", "");
            if (query.isEmpty()) {
                return FriendProfile.error("Enter a username or user ID first.",
                        "locket.enter_a_username_or_user_id_first", null);
            }
            List<String> candidates = new ArrayList<>();
            if (query.matches("[A-Za-z0-9_-]{20,}")) {
                candidates.add(query);
            } else {
                if (!HANDLE.matcher(query).matches()) {
                    return FriendProfile.error("Enter a valid @username or user ID.",
                            "locket.enter_a_valid_username_or_user_id", null);
                }
                candidates.addAll(resolveUidCandidates(query));
            }
            if (Thread.currentThread().isInterrupted()) {
                return FriendProfile.error("Lookup cancelled.", "locket.lookup_cancelled", null);
            }
            if (candidates.isEmpty()) {
                return FriendProfile.error("No Locket user found for @" + query + ".",
                        "locket.no_locket_user_found_for_s", query);
            }
            if (System.nanoTime() - deadlineNs > 0L) {
                return FriendProfile.error("Lookup timed out. Check your connection and try again.",
                            "locket.lookup_timed_out_check_your_connection_and_try_again", null);
            }
            if (TextUtils.isEmpty(authToken())) {
                return FriendProfile.error("Sign in to Locket first, then try again.",
                            "locket.sign_in_to_locket_first_then_try_again", null);
            }
            for (String uid : candidates) {
                if (Thread.currentThread().isInterrupted()) {
                    return FriendProfile.error("Lookup cancelled.", "locket.lookup_cancelled", null);
                }
                if (System.nanoTime() - deadlineNs > 0L) {
                    LocketLogger.w(TAG, "Friend info lookup deadline exceeded for " + query);
                    return FriendProfile.error("Lookup timed out. Check your connection and try again.",
                            "locket.lookup_timed_out_check_your_connection_and_try_again", null);
                }
                JSONObject response = fetchUserV2("{\"data\":{\"user_uid\":\"" + uid + "\"}}");
                if (response == null) {
                    return FriendProfile.error("Sign in to Locket first, then try again.",
                            "locket.sign_in_to_locket_first_then_try_again", null);
                }
                JSONObject result = response.optJSONObject("result");
                JSONObject user = result == null ? null : result.optJSONObject("data");
                if (user == null) {
                    continue;
                }
                return FriendProfile.fromUserJson(uid, user);
            }
            return FriendProfile.error("No user profile found for " + query + ".",
                    "locket.no_user_profile_found_for_s", query);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return FriendProfile.error("Lookup cancelled.", "locket.lookup_cancelled", null);
        } catch (Exception error) {
            LocketLogger.w(TAG, "Friend info lookup failed", error);
            return FriendProfile.error(formatLookupError(error), lookupErrorId(error), null);
        }
    }

    public static String formatGoldStatus(String rawBadge) {
        if (rawBadge == null) {
            return "No";
        }
        String clean = unescapeHtmlEntities(rawBadge).trim();
        if (clean.isEmpty()) {
            return "No";
        }
        if ("locket_gold".equalsIgnoreCase(clean)) {
            return "Yes";
        }
        return humanizeToken(clean);
    }

    public static String formatFriendshipStatus(String rawStatus) {
        if (rawStatus == null) {
            return "";
        }
        String normalized = rawStatus.trim().toUpperCase(Locale.US);
        if (normalized.isEmpty()) {
            return "";
        }
        switch (normalized) {
            case "FRIENDS":
            case "FRIEND":
                return "Friends";
            case "NONE":
                return "Not friends";
            case "PENDING_INCOMING":
            case "INCOMING_REQUEST":
                return "Incoming request";
            case "PENDING_OUTGOING":
            case "OUTGOING_REQUEST":
            case "REQUESTED":
                return "Request sent";
            case "BLOCKED":
                return "Blocked";
            case "SELF":
                return "Your account";
            default:
                return humanizeToken(normalized);
        }
    }

    private static String lookupErrorId(Throwable error) {
        if (error instanceof InterruptedException) {
            return "locket.lookup_cancelled";
        }
        if (error instanceof SocketTimeoutException) {
            return "locket.request_timed_out_check_your_connection_and_try_again";
        }
        if (error instanceof UnknownHostException || error instanceof IOException) {
            return "locket.couldn_t_reach_locket_check_your_connection_and_try_again";
        }
        return "locket.couldn_t_look_up_this_user_right_now_please_try_again";
    }

    public static String formatLookupError(Throwable error) {
        if (error == null) {
            return "Couldn't look up this user right now. Please try again.";
        }
        if (error instanceof InterruptedException) {
            return "Lookup cancelled.";
        }
        if (error instanceof SocketTimeoutException) {
            return "Request timed out. Check your connection and try again.";
        }
        if (error instanceof UnknownHostException || error instanceof IOException) {
            return "Couldn't reach Locket. Check your connection and try again.";
        }
        return "Couldn't look up this user right now. Please try again.";
    }

    public static String unescapeHtmlEntities(String text) {
        if (text == null || text.isEmpty() || text.indexOf('&') < 0) {
            return text == null ? "" : text;
        }
        String replaced = text.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'")
                .replace("&#X27;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ");
        Matcher matcher = HTML_NUMERIC_ENTITY.matcher(replaced);
        StringBuffer out = new StringBuffer(replaced.length());
        while (matcher.find()) {
            String spec = matcher.group(1);
            String replacement = matcher.group(0);
            try {
                int codePoint = (spec.startsWith("x") || spec.startsWith("X"))
                        ? Integer.parseInt(spec.substring(1), 16)
                        : Integer.parseInt(spec, 10);
                if (Character.isValidCodePoint(codePoint) && codePoint > 0) {
                    replacement = new String(Character.toChars(codePoint));
                }
            } catch (NumberFormatException ignored) {
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString().replace("&amp;", "&");
    }

    private static String humanizeToken(String token) {
        String[] parts = token.replace('-', '_').split("_+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.US));
            }
        }
        return sb.toString();
    }

    private static boolean hasAppCheckToken() {
        if (appCheckState == 2) {
            return false;
        }
        return hasAppCheckToken(3);
    }

    private static boolean hasAppCheckToken(long timeoutSeconds) {
        try {
            Class<?> appCheck = Reflect.loadClass("com.google.firebase.appcheck.FirebaseAppCheck");
            Object instance = Reflect.method(appCheck, "getInstance").invoke(null);
            Object task = Reflect.method(appCheck, "getToken", boolean.class).invoke(instance, false);
            Object result = Tasks.await((Task<?>) task, timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS);
            if (result == null) {
                LocketLogger.d(TAG, "AppCheck token unavailable (null result), using fallback");
                return false;
            }
            Object token = Reflect.method(result.getClass(), "getToken").invoke(result);
            String value = token == null ? "" : String.valueOf(token);
            boolean usable = value.length() > 100 && value.split("\\.").length == 3;
            LocketLogger.d(TAG,
                    "AppCheck token usable=" + usable + " (length=" + value.length() + "), fallback=" + !usable);
            return usable;
        } catch (Throwable error) {
            LocketLogger.d(TAG, "AppCheck token unavailable (" + error + "), using fallback");
            return false;
        }
    }

    private static volatile AuthTokenEntry cachedAuth;
    private static final long AUTH_TOKEN_TTL_NS = TimeUnit.MINUTES.toNanos(45L);

    private static final AtomicBoolean WARMUP_IN_FLIGHT = new AtomicBoolean(false);

    private static final class AuthTokenEntry {
        final String cachedAuthUid;
        final String cachedAuthToken;
        final long cachedAtNs;

        AuthTokenEntry(String uid, String token, long cachedAtNs) {
            this.cachedAuthUid = uid;
            this.cachedAuthToken = token;
            this.cachedAtNs = cachedAtNs;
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
                    if (attempt + 1 >= 15) {
                        break;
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
                        && System.nanoTime() - entry.cachedAtNs < AUTH_TOKEN_TTL_NS) {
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
            cachedAuth = new AuthTokenEntry(uid, fresh.cachedAuthToken, fresh.cachedAtNs);
            return fresh.cachedAuthToken;
        }
        return null;
    }

    private static String currentFirebaseUid() {
        try {
            Class<?> auth = Reflect.loadClass("com.google.firebase.auth.FirebaseAuth");
            Object instance = Reflect.method(auth, "getInstance").invoke(null);
            if (instance == null) {
                return null;
            }
            ReflectField userField = Reflect.declaredField(auth, "f");
            Object user = userField.get(instance);
            return extractUserUid(user);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Locket 2.6.2 inlined getUid(): the UID is field {@code a} of the user's profile, field {@code b}. */
    static String uidFromProfile(Object user) {
        try {
            ReflectField profileField = Reflect.declaredField(user.getClass(), "b");
            Object profile = profileField.get(user);
            ReflectField uidField = Reflect.declaredField(profile.getClass(), "a");
            Object uid = uidField.get(profile);
            return uid instanceof String && ((String) uid).matches("[A-Za-z0-9_-]{16,128}") ? (String) uid : null;
        } catch (Throwable error) {
            return null;
        }
    }

    private static String extractUserUid(Object user) {
        if (user == null) {
            return null;
        }
        // 2.6.2 renames FirebaseUser.getUid() to b().
        for (String name : new String[] {"getUid", "b"}) {
            try {
                Object uid = Reflect.method(user.getClass(), name).invoke(user);
                if (uid instanceof String && !((String) uid).isEmpty()) {
                    return (String) uid;
                }
            } catch (Throwable ignored) {
            }
        }
        String uid = uidFromProfile(user);
        return uid != null ? uid : "@" + System.identityHashCode(user);
    }

    private static AuthTokenEntry fetchAuthTokenBlocking(boolean forceRefresh) {
        try {
            Class<?> auth = Reflect.loadClass("com.google.firebase.auth.FirebaseAuth");
            Object instance = Reflect.method(auth, "getInstance").invoke(null);

            ReflectField userField = Reflect.declaredField(auth, "f");
            Object user = userField.get(instance);
            if (user == null) {
                if (FIREBASE_NO_USER_LOGGED.compareAndSet(false, true)) {
                    LocketLogger.d(TAG, "No current Firebase user for fetchUserV2");
                }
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
                    Object value = Reflect.method(result.getClass(), "getToken").invoke(result);
                    token = value == null ? null : String.valueOf(value);
                } catch (Throwable ignored) {

                    ReflectField tokenField = Reflect.declaredField(result.getClass(), "a");
                    Object value = tokenField.get(result);
                    token = value == null ? null : String.valueOf(value);
                }
            }
            if (token == null || token.isEmpty()) {
                return null;
            }
            FIREBASE_NOT_READY_LOGGED.set(false);
            FIREBASE_MISSING_LOGGED.set(false);
            FIREBASE_NO_USER_LOGGED.set(false);
            return new AuthTokenEntry(uid, token, System.nanoTime());
        } catch (IllegalStateException notReady) {
            logFirebaseNotReady(notReady);
            return null;
        } catch (Throwable error) {
            Throwable cause = Reflect.unwrap(error);
            if (isFirebaseNotReady(cause)) {
                logFirebaseNotReady(cause);
                return null;
            }
            if (isFirebaseMissing(cause)) {
                if (FIREBASE_MISSING_LOGGED.compareAndSet(false, true)) {
                    LocketLogger.d(TAG, "Firebase Auth unavailable: " + cause);
                }
                return null;
            }
            LocketLogger.w(TAG, "Failed to obtain Firebase auth token", cause);
            return null;
        }
    }

    /** FirebaseApp initializes lazily; a thrown or wrapped IllegalStateException just means it is not ready yet. */
    static boolean isFirebaseNotReady(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (current instanceof IllegalStateException) {
                return true;
            }
            String message = current.getMessage();
            if (message != null
                    && (message.contains("FirebaseApp is not initialized")
                            || message.contains("FirebaseApp.initializeApp"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /** Firebase Auth can be absent from stripped or clone builds. */
    static boolean isFirebaseMissing(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (current instanceof ClassNotFoundException || current instanceof NoClassDefFoundError) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static void logFirebaseNotReady(Throwable error) {
        if (FIREBASE_NOT_READY_LOGGED.compareAndSet(false, true)) {
            String detail = error.getMessage();
            LocketLogger.d(TAG, "Firebase not ready yet: " + (detail == null ? error : detail));
        }
    }

    private static Object getAccessTokenTask(Class<?> authClass, Object auth, Object user, boolean forceRefresh)
            throws Exception {
        for (ReflectMethod method : Reflect.declaredMethods(authClass)) {
            if (!"d".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters[1] != boolean.class || !parameters[0].isAssignableFrom(user.getClass())) {
                continue;
            }
            return method.invoke(auth, user, forceRefresh);
        }
        throw new NoSuchMethodException("FirebaseAuth getAccessToken");
    }

    private static JSONObject fetchUserV2(String body) throws Exception {
        return callFunction("fetchUserV2", body);
    }

    /** Uid of the signed-in account, or null. */
    public static String signedInUid() {
        String uid = currentFirebaseUid();
        // "@..." only marks an unreadable login for the token cache.
        return uid == null || uid.startsWith("@") ? null : uid;
    }

    /** Calls a Locket cloud function as the signed-in user; null without a login. Not for the main thread. */
    public static JSONObject callFunction(String name, String body) throws Exception {
        String token = authToken(false);
        if (TextUtils.isEmpty(token)) {
            return null;
        }
        URL url = new URL("https://" + FUNCTIONS_HOST + "/" + name);
        HttpJsonResponse response = postJsonWithStatus(url, token, body);
        if (isAuthFailure(response.httpStatus, response.body)) {
            LocketLogger.d(
                    TAG,
                    name + " rejected the sign-in (HTTP " + response.httpStatus
                            + "), refreshing Firebase auth token and retrying once");
            clearAuthTokenCache();
            String refreshed = authToken(true);
            if (!TextUtils.isEmpty(refreshed)) {
                response = postJsonWithStatus(url, refreshed, body);
            }
        }
        return response.body;
    }

    /** The server also reports an expired login as HTTP 200 with a 401 inside {@code result}. */
    static boolean isAuthFailure(int httpStatus, JSONObject body) {
        JSONObject result = body == null ? null : body.optJSONObject("result");
        return httpStatus == HttpURLConnection.HTTP_UNAUTHORIZED
                || httpStatus == HttpURLConnection.HTTP_FORBIDDEN
                || (result != null && result.optInt("status") == HttpURLConnection.HTTP_UNAUTHORIZED);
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

    private static final Pattern INVITE_TOKEN = Pattern.compile("invites(?:%2F|/)([A-Za-z0-9]{16,64})");

    private static java.util.List<String> resolveUidCandidates(String username) throws Exception {
        java.util.List<String> candidates = new java.util.ArrayList<>();
        String initialUrl = PUBLIC_PROFILE
                + URLEncoder.encode(username.toLowerCase(java.util.Locale.US), "UTF-8")
                        .replace("+", "%20");
        HttpURLConnection connection = LocketCelebFinder.openValidatedProfileConnection(
                initialUrl,
                12000,
                12000,
                "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36",
                "text/html,application/xhtml+xml");
        if (connection == null) {
            LocketLogger.d(TAG, "Public profile lookup rejected redirect target");
            return candidates;
        }
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                LocketLogger.d(TAG, "Public profile page returned HTTP " + status);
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
            if (LocketLogger.isDetailedEnabled()) {
                LocketLogger.d(TAG,
                        "Public profile page yielded " + candidates.size() + " candidate(s) (HTTP " + status + ")");
            } else {
                LocketLogger.i(TAG, "Public profile lookup resolved " + candidates.size() + " candidate(s)");
            }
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

    private static HttpJsonResponse postJsonWithStatus(URL url, String authToken, String body) throws Exception {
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
            InputStream input = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String text = input == null ? "" : read(input);
            return new HttpJsonResponse(status, parseJsonBody(status, text));
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Cloudflare/captive-portal pages and other non-JSON error bodies should not
     * abort a callable fallback with a JSONException; callers treat an empty
     * object as missing {@code result} and fall back gracefully.
     */
    static JSONObject parseJsonBody(int httpStatus, String text) {
        if (text != null && !text.trim().isEmpty()) {
            try {
                return new JSONObject(text);
            } catch (Exception parseError) {
                LocketLogger.d(
                        TAG,
                        "Ignoring non-JSON HTTP " + httpStatus + " response (" + text.length() + " chars)");
                return new JSONObject();
            }
        }
        return new JSONObject();
    }

    private static String read(InputStream input) throws Exception {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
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
