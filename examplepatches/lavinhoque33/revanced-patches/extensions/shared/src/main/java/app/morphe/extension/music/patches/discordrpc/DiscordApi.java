/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.discordrpc;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Discord REST requests and the client properties of the gateway.
 * Requests are made with the OAuth access token. All requests block and must be made off the main thread.
 */
public final class DiscordApi {

    static final String USER_AGENT = DiscordApplication.CLIENT_NAME;

    private static final String API_URL = "https://discord.com/api/v10/";
    private static final int TIMEOUT_MS = 10_000;

    private DiscordApi() {
    }

    /**
     * Properties of the gateway identify payload.
     */
    static JSONObject identifyProperties() throws JSONException {
        return new JSONObject()
                .put("os", "Android")
                .put("browser", USER_AGENT)
                .put("device", USER_AGENT);
    }

    /**
     * Value of the Authorization header and of the gateway token.
     */
    static String authorization(String accessToken) {
        return "Bearer " + accessToken;
    }

    /**
     * @return Display name of the account the access token belongs to.
     * @throws IOException If the token is not accepted, with the HTTP status as the message.
     */
    public static String fetchUserName(String accessToken) throws IOException, JSONException {
        Utils.verifyOffMainThread();
        HttpURLConnection connection = openConnection("users/@me", accessToken);
        final int status = connection.getResponseCode();
        if (status != Requester.HTTP_STATUS_CODE_SUCCESS) {
            connection.disconnect();
            throw new IOException("HTTP " + status);
        }

        JSONObject user = Requester.parseJSONObjectAndDisconnect(connection);
        String name = user.optString("global_name");
        return name.isBlank() || user.isNull("global_name")
                ? user.getString("username")
                : name;
    }

    /**
     * Registers an image URL with Discord, which then proxies the image.
     *
     * @return Asset key of the image to use in the presence, or null if Discord did not accept it.
     */
    @Nullable
    static String fetchExternalAsset(String accessToken, String imageUrl) {
        Utils.verifyOffMainThread();
        try {
            HttpURLConnection connection = openConnection(
                    "applications/" + DiscordApplication.APPLICATION_ID + "/external-assets", accessToken);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");

            byte[] body = new JSONObject()
                    .put("urls", new JSONArray().put(imageUrl))
                    .toString()
                    .getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }

            final int status = connection.getResponseCode();
            if (status != Requester.HTTP_STATUS_CODE_SUCCESS) {
                Logger.printDebug(() -> "External asset request failed with HTTP " + status);
                connection.disconnect();
                return null;
            }

            JSONArray assets = Requester.parseJSONArray(connection);
            connection.disconnect();
            String path = assets.length() > 0
                    ? assets.getJSONObject(0).optString("external_asset_path")
                    : "";
            return path.isBlank() ? null : "mp:" + path;
        } catch (IOException | JSONException ex) {
            Logger.printDebug(() -> "External asset request failed", ex);
            return null;
        }
    }

    private static HttpURLConnection openConnection(String path, String accessToken) throws IOException {
        HttpURLConnection connection = Requester.openConnection(API_URL + path);
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Authorization", authorization(accessToken));
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }
}
