/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE and NOTICE).
 */

package app.morphe.extension.redditisfun;

import android.content.UriMatcher;
import android.net.Uri;

/**
 * Rewrites runtime content:// URIs, UriMatcher registrations, and provider authorities
 * when the app is installed side-by-side under a renamed package name.
 */
public final class PackageRenameHelper {
    public static String ORIGINAL_PACKAGE = "com.andrewshu.android.reddit";
    public static String TARGET_PACKAGE = "com.andrewshu.android.reddit";

    private PackageRenameHelper() {}

    public static String rewriteAuthority(String authority) {
        if (authority != null && !ORIGINAL_PACKAGE.equals(TARGET_PACKAGE)) {
            String oldPrefix = ORIGINAL_PACKAGE + ".";
            if (authority.startsWith(oldPrefix)) {
                return TARGET_PACKAGE + "." + authority.substring(oldPrefix.length());
            }
        }
        return authority;
    }

    public static Uri parseUri(String uriString) {
        if (uriString != null && !ORIGINAL_PACKAGE.equals(TARGET_PACKAGE)) {
            String oldPrefix = "content://" + ORIGINAL_PACKAGE + ".";
            if (uriString.startsWith(oldPrefix)) {
                uriString = "content://" + TARGET_PACKAGE + "." + uriString.substring(oldPrefix.length());
            }
        }
        return Uri.parse(uriString);
    }

    public static Uri.Builder authority(Uri.Builder builder, String authority) {
        return builder.authority(rewriteAuthority(authority));
    }

    public static void addURI(UriMatcher matcher, String authority, String path, int code) {
        matcher.addURI(rewriteAuthority(authority), path, code);
    }
}
