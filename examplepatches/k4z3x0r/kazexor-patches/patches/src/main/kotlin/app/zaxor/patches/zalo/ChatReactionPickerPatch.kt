package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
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

@Suppress("unused")
val chatReactionPickerPatch = patch(
    name = "Chat reaction picker",
    description = "Allow the enabled chat reaction UI without a matching subscription package.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CHAT_REACTION_PICKER)
        check(ChatReactionEntitlementFingerprint.matchAll(1..1).size == 1)
        check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
        val method = ChatReactionEntitlementFingerprint.method
        val first = method.getInstruction<OneRegisterInstruction>(0)
        val branch = method.getInstruction<OneRegisterInstruction>(1)
        check(first.opcode == Opcode.IGET_BOOLEAN && branch.opcode == Opcode.IF_EQZ)
        check(first.registerA == branch.registerA)
        method.addInstructionsWithLabels(1, """
            invoke-static {}, Lcom/zing/zalo/MainApplication;->getAppContext()Landroid/content/Context;
            move-result-object v1
            invoke-static {v1}, $CHAT_OPTIONS->isReactionEnabled(Landroid/content/Context;)Z
            move-result v1
            if-eqz v1, :zaxor_original_reaction
            return v${first.registerA}
        """.trimIndent(), ExternalLabel("zaxor_original_reaction", branch))

        registerHooks(PatchId.CHAT_REACTION_PICKER, method)
        attachZaxorSettings("attachReaction")
    }
}
