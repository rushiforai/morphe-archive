package app.morphe.patches.mfp.layout.recipes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/HideRecipeSuggestionsPatch;"

/**
 * "Need more protein? Browse high protein recipes" card (Nutrition, Nutrients, Day View).
 */
internal object NeedMoreProteinCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("NeedMoreProtein"),
    )
)

@Suppress("unused")
val hideRecipeSuggestionsPatch = bytecodePatch(
    name = "Hide recipe suggestions",
    description = "Adds an option to hide recipe suggestions, such as \"Need more protein?\"."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        // The card is one composable. Returning before it starts its group is safe.
        NeedMoreProteinCardFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->hideRecipeSuggestion()Z
                move-result v0
                if-eqz v0, :show
                return-void
                :show
                nop
            """
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
