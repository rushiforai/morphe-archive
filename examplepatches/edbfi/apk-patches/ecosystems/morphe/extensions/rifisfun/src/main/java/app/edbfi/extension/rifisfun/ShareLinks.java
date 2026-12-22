// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.app.Activity;
import android.content.Context;
import app.edbfi.runtime.rifisfun.links.ShareLinkOpener;

/** Opens Reddit share links: what FixSLinksPatch.kt's hooks call, all in {@link ShareLinkOpener}. */
public final class ShareLinks {
    private ShareLinks() {}

    /** Called first by the app's in-app link opener: {@link ShareLinkOpener#open}. */
    public static boolean open(String url, Context context) {
        return ShareLinkOpener.open(url, context);
    }

    /** Called by the activities that take links from other apps: {@link ShareLinkOpener#forward}. */
    public static boolean forward(Activity activity) {
        return ShareLinkOpener.forward(activity);
    }

    /** Called by {@code RedditMailClickDummyActivity}: {@link ShareLinkOpener#resolve}. */
    public static boolean resolve(Activity activity) {
        return ShareLinkOpener.resolve(activity, App.redditUserAgent());
    }
}
