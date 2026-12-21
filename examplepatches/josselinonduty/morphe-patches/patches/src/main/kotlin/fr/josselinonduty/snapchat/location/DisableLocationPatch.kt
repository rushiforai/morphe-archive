package fr.josselinonduty.snapchat.location

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.resourcePatch
import fr.josselinonduty.shared.disableComponents
import fr.josselinonduty.shared.prependIf
import fr.josselinonduty.shared.removeUsesPermissions
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.FEATURES
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.snapBytecodePatch

// Anchor (14.33.1.0: Lxu1;->a()Ljava/lang/String;): picks "fused"/"gps"/"network"
// from LocationManager.getAllProviders(). Both callers (last-known read and
// requestLocationUpdates) short-circuit to "no provider" on null, so returning
// null stops Java location reads and update registration without throwing.
object LocationProviderFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("fused", "gps", "network"),
    filters = listOf(
        methodCall(definingClass = "Landroid/location/LocationManager;", name = "getAllProviders"),
    ),
)

// The location permissions stay declared so the patch settings switch can give location back:
// while it is on, LocationPolicy revokes them at runtime. The Loda components are disabled here
// and only LocationPolicy re-enables them, when the switch is off.
private val disableLocationComponentsPatch = resourcePatch {
    compatibleWith(SNAPCHAT)
    execute {
        document("AndroidManifest.xml").use {
            it.removeUsesPermissions(setOf("android.permission.ACCESS_MEDIA_LOCATION"))
            it.disableComponents(
                setOf(
                    "com.snap.location.loda.bindings.LodaDaemonService",
                    "com.snap.location.loda.bindings.LodaMainAppMailboxService",
                    "com.snap.location.loda.bindings.GeofenceBroadcastReceiver",
                ),
            )
        }
    }
}

val disableLocationPatch = snapBytecodePatch(
    name = "Disable location",
    description = "Hides your location from Snapchat and, on Android 13+, revokes location permissions.",
) {
    dependsOn(disableLocationComponentsPatch, featureFlagPatch("location"))
    execute {
        LocationProviderFingerprint.method.prependIf(
            "$FEATURES->blockLocation()Z",
            "const/4 v0, 0x0\nreturn-object v0",
        )
    }
}
