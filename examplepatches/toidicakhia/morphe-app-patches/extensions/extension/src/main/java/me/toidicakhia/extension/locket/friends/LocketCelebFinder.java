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
// Handles celeb finder for Locket.

package me.toidicakhia.extension.locket.friends;

import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class LocketCelebFinder {

    private static final AtomicInteger THREAD_ID = new AtomicInteger(1);
    private static final ExecutorService EXECUTOR = createExecutor();

    private static ExecutorService createExecutor() {
        ThreadPoolExecutor pool =
                new ThreadPoolExecutor(2, 2, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), runnable -> {
                    Thread thread = new Thread(runnable, "LocketCelebFinder-" + THREAD_ID.getAndIncrement());
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private static volatile Handler mainHandler;
    private static final Pattern TITLE = Pattern.compile("Add ([^<\\\"]+?) on Locket");
    private static final Pattern INVITE =
            Pattern.compile("https://locket\\.(?:page\\.link|locketcamera\\.com|camera)/[^\\\"'<> ]+");
    private static final Pattern HANDLE = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private LocketCelebFinder() {}

    public interface Callback {
        void onResult(Result result);
    }

    public static final class Result {
        public final String username;
        public final boolean found;
        public final boolean celebrity;
        public final String name;
        public final String inviteUrl;
        public final String error;
        public final String errorId;
        public final String errorArg;

        private Result(String username, boolean found, boolean celebrity, String name, String inviteUrl, String error,
                String errorId, String errorArg) {
            this.username = username;
            this.found = found;
            this.celebrity = celebrity;
            this.name = name;
            this.inviteUrl = inviteUrl;
            this.error = error;
            this.errorId = errorId;
            this.errorArg = errorArg;
        }

        static Result error(String username, String error, String errorId, String errorArg) {
            return new Result(username, false, false, null, null, error, errorId, errorArg);
        }

        public String localizedError() {
            if (errorId == null) {
                return error;
            }
            return me.toidicakhia.extension.locket.LocketStrings.t(errorId, errorArg == null ? "" : errorArg);
        }
    }

    public static void search(String rawUsername, Callback callback) {
        searchCancellable(rawUsername, callback);
    }

    public static Future<?> searchCancellable(String rawUsername, Callback callback) {
        String username = rawUsername == null ? "" : rawUsername.trim().replaceFirst("^@", "");
        if (!HANDLE.matcher(username).matches()) {
            callback.onResult(Result.error(username, "Enter a valid Locket username.",
                    "locket.enter_a_valid_locket_username", null));
            return null;
        }
        return EXECUTOR.submit(() -> {
            // 🐉 celeb-finder-36c698
            Result result = fetch(username);
            if (!Thread.currentThread().isInterrupted()) {
                postMain(() -> callback.onResult(result));
            }
        });
    }

    private static void postMain(Runnable runnable) {
        Handler handler = mainHandler;
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
            mainHandler = handler;
        }
        handler.post(runnable);
    }

    public static String formatHttpError(String username, int status) {
        if (status == 404) {
            return "No public page for @" + username + ".";
        }
        if (status == 429) {
            return "Too many requests. Please wait a moment and try again.";
        }
        if (status >= 500) {
            return "Locket is temporarily unavailable. Please try again later.";
        }
        return "Couldn't load @" + username + " right now. Please try again.";
    }

    private static String httpErrorId(int status) {
        if (status == 404) {
            return "locket.no_public_page_for_s";
        }
        if (status == 429) {
            return "locket.too_many_requests_please_wait_a_moment_and_try_again";
        }
        if (status >= 500) {
            return "locket.locket_is_temporarily_unavailable_please_try_again_later";
        }
        return "locket.couldn_t_load_s_right_now_please_try_again";
    }

    public static String unescapeHtmlEntities(String text) {
        return LocketUsernameLookup.unescapeHtmlEntities(text);
    }

    private static final int MAX_REDIRECTS = 4;

    static boolean isAllowedProfileUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            return false;
        }
        try {
            URL parsed = new URL(rawUrl.trim());
            if (!"https".equalsIgnoreCase(parsed.getProtocol())) {
                return false;
            }
            String host = parsed.getHost();
            if (host == null || host.isEmpty()) {
                return false;
            }
            String lower = host.toLowerCase(java.util.Locale.US);
            return "locket.cam".equals(lower)
                    || "www.locket.cam".equals(lower)
                    || "locketcamera.com".equals(lower)
                    || "www.locketcamera.com".equals(lower)
                    || lower.endsWith(".locket.cam")
                    || lower.endsWith(".locketcamera.com");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static HttpURLConnection openValidatedProfileConnection(String initialUrl, int connectTimeoutMs, int readTimeoutMs,
            String userAgent, String accept)
            throws java.io.IOException {
        String current = initialUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (!isAllowedProfileUrl(current)) {
                return null;
            }
            HttpURLConnection connection = (HttpURLConnection) new URL(current).openConnection();
            connection.setConnectTimeout(connectTimeoutMs);
            connection.setReadTimeout(readTimeoutMs);
            connection.setInstanceFollowRedirects(false);
            if (userAgent != null) {
                connection.setRequestProperty("User-Agent", userAgent);
            }
            if (accept != null) {
                connection.setRequestProperty("Accept", accept);
            }
            int status;
            try {
                status = connection.getResponseCode();
            } catch (java.io.IOException | RuntimeException ex) {
                connection.disconnect();
                throw ex;
            }
            if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                String location = connection.getHeaderField("Location");
                connection.disconnect();
                if (location == null || location.trim().isEmpty()) {
                    return null;
                }
                current = new URL(new URL(current), location.trim()).toString();
                continue;
            }
            return connection;
        }
        return null;
    }

    private static Result fetch(String username) {
        HttpURLConnection connection = null;
        try {
            String initialUrl = "https://locket.cam/" + username.toLowerCase(java.util.Locale.US);
            connection = openValidatedProfileConnection(initialUrl, 12000, 12000, "Mozilla/5.0", null);
            if (connection == null) {
                return Result.error(username, "Couldn't reach locket.cam (invalid redirect).",
                        "locket.couldn_t_reach_locket_cam_invalid_redirect", null);
            }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return Result.error(username, formatHttpError(username, status), httpErrorId(status), username);
            }

            StringBuilder html = new StringBuilder();
            try (BufferedReader reader =
                    new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) >= 0 && html.length() < 512_000) {
                    if (Thread.currentThread().isInterrupted()) {
                        return Result.error(username, "Search cancelled.", "locket.search_cancelled", null);
                    }
                    html.append(buffer, 0, read);
                }
            }

            String page = html.toString();
            boolean celebrity = page.contains("locket-public/celebrity/");
            Matcher title = TITLE.matcher(page);
            String rawName = title.find() ? title.group(1).trim() : username;
            String name = unescapeHtmlEntities(rawName).trim();
            if (name.isEmpty()) {
                name = username;
            }

            Matcher invite = INVITE.matcher(page);
            String inviteUrl = null;
            while (invite.find()) {
                String candidate = unescapeHtmlEntities(invite.group());
                if (candidate.contains("/invites/") || candidate.contains("locket.page.link")) {
                    inviteUrl = candidate;
                    break;
                }
            }
            if (!celebrity) {
                return new Result(username, true, false, name, inviteUrl, null, null, null);
            }
            if (inviteUrl == null) {
                return Result.error(username, "This celebrity page has no invite link yet.",
                    "locket.this_celebrity_page_has_no_invite_link_yet", null);
            }
            return new Result(username, true, true, name, inviteUrl, null, null, null);
        } catch (SocketTimeoutException timeout) {
            return Result.error(username, "Request timed out. Check your connection and try again.",
                    "locket.request_timed_out_check_your_connection_and_try_again", null);
        } catch (Exception exception) {
            return Result.error(username, "Couldn't reach locket.cam. Check your connection.",
                    "locket.couldn_t_reach_locket_cam_check_your_connection", null);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
