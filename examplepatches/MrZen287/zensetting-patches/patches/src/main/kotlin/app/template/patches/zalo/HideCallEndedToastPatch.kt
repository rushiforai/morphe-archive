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
    definingClass = "Lwos;",
    name = "t",
    parameters = listOf("Lie1;"),
    returnType = "Z",
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "str_call_other_hangup_toast")),
)

@Suppress("unused")
val hideCallEndedToastPatch = bytecodePatch(
    name = "Hide other caller hangup toast",
    description = "Hides the small toast shown when the other caller hangs up.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "26.11.01")),
    ))
    execute {
        check(OtherHangupToast.matchAll(1..1).size == 1)
        val method = OtherHangupToast.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val message = code.indices.single {
            (code[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lrok;->str_call_other_hangup_toast:I"
        }
        val toast = message + 7
        check(code[toast].opcode == Opcode.INVOKE_STATIC)
        check((code[toast] as ReferenceInstruction).reference.toString() ==
            "Lye20;->c0(ILandroid/content/Context;Ljava/lang/String;)V")
        method.replaceInstruction(toast, "nop")
    }
}
