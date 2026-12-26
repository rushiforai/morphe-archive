package com.caltcoder.snapchat;

import android.net.Uri;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Strips tracking parameters from shared Snapchat links (stories, spotlight, profiles).
 * (Morphe Request ID 1565 - 49 votes)
 */
public final class CleanLinks {
    private static final String TAG = "MorpheCleanLinks";

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "share_id",
            "locale",
            "sid",
            "invite_id",
            "sub_id",
            "sc_channel",
            "sc_referrer",
            "timestamp",
            "session_id",
            "utm_source",
            "utm_medium",
            "utm_campaign",
            "utm_term",
            "utm_content"
    ));

    private CleanLinks() {}

    /**
     * Sanitizes a given URL string by removing tracking query parameters.
     * Called by hooks intercepting clipboard copy, outgoing share intent, and link clicks.
     */
    public static String sanitizeUrl(String url) {
        if (!Features.isCleanLinksEnabled() || url == null || url.isEmpty()) {
            return url;
        }

        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null || (!host.contains("snapchat.com") && !host.contains("t.snapchat.com"))) {
                return url; // Only filter Snapchat links
            }

            Set<String> queryNames = uri.getQueryParameterNames();
            if (queryNames == null || queryNames.isEmpty()) {
                return url;
            }

            boolean modified = false;
            Uri.Builder builder = uri.buildUpon().clearQuery();

            for (String param : queryNames) {
                if (TRACKING_PARAMS.contains(param.toLowerCase())) {
                    modified = true;
                } else {
                    for (String value : uri.getQueryParameters(param)) {
                        builder.appendQueryParameter(param, value);
                    }
                }
            }

            if (modified) {
                String clean = builder.build().toString();
                Log.d(TAG, "Cleaned tracking URL: " + url + " -> " + clean);
                return clean;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to clean URL: " + url, e);
        }
        return url;
    }
}
