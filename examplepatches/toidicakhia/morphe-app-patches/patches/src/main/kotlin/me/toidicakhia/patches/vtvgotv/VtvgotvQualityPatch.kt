package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY

/**
 * Unlocks the FullHD/2K/4K rows of the player's quality picker.
 *
 * The picker model (Lon8;) marks a row as premium by storing the required
 * plan IDs in its lockedContentIds list; Lon8.a() reports whether the row is
 * locked. The selection handler (tw5) and the auto-fallback (py5) both consult
 * a(), so making it return false clears the lock label and lets the choice
 * apply. On low-RAM devices the player engine additionally forces a 1280x720
 * video-track cap in its constructor; those two boolean checks are also
 * neutralised so FullHD remains selectable.
 */
@Suppress("unused")
val vtvgotvUnlock1080pPatch = patch(
    name = "Unlock 1080p quality",
    description = "Unlocks the player's FullHD/2K/4K quality options without a premium plan and removes the low-RAM 720p cap.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)

    execute {
        // Lon8.a(): return lockedContentIds != null.
        QualityOptionLockFingerprint.matchSingle().method.returnEarly(false)

        val method = PlayerEngineConstructorFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("VTV Go player constructor has no implementation.")

        // Both low-RAM checks in the constructor feed a boolean into
        // if-eqz: the first installs a 1280x720 track cap, the second stores
        // 720 as the auto-quality cap. Overwriting each move-result with false
        // takes the normal full-quality path without touching the shared
        // ActivityManager.isLowRamDevice() helper used elsewhere in the app.
        val sites = buildList {
            for (index in 0 until instructions.size - 1) {
                val instruction = instructions[index]
                if (instruction.opcode != Opcode.INVOKE_STATIC) continue
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (reference?.definingClass != "Lqk1;" || reference.name != "E") continue
                if (reference.parameterTypes.size != 1 ||
                    reference.parameterTypes[0].toString() != "Landroid/content/Context;" ||
                    reference.returnType != "Z"
                ) {
                    continue
                }
                val moveResult = instructions[index + 1]
                if (moveResult.opcode != Opcode.MOVE_RESULT) {
                    throw PatchException(
                        "Expected move-result after low-RAM check in ${method.definingClass}->${method.name}.",
                    )
                }
                add(index + 1 to (moveResult as OneRegisterInstruction).registerA)
            }
        }
        if (sites.isEmpty()) {
            throw PatchException("No low-RAM quality checks found in the VTV Go player constructor.")
        }

        for ((index, register) in sites) {
            method.replaceInstruction(index, "const/4 v$register, 0x0")
        }
    }
}
