/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 *
 * Discord status. The OAuth2 login, the Discord app connection and the presence rules are adapted
 * from Morphe (https://github.com/MorpheApp/morphe-patches, GPL-3.0); see NOTICE.
 */

package app.nyandex.extension.yandexmusic.discord;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** The one HTTPS helper of the Discord status: the API and the OAuth endpoints both use it. */
final class DiscordHttp {
    private static final String TAG = "NyandexDiscord";
    private static final int TIMEOUT_MS = 15_000;
    private static final int MAX_BODY_BYTES = 1_000_000;
    private static final int MAX_ERROR_BYTES = 65_536;

    private DiscordHttp() {
    }

    static final class Response {
        /** The HTTP status; 0 when the request failed before an answer. */
        final int status;
        /** The answer, or the error answer for a non-2xx status; "" when there is none. */
        final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }

        boolean ok() {
            return status >= 200 && status < 300;
        }
    }

    /**
     * One request without redirects. Logs only the exception class of a failed request: the
     * caller logs the status with Discord's error code, never the token or the body.
     */
    static Response send(String method, String url, String authorization, String contentType, String body) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", DiscordCore.CLIENT_NAME);
            if (authorization != null) connection.setRequestProperty("Authorization", authorization);
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", contentType);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            boolean ok = status >= 200 && status < 300;
            String answer = "";
            try {
                InputStream in = ok ? connection.getInputStream() : connection.getErrorStream();
                if (in != null) answer = read(in, ok ? MAX_BODY_BYTES : MAX_ERROR_BYTES);
            } catch (Throwable unreadable) {
                if (ok) throw unreadable;
            }
            return new Response(status, answer);
        } catch (Throwable throwable) {
            Log.w(TAG, "Discord request " + DiscordCore.apiPath(url) + " failed: " + throwable.getClass().getSimpleName());
            return new Response(0, "");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String read(InputStream in, int limit) throws java.io.IOException {
        try {
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) > 0 && data.size() < limit) data.write(buffer, 0, count);
            return new String(data.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            in.close();
        }
    }
}
