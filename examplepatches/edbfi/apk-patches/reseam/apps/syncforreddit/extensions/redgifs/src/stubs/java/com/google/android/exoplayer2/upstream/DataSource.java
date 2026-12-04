// SPDX-License-Identifier: AGPL-3.0-or-later

package com.google.android.exoplayer2.upstream;

/** ExoPlayer's data source, which Sync bundles with its name kept. */
public interface DataSource {
    interface Factory {
        DataSource createDataSource();
    }
}
