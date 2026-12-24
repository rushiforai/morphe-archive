/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.linkedin;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;

/**
 * LinkedIn saves the business card through the Play services Wallet API, which GmsCore does not implement. Google
 * takes the same signed pass as a link, which needs no API client.
 */
@SuppressWarnings("unused")
public final class GoogleWallet {
    private GoogleWallet() {
    }

    /**
     * Opens Google's page for saving a pass: the one in Play services, or the website on a phone without it.
     *
     * @param activity the activity on screen
     * @param jwt the signed pass from LinkedIn's server
     * @return whether the page opened; LinkedIn goes on with its own way otherwise
     */
    public static boolean save(Activity activity, String jwt) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://pay.google.com/gp/v/save/" + jwt));
            try {
                activity.startActivity(intent.setPackage("com.google.android.gms"));
            } catch (ActivityNotFoundException noPlayServices) {
                activity.startActivity(intent.setPackage(null));
            }
            Settings.debugLog("google wallet: opened a pass of " + jwt.length() + " characters");
            return true;
        } catch (Throwable t) {
            Diagnostics.error("google wallet failed", t);
            return false;
        }
    }
}
