package app.morphe.patches.vix.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.vix.ads.VideoFeaturesDtoFingerprint
import app.morphe.patches.vix.ads.findBooleanFieldGetters
import app.morphe.patches.vix.ads.resolveBooleanFieldFromToString
import app.morphe.util.returnEarly

@Suppress("unused")
val forceRestrictDataProcessingPatch = patch(
    name = "Force restricted data processing",
    description = "Forces ViX's restrictDataProcessing flag on across video ad tag builders (rdp/npa/us_privacy privacy signals).",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        val featuresClass = mutableClassDefBy(VideoFeaturesDtoFingerprint.classDef.type)
        val rdpField = resolveBooleanFieldFromToString(
            VideoFeaturesDtoFingerprint.method,
            ", restrictDataProcessing=",
        )
        val rdpGetters = findBooleanFieldGetters(featuresClass, rdpField)
        if (rdpGetters.isEmpty()) {
            throw PatchException("No getters found for $rdpField in ${featuresClass.type}")
        }
        rdpGetters.forEach { getter ->
            featuresClass.methods.first { it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
                .returnEarly(true)
        }
    }
}
