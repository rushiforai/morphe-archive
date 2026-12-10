package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCameraSettingsResolveFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val CAMERA_SETTINGS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraSettings;"

/**
 * Runs every resolved camera-settings value through the Extra-aware helper
 * before it is returned by the native config resolver. The helper only
 * changes fields whose owning patch is applied and whose Extra switch is on,
 * so this hook is shared by the shutter, fast-capture, photo-quality,
 * photo-resolution and record-video patches.
 */
internal val locketCameraSettingsPatch = bytecodePatch(
    description = "Adjusts the resolved camera settings for the Locket Extra switches."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val method = LocketCameraSettingsResolveFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("Camera settings resolver has no body.")

        // Collect (return index, register) for every return of a freshly
        // constructed settings object, then insert from the end so earlier
        // indices stay valid.
        val returns = mutableListOf<Pair<Int, Int>>()
        for (index in instructions.indices) {
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.RETURN_OBJECT) {
                continue
            }
            val constructorNearby = (index - 1 downTo maxOf(0, index - 3)).any { candidate ->
                (instructions[candidate] as? ReferenceInstruction)?.reference
                    ?.toString()?.contains("Lau3;-><init>") == true
            }
            if (constructorNearby) {
                returns += index to (instruction as OneRegisterInstruction).registerA
            }
        }
        if (returns.isEmpty()) {
            throw PatchException("Could not locate a camera settings return site.")
        }

        for ((index, register) in returns.sortedByDescending { it.first }) {
            method.addInstruction(
                index,
                """
                    invoke-static/range {v$register .. v$register}, $CAMERA_SETTINGS->adjust(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """.trimIndent()
            )
        }
    }
}
