package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.Found
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val DEVICE_BINDING = "Lco/amo/core/device/RustNativeFunctions;"

@Suppress("unused")
val hideBatteryPatch = bytecodePatch(
    name = "Hide my battery",
    description = "Adds a switch in Noam's Patches. When it's on, friends see your battery at a percent you pick " +
        "(100 unless you change it), not charging and with battery saver off, whatever your phone's real battery is.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("battery")

        // The receiver that tells Rust about battery changes, and the class that registers it, which also
        // reads the battery when Rust asks for the device's state.
        val reporter = findMethods { _, _, code ->
            code.any { it.methodReference?.let { ref -> ref.definingClass == DEVICE_BINDING && ref.name.contains("on_battery_level_changed") } == true }
        }.map(Found::type).distinct().singleOrNull() ?: throw PatchException("No battery reporter found")
        val owners = findMethods { _, _, code ->
            code.any { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == reporter }
        }.map(Found::type).distinct()
        if (owners.isEmpty()) throw PatchException("Nothing creates $reporter")

        var replaced = 0
        (owners + reporter).distinct().forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.code().withIndex().reversed().forEach { (index, instruction) ->
                    val ref = instruction.methodReference ?: return@forEach
                    val hook = when {
                        ref.definingClass == "Landroid/content/Intent;" && ref.name == "getIntExtra" ->
                            "intExtra(Landroid/content/Intent;Ljava/lang/String;I)I"
                        ref.definingClass == "Landroid/os/PowerManager;" && ref.name == "isPowerSaveMode" ->
                            "powerSaveMode(Landroid/os/PowerManager;)Z"
                        else -> return@forEach
                    }
                    val call = when (instruction.opcode) {
                        Opcode.INVOKE_VIRTUAL -> (instruction as FiveRegisterInstruction).let { five ->
                            val registers = listOf(five.registerC, five.registerD, five.registerE).take(five.registerCount)
                            "invoke-static { ${registers.joinToString { "v$it" }} }"
                        }
                        Opcode.INVOKE_VIRTUAL_RANGE -> (instruction as RegisterRangeInstruction).let { range ->
                            "invoke-static/range { v${range.startRegister} .. v${range.startRegister + range.registerCount - 1} }"
                        }
                        else -> return@forEach
                    }
                    method.replaceInstruction(index, "$call, ${Constants.BATTERY}->$hook")
                    replaced++
                }
            }
        }
        // Level, scale and plugged in both places, and battery saver.
        if (replaced < 4) throw PatchException("Only $replaced battery reads found")
    }
}
