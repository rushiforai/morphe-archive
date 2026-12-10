package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ChatReactionEntitlementFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = "this", type = "Z"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "valueOf"),
        methodCall(definingClass = "Ljava/util/ArrayList;", name = "contains"),
    ),
)

@Suppress("unused")
val chatReactionPickerPatch = patch(
    name = "Chat reaction picker",
    description = "Allow the enabled chat reaction UI without a matching subscription package.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(ChatReactionEntitlementFingerprint.matchAll(1..1).size == 1)
        check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
        val method = ChatReactionEntitlementFingerprint.method
        val first = method.getInstruction<OneRegisterInstruction>(0)
        val branch = method.getInstruction<OneRegisterInstruction>(1)
        check(first.opcode == Opcode.IGET_BOOLEAN && branch.opcode == Opcode.IF_EQZ)
        check(first.registerA == branch.registerA)
        method.addInstructions(
            1,
            """
                invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
                move-result-object v1
                invoke-static {v1}, $CHAT_OPTIONS->isReactionEnabled(Landroid/content/Context;)Z
                move-result v1
                if-eqz v1, :aqua_original_reaction
                return v${first.registerA}
            """.trimIndent(),
            ExternalLabel("aqua_original_reaction", branch),
        )

        attachAquaSettings("attachReaction")
    }
}
