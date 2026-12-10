package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal object ZaloSettingsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingV2View;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "setting_v2_view", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "itemPrivacy", type = "I"),
    ),
)

private object ZaloLanguageFieldFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingLanguageView;",
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "array_language_as_code", type = "I"),
        methodCall(definingClass = "Landroid/content/res/Resources;", name = "getStringArray"),
    ),
)

private fun bakeZaloLanguageField() {
    val zaloEnv = mutableClassDefBy(ZALO_ENV)
    val languageClassMethod = zaloEnv.methods.single { it.name == "languageClass" }
    val currentValue = (languageClassMethod.implementation?.instructions?.firstOrNull() as? ReferenceInstruction)
        ?.reference as? StringReference
    if (currentValue != null && currentValue.string.isNotEmpty()) return

    val match = ZaloLanguageFieldFingerprint.matchOrNull() ?: return
    val instructions = match.method.implementation?.instructions?.toList() ?: return
    val arrayIndex = instructions.indexOfFirst {
        it.opcode == Opcode.SGET &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "array_language_as_code"
    }
    if (arrayIndex < 0) return
    val langField = instructions.drop(arrayIndex).firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.SGET_OBJECT) {
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { it.type == "Ljava/lang/String;" }
        } else {
            null
        }
    } ?: return

    val className = langField.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
    languageClassMethod.replaceInstructions(
        0,
        """
            const-string v0, "$className"
            return-object v0
        """.trimIndent(),
    )
    zaloEnv.methods.single { it.name == "languageField" }.replaceInstructions(
        0,
        """
            const-string v0, "${langField.name}"
            return-object v0
        """.trimIndent(),
    )
}

/** Adds the Aqua Settings entry for the feature behind [methodName] to Zalo's settings screen. */
internal fun attachAquaSettings(methodName: String) {
    bakeZaloLanguageField()
    check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
    val settings = ZaloSettingsFingerprint.method
    if (settings.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() ==
                "$AQUA_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V"
        }
    ) return
    val privacyIndex = settings.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.SGET &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "itemPrivacy"
    }
    check(privacyIndex >= 0)
    val lookup = settings.getInstruction<FiveRegisterInstruction>(privacyIndex + 1)
    check(lookup.opcode == Opcode.INVOKE_STATIC && lookup.registerCount == 2)
    val privacy = settings.getInstruction<OneRegisterInstruction>(privacyIndex + 2)
    check(privacy.opcode == Opcode.MOVE_RESULT_OBJECT)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 3).opcode == Opcode.CHECK_CAST)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).opcode == Opcode.IF_EQZ)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).registerA == privacy.registerA)
    settings.addInstructions(
        privacyIndex + 5,
        "invoke-static {v${lookup.registerC}, v${privacy.registerA}}, " +
            "$AQUA_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V",
    )
}
