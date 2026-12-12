package app.morphe.patches.googlephotos.misc.flags

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded

@Suppress("unused")
val phenotypeFlagsPatch = bytecodePatch(
    name = "Phenotype flag manager",
    description = "Enables the in-app Phenotype Flag Manager, curated feature flag presets " +
        "(Ultra Pixel, Modern UI, Editor), and automatic curated flag overrides on startup.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    val applyCuratedPresetsOption = booleanOption(
        key = "apply-curated-presets",
        default = true,
        title = "Apply curated flag presets on startup",
        description = "Automatically enables curated UI, AI Search, and Editor flag bundles on startup. " +
            "Turn off to keep stock flags until applied manually in Morphe Settings -> Curated Flag Presets.",
    )

    execute {
        mutableClassDefBy("Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;").apply {
            methods.firstOrNull { it.name == "shouldApplyCuratedPresets" }
                ?.returnEarly(applyCuratedPresetsOption.value == true)
        }
        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/PhenotypeFlagManager;")
    }
}
