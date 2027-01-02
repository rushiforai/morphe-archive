package app.lowmist.patches.telegramx.haptics

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/haptics/DisableHapticFeedbackPatch;"

@Suppress("unused")
val disableHapticFeedbackPatch = patch(
    name = "Disable haptic feedback",
    description = "Adds an option to not vibrate when something is tapped or held."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_disable_haptic_feedback",
            title = "No vibration for taps",
            summary = "Nothing vibrates when you tap or hold it. Calls and notifications still do."
        )

        fun replaceCalls(name: String, vararg parameters: String, returnType: String) {
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                name = name,
                parameters = parameters.toList(),
                returnType = returnType
            ).matchAllMethodIndicesForEach { index ->
                // The calls of the extension itself.
                if (definingClass == EXTENSION_CLASS) return@matchAllMethodIndicesForEach

                val registers = getInstruction(index).registersUsed.joinToString { "v$it" }
                replaceInstruction(
                    index,
                    "invoke-static { $registers }, " +
                            "$EXTENSION_CLASS->$name(Landroid/view/View;${parameters.joinToString("")})$returnType"
                )
            }
        }

        replaceCalls("performHapticFeedback", "I", returnType = "Z")
        replaceCalls("performHapticFeedback", "I", "I", returnType = "Z")
        replaceCalls("setOnLongClickListener", "Landroid/view/View\$OnLongClickListener;", returnType = "V")
    }
}
