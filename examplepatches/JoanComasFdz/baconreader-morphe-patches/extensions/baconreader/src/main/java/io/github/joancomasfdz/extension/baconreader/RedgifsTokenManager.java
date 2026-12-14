// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import app.morphe.extension.shared.Logger;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Manages Redgifs token lifecycle.
 */
public class RedgifsTokenManager {
    public static class RedgifsToken {
        // Redgifs' tokens last 24 hours: expire after 23 to provide some breathing room.
        private static final long EXPIRY_SECONDS = 23 * 60 * 60;

        private final String accessToken;
        private final long refreshTimeInSeconds;

        public RedgifsToken(String accessToken, long refreshTime) {
            this.accessToken = accessToken;
            this.refreshTimeInSeconds = refreshTime;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public long getExpiryTimeInSeconds() {
            return refreshTimeInSeconds + EXPIRY_SECONDS;
        }

        public boolean isValid() {
            return getExpiryTimeInSeconds() >= System.currentTimeMillis() / 1000;
        }
    }

    private static final String TEMPORARY_TOKEN_URL = "https://api.redgifs.com/v2/auth/temporary";

    @GuardedBy("RedgifsTokenManager.class")
    @Nullable
    private static RedgifsToken token;

    /**
     * The cached token, or a new one when there is none, it expired, or it is {@code refused}.
     *
     * @param chain   The chain of the Redgifs request the token is for. Redgifs ties a token to the address and
     *                User-Agent it was given to, so the token is asked for through the same client as the
     *                requests that use it, on the same connection when it is still open.
     * @param refused The token Redgifs just refused, or null. Only that one is replaced: when several requests
     *                are refused at once, the first gets a new token and the others reuse it.
     */
    public static synchronized RedgifsToken getToken(Interceptor.Chain chain, String userAgent,
                                                     @Nullable RedgifsToken refused) throws IOException {
        // Reference: https://github.com/JeffreyCA/Apollo-ImprovedCustomApi/pull/67
        if (token != null && token != refused && token.isValid()) {
            return token;
        }
        token = new RedgifsToken(requestToken(chain, userAgent), System.currentTimeMillis() / 1000);
        return token;
    }

    private static String requestToken(Interceptor.Chain chain, String userAgent) throws IOException {
        Request request = new Request.Builder()
                .url(TEMPORARY_TOKEN_URL)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
                .build();
        try (Response response = chain.proceed(request)) {
            ResponseBody body = response.body();
            String text = body == null ? "" : body.string();
            if (!response.isSuccessful()) {
                Logger.printInfo(() -> "Redgifs refused a temporary token: HTTP " + response.code() + " " + text);
                throw new IOException("Redgifs refused a temporary token: HTTP " + response.code());
            }
            JSONObject json = new JSONObject(text);
            Logger.printDebug(() -> "Redgifs gave a temporary token for " + json.optString("addr"));
            return json.getString("token");
        } catch (JSONException ex) {
            // Not JSON, such as a web page in place of the API's answer: the post falls back to Redgifs' page.
            Logger.printInfo(() -> "Could not parse Redgifs' temporary token", ex);
            throw new IOException(ex);
        }
    }

    public static String getEmulatedOAuthResponseBody(RedgifsToken token) throws JSONException {
        // Reference: https://github.com/JeffreyCA/Apollo-ImprovedCustomApi/pull/67
        JSONObject responseObject = new JSONObject();
        responseObject.put("access_token", token.accessToken);
        responseObject.put("expiry_time", token.getExpiryTimeInSeconds() - (System.currentTimeMillis() / 1000));
        responseObject.put("scope", "read");
        responseObject.put("token_type", "Bearer");
        return responseObject.toString();
    }
}
