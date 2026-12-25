package dev.hyzor.patches.nytgames.subscription

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.nytgames.shared.Constants.NYT_GAMES
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

/**
 * NYT Games does not verify the subscription receipt in the games code. It reads the subauth
 * library's local user state, and the one bit that drives every subscription decision is
 * `SubauthEntitlementClientImpl.P()` (`isSubscribedForGames`), which returns
 * `NYTUserState.f` = `UserData.hasActiveEntitlement(Games)`.
 *
 * Everything downstream reads that value:
 *
 *   `AppEntitlementsImpl.e()` -> `SubauthRxJavaClientImpl.i()` ->
 *        `GamesSubauth2PurchaseClientImpl.d()` -> `P()`; that flag feeds
 *        `UserEntitlements.statusFlow` -> `EntitlementStatus`
 *        -> `GameAvailabilityCalculator` (puzzles, archives), bonus puzzle paywall, home banners
 *   `AppEntitlementsImpl.e()` -> `GamesHybridUserConfig.isSubscribed` -> the hybrid WebView games
 *   `GamesSubauth2PurchaseClientImpl.d()`, `SubauthClientImpl.P()` -> ads targeting, analytics
 *
 * `NYTUserState.e` (signed in) and `NYTUserState.g` (linked) are deliberately left alone. Forcing
 * them changes `NYTUserImpl.d()` to `REGISTERED_SUBSCRIBED_LINKED`, which makes the app try to
 * load a profile without a real session and is what breaks the Me page ("Oops, something went
 * wrong") in the reference patch.
 *
 * This is the same hook as rushiranpise/morphe-patches' 6.33.0 patch. Its `r()` no longer exists
 * in 6.48.0: the delegate chain was flattened and the equivalent isSubscribed bit is `P()`.
 * 6.50.0 keeps that bit as `P()` (the neighbouring getters were renamed `E()`/`K()` ->
 * `D()`/`J()`), so the hook is unchanged. 6.51.0 kept every letter, 6.52.0 flattened `P()` to a
 * direct field read and 6.53.0 restored the delegate chain; the hook and the patch are unchanged.
 */
@Suppress("unused")
val unlockSubscriptionPatch = patch(
    name = "Unlock Subscription",
    description = "Reports the account as an active Games subscriber, unlocking subscriber-only archives and bonus puzzles. " +
        "Client side only; the backend may still refuse some content.",
    default = true,
) {
    compatibleWith(NYT_GAMES)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        IsSubscribedFingerprint.method.returnEarly(true)
    }
}
