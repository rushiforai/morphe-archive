package app.hushmessenger.extension;

import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;

/**
 * Checks a URI another app hands back (a picked photo, a camera app's video, a choices document) before this app opens
 * it. This app opens those with its own access, so a file path or one of its own providers would let the other app
 * point it at this app's private files.
 */
final class OutsideContent {
    private OutsideContent() { }

    /**
     * Whether [uri] is a content URI served by another app's provider. False for a file or any other scheme, for one
     * that names no provider, and for one a provider of this package or this app's user id serves.
     */
    static boolean fromAnotherApp(Context context, Uri uri) {
        if (context == null || uri == null || !"content".equals(uri.getScheme())) return false;
        String authority = uri.getAuthority();
        if (authority == null) return false;
        // ContentResolver strips Android's userId@ prefix before resolving a provider.
        authority = authority.substring(authority.lastIndexOf('@') + 1);
        if (authority.isEmpty()) return false;
        ProviderInfo provider = context.getPackageManager().resolveContentProvider(authority, 0);
        return provider == null || !(context.getPackageName().equals(provider.packageName)
            || provider.applicationInfo != null && provider.applicationInfo.uid == android.os.Process.myUid());
    }
}
