package app.sjshb57.patches.batteryguru.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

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
        val resultRegister = promptCode.last().registersUsed.single()
        val unitLoad = promptCode.single {
            it.opcode == Opcode.SGET_OBJECT && it.registersUsed.singleOrNull() == resultRegister
        }
        val unit = unitLoad.getReference<FieldReference>() ?: error("Update Unit field not found")
        prompt.addInstructions(0, "sget-object v0, $unit\nreturn-object v0")

        Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf(VERSION_URL),
        ).matchAll().single().method.returnEarly(null)
    }
}
