package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Zalo's file opener `bfd.t(ryc, Context, mfa, String ext)`: every non-audio file open (chat, chat info files,
 * My Cloud, search, media viewer, the "downloaded" banner) builds its ACTION_VIEW intent here, then checks
 * `resolveActivity` and starts it.
 */
private object OpenFileFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("openFile(): fileExt="),
        methodCall(definingClass = "Landroid/content/Intent;", name = "setFlags"),
        methodCall(definingClass = "Landroid/content/Context;", name = "getPackageManager"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "resolveActivity"),
    ),
)

// Open documents in app: PDF, text and HTML attachments open in the extension's full-screen viewer instead of
// an external app. One hook in openFile(), after the intent is built and before Zalo looks for an app to handle
// it, so the viewer also works when no PDF app is installed. The extension returns false for any other file,
// or one it cannot load, and Zalo carries on. Evidence: bfd.t (26.12.01), smali: Intent in v3, getPackageManager
// on p1 (the Context) with its result in v0, then resolveActivity {v3, v0}.
@Suppress("unused")
val openDocumentsInAppPatch = patch(
    name = "Open documents in app",
    description = "Opens PDF, text and HTML files from chats in a built-in viewer instead of another app.",
    default = true,
) {
    category("Media & files")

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
        registerApplied(PatchId.OPEN_DOCUMENTS_IN_APP)
        check(OpenFileFingerprint.matchAll(1..1).size == 1)
        val method = OpenFileFingerprint.method
        val instructions = method.implementation!!.instructions
        val pmIndex = OpenFileFingerprint.instructionMatches[2].index
        val resolveIndex = OpenFileFingerprint.instructionMatches[3].index

        // getPackageManager on the Context parameter; its move-result register is free before the call.
        val pmCall = instructions[pmIndex] as FiveRegisterInstruction
        val contextRegister = method.implementation!!.registerCount - 3 // p1 of a static (L, Context, L, String)
        check(pmCall.registerC == contextRegister) { "getPackageManager is not on the Context parameter" }
        val temp = (instructions[pmIndex + 1] as OneRegisterInstruction).registerA
        check(instructions[pmIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val intentRegister = (instructions[resolveIndex] as FiveRegisterInstruction).registerC
        check(temp < 16 && intentRegister < 16 && temp != intentRegister)

        method.addInstructionsWithLabels(pmIndex, """
            invoke-static {p1, v$intentRegister}, $DOCUMENT_VIEWER->open(Landroid/content/Context;Landroid/content/Intent;)Z
            move-result v$temp
            if-eqz v$temp, :nezumi_open_externally
            return-void
        """.trimIndent(), ExternalLabel("nezumi_open_externally", instructions[pmIndex]))

        registerHooks(PatchId.OPEN_DOCUMENTS_IN_APP, method)
    }
}
