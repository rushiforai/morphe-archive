package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyFollowSystemDarkModePatch = patch(
    name = "Follow system dark mode",
    description = "Removes the forced light-mode override so the app follows the system dark mode setting.",
    default = false,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        val method = WiFiKeyAppOnCreateFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("WifiApp.onCreate has no implementation")
        val fieldIndex = instructions.indexOfFirst { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == "Landroidx/appcompat/app/AppCompatDelegate;" && field.name == "b"
        }
        if (fieldIndex == -1) {
            throw PatchException("Could not find AppCompatDelegate night-mode assignment in WifiApp.onCreate")
        }
        val constIndex = (fieldIndex + 1 until minOf(fieldIndex + 8, instructions.size)).firstOrNull { index ->
            val candidate = instructions[index] as? BuilderInstruction11n
            candidate?.opcode == Opcode.CONST_4 && candidate.narrowLiteral == 1
        } ?: throw PatchException("Could not find forced night-mode constant in WifiApp.onCreate")
        val constant = instructions[constIndex] as BuilderInstruction11n
        method.replaceInstruction(constIndex, BuilderInstruction11n(Opcode.CONST_4, constant.registerA, -1))
    }
}
