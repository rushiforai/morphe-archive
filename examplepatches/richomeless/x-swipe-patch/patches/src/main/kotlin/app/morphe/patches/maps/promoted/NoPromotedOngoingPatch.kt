package app.morphe.patches.maps.promoted

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private val COMPATIBILITY_MAPS = Compatibility(
    name = "Google Maps",
    packageName = "com.google.android.apps.maps",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(version = "26.44.06.1006895251")
    )
)

/**
 * Finds the method that writes the "android.requestPromotedOngoing" extra
 * (androidx NotificationCompat.Builder.setRequestPromotedOngoing).
 * Matched by the string, so it survives obfuscation. No returnType is set
 * on purpose: builder setters return the builder, not void.
 */
internal object RequestPromotedOngoingFingerprint : Fingerprint(
    strings = listOf("android.requestPromotedOngoing")
)

/* Disabled 2026-12-21: bundle is X-only now; Maps patch will move to its own repo. Kept for revival.
@Suppress("unused")
val noPromotedOngoingPatch = bytecodePatch(
    name = "Maps: no Live Update request",
    description = "Stops Google Maps from requesting a promoted (Live Update) " +
        "notification, so the navigation notification is posted as a normal ongoing one.",
    default = false
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        val method = RequestPromotedOngoingFingerprint.method

        // Return before the extra is written. Keep the builder-chaining contract.
        val earlyReturn = when {
            method.returnType == "V" -> "return-void"
            method.returnType.startsWith("L") -> "return-object p0" // p0 = this (the builder)
            else -> throw IllegalStateException(
                "Unexpected return type ${method.returnType} for requestPromotedOngoing setter"
            )
        }

        method.addInstructions(0, earlyReturn)
    }
}
*/
