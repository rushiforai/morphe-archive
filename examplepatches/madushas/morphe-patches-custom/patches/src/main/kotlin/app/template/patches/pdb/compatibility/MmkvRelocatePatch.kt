package app.template.patches.pdb.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.pdb.PdbMmkvLoaderFingerprint
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.patchLog

private const val OLD_PREFIX = "mmkv_1_3_14_"
private const val NEW_PREFIX = "mmkv_1_3_14x"

/**
 * Pdb copies its bundled MMKV library to `files/mmkv_1_3_14_<bits>.so` and skips
 * the copy if the file already exists. A stale copy from a different ABI (for
 * example after moving an install between an emulator and a device) is loaded
 * forever and kills startup with `UnsatisfiedLinkError`. Renaming the target
 * prefix (same length) makes the app copy the library matching the current APK.
 *
 * Optional compatibility patch, default off: harmless on normal devices (the
 * first launch simply re-copies MMKV).
 */
@Suppress("unused")
val pdbMmkvRelocatePatch = bytecodePatch(
    name = "Relocate runtime MMKV copy",
    description = "Copies the bundled MMKV library to a fresh file name so a stale copy from " +
        "another ABI can never be loaded (fixes an UnsatisfiedLinkError on emulator/device " +
        "switches; no effect on a clean install).",
    default = false,
) {
    category("Compatibility")
    compatibleWith(PDB_COMPATIBILITY)

    execute {
        val method = PdbMmkvLoaderFingerprint.method
            ?: throw PatchException("Pdb MMKV copy method (mmkv_1_3_14_) not found — re-audit")
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("Pdb MMKV copy method has no body")
        var replacements = 0
        for (index in instructions.indices) {
            val instruction = instructions[index]
            val ref = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference
                ?: continue
            if (ref.string == OLD_PREFIX) {
                method.replaceInstruction(
                    index,
                    "const-string v${(instruction as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA}, \"$NEW_PREFIX\"",
                )
                replacements++
            }
        }
        if (replacements != 1) {
            throw PatchException("Pdb MMKV copy prefix expected once, found $replacements — re-audit")
        }
        patchLog("Pdb MMKV copy relocated: $OLD_PREFIX -> $NEW_PREFIX")
    }
}
