// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.sharelinks;

import android.app.Activity;
import android.content.Context;
import app.edbfi.runtime.rifisfun.links.ShareLinkOpener;
import app.reseam.runtime.Export;

/** Opens Reddit share links: what FixShareLinksPatch.kt's hooks call, all in {@link ShareLinkOpener}. */
public final class ShareLinks {
    private ShareLinks() {}

    /** Called first by rif's in-app link opener: {@link ShareLinkOpener#open}. */
    @Export
    public static boolean open(String url, Context context) {
        return ShareLinkOpener.open(url, context);
    }

    /** Called by the activities that take links from other apps: {@link ShareLinkOpener#forward}. */
    @Export
    public static boolean forward(Activity activity) {
        return ShareLinkOpener.forward(activity);
    }

    /** Called by {@code RedditMailClickDummyActivity}: {@link ShareLinkOpener#resolve}. */
    @Export
    public static boolean resolve(Activity activity, String userAgent) {
        return ShareLinkOpener.resolve(activity, userAgent);
    }
}
