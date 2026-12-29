// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.api.RandomLoad;
import app.reseam.runtime.Export;

/** Opens a random popular subreddit for r/random, all in {@link RandomLoad}. */
public final class RandomFeed {
    private RandomFeed() {}

    /** Called first by the hook that adds the token to each request rif's loaders build, on their background thread. */
    @Export
    public static void redirect(Object request, String token, Uri uri) {
        RandomLoad.redirect(url -> setUrl(request, url), String.valueOf(uri), token, RandomFeed::userAgent);
    }

    /** rif's User-Agent, Spoof client's if applied: the patch makes this call rif's getter. */
    @Export
    private static native String userAgent();

    /** The patch makes this call OkHttp's Request.Builder.url(String), renamed by R8. */
    @Export
    private static native void setUrl(Object request, String url);
}
