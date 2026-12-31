package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Hide friend suggestions in Messages (issue 130).

/**
 * Appends the friend suggestions to the finished Messages list: divider, title, people and "see more", and folds long
 * conversation lists to make room. All of it sits behind one switch, the first boolean the method reads.
 */
private object MessagesFriendSuggestionsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN),
        fieldAccess(opcode = Opcode.SGET, name = "label_see_full_search_result", type = "I"),
        fieldAccess(opcode = Opcode.SGET, name = "suggestfriend_title", type = "I"),
    ),
)

@Suppress("unused")
val hideFriendSuggestionsPatch = patch(
    name = "Hide friend suggestions in Messages",
    description = "Hides friend suggestions in the Messages tab list, with a switch in Nezumi's Settings. " +
        "Suggestions elsewhere stay.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES)

        check(MessagesFriendSuggestionsFingerprint.matchAll(1..1).size == 1)
        val method = MessagesFriendSuggestionsFingerprint.method
        val switchIndex = method.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
        check(method.getInstruction(switchIndex + 1).opcode == Opcode.IF_EQZ) { "Friend suggestions: switch not found" }
        val register = method.getInstruction<TwoRegisterInstruction>(switchIndex).registerA
        method.addInstructions(switchIndex + 1, """
            invoke-static {v$register}, $MESSAGES_TAB->showFriendSuggestions(Z)Z
            move-result v$register
        """.trimIndent())

        registerHooks(PatchId.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES, method)
        attachNezumiSettings("attachHideFriendSuggestions")
    }
}
