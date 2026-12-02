package app.morphe.patches.google.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.AccessFlags

private const val PUNT_TYPE_SHOW_THREAD_WITH_PUNT = 1
private const val PUNT_TYPE_DISABLED_INPUT_PLATE = 4

/**
 * Keeps the input field and hides the "Update required for this conversation" punt card
 * by remapping server punt types 1 and 4 to UNKNOWN (0) in the proto enum's forNumber(int).
 * Adapted from Johannes7k75/gemini-work-profile-patches (GPLv3).
 */
val unlockUpdateRequiredChatsPatch = bytecodePatch(
    name = "Unlock Update-Required Chats",
    description = "Keeps the input field enabled and hides the 'Update required for this conversation' card in cloned Gemini.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")

    execute {
        val profile = VersionHookRegistry.requireProfile(packageMetadata)
        val spec = profile.hooks[HookId.UNLOCK_UPDATE_REQUIRED_CHATS] ?: run {
            println("[UnlockUpdateRequiredChats] Not configured for ${profile.versionName}; skipping")
            return@execute
        }
        val clazz = getAllClassesWithString(spec.anchorStrings[0]).single()
        check(clazz.type == spec.className) { "Unexpected PuntType enum class: ${clazz.type}" }
        val method = mutableClassDefBy(clazz).methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && spec.matches(it)
        }
        val impl = checkNotNull(method.implementation) { "Punt type lookup has no code" }
        check(impl.registerCount >= 2) { "Punt type lookup needs at least 2 registers (v0 + p0)" }

        method.addInstructionsWithLabels(
            0,
            """
                const/4 v0, 0x$PUNT_TYPE_SHOW_THREAD_WITH_PUNT
                if-eq p0, v0, :unknown
                const/4 v0, 0x$PUNT_TYPE_DISABLED_INPUT_PLATE
                if-ne p0, v0, :original
                :unknown
                const/4 p0, 0x0
            """,
            ExternalLabel("original", method.getInstruction(0))
        )
        VersionHookRegistry.logHook(
            HookId.UNLOCK_UPDATE_REQUIRED_CHATS,
            "Bytecode",
            "SUCCESS",
            "Remapped punt types 1 and 4 to 0 in ${clazz.type}->${method.name}(I)${clazz.type}"
        )
    }
}
