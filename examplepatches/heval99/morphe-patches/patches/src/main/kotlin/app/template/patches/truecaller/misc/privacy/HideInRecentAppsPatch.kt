package app.template.patches.truecaller.misc.privacy

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls

internal const val RECENTS_PREVIEW = "Lapp/template/extension/truecaller/RecentsPreview;"

/** The manifest Application class (the name is kept). */
internal const val TRUECALLER_APPLICATION = "Lcom/truecaller/TruecallerApp;"

// Android 13 lets an app leave its screens out of the recent apps preview; Truecaller never asks for it. The extension
// watches the app's activities from Application.onCreate on and does nothing before Android 13. Screenshots still work,
// unlike with a secure window.
@Suppress("unused")
val hideInRecentAppsPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = "truecaller.hide_in_recents",
        name = "Hide in recent apps",
        description = "Hides what Truecaller shows in the recent apps screen. Needs Android 13 or newer.",
        category = TruecallerControlsCategory.PRIVACY,
        default = false,
        icon = "eye_off",
    ),
    default = true,
) {
    // The host's entry patch merges extensions/truecaller.mpe; fail loudly if the class is missing.
    classDefBy(RECENTS_PREVIEW)

    val onCreate = mutableClassDefBy(TRUECALLER_APPLICATION).methods.singleOrNull {
        it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
    } ?: throw PatchException("$TRUECALLER_APPLICATION has no onCreate()")
    onCreate.requireNoBranchTargetAt(0, "Hide in recent apps")
    onCreate.addInstructionsChecked(0, "invoke-static/range { p0 .. p0 }, $RECENTS_PREVIEW->install(Landroid/app/Application;)V")
}
