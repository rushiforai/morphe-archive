/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.lemonde;

import java.util.List;
import java.util.Map;

/**
 * The home page and the sections of the app are lists of elements sent by Le Monde's server, each
 * with a "type" list such as ["google_ad"] or ["sponsored_content", "h2_default"] (the first type
 * the app knows is used). The patch passes every element through {@link #removeAd} while it is
 * parsed; the app skips a null element, as it does for a type it does not know.
 */
@SuppressWarnings("unused")
public final class FeedFilter {
    /** Element types of ads, sponsored links and sponsored articles ("Publicité"). */
    private static final String[] AD_TYPES = {
            "google_ad",
            "outbrain",
            "teads",
            "sponsored_content",
    };

    private FeedFilter() {
    }

    /** Returns null for an ad element, the element itself otherwise (null included). */
    public static Map<?, ?> removeAd(Map<?, ?> element) {
        return isAd(element) ? null : element;
    }

    private static boolean isAd(Map<?, ?> element) {
        if (element == null) return false;
        Object types = element.get("type");
        if (!(types instanceof List)) return false;
        for (Object type : (List<?>) types) {
            for (String adType : AD_TYPES) {
                if (adType.equals(type)) return true;
            }
        }
        return false;
    }
}
