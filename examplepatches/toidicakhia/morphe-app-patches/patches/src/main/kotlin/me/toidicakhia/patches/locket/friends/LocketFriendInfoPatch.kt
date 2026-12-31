package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object UserDeserializerFingerprint : Fingerprint(definingClass = "Lyc5;", name = "c",
    parameters = listOf("Lwz3;"), returnType = "Ljava/lang/Object;")

private object FirestoreProfileParserFingerprint : Fingerprint(definingClass = "Llz3;", name = "D",
    parameters = listOf("Ljava/lang/String;"), returnType = "Lmm0;")

private object CachedProfileParserFingerprint : Fingerprint(definingClass = "Lq5c;", name = "a",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"), returnType = "Lad5;")

private const val FRIEND_INFO =
    "Lme/toidicakhia/extension/locket/friends/LocketFriendInfo;"

internal val locketFriendObservationPatch = patch(
    description = "Records observed Locket user profiles for friend info and local archives.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        observeReturnedUsers(UserDeserializerFingerprint.matchSingle().method, "recordUser")
        observeReturnedUsers(FirestoreProfileParserFingerprint.matchSingle().method, "recordParsedUser")
        observeReturnedUsers(CachedProfileParserFingerprint.matchSingle().method, "recordUser")
    }
}

private fun observeReturnedUsers(method: MutableMethod, callback: String) {
    val returns = method.instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode == Opcode.RETURN_OBJECT) index to (instruction as OneRegisterInstruction).registerA
        else null
    }
    if (returns.isEmpty()) throw PatchException("Could not find return-object in ${method.definingClass}->${method.name}.")
    for ((index, register) in returns.asReversed()) {
        // Keep the original return location so branches targeting it also run the observer.
        method.replaceInstruction(index,
            "invoke-static/range {v$register .. v$register}, $FRIEND_INFO->$callback(Ljava/lang/Object;)V")
        method.addInstruction(index + 1, "return-object v$register")
    }
}

@Suppress("unused")
val locketFriendInfoPatch = patch(
    name = "Friend list username, UID & user info",
    description = "Shows each friend's username and UID on a second line in the friend list. Tap a friend to copy it, or long-press for full user info.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch, locketFriendRowPatch, locketFriendObservationPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markFriendRowInfoPatchApplied()V")
    }
}
