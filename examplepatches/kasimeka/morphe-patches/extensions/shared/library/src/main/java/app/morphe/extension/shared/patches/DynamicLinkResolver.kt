package app.morphe.extension.shared.patches

import android.content.Intent
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.requests.DynamicLinkRedirectResolver

/**
 * Resolves `photos.app.goo.gl` shared album and media links directly when GmsCore has no working
 * Firebase Dynamic Links service.
 */
object DynamicLinkResolver {
    private const val EXTRA_DYNAMIC_LINK_DATA = "com.google.firebase.dynamiclinks.DYNAMIC_LINK_DATA"

    /**
     * Called from FirebaseDeepLinkProviderTask on a background executor. Returns the resolved
     * `photos.google.com` link, or null to fall through to the stock GmsCore path.
     */
    @JvmStatic
    fun resolve(intent: Intent?): Uri? {
        if (intent == null || intent.hasExtra(EXTRA_DYNAMIC_LINK_DATA)) return null
        val link = intent.data?.toString() ?: return null
        return runCatching { DynamicLinkRedirectResolver.resolve(link) }
            .onFailure { Logger.printException({ "DynamicLinkResolver fallback failed" }, it) }
            .getOrNull()
            ?.let {
                Logger.printInfo { "Resolved photos.app.goo.gl dynamic link via HTTPS redirects" }
                Uri.parse(it)
            }
    }
}
