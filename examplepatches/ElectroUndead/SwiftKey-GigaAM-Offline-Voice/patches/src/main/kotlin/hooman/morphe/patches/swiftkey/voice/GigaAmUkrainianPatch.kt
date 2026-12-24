package hooman.morphe.patches.swiftkey.voice

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.bytecodePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

@Suppress("unused")
val gigaAmUkrainianPatch = bytecodePatch(
    name = "GigaAM Ukrainian",
    description = "Adds Ukrainian CTC model selection, download and automatic switching by keyboard layout to GigaAM.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(gigaAmVoiceInputPatch)
    execute {
        mutableClassDefBy("Lhooman/morphe/extension/swiftkey/gigaam/GigaAmVoiceConfig;")
            .methods.single { it.name == "hasUkrainian" }
            .replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
