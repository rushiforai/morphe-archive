package app.deadcrossing.patches.compat

import app.deadcrossing.patches.mono.ActivityOnCreateFingerprint
import app.deadcrossing.patches.mono.GetAndSpendYoumiPointsFingerprint
import app.deadcrossing.patches.mono.ShowYoumiFingerprint
import app.deadcrossing.patches.shared.Constants.COMPATIBILITY
import app.deadcrossing.patches.shared.Constants.ORIGINAL_APK
import app.deadcrossing.patches.shared.blankConstStrings
import app.adebisi.patches.shared.removeActivities
import app.adebisi.patches.shared.removeMetaData
import app.adebisi.patches.shared.removeSdkPrefixes
import app.adebisi.patches.shared.removeStaticInvokes
import app.adebisi.patches.shared.replaceBodyWithStub
import app.adebisi.patches.shared.requireFeelingtouchSigner
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch

internal const val YOUMI_PREFIX = "Lnet/youmi/"
internal const val YOUMI_CLASSES = 153
internal const val YOUMI_ACTIVITY = "net.youmi.android.appoffers.YoumiOffersActivity"

internal val YOUMI_META_KEYS = listOf(
    "YOUMI_APP_ID",
    "YOUMI_PASSWORD",
)

private const val YOUMI_OFFERS_MANAGER = "Lnet/youmi/android/appoffers/YoumiOffersManager;"

/**
 * Youmi is not a player toggle: every visible Dead Crossing patch depends on this,
 * so the classes are gone whichever patch is selected. `onCreate` still names
 * `YoumiOffersManager.init` until that invoke is dropped; `showYoumi` and
 * `getAndSpendYoumiPoints` return without leftover type refs. The offer activity
 * and YOUMI_* meta-data are dropped from the manifest.
 */
internal val emptyYoumiSdksPatch = patch {
    compatibleWith(COMPATIBILITY)

    execute {
        requireFeelingtouchSigner(ORIGINAL_APK)
        ShowYoumiFingerprint.method.replaceBodyWithStub()
        GetAndSpendYoumiPointsFingerprint.method.replaceBodyWithStub()
        skipYoumiInit()
        emptyYoumiSdks()
        val missingYoumiKeys = blankConstStrings(ActivityOnCreateFingerprint.method, YOUMI_META_KEYS)
        if (missingYoumiKeys.isNotEmpty()) {
            throw PatchException("onCreate missing Youmi const-string $missingYoumiKeys")
        }
        document("AndroidManifest.xml").use { document ->
            removeActivities(document, listOf(YOUMI_ACTIVITY))
            removeMetaData(document, YOUMI_META_KEYS)
        }
    }
}

internal fun emptyYoumiSdks() {
    removeSdkPrefixes(listOf(YOUMI_PREFIX to YOUMI_CLASSES))
}

private fun skipYoumiInit() {
    val wanted = setOf(YOUMI_OFFERS_MANAGER to "init")
    val found = ActivityOnCreateFingerprint.method.removeStaticInvokes(wanted)
    if (found != wanted) {
        throw PatchException("Youmi init: expected $wanted, found $found")
    }
}
