package io.github.atharvsshete.patches.signal.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.atharvsshete.patches.signal.shared.Constants.COMPATIBILITY_SIGNAL

private const val FRAGMENT = "Lorg/thoughtcrime/securesms/conversation/v2/ConversationFragment;"
private const val CLICK_LISTENER = "Lorg/thoughtcrime/securesms/conversation/v2/ConversationFragment\$ConversationItemClickListener;"
private const val VIEW_MODEL = "Lorg/thoughtcrime/securesms/conversation/v2/ConversationViewModel;"
private const val ITEM = "Lorg/thoughtcrime/securesms/conversation/mutiselect/MultiselectPart;"
private const val MESSAGE_UTIL = "Lorg/thoughtcrime/securesms/util/MessageRecordUtil;"
private const val DEFAULT_EMOJI = "👍"
private val SINGLE_EMOJI = Regex("""(?=.*[\p{So}\u20E3‼⁉〰〽])\X""")

@Suppress("unused")
val doubleTapToLikePatch = patch(
    name = "Double-tap to like",
    description = "Reacts with your chosen emoji when you double-tap an eligible message. Defaults to 👍.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SIGNAL)

    val emoji = stringOption(
        key = "emoji",
        default = DEFAULT_EMOJI,
        title = "Double-tap emoji",
        description = "Enter one emoji to send when you double-tap a message.",
        required = true,
        validator = { value -> value != null && value.length <= 64 && SINGLE_EMOJI.matches(value) },
    )

    execute {
        val listener = mutableClassDefByOrNull(CLICK_LISTENER)
            ?: throw PatchException("Could not find Signal's conversation click listener.")
        val doubleTap = listener.methods.singleOrNull {
            it.name == "onItemDoubleClick" && it.parameterTypes == listOf(ITEM) && it.returnType == "V"
        } ?: throw PatchException("Could not find Signal's double-tap handler.")
        val implementation = doubleTap.implementation?.takeIf { it.registerCount in 4..16 }
            ?: throw PatchException("Signal's double-tap handler does not have the expected registers.")

        val fragment = classDefByOrNull(FRAGMENT)
            ?: throw PatchException("Could not find Signal's conversation screen.")
        val sendReaction = fragment.methods.singleOrNull {
            it.name.startsWith("\$r8\$lambda\$") &&
                it.parameterTypes == listOf(FRAGMENT, MESSAGE_RECORD, "Ljava/lang/String;") &&
                it.returnType == "Lkotlin/Unit;"
        } ?: throw PatchException("Could not find Signal's reaction callback.")

        val viewModel = mutableClassDefByOrNull(VIEW_MODEL)
            ?: throw PatchException("Could not find Signal's conversation model.")
        val canLike = viewModel.addSmaliMethod(
            name = "lumenCanLike",
            parameters = listOf(MESSAGE_RECORD, "Ljava/lang/String;"),
            returnType = "Z",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            registerCount = 5,
            instructions = """
                invoke-static {p1}, $MESSAGE_UTIL->isValidReactionTarget($MESSAGE_RECORD)Z
                move-result v0
                if-eqz v0, :skip

                invoke-virtual {p1}, $MESSAGE_RECORD->isInMemoryMessageRecord()Z
                move-result v0
                if-nez v0, :skip

                invoke-virtual {p0}, $VIEW_MODEL->getHasMessageRequestState()Z
                move-result v0
                if-nez v0, :skip

                invoke-virtual {p0}, $VIEW_MODEL->getRecipientSnapshot()$RECIPIENT
                move-result-object v0
                if-eqz v0, :skip
                invoke-virtual {v0}, $RECIPIENT->isBlocked()Z
                move-result v1
                if-nez v1, :skip
                invoke-virtual {v0}, $RECIPIENT->isGroup()Z
                move-result v1
                if-eqz v1, :check_existing
                invoke-virtual {v0}, $RECIPIENT->isActiveGroup()Z
                move-result v1
                if-eqz v1, :skip

                :check_existing
                invoke-direct {p0, p1}, $VIEW_MODEL->oldReactionRecord($MESSAGE_RECORD)$REACTION_RECORD
                move-result-object v0
                if-eqz v0, :like
                invoke-virtual {v0}, $REACTION_RECORD->getEmoji()Ljava/lang/String;
                move-result-object v0
                invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :skip

                :like
                const/4 v0, 0x1
                return v0

                :skip
                const/4 v0, 0x0
                return v0
            """
        )

        // Both of Signal's conversation row layouts report double taps through this listener.
        val outerField = "this\$0"
        val getViewModel = "access\$getViewModel"
        // Escape every UTF-16 code unit so the custom emoji is always a valid smali literal.
        val emojiLiteral = (emoji.value ?: DEFAULT_EMOJI).map { "\\u%04x".format(it.code) }.joinToString("")
        doubleTap.removeInstructions(0, implementation.instructions.size)
        doubleTap.addInstructions(
            0,
            """
            invoke-virtual {p1}, $ITEM->getMessageRecord()$MESSAGE_RECORD
            move-result-object v0

            iget-object v1, p0, $CLICK_LISTENER->$outerField:$FRAGMENT
            invoke-static {v1}, $FRAGMENT->$getViewModel($FRAGMENT)$VIEW_MODEL
            move-result-object v1
            const-string/jumbo p1, "$emojiLiteral"
            invoke-virtual {v1, v0, p1}, $canLike
            move-result v1
            if-eqz v1, :done

            iget-object v1, p0, $CLICK_LISTENER->$outerField:$FRAGMENT
            invoke-static {v1, v0, p1}, $sendReaction

            :done
            return-void
            """
        )
    }
}
