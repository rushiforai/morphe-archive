package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/** JPEG quality used when Locket's camera config leaves `photo.quality` unset. */
private const val FAST_JPEG_QUALITY = 0.8

/**
 * `GetById quality; LoadConstDouble r6, 0.9` inside `usePhotoOutput()`. This is
 * VisionCamera's fallback when Locket does not pass an explicit photo quality.
 */
private val JPEG_QUALITY_FALLBACK = "3702010528627006cdccccccccccec3f".hexToByteArray()

/**
 * `GetById qualityPrioritization; LoadConstString r5, "balanced"` inside the
 * same hook. Locket's camera-config schema leaves the field undefined unless
 * Remote Config supplies it, so this fallback drives every full photo.
 */
private val QUALITY_PRIORITIZATION_FALLBACK =
    "3702010685fb7305dc21".hexToByteArray()

/**
 * Locket's remote-config validation falls back to an empty photo object when
 * the server sends no usable override. VisionCamera's JS hook then fills in
 * `quality = 0.9` and `qualityPrioritization = 'balanced'`, which selects the
 * slower balanced capture pipeline and recompresses the JPEG at 90%.
 *
 * Keep the explicit config path untouched but make the fallback speed-first:
 * ask CameraX for its fastest still capture (ZSL where the device supports it)
 * and use a lower JPEG quality instead of the 0.9 default.
 */
internal val locketPhotoQualityCodePatch = resourcePatch(
    description = "Rewrites VisionCamera's photo fallback constants in Locket's Hermes bundle."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val qualityOffset = bytecode.uniqueOffset(
            JPEG_QUALITY_FALLBACK,
            "VisionCamera's default photo quality"
        )
        val priorityOffset = bytecode.uniqueOffset(
            QUALITY_PRIORITIZATION_FALLBACK,
            "VisionCamera's default photo quality prioritization"
        )
        val usePhotoOutputId = bytecode.hermesStringId("usePhotoOutput")
        requireUsePhotoOutput(bytecode, qualityOffset, usePhotoOutputId, "photo quality")
        requireUsePhotoOutput(
            bytecode,
            priorityOffset,
            usePhotoOutputId,
            "photo quality prioritization"
        )

        val fastQuality = JPEG_QUALITY_FALLBACK.copyOf()
        val bits = java.lang.Double.doubleToRawLongBits(FAST_JPEG_QUALITY)
        for (index in 0 until 8) {
            fastQuality[8 + index] = (bits ushr (index * 8)).toByte()
        }
        fastQuality.copyInto(bytecode, qualityOffset)

        val speedId = bytecode.hermesStringId("speed")
        if (speedId > 0xFFFF) {
            throw PatchException("The Hermes speed string ID does not fit in LoadConstString.")
        }
        val fastPriority = QUALITY_PRIORITIZATION_FALLBACK.copyOf()
        fastPriority[8] = speedId.toByte()
        fastPriority[9] = (speedId ushr 8).toByte()
        fastPriority.copyInto(bytecode, priorityOffset)

        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}

/**
 * Adds a "JPEG quality" row to Locket Extra and makes VisionCamera's photo
 * output read it when the hook runs. The default stays at the patch's 0.8
 * fallback; pausing Extra restores that default.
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
    dependsOn(locketPhotoQualityCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markPhotoQualityPatchApplied()V")
        }

        LocketPhotoOutputGetQualityFingerprint.matchSingle().method.apply {
            removeInstructions(instructions.count())
            addInstructions(
                0,
                """
                    invoke-static {}, $SETTINGS->isPhotoQualityOverridden()Z
                    move-result v0
                    if-eqz v0, :stock
                    invoke-static {}, $SETTINGS->getPhotoQuality()D
                    move-result-wide v0
                    return-wide v0
                    :stock
                    iget-wide v0, p0, Lcom/margelo/nitro/camera/PhotoOutputOptions;->quality:D
                    return-wide v0
                """.trimIndent()
            )
        }
    }
}

private fun requireUsePhotoOutput(
    bytecode: ByteArray,
    offset: Int,
    usePhotoOutputId: Int,
    label: String
) {
    val headerOffset = bytecode.findHermesFunctionContainingOffset(offset)
    val functionName = (bytecode.readUInt32(headerOffset + 4) ushr 15) and 0x1FFFF
    if (functionName != usePhotoOutputId) {
        throw PatchException(
            "The default $label is not inside usePhotoOutput() in $HERMES_BUNDLE_PATH."
        )
    }
}
