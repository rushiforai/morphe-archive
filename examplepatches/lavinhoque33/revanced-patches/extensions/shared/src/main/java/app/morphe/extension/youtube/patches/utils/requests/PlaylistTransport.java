/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils.requests;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CancellationException;

import app.morphe.extension.shared.innertube.requests.InnerTubeRequestBody;
import app.morphe.extension.shared.innertube.requests.InnerTubeRoutes;
import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.requests.Route;
import app.morphe.extension.shared.translation.TextTranslator;
import app.morphe.extension.shared.translation.TextTranslator.TranslationHttpException;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.RateLimited;

/** One export's HTTP boundary. Only the two fixed InnerTube routes receive account headers. */
public final class PlaylistTransport implements TextTranslator.BatchTransport {
    private final Object epoch;
    private final Runnable beforeRequest;
    private final Runnable check;

    public PlaylistTransport(Object epoch, Runnable beforeRequest, Runnable check) {
        this.epoch = epoch;
        this.beforeRequest = beforeRequest;
        this.check = check;
    }

    JSONObject browse(byte[] body) throws IOException, JSONException {
        return signed(InnerTubeRoutes.BROWSE_TRANSCRIPT_PLAYLIST, body);
    }

    public JSONObject captions(String videoId) throws IOException, JSONException {
        return signed(InnerTubeRoutes.PLAYLIST_CAPTIONS, InnerTubeRequestBody.playlistCaptionRequestBody(videoId));
    }

    private JSONObject signed(Route.CompiledRoute route, byte[] body) throws IOException, JSONException {
        check.run();
        var account = AuthUtils.getAccountSnapshot();
        if (account.getEpoch() != epoch || !account.isSignedIn() || account.isIncognito()) {
            throw new CancellationException();
        }
        var connection = InnerTubeRequestBody.getPlaylistResponseConnectionFromRoute(route, account.getRequestHeader());
        return json(connection, body);
    }

    public JSONObject json(HttpURLConnection connection, @Nullable byte[] body) throws IOException, JSONException {
        try {
            int code = send(connection, body);
            if (code == 429) throw new RateLimited();
            if (code != Requester.HTTP_STATUS_CODE_SUCCESS) throw new IOException("Transcript HTTP " + code);
            return Requester.parseJSONObject(connection);
        } finally {
            connection.disconnect();
        }
    }

    @Override
    public String post(String url, String encodedBody) throws IOException, TranslationHttpException {
        check.run();
        HttpURLConnection connection = Requester.openConnection(new URL(url));
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(15_000);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setDoOutput(true);
            int code = send(connection, encodedBody.getBytes(StandardCharsets.UTF_8));
            if (code != Requester.HTTP_STATUS_CODE_SUCCESS) {
                throw new TranslationHttpException(code, "Translation HTTP " + code);
            }
            return Requester.parseString(connection);
        } finally {
            connection.disconnect();
        }
    }

    private int send(HttpURLConnection connection, @Nullable byte[] body) throws IOException {
        if (connection instanceof Requester.GuardedConnection routed) routed.setRequestGuard(check);
        connection.setInstanceFollowRedirects(false);
        if (body != null) connection.setFixedLengthStreamingMode(body.length);
        beforeRequest.run();
        check.run();
        if (body != null) {
            try (OutputStream output = connection.getOutputStream()) {
                check.run();
                output.write(body);
            }
            check.run();
        }
        return connection.getResponseCode();
    }
}
