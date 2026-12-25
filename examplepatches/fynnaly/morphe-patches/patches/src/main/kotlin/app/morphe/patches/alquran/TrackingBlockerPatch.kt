package app.morphe.patches.alquran

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.alquran.Constants.COMPATIBILITY_ALQURAN

/**
 * Block analytics tracking in Al-Quran Indonesia (com.andi.alquran.id 3.1.76).
 *
 * Verified in the genuine 3.1.76 (376) base.apk DEX: the app ships
 * Firebase Analytics (com.google.firebase.analytics.FirebaseAnalytics)
 * with its public API unobfuscated. Returning early from the event,
 * screen, user-id and user-property entry points stops analytics data
 * from being recorded or sent, without touching app functionality.
 */

private object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
)

private object FirebaseSetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    )
)

private object FirebaseSetUserIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setUserId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

private object FirebaseSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setUserProperty",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

val alquranTrackingBlockerPatch = bytecodePatch(
    name = "Block analytics tracking",
    description = "Blocks Firebase Analytics event, screen, user-id and " +
        "user-property reporting in Al-Quran Indonesia."
) {
    compatibleWith(COMPATIBILITY_ALQURAN)

    execute {
        FirebaseLogEventFingerprint.method.addInstructions(0, "return-void")
        FirebaseSetCurrentScreenFingerprint.method.addInstructions(0, "return-void")
        FirebaseSetUserIdFingerprint.method.addInstructions(0, "return-void")
        FirebaseSetUserPropertyFingerprint.method.addInstructions(0, "return-void")
    }
}
