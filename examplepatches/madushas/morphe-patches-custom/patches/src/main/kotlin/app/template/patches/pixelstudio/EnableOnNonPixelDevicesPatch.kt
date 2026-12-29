package app.template.patches.pixelstudio

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY
import app.template.patches.shared.returnEarly
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PIXEL_2024 = "com.google.android.feature.PIXEL_2024_EXPERIENCE"

/** Removes only the Pixel 2024 launch gate; Pixel 2026 launcher-icon behavior stays intact. */
@Suppress("unused")
val pixelStudioEnableOnNonPixelDevicesPatch = patch(
    name = "Enable on non-Pixel devices",
    description = "Marks the PIXEL_2024_EXPERIENCE manifest requirement optional and makes the " +
        "single hfp.c() launch evaluator true on non-Pixel devices. The separate Pixel 2026 / " +
        "midyear launcher-icon logic and all Phenotype flags are preserved. Pixel Studio 2.3 " +
        "is Google's sunset build: the app intentionally replaces its image feed with the " +
        "Open Gemini page, and the feed RPC rejects non-attested devices, so this enables " +
        "launch and screenshot editing without restoring removed content or server access.",
    default = true,
) {
    compatibleWith(PIXEL_STUDIO_COMPATIBILITY)

    execute {
        pixelExperienceGate.method.returnEarly(true)
        document("AndroidManifest.xml").use(::applyPixelCompatibility)
    }
}

internal fun applyPixelCompatibility(document: Document) {
    val features = document.getElementsByTagName("uses-feature")
    val matches = (0 until features.length)
        .map { features.item(it) as? Element }
        .filterNotNull()
        .filter { it.getAttribute("android:name") == PIXEL_2024 }
    if (matches.size != 1) {
        throw PatchException("Enable on non-Pixel devices: expected one Pixel 2024 requirement")
    }
    matches.single().setAttribute("android:required", "false")
}
