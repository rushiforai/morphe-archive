package app.ch4s3r.patches.beeper

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private val mergedChatsQuotaStateFingerprint = fingerprint {
    strings(QUOTA_STATE_TO_STRING_MARKER)
}

@Suppress("unused")
val unlockMergedChatsPatch = bytecodePatch(
    name = "Unlock merged chats",
    description = "Removes the free-tier limit on how many chats can be merged, so chat merging is unrestricted.",
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    execute {
        val quotaStateClass = mergedChatsQuotaStateFingerprint.match().classDef

        val quotaStateConstructor = quotaStateClass.directMethods.firstOrNull { method ->
            isMergedChatsQuotaStateConstructor(method.name, method.parameterTypes)
        } ?: throw PatchException(
            "MergedChatsQuotaState(maximum, used) constructor not found on ${quotaStateClass.type}",
        )

        quotaStateConstructor.addInstructions(0, FORCE_UNLIMITED_MAXIMUM_INSTRUCTION)
    }
}
