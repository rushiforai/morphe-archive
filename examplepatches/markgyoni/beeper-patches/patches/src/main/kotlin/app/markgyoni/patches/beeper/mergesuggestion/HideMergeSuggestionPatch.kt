package app.markgyoni.patches.beeper.mergesuggestion

import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/** Composable of the card in a chat that suggests to merge it with another chat. */
private object MergeSuggestionCardFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_card_text"),
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_card_action"),
    ),
)

@Suppress("unused")
val hideMergeSuggestionPatch = bytecodePatch(
    name = "Hide merge suggestions",
    description = "Hides the card in chats that suggests to merge the chat with another one. " +
            "Chats can still be merged by hand.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    execute {
        // Return before the composable starts its restart group, so it emits nothing.
        MergeSuggestionCardFingerprint.method.addInstruction(0, "return-void")
    }
}
