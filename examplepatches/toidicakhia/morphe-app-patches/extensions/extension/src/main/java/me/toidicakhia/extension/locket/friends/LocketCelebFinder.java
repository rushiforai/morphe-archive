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
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class LocketCelebFinder {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Pattern TITLE = Pattern.compile("Add ([^<\\\"]+?) on Locket");
    private static final Pattern INVITE = Pattern.compile(
            "https://locket\\.(?:page\\.link|locketcamera\\.com|camera)/[^\\\"'<> ]+"
    );
    private static final Pattern HANDLE = Pattern.compile("[A-Za-z0-9_.]{1,40}");

    private LocketCelebFinder() {
    }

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

        private Result(String username, boolean found, boolean celebrity, String name,
                       String inviteUrl, String error) {
            this.username = username;
            this.found = found;
            this.celebrity = celebrity;
            this.name = name;
            this.inviteUrl = inviteUrl;
            this.error = error;
        }

        static Result error(String username, String error) {
            return new Result(username, false, false, null, null, error);
        }
    }

    public static void search(String rawUsername, Callback callback) {
        String username = rawUsername == null ? "" : rawUsername.trim().replaceFirst("^@", "");
        if (!HANDLE.matcher(username).matches()) {
            callback.onResult(Result.error(username, "Enter a valid Locket username."));
            return;
        }
        EXECUTOR.execute(() -> {
            // 🐉 celeb-finder-36c698
            Result result = fetch(username);
            MAIN.post(() -> callback.onResult(result));
        });
    }

    private static Result fetch(String username) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL("https://locket.cam/"
                    + username.toLowerCase(java.util.Locale.US));
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(12000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return Result.error(username, status == 404
                        ? "No public page for @" + username + "."
                        : "Locket returned HTTP " + status + ".");
            }

            StringBuilder html = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) >= 0 && html.length() < 512_000) {
                    html.append(buffer, 0, read);
                }
            }

            String page = html.toString();
            boolean celebrity = page.contains("locket-public/celebrity/");
            Matcher title = TITLE.matcher(page);
            String name = title.find() ? title.group(1).trim() : username;

            Matcher invite = INVITE.matcher(page);
            String inviteUrl = null;
            while (invite.find()) {
                String candidate = invite.group().replace("&amp;", "&");
                if (candidate.contains("/invites/") || candidate.contains("locket.page.link")) {
                    inviteUrl = candidate;
                    break;
                }
            }
            if (!celebrity) {
                return new Result(username, true, false, name, inviteUrl, null);
            }
            if (inviteUrl == null) {
                return Result.error(username, "This celebrity page has no invite link yet.");
            }
            return new Result(username, true, true, name, inviteUrl, null);
        } catch (Exception exception) {
            return Result.error(username, "Couldn't reach locket.cam. Check your connection.");
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
