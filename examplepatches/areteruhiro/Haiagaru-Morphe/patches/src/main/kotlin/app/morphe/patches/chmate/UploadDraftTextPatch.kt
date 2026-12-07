package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.patchUploadDraftText(version: String) {
    val (owner, name) = when (version) {
        "0.8.10.191 dev" -> "Lo/p9ExternalSyntheticLambda6;" to "b"
        "0.8.10.226 dev" -> "Ljp/syoboi/a2chMate/feature/resedit/ResEditFragment;" to "b"
        "0.8.10.242 dev" -> "Ljp/syoboi/a2chMate/feature/resedit/ResEditFragment;" to "c"
        else -> return
    }
    val method = mutableClassDefBy(owner).methods.single {
        it.name == name && it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "V"
    }
    val implementation = method.implementation!!
    check(implementation.registerCount >= 3 && implementation.instructions.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/text/Editable;" && ref.name == "append"
    }) { "$version upload result insertion changed" }
    method.addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p1}, Lapp/morphe/extension/chmate/UploadDraftText;->nativeResult(Ljava/lang/Object;Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :native
        return-void
    """.trimIndent(), ExternalLabel("native", implementation.instructions.first()))
}
