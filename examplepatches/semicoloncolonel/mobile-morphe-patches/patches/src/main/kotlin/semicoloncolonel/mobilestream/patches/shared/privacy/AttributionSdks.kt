/*
 * The Adjust block, returning early from Adjust's start methods so the SDK
 * never starts, comes from ajstrick81's Tubi Android TV patch (GPL-3.0):
 * https://github.com/ajstrick81/morphe-androidtv-patches/tree/main/patches/src/main/kotlin/ajstrick81/morphe/patches/tubi/privacy
 * ALL CREDIT FOR THE ORIGINAL DESIGN GOES TO ajstrick81.
 */

package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags

// Install-attribution SDKs report installs, sessions, and in-app events to ad
// networks. Stopping them does not affect sign-in or playback. Branch is left
// out on purpose: apps use it to open shared links.
//
// Each block function returns false when the app does not bundle the SDK,
// true when it was blocked, and throws when the SDK is there but its start
// method was not found.

private const val ADJUST = "Lcom/adjust/sdk/Adjust;"
private val ADJUST_METHODS = setOf(
    "onCreate", "initSdk", "onResume", "onPause", "trackEvent", "trackAdRevenue",
    "trackPlayStoreSubscription", "trackThirdPartySharing", "trackMeasurementConsent",
)

private const val KOCHAVA = "Lcom/kochava/tracker/Tracker;"
private const val KOCHAVA_MEASUREMENT = "Lcom/kochava/measurement/base/Measurement;"
private const val KOCHAVA_LEGACY = "Lcom/kochava/base/Tracker;"

/** Returns early from each void method of [type] that [match] picks. The number changed. */
private fun BytecodePatchContext.returnEarlyFromVoids(
    type: String,
    match: (name: String, params: List<String>, static: Boolean) -> Boolean,
): Int {
    val classDef = mutableClassDefByOrNull(type) ?: return 0
    var changed = 0
    classDef.methods.forEach { method ->
        if (method.returnType != "V" || method.implementation == null) return@forEach
        val static = AccessFlags.STATIC.isSet(method.accessFlags)
        if (!match(method.name, method.parameterTypes.map { it.toString() }, static)) return@forEach
        method.addInstructions(0, "return-void")
        changed++
    }
    return changed
}

internal fun BytecodePatchContext.blockAppsFlyer(): Boolean {
    if (AppsFlyerStartFingerprint.methodOrNull == null) return false
    killAppsFlyer()
    return true
}

internal fun BytecodePatchContext.blockAdjust(): Boolean {
    if (classDefByOrNull(ADJUST) == null) return false
    // Adjust's entry points are public static methods. Deep-link methods
    // (processDeeplink, appWillOpenUrl) are not in the list, so links work.
    val changed = returnEarlyFromVoids(ADJUST) { name, _, static -> static && name in ADJUST_METHODS }
    if (changed == 0) throw PatchException("Adjust's start methods were not found; this Adjust version is not supported.")
    return true
}

internal fun BytecodePatchContext.blockKochava(): Boolean {
    if (listOf(KOCHAVA, KOCHAVA_MEASUREMENT, KOCHAVA_LEGACY).all { classDefByOrNull(it) == null }) return false
    // Kochava Tracker 4 and later start with Tracker.startWithAppGuid(Context,
    // String), which R8 can rename (MGM+ 243.0 calls it a). Its signature is
    // the only (Context, String) void instance method on Tracker. Kochava's
    // newer Measurement SDK 7 (Paramount+ 17.5.0) starts the same way on
    // Measurement. Older SDKs start with the static Tracker.configure.
    val start: (String, List<String>, Boolean) -> Boolean = { _, params, static ->
        !static && params == listOf("Landroid/content/Context;", "Ljava/lang/String;")
    }
    val changed = returnEarlyFromVoids(KOCHAVA, start) + returnEarlyFromVoids(KOCHAVA_MEASUREMENT, start) +
        returnEarlyFromVoids(KOCHAVA_LEGACY) { name, _, static -> static && name == "configure" }
    if (changed == 0) throw PatchException("Kochava's start method was not found; this Kochava version is not supported.")
    return true
}

/**
 * Stops every attribution SDK the app bundles, for an app's Block analytics &
 * tracking (blockTrackers() calls it). An SDK whose start method was not found
 * is skipped instead of failing the patch, since the host blocklist still
 * keeps it from sending.
 */
internal fun BytecodePatchContext.blockAttributionSdks() {
    listOf(
        { blockAppsFlyer() },
        { blockAdjust() },
        { blockKochava() },
    ).forEach { block ->
        try {
            block()
        } catch (_: PatchException) {
        }
    }
}
