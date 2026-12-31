package app.markgyoni.patches.beeper.mergesuggestion

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.returnEarlyIfEnabled
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string

/** Composable of the "Merge Chats" card in the chat info screen. */
private object MergeSuggestionCardFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_card_text"),
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_card_action"),
    ),
)

/** Composable of the "Merged Chats" suggestion below the messages of a chat. */
private object MergeSuggestionFooterFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_footer_title"),
        resourceLiteral(ResourceType.STRING, "chat_merge_suggestion_footer_caption"),
    ),
)

/** The data class of a suggestion. Its name is obfuscated, but its toString() is not. */
private object MergeSuggestionFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("ChatMergeSuggestion(id=")),
)

private const val SETTING_KEY = "hide_merge_suggestions"

@Suppress("unused")
val hideMergeSuggestionPatch = bytecodePatch(
    name = "Hide merge suggestions",
    description = "Hide the suggestions to merge chats.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.CHATS,
            key = SETTING_KEY,
            title = "Hide merge suggestions",
            summary = "Hide the suggestions to merge a chat with another one",
        )

        val suggestionType = MergeSuggestionFingerprint.match().originalClassDef.type

        // Content of the "Merge options" popup in a chat: popup(suggestion, ..., composer, changed).
        // Its text is in a nested lambda, so find it by the type of its first parameter.
        val popupFingerprint = Fingerprint(
            isStatic = true,
            returnType = "V",
            custom = { method, _ ->
                method.parameterTypes.firstOrNull()?.toString() == suggestionType &&
                    method.parameterTypes.last().toString() == "I"
            },
        )

        // Return before each composable starts its restart group, so it emits nothing.
        listOf(MergeSuggestionCardFingerprint, MergeSuggestionFooterFingerprint, popupFingerprint).forEach {
            it.method.returnEarlyIfEnabled(SETTING_KEY)
        }
    }
}
