// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.redgifs;

import android.net.Uri;
import android.util.Log;
import app.edbfi.behaviour.redgifs.api.RedgifsAutoplay;
import app.reseam.runtime.Export;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.ResolvingDataSource;
import java.io.IOException;

/**
 * Plays Enhanced autoplay's Redgifs videos, {@code https://ap.syncforreddit.com/image?url=redgifs-<id>}, from Redgifs'
 * API ({@link RedgifsAutoplay}).
 */
public final class RedgifsPlayer {
    private static final RedgifsAutoplay VIDEOS = new RedgifsAutoplay(RedgifsNetwork.API::gif);

    private RedgifsPlayer() {}

    /**
     * Wraps one of Sync's video sources so that Enhanced autoplay's Redgifs URLs play Redgifs' video; every other URL
     * passes through as it was. Sync's video cache sits in front of the wrapped source, so it keeps a played video under
     * Sync's own URL.
     */
    @Export
    public static DataSource.Factory wrap(DataSource.Factory upstream) {
        return new ResolvingDataSource.Factory(upstream, new Resolver());
    }

    /** Runs on the player's loading thread. Sync's player ignores errors: a failed video stays a still. */
    private static final class Resolver implements ResolvingDataSource.Resolver {
        @Override
        public DataSpec resolveDataSpec(DataSpec dataSpec) throws IOException {
            String video;
            try {
                video = VIDEOS.resolve(dataSpec.uri.toString());
            } catch (IOException error) {
                Log.w("edbfi", "Redgifs autoplay failed: " + dataSpec.uri + ": " + error);
                throw error;
            }
            if (video == null) return dataSpec;
            Log.i("edbfi", "Redgifs autoplay: " + dataSpec.uri + " -> " + video);
            return dataSpec.withUri(Uri.parse(video));
        }

        @Override
        public Uri resolveReportedUri(Uri uri) {
            return uri;
        }
    }
}
