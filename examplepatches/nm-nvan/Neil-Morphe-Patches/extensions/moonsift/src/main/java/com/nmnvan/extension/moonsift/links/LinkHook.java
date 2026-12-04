package com.nmnvan.extension.moonsift.links;

import android.net.Uri;

import com.nmnvan.extension.moonsift.Utils;
import com.nmnvan.extension.moonsift.settings.Settings;

/**
 * Injection point: called with the Uri of every link the app opens outside itself, right before it is opened.
 */
@SuppressWarnings("unused")
public final class LinkHook {

    private LinkHook() {
    }

    public static Uri sanitize(Uri uri) {
        try {
            if (uri == null) return null;
            if (!Settings.Feature.CLEAN_LINKS.isEnabled(Utils.getContext())) return uri;
            String original = uri.toString();
            String cleaned = LinkSanitizer.sanitize(original);
            if (cleaned == null || cleaned.equals(original)) return uri;
            Utils.log("Cleaned link: " + original + " -> " + cleaned);
            return Uri.parse(cleaned);
        } catch (Throwable ex) {
            Utils.logException("Link cleaning failed", ex);
            return uri;
        }
    }
}
