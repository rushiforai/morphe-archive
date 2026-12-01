package dev.rikunode.futatabi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Compress selected videos before the unmodified Dart upload limit sees them. */
@Suppress("unused")
val videoCompressionPatch = bytecodePatch(
    name = "Compress video attachments",
    description = "Compress oversized MP4/WebM attachments on-device to the stock upload limit. Preserve the source; never auto-submit.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "futatter", packageName = "com.Nanasaki.ftutter", apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "3.1.1", versionCodes = mapOf(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A to 65))),
    ))
    dependsOn(arm64TargetGuard)
    extendWith("extensions/futatter.mpe")
    execute {
        val picker = mutableClassDefByOrNull("Ls5/c;")
            ?: throw PatchException("futatabi: FilePicker delegate missing")
        val fields = mapOf("a" to "Landroid/app/Activity;", "b" to "LR5/k\$d;",
            "e" to "Ljava/lang/String;", "h" to "[Ljava/lang/String;")
        if (fields.any { (name, type) -> picker.fields.none { it.name == name && it.type == type } })
            throw PatchException("futatabi: FilePicker fields mismatch")
        val method = picker.methods.singleOrNull {
            it.name == "o" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Object;") && it.returnType == "V"
        } ?: throw PatchException("futatabi: FilePicker result method missing")
        val impl = method.implementation ?: throw PatchException("futatabi: FilePicker result has no code")
        val code = impl.instructions.toList()
        val at = code.indices.singleOrNull { i ->
            val insn = code[i] as? Instruction35c
            val ref = insn?.reference as? MethodReference
            insn?.opcode == Opcode.INVOKE_INTERFACE && ref?.definingClass == "LR5/k\$d;" &&
                ref.name == "a" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") && ref.returnType == "V"
        } ?: throw PatchException("futatabi: FilePicker result callback missing")
        val call = code[at] as Instruction35c
        val get = code.getOrNull(at - 1) as? TwoRegisterInstruction
        val getRef = (get as? ReferenceInstruction)?.reference as? FieldReference
        val move = code.getOrNull(at - 2) as? TwoRegisterInstruction
        if (impl.registerCount != 4 || call.registerCount != 2 || call.registerC != 0 || call.registerD != 3 ||
            get?.opcode != Opcode.IGET_OBJECT || get.registerA != 0 || get.registerB != 2 ||
            getRef?.definingClass != "Ls5/c;" || getRef.name != "b" ||
            move?.opcode != Opcode.MOVE_OBJECT || move.registerA != 3 || move.registerB != 0)
            throw PatchException("futatabi: FilePicker result instructions mismatch")
        if (picker.methods.none {
            it.name == "n" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Ljava/lang/String;", "Ljava/lang/String;") && it.returnType == "V"
        }) throw PatchException("futatabi: FilePicker error callback missing")
        method.addInstructionsWithLabels(at, """
            iget-object v0, v2, Ls5/c;->e:Ljava/lang/String;
            iget-object v1, v2, Ls5/c;->h:[Ljava/lang/String;
            invoke-static {v0, v1}, Ldev/rikunode/futatabi/video/VideoPickerResult;->attachmentPicker(Ljava/lang/String;[Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :send
            iget-object v0, v2, Ls5/c;->a:Landroid/app/Activity;
            invoke-static {v0, v3}, Ldev/rikunode/futatabi/video/VideoPickerResult;->prepare(Landroid/app/Activity;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v3
            instance-of v1, v3, Ldev/rikunode/futatabi/video/VideoPickerResult${'$'}Failure;
            if-eqz v1, :send
            const-string v0, "futatabi_video_compression"
            const-string v1, "動画を上限以下に圧縮できませんでした。"
            invoke-virtual {v2, v0, v1}, Ls5/c;->n(Ljava/lang/String;Ljava/lang/String;)V
            return-void
            :send
            iget-object v0, v2, Ls5/c;->b:LR5/k${'$'}d;
        """)
    }
}
