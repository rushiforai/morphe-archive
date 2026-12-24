package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Airship's in-app module (in-app messages and automations) gets its content
// by subscribing to the "in_app_messages" remote-data feed, in one coroutine:
// RemoteData.payloadFlow("in_app_messages"). Airship is obfuscated, so the
// coroutine is found by that literal: an invokeSuspend in a Function2 lambda.
// Pointing it at a feed name that does not exist leaves the module with no
// message to show. Push uses Airship's device API and is not affected.
private const val FEED = "in_app_messages"

internal object AirshipInAppFeedFingerprint : Fingerprint(
    name = "invokeSuspend",
    strings = listOf(FEED),
    custom = { _, classDef -> classDef.interfaces.contains("Lkotlin/jvm/functions/Function2;") },
)

// Newer Airship builds (WSJ 15.14.0) keep the feed name in a static list,
// built in the remote-data access class's static constructor, and pass that
// list to RemoteData.payloadFlow. Renaming the literal there works the same.
internal object AirshipInAppFeedListFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(FEED),
    custom = { method, _ -> method.feedIndex() >= 0 },
)

// Older Airship builds (The Washington Post 7.18.1) process the feed in a
// plain method instead: the remote-data observer that schedules each in-app
// campaign and returns whether anything changed. Returning FALSE, its own
// answer for "nothing new", schedules nothing.
internal object AirshipInAppRemoteDataFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    strings = listOf("com.urbanairship.iaa.REMOTE_DATA_INFO", "frequency_constraints"),
)

private fun Method.feedIndex() = implementation?.instructions?.indexOfFirst {
    it.opcode == Opcode.CONST_STRING &&
        ((it as ReferenceInstruction).reference as StringReference).string == FEED
} ?: -1

internal fun BytecodePatchContext.disableAirshipInAppMessages() {
    var feed = AirshipInAppFeedFingerprint.methodOrNull
    if (feed == null) {
        val observer = AirshipInAppRemoteDataFingerprint.methodOrNull
        if (observer != null) {
            observer.returnEarly(
                "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0",
            )
            return
        }
        feed = AirshipInAppFeedListFingerprint.method
    }
    feed.apply {
        val index = feedIndex()
        // Another selected patch already renamed the feed.
        if (index < 0) return
        val register = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
        replaceInstruction(index, "const-string v$register, \"${FEED}_disabled\"")
    }
}

// Airship's in-app module keeps its package names. CNBC 8.8.2 bundles Airship
// for push only, with neither package.
private val AIRSHIP_IN_APP_PACKAGES = listOf("Lcom/urbanairship/iam/", "Lcom/urbanairship/automation/")

/**
 * [disableAirshipInAppMessages] for an app that may not bundle Airship's
 * in-app module. Returns false when it does not, and throws when the module is
 * there but its feed was not found.
 */
internal fun BytecodePatchContext.hideAirshipInAppMessages(): Boolean {
    var found = false
    classDefForEach { classDef ->
        if (!found && AIRSHIP_IN_APP_PACKAGES.any { classDef.type.startsWith(it) }) found = true
    }
    if (!found) return false
    try {
        disableAirshipInAppMessages()
    } catch (e: PatchException) {
        throw PatchException("Airship's in-app message feed was not found; this Airship version is not supported.")
    }
    return true
}
