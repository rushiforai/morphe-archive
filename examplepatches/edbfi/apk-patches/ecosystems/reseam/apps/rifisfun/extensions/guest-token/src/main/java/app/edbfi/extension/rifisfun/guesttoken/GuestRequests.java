// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun.guesttoken;

import android.net.Uri;
import app.edbfi.behaviour.reddit.api.AppToken;
import app.reseam.runtime.Export;

/** rif's check of which requests take the app-only token when no account is logged in. */
public final class GuestRequests {
    private GuestRequests() {}

    @Export
    public static boolean usesAppToken(Uri uri) {
        return uri != null && AppToken.usesAppToken(uri.getScheme(), uri.getHost(), uri.getPath());
    }
}
