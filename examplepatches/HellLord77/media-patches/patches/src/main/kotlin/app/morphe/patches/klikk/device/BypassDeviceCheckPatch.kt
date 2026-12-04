package app.morphe.patches.klikk.device

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.klikk.shared.Constants.COMPATIBILITY_KLIKK_LEGACY
import app.morphe.patches.klikk.shared.morphe.com.angel.klikk.api.response.DeviceCheckResponse
import app.morphe.patches.shared.extension.kotlin.toInt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val bypassDeviceCheckPatch =
    patch(
        name = "Bypass device check",
        description = "Force device check to succeed.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKK_LEGACY)

        execute {
            DeviceCheckResponse.GetResultFingerprint
                .matchSingle()
                .method
                .returnEarly("0")

            DeviceCheckFieldAccessFingerprint.matchAllMethodIndicesForEach {
                val instruction = getInstruction<TwoRegisterInstruction>(it)

                replaceInstruction(
                    it,
                    BuilderInstruction11n(
                        Opcode.CONST_4,
                        instruction.registerA,
                        true.toInt(),
                    ),
                )
            }
        }
    }
