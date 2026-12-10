package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val MIRROR = "Lme/toidicakhia/extension/locket/LocketMirror;"

/**
 * Stock CameraX mirrors front-camera photos. While the Extra switch is on
 * that behaviour is kept; turning it off sets the still-capture config's
 * `mirrorMode` option to OFF so photos keep the unmirrored camera
 * orientation. The hook lands on the same capture-config builders that carry
 * the JPEG quality option.
 */
@Suppress("unused")
val locketMirrorFrontPatch = bytecodePatch(
    name = "Mirror front camera",
    description = "Mirrors the front camera preview and photo. Turn off to keep the " +
        "unmirrored camera. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markMirrorFrontPatchApplied()V")
        }

        var patchedSites = 0
        for (match in LocketCameraJpegQualityFingerprint.matchAll()) {
            val method = match.method
            val body = method.instructions.toList()
            val insertions = mutableListOf<Pair<Int, Int>>()
            for (index in body.indices) {
                val reference = (body[index] as? ReferenceInstruction)?.reference ?: continue
                if (!reference.toString().contains("Lee7;->X")) {
                    continue
                }
                // The builder store for the JPEG option is the next
                // invoke-virtual on the config builder (`n(option, value)`).
                val storeIndex = ((index + 1)..minOf(body.lastIndex, index + 4)).firstOrNull { candidate ->
                    val ref = (body[candidate] as? ReferenceInstruction)?.reference
                    ref?.toString()?.contains("Lsn9;->n(Lco0;Ljava/lang/Object;)V") == true
                } ?: throw PatchException(
                    "Could not find the capture-config store in ${method.definingClass}->${method.name}."
                )
                val builderRegister = (body[storeIndex] as FiveRegisterInstruction).registerC
                insertions += (storeIndex + 1) to builderRegister
            }
            for ((insertIndex, register) in insertions.sortedByDescending { it.first }) {
                method.addInstruction(
                    insertIndex,
                    "invoke-static/range {v$register .. v$register}, $MIRROR->applyToConfig(Ljava/lang/Object;)V"
                )
                patchedSites++
            }
        }
        if (patchedSites == 0) {
            throw PatchException("Could not locate the capture-config builders.")
        }
    }
}
