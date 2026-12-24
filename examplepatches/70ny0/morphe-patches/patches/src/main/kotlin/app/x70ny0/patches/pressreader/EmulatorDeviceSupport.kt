package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val DEVICE = "Lapp/x70ny0/extension/pressreader/Device;"

// The registration service rejects emulator device names, so an anonymous account cannot be
// created on an emulator. The GeneralInfo constructor reads Build.VERSION.RELEASE,
// Build.MANUFACTURER and Build.MODEL. A call after each read lets the extension report a real
// phone on an emulator while leaving a real device's own values untouched.
internal fun patchDeviceInfo(constructorClass: String) {
    val init = method(constructorClass, "<init>", "V", "Landroid/content/Context;")
    val targets = mapOf(
        "Landroid/os/Build\$VERSION;->RELEASE:Ljava/lang/String;" to "release",
        "Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;" to "manufacturer",
        "Landroid/os/Build;->MODEL:Ljava/lang/String;" to "model",
    )
    val hits = init.instructions.mapIndexedNotNull { index, instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@mapIndexedNotNull null
        val key = "${reference.definingClass}->${reference.name}:${reference.type}"
        targets[key]?.let { index to it }
    }
    val missing = targets.values.filter { name -> hits.none { it.second == name } }
    if (missing.isNotEmpty()) {
        throw PatchException("No Build read for $missing in $constructorClass-><init>")
    }
    // Descending order, so an insertion does not move the indices still to be patched.
    hits.sortedByDescending { it.first }.forEach { (index, name) ->
        val register = init.getInstruction<OneRegisterInstruction>(index).registerA
        init.addInstructions(
            index + 1,
            "invoke-static { v$register }, $DEVICE->$name(Ljava/lang/String;)Ljava/lang/String;\n" +
                "move-result-object v$register",
        )
    }
}
