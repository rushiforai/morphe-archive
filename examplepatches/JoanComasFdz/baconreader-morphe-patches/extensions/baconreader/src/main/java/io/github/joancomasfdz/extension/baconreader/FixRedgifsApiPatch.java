// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader;

import androidx.annotation.NonNull;

import org.json.JSONException;

import java.io.IOException;
import java.net.HttpURLConnection;

import app.morphe.extension.shared.Logger;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * @noinspection unused
 */
public class FixRedgifsApiPatch implements Interceptor {
    private static final FixRedgifsApiPatch INSTANCE = new FixRedgifsApiPatch();

    // BaconReader uses a static user agent for Redgifs API calls.
    private static final String USER_AGENT = "BaconReader";

    /**
     * Injection point. Replaces the call in RedGifsManager.getOkhttpClient() that adds BaconReader's own
     * interceptor, which it drops: it sends the OAuth token Redgifs no longer gives.
     */
    public static OkHttpClient.Builder replaceInterceptor(OkHttpClient.Builder builder, Interceptor original) {
        return builder.addInterceptor(INSTANCE);
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!request.url().host().equals("api.redgifs.com")) {
            return chain.proceed(request);
        }

        RedgifsTokenManager.RedgifsToken token = RedgifsTokenManager.getToken(chain, USER_AGENT, null);

        // Emulate response for old OAuth endpoint.
        if (request.url().encodedPath().equals("/v2/oauth/client")) {
            return emulatedOAuthResponse(request, token);
        }

        Response response = chain.proceed(withToken(request, token));
        int code = response.code();
        if (code != HttpURLConnection.HTTP_UNAUTHORIZED && code != HttpURLConnection.HTTP_FORBIDDEN) {
            return response;
        }
        // Redgifs ties a token to the address and User-Agent it was given to: after the phone's address
        // changes, it refuses the token (401) until a new one is asked for.
        Logger.printInfo(() -> "Redgifs refused its token: HTTP " + code + ", asking for a new one");
        response.close();
        return chain.proceed(withToken(request, RedgifsTokenManager.getToken(chain, USER_AGENT, token)));
    }

    private static Request withToken(Request request, RedgifsTokenManager.RedgifsToken token) {
        return request.newBuilder()
                .header("Authorization", "Bearer " + token.getAccessToken())
                .header("User-Agent", USER_AGENT)
                .build();
    }

    private static Response emulatedOAuthResponse(Request request, RedgifsTokenManager.RedgifsToken token)
            throws IOException {
        try {
            return new Response.Builder()
                    .message("OK")
                    .code(HttpURLConnection.HTTP_OK)
                    .protocol(Protocol.HTTP_1_1)
                    .request(request)
                    .header("Content-Type", "application/json")
                    .body(ResponseBody.create(
                            RedgifsTokenManager.getEmulatedOAuthResponseBody(token),
                            MediaType.get("application/json")))
                    .build();
        } catch (JSONException ex) {
            throw new IOException(ex);
        }
    }
}
