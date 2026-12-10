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

/**
 * Adds a "JPEG quality" row to Locket Extra and makes the native photo
 * capture use it. The resolved camera settings get speed prioritization from
 * the shared camera-settings helper (so the faster capture pipeline is
 * selected when Locket's config omits the tuning), and the hardcoded stock
 * JPEG quality in the capture-session setup is replaced by the Extra
 * percentage when the user has set one.
 */
@Suppress("unused")
val locketPhotoQualityPatch = bytecodePatch(
    name = "Faster photo fallback",
    description = "Uses speed-first capture and a Locket Extra JPEG-quality setting when " +
        "Locket's camera config omits the photo tuning, so its validation fallback does not " +
        "run the slower balanced pipeline.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markPhotoQualityPatchApplied()V")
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
                // Right after the option is loaded, the stock quality (95,
                // loaded for the preceding validation call) is boxed with
                // Integer.valueOf. Rewrite that register with the Extra
                // percentage just before boxing.
                val valueOfIndex = (index + 1..minOf(body.lastIndex, index + 3)).firstOrNull { candidate ->
                    (body[candidate] as? ReferenceInstruction)?.reference
                        ?.toString()?.contains("Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;") == true
                } ?: throw PatchException(
                    "Could not find the JPEG quality boxing call in ${method.definingClass}->${method.name}."
                )
                val register = (body[valueOfIndex] as FiveRegisterInstruction).registerC
                insertions += valueOfIndex to register
            }
            // Insert from the end so earlier indices stay valid.
            for ((insertIndex, register) in insertions.sortedByDescending { it.first }) {
                method.addInstruction(
                    insertIndex,
                    """
                        invoke-static {v$register}, $SETTINGS->effectiveJpegQuality(I)I
                        move-result v$register
                    """.trimIndent()
                )
                patchedSites++
            }
        }
        if (patchedSites == 0) {
            throw PatchException("Could not locate the stock JPEG quality sites.")
        }
    }
}
