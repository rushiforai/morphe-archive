package app.morphe.patches.platform8.update

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.platform8.shared.Constants.COMPATIBILITY_PLATFORM8
import app.morphe.patches.shared.extension.kotlin.toInt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val disableUpdatePatch =
    patch(
        name = "Disable update",
        description = "Disables forced update.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_PLATFORM8)

        execute {
            SplashActivityVersionFlagFieldAccessFingerprint.matchAllMethodIndicesForEach {
                val instruction = getInstruction<TwoRegisterInstruction>(it)

                replaceInstruction(
                    it,
                    BuilderInstruction11n(
                        Opcode.CONST_4,
                        instruction.registerA,
                        false.toInt(),
                    ),
                )
            }
        }
    }
