package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.indexOfSequence
import me.toidicakhia.patches.util.readUInt32

/**
 * VisionCamera's `usePhotoOutput()` falls back to `CommonResolutions.UHD_4_3`
 * (3024x4032) when the caller does not pass a `targetResolution`. Locket's
 * bundled camera config and its server Remote Config both leave
 * `photo.resolution` unset, so every full photo is captured at the sensor's
 * maximum 4:3 size and decoded again for display and upload.
 *
 * The instruction below is the fallback load inside `usePhotoOutput`:
 *
 *   GetById r8, r2, cache 3, CommonResolutions.UHD_4_3
 *
 * Replacing the string id with `FHD_4_3` (1440x1920) keeps the same 4:3 shape
 * but avoids the 12 MP intermediate bitmap. A `photo.resolution` supplied by
 * Locket's camera config still reaches this hook as an explicit
 * `targetResolution`, so it continues to take precedence over this default.
 *
 * The patch class is intentionally named so it is registered after
 * [locketGoldBadgePatch]: that patch verifies the bundle's original SHA-1 and
 * must run before this patch rewrites and rehashes it.
 */
internal val locketPhotoResolutionPatch = resourcePatch(
    name = "Cap camera photo resolution",
    description = "Caps Locket's default camera photo output at 1440x1920 instead of the " +
        "sensor's full resolution. An explicit camera-config resolution still wins.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val uhdId = bytecode.hermesStringId("UHD_4_3")
        val fhdId = bytecode.hermesStringId("FHD_4_3")
        val uhdFallback = byteArrayOf(
            0x37, 0x08, 0x02, 0x03,
            (uhdId and 0xFF).toByte(),
            ((uhdId ushr 8) and 0xFF).toByte()
        )
        val fhdFallback = uhdFallback.copyOf()
        fhdFallback[4] = (fhdId and 0xFF).toByte()
        fhdFallback[5] = ((fhdId ushr 8) and 0xFF).toByte()

        val offset = bytecode.indexOfSequence(uhdFallback)
        if (offset == -1) {
            throw PatchException(
                "Could not locate VisionCamera's UHD_4_3 fallback in $HERMES_BUNDLE_PATH."
            )
        }
        val headerOffset = bytecode.findHermesFunctionContainingOffset(offset)
        val functionName = (bytecode.readUInt32(headerOffset + 4) ushr 15) and 0x1FFFF
        if (functionName != bytecode.hermesStringId("usePhotoOutput")) {
            throw PatchException(
                "The UHD_4_3 fallback is not inside usePhotoOutput() in $HERMES_BUNDLE_PATH."
            )
        }

        bytecode.replaceHermesFunctionBody(
            pattern = uhdFallback,
            replacement = fhdFallback,
            label = "VisionCamera's default photo resolution"
        )
        bundle.writeBytes(bytecode)
    }
}
