/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.webkit.WebSettings;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import app.morphe.extension.shared.Utils;

/** Translation by Google Translate online, which keeps the HTML's formatting and detects the language itself. */
final class GoogleTranslation {
    // The endpoint Google's own browser translation uses. It takes HTML and names the source language.
    private static final String URL = "https://translate.googleapis.com/translate_a/t?client=gtx&sl=auto";
    private static final int TIMEOUT_MS = 15_000;

    private GoogleTranslation() {
    }

    /** A reply with an error [status]. */
    static final class ServiceError extends IOException {
        final int status;

        ServiceError(int status) {
            super("HTTP " + status);
            this.status = status;
        }
    }

    /**
     * Translates [text] into [target], as HTML unless [plain]. The result's HTML is null when the text
     * is already in the target language.
     */
    static HtmlTranslator.Result translate(String text, String target, boolean plain) throws Exception {
        String url = URL + "&tl=" + target + "&format=" + (plain ? "text" : "html");
        JSONArray item = new JSONArray(post(url, "q=" + URLEncoder.encode(text, "UTF-8"))).getJSONArray(0);
        String source = item.optString(1, "").toLowerCase(Locale.ROOT);
        if (source.startsWith(target.toLowerCase(Locale.ROOT))) return new HtmlTranslator.Result(null, source);
        return new HtmlTranslator.Result(item.getString(0), source);
    }

    private static String post(String url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            // Google turns away Android's own agent name, so the request names the phone's browser.
            connection.setRequestProperty("User-Agent", WebSettings.getDefaultUserAgent(Utils.getContext()));
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int status = connection.getResponseCode();
            if (status / 100 != 2) throw new ServiceError(status);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int read; (read = in.read(buffer)) > 0; ) bytes.write(buffer, 0, read);
                return bytes.toString("UTF-8");
            }
        } finally {
            connection.disconnect();
        }
    }
}
