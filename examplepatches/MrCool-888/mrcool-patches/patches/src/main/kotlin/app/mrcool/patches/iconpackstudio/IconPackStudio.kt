package app.mrcool.patches.iconpackstudio

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val iconPackStudio = Compatibility(
    name = "Icon Pack Studio",
    packageName = "ginlemon.iconpackstudio",
    appIconColor = 0xF4287D,
    targets = listOf(AppTarget("3.0 build 000 Unrestricted"))
)
