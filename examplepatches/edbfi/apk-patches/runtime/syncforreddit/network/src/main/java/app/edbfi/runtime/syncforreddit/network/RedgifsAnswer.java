// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.net.Uri;
import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsAutoplay;
import app.edbfi.behaviour.redgifs.api.RedgifsRequests;
import app.edbfi.runtime.redgifs.api.RedgifsClient;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.ResolvingDataSource;
import java.io.IOException;

/**
 * Answers Sync's three Redgifs requests on Volley's network threads with Redgifs' temporary tokens
 * ({@link RedgifsRequests}), and plays Enhanced autoplay's Redgifs videos ({@link RedgifsAutoplay}).
 */
public final class RedgifsAnswer {
    private static final RedgifsApi API = new RedgifsApi(new RedgifsClient(Answers.TIMEOUT_MS));
    private static final RedgifsAutoplay AUTOPLAY = new RedgifsAutoplay(API::gif);

    private RedgifsAnswer() {}

    /**
     * The answer to one of Sync's Redgifs requests, or null for any other request, which Volley then sends itself. Never
     * null for a Redgifs request: Sync's own would send Redgifs its client credentials and the User-Agent it sends to
     * Reddit. A failure becomes an error response, which Sync reports as a failed load.
     */
    public static NetworkResponse answer(Request<?> request) {
        String url = request.getUrl();
        if (!RedgifsRequests.handles(url)) return null;
        RedgifsApi.Reply reply = RedgifsRequests.answer(url, API);
        if (reply.status == RedgifsRequests.FAILURE) {
            Log.w(Answers.TAG, "Redgifs request failed: " + url + ": " + reply.reason);
        }
        return new NetworkResponse(reply.status, reply.body, reply.headers, false, 0);
    }

    /**
     * Wraps one of Sync's video sources so that Enhanced autoplay's Redgifs URLs, {@code …?url=redgifs-<id>}, play
     * Redgifs' video; every other URL passes through as it was. Sync's video cache sits in front of the wrapped source,
     * so it keeps a played video under Sync's own URL.
     */
    public static DataSource.Factory autoplay(DataSource.Factory upstream) {
        return new ResolvingDataSource.Factory(upstream, new Resolver());
    }

    /** Runs on the player's loading thread. Sync's player ignores errors: a failed video stays a still. */
    private static final class Resolver implements ResolvingDataSource.Resolver {
        @Override
        public DataSpec resolveDataSpec(DataSpec dataSpec) throws IOException {
            String video;
            try {
                video = AUTOPLAY.resolve(dataSpec.uri.toString());
            } catch (IOException error) {
                Log.w(Answers.TAG, "Redgifs autoplay failed: " + dataSpec.uri + ": " + error);
                throw error;
            }
            if (video == null) return dataSpec;
            Log.i(Answers.TAG, "Redgifs autoplay: " + dataSpec.uri + " -> " + video);
            return dataSpec.withUri(Uri.parse(video));
        }

        @Override
        public Uri resolveReportedUri(Uri uri) {
            return uri;
        }
    }
}
