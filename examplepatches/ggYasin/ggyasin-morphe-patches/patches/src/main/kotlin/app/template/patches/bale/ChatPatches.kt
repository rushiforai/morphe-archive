package app.template.patches.bale

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.bale.shared.COMPATIBILITY_BALE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val baleKeepDeletedMessagesPatch = bytecodePatch(
    name = "Keep deleted messages",
    description = "Ignores deletions made by others, so messages already on this phone stay, " +
        "with a \"Deleted\" line added to their text or caption. Your own deletions still work. " +
        "Deletions made from your other devices are kept too.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch, baleExtensionPatch)

    execute {
        IncomingDeleteFingerprint.method.apply {
            // The parsed update is handed to the extension instead of being returned.
            val returns = instructions.withIndex().filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
            check(returns.size == 2) { "Expected two returns in the delete parser, found ${returns.size}" }
            val (index, instruction) = returns.first()
            val register = (instruction as OneRegisterInstruction).registerA
            addInstructions(
                index,
                """
                invoke-static/range {v$register .. v$register}, $BALE_EXTENSION/BaleMessages;->onRemoteDelete(Lir/nasim/hap;)V
                const/4 v$register, 0x0
                """,
            )
        }
    }
}

@Suppress("unused")
val baleKeepEditHistoryPatch = bytecodePatch(
    name = "Keep edit history",
    description = "When someone else edits a message, keeps the previous text below the new one.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch, baleExtensionPatch)

    execute {
        IncomingEditFingerprint.method.apply {
            val constructors = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lir/nasim/gap;" && reference.name == "<init>"
            }
            check(constructors.size == 1) { "Expected one edit update constructor, found ${constructors.size}" }
            val returnIndex = constructors.single().index + 1
            val returned = getInstruction(returnIndex)
            check(returned.opcode == Opcode.RETURN_OBJECT) { "Edit update is not returned right after it is built" }
            val register = (returned as OneRegisterInstruction).registerA
            addInstructions(
                returnIndex,
                """
                invoke-static/range {v$register .. v$register}, $BALE_EXTENSION/BaleMessages;->onRemoteEdit(Lir/nasim/gap;)Lir/nasim/gap;
                move-result-object v$register
                """,
            )
        }
    }
}

@Suppress("unused")
val baleUnlockProtectedContentPatch = bytecodePatch(
    name = "Allow copy, forward and save in protected chats",
    description = "Removes the app's content protection limits in restricted groups and channels. " +
        "The server can still reject a forward.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch)

    execute {
        ContentRestrictionFingerprint.method.apply {
            val state = "Lir/nasim/v76;"
            // e = copy/forward/save restricted, f = forward restricted, g = unrestricted.
            val restricted = instructions.withIndex().filter { (_, instruction) ->
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                instruction.opcode == Opcode.SGET_OBJECT && field?.definingClass == state &&
                    field.name in setOf("e", "f")
            }.map { (index, instruction) -> index to (instruction as OneRegisterInstruction).registerA }
            check(restricted.size == 2) { "Expected two restricted states, found ${restricted.size}" }
            restricted.forEach { (index, register) ->
                replaceInstruction(index, "sget-object v$register, $state->g:$state")
            }
        }
    }
}

@Suppress("unused")
val baleRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Does not load the banner under the chat title, ads in the chat list, " +
        "or bot and sponsored-message ads, and turns off Bale's other ad features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch, baleExtensionPatch)

    execute {
        // Each loader returns what it already returns when its ad request fails.
        UnderPeerAdFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """,
        )
        SponsoredMessageAdFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """,
        )
        ChatListAdFingerprint.method.addInstructions(
            0,
            """
            sget-object v0, Lir/nasim/fe8;->s:Lir/nasim/fe8;
            return-object v0
            """,
        )
        FeatureFlagOverrideFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                invoke-interface {p1}, Lir/nasim/pi9;->getValue()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, $BALE_EXTENSION/BaleFlags;->override(Ljava/lang/String;)Ljava/lang/Boolean;
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

@Suppress("unused")
val baleHidePhoneNumberPatch = bytecodePatch(
    name = "Hide my phone number",
    description = "Shows your number as dots, except the last two digits, on the account info screen. " +
        "Copying it still copies the full number.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BALE)
    dependsOn(baleResignSupportPatch, baleExtensionPatch)

    execute {
        AccountInfoPhoneFingerprint.method.apply {
            val calls = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lir/nasim/jbe;" && reference.name == "B"
            }
            check(calls.size == 1) { "Expected one phone display call, found ${calls.size}" }
            val resultIndex = calls.single().index + 1
            val result = getInstruction(resultIndex)
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT) { "Phone display result is not kept" }
            val register = (result as OneRegisterInstruction).registerA
            addInstructions(
                resultIndex + 1,
                """
                invoke-static/range {v$register .. v$register}, $BALE_EXTENSION/BalePhone;->mask(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$register
                """,
            )
        }
    }
}
