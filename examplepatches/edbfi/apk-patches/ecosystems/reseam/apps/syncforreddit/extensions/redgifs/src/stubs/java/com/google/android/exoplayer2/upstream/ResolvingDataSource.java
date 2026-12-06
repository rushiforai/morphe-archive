// SPDX-License-Identifier: AGPL-3.0-or-later

package com.google.android.exoplayer2.upstream;

import android.net.Uri;
import java.io.IOException;

/** ExoPlayer's resolving data source, which Sync bundles with its name kept. */
public final class ResolvingDataSource {
    /** Sync's copy has both methods abstract: implement both. */
    public interface Resolver {
        DataSpec resolveDataSpec(DataSpec dataSpec) throws IOException;

        Uri resolveReportedUri(Uri uri);
    }

    public static final class Factory implements DataSource.Factory {
        public Factory(DataSource.Factory upstreamFactory, Resolver resolver) {
            throw new UnsupportedOperationException("stub");
        }

        @Override
        public DataSource createDataSource() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
