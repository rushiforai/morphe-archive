package app.template.patches.weathermaster

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER_PLAY
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ERROR_CHANNEL_ID = "@pranshulgg_weather_master_updates_error_notification"
private const val IMPORTANCE_DEFAULT = 3
private const val IMPORTANCE_NONE = 0

@Suppress("unused")
val muteFailedUpdateChannelPatch = patch(
    name = "Mute background update failures",
    description = "Creates WeatherMaster's \"Background update failed\" notification channel " +
        "turned off. It can be turned back on in the system notification settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERMASTER, COMPATIBILITY_WEATHERMASTER_PLAY)

    execute {
        // A cosmetic patch: if a WeatherMaster version builds its channels differently, leave
        // them alone instead of failing the whole patching run.
        runCatching {
            val method = NotificationChannelsFingerprint.method
            val instructions = method.instructions.toList()

            val idIndex = instructions.indexOfFirst {
                it.getReference<StringReference>()?.string == ERROR_CHANNEL_ID
            }
            val constructorIndex = (idIndex until instructions.size).first { index ->
                instructions[index].getReference<MethodReference>()?.let {
                    it.name == "<init>" && it.definingClass == "Landroid/app/NotificationChannel;"
                } == true
            }

            // NotificationChannel(String id, CharSequence name, int importance): the registers
            // are (this, id, name, importance).
            val importanceRegister = when (val call = instructions[constructorIndex]) {
                is FiveRegisterInstruction -> call.registerF
                is RegisterRangeInstruction -> call.startRegister + 3
                else -> error("unexpected constructor call")
            }

            // The constant that sets the importance, a little before the constructor call.
            val constantIndex = (constructorIndex - 1 downTo maxOf(0, idIndex - 8)).first { index ->
                val instruction = instructions[index]
                instruction is OneRegisterInstruction &&
                    instruction.registerA == importanceRegister &&
                    instruction is NarrowLiteralInstruction &&
                    instruction.narrowLiteral == IMPORTANCE_DEFAULT
            }

            method.replaceInstruction(constantIndex, "const v$importanceRegister, 0x$IMPORTANCE_NONE")
        }
    }
}
