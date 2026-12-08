package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val navigationTabsPatch = patch(
    name = "Navigation tabs & startup tab",
    description = "Hide unwanted bottom navigation tabs (such as Kids, Trending, Live, or Downloads) " +
            "and choose a custom startup tab (Home, Live, Trending, My List, or Profile) in M-Patches settings."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        VtmGoMainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $VTMGO_EXTENSION_UI->applyNavigationCustomizations(Landroid/app/Activity;)V"
        )
    }
}
