package app.morphe.extension.shared.patches;

import android.content.Intent;
import android.net.Uri;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.DynamicLinkRedirectResolver;

/**
 * Resolves {@code photos.app.goo.gl} shared album/media links directly when MicroG / GmsCore
 * lacks a working Firebase Dynamic Links service binding.
 */
@SuppressWarnings("unused")
public final class DynamicLinkResolver {
    private static final String EXTRA_DYNAMIC_LINK_DATA =
            "com.google.firebase.dynamiclinks.DYNAMIC_LINK_DATA";

    private DynamicLinkResolver() {}

    /**
     * Called from {@code FirebaseDeepLinkProviderTask.a(Context)} on a background executor.
     *
     * @return resolved {@code photos.google.com} {@link Uri}, or {@code null} to fall through
     *         to the stock GMS Firebase Dynamic Links path.
     */
    public static Uri resolve(Intent intent) {
        if (intent == null || intent.hasExtra(EXTRA_DYNAMIC_LINK_DATA)) {
            return null;
        }
        Uri data = intent.getData();
        if (data == null) {
            return null;
        }
        try {
            String resolved = DynamicLinkRedirectResolver.resolve(data.toString());
            if (resolved != null) {
                Logger.printInfo(() -> "Resolved photos.app.goo.gl dynamic link via HTTPS redirect fallback");
                return Uri.parse(resolved);
            }
        } catch (Throwable t) {
            Logger.printException(() -> "DynamicLinkResolver fallback failed", t);
        }
        return null;
    }
}
