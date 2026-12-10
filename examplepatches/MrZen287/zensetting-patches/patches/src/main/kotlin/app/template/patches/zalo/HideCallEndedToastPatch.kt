package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object OtherHangupToast : Fingerprint(
    definingClass = "Lyat;",
    name = "t",
    parameters = listOf("Llh1;"),
    returnType = "Z",
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "str_call_other_hangup_toast")),
)

@Suppress("unused")
val hideCallEndedToastPatch = bytecodePatch(
    name = "Ẩn thông báo kết thúc cuộc gọi",
    description = "Ẩn thông báo nhỏ khi bên kia kết thúc cuộc gọi.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))
    execute {
        check(OtherHangupToast.matchAll(1..1).size == 1)
        val method = OtherHangupToast.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val message = code.indices.single {
            (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Ln4l;->str_call_other_hangup_toast:I"
        }
        val toast = message + 7
        check(code[toast].opcode == Opcode.INVOKE_STATIC)
        check((code[toast] as ReferenceInstruction).reference.toString() ==
            "Lb630;->c0(ILandroid/content/Context;Ljava/lang/String;)V")
        method.replaceInstruction(toast, "nop")
    }
}
