package app.x70ny0.patches.expresso

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.returnFalse

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"

private val didomiManifestPatch = manifestPatch(
    remove = setOf(
        "io.didomi.sdk.preferences.ctv.TVPreferencesDialogActivity",
        "io.didomi.sdk.notice.ctv.TVNoticeDialogActivity",
    ),
)

@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Stops the Didomi consent SDK from starting, so the cookie notice never shows " +
        "and no consent state is collected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXPRESSO)

    dependsOn(didomiManifestPatch)

    execute {
        noOp(DIDOMI, "initialize", "Landroid/app/Application;", "Lio/didomi/sdk/DidomiInitializeParameters;")
        noOp(DIDOMI, "setupUI", "Landroidx/fragment/app/q;")
        returnFalse(DIDOMI, "shouldUserStatusBeCollected")
    }
}
