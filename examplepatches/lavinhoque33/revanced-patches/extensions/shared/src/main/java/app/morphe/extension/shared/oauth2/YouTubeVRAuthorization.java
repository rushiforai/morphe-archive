/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 *
 * Chooses the source of the 'Android VR' token. Part of 'Sign in to Google apps', ported from Morphe:
 * https://github.com/MorpheApp/morphe-patches/pull/6189
 */

package app.morphe.extension.shared.oauth2;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.oauth2.microg.YouTubeVRAccountTokenProvider;
import app.morphe.extension.shared.oauth2.requests.OAuth2Requester;
import app.morphe.extension.shared.patches.GmsCoreSupport;
import app.morphe.extension.shared.utils.Logger;

/**
 * Where the 'Android VR' client gets its access token: from GmsCore with 'Sign in to Google apps',
 * or from the device code sign in of {@link OAuth2Requester}.
 */
public final class YouTubeVRAuthorization {

    private YouTubeVRAuthorization() {
    }

    /**
     * Blocking call, and must be made off the main thread.
     * No token or account name is logged.
     *
     * @param showErrorToast If a connection error of the device code sign in is shown.
     * @return The authorization header value. Null or empty if the user is not signed in.
     */
    @Nullable
    public static String get(boolean showErrorToast) {
        if (GmsCoreSupport.isRemoteAuthEnabled()) {
            String authorization = YouTubeVRAccountTokenProvider.getAuthorization();
            Logger.printDebug(() -> "Android VR authorization from GmsCore: "
                    + (authorization != null ? "available" : "not available"));
            return authorization;
        }

        String authorization = OAuth2Requester.getAndUpdateAccessTokenIfNeeded(showErrorToast);
        Logger.printDebug(() -> "Android VR authorization from device code sign in: "
                + (authorization != null && !authorization.isEmpty() ? "available" : "not available"));
        return authorization;
    }
}
