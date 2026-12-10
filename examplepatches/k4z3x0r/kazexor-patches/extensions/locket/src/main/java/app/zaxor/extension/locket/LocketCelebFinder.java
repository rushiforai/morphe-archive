/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCelebFinder.java
// Java / Android API 26+ / Public locket.cam username & celebrity invite lookup

package app.zaxor.extension.locket;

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

/**
 * Looks up a public {@code locket.cam/<username>} page and extracts its profile name and invite URL
 * without requiring an App Check token.
 */
@SuppressWarnings("unused")
public final class LocketCelebFinder {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Pattern TITLE = Pattern.compile("Add ([^<\"]+?) on Locket");
    private static final Pattern INVITE = Pattern.compile(
            "https://locket\\.(?:page\\.link|locketcamera\\.com|camera)/[^\"'<> ]+"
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
            callback.onResult(Result.error(
                    username,
                    LocketI18n.tr("Hãy nhập tên người dùng Locket hợp lệ.", "Enter a valid Locket username.")
            ));
            return;
        }
        EXECUTOR.execute(() -> {
            Result result = fetch(username);
            MAIN.post(() -> callback.onResult(result));
        });
    }

    private static Result fetch(String username) {
        HttpURLConnection connection = null;
        try {
            connection = LocketVipStore.openSafeHttpsGet(
                    "https://locket.cam/" + username, "Mozilla/5.0", null, 12000, 12000, 3);
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                return Result.error(username, status == 404
                        ? LocketI18n.tr("Không có trang công khai cho @" + username + ".", "No public page for @" + username + ".")
                        : LocketI18n.tr("Locket trả về mã HTTP " + status + ".", "Locket returned HTTP " + status + "."));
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
            if (!celebrity && inviteUrl == null) {
                return new Result(username, true, false, name, "https://locket.cam/" + username, null);
            }
            if (celebrity && inviteUrl == null) {
                return Result.error(
                        username,
                        LocketI18n.tr("Trang người nổi tiếng này chưa có link mời.", "This celebrity page has no invite link yet.")
                );
            }
            return new Result(username, true, celebrity, name, inviteUrl, null);
        } catch (Exception exception) {
            return Result.error(
                    username,
                    LocketI18n.tr("Không kết nối được tới locket.cam. Kiểm tra mạng nhé.", "Couldn't reach locket.cam. Check your connection.")
            );
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
