package app.template.patches.firefoxfocus.misc.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX_FOCUS
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Android Components' DownloadsFeature.processDownload(tab, download): it lists the apps that can open the download
// (other browsers left out, Focus itself added) and, when shouldForwardToThirdParties() is true and more than Focus is
// listed, shows the app chooser ("SHOULD_APP_DOWNLOAD_PROMPT_DIALOG") instead of the download prompt. Fenix wires that
// lambda to its "External download manager" setting; Focus passes the default, which is always false.
internal object ProcessDownloadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf("SHOULD_APP_DOWNLOAD_PROMPT_DIALOG", "SHOULD_DOWNLOAD_PROMPT_DIALOG", "KEY_APP_LIST"),
)

@Suppress("unused")
val externalDownloadManagerPatch = bytecodePatch(
    name = "External download manager",
    description = "Lets you send downloads to another app, such as a download manager.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX_FOCUS)

    execute {
        val method = ProcessDownloadFingerprint.method
        val insns = method.instructions.toList()
        // The gate: iget-object (this class's lambda field), invoke-interface invoke(), move-result-object, check-cast
        // Boolean, booleanValue(). Another booleanValue() later in the method unboxes a dialog argument, not the gate.
        fun ref(index: Int) = (insns.getOrNull(index) as? ReferenceInstruction)?.reference
        val unbox = insns.indices.filter {
            val unboxRef = ref(it) as? MethodReference
            val invokeRef = ref(it - 3) as? MethodReference
            val field = ref(it - 4) as? FieldReference
            insns[it].opcode == Opcode.INVOKE_VIRTUAL && unboxRef?.definingClass == "Ljava/lang/Boolean;" &&
                unboxRef.name == "booleanValue" &&
                insns.getOrNull(it - 1)?.opcode == Opcode.CHECK_CAST &&
                insns.getOrNull(it - 2)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                insns.getOrNull(it - 3)?.opcode == Opcode.INVOKE_INTERFACE && invokeRef?.name == "invoke" &&
                invokeRef.parameterTypes.isEmpty() &&
                insns.getOrNull(it - 4)?.opcode == Opcode.IGET_OBJECT && field?.definingClass == method.definingClass
        }
        if (unbox.size != 1) throw PatchException("processDownload: expected one forward-to-apps gate, found ${unbox.size}")
        val at = unbox.single()
        val result = insns.getOrNull(at + 1)
        if (result?.opcode != Opcode.MOVE_RESULT) throw PatchException("processDownload: the gate result is not taken right away")
        val register = (result as OneRegisterInstruction).registerA
        if (register > 15) throw PatchException("processDownload: the gate register v$register needs a wide const")

        // The chooser also lists Focus itself, so the normal download stays one tap away; with no other app that
        // opens the download, the list holds only Focus and the stock prompt shows as before.
        method.addInstructionsChecked(at + 2, "const/4 v$register, 0x1")
    }
}
