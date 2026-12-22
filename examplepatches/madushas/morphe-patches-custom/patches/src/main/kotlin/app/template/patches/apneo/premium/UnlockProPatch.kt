package app.template.patches.apneo.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.APNEO_COMPATIBILITY

internal const val APNEO_WEB_BUNDLE = "assets/public/assets/index-bP8MXclI.js"
internal const val APNEO_SUBSCRIPTION_ANCHOR =
    "subscriptionState:e.subscriptionState||SubscriptionState.NotSubscribed,lockState:e.lockState,"
internal const val APNEO_SUBSCRIPTION_REPLACEMENT =
    "subscriptionState:SubscriptionState.Subscribed,lockState:LockState.Unlocked,"

/**
 * Rewrites the single `fromRemoteUserProfile` return literal that carries Apneo's
 * web-view subscription state. Fail closed on every other shape so a rebuilt web
 * bundle cannot be silently half-patched.
 */
internal fun applyApneoSubscriptionOverride(source: String): String {
    val matches = source.split(APNEO_SUBSCRIPTION_ANCHOR).size - 1
    if (matches != 1) {
        throw PatchException(
            "Unlock Apneo Pro: expected exactly one subscription-state anchor in " +
                "$APNEO_WEB_BUNDLE, found $matches",
        )
    }
    return source.replace(APNEO_SUBSCRIPTION_ANCHOR, APNEO_SUBSCRIPTION_REPLACEMENT)
}

/**
 * Client-side UI unlock for Apneo's bundled Capacitor web app.
 *
 * Apneo stores the server-provided subscription state in `profile.subscriptionState`
 * and checks `SubscriptionState.Subscribed` throughout the Vue UI. This patch forces
 * that state (and the companion profile lock) when the profile is hydrated from the
 * server or from the initial store state. It does not change the Apneo account or
 * receipt on the backend: server-validated subscription actions can still be refused.
 */
@Suppress("unused")
val apneoUnlockProPatch = rawResourcePatch(
    name = "Unlock Apneo Pro (client-side)",
    description = "Forces the bundled Apneo web UI's profile subscription state to " +
        "Subscribed and unlock state to Unlocked so locally gated Pro screens open. " +
        "Experimental and client-side only: the Apneo account and receipt remain " +
        "unsubscribed on the server, and server-checked actions may still be limited.",
    default = false,
) {
    compatibleWith(APNEO_COMPATIBILITY)

    execute {
        val bundle = get(APNEO_WEB_BUNDLE, true)
        if (!bundle.exists() || !bundle.isFile) {
            throw PatchException("Unlock Apneo Pro: web bundle not found at $APNEO_WEB_BUNDLE")
        }
        val original = bundle.readText()
        val patched = applyApneoSubscriptionOverride(original)
        bundle.writeText(patched)
    }
}
