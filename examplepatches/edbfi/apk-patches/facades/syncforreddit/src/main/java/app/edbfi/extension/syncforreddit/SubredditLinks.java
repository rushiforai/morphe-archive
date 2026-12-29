// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.behaviour.reddit.links.NamedLinks;
import app.reseam.runtime.Export;

/** Links to subreddits, users and multireddits with a query or fragment, over http, or on another of Reddit's addresses. */
public final class SubredditLinks {
    private SubredditLinks() {}

    /** Called first by Sync's checks for these links and by what reads the names in them: {@link NamedLinks#plain}. */
    @Export
    public static String plain(String link) {
        return NamedLinks.plain(link);
    }
}
