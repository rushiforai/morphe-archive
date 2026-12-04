// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.net.Uri;
import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsApi;
import app.edbfi.behaviour.redgifs.api.RedgifsAutoplay;
import app.edbfi.behaviour.redgifs.api.RedgifsRequests;
import com.android.volley.NetworkResponse;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.ResolvingDataSource;
import java.io.IOException;

/**
 * Answers the app's three Redgifs requests ({@link RedgifsRequests}) with Redgifs' temporary tokens, and plays
 * Enhanced autoplay's Redgifs videos ({@link RedgifsAutoplay}).
 */
public final class Redgifs {
    private static final RedgifsApi API = new RedgifsApi(
            (url, headers, followRedirects) -> {
                Http.Reply reply = Http.send("GET", url, headers, null, followRedirects);
                return new RedgifsApi.Reply(reply.status, reply.body, reply.headers);
            });
    private static final RedgifsAutoplay AUTOPLAY = new RedgifsAutoplay(API::gif);

    private Redgifs() {}

    /** Turned on by the "Fix Redgifs" patch. */
    public static boolean isEnabled() {
        return false;
    }

    static boolean handles(String url) {
        return RedgifsRequests.handles(url);
    }

    /**
     * Never returns null: the app's own requests would send Redgifs its client credentials and the User-Agent it
     * sends to Reddit. A failure becomes an error response, which the app reports as a failed load.
     */
    static NetworkResponse answer(String url) {
        RedgifsApi.Reply reply = RedgifsRequests.answer(url, API);
        if (reply.status == RedgifsRequests.FAILURE) Log.w(VolleyHook.TAG, "Redgifs request failed: " + url + ": " + reply.reason);
        return VolleyHook.response(new Http.Reply(reply.status, reply.body, reply.headers));
    }

    /**
     * Wraps one of the app's video sources so that Enhanced autoplay's Redgifs URLs, {@code …?url=redgifs-<id>}, play
     * Redgifs' HD video; every other URL passes through as it was. The app's video cache sits in front of the
     * wrapped source, so it keeps a played video under the app's own URL.
     */
    public static DataSource.Factory autoplay(DataSource.Factory upstream) {
        return isEnabled() ? new ResolvingDataSource.Factory(upstream, new AutoplayResolver()) : upstream;
    }

    /** Runs on the player's loading thread. The app's player ignores errors: a failed video stays a still. */
    private static final class AutoplayResolver implements ResolvingDataSource.Resolver {
        @Override
        public DataSpec resolveDataSpec(DataSpec dataSpec) throws IOException {
            String video;
            try {
                video = AUTOPLAY.resolve(dataSpec.uri.toString());
            } catch (IOException error) {
                Log.w(VolleyHook.TAG, "Redgifs autoplay failed: " + dataSpec.uri + ": " + error);
                throw error;
            }
            if (video == null) return dataSpec;
            Log.i(VolleyHook.TAG, "Redgifs autoplay: " + dataSpec.uri + " -> " + video);
            return dataSpec.withUri(Uri.parse(video));
        }

        @Override
        public Uri resolveReportedUri(Uri uri) {
            return uri;
        }
    }
}
