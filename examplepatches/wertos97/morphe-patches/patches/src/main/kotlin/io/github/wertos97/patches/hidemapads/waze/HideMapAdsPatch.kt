package io.github.wertos97.patches.hidemapads.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.wertos97.patches.shared.Constants.COMPATIBILITY_WAZE

private const val HIDE_MAP_ADS = "Lio/github/wertos97/extension/mapads/HideMapAds;"

private val launchActivityOnCreate = Fingerprint(
    definingClass = "Lcom/waze/LaunchActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private val mainActivityOnCreate = Fingerprint(
    definingClass = "Lcom/waze/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

@Suppress("unused")
val hideMapAdsPatch = patch(
    name = "HideMapAds",
    description = "Hides sponsored/advertising map markers across the Waze map. " +
        "Built for Waze 5.29.5.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    extendWith("extensions/extension.mpe")

    execute {
        launchActivityOnCreate.method.addInstructions(
            0,
            "invoke-static {p0}, $HIDE_MAP_ADS->install(Landroid/content/Context;)V\n",
        )
        mainActivityOnCreate.method.addInstructions(
            0,
            "invoke-static {p0}, $HIDE_MAP_ADS->install(Landroid/content/Context;)V\n",
        )
    }
}
