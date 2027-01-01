package app.ch4s3r.patches.beeper

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/ch4s3r/extension/beeper/MergeCompleter;"

private val mergedChatsQuotaStateFingerprint = fingerprint {
    strings(QUOTA_STATE_TO_STRING_MARKER)
}

private val booperApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/beeper/chat/booper/BooperApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val unlockMergedChatsPatch = bytecodePatch(
    name = "Unlock merged chats",
    description = "Removes the free-tier limit on how many chats can be merged, then completes each merge " +
        "locally: a background watcher promotes the pending room union Beeper leaves dormant while it waits " +
        "for a paid server confirmation, keeping Signal the active network, so the merged chat actually shows.",
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    extendWith("extensions/extension.mpe")

    execute {
        val quotaStateClass = mergedChatsQuotaStateFingerprint.match().classDef

        val quotaStateConstructor = quotaStateClass.directMethods.firstOrNull { method ->
            isMergedChatsQuotaStateConstructor(method.name, method.parameterTypes)
        } ?: throw PatchException(
            "MergedChatsQuotaState(maximum, used) constructor not found on ${quotaStateClass.type}",
        )

        quotaStateConstructor.addInstructions(0, FORCE_UNLIMITED_MAXIMUM_INSTRUCTION)

        booperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->startMergeWatcher(Landroid/content/Context;)V",
        )
    }
}
