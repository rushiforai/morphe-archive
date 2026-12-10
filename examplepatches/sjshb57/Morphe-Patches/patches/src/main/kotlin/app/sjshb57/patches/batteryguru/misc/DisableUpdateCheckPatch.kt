package app.sjshb57.patches.batteryguru.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val VERSION_URL = "https://paget96projects.com/api/apps/last_battery_guru_version"
private const val DOWNLOAD_URL = "https://paget96projects.com/api/static/uploads/battery_guru/battery-guru.apk"

@Suppress("unused")
val disableUpdateCheckPatch = patch(
    name = "Disable Update Check",
    description = "Disables the in-app update check and download prompt.",
    default = true
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Misc")
    execute {
        val prompt = Fingerprint(
            definingClass = "Lactivities/MainActivity;",
            returnType = "Ljava/lang/Object;",
            strings = listOf(DOWNLOAD_URL, "snackbar_dismiss_time"),
        ).matchAll().single().method
        val promptCode = prompt.implementation!!.instructions
        check(promptCode.last().opcode == Opcode.RETURN_OBJECT)
        val resultRegister = (promptCode.last() as OneRegisterInstruction).registerA
        val unitLoad = promptCode.single {
            it.opcode == Opcode.SGET_OBJECT && (it as OneRegisterInstruction).registerA == resultRegister
        }
        val unit = (unitLoad as ReferenceInstruction).reference as FieldReference
        prompt.addInstructions(0, "sget-object v0, $unit\nreturn-object v0")

        val checkVersion = Fingerprint(
            name = "invokeSuspend",
            returnType = "Ljava/lang/Object;",
            strings = listOf(VERSION_URL),
        ).matchAll().single().method
        val code = checkVersion.implementation!!.instructions
        val url = code.indices.single {
            ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == VERSION_URL
        }
        check(code[url - 1].opcode == Opcode.NEW_INSTANCE &&
            (code[url - 1] as ReferenceInstruction).reference.toString() == "Ljava/net/URL;")
        val versionUnitLoad = (url - 1 downTo 0).first {
            code[it].opcode == Opcode.SGET_OBJECT && (code[it] as ReferenceInstruction).reference == unit
        }
        val register = (code[versionUnitLoad] as OneRegisterInstruction).registerA
        checkVersion.addInstructions(url - 1, "sget-object v$register, $unit\nreturn-object v$register")
    }
}
