package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

@Suppress("unused")
val locketOverlayFramesPatch = patch(
    name = "Live WebP frames & Photobooth",
    description = "Adds 363 on-demand cached WebP frames (40 curated + 323 Elingo across 9 themes), 5 animated themes, offline beauty/makeup, and exact-cell Photobooth mode.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")
        registerLocketSetting("photoboothPatchRegistered")

        // Only bundle the lightweight 53 KB frames.json metadata index into the APK;
        // all 363 WebP images download on-demand when viewed/selected and cache permanently on device.
        val classLoader = LocketOverlayFramesAnchor::class.java.classLoader
        val elingoIndexBytes = classLoader?.getResourceAsStream("locket/elingo/frames.json")?.use { it.readBytes() }
            ?: throw PatchException("Missing bundled Elingo index: locket/elingo/frames.json")
        val indexDest = resourceFile("assets/aqua_elingo/frames.json", copy = false)
        indexDest.parentFile?.mkdirs()
        indexDest.writeBytes(elingoIndexBytes)
    }
}

private object LocketOverlayFramesAnchor
