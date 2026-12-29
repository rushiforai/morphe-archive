package app.agcclean.patches

import app.morphe.patcher.patch.patch

@Suppress("unused")
val naturalProfilePatch = patch(
    name = "Load a config at launch",
    description = "Imports Download/AGC.9.6/configs/Natural.agc whenever that file changes, so no config menu is needed.",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        whenCameraOpens("invoke-static { p0 }, $EXTENSION_PACKAGE/NaturalProfile;->onCameraOpened(Landroid/app/Activity;)V")
    }
}
