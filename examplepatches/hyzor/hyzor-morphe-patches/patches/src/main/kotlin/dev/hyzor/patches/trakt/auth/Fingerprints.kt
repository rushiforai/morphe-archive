/*
 * Original work for this bundle, added with the Trakt 3.28.0 port and re-resolved for 3.34.1.
 */

package dev.hyzor.patches.trakt.auth

import app.morphe.patcher.Fingerprint
import dev.hyzor.patches.trakt.shared.Constants.AUTH_TAB_CATEGORY
import dev.hyzor.patches.trakt.shared.Constants.AUTH_REDIRECT_FLAG

/**
 * `rt3.u(Object)` — the coroutine that builds the Trakt OAuth URL and launches the browser
 * (`hg9.u(Object)` in 3.32.0, `pa9.v(Object)` in 3.31.0, `jr8.v(Object)` in 3.28.0; the state
 * machine is only found by its string anchor).
 *
 * The method is an R8-obfuscated state machine, so it is matched by the unique
 * `mobile_https_auth_callback_enabled_2` Remote Config key it reads. When that flag is on it
 * uses `https://app.trakt.tv/callback/app/trakt`; when off it falls back to the retired
 * `trakt://auth` redirect that `auth.trakt.tv` now rejects. The `Object` return type keeps the
 * anchor on the state machine instead of a config-key constant table or an accessor.
 */
object HttpsAuthCallbackFingerprint : Fingerprint(
    // A suspend state machine's invokeSuspend always returns Object, so this keeps the string
    // anchor from matching a config-key constant table or a boolean accessor.
    returnType = "Ljava/lang/Object;",
    strings = listOf(AUTH_REDIRECT_FLAG),
)

/**
 * The same auth coroutine, anchored on the `androidx.browser.auth.category.AuthTab` query it
 * makes for the resolved browser package.
 *
 * AuthTab hands the OAuth result straight back to the app, but only after Chrome verifies the
 * app's signing certificate against `https://app.trakt.tv/.well-known/assetlinks.json`. A
 * Morphe-signed build cannot match Trakt's certificate, so this path always dead-ends. The
 * patch makes the `IntentFilter.hasCategory` query answer `false`, which sends the auth flow
 * down its regular Custom Tab branch; Chrome then delivers the HTTPS callback through the
 * app-link filter that `MainActivity` already declares.
 *
 * Through 3.32.0 the query lived in a separate helper (`Ls2j;->b()` in 3.28.0, `Lnak;->e()` in
 * 3.31.0, `Lmrk;->g()` in 3.32.0); 3.34.1 inlines it into the auth coroutine, so the literal
 * plus the `Object` state-machine shape is the whole anchor.
 */
object AuthTabSupportFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(AUTH_TAB_CATEGORY),
)
