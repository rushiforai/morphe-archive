package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// Hide update prompts (issue 117). Only what Zalo shows or does unasked is blocked. The version info itself is
// left alone, so the About page still tells the truth and its Update button still works.
private const val UPDATE_PROMPTS = "Lapp/template/extension/zalo/update/ZaloUpdatePrompts;"
private const val LAUNCHER_ACTIVITY = "Lcom/zing/zalo/ui/ZaloLauncherActivity;"

/** `zyn.a()`: posts the "Zalo has a new version" notification when the installed version is old enough. */
private object UpdateNotificationFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("yyyy/MM/dd"),
        string("TIMESTAMP_PUSH_NOTI_UPDATE_VERSION"),
    ),
)

/** `azn.b()`: whether the "new version" red dot shows on the main screen and in Zalo's settings. */
private object UpdateRedDotFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("HAD_SHOWN_UPDATE_VERSION"),
        string("yyyy/MM/dd"),
    ),
)

/** Asks Google Play for a downloaded update on every start, and installs it. */
private object LauncherOnStartFingerprint : Fingerprint(
    definingClass = LAUNCHER_ACTIVITY,
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

private fun MutableMethod.returnWhenHidden(returnSmali: String) {
    check(implementation!!.registerCount > parameters.size + 1) { "Hide update prompts: $definingClass->$name has no free register" }
    addInstructionsWithLabels(0, """
        invoke-static {}, $UPDATE_PROMPTS->isHidden()Z
        move-result v0
        if-eqz v0, :nezumi_show_prompt
        $returnSmali
    """.trimIndent(), ExternalLabel("nezumi_show_prompt", getInstruction(0)))
}

@Suppress("unused")
val hideUpdatePromptsPatch = patch(
    name = "Hide update prompts",
    description = "Hides Zalo's new version notification and red dots, and stops it from installing a Google Play " +
        "update at startup. Updating from Zalo's About page still works.",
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
        registerApplied(PatchId.HIDE_UPDATE_PROMPTS)

        check(UpdateNotificationFingerprint.matchAll(1..1).size == 1)
        check(UpdateRedDotFingerprint.matchAll(1..1).size == 1)
        val notification = UpdateNotificationFingerprint.method
        val redDot = UpdateRedDotFingerprint.method
        notification.returnWhenHidden("return-void")
        redDot.returnWhenHidden("const/4 v0, 0x0\n        return v0")

        // onStart reads its static Play update manager once and skips the check when it is null.
        val onStart = LauncherOnStartFingerprint.method
        val instructions = onStart.implementation!!.instructions.toList()
        val managerRead = instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                ((instruction as ReferenceInstruction).reference as FieldReference).definingClass == LAUNCHER_ACTIVITY
        }
        val register = (managerRead.value as OneRegisterInstruction).registerA
        check(instructions.drop(managerRead.index + 1).first { it.opcode == Opcode.IF_EQZ }
            .let { (it as OneRegisterInstruction).registerA } == register) { "Hide update prompts: onStart has no null check" }
        val managerType = ((managerRead.value as ReferenceInstruction).reference as FieldReference).type
        onStart.addInstructions(managerRead.index + 1, """
            invoke-static/range {v$register .. v$register}, $UPDATE_PROMPTS->playUpdateManager(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$register
            check-cast v$register, $managerType
        """.trimIndent())

        registerHooks(PatchId.HIDE_UPDATE_PROMPTS, notification, redDot, onStart)
        attachNezumiSettings("attachHideUpdatePrompts")
    }
}
