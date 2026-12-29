package app.x70ny0.patches.noticiasaominuto

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.returnNull

private const val AD_ID_PROVIDER = "Lcom/noticiasaominuto/ads/AdvertisingIdProvider;"
// v6/c is the obfuscated coroutine continuation, pinned to 2.0.7.
private const val CONTINUATION = "Lv6/c;"
private const val OBJECT = "Ljava/lang/Object;"

// OneSignal is left running on purpose because it is this app's push channel. Disabling it is
// the only way to stop its baseline push registration, so that telemetry is the accepted cost
// of keeping notifications. The app grants no location permission, so OneSignal collects no
// location. This patch removes what is independent of push: the app reads the Google
// advertising ID into a preference and AdvertisingIdHeaderInjector injects it as an
// ob-user-id header on every API request. returnNull on AdvertisingIdProvider.a (the update
// coroutine) leaves that preference unset, so the injector finds nothing to add. The
// install-referrer binding used for attribution is removed too.
private val trackingManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    ),
)

@Suppress("unused")
val removeTrackingPatch = patch(
    name = "Remove tracking",
    description = "Starves the advertising-ID header that is otherwise added to every API " +
        "request and removes the install-referrer binding used for attribution. OneSignal " +
        "stays for push notifications and still registers the device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTICIASAOMINUTO)

    dependsOn(trackingManifestPatch)

    execute {
        // Advertising ID: The update coroutine returns without writing the preference, so
        // AdvertisingIdHeaderInjector reads null and adds no ob-user-id header.
        returnNull(AD_ID_PROVIDER, "a", OBJECT, CONTINUATION)
    }
}
